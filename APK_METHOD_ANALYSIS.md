<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# APK bytecode method analysis

The confirmed APK's eight DEX files were parsed without modifying the original APK. A local parser extracted 15,311 method records from the app package, including class names, method names, argument and return descriptors, access flags, and code offsets.

## Identified compiled modules
- Theme 2 screens and shared UI: home, inner, more, pair, points, profile, records detail, bottom bar, panels, and buttons.
- Theme 2 core flow: experience, question page, results, review.
- Theme 2 relationship flow: relationship levels and result menu.
- Friend request inbox: compiled screen and refresh coroutine.
- Point wallet: wallet card, wallet refresh, and rewarded-ad methods.
- Feature flags: admin ads, points ads, paid services, and discovery settings.

Method names and signatures are static bytecode metadata. They do not independently prove runtime behavior or exact visual layout. In particular, wallet symbols do not prove a points shop exists.

## Recovery boundary
This analysis does not restore Kotlin source or the original Gradle project. No app source was modified and no APK was built. The confirmed APK remains the sole immutable product reference.


## Manifest cross-check
The compiled APK manifest identifies versionCode 1 and versionName 1.0.0 (package com.lovematchai; minSdk 24; targetSdk 36). The currently inspected branch Gradle config declares versionCode 2 and versionName 1.1.0. Treat the branch as a non-identical working source until full source recovery is completed.
