create or replace function private.is_romantic_discovery_enabled()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select
    coalesce((
      select f.enabled
      from private.app_feature_settings f
      where f.feature_key = 'romantic_discovery'
    ), false)
    and exists (
      select 1
      from public.profiles p
      join private.country_service_settings c
        on c.country_code = p.country_code
      where p.id = auth.uid()
        and c.enabled
        and c.romantic_discovery_enabled
        and not c.maintenance_mode
    );
$$;

create or replace function private.get_discoverable_profiles(result_limit integer default 30)
returns table(member_id uuid, nickname text, introduction text, avatar_url text, avatar_gender text, avatar_style integer, interests text[], allow_messages boolean, similarity_percent integer)
language sql stable security definer set search_path = ''
as $$
  select p.id,p.nickname,p.introduction,p.avatar_url,p.avatar_gender,p.avatar_style,
    p.interests,p.allow_messages,s.similarity_percent
  from public.profiles p
  join public.compatibility_scores s on s.viewer_id=auth.uid() and s.profile_id=p.id
  join public.profiles viewer on viewer.id=auth.uid()
  where auth.uid() is not null
    and private.is_romantic_discovery_enabled()
    and viewer.seeking_romantic is true
    and p.seeking_romantic is true
    and p.country_code = viewer.country_code
    and p.id <> auth.uid()
    and public.can_view_profile(p.id)
    and s.similarity_percent >= viewer.minimum_match_percent
  order by s.similarity_percent desc,p.updated_at desc
  limit greatest(1,least(coalesce(result_limit,30),50));
$$;

create or replace function private.get_discoverable_profiles(result_limit integer default 30, minimum_core_level integer default 1, minimum_match_score integer default 80)
returns table(member_id uuid, nickname text, introduction text, avatar_gender text, avatar_style integer, avatar_url text, interests text[], allow_messages boolean, similarity_percent integer, love_assessment_level integer, core_assessment_level integer)
language sql stable security definer set search_path = ''
as $$
  select p.id,p.nickname,p.introduction,p.avatar_gender,p.avatar_style,p.avatar_url,
    p.interests,p.allow_messages,s.similarity_percent,p.love_assessment_level,p.core_assessment_level
  from public.profiles p
  join public.compatibility_scores s on s.viewer_id=auth.uid() and s.profile_id=p.id
  join public.profiles viewer on viewer.id=auth.uid()
  where auth.uid() is not null
    and private.is_romantic_discovery_enabled()
    and p.id<>auth.uid()
    and p.country_code = viewer.country_code
    and p.seeking_romantic is true
    and viewer.seeking_romantic is true
    and public.can_view_profile(p.id)
    and p.core_assessment_level >= greatest(1,least(coalesce(minimum_core_level,1),3))
    and s.similarity_percent >= greatest(
      greatest(60,least(coalesce(minimum_match_score,80),100)),
      coalesce(viewer.minimum_match_percent,80)
    )
  order by s.similarity_percent desc,p.updated_at desc
  limit greatest(1,least(coalesce(result_limit,30),50));
$$;

create or replace function private.set_my_match_preferences(p_enabled boolean, p_minimum_score integer default 80, p_minimum_core_level integer default 1, p_minimum_love_level integer default 1)
returns void language plpgsql security definer set search_path = ''
as $$
declare
  v_user uuid := auth.uid();
  v_seeking boolean := false;
  v_country_discovery_enabled boolean := false;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  select coalesce(p.seeking_romantic,false) into v_seeking
  from public.profiles p where p.id=v_user;
  v_country_discovery_enabled := private.is_romantic_discovery_enabled();
  insert into public.match_preferences(user_id, enabled, minimum_score, minimum_core_level, minimum_love_level)
  values (v_user, coalesce(p_enabled,false) and v_seeking and v_country_discovery_enabled,
    greatest(60,least(coalesce(p_minimum_score,80),100)),
    greatest(1,least(coalesce(p_minimum_core_level,1),3)),
    greatest(1,least(coalesce(p_minimum_love_level,1),3)))
  on conflict(user_id) do update set
    enabled = excluded.enabled,
    minimum_score = excluded.minimum_score,
    minimum_core_level = excluded.minimum_core_level,
    minimum_love_level = excluded.minimum_love_level,
    updated_at = now();
end;
$$;

create or replace function private.get_my_match_preferences()
returns table(enabled boolean, minimum_score integer, minimum_core_level integer, minimum_love_level integer)
language sql stable security definer set search_path = ''
as $$
  select coalesce(mp.enabled,false) and private.is_romantic_discovery_enabled(),
    coalesce(mp.minimum_score,80),coalesce(mp.minimum_core_level,1),coalesce(mp.minimum_love_level,1)
  from (select auth.uid() user_id) me
  left join public.match_preferences mp on mp.user_id=me.user_id
  where me.user_id is not null;
$$;

create or replace function private.respond_to_match_introduction(p_introduction_id uuid, p_accept boolean)
returns table(result_status text, thread_id uuid)
language plpgsql security definer set search_path = ''
as $$
declare
  v_user uuid := auth.uid();
  v_intro public.match_introductions%rowtype;
  v_thread uuid;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  select * into v_intro from public.match_introductions
   where id=p_introduction_id and v_user in (user_a,user_b) for update;
  if not found then raise exception 'introduction_not_found'; end if;
  if v_intro.status <> 'pending' then return query select v_intro.status, null::uuid; return; end if;
  if p_accept then
    if not private.is_romantic_discovery_enabled() then raise exception 'romantic_discovery_disabled'; end if;
    update public.match_introductions
      set user_a_accepted=case when user_a=v_user then true else user_a_accepted end,
          user_b_accepted=case when user_b=v_user then true else user_b_accepted end
      where id=p_introduction_id returning * into v_intro;
  else
    update public.match_introductions set status='declined',
      user_a_accepted=case when user_a=v_user then false else user_a_accepted end,
      user_b_accepted=case when user_b=v_user then false else user_b_accepted end,
      responded_at=now() where id=p_introduction_id returning * into v_intro;
    return query select 'declined'::text, null::uuid; return;
  end if;
  if v_intro.user_a_accepted is true and v_intro.user_b_accepted is true then
    update public.match_introductions set status='confirmed', responded_at=now() where id=p_introduction_id;
    insert into public.matches(user_a,user_b,status) values(v_intro.user_a,v_intro.user_b,'confirmed')
      on conflict(user_a,user_b) do update set status='confirmed';
    insert into public.note_threads(member_one,member_two)
      values(v_intro.user_a,v_intro.user_b)
      on conflict(member_one,member_two) do update set last_message_at=public.note_threads.last_message_at
      returning id into v_thread;
    return query select 'confirmed'::text, v_thread; return;
  end if;
  return query select 'waiting_for_other_member'::text, null::uuid;
end;
$$;

create or replace function public.generate_match_introductions()
returns integer language plpgsql security definer set search_path = 'public', 'auth'
as $$
declare v_created integer := 0;
begin
  if coalesce(auth.role(),'') <> 'service_role' then raise exception 'service_role_required'; end if;
  with base as (
    select a.user_id user_a,b.user_id user_b,least(sa.similarity_percent,sb.similarity_percent)::integer score
    from public.match_preferences a
    join public.match_preferences b on a.user_id < b.user_id
    join public.profiles pa on pa.id=a.user_id
    join public.profiles pb on pb.id=b.user_id
    join public.compatibility_scores sa on sa.viewer_id=a.user_id and sa.profile_id=b.user_id
    join public.compatibility_scores sb on sb.viewer_id=b.user_id and sb.profile_id=a.user_id
    join private.country_service_settings ca on ca.country_code=pa.country_code
    join private.country_service_settings cb on cb.country_code=pb.country_code
    where a.enabled and b.enabled
      and pa.country_code=pb.country_code
      and ca.enabled and ca.romantic_discovery_enabled and not ca.maintenance_mode
      and cb.enabled and cb.romantic_discovery_enabled and not cb.maintenance_mode
      and exists(select 1 from public.app_feature_settings f where f.feature_key='romantic_discovery' and f.enabled)
      and pa.seeking_romantic and pb.seeking_romantic
      and sa.similarity_percent >= greatest(a.minimum_score,b.minimum_score)
      and sb.similarity_percent >= greatest(a.minimum_score,b.minimum_score)
      and pa.core_assessment_level >= greatest(a.minimum_core_level,b.minimum_core_level)
      and pb.core_assessment_level >= greatest(a.minimum_core_level,b.minimum_core_level)
      and pa.love_assessment_level >= greatest(a.minimum_love_level,b.minimum_love_level)
      and pb.love_assessment_level >= greatest(a.minimum_love_level,b.minimum_love_level)
      and pa.allow_messages and pb.allow_messages
      and (pa.visibility='all_members' or (pa.visibility='high_compatibility_only' and sb.similarity_percent >= a.minimum_score))
      and (pb.visibility='all_members' or (pb.visibility='high_compatibility_only' and sa.similarity_percent >= b.minimum_score))
      and not exists(select 1 from public.user_blocks x where
        (x.blocker_id=a.user_id and x.blocked_id=b.user_id) or (x.blocker_id=b.user_id and x.blocked_id=a.user_id))
      and not exists(select 1 from public.match_introductions i where i.user_a=a.user_id and i.user_b=b.user_id)
      and not exists(select 1 from public.matches mt where mt.status in ('pending','confirmed') and mt.user_a=a.user_id and mt.user_b=b.user_id)
  ), ranked as (
    select base.*,
      row_number() over(partition by user_a order by score desc,user_b) rank_a,
      row_number() over(partition by user_b order by score desc,user_a) rank_b,
      (select count(*)::integer from public.match_introductions i where
        (i.user_a=base.user_a or i.user_b=base.user_a) and
        (i.introduced_at at time zone 'Asia/Seoul')::date=(now() at time zone 'Asia/Seoul')::date) used_a,
      (select count(*)::integer from public.match_introductions i where
        (i.user_a=base.user_b or i.user_b=base.user_b) and
        (i.introduced_at at time zone 'Asia/Seoul')::date=(now() at time zone 'Asia/Seoul')::date) used_b
    from base
  ), inserted as (
    insert into public.match_introductions(user_a,user_b,compatibility_score)
    select user_a,user_b,score from ranked
    where rank_a <= greatest(0,2-used_a) and rank_b <= greatest(0,2-used_b)
    order by score desc on conflict(user_a,user_b) do nothing returning id
  )
  select count(*)::integer into v_created from inserted;
  return v_created;
end;
$$;
