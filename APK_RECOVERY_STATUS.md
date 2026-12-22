# APK-first recovery progress

## Immutable baseline
- User-confirmed file: `love-match-ai-theme2.apk`
- Original Library upload: 2026-12-23 02:25:50.562 Korea time
- SHA-256: `dbb8b184375ac7259f9f3cd69f619862feee1e4fbd68cbf25d0a2508fe9f44db`
- Size: 32,402,585 bytes
- Archive integrity: verified; no ZIP errors
- The original APK has not been modified.

## Extraction completed
- 8 DEX bytecode files extracted intact.
- 130 compiled resource entries extracted from the APK resource tree.
- 28 Theme 2 WebP artwork resources identified.
- Compiled AndroidManifest.xml and META-INF signing metadata preserved in the recovery pack.
- DEX table inventory generated. The app package includes hundreds of application classes, including Theme 2 screen/experience classes, FriendRequestsInboxScreen, PointWalletApi, and related domain engines.

## Recovery pack
A forensic extraction pack has been created outside the repository:
`theme2-apk-recovery-pack.zip`
It contains original DEX files, compiled resources, manifest, signing metadata, and class/string inventories. The ZIP was integrity-tested.

## Explicit limitations / next technical step
This pack is not an editable Android Studio project. The APK contains compiled DEX bytecode and compiled Android resources, not the original Kotlin source files or Gradle project. Full DEX decompilation and resource/manifest decoding are still required before an editable reconstruction can be considered complete. No new APK has been built or represented as the original.

## Change policy
The confirmed APK is the sole product baseline. Do not add or remove features based on other APKs or historical branches. Implement only changes explicitly requested by the user, while preserving the confirmed binary as an immutable reference.
