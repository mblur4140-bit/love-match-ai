-- LOVE MATCH AI: filter discovery by the minimum completed LOVE assessment level.
-- Apply after 20261220_discovery_thresholds.sql.
alter table public.profiles
    add column if not exists love_assessment_level integer not null default 0
    check (love_assessment_level between 0 and 3);

comment on column public.profiles.love_assessment_level is
    'Highest completed LOVE relationship assessment level. 0 means not completed.';

drop function if exists public.get_discoverable_profiles(integer);

create function public.get_discoverable_profiles(
    result_limit integer default 30,
    minimum_partner_level integer default 1
)
returns table (
    member_id uuid,
    nickname text,
    introduction text,
    avatar_url text,
    interests text[],
    allow_messages boolean,
    similarity_percent integer,
    love_assessment_level integer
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
        s.similarity_percent,
        p.love_assessment_level
    from public.profiles p
    join public.compatibility_scores s
      on s.viewer_id = auth.uid()
     and s.profile_id = p.id
    where auth.uid() is not null
      and p.id <> auth.uid()
      and public.can_view_profile(p.id)
      and p.love_assessment_level >= greatest(1, least(coalesce(minimum_partner_level, 1), 3))
      and exists (
          select 1
          from public.profiles viewer
          where viewer.id = auth.uid()
            and s.similarity_percent >= viewer.minimum_match_percent
      )
    order by s.similarity_percent desc, p.updated_at desc
    limit greatest(1, least(coalesce(result_limit, 30), 50));
$$;

revoke all on function public.get_discoverable_profiles(integer, integer) from public;
grant execute on function public.get_discoverable_profiles(integer, integer) to authenticated;
