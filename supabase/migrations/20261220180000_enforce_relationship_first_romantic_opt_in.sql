create or replace function private.get_discoverable_profiles(
  result_limit integer default 30,
  minimum_core_level integer default 1,
  minimum_match_score integer default 80
)
returns table(
  member_id uuid,
  nickname text,
  introduction text,
  avatar_gender text,
  avatar_style integer,
  avatar_url text,
  interests text[],
  allow_messages boolean,
  similarity_percent integer,
  love_assessment_level integer,
  core_assessment_level integer
)
language sql
stable
security definer
set search_path to ''
as $function$
  select p.id, p.nickname, p.introduction, p.avatar_gender, p.avatar_style,
    p.avatar_url, p.interests, p.allow_messages, s.similarity_percent,
    p.love_assessment_level, p.core_assessment_level
  from public.profiles p
  join public.compatibility_scores s
    on s.viewer_id = auth.uid() and s.profile_id = p.id
  where auth.uid() is not null
    and p.id <> auth.uid()
    and p.seeking_romantic is true
    and exists (
      select 1 from public.profiles viewer
      where viewer.id = auth.uid() and viewer.seeking_romantic is true
    )
    and public.can_view_profile(p.id)
    and p.core_assessment_level >= greatest(1, least(coalesce(minimum_core_level, 1), 3))
    and s.similarity_percent >= greatest(
      greatest(60, least(coalesce(minimum_match_score, 80), 100)),
      coalesce((select viewer.minimum_match_percent from public.profiles viewer where viewer.id = auth.uid()), 80)
    )
  order by s.similarity_percent desc, p.updated_at desc
  limit greatest(1, least(coalesce(result_limit, 30), 50));
$function$;

create or replace function private.get_my_match_queue()
returns table(
  eligible_count bigint,
  candidate_id uuid,
  nickname text,
  avatar_gender text,
  avatar_style integer,
  compatibility_score integer,
  core_level integer,
  love_level integer
)
language sql
stable
security definer
set search_path to ''
as $function$
  with mine as (
    select p.id, p.core_assessment_level core_level, p.love_assessment_level love_level,
      p.visibility, p.seeking_romantic,
      coalesce(mp.enabled,false) enabled,
      coalesce(mp.minimum_score,p.minimum_match_percent,80) minimum_score,
      coalesce(mp.minimum_core_level,1) minimum_core_level,
      coalesce(mp.minimum_love_level,1) minimum_love_level
    from public.profiles p
    left join public.match_preferences mp on mp.user_id=p.id
    where p.id=auth.uid()
  ), eligible as (
    select p.id, p.nickname, p.avatar_gender, p.avatar_style,
      least(own_score.similarity_percent, reverse_score.similarity_percent)::integer score,
      p.core_assessment_level core_level, p.love_assessment_level love_level
    from mine m
    join public.match_preferences their_pref on their_pref.user_id<>m.id and their_pref.enabled
    join public.profiles p on p.id=their_pref.user_id
    join public.compatibility_scores own_score on own_score.viewer_id=m.id and own_score.profile_id=p.id
    join public.compatibility_scores reverse_score on reverse_score.viewer_id=p.id and reverse_score.profile_id=m.id
    join public.match_preferences my_pref on my_pref.user_id=m.id and my_pref.enabled
    where m.enabled and m.seeking_romantic
      and p.seeking_romantic is true
      and p.id<>m.id
      and own_score.similarity_percent >= greatest(m.minimum_score,my_pref.minimum_score,their_pref.minimum_score)
      and reverse_score.similarity_percent >= greatest(my_pref.minimum_score,their_pref.minimum_score)
      and p.core_assessment_level >= my_pref.minimum_core_level
      and p.core_assessment_level >= their_pref.minimum_core_level
      and p.love_assessment_level >= my_pref.minimum_love_level
      and p.love_assessment_level >= their_pref.minimum_love_level
      and m.core_level >= their_pref.minimum_core_level
      and m.love_level >= their_pref.minimum_love_level
      and p.allow_messages
      and public.can_view_profile(p.id)
      and (m.visibility='all_members' or (m.visibility='high_compatibility_only' and reverse_score.similarity_percent >= their_pref.minimum_score))
      and (p.visibility='all_members' or (p.visibility='high_compatibility_only' and reverse_score.similarity_percent >= their_pref.minimum_score))
      and not exists(select 1 from public.user_blocks b
        where (b.blocker_id=m.id and b.blocked_id=p.id) or (b.blocker_id=p.id and b.blocked_id=m.id))
      and not exists(select 1 from public.match_introductions i
        where i.user_a=least(m.id,p.id) and i.user_b=greatest(m.id,p.id))
      and not exists(select 1 from public.matches mt
        where mt.status in ('pending','confirmed') and
          ((mt.user_a=m.id and mt.user_b=p.id) or (mt.user_b=m.id and mt.user_a=p.id)))
  )
  select count(*) over(), e.id, e.nickname, e.avatar_gender, e.avatar_style,
    e.score, e.core_level, e.love_level
  from eligible e
  order by e.score desc, e.core_level desc, e.love_level desc
  limit 5;
$function$;

create or replace function private.set_my_match_preferences(
  p_enabled boolean,
  p_minimum_score integer default 80,
  p_minimum_core_level integer default 1,
  p_minimum_love_level integer default 1
)
returns void
language plpgsql
security definer
set search_path to ''
as $function$
declare
  v_user uuid := auth.uid();
  v_seeking boolean := false;
begin
  if v_user is null then raise exception 'authentication_required'; end if;
  select coalesce(p.seeking_romantic,false) into v_seeking
  from public.profiles p where p.id=v_user;
  insert into public.match_preferences(user_id, enabled, minimum_score, minimum_core_level, minimum_love_level)
  values (v_user, coalesce(p_enabled,false) and v_seeking,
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
$function$;

create or replace function private.disable_romantic_queue_when_opted_out()
returns trigger
language plpgsql
security definer
set search_path to ''
as $function$
begin
  if new.seeking_romantic is false then
    update public.match_preferences
      set enabled = false, updated_at = now()
      where user_id = new.id and enabled is true;
  end if;
  return new;
end;
$function$;

drop trigger if exists profiles_disable_romantic_queue_on_opt_out on public.profiles;
create trigger profiles_disable_romantic_queue_on_opt_out
after update of seeking_romantic on public.profiles
for each row
when (old.seeking_romantic is distinct from new.seeking_romantic)
execute function private.disable_romantic_queue_when_opted_out();

revoke all on function private.disable_romantic_queue_when_opted_out() from public;
