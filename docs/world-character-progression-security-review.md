# World character progression: server-authority review

Status: design review only. No production SQL, grants, policies, or data have been changed.

## Findings from the current project database

Read-only inspection of the connected Supabase project found:

- `public.profiles` already has `core_assessment_level` and `love_assessment_level`, both integer columns constrained to 0..3.
- The columns are readable by authenticated users and currently have authenticated INSERT and UPDATE column privileges.
- More importantly, authenticated also has table-level INSERT and UPDATE privileges on `public.profiles`. A column-level REVOKE by itself would not neutralize a table-level grant; PostgreSQL privileges are additive.
- The profile RLS policy allows a member to update their own profile row. RLS ownership does not make individual fields server-authoritative.
- Existing profile triggers update timestamps and enforce other profile rules, but the inspected trigger inventory did not show a trigger that validates these assessment-level values against completed answers.
- The current Android character level is calculated locally from assessment stage count and local quest XP. `CharacterQuestProgressStore` stores quest XP, completed quest IDs, attributes, realm points, and answers in device SharedPreferences.
- `CoreDnaProgressStore` and relationship assessment progress are also local checkpoints. The inspected server schema includes assessment question history and relationship-sharing snapshots, but no canonical per-user quest XP ledger was found in the targeted schema inspection.

## Security conclusion

Do not use the existing profile assessment-level columns as the authoritative world-character level until their write path is hardened and the underlying completions are verifiable. Do not accept a client-supplied `level`, `totalXp`, or arbitrary completion count in a lobby Presence/Broadcast payload.

A simple `REVOKE UPDATE (core_assessment_level, love_assessment_level)` is not sufficient while authenticated retains table-level UPDATE. Reworking the broad profile grants could affect existing profile editing and upsert flows, so it needs a complete inventory of every profile write path and a separate reviewed migration. No such grant changes are included here.

## Recommended architecture

1. Keep the existing profile fields for their current matching/business use until a migration plan explicitly replaces them; do not silently repurpose them as world XP.
2. Add a dedicated server-owned character progression ledger/table in a non-exposed schema. It should store one row per user with validated completed-stage records, quest completion IDs, total XP, derived level, and an updated timestamp.
3. Give mobile clients read-only access to a minimal world-character snapshot through a narrowly scoped RPC/view that checks current lobby membership and returns only the nickname, safe avatar identifiers, and server-derived level.
4. Award progression only through authenticated server RPCs. Each completion must be idempotent (unique user + completion key), use a server-owned allowlist/catalog of valid stage and quest IDs, enforce completion requirements, and calculate XP on the server. Never accept XP totals or level numbers from the client.
5. Before enabling this, move assessment completion evidence to a server-verifiable format. For each assessment stage, the server must know the canonical question set and validate that all required answers exist and are within the allowed answer range. A client-only "completed" boolean is not proof.
6. Migrate or reconcile existing local progress carefully. Existing local XP may be shown as a provisional local level, but it must not be silently imported as trusted server XP. Consider an explicit one-time transition or restart policy and communicate it before release.
7. Only after RPCs and RLS are reviewed should the world lobby publish the server-derived level in its member snapshot. Movement Broadcast packets must never carry authoritative progression.

## Cost and rollout guardrails

- This is a design artifact only; it creates no Supabase branch, compute, table, function, policy, or migration.
- Keep development on the existing GitHub feature branch.
- Before production rollout: inspect every profile INSERT/UPDATE caller; design least-privilege grants; run Supabase security advisors; test RPC idempotency, replay, invalid IDs, incomplete answer sets, account deletion, and concurrent completion calls.
- No Android build or tests are claimed by this review.
