<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every new Markdown document MUST begin with this header. For formats without safe comment syntax, put the policy reference in the nearest supported instruction/metadata document; never corrupt machine-readable files.
-->
# Critical screen bytecode reference analysis

The confirmed immutable APK was analyzed at DEX bytecode level. This document records structural evidence only; it is not reconstructed Kotlin source.

## Friend request inbox
The compiled `FriendRequestsInboxScreen` in `RelationshipNetworkKt` includes received requests, sent requests, and friend-list sections with Korean empty-state strings. Its composable launches a coroutine; the refresh coroutine calls `RelationshipNetworkApi.connections(connection, continuation)`, stores the returned list in Compose state, and filters connections using status and requester fields. This is evidence of the shipped refresh/data path, not proof of the cause of a backend 401. Runtime logs and backend policy would be needed to diagnose that.

## Theme 2 screens
Compiled composable entry points exist for Home, Inner, More, Pair, Points, and Profile. The points screen calls shared `Theme2Title` and `Theme2Panel` UI primitives and receives attendance/premium callbacks.

## Point wallet
`PointWalletCard` references `SupabaseConnection.getAccessToken()` and `AppFeatureFlags.getPointsAdsEnabled()`, plus coroutine and rewarded-ad callback classes. This does not prove that a points shop exists.

## Boundary
The DEX references are static analysis, not a full Dalvik disassembly or Kotlin reconstruction. No app source was changed and no APK was built. The original APK remains immutable.
