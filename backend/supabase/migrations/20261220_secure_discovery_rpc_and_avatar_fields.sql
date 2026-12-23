-- Keep discovery implementation private and return all fields consumed by the Android profile cards.
drop function if exists public.get_discoverable_profiles(integer,integer,integer);
drop function if exists private.get_discoverable_profiles(integer,integer,integer);

create function private.get_discoverable_profiles(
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
  select p.id,p.nickname,p.introduction,p.avatar_gender,p.avatar_style,p.avatar_url,
    p.interests,p.allow_messages,s.similarity_percent,p.love_assessment_level,p.core_assessment_level
  from public.profiles p
  join public.compatibility_scores s on s.viewer_id=auth.uid() and s.profile_id=p.id
  where auth.uid() is not null
    and p.id<>auth.uid()
    and public.can_view_profile(p.id)
    and p.core_assessment_level >= greatest(1,least(coalesce(minimum_core_level,1),3))
    and s.similarity_percent >= greatest(
      greatest(60,least(coalesce(minimum_match_score,80),100)),
      coalesce((select viewer.minimum_match_percent from public.profiles viewer where viewer.id=auth.uid()),80)
    )
  order by s.similarity_percent desc,p.updated_at desc
  limit greatest(1,least(coalesce(result_limit,30),50));
$$;

revoke all on function private.get_discoverable_profiles(integer,integer,integer) from public,anon;
grant execute on function private.get_discoverable_profiles(integer,integer,integer) to authenticated;

create or replace function public.get_discoverable_profiles(
  result_limit integer default 30,
  minimum_core_level integer default 1,
  minimum_match_score integer default 80
)
returns table(
  member_id uuid,nickname text,introduction text,avatar_gender text,avatar_style integer,
  avatar_url text,interests text[],allow_messages boolean,similarity_percent integer,
  love_assessment_level integer,core_assessment_level integer
)
language sql
stable
security invoker
set search_path = ''
as $$ select * from private.get_discoverable_profiles(result_limit,minimum_core_level,minimum_match_score); $$;

revoke all on function public.get_discoverable_profiles(integer,integer,integer) from public,anon;
grant execute on function public.get_discoverable_profiles(integer,integer,integer) to authenticated;
