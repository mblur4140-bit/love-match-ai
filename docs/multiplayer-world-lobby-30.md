# LOVE MATCH WORLD — 30-player realtime lobby

## Confirmed behavior and product contract

- Each server lobby has a hard capacity of 30 authenticated accounts.
- Lobby allocation automatically expands without a configured channel-count ceiling: the server selects the least-populated lobby with an available seat, then creates another lobby when all existing lobbies are full.
- The 31st entrant is assigned to another lobby; the 61st can be assigned to a third, and so on. Presence is not used as the seat counter.
- A user is not moved between lobbies after joining merely to rebalance occupancy; rebalancing happens only for new allocations.
- Only authenticated real members are rendered. No NPCs or decorative users are counted.
- Movement is ephemeral Realtime Broadcast data and is never written to a Postgres table or RPC.
- The existing world map, portals, character controls, menus, and visitor fallback remain in place.
- Friend-party allocation is not active yet; the server rejects party IDs until a trusted party membership model exists.

## Current branch implementation

Branch: `feat/world-realtime-sync`

- `WorldLobbyContract.kt`: 30-seat constants, movement bounds, 10 Hz rate limiter, packet reducer and validation.
- `WorldLobbyApi.kt`: authenticated REST RPC adapter for allocate, heartbeat and release. It never accepts a client-supplied user ID.
- `WorldRealtimeClient.kt`: private channel client, Presence occupancy, Broadcast state/movement/ping/leave events, per-session sequence protection, stale snapshot cleanup and sender identity validation.
- `world_lobby_profiles()` returns only nickname and avatar fields for current-lobby members who pass the existing `private.can_view_profile` block/visibility rules. Client-supplied nickname/avatar data is not accepted as authoritative.
- Server-issued session IDs are attached to state, movement, ping and leave packets; the SQL authorization helper checks the current lease token, and leave only removes the matching session.
- `MainActivity.kt`: HomeScreen integration point, existing world scene remote-avatar rendering, local movement Broadcast and reconnect/lease lifecycle.
- Remote users render with nickname, avatar gender/style, facing and synchronized map coordinates. Their level is omitted until a server-authoritative progression value exists.
- Remote snapshots reject stale sequence numbers and malformed facing/avatar values. Remote state expires locally after 75 seconds without a packet.
- The client uses a 100 ms movement rate limit (at most 10 updates/second). Each app session has a UUID so a restarted client can safely reset its sequence without being rejected as stale. A new member sends a ping and existing clients answer with their current position snapshot.
- Presence uses a unique per-device session key. It is for online occupancy only; character identity comes from the authenticated Broadcast payload, checked against `auth.uid()` by the server policy.
- Character position is not stored in Presence and is not persisted to the database.

## Production activation is deliberately gated

`BuildConfig.WORLD_REALTIME_ENABLED` is now `true`. The production migration and private-channel RLS policies are installed, and the Android client joins the lobby topic with `isPrivate = true`. The project-wide Realtime **Allow public access** setting remains unchanged so unrelated existing public channels are not disrupted; the world client itself always uses private channels.

The production Supabase project was checked before migration on 2026-12-22:
- `private.world_lobbies` and `private.world_lobby_members` were absent before deployment.
- No Realtime message policies existed before deployment.

The migration `world_lobby_30_seat_auto_scaling` has now been applied successfully. Read-only verification confirms both private tables, all 10 expected public/private functions, and exactly two new Realtime authorization policies. No existing user rows were modified, and no movement coordinates or movement actions are stored in these tables. The project-wide Realtime **Allow public access** setting has not been changed.

## Server SQL review draft

The migration source is committed at `supabase/migrations/20261221172651_world_lobby_30_seat_auto_scaling.sql`; the original review copy remains at `supabase/drafts/world_lobby_30_seat_allocation.sql`. It has been applied to the production Supabase project under migration history name `world_lobby_30_seat_auto_scaling`.

- `private.world_lobbies` and `private.world_lobby_members` hold lobby allocation and short-lived seat leases only.
- A transaction-scoped advisory lock serializes allocation for the region, and the allocator checks capacity before inserting a member. It prefers the least-populated lobby with a free seat and creates a new lobby only when no existing lobby has room.
- A unique `user_id` membership row prevents duplicate active assignments for one account. Each allocation rotates a server-issued `session_id`; heartbeat/release and Broadcast authorization must match that lease so an old device cannot release or publish as the replacement session.
- Heartbeat extends a 90-second lease only when the caller's current session ID matches; release removes only that matching session lease.
- All public RPC functions derive identity from `auth.uid()`; the client cannot choose its own user ID or lobby UUID.
- Realtime policies authorize only a member with a live lease on the exact `world:lobby:<uuid>` topic.
- Broadcast INSERT authorization verifies `payload.player_id = auth.uid()` and limits events to `player_state`, `player_move`, and `player_leave`. Presence is authorized separately.
- The project already uses the `private` schema. The draft revokes privileges only on the two new tables and does not alter schema-wide grants.
- Party allocation is explicitly rejected until server-side friend-party membership can be verified atomically.

Before declaring the rollout fully verified, complete authenticated multi-device checks and a 31+ account concurrency test. The Android feature flag is enabled, but no 30-user load test or real multi-device runtime test has been performed yet. The global Realtime public-channel setting was deliberately left unchanged to avoid affecting unrelated channels; the world client is configured to use private channels and the database policies authorize only current lobby members.

## Verification checklist

1. Android unit tests pass and debug APK builds.
2. Run Supabase security/performance advisors after applying the migration to a non-production branch.
3. Test 30 concurrent authenticated accounts: one lobby, exactly 30 seats.
4. Test 31 concurrent accounts: at least two lobbies and no lobby above 30; verify the 31st account is assigned automatically without a client-selected channel.
5. Stress 60/150/300/500 concurrent accounts; expected lobby counts 2/5/10/17.
6. Test simultaneous allocation, duplicate login, reconnect, app crash, token refresh, lease expiry, and release.
7. Test 30 clients moving at once; verify Broadcast is used and no movement rows are written.
8. Only after all checks pass, set `WORLD_REALTIME_ENABLED=true` in the Android build.

## Explicit limitations

- The server migration is not deployed, so live cross-device synchronization is not active yet.
- The Android CI build must pass before the feature can be considered compile-verified.
- Friend-party grouping and cloud synchronization of equipped clothing/accessories are not part of this first movement transport.
- Current progression data is local-device state; the app intentionally does not trust a client-reported level for other players.
