-- DRAFT ONLY: do not apply to production.
-- This is a review artifact, not a Supabase migration.
-- Generated against the current project contract; validate with the Supabase CLI
-- migration workflow and advisors before any deployment.

begin;

create schema if not exists private;

create table if not exists private.world_lobbies (
    id uuid primary key default gen_random_uuid(),
    region_key text not null default 'global',
    created_at timestamptz not null default clock_timestamp(),
    closed_at timestamptz
);

create index if not exists world_lobbies_region_open_idx
    on private.world_lobbies (region_key, created_at)
    where closed_at is null;

create table if not exists private.world_lobby_members (
    user_id uuid primary key references auth.users(id) on delete cascade,
    lobby_id uuid not null references private.world_lobbies(id) on delete cascade,
    session_id uuid not null default gen_random_uuid(),
    joined_at timestamptz not null default clock_timestamp(),
    last_heartbeat_at timestamptz not null default clock_timestamp(),
    lease_expires_at timestamptz not null,
    constraint world_lobby_member_lease_valid
        check (lease_expires_at > joined_at)
);

create index if not exists world_lobby_members_lobby_lease_idx
    on private.world_lobby_members (lobby_id, lease_expires_at);

alter table private.world_lobbies enable row level security;
alter table private.world_lobby_members enable row level security;

-- Do not change schema-wide privileges: this project already uses private
-- for other protected services. Revoke access only to the new tables below.

-- Revoke direct access only to these new tables; do not alter grants on other
-- tables already present in the shared private schema.
revoke all on table private.world_lobbies, private.world_lobby_members
    from public, anon, authenticated;

-- All allocation requests for the same region serialize on one transaction lock.
-- The allocator fills the least-populated existing lobby first, then creates a
-- new lobby only when every open lobby has reached 30. The count + insert is
-- atomic under this lock, preventing seat 31.
create or replace function private.allocate_world_lobby_impl(p_party_id uuid default null)
returns table (lobby_id uuid, member_count integer, capacity integer, session_id uuid)
language plpgsql
security definer
set search_path = pg_catalog, private, auth
as $$
declare
    v_user_id uuid := auth.uid();
    v_region text := 'global';
    v_lobby_id uuid;
    v_session_id uuid := gen_random_uuid();
    v_count integer;
begin
    if v_user_id is null then
        raise exception 'authentication required' using errcode = '28000';
    end if;

    -- Party allocation is intentionally disabled until a trusted party
    -- membership model exists. Never trust a client-supplied party ID alone.
    if p_party_id is not null then
        raise exception 'party allocation is not enabled yet' using errcode = '0A000';
    end if;

    perform pg_advisory_xact_lock(hashtextextended('world-lobby:' || v_region, 0));

    -- Reclaim expired membership for this user and any expired seats.
    delete from private.world_lobby_members
    where lease_expires_at <= clock_timestamp();

    -- Re-entry keeps the existing lobby but rotates the lease token so an old device cannot release the new session.
    select m.lobby_id
      into v_lobby_id
      from private.world_lobby_members m
     where m.user_id = v_user_id
       and m.lease_expires_at > clock_timestamp();

    if v_lobby_id is null then
        select l.id
          into v_lobby_id
          from private.world_lobbies l
         where l.region_key = v_region
           and l.closed_at is null
           and (
               select count(*) from private.world_lobby_members m
               where m.lobby_id = l.id
                 and m.lease_expires_at > clock_timestamp()
           ) < 30
         order by (
               select count(*) from private.world_lobby_members m
               where m.lobby_id = l.id
                 and m.lease_expires_at > clock_timestamp()
           ), l.created_at
         limit 1;

        if v_lobby_id is null then
            insert into private.world_lobbies(region_key)
            values (v_region)
            returning id into v_lobby_id;
        end if;

        insert into private.world_lobby_members(
            user_id, lobby_id, session_id, joined_at, last_heartbeat_at, lease_expires_at
        )
        values (
            v_user_id, v_lobby_id, v_session_id, clock_timestamp(), clock_timestamp(),
            clock_timestamp() + interval '90 seconds'
        )
        on conflict (user_id) do update
            set lobby_id = excluded.lobby_id,
                session_id = excluded.session_id,
                joined_at = excluded.joined_at,
                last_heartbeat_at = excluded.last_heartbeat_at,
                lease_expires_at = excluded.lease_expires_at;
    else
        update private.world_lobby_members
           set session_id = v_session_id,
               last_heartbeat_at = clock_timestamp(),
               lease_expires_at = clock_timestamp() + interval '90 seconds'
         where user_id = v_user_id;
    end if;

    select count(*)::integer
      into v_count
      from private.world_lobby_members m
     where m.lobby_id = v_lobby_id
       and m.lease_expires_at > clock_timestamp();

    if v_count > 30 then
        raise exception 'lobby capacity invariant violated' using errcode = '23514';
    end if;

    return query select v_lobby_id, v_count, 30, v_session_id;
end;
$$;

create or replace function private.heartbeat_world_lobby_impl(p_session_id uuid)
returns boolean
language plpgsql
security definer
set search_path = pg_catalog, private, auth
as $$
declare
    v_user_id uuid := auth.uid();
begin
    if v_user_id is null then
        raise exception 'authentication required' using errcode = '28000';
    end if;

    update private.world_lobby_members
       set last_heartbeat_at = clock_timestamp(),
           lease_expires_at = clock_timestamp() + interval '90 seconds'
     where user_id = v_user_id
       and session_id = p_session_id
       and lease_expires_at > clock_timestamp();

    return found;
end;
$$;

create or replace function private.release_world_lobby_impl(p_session_id uuid)
returns boolean
language plpgsql
security definer
set search_path = pg_catalog, private, auth
as $$
declare
    v_user_id uuid := auth.uid();
begin
    if v_user_id is null then
        raise exception 'authentication required' using errcode = '28000';
    end if;

    delete from private.world_lobby_members
     where user_id = v_user_id
       and session_id = p_session_id;

    return found;
end;
$$;

-- Public RPC wrappers are SECURITY INVOKER. Privileged work is isolated in
-- non-exposed private-schema implementations with explicit auth.uid() checks.
create or replace function public.allocate_world_lobby(p_party_id uuid default null)
returns table (lobby_id uuid, member_count integer, capacity integer, session_id uuid)
language sql
security invoker
set search_path = pg_catalog, private
as $function$
    select * from private.allocate_world_lobby_impl(p_party_id);
$function$;

create or replace function public.heartbeat_world_lobby(p_session_id uuid)
returns boolean
language sql
security invoker
set search_path = pg_catalog, private
as $function$
    select private.heartbeat_world_lobby_impl(p_session_id);
$function$;

create or replace function public.release_world_lobby(p_session_id uuid)
returns boolean
language sql
security invoker
set search_path = pg_catalog, private
as $function$
    select private.release_world_lobby_impl(p_session_id);
$function$;

revoke all on function private.allocate_world_lobby_impl(uuid) from public, anon;
revoke all on function private.heartbeat_world_lobby_impl(uuid) from public, anon;
revoke all on function private.release_world_lobby_impl(uuid) from public, anon;
grant execute on function private.allocate_world_lobby_impl(uuid) to authenticated;
grant execute on function private.heartbeat_world_lobby_impl(uuid) to authenticated;
grant execute on function private.release_world_lobby_impl(uuid) to authenticated;

revoke all on function public.allocate_world_lobby(uuid) from public, anon;
revoke all on function public.heartbeat_world_lobby(uuid) from public, anon;
revoke all on function public.release_world_lobby(uuid) from public, anon;
grant execute on function public.allocate_world_lobby(uuid) to authenticated;
grant execute on function public.heartbeat_world_lobby(uuid) to authenticated;
grant execute on function public.release_world_lobby(uuid) to authenticated;

-- Realtime authorization helper. Topic must be exactly world:lobby:<uuid>.
create or replace function private.is_current_world_lobby_member(p_topic text)
returns boolean
language sql
security definer
set search_path = pg_catalog, private, auth
as $$
    select exists (
        select 1
          from private.world_lobby_members m
         where m.user_id = auth.uid()
           and m.lease_expires_at > clock_timestamp()
           and p_topic = 'world:lobby:' || m.lobby_id::text
    );
$$;

revoke all on function private.is_current_world_lobby_member(text) from public, anon;
grant usage on schema private to authenticated;
grant execute on function private.is_current_world_lobby_member(text) to authenticated;

-- Bind every Broadcast to the current server-issued device session. This makes
-- an old device unable to publish after a newer login replaces its lease.
create or replace function private.is_current_world_lobby_session(
    p_topic text,
    p_session_id text
)
returns boolean
language sql
security definer
set search_path = pg_catalog, private, auth
as $function$
    select exists (
        select 1
          from private.world_lobby_members m
         where m.user_id = auth.uid()
           and m.session_id::text = p_session_id
           and m.lease_expires_at > clock_timestamp()
           and p_topic = 'world:lobby:' || m.lobby_id::text
    );
$function$;

revoke all on function private.is_current_world_lobby_session(text, text) from public, anon;
grant execute on function private.is_current_world_lobby_session(text, text) to authenticated;

-- Return only safe profile fields for members sharing the caller's active lobby.
-- The existing profile-visibility and block rules remain authoritative.
create or replace function private.world_lobby_profiles_impl()
returns table (
    player_id uuid,
    nickname text,
    avatar_gender text,
    avatar_style integer,
    session_id uuid
)
language plpgsql
security definer
set search_path = pg_catalog, private, auth
as $function$
declare
    v_user_id uuid := auth.uid();
    v_lobby_id uuid;
begin
    if v_user_id is null then
        raise exception 'authentication required' using errcode = '28000';
    end if;

    select m.lobby_id
      into v_lobby_id
      from private.world_lobby_members m
     where m.user_id = v_user_id
       and m.lease_expires_at > clock_timestamp();

    if v_lobby_id is null then
        raise exception 'active world lobby membership required' using errcode = '42501';
    end if;

    return query
    select p.id, p.nickname, p.avatar_gender, p.avatar_style, m.session_id
      from private.world_lobby_members m
      join public.profiles p on p.id = m.user_id
     where m.lobby_id = v_lobby_id
       and m.lease_expires_at > clock_timestamp()
       and private.can_view_profile(p.id)
     order by p.nickname;
end;
$function$;

create or replace function public.world_lobby_profiles()
returns table (
    player_id uuid,
    nickname text,
    avatar_gender text,
    avatar_style integer,
    session_id uuid
)
language sql
security invoker
set search_path = pg_catalog, private
as $function$
    select * from private.world_lobby_profiles_impl();
$function$;

revoke all on function private.world_lobby_profiles_impl() from public, anon;
grant execute on function private.world_lobby_profiles_impl() to authenticated;
revoke all on function public.world_lobby_profiles() from public, anon;
grant execute on function public.world_lobby_profiles() to authenticated;

-- The existing realtime.messages policy inventory was empty at draft time.
-- These policies authorize only authenticated members with a live lease on
-- the exact topic assigned by the allocator. Presence and Broadcast share the
-- same membership gate; no client-supplied user ID is trusted by this helper.
create policy world_lobby_member_read_realtime
on realtime.messages
for select
to authenticated
using (
    (select private.is_current_world_lobby_member((select realtime.topic())))
    and realtime.messages.extension in ('broadcast', 'presence')
);

create policy world_lobby_member_write_realtime
on realtime.messages
for insert
to authenticated
with check (
    (select private.is_current_world_lobby_member((select realtime.topic())))
    and (
        realtime.messages.extension = 'presence'
        or (
            realtime.messages.extension = 'broadcast'
            and realtime.messages.payload ->> 'player_id' = (select auth.uid())::text
            and (select private.is_current_world_lobby_session(
                (select realtime.topic()),
                realtime.messages.payload ->> 'session_id'
            ))
            and realtime.messages.event in ('player_state', 'player_move', 'player_leave', 'player_ping')
        )
    )
);

-- Dashboard prerequisite: disable Realtime "Allow public access" so clients
-- must join these channels as private channels. This setting is not changed
-- by SQL. The Android client must use private = true for this topic.

commit;
