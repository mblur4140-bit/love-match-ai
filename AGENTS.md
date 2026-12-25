<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# Repository instructions for AI coding agents

Before any repository task, read `AI_WORK_RULES.md` in full and follow its required startup checks. For Android work, also read `PROJECT_RULES.md`, `docs/PROJECT_RULES.md`, `docs/MENU_USAGE_STATUS.md`, and `docs/WORK_LOG.md`.

The sole official working and Android APK build branch is `theme2-current`, as confirmed by the user on 2026-12-23. Verify its current HEAD and repository state before making changes. Do not use or merge another branch as a source of truth unless the user explicitly requests it.

Follow the source-baseline, limited-change, verification, APK provenance, and work-log requirements in the project rules. Distinguish source inspection, tests, CI builds, APK validation, and real-device UI testing; never claim checks that were not performed.

Before planning or changing any app UI/feature, classify its actual route/module using `docs/MENU_USAGE_STATUS.md`. Only ACTIVE pages are normal work targets. RETIRED and HOLD pages are not targets for new design, feature development, or re-exposure; retain their data and existing source. Unclassified is HOLD. This scope policy is separate from runtime assessment visibility.
