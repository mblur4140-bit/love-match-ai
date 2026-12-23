<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# Confirmed Android APK baseline

## Sole product reference

- File: `love-match-ai-theme2.apk`
- Uploaded: 2026-12-23 02:25:50.562 Korea time
- Size: 32,402,585 bytes
- SHA-256: `dbb8b184375ac7259f9f3cd69f619862feee1e4fbd68cbf25d0a2508fe9f44db`
- Original Library path: `/love-match-ai-theme2.apk`

This exact binary is the user's confirmed original and must remain immutable. All future feature decisions are governed by this APK and the user's explicit change requests only. Another APK or historical source revision must never be used as a reason to add, remove, or replace functionality.

## Recovery status

- ZIP/APK archive integrity was verified.
- The APK contains eight DEX files and Theme 2 implementation classes.
- The original full Gradle/Kotlin project is not contained in the APK as editable source.
- Complete source reconstruction and a reproducible build from reconstructed source have **not** yet been achieved.
- The current `theme2-isolation` branch is a working source repository, but is not certified as an exact source match for this APK.
- Do not label an APK built from the current branch as a rebuilt original until the source has been reconstructed and its behavior checked against this binary.

## Change control

Preserve this APK unchanged. Make only user-requested changes. Keep all reconstructed work in version control, record each change, and verify the exact branch commit and build artifact before delivery.
