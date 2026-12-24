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
# 앱 페이지·기능 모듈 추적 지도

## 목적

앱의 모든 화면과 기능 변경을 다음 3단계로 추적한다.

1. **앱 페이지** — 사용자가 앱에서 독립적인 진입 경로를 통해 보는 실제 화면.
2. **대형 기능 모듈** — 해당 페이지가 제공하는 핵심 기능 묶음.
3. **작은 세부 모듈** — 실제 수정·검사한 가장 작은 Composable, 함수, 클래스, 상태, 데이터 정의, 리소스 또는 API 단위.

## 분류 기준

- 독립적인 앱 내비게이션 진입 경로와 사용자 화면이 확인된 경우에만 별도 페이지로 분류한다.
- 페이지 내부 탭, 다이얼로그, 팝업, 카드, 하위 패널, 질문 단계는 독립 진입·복귀 흐름이 확인되지 않는 한 페이지 수에 별도로 더하지 않는다.
- 하나의 페이지가 여러 대형 모듈을 포함할 수 있다.
- 하나의 대형 모듈이 여러 페이지에서 공유될 수 있다. 이 경우 영향받는 모든 페이지를 기록한다.
- 공통 인프라·백엔드·데이터·디자인 시스템 변경은 앱 페이지를 N/A로 기록하고 도메인 및 세부 모듈을 지정한다.
- 실제 소스 연결을 확인하지 못한 관계는 미확인으로 둔다. 이름이나 파일명만으로 페이지 수·연결 관계를 단정하지 않는다.

## 페이지 인벤토리 상태

**일부 주요 페이지의 라우트·구현 연결 확인 완료; 전체 페이지 인벤토리는 계속 조사 중**

주요 내비게이션 및 화면 구현 파일은 다음과 같다.

- `app/src/main/java/com/lovematchai/MainActivity.kt`
- `app/src/main/java/com/lovematchai/Theme2Navigation.kt`
- `app/src/main/java/com/lovematchai/theme2/Theme2Routes.kt`
- `app/src/main/java/com/lovematchai/Theme2Screens.kt`

이 파일 목록만으로 전체 페이지 개수나 모든 페이지-모듈 관계를 확정하지 않는다. 실제 화면 라우팅, 조건부 진입, 테마별 분기, 화면 내부 상태를 조사한 뒤 아래 표를 채운다.

## 검증된 페이지·모듈 연결표

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 나의 본질 (CORE DNA 결과) | CORE DNA 결과 요약·통합 일반 리포트 및 전문 리포트 표시 | `Theme2CoreResults`의 일반/전문 리포트 진입, `CoreDnaGeneralNarrativeBuilder`의 16개 응답 통합 서술 생성, `Theme2GeneralNarrative`의 간결한 본문 표시, 공유 카드 서술, `ProfessionalReportOverviewCard`의 전문 본문 및 `professionalReportAvailable` 잠금 판정 | `app/src/main/java/com/lovematchai/Theme2CoreExperience.kt`; `app/src/main/java/com/lovematchai/ProfessionalReportUnlock.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `MainActivity`의 `Theme2CoreExperience` 호출, `Theme2CoreResults`의 전문 리포트 버튼·콘텐츠 슬롯, `professional` 페이지의 일반→전문 순차 LazyColumn 항목 | 소스 연결 수정
| 친구 | 친구 연결·요청·초대 관리 | `FriendRequestsInboxScreen`, `FriendInboxSection`, 친구 아이디 검색, 요청 전송·수락·거절·취소, 친구 목록 및 초대 카드 공유 | `app/src/main/java/com/lovematchai/RelationshipNetwork.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `MainActivity`의 `14` 화면 분기에서 `FriendRequestsInboxScreen` 호출; Theme 2 `themeScreenKey(14)`가 `friends`로 연결 | 라우트·Composable 호출 확인; 친구 목록·받은 요청·보낸 요청 탭, 친구 추가 패널 및 벡터 빈 상태 디자인 수정, 실기기 미검증 |
| 나의 칭호 | 칭호 수집·획득·장착 및 프로필 표시 | `ReportInventoryScreen(section = Theme2Routes.TITLES)`, `CharacterTitleRewards`, `CharacterLevelTitleRewards`, `CharacterAttributeTitleRewards`, `pendingTitle`, `celebrationTitle`, `characterTitleStorageKeys` | `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/Theme2Design.kt` | `Theme2Routes.TITLES = 112`; Theme 2 메뉴 선택 시 `ReportInventoryScreen(section = selectedTab)`; 프로필의 칭호 선택기가 `profileDataStore`에 장착 상태 저장 | 라우트·저장/표시 연결 확인; Theme 2 스타일 적용 |
| 나의 꾸미기 | 외형 아이템 수집·장착·슬롯별 관리 | `ReportInventoryScreen(section = Theme2Routes.APPEARANCE)`, `CharacterAppearanceRewards`, `appearanceSlot`, `appearanceSlotKey`, `pendingAppearance`, `equippedSlots`, `EquippedAppearanceKey` | `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/CharacterAppearance.kt`; `app/src/main/java/com/lovematchai/Theme2Design.kt` | `Theme2Routes.APPEARANCE = 113`; Theme 2 메뉴 선택 시 `ReportInventoryScreen(section = selectedTab)`; 프로필 꾸미기 선택기가 슬롯별 장착 상태를 `profileDataStore`에 저장 | 라우트·저장/표시 연결 확인; Theme 2 스타일 적용 |
| 관리자페이지 | 운영 현황·회원·포인트·포인트 상점·상점 상품·신고·활동 기록·고객센터·공지사항·광고 설정·서비스 설정·유료서비스·국가 관리·로그인 제공자·관리자 권한 관리 | `AdminCenterScreen`, `AdminArchiveVectorBackdrop`, `AdminMetric`, `CloudAdminApi`, 관리자 페이지 상태·검색·편집·저장 UI | `app/src/main/java/com/lovematchai/AdminCenter.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `MainActivity`의 `7` 분기에서 `isAdmin`일 때 `AdminCenterScreen` 호출; 비관리자는 고객센터 화면으로 분기 | 라우트·Composable 호출 확인; Theme 2 공통 팔레트 및 세부 UI 점검 진행 중 |
| 내 프로필 | 프로필 요약·자기이해 기록·칭호/꾸미기·계정 및 공개 설정 | `PersonalProfileScreen`, `Theme2ProfileHeader`, `CharacterProfileOverviewCard`, `CharacterGrowthStatsPanel`, `MemberProfileEditor`, `CloudProfileSyncCard`, `RelationshipCoachCard`, `MatchSafetySettingsCard`, `NoteInboxCard`, 칭호/꾸미기 선택기 | `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/CloudProfileSync.kt` | `MainActivity`의 `3` 화면 분기에서 `PersonalProfileScreen` 호출; `Theme2Routes.MORE` 전체 메뉴의 프로필 진입 항목으로 연결 | 라우트·Composable 호출 확인; Theme 2 배경·헤더·카드 토큰 적용 |

| 나의 성향 기록 및 검사 이력 | 최신 통합 성향 결과, 네 가지 성향 지표, 유사 유형 요약, 과거 검사 이력 | `ReportInventoryScreen(section = 11)`의 Theme 2 전용 헤더·대표 성향 카드·TOP 3·이력 선택/복원 | `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/Theme2Design.kt` | Theme 2 `Theme2RecordsLanding`의 `onReports`가 `openTheme2(11)`로 진입하고 `MainActivity`의 `11` 분기에서 `ReportInventoryScreen(section = 11)` 호출 | 라우트·Composable 호출 확인; Theme 2 색상 토큰 적용 |


| 홈 | 4대 핵심 메뉴 탐색 | `Theme2HomeScreen` 2×2 카드·벡터·타이포그래피 | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `MainActivity`의 0번 화면 Theme 2 분기 및 4대 허브 콜백 | 소스 연결·디자인 수정 확인, 실기기 미검증 |
| 관계별 분석 | 단계 선택·질문·결과 및 기존 답변/관계 도구 | `CompatibilityScreen` 비궁합 모드, `Theme2RelationshipLevels`, `Theme2QuestionPage`, `Theme2RelationshipDepthIcon` | `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/Theme2RelationshipExperience.kt`; `app/src/main/java/com/lovematchai/Theme2CoreExperience.kt` | `Theme2SelfScreen`의 관계 선택→2번 화면, `theme2PairMode=false`; 레벨·질문·결과는 내부 상태로 별도 페이지 수에 중복 산입하지 않음 | 결과 기존 배경 분리 및 단계 선택·질문 디자인 개선, 실기기 미검증 |
| 로맨스 가든 | 궁합·친구·인연 탐색·상대 성향·관계별 성향 진입 | `Theme2RomanceLanding` 2열 메뉴 및 조건부 인연 탐색 | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `Theme2Routes.ROMANCE` 또는 13번 분기 및 기존 콜백 | 디자인 수정, 기존 조건·라우팅 유지, 실기기 미검증 |
| 기억의 보물창고 | 나의 리포트·칭호·꾸미기 진입 | `Theme2RecordsLanding` 카드 레이아웃 | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `Theme2Routes.RECORDS`에서 리포트 11·칭호 112·꾸미기 113으로 진입 | 디자인 수정·기존 라우팅 유지, 실기기 미검증 |
| 러브트레이닝 | 우정·연인·직장·가족 대화 훈련 진입 | `Theme2TrainingLanding` 4개 메뉴 | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `Theme2Routes.TRAINING` 또는 18번 분기, `Theme2Routes.TALK/QUESTION/STORY/GROWTH`로 진입 | 디자인 수정·기존 라우팅 유지, 실기기 미검증 |
| 출석 보상 | 일일 출석·포인트 지급 | `AttendanceEventScreen` Theme 2 캘린더 벡터 및 공통 출석 콜백 | `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 포인트 화면 `onAttendance`→9번 화면→`CloudAdminApi.markAttendance` | 디자인 수정 및 기존 API 호출 확인, 실제 서버/UI 미검증 |

| 로그인·회원가입 | 계정 인증 진입 및 브랜드 표시 | `AuthGate`, `Theme2BrandLockup` | `app/src/main/java/com/lovematchai/AuthScreen.kt`; `app/src/main/java/com/lovematchai/Theme2Screens.kt` | `LoveMatchApp`의 AuthGate 미인증 경로 | NBTI 러브매치AI 공통 워드마크·하트 벡터 적용, 실제 기기 미검증 |

- 앱 공통 브랜드(독립 페이지 아님): `app/src/main/AndroidManifest.xml`의 앱 이름·런처 아이콘, `app/src/main/res/drawable/ic_nbti_lovematch.xml`의 네이티브 벡터, `Theme2Design.BRAND_NAME`·`Theme2BrandLockup`(로그인/홈) 및 `MainActivity` 공유 카드의 `drawBrandHeader`. 기능·계정·패키지 ID는 유지한다.

## 작업 로그 필수 기록 형식

- 작업 일시: KST, 초 단위
- 앱 페이지: 실제 페이지명 또는 N/A와 사유
- 대형 기능 모듈
- 작은 세부 모듈
- 변경 파일: 저장소 기준 전체 경로
- 사용자 요청 및 변경 이유
- 변경 내용
- 기준 커밋 SHA와 결과 커밋 SHA 또는 정확한 diff
- 테스트·검증 결과 및 미검증 항목


## 신규 파일 헤더 적용 기준

모든 신규 파일은 파일 형식의 유효한 기본 헤더/주석 문법으로 `App page` 항목만 기록한다. 주석을 허용하지 않는 엄격한 형식(예: JSON)은 파일 문법을 훼손하지 말고 가장 가까운 manifest/metadata 또는 이 문서와 `docs/WORK_LOG.md`에서 페이지 연결을 기록한다. 이미지·APK 등 바이너리 및 생성 산출물도 바이너리 내용을 변형하지 않고 소유 manifest/매핑 문서와 WORK_LOG로 추적한다. 대형 기능 모듈·작은 세부 모듈 항목은 헤더에 넣지 않는다.
