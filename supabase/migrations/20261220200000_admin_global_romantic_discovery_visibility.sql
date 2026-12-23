create table if not exists private.app_feature_settings (
  feature_key text primary key,
  enabled boolean not null,
  updated_at timestamptz not null default now(),
  updated_by uuid references auth.users(id),
  constraint app_feature_settings_key_check check (feature_key in ('romantic_discovery'))
);
alter table private.app_feature_settings enable row level security;
revoke all on private.app_feature_settings from public, anon, authenticated;
insert into private.app_feature_settings(feature_key,enabled)
values ('romantic_discovery',true)
on conflict(feature_key) do nothing;

create or replace function private.is_romantic_discovery_enabled()
returns boolean language sql stable security definer set search_path=''
as $$
  select coalesce((select enabled from private.app_feature_settings where feature_key='romantic_discovery'),false);
$$;
revoke all on function private.is_romantic_discovery_enabled() from public,anon,authenticated;
grant execute on function private.is_romantic_discovery_enabled() to authenticated;

create or replace function private.member_get_romantic_discovery_enabled()
returns boolean language sql stable security definer set search_path=''
as $$ select private.is_romantic_discovery_enabled(); $$;
revoke all on function private.member_get_romantic_discovery_enabled() from public,anon;
grant execute on function private.member_get_romantic_discovery_enabled() to authenticated;

create or replace function private.admin_set_romantic_discovery_enabled(p_enabled boolean)
returns boolean language plpgsql security definer set search_path=''
as $$
declare v_role text;
begin
  v_role := private.require_admin(array['super_admin','operations_admin']);
  if p_enabled is null then raise exception 'invalid_feature_setting'; end if;
  insert into private.app_feature_settings(feature_key,enabled,updated_at,updated_by)
  values('romantic_discovery',p_enabled,now(),auth.uid())
  on conflict(feature_key) do update
    set enabled=excluded.enabled,updated_at=now(),updated_by=auth.uid();
  insert into private.admin_audit_logs(actor_id,action,details)
  values(auth.uid(),'romantic_discovery_visibility_toggled',
    jsonb_build_object('enabled',p_enabled));
  return p_enabled;
end;
$$;
revoke all on function private.admin_set_romantic_discovery_enabled(boolean) from public,anon;
grant execute on function private.admin_set_romantic_discovery_enabled(boolean) to authenticated;

create or replace function public.member_get_romantic_discovery_enabled()
returns boolean language sql security invoker set search_path=''
as $$ select private.member_get_romantic_discovery_enabled(); $$;
create or replace function public.admin_set_romantic_discovery_enabled(p_enabled boolean)
returns boolean language sql security invoker set search_path=''
as $$ select private.admin_set_romantic_discovery_enabled(p_enabled); $$;
revoke all on function public.member_get_romantic_discovery_enabled() from public,anon;
revoke all on function public.admin_set_romantic_discovery_enabled(boolean) from public,anon;
grant execute on function public.member_get_romantic_discovery_enabled() to authenticated;
grant execute on function public.admin_set_romantic_discovery_enabled(boolean) to authenticated;

create or replace function private.get_discoverable_profiles(
  result_limit integer default 30,
  minimum_core_level integer default 1,
  minimum_match_score integer default 80
)
returns table(
  member_id uuid,nickname text,introduction text,avatar_gender text,avatar_style integer,
  avatar_url text,interests text[],allow_messages boolean,similarity_percent integer,
  love_assessment_level integer,core_assessment_level integer
)
language sql stable security definer set search_path=''
as $function$
  select p.id,p.nickname,p.introduction,p.avatar_gender,p.avatar_style,p.avatar_url,
    p.interests,p.allow_messages,s.similarity_percent,p.love_assessment_level,p.core_assessment_level
  from public.profiles p
  join public.compatibility_scores s on s.viewer_id=auth.uid() and s.profile_id=p.id
  where auth.uid() is not null
    and private.is_romantic_discovery_enabled()
    and p.id<>auth.uid()
    and p.seeking_romantic is true
    and exists(select 1 from public.profiles viewer where viewer.id=auth.uid() and viewer.seeking_romantic is true)
    and public.can_view_profile(p.id)
    and p.core_assessment_level >= greatest(1,least(coalesce(minimum_core_level,1),3))
    and s.similarity_percent >= greatest(
      greatest(60,least(coalesce(minimum_match_score,80),100)),
      coalesce((select viewer.minimum_match_percent from public.profiles viewer where viewer.id=auth.uid()),80)
    )
  order by s.similarity_percent desc,p.updated_at desc
  limit greatest(1,least(coalesce(result_limit,30),50));
$function$;
revoke all on function private.get_discoverable_profiles(integer,integer,integer) from public;
grant execute on function private.get_discoverable_profiles(integer,integer,integer) to authenticated;

create or replace function private.get_my_match_queue()
returns table(
  eligible_count bigint,candidate_id uuid,nickname text,avatar_gender text,avatar_style integer,
  compatibility_score integer,core_level integer,love_level integer
)
language sql stable security definer set search_path=''
as $function$
  with mine as (
    select p.id,p.core_assessment_level core_level,p.love_assessment_level love_level,
      p.visibility,p.seeking_romantic,coalesce(mp.enabled,false) enabled,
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
    where m.enabled and m.seeking_romantic and p.seeking_romantic is true and p.id<>m.id
      and own_score.similarity_percent >= greatest(m.minimum_score,my_pref.minimum_score,their_pref.minimum_score)
      and reverse_score.similarity_percent >= greatest(my_pref.minimum_score,their_pref.minimum_score)
      and p.core_assessment_level >= my_pref.minimum_core_level
      and p.core_assessment_level >= their_pref.minimum_core_level
      and p.love_assessment_level >= my_pref.minimum_love_level
      and p.love_assessment_level >= their_pref.minimum_love_level
      and m.core_level >= their_pref.minimum_core_level
      and m.love_level >= their_pref.minimum_love_level
      and p.allow_messages and public.can_view_profile(p.id)
      and (m.visibility='all_members' or (m.visibility='high_compatibility_only' and reverse_score.similarity_percent>=their_pref.minimum_score))
      and (p.visibility='all_members' or (p.visibility='high_compatibility_only' and reverse_score.similarity_percent>=their_pref.minimum_score))
      and not exists(select 1 from public.user_blocks b where
        (b.blocker_id=m.id and b.blocked_id=p.id) or (b.blocker_id=p.id and b.blocked_id=m.id))
      and not exists(select 1 from public.match_introductions i where
        i.user_a=least(m.id,p.id) and i.user_b=greatest(m.id,p.id))
      and not exists(select 1 from public.matches mt where mt.status in ('pending','confirmed') and
        ((mt.user_a=m.id and mt.user_b=p.id) or (mt.user_b=m.id and mt.user_a=p.id)))
  )
  select count(*) over(),e.id,e.nickname,e.avatar_gender,e.avatar_style,e.score,e.core_level,e.love_level
  from eligible e order by e.score desc,e.core_level desc,e.love_level desc limit 5;
$function$;
revoke all on function private.get_my_match_queue() from public;
grant execute on function private.get_my_match_queue() to authenticated;
