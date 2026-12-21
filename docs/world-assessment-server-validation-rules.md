# World assessment server validation rules

Status: design specification only; not deployed.
Date: 2026-12-21
Branch: `feature/multiplayer-world-lobby-30`

## 1. Scope and product rules

The five assessment tracks are:

| Track | Stable server key | Stage count |
|---|---|---:|
| CORE DNA | `love_dna` | 3 |
| Romantic NBTI | `romantic` | 3 |
| Friend NBTI | `friendship` | 3 |
| Workplace NBTI | `workplace` | 3 |
| Family NBTI | `family` | 3 |

There are 15 possible assessment-stage completion rewards in total. A stage completion is a progression event, not a paid entitlement.

Preserve the product access policy:
- Level 1 remains free for all five tracks, including taking the test and viewing the basic result.
- Level 2 and Level 3 detailed-result unlocks may use optional rewarded ads according to the existing product policy. Ad availability/failure must not erase answers, block progress, or change whether the validated assessment stage was completed.
- Once a detailed result is unlocked, rereading it remains free. Sharing results does not require an ad.
- A rewarded-ad unlock is an entitlement for detailed result presentation; it is not evidence of assessment completion and must never grant character XP.

## 2. Existing catalog facts verified in Android source

### CORE DNA

- Catalog key: `love_dna`.
- The rotation catalog currently asserts 384 unique question IDs.
- It has 16 dimensions, with 24 questions per dimension.
- Stage selection currently requests:
  - Stage 1: 1 per dimension = 16 answers.
  - Stage 2: 3 per dimension = 48 answers.
  - Stage 3: 8 per dimension = 128 answers.
- Numeric answers are currently 1..5.
- Stage selection excludes previously seen questions and currently refuses to start if there are not enough fresh facets/questions.

### Relationship NBTI

- Contexts: `ROMANTIC`, `FRIENDSHIP`, `WORKPLACE`, `FAMILY`.
- Each context currently has 192 unique prompts: 48 per axis across EI, SN, TF, JP.
- Stage selection currently requests:
  - Stage 1: 16 answers = 4 per axis.
  - Stage 2: 48 answers = 12 per axis.
  - Stage 3: 128 answers = 32 per axis.
- The progress store accepts numeric answers in the range 1..5.
- The local progress store also has `completedLevel` and `showResult` flags. These flags are client state and are not proof of completion.

These counts and rules must be pinned to a catalog version. If the question bank changes, issue a new version rather than silently changing the rules for an in-progress attempt.

## 3. Server-owned catalog and attempt protocol

The server should own a versioned catalog manifest. Each manifest entry includes:
- assessment key and stage number (1..3);
- catalog version and question-bank digest;
- exact allowed question IDs and their dimension/axis assignment;
- permitted answer range (currently integer 1..5);
- required answer count and per-dimension/per-axis distribution;
- completion and scoring algorithm version;
- XP reward value, stored server-side rather than supplied by the app.

Recommended protocol:

1. Authenticated client requests an attempt for a track and stage.
2. Server checks the user is eligible to start that stage, loads the server catalog version, and creates an attempt ID.
3. Server chooses or validates the question set against the catalog distribution and records the issued question IDs for that attempt. The response includes an opaque attempt ID and catalog version.
4. Client submits answers against the attempt ID. The server derives user identity from `auth.uid()`; it never accepts a client-supplied owner ID.
5. Server validates each answer:
   - attempt belongs to the authenticated user;
   - attempt is open and has not expired;
   - question ID was issued for this attempt and belongs to the pinned catalog version;
   - answer is an integer 1..5;
   - question has not already been answered, except an explicitly supported idempotent retry with the same value;
   - the submitted batch does not exceed the issued question set.
6. When all required questions are answered, server validates the required distribution and marks the attempt complete in one transaction.
7. Server inserts one completion receipt with a unique constraint on user + assessment key + stage + catalog version/reward version. Repeated completion calls return the existing receipt and do not grant XP again.
8. Server calculates XP and level from its own ledger. Client receives a read-only progression snapshot.

The client must never submit `completed=true`, an arbitrary question count, XP, level, or another user's ID as proof.

## 4. Completion and retry rules

- Incomplete attempts do not award completion XP.
- Network retry with the same answer and attempt ID is idempotent.
- Replacing an already accepted answer should be disallowed by default. If answer editing is a product requirement, retain an audit trail and only allow edits while the attempt is open.
- A completed attempt is immutable for progression purposes.
- A new attempt for an already rewarded stage may be allowed for re-taking/learning, but it must not create another reward receipt.
- Stage 2 eligibility requires a server completion receipt for Stage 1 in the same track. Stage 3 requires Stage 2. Apply this rule consistently even when a user has an old local `completedLevel` flag.
- Do not force users to repeat a completed stage merely because a rewarded ad failed or the detailed-result entitlement is absent.

## 5. Question rotation history is not completion evidence

The existing `assessment_question_history` table records `user_id`, `assessment_key`, `question_id`, and `seen_at`. It is useful for cross-device question rotation, but it does not store answers, bind questions to a particular attempt, or prove completion.

Keep the rotation-history purpose separate from the new attempt/answer ledger. Existing question history must not be interpreted as completed answers. Do not repurpose the table in a way that breaks its current no-repeat behavior.

## 6. XP and character level

- The existing local display rule is 100 XP per completed assessment stage and 300 total XP per character level.
- The server must own the reward value and award exactly once for each validated completion receipt.
- The server derives `total_xp = sum(ledger rewards)` and `level = floor(total_xp / 300) + 1`; there is no level cap.
- Quest XP must use a separate server-owned quest catalog and validated, idempotent quest-completion receipts. Local quest IDs and local XP remain provisional only.
- A rewarded-ad unlock never awards XP.
- World-lobby character snapshots read the server-derived level only after this system is deployed and validated.

## 7. Existing user migration and compatibility

- Preserve existing local assessment answers and progress; do not clear or rewrite them during rollout.
- Until a server-verified receipt exists, legacy local completion and XP may continue to appear on that same device as provisional legacy progress, but must not be published to other users as verified level.
- Do not silently convert client-local completion flags or XP into trusted server receipts.
- Design an explicit, user-visible reconciliation policy before migrating legacy progress. Any migration must be auditable and idempotent.
- During staged rollout, keep the existing assessment flow operational if the server ledger is unavailable; queue or retry safe answer submissions without losing local answers. Do not award server XP until the server confirms completion.

## 8. Security and privacy requirements

- Enable RLS on new user-owned attempt/answer/receipt tables.
- Use authenticated RPCs for state transitions; revoke execution from `anon` and grant only the intended authenticated role.
- Derive ownership from `auth.uid()` inside database functions. Do not trust user IDs, attempt owners, reward amounts, or completion flags from request bodies.
- Prefer narrowly scoped `SECURITY DEFINER` functions only when necessary, with a fixed safe `search_path`, explicit authorization checks, and minimal grants.
- Never expose raw answer rows or detailed assessment content to other players through world-lobby snapshots.
- World-lobby snapshots should expose only approved public character fields (nickname, safe avatar cosmetics, server-derived level, position, facing).
- Do not store private photo URIs in remote player payloads.
- Add rate limits, attempt expiry, payload size limits, and audit timestamps.
- Validate catalog version and question IDs server-side; client-side validation is UX only.

## 9. Acceptance tests before deployment

1. A user cannot submit an answer for another user's attempt.
2. An unknown or unissued question ID is rejected.
3. Answer values 0, 6, non-integers, and malformed values are rejected.
4. Missing answers or wrong per-axis/per-dimension distributions do not complete a stage.
5. Duplicate identical answer retries do not duplicate rows or XP.
6. Conflicting duplicate answers are rejected.
7. Stage 2/3 cannot be completed without the previous server receipt.
8. Concurrent completion calls produce exactly one receipt and one XP award.
9. Rewarded-ad failure does not erase answers or block a validated stage completion.
10. An ad unlock does not add XP.
11. Local-only forged completion flags and XP do not alter server progression.
12. A player snapshot exposes only the approved fields and server-derived level.
13. Legacy local progress remains intact through upgrade and is not silently trusted.
14. Question-bank version changes do not mutate the rules of existing attempts.

## 10. Current status

This document records the verified app catalog rules and proposed server contract only. No SQL migration has been created or applied, no production database objects or permissions were changed, and no paid Supabase resources were created. Android build/tests have not been run as part of this specification.
