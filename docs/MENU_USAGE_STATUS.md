<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
Before any repository task, read AI_WORK_RULES.md, PROJECT_RULES.md, docs/PROJECT_RULES.md, and docs/WORK_LOG.md; verify the live theme2-current HEAD and relevant repository state.
Every successful modification, however small (source, tests, resources, configuration, workflows, or documents), MUST be recorded in docs/WORK_LOG.md with a KST timestamp to seconds, actor, exact path(s), user request/reason, change summary, base commit and resulting commit (or exact diff), and verification status.
Record actual changes immediately after the write and before reporting them to the user. If the log cannot be updated, disclose the failure and do not claim the work is fully complete.
Append entries only; never overwrite or delete prior history. Record each later modification separately.
Every newly created file MUST carry the App page header using that file format's valid native comment/header syntax. For formats that do not safely support comments or embedded metadata (for example strict JSON), do not invalidate the file: record the App page association in the nearest governing manifest, metadata file, or WORK_LOG entry. Binary assets and generated binaries must be tracked through their owning manifest/map and WORK_LOG rather than modified to inject text. The header contains only the App page field; do not add large-module or submodule fields to the header.
App page: N/A — 앱 메뉴 작업 범위 및 사용 상태의 공식 기준
-->

# MENU_USAGE_STATUS — 공식 메뉴 사용·작업 범위

**사용자 확정: 2026-12-25 KST. 공식 브랜치: `theme2-current`.**
이 문서는 현재 NBTI 종합심리검사 제품에서 어떤 메뉴를 개발·디자인·점검 대상으로 삼을지 결정하는 단일 기준이다. 과거 작업 로그나 페이지 지도에 존재한다는 사실은 사용 승인을 의미하지 않는다. 기존 화면/메뉴의 실제 구현·연결 관계는 `docs/APP_PAGE_MODULE_MAP.md`와 공식 HEAD의 코드로 확인한다.

## 상태의 의미

| 상태 | 개발·디자인·UI 테스트 대상 | 노출 정책 |
|---|---|---|
| ACTIVE (사용) | 현재 요청 범위와 관련된 작업 대상, 기존 권한 및 검증 조건 유지 | 기존 정상 진입 경로 유지. 별도 승인이 없는 노출 확대 금지 |
| RETIRED (미사용) | 신규 디자인·기능·일반 UI 점검/테스트 및 재활성화 대상에서 제외 | 현재 및 향후 일반 사용자 메뉴에 새로 추가하거나 다시 노출하지 않음. 잔존 진입 경로의 차단/정리는 별도 요청으로 수행 |
| HOLD (보류) | 사용 여부 미확정; 임의 개발/디자인/재노출 금지 | 기존 코드·데이터 보존. 활성화·삭제 전 사용자 확인 |

**기본값은 HOLD.** 미분류 화면, 새로운 라우트, 과거 시안·과거 APK에 있던 기능은 사용 승인으로 간주하지 않는다. 이 표는 개발 범위 기준이며 런타임 권한·노출 설정은 아니다. 이 문서 변경만으로 앱 화면 경로를 제거하거나 서버 정책을 변경하지 않는다.

## ACTIVE — 현재 작업 대상

| 페이지/기능 | 실제 라우트·근거 | 주요 소스(패키지 경로 아래) |
|---|---|---|
| 로그인·가입·비밀번호 찾기, 연령등록 등 인증 흐름 | `AuthGate` (미인증 흐름, 번호 없음) | AuthScreen.kt |
| 홈, 대표 검사 4개 | 0 | Theme2Screens.kt, MainActivity.kt |
| 검사 허브 | 117 (`TESTS`) | Theme2Screens.kt, Theme2Design.kt |
| 테스트검사 (22번째 사용자용 탐색 메뉴) | 137 (`REPORT_TEST`), 검사 허브 하단의 22번째 카드 | AssessmentReportTestMenu.kt, CuriosityReportCatalog.kt, Theme2Screens.kt, MainActivity.kt |
| 21개 검사 상세·질문·진행률·일반/전문 테스트 리포트 | 114,115,116 및 118–135 (`assessmentRoutes`) | OneStageAssessment.kt, DraftAssessmentScreen.kt, DraftAssessmentBank.kt, NeonAssessmentDesign.kt |
| 내 리포트·종합 요약·상세 기록·활용 가이드 | 11 | MainActivity.kt, NeonAssessmentDesign.kt |
| 검사 기록 비교 (2026-12-25 사용자 자율 기능 추가 승인에 따른 신규 하위 화면) | 136 (`REPORT_COMPARE`), 11의 동일 검사 두 기록 이상에서 진입 | AssessmentComparison.kt, AssessmentArchive.kt |
| 설정·계정 정보·효과음·로그아웃 | 16 | Theme2Screens.kt, MainActivity.kt |
| 공지사항·고객센터 | 5,4 (설정의 필수 하위 메뉴) | AnnouncementCenter.kt, CustomerSupport.kt |
| 관리자페이지·검사 21개 표시 설정·대표 4개 선택 및 순서 | 7 (기존 관리자 권한 필수) | AdminCenter.kt, AssessmentVisibilityAdminPanel.kt, AssessmentVisibility.kt |

사용 상태는 출시/임상 준비 상태와 별개다. 기존 NBTI·ADHD·사이코패스에 더해 추가 18개 자체 제작 검사도 일반 사용자가 직접 이용할 수 있도록 공개한다. 추가 18개는 문항별 응답 선택지·비진단 분석·일반/전문 서술 리포트·암호화 로컬 보관 흐름을 연결했다. 다만 표준화·신뢰도·타당도 검증 전의 자기이해 참고 도구이므로 진단이나 위험도 판정에 사용하지 않으며, 이 한계를 검사 시작과 결과에서 안내한다. 가상 샘플 응답 리포트 미리보기와 숨김 검사 테스트는 관리자/디버그 전용으로 유지한다. 22번째 테스트검사(137)는 일반 사용자용 탐색 메뉴다. 기존 21개 검사 카드를 보여주고, 검사별 호기심 질문 6개(총 126개)를 하나의 통합 리포트 안에 모두 포함한다. 주제를 선택하면 질문 6개가 함께 표시되는 기존 일반·전문 리포트로 진입하며, 질문별 독립 리포트는 만들지 않는다. 기존 21개 검사의 질문·채점·분석 엔진과 저장 데이터는 변경하지 않는다. 137번은 검사 기록을 저장하지 않는다. 예외로 사용자가 승인한 NBTI 데이터 보강 시험은 전문 탭의 검증된 NBTI 80개 기록에 108개 선택 보강 문항(18문항씩 6영역, 부분 적용 가능)을 화면 메모리에서만 입력·분석하며, 저장/서버 전송/기존 채점에는 사용하지 않는다. 저장된 실제 결과가 없으면 6개 질문 목록과 검사 완료 안내를 표시한다. NBTI(114) 일반 탭 하단의 ‘샘플 리포트 목표’는 6개 주제에 대한 별도 문체·구성 예시로, 가상 비율을 실제 검사 점수나 보관 데이터에 사용하지 않는다. 137번의 전문 탭에는 실제 저장 리포트 하단에 해당 검사 6개 질문 및 7번째 자동 생성 전문가 소견의 가상 ‘완성 리포트 목표’를 임시 별도 표시한다(21개×7=147개). 목표 샘플은 실제 결과·채점·저장에 사용하지 않는다. NBTI 전문 탭에는 80개 실제 저장 응답과 현재 질문은행을 검증하는 읽기 전용 7항목 시험 분석을 목표 위에 추가하고 글자 수를 표시한다. 이전 기록의 근거가 부족하면 기존 보고서만 유지한다. ADHD(115) 전문 탭도 현행 30개의 원래 저장 응답이 검증될 때 6개 질문과 자동 종합소견의 읽기 전용 시험 출력을 가상 목표와 구분해 제공한다. 기존 21개 질문·채점·저장·광고는 변경하지 않는다. 기존 검사 엔진 및 저장·광고 정책은 불변이다. 질문 목차가 126개 주제별 개인화 서술의 완성을 의미하지는 않는다. 관리자 21개 노출/대표 4개 설정은 계속 적용한다. 관리자페이지의 과거 서비스 관리 세부 탭은 해당 서비스와 별개로 확인하며, 관리자페이지가 ACTIVE라고 해서 모든 폐기 서비스의 관리 기능을 개선하거나 켜면 안 된다.

## RETIRED — 사용자 명시 미사용 5개 기능

| 기능 | 현재 코드 식별자 | 주요 소스(패키지 경로 아래) | 작업 경계 |
|---|---|---|---|
| 쪽지 | 10 `NoteInboxScreen`, 쪽지 목록/답장/대화 UI | NoteInbox.kt, MainActivity.kt | 고객센터 문의·답변은 다른 기능으로 ACTIVE 유지 |
| 포인트 | 101 `POINTS`, 20 포인트 상점; 지갑·상점 UI | PointWallet.kt, Theme2Screens.kt, MainActivity.kt | 기존 잔액/거래·서버 설정은 보존; 출석(9)은 HOLD |
| 심층분석 | 102 `INNER`, `Theme2InnerScreen`, `InnerMindPanel` | InnerMindPanel.kt, Theme2Screens.kt, MainActivity.kt | 독립 기존 심층분석 메뉴만 해당. 21개 검사 질문/리포트 및 과거 기록 열람을 삭제하지 않음 |
| 인연 탐색 | 15 `MemberDiscoveryScreen` | MemberDiscovery.kt, MainActivity.kt | 친구/궁합/로맨스 허브 전체를 임의 삭제하지 않음(HOLD) |
| 프리미엄 | 6 `PremiumServicesScreen` | PremiumServices.kt, MainActivity.kt | 프리미엄 독립 메뉴만 해당. ACTIVE 검사 일반/전문 리포트 탭, 기존 광고/권한 정책은 다른 기능이며 변경하지 않음 |

상점·광고 보상·쪽지 등 공유 API를 무단 제거하지 않는다. 사용하지 않는 모듈이 공통 모듈의 일부일 경우 활성 페이지에 필요한 최소 변경만 허용하고, 오직 미사용 페이지를 위한 추가 디자인/기능은 제외한다. 보안·데이터 무결성·컴파일 오류 수정처럼 필수적인 교차 영향은 이유·범위를 명시하고, 사용자 결정이 필요한 경우 확인한다.

## HOLD — 기존 기능 중 사용 확정되지 않은 항목

| 라우트 | 페이지 |
|---|---|
| 1,2,100,103 | 기존 CORE DNA 단계형 분석, 관계별 분석, 나를 알기, 궁합 |
| 3 | 별도 내 프로필(설정의 계정 정보는 ACTIVE) |
| 8,9,12,13,14,17,18,19 | 상대 성향 알아보기, 출석, 관계 분석, 인연과 궁합, 친구, 관계 기록, 러브트레이닝, 관계 이야기 |
| 104,105,106 | 전체 메뉴, 로맨스 가든, 기존 기록 랜딩(11 내 리포트와 구분) |
| 107–111 | 기존 관계별 대화 훈련 및 하위 화면 |
| 112,113 | 칭호·꾸미기 |
| 기타 미분류 ID/경로 | 확인 전 HOLD |

과거 기록을 표시하기 위해 ACTIVE 리포트가 사용하는 읽기 및 분석 데이터는 보존한다. HOLD인 독립 메뉴의 신규 디자인/재노출은 수행하지 않는다. 현재 UI에 남은 기존 진입/콜백 및 관리자용 데이터 관리 정리는 실제 화면 검증 후 별도 변경으로 다룬다.

2026-12-26 CORE DNA 구형 진입 정리: CORE DNA는 계속 HOLD이며 신규 검사 진입·재개 메뉴를 제거했다. 구형 궁합 화면의 자기 검사 버튼과 이전 앱 상태에서 복원된 구형 검사 탭은 ACTIVE 21개 검사 허브로 연결한다. 내 리포트의 과거 CORE DNA 스냅샷과 저장 단계 요약은 읽기 전용으로 보존하며 질문은행·응답·채점 코드·저장 데이터는 삭제하지 않는다.

## 작업 시작 절차 (필수)

1. 공식 HEAD에서 이 문서, AI 작업 규칙, 페이지 지도, 작업 로그를 읽는다.
2. 사용자 요청의 실제 페이지/세부 모듈/라우트를 식별한다. 파일에 코드가 남아 있거나 최근 커밋에 등장해도 ACTIVE의 근거가 아니다.
3. ACTIVE 범위 안에서만 변경하고, 공통 변경의 RETIRED/HOLD 교차 영향을 최소화한다. 미사용 화면에 대해 디자인 확장이나 별도 기능 테스트를 계획하지 않는다. 전체 프로젝트의 컴파일/회귀 검증은 보존한다.
4. 상태가 불명확하면 HOLD로 둔다. 상태 변경은 사용자 명시 결정 후 이 문서 및 작업 로그에 반영한다.
5. 작업 로그의 페이지·모듈 항목에 적용 상태를 기록하고, 요청된 상태표와 실제 소스 경로가 일치하는지 검증한다. 문서상 상태와 실제 앱의 노출/권한은 별개로 보고한다.
6. 중간 APK를 만들지 않는다. 최종 사용자 요청 시 공식 APK 빌드만 수행한다.

**중요:** 이 상태표는 관리자 검사 노출 설정(21개/대표 4개)을 덮어쓰지 않으며, 기존 소스 코드가 남아 있어도 메뉴를 활성화할 근거가 아니다.


### 2026-12-29 — 137번 테스트검사 참고 샘플 표시 (최신)
- 페이지: 테스트검사(137) → 각 검사 선택 → 일반/전문 탭 → 일반/전문 리포트 참고 샘플. 전문 21개 검사 공통, 일반은 현재 NBTI만. NBTI·ADHD 실제 전문 비교에 실제/참고 샘플/권장 분량 분리. `AssessmentReportTestMenu.kt`와 `CuriosityReportCatalog.kt`의 공통 `CuriosityReportSamplePolicy`. 원문 및 운영 리포트 유지. 강제 글자 수·단락 수 금지, `docs/REPORT_DESIGN_RULES.md` §27 우선.


### 2026-12-29 — 137 ADHD 생활 데이터 v1
- 테스트검사(137) → ADHD(115) → 검증된 보관 기록 전문 탭 → 생활 모습 심층 분석. 16개 독립 지표/48문항, 4개 선택 영역 및 부분 적용·초기화. `AdhdLifeContextSurvey`, `AdhdLifeContextBank`, `AdhdLifeContextNarrative`, `AdhdCuriosityProfessionalReport`. 페이지 내부 세부 모듈만 추가, 기존 운영 및 저장/광고/샘플 불변. §28 참고.


### 2026-12-29 — 137 사이코패스 성향 실제 전문·생활 데이터 v1
- 테스트검사(137) → 사이코패스 성향(116) → 검증된 보관 기록 전문 탭 → 독립 7항목/48 선택 보강 문항/16지표/4영역. `PsychopathyActualProfessionalReport`, `PsychopathyLifeContextSurvey`, `PsychopathyCuriosityProfessionalReport`, `PsychopathyLifeContextBank`, `PsychopathyLifeContextNarrative`. 기존 운영 검사 및 기록·채점·광고·가상 샘플·타검사 불변. §29 참고.
