# LOVE MATCH AI product decisions — 2026-12-20

This document records the product decisions agreed with the owner. It is a specification, not a claim that every feature is implemented or deployed.

## Product promise
- Two connected journeys: "나를 알기" and "연인 찾기".
- Warm, respectful, professional language; pastel character-led visual identity with stars, letters, and a sense of discovery.
- Help members understand themselves and one another. Do not present a personality score as a person's worth or a guarantee of relationship success.

## Self-discovery assessments
- Five distinct assessment contexts: CORE DNA, LOVE NBTI, FRIEND NBTI, WORK NBTI, FAMILY NBTI.
- Use the existing MBTI four-axis / 16-type system. Each context produces its own contextual type, rather than pretending the person is five different people.
- CORE DNA is the prerequisite: complete all three CORE levels to unlock the four relationship assessments. After unlocking, LOVE, FRIEND, WORK, and FAMILY can be taken independently in any order.
- Three cumulative levels per assessment: LEVEL 1 = 16 questions; LEVEL 2 = 48 cumulative questions (32 additional); LEVEL 3 = 128 cumulative questions (80 additional).
- All five LEVEL 1 assessments are free, including the test and basic result. LEVEL 2/3 detailed-result access may use optional rewarded ads. Once unlocked, reports remain readable without another ad. Sharing is free. Ad failure/no-fill must never block answers, progress, or basic results.
- Each assessment requires its own scenario-rich question bank, scoring dimensions, and interpretation. Avoid simple rewording across contexts.
- Reports should use answer patterns, consistency, context differences, and notable contrasts. Distinguish observed answers from psychological interpretations and practical suggestions. No clinical diagnosis or deterministic claims.
- Show the three closest existing MBTI types as relative similarity, not probability or a percentage of personality.
- Higher levels provide deeper analysis; level is depth of self-exploration, not human value or dating quality.

## Compatibility scoring and partner discovery
- Provide a 0–100 relationship compatibility score based on emotional fit (25), communication (20), values (20), personality complementarity (20), and lifestyle (15).
- The score must be based on both members' available answers/results. Missing information must reduce analysis coverage/confidence rather than be guessed.
- Similarity is not automatically compatibility: complementary differences can be positive. Explain strengths, possible misunderstandings, and practical ways to communicate.
- Members choose their minimum compatibility threshold (currently UI options 60, 70, 80, 90, 95) and the minimum CORE self-discovery level (LEVEL 1/2/3).
- Discovery results should display the viewer-specific compatibility score and both CORE / LOVE assessment levels when available. Explain that the score is a reference, not a promise.
- Never expose another member's exact queue position, private answers, or hidden profile information.

## Automatic matching queue and introductions
- Build a server-side queue of candidates who satisfy both members' reciprocal filters and profile visibility/message permissions.
- Rank eligible candidates using the mutual compatibility result and available assessment depth; do not lower a member's chosen threshold merely to fill the queue.
- Show the member an eligible-candidate count, selected minimum score/level, and queue/match status. Counts are illustrative until backed by real server queries.
- Send a match-introduction note to both members at the same time. Do not automatically open a conversation or imply consent.
- Each member can pause/disable automatic introductions. Do not repeatedly introduce the same pair; respect blocks, declines, and privacy settings.
- A mutual positive response is required before a match chat is enabled. The introduction itself and room creation after mutual consent are free.

## Notes and chat point policy
- The existing note system is the conversation system; the owner explicitly chose to keep the previously agreed point charges. Do not convert chat to universally free messaging.
- Current agreed/currently represented policy in NoteComposer:
  - First 3 new conversation messages/threads per day are free; thereafter standard 50P, heart 30P, special 100P.
  - First 3 replies per day are free; thereafter each reply is 10P regardless of note type.
- A reply uses the same server-side send_note transaction and idempotency protection. Do not charge twice on retry.
- Before sending, show the applicable charge. If points are insufficient, preserve the draft and offer the existing rewarded-ad wallet top-up. A failed send must not consume points.
- Keep block, report, hide-thread, read/unread, and message-safety controls.
- Match introduction is separate from paid conversation messages.

## Shared relationship report inside chat
- Add a prominent, always-visible entry point in the conversation header/tool area: "우리의 NBTI 리포트" with a heart/sparkles visual treatment.
- The report is a shared relationship guide based on both members' assessment results, not a disclosure of either person's private raw answers.
- Require both members' explicit consent to share/use their assessment results for the joint report. Each member can revoke consent; then hide/revoke access to the joint report.
- Report sections: overall compatibility and coverage/confidence; why they may fit; emotional and communication patterns; values/lifestyle; likely misunderstandings; how each can understand the other; practical conversation prompts; relationship growth suggestions.
- Use only available, consented, server-authorized result data. Never invent a score or infer missing results. Show "not enough shared results yet" when data is insufficient.
- Opening/reading the report is not a paid message and does not deduct note points. Sending chat messages continues to use the point policy above.
- Do not expose private answers or another member's detailed personal report without their permission.

## Current implementation / verification notes (2026-12-20)
- Existing repository has note-thread / note-inbox screens and server RPC-backed send_note charging, point wallet, block/report/hide controls.
- Existing member discovery screen has user-selectable minimum compatibility score and minimum CORE level; SQL migrations add profile level fields and RPC filters. This is not yet the full automatic reciprocal matching queue.
- The current profile-level sync is a first implementation. Client-reported levels are not tamper-proof; before public launch, assessment completion must be validated and recorded server-side.
- The five independent assessment flows, full server-side compatibility engine, automatic queue and mutual-introduction workflow, and consent-backed shared NBTI report are not yet all implemented end-to-end.
- Apply and verify the Supabase migrations in the correct order before relying on server-side filters.
- Run Android unit tests and debug build after each change. Do not distribute an APK until CI/build succeeds and the required Supabase migrations are applied.
