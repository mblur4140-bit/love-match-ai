<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# LOVE MATCH AI — Korea-only, ads-only Google Play release checklist

Audit date: 2026-12-20

## Launch configuration

- Distribution market: South Korea only.
- Member market switches in Supabase: KR enabled, signup enabled, ads enabled, paid services disabled, maintenance disabled.
- Overseas markets: disabled for member signup/service.
- Monetization: optional rewarded ads only. No paid point purchase or paid subscription in the Android client.
- Paid product catalog: server now returns an empty catalog unless the member's country has `paid_services_enabled = true`, even if a catalog row is accidentally enabled.
- Ad reward grants: server-side verification callback is deployed; points and professional-report rewards use separate AdMob ad-unit IDs.
- Android target: compileSdk 36 / targetSdk 36.
- Build toolchain: AGP 8.9.1, Gradle 8.11.1, Kotlin 2.3.0.
- Google Mobile Ads SDK: 25.6.0 (Legacy). Google recommends migrating to GMA Next-Gen SDK for new development; Legacy SDK is deprecated from June 30, 2027.

## Implemented and verified

- [x] KR market is active for signup and ads.
- [x] KR paid services are disabled.
- [x] All monetization catalog rows are disabled in the current production database.
- [x] Server-side member catalog now checks the member's country paid-services switch before returning any paid product.
- [x] Paid point purchases and paid subscriptions are disabled in app feature flags.
- [x] Member premium entry points depend on a non-empty server catalog and fail closed when catalog loading fails.
- [x] AdMob rewarded-ad SSV Edge Function is deployed and active.
- [x] Android build configuration validates three release properties: AdMob App ID, LOVE_POINTS rewarded ad unit ID, and LOVE_REPORT_UNLOCK rewarded ad unit ID.
- [x] Current Android target API is 36.

## Korean onboarding: guest and social authentication

- [x] Added a Korean onboarding entry point for anonymous guest sign-in in the Android client. It collects date of birth privately because the existing account-creation trigger requires it, then uses Supabase Auth anonymous signup and stores the returned refreshable session on-device.
- [x] Added and applied migration `20261221053000_require_permanent_account_for_relationship_network.sql`: all 15 relationship-network RPCs now reject anonymous sessions or return no relationship data. Verified with a simulated anonymous JWT in a rolled-back SQL test.
- [ ] Enable Supabase Auth Anonymous Sign-Ins in the project dashboard only after the remaining app/data paths and RLS policies have been reviewed for `is_anonymous`; anonymous users receive the authenticated Postgres role.
- [ ] Enable and verify Supabase Auth Anonymous Sign-Ins in the dashboard; this is not yet enabled in the project.
- [ ] Configure invisible CAPTCHA or Cloudflare Turnstile for anonymous sign-ins, and verify rate limits and abuse protection.
- [ ] Verify guest account creation, session refresh, app restart persistence, logout behavior, and age-gate behavior on a real device.
- [ ] Implement and test a safe guest-to-permanent account conversion flow. Supabase identity linking requires manual linking to be enabled; merging a guest into an already-existing account needs explicit ownership checks and conflict handling. Do not promise recovery until this is implemented.
- [ ] Configure and test Google OAuth provider credentials, Android deep-link callback, redirect allowlist, and account-linking behavior. Google OAuth client credentials are not currently configured.
- [ ] Kakao and Naver are not wired into Supabase Auth yet; evaluate a supported OIDC/custom-auth bridge and configure provider credentials before showing those buttons.
- [ ] Keep email/password login available as a fallback. Do not show social-provider buttons until each provider is fully configured and tested.

## Admin-controlled social login visibility

- [x] Added private provider settings for Google, Kakao, and Naver; all three default to OFF.
- [x] Added super-admin/operations-admin-only RPCs to read and change provider visibility, with audit logging.
- [x] Added a public read-only RPC that exposes only the three enabled/disabled booleans so the future login screen can fail closed.
- [x] Added independent switches to Admin Center → 서비스 설정.
- [ ] Wire each provider's OAuth flow and make the login screen read `get_enabled_auth_providers`; until then, no social provider should be advertised as working.
- [ ] Configure provider credentials, redirect URIs, consent screens, and test OFF enforcement end-to-end. For emergency provider shutdown, also disable that provider in Supabase Auth settings.

## Must complete before production submission

### AdMob and signing
- [ ] Create/verify the production AdMob app and two separate rewarded ad units.
- [ ] Set Gradle release properties/secrets: `ADMOB_APP_ID`, `ADMOB_REWARDED_AD_UNIT_ID`, `ADMOB_REPORT_REWARDED_AD_UNIT_ID`.
- [ ] Set Supabase Edge Function secrets: `ADMOB_REWARDED_AD_UNIT_ID`, `ADMOB_REPORT_REWARDED_AD_UNIT_ID`, `SUPABASE_URL`, `SUPABASE_SERVICE_ROLE_KEY`. Secret values cannot be verified through the current project tools.
- [ ] Run end-to-end real AdMob SSV tests for both LOVE_POINTS and LOVE_REPORT_UNLOCK.
- [ ] Configure a protected upload keystore and release signing in the build pipeline.
- [ ] Produce and inspect a signed release AAB. Current GitHub workflow builds a debug APK only.

### Privacy and account deletion
- [ ] Finalize and publish the Korean privacy policy. A code-informed legal-review draft now exists at `docs/PRIVACY_POLICY_KR_DRAFT.md`; operator name, phone, support email, and address are now filled in; Supabase Seoul primary region and Google AdMob SDK default collection details are now documented in the draft; exact overseas-processing/FCM details, actual consent and ad-ID configuration, retention facts, and final legal review remain open. Do not publish the draft with remaining placeholders.
- [x] Verified the Android app has an in-app account deletion path in the profile/settings area; it requests the current password and calls `delete-account`.
- [x] Verified the Supabase `delete-account` Edge Function is ACTIVE (version 2, JWT verification enabled); the deployed source checks the caller token and re-confirms the password before deleting.
- [x] GitHub Pages deployment workflow completed successfully on 2026-12-20; Configure Pages, Upload site, and Deploy steps all succeeded. The account-deletion page source is present at `site/account-deletion.html`. [ ] Verify the exact public URL from a real browser/device and then replace the privacy-policy URL placeholder; do not treat workflow success alone as proof of public reachability.
- [ ] Add an accessible privacy-policy link inside the app and in Play Console after the final policy is published.
- [ ] Complete the Play Console Data safety and data-deletion forms, covering Supabase, Firebase Cloud Messaging, AdMob/Google Mobile Ads, profile data, assessment responses, relationship links, messages, push tokens, and advertising/diagnostic data as actually collected.
- [ ] Confirm deletion propagation and backup expiry with the actual infrastructure and third-party processors.

### Social, dating and child safety
- [ ] Decide and declare the correct Play category and whether romantic matching is core or incidental. Keep romantic discovery OFF for the Korea launch.
- [x] Added private birth-date storage, signup date selection, existing-account date registration, server-side 18+ checks, and guards on romantic opt-in, discovery, match queues, generated introductions, and acceptance.
- [x] Korea launch romantic discovery is OFF in both the global feature switch and KR country switch.
- [x] Added a private release-safety gate. The server rejects global or country-level ON requests until all six checks are explicitly completed: reliable adult age assurance, published community standards, operational reporting/moderation, named child-safety contact, Play Console minor-access safeguards, and legal review.
- [x] Match-introduction creation and reading are additionally blocked until the release gate and both service switches are enabled.
- [x] Direct RLS reads of match introductions, match preferences, matches, and matched chat threads follow the same server-side feature gate; hidden UI alone is not the only protection.
- [ ] Current birth-date entry is self-declared, not identity-verified. Before enabling romantic discovery, integrate Play Age Signals with a server-verifiable trust path or an appropriate age-assurance provider; do not describe this as verified identity.
- [ ] Decide whether dating is incidental or core. If core, enable Play Console Restrict Minor Access for the whole app. If incidental, maintain robust safeguards that prevent minors from accessing only the dating feature.
- [ ] Publish community/child-safety standards that explicitly prohibit CSAE/CSAM.
- [ ] Confirm in-app report/feedback flow, moderator escalation, prompt content removal, and the process for reporting confirmed CSAM to the relevant Korean authority.
- [ ] Designate a child-safety point of contact and publish the contact details. This is not yet supplied/configured.

### Supabase security and performance review
- [ ] Review current Supabase advisor findings before production: 15 public SECURITY DEFINER relationship RPCs are executable by authenticated users. Database inspection confirmed they use an empty search_path and ownership/participant checks based on auth.uid(); retain negative authorization tests and consider moving wrappers to SECURITY INVOKER/private implementations where practical.
- [x] Six public relationship/announcement tables flagged as RLS-enabled-without-policy are RPC-only at present; direct table access is blocked by RLS. Private-schema tables without policies are intentionally inaccessible directly. Recheck if any client begins querying these tables directly.
- [ ] Review 14 foreign keys reported without covering indexes and add indexes only where query plans and expected production traffic justify them; do not drop unused indexes based only on a pre-launch, low-traffic advisor snapshot.

### Play Console setup and testing
- [ ] Declare that the app contains ads. Google Play displays the "Contains ads" label when AdMob ads are integrated.
- [ ] Complete app access instructions, content rating, target audience, Data safety, privacy policy, store listing, and app category.
- [ ] Check that ad content rating and sensitive-category settings are appropriate for the app's age rating.
- [ ] If the Play developer account is a personal account created after 2023-11-13, complete a closed test with at least 12 opted-in testers for 14 continuous days and apply for production access.
- [ ] Run internal/closed testing on real Android devices, then stage the Korean production rollout.

## Current assessment

The Korea-only ads-only monetization switches are correctly configured in the database and are now guarded server-side. The app is not yet ready for public Google Play production submission: the signed AAB/release pipeline, production AdMob IDs and secrets, published privacy policy, external account-deletion URL, and social/dating child-safety declarations and contact process remain to be completed.
