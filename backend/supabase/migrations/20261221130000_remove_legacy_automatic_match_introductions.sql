-- Remove the legacy automatic match-introduction subsystem and its worker-only authorization.
-- Keep manual discovery preferences and candidate previews operational.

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
set search_path = ''
as $function$
  with mine as (
    select p.id,p.core_assessment_level core_level,p.love_assessment_level love_level,
      p.allow_discovery,p.seeking_romantic,coalesce(mp.enabled,false) enabled,
      coalesce(mp.minimum_score,p.minimum_match_percent,80) minimum_score,
      coalesce(mp.minimum_core_level,1) minimum_core_level,
      coalesce(mp.minimum_love_level,1) minimum_love_level
    from public.profiles p
    left join public.match_preferences mp on mp.user_id=p.id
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
      and not exists(select 1 from public.matches mt where mt.status in ('pending','confirmed') and
        ((mt.user_a=m.id and mt.user_b=p.id) or (mt.user_b=m.id and mt.user_a=p.id)))
  )
  select count(*) over(),e.id,e.nickname,e.avatar_gender,e.avatar_style,e.score,e.core_level,e.love_level
  from eligible e order by e.score desc,e.core_level desc,e.love_level desc limit 5;
$function$;

drop function if exists public.get_my_match_introductions();
drop function if exists public.respond_to_match_introduction(uuid,boolean);
drop function if exists private.get_my_match_introductions();
drop function if exists private.respond_to_match_introduction(uuid,boolean);

drop trigger if exists match_introductions_acceptance_requires_adults on public.match_introductions;
drop trigger if exists match_introductions_require_adult_members on public.match_introductions;

drop function if exists private.prevent_non_adult_introduction_acceptance();
drop function if exists private.skip_non_adult_match_introduction();

drop table if exists public.match_introductions;
alter table public.match_preferences
  drop column if exists daily_introduction_limit;

drop function if exists public.generate_match_introductions();
