-- Extend romantic discovery's self-knowledge threshold to 18.
-- The displayed/searchable value is the sum of six completed domain levels (0..18).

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
set search_path = ''
as $$
  select
    p.id,
    p.nickname,
    p.introduction,
    p.avatar_gender,
    p.avatar_style,
    p.avatar_url,
    p.interests,
    p.allow_messages,
    s.similarity_percent,
    p.love_assessment_level,
    (
      coalesce(p.core_assessment_level, 0)
      + coalesce(p.romantic_assessment_level, 0)
      + coalesce(p.friend_assessment_level, 0)
      + coalesce(p.work_assessment_level, 0)
      + coalesce(p.family_assessment_level, 0)
      + coalesce(p.inner_mind_assessment_level, 0)
    )::integer
  from public.profiles p
  join public.compatibility_scores s
    on s.viewer_id = auth.uid()
   and s.profile_id = p.id
  join public.profiles viewer
    on viewer.id = auth.uid()
  where auth.uid() is not null
    and private.is_romantic_discovery_enabled()
    and private.is_member_18_plus(p.id)
    and p.id <> auth.uid()
    and p.country_code = viewer.country_code
    and p.seeking_romantic is true
    and viewer.seeking_romantic is true
    and public.can_view_profile(p.id)
    and (
      coalesce(p.core_assessment_level, 0)
      + coalesce(p.romantic_assessment_level, 0)
      + coalesce(p.friend_assessment_level, 0)
      + coalesce(p.work_assessment_level, 0)
      + coalesce(p.family_assessment_level, 0)
      + coalesce(p.inner_mind_assessment_level, 0)
    ) >= greatest(1, least(coalesce(minimum_core_level, 1), 18))
    and s.similarity_percent >= greatest(
      greatest(60, least(coalesce(minimum_match_score, 80), 100)),
      coalesce(viewer.minimum_match_percent, 80)
    )
  order by s.similarity_percent desc, p.updated_at desc
  limit greatest(1, least(coalesce(result_limit, 30), 50));
$$;

revoke all on function private.get_discoverable_profiles(integer, integer, integer) from public, anon;
grant execute on function private.get_discoverable_profiles(integer, integer, integer) to authenticated;

create or replace function private.create_friend_request_from_discovery(
  p_recipient_id uuid,
  p_minimum_core_level integer default 1,
  p_minimum_match_score integer default 80
)
returns uuid
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_requester_id uuid := auth.uid();
  v_viewer public.profiles%rowtype;
  v_target public.profiles%rowtype;
  v_connection_id uuid;
  v_target_self_knowledge_level integer;
begin
  if v_requester_id is null then
    raise exception 'authentication_required';
  end if;
  if p_recipient_id is null or p_recipient_id = v_requester_id then
    raise exception 'invalid_friend_recipient';
  end if;

  perform pg_advisory_xact_lock(
    hashtextextended(
      least(v_requester_id::text, p_recipient_id::text) || ':' ||
      greatest(v_requester_id::text, p_recipient_id::text),
      0
    )
  );

  select * into v_viewer from public.profiles where id = v_requester_id;
  select * into v_target from public.profiles where id = p_recipient_id;
  if v_viewer.id is null or v_target.id is null then
    raise exception 'member_not_found';
  end if;

  v_target_self_knowledge_level :=
      coalesce(v_target.core_assessment_level, 0)
    + coalesce(v_target.romantic_assessment_level, 0)
    + coalesce(v_target.friend_assessment_level, 0)
    + coalesce(v_target.work_assessment_level, 0)
    + coalesce(v_target.family_assessment_level, 0)
    + coalesce(v_target.inner_mind_assessment_level, 0);

  if not private.is_romantic_discovery_enabled()
     or not private.is_member_18_plus(v_requester_id)
     or not private.is_member_18_plus(p_recipient_id)
     or v_viewer.seeking_romantic is not true
     or v_target.seeking_romantic is not true
     or v_viewer.country_code is distinct from v_target.country_code
     or not public.can_view_profile(p_recipient_id)
     or v_target_self_knowledge_level < greatest(1, least(coalesce(p_minimum_core_level, 1), 18))
     or not exists (
       select 1
       from public.compatibility_scores s
       where s.viewer_id = v_requester_id
         and s.profile_id = p_recipient_id
         and s.similarity_percent >= greatest(
           60,
           least(coalesce(p_minimum_match_score, 80), 100),
           coalesce(v_viewer.minimum_match_percent, 80)
         )
     ) then
    raise exception 'profile_not_discoverable';
  end if;

  if exists (
    select 1 from public.user_blocks b
    where (b.blocker_id = v_requester_id and b.blocked_id = p_recipient_id)
       or (b.blocker_id = p_recipient_id and b.blocked_id = v_requester_id)
  ) then
    raise exception 'member_blocked';
  end if;

  if exists (
    select 1 from public.relationship_connections c
    where least(c.requester_id, c.recipient_id) = least(v_requester_id, p_recipient_id)
      and greatest(c.requester_id, c.recipient_id) = greatest(v_requester_id, p_recipient_id)
      and c.status in ('pending', 'accepted')
  ) then
    raise exception 'relationship_already_exists';
  end if;

  if exists (
    select 1 from public.relationship_connections c
    where least(c.requester_id, c.recipient_id) = least(v_requester_id, p_recipient_id)
      and greatest(c.requester_id, c.recipient_id) = greatest(v_requester_id, p_recipient_id)
      and c.status = 'declined'
      and c.updated_at > now() - interval '7 days'
  ) then
    raise exception 'friend_request_cooldown';
  end if;

  insert into public.relationship_connections(
    requester_id, recipient_id, requester_relationship_type
  ) values (
    v_requester_id, p_recipient_id, 'friend'
  )
  returning id into v_connection_id;

  return v_connection_id;
end;
$$;

revoke all on function private.create_friend_request_from_discovery(uuid, integer, integer) from public, anon;
grant execute on function private.create_friend_request_from_discovery(uuid, integer, integer) to authenticated;

notify pgrst, 'reload schema';
