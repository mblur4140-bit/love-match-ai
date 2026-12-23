<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# GitHub Copilot repository instructions

Follow `AI_WORK_RULES.md` as the repository-wide source for AI agent startup and development procedures. Read it before making suggestions or changes. For Android work, also consult `PROJECT_RULES.md`, `docs/PROJECT_RULES.md`, and `docs/WORK_LOG.md`.

The sole official working and Android APK build branch is `theme2-current`. Verify the live repository state, current HEAD, recent Actions runs, and APK provenance. Do not use or merge another branch as a source of truth unless the user explicitly requests it.

Make only user-requested product changes, preserve the confirmed original APK baseline, and distinguish CI/build validation from real-device UI testing.
