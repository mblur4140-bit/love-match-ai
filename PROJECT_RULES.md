<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every newly created file MUST carry the App page header using that file format's valid native comment/header syntax. For formats that do not safely support comments or embedded metadata (for example strict JSON), do not invalidate the file: record the App page association in the nearest governing manifest, metadata file, or WORK_LOG entry. Binary assets and generated binaries must be tracked through their owning manifest/map and WORK_LOG rather than modified to inject text. The header contains only the App page field; do not add large-module or submodule fields to the header.
App page: For every app UI change, identify the actual app page affected; for shared or non-UI work, use N/A with a brief reason.
-->
# LOVE MATCH AI — Project Rules

> These rules are the source of truth for every future development session and agent working on this repository.

## 1. Canonical source

- The user's confirmed original binary is `/love-match-ai-theme2.apk`, uploaded at 2026-12-23 02:25:50 Korea time.
- Its SHA-256 is `dbb8b184375ac7259f9f3cd69f619862feee1e4fbd68cbf25d0a2508fe9f44db`. Treat this exact APK as the sole product baseline; preserve it unchanged.
- **`theme2-current` is the sole official working source branch and Android APK build branch**, as explicitly confirmed by the user on 2026-12-23.
- `theme2-isolation` is not the official working or APK build branch. Do not use it as a source of truth or merge its changes unless the user explicitly requests it.
- Do not use another APK, old branch, historical commit, or local snapshot to add/remove features or override the baseline.
- Future app changes must be limited to changes the user explicitly requests, applied to a source reconstruction derived from the confirmed APK. Never silently restore, remove, or infer features from another version.
- APK-only recovery cannot guarantee exact restoration of the original Gradle/Kotlin project or its full source history. Keep this limitation explicit.

## 2. Mandatory change logging

All repository changes, including a one-character edit to source, tests, assets, configuration, workflows, or documentation, are governed by `MANDATORY_AI_CHANGE_LOG_POLICY` in `AI_WORK_RULES.md`. Every successful write must be appended to `docs/WORK_LOG.md` before the change is reported to the user. Each entry records KST time to seconds, actor, exact paths, user request/reason, change summary, base/result commit SHA (or exact diff), and verification status. The log is append-only. Every new or existing Markdown document carries the common policy header; machine-readable formats use the nearest supported instruction/metadata reference instead of unsafe comments. If logging fails, disclose it and do not report full completion.

## 앱 페이지 → 대형 기능 모듈 → 작은 세부 모듈

앱 화면과 관련된 모든 조사·수정은 실제 화면 페이지를 최상위로 식별하고, 그 아래 대형 기능 모듈과 실제 변경한 가장 작은 세부 모듈까지 추적한다. 페이지/모듈 관계는 `docs/APP_PAGE_MODULE_MAP.md`를 기준으로 확인·누적한다. 다이얼로그·탭·카드·내부 상태를 독립 페이지로 임의 계산하지 않는다. 공통 모듈 변경은 영향받는 페이지를 모두 기록한다. 앱 UI와 무관한 작업은 페이지를 `N/A`로 표시하고 도메인/모듈/세부 단위를 기록한다.
## 3. Change procedure

1. Read this file, `AI_WORK_RULES.md`, `docs/PROJECT_RULES.md`, `docs/MENU_USAGE_STATUS.md`, and `docs/WORK_LOG.md`.
2. Fetch the current head of `theme2-current` and inspect the relevant current files.
3. Make changes against that current source only.
4. Commit changes to `theme2-current` (or use a reviewed PR whose base is `theme2-current`).
5. After every write, verify the resulting commit and confirm the branch head contains it.
6. Report exactly what changed and what remains unverified. Never claim a change was made without a successful repository write and verification.

## 4. Official Android APK policy

- The only official APK build source is `theme2-current`.
- The official workflow is `.github/workflows/android.yml` ("Theme 2 Android APK Build"). As requested on 2026-12-25, dispatch it manually only at final delivery, not after intermediate source commits; push validation runs unit tests without APK packaging.
- The workflow must check out `theme2-current` explicitly and reject runs whose ref is not `refs/heads/theme2-current`.
- Never deliver an APK from another branch, an old workflow run, or an unverified artifact.
- Before sharing an APK, verify all of the following:
  - the workflow run completed successfully;
  - its head branch is `theme2-current`;
  - its head SHA exactly matches the current canonical branch head intended for delivery;
  - the artifact belongs to that exact workflow run and contains the expected APK.
- If the branch advances while a build is running, do not call that artifact the latest build. Build again from the new head.
- The APK build should embed `BUILD_COMMIT` and `BUILD_BRANCH`; verify these identifiers when checking APK provenance whenever available.
- If any check cannot be completed, do not provide the APK as current. Explain what is missing.

## 5. Product decisions that must be preserved

- Keep the Theme 2 implementation as the active product baseline.
- The Points Shop is currently disabled/hidden by default. Do not enable or expose it unless the user explicitly asks.
- Preserve existing Theme 2 illustrations and layouts unless the user requests a change.
- The persisted Theme 2 world-theme ID is `theme2`; never alias it to `celestial` or let it fall back to `forest`. Theme 3 is a separate `theme3` slot and may render Theme 2 through the server-side slot-copy mapping.
- Do not assume that source code for a backend migration or Edge Function means it has been applied to the live backend.

## 6. Session handoff

At the start of every resumed task, independently re-check the repository. Do not rely on conversation memory for source selection.
If the canonical branch or this file cannot be accessed, stop before editing and tell the user.
At the end of a task, state the canonical branch, resulting commit SHA, build status (if applicable), and any unverified items.

## 7. Safety against stale source

A source file or APK is not authoritative merely because it was used successfully before. Authority is determined only by the current `theme2-current` branch head and a build artifact proven to come from that exact commit.

## 8. Current product menu scope

The user-confirmed `docs/MENU_USAGE_STATUS.md` governs development and design scope. Only ACTIVE pages receive routine UI/feature work; RETIRED and HOLD pages are not re-exposed or redesigned without an explicit user decision. Unlisted pages are HOLD. Preserve legacy source/data and shared functionality. This is independent of the assessment visibility configuration and does not itself change runtime routes or backend settings.


## 현재 작업 묶음 재개 상태 문서

- `docs/CURRENT_WORK_STATE.md`는 현재 진행 중인 작업 묶음, 완료/미완료 항목, 발견 사항, 검증 상태와 정확한 다음 행동을 보존하는 필수 문서다.
- 작업 시작/재개 시 이 문서를 `docs/MASTER_WORK_PLAN.md` 및 `docs/WORK_LOG.md`와 함께 확인하고, 공식 브랜치 HEAD와 대조한다.
- 작업 묶음 시작·진행 중 중요한 상태 변화·종료/중단 때 CURRENT_WORK_STATE를 갱신하고 매 갱신을 WORK_LOG에 append-only 기록한다.
- 이 문서는 실제 저장소 상태와 다를 수 있으므로 현재 HEAD·파일·CI를 재검증한다. 불일치 시 저장소 사실을 우선한다.

## 공통 AI 실행 규약

모든 AI 에이전트는 `AI_WORK_RULES.md`의 “표준 AI 작업 운영 프로토콜”을 따른다. 세션 재개는 `docs/RESUME.md`부터 시작하고 live `theme2-current` HEAD·해당 SHA CI를 확인한 뒤 `docs/CURRENT_WORK_STATE.md`의 NEXT ACTION을 이어간다. 이 문서와 AI_WORK_RULES가 충돌하면 AI_WORK_RULES의 공통 운영 절차와 이 문서의 제품·브랜치·APK 제약을 함께 적용한다.