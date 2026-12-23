-- Persist member-selected character avatars and expose only safe avatar metadata in discovery.
alter table public.profiles
  add column if not exists avatar_gender text not null default 'female'
    check (avatar_gender in ('female', 'male')),
  add column if not exists avatar_style integer not null default 0
    check (avatar_style between 0 and 7);

-- Replace the public SECURITY INVOKER wrapper and private implementation because
-- PostgreSQL does not allow changing a function's TABLE return type with CREATE OR REPLACE.
drop function if exists public.get_discoverable_profiles(integer);
drop function if exists private.get_discoverable_profiles(integer);

create function private.get_discoverable_profiles(result_limit integer default 30)
returns table (
  member_id uuid,
  nickname text,
  introduction text,
  avatar_url text,
  avatar_gender text,
  avatar_style integer,
  interests text[],
  allow_messages boolean,
  similarity_percent integer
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
    p.avatar_url,
    p.avatar_gender,
    p.avatar_style,
    p.interests,
    p.allow_messages,
    s.similarity_percent
  from public.profiles p
  join public.compatibility_scores s
    on s.viewer_id = auth.uid()
   and s.profile_id = p.id
  where auth.uid() is not null
    and p.id <> auth.uid()
    and private.can_view_profile(p.id)
    and exists (
      select 1
      from public.profiles viewer
      where viewer.id = auth.uid()
        and s.similarity_percent >= viewer.minimum_match_percent
    )
  order by s.similarity_percent desc, p.updated_at desc
  limit greatest(1, least(coalesce(result_limit, 30), 50));
$$;

revoke all on function private.get_discoverable_profiles(integer) from public, anon;
grant execute on function private.get_discoverable_profiles(integer) to authenticated;

create function public.get_discoverable_profiles(result_limit integer default 30)
returns table (
  member_id uuid,
  nickname text,
  introduction text,
  avatar_url text,
  avatar_gender text,
  avatar_style integer,
  interests text[],
  allow_messages boolean,
  similarity_percent integer
)
language sql
stable
security invoker
set search_path = ''
as $$
  select * from private.get_discoverable_profiles(result_limit);
$$;

revoke all on function public.get_discoverable_profiles(integer) from public, anon;
grant execute on function public.get_discoverable_profiles(integer) to authenticated;
