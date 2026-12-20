# LOVE MATCH AI — Five-Reviewer Quality Review

This review is an evidence-based engineering log. Scores are provisional and apply only to the scope explicitly reviewed; they are not a claim that the whole app has passed a complete release audit.

## Five reviewer roles and scoring rubric

Each reviewer scores relevant items from 0–100 and records evidence, risk, corrective action, verification, and a re-score.

1. **UX & visual design** — clarity, accessibility, navigation, consistency, emotional tone, and recovery feedback.
2. **Product & service design** — user value, feature coherence, fairness of free/paid boundaries, and completion of key journeys.
3. **Engineering & reliability** — correctness, lifecycle handling, persistence, performance, compatibility, and automated tests.
4. **Security & privacy** — authentication boundaries, least privilege, local/cloud data separation, RLS, entitlement enforcement, and deletion.
5. **Release & operations** — Google Play readiness, policy compliance, observability, support, localization, and operational controls.

## Review 01 — CORE DNA assessment recovery

**Scope:** CORE DNA question answers, in-progress checkpoint, and completed report recovery after the app is closed and reopened.

### Baseline findings

| Reviewer | Provisional score | Evidence and concern |
|---|---:|---|
| UX & visual design | 75/100 | The assessment has a clear question flow and progress feedback, but there was no durable recovery path after a full app restart. |
| Product & service design | 70/100 | The question-history feature prevents repeat questions, but question history is not the same as retaining the user's answers and report. |
| Engineering & reliability | 55/100 | Answers and report state were held in Compose state/rememberSaveable; that is not a durable app-owned recovery store. |
| Security & privacy | 85/100 | Existing cloud-backup entitlement is checked by a private backend function and RLS policies. The new recovery path must remain local and must not bypass that gate. |
| Release & operations | 60/100 | Full-restart recovery was not yet verified by an automated test or a device acceptance test. |

**Baseline average: 69/100 (provisional, limited to this assessment-recovery scope).**

### Corrective action

- Add an account-scoped private on-device checkpoint for question IDs, numeric answers, depth, completion state, and current question.
- Restore the checkpoint before writing state back, preventing the initial empty UI state from overwriting saved progress.
- Rebuild the report from locally retained answers when the user returns.
- Encrypt the local checkpoint with an AES-256-GCM key protected by Android Keystore.
- Perform checkpoint reads, encryption, and writes on the IO dispatcher to avoid blocking the Compose main thread.
- Show a concise in-app notice when an interrupted assessment or completed report has been restored.
- Keep this feature strictly on-device. Do not send answers or full reports to Supabase.
- Keep cloud backup separate and available only through the existing verified paid-entitlement path.

### Verification required

- Android unit tests and debug APK build must pass.
- Manual device checks must cover: app force-stop/reopen mid-test, reopening a completed report, account switching, and sign-out/sign-in.
- A future dedicated test should verify that a user's local checkpoint is never displayed under a different authenticated account.
- This review does not certify the entire app or Google Play release readiness.

## Review status

- [x] Baseline risk identified from source inspection.
- [x] Local account-scoped recovery implementation added on a review branch.
- [x] Initial local-recovery implementation passed relationship-engine tests and debug APK build.
- [x] Added an in-app restoration notice for resumed assessments and restored reports.
- [x] Added AES-256-GCM encryption for the local checkpoint using Android Keystore.
- [x] Moved encrypted checkpoint reads and writes off the main thread.
- [ ] Automated build and tests for the latest UX, encryption, and IO-dispatcher changes.
- [ ] Manual device lifecycle, Keystore, and account-switch verification.
- [ ] Re-score all five reviewers after verification.


## 2026-12-20 · Professional report visual hierarchy

- UX review: the unlocked detailed report previously rendered findings, evidence, and practical guidance as one continuous text sequence. Long reports were difficult to scan.
- Change: each report section is now a distinct rounded surface with a numbered heading; evidence and practical guidance use separate softly tinted panels; conversation prompts and weekly practices use consistent numbered/marked rows. Locked sections use compact numbered rows.
- Content is unchanged: this is a presentation-only change and does not alter scores, report generation, reward rules, or unlock persistence.
- Automated verification for this commit: pending.


## 2026-12-20 · Assessment interaction polish

- UX review: the five-point answer scale relied on small radio controls, which made the primary interaction visually weak and less comfortable to tap.
- Change: each answer is now a larger rounded selectable tile with a clear selected state, rose-tinted background, and consistent spacing. The instruction emphasizes that there are no right or wrong answers.
- Progress feedback now reflects the number of answered questions rather than only the current question index.
- Assessment scoring, question order, saved answers, and unlock policy are unchanged.
- Automated verification for this commit: pending.


## 2026-12-20 · Guest-session recovery and durable checkpoint write

- Engineering review: guest access is implemented as a Supabase anonymous-auth session, not a tokenless local mode. Its JWT carries a user subject, so the same account-scoped local checkpoint key can be used for guest and email-authenticated sessions without storing an email address.
- Reliability change: checkpoint writes now use synchronous SharedPreferences `commit()` from the existing IO dispatcher and return the write result, rather than scheduling an asynchronous `apply()` write. This reduces the risk that the most recent answer is lost when the process is terminated immediately after a save.
- UX/privacy change: the guest entry disclosure now explicitly says that signing out or starting a new guest session can make the previous guest checkpoint inaccessible, in addition to app deletion, data clearing, or device changes.
- Limitation: guest-to-member account conversion/migration is not implemented. No claim is made that a guest checkpoint survives a new anonymous identity or device transfer.
- Verification: latest-branch automated build and tests are pending; device checks for force-stop/reopen and guest sign-out/new-guest behavior remain pending.


## 2026-12-20 · Relationship NBTI local checkpoint privacy

- Security review: relationship NBTI checkpoints previously stored numeric answers as plaintext JSON in private app preferences. App-private storage limits exposure but does not provide at-rest encryption.
- Change: relationship NBTI checkpoints now use AES-256-GCM with a separate Android Keystore key alias, a fresh IV per encryption, and the same hashed JWT-subject account namespace. Reads, encryption, and durable writes run on `Dispatchers.IO`; writes use `commit()` and return the persistence result.
- Compatibility: existing plaintext checkpoints are parsed once and migrated to encrypted storage on successful read, so this change does not intentionally discard already-saved NBTI progress. Migration only accepts the legacy `questionIds` payload shape, preventing an undecryptable AES envelope from being mistaken for plaintext and overwritten.
- Validation: malformed/invalid answer values are excluded, and answers are retained only for question IDs in the saved checkpoint.
- Verification: latest Android build and tests pending; manual migration, Keystore-loss, and account-isolation checks remain required.


## 2026-12-20 · Guest-to-member account continuity

- Product/engineering decision: do not create a second account and copy data for the standard guest-to-email conversion. Supabase anonymous users are permanent auth user records with a stable UUID; converting in place keeps the same `auth.uid()`, so account-scoped CORE DNA and relationship NBTI local checkpoints, question-history namespaces, and user-owned backend rows remain attached to the same identity.
- Implementation: the app detects Supabase JWT `is_anonymous`. A guest can link an email to the current user through the Auth user-update endpoint. The app stores a pending email locally and asks the user to verify it. After verification, the app refreshes the session, detects the non-anonymous claim, and offers a separate password setup step. This follows Supabase's documented email-first, verify-first, password-second flow.
- Safety: no guest data is deleted or copied during conversion. If the email is already registered to another account, linking fails rather than silently switching identities or overwriting existing member data; merging into an existing account remains a separate, explicitly designed migration workflow.
- Project prerequisite: email identity linking does not require Supabase manual linking; that setting is required for OAuth identity linking, which is outside this email/password path.
- Limitation: OAuth/social identity linking is not included in this email/password conversion path.
- Verification: code is committed to the development branch; latest CI and live Supabase project configuration are pending. End-to-end checks must cover email already in use, verification-required flow, password setup after verification, and preservation of the same user UUID and all assessment records.


## 2026-12-20 · CORE DNA welcome screen visual hierarchy

- UX & visual design review: the assessment introduction was plain text and did not establish a distinctive, welcoming entry point for the product.
- Change: the welcome area is now a rounded pastel-gradient hero card with a compact LOVE DNA label, clearer headline, warmer explanatory copy, and a concise note about the 384-question pool and repeat-avoidance behavior.
- Product review: the wording explains what users will explore without presenting the assessment as a clinical diagnosis or promising a guaranteed outcome.
- Scope: presentation and copy only; question selection, answer values, scoring, progress persistence, and unlock rules are unchanged.
- Automated verification for commit `9f3738b`: pending. Manual device visual review: pending.



## 2026-12-20 · Latest branch CI verification

- Verified commit: `5137af44f248e990f0ddf51a270ef6262a64f109` (guest-to-member flow and final UI copy).
- GitHub Actions run: `50637537517`.
- Result: relationship engine tests passed; Android debug APK build passed; APK artifact upload passed.
- Scope: this confirms the workflow's automated test/build steps only. It does not verify live Supabase email-confirmation configuration, real email delivery, Android device lifecycle behavior, Keystore recovery, account switching, or Google Play policy readiness.
- Remaining acceptance checks: test email already registered, confirmation enabled and disabled, password setup after verification, same Supabase user UUID before/after conversion, preserved CORE DNA and Relationship NBTI records, and isolation after changing accounts.
- Five-reviewer scores remain provisional until the outstanding device and live-backend checks are completed.


## 2026-12-20 · Existing-email conflict safety

- UX correction: removed an incorrect instruction that email conversion requires Supabase manual identity linking. The current email/password flow uses the authenticated user's update endpoint; the manual-linking setting is relevant to OAuth identity linking, not this email flow.
- Error handling: when Supabase reports an already-registered email conflict (HTTP 422 / recognized duplicate-email response), the app now gives a clear Korean explanation and tells the user to keep the current guest session. It does not sign out, create another account, or attempt an automatic merge.
- Data-safety decision: an existing member account and a guest account have different Supabase UUIDs and different local encryption namespaces. A safe merge cannot be implemented by simply changing a token or copying client-supplied rows.
- Required future merge design before implementation:
  1. Require the user to authenticate explicitly to the existing member account while retaining a recoverable guest-session checkpoint.
  2. Export only the guest-owned records that the user has consented to merge; validate each record's schema and ownership on the server.
  3. Merge server records through a narrowly scoped authenticated RPC/transaction that derives both identities from verified server-side state, enforces RLS/ownership, and rejects cross-user IDs supplied by the client.
  4. For local encrypted checkpoints, decrypt only while the guest Keystore key is available, then re-encrypt under the member namespace; never upload raw Keystore keys or plaintext assessment answers to logs.
  5. Verify counts, record IDs, and successful reads under the destination account before marking migration complete. Retain the guest copy until explicit success; provide rollback/retry behavior for partial failures.
  6. Do not merge purchases, paid entitlements, age-verification data, blocks/reports, or security-sensitive account state automatically; each needs an explicit server-side policy.
- Current limitation: duplicate-email migration remains unsupported. The safest behavior is to preserve the active guest session and clearly explain the limitation.
- Verification: automated build/test for commit `696e6ef` pending; live duplicate-email behavior and device tests remain pending.


## 2026-12-20 · Account-switch and sign-out isolation review

- Found a state-isolation edge case during source review: pending guest email-upgrade UI state could remain in Compose memory after a sign-out and a different account sign-in, even though the persisted pending owner ID was cleared.
- Fixed `storeSession`: when the incoming JWT subject differs from the pending guest owner UUID, clear the pending email, owner UUID, dialog inputs, and open dialog in memory as well as DataStore.
- Fixed `signOut`: clear the pending conversion email/owner keys and their in-memory UI state together with the active access/refresh tokens. This prevents a later account from seeing or acting on the previous guest's pending conversion flow.
- Reset the one-session completion flag when a new session is stored or the current session signs out.
- Scope: this isolates pending conversion UI metadata. It does not erase encrypted local assessment files, migrate guest data, or guarantee recovery after guest sign-out; the guest disclosure still warns that records may become inaccessible after sign-out/new guest session.
- Validation: source-level review completed; automated CI for the new commit pending. Manual multi-account/device testing remains required.


## 2026-12-20 · Guest disclosure consistency

- Found outdated guest-entry disclosure saying account conversion was not yet available, although the email-link conversion flow is now implemented.
- Updated the guest-entry copy to explain the current preservation path: link an email and complete member conversion before signing out.
- Explicitly warns that guest records may become inaccessible after sign-out, starting a new guest session, app deletion, app-data clearing, or device change.
- Explains that an already-registered email cannot currently be merged and tells the user to retain the active guest session rather than signing out.
- Validation: source review completed; CI pending for commit `0d62ae5`. Actual behavior remains subject to live Supabase and device testing.


## 2026-12-20 · Guest sign-out confirmation

- Added a confirmation dialog before sign-out.
- For anonymous/guest sessions, the dialog explicitly warns that assessment records are tied to the current guest session and may become inaccessible after sign-out.
- The dialog recommends cancelling and completing email conversion first if the user wants to preserve access to their records.
- Regular member sign-out uses a concise confirmation.
- This is a preventive UX safeguard, not a backup or data migration feature. It does not guarantee recovery after sign-out.
- Validation: CI pending for commit `1bcef32`; manual Android device testing required.


## 2026-12-20 · Relationship NBTI account-switch isolation

- Source review found that the relationship NBTI restore effect was keyed only by relationship type and level, not by the authenticated account token. If the active account changed while the screen remained composed, the previous account's in-memory answers/questions could remain visible and could be saved under the new account namespace.
- Updated the restore effect to run on account-token changes, clear prior account's relationship answers and transient partner-comparison state, and load the checkpoint for the new account.
- Added an account-specific restore gate: the save effect is allowed only after the matching account token has completed its restore attempt. This prevents a stale in-memory checkpoint from being written to the new account before its own data is loaded.
- Scope: this protects in-memory relationship NBTI screen state and local encrypted checkpoint routing. It does not merge accounts or provide cloud backup.
- Verification: source change committed; CI pending. Manual device test must keep the relationship screen open while switching from account A to account B, confirm A's answers disappear, confirm B's checkpoint loads (or a fresh test starts), then switch back and confirm A's checkpoint remains intact.


## 2026-12-20 · Home screen visual consistency pass

- Reviewed the Korean-launch home screen against the shared LOVE MATCH AI design system.
- Replaced scattered one-off home-screen text, surface, border, and feature-card tint colors with centralized `LoveUi` semantic tokens where the screen uses those roles.
- Preserved the existing information architecture and feature visibility rules: relationship network remains the primary relationship entry, and romantic discovery remains conditional on its feature flag and user setting.
- This is a consistency refinement, not a complete redesign or accessibility sign-off. Typography, contrast, font scaling, small-screen layout, and actual-device visual QA remain to be tested.
- Verification: source updated; CI pending.


## 2026-12-20 · Primary navigation simplification

- Reviewer finding: the bottom navigation contained six always-visible destinations and could grow to eight when premium and admin entries were enabled. This is crowded on narrow phones and gives secondary destinations the same visual priority as the four main app areas.
- Reduced the persistent bottom navigation to four primary destinations: Home, Self-discovery, Relationship network, and My profile.
- Added a grouped “도움과 서비스” section inside My profile for Customer Support and Announcements, with Premium and Admin entries shown only when their existing availability/authorization flags are true.
- Kept the underlying destination IDs and route handling intact; this is a navigation presentation change, not a permission change. Admin screen access remains guarded by `isAdmin` in the destination dispatcher.
- Verification: source change committed; CI pending. Manual narrow-screen and premium/admin visibility checks remain required.


## 2026-12-20 · Profile information hierarchy refinement

- Standardized the profile page's opening heading with the shared `LoveScreenHeading` component so the eyebrow, title, and supporting description follow the same typographic hierarchy as other feature areas.
- Moved the secondary “도움과 서비스” shortcuts below the personal content (growth level, wallet, LOVE DNA, coaching, inbox, and profile settings). This keeps the page's primary purpose—personal insight and account settings—above support and administrative destinations.
- Preserved feature visibility and admin gating for Premium/Admin shortcuts.
- Verification: source updated; CI pending. Visual review with large font settings and narrow devices remains required.


## 2026-12-20 · Profile card surface consistency

- Replaced remaining pure-white profile cards with the shared `LoveUi.Surface` semantic surface and added the shared outline border where the profile content cards previously lacked a consistent edge.
- Strengthened the LOVE DNA card heading and aligned the relationship-coaching heading scale with the profile hierarchy.
- No account, assessment, wallet, or matching behavior changed.
- Verification: source and review log updated; latest CI pending. Earlier intermediate navigation build reported missing callback arguments on a fallback profile route; that route was corrected in a subsequent commit. The newest head must pass before considering this change verified.


## 2026-12-20 · Home brand emblem refinement

- Replaced the two loosely placed hero decorations with one compact, softly surfaced heart-and-star emblem. This makes the first-screen brand mark feel intentional while preserving the existing pastel palette and content.
- Reduced the hero text column slightly to reserve breathing room for the emblem on narrow devices.
- No navigation, feature-flag, account, or assessment behavior changed.
- Verification: source and review log updated; CI for this exact commit is pending. Narrow-device visual inspection still requires a real emulator/device pass.


## 2026-12-20 · Assessment and report palette alignment

- Replaced one-off pastel and text colors in the CORE DNA assessment, question, and report surfaces with the shared `LoveUi` semantic palette.
- Kept the existing question controls, progress behavior, report content, and unlock behavior unchanged; this is a presentation-only consistency pass.
- Source inspection confirms the five answer choices remain equal-weight flexible-width controls inside the question card. Actual narrow-device rendering still needs emulator/device verification.
- Verification: latest earlier workflow for commit `4da5f35` passed relationship engine tests, debug APK build, and artifact upload. Workflow for the newest changes is pending; no claim of verification for this commit until its own CI passes.


## 2026-12-20 · Compatibility and relationship comparison palette alignment

- Replaced scattered one-off pastel, neutral, and text colors across the compatibility and relationship comparison screen with the shared `LoveUi` semantic tokens.
- Kept compatibility calculations, similarity interpretation, consent wording, safety controls, navigation, and report content unchanged.
- This is a presentation consistency pass; actual device-level narrow-screen visual review remains outstanding.
- Verification: previous completed workflow on `729e2fa` passed; CI for the new source commit and following review-log commit is pending.


## 2026-12-20 · Companion character brand palette

- Aligned the paired illustrated companion characters' hair, clothing, eyes, blush, and smile accents with the shared `LoveUi` brand palette.
- Preserved the warm skin-tone illustration, character layout, profile avatar choices, and all profile behavior.
- This is a small visual consistency pass; it does not create a new character asset system or claim device-level visual approval.
- Verification: prior CI for source commit `20f7f94` passed; CI for the compatibility and character changes is still running.


## 2026-12-20 · Profile character picker readability

- Reflowed the eight existing profile avatar choices from four narrow columns to two wider columns so emoji and Korean style labels have more room on compact phones.
- Increased avatar and label legibility while keeping the original option order, gender-specific choices, saved 0–7 style indices, photo picker, and persistence keys unchanged.
- Aligned the profile container with the shared `LoveUi.Surface` token.
- No device screenshot test has been performed; narrow-screen rendering still requires visual QA.
- Verification: CI for this source commit is pending.


## 2026-12-20 · Relationship network visual consistency

- Replaced relationship-network panel one-off lavender, blue, rose, white, and muted text colors with shared `LoveUi` semantic palette tokens.
- Kept relationship invite/request, accept/reject, revoke, result-sharing consent, private snapshots, and growth-record behavior unchanged.
- Confirmed the home relationship-network entry remains available independently of the romantic-discovery feature flag; romantic member discovery remains separately gated.
- No server policy, database RPC, sharing permission, or relationship scoring behavior changed.
- Device-level narrow-screen visual QA and CI for this source change remain pending.


## 2026-12-20 · Professional report palette consistency

- Replaced remaining report-card local rose, lavender, white, outline, and muted text colors with the shared `LoveUi` semantic tokens.
- Preserved report content, report fingerprinting, server-side rewarded-ad verification, unlock persistence, and free core-report access behavior.
- Source inspection confirms the unlock path continues polling the server for the server-verified entitlement before displaying paid-depth sections; a client reward callback alone does not unlock content.
- CI for this change and device-level typography/contrast review remain pending.


## 2026-12-20 · Individual report interpretation wording

- Changed the individual CORE DNA summary heading from a month-priority claim to “더 살펴볼 응답 경향”. The ranking is based on distance from the midpoint, not a user-stated priority or objective importance.
- Changed individual summary labels from “강점” and “연습할 부분” to “두드러진 응답 경향” and “더 살펴볼 필요”. This avoids presenting a strong preference as inherently good or a potential need as a proven weakness.
- Clarified the evidence text: the selected items are candidates for reflection, not rankings of ability, worth, or importance. Practical guidance now invites checking both when a need matters and when it does not.
- Pair-report labels remain unchanged because their strongest-alignment and discussion areas are derived from the pair comparison.
- Report content semantics were reviewed by source inspection; automated CI for these commits is pending. No device usability study has been performed.


## 2026-12-20 · Report reading guidance and regression coverage

- Added a compact three-step reading guide to the free professional report overview: understand the response tendency, check the evidence and response coverage, then try only the practical suggestions that fit real life.
- The guide reinforces that results are self-reflection prompts rather than instructions or fixed labels. It appears before summary bullets so first-time readers have a clear interpretation path.
- Updated the CORE DNA report test to assert the revised evidence-aligned “더 살펴볼 응답 경향” section title. This closes a stale assertion left behind by the earlier wording refinement.
- No scoring, report fingerprint, entitlement, rewarded-ad, or saved-answer logic changed. Automated CI for this revision is pending; no device usability test has been claimed.


## 2026-12-20 · Long-form report readability pass

- Increased body copy in report evidence, practical guidance, conversation prompts, weekly practice, and summary lists to a more readable 13sp/22sp rhythm where those shared text styles were used.
- Raised small supporting labels and notices to 12sp/19sp where applicable, while preserving the visual hierarchy of section headings and numbered markers.
- This is a presentation-only adjustment: report wording, scores, evidence calculations, report fingerprints, ad unlock checks, and saved data are unchanged.
- No device font-scaling or accessibility audit has been performed yet; CI remains the automated verification source.


## 2026-12-20 · Shared report state typography consistency

- The shared professional-report component renders CORE DNA and the four relationship-context reports, so one visual correction applies consistently across all five assessment experiences.
- Locked section titles now use the same readable body scale as the report content; lock-state labels are clearer, and the report limitations notice is no longer rendered at 10sp.
- The change is presentation-only. Unlock entitlement checks, rewarded-ad flow, report data, report keys, and persisted progress are unchanged.
- Automated CI is still running for the preceding report-reading and typography commits; this latest consistency commit also requires its own CI result. No physical-device visual check has been performed.


## 2026-12-20 · CORE DNA interrupted-test resume correction

- Review found that a process could be stopped after an answer was selected but before the user pressed Next. The saved question pointer could then reopen that already answered item after restoration, even though the answer itself was preserved.
- Added a pure resume-index helper: keep the saved position if it is unanswered; otherwise move to the first unanswered question. If all questions are answered, preserve the bounded saved position so the existing completion/report flow remains unchanged.
- Added unit coverage for preferred unanswered position, answered saved position, all-answered state, empty question list, and out-of-range saved index.
- CORE DNA answers remain encrypted local-only checkpoints; no cloud backup, account identity, assessment scoring, or question selection policy changed.
- CI for the latest source/test commits is pending. This is code-level review; device interruption testing has not yet been performed.


## 2026-12-20 · Relationship NBTI cumulative level recovery

- Review found that NBTI completion state was loaded only from the currently selected level's checkpoint, while each level has a separate local storage key. As a result, switching/restarting at another level could lose the cumulative unlock state used to enable the next level.
- Restoration now reads the three encrypted local level checkpoints and derives the consecutively completed level count. A level counts only when its question IDs are unique and match the expected count, every answer is present and within 1–5, and the result state was explicitly shown.
- Added unit tests for consecutive completion, gaps, incomplete answers, unshown results, duplicate IDs, missing answers, and invalid answer values.
- Checkpoints remain AES-GCM encrypted and local-only. No cloud backup or account entitlement behavior changed.
- CI for the latest code/test commits is pending; device-level interruption and level-switch tests remain to be performed.


## 2026-12-20 · CORE DNA checkpoint integrity and report restoration

- Review found that a saved report flag could be restored whenever question IDs remained valid, even if the checkpoint did not contain the full expected question set or every answer. This could expose a partial report after interrupted/corrupt restoration.
- Added checkpoint validation against the selected depth (16 / 48 / 128 questions), unique question IDs, answer ownership, answer scale 1–5, and started state.
- The report view is now restored only when every selected question has a saved valid answer. Valid partial checkpoints still resume at the next unanswered question.
- Added unit tests for valid partial/full checkpoints, wrong question counts, duplicate IDs, invalid depth, unknown answer IDs, invalid answer scale, and unstarted state.
- Account scoping remains based on JWT subject UUID, so same-user guest-to-member conversion retains the local namespace; switching to a different subject loads a different namespace. This is a source-level design check, not a live authentication integration test.
- Latest CI and device validation are pending.


## Local profile data isolation between accounts

- Five-reviewer finding: the encrypted assessment checkpoints were account-scoped, but the local profile DataStore used fixed preference keys. On a shared device, a second signed-in account could therefore read the previous account's locally cached nickname, introduction, avatar selection, interests, visibility, and message/match preferences.
- Change: derive a stable, non-reversible 128-bit SHA-256 prefix from the authenticated Supabase user UUID and include it in every local profile preference key. The raw UUID is not written into preference names. Guest-to-permanent conversion retains the same UUID and therefore the same local profile namespace; switching to another account resolves a different namespace.
- Scope: local profile cache only. Server profile ownership and server-side profile synchronization remain governed by Supabase auth/RLS. No automatic migration of legacy unscoped preferences is performed because their original account owner cannot be proven safely.
- Verification: source change committed; CI and shared-device manual checks are pending. Test scenarios: account A saves profile preferences, signs out, account B opens profile and sees only B's values/defaults; A signs back in and sees A's values; guest A links email and retains the same values.
- Reviewer note: account isolation is improved in code, but this is not a claim that device-level QA or the entire account lifecycle has passed.


- Follow-up safeguard: account deletion now removes only the active account's scoped local profile keys instead of clearing the entire shared profile DataStore, so deleting account B cannot erase locally cached preferences belonging to account A.
- Follow-up source commits: account-key scoping `d17b34c`; explicit Preferences import `0439f28`; account-only cleanup `bc73e82` / `41dcf23`. CI is required to confirm the final source state.


## Wallet and inbox account-switch presentation isolation

- Finding: wallet balance and rewarded-ad objects, inbox threads, selected conversation, and blocked-member UI were held in Compose state. Requests were authenticated with the supplied session, but the UI did not explicitly clear those account-specific values at the start of an account change.
- Change: wallet state (member ID, balance, ad instance, ad-loading/reward-pending flags) is reset before loading the next authenticated account. Inbox threads, selected thread, blocked members, blocked-list visibility/status, and loaded state are cleared before fetching the next account's inbox.
- Server ownership: wallet and inbox data continue to be retrieved through authenticated Supabase RPCs; this UI change does not replace or weaken server-side authorization.
- Verification: source commits `085ad17` (wallet) and `de8fe84` (inbox). Latest CI and account-switch manual testing remain pending. Test plan: switch A→B and verify no A balance, ad state, thread, selected conversation, or blocked-member entry flashes or remains in B's UI; switch B→A and verify A's server data reloads.


- CI correction: the first profile-key implementation attempted to call the file-private `SupabaseAuth` object from `MainActivity.kt`, and CI correctly rejected the visibility violation. Replaced that cross-file call with local JWT subject extraction using Android's URL-safe Base64 decoder and JSON parsing. The raw subject remains transient and only its SHA-256-derived prefix is used in preference keys. Corrective source commit: `972a1d3`. The corrected source still requires a fresh CI result.


## In-flight note-send account-switch callback guard

- Finding: a note or reply request already sent with account A's valid session may complete after the UI switches to account B. The server correctly attributes the request to A, but the old coroutine could still update the currently visible UI with A's success, wallet, or inbox state.
- Change: both the new-note composer and reply dialog capture the request's account token. They compare it with the latest active account token after the network call and stop account-specific UI updates if the account changed. The server request remains authenticated with the original token and is not silently reissued as the new account.
- Idempotency: the existing server `send_note` RPC enforces uniqueness on sender ID plus idempotency key and returns the original note on retry, preventing a repeated request from charging twice. Rewarded-ad SSV also uses unique transaction IDs and replay checks.
- Verification: source commits `da952af` (reply) and `e24d6b5` (new-note composer). CI and manual A→B in-flight send testing are pending.


## Relationship network account-switch isolation and share-permission audit

- Finding: relationship-network lists and selected private snapshots remained in Compose state while a different account's network was loading. A slow request from the previous account could also finish later and overwrite the newly signed-in account's visible state.
- Change: on access-token change, clear invite code, connections, result-share requests, growth entries, private assessment snapshots, selected connection, and draft growth text before loading. Network refresh now collects results first and applies them only if the account token still matches. Snapshot loading is also keyed to the account token and clears the prior snapshot list before fetching.
- Server authorization review: relationship tables have RLS enabled with direct table privileges revoked; RPCs require authenticated execution and check `auth.uid()` against connection owner/recipient. Result summaries and growth bodies are redacted for recipients until accepted. Revoking a connection revokes its pending/accepted result and growth shares. Assessment snapshots are private to `owner_id = auth.uid()`; saving requires an accepted connection.
- Scope note: snapshots remain visible to their owner after connection revocation, but are never returned to the peer. This preserves the owner's private history without retaining shared access.
- Verification: source commit `3004a7e`. Automated CI and manual account-switch / revocation integration tests are pending.


## Relationship-share revocation and account-deletion audit

- Verified relationship revocation: the server revocation RPC changes the connection to `revoked` and marks pending/accepted result shares and growth shares revoked. The recipient list RPC returns only pending/accepted share requests and redacts result summaries / growth bodies until accepted; after revocation, the recipient's next refresh no longer receives the content. The app does not persist these server-side share payloads as a separate local cache.
- Verified deletion cascades: relationship connections reference both members with `ON DELETE CASCADE`; result shares cascade from the connection and both owner/recipient accounts; private assessment snapshots cascade from owner and connection. Growth entries cascade from their owner; if the other member is deleted, the connection is set null and the peer-visible query no longer finds an active accepted connection.
- Important release gap found: current Android `AuthScreen.kt` exposes sign-out and guest-to-member conversion, but no self-service permanent-account deletion action was found in the inspected app source. Database deletion triggers and foreign-key cleanup do not themselves provide a user-facing deletion request path. This remains a release blocker to resolve with a secure server-side deletion endpoint (service-role only), authenticated confirmation, clear retention disclosure, and a visible in-app entry point plus required external web request path. Do not attempt to delete Auth users directly from the Android client.
- Scope: support-case evidence may be retained in a restricted, identifier-minimized archive for up to three years, as declared in the database retention migration; that exception must be clearly explained in the deletion flow/privacy notice.
- Verification: migration and app-source inspection only; no live database deletion test was run.
