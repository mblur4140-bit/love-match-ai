-- Apply the same explicit discovery consent to the automatic mutual-match engine.
-- Existing match preferences alone are not enough to expose a member or create a match introduction.

CREATE OR REPLACE FUNCTION private.get_my_match_queue()
 RETURNS TABLE(eligible_count bigint, candidate_id uuid, nickname text, avatar_gender text, avatar_style integer, compatibility_score integer, core_level integer, love_level integer)
 LANGUAGE sql
 STABLE SECURITY DEFINER
 SET search_path TO ''
AS $function$
  with mine as (
    select p.id,p.core_assessment_level core_level,p.love_assessment_level love_level,
      p.allow_discovery,p.seeking_romantic,coalesce(mp.enabled,false) enabled,
      coalesce(mp.minimum_score,p.minimum_match_percent,80) minimum_score,
      coalesce(mp.minimum_core_level,1) minimum_core_level,
      coalesce(mp.minimum_love_level,1) minimum_love_level
    from public.profiles p left join public.match_preferences mp on mp.user_id=p.id
    where p.id=auth.uid() and private.is_romantic_discovery_enabled()
  ), eligible as (
    select p.id,p.nickname,p.avatar_gender,p.avatar_style,
      least(own_score.similarity_percent,reverse_score.similarity_percent)::integer score,
      p.core_assessment_level core_level,p.love_assessment_level love_level
    from mine m
    join public.match_preferences their_pref on their_pref.user_id<>m.id and their_pref.enabled
    join public.profiles p on p.id=their_pref.user_id
    join public.compatibility_scores own_score on own_score.viewer_id=m.id and own_score.profile_id=p.id
    join public.compatibility_scores reverse_score on reverse_score.viewer_id=p.id and reverse_score.profile_id=m.id
    join public.match_preferences my_pref on my_pref.user_id=m.id and my_pref.enabled
    where m.enabled and m.seeking_romantic and m.allow_discovery is true
      and p.seeking_romantic is true and p.allow_discovery is true
      and private.is_member_18_plus(p.id)
      and p.id<>m.id
      and own_score.similarity_percent>=greatest(m.minimum_score,my_pref.minimum_score,their_pref.minimum_score)
      and reverse_score.similarity_percent>=greatest(my_pref.minimum_score,their_pref.minimum_score)
      and p.core_assessment_level>=my_pref.minimum_core_level
      and p.core_assessment_level>=their_pref.minimum_core_level
      and p.love_assessment_level>=my_pref.minimum_love_level
      and p.love_assessment_level>=their_pref.minimum_love_level
      and m.core_level>=their_pref.minimum_core_level
      and m.love_level>=their_pref.minimum_love_level
      and p.allow_messages
      and not exists(select 1 from public.user_blocks b where
        (b.blocker_id=m.id and b.blocked_id=p.id) or (b.blocker_id=p.id and b.blocked_id=m.id))
      and not exists(select 1 from public.match_introductions i where i.user_a=least(m.id,p.id) and i.user_b=greatest(m.id,p.id))
      and not exists(select 1 from public.matches mt where mt.status in ('pending','confirmed') and
        ((mt.user_a=m.id and mt.user_b=p.id) or (mt.user_b=m.id and mt.user_a=p.id)))
  )
  select count(*) over(),e.id,e.nickname,e.avatar_gender,e.avatar_style,e.score,e.core_level,e.love_level
  from eligible e order by e.score desc,e.core_level desc,e.love_level desc limit 5;
$function$
;

CREATE OR REPLACE FUNCTION public.generate_match_introductions()
 RETURNS integer
 LANGUAGE plpgsql
 SECURITY DEFINER
 SET search_path TO 'public', 'auth'
AS $function$
declare v_created integer := 0;
begin
  if coalesce(auth.role(),'') <> 'service_role' then raise exception 'service_role_required'; end if;

  with base as (
    select a.user_id user_a, b.user_id user_b,
      least(sa.similarity_percent,sb.similarity_percent)::integer score
    from public.match_preferences a
    join public.match_preferences b on a.user_id < b.user_id
    join public.profiles pa on pa.id=a.user_id
    join public.profiles pb on pb.id=b.user_id
    join public.compatibility_scores sa on sa.viewer_id=a.user_id and sa.profile_id=b.user_id
    join public.compatibility_scores sb on sb.viewer_id=b.user_id and sb.profile_id=a.user_id
    join private.country_service_settings ca on ca.country_code=pa.country_code
    join private.country_service_settings cb on cb.country_code=pb.country_code
    where a.enabled and b.enabled
      and pa.country_code = pb.country_code
      and ca.enabled and ca.romantic_discovery_enabled and not ca.maintenance_mode
      and cb.enabled and cb.romantic_discovery_enabled and not cb.maintenance_mode
      and exists(select 1 from public.app_feature_settings f where f.feature_key='romantic_discovery' and f.enabled)
      and pa.seeking_romantic and pb.seeking_romantic
      and pa.allow_discovery is true and pb.allow_discovery is true
      and sa.similarity_percent >= greatest(a.minimum_score,b.minimum_score)
      and sb.similarity_percent >= greatest(a.minimum_score,b.minimum_score)
      and pa.core_assessment_level >= greatest(a.minimum_core_level,b.minimum_core_level)
      and pb.core_assessment_level >= greatest(a.minimum_core_level,b.minimum_core_level)
      and pa.love_assessment_level >= greatest(a.minimum_love_level,b.minimum_love_level)
      and pb.love_assessment_level >= greatest(a.minimum_love_level,b.minimum_love_level)
      and pa.allow_messages and pb.allow_messages
      -- Explicit discovery consent governs romantic introductions, independently of general profile visibility.
      and not exists(select 1 from public.user_blocks x where
        (x.blocker_id=a.user_id and x.blocked_id=b.user_id) or
        (x.blocker_id=b.user_id and x.blocked_id=a.user_id))
      and not exists(select 1 from public.match_introductions i where i.user_a=a.user_id and i.user_b=b.user_id)
      and not exists(select 1 from public.matches mt where mt.status in ('pending','confirmed')
        and mt.user_a=a.user_id and mt.user_b=b.user_id)
  ), ranked as (
    select base.*,
      row_number() over(partition by user_a order by score desc, user_b) rank_a,
      row_number() over(partition by user_b order by score desc, user_a) rank_b,
      (select count(*)::integer from public.match_introductions i
        where (i.user_a=base.user_a or i.user_b=base.user_a)
          and (i.introduced_at at time zone 'Asia/Seoul')::date=(now() at time zone 'Asia/Seoul')::date) used_a,
      (select count(*)::integer from public.match_introductions i
        where (i.user_a=base.user_b or i.user_b=base.user_b)
          and (i.introduced_at at time zone 'Asia/Seoul')::date=(now() at time zone 'Asia/Seoul')::date) used_b
    from base
  ), inserted as (
    insert into public.match_introductions(user_a,user_b,compatibility_score)
    select user_a,user_b,score from ranked
    where rank_a <= greatest(0,2-used_a) and rank_b <= greatest(0,2-used_b)
    order by score desc
    on conflict(user_a,user_b) do nothing
    returning id
  )
  select count(*)::integer into v_created from inserted;
  return v_created;
end;
$function$
;

CREATE OR REPLACE FUNCTION private.respond_to_match_introduction(p_introduction_id uuid, p_accept boolean)
 RETURNS TABLE(result_status text, thread_id uuid)
 LANGUAGE plpgsql
 SECURITY DEFINER
 SET search_path TO ''
AS $function$
declare
  v_user uuid := auth.uid();
  v_intro public.match_introductions%rowtype;
  v_thread uuid;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  select * into v_intro from public.match_introductions
   where id=p_introduction_id and v_user in (user_a,user_b)
   for update;
  if not found then raise exception 'introduction_not_found'; end if;
  if v_intro.status <> 'pending' then
    return query select v_intro.status, null::uuid; return;
  end if;

  if p_accept then
    if not private.is_romantic_discovery_enabled() then
      raise exception 'romantic_discovery_disabled';
    end if;
    if not exists (
      select 1 from public.profiles p
      where p.id = v_intro.user_a and p.allow_discovery is true and p.seeking_romantic is true
    ) or not exists (
      select 1 from public.profiles p
      where p.id = v_intro.user_b and p.allow_discovery is true and p.seeking_romantic is true
    ) then
      raise exception 'discovery_consent_required';
    end if;
    if exists (
      select 1 from public.user_blocks b
      where (b.blocker_id = v_intro.user_a and b.blocked_id = v_intro.user_b)
         or (b.blocker_id = v_intro.user_b and b.blocked_id = v_intro.user_a)
    ) then
      raise exception 'member_blocked';
    end if;
    update public.match_introductions
      set user_a_accepted=case when user_a=v_user then true else user_a_accepted end,
          user_b_accepted=case when user_b=v_user then true else user_b_accepted end
      where id=p_introduction_id returning * into v_intro;
  else
    update public.match_introductions set status='declined',
      user_a_accepted=case when user_a=v_user then false else user_a_accepted end,
      user_b_accepted=case when user_b=v_user then false else user_b_accepted end,
      responded_at=now()
      where id=p_introduction_id returning * into v_intro;
    return query select 'declined'::text, null::uuid; return;
  end if;

  if v_intro.user_a_accepted is true and v_intro.user_b_accepted is true then
    update public.match_introductions set status='confirmed', responded_at=now()
      where id=p_introduction_id;
    insert into public.matches(user_a,user_b,status)
      values(v_intro.user_a,v_intro.user_b,'confirmed')
      on conflict(user_a,user_b) do update set status='confirmed';
    insert into public.note_threads(member_one,member_two)
      values(v_intro.user_a,v_intro.user_b)
      on conflict(member_one,member_two) do update set last_message_at=public.note_threads.last_message_at
      returning id into v_thread;
    return query select 'confirmed'::text, v_thread; return;
  end if;

  return query select 'waiting_for_other_member'::text, null::uuid;
end;
$function$
;
