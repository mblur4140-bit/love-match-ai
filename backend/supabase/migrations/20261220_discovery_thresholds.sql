-- LOVE MATCH AI: enforce the viewer's own minimum match threshold in discovery.
-- Apply after 20261220_auth_profile_hardening.sql and 20261220_profile_photo_300kb.sql.
-- Target visibility and bilateral blocks remain enforced by can_view_profile().

create or replace function public.get_discoverable_profiles(result_limit integer default 30)
returns table (
  member_id uuid,
  nickname text,
  introduction text,
  avatar_url text,
  interests text[],
  allow_messages boolean,
  similarity_percent integer
)
language sql
stable
security definer
set search_path = public, auth
as $$
  select
    p.id,
    p.nickname,
    p.introduction,
    p.avatar_url,
    p.interests,
    p.allow_messages,
    s.similarity_percent
  from public.profiles p
  join public.compatibility_scores s
    on s.viewer_id = auth.uid()
   and s.profile_id = p.id
  where auth.uid() is not null
    and p.id <> auth.uid()
    and public.can_view_profile(p.id)
    and exists (
      select 1
      from public.profiles viewer
      where viewer.id = auth.uid()
        and s.similarity_percent >= viewer.minimum_match_percent
    )
  order by s.similarity_percent desc, p.updated_at desc
  limit greatest(1, least(coalesce(result_limit, 30), 50));
$$;

revoke all on function public.get_discoverable_profiles(integer) from public;
grant execute on function public.get_discoverable_profiles(integer) to authenticated;
