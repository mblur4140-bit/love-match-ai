# Multiplayer World Lobby (30 real players per instance)

## Product requirement

- Each lobby instance admits at most 30 authenticated Supabase users.
- The 31st concurrent entrant is assigned to another instance.
- Every occupied seat represents a real user session, never an NPC or decorative placeholder.
- A member sees the other members in the same instance with their profile nickname and saved character appearance.
- Movement and facing are synchronized live; the database is not written for every movement packet.
- Friend-party entry should reserve seats together when possible.
- On disconnect, a lease expires and the seat is reclaimed. A returning user may rejoin the same instance if it still has capacity.

## Existing app integration points

- The world lobby is `HomeScreen` in `app/src/main/java/com/lovematchai/MainActivity.kt`.
- Current `playerX`, `playerY`, and `playerFacing` are Compose-local state; they are not multiplayer state.
- `SupabaseConnection` carries the current base URL, publishable/anon key, and access token. The existing AuthGate owns refresh-token persistence and refresh.
- `public.profiles` currently exposes nickname, avatar_gender, and avatar_style. Character equipment is stored locally today, so a profile-safe cloud representation must be added before other clients can reproduce the full outfit.
- `FriendPresence.kt` implements a separate friend online/offline feature and must remain unchanged.

## Server-authoritative allocation (required)

Presence alone must not enforce capacity: Presence is a connection signal, not a transactional seat counter.

Proposed private schema objects (exact names may be adjusted in the migration review):

- `world_lobbies`: lobby UUID, region/realm key, creation time, and lifecycle state.
- `world_lobby_members`: lobby UUID, user UUID, lease expiry, last heartbeat, and reserved party ID; unique active membership per user.
- A server-side allocator RPC that serializes allocation for the selected region, reclaims expired leases, chooses the least-filled lobby with fewer than 30 seats, or creates a new one.
- A heartbeat/release RPC pair. All operations derive the caller from `auth.uid()`; clients cannot submit another user's identity.
- A party allocator RPC reserves all requested seats in one transaction or returns a clear full-capacity result. It must not split a party silently.

The allocator must lock the regional allocation row (or use a transaction-scoped advisory lock) before counting seats and inserting memberships. A database constraint and transactional checks must make it impossible for concurrent requests to create seat 31.

Do not expose membership table writes directly to clients. Enable RLS and grant only the required RPC execution rights. Keep privileged functions in a non-exposed schema where possible, set a fixed safe search_path, check `auth.uid()`, and revoke default PUBLIC execution.

## Realtime protocol

- Topic: one private channel per lobby UUID, e.g. `world:lobby:<uuid>`.
- Presence key: authenticated user UUID. Track only stable profile/character identity and the allocated lobby; never use Presence updates for movement.
- Presence `sync/join/leave` drives the list of real connected members and UI count.
- Broadcast event `player_move`: bounded x/y, facing enum, and a monotonically increasing per-session sequence number. The wire payload deliberately contains no player ID; the receiver binds it to the authenticated Presence key, preventing a client from impersonating another avatar. Validate ranges and ignore stale sequence numbers.
- Throttle movement packets (target 8-12 updates/second while moving), interpolate remote positions on the client, and send a final stationary state on stop.
- Broadcast authorization must ensure the user can publish/receive only on their currently allocated lobby topic. The server allocation is authoritative; a client-supplied topic name is not proof of membership.

## Client lifecycle

1. After AuthGate provides a valid access token, call the allocator RPC.
2. Subscribe to the assigned private Realtime channel and wait for subscription success.
3. Track Presence only after subscription; then publish the local initial position.
4. On local movement, update Compose state immediately and send throttled Broadcast events.
5. On app background / logout, release the lease and untrack/unsubscribe. If process death prevents release, lease expiry cleans it up.
6. On access-token refresh, update Realtime auth before reconnecting; never persist the publishable key as a secret or use a service-role key in the APK.
7. If Realtime disconnects, reconnect with bounded backoff and renew the lease; if the lease is lost, request a new allocation.

## Character data

- Read nickname, avatar_gender, and avatar_style from the existing profile row.
- Add cloud-synced equipped outfit/hair/hat/accessory/wings/aura fields through a reviewed profile migration or a dedicated character table.
- Do not publish private photo URLs or personal profile fields in Presence. Use a safe avatar identifier or a signed/public avatar asset only after checking the profile's visibility and photo policy.
- Keep local-only character customizations intact while cloud sync is introduced; resolve conflicts by updated_at/version.

## Acceptance and load tests

- 30 simultaneous users: all receive one lobby UUID and all 30 appear as real Presence members.
- 31 simultaneous users: exactly two lobby UUIDs are returned; neither has more than 30 active leases.
- 60/150/300/500 users: expected lobby counts 2/5/10/17, with the final lobby partially filled.
- Burst test concurrent allocation to detect oversubscription and duplicate active membership.
- Disconnect/crash test: expired leases are reclaimed without manual cleanup.
- Reconnect/token-refresh test: no duplicate avatar and no stale channel authorization.
- Movement test: 30 clients can move simultaneously without using database writes per movement.
- Party test: group reservations are atomic and never exceed 30.

## Implementation order

1. Create and review the Supabase migration using the Supabase CLI migration workflow.
2. Add allocator/heartbeat/release SQL functions, RLS, grants, and Realtime authorization.
3. Verify the allocator with concurrent database calls before wiring the Android client.
4. Add a dedicated Kotlin multiplayer repository using the already pinned Supabase Kotlin BOM 3.9.0 and existing auth token lifecycle.
5. Render remote members in the world scene using the existing `SharedCharacterAvatar` component.
6. Add movement interpolation, disconnect cleanup, and automated/load tests.
7. Only then enable the feature in production behind a remote feature flag.

## Android RPC contract (deployed server; live HomeScreen integration)

`WorldLobbyApi.kt` is wired into `HomeScreen` and uses the deployed `allocate_world_lobby`, `heartbeat_world_lobby`, `release_world_lobby`, and `world_lobby_profiles` RPCs with the current authenticated `SupabaseConnection`. Allocation returns a session-scoped lease credential; heartbeat and release pass that exact local session ID. The adapter discards other members' session IDs.

Expected RPC interface:

- `allocate_world_lobby(p_party_id uuid default null)` returns one row with `lobby_id uuid`, `member_count integer`, and `capacity integer`.
- `heartbeat_world_lobby()` renews only the caller's active membership lease.
- `release_world_lobby()` releases only the caller's active membership.

The allocation RPC must derive the member from `auth.uid()` and validate party membership server-side. `p_party_id` is only a party reference, never a user ID list. The client rejects responses unless capacity is exactly 30, the lobby ID is nonblank, and member_count is between 1 and 30.


## Atomic allocator SQL review draft

A non-deployable SQL review artifact is stored at `supabase/drafts/world_lobby_30_seat_allocation.sql`. It is deliberately outside the migrations directory so it cannot be mistaken for an applied migration.

Design details:
- A transaction-scoped advisory lock serializes allocation requests for the global region. Seat counting and insertion happen while that lock is held.
- The membership table has one row per authenticated user, preventing duplicate active memberships.
- Expired leases are reclaimed during allocation; the heartbeat extends a 90-second lease and release removes only the caller's membership.
- Allocation is idempotent for a user with an unexpired lease.
- The allocator returns the exact RPC shape expected by `WorldLobbyApi.kt`.
- Party IDs are rejected until a trusted server-side party membership model is implemented. The client cannot use an arbitrary party ID to reserve seats.
- A private Realtime authorization helper is drafted, but the final `realtime.messages` policies still require review against the project's existing policy set and Realtime private-channel settings.

Important project-specific safeguard: the production project already uses the `private` schema for other services. The draft does not revoke schema-wide privileges or alter existing tables/functions; it only revokes direct access to the two new lobby tables.

Historical note: this SQL file is an early review draft and is not the source of truth for the deployed migration. The production migration `20261221172651_world_lobby_30_seat_auto_scaling` has since been applied. Do not re-run this draft against production; its RPC signatures predate the deployed session-token contract. Use the applied migration history and live schema as authoritative.

## Current implementation status

- Added `WorldLobbyContract.kt`: 30-seat constants, lobby-count calculation, movement payload validation, sequence reduction, and a 10 Hz client rate gate.
- Added `WorldLobbyContractTest.kt` cases for 30/31/60/150/300/500 scaling, movement validation, stale packets, rate limiting, and assignment-capacity validation.
- Added `WorldRealtimeClient.kt` as an isolated Realtime client factory using the current access token; token refresh integration is still pending.
- `WorldLobbyApi.kt` is integrated into `HomeScreen` and matches the deployed allocation, session-bound heartbeat/release, and membership-scoped profile RPCs.
- Added a non-deployable atomic allocator SQL draft under `supabase/drafts/`; it serializes per-region allocations with a transaction advisory lock and rejects unverified party IDs.
- Production schema, allocator RPCs, and Realtime authorization policies were deployed in migration `20261221172651_world_lobby_30_seat_auto_scaling`; Android world-screen integration is now present. Do not infer end-to-end readiness from schema presence alone.
- No Supabase development branch or additional paid compute resource has been created.

The server-side implementation is deployed and was inspected read-only. Android CI is the current verification gate; a two-account smoke test and 30/31-user concurrency test remain outstanding.


## Realtime authorization and movement payload review

A second non-deployable review artifact extends `supabase/drafts/world_lobby_30_seat_allocation.sql`:
- The production `realtime.messages` policy inventory was read-only checked and returned no existing policies at review time.
- Two narrowly scoped policies authorize SELECT and INSERT only for authenticated users whose active membership lease matches the exact `world:lobby:<uuid>` topic.
- Both Broadcast and Presence are covered; the private-channel dashboard setting remains a manual prerequisite and was not changed.
- Important correction: direct table revokes are scoped to the two newly added lobby tables. Existing grants on unrelated tables in the shared `private` schema are preserved.
- The policy uses Supabase's documented `realtime.topic()` helper and checks the message extension. Authorization is evaluated when joining/updating channel auth, not for every movement packet.

Android protocol contract:
- Added `WorldMovementPayload`, which carries only x/y/facing/sequence and has no sender identity field.
- Receivers must bind the payload to the authenticated Presence key via `bindToTrustedPresenceKey`; a client-supplied player ID is never trusted.
- Existing sequence reduction and 10 Hz rate limiting remain in place.
- Remote character interpolation and live HomeScreen rendering are still pending; no live multiplayer UI is claimed.

The SQL remains a draft only. No database policy or table has been applied, and no Realtime dashboard setting has been changed.


## Remote character rendering component (prepared)

- Added a sanitized `WorldRemotePlayer` snapshot model with nickname, bounded world coordinates, facing, sequence, and safe appearance fields. The model intentionally does not carry a private photo URI.
- Added a linear interpolation helper for smoothing remote movement snapshots.
- Added `WorldRemoteCharacter.kt`, a Compose component that renders another member with the existing `SharedCharacterAvatar` style and a nickname label.
- Unit tests cover remote snapshot validation and interpolation endpoints/midpoint.
- This rendering component is prepared but not yet wired to live Presence/Broadcast events. It must remain absent from the live scene until the server allocator and Realtime policies are deployed and a real authenticated channel session is established.


## Character nameplate and profile nickname

- The nickname shown above a world character is the user's editable profile display name (the existing `display_name` profile preference), not an independently generated lobby alias.
- Every character nameplate uses one shared layout: a level marker (for example, `Lv.35`) followed by the profile nickname, positioned above the avatar and moving with it.
- Remote snapshots include a positive integer `level` alongside the nickname. The server must populate that value from the authoritative character progression/profile record; clients must not accept a level supplied by another player as authoritative.
- The profile screen already has an explicit **서버에 저장하기** action. `CloudProfileApi.save` now trims the nickname to the existing 20-character limit, rejects a blank nickname, and reads the saved row back to verify that the server persisted the exact nickname before the UI reports success.
- The local world avatar and top-left world HUD already display the locally saved profile nickname and calculated level. Other users will not see live updates until authenticated lobby membership snapshots are wired.
- The server-backed nickname can be published from the existing `profiles.nickname` field after the member snapshot feed is safely implemented. Duplicate-name enforcement must only be claimed if the production database actually enforces it; the client-side length check alone does not establish uniqueness.


## Local world nameplate uses the real character level

- The world HomeScreen now loads completed assessment-stage count using the same `loadCompletedCharacterStageCount` helper as the character progression UI, plus `CharacterQuestProgressStore.totalXp`.
- The nameplate level is calculated with the shared `WorldLobbyContract.levelFor(totalXp)` rule, matching the existing progression formula (300 XP per level, no level cap).
- The local profile nickname continues to come from the editable `display_name` DataStore preference and updates reactively when that preference changes.
- The remote nameplate renderer accepts a level field and displays it, but server-backed nickname/level profile publication and authenticated live member snapshots remain pending. Do not treat client Broadcast fields as authoritative level data.


## Profile nickname cloud-save verification

- Updated `CloudProfileApi.save` so the explicit profile cloud-save action normalizes the nickname (trim + maximum 20 characters), refuses blank values, and performs a read-after-write check against the authenticated user's own `profiles.nickname`.
- The profile card reports success only after the server value matches the submitted nickname. This does not automatically publish a nickname to other lobby members; the authenticated Presence/member snapshot integration is still pending.
- Character level remains calculated from the app's current progress stores. Those stores are local-device data, so they are not yet a trusted server source for multiplayer nameplates.


## Server-authoritative progression security review

- Added `docs/world-character-progression-security-review.md` after read-only inspection of the current Supabase schema and grants.
- Existing `profiles.core_assessment_level` and `profiles.love_assessment_level` columns are not safe to treat as authoritative: authenticated users currently have both column-level and table-level INSERT/UPDATE grants, and the profile row RLS policy only enforces row ownership.
- A column-only revoke would not override the broader table-level grant. Any profile grant hardening must inventory all current profile write paths to avoid breaking profile editing/upserts.
- The current quest XP and assessment completion evidence are locally stored; a client-submitted XP total or level cannot be trusted.
- Recommended path: server-owned progression ledger, server-owned valid completion catalog, idempotent authenticated completion RPCs that verify canonical answer sets, and a membership-scoped read-only world snapshot. This remains a design only; no production database change has been made.


## 2026-12-22 production-state verification and adapter correction

A read-only inspection of the connected Supabase project confirmed that the server-side 30-seat allocator is already deployed under migration `20261221172651_world_lobby_30_seat_auto_scaling`:
- `private.world_lobbies` and `private.world_lobby_members` exist.
- The allocation, heartbeat, and release RPCs exist.
- Two `realtime.messages` policies named `world_lobby_member_read_realtime` and `world_lobby_member_write_realtime` are active.
- The deployed RPC contract is newer than the original Android draft: allocation returns `session_id`; heartbeat and release require `p_session_id`; a membership-scoped `world_lobby_profiles()` RPC returns safe profile display fields.
- Broadcast writes are constrained to the authenticated `player_id`, the current lobby topic, a valid per-session token, and an allowlist of world events. The Android client must therefore include its own authenticated player ID and session ID in outgoing Broadcast envelopes; it must never use another member's session ID.
- The existing server lease is 90 seconds. Client heartbeat should renew it well before expiry and release must be scoped to the locally held session ID.

The client adapter has been corrected to retain the returned session ID, pass it to heartbeat/release, and read member display data through the server RPC. The member profile parser intentionally discards session IDs returned for other members.

Important remaining work:
- `HomeScreen` now publishes movement and renders remote members through the isolated Realtime session.
- The deployed database policies and RPC definitions were confirmed through read-only inspection; no production SQL was executed during this verification.
- The Supabase dashboard private-channel setting and end-to-end authenticated Realtime joins still need verification.
- The server returns nickname and base avatar style; it does not yet return a server-authoritative character level or the full locally equipped outfit. Do not display a guessed remote level or private photo.
- The current deployment does not implement atomic friend-party seat reservations; party IDs are rejected by the allocator.


## 2026-12-22 Android Realtime wiring

- The world screen now requests a server seat after the local profile preferences are loaded, then opens the exact assigned private topic `world:lobby:<lobby UUID>` with the current access token.
- Presence tracks only a minimal online marker. It is not trusted for identity or profile data because a client controls its Presence payload and key.
- The initial roster and every Presence join/leave refresh come from the membership-scoped `world_lobby_profiles()` RPC. Remote identity, nickname, and base avatar style therefore come from server-authorized membership records; the local player is filtered out. The client never displays another member's private photo URI or a fabricated level; remote nameplates show the verified nickname only until a server-authoritative progression value is available.
- Player movement is sent through the authorized `player_move` Broadcast event with the current user's `player_id`, the locally held `session_id`, bounded world coordinates, facing, and a monotonic sequence. The server's INSERT policy verifies player identity and session membership.
- Movement is throttled to the existing 10 updates/second contract. The position remains transient; no movement RPC or per-packet database write was added.
- The client renews its 90-second seat lease every 25 seconds and attempts a session-scoped release when the HomeScreen coroutine is cancelled or the screen leaves composition.
- Local world coordinates are translated into a non-negative transport coordinate space before transmission, then mapped back when rendering remote characters.
- Android compilation and authenticated end-to-end Realtime tests are still required. The dashboard private-channel setting and a two-account smoke test remain deployment prerequisites. Do not claim live multiplayer is production-verified until those checks pass.


## Background lifecycle and initial position sync follow-up

- The client now debounces Presence changes before refreshing the server-authorized roster, avoiding a full profile RPC for every rapid join/leave event during a burst.
- Existing remote positions are retained across roster refreshes, and each active client sends a one-time `player_state` snapshot when a member joins so newcomers do not see every existing avatar at the spawn point.
- `player_state` and `player_move` use the same session-bound, authenticated Broadcast envelope. Movement remains capped at 10 updates/second; roster changes are debounced separately.
- The HomeScreen observes process foreground/background lifecycle. Entering background cancels the lobby session, untracks Presence, removes the private channel, and attempts to release the current seat; returning to foreground allocates a fresh seat and reconnects.
- Remote avatar movement uses a short Compose animation between Broadcast snapshots.
- The app's current AuthGate refreshes tokens during startup. Automatic mid-session access-token refresh and reconnect after a long-running token expiry remain outstanding and must be tested before long-duration production use.
