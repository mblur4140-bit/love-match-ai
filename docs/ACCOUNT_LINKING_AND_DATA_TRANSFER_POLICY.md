# Account Linking and Data Transfer Policy

Status: design specification only. No account-to-account merge endpoint or data-transfer migration is implemented by this document.

## 1. Separate the two flows

### Guest upgrade (supported flow)
- Keep the existing Supabase Auth user UUID.
- Add and verify an email, then set a password on that same user.
- Do not create a second Auth user and do not copy rows.
- Keep the pending-upgrade marker until the server confirms the verified email and password step.
- If the app closes or the network fails, resume against the same authenticated user.
- If the email already belongs to another account, stop and ask the user to sign in to that account; never merge based only on matching email text.

### Existing account to existing account (not implemented)
This is a separate, high-risk flow. It must prove control of both accounts. A client-supplied user UUID or email address is never proof of ownership.

## 2. Data classification and transfer policy

| Data area | Current storage / ownership | Default merge policy |
| --- | --- | --- |
| Profile | `public.profiles.id` is the Auth user UUID | Preview an allowlist only. Preserve destination values; fill only empty destination fields with explicit user approval. Never overwrite privacy, country, age, romantic-discovery, or message settings silently. Avatar object paths require a separate verified Storage copy. |
| Assessment question rotation | `public.assessment_question_history`, keyed by `user_id, assessment_key, question_id` | Safe candidate: union source question IDs into destination using conflict-ignore. Preserve original `seen_at` where possible; do not reset history. |
| Relationship assessment snapshots | `public.relationship_assessment_snapshots`, owned by a user but linked to a specific accepted `connection_id` | Do not transfer automatically. Connection IDs and peer identities belong to the original relationship. Re-link only after both parties validate a new connection. |
| Local in-progress NBTI checkpoint | Android SharedPreferences, namespaced by a hash of the Supabase JWT `sub` | Not server data. It remains under the source account namespace. A future device-side export/import may be offered only after both accounts are authenticated and the user previews the exact checkpoint. Never move it merely because emails match. |
| Coaching / cloud backup | `public.relationship_coaching_records.user_id`; read/write gated by active `cloud_backup` entitlement | Candidate only after target entitlement is independently verified. Preserve record IDs/timestamps and enforce target quota. Do not transfer entitlement or imply that backup access is included. |
| Points and point ledger | `point_wallets`, `point_transactions`, `rewarded_ad_events`, daily note usage | Never add balances or move reward events. Keep financial/reward history on its original account. Any exceptional correction requires a separately audited support process, not merge logic. |
| Notes / chat | `note_threads`, `notes`, sender and participant IDs | Never rewrite sender IDs, thread participants, message ownership, or point charges. Keep original conversations attached to the original account. No automatic merge. |
| Relationship network | `relationship_connections`, `relationship_result_shares`, `relationship_growth_entries`, invite codes | Never transfer or recreate automatically. Require both members' consent to establish a new connection and re-share selected content. Revoked/declined states must remain respected. |
| Professional report unlocks | `professional_report_unlocks`, scoped to user/report/context | Do not copy entitlements or unlocks by default. A future migration must preserve exact scope and verify the original grant; no broader unlock may result. |
| Referrals, attendance, subscriptions / entitlements | Server-owned reward, attribution, billing, and entitlement records | Do not transfer, combine, or re-award. Preserve source audit trail and require billing-provider verification for any entitlement decision. |
| Support, moderation, audit, push tokens | Private operational tables tied to a specific account/device | Never transfer to the destination. Re-register device tokens after sign-in; retain audit history under the original identity. |

## 3. Required server architecture before any account merge

1. A dedicated Supabase Edge Function accepts the source and destination access tokens over TLS.
2. Validate both tokens independently with Supabase Auth `getUser(token)`; reject identical users, expired sessions, anonymous/unsupported states, and mismatched projects.
3. Require a fresh re-authentication step for both accounts and an explicit confirmation screen showing source, destination, and every transferable category.
4. Use a server-side allowlist. Never accept arbitrary table names, row IDs, or SQL from the client.
5. Use service-role credentials only inside the Edge Function; never ship them in Android code or expose them in responses.
6. Use a one-time merge operation ID and database transaction/locking so retries are idempotent.
7. Write an immutable audit record with both user IDs, approved categories, row counts, outcome, and timestamp; do not log tokens or private message bodies.
8. Keep the source account intact until the user separately requests deletion. Do not silently delete it after a successful transfer.
9. Return per-category counts and any skipped/conflicting rows. On failure, roll back all transfer writes.
10. Add integration tests for ownership checks, retries, duplicate IDs, partial failures, quota limits, and cross-user access.

## 4. Launch-safe behavior until the merge feature exists

- Guest upgrade on the same Auth user remains the recommended path.
- If the desired email is already registered, explain that accounts are not automatically merged and provide a sign-in path to the existing account.
- Do not promise that local checkpoints, chats, points, relationship links, report unlocks, or purchases move between accounts.
- Provide a user-visible export/backup option only where its privacy and entitlement rules are already supported.

## 5. Acceptance criteria

- No transfer is possible with only one account's valid token.
- A retry cannot duplicate assessment history or create additional points/rewards.
- No chat sender, participant, relationship peer, or billing owner is rewritten.
- Destination profile preferences are never silently overwritten.
- The source account remains usable unless the user separately chooses account deletion.
- Every transferred category is previewed, explicitly approved, audited, and reported.

## 6. Preview endpoint implementation status

A preview-only Supabase Edge Function now exists at `supabase/functions/account-link-preview/index.ts`.

- Source account: supplied through the normal `Authorization: Bearer <source access token>` header.
- Destination account: supplied through `X-Destination-Authorization: Bearer <destination access token>`.
- The function independently validates both sessions against Supabase Auth. It does not accept user IDs or email addresses as proof of ownership.
- The destination must be a permanent account with a confirmed email. The source may be an anonymous guest account.
- It returns minimal account labels and counts for assessment-question history only. It does not return email addresses or question contents.
- It reports categories that are excluded from transfer.
- It is strictly read-only: it does not insert, update, delete, or move any data. Responses are marked `preview_only: true` and `transfer_performed: false`.
- To avoid unbounded reads, the preview currently refuses accounts with more than 5,000 question-history rows.

Deployment requires the Supabase project secrets `SUPABASE_URL`, `SUPABASE_ANON_KEY`, and `SUPABASE_SERVICE_ROLE_KEY` to be configured in the Edge Function environment, then deploy `account-link-preview`. The service-role key remains server-side.

**Not yet implemented:** Android UI to obtain both sessions and display this preview; fresh reauthentication UX; explicit user approval; transactional transfer of even the eligible question-history rows; idempotency/audit table; and integration tests against a Supabase project. Do not describe account merging as available until those steps are complete.
