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

## 2026-12-30 05:41:09 KST — 실제 전문 리포트 질문별 근거 그래프 보강
- 사용자 요청: 21개 전문 리포트에서 각 질문별 필요한 그래프를 자율 보충. 114/115/116/118의 기존 질문별 데이터 그래프 24항목 및 보강 설문 유지. 119~135의 모든 102개 질문을 검토하여 239개 직접 참조 문항에 생활 장면 라벨을 부여하고, 동일 척도/동일 선택 범주가 2개 이상 확보된 질문만 범주 비교 그래프로 연결.
- 신규 `DraftQuestionCharts`는 검증된 주석/응답 원본만 사용. 역채점 문항은 원 선택 범주와 원래 행동 방향을 표시하고, 합산·백분위·임상 점수·가상 평균 금지. 맥락/안전/모름/양의 범주 제외, 130 사건 맥락 확인되지 않으면 그래프 표시 안 함. 131 발생 횟수/빈도/관찰/영향이 혼재하면 분리하며 단일 범주는 그래프를 만들지 않음. 종합 소견에 중복 그래프 추가하지 않음.
- 실제 전문 화면에서 첫 답변 다음에 배치, 기존 그래프에 포함된 참조 응답 문자열만 중복 표시 제거. 일반 리포트/기존 서술/질문·채점·원본 기록/광고 정책/137 폐기 상태 유지. 관리자 예시의 명확한 라벨·검증 유지. 17개 × 고/저/혼합 51개 프로필 회귀, 역채점·미측정·안전·외상 게이트·혼합 척도 검증 추가. APK 및 실기기 미실시. 새 CI 별도 확인.



## 2026-12-30 05:23:55 KST — 사용자 확정: 실제 21개 검사 신규 리포트 전환 및 137 폐기
- 사용자 명시 승인: 기존 운영 리포트는 영구 미사용. 실제 21개 검사(114~116,118~135) 결과와 보관함의 일반/전문·본문 복사는 신규 근거 검증 경로만 사용한다. 기존 원본 응답과 저장 기록은 삭제하지 않으며 원본 미확인 시 재검사 안내만 표시한다. 기존 엔진의 스냅샷 필드/채점 호환 구현은 아직 남아 있으며 출력하지 않는다.
- 137은 RETIRED, 공개/관리자 검사 허브 카드·진입 제거, 기존 저장된 화면 번호는 검사 허브로 이동. 참고 샘플 원문과 시험 회귀는 개발 자료로 유지하고 실제 본문에는 표시하지 않는다.
- 전문 147항목 및 보강 설문 114/115/116/118, 측정 그래프와 광고 정책 유지. 일반 126항목은 검증된 신규 전문 생성기의 첫 답변을 사용한 1차 구성이며 독립 일반 서사 검수는 후속. 119~135 질문별 추가 그래프·제안 보강 문항 연결은 후속. 이전 시험 전용/기존 운영 유지 규칙보다 이 결정 우선.
- 원래 문항·채점·보관 데이터·광고 정책 변경 금지. 새 검사 기록에는 이전 본문 문자열을 저장하지 않는다. APK 패키징·실기기 QA 없음. CI는 live HEAD 확인.


# 앱 페이지·기능 모듈 추적 지도

## 현재 작업 대상 상태표

**현재 사용 여부는 `docs/MENU_USAGE_STATUS.md`를 반드시 먼저 확인한다.** 아래 인벤토리의 과거 구현·경로·상태 열은 연결 및 작업 이력일 뿐 현재 제품 사용 승인이 아니다. ACTIVE/RETIRED/HOLD 상태에 따라 디자인·기능·테스트 범위를 제한한다.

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
| 나의 본질 (CORE DNA 결과, 구형/HOLD) | 신규 검사 진입은 차단하고 과거 저장 기록만 읽기 전용으로 열람 | `Theme2CoreExperience`와 기존 누적 리포트 생성기는 과거 데이터 호환을 위해 보존; 신규 메뉴·검사 시작·재개 경로는 제공하지 않음 | `app/src/main/java/com/lovematchai/Theme2CoreExperience.kt`; `app/src/main/java/com/lovematchai/LoveDnaEngine.kt`; `app/src/main/java/com/lovematchai/ProfessionalRelationshipReportEngine.kt`; `app/src/main/java/com/lovematchai/ProfessionalReportUnlock.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/Theme2Design.kt`; `app/src/main/java/com/lovematchai/theme2/Theme2Routes.kt`; `app/src/test/java/com/lovematchai/theme2/Theme2RoutesTest.kt` | 구형 자기탐색 메뉴와 보조 라우트 어댑터에서 제거. 활성 궁합 화면의 자기 검사 동작은 21개 검사 허브로 연결. 기존 CORE DNA 스냅샷과 누락된 단계 요약은 내 리포트의 이전 기록에서 읽기 전용 열람 | HOLD — 신규 사용·재검사 진입 금지; 기존 저장 데이터·과거 기록은 보존
| 21개 검사 상세·질문·일반/전문 리포트 | 질문 응답 수집, 근거 태깅, 영역별 채점, 동일 영역 응답의 일관성·분산, 문항 맥락별 응답 대비, 반복 근거 기반 특별 발견 및 일반/전문 이야기 서술. 영역 간 비교는 NBTI 네 양극 선호축에 한해 별도 로직으로 수행하며 서로 다른 행동·증상 영역을 임의 순위화하지 않음 | `AssessmentEvidenceTagger.forDraft`, `forOneStage`, `forDraftChoice`, `forOneStageChoice`; `AssessmentEvidenceProfileBuilder.fromDraft`; `AssessmentNarrativeInsightComposer.contextContrast`; `AssessmentNarrativeStoryMatcher.match`; `AssessmentNarrativeStoryComposer.compose`; `DraftAssessmentEngine.analyzePatterns`, `analyzeCrossDomain`, `domainNarrative`, `generalNarrative`, `professionalNarrative`, `assessmentSpecificReadingFrame`; `DraftAssessmentScreen.normalizeDraftAnswerList`; `OneStageScoring.profileContrast`, `oneStageDomainNarrative`, `oneStageSpecializedSynthesis` | `app/src/main/java/com/lovematchai/AssessmentEvidenceTags.kt`; `AssessmentEvidenceProfile.kt`; `AssessmentNarrativePlanner.kt`; `AssessmentPatternAnalyzer.kt`; `AssessmentNarrativeStoryMatcher.kt`; `AssessmentNarrativeStoryCatalog.kt`; `AssessmentNarrativeStoryComposer.kt`; `DraftAssessmentBank.kt`; `DraftAssessmentScoring.kt`; `DraftAssessmentScreen.kt`; `OneStageAssessment.kt`; `app/src/test/java/com/lovematchai/AssessmentNarrativeStoryIntegrationTest.kt`; `DraftAssessmentBankTest.kt`; `AssessmentEvidenceTagsTest.kt` | 검사 허브 → ACTIVE 21개 검사 상세 라우트(114–116, 118–135); 질문·결과는 검사 내부 상태 | 추가 18개 Draft 검사는 총 384문항, ACTIVE 21개 전체는 529문항. 동일 영역의 생활 맥락 대비는 같은 의미·측정 지표와 명시적 맥락 그룹에서 각각 점수화 문항 3개 이상일 때만 표시한다. Draft 영역 간 비교는 승인된 메타데이터가 없어 비활성이고 `comparisonGroup`은 null. NBTI 네 축은 동일한 방향 선호 척도 안에서만 상대적 선명도를 설명한다. 공감 검사는 EMP-01~23의 의미·응답 방향 태그를 사용하며, EMP-11/12/19/20 네 항목 모두 높은 신호일 때만 행동·경계 서사를, EMP-21/22/23 세 항목 모두 높은 신호일 때만 공감 후 정서 회복 서사를 생성한다. 공감 불편감 EMP-09/10도 각 항목이 모두 높을 때에만 부담·회복 자원의 공존을 비인과적으로 설명한다. 서로 다른 의미·척도는 합산하지 않는다. `NeonReportDataVisual`은 동일 측정 의미·척도 안에서만 벡터 레이더와 지수 도표를 표시한다. OneStage 3개는 검사별 종합 해석을 별도 구성하며 ADHD·사이코패시는 서로 다른 구성개념의 종합 지수·영역 레이더 합산을 하지 않는다.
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

## 승인 시안 9–16 재설계 추적 (2026-12-25)

- 공통 화면: `Theme2Backdrop`, `Theme2GoldButton`, `Theme2OutlineButton`, `Theme2Art`, `Theme2VectorBadge`, `Theme2TopBar`, `Theme2BottomBar` 및 신규 `Theme2Showcase.kt`의 입체 벡터. 홈·기록·공지·더보기 4개 하단 탭, 기존 4개 핵심 기능은 홈에서 계속 진입. 친구/공지/더보기 하단 탭 표시, 검사·결과 집중 화면 숨김.
- 관계별 성향 선택(시안 9): `Theme2SelfScreen` 내부 `Theme2RelationshipSelection`, 사랑/우정/직장/가족 기존 콜백. 로맨스 가든의 관계별 성향에서 관계 선택 화면으로 직접 진입. (2026-12-26 후속 정리: CORE DNA 신규 진입 타일 제거. 심층분석 HOLD 상태는 별도 유지.)
- 관계별 검사(시안 10–13): `Theme2RelationshipLevels`, `Theme2QuestionPage`, `Theme2AnswerScale`, `CompatibilityScreen`의 완료/검토 단계 및 `Theme2CompletionPage`, `Theme2RelationshipSummary`. 실제 응답 방향 비율 및 기존 상세 리포트·공유·복습·관계 도구를 보존. 질문/완료/결과는 검사 내부 상태.
- 로맨스 가든(시안 14): `Theme2RomanceLanding`, `Theme2ShowcaseTile`; 인연 탐색 기존 공개 조건 유지.
- 궁합 분석(시안 15): `Theme2PairScreen`, `Theme2PairExperience`의 기존 실제 친구 선택, 검사 상태·공유 권한·오류 및 광고 정책 유지.
- 친구(시안 16): `FriendRequestsInboxScreen`의 3개 탭, 빈 상태 및 실제 친구 추가/요청 관리.
- 관련 전체 경로: `app/src/main/java/com/lovematchai/Theme2Showcase.kt`, `Theme2Screens.kt`, `Theme2Design.kt`, `Theme2CoreExperience.kt`, `Theme2RelationshipExperience.kt`, `MainActivity.kt`, `Theme2PairExperience.kt`, `RelationshipNetwork.kt` (모두 동일 Kotlin 패키지 경로). 실기기 렌더링은 별도 검증 대상.

## 승인 시안 후속 통일 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 더보기 | 개인·친구·쪽지·공지·지원·설정·관리 메뉴 | `Theme2MoreScreen`, `Theme2SimpleMenuRow`, `theme2MenuArt` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `Theme2Routes.MORE`의 buildList; 기존 관리자/프리미엄 조건과 알림 문구 유지 | 밝은 단일 카드 및 의미별 벡터, 소스 수정 |
| 환경 설정 | 효과음, 계정 및 고객 지원, 로그아웃 | `Theme2SettingsScreen` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 더보기 설정 → 16번 라우트, 기존 콜백 | 디자인 수정 |
| 내 프로필 | 실제 18단계 진행도, 6개 DNA 영역, 칭호/꾸미기 | `Theme2ProfileHeader`, `CharacterProfileOverviewCard`, `PersonalProfileScreen` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 프로필 3번, 계정 실제 레벨·장착 상태, 변경 콜백 유지 | 중복 진행 수치 제거·카드 단순화 |
| 기록·칭호·꾸미기 | 기록 허브 및 실제 검사 이력/보상 화면 | `Theme2RecordsLanding`, `Theme2FeatureHeader`, `ReportInventoryScreen` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 기록 허브에서 11/112/113로 진입 | 입체 벡터·헤더·기록 대표 성향 표시 수정, 실제 기록 유지 |
| 대화 연습 4개 관계 | 주제 선택 및 성격 발견 질문, 선택 피드백, 완료 | `Theme2TrainingLanding`, `Theme2QuestionPracticeScreen` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | `Theme2Routes.TRAINING` → TALK/QUESTION/STORY/GROWTH; 주제·질문·완료는 내부 상태 | 2×2 관계 카드, 주제·질문·완료 디자인 수정; 잠금·문항·피드백·상태 유지 |

- 공통 입체 아이콘 추가: `app/src/main/java/com/lovematchai/Theme2Showcase.kt`의 왕관·설정·편지·방패·고객센터·효과음·옷·보석. 원본 이미지 생성/편집 없이 벡터(Canvas) 구현. 실기기 화면은 미검증.

## 승인 시안 후속: 관계 탐색 및 소통·지원 페이지 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 경로/검증 근거 | 상태 |
|---|---|---|---|---|---|
| 상대 성향 알아보기 | 상대 NBTI 추측, 관계 선택·관찰·결과·공유 | `GuessOtherNbtiScreen` | `app/src/main/java/com/lovematchai/GuessOtherNbti.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 로맨스 가든 `onGuess` → 8번, 기존 질문/결과/공유 콜백 유지 | 월드맵 장식 대신 간결한 제목, 관계별 입체 벡터·라디오, 결과 카드 수정 |
| 인연 탐색 | 공개 회원 목록, 궁합·자기이해 필터, 친구·쪽지·초대 | `MemberDiscoveryScreen`, `MemberDiscoveryCard`, `MemberAvatar` | `app/src/main/java/com/lovematchai/MemberDiscovery.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 15번, `romanticDiscoveryAvailable` 기존 상위 노출 조건, 서버 조건·정렬·페이지 분량·친구/쪽지 콜백 유지 | 무거운 장식 및 중복 안내 제거, 필터/회원 카드 정돈 |
| 쪽지함 | 받은 쪽지·답장, 차단/신고/숨김, 포인트 정책 | `NoteInboxScreen`, `NoteInboxCard`, `Theme2LetterSeal`, `NoteThreadDialog` | `app/src/main/java/com/lovematchai/NoteInbox.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 더보기 → 10번; 대화 상세는 다이얼로그 내부 상태 | 어두운 배너 제거, 입체 편지, 목록 및 상세 색상 정리; 차단 등 기존 동작 유지 |
| 공지사항 | 공지 목록, 읽음 처리, 상세 확인 | `AnnouncementScreen` | `app/src/main/java/com/lovematchai/AnnouncementCenter.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 하단 공지 탭 / 더보기 → 5번, 상세는 내부 상태 | 종류별 입체 벡터, 읽지 않은 상태·제목·본문 정돈 |
| 고객센터 | 신규 문의·답변 내역·추가 메시지 | `CustomerSupportScreen` | `app/src/main/java/com/lovematchai/CustomerSupport.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 더보기 → 4번, 문의 상세 내부 상태; 비관리자 7번 분기도 공유 | 상담 아이콘, 문의 입력/접수 버튼·답변 여부·빈 목록 정돈 |

- 공통 시각 모듈: `app/src/main/java/com/lovematchai/Theme2Showcase.kt`의 `Theme2ServiceHeader`는 각 서비스의 의미에 맞춘 기존 입체 벡터와 간결한 제목/필요한 안내만 표시. 신규 이미지 생성·편집 없음. 실기기 미검증.

## 승인 시안 후속: 검사·리포트·포인트 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 파일 전체 경로 | 진입 경로/검증 근거 | 상태 |
|---|---|---|---|---|---|
| CORE DNA 단계 선택·결과 | 단계 선택, 실제 응답 성향과 일반/전문 리포트 | `Theme2CoreLevels`, `Theme2CoreIntroArtwork`, `Theme2CoreResults`, `Theme2ReportCover`, `Theme2NbtiSection`, `Theme2SpectrumBalance`, `Theme2CoreDimensionGraph`, `Theme2ProfessionalSectionHeading` | `app/src/main/java/com/lovematchai/Theme2CoreExperience.kt` | 기존 CORE DNA 진입 및 내부 결과/스펙트럼/전문 상태 | 입체 벡터·단계 카드·리포트 및 실제 0% 응답 그래프 표시 개선 |
| 심층분석 | 관계 선택, 6개 내면 영역, 답변·저장 | `Theme2InnerScreen`, `InnerMindPanel` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/InnerMindPanel.kt` | 기존 관계 선택 후 `key(relationship)` 질문 화면 | 어두운 배너 및 중첩 장식 제거, 질문 공간 확대 |
| 나의 포인트 | 잔액·광고 적립·새로고침·출석·프리미엄 | `Theme2PointsScreen`, `PointWalletCard` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/PointWallet.kt` | 기존 포인트 지갑 및 출석/프리미엄 콜백 | 잔액 확인 전 미확인 상태 표시, 카드 단순화 |
| 출석 보상 | 일일 출석·포인트 지급 | `AttendanceEventScreen` | `app/src/main/java/com/lovematchai/MainActivity.kt` | 기존 9번, `CloudAdminApi.markAttendance` | 실제 오늘 서버 응답 표시, 연동 없는 장식용 7일 격자 제거 |
| CORE·관계·궁합 전문 리포트 | 일반 내용·잠금 해제·분석 근거 | `ProfessionalReportOverviewCard` | `app/src/main/java/com/lovematchai/ProfessionalReportUnlock.kt` | 기존 전문 리포트 콘텐츠, `professionalReportAvailable`·광고 조건 유지 | Theme 2 전용 제목·색상·구획·잠금 아이콘 정리 |

- 기존 데이터·분석·저장·광고 API와 콜백 유지. 다른 테마 분기 보존. 실기기 미검증.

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


## 검사 중심 홈 화면 1차 재편 (2026-12-25 · 이전 구성 이력)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | 검사 진입 및 보조 기능 분리 | `Theme2HomeScreen`, `TestEntry`, `FeatureEntry` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 앱 하단 홈 탭 → NBTI·ADHD·사이코패스 카드 | 분야별 카테고리로 확장하기 전의 초기 구성 이력. 당시 ADHD·사이코패스는 준비 중 표시를 전제로 문서화했으며, 현재 화면 구성은 아래 분야별 탐색 항목을 기준으로 함. |

## 검사 허브 분야별 탐색 재배치 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 변경 파일 | 연결·표시 기준 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | 분야별 심리·성향 검사 탐색 | `Theme2HomeScreen.categories`, `TestCategory`, `TestEntry` 및 검사 카드의 활성/준비 상태 표시 | `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 앱 하단 홈 탭 → 분야별 검사 카테고리 → 활성 검사 카드의 기존 라우트 | 성격과 관계, 주의력과 행동, 마음 건강, 심리 특성과 대처, 생활 습관의 5개 분야로 구성. 현재 연결된 NBTI·ADHD·사이코패스 성향 자체 검사 3개만 진입 가능하며 나머지는 준비 중으로 비활성 표시. 신규 검사 라우트·문항·채점은 추가하지 않음. |
| 홈·검사 허브 | 검사 기록 및 기존 보조 기능 진입 | `Theme2HomeScreen.features` | `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 분야별 검사 목록 아래 검사 기록 카드 | 기존 기록 진입 및 기타 화면 동작 보존. |


## 검사 기록 페이지 정리 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 검사 기록 | 검사 결과·성향 기록 모아보기 | `Theme2RecordsLanding`, `Theme2Routes.RECORDS` 화면 연결 | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 홈 → 검사 기록 → 나의 리포트(기존 11번 결과 목록) | 기록 화면을 검사 결과 중심으로 단순화. 칭호·꾸미기 진입은 기존 기능을 보존한 채 더보기로 이동. |


## 심리·성향 선별검사 기준 문서 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠·분석 기준 문서 | 성인 ADHD 및 사이코패시 선별도구의 근거·권리·채점·결과 해석 기준 | ASRS-v1.1 6Q, 한국판 E-LSRP 27문항, 공통 리포트와 출시 검증 게이트 | `docs/PSYCHOLOGICAL_SCREENING_SPEC.md` | 홈 검사 허브의 ADHD·사이코패스 준비 중 카드 | 근거와 적용 조건 문서화. 실제 문항·채점 엔진은 미구현. |


## 우울·불안 선별검사 후보 조사 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 조사 | 우울·불안 선별도구 후보 검토 | PHQ-9, GAD-7, K-ANX의 한국어 타당화·응답 기간·안전 대응·권리 확인 | `docs/PSYCHOLOGICAL_SCREENING_SPEC.md` | 향후 검사 허브의 추가 검사 카테고리 후보 | 조사 문서만 갱신. 문항·점수·UI는 미구현. |


## CORE DNA + NBTI 신규 192문항 초안 및 극성 검증 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 질문은행 설계·검증 코드 | 고정 192문항 CORE DNA/NBTI 통합 질문은행 | CoreDnaNbtiQuestionDesign의 16/48/128 단계 데이터, CoreDnaNbtiDraftQuestion.nbtiScoreValue, CoreDnaNbtiQuestionDesignTest의 축 극성 테스트 | app/src/main/java/com/lovematchai/CoreDnaNbtiQuestionDesign.kt; app/src/test/java/com/lovematchai/CoreDnaNbtiQuestionDesignTest.kt; docs/CORE_DNA_NBTI_INTEGRATED_QUESTION_SPEC.md | 신규 질문은행 초안의 기존 NBTI 판정 엔진 호환성 검토 | 192문항 수량과 단계별 16개 영역 커버리지 확인. EI/SN/TF/JP 축 극성 변환 테스트 추가. 라이브 검사에는 아직 연결하지 않음. |


## 검사 허브 단일 1단계 구조 결정 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | NBTI·ADHD·사이코패스 성향 독립 검사 | 검사별 문항은행, 선택지, 독립 채점기, 일반·전문 서술 리포트 | 추후 구현 파일 확정 시 추가 | 홈 검사 허브에서 각 검사 진입; 모든 검사는 각각 단일 1단계로 완료 | 설계 기준 확정. 기존 CORE DNA 3단계 및 192문항 초안과 분리. ADHD·사이코패스 자체 문항은 표준화·진단 도구로 표시하지 않음. 실제 코드 연결 전 문항·채점·리포트 검증 필요. |



## 홈 기능 재배치 — 로맨스 가든·대화 연습 전체 보기 이동 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | 검사 중심 홈 기능 구성 | `Theme2HomeScreen.features` | `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 홈의 함께 이용할 기능 영역 | 로맨스 가든·대화 연습 카드를 홈에서 제외하고 검사 기록만 유지 |
| 전체 보기(더보기) | 보조 기능 진입 메뉴 | `Theme2Routes.MORE` 메뉴 항목 | `app/src/main/java/com/lovematchai/MainActivity.kt` | 하단 더보기 메뉴 | 로맨스 가든과 대화 연습 진입을 이 메뉴로 이동. 기존 화면·라우트·데이터는 유지 |


## 독립 단일 1단계 검사 설계안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | NBTI·ADHD·사이코패스 독립 검사 설계 | 검사별 문항 영역, 5개 정보형 선택지, 독립 채점·일반/전문 리포트 계약 | `docs/ONE_STAGE_TEST_BLUEPRINT.md` | 홈 검사 허브의 NBTI·ADHD·사이코패스 카드 | 단일 1단계 구조와 문항 원칙 문서화. 검사당 24문항은 제안값이며 미확정. 실제 질문·채점·UI 미구현. |


## 단일 1단계 검사 문항 수 승인 및 배분 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현/설계 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | NBTI·ADHD·사이코패스 독립 단일검사 | NBTI 80문항(축별 20), ADHD 18문항(주의·실행 9/활동성·충동 9), 사이코패스 성향 27문항(7/7/7/6) | `docs/ONE_STAGE_TEST_BLUEPRINT.md` | 홈 검사 허브의 각 검사 카드 | 사용자 승인 수량을 설계 기준으로 반영. 실제 질문은행·채점기·UI 미구현. 문항 수는 신뢰도 보증이 아니며 자체 문항의 통계적 검증 필요. 기존 CORE DNA 3단계/192문항 초안과 분리. |


## 독립 단일검사 질문은행 초안 v0.1

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현/설계 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | NBTI·ADHD·사이코패스 독립 단일검사 | NBTI 80개(축별 20), ADHD 18개(6개 영역별 3), 사이코패스 성향 관련 27개(7/7/7/6), 각 문항별 5개 선택지 | `docs/ONE_STAGE_TEST_QUESTION_BANK.md` | 홈 검사 허브의 각 독립 검사 카드 | 질문은행 초안 v0.1. 임시 신호값 포함. 전문가 검토·인지면접·파일럿 전이며 앱 검사·채점 미연결. |


## 신규 단일검사 화면 연결 초안 (2026-12-25 08:11:19 KST)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | 독립 단일검사 진입 | `Theme2HomeScreen`의 NBTI·ADHD·사이코패스 카드 액션 | `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 홈 검사 카드 | 세 카드가 각각 독립 검사 라우트로 연결됨. |
| NBTI 성향 검사 | 단일 단계 질문·결과·일반/전문 리포트 | `OneStageAssessmentScreen(NBTI)`, NBTI 80문항 데이터·임시 채점 | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | 홈 NBTI 카드 → NBTI_TEST | 화면 초안 구현. 기록 저장·공유 미연결, 통계 검증 전. |
| ADHD 성향 체크 | 단일 단계 질문·결과·일반/전문 리포트 | `OneStageAssessmentScreen(ADHD)`, 18문항 데이터·임시 신호 | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | 홈 ADHD 카드 → ADHD_TEST | 화면 초안 구현. 진단 기능 아님. 기록 저장·공유 미연결. |
| 사이코패스 성향 체크 | 단일 단계 질문·결과·일반/전문 리포트 | `OneStageAssessmentScreen(PSYCHOPATHY)`, 27문항 데이터·임시 신호 | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | 홈 사이코패스 카드 → PSYCHOPATHY_TEST | 화면 초안 구현. 진단·위험 예측 아님. 기록 저장·공유 미연결. |


## 단일검사 서술 리포트 1차 개선 (2026-12-25 08:16:22 KST)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| NBTI 성향 검사 | 축별 응답을 연결하는 일반·전문 서술 리포트 | `OneStageScoring.axisDirection`, `OneStageScoring.oneStageSpecializedSynthesis`, `OneStageScoring.analyze` | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | NBTI 단일검사 완료 → 리포트 탭 | 네 축의 생활 속 선택 방향을 연결해 설명하고, 전문 리포트에 축별 응답 근거를 제시. |
| ADHD 성향 체크 | 영역별 생활 패턴 리포트 | `OneStageScoring.domainMeaning`, `OneStageScoring.analyze` | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | ADHD 단일검사 완료 → 리포트 탭 | 여섯 영역을 생활 기능 언어로 해석하며 진단이 아님을 명시. |
| 사이코패스 성향 체크 | 대인·정서·행동 주제별 리포트 | `OneStageScoring.domainMeaning`, `OneStageScoring.analyze` | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | 사이코패스 성향 체크 완료 → 리포트 탭 | 낙인·위험 예측을 피하고 응답 근거와 해석 한계를 제시. |


## 신규 검사 라우트 단위 테스트 기준 갱신 (2026-12-25 08:17:24 KST)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 내비게이션 회귀 테스트 | 신규 단일검사 라우트 범위 검증 | `Theme2DesignIsolationTest.newLandingIdsDoNotReplaceExistingFeatureRoutes` | `app/src/test/java/com/lovematchai/Theme2DesignIsolationTest.kt` | NBTI·ADHD·사이코패스 신규 라우트 114~116 | 기존 100~113 고정 기대값을 실제 신규 범위 100~116으로 갱신. 기존 주요 라우트 보호 assertion 유지. |


## 단일검사 전문 리포트 텍스트 렌더링 보완 (2026-12-25 08:18:17 KST)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| NBTI·ADHD·사이코패스 검사 결과 | Compose 텍스트 리포트 표시 | `OneStageScoring.analyze`의 전문 리포트 영역 제목 | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | 각 검사 완료 → 전문 리포트 탭 | Compose 일반 Text에 Markdown 기호가 그대로 보이지 않도록 영역 제목의 별표 제거. |


## 심리검사 홈 화면 구성 2차 정돈 (2026-12-25 08:29:58 KST)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | 대표 검사 강조 및 분야별 검사 탐색 | \`Theme2HomeScreen\`의 대표 검사 카드, \`expandedCategory\`, 분야별 접이식 섹션, 검사 기록 진입 | \`app/src/main/java/com/lovematchai/Theme2Screens.kt\` | 앱 하단 홈 탭 → 대표 검사 / 관심 분야 / 검사 기록 | 대표 3개 검사를 우선 배치하고 5개 분야는 접이식 탐색으로 정리. 기본 펼침은 성격과 관계. 기존 라우트·준비 중 상태·진단 비대체 안내·검사 기록 연결 유지. Compose 빌드 및 실기기 검증 전. |


## 단일검사 진행·결과 화면 디자인 정돈 (2026-12-25 08:31:29 KST)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| NBTI 성향 검사, ADHD 성향 체크, 사이코패스 성향 체크 | 검사 시작 안내, 단일 문항 진행, 일반·전문 리포트 표시 | \`OneStageAssessmentScreen\`의 시작 아트, 공통 색상 토큰, 진행 표시, 질문 카드, 선택지 배지, 결과 헤더 | \`app/src/main/java/com/lovematchai/OneStageAssessment.kt\` | 홈 대표 검사 → 각 독립 단일검사 라우트 | Theme 2 공통 색상·벡터 스타일을 적용하고 질문과 선택지를 읽기 쉽게 분리. 질문·답변·채점·리포트 데이터 및 일반/전문 탭 분리는 유지. 컴파일·실기기 검증 전. |


## 앱 구조 단순화 — 검사 중심 및 필수 메뉴만 노출 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | 검사 진입과 핵심 내비게이션 | `Theme2Routes.primary`, `bottomDestinations`, `Theme2TopBar` | `app/src/main/java/com/lovematchai/Theme2Design.kt`; `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 홈 하단 내비게이션 및 상단 공통 바 | 하단 메뉴를 홈·검사 기록·공지사항·설정으로 단순화. 상단에서는 설정과 관리자 진입만 제공하고 프로필·전체 메뉴 진입을 제거. 검사 페이지의 기존 라우트와 기능은 삭제하지 않고 핵심 메뉴에서 분리. |
| 검사 기록 | 검사 결과·일반/전문 리포트 이력 | `Theme2RecordsLanding`, `Theme2Routes.RECORDS` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/Theme2Design.kt` | 하단 기록 메뉴 → 나의 리포트 | 검사 결과와 성향 변화 중심 유지. 칭호·꾸미기·보상 메뉴를 기록 영역에 추가하지 않음. |
| 설정 | 계정 정보, 앱 환경, 공지 및 고객 지원 진입 | `Theme2SettingsScreen`, `accountEmail`, 효과음 설정, 공지사항·고객센터 행 | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 하단 설정 → 로그인 계정·효과음·공지사항·고객센터·로그아웃 | 별도 프로필 진입을 제거하고 로그인 이메일을 설정 화면의 계정 정보로 표시. 공지사항과 고객센터는 필수 메뉴로 유지. |
| N/A — 내비게이션 회귀 테스트 | 필수 메뉴 구성 검증 | `Theme2DesignIsolationTest`의 기본 탭·선택·표시 테스트 | `app/src/test/java/com/lovematchai/Theme2DesignIsolationTest.kt` | `Theme2Routes.primary`, `bottomDestinations`, `bottomSelected`, `hideBottom` | 홈·기록·공지·설정 4개 메뉴 구성을 기대값으로 갱신하고 고객센터 진입 시 설정 탭 선택을 검증. |


## 필수 메뉴 내비게이션 선택 상태 보완 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 기록·공지사항·설정·고객센터 | 하단 내비게이션의 현재 메뉴 표시 | `Theme2BottomBar.active` | `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 설정에서 고객센터로 이동한 경우 포함 | 고객센터(4)와 설정(16) 화면에서 설정 탭이 선택되도록 보완. |


## 고객센터 뒤로가기 경로 보완 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 고객센터 | 설정 하위 화면 내비게이션 | `Theme2Routes.parent(4)` | `app/src/main/java/com/lovematchai/Theme2Design.kt`; `app/src/test/java/com/lovematchai/Theme2DesignIsolationTest.kt` | 설정 → 고객센터 → 뒤로가기 | 고객센터의 부모 화면을 설정(16)으로 지정하고 회귀 테스트 추가. |


## 검사 허브 카테고리 제목 Kotlin 문자열 컴파일 오류 수정 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈·검사 허브 | 검사 분야별 카테고리 카드 | 카테고리 검사 수·펼침 상태 텍스트 보간 | `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 홈 검사 허브의 접힘/펼침 카테고리 카드 | Kotlin 문자열에서 보간 기호가 이스케이프되어 내부 따옴표가 구문 오류를 일으키던 부분을 정상 문자열 보간으로 수정. |


## 2026-12-25 — 하단 메뉴를 홈·검사·리포트·설정으로 재구성

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 홈 | 대표 검사 유입, 관심 분야 안내, 리포트 재방문 | `Theme2HomeScreen`의 대표 검사 카드, 분야 바로가기, 전체 검사 CTA, 리포트 카드 | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 하단 홈 → 대표 검사/전체 검사/나의 리포트 | 기존 Theme 2 라벤더·핑크·벡터 아트·둥근 카드 유지. 홈에는 대표 검사와 관심 분야 바로가기만 남겨 정보 밀도를 조절하고 전체 검사 목록은 검사 탭으로 분리. |
| 검사 | 분야별 심리·성향 검사 탐색 | `Theme2TestHubScreen`, `TestEntry`, `TestCategory`, `expandedCategory` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/Theme2Design.kt` | 하단 검사 → 5개 분야·21개 주제 접이식 목록 → 활성 검사 라우트 | 기존 5개 분야·21개 주제와 활성/준비 중 상태 보존. NBTI·ADHD·사이코패스 성향 검사만 현재 실행 가능. |
| 리포트 | 일반·전문 리포트와 검사 결과 이력 | 기존 `ReportInventoryScreen`의 section 11, `Theme2Routes.bottomDestinations` | `app/src/main/java/com/lovematchai/MainActivity.kt`; `app/src/main/java/com/lovematchai/Theme2Design.kt` | 하단 리포트 → 기존 결과/리포트 목록 | 기존 리포트 화면과 데이터 흐름을 직접 연결하고 기록 랜딩을 한 단계 거치지 않도록 함. |
| 설정 | 계정, 앱 환경, 공지사항, 고객센터 | `Theme2SettingsScreen`, `Theme2Routes.parent(4/5)`, `Theme2BottomBar.active` | `app/src/main/java/com/lovematchai/Theme2Screens.kt`; `app/src/main/java/com/lovematchai/Theme2Design.kt`; `app/src/main/java/com/lovematchai/MainActivity.kt` | 하단 설정 → 공지사항/고객센터 | 공지사항은 설정의 기존 항목으로 유지. 공지·고객센터 화면에서도 하단 설정 메뉴가 선택되며, 설정 화면으로 뒤로가기 가능. |


## 하단 메뉴 재배치 회귀 테스트 보완 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 내비게이션 단위 테스트 | 홈·검사·리포트·설정 하단 탭과 집중 화면 표시 조건 | `Theme2RouteTest.bottomNavigationStaysOnPrimaryHubsAndHidesOnFocusedPages` | `app/src/test/java/com/lovematchai/theme2/Theme2RoutesTest.kt` | 하단 내비게이션 4개 목적지 및 검사·리포트·설정 하위 화면 | 기존 홈·기록·공지·전체 메뉴 기대값을 신규 홈·검사·리포트·설정 구조에 맞게 갱신. |


## 추가 마음 건강 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 우울감·기분 변화 자기이해 검사 | MOOD-01~MOOD-12, 4개 측정 영역, 5단계 빈도 응답 초안 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | PHQ-9 한국어판 및 한국 일반 인구 검증 연구를 구조 참고자료로 사용 | 자체 문항 초안 작성. PHQ-9 동등성·진단·임상 절단점 주장 없음. 사용자 승인, 전문가 검토, 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 불안·걱정 반응 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 불안·걱정 반응 자기이해 검사 | ANX-01~ANX-12, 4개 측정 영역, 최근 14일 5단계 빈도 응답 초안 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국어판 GAD-7 및 K-ANX 개발·타당화 연구 참고 | 자체 문항 초안 작성. 표준 도구 동등성·진단·임상 절단점 주장 없음. 사용자 승인, 전문가 검토, 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 강박적 사고·행동 패턴 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 강박적 사고·행동 패턴 자기이해 검사 | OCD-01~OCD-12, 4개 측정 영역, 최근 한 달 5단계 불편·간섭 응답 초안 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 OCI-R-K 및 DOCS-K 타당화 연구 참고 | 자체 문항 초안 작성. 표준 도구 동등성·진단·임상 절단점 주장 없음. 사용자 승인, 전문가 검토, 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 사회적 상황 긴장·회피 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 사회적 상황 긴장·회피 자기이해 검사 | SOC-01~SOC-12, 평가 걱정/대화 긴장/주목 상황 부담/회피·신체 반응의 4개 영역 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국 표본 SPIN 요인구조 연구 및 2026년 K-SPIN 타당도 연구 참고 | 자체 문항 초안. 표준 도구 문항·채점·절단점 복제 및 진단·선별 성능 주장 없음. 상황 미경험은 결측 보존. 사용자 승인, 전문가 검토, 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 가까운 관계에서의 애착 패턴 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 성인 애착 패턴 자기이해 검사 | ATT-A01~ATT-A08 관계 불안, ATT-V01~ATT-V08 친밀감 회피, 관계 맥락 선택 및 미경험 결측 처리 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 ECR-R 불안·회피 2차원 연구 및 K-SAAM 상태 애착 타당화 연구 참고 | 자체 문항 초안. 고정 네 유형 판정·표준 도구 동등성·진단 주장 없음. 사용자 승인, 전문가 검토, 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 자존감·자기존중감 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 자존감·자기존중감 자기이해 검사 | SE-01~SE-16, 자기 수용/자기 신뢰/실수 후 자기 대우/비교·외부 평가의 4개 검토 영역 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 K-RSES 성인 신뢰도·타당도 연구, 국내 RSES 문항수준 분석, 한국 성인 자존감 구성요인 탐색 연구 참고 | 자체 문항 초안. 표준 도구 동등성·임상 판정 주장 없음. 사용자 승인, 전문가 검토, 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 스트레스·부담감 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 스트레스·부담감 자기이해 검사 | STR-01~STR-16, 요구·부담 누적/통제감·예측 가능성/대처·회복 자원/일상 기능 영향의 4개 검토 영역 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 PSS-K 대학생 타당화 연구 및 성인 K-PSS-11 타당화 연구 참고 | 자체 문항 초안. 표준 도구 동등성·진단·임상 절단점 주장 없음. 사용자 승인, 전문가 검토, 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 번아웃·소진 패턴 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 번아웃·소진 자기이해 검사 | BO-01~BO-16, 에너지 고갈/심리적 거리/집중·사고 조절/정서 조절의 4개 검토 영역 및 주된 역할 맥락 선택 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 국내 K-BAT 예비 타당화, 한국판 MBI-GS 및 K-CBI 타당화 연구 참고 | 자체 문항 초안. 직무 표본의 표준도구와 동등성·진단·임상 절단점 주장 없음. 역할 맥락별 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 수면 패턴·수면의 질 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 수면 패턴·수면의 질 자기이해 검사 | SL-01~SL-16, 잠들기·수면 유지/수면 리듬·환경/주관적 수면의 질·회복감/낮 시간 기능·졸림의 4개 검토 영역 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 PSQI-K 및 ISI-K 타당화 연구, 한국 성인 수면 평가도구 연구 참고 | 자체 문항 초안. 표준 도구 동등성·진단·임상 절단점 주장 없음. 전문가 검토·인지면접·파일럿 전. 앱 연결·UI 미구현. |


## 음주 습관·음주로 인한 생활 영향 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 음주 습관·음주로 인한 생활 영향 자기이해 검사 | ALC-01~ALC-12, 음주 빈도·양상/음주 동기·상황/조절 경험/다음 날 영향·생활 결과 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국어판 AUDIT-K·AUDIT-C 관련 국내 연구 및 WHO AUDIT 활용 지침 참고 | 자체 문항 초안. 표준 도구 문항·응답·채점·절단값 복제 및 진단·선별 성능 주장 없음. 음주 미경험은 해당 없음·결측 처리. 사용자 승인, 전문가 검토, 인지면접 및 파일럿 전. 앱 연결·UI 미구현. |


## 식습관·섭식 패턴 자기이해 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 식습관·섭식 패턴 자기이해 검사 | ATE-01~ATE-16, 식사 리듬·몸의 신호/감정과 식사/외부·사회적 단서/제한·조절 경험과 생활 영향, 비점수 안전 확인 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 DEBQ 초기 타당화 연구, 한국 성인 섭식행동 연구 및 섭식절제 구성개념 연구 참고 | 자체 문항 초안. DEBQ/EDE-Q 등 표준 도구의 문항·채점·절단값 복제 및 진단·선별 성능 주장 없음. 다양한 집단의 전문가 검토·인지면접·파일럿 전. 앱 연결·UI 미구현. |


## 공황 반응·갑작스러운 불안 자기이해 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 공황 반응·갑작스러운 불안 자기이해 검사 | PAN-01~PAN-16, 갑작스러운 반응/감각 해석과 재발 걱정/회피와 안전 행동/회복과 일상 영향, 비점수 맥락 확인 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 PDSS의 평가 범위 및 국내 다기관 공황장애 신체 증상 연구 참고 | 자체 문항 초안. PDSS 문항·채점·절단값 복제 및 진단·선별 성능 주장 없음. 신체질환 감별과 응급 안내 전문가 검토, 인지면접·파일럿 전. 앱 연결·UI 미구현. |


## 외상 후 스트레스 반응 자기이해 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 외상 후 스트레스 반응 자기이해 검사 | TR-01~TR-16, 재경험/회피/감정·관계 변화/경계·생활 영향 및 비점수 경험 분기 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 PCL-5 및 K-PC-PTSD-5 국내 타당화 연구 참고 | 자체 문항 초안. 표준 도구 문항·채점·절단값 복제 및 진단·선별 성능 주장 없음. 경험 세부 진술을 요구하지 않으며 트라우마 인지적 전문가·당사자 자문, 인지면접·파일럿 전. 앱 연결·UI 미구현. |


## 양극성 기분 변화 자기이해 검사 질문은행 초안 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — 검사 콘텐츠 설계 문서 | 양극성 기분 변화 자기이해 검사 | BIP-01~BIP-16, 기분·에너지·수면 욕구/생각·활동 속도/자신감·충동적 선택/지속·반복·기능 영향, 비점수 맥락·안전 확인 | `docs/ADDITIONAL_TEST_QUESTION_BANK.md` | 한국판 K-MDQ·HCL-32 타당화 자료 및 국가정신건강정보포털 참고 | 자체 문항 초안. 표준 도구 문항·응답·채점·절단값 복제 및 진단·선별 성능 주장 없음. 전문가 검토·인지면접·파일럿 전. 앱 연결·UI 미구현. |


## 브랜드 변경 — NBTI 종합심리검사

- 홈·검사 탐색·로그인/회원가입: `Theme2BrandLockup` → `Theme2Design.BRAND_NAME`, `ic_nbti_lovematch.xml`. 기존 공통 브랜드 연결을 유지하고 이름·심벌만 변경한다.
- Android 런처 및 공유 카드: `app/src/main/AndroidManifest.xml`의 label과 기존 drawable, `MainActivity.drawBrandHeader` 및 공유 문구. 내부 drawable 이름·앱 패키지·기능 ID를 유지한다.
- 관리자·공지·고객센터·친구/인연 탐색·쪽지·추천/초대·상대 성향·프리미엄 및 공통 메뉴/알림: 기존 화면의 브랜드 표시 문구만 변경한다. 번역 키와 해당 번역도 함께 갱신한다.


## 2026-12-25 — B안 네온 디자인 및 추가 질문은행 검토 경로

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 | 상태 |
|---|---|---|---|---|
| 로그인·회원가입·비밀번호 찾기 | 인증 화면 디자인 | AuthGate, NeonBrand, NeonBackdrop | `app/src/main/java/com/lovematchai/AuthScreen.kt`, `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt` | 인증 API 그대로, 화면 변경 |
| 홈·검사 허브 | 4가지 주요 검사 및 기존 21개 주제 | Theme2HomeScreen, Theme2TestHubScreen, NeonFeaturedCard, NeonMenuRow | `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 실제 메뉴 연결 유지, 문항 없는 경계선 특성은 준비 중 |
| 단일검사·결과 | 기존 NBTI·ADHD·사이코패스 문항/리포트 | OneStageAssessmentScreen, NeonCompletionRing | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | 기존 문항·채점·서술 유지, 벡터 레이아웃 변경 |
| 추가 검사 검토 | 추가 18개 자체 제작 검사 응답·영역 분석·일반/전문 리포트 | `DraftAssessmentBank`, `DraftAssessmentEngine`, `DraftAssessmentScreen` | `app/src/main/java/com/lovematchai/DraftAssessmentBank.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScoring.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScreen.kt` | 18개 256문항 전체 응답 규칙 연결 및 실제 응답 기반 결과 생성; 일반 사용자 공개, 가상 샘플 미리보기만 관리자/디버그 전용; 자체 제작 자기이해 참고용 |
| 공통 내비게이션·설정·기존 리포트 보관함 | 실제 진입 및 기록 시각화 | Theme2Routes, Theme2TopBar, Theme2BottomBar, Theme2SettingsScreen, ReportInventoryScreen, GrowthJourneySummaryCard | `app/src/main/java/com/lovematchai/Theme2Design.kt`, `app/src/main/java/com/lovematchai/Theme2Screens.kt`, `app/src/main/java/com/lovematchai/MainActivity.kt` | 메뉴/인증/저장 정책 유지; 추가 검사 경로 118~135, 일반 사용자 접근 및 가상 샘플 미리보기 관리자/디버그 제한 유지 |


## 2026-12-25 — 21개 검사 전체 질문·리포트 UI 테스트 연결

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 상태 |
|---|---|---|---|---|
| 홈·검사 허브 | 기존 21개 검사 탐색 | Theme2Routes.testCategoryRoutes, Theme2HomeScreen, Theme2TestHubScreen | `app/src/main/java/com/lovematchai/Theme2Design.kt`, `app/src/main/java/com/lovematchai/Theme2Screens.kt` | 5개 분야 21개 고유 경로, 기존 메뉴 유지 |
| 추가 검사 질문·리포트 | 18개 자체 제작 검사 문항·응답·영역별 점수화·일반/전문 서술 리포트 | `DraftAssessmentBank.tests`, `DraftAssessmentEngine.ruleFor/analyze`, `customRule`, `generalNarrative`, `professionalNarrative`, `DraftAssessmentScreen` | `app/src/main/java/com/lovematchai/DraftAssessmentBank.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScoring.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScreen.kt`, `app/src/main/java/com/lovematchai/AssessmentEvidenceTags.kt` | 18개 검사 총 256문항. 문항별 답변 규칙·측정 지표·채점 방향을 정의하고 판단 어려움 응답은 점수에서 제외, 맥락/안전 항목은 숫자 점수와 분리. 실제 응답 기반 일반/전문 서술 생성. 일반 사용자 이용 가능; 가상 샘플 미리보기는 관리자/디버그 전용. 표준화·신뢰도·타당도 검증 전의 자체 제작 자기이해 도구로 진단에 사용하지 않음. |
| 기존 단일검사 질문·리포트 | 샘플 리포트 미리보기 | OneStageAssessmentScreen | `app/src/main/java/com/lovematchai/OneStageAssessment.kt` | 기존 125문항 및 scoring 불변, 디버그 APK에서 가상 샘플 결과 확인 |
| N/A — 검증 | 메뉴와 문항·테스트 권한 검증 | DraftAssessmentBankTest, Theme2DesignIsolationTest | `app/src/test/java/com/lovematchai/DraftAssessmentBankTest.kt`, `app/src/test/java/com/lovematchai/Theme2DesignIsolationTest.kt` | 전체 route IDs, 기존/임시 문항 수, 더미 응답 및 미응답 구분, 디버그/관리자 제한 테스트 추가 |


## 2026-12-25 — 관리자 검사 노출 설정

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 상태 |
|---|---|---|---|---|
| 관리자페이지 | 검사 노출·대표 검사 순서 설정 | AssessmentVisibilityAdminPanel, CloudAdminApi.assessmentVisibility/saveAssessmentVisibility | `app/src/main/java/com/lovematchai/AdminCenter.kt`, `app/src/main/java/com/lovematchai/AssessmentVisibilityAdminPanel.kt` | 최고·운영 관리자 전용 탭, 21개 공개 스위치, 공개 중 최대 4개 대표 순서, 일괄 저장·취소, 숨김 검사 관리자 테스트 |
| 홈·검사 허브 | 대표·전체 검사 목록 필터 | AssessmentVisibility, AssessmentMenuCatalog, AssessmentVisibilityCache, Theme2HomeScreen, Theme2TestHubScreen, LoveMatchApp | `app/src/main/java/com/lovematchai/AssessmentVisibility.kt`, `app/src/main/java/com/lovematchai/Theme2Screens.kt`, `app/src/main/java/com/lovematchai/MainActivity.kt` | 홈·주요 검사 같은 설정, 전체 검사 카테고리 숨김, 서버 조회 및 마지막 확인 설정 캐시. 질문·리포트 기록과 초안 테스트 권한은 그대로 |
| N/A — 서버 설정 | 검사 노출 싱글턴·관리자 검증 | get_assessment_visibility, admin_set_assessment_visibility, private.require_admin | `supabase/migrations/20261225071716_assessment_visibility_settings.sql` | 실제 서버 마이그레이션 적용, 공개 조회·권한 제한·순서·중복/숨김 불허·전체 숨김 검증 및 테스트 롤백 |
| N/A — 코드 검증·최종 빌드 정책 | 단위 테스트·수동 APK workflow | AssessmentVisibilityTest, Theme 2 validation, Theme 2 Android APK Build | `app/src/test/java/com/lovematchai/AssessmentVisibilityTest.kt`, `.github/workflows/theme2-validation.yml`, `.github/workflows/android.yml` | 중간 APK 생성 생략 |


### 네온 시안 B 공통 UI 및 검사 플로우 (2026-12-25)
- `NeonAssessmentDesign.kt`: 공통 네온 팔레트·21개 검사 심벌·질문 선택·진행 현황·리포트 탭.
- `LoveMatchTheme.kt`, `Theme2Design.kt`, `Theme2Screens.kt`, `Theme2Showcase.kt`: 단일 Theme 2 디자인, 홈 관리자 진입·공통 화면/버튼/팝업.
- `OneStageAssessment.kt`, `DraftAssessmentScreen.kt`, `AssessmentVisibility.kt`: 기존 질문·분석과 노출 정책 유지, 검사별 심벌·질문 탐색 UI 통일.
- `MainActivity.kt`: 기존 저장형 리포트의 요약·상세·활용 가이드 탭; 샘플 결과 미합산.
- `AuthScreen.kt`, `AdminCenter.kt`, `AnnouncementCenter.kt`, `CustomerSupport.kt`, `Theme2CoreExperience.kt`, `Theme2PairExperience.kt`, `Theme2RelationshipExperience.kt`: 인증 및 기존 하위 화면 색상 정리.
- `NeonAssessmentDesignTest.kt`: 네온 라우트·팔레트·21개 고유 아이콘 계약 검증.


### 2026-12-25 — B안 설정·공지사항·고객센터 하위 화면 정리 (ACTIVE)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 상태 |
|---|---|---|---|---|
| 설정 (16) | 환경 설정·계정·서비스 안내 | Theme2SettingsScreen, NeonSymbol(sound/account/notice/support) | `app/src/main/java/com/lovematchai/Theme2Screens.kt`, `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt` | 기존 효과음·로그인 계정·공지·문의·로그아웃 콜백 유지; B안 아이콘·텍스트·보조 버튼 정리 |
| 공지사항 (5) | 공지 목록·상세·미확인 상태 | AnnouncementScreen, NeonServiceIntro, NeonSymbol | `app/src/main/java/com/lovematchai/AnnouncementCenter.kt`, `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt` | 기존 공지 조회·읽음 처리 그대로, 네온 심벌 및 날짜 대비 적용 |
| 고객센터 (4) | 문의 작성·내역·답변 | CustomerSupportScreen, NeonServiceIntro, NeonAction, NeonSymbol | `app/src/main/java/com/lovematchai/CustomerSupport.kt`, `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt` | 기존 문의 7개 종류/계정 권한/RPC 그대로; 3/2/2 칩 배치, 진행 표시·접수/답변 버튼 통일 |
| 관리자 (7), RETIRED·HOLD | 이번 디자인 범위 제외 | N/A | 변경 없음 | 사용자 추가 요청에 따라 관리자페이지 제외; 미사용·보류 메뉴 보존 |


### 2026-12-25 — B안 21개 검사 질문·진행·리포트 공통 UI 보완 (ACTIVE)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 상태 |
|---|---|---|---|---|
| 21개 검사 상세·문항·진행률 (114–116, 118–135) | 검사별 심벌, 선택 UI와 이동 | NeonAssessmentIntro, NeonQuestionProgress, NeonQuestionPrompt, NeonQuestionChoice, NeonQuestionNav, NeonProgressPage, OneStageAssessmentScreen, DraftAssessmentScreen | `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt`, `app/src/main/java/com/lovematchai/OneStageAssessment.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScreen.kt` | 동일한 네온 상세·문항 디자인, 선택 접근성 및 스크롤 위치 분리, 실제 문항/선택값/이동/테스트 권한 유지 |
| 21개 검사 결과 (화면 내부 상태) 및 내 리포트 공통 컴포넌트 | 응답 기록, 일반/전문 탭, 시도별 기록 식별·암호화 보관 및 질문은행 버전 전환 | `NeonReportOverview`, `NeonCompletionRing`, `NeonResponseMeter`, `NeonReportTabs`, `DraftAssessmentScreen.reportId/reportCreatedAt`, `normalizeDraftAnswerList`, `AssessmentArchiveSession.add`, `assessmentArchiveCanPersist` | `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt`, `app/src/main/java/com/lovematchai/OneStageAssessment.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScreen.kt`, `app/src/main/java/com/lovematchai/AssessmentArchive.kt` | 검사별 강조색, 작은 화면/큰 글자 대응, 스킵·불확실 응답과 점수화 응답 구분. 질문은행 증가 시 기존 rememberSaveable 답변은 보존하고 신규 문항은 미응답으로 패딩한다. 완료된 구버전 세션에 기존 보관 스냅샷이 있으면 새 reportId의 새 시도로 분리하며 기존 record ID는 덮어쓰지 않는다. 보관함 JSON 스키마는 유지. 가상 샘플 미리보기는 관리자/디버그 세션 전용이며 영구 보관 제외. 자체 제작 자기이해 도구로 진단에 사용하지 않음. |
| N/A — 검증 | 진행·응답률 UI 경계 테스트 | NeonAssessmentDesignTest.responseDisplayFractionIsBoundedAndHandlesEmptyData | `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt` | 음수/0/부분/초과 응답 수 경계 단위 테스트 추가 |


### 2026-12-25 — ACTIVE 내 리포트 보관함 기록 구분 및 가독성

- 앱 페이지 11 (내 리포트) → 저장된 기존 검사 기록 → `ReportInventoryScreen`의 `section == 11` 표시 분기: 기존 15단계 검사와 현재 21개 검사의 진행률/리포트 구분, 저장된 기록 건수, 최신 통합과 상세 선택 기록 구분, 빈 상태·유사도/축/날짜 텍스트 확대. 동일 기록 데이터·기존 채점·조회·선택 유지. `app/src/main/java/com/lovematchai/MainActivity.kt`.
- 공유 성장·칭호·꾸미기 페이지는 그대로 보존; ACTIVE 보관함에서만 칭호 안내 대신 기존 검사 기록 정보를 표시. 관리자·RETIRED/HOLD 독립 페이지 변경 없음. 신규 검사 결과 저장·권한을 변경하거나 신규 테스트를 저장된 결과로 합산하지 않음.


### 2026-12-25 — B안 로그인·홈·검사 허브·ACTIVE 공통 내비게이션 보완

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 상태 |
|---|---|---|---|---|
| 로그인/회원가입/비밀번호 찾기/게스트 | 인증 진입 UI | AuthGate의 대기·비로그인 분기, NeonBrand, NeonReportTabs | `app/src/main/java/com/lovematchai/AuthScreen.kt`, `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt` | 브랜드 로딩, 키보드 여백, 선택 탭/처리 상태/게스트 버튼 정리; 인증 검증·RPC 및 권한/국가 제한 유지 |
| 홈 (0) | 주요 검사 카드 및 리포트 바로가기 | Theme2HomeScreen, NeonBrand, NeonFeaturedCard | `app/src/main/java/com/lovematchai/Theme2Screens.kt`, `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt` | 기본 2열의 각 행 높이 통일, 좁은 화면/큰 글자 1열, 기존 노출 검사와 순서 유지 |
| 검사 허브 (117) | 주요/전체 검사·5개 분류 | Theme2TestHubScreen, Theme2TestCategoryRow, NeonMenuRow, NeonReportTabs | 위 두 UI Kotlin 파일 | 분류 헤더 및 펼침 상태 구분, 현재 노출 검사 개수·접근성, 숨겨진 분류의 초기 펼침 보정. 기존 21개 목록·권한/노출 정책 보존 |
| ACTIVE 상단/하단 내비게이션 | 뒤로·홈, 홈/검사/리포트/설정 | Theme2TopBar ACTIVE 분기, Theme2BottomBar, NeonSymbol(back/nav_test/tint) | 위 두 UI Kotlin 파일 | 간결한 상단, 긴 제목 최대 두 줄, 선택된 하단 탭 구별 및 접근성 보완; 이동과 기존 관리자 진입 콜백 불변. 관리자 및 RETIRED/HOLD 독립 페이지의 상단 분기 보존 |


### 2026-12-25 — B안 ACTIVE 세부 화면 상단 투명화

- 앱 페이지: 검사 허브(117), 21개 검사 상세·진행·결과(114–116, 118–135), 내 리포트(11), 설정(16), 공지(5), 고객센터(4). 대형 모듈: 상단 이동 및 전체 배경. 세부 모듈: `Theme2Routes.usesTransparentHeader`, `Theme2TopBar`의 ACTIVE 분기, `MainActivity`의 공통 Box/Scaffold 및 기존 `Theme2Backdrop`. 파일: `app/src/main/java/com/lovematchai/Theme2Design.kt`, `app/src/main/java/com/lovematchai/Theme2Screens.kt`, `app/src/main/java/com/lovematchai/MainActivity.kt`. 기존 네온 배경을 상단과 본문 전체에 한 번만 표시; 별도 상단 배경 제거, 기존 아이콘/제목/관리자 진입·안전 여백/하단 숨김 유지. 홈·관리자·RETIRED/HOLD의 기존 화면 구성·배경은 유지.
- 검증: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt`의 `onlyActiveUserDetailRoutesUseTransparentHeader` — 예상 26개 세부 라우트 일치, 홈 및 관리자/미정의 라우트 제외, 검사 진입 하단 숨김과 루트 하단 노출 유지.


### 2026-12-25 — ACTIVE 21개 검사 전문 리포트 보상형 광고 잠금

- 앱 페이지: 21개 검사 결과 (114–116, 118–135) → 일반/전문 리포트 선택 → `AssessmentReportTabs`, `assessmentReportCanOpen`, `assessmentReportAdUnitId`. 파일: `app/src/main/java/com/lovematchai/AssessmentReportAdGate.kt`, `app/src/main/java/com/lovematchai/OneStageAssessment.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScreen.kt`, `app/src/main/java/com/lovematchai/MainActivity.kt`. 실제 광고 보상 콜백 완료 시 해당 결과의 전문 내용 표시. 이미 해제한 같은 결과 내 탭 재이동은 광고 없음; 재검사·다른 결과는 새 잠금. 일반 리포트 자유 열람, 오류/중도 종료 시 일반 유지 및 재시도. 기존 18개 초안 접근 권한과 비진단 표시 유지, 샘플·초안·디버그에서는 테스트 광고 ID만 사용. 새 서버 결과/보상/포인트 저장 없음.
- 앱 페이지: 관리자 (7) → 광고 설정 → 기존 전체 광고 및 전문 리포트 해제 광고 스위치와 `AdRuntimeConfigApi` 서버 설정을 재사용. 파일: `app/src/main/java/com/lovematchai/AdminCenter.kt`. 전체 OFF 또는 전문 OFF면 전문 리포트 광고 없이 열림; 국가/관리자 테스트 정책 유지. 실제 운영 설정값은 변경하지 않음.
- 검증: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt`의 전문 리포트 권한 결정 및 테스트 광고 분리 단위 테스트 추가.


### 2026-12-25 — ACTIVE 리포트 보관함 작은 카드 및 선택 상세

- 앱 페이지: 내 리포트(11) → 작은 카드 그리드 → `AssessmentArchiveScreen`, `AssessmentArchiveCard`, `assessmentArchiveCards`, `AssessmentReportContent`. 일반/전문 리포트를 검사 완료 건별로 각각 별도 카드(검사명·종류·날짜·잠금 상태)로 나열, 선택 시 해당 리포트 전용 상세 화면으로 전환. 뒤로가기 시 카드 목록 복귀. 기존 CORE DNA·관계별 과거 기록은 독립 카드로 기존 `ReportInventoryScreen`을 연결하여 보존.
- 앱 페이지: 21개 검사 완료 결과 → `OneStageAssessmentScreen`, `DraftAssessmentScreen`, `AssessmentArchiveSession`, `AssessmentArchiveStorage`. 기존 3개 자체 검사 실응답 완료 시 실제 생성된 일반/전문 결과와 영역 표시 자료를 1개 고유 결과 ID의 기기 보관 기록으로 저장. 기존 18개 초안 및 샘플은 비진단 테스트 전용·로그인 세션 메모리 한정, 실제 기록과 별개. 계정/프로젝트별 파일 분리, noBackupFilesDir 및 Android Keystore AES-GCM 사용; 서버 결과 업로드 없음. 재검사마다 고유 기록; 기존 기록을 덮거나 레거시 보관 이력에서 제거하지 않음.
- 앱 페이지: 검사 결과 및 보관함 전문 상세 → `AssessmentReportTabs`의 초기 전문 선택·저장된 광고 보상 여부·광고 완료 콜백. 같은 저장된 리포트의 SDK 보상 해제 기록이 유지되므로 보관함에서 재광고 없이 열람 가능; 관리자 기존 광고 OFF 정책 직접 열람 유지. 일반 리포트 항상 무료.
- 변경 파일: `app/src/main/java/com/lovematchai/AssessmentArchive.kt`, `app/src/main/java/com/lovematchai/AssessmentReportAdGate.kt`, `app/src/main/java/com/lovematchai/OneStageAssessment.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScreen.kt`, `app/src/main/java/com/lovematchai/MainActivity.kt`, `app/src/main/java/com/lovematchai/Theme2Screens.kt`. 기존 사용자 주도 계정 삭제 성공 경로에는 신규 로컬 자료·키 정리만 추가. 관리자 및 미사용 메뉴 디자인은 변경하지 않음.
- 검증: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt` 카드 2종·재검사 별도 ID·미완료/초안/샘플 영구 저장 제외 단위 테스트.


### 2026-12-25 — ACTIVE 21개 검사 다시 하기 보상형 광고

- 앱 페이지: 21개 검사 시작 및 결과(114–116,118–135) → 최초 검사 무료·완료된 검사 다시 하기 → `AssessmentStartOrRetakeAction`, `assessmentHasCompletedBefore`, `assessmentRetakeNeedsGate`, `AssessmentAdsSdk` 공용 광고 처리 잠금, `OneStageAssessmentScreen`, `DraftAssessmentScreen`의 시도별 `attemptAuthorized`. 파일: `app/src/main/java/com/lovematchai/AssessmentReportAdGate.kt`, `app/src/main/java/com/lovematchai/OneStageAssessment.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScreen.kt`. 완료 기록으로 시작 화면에서도 재검사 판정, 결과 하단 버튼에도 동일 광고 정책 연결. 광고 보상 및 화면 닫힘 후 새 검사 진행, 전체 광고 OFF/국가·관리자 광고 OFF는 무료, 로딩 및 중도 종료 실패 시 기존 결과/답안 그대로 유지. 현재 시도 내 이동/시작 복귀에는 재광고 없음; 다음 완료 후 새 시도는 재검사 정책 적용. 초안/샘플/디버그는 테스트 광고만, 샘플은 실제 첫 시험 완료 이력으로 세지 않음.
- 앱 페이지: 내 리포트(11) → 일반/전문 상세 하단 → `AssessmentArchiveScreen`의 다시 하기 → 현재 노출 및 권한에 맞는 검사 시작 페이지로 이동. `app/src/main/java/com/lovematchai/AssessmentArchive.kt`, `app/src/main/java/com/lovematchai/MainActivity.kt`. 검사 시작에서 동일 광고 게이트 적용; 숨겨진 검사 재노출 없음.
- 앱 페이지: 관리자(7) 광고 설정 → 재검사는 기존 전체 광고 정책을 사용하며 전문 리포트 스위치와 독립, 동일 보상형 광고 단위 ID 사용을 안내. `app/src/main/java/com/lovematchai/AdminCenter.kt`. 서버 운영값·RPC·광고단위 ID/다른 메뉴 변경 없음.
- 검증: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt` 완료 판별(실결과/샘플/초안/다른 검사/미완료)과 시도 승인 후 중복 잠금 제거 테스트.


### 2026-12-25 — ACTIVE 전문 리포트 매번 보상형 광고 열람

- 앱 페이지: 21개 검사 결과 (114–116,118–135) 및 내 리포트(11)의 21개 검사 전문 카드 상세. 대형 기능 모듈: 전문 리포트 열람, 광고 운영 정책. 세부 모듈: `AssessmentReportTabs`, `assessmentReportCanOpen`, `AssessmentArchiveScreen`, `OneStageAssessmentScreen`, `DraftAssessmentScreen`. 전문 탭 또는 전문 카드에 진입할 때마다 기존 서버 광고 설정을 확인하고 해당 열람의 SDK 보상 및 광고 닫힘 후만 전문 내용 표시. 일반 탭 이동/상세 종료 시 보상은 폐기; 같은 화면에서 스크롤·재구성은 무료. 과거 저장된 unlocked 필드는 파일 호환용으로 보존하되 권한에 사용하거나 새 보상으로 기록하지 않음. 보관 카드에는 매번 광고 후 열기 또는 조건 확인 표시. 기존 검사·보고서 보관 데이터와 재검사 광고 정책 보존.
- 관리자(7) → 기존 전문 리포트 광고 스위치의 열람 정책 안내만 수정. 전문 또는 전체 OFF면 매 열람 무료; 국가/관리자 테스트 정책 유지. 서버 스위치·광고 단위 ID·레거시 HOLD 페이지의 권한은 변경하지 않음.
- 구현: `app/src/main/java/com/lovematchai/AssessmentReportAdGate.kt`, `AssessmentArchive.kt`, `OneStageAssessment.kt`, `DraftAssessmentScreen.kt`, `AdminCenter.kt` (같은 패키지 경로). 검증: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt`의 열람별 승인/정책 미확인/관리자 OFF 테스트.

### 2026-12-25 — ACTIVE 보관함 종합 검사 진척도 벡터 대시보드

- 앱 페이지: 내 리포트(11) → 소형 카드 그리드 상단. 대형 기능 모듈: 공개 검사 완료율·분야별 집계·시각화. 세부 모듈: `AssessmentArchiveDashboard`, `assessmentArchiveProgress`, `ArchiveProgressDial`, `ArchiveCategoryBar`, `ArchiveCategoryRow`, `AssessmentArchiveScreen` 및 `MainActivity`의 기존 `assessmentVisibility` 전달. 동일 검사 허브 분류 5개와 실제 노출 검사만 분모로 사용. 현재 완료 가능한 실제 검사에서 완료된 고유 route만 분자, 샘플·검증 전 초안·미완료·비노출 검사 제외, UUID 중복 제거; 누적 응답/재검사도 동일 공개 검사 실응답 범위. 준비 중 공개 검사 개수를 별도로 표시. 미노출 분야 생략, 0개/로딩 상태 구분.
- 디자인: 이미지 없이 Android Compose Canvas 벡터의 다층 발광 원형 데이터 게이지·60개 눈금·노출 개수에 맞춘 내부 셀, 색상별 그라데이션 세그먼트 막대(1개 노출 검사당 1셀), 기존 심벌·접근성 진행값, 화면 폭/글자 크기에 반응하는 레이아웃. 기존 소형 카드·상세·광고·재검사·과거 기록·운영 설정 유지.
- 구현 파일: `app/src/main/java/com/lovematchai/AssessmentArchiveDashboard.kt`(신규), `AssessmentArchive.kt`, `MainActivity.kt` (동일 Kotlin 패키지 경로). 검증: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt`의 공개 범위·중복·테스트 제외·빈 분류 단위 테스트.

### 2026-12-25 — ACTIVE 일반 계정 테스트 APK에서 21개 검사 전체 흐름 검증 가능

- 앱 페이지: 홈(0)·검사 허브(117)·21개 검사 질문 및 결과(114–116,118–135)·내 리포트(11). 대형 기능 모듈: 사용자 테스트 진입 및 공개 검사 진척도. 세부 모듈: `Theme2HomeScreen`, `Theme2TestHubScreen`, `DraftAssessmentScreen`, `assessmentArchiveTestCompletion`, `assessmentArchiveProgress`, `AssessmentArchiveScreen`. 공식 디버그 테스트 APK에 일반 계정으로 로그인해도 기존 canPreview(false,true) 권한으로 공개된 초안 검사 문항·일반/전문 리포트·재검사를 진행할 수 있음; 일반적인 검사 시작/재검사 버튼을 사용, 홈에 관리자 전용 표시를 두지 않음. 임시 문항·비진단 안내는 유지.
- 테스트 APK에서는 직접 질문 흐름을 완료한 비샘플 초안 결과도 동일 원형/분야별 진척도 및 응답·재검사 수에 세션 범위로 집계. 자동 샘플·비노출·중복 route 및 비정상 기록 제외. 테스트 기록은 여전히 영구 저장·실제 검증 결과가 아니며 배포용 릴리스의 기존 제한과 완료율 계산을 유지. 기존 광고·저장·21개 노출 설정 변경 없음.
- 구현 파일: `app/src/main/java/com/lovematchai/Theme2Screens.kt`, `DraftAssessmentScreen.kt`, `AssessmentArchive.kt`, `AssessmentArchiveDashboard.kt` (같은 Kotlin 패키지 경로). 검증: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt`의 일반 디버그 계정·21/21 테스트 완료·샘플/숨김 제외·실제 릴리스 3개 완료 구분 테스트.

### 2026-12-25 — ACTIVE 21개 검사 시작 화면 사용자 시안 B 정밀 통일

- 앱 페이지: 21개 검사(114–116,118–135) 시작/안내 내부 상태. 대형 기능 모듈: 검사 목적 소개·주제 카드·시작 진입. 세부 모듈: `AssessmentIntroCatalog`, `AssessmentIntroShowcase`, `AssessmentHeroVector`, `IntroFeatureCard`, `AssessmentIntroDetails`, `AssessmentIntroStartButton`, `OneStageAssessmentScreen` 및 `DraftAssessmentScreen` 시작 분기, `AssessmentStartOrRetakeAction` 소개 화면 버튼 표시 인자. 기존 투명 상단·검사별 네온 심벌 유지, 사용자 시안처럼 확대한 궤도 광원 벡터/두 줄 핵심 제목/목적 설명/4개 요약 아이콘 카드/대형 청록·보라 그라데이션 CTA. 네이티브 Canvas 및 화면 폭·글자 크기에 맞춰 4열 또는 2열. 21개별 실제 문항 주제 중심의 내용이며 임시 1문항에는 실제 주제와 기능 테스트 단계만 표시. 필수 문항 수·상황 선택·비진단/임시 문항 안내·기존 시작/다시 하기 및 광고·권한·문항/결과 흐름 유지.
- 구현 파일: `app/src/main/java/com/lovematchai/AssessmentIntroShowcase.kt`(신규), `OneStageAssessment.kt`, `DraftAssessmentScreen.kt`, `AssessmentReportAdGate.kt` (동일 Kotlin 패키지 경로).
- 테스트: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt`의 21개 고유 소개·4개 카드·심벌 및 임시 검사 정보 검증.
### 2026-12-25 — ACTIVE B안 전반 디자인 마감
- 21개 검사 결과 및 내 리포트(11) 상세: `NeonReportDataVisual`, `reportPreferenceAxes`, `reportResponseSignals`, `reportDraftIndexGroups`, `NeonReportIndexHero`, `NeonIndexOrb`, `PreferenceSpectrum`, `ResponseRadar`, `AssessmentReportContent`, `NeonReportOverview`. 전문 리포트 상단에 검사별 실제 응답 신호 기반 네온 벡터 지수 시각화, NBTI 상위 2개 성향, 동일 측정 척도·의미별 가중 종합 지수를 표시한다. 서로 다른 측정 의미/척도는 합산하지 않으며 샘플·미리보기 데이터는 지수 생성에서 제외한다. NBTI 기존 저장 4축 신호의 방향 스펙트럼, ADHD·사이코패시는 각 영역의 자기보고 0–4 평균을 독립 미터로 표시하고 영역 간 종합 지수·레이더 연결을 만들지 않음, Draft 검사는 승인된 동일 의미·척도 그룹 안에서만 벡터 레이더를 사용하며 그 외 검사에는 실제 응답 범위만. 일반/전문 내용 및 기존 비진단 안내 유지; 전문 접근 전에는 전문 전용 도표/서술 미표시. 보관함 일반/전문 별개 카드에 색상·검사 심벌·보고서 심벌 차별화.
- 로그인·홈·검사 허브·설정·공지·고객센터: `NeonVectorMedallion`, `NeonFeaturedCard`, `Theme2TestCategoryRow`, `categoryVector`, `Theme2BottomBar`, `neonInputColors`, `NeonServiceIntro`. 입체 벡터, 공통 분야별 색, 그라데이션 탭, 반투명 하단, 폼 및 빈 상태 보완. 관리자·HOLD/RETIRED 독립 메뉴 기능과 노출 변경 없음.
- 21개 검사 문항/진행 및 광고: `NeonQuestionChoice`, `NeonVectorMeter`, `NeonCompletionRing`, `NeonProgressPage`, `NeonGateHeading`; 선택 전환, 실제 진행 계기, 잠금 안내 표현 개선. `MainActivity`의 ACTIVE 사용자 라우트 진입에만 단일 구성 220ms 페이드. 기존 광고/질문/채점/저장 및 콜백 유지.
- 파일: `app/src/main/java/com/lovematchai/NeonReportVisuals.kt`(신규), `NeonAssessmentDesign.kt`, `AssessmentArchive.kt`, `AssessmentArchiveDashboard.kt`, `AssessmentReportAdGate.kt`, `Theme2Screens.kt`, `AuthScreen.kt`, `CustomerSupport.kt`, `AnnouncementCenter.kt`, `MainActivity.kt` (동일 패키지 경로). 검증: `app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt` 저장 신호 방향·누락/범위 필터·초안 점수 배제·분야 색.

### 2026-12-25 — ACTIVE 검사 탐색·기록 활용 UX 및 검사 기록 비교 페이지
- 홈(0) → `AssessmentHomeJourney`, `nextVisibleAssessment`, `assessmentCompletedRoutes`: 기존 공개 21개 범위의 실제 완료 집계, 공개 대표 순서 후 분야 순서로 미완료·현재 진행 가능 검사 선택; 의료적 추천 또는 미완료 답안 복구 아님. 기존 대표 4개 및 권한 유지.
- 검사 허브(117) → `NeonCatalogSearch`, `filteredAssessmentRoutes`, `AssessmentDiscoveryFilter`, `Theme2TestHubScreen`: 검사명/분야/설명 검색, 전체·미완료·완료 필터, 실제 공개 검사 수·완료 수, 완료 검사 다시 하기 연결. 기존 21개 노출 정책, 질문/광고 흐름 유지.
- 내 리포트(11) → `AssessmentArchiveScreen`, `filteredArchiveCards`, `ArchiveKindFilter`: 진척 대시보드 기본 펼침·접기, 검사명 검색·전체/일반/전문 카드 선택, 비교 진입. 이전 기록 및 광고 정책 유지.
- 검사 기록 비교(136, 신규 ACTIVE, 독립 진입·뒤로 가기): `Theme2Routes.REPORT_COMPARE`, `AssessmentComparisonScreen`, `assessmentComparisonGroups`, `chooseComparisonPair`, `comparedPreferences`, `comparedSignals`, `ComparisonSpectrum`, `ComparisonData`. 같은 검사 완료 기록 두 건 이상만, 샘플 제외, debug의 직접 끝낸 초안은 테스트 표시. 기준/비교 기록 선택, 일반 리포트 실제 NBTI 선택 방향, ADHD 자기보고 평균 또는 응답 범위만 표시; 전문 결과의 광고 접근 권한 우회 없음. 과거 숨김 검사도 이미 저장된 일반 기록 비교만 가능, 검사 재노출·재검사 권한 변경 없음. 하단 메뉴 4개 유지, 136에서는 숨김, 부모 11. 기존 저장형식·서버 불변.
- 파일: `app/src/main/java/com/lovematchai/AssessmentJourney.kt`, `AssessmentComparison.kt` (신규), `Theme2Screens.kt`, `NeonAssessmentDesign.kt`, `Theme2Design.kt`, `MainActivity.kt`, `AssessmentArchive.kt` (동일 패키지); `docs/MENU_USAGE_STATUS.md`. 테스트: `AssessmentJourneyTest.kt`, `NeonAssessmentDesignTest.kt`, `Theme2DesignIsolationTest.kt`.

### 2026-12-25 — ACTIVE 고급 네이티브 벡터 마스터 및 렌더링 캐시
- 21개 검사 시작·진행·결과(114–116,118–135), 로그인·홈(0)·검사 허브(117)·내 리포트(11)·검사 기록 비교(136): `SignatureArtworkCatalog`, `SignatureArtworkSpec`, `NeonSignatureArtwork`, `AssessmentHeroVector`, `NeonVectorMedallion`. 21개 고유 240×240 베지어/아크 벡터 실루엣, 입체 면과 광원, 다단계 스트로크 및 강조 노드; 크기별 동일 원본을 균등 스케일링 및 풀/소형 모드 상세 조절. 작은 기능 아이콘은 기존 심벌 유지. 경로/gradient brush를 Compose drawWithCache에 캐시. 장식은 데이터 값 아님. 기존 시작 설명·4카드·시작 버튼·문항 흐름 유지.
- 검사 진행·결과·홈·내 리포트: `NeonCompletionRing`, `NeonVectorMeter`, `neonSegmentFill`의 캐시 기하·부분 셀 정밀화 및 계기의 화면 크기/폰트 대응, 애니메이션 중 draw phase만 업데이트. `ArchiveProgressDial`, `archiveDialCells`, `ArchiveCategoryBar`의 실제 공개 검사 분모·완료 수 기반 색상 내측 세그먼트와 대응하는 분야 막대, 외측 전체 완료율 유지. 로딩/빈 범위·기존 서버/광고/채점/저장/권한 불변.
- 구현: `app/src/main/java/com/lovematchai/NeonSignatureArtwork.kt`(신규), `AssessmentIntroShowcase.kt`, `NeonReportVisuals.kt`, `NeonAssessmentDesign.kt`, `AssessmentArchiveDashboard.kt` (동일 패키지). 검증: `app/src/test/java/com/lovematchai/NeonSignatureArtworkTest.kt` — 21개 도형 경로 명령/좌표·고유성·부분 셀·분야별 실제 카운트.


### 2026-12-25 — 21개 검사 공통 근거 태그
- 앱 페이지: 검사 허브 및 21개 검사 상세·질문·일반/전문 리포트(114–116, 118–135). 대형 기능 모듈: 질문·응답 근거 태깅 및 전문 서술 분석. 작은 세부 모듈: `AssessmentEvidenceTagger`, `AssessmentQuestionTags`, `AssessmentChoiceTags`, `OneStageScoring.analyze`.
- 구현 파일: `app/src/main/java/com/lovematchai/AssessmentEvidenceTags.kt`(신규), `OneStageAssessment.kt`. 테스트: `app/src/test/java/com/lovematchai/AssessmentEvidenceTagsTest.kt`(신규), `DraftAssessmentBankTest.kt`.
- 적용 범위: 기존 단일검사 NBTI·ADHD·사이코패스 125문항과 추가 검사 초안 18종 256문항을 태그 생성 대상으로 정의. 실제 전문 서술 출력 연결은 현재 단일검사 3종에 적용; 나머지 18종은 미리보기/초안 흐름이므로 운영용 채점·리포트 적용으로 간주하지 않음.
- 해석 보호: 문항별 역채점 방향은 명시적 채점 키가 확인되기 전까지 UNASSESSED. 문항 태그의 기본 가중치는 1.0이며, 임의의 임상 가중치나 진단 판정을 생성하지 않음. 응답 신호는 기존 값만 보존하고 채점 산식·기록 형식·권한 정책을 변경하지 않음.


### 2026-12-25 — 추가 18개 검사 응답·분석·보관 기능 1차 연결
- 앱 페이지: 검사 허브(117), 추가 18개 검사 상세·질문·진행·일반/전문 리포트(118–135), 내 리포트(11). 대형 기능 모듈: 검사별 응답 정의·영역 분석·서술형 결과·암호화 로컬 보관·재검사/진척 집계. 작은 세부 모듈: `DraftAssessmentEngine`, `DraftAssessmentScreen`, `AssessmentEvidenceTagger.forDraft`, `assessmentArchiveCanPersist`, `assessmentHasCompletedBefore`, `assessmentArchiveProgress`.
- 신규 파일: `app/src/main/java/com/lovematchai/DraftAssessmentScoring.kt` — 문항별 선택지, 정방향/역방향, 빈도·동의·영향·지속 기간·경험 강도, 맥락 전용 및 안전 확인 항목, 다중 선택 인코딩, 응답 누락률, 영역별 평균·근거·일반/전문 서술 생성.
- 연결 파일: `DraftAssessmentBank.kt`, `DraftAssessmentScreen.kt`, `AssessmentEvidenceTags.kt`, `AssessmentArchive.kt`, `AssessmentReportAdGate.kt`, `AssessmentArchiveDashboard.kt`. 테스트: `DraftAssessmentBankTest.kt`, `AssessmentEvidenceTagsTest.kt`, `NeonAssessmentDesignTest.kt`.
- 적용 범위: 추가 18개 검사 256문항 모두 가상 A~E 선택지를 제거하고 문항별 응답 규칙 연결. 음주·섭식·공황·양극성 문항의 특수 응답과 안전/맥락 항목 분리, 역방향 문항, 관계·역할 맥락 보존. 실제 응답은 일반·전문 서술 리포트로 생성되고 응답이 1개 이상인 결과는 기존 암호화 기기 보관함에 저장. 기존 3개 검사는 이전의 전체 문항 응답 저장 조건 유지.
- 접근·검증 상태: 18개 검사는 일반 사용자에게 공개되며, 서버의 관리자 검사 노출 설정에 따라 표시 여부를 관리함. 자체 제작 문항은 표준화·신뢰도·타당도 검증 전이며 임상 진단이나 위험도 판정으로 사용하지 않음. 가상 샘플은 관리자/디버그 세션 미리보기 전용, 영구 저장 제외. 공개 접근 변경은 컴파일·단위 테스트·실제 기기 UI 확인이 필요함.


## 단일 단계 검사 전문 리포트의 문항별 태그 근거 연결 (2026-12-25)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| NBTI 성향 검사(각 검사 완료 후 전문 리포트), ADHD 성향 체크(각 검사 완료 후 전문 리포트), 사이코패스 성향 체크(각 검사 완료 후 전문 리포트) | 단일 단계 검사 응답 근거 집계·태그 해석·전문 서술 생성 | `OneStageAnswerEvidence`, `OneStageDomainResult.evidence`, `OneStageScoring.analyze`의 질문·선택 응답 근거 출력, `AssessmentEvidenceTagger.polarityLabel`, `signalDirectionLabel` | `app/src/main/java/com/lovematchai/OneStageAssessment.kt`, `app/src/main/java/com/lovematchai/AssessmentEvidenceTags.kt` | 각 검사 카드 → 독립 단일검사 → 완료 결과의 전문 리포트 탭 | 질문 ID·원문·선택 답변을 보존하고, 질문 영역·채점 극성 평가 상태·기준 기간·답변 측정 지표·응답 신호·질문 맥락·해석 안내를 전문 리포트에 연결. NBTI 선호 방향과 ADHD/사이코패스 행동 경험을 별도 지표로 표시. CI 컴파일·단위 테스트 검증 대기; 실제 기기 화면 검증 전. |


## 2026-12-26 — 21개 검사 개인 가능성 발견형 리포트 엔진 재설계 기준

- 앱 페이지: 검사 허브(117) → ACTIVE 21개 검사 상세·질문·일반/전문 리포트(114–116, 118–135).
- 대형 기능 모듈: 기존 질문·답변·채점 경로를 유지하면서 응답 근거 정규화, 개인 패턴 분석, 비교 가능한 영역 조합 분석, 강점·양면성 해석, 이야기형 서술 계획 및 일반/전문 리포트 조립을 분리한다.
- 작은 세부 모듈: OneStageQuestionBank / OneStageScoring.analyze, DraftAssessmentBank / DraftAssessmentEngine.analyze, AssessmentEvidenceTagger, AssessmentNarrativeEvidence, AssessmentNarrativeEngine, OneStageAssessmentScreen, DraftAssessmentScreen, AssessmentReportTabs, AssessmentReportContent.
- 상세 설계·21개 검사별 질문 수와 영역 매핑·현행 엔진 한계·새 계층·검사별 안전 보호·구현 단계·합성 응답 검증 기준: docs/ASSESSMENT_NARRATIVE_ENGINE_DESIGN.md.
- 현재 소스 확인 기준: NBTI 80, ADHD 18, 사이코패스 성향 27, 추가 18개 검사 256, 총 381문항. 이 매핑은 기존 질문은행 확인 결과이며 질문·선택지·순서·채점 규칙 변경 승인이 아니다.
- 작업 경계: 새 분석 계층은 리포트 전용 파생 결과로 설계한다. 점수·유형·문항·저장·광고·권한·안전 처리 변경은 별도 회귀 검증 없이 수행하지 않는다. 이 단계에서는 소스 구현 및 APK 빌드를 하지 않았다.


### 2026-12-26 — 공통 응답 근거 프로필 정규화 계층 1차 구현

- 앱 페이지: N/A — ACTIVE 21개 검사 공통 리포트 분석 인프라
- 대형 기능 모듈: 기존 검사별 채점 결과를 공통 근거 프로필로 정규화
- 작은 세부 모듈: AssessmentEvidenceUnit, AssessmentFacetProfile, AssessmentEvidenceProfile, AssessmentEvidenceProfileBuilder.fromOneStage/fromDraft
- 구현 파일: app/src/main/java/com/lovematchai/AssessmentEvidenceProfile.kt; 검증 파일: app/src/test/java/com/lovematchai/AssessmentEvidenceProfileTest.kt
- 연결 입력: OneStageResult/OneStageAnswerEvidence와 DraftAssessmentResult/DraftAnswerEvidence. 원 신호·해석 신호·측정 의미·극성·맥락·비합산·안전 정보를 분리 보존하며, 영역별 전체 문항 수·응답 수·점수화 응답 수·평균·응답 범위를 생성한다.
- 변경 범위: 리포트 전용 파생 모델 추가. 기존 채점 산식·질문·선택지·응답 저장·리포트 UI는 변경하지 않음. 단위 테스트 CI 검증 대기.


### 2026-12-26 — 영역별 응답 패턴 분석기 1차 구현

- 앱 페이지: N/A — ACTIVE 21개 검사 공통 리포트 분석 인프라
- 대형 기능 모듈: 영역 내 응답 일관성·변동·상반 신호와 근거 충분성 분석
- 작은 세부 모듈: AssessmentPatternAnalyzer, AssessmentFacetPattern, AssessmentPatternAnalysis, AssessmentFacetPatternState, AssessmentSignalBand
- 구현 파일: app/src/main/java/com/lovematchai/AssessmentPatternAnalyzer.kt; 테스트: app/src/test/java/com/lovematchai/AssessmentPatternAnalyzerTest.kt
- 분석 경계: 최소 3개 점수화 근거가 없는 영역은 근거 부족으로 유지. 응답 변동만으로 상황 원인이나 맥락 효과를 추정하지 않으며, NBTI의 방향 선호는 일반 0–4 신호와 별도 구분한다.
- 상태: 리포트 생성 경로에 아직 연결하지 않은 독립 분석 계층. CI 단위 테스트 검증 대기.


## 적은 문항 영역의 근거 보존 보완 (2026-12-26)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 연결·검증 기준 | 상태 |
|---|---|---|---|---|---|
| N/A — ACTIVE 21개 검사 공통 리포트 분석 인프라 | 소수 문항 영역의 응답 근거 활용 및 신뢰 수준 구분 | `AssessmentPatternAnalyzer`, `AssessmentStrengthContextAnalyzer`, `AssessmentFacetPatternState`, `AssessmentResourceEvidenceState` | `app/src/main/java/com/lovematchai/AssessmentPatternAnalyzer.kt`; `app/src/main/java/com/lovematchai/AssessmentStrengthContextAnalyzer.kt`; 관련 단위 테스트 | 응답 0개는 신호 없음, 1개는 단일 응답, 2개는 제한된 공통·변동·상반 신호로 구분. 3개 이상은 기존 반복 패턴 판정. | 근거가 적어도 수치·방향·응답 수를 보존하며, 제한된 근거를 확정적 특성으로 과장하지 않도록 분석 상태를 분리. |
- 이전의 ‘3개 미만은 모두 근거 부족’ 기준을 보완한다. 적은 응답도 패턴 프로필에 남겨 리포트가 제한된 단서로 활용할 수 있게 하며, 근거량과 확실성은 별도 표시한다.


| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|


| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| N/A — ACTIVE 추가 18개 검사 공통 리포트 분석 인프라 | 강점 서사 매칭을 위한 반복 근거 주제 선별 | `AssessmentNarrativePlanner`, `AssessmentNarrativeInsight`, `AssessmentNarrativePlan` | `app/src/main/java/com/lovematchai/AssessmentNarrativePlanner.kt`; `app/src/test/java/com/lovematchai/AssessmentNarrativePlannerTest.kt` | `DraftAssessmentScoring`의 `AssessmentNarrativeStoryMatcher.match`가 `generalInsights`를 실제 소비. 미사용 전문 insight 계층은 기존 `AssessmentNarrativeEngine`의 분포 서술과 중복되어 정리. | ACTIVE — 추가 18개 검사 강점 서사 매칭에 사용 |


| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|



## 2026-12-26 — 추가 검사 실제 리포트 이야기 연결

- 앱 페이지: 검사 허브(117) → ACTIVE 추가 18개 검사 상세·질문·일반/전문 리포트(라우트 118–135 및 Theme2Routes 특수 검사)
- 대형 기능 모듈: 응답 근거 프로필 기반의 이야기 매칭 및 일반·전문 리포트 서술 조립
- 작은 세부 모듈: `DraftAssessmentEngine.analyze`, `AssessmentEvidenceProfileBuilder.fromDraft`, `AssessmentNarrativeStoryMatcher.match`, `AssessmentNarrativeStoryComposer.compose`, `generalNarrative`, `professionalNarrative`
- 구현 파일: `app/src/main/java/com/lovematchai/DraftAssessmentScoring.kt`, `AssessmentNarrativeStoryMatcher.kt`, `AssessmentNarrativeStoryComposer.kt`, `AssessmentNarrativeStoryCatalog.kt`; 테스트: `app/src/test/java/com/lovematchai/AssessmentNarrativeStoryIntegrationTest.kt`, `AssessmentNarrativeStoryMatcherTest.kt`, `AssessmentNarrativeStoryCatalogTest.kt`
- 적용 경계: 21개 검사 모두 동일한 강점 이야기를 강제하지 않는다. 자존감·스트레스 대처·감정 표현·공감 문항군만 실제 PERSONAL_RESOURCE 근거에 따라 서사를 생성한다. 공감은 행동·경계(EMP-11/12/19/20) 네 항목과 공감 후 정서 회복(EMP-21/22/23) 세 항목을 별도 이야기로 매칭하며 각 집합의 모든 점수화 응답이 높은 자원 신호일 때만 노출한다. 공감 불편감(EMP-09/10) 두 항목도 각각 높은 신호인 경우에만 부담·회복 자원의 공존을 설명한다. NBTI 선호·ADHD/사이코패스 행동 신호 및 나머지 증상/패턴 검사는 별도 자원 근거가 추가되기 전까지 강점 전환 서사를 생성하지 않는다.
- 리포트 동작: 일반 리포트는 장면·자원 활성 조건·추가 이점·일상 적용의 흐름으로 읽히게 하고, 전문 리포트는 자원·부담 근거 수와 측정 한계를 분리한다. 공감 부담과 회복 자원의 공존은 인과관계나 객관적 회복 속도로 단정하지 않는다. 조건 미충족 시 전용 서사를 표시하지 않는다.
- 검증 상태: 코드 SHA `ba07039e8c2e822e5bf5074c47de6ff9796f2ea0`의 #3475 / `52055092098` 및 문서 HEAD `e3a275b84380553f037df8104fcc4b9137794b3d`의 #3476 / `52055134304` completed/success. APK 패키징 및 실기기 UI 검증 미실시.


### 2026-12-26 — 전문 리포트 상단 검사별 벡터 시각화 세부 연결
- 앱 페이지: 21개 검사 결과(114–116, 118–135) 및 내 리포트(11) 전문 리포트 상세.
- 대형 기능 모듈: 검사별 실제 응답 지수·영역 분포 시각화.
- 작은 세부 모듈: `NeonReportDataVisual`, `NeonReportIndexLabel`, `StressFactorNetwork`, `ResponseRadar`; 다영역 검사에서 상단 레이더와 하단 중복 레이더를 제거하고, 스트레스 라우트 124는 경험 빈도 요인을 연결 벡터로 표시한다. 연결선은 동시 측정 구조이며 인과관계가 아님을 명시한다.
- 변경 파일: `app/src/main/java/com/lovematchai/NeonReportVisuals.kt`.
- 검증: 소스 저장 확인, CI 재검증 대기. APK 및 실기기 UI 미검증.


### 2026-12-26 — 전문 리포트 다각형 축 이름 표시
- 앱 페이지: 21개 검사 결과 및 내 리포트 전문 리포트.
- 대형 기능 모듈: 영역별 지수 분포 다각형.
- 작은 세부 모듈: `ResponseRadar`가 `ReportResponseSignal.title`을 각 꼭짓점 바깥에 직접 렌더링한다. 하단 상세 범례도 유지한다.
- 구현 파일: `app/src/main/java/com/lovematchai/NeonReportVisuals.kt`.
- 검증: 소스 저장 확인, 컴파일·단위 테스트 및 기기 화면 확인 대기.


### 2026-12-26 — 다각형 축 라벨 컴파일 오류 보정
- 앱 페이지: 21개 검사 결과 및 내 리포트(11) 전문 리포트.
- 대형 기능 모듈: 영역별 지수 분포 다각형 그래프.
- 작은 세부 모듈: `ResponseRadar`의 `TextPaint` 기반 축 라벨 렌더링.
- 구현 파일: `app/src/main/java/com/lovematchai/NeonReportVisuals.kt`.
- 변경 내용: `TextUtils.ellipsize` 인자 타입 오류를 해결하기 위해 라벨 페인트를 `android.text.TextPaint`로 변경.
- 검증 상태: 수정 저장 확인. CI 재검증 대기; APK 및 실기기 UI 미검증.


## 구형 CORE DNA 진입 정리 (2026-12-26)

- `나를 알아가기`(구형 라우트 100, HOLD)의 CORE DNA 카드와 콜백을 제거했다. 남은 관계별 선택/심층분석의 사용 상태는 별도 메뉴 상태표를 따른다.
- 구형 궁합 화면의 "나의 검사부터 시작하기" 동작은 CORE DNA 라우트가 아닌 ACTIVE `Theme2Routes.TESTS`(117) 검사 허브로 연결한다.
- ACTIVE 내 리포트(11)의 이전 기록에서 스냅샷이 있는 CORE DNA 결과는 기존 저장 payload로 열람한다. 스냅샷이 없는 완료 단계도 기존 누적 단계 자료를 읽기 전용 텍스트로 표시한다.
- 기존 CORE DNA 질문은행, 채점·리포트 코드, 저장 응답, 스냅샷은 삭제하지 않는다. 새 검사 진입 경로와 과거 기록 열람을 분리한다.


### 2026-12-27 — 광고 OFF 상태 전문 리포트 정책 조회 RPC 권한 보완

- 앱 페이지: 21개 검사 결과(114–116, 118–135) 및 내 리포트(11)의 전문 리포트 상세; 서버 권한 계층은 N/A.
- 대형 기능 모듈: 전문 리포트 광고 접근 정책 및 서버 런타임 광고 설정 조회.
- 작은 세부 모듈: `AssessmentReportTabs`, `assessmentReportCanOpen`, `AdRuntimeConfigApi.refresh`, `public.get_ad_runtime_config()`, `private.get_ad_runtime_config()`.
- 서버 변경: `supabase/migrations/20261227020000_fix_public_ad_runtime_config_permissions.sql`. 공개 RPC wrapper를 SECURITY DEFINER로 실행하고 anon/authenticated 실행 권한을 명시해 제한된 private helper 호출이 일반 사용자 정책 조회를 차단하지 않도록 한다.
- 영향: 광고 OFF일 때 정책 조회가 성공하면 검사 결과 및 보관함의 전문 리포트를 보상 없이 열 수 있다. 광고 ON일 때 기존 매 열람 보상 정책은 유지한다.
- 검증: Android 접근 게이트 회귀 테스트 추가. CI 및 운영 Supabase migration 적용/실 RPC/실기기 확인은 대기.


### 2026-12-27 — 전문 리포트 광고 정책 RPC의 만료 세션 갱신 연결

- 앱 페이지: 21개 검사 결과(114–116, 118–135) 및 내 리포트(11)의 전문 리포트 탭; 관리자페이지(7)의 광고 설정 저장.
- 대형 기능 모듈: Supabase 인증 세션을 사용하는 광고 런타임 정책 조회·관리자 설정 저장.
- 작은 세부 모듈: `AdRuntimeConfigApi.post`, `AdRuntimeConfigApi.refresh`, `AdRuntimeConfigApi.adminUpdate`, `SupabaseConnection.authorizedRequest`.
- 구현 파일: `app/src/main/java/com/lovematchai/AdRuntimeConfig.kt`; 테스트: `app/src/test/java/com/lovematchai/AssessmentReportAdGateTest.kt`.
- 연결 근거: 관리자/회원의 `SupabaseConnection`에는 refresh-token callback이 연결되어 있지만 기존 광고 RPC만 직접 access token을 사용했다. 광고 RPC를 공통 인증 재시도 경로로 전환해 만료 401 후 세션 갱신과 1회 재시도를 수행한다.
- 검증: 401→refresh→200 및 정상 200 무갱신 테스트 2개 추가. CI 대기; 운영 DB 변경 및 실기기 검증 미수행.


## 2026-12-27 — 리포트 시그니처 히어로 카드 시각 구조

- 앱 페이지: ACTIVE 21개 검사 결과(114–116, 118–135) 및 내 리포트(11)의 일반·전문 리포트 상세.
- 대형 기능 모듈: 공통 리포트 첫 화면 및 개인 패턴 시그니처 아트워크.
- 작은 세부 모듈: `NeonReportOverview`, `NeonSignatureArtwork`, 네온 배경 Canvas 레이어.
- 구현: `NeonAssessmentDesign.kt`의 기존 제목+소형 심벌 패널을 검사별 21종 벡터 작품을 크게 배치하는 시그니처 카드로 교체. 다크 네이비 그라데이션, 컬러 글로우, 곡선 궤적, 입자, 빛나는 테두리 및 응답 링을 결합했다. 일반/전문 결과 화면과 보관함 상세가 공유하는 공통 컴포넌트이므로 세 진입 경로에 동일 적용된다.
- 데이터 경계: 배경 아트는 검사별 시각 언어를 식별하는 작품이며 점수·위험도·개인 수치로 오인되지 않게 한다. 기존 검사별 art 키, 응답 수·완료율·샘플 표시 및 비진단 안내를 그대로 유지한다.
- 검증: 기존 `NeonSignatureArtworkTest`의 21개 고유 벡터 경로 유효성 테스트가 아트워크 원본을 검증한다. 새 레이아웃 변경의 CI 및 기기 렌더링 검증은 별도 대기.


## 2026-12-27 — 개인 측정 패턴 기반 시그니처 배경 변형

- 앱 페이지: ACTIVE 21개 검사 결과(114–116, 118–135) 및 내 리포트(11).
- 대형 기능 모듈: 검사별 분석 데이터에서 개인별 시각 시그니처 생성 및 보관 기록 재현.
- 작은 세부 모듈: `assessmentReportSignatureSeed`, `NeonReportOverview(signatureSeed)`, `DraftAssessmentScreen`, `OneStageAssessmentScreen`, `AssessmentArchiveScreen`.
- 구현: 검사 route·응답 수·영역별 점수화 응답 수·실제 영역 신호/공통 측정 라벨에서 안정적인 시드를 계산한다. 이 값으로 배경 베지어 궤적과 입자 배치를 결정적으로 변형한다. 신규 검사 결과와 보관함 상세에서 같은 시그니처가 재현되며, 기록 ID·시간은 시드에 포함하지 않는다.
- 경계: 그래픽 변형은 장식적 시각화이며 새 점수·백분위·진단·위험도를 의미하지 않는다. 기존 21개 검사별 벡터 실루엣과 각 검사 측정 척도/비합산 경계를 보존한다.
- 테스트: `NeonAssessmentDesignTest.reportSignatureSeedIsStableForSamePatternAndChangesWithMeasuredValues` — 동일 측정값의 ID/시간 변경은 동일 시드, 영역 평균 변경은 다른 시드.
- CI: 최신 run #3406 / `52047887065` (SHA `64d3cce76872339fb8be70628d1d3df24244514e`) 진행 중.


## 리포트 공통 디자인 체계 — 시그니처 배경·측정 카드·서술 카드 (2026-12-27)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 적용 범위 및 데이터 경계 |
|---|---|---|---|---|
| ACTIVE 21개 검사 결과 및 내 리포트(11) | 개인별 시그니처 히어로 | `NeonReportOverview`, `assessmentReportSignatureSeed`, `NeonSignatureArtwork` | `app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt`, `app/src/main/java/com/lovematchai/NeonSignatureArtwork.kt`, `app/src/main/java/com/lovematchai/DraftAssessmentScreen.kt`, `app/src/main/java/com/lovematchai/OneStageAssessment.kt`, `app/src/main/java/com/lovematchai/AssessmentArchive.kt` | 검사별 21종 벡터 아트와 실제 측정 패턴 기반의 결정적 배경 시드를 사용한다. 장식은 측정 점수·위험도·진단을 표현하지 않는다. |
| ACTIVE 21개 검사 결과 및 내 리포트(11) | 영역별 측정 카드 | `NeonReportMetricTile`, `NeonReportDataVisual` | `app/src/main/java/com/lovematchai/NeonReportVisuals.kt` | 기존 영역별 평균·응답 수·척도·그룹 분리는 그대로 표시하고, 카드 번호·검사별 강조색·그라데이션 외곽·벡터 진행 바로 시각 계층을 만든다. 서로 다른 구성개념·측정 의미·척도를 합산하지 않는다. |
| ACTIVE 21개 검사 결과 및 내 리포트(11) | 일반·전문 서술 카드 | `AssessmentReportContent`, `NeonReportNarrativeCard`, `NeonReportSectionFrame` | `app/src/main/java/com/lovematchai/AssessmentArchive.kt` | 기존 문단 데이터와 순서를 유지하면서 문단별 카드로 분리한다. 제목·본문 위계, 딥 네이비 레이어, 검사별 강조색 테두리와 읽기 간격을 제공한다. 문장 생성·일반/전문 차별화·안전 안내 내용은 별도 엔진의 책임으로 유지한다. |

- 코드 반영: 영역별 측정 카드 `27864b2d23014b225c8149920d4fe8d7438184ba`; 본문 문단 카드 `0d1cb0798573ec837d528b6097bf2b9bfd028dbb`.
- CI: 측정 카드 SHA run #3425 / `52048596692`, 본문 카드 SHA run #3427 / `52048704853`, 현재 문서·로그 포함 HEAD run #3428 / `52048741786`; 갱신 시점에는 모두 진행 중이다.
- 미검증: 실제 Android 기기에서 카드 간격·글꼴 배율·긴 본문 스크롤·공유 캡처 구도 확인.


## 리포트 시각 체계 — 기존 시그니처 유지 및 적응형 편집 디자인 (2026-12-28 08:17:12 KST)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 변경/경계 |
|---|---|---|---|---|
| ACTIVE 21개 결과 및 내 리포트(11) 상세 | 시그니처 표지·완료율 | NeonReportOverview, ReportOverviewCount, reportUsesStackedLayout | app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt | 기존 개인별 시그니처·측정 seed 보존, 가변 높이 및 적응형 제목/아트/완료율 |
| 동일 | 일반·전문 서술 | NeonReportNarrativeCard, reportNarrativeParts, NeonReportSectionFrame | app/src/main/java/com/lovematchai/AssessmentArchive.kt | 실제 제목/본문 계층, 기존 원문 및 순서·안전 문구 보존, 장식 번호 제거 |
| 동일 | 측정 그래프 및 전문 Q&A | NeonReportMetricTile, NeonReportMetricLabel, PreferenceSpectrum, NeonPreferenceHighlight, NeonReportDataVisual, NeonReportProfessionalQuestions | app/src/main/java/com/lovematchai/NeonReportVisuals.kt, app/src/main/java/com/lovematchai/ProfessionalReportInsights.kt | 레이더 대응 번호 및 기존 측정값/단위/범례/근거/자료·비진단 경계 보존, 좁은 폭/큰 글자 값 가독성, 독립 평균 카드 중복 억제 |

- 소스 f44d893b9b1fbabf261d17e4aa37af4bfc255c23, 3a07493396210ebababfc9a469fcda0c7235c547; #4435 success, #4437 in_progress. 실제 기기 렌더/글자 배율/스크롤/캡처 미검수, 중간 APK 없음.


## ACTIVE 사용자 화면 시각 정돈 — 2026-12-28 08:26:07 KST

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 변경/경계 |
|---|---|---|---|---|
| 로그인, 홈(0), 허브(117), ACTIVE 21 검사, 결과, 보관함(11), 비교(136), 설정(16), 공지(5), 지원(4) | 공통 표시 | NeonAction, NeonPanel, NeonMenuRow, NeonFeaturedCard, NeonAssessmentIntro, NeonQuestionChoice, NeonQuestionPrompt, neonCardColumns | app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt | 공통 카드/버튼/문항 위계, 좁은 폭·큰 글자 상태 표시 |
| 홈/허브/설정, 공통 하단바 | 탐색 | Theme2HomeScreen, Theme2TestHubScreen, Theme2TestCategoryRow, Theme2BottomBar, Theme2SettingsScreen | app/src/main/java/com/lovematchai/Theme2Screens.kt | 기존 네 메뉴·대표 검사/노출 정책 유지 |
| 로그인·가입·재설정 | 인증 UI | AuthGate | app/src/main/java/com/lovematchai/AuthScreen.kt | 폼 최대 폭/여백, 인증 불변 |
| 보관함/비교 | 기록 UI | AssessmentArchiveScreen, AssessmentComparisonScreen | app/src/main/java/com/lovematchai/AssessmentArchive.kt, app/src/main/java/com/lovematchai/AssessmentComparison.kt | 글자 배율 1열/기존 기록과 정책 유지 |
| 공지/고객센터 | 서비스 UI | AnnouncementScreen, CustomerSupportScreen | app/src/main/java/com/lovematchai/AnnouncementCenter.kt, app/src/main/java/com/lovematchai/CustomerSupport.kt | 벡터/제목/여백, API·카테고리 유지 |

- source/test 88e17deface9a3abdbdfb71bd375eb5575e450b9; CI #4443 in_progress; 실제 기기 미검증. 관리자 디자인과 비활성 메뉴 별도. APK 미생성.


### 2026-12-28 08:35:49 KST — ACTIVE 데이터 기반 절차적 벡터 UI

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 실제 파일 | 근거 및 경계 |
|---|---|---|---|---|
| 홈(0) 및 내 리포트(11) | 공개 검사 진행도 | NeonCategoryOrbit, categoryOrbitBands, ArchiveCategoryRow, ArchiveProgressSummary, AssessmentHomeJourney | app/src/main/java/com/lovematchai/NeonProceduralGraphics.kt, app/src/main/java/com/lovematchai/AssessmentArchiveDashboard.kt, app/src/main/java/com/lovematchai/AssessmentJourney.kt | 실제 공개 분야별 완료/전체 수, 외곽 검사 셀, 선택 강조 및 전체 완료율. 기존 집계/노출 설정 유지 |
| ACTIVE 21개 일반·전문 결과 및 내 리포트 상세(11) | 표지 시그니처 | reportContourPaths, NeonResultContour, NeonReportOverview | app/src/main/java/com/lovematchai/NeonProceduralGraphics.kt, app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt | 기존 assessmentReportSignatureSeed를 재사용한 캐시된 장식 문양, 기존 21개 벡터 및 측정/서술 보존. 진단·비교 척도 아님 |


## 리포트 엔진 테스트 (137) — 2026-12-29 (이전 내부 도구 이력, 현재 진입 경로 아님)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 전체 경로 | 진입 경로/근거 | 상태 |
|---|---|---|---|---|---|
| 리포트 엔진 테스트 (137) | ACTIVE 21개 검사의 샘플 응답 기반 일반·전문 리포트 출력 검증 | `AssessmentReportTestMenuScreen`, `Theme2Routes.reportTestRoutes`, `OneStageAssessmentScreen(samplePreviewOnly)`, `DraftAssessmentScreen(samplePreviewOnly)` | `app/src/main/java/com/lovematchai/AssessmentReportTestMenu.kt`; `Theme2Design.kt`; `Theme2Screens.kt`; `MainActivity.kt`; `OneStageAssessment.kt`; `DraftAssessmentScreen.kt` | 검사 허브(117) 맨 아래 22번째 카드 → 137 → 21개 검사 카드 → 기존 검사 결과 생성 경로. 관리자 또는 디버그 빌드에서만 진입. 기존 분석 엔진을 사용하고 질문 흐름은 생략하며 테스트 샘플은 실제 보관함에 추가하지 않음. | 사용자 요청에 따른 신규 ACTIVE 내부 검증 페이지. 일반·전문 리포트 탭과 기존 결과 출력 컴포넌트를 재사용. CI 및 실제 화면 검증은 별도 기록. |


## 테스트검사 (137) — 2026-12-29 (현재 구현)

| 앱 페이지 | 대형 기능 모듈 | 작은 세부 모듈 | 구현 파일 | 진입 경로/근거 | 검증 상태 |
|---|---|---|---|---|---|
| 테스트검사 (137) | 21개 기존 검사 주제의 6개 질문을 하나의 일반·전문 리포트에 통합하고, NBTI 일반 리포트 하단에 샘플 리포트 목표를 별도 표시 | `CuriosityReportCatalog`, `AssessmentReportTestMenuScreen`, `CuriosityReportAreaPage`, `NbtiSampleReportGoal`, `AssessmentReportContent` | `CuriosityReportCatalog.kt`, `AssessmentReportTestMenu.kt`, `AssessmentArchive.kt`, `CuriosityReportCatalogTest.kt` | 검사 허브(117) 하단 22번째 카드 → 137 → 21개 주제 카드 → 선택한 주제의 단일 리포트. 6개 질문은 일반·전문 탭에 통합한다. NBTI(114)는 일반 리포트 본문 하단에만 ‘샘플 리포트 목표’를 표시하며 가상 비율은 실제 검사 결과·점수·보관 데이터에 사용하지 않는다. 첫 샘플의 대표 유형 예시(INFP)는 축별 예시 비율과 분리하여 표시한다. 질문별 독립 리포트는 만들지 않는다. 기존 검사 엔진·보관 데이터·전문 광고 정책은 불변. 실제 비샘플·비미리보기 저장 결과가 없으면 6개 질문 목록과 검사 완료 안내만 표시. | 소스 `a177cf372727220f8ee2023fbb2f0398d51de6e6` #4507 success, 확인 HEAD `f1937e37d1831de75ef25f52ad1d77152c25b935` #4508 success. 전체 주제별 설명 및 실제 Android 화면 QA 미완료. |


## 테스트검사 (137) — 전문 리포트 목표 임시 비교

| 앱 페이지 | 대형 기능 모듈 | 세부 모듈/파일 | 진입 및 경계 |
|---|---|---|---|
| 테스트검사(137) | 전문 리포트 목표 비교 | `ProfessionalSampleReportGoal` (`app/src/main/java/com/lovematchai/AssessmentReportTestMenu.kt`), `CuriosityProfessionalReportGoals` (`app/src/main/java/com/lovematchai/CuriosityProfessionalReportGoals.kt`), `CuriosityReportCatalogTest` | 저장된 실제 리포트의 전문 탭 하단만. 해당 route의 6개 질문 및 7번째 자동 생성 소견 예시. 가상 수치·유형 명시, 채점/저장 불가. 일반·실제 검사 경로 불변. |


## 테스트검사 (137) — NBTI 실제 전문 분석 시험

| 앱 페이지 | 대형 기능 모듈 | 세부 모듈 | 경계 |
|---|---|---|---|
| 테스트검사(137) | NBTI 실제 전문 분석·목표 대비 | `NbtiActualProfessionalReport` (`AssessmentReportTestMenu.kt`), `NbtiCuriosityProfessionalReport` (`app/src/main/java/com/lovematchai/NbtiCuriosityProfessionalReport.kt`), `NbtiCuriosityProfessionalReportTest` | 기존 실제 저장된 NBTI 80개 응답의 읽기 전용 검증 및 7개 시험 문단 생성. 실제 본문과 가상 목표 길이 표시. 전문 탭만, 미확인 원본에는 새 응답 생성 없음. 기존 엔진/보관함/일반 탭/20개 검사 불변. |


## 테스트검사 (137) — NBTI 생활 맥락 데이터 시험

| 앱 페이지 | 대형 기능 모듈 | 세부 모듈/파일 | 진입 및 경계 |
|---|---|---|---|
| 테스트검사(137) NBTI 전문 탭 | 36개 세부 지표·108개 생활 문항(6영역)과 독립 서술 | `NbtiLifeContextSurvey`, `NbtiLifeContextBank`, `NbtiLifeContextNarrative`, `NbtiLifeContextDepthNarrative`, `NbtiLifeContextPersonalNarrative`, `NbtiCuriosityProfessionalReport.generate`; `app/src/main/java/com/lovematchai/AssessmentReportTestMenu.kt`, `NbtiLifeContextBank.kt`, `NbtiLifeContextNarrative.kt`, `NbtiLifeContextDepthNarrative.kt`, `NbtiLifeContextPersonalNarrative.kt`, `NbtiCuriosityProfessionalReport.kt` | 기존 실제 저장 80개 응답 검증 성공 시 18문항×6영역 선택 보강·부분 적용 설문. 메모리 상태만 유지, 미응답 제외. 기존 21개·일반 탭·저장·스키마·광고 불변. |


## 테스트검사 (137) — ADHD 실제 전문 분석 시험 (2026-12-29)

| 앱 페이지 | 대형 기능 모듈 | 세부 구현 | 진입·범위 |
|---|---|---|---|
| 테스트검사(137) ADHD 전문 탭 | 기존 30개 응답 기반 독립 전문 리포트 및 목표 대비 | `AdhdActualProfessionalReport` (`app/src/main/java/com/lovematchai/AssessmentReportTestMenu.kt`), `AdhdCuriosityProfessionalReport` (`app/src/main/java/com/lovematchai/AdhdCuriosityProfessionalReport.kt`), `AdhdCuriosityProfessionalReportTest` | 검사 허브→137→ADHD(115)→실제 보관 결과 전문 탭. 현재 질문은행·원래 유효 응답 검증 후 6개 질문+7번째 자동 소견, 미확인 기록은 기존 리포트만. 가상 목표/기존 운영 엔진·기록/채점·광고 불변. |



### 2026-12-29 — 137번 테스트검사 참고 샘플 표시 (최신)
- 페이지: 테스트검사(137) → 각 검사 선택 → 일반/전문 탭 → 일반/전문 리포트 참고 샘플. 전문 21개 검사 공통, 일반은 현재 NBTI만. NBTI·ADHD 실제 전문 비교에 실제/참고 샘플/권장 분량 분리. `AssessmentReportTestMenu.kt`와 `CuriosityReportCatalog.kt`의 공통 `CuriosityReportSamplePolicy`. 원문 및 운영 리포트 유지. 강제 글자 수·단락 수 금지, `docs/REPORT_DESIGN_RULES.md` §27 우선.


### 2026-12-29 — 137 ADHD 생활 데이터 v1
- 테스트검사(137) → ADHD(115) → 검증된 보관 기록 전문 탭 → 생활 모습 심층 분석. 16개 독립 지표/48문항, 4개 선택 영역 및 부분 적용·초기화. `AdhdLifeContextSurvey`, `AdhdLifeContextBank`, `AdhdLifeContextNarrative`, `AdhdCuriosityProfessionalReport`. 페이지 내부 세부 모듈만 추가, 기존 운영 및 저장/광고/샘플 불변. §28 참고.


### 2026-12-29 — 137 사이코패스 성향 실제 전문·생활 데이터 v1
- 테스트검사(137) → 사이코패스 성향(116) → 검증된 보관 기록 전문 탭 → 독립 7항목/48 선택 보강 문항/16지표/4영역. `PsychopathyActualProfessionalReport`, `PsychopathyLifeContextSurvey`, `PsychopathyCuriosityProfessionalReport`, `PsychopathyLifeContextBank`, `PsychopathyLifeContextNarrative`. 기존 운영 검사 및 기록·채점·광고·가상 샘플·타검사 불변. §29 참고.


### 2026-12-30 00:36:10 KST — 137 전문 질문별 응답 근거
- 앱 페이지: 테스트검사(137) → 114/115/116 실제 전문 탭 → 각 Q1~6 첫 답변 아래 실측 참조. 대형 모듈: 질문별 분석 시각화. 세부: `TrialQuestionReference.kt` (표시 전용 모델·벡터), `NbtiCuriosityProfessionalReport.kt`, `AdhdCuriosityProfessionalReport.kt`, `PsychopathyCuriosityProfessionalReport.kt`, `AssessmentReportTestMenu.kt`, `AssessmentArchive.kt`, `TrialQuestionReferenceTest.kt`. 7번 기존 종합 유지. 116 실제 결과 및 보관함의 기존 기본 렌더링 불변; 137에서만 신규 그래프 노출. CI 대기.


### 2026-12-30 00:48:55 KST — 137 우울감·기분 변화 전문 시험 (118)
- 앱 페이지: 테스트검사(137) → 118 저장된 실제 검사 전문 탭. 모듈: 독립 실제 전문 7항목, 24개 선택 보강 문항(8×3), Q1~6 직접 근거 순서 범주 그래프. 세부: `MoodActualProfessionalReport.kt`, `MoodCuriosityProfessionalReport.kt`, `MoodLifeContextBank.kt`, `TrialQuestionReference.kt`, `AssessmentReportTestMenu.kt`, `MoodCuriosityProfessionalReportTest.kt`. 기존 실제 19문항·안전·보관·채점·광고·운영 판 유지, 신규 읽기 전용 시험. CI 대기.


## 2026-12-30 01:21:14 KST — 137 불안·강박·사회적 긴장·애착 독립 서사 1차
- 기준 0d656342ea20228c48850c1be525f3f50c780179; 경로 `app/src/main/java/com/lovematchai/DraftTrialEvidence.kt`, `app/src/main/java/com/lovematchai/TrialNarrative119.kt`, `app/src/main/java/com/lovematchai/TrialNarrative120.kt`, `app/src/main/java/com/lovematchai/TrialNarrative121.kt`, `app/src/main/java/com/lovematchai/TrialNarrative122.kt`, `app/src/main/java/com/lovematchai/DraftTrialNarrativePage.kt`, `app/src/main/java/com/lovematchai/AssessmentReportTestMenu.kt`. 각 검사 6질문+종합 소견, 응답별 강/약/다양한 반응에 대한 개별 문장 및 생활 사례. 직접 측정 부족 항목은 proposedDirectQuestions(미실시·미채점)로 보존. 실제 저장 응답과 현재 질문/옵션/원점수/해석점수/안전 표식 일치 검증만 공유. 137 전문 탭 한정. 기존 21개 채점/보관/광고/기존 운영문장/114~118 독립 분석/그래프 무변경.
- 작업 상태: 서사 4개 구현, 나머지 13개 진행 예정. 정적 질문 ID 확인. 사용자 요청대로 출력 검수·그래프·보강 문항 실시 연결 및 회귀 확인은 후속 AI 담당. 강/약은 실제 선택 범주의 서술 분기이며 진단 절단점 아님. 임상 진단·모수·실제 선택하지 않은 답 생성 금지.


### 2026-12-30 01:26:25 KST — 테스트검사(137) → 123~126 독립 전문 시험
- 앱 페이지: 테스트검사(137) → 자존감(123)·스트레스(124)·번아웃(125)·수면(126) → 검증된 실제 보관 결과 전문 탭. 대형 모듈: 검사별 독립 6질문·종합 서사/보강 질문 후보. 세부: `TrialNarrative123.kt`, `TrialNarrative124.kt`, `TrialNarrative125.kt`, `TrialNarrative126.kt`, `DraftTrialNarrativePage.kt`의 등록 분기. 기존 `DraftTrialEvidence` 검증 재사용, 운영 경로·채점·보관 불변. 그래프/실제 출력/보강 실시 검증 후속.


## 2026-12-30 01:35:33 KST — 137 남은 17개 검사 독립 서사 골격 전부 연결
- 기준 `b3073ad067f9a62fc544ca958505abffff6dcc9f` (동시 반영된 123~126 독립 서사 보존). 신규 `app/src/main/java/com/lovematchai/TrialNarrative127.kt`~`app/src/main/java/com/lovematchai/TrialNarrative135.kt` (9개), 변경 `app/src/main/java/com/lovematchai/DraftTrialEvidence.kt`, `app/src/main/java/com/lovematchai/DraftTrialNarrativePage.kt`, 신규 `app/src/test/java/com/lovematchai/DraftTrialNarrativeStructureTest.kt`, `docs/TRIAL_NARRATIVE_123_126_AUTHORING_ALTERNATIVES.md`. 119~135 총 17검사/119개 주제 및 종합 소견 연결. 119~122/127~135에서 직접 작성한 13검사 × 7항목 = 91개 주제, 선택 범주별 273개 독립 문장/생활 예시 분기 및 67개 직접 측정 후보; 123~126 선반영본은 덮어쓰지 않으며 추가 작성한 28항목 대체 문장을 별도 인수 문서에 보존했다.
- 실제 원응답 검증 및 표시용 연결만 공유. 137 전문 탭 한정. 기존 운영 엔진·질문은행·채점·저장·광고·그래프·샘플 무변경. 강·약 분기는 응답 범주이며 임상 절단점 아님. 
- 후속 AI 인수 우선순위: ① CI 구조/빌드 결과 및 실제 저장값 매핑·역방향 검증. ② 개별 6질문+종합 소견 실제 출력 검수 및 문체/길이/중립·혼합 데이터 분기 조정 (현재는 핵심 골격). ③ proposedDirectQuestions 실시 연결: 문항 ID·척도·기간·방향·부분 적용을 확정하고 선택 보강 응답에 맞는 실제 문장 추가. 현 상태는 제안만 있으며 미실시·미채점. ④ evidenceIds 기반 질문별 그래프: 의미/분모/단위 구분, 맥락·안전·불명은 수치화 금지. 특히 127/128 안전, 129 신체 증상/발생 시점, 130 TR-00 사건 맥락, 131 BIP-13/24 기간·BIP-17 동시성·BIP-16 별도 저하, 132 BPD-25 회복 맥락은 별개 해석. 135 발달력과 지원 필요 별도 해석 필수. ⑤ 일반 결과 및 실제 운영 전환 별도 검토. 사용자 승인 전 운영 대체 금지.
- 정적 질문 ID 존재 확인, 구조·위조·가상 응답 차단용 테스트 추가. 사용자의 시간 배분 지시에 따라 결과 검수·그래프·CI 완료 대기·APK 생략.



## 2026-12-31 03:50:23 KST — 실제 21개 결과/내 리포트(11): 일반판 독립 서사 1차
- 앱 페이지: 123 자존감·133 감정 표현 결과 및 내 리포트(11)의 동일 검사 일반 리포트와 일반 본문 복사. 대형 모듈: ActiveAssessmentReports. 작은 모듈: DraftGeneralNarratives.generate/selfRespect/emotionExpression; DraftTrialEvidence.read/known/high/low 재사용. 전문 경로·그래프 및 나머지 검사 유지. 137 재노출 없음. 진입 및 복사 경로 근거: ActiveAssessmentReports.items/displayItems/plainText. 소스 커밋 `b31d1285cf4a4a0b45d3abd075ca19434105e276`.
