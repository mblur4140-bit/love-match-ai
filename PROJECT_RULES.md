# LOVE MATCH AI — Project Rules

> These rules are the source of truth for every future development session and agent working on this repository.

## 1. Canonical source

- The only canonical source branch for the active Android app is `theme2-isolation`.
- Always inspect this file and the latest `theme2-isolation` commit before changing code.
- Do not use `main`, old theme branches, old APKs, local snapshots, or remembered code as the starting point.
- Treat all other branches and historical commits as archive/reference only. Do not copy or merge their contents into the canonical source unless the user explicitly requests a specific recovery.
- If a requested feature exists only in an old branch, stop and ask before recovering it. Never silently restore old code.

## 2. Change procedure

1. Read this file.
2. Fetch the current head of `theme2-isolation` and inspect the relevant current files.
3. Make changes against that current source only.
4. Commit changes to `theme2-isolation` (or use a reviewed PR whose base is `theme2-isolation`).
5. After every write, verify the resulting commit and confirm the branch head contains it.
6. Report exactly what changed and what remains unverified. Never claim a change was made without a successful repository write and verification.

## 3. Official Android APK policy

- The only official APK build source is `theme2-isolation`.
- The official workflow is `.github/workflows/android.yml` ("Theme 2 Android APK Build").
- The workflow must check out `theme2-isolation` explicitly and reject runs whose ref is not `refs/heads/theme2-isolation`.
- Never deliver an APK from another branch, an old workflow run, or an unverified artifact.
- Before sharing an APK, verify all of the following:
  - the workflow run completed successfully;
  - its head branch is `theme2-isolation`;
  - its head SHA exactly matches the current canonical branch head intended for delivery;
  - the artifact belongs to that exact workflow run and contains the expected APK.
- If the branch advances while a build is running, do not call that artifact the latest build. Build again from the new head.
- The APK build embeds `BUILD_COMMIT` and `BUILD_BRANCH`; use these identifiers when checking APK provenance.
- If any check cannot be completed, do not provide the APK as current. Explain what is missing.

## 4. Product decisions that must be preserved

- Keep the Theme 2 implementation as the active product baseline.
- The Points Shop is currently disabled/hidden by default. Do not enable or expose it unless the user explicitly asks.
- Preserve existing Theme 2 illustrations and layouts unless the user requests a change.
- The persisted Theme 2 world-theme ID is `theme2`; never alias it to `celestial` or let it fall back to `forest`. Theme 3 is a separate `theme3` slot and may render Theme 2 through the server-side slot-copy mapping.
- Do not assume that source code for a backend migration or Edge Function means it has been applied to the live backend.

## 5. Session handoff

At the start of every resumed task, independently re-check the repository. Do not rely on conversation memory for source selection.
If the canonical branch or this file cannot be accessed, stop before editing and tell the user.
At the end of a task, state the canonical branch, resulting commit SHA, build status (if applicable), and any unverified items.

## 6. Safety against stale source

A source file or APK is not authoritative merely because it was used successfully before. Authority is determined only by the current `theme2-isolation` branch head and a build artifact proven to come from that exact commit.
