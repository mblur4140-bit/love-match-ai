<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# Theme 2 canonical baseline

## Canonical source

- Canonical branch: `theme2-current`
- Working branch at the time this baseline was established: `theme2-isolation`
- Source commit captured as the current working version: `f731dd8d2994dc4b9b8b07090d586323033480d6`
- Repository: `mblur4140-bit/love-match-ai`

The `theme2-current` branch is the durable pointer to the latest accepted Theme 2 source state. Its HEAD must be checked at the start of every future task. Do not select an older APK, commit, branch, or remembered source snapshot when this branch exists.

## Mandatory continuation procedure

1. Fetch the live HEAD of `theme2-current` from GitHub immediately before editing. Never rely only on a SHA remembered from a previous conversation.
2. Treat that exact HEAD as the sole starting point. Inspect its tree and relevant files before changing anything.
3. Do not merge, restore, cherry-pick, or copy from historical APKs/branches unless the user explicitly asks.
4. Preserve all existing features. Implement only changes explicitly requested by the user.
5. Make changes on `theme2-current` (or a task branch created from its live HEAD); never base work on an older branch.
6. After each change, record the commit SHA and verify the branch HEAD. Build and test the same SHA.
7. Do not call a change complete until the matching build/test run succeeds. A successful compile is not proof of runtime feature behavior.
8. When a validated version is accepted, move/advance `theme2-current` to that exact accepted commit. Keep the full Git history; never force-reset it to an older commit.
9. Before delivering an APK, verify its workflow run, artifact, source commit SHA, and build result. Never substitute an artifact from another run or commit.

## Original user baseline rule

The user designated the APK uploaded at 2:26 AM named `love-match-ai-theme2.apk` as the unique original APK reference. That APK remains historical reference material only; future source edits must continue from the live `theme2-current` branch, not reconstruct from or replace it with a different APK. Do not make feature changes merely because another APK or old source differs.

## Current verification status at baseline creation

The source commit `f731dd8d2994dc4b9b8b07090d586323033480d6` was undergoing Theme 2 validation and Android debug APK build. At that point, compilation was still in progress and no APK artifact had been confirmed. This status must not be represented as a successful build.
