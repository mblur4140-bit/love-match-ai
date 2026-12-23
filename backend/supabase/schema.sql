-- LOVE MATCH AI: Supabase starter schema
-- Apply in Supabase SQL Editor after enabling Supabase Auth.
-- Compatibility scores and confirmed matches must be written only by trusted server code.

create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    nickname text not null default '' check (char_length(nickname) <= 20),
    introduction text not null default '' check (char_length(introduction) <= 500),
    avatar_url text,
    avatar_gender text not null default 'female' check (avatar_gender in ('female', 'male')),
    avatar_style integer not null default 0 check (avatar_style between 0 and 7),
    interests text[] not null default '{}',
    visibility text not null default 'matched_only'
        check (visibility in ('all_members', 'matched_only', 'high_compatibility_only', 'private')),
    minimum_match_percent integer not null default 80
        check (minimum_match_percent between 60 and 100),
    allow_messages boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.user_blocks (
    blocker_id uuid not null references auth.users(id) on delete cascade,
    blocked_id uuid not null references auth.users(id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (blocker_id, blocked_id),
    check (blocker_id <> blocked_id)
);

create table if not exists public.matches (
    id uuid primary key default gen_random_uuid(),
    user_a uuid not null references auth.users(id) on delete cascade,
    user_b uuid not null references auth.users(id) on delete cascade,
    status text not null default 'pending' check (status in ('pending', 'confirmed', 'ended')),
    created_at timestamptz not null default now(),
    check (user_a <> user_b),
    unique (user_a, user_b)
);

create table if not exists public.compatibility_scores (
    viewer_id uuid not null references auth.users(id) on delete cascade,
    profile_id uuid not null references auth.users(id) on delete cascade,
    similarity_percent integer not null check (similarity_percent between 0 and 100),
    calculated_at timestamptz not null default now(),
    primary key (viewer_id, profile_id),
    check (viewer_id <> profile_id)
);

alter table public.profiles enable row level security;
alter table public.user_blocks enable row level security;
alter table public.matches enable row level security;
alter table public.compatibility_scores enable row level security;

-- Security-definer function evaluates the target member's visibility using server-side rows.
create or replace function public.can_view_profile(target_profile_id uuid)
returns boolean
language sql
stable
security definer
set search_path = public, auth
as $$
    select
        auth.uid() is not null
        and (
            target_profile_id = auth.uid()
            or (
                not exists (
                    select 1 from public.user_blocks b
                    where (b.blocker_id = auth.uid() and b.blocked_id = target_profile_id)
                       or (b.blocker_id = target_profile_id and b.blocked_id = auth.uid())
                )
                and exists (
                    select 1 from public.profiles p
                    where p.id = target_profile_id
                      and (
                        p.visibility = 'all_members'
                        or (
                            p.visibility = 'matched_only'
                            and exists (
                                select 1 from public.matches m
                                where m.status = 'confirmed'
                                  and ((m.user_a = auth.uid() and m.user_b = target_profile_id)
                                    or (m.user_b = auth.uid() and m.user_a = target_profile_id))
                            )
                        )
                        or (
                            p.visibility = 'high_compatibility_only'
                            and exists (
                                select 1 from public.compatibility_scores s
                                where s.viewer_id = auth.uid()
                                  and s.profile_id = target_profile_id
                                  and s.similarity_percent >= p.minimum_match_percent
                            )
                        )
                      )
                )
            )
        );
$$;

revoke all on function public.can_view_profile(uuid) from public;
grant execute on function public.can_view_profile(uuid) to authenticated;

drop policy if exists "profile visibility is enforced" on public.profiles;
create policy "profile visibility is enforced"
on public.profiles for select to authenticated
using (public.can_view_profile(id));

drop policy if exists "members create own profile" on public.profiles;
create policy "members create own profile"
on public.profiles for insert to authenticated
with check (id = auth.uid());

drop policy if exists "members update own profile" on public.profiles;
create policy "members update own profile"
on public.profiles for update to authenticated
using (id = auth.uid())
with check (id = auth.uid());

drop policy if exists "members manage own blocks" on public.user_blocks;
create policy "members manage own blocks"
on public.user_blocks for all to authenticated
using (blocker_id = auth.uid())
with check (blocker_id = auth.uid());

drop policy if exists "participants read their matches" on public.matches;
create policy "participants read their matches"
on public.matches for select to authenticated
using (user_a = auth.uid() or user_b = auth.uid());

-- No client insert/update/delete policies are intentionally provided for matches or scores.
-- A trusted Edge Function/service-role process must create confirmed matches and calculate scores.
drop policy if exists "members read own compatibility scores" on public.compatibility_scores;
create policy "members read own compatibility scores"
on public.compatibility_scores for select to authenticated
using (viewer_id = auth.uid());

