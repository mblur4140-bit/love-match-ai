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

## Android RPC contract (client adapter prepared; server pending)

The cost-free Android branch now contains `WorldLobbyApi.kt`. It is deliberately not wired into `HomeScreen` until the server contract exists and has been reviewed. It uses the current authenticated `SupabaseConnection` token and the existing REST RPC pattern; it does not create a second auth/session system.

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

This SQL has not been executed. The production database has not been modified. It still requires CLI-generated migration packaging, SQL review, Supabase advisors, and a concurrency test before deployment.

## Current implementation status

- Added `WorldLobbyContract.kt`: 30-seat constants, lobby-count calculation, movement payload validation, sequence reduction, and a 10 Hz client rate gate.
- Added `WorldLobbyContractTest.kt` cases for 30/31/60/150/300/500 scaling, movement validation, stale packets, rate limiting, and assignment-capacity validation.
- Initial scaffold note: `WorldRealtimeClient.kt` was first added as an isolated factory. The later “Current implementation update” section records the subsequent channel/session wiring.
- Added `WorldLobbyApi.kt` as a prepared RPC adapter for allocate/heartbeat/release. It is not called by the live UI because the matching server RPCs do not exist yet.
- Added a non-deployable atomic allocator SQL draft under `supabase/drafts/`; it serializes per-region allocations with a transaction advisory lock and rejects unverified party IDs.
- At the time of this initial scaffold, no production schema or live UI behavior had changed. The later branch update wires the client UI, but production server activation remains pending.
- No Supabase development branch or additional paid compute resource has been created.

The production database must not be modified until the migration is generated through the required CLI workflow and its SQL has been reviewed. Android compilation and unit tests have not yet been run in this environment, so the new code remains unverified by a local build.


## Realtime authorization and movement payload review

A second non-deployable review artifact extends `supabase/drafts/world_lobby_30_seat_allocation.sql`:
- The production `realtime.messages` policy inventory was read-only checked and returned no existing policies at review time.
- Two narrowly scoped policies authorize SELECT and INSERT only for authenticated users whose active membership lease matches the exact `world:lobby:<uuid>` topic.
- Both Broadcast and Presence are covered; the private-channel dashboard setting remains a manual prerequisite and was not changed.
- Important correction: direct table revokes are scoped to the two newly added lobby tables. Existing grants on unrelated tables in the shared `private` schema are preserved.
- The policy uses Supabase's documented `realtime.topic()` helper and checks the message extension. Authorization is evaluated when joining/updating channel auth, not for every movement packet.

Android protocol update:
- The live Broadcast wire models include `player_id`; the draft INSERT policy verifies that it equals `auth.uid()` for each player state, movement, and leave event.
- Presence keys are unique per device session and are used only for online occupancy, not as an identity claim.
- Movement packets are rate-limited to 10 Hz and stale remote snapshots are removed after 75 seconds without a fresh packet.
- The existing Compose HomeScreen now renders remote Broadcast snapshots in the world scene; production activation is still blocked on the server migration and private-channel dashboard setting.

The SQL remains a draft only. No database policy or table has been applied, and no Realtime dashboard setting has been changed.


## Remote character rendering

- The live branch renders remote Broadcast snapshots inside the existing world scene using `SharedCharacterAvatar`, nickname, facing, and synchronized coordinates.
- Private photo URIs and locally equipped appearance details are not broadcast.
- Remote level is intentionally omitted from the live nameplate until an authoritative server-owned progression value exists; the current level/XP source is local-device data.
- The interpolation helper remains available for a later smoothing pass; current updates are rendered directly at the 10 Hz packet rate.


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
- The profile card reports success only after the server value matches the submitted nickname. The current realtime payload uses the local profile display-name preference; a server-authoritative member snapshot is still needed to prevent a modified client from spoofing another nickname.
- Character level remains calculated from the app's current progress stores. Those stores are local-device data, so they are not yet a trusted server source for multiplayer nameplates.


## Server-authoritative progression security review

- Added `docs/world-character-progression-security-review.md` after read-only inspection of the current Supabase schema and grants.
- Existing `profiles.core_assessment_level` and `profiles.love_assessment_level` columns are not safe to treat as authoritative: authenticated users currently have both column-level and table-level INSERT/UPDATE grants, and the profile row RLS policy only enforces row ownership.
- A column-only revoke would not override the broader table-level grant. Any profile grant hardening must inventory all current profile write paths to avoid breaking profile editing/upserts.
- The current quest XP and assessment completion evidence are locally stored; a client-submitted XP total or level cannot be trusted.
- Recommended path: server-owned progression ledger, server-owned valid completion catalog, idempotent authenticated completion RPCs that verify canonical answer sets, and a membership-scoped read-only world snapshot. This remains a design only; no production database change has been made.


## Current implementation update — Realtime client wired on `feat/world-realtime-sync`

- The live `HomeScreen` now attempts the server allocator after authentication, joins the assigned private `world:lobby:<uuid>` channel, and tracks a per-device Presence key.
- Local movement is sent through the `player_move` Broadcast event, throttled to at most 10 packets/second. `player_state` is announced on entry and periodically; `player_leave` is sent on normal exit.
- Remote characters are rendered in the existing world scene, with at most 29 remote avatars plus the local avatar (30 total). The old friend-visitor strip is used only while the realtime lobby is not connected.
- Presence is used for live occupancy count. Remote snapshots are expired locally after 75 seconds without a fresh packet, covering abrupt disconnects when a leave event cannot be sent.
- Broadcast payloads carry the sender's `player_id`; the draft INSERT policy checks it against `auth.uid()`. Receivers therefore do not trust an arbitrary player identity supplied by another client.
- Movement coordinates are signed around the map origin (`-10,000..10,000`) to match the existing Compose world coordinates. Movement packets are never sent to a Postgres table or RPC.
- Remote character level is deliberately not shown yet. Current progression is stored locally and is not a server-authoritative value; displaying a client-reported level as real would be misleading. Server-owned progression/member snapshots remain a separate required task.

## Activation gate — not yet live in production

- The Android client is wired to call `allocate_world_lobby`, `heartbeat_world_lobby`, and `release_world_lobby`, but these RPCs and their tables/policies remain in the non-deployable SQL draft.
- The production schema and Realtime policies have not been changed. The Realtime dashboard's **Allow public access** setting has not been changed either.
- Consequently, the client currently retries allocation and falls back to the existing non-realtime visitor display until the reviewed server migration is generated, checked, and deployed and private-channel access is enabled.
- No 30-user concurrency/load test or Android build has been completed for this branch. Do not describe the feature as production-active or the APK as verified.
