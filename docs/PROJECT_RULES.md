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
# Theme 2 프로젝트 작업 규칙

> 이 문서는 모든 후속 작업에서 먼저 읽어야 하는 기준 문서다.
> 새 대화에서도 작업을 시작하기 전에 이 파일과 `docs/WORK_LOG.md`를 확인한다.

## 1. 모든 변경의 필수 로그 정책

`AI_WORK_RULES.md`의 `MANDATORY_AI_CHANGE_LOG_POLICY`를 모든 작업에 적용한다. 소스 한 글자, 코드, 테스트, 리소스, 설정, workflow, 문서 등 모든 변경은 성공적으로 저장한 직후 사용자에게 보고하기 전에 `docs/WORK_LOG.md`에 KST 초 단위 시각, 작업자, 정확한 파일 경로, 요청/이유, 변경 요약, 기준/결과 커밋 SHA(또는 diff), 검증 상태를 기록한다. 로그는 append-only이며 과거 기록을 덮어쓰거나 삭제하지 않는다. 모든 기존·신규 Markdown 문서는 공통 정책 헤더를 포함한다. JSON/XML/YAML 등 기계 판독 형식은 문법을 깨는 주석을 넣지 않고 가장 가까운 지침 문서에서 정책을 참조한다. 로그 기록 실패 시 실패 사실을 알리고 완료로 보고하지 않는다.

## 앱 페이지 → 대형 기능 모듈 → 작은 세부 모듈

앱 화면과 관련된 모든 조사·수정은 실제 화면 페이지를 최상위로 식별하고, 그 아래 대형 기능 모듈과 실제 변경한 가장 작은 세부 모듈까지 추적한다. 페이지/모듈 관계는 `docs/APP_PAGE_MODULE_MAP.md`를 기준으로 확인·누적한다. 다이얼로그·탭·카드·내부 상태를 독립 페이지로 임의 계산하지 않는다. 공통 모듈 변경은 영향받는 페이지를 모두 기록한다. 앱 UI와 무관한 작업은 페이지를 `N/A`로 표시하고 도메인/모듈/세부 단위를 기록한다.
## 2. 기준 저장소와 브랜치

- 저장소: `mblur4140-bit/love-match-ai`
- 정식 작업 브랜치: `theme2-current`
- Android Theme 2 수정은 원칙적으로 이 브랜치에서만 진행한다.
- 다른 브랜치나 APK의 기능을 임의로 가져오거나 기준으로 삼지 않는다.

## 3. 원본 및 변경 범위

- 사용자가 확정한 원본 기준은 2026-12-23 대화에서 지정한 새벽 2:26 업로드 `love-match-ai-theme2.apk`다.
- 원본 APK와 소스가 완전히 동일하게 복원되었다고 검증 없이 주장하지 않는다.
- 사용자가 명시적으로 요청한 변경만 수행한다. 기능을 임의로 추가·삭제·변경하지 않는다.
- 2026-12-25 사용자가 확정한 현재 Theme 2의 B안 다크 네이비·청록·보라 네온 벡터 시안을 우선 적용하고, 페이지별 목적에 맞는 독립적인 구성과 전체 시각적 통일감을 유지한다. 동화책·RPG 디자인은 더 이상 기본 시각 언어로 사용하지 않는다.
- 이미지 생성 또는 편집은 사용자가 명확히 허락하거나 요청하기 전에는 하지 않는다.

## 4. 모든 작업의 필수 순서

1. 이 규칙 파일, `docs/MENU_USAGE_STATUS.md`와 작업 이력을 읽고 실제 메뉴 상태를 확인한다.
2. 현재 브랜치, 최신 커밋, 작업 트리 및 최근 빌드 상태를 확인한다.
3. 사용자의 요청과 기존 동작을 조사하고 변경 범위를 정한다.
4. 수정 전후의 대상 파일과 변경 이유를 기록한다.
5. 요청된 변경만 구현한다.
6. 가능한 단위 테스트 및 정적 검증을 수행한다.
7. 사용자가 전체 작업 완료 후 최종 빌드를 요청할 때만 정식 브랜치의 현재 소스 커밋으로 APK를 수동 빌드한다. 중간 push는 코드 검증·단위 테스트만 수행하며 APK 패키징·업로드를 하지 않는다.
8. 최종 APK 빌드를 수행한 경우에만 빌드 결과와 APK 파일의 존재·크기·패키지 구조를 확인한다.
9. 작업 이력에 실제 수행 순서, KST 시각, 커밋 SHA, 테스트, 빌드 ID, 아티팩트 ID 및 미해결 사항을 추가한다.
10. 사용자에게 완료 항목, 미완료 항목, 검증 한계 및 최신 성공 APK를 구분해 보고한다.

## 5. 최신 APK 안전 규칙

- 최신 APK란 정식 브랜치의 가장 최신 관련 소스 커밋을 대상으로 성공적으로 빌드하고 산출물 검증까지 마친 APK다.
- 소스가 변경되면 이전 APK를 새 작업이 반영된 APK라고 부르지 않는다.
- 빌드가 실패하거나 산출물 검증이 실패하면 마지막 정상 APK를 보존하고, 새 APK를 최신 성공본으로 승격하지 않는다.
- 빌드 산출물에는 가능한 경우 소스 커밋 SHA와 빌드 번호를 기록한다.
- 사용자에게 APK를 전달할 때는 빌드 번호, 커밋 SHA, Actions 실행 ID를 함께 알린다.
- GitHub Actions artifact는 만료 기간이 있으므로 장기 보관이 필요한 최신 성공본은 별도 Release 또는 영구 저장 위치에 보관하는 방안을 유지한다.
- 실제 Android 기기 UI 테스트를 하지 않았다면 CI 성공만으로 화면·버튼·서버 기능이 모두 정상이라고 주장하지 않는다.

## 6. 시간순 작업 기록

- `docs/WORK_LOG.md`에 모든 작업을 누적한다.
- 시간은 KST(UTC+9)로 기록한다.
- 조사, 수정, 테스트, 빌드, APK 확인 순서를 실제와 다르게 재구성하지 않는다.
- 실패, 보류, 미검증 항목도 기록한다.
- 기존 이력을 삭제하거나 덮어쓰지 않는다.
- 자동화가 아직 구현되지 않은 부분은 자동화가 된 것처럼 기록하지 않는다.

## 7. 새 대화의 시작 절차

새 대화에서 앱 작업을 시작할 때:
- 이 파일, `docs/MENU_USAGE_STATUS.md`, `docs/WORK_LOG.md`를 GitHub에서 다시 읽는다.
- 정식 브랜치의 HEAD와 최근 Actions 실행을 확인한다.
- 가장 최근 성공 APK가 어느 커밋에서 만들어졌는지 확인한다.
- 작업이 진행 중이거나 빌드가 대기 중이면 상태를 먼저 알린다.
- 과거 대화의 요약이나 기억과 저장소의 실제 상태가 다르면 저장소 상태를 확인하고 차이를 사용자에게 알린다.

## 8. 보고 원칙

- 실제로 수행한 것만 완료라고 말한다.
- 소스 검사, 단위 테스트, CI 빌드, APK 구조 검사, 실제 기기 UI 테스트를 서로 구분한다.
- 오류를 발견하면 원인과 영향, 수정 여부를 기록한다.
- 사용자가 "빌드만"이라고 하면 코드 변경 없이 빌드만 수행한다.
- 사용자가 "최신 APK"를 요청하면 정식 브랜치의 최신 커밋과 성공 빌드의 일치 여부부터 확인한다.

## 9. 현재 사용 메뉴 기준

`docs/MENU_USAGE_STATUS.md`를 모든 디자인·기능·UI 점검의 우선 범위 기준으로 사용한다. ACTIVE만 일반 작업 대상, RETIRED/HOLD는 보존 및 재노출·재설계 금지, 미분류는 HOLD다. 상태를 변경할 때 사용자 명시 결정을 기록하고 작업 로그를 갱신한다. 기존 21개 검사 노출/대표 4개 및 관리자 권한 정책과 완전히 별개로 관리한다. 상태표만으로 코드·데이터·서버 설정을 삭제하거나 변경하지 않는다.


## 9. 현재 작업 묶음 상태와 재개 지점

- `docs/CURRENT_WORK_STATE.md`는 현재 작업 묶음의 목표·범위·진행 상태·발견 사항·검증 상태·바로 다음 행동을 보존하는 필수 문서다. `docs/MASTER_WORK_PLAN.md`는 전체 로드맵, `docs/WORK_LOG.md`는 실제 수행 사실의 append-only 기록으로 역할을 구분한다.
- 작업 시작/재개 시 CURRENT_WORK_STATE를 읽고 현재 공식 브랜치 HEAD, MASTER_WORK_PLAN, WORK_LOG 최신 기록 및 SHA별 CI와 대조한다.
- 작업 묶음 시작, 중요 상태 변화, 종료 또는 중단 시 CURRENT_WORK_STATE를 갱신하고 해당 변경을 WORK_LOG에 별도 append-only 기록한다.
- 상태 문서와 저장소 실제 상태가 다르면 현재 공식 HEAD의 파일·커밋·검증 결과를 우선하고 차이를 기록한다. 과거 대화 요약만으로 미완료 작업을 추측하거나 사용자에게 이미 기록된 맥락을 다시 묻지 않는다.

## 모든 AI 에이전트의 공통 실행 절차

`AI_WORK_RULES.md`의 “표준 AI 작업 운영 프로토콜”을 공통 실행 기준으로 사용한다. 새 세션은 `docs/RESUME.md`부터 시작해 live 공식 브랜치 HEAD와 해당 SHA CI를 확인하고, `docs/CURRENT_WORK_STATE.md`의 정확한 NEXT ACTION부터 재개한다. 이 문서는 Theme 2 제품·메뉴 제약을 정의하며 세션 재개·작업 묶음·로그 효율·CI 비대기 원칙을 별도로 복제하지 않는다.