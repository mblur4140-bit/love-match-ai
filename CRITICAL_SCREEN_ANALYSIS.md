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
