<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
App page: N/A — 현재 작업 묶음의 재개 상태 기록
-->

## 최신 재개 포인터 — 2026-12-30 00:09:56 KST

- ADHD 137 전문 시험판 수정 통합 SHA `ca54a785b720fb1292d4a89e1b05c7e55eb68b1f`, Theme 2 validation run 52548238606 (job 162583443561) completed/success, `:app:testDebugUnitTest` BUILD SUCCESSFUL 2m32s. 기존 500/1,000 합성 및 새 상충·장면/종합 회귀 통과.
- 실제 생성 감사: ACTUAL Q1~7 617/364/341/325/317/333/477자, LIFE_V1 842/400/443/584/391/440/496자(개행 제외). Q2 기본/보강 원문 불변. 4번 기본 일정 3/4 vs 보강 0% 차이를 직접 설명, 5번 외부 자극 사례 보강, 6번 의욕/실행 구분, 7번 962→496자로 반복 축소 및 복귀·마무리·환경 지표와 임상 경계 보존. Q1 보강 842자는 비강제 권장 상한 800자보다 길지만 생활 영향/수면·기분/점수 근거를 보존했으며 자동 축소하지 않음.
- NBTI 243개, 사이코패스 44개 감사 마커 이전 CI 52459899652와 전량 동일. 샘플 파일 SHA `31db28809e76975dd02a999bb5e9e58ed1ef70c8` 및 ADHD 생활 문항 파일 SHA `d4374e284070995026214acab74e98f790349ed2` 동일. 운영 리포트·질문·채점·기록·광고·타검사 불변.
- NEXT ACTION: 사용자와 새 ADHD 7개 생성 결과 문체 최종 검토 및 추후 137 실제 기기 확인. 현재 변경은 시험판에 한정하며 임상 검증·사용자 최종 승인·실기기 QA·APK 없음. 이전 사이코패스 실제 검사 연결 후속 사항은 이전 포인터 보존. 이 검증 기록 커밋의 별도 CI는 live 조회.

## 최신 재개 포인터 — 2026-12-30 00:05:14 KST

- 묶음 `2026-12-29-adhd-narrative-review-02`; 137 테스트검사 → ADHD 전문(115) 생성기/회귀 보완 소스 `e27bf5f26db7bbaf11d8302977a9d1f5fbee1a97`. Q1 어려운 영역과 수월한 영역 직접 수치 제시, Q3 흥미/반복 생활 사례 강화, Q4 기본 0~4 장면과 보강 0~3 빈도의 방향 불일치를 양방향으로 설명, Q5 외부/내부 자극별 구체적 예시, Q6 의욕과 실행 구분, Q7 복귀/마무리/환경 자원 중심 압축, 단독 보강 지표 빈도 직접 표기. Q2 유지.
- 보존: 기존 30+48문항·채점·보관·광고·운영 결과·승인된 샘플 및 타검사 불변. 원래 500+1,000 합성 검사 유지, 새 2개 회귀 테스트 추가(상충/일치/결측, 장면/종합/기존 수치 및 질문 순서). 진단/실증·실기기 QA와 APK는 미실시.
- 검증: 기준 SHA e764f8301ca486fc1f0b171977554e95b036d33b CI 52459899652 성공; 새 소스의 최종 HEAD CI는 아직 미확인.
- NEXT ACTION: 이 문서를 포함한 최종 SHA CI 확인 → ADHD_AUDIT_V1 ACTUAL/LIFE_V1 원문 추출·7항목 검수 → NBTI/사이코패스 감사 마커와 샘플 지문 보존 확인. 사용자 승인 전 운영 일괄 전환 금지.

## 최신 재개 포인터 — 2026-12-29 23:59:40 KST

- 활성 묶음: `2026-12-29-adhd-narrative-review-02`. 사용자 지시 “응 개선”: 137번 → 115 ADHD 전문 시험판의 실제 7항목 품질 보완. 직전 53개 감사 문단 검수 결과 Q1 직접성, Q3 생활 사례, Q4 원래/보강 일정 지표 불일치, Q5 방해 원인별 구체적 해석, Q6 의욕/실행 차이, Q7 반복 종합 개선. Q2 유지.
- 기준 HEAD `e764f8301ca486fc1f0b171977554e95b036d33b` CI 52459899652 completed/success. 샘플 원문·기존 30문항·48개 보강 문항·채점·저장·광고·다른 검사·운영 리포트 불변. 사이코패스의 별도 실제 연결 작업은 기존 기록 보존.
- 진행: ADHD 전용 생성기/회귀 테스트만 수정, 1/7의 진단 경계 유지, 실제 근거의 반대/혼합/부분 응답·권장 분량 비강제 확인. APK/실기기/실증 검증 별도.
- NEXT ACTION: 소스·테스트 변경, 정확 SHA CI 및 ACTUAL/LIFE_V1 7항목 다시 추출·비교, 상태/로그 갱신.

## 최신 재개 포인터 — 2026-12-29 14:52:30 KST

- 사용자 실기기 보고: 3456번 APK에서는 137번 → 116번 실제 검사 문항이 정상 진행되지만, 완료 후 예전 전문 리포트가 연결됨.
- 추가 원인 확인: 진입 라우팅 수정은 정상 반영됐으나, 실제 검사 완료/보관함의 공통 `AssessmentReportContent`가 계속 `OneStageScoring.professionalText`를 표시했다. 승인된 137번 미리보기 전용 `PsychopathyCuriosityProfessionalReport.generate`는 실제 결과 화면에서 호출되지 않았다.
- 수정: 실제 사이코패스 전문 결과(route 116)의 공통 표시 경로에 승인된 7항목 전용 생성기 및 생활 맥락 추가 질문 UI를 연결하고, 본문 복사도 동일한 7항목을 사용하도록 변경. 116 이외 경로는 기존 표시 유지.
- 회귀 테스트: 실제 route 116 전문 복사 결과가 7항목 생성기 출력과 일치하고 구형 공통 서론을 포함하지 않는지 검증.
- 기준 HEAD: `2317387ac9d9cdae3417cfba6cb73864324421ab`. 소스·테스트 CI, APK 재빌드, 실기기 재검증은 아직 수행 전.
- 보존: 승인된 137번 샘플 원문 불변. NBTI·ADHD 리포트/샘플·문항·채점·생성 로직 불변. 사이코패스 문항·점수·기존 저장 데이터 구조·광고 설정 불변.
- NEXT ACTION: 변경 소스·테스트 커밋 → Theme 2 validation CI 성공 및 전체 단위 테스트 확인 → 새 APK 수동 빌드 → 실제 기기에서 137→116 검사 완료 후 7항목 새 전문 리포트와 보관함 재열기 확인.




## 최신 재개 포인터 — 2026-12-29 14:36:17 KST

- 사용자 보고: 최신 APK에서도 137번 테스트검사 → 116번 사이코패스 성향 → ‘실제 검사하기’를 눌렀을 때 새 검사 대신 이전 샘플 리포트가 열림.
- 실제 원인 확인: `MainActivity.kt`의 `reportTestPreviewOnly = REPORT_TEST in theme2History`가 137번 메뉴에서 들어온 모든 검사 라우트에 샘플 전용 상태를 전달했다. `OneStageAssessmentScreen`은 `samplePreviewOnly=true`일 때 응답을 채우고 `finished=true`로 설정해 실제 시작 화면을 건너뛰었다. 기존 fresh-start token 수정만으로는 이 분기를 막지 못했다.
- 수정: `Theme2Routes.samplePreviewOnlyForRoute`를 추가해 116번 사이코패스 실제 진입에서는 샘플 미리보기를 비활성화하고, NBTI·ADHD 및 Draft 내부 샘플 미리보기 정책은 유지. 회귀 테스트 `Theme2RouteTest.reportDiscoveryStartsTheRealPsychopathyAssessment` 추가.
- 소스·테스트 커밋: `295454699657c69b108a3373ed789d795dd46067`; WORK_LOG 기록 커밋: `2bc60930ea19eb6fff6655d7eb99824ccc8852e0`; 현재 브랜치 HEAD는 문서 갱신 커밋 후 다시 확인한다.
- CI: source SHA `2954546`의 Theme 2 validation run `52457618942` (#4615) in_progress. 성공으로 간주하지 않는다.
- 보존: 검사 문항·선택지·채점·저장·광고, 운영 리포트 내용, NBTI·ADHD 리포트/샘플 불변.
- 미검증: 새 APK·Android 실기기 UI 동작. APK는 최신 CI 확인 후 사용자의 최종 빌드 지시에 따라 생성한다.
- NEXT ACTION: run `52457618942` 완료와 `:app:testDebugUnitTest` 결과 확인 → 필요 시 실패 원인만 수정 → 최종 HEAD/WORK_LOG/RESUME 재검증. 사용자가 빌드를 요청하면 최신 HEAD로 수동 APK 빌드 후 APK 내부 파일과 provenance 확인.


## 최신 재개 포인터 — 2026-12-29 11:08:19.172 KST

- 현재 활성 작업: 137 테스트검사 → 116 사이코패스 성향 전문 리포트. 승인된 하단 참고 샘플 원문은 불변, 시험용 출력만 개선.
- 검증된 소스·테스트 SHA `63159f0eb1d314f41eb215ec888df9d226957a07`, CI 52430107706 completed/success, `:app:testDebugUnitTest` success, BUILD SUCCESSFUL 1m41s. 검증 기록 커밋 `8524db9b722405e10316856f445985edffe5b26a` CI 52430196956 completed/success, BUILD SUCCESSFUL 1m45s.
- LIFE_V1 실제 생성 7항목: Q1 722자, Q2 352자, Q3 466자, Q4 433자, Q5 433자, Q6 364자, Q7 456자. Q3~Q6 중복 보강 장면 제거 후 기존 기본 장면·근거·측정 경계 보존. LIFE_V1 문단 25→21개. ACTUAL 감사 마커 18개는 이전 run과 base64 출력 전량 동일.
- 승인 샘플 파일 SHA 기준/현재 동일 `31db28809e76975dd02a999bb5e9e58ed1ef70c8`; 샘플 원문 수정 없음. 질문·점수·지표·조건·저장·광고·운영 리포트 불변.
- NEXT ACTION: 116번 7항목의 특별 발견과 샘플의 문체·직접성·생활 장면을 기준으로 추가 중복·모순·누락을 검수. 실기기·APK·실증 타당도 검증은 별도 지시 전 수행하지 않는다.

## 최신 재개 포인터 — 2026-12-29 11:04:14.991 KST

- 현재 활성 작업: 137 테스트검사 → 116 사이코패스 성향 전문 리포트. 승인된 하단 참고 샘플 원문은 불변, 시험용 출력만 개선.
- 직전 검증 성공 HEAD `f22027a94cfe4413e4128783decde95f94e6630a`, CI 52429321731 completed/success, `:app:testDebugUnitTest` success, BUILD SUCCESSFUL 1m37s.
- 샘플 대조 중 LIFE_V1 Q3~Q6에서 생활 지표 설명 뒤 기본 본문의 장면/권고를 다시 말하는 중복을 발견. 소스·테스트 `63159f0eb1d314f41eb215ec888df9d226957a07`에서 Q3~Q6의 중복 보강 장면을 제거하고 기존 기본 장면·측정 경계는 한 번만 유지. Q2의 독립 사례와 모든 지표/점수/조건은 불변.
- NEXT ACTION: 정확한 새 SHA CI 성공 확인 → LIFE_V1 Q1~Q7 다시 추출하여 문장 중복·글자 수·기존 기본 장면 보존 확인 → 필요하면 중복이 아닌 실제 특별 발견만 추가 개선. 샘플 원문·운영 리포트·질문·채점·저장·광고 불변. APK/실기기 검증 없음.

## 최신 재개 포인터 — 2026-12-29 10:57:53.395 KST

- 현재 활성 작업: 137 테스트검사 → 116 사이코패스 성향 전문 리포트. 승인된 하단 참고 샘플 원문은 불변이며 시험용 출력만 개선한다.
- 검증 성공 HEAD `9fba19a9931dab2714f7be5b808561938fcb44f5`, CI 52428855012 completed/success, `:app:testDebugUnitTest` success, BUILD SUCCESSFUL 1m38s.
- LIFE_V1 7항목 최신 실제 생성 출력: Q1 722자, Q2 352자, Q3 526자, Q4 530자, Q5 528자, Q6 473자, Q7 456자. Q7 중복 종합을 823자에서 456자로 압축했고, 4개 교차 발견과 진단·위험 판단 경계 유지. Q5 검사 과정 메타 표현 제거 확인.
- ACTUAL 감사 마커 18개는 직전 성공 run 52428010773과 전량 동일. 샘플 원문 파일 변경 없음. 기존 운영 질문·채점·저장·광고 및 다른 검사 불변.
- NEXT ACTION: 사용자 검토 전까지 116번의 샘플 대조 결과를 기준으로 추가 문장 중복·특별 발견 검수 지속. 실기기 UI·APK·실증 타당도 검증은 별도 지시 전 수행하지 않는다.

## 최신 재개 포인터 — 2026-12-29 10:54:13.412 KST

- 현재 활성 작업: 137 테스트검사 → 116 사이코패스 성향 전문 리포트의 7개 항목을 승인된 하단 샘플과 비교. 샘플 원문은 불변, 시험용 출력만 개선.
- 직전 검증 성공 HEAD `1a2d2fe12cef3b432293977882ce9a3dedebf24f`, CI 52428010773 completed/success, BUILD SUCCESSFUL. 감사 로그에서 LIFE_V1 7항목 추출: Q1 722자, Q2 352자, Q3 526자, Q4 530자, Q5 533자, Q6 473자, Q7 823자. 최신 권장 분량은 Q1 500~800자, Q2~6 각 300~600자, Q7 300~500자이며 비강제.
- Q7 중복을 발견해 소스·테스트를 `00c561657348583b45f4b3e39ef182f39fc28c96`에 반영: 항목별 재진술을 조건부 교차 발견의 압축 종합문으로 통합, 기존 진단·위험 판단 경계 보존. Q5의 “보고했지만” 메타 표현도 생활 경험 직접 서술로 수정. 이 새 SHA의 CI 및 출력 확인은 아직 대기.
- NEXT ACTION: 새 SHA CI 성공 확인 → LIFE_V1 Q1~Q7 재추출 및 Q7 길이·교차 발견·Q5 메타 표현 점검 → ACTUAL 출력과 116 샘플을 다시 대조. 질문·점수·지표·저장·광고·운영 리포트와 샘플 원문 불변. APK/실기기 검증 없음.

# CURRENT_WORK_STATE — 현재 작업 묶음 및 재개 지점

## 최신 재개 포인터 — 2026-12-29 10:03:46 KST

- 사용자 지시 “다음 검사로 넘어가자”: 116 사이코패스 성향 137 독립 실제 전문 시험 및 생활 데이터 v1. 기존 35문항 확인 + 선택 보강 48문항/16 독립 지표/4영역, 7개 답변, 유효 지표만 추가. 기존 운영·저장·채점·광고·승인된 153개 가상 샘플 불변. 세부 `docs/REPORT_DESIGN_RULES.md` §29. NBTI 4차 확장 및 ADHD 추가 작업 보류(사용자 다음 검사 지시).
- 기준 `0c98ea90fafc6ee84816a38a8c4c6cbdbd3c9277` CI 52420820609(job 162156024769) completed/success, BUILD SUCCESSFUL 2m14s. NBTI 243마커 이전과 동일, ADHD 기본 23/보강 30 감사 마커 추출. ADHD 기존 500+보강 1,000 프로필 테스트 성공. 실기기·실증 검증 없음.
- NEXT ACTION: 새 정확 SHA CI 확인, 사이코패스 실제/보강 감사 7항목 출력 확인과 NBTI 243/ADHD 53 마커 불변 대조. 사용자와 샘플·출력 검토. 실기기·실증 검증·APK 없음.

## 최신 재개 포인터 — 2026-12-29 09:54:39 KST

- 사용자 지시 “바로 개선해”: ADHD 137 실제 전문 시험의 생활 데이터 v1, 기존 30문항 + 선택 보강 48문항/16 독립 지표/4영역. 실제 응답 3개가 있는 지표만 사용하고 1·7번 기본 서술 확장, 모든 7항목의 보강 해석을 분리. 137 전문 탭 선택 설문/부분 적용/초기화. 기존 운영 검사지·기록·채점·광고·NBTI 36지표/108문항·기존 샘플 153개 모두 불변. 세부 `docs/REPORT_DESIGN_RULES.md` §28.
- 기준 `fff2366e44e6a97e54817a4ea3cda74214fa7646` CI 52419506067(job 162151546129) completed/success, BUILD SUCCESSFUL 2m23s. ADHD 21/ NBTI 243 감사 마커 이전 기준과 전량 동일.
- NEXT ACTION: 새 정확 SHA CI·1,000개 결합/500개 기본 프로필 및 보강 실제 출력 추출, NBTI 243마커 불변 대조, 사용자와 ADHD 7문항 보강 결과 검토. 실기기·실증 검증 없음, APK 없음, NBTI 4차 확장 보류.

## 최신 재개 포인터 — 2026-12-29 09:43:08 KST

- 사용자 지시 “그래 수정해놓자 모든 샘플링에”, “샘플링 페이지도 명시하든지 해야되는거 아닌가”: 137 테스트검사 참고 샘플 표시 및 공통 권장 분량 정책. `AI_WORK_RULES.md` 최신 확정, `docs/REPORT_DESIGN_RULES.md` §27을 우선한다. 일반 150~250자, 전문 1번 500~800자 / 2~6번 300~600자 / 7번 300~500자, 모두 비강제 참고 범위. 실제·샘플·권장 글자 수를 분리 표시. 기존 전문 147·NBTI 일반 6개 원문을 지문으로 보존, 사용자 동의 없는 수정 금지. 이전 길이/단락 강제 테스트 제거, 질문순서·근거·보존 테스트 유지. 현재 운영 리포트·점수·응답·저장·광고 불변.
- ADHD 직전 HEAD `50277b00035a28b959bebbb4c41bfc2bdf9c1b9b` CI 52418299314(job 162147445578) completed/success, BUILD SUCCESSFUL 1m23s. 합성 ADHD 실제 21문단 및 NBTI 243개 감사 마커 추출 확인.
- NEXT ACTION: 이번 분량 정책 변경의 정확 SHA CI 및 기존 NBTI/ADHD 합성 출력 243/21 마커 대조 → ADHD 7항목 실제와 가상 참고 샘플 원문을 비교하여 사용자와 검토·데이터 보강. NBTI 4차 데이터 확장 보류. 실기기·실증 미검증, APK 없음.

## 최신 재개 포인터 — 2026-12-29 09:36:38 KST

- ADHD 137 실제 전문 1차 소스 `36446ba1bc857d179ed942e60d5826754d6aafd3` CI 52417713918(job 162145462399) completed/success, BUILD SUCCESSFUL 2m22s. 기존 NBTI 243마커 전량 이전과 동일. ADHD 실제 생성 테스트 및 500합성 검증 성공. 단, Gradle 감사 로그 필터가 NBTI만 출력하여 ADHD 21문단 원문 추출이 0건임을 발견. 기존 테스트 필터에 합성 `ADHD_AUDIT_V1|` 허용만 추가한다(실제 사용자 기록 및 앱 런타임에는 영향 없음).
- 새 SHA의 CI 및 21개 ADHD 감사 문단 추출 확인 예정. 일반/전문 운영, 30문항, NBTI 기존 고정 샘플, 기타 검사 불변. 4차 NBTI 데이터 확장 유지 보류. ADHD 추가 지표 설계는 실제/목표 비교 후 진행. 실제 기기·실증 타당도 미검증, APK 없음.
- NEXT ACTION: 새 정확 SHA CI 성공 및 ADHD 21문단/이전 NBTI 243개 대조 → ADHD의 7개 실제 및 가상 목표 샘플 비교, 사용자 검토.

## 최신 재개 포인터 — 2026-12-29 09:31:50 KST

- 사용자 지시 “이제 다음테스트로 가자”: 카탈로그 순서 114 NBTI → 115 ADHD → 116 사이코패스. 새 활성 하위 묶음 `2026-12-29-adhd-trial-01`. 기존 NBTI 기준 HEAD `5858280a5deb3c41dd7cda21f75cd0f8fc75b102` CI 52416673113 completed/success(job 162141901251, BUILD SUCCESSFUL 1m23s), 실제 243마커 비교 Q6 21문단만 수정, 다른 6항목·고정 목표 불변. NBTI 80문항·36지표/108문항·가상 샘플 627자 Q1 유지, 4차 확장 보류.
- 이번 목표: 137 테스트검사 ADHD 전문 탭에서 현재 실제 보관 30문항 원본을 검증하고 6호기심 질문+자동 종합소견의 독립 시험 출력. 기존 ADHD 질문·채점·리포트/저장·광고, NBTI·다른 19검사 및 가상 목표 불변. 30개 0~4 응답과 6개 5문항 영역 확인. 주의·기억·시작/완료·활동·즉각 반응·전환의 실제 척도 내 위치와 응답 분포. 임상 확률/규준/진단 여부/서로 다른 지표의 우열 순위 아님.
- 원본 근거 결함: 30개 선택지는 동일 영역별 responseDetail을 맥락과 함께 보여준다. Q2 착수(07/09/23) 및 마무리(08/24) 분리, Q3 관심/과제 방식 선택은 있지만 좋아하는 활동의 몰입 시간·단조 과제 지속 시간 자체는 미측정, Q4 물건 챙기기(04/22)·일정(06)과 실제 분실 횟수 구별, Q5 읽기·긴 설명(01/02/19)·반복/장시간(03/20), 외부/내부 자극의 독립 측정 없음, Q6 착수와 유지 대비 및 실제 의욕/게으름은 미측정. 가상 목표의 비율을 실제 출력에 사용할 수 없음.
- 전문 시험판 신규 `AdhdCuriosityProfessionalReport`, 137의 route115 분기 및 실제 원문 길이 비교. 가상 목표 7개는 사용자가 별도로 승인/변경하기 전 불변. 읽기 전용 원본 30문항 검증 실패 시 기존 결과 유지. 500개 합성 프로필, 실제 선택지 기반 아카이브/누락·가짜·다른 route/착수와 주의 분리 테스트, 원문 감사 마커 ADHD_AUDIT_V1. 임상 경계는 NIMH https://www.nimh.nih.gov/health/publications/adhd-what-you-need-to-know 및 https://www.nimh.nih.gov/sites/default/files/documents/health/publications/adhd-2024.pdf 참고: 아동기 시작·지속성·여러 환경·실생활 영향 및 수면/불안/우울/스트레스 등 가능성 점검을 종합 소견에 한정. 진단 도구나 임상 검증 아님.
- NEXT ACTION: 신규 SHA CI/실제 21문단 출력 확인 및 기존 NBTI 243마커 보존 확인. 다음에 사용자와 ADHD 목표 샘플 및 실제 출력 비교·보강 측정의 우선순위 검토(흥미-비흥미 직접 대비, 마감 영향, 실행 의지, 분실/망각, 외부/내부 방해). 임의 데이터 보강/운영 전환 금지. APK·실제 기기·실증 검증 없음.

## 최신 재개 포인터 — 2026-12-29 09:25:05 KST

- 137 NBTI Q6 수정 소스 `42dfd789d4c6d221d2afc655f06662d1d3fe4693` CI 52416144219(job 162140093425) compile 성공, 677개 중 676개 통과/1개 실패: `NbtiLifeContextBankTest.v3PairsProduceFiveDifferentDirectionsAndDoNotInventMissingEvidence` line199 혼합 압박 대응의 “상황에 따른 차이” 방향 설명 부재. 실제 감사 243마커는 Q6 21문단만 변경, 다른 6개 항목과 고정 가상 샘플 불변 확인. 단위 테스트 실패를 숨기지 않고 Q6 혼합 분기의 실제 높은/낮은/혼합 방향별 쉬운 문장만 복구.
- 후속 최소 변경: 부담이 커질 때 일을 작게 나누는 모습/잠시 멈춰 쉬는 모습을 각각 실제 빈도에 맞게 설명하고 수치는 뒤에 유지. 원래 test assertion 보존. 4차 데이터 확장 보류; 80문항, 36지표·108문항, 기존 기록/채점/광고/다른 검사 불변. NEXT ACTION: 정확한 새 SHA CI 전체 성공 확인 및 실제 원문 검수. 실제 기기·실증 타당도 미검증, APK 없음.

## 최신 재개 포인터 — 2026-12-29 09:20:51 KST

- 공식 `theme2-current`, 활성 묶음 `2026-12-29-nbti-data-depth-01`. 사용자 지시: 6번 설명이 어렵다 → 쉬운 일상 언어, 실제 생활에서 발견하는 숨은 특징, 구체적 사례, 수치는 뒤에서 근거로 보이는 형태로 변경. 4차 데이터 확장 계속 보류. 직전 HEAD `b09cf938abef449e8b2992ede6d298ebd09fb71b` CI 52414696152 completed/success(job 162135143738, BUILD SUCCESSFUL 2m18s), 243마커 대조에서 Q2만 21문단 변경, Q1/3~7 및 목표 동일. ACTUAL Q2 570자 INFP–INFJ, I78/N72/F65, J43/P57 14%p 확인.
- 137번 실제 전문 Q6의 모든 SN/TF 대비·공통·중앙 분기에서 분석 용어·축 비율을 첫 문단에 나열하지 않고 먼저 일상 속 숨은 특징을 직접 서술한다. 두 번째 문단은 영화/물건/길/공평한 결정/가까운 사람 사례, 마지막에 실제 선호 비율과 해석·활용. 기존 선택 기준/맥락 문항·축 계산 불변. 감정 체감·표현/갈등 회상·풀기/부담 대처의 선택 보강 Q6도 쉬운 말로 변경하고 실측 수치를 해당 사례 뒤에 둔다. 강한 반전이 없는 경우 숨은 특성을 지어내지 않는다. Q5/Q4 반복 금지, 6번만 변경. 80문항, 36지표·108문항, 고정 가상 목표 7개/627자 Q1, 사용자 기록, 운영 채점/광고/타검사 불변.
- 회귀: SN/TF 정·반대 대비 및 공통 S/N/T/F·중앙, 첫 두 문단 수치 미포함·세 번째 수치, 실제 맥락 비율 정합·생활 지표와 직결, Q4·Q5 분리·3문단(기본 Q6)·5문단(세 쌍 보강). CI 및 실제 신규 원문은 새 SHA 확인 필요. 실기기·실증 타당도 미검증, APK 없음.
- NEXT ACTION: 정확 SHA CI + ACTUAL/LIFE 감사 문단과 이전 출력 대조. **사용자 명시 지시 전 4차 데이터 확장 금지**. 이후 82지표 및 21개 적용은 단계별 검토.

## 최신 재개 포인터 — 2026-12-29 09:10:32 KST

- 공식 `theme2-current`, 활성 묶음 `2026-12-29-nbti-data-depth-01`. 사용자 요청: NBTI 2번에 대표와 가까운 비교 후보의 공통 성향, 차이 축의 실측 양쪽 비율·%p, 어떤 생활 조건에서 검사 결과가 달라질 수 있는지 보강. 4차 데이터 확장 보류 유지. 직전 HEAD `9a4cc1528c3bed1f9c2beb0ffde265d3a13343f7` CI 52412859480 success, job 162128966700, BUILD SUCCESSFUL 2m11s, 실제 출력 243마커. Q5 혼합 장면에서 대기 0회 설명 제거, Q6 독립 SN 정보 접근 확인.
- 2번 실제 생성기는 네 축 중 차이가 가장 작은 축으로 비교 후보를 구하며 동일한 세 성향의 실측값과 차이 축을 직접 서술. 중앙 축 1개는 두 후보 병기, 여러 중앙 축은 실제 수치와 2개로 좁힐 근거 부족 설명, 동률은 대안 유형을 함께 제시한다. 4개의 축별 생활 장면과 직업/관계/생활환경/스트레스/피로/기분/떠올린 상황을 연결한다. 표시된 양방향 차이 25%p 이하인 경우와 그보다 큰 경우를 구분한다(서술용 내부 규칙, 재검사 확률 또는 실증 기준 아님). JP 보강 문구가 강한 차이도 가까운 결과로 오인하지 않게 수정. 기존 가상 샘플 7항목 전체 및 627자 Q1, 80문항과 36지표/108문항, 기록·채점·광고·운영 21개 리포트 불변.
- 회귀: EI/SN/TF/JP 비교 후보, 공유 세 축 및 비율, 양방향 차이, 환경 조건, 높은 차이, 동률, 중앙 1개/복수, 3문단 기존 계약(사용자가 2번 분량 확대 허용). 다른 6항목 길이·서술 및 5/6번 수정 유지. 새 SHA CI와 ACTUAL/LIFE 원문 대조 아직 확인 전.
- NEXT ACTION: 최신 정확 SHA CI/원문 확인, Q2의 실제 가까운/강한/중앙/동률 후보 및 생활 문구, 5/6과 고정 샘플 보존 확인. **사용자 명시 재개 전 4차 확장 금지**. 이후 82개 지표 목표 및 21개 적용은 순차 검토. 실제 기기·실증 타당도 미검증, APK 없음.

## 최신 재개 포인터 — 2026-12-29 08:58:25 KST

- 공식 `theme2-current`, 사용자 지정 **4차 데이터 확장 보류**. 36지표/108문항은 유지. 5·6번 수정 소스 `8c0a68b549fdbed9040326b973b76668cfd8a662` CI 52412263781 completed/success(job 162126976572, BUILD SUCCESSFUL 1m42s). 실제 출력 마커 243개(ACTUAL23/GOAL23/LIFE26+26/LIFE_V2 33+33/LIFE_V3 40+39) 확인. ACTUAL-05 준비·결정 7개 장면: 미리 순서 3·진행 조정 2·정보 기다리기 0·상황별 2. ACTUAL-06 도구·이동 직관69% 및 이야기·기억 직관75%의 정보 접근 공통점으로 바뀌었고, 기존 Q5와 동일 준비/변화 비율·Q4 사회성 대비 반복 제거 확인. 보강 원문 LIFE_V3와 COUNTER의 Q5=숙고/작은 시도(100/0 vs 0/100), Q6=감정 체감/표현(100/33 vs 0/67), 두 질문 각각 5문단으로 유지.
- 원문 검수 중 추가 결함: 혼합 Q5에서 정보 기다리기가 0회라도 일반 설명에 기다린다는 장면이 나타날 수 있었다. 후속 최소 수정으로 각 실제 선택 범주의 빈도가 1 이상일 때만 해당 장면을 포함하며, 0개 부재를 회귀 테스트로 검증한다. 4차 확장·기존 80문항/108문항·627자 목표·기록·광고·타검사 변경 없음. 새 정확 SHA CI/원문 재확인은 별개.
- NEXT ACTION: 최신 정확 SHA CI 확인 후 ACTUAL-05의 0개 대기 행동이 본문에서 사라졌는지, Q6과 실제 보강 출력은 유지되는지 확인. 이후 **사용자가 명시적으로 재개를 요청할 때** 4차 확장(사고방식, 관계 거리감, 감정 조절, 의사결정, 환경 적응)과 82개 지표 목표, 21개 검사 적용을 순차 진행. 실제 기기/실증 타당도, 전체 운영 리포트 교체 미완료. APK 없음.

## 최신 재개 포인터 — 2026-12-29 08:53:39 KST (사용자 지정 재개 순서)

- 공식 브랜치 `theme2-current`, 활성 묶음 `2026-12-29-nbti-data-depth-01`. 사용자 요청: 4차 데이터 확장은 **다음 접속 이후로 보류**하고 작업 내역·해야 할 일을 기록. NBTI 5/6번의 답이 이상한 문제는 지금 수정하라는 추가 지시 확인. 3차 데이터 기준 `18864814a176e99513c5190e175695f82197b502`, CI 52410334864 completed/success, job 162120525585, BUILD SUCCESSFUL 2m11s. 251개 감사 마커(3차 LIFE_V3 42, LIFE_V3_COUNTER 41, 이전 168), 동일 INFP 유형·축에서 7개 항목 반대 출력 확인. **36개 지표·108개 생활 문항·18개씩 6영역**, 각 지표 3문항, 3차까지 직접 응답 기반 이야기. 82개 장기 목표 중 46개 후보 미구현. 기존 80문항/네 축과 627자 승인 고정 샘플, 사용자 기록 및 광고/저장/20개 타검사 불변.
- 5번/6번 문제 재현: 이전 ACTUAL-05는 준비 J64/P36 및 변화 J19/P81, ACTUAL-06 역시 같은 비율·계획/변화 문단(심지어 Q4와 같은 EI 대비 분기도 존재). 보강 데이터가 있을 때만 5번 숙고/시도와 6번 감정 체감/전달로 구별되었고, 이후 보강 쌍만 유효할 경우 5번 핵심 답변이 시작/완료나 약속으로 교체되는 문제도 확인했다. 승인된 고정 가상 샘플과 실제 데이터는 구별. 자동 테스트 성공이 서술 완결을 의미하지 않는다.
- 이번 수정: `NbtiCuriosityProfessionalReport.fromVerifiedSignals` Q5: 7개 준비·결정 원문 JP 선택에서 순서 먼저(+), 진행 중 조정(-1), 추가 정보 기다림(-2), 상황별 선택(0)을 각각 집계. P를 행동 속도로 오해하지 않으며 질문에 직접 답하고 실제 숙고/작은 시도 측정과 구별한다. Q6: 도구·이동(21/24/31/34) vs 이야기·기억(23/25/28/32)의 SN 선호, 원칙·배분(44/46/47/52/54/58) vs 관계·약속(42/50/51/55/59/60)의 TF 판단 선호 대비·반복·근거 부족 분기. Q4(EI)와 Q5(JP) 중복 제거. `NbtiLifeContextNarrative` 5/6번 반복 제거·혼합 사례 개선, `NbtiLifeContextDepthNarrative`/ `NbtiLifeContextPersonalNarrative`에서 시작·완료/약속만 보강했을 때도 Q5 첫 답 유지, Q6 감정-표현 핵심 답 유지·후속 생활 문단 통합. 원래 은행 및 108문항, 샘플·저장·채점 불변. 새 테스트: 4방향/동일 총점 반사실 SN·TF/JP·EI 격리/부분 보강 및 핵심 문단 유지. 이번 정확 SHA CI와 실제 문단은 아직 미확인.
- **NEXT ACTION (다음 접속)**: live HEAD와 해당 SHA CI 확인 → 실제 원문 ACTUAL/GOAL, LIFE/LIFE_COUNTER, LIFE_V3/LIFE_V3_COUNTER의 Q5/6을 대조하고 반복·답변 불일치가 없는지 검수(필요하면 최소 수정). 1~7번 통합 흐름도 재확인. 사용자가 확장을 다시 지시할 때만 4차(사고방식, 관계 거리감, 감정 조절, 의사결정, 환경 적응 등) 데이터 보강 재개 → 82개 목표와 행동/교차/동기/관계 이야기 데이터 확대 → 신규 일반/전문 보고서 실제 품질 검증 → 다른 20개 검사로 순차 적용. 실제 기기·실증 타당도와 21개 교체는 미완료. 중간 APK 없음. 기존 기록 보호.

## 최신 재개 포인터 — 2026-12-29 08:40:30 KST

- 공식 브랜치 `theme2-current` · 묶음 `2026-12-29-nbti-data-depth-01`. 직전 정확 HEAD `4d9282ad8677d1cecee32d16b0192a834b8705e5` CI 52409169236 completed/success(job 162116613347, BUILD SUCCESSFUL 2m 22s), 168마커 확인. 같은 INFP의 1번 관계·실행 문단이 직접 생활 근거를 우선하며 반대로 바뀐 출력 확인. 사용자의 3차 확장 지시로 기존 72개 문항/24개 지표에 36문항/12지표/30개 조합 이야기를 추가했다. 누적 108 선택 생활 문항/36 세부 지표, 18문항×6영역 선택/중간 적용. 가치 기준 유지·재검토, 작은 신뢰·근거 확인, 함께할/개인 시간, 약속 챙김·변경 알림, 부담 분해·잠깐 쉼, 잘한 점·바꿀 점으로 분해하고 1/3/4/5/6/7번과 동기·실행/대응·자기평가 종합 해석에 연결. 기존 80문항/72문항 원문/대표 유형/승인된 627자 목표/21개 운영 기록/광고/저장 불변.
- 검증: 새 36지표 각각 3문항/108고유 ID, 6영역과 v1/v2 안정 ID 보존, 6쌍의 고·저·혼합·결측 및 무관 항목 격리, 이전 답과 동시 적용, 1,000 합성 입력 수치 검증, LIFE_V3/LIFE_V3_COUNTER 원문 추출 준비. 이번 소스 커밋의 CI와 출력, 실기기 및 실증 타당도는 아직 미확인. 중간 APK 없음.
- NEXT ACTION: 새 SHA의 CI 및 LIFE_V3/LIFE_V3_COUNTER 7개 항목 원문 비교 → 충돌/반복/누락/문장 품질 보완 → 정보 가치가 높은 다음 데이터 묶음. 82개 목표 및 21개 일괄 전환은 미완료.

## 최신 재개 포인터 — 2026-12-29 08:32:36 KST

- 2차 확장 소스 `75a01f2e2aa545bd3906abc274f168c712938e8e` CI 52408601414 completed/success, job 162114744493, BUILD SUCCESSFUL 1m 19s. 전체 168마커(2차 LIFE_V2 35/LIFE_V2_COUNTER 35, 1차 52, ACTUAL/GOAL 46). 동일 INFP(I75/N75/F75/P62) 7항목 서로 다른 직접 결과, 1~7번 각각 실제 994/460/524/515/472/567/404자 대 886/444/455/412/481/427/382자(줄바꿈 제외) 확인. 원문 전체 검수에서 1번의 기존 관계·실행 추론이 직접 응답과 충돌 가능함을 발견해 직접 근거 우선으로 재작성하고 회귀 케이스 추가. 기존 지표/문항/샘플/저장/광고 그대로. 이번 후속 SHA CI는 별도 조회 필요. 실기기·실증 타당도 미확인, APK 없이 진행.
- NEXT ACTION: 후속 CI 및 1번 실제 원문 충돌 해소 확인, 82개 장기 후보의 다음 가치 높은 독립 지표 묶음 확장. 21개 출시 리포트 전환은 검증 후.

## 최신 재개 포인터 — 2026-12-29 08:28:25 KST

- 공식 브랜치 `theme2-current` · 묶음 `2026-12-29-nbti-data-depth-01`. 출시 전 신규 리포트가 최우선. 1차 기준 HEAD `437ab37c5342ef2fcfc699aa0fdee5b65b7273f6`의 CI 52407201970 completed/success, job 162110062350, 98개 감사 마커(ACTUAL23 GOAL23 LIFE26 LIFE_COUNTER26) 확인. 같은 INFP 축 위치라도 반대 생활 응답에 7항목 내용이 달라짐. 2차로 12지표/36문항/30개 분기 추가, 누적 24지표/72문항, 6쌍 새 생활 이야기 및 동기와 실행 종합 해석. 기존 36개 안정 ID/질문/80개 기존 검사/고정 예시/타검사/저장/광고 유지. 137 전문 보강 문항 4영역 선택·부분 적용·수정, 적용/작성 중 스냅샷 분리. 메모리만 사용.
- 새 테스트: 4영역 정확한 범위, 6쌍 각각 5상태/결측/비관련 항목 보존, 동기·실행 반사실, 전체 24지표 1,000 합성 프로필, LIFE_V2/LIFE_V2_COUNTER. 이번 SHA의 CI·Android 실제 화면·실증 타당도 확인 전. APK 없음.
- NEXT ACTION: 새 HEAD CI 성공 확인 및 LIFE_V2/LIFE_V2_COUNTER 원문 추출, 7항목 모두 직접 읽고 긴 문장/반복/누락/맥락 차이 점검 → 다음 근거 후보와 데이터 보강을 진행. 82개 장기 후보와 21개 운영 리포트 교체는 아직 미완료.

## 최신 재개 포인터 — 2026-12-29 08:19:39 KST

- 공식 브랜치 `theme2-current` · 묶음 `2026-12-29-nbti-data-depth-01`. 사용자 승인 계획: 82개 세부 지표 후보 및 근거 기반 생활/교차/심리/관계/이야기 데이터 확장, 리포트 품질 최우선. 이전 NBTI-01 실제 5단락 CI 52405227228 성공, 46마커 추출 확인.
- 현재 첫 데이터 묶음: 12개 지표×3개 상황 = 36개 독립 빈도형 질문, v1 안정 ID, 모름/누락·혼합 처리, 3개 유효 근거 요구. 137 전문 탭 선택 보강 질문은 메모리만 사용, 기존 80문항·대표 유형·채점·기록·광고·다른 검사 불변. 새 문항의 실제 세부 데이터를 1~7번 관련 항목/25개 조합별 이야기(+혼합 분기)로 연결. 일반적인 장면 추론이며 실증 규준/진단 없음. NBTI-01 627자 고정 샘플 불변.
- 이번 변경 직전 `4071c738d3523505c44f10635b1fdf80616cdf79`, 최초 코드 기준 `c0e5125ce33acfbb85ffdfa7d3e48d8a48812646`. 신규 테스트에 1,000 합성 프로필, 16유형 기존 회귀, 서로 반대인 생활 패턴, 누락/잘못된 ID, 보관 검증과 LIFE/LIFE_COUNTER 원문 마커 추가. 현재 정적 확인만, 새 정확 SHA CI 및 Android UI 미확인. APK 없음.
- NEXT ACTION: 현재 live HEAD CI 완료 확인 → LIFE/LIFE_COUNTER의 7항목 원문 추출·비교 → 반복/질문별 깊이 수정을 실제 결과로 점검, 다음 세부 지표·문항 가치 검토. 82개 목표/전체 21개 적용 미완료. 기존 기록 변경 금지.

## 최신 작업 묶음 — 2026-12-29 08:13:38 KST

- 묶음 `2026-12-29-nbti-data-depth-01`: 사용자가 승인한 새 리포트 데이터 보강 계획(82개 영역 목표, 질문은행/추론 데이터/대규모 샘플링 단계). 기존 80개 네 축 질문과 저장 및 점수는 그대로 두고 137번 독립 시험에 12개 생활 세부 지표 × 3문항 = 36개 별도 자기보고 문항, 모름/누락/상충 분기, 근거 있는 이야기 조합을 구축한다. 새로운 응답은 시험 화면 메모리에서만 사용하고 암호화 보관함/운영 데이터에 기록하지 않는다. 기존 리포트 교체는 검증 후. APK 금지.
- 기준 `c0e5125ce33acfbb85ffdfa7d3e48d8a48812646` CI 52405227228 completed/success, job 162103392604, 46개 실제/목표 마커 추출 성공. 실제 NBTI-01 5문단을 확인했으나 감정 표현/숙고와 실행/흥미·대인 행동 같은 직접 근거가 부족하다. 기존 80문항의 선택지가 축별 공통 방향 문구를 순환한다는 한계를 확인. 첫 묶음 목표: 36문항 등록, 지표별 직접 근거 계산, 1~7번 중 관련 항목 연결, 사용 가능한 테스트 UI, 반사실/1,000개 합성 데이터 검증. NEXT ACTION: 구현 및 정확 SHA CI.

## 최신 재개 포인터 — 2026-12-29 08:06:51 KST

- 공식 브랜치 `theme2-current`, 활성 묶음 `2026-12-29-nbti-living-portrait-01`. 출시 전 사용자는 새 137번 리포트를 향후 기존 리포트 대신 적용할 계획이며 리포트 완성이 최우선임을 확인. NBTI 전문 1번 고정 샘플 627자/5단락 및 SHA-256 회귀, 실제 엔진 5개 반복 문항군 + 네 축 교차·혼합 분기로 생각/관계/일상/일/인물상 설명을 확장했다. 다른 146개 목표, 기존 21개 엔진·채점·저장·광고·질문 불변.
- 이번 변경 직전 HEAD `60d117742c7aa9e929c7c07e2f83e462186000cc`, 최초 기준 `d03a6a4bf9171ca47cd450b3f77a77cd8d8028c7` CI 52401987375 success. 신규 소스의 정확 SHA/CI는 live 조회. 정적 확인: 1개 목표만 교체, 627자/5단락, 같은 축 총점에서 이야기 맥락 신호 차이에 따른 개인화 회귀 추가. 로컬 Kotlin/JUnit 미실행, APK 없음.
- NEXT ACTION: 신규 최신 SHA의 CI 결과 및 46개 NBTI_AUDIT_V1 마커 원문(실제/목표 각 23단락)을 추출해 1번을 대조하고 부족한 부분을 수정. 이후 NBTI 2~7번(특히 5번 직접 근거와 6번 중복 개선) 및 다른 검사를 순서대로 확장. 전체 전환은 신규 방식 품질 확인 후.

## 최신 작업 묶음 — 2026-12-29 08:01:09 KST

- 묶음 `2026-12-29-nbti-living-portrait-01`: 137번 테스트검사 NBTI 전문 1번 목표를 사용자가 승인한 5단락 인물상 샘플로 고정하고 실제 엔진에 복합 선호·생활 장면·문항 묶음별 추론을 추가한다. 기본 길이 제한은 내용이 있을 때 확장한다. 기존 21개 전환 전 시험 결과 확인, 질문/채점/기록/광고 유지, APK 금지. 사용자는 기존 보고서를 향후 사용하지 않을 것이라고 확인했다.
- 기준 HEAD `d03a6a4bf9171ca47cd450b3f77a77cd8d8028c7`, CI 52401987375 completed/success. 완료: 기존 80문항과 현재 7항목 비교, 1번 근거 후보 검토. 진행: 1번 목표·실제 출력·회귀 및 설계 규칙. 위험: 가상 수치/실생활 예시를 실제 사실로 고정하지 않음. NEXT ACTION: 생활 장면 조건 분기 구현 및 정확 SHA CI, 원문 대조.

## 최신 재개 포인터 — 2026-12-29 07:45:49 KST

- 공식 브랜치 `theme2-current`, 기존 묶음 137번 NBTI 전문 시험. 기준 HEAD `cccad04f0eb701c74a3dae7921816b79da3fd00e`의 CI 52401038303 completed/success. 텍스트 추출 전용 소스 `3f56789e6ccc7332b2b5caf0c97bdb1e102f5629`. 새 HEAD CI 별도 확인.
- 사용자 요청: 실제 NBTI 분석 엔진의 전문 7항목 텍스트를 수정 없이 가상 목표와 대조. `exportProfessionalComparisonFixture`를 추가해 현재 80문항의 합성 유효 응답으로 실제 `NbtiCuriosityProfessionalReport.generate`를 실행하고 7×3 실제 문단 및 목표 문단 각각을 UTF-8 Base64 마커로 CI 로그에 출력한다. `app/build.gradle.kts` 테스트 출력 리스너는 지정 마커만 노출. 실제 개인 데이터/앱 제품 코드/샘플 내용/채점/저장/광고 불변. APK 패키징 금지.
- 정적 검증: 원격 변경 두 파일 정확 일치. 새 CI 실행 및 42개 마커 수집 후 디코딩·글자수/서사 대조 필요. NEXT ACTION: 최신 정확 SHA CI 로그에서 NBTI_AUDIT_V1 마커 수집 및 실제 원문/목표 비교. 성공 전 실제 출력 검수 완료라고 하지 않는다.


## 최신 재개 포인터 — 2026-12-29 07:39:46 KST

- 공식 브랜치 `theme2-current`, 묶음 `2026-12-29-curiosity-report-menu-01`. 기준 HEAD `47f320d0485f3d57128030725bb113fcf111c7ec` CI 52396713249 completed/success. 새 소스 `2ecbd81e5ff9f05b785e0306b06d9d197eb89a5d`; 새 HEAD CI 별도 확인 필요.
- 사용자 재지시: 21개 검사 전문 목표 각각 1번의 답변을 먼저 명쾌하게 전달하고, 점수는 근거로 활용, 이야기·쉬운 비유·합리적 추론을 살릴 것. 신뢰도·한계는 7번 종합 소견에 모으고, 동일 우려·주의 안내를 중복 반복하지 않을 것. 진단 구별 및 필요한 안전 경계는 유지. 첫 질문은 조금 길어도 허용.
- 137번 목표 전용 `CuriosityProfessionalReportGoals`의 21개 첫 항목만 변경, 원본 질문 ID 및 다른 126개 목표(2~7번) 불변. 본문 3단락 321~366자(개행 제외), 1번의 분량 검사 280~370 허용, 나머지 기존 280~320 유지. NBTI 첫 문장 유형 우선 및 기존 4축 가상 값 유지. 설계 규칙 18절, 회귀 테스트 갱신. 실제 21개 엔진/개인화 시험 분석/기록/광고 불변, 샘플 복제 금지.
- 검증: 21개 1번 행만 변경, 원격 세 파일 exact content와 diff 일치, 21개 분량 및 세 단락 정적 확인. 신규 JUnit/CI 미확인, 실기기/API 빌드 없음. NEXT ACTION: 최신 HEAD CI 확인, 수정된 1번 샘플과 실제 출력을 비교하며 사용자 지정 순서대로 2~7번 목표/엔진 서사를 검토한다.


## 최신 재개 포인터 — 2026-12-29 07:12:51 KST

- 공식 브랜치 `theme2-current`, 묶음 `2026-12-29-curiosity-report-menu-01`. 기준 HEAD `65c304174efce61466864bf384ea75b389994017`, CI 52394949583 completed/success. 신규 NBTI 소스 `83317d61959b9b88ad7b4fbfcfcda5b1e63df921`. 새로운 HEAD CI 별도 조회 필요.
- 사용자 지시: NBTI부터 실제 전문 분석 구현 후 가상 목표 대조. 137번 실제 저장 NBTI 전문 탭에서 원래 80개 저장 응답을 현재 질문·선택·정방향 값과 검증하여 1~7번 3단락 시험 결과를 표시하고, 항목별 글자 수(실제/목표)와 기존 하단 가상 목표를 분리 제공. 기록 누락/불일치 시 시험 분석 생성 안 함, 원래 보고서 유지.
- 대표 유형/중앙 축 표시를 기존 ±0.25 기준과 일치시켰고, 가장 약한 축 하나를 뒤집은 후보 또는 동률/균형 분기 제공. 실제 선호 평균의 축 위치 비율(인구 백분위/타입 확률 아님). 같은 의미 축의 사회/개인 시간 8·5, 일정 준비/변화 9·9 문항 대비와 대인 판단 5문항 활용. 타인 평가·행동 속도 직접 측정 아님. 7번 자동 생성 종합 해석. 규칙 17절 및 모듈 지도 확인.
- 단위 테스트 추가: 실제 은행 기반 보관 fixture, 16유형·중앙·동률 후보, 동일 유형 상이 맥락, 잘못된/누락/중복/과거 응답·가상 보관 거절, 7개 3단락·가상 목표 미복제·대표 fixture 본문 분량 범위. 원격 변경 파일/코드 내용 대조 완료; 로컬 Kotlin/Gradle 미설치로 테스트 미실행, 새로운 CI 미확인, 실제 기기/실제 개인 기록 출력 검증 미실시. 기존 21개 분석 엔진, 일반/저장/광고 및 20개 다른 영역 미변경, APK 없음.
- NEXT ACTION: 해당 최신 SHA CI 확인 → 137 NBTI 전문 실제 출력 7개와 목표 비교 검수 → 사용자 요청별 문장력·근거 개선. 실제 21개 일괄 전환은 승인 전 금지.


## 최신 재개 포인터 — 2026-12-29 07:02:12 KST

- 137번 테스트검사 전문 목표 NBTI-02만 사용자 지시에 따라 수정: 가까운 가상 INFP/INFJ 후보, 공통 I/N/F와 경계 P58%·J42%, 환경·업무·관계·스트레스·기분 등 결과 변화 변수, 생활 장면과 유연성. 본문 309자/3단락. 샘플은 이해를 위한 참고이며 실제 분석에서 고정 복제 금지. 실제 검사 엔진·일반 샘플·다른 146개 목표는 유지.
- 기준 HEAD `177fdab61d654cd430633e260350479c1cef9fc6` CI 52393968262 completed/success. 소스 `1fbcbd77401cb9153542badd45b86c923861993e`, 대상 데이터/회귀 테스트/리포트 설계 규칙 16절 수정. 새 HEAD CI는 별도 조회 필요, 실기기 및 APK 미실시.
- NEXT ACTION: 사용자의 다음 질문별 목표 수정 지시에 따라 순차 진행. 실제 전환 및 개인화 엔진 변경은 이번 작업 범위 아님.


## 최신 재개 우선순위 — 2026-12-29 06:56:07 KST

- 현재 묶음: `2026-12-29-curiosity-report-menu-01`, 공식 브랜치 `theme2-current`.
- 사용자 지시: 137번 테스트검사 전문 리포트 하단에 21개 영역의 「완성 리포트 목표」를 임시 비교용으로 표시. NBTI 1번은 대표 네 글자 유형 우선. 비교 가능한 두 지표의 해석, 쉬운 생활 사례, 통찰과 3단락 300자 내외를 목표로 한다.
- 구현 소스 커밋: `8c52f27f45865748b7d4af48f402cff86139958c` (기준 `b8e5298a38cf39c6accbef786bdc5ad80e11ff1f`, 기준 push CI 52384961510 completed/success). 21×7=147개 가상 예시, 원본 126개 질문 순서 유지 및 자동 생성 전문가 소견 21개, 각 본문 280~313자(개행 제외), NBTI 첫 전문 예시 INFP 선행 306자. 소스 커밋의 파일 내용 및 정확한 변경 파일 5개를 원격 읽기로 대조했다.
- `CuriosityReportAreaPage`의 실제 저장 결과 전문 탭에서만 `ProfessionalSampleReportGoal`이 표시되고, 임시 목표는 `CuriosityProfessionalReportGoals`에 분리된다. 기존 NBTI 일반 샘플, 실제 21개 리포트/엔진·채점·저장·광고 정책 유지. 실제 사용자 점수나 전문가 진단이 아닌 가상 목표임을 표시한다.
- 검증: 생성 전 147개 본문/원본 질문 ID·제목/3단락/글자 수 대조, 원격 source 파일 대조 및 단위 테스트 코드 추가. Android compile/test CI와 실제 기기 UI는 미검증; 중간 APK 미생성. 문서 커밋 후 최신 SHA 및 해당 push CI를 확인할 것.
- NEXT ACTION: 최신 정확 SHA CI 확인 후 시험 리포트를 실제 근거 기반으로 목표와 비교 개선. 성공 승인 전 21개 실제 기존 리포트 전환 금지. 임시 비교 영역은 승인 후 분리 제거 가능.


> 이 문서는 마스터 계획이 아니라, 지금 진행 중인 작업 묶음의 구체적인 맥락과 바로 이어서 할 일을 보존한다. 매 작업 재개 시 이 문서를 먼저 읽고, 실제 HEAD·WORK_LOG·관련 파일과 대조한다.


## 최신 재개 우선순위 — 2026-12-29 06:01:13 KST

- 현재 작업 묶음: `2026-12-29-curiosity-report-menu-01`. 공식 브랜치 `theme2-current`.
- 마지막 확인 live HEAD: `858a53e9f8e9c71867bbf89664438794e1d7908f`, Theme 2 validation #4510 / 52384339377 completed/success (job 162032644686). 문서 변경 후 HEAD CI는 별도 검증한다.
- 사용자 확정 방향: 22번째 테스트검사(137)는 126개 문항에 응답하는 신규 채점 검사가 아니다. 21개 기존 검사 카드 → 선택한 검사별 6개 호기심 질문을 하나의 일반·전문 통합 리포트에서 함께 보여준다. 질문별 독립 리포트는 만들지 않는다.
- 실제 구현: `AssessmentReportTestMenuScreen` → `CuriosityReportAreaPage`가 암호화 보관함의 해당 route 최신 비샘플·비미리보기 결과를 선택해 `NeonReportOverview`, `AssessmentReportTabs`, `AssessmentReportContent`를 재사용한다. 저장 결과가 없으면 검사 완료 안내와 6개 질문 목록을 표시한다. 통합 소스 `345748a8c1414e3f3220478c436d7b8403e07b18`, #4500 / 52363662859 completed/success.
- NBTI(114): 일반 리포트 본문 하단에만 `NbtiSampleReportGoal`로 합의한 6개 주제의 샘플 목표·가상 예시 지표 2개를 표시한다. 카탈로그 테스트는 질문 ID 순서, 지표 수·범위, 본문 135~160자 범위를 확인한다. 실제 검사 결과와 가상 예시가 다름을 명시한다. 전문 탭 및 저장 결과가 없는 화면에는 샘플 목표를 표시하지 않는다.
- 컴파일 오류 해결: `68d2421b66b550d5cb91541637288b530bf94f09` #4505 / 52369200174 failure — 다른 파일의 private `NeonReportSectionFrame` 호출. `a177cf372727220f8ee2023fbb2f0398d51de6e6`에서 `NeonPanel`로 교체. #4507 / 52369727662 completed/success (job 161982497112: canonical source 및 compile/unit tests 성공). 최종 확인 기준 HEAD #4508도 성공했다.
- 후속 정합성 교정: 실제 NBTI 유형은 EI/SN/TF/JP 네 축에 따른 16개 조합 또는 균형 표시다. 샘플에서 지원되지 않는 `INSP` 및 유형 확률처럼 보이는 78% 표기를 제거하고, `INFP`는 가상 유형 예시로 별도 표시하며 내향 78%·직관 72%는 가상 축 지표로 구분한다. 본문과 나머지 5개 샘플은 유지하며, 회귀 테스트에서 네 글자 형식 및 유형/비율 분리를 확인한다. 후속 소스 `858a53e9f8e9c71867bbf89664438794e1d7908f`의 #4510 / 52384339377 completed/success (compile/unit tests).
- 보호 범위: 기존 21개 검사의 질문·선택지·채점·분석·일반/전문 생성기·암호화 기록·광고 정책 변경 없음. 137번 메뉴 자체는 채점하거나 기록을 저장하지 않는다. HOLD/RETIRED 메뉴 재노출 없음.
- 남은 범위: 실제 코드에서 126개 질문은 현재 통합 목차이고, NBTI의 6개 샘플 목표는 일반 탭 하단 별도 예시다. 126개 전체의 질문별 개인화 서술 및 전문 설명을 실제로 제공하는 완성 상태가 아니다. 사용자 지정 일반 약 150자(140~160), 전문 약 300자 기준은 `docs/REPORT_DESIGN_RULES.md` 14절을 따른다. 42개 실제 결과의 전수 서술·그래프 검수와 실기기 UI/작은 화면 검증이 남아 있다.
- 사용자 확인(2026-12-29): 테스트검사(137)에서 새 리포트 방식이 성공하면 기존 ACTIVE 21개 일반·전문 리포트를 모두 그 방식으로 전환할 예정이다. 시험 검증 성공과 사용자 품질 확인 전 기존 리포트의 일괄 교체는 보류한다. 상세 전환 게이트는 `docs/REPORT_DESIGN_RULES.md` 15절.
- NEXT ACTION: 최신 HEAD CI를 확인하고 6개 질문별 기존 실제 리포트의 측정 근거/내용 대응을 조사한다. 의미 있는 개인화 근거가 없는 질문은 명확히 분리하고 근거 없는 답변·수치 단정을 하지 않는다. NBTI 합의 샘플과 기존 본문을 보존하며 126개 주제별 설명의 미완료 범위를 구분한다. APK 패키징은 최종 사용자 요청 전 수행하지 않는다.


## 1. 현재 작업 묶음

- 작업 묶음 ID: `2026-12-27-active-report-completion-01`
- 공식 저장소/브랜치: `mblur4140-bit/love-match-ai` / `theme2-current`
- 마지막 확인 기준 HEAD: `af7749de0298765af0a6e0b4a0f0ebc0f3ac14a1`
- 마지막 확인 시각: 2026-12-28 07:44:57 KST
- 작업 상태: **ACTIVE 21개 전문 Q&A 의미 우선·Draft 18개 일반 도입 문체 개선 1차 CI 성공, 실제 전체 출력 감사 계속**
- 작업 목적: 21개 검사 × 일반·전문 42개 출력의 특별 발견, 질문별 개인 근거, 본인 내부 비교, 전문가 해설, 시각화와 수치 정합성을 완결한다. 기존 문장력·메타 재언급 금지·안전·비진단 경계와 암호화 보관 기록을 유지한다.

## 2. 이전 완료 묶음 범위 — 프로필 생명주기 감사

포함:
1. AuthGate의 이메일/소셜/게스트 가입 및 기존 게스트 계정의 영구 계정 전환 흐름.
2. Supabase Auth 사용자 생성 직후 `public.profiles` row가 생성되는 앱 코드·DB trigger·migration·seed/schema 경로.
3. 최초 로그인 시 `CloudProfileApi.load()`의 본인 프로필 조회와 row 누락 처리.
4. 프로필 생성/수정 저장, 앱 재시작·다른 기기에서의 복원, 계정 삭제 후처리.
5. profiles 테이블 RLS/정책, trigger 함수의 권한 및 신규 계정 생성 시 데이터 무결성.
6. 프로필 정보와 친구/관계 연결 레코드·RPC의 분리, 연결 없는 신규 회원의 기본 프로필 상태.
7. 재현 가능한 결함이 확인될 때만 최소 수정과 회귀 테스트.

제외/주의:
- 운영 Supabase DB에 직접 접근하지 않은 상태에서 실제 회원의 프로필 row 존재 여부나 migration 적용 여부를 단정하지 않는다.
- 메뉴 상태 기준에 따라 RETIRED 인연 탐색(15), HOLD 내 프로필 독립 페이지(3) 및 HOLD 친구 관련 페이지/라우트는 사용자 승인 없이 UI 재노출·확장·수정하지 않는다. 공통 인증/데이터 무결성/보안에 필요한 최소한의 교차 영향만 검토하고 이유를 기록한다.
- 중간 APK 빌드는 하지 않는다.

## 3. 이전 프로필 감사에서 확인된 사실

- `CloudProfileApi.load(connection)`은 인증된 사용자 ID를 얻은 뒤 `profiles`에서 해당 ID의 row를 조회한다. row가 없으면 “회원 프로필이 아직 생성되지 않았습니다” 오류를 던지는 것으로 이전 코드 확인에서 파악됐다.
- 프로필 필드에는 닉네임, 소개, 관심사, 공개 범위, 검색 동의, 매칭 기준, 메시지 허용, 연인 탐색 설정, avatar URL, 국가/언어 및 꾸미기 정보 등이 포함된다.
- `MemberDiscoveryApi.load()`의 타 회원 검색과 `DiscoveryFriendApi.connectionStates()`의 관계 연결 상태 조회는 별도 API/RPC 경로다.
- `relationship_connections` 기반 연결 레코드와 `profiles` row는 별개 개념이다. 따라서 관계 연결이 없어도 본인 프로필은 별도로 생성될 수 있는 구조다.
- `ProfileVisibilityPolicy`에는 차단 우선 처리 및 `ALL_MEMBERS`, `MATCHED_MEMBERS`, `HIGH_COMPATIBILITY_ONLY`, `PRIVATE` 공개 범위 분기가 있다. 로맨틱 탐색 동의는 별도 조건이다.
- `20261222057000_default_discovery_consent_for_new_profiles.sql`은 신규 profile row의 검색 동의 기본값을 다루지만, migration이 운영 DB에 실제 적용됐는지는 확인하지 않았다.
- 코드/API 존재는 실제 사용자 화면의 진입 가능성 또는 운영 서버 반영을 증명하지 않는다.

## 4. 이전 프로필 감사의 완료 상태

| 항목 | 상태 | 근거/남은 일 |
|---|---|---|
| AuthGate 이메일/게스트 가입 흐름 | 완료 | AuthScreen의 signup metadata, access/refresh token 저장, 이메일 인증 대기 분기 확인 |
| 게스트 영구 계정 전환 | 미지원 확인 | 현재 AuthGate에는 게스트 identity linking/계정 승격 UI·요청이 없음. 별도 영구 가입은 신규 Auth user 생성 흐름이며 기존 게스트 데이터 이전은 확인되지 않음 |
| profiles 최초 생성 trigger | 조건부 구조 확인 | backend auth hardening migration이 AFTER INSERT trigger 생성. 후속 top-level migration은 handler 함수만 교체 |
| 생년월일 메타데이터 처리 | 코드 순서 확인 | profile handler가 private.member_age_verification에 저장한 뒤, 이름순으로 뒤에 실행되는 zz_strip_signup_birth_date_metadata trigger가 auth metadata에서 birth_date 제거 |
| 프로필 조회·저장 | 완료 | CloudProfileApi.load는 auth user ID로 row 조회, 누락 시 오류. save는 id conflict upsert, 본인 RLS insert/update 정책과 일치 |
| 앱 로그인 직후 복원 | 부분 완료 | MainActivity 자동 load는 seeking_romantic 설정 하나이며 실패 시 false 기본값. 전체 프로필 자동 복원은 CloudProfileSyncCard의 명시적 불러오기 동작으로 제공 |
| 프로필 사진 lifecycle | 완료(코드 경로) | 비공개 Storage 업로드 → profiles.avatar_url 경로 저장, 실패 시 신규 객체 정리 시도, 사진 제거 시 참조 해제 후 객체 삭제. 이전 객체 정리는 best-effort |
| 계정 삭제 | 조건부 확인 | delete-account Edge Function은 이메일·비밀번호 재인증 후 Auth user 삭제, FK cascade로 profiles 삭제, 사진 정리 실패 시 cleanup_required 반환. 이메일 없는 게스트는 이 비밀번호 재인증 경로 사용 불가 |
| migration 적용 경로 | 문서상 수동 경로 확인 | README는 backend schema → backend auth trigger migration → 후속 top-level migrations의 파일명 순서 수동 적용을 안내. config.toml/DB 배포 workflow는 없음 |
| migration 버전 정합성 | 잠재 위험 발견 | top-level 97개 SQL 중 20261221050000, 20261221051000, 20261221052000 버전 접두사가 각각 중복. 현재 문서화된 수동 SQL 적용에는 파일 실행 순서 문제가 아닐 수 있으나 Supabase CLI migration tracking 도입 전 중복 version 해소 필요 |
| 회귀 테스트 | 범위 제한 확인 | CloudProfilePhotoSaveTest는 사진 삭제 의도만 검증. Auth signup/trigger/profile load-save-restore를 직접 검증하는 전용 테스트는 확인되지 않음 |
| 최신 HEAD CI | 완료 | `22e9bce4440785e0e1449b3f8ba1844252542880`의 push run `52016779102`: completed / success. Theme 2 validation은 `:app:testDebugUnitTest` 실행, APK 패키징 아님 |
| 운영 DB/실기기 검증 | 미검증 | 운영 Supabase migration history 및 실제 계정 데이터에 접근하지 않음 |

## 5. 다음 재개 시 바로 실행할 순서

1. ACTIVE 21개 리포트 메타 재언급 제거 1차 변경의 최신 CI #3187 / 52034715962 및 #3188 / 52034745167 상태·로그를 확인한다. 두 run은 각각 고정된 head SHA에 대한 검증이며 성공으로 미리 간주하지 않는다.
2. CI 실패가 있으면 실제 assertion/컴파일 원인을 확인하고, 문구 변경에 맞는 기대값만 갱신한다. 테스트 삭제·약화·우회는 금지한다.
3. AssessmentNarrativePlanner.kt, DraftAssessmentScoring.kt, OneStageAssessment.kt에 남은 응답·질문 재인용 문장을 직접 서술로 고친다. 공통 치환기만으로 문법을 지우지 말고 생성 원문을 우선 수정한다.
4. 일반·전문 리포트의 정보 깊이 차이를 강화한다. 일반은 이해·몰입, 전문은 지표 분포·영역 간 관계·근거 범위·한계와 현실 적용을 추가한다.
5. 기존 벡터 레이더/그래프의 축·범례·척도·가중치·본문 해석을 전수 대조하고, 그래프가 장식이 아닌 통찰을 제공하는지 확인한다.
6. ACTIVE 21개 실제 생성 경로의 회귀 가드, 문장·근거·그래프·일반/전문 차별화 테스트를 통합 실행하고 최종 HEAD CI를 확인한다.
7. docs/MASTER_WORK_PLAN.md, 이 문서, docs/RESUME.md를 최종 SHA/CI와 함께 갱신한다. APK 패키징·실기기 검증은 수행하지 않았다.

## 6. 재개 보고 기준

다음 세션에서 이 문서를 읽은 뒤 사용자에게 다시 작업을 설명해 달라고 묻지 않는다. 저장소의 현재 사실을 확인한 후 바로 5절의 다음 작업부터 진행한다. 불일치·위험·권한 부족·사용자 결정이 필요한 변경만 즉시 보고한다. 확인하지 않은 DB 적용, 테스트, CI, 실기기 동작은 완료라고 표시하지 않는다.


## 7. 이번 세션의 상태 문서 도입 이력

- `docs/CURRENT_WORK_STATE.md` 신규 생성: `e231cc788371932cfa8e3d22878f57bd829d292f`
- 세션 재개 규칙 연결: `AI_WORK_RULES.md` → `b70960fde2362f639a916adda8331159bf153892`
- 루트 프로젝트 규칙 연결: `PROJECT_RULES.md` → `07669c6a674c97de7c85843282af85cdb6864f97`
- Theme 2 프로젝트 규칙 연결: `docs/PROJECT_RULES.md` → `9640e683a507c3c586f2111c5b68a33725454ca7`
- 마스터 계획 연결: `docs/MASTER_WORK_PLAN.md` → `e4b29ca7d7792446a610196b3f1e0aa92a8177f5`
- 각 쓰기 직후 `docs/WORK_LOG.md`에 별도 append-only 기록을 추가했다. 마지막 기록 커밋은 `8d6843d438340bc940188ffc075a962d2fddc4e5`.
- 위 SHA는 순차 변경 이력이며, 재접속 시 이 문서의 SHA를 현재 HEAD로 간주하지 말고 live branch를 다시 조회한다.


## 8. 2026-12-27 재개 후 프로필 생명주기 감사 진행 기록

- 기준 브랜치 HEAD(조사 기준): `5f51820f845de98e828ff0bee64a047988acfdab`
- AuthScreen: 이메일 가입은 Supabase Auth `signup`에 nickname/referral_code/country_code/locale_tag/birth_date metadata를 전달한다. 응답 access_token이 있으면 `storeSession`으로 세션 저장을 요청하고, 이메일 인증이 필요한 경우 로그인 화면으로 전환한다. 게스트 시작은 `signup`에 nickname/display_name/country_code/locale_tag를 전달하고 세션 저장을 요청한다.
- DB 자동 생성: `backend/supabase/migrations/20261220_auth_profile_hardening.sql`에 `auth.users` AFTER INSERT trigger `on_auth_user_created_profile` 및 `public.handle_new_auth_user()`가 존재한다. `supabase/migrations/20261221090000_allow_guest_signup_without_birth_date.sql`는 같은 함수를 교체하고 국가 가입 가능 여부/게스트 여부/생년월일 검증 후 profiles insert를 수행하지만, 해당 파일 자체에는 trigger 생성문이 없다.
- 문서상 적용 절차: README.md는 `backend/supabase/schema.sql` 다음 `backend/supabase/migrations/20261220_auth_profile_hardening.sql` 등을 Supabase SQL Editor에서 실행하도록 안내한다. 따라서 이 문서의 수동 적용 경로에서는 trigger 생성 SQL이 포함된다. 실제 운영 DB 반영 여부는 미확인.
- RLS: backend schema는 profiles RLS를 켜고 본인 row insert/update 정책을 정의한다. backend hardening migration은 본인 row delete 정책도 추가한다.
- 앱 동작: `CloudProfileApi.load()`는 `/auth/v1/user`에서 본인 ID를 가져와 profiles row를 조회하며 row가 없으면 오류를 반환한다. `CloudProfileApi.save()`는 `POST /rest/v1/profiles?on_conflict=id` upsert를 사용한다. MainActivity는 access token 변경 시 seeking_romantic을 load하되 실패는 false 기본값으로 처리한다.
- 미해결 핵심: top-level `supabase/migrations` 경로의 실제 배포 기준 및 backend 수동 SQL 경로와의 관계, trigger가 누락된 환경의 자동 복구 여부, 운영 DB 적용 상태. top-level guest migration에 trigger 생성문이 없다는 사실만으로 실제 trigger가 없다고 단정하지 않는다.
- 변경 판단: 현재 확인된 코드상 backend migration + schema 적용 경로에서는 신규 Auth user의 profiles row 자동 생성 구조가 있다. 운영 적용 여부를 알 수 없고 배포 경로가 둘로 나뉘어 있어 앱 코드 임의 수정은 보류하고 배포 기준/마이그레이션 정합성 조사를 계속한다.
- 다음 행동: README의 수동 적용 SQL 목록과 top-level migration 순서/의존성, CI·배포 자동화 유무를 확인하고 계정 전환 및 profile 복원 경로를 추가 추적한다.


## 9. DB 적용 안내 정합성 수정

- README.md의 오래된 “로그인 화면/클라우드 연결 미구현” 문구를 현재 Android Auth/REST 코드 상태에 맞게 수정했다.
- README에 초기 backend schema/migration 4개만으로 최신 앱 DB가 완성되지 않음을 명시했다. 최신 앱이 사용하는 프로필 컬럼들은 top-level `supabase/migrations/` 후속 SQL에서 추가된다.
- 신규 Auth user trigger 생성은 `backend/supabase/migrations/20261220_auth_profile_hardening.sql`에서 수행된다. `supabase/migrations/20261221090000_allow_guest_signup_without_birth_date.sql`은 trigger 함수 교체만 하므로, 선행 trigger 설치를 건너뛰지 않도록 README에 경고를 추가했다.
- 저장소 트리에서 `supabase/config.toml` 및 DB migration 자동 배포 workflow는 찾지 못했다. 운영 DB 적용 내역은 별도 확인이 필요하다.
- 변경 커밋: README 수정 `403cffd26e10321fca2c67f18e147f99554d0ef9`; WORK_LOG 기록은 후속 커밋으로 관리.
- 다음 단계: profile 관련 top-level migrations의 선행조건/적용 순서를 더 검토하고, 계정 전환 및 프로필 복원 경로를 추적한다. 운영 DB가 실제로 최신 스키마인지 확인하기 전까지 런타임 성공을 단정하지 않는다.

## 10. 공통 AI 운영 규약 적용 및 다음 행동

- 사용자 승인: 다른 AI 에이전트도 동일하게 이해하고 따를 수 있도록 작업 속도·재개·기록·CI 운영 규칙을 저장소의 공통 기준에 반영한다.
- 공통 기준: `AI_WORK_RULES.md`의 “표준 AI 작업 운영 프로토콜”이 단일 실행 기준이다. PROJECT_RULES 계열과 MASTER_WORK_PLAN은 해당 규약을 참조하며 중복 절차를 만들지 않는다.
- 문서 역할: RESUME=빠른 진입 인덱스, CURRENT_WORK_STATE=현재 묶음 상세 상태, WORK_LOG=실제 변경의 append-only 감사 원장, MASTER_WORK_PLAN=장기 로드맵.
- 조사만으로 WORK_LOG를 늘리지 않는다. 실제 변경은 논리적으로 응집된 단위로 커밋하고, 각 변경 커밋을 사용자 보고 전에 WORK_LOG에 정확히 기록한다. 같은 사실을 여러 문서에 반복하지 않는다.
- 작업은 보통 5~8개의 독립 항목을 묶되 고정 할당량으로 강제하지 않는다. CI 대기 중 독립 작업을 계속하고, 위험·실패·권한·사용자 결정이 필요한 경우만 즉시 중단한다.
- 이 운영 규칙 반영은 프로필 생명주기 감사와 별개의 문서 운영 작업이다. 프로필 감사의 다음 실행은 기존 미해결 항목인 top-level migration 적용 경로·계정 전환·프로필 복원 흐름 추적이다.
- 다음 행동: 규칙 문서 반영 커밋 및 로그를 확인한 후, RESUME의 live 포인터를 갱신하고 프로필 생명주기 감사의 기존 NEXT ACTION으로 복귀한다.

## 11. 2026-12-27 프로필 생명주기 감사 종료 결과

### Auth 및 프로필 생성
- 이메일 가입은 Auth `signup`에 nickname/referral/country/locale/birth_date metadata를 전달한다. 응답에 access token이 있으면 AuthGate가 access/refresh token을 DataStore에 저장하고, 토큰이 없으면 이메일 인증 완료 후 로그인하도록 안내한다.
- 게스트 시작은 anonymous `signup`으로 별도 Auth user를 만들고 nickname/display_name/country/locale metadata를 전달한다. UI는 게스트 기록이 현재 기기에 연결되고 앱 삭제·데이터 초기화·기기 변경 시 접근을 잃을 수 있다고 안내한다.
- AuthGate에는 기존 anonymous user를 영구 이메일 계정으로 승격하거나 identity를 연결하는 흐름이 확인되지 않았다. 영구 이메일 가입은 별도 Auth signup 경로이므로 기존 게스트 계정/프로필이 자동 이전된다고 가정할 근거가 없다.
- `backend/supabase/migrations/20261220_auth_profile_hardening.sql`가 `on_auth_user_created_profile` AFTER INSERT trigger를 생성한다. `supabase/migrations/20261221090000_allow_guest_signup_without_birth_date.sql`는 같은 trigger function을 교체할 뿐 trigger를 만들지 않는다. 그러므로 backend migration 선행은 필수다.
- `20261221090000`의 handler는 영구 계정의 birth_date를 private.member_age_verification에 저장하고 profiles row를 생성한다. `20261221041200_strip_birth_date_from_auth_metadata.sql`의 `zz_strip_signup_birth_date_metadata` trigger는 auth.users AFTER INSERT에서 metadata의 birth_date를 제거한다. PostgreSQL의 동일 이벤트·타이밍 trigger 이름순 실행에 따라 `on_auth_user_created_profile`이 먼저 실행되어 저장 handler가 birth_date를 읽은 뒤 제거 trigger가 정리하는 구조다.

### 앱 load/save/restore
- `CloudProfileApi.load()`는 `/auth/v1/user`에서 현재 user ID를 확인하고 해당 profiles row를 조회한다. row가 없으면 동기화 오류를 반환한다.
- `CloudProfileApi.save()`는 현재 user ID를 본문에 넣어 `POST /rest/v1/profiles?on_conflict=id` upsert를 수행한다. backend schema의 본인 row insert/update RLS 정책과 의도상 일치한다.
- 전체 프로필은 앱 로그인 시 자동으로 전부 복원되지 않는다. MainActivity가 자동 조회하는 profile 값은 seeking_romantic이며, 실패하면 false로 기본 처리한다. CloudProfileSyncCard의 명시적 불러오기 버튼은 서버 row를 읽어 UI 상태를 채우고, 저장 버튼은 현재 프로필 필드를 upsert한다.
- 프로필 사진은 일반 profiles upsert와 별도로 비공개 Storage에 업로드한다. avatar_url은 공개 URL이 아닌 객체 경로이며, 메타데이터 PATCH 실패 시 신규 객체 삭제를 시도한다. 이전 사진 객체 정리 실패는 best-effort로 처리된다.

### 삭제·권한·배포 경로
- profiles.id는 auth.users(id) FK이며 ON DELETE CASCADE다. delete-account Edge Function은 caller JWT로 계정을 확인하고 이메일/비밀번호 재인증 후 service-role로 Auth user를 삭제한다. profiles 등 FK 자식 row는 cascade 대상이며 사진 삭제 실패는 account_deleted=true와 cleanup_required=true로 분리해 반환한다. 이메일/비밀번호가 없는 anonymous guest는 현재 이 삭제 함수의 재인증 요건을 충족하지 못한다.
- backend schema는 profiles RLS와 본인 insert/update 정책을 설정한다. auth trigger는 SECURITY DEFINER 함수로 실행된다. 운영 DB에서 실제 적용됐는지는 확인할 수 없다.
- 저장소에는 supabase/config.toml과 Supabase DB migration 자동 배포 workflow가 없다. README의 수동 경로는 backend schema 및 auth trigger migration을 먼저 실행하고, 후속 top-level migrations를 파일명 순서로 SQL Editor에서 적용하는 방식이다. GitHub 파일 존재는 원격 DB 적용 증거가 아니다.
- top-level migration 97개 중 세 버전 접두사(20261221050000, 20261221051000, 20261221052000)가 각각 2개 파일에 중복된다. 현재 README의 수동 SQL 적용 경로와는 별개지만, Supabase CLI migration history로 전환하기 전 중복 version을 해소해야 한다.
- profile lifecycle 전용 테스트는 부족하다. 확인된 CloudProfilePhotoSaveTest는 사진 제거 의도만 검증하며, Auth signup, trigger 생성, 최초 profile row, cloud load/save/restore, 계정 삭제를 직접 검증하는 테스트는 확인되지 않았다.
- 최신 감사 기준 HEAD `22e9bce4440785e0e1449b3f8ba1844252542880`의 push CI run `52016779102`는 completed/success이며, workflow는 `:app:testDebugUnitTest`를 실행했다. APK 빌드나 운영 DB 검증은 수행하지 않았다.

### 결론
- 신규 Auth user의 profiles row 생성은 backend auth trigger migration을 포함한 문서상 수동 적용 절차를 완료한 경우 조건부로 보장되는 구조다. top-level guest migration만으로 trigger 설치가 보장되지는 않는다.
- 앱은 프로필 클라우드 load/save 기능을 제공하지만 전체 프로필의 자동 복원은 아니다. 현재 로그인 시 자동 복원은 seeking_romantic 설정에 한정된다.
- 게스트 계정 승격/기존 데이터 이전은 현재 앱 흐름에서 확인되지 않았다. 계정 삭제도 이메일/비밀번호 재인증 기반이어서 anonymous guest에는 맞지 않는다.
- 코드 결함을 재현해 확정하지 못했고 운영 DB 접근도 없으므로 이번 감사에서는 앱/SQL 소스 변경을 하지 않았다. 위 항목은 기능 부재·운영 검증 한계·향후 migration 관리 위험으로 분리해 기록한다.


## 12. 2026-12-27 ACTIVE 리포트 다듬기 1차 3단계 종료

### 1단계 — route 123 실제 일반/전문 문장 대조
- 기존 route 123 fixture는 자기 수용·자기 신뢰·자기 대우 자원이 충분히 지지되는 응답을 만들어 두 개의 강점 이야기를 생성한다. 동일한 낮은 자원 대비 facet을 두 story match가 함께 선택할 수 있지만, Composer는 대비 문장을 첫 이야기(index 0)에만 넣는다. 따라서 match 데이터의 중복 대비 참조가 리포트 본문 중복으로 이어지지는 않는다.
- 영역 본문은 측정된 동의 수준을 설명하고 storyText는 적용 장면·행동·추가 이점과 주의점을 설명하므로 기능이 다르다. facet 이름이 반복된다는 이유만으로 중복 결함으로 판정하지 않았다.
- 전문 대비 문구가 “영역별 차이: 비교와 외부 평가의 영향의 자원에 관한 …”로 조사 연결이 어색한 것은 재현 가능한 문장 결함으로 확인했다.

### 2단계 — ACTIVE 21 및 연계 보고서 교차 감사
- Draft 추가 검사 경로(기존 18개 route 포함), route 123 공통 이야기 생성, 응답 근거·패턴·스토리 플래너/매처/Composer를 검토했다. 영역 본문과 storyText의 역할, 일반/전문 출력 차이, 미응답·맥락·안전 응답 분리, 근거 수와 측정 지표 연결을 대조했다.
- OneStage 3개 보고서(NBTI, ADHD, psychopathy)의 영역 서술, 응답 분포, 전문 수치 구조, 비진단 경계와 회귀 테스트를 확인했다. psychopathy 제목/진단 disclaimer의 제품 결정은 이전 사용자 승인 근거가 없어 임의 변경하지 않았다.
- CORE DNA·관계별 NBTI 통합, 행동심리, 전문 관계 리포트, 누적 리포트 및 그래프 축 라벨/보관 화면의 기존 근거·테스트를 교차 확인했다. 자기보고를 관찰 사실로 바꾸는 표현, 근거가 부족한 영역의 과장, 일반/전문 중복 등 추가 재현 결함은 확인하지 않았다.
- 공통 AssessmentNarrativeEngine의 legacy domainStory는 현재 production 호출 경로에서 사용되지 않고 직접 단위 테스트 대상으로만 확인됐다. 현재 Draft 실제 보고서의 domainNarrative는 metric/meaning에 맞는 storyLevel을 사용한다. 미사용 legacy branch를 제품 결함으로 오인해 변경하지 않았다.
- Draft profileStory는 comparisonGroup/value를 채우는 reviewed metadata가 없어서 null로 끝난다. 서로 다른 facet의 같은 metric/meaning만으로 비교 가능성을 추정하지 않는 현재 방침을 유지했다.

### 3단계 — 최소 수정·회귀 검증
- `app/src/main/java/com/lovematchai/AssessmentNarrativeStoryComposer.kt`: 전문 대비 문장을 “영역별 차이: [영역]에서 …”로 수정해 조사 연결을 자연스럽게 했다.
- `app/src/test/java/com/lovematchai/AssessmentNarrativeStoryIntegrationTest.kt`: route 123에서 자기 수용·자기 신뢰 story가 같은 낮은 자원 대비 facet을 선택하는 응답 fixture를 만들고, 일반/전문 각 대비 문장이 정확히 한 번만 나타나며 두 번째 story에서 반복되지 않는지 확인하는 테스트를 추가했다. 두 기존 테스트의 기대 문구도 수정된 표현에 맞췄으며 검증 조건은 약화하지 않았다.
- 첫 CI run 52017599108은 419 tests 중 기존 기대 문자열 2건이 실패했다. 원인을 확인해 테스트 기대값만 수정했다.
- 수정된 source/test SHA `29c6681c2306b42163588fd14236ee6234c555b8`의 Theme 2 validation run #2975 / 52017869765는 completed/success, `:app:testDebugUnitTest` 419 tests / 0 failures. APK 패키징은 실행하지 않았다.
- CI 결과 기록 후 docs-only HEAD `31ef143a8914b1abf66c8c3bd31c56ab4a2a7be5`의 run #2977은 당시 in_progress였으므로 최종 성공으로 간주하지 않는다.

### 결론 및 다음 지점
- 이번 리포트 다듬기 배치에서 확인된 수정 대상은 전문 대비 문구 1건이었다. 실제 중복 노출은 회귀 테스트로 발생하지 않음을 확인했다.
- 나머지 검토 경로는 기존 테스트와 근거 경계가 유지되어 추가 수정하지 않았다. 의미가 불분명한 보고서 문구를 추측으로 바꾸지 않았다.
- 다음 리포트 배치는 새로운 사용자 요청 또는 새로 추가된 리포트 경로를 기준으로 이어가며, 이미 완료된 route 123/OneStage/통합 보고서 감사를 반복하지 않는다.

## 13. 2026-12-27 사용자 결정 — 리포트 전수 완결을 최우선으로 재배치

### 우선순위 변경
- 사용자 지시: “리포트부터 완전히 끝나면 나머지 검사하도록 계획에 넣자.”
- 최우선 작업은 ACTIVE 21개 검사 전체의 일반·전문 리포트 품질 전수 완결이다. 기존 12절의 ACTIVE 리포트 다듬기 1차(route 123 및 관련 보고서 교차 감사)는 완료된 하위 작업으로 보존하지만, 이를 전체 리포트 완료로 간주하지 않는다.
- 리포트 전수 완결 전까지 ACTIVE 공통 기반 안정성, 인증/푸시/프로필/계정 삭제, 기타 페이지·기능 회귀 및 나머지 검사 영역은 보류한다. 보안·데이터 손실을 막는 긴급 대응 외에는 새 비리포트 변경을 시작하지 않는다.

### 리포트 단계 완료 조건
1. docs/MENU_USAGE_STATUS.md 기준 ACTIVE 21개 전부의 실제 생성 경로·사용자 노출 경로를 확인한다.
2. 검사별 일반 리포트와 전문 리포트(해당 유형이 실제 존재하는 경우)를 각각 확인한다. 전문 리포트가 없는 경우 코드 근거와 함께 N/A로 분류한다.
3. 질문·선택지와 점수/지표/영역 매핑, 경계값·응답 조합·미응답·근거량·문장 확신 수준을 검증한다.
4. 일반 리포트의 개인화·자연스러움·중복·누락·모순, 전문 리포트의 추가 정보 가치·수치/근거 정합성·일반 문장 반복 여부를 검증한다.
5. 그래프 축·영역명·범례 식별성, 비진단 경계, 검사별 안전 안내를 검증한다.
6. 재현 가능한 결함은 최소 수정과 회귀 테스트까지 완료한다. 각 검사별 상태를 완료/미해당/차단으로 분명히 기록한다.
7. ACTIVE 21개 전체의 항목이 빠짐없이 분류되고 재현 가능한 결함이 닫혀야 리포트 단계 종료로 본다. 차단된 항목이 남으면 전체 완료로 선언하지 않고 blocker를 명시한다.

### 이미 완료된 리포트 작업 — 재사용
- 12절 route 123 일반·전문 실제 문장 대조 및 전문 대비 문구 수정/회귀 테스트.
- 12절에 기록된 ACTIVE 21개 및 OneStage 3종, CORE DNA·관계별 NBTI 통합, 행동심리, 전문 관계, 누적 리포트·그래프/보관 경로의 교차 감사 결과.
- 위 완료 항목은 새 근거·변경이 없는 한 반복하지 않고, ACTIVE 21개 전체 완료 매트릭스에 근거로 연결한다.

### 보류 중인 비리포트 작업
- 직전 “계속해봐” 작업에서 시작된 공통 기반 취소 전파 보완:
  - 4803e76f28583c5d88ca91a569776e90ec2cd5b3: PushTokenManager/AuthGate/CloudProfileSync best-effort 취소 전파 helper 및 테스트 추가.
  - 76710c5aa391d592fde1cab4ae75d680a3be6324: 푸시 토큰 sync/unregister/registerFromSavedSession 직렬화 및 회귀 테스트 추가.
  - WORK_LOG.md에는 두 변경의 별도 항목이 기록되어 있다. 두 SHA의 CI/단위 테스트는 이 상태 기록 시점에 완료 성공으로 확인되지 않았으므로 리포트 작업과 섞어 추가 수정하지 말고, 리포트 우선 단계 중에는 CI 상태 확인·기록만 허용한다.
- 서버 FCM/Storage 통합 및 Android 실기기 검증은 미실시. 중간 APK 빌드 금지.

### 현재 NEXT ACTION
- 리포트 전수 완결 묶음 2026-12-27-active-report-completion-01을 시작한다.
- ACTIVE 21개 목록과 각 검사별 일반/전문 report route, 생성기, fixture/test 위치를 인벤토리화한다. 12절에서 이미 완료한 검토는 재사용하고 미검토·불충분 검증 대상부터 순서대로 진행한다.
- 리포트 우선 단계가 끝나기 전에는 3단계 ACTIVE 공통 기반 감사와 나머지 검사·페이지 통합 회귀를 시작하지 않는다.

### CI 상태 추가 기록 (2026-12-27 07:41 KST)
- 취소 전파 helper/test 커밋 4803e76f28583c5d88ca91a569776e90ec2cd5b3의 run #2982 / 52018865752: completed / success.
- 푸시 토큰 작업 직렬화 커밋 76710c5aa391d592fde1cab4ae75d680a3be6324의 run #2984 / 52018972380: failed. 원인은 CoroutineCancellationPolicyTest.kt에서 CoroutineScope 없이 async를 호출한 컴파일 오류 2건이다.
- 테스트 호출만 수정한 10d5ce74cf62c62c2a8a47f22650e78814912882의 run #2988 / 52019531041: 마지막 확인 시 in_progress. 성공 여부 미확인.
- 이 추가 기록이 위의 최초 상태 요약을 보완한다. 리포트 전수 완결 전에는 추가 비리포트 구현/감사를 보류하고 run #2988 결과만 확인한다.


## 14. 2026-12-27 ACTIVE 리포트 전수 완결 진행 — 1차 구현·검증 묶음

### 현재 상태와 범위
- 작업 묶음: `2026-12-27-active-report-completion-01`.
- 사용자 최우선 결정에 따라 ACTIVE 21개 검사 리포트 외의 기능·페이지 감사 및 구현은 계속 보류한다.
- ACTIVE 21개 실제 검사 라우트는 OneStage 3개(114–116)와 Draft 18개(118–135)다. 117은 검사 허브이므로 검사 수에 포함하지 않는다.
- Draft 질문은행은 18개 검사, 총 381문항으로 확인했다. 검사별 영역 수는 2–6개이며, 모든 문항에 사용 가능한 scoring rule이 있는지 확인하는 테스트가 존재한다.
- Draft의 실제 사용자 경로는 `DraftAssessmentScreen` → `DraftAssessmentEngine.analyze` → 일반/전문 문장 생성 → `ArchivedAssessmentReport` 저장 → `AssessmentReportContent`의 일반/전문 탭이다. 예시 미리보기는 별도 preview/sample로 표시·보관 제한된다.
- OneStage의 실제 사용자 경로는 `OneStageAssessment`의 NBTI/ADHD/psychopathy 질문은행과 `OneStageScoring.analyze`의 일반/전문 서술 생성이다. 12절에서 완료한 기존 OneStage 및 관련 교차 감사는 재사용한다.

### ACTIVE 21개 검사별 중간 분류 — 최종 완료 판정 아님

| 라우트 | 검사 | 현재 분류 | 다음 확인 |
|---:|---|---|---|
| 114 | NBTI | 기존 심층 감사 근거 재사용 | 이번 레이더 축 번호·범례 변경의 영향 및 전체 흐름 최종 확인 |
| 115 | ADHD | 기존 심층 감사 근거 재사용 | 일반/전문 응답 지표·그래프와 안전 경계 최종 확인 |
| 116 | 사이코패스 성향 | 기존 심층 감사 근거 재사용 | 일반/전문 지표·그래프 및 비낙인 서술 최종 확인 |
| 118 | 우울감·기분 변화 | Draft 경로·기본 테스트 인벤토리 완료 | 안전 확인, 2주 빈도 지표, 서술·그래프 심층 검토 |
| 119 | 불안·걱정 반응 | Draft 경로·기본 테스트 인벤토리 완료 | 빈도/긴장/회피 영역의 문장 흐름과 근거 수준 |
| 120 | 강박적 사고·행동 | Draft 경로·기본 테스트 인벤토리 완료 | 생활 영향 척도, 반복 주제 간 중복 및 안전 경계 |
| 121 | 사회적 상황 긴장·회피 | Draft 경로·기본 테스트 인벤토리 완료 | 평가·대화·발표·회피 영역의 개별 의미와 반복 |
| 122 | 애착 패턴 | Draft 경로·기본 테스트 인벤토리 완료 | 관계 맥락 재인용 방지, 두 축의 균형·전문 추가 가치 |
| 123 | 자존감·자기존중감 | 기존 심층 감사 완료 근거 재사용 | 새 공통 그래프/맥락 변경 영향만 최종 확인 |
| 124 | 스트레스·부담감 | Draft 경로·기본 테스트 인벤토리 완료; 그래프 수정 반영 | 실제 영역별 레이더 축·척도·본문 연결과 일반/전문 흐름 |
| 125 | 번아웃·소진 | Draft 경로·기본 테스트 인벤토리 완료 | 역할 맥락, 회복/거리/인지·정서 영역 간 해석 |
| 126 | 수면 패턴·수면의 질 | Draft 경로·기본 테스트 인벤토리 완료 | 빈도 척도와 회복감·낮 기능의 해석 구분 |
| 127 | 음주 습관·생활 영향 | Draft 경로·기본 테스트 인벤토리 완료 | 음주량·빈도·동기·안전 항목 비점수화/안내 |
| 128 | 식습관·섭식 패턴 | Draft 경로·기본 테스트 인벤토리 완료 | 식사 리듬/감정/제한과 안전 항목 경계 |
| 129 | 공황 반응 | Draft 경로·기본 테스트 인벤토리 완료 | 빈도·강도·회피·회복의 척도 및 문장 구분 |
| 130 | 외상 후 스트레스 반응 | Draft 경로·기본 테스트 인벤토리 완료 | 발달/외상 맥락, 재경험·회피·각성의 안전한 서술 |
| 131 | 양극성 기분 변화 | Draft 경로·기본 테스트 인벤토리 완료 | 시기·반복·지속 기간·미확정 응답의 비추정 경계 |
| BPD | 경계선 성격 특성 | Draft 경로·기본 테스트 인벤토리 완료 | 감정·관계·자기 이미지·충동 영역의 비진단 서술 |
| EMOTION | 감정 표현 | Draft 경로·기본 테스트 인벤토리 완료 | 자원·기술 중심 해석과 일반/전문 차별성 |
| EMPATHY | 공감 능력 | Draft 경로·기본 테스트 인벤토리 완료 | 공감 자원과 불편감·경계의 의미 분리 |
| AUTISM | 자폐 스펙트럼 특성 | Draft 경로·기본 테스트 인벤토리 완료 | 중립 특성과 생활 기능 영향·발달 맥락 분리 |

> 위 표는 실제 경로·기본 코드/테스트를 확인한 중간 인벤토리다. 어느 항목도 이 표만으로 전수 품질 완료 처리하지 않는다. 최종 분류는 일반·전문 문장, 점수/응답 근거, 그래프, 안전 안내까지 모두 대조한 뒤 갱신한다.

### 이번 묶음에서 확인한 품질 근거
- Draft 전체 18개에 대해 실제 문항·영역과 일반/전문 생성 경로를 확인했다. `DraftAssessmentBankTest`는 모든 18개 검사에서 실제 응답으로 두 리포트가 서로 다르게 생성되고, 미해결 템플릿·내부 태그 노출·선택한 문항 답변의 장문 재인용이 없는지 검증한다.
- 점수·역채점·측정 의미(FREQUENCY/AGREEMENT/IMPACT/DURATION/QUANTITY 등)·안전/맥락 비점수화·미응답·불확실 응답·낮은 근거량·영역 내 응답 분산을 다루는 전용 테스트를 확인했다. route 118의 자해/자살 안전 확인, route 127의 음주 안전, route 128의 섭식 안전 안내는 점수에서 분리되고 행동 가능한 안내를 제공하는 테스트가 있다.
- route 131의 양극성 기분·에너지 변화는 발생 횟수/서로 다른 시기/지속 기간을 추정해 만들지 않도록 별도 경계값·불확실 응답 테스트가 있다. route 130 외상 및 autism 관련 중립 특성·생활 기능 영향 분리 테스트도 존재한다.
- OneStage는 기존 테스트에서 NBTI 축별 최소 근거 및 균형 축, ADHD/psychopathy의 측정 의미·응답 분포·개인화 서술, 모든 3종의 선택 문구 미복사와 일반/전문 차별성을 검증한다.
- 현재까지 확인한 내용은 코드·테스트 근거의 1차 감사이며, 21개 전체의 실제 사용자 관점 문장 흐름·그래프·전문 추가 가치 검토는 아직 끝나지 않았다. 따라서 ACTIVE 21개 전체 완료로 표시하지 않는다.

### 이번 묶음의 실제 수정
1. `NeonReportVisuals.kt`: route 124 스트레스 영역 평균 사이에 측정되지 않은 관계가 있는 것처럼 보이던 연결망 그래프를 제거하고, 실제 영역 평균을 표시하는 기존 ResponseRadar로 교체했다.
2. `DraftAssessmentScoring.kt`: 일반/전문 본문에서 관계·역할 등 contextOptions 선택 문구를 그대로 재인용하던 부분을 제거했다. 선택 맥락은 점수·종합지수에 합산하지 않는 참고 정보임을 안내한다.
3. `DraftAssessmentBankTest.kt`: contextOptions가 있는 Draft 검사에서 선택 문구가 일반/전문 본문에 그대로 노출되지 않는지 검증하도록 회귀 테스트를 갱신했다. 기존 질문 응답 미복사·점수·안전 검증은 유지했다.
4. `NeonReportVisuals.kt`: Draft 일반 리포트에서 응답 완료량만 보여주던 영역에 동일한 측정 의미·척도별 실제 영역 평균 레이더/독립 미터를 추가했다. 전문 리포트의 상세 수치 목록은 유지한다.
5. `NeonAssessmentDesignTest.kt`: Draft 레이더 축에 전달되는 영역명과 평균값이 원본 영역값에 정확히 대응하는지 검증을 보강했다.
6. `NeonReportVisuals.kt`: 레이더 축 끝에 번호 표식을 추가하고, Draft 일반 리포트에 번호가 대응하는 전체 영역명 목록을 표시했다. 작은 화면에서 축 이름이 축약되어도 식별 가능하도록 했다.

### 커밋·CI 추적
- route 124 그래프 수정: `b7a4ed2eced62ee69da80accf0b2be554082c322`; run #2996 / `52021924584`: completed / success.
- 맥락 선택 문구 제거: `e9e14a273a414a402e309fab85bc894a9237d64e`; run #2998 / `52022022232`: failed. 기존 테스트가 선택 문구 출력 동작을 기대한 것이 원인이며 `DraftAssessmentBankTest.kt:145`에서 실패했다. 새 원칙에 맞춰 테스트 기대값을 수정했다.
- 맥락 재진술 방지 테스트: `d598fb9004ebaaa9df26437c00e9cf59f3003eb1`; run #3000 / `52022061388`: completed / success. job log에서 `BUILD SUCCESSFUL` 확인.
- Draft 일반 벡터 그래프 추가: `9e52be368259a8b1e8a75e00a9cb18f1e7fe5a61`; run #3002 / `52022130459`: 마지막 확인 시 in_progress.
- 그래프 축-측정값 대응 테스트: `fcd83f91753b18a70d60c4661e7437ce6816ff49`; run #3004 / `52022160507`: 마지막 확인 시 in_progress.
- 레이더 번호 표식 및 범례 대응: `310cd406d6c9503982cb002b1a3b2042690067e9`; run #3006 / `52022269583`: 마지막 확인 시 in_progress.
- 최신 작업 로그 HEAD: `23af50c2dc2a24862d5cced28e3b30496a5e72be`; 해당 docs HEAD run #3007 / `52022288188`: 마지막 확인 시 in_progress.
- 위 CI는 Android 단위 테스트 검증이며 APK 패키징·실기기 UI 검증은 아니다.

### 다음 작업 — 리포트 범위 안에서 계속
1. run #3002, #3004, #3006 및 현재 HEAD CI 결과를 정확한 SHA 기준으로 확인한다. 실패 시 해당 job log를 읽고 리포트 관련 최소 수정·회귀 검증만 수행한다.
2. Draft 18개 각각의 일반/전문 문장을 실제 응답 조합으로 더 읽고, 응답을 재진술하는지, 통찰이 근거에서 나오는지, 전문 보고서가 새로운 정보량을 주는지 확인한다.
3. 검사별 그래프 그룹·척도·축 이름·번호 범례·본문 일치와 1–2개 영역/미응답 등 경계 조건을 전수 확인한다.
4. OneStage 3종의 기존 완료 근거를 재사용하되, 이번 벡터 그래프 변경이 해당 경로에 미친 영향만 추가 확인한다.
5. ACTIVE 21개 각각을 완료/미해당/차단으로 매트릭스에 분류하고, 남은 재현 결함을 최소 수정한다. 모든 항목이 닫히기 전에는 리포트 단계 완료 또는 비리포트 작업 재개를 선언하지 않는다.


### 14-1. 2026-12-27 양극성 리포트 응답 재진술 제거 후속 검증

- BIP-16/BIP-17 및 BIP-13/BIP-24 맥락 분기에서 선택 답변을 그대로 되풀이하지 않고, 시간적 관계·지속 기간·미확정 정보의 해석 한계를 설명하도록 일반·전문 서술을 정리했다.
- 추가 검토 중 기존 회귀 테스트 일부가 이전 직접 재진술 문장을 기대하고 있음을 발견했다. BIP-17 세 가지 시기 조합과 반복 횟수 미상 조합의 기대값을 현행 통찰형 문장으로 갱신하고, 선택 문구 비노출 assertion은 유지했다.
- 소스 커밋 `14cd0fcb789e49f8f5e5228f3dec24da482b5342`; 지속 기간 서술 후속 커밋 `3da3b68759d695c74c4e2f40555871af88a5319d`; 회귀 테스트 커밋 `86ef6656ac2b99363558fbc95faeee444b990aab`; 최신 테스트 기대값 정합화 커밋 `a52414130b34429839b756f01307a6a471d87a96`.
- 상태 문서 갱신 직전 live HEAD `a3bcd520182ae788ade013db27fe5b6468d53836`; 해당 SHA의 push CI run #3027 / `52023392118`은 queued다. 소스·테스트 SHA의 run #3025 / `52023225422`, #3026 / `52023373533`은 마지막 확인 시 in_progress다. CI 성공이나 실패를 아직 판정하지 않는다.
- 테스트 기대값 불일치는 수정했으나 최종 회귀 검증은 CI 완료 후 재확인해야 한다. APK 패키징 및 실기기 UI 검증은 하지 않았다.
- 다음 행동: CI #3025–#3027의 각 고정 SHA 결과를 확인하고 실패 시 해당 job log를 조사한다. 그와 독립적으로 ACTIVE Draft 18개 각 검사의 실제 일반·전문 문장과 그래프 연결을 검사별로 심층 대조한다. 모든 21개 완료/미해당/차단 분류가 끝나기 전 비리포트 감사로 이동하지 않는다.


### 14-2. 2026-12-27 Draft route 118–120 심층 검토 추가 결과

- route 118 우울감·기분 변화: 2주 기준 0–14일 빈도 응답을 4개 영역에서 측정하고, MOOD-13 안전 확인 문항은 점수와 분리한다. 기존 tests에서 18개 일반 문항의 빈도 척도/정방향 매핑 및 안전 문항 분리를 확인했다. 벡터 그래프는 같은 빈도·증상 경험 의미의 4개 영역만 비교해야 한다.
- route 119 불안·걱정 반응: 같은 2주 일수 척도를 4개 영역에 적용한다. 걱정의 확장·긴장·초조·회피를 별도 영역으로 유지하며, 기존 tests에서 각 문항의 일수 질문과 FREQUENCY metric을 확인했다. route 118과 같은 단위라도 서로 다른 검사이므로 교차 비교하지 않는다.
- route 120 강박적 사고·행동: 19개 문항은 일상 영향(0–4), OCD-13은 하루 중 반복 사고·행동이 차지하는 시간(분/시간)이다. 기존 코드가 OCD-13을 `지속 기간`으로 표기하고 ‘경험이 며칠 이어졌는지’처럼 해석하는 의미 불일치를 발견해 수정했다. OCD-13은 하루 시간 부담이라는 별도 설명과 보관·그래프 라벨을 사용하고, 단일 문항의 일반화 한계를 명시한다. 4개 영향 영역과 1개 시간량 영역은 같은 평균·레이더 축으로 섞이지 않는다.
- route 118/127/128 안전 확인 문항의 `답하기 어렵다` 응답은 기존에 안전 점수·플래그에서 제외되는 동시에 안내 본문에서도 누락됐다. 실제 우려 응답은 safetyFlags에 유지하고, 미확정 응답은 별도 안전 맥락으로 전달해 ‘위험이 없다는 뜻이 아니다’라는 점과 해당 문항별 안전 지원 안내를 일반·전문 리포트에 표시하도록 수정했다. 미확정 응답을 우려 확정으로 잘못 분류하지 않는다.
- 변경 커밋: route 120 metric/narrative `3abd15bc0d6f189965e29860c6c1569732102c8b`, report label `d2257c1727101236fd5cd143c37c7e26e3f63157`, route 120 회귀 테스트 `46faafe889dbf532da050c9cb9d0e3bec3249d16`; 안전 안내 소스 `280b60f1d76a932d12bbacf7f6e522e829993232`, 안전 회귀 테스트 `d79e3d06ad17bbcde9e5f50eee6f78959209b9aa`.
- 현재 live HEAD `d41257125fe8725d402f0fc6455843f1ac9ae2cb`; push CI run #3038 / `52023838364` in_progress. 앞선 관련 소스·테스트 run #3031–#3037도 마지막 확인 시 in_progress다. 성공 판정 전이다.
- 다음 행동: CI 완료 및 실패 로그 확인. 이후 route 121–123의 질문·점수·응답 조합·일반/전문 문장·그래프 축/범례를 검사별로 대조한다. ACTIVE 21개 전체의 최종 완료 선언은 아직 금지한다.


### 14-3. 2026-12-27 Draft route 121–123 심층 검토 추가 결과

- route 121 사회적 상황 긴장·회피: 20개 문항 모두 긴장·불편과 행동·참여 영향을 묻고, 동일한 0–4 IMPACT 척도로 채점한다. 4개 하위 영역(부정적 평가, 대화·관계, 발표·주목, 회피·신체 반응)이 실제 영역명으로 레이더 축/번호 범례에 전달될 수 있는 구조다. 기존 테스트가 20개 문항의 질문 의미 및 IMPACT metric 일치를 검증한다. route 118/119와 다른 측정 의미이므로 일수 빈도 그래프와 합산하지 않는다.
- route 122 애착 패턴: 24개 문항은 관계 불안 12개와 친밀감 회피 12개, 모두 AGREEMENT/PATTERN_ENDORSEMENT다. 선택한 관계 맥락은 점수화하지 않고 본문에서 구체 선택지를 재인용하지 않는 기존 테스트를 확인했다. 두 영역은 같은 척도를 사용해도 서로 독립된 축이므로 평균을 합쳐 단일 애착 지수로 표현하지 않도록 그래프 grouping key에 영역을 추가했다. 일반·전문 리포트에서 두 축을 개별 표시하고 종합 점수로 합산하지 않는다고 설명한다. 한 축이 높고 다른 축이 낮은 조합에서 cross-domain 합성 비교 문구가 생성되지 않는 회귀 테스트와 그래프 데이터 분리 테스트를 추가했다.
- route 123 자존감·자기존중감은 기존 12절 심층 감사 완료 근거를 재사용한다. 이번 수정은 route 122에만 적용되는 분리 처리이며 route 123 공통 그래프 경로는 변경하지 않았다. 추가 회귀 영향은 전체 CI에서 확인한다.
- 변경 커밋: route 122 그래프 `e934bad5e3898a46f529753844c9254cdf3ba815`; graph test `d99e8a2f86cf662ba53641b79cbc67ea97013fc7`; narrative test `4ea61b518ffa42031d110852c522a88046ed5f7e`.
- 상태 문서 갱신 전 live HEAD `9554473ec0b7ec54ba25871a1ba7688a381ecdb4`; 해당 push CI run #3045 / `52024111104` queued. route 122 source run #3042 / `52024051447`, graph test #3043 / `52024072750` in_progress; narrative test SHA는 마지막 확인 시 push run을 찾지 못했다. CI 완료/성공으로 판정하지 않는다.
- 다음 행동: CI run #3031–#3045의 고정 SHA별 결과와 누락 run을 재확인한다. 이어 route 124–128을 실제 점수/일반·전문 문장/그래프·안전 경계 기준으로 심층 검토한다. ACTIVE 21개 전체 완료 판정은 보류한다.


### 14-4. 2026-12-27 Draft route 124–128 심층 검토 추가 결과

- route 124 스트레스·부담감: 요구 누적·통제감·대처 자원·일상 영향 4개 영역을 확인했다. STR-07 및 STR-09~12/19는 일반 부담 신호와 분리한 PERSONAL_RESOURCE/FREQUENCY로 매핑되고, 나머지 문항은 SYMPTOM_EXPERIENCE/FREQUENCY다. 두 응답 의미는 그래프에서 별도 그룹으로 유지되며, 기존 테스트는 STR-07/STR-19 자원 의미를 검증한다.
- route 125 번아웃·소진: 역할 맥락(직장·학업·돌봄·가사 등)은 선택 맥락으로만 전달되고 점수·종합지수에 합산하지 않는다. 에너지 회복, 심리적 거리, 사고 조절, 정서 조절을 4개 영역으로 분리하며, 안내문은 선택한 역할의 현재 경험에 한정하고 다른 역할·시기로 일반화하지 않는다.
- route 126 수면 패턴·수면의 질: 잠들기/유지, 수면 리듬·환경, 주관적 회복감, 낮 시간 기능의 4개 영역을 FREQUENCY로 구분한다. 최근 한 달 기준을 사용하고 결과 안내에서 문제가 지속되면 의료진과 상의하도록 한다.
- route 127 음주 습관·생활 영향: 음주 빈도와 음주량을 분리하며 ALC-02는 QUANTITY metric 및 술을 마신 날의 음주량 해석을 사용한다. ALC-04 복수선택 동기/상황과 ALC-07 조절 시도는 점수화하지 않는 맥락 정보, ALC-12 안전 항목은 점수에서 분리된다. 선택 문구를 재인용하지 않고 맥락 응답 건수만 계산하는 테스트와 음주량 전용 서술 테스트를 확인했다.
- route 128 식습관·섭식 패턴: 식사 리듬, 감정, 외부·사회적 단서, 제한·조절 영향을 분리한다. ATE-17~19는 PERSONAL_RESOURCE/FREQUENCY, ATE-16은 별도 안전 확인, ATE-20은 증상 경험 빈도로 구분된다. ATE-16의 있음/미확정 응답은 앞선 안전 안내 수정에서 각각 우려와 미확정으로 구분해 일반·전문 리포트에 안내한다.
- 기존 테스트는 역할/맥락 응답의 점수 제외, 다중 선택 응답 수 계산, ALC-02 음주량 전용 표현, ALC/ATE 안전 분리, 음식 제한과 음주 조절의 서로 다른 장면 표현을 검증한다. 이번 124–128 대조에서는 추가 수정은 하지 않았다. 다만 최종 완료는 실제 일반·전문 문장 전체 흐름, 전문 추가 가치, 그래프와 본문 일치 및 관련 CI 결과 확인 후에만 가능하다.
- 다음 행동: route 129–131 및 BPD/EMOTION/EMPATHY/AUTISM 4개 추가 Draft 검사를 심층 대조한다. 이후 21개 매트릭스의 미완료/미해당/차단 상태를 최종 갱신한다. CI #3048 및 이전 고정 SHA별 결과를 계속 확인하며, 비리포트 작업은 보류한다.


### 14-5. 2026-12-27 Draft route 129–131 및 추가 Draft 4종 심층 검토

- route 129 공황 반응: 24개 문항. 증상 발생 빈도와 일상 영향은 점수화하고, PAN-16 촉발 요인/상황 및 PAN-17 최고조까지 걸리는 시간은 점수와 분리한 맥락 정보다. 해당 맥락 문항은 각각 촉발 조건과 반응 속도를 설명하도록 일반·전문 서술을 보강했다. 실제 안전 준비와 불필요한 회피는 문항 안내에서 구분한다.
- route 130 외상 관련 반응: 24개 문항. TR-00 사건 맥락은 점수화하지 않으며, TR-01~16 및 TR-18~24의 기억·회피·정서/관계 변화·경계/각성·생활 영향은 증상/영향 응답으로 분리한다. TR-00 맥락은 사건 특성과 이후 반응을 구분해 해석하도록 안내하며, 사건 맥락 응답만으로 진단을 확정하지 않는다.
- route 131 양극성 기분 변화: 24개 문항. BIP-01~12는 지난 12개월의 구분되는 변화 시기 발생 횟수(OCCURRENCE_COUNT), BIP-14는 주변 관찰 횟수(OBSERVATION_COUNT), BIP-18~23은 한 달 평균 빈도(FREQUENCY), BIP-13/24는 지속 기간(DURATION), BIP-15는 생활 영향(IMPACT), BIP-16/17은 점수에 합산하지 않는 시기 맥락으로 분리했다. 서로 다른 단위의 평균 혼합을 방지하고, 미정량 반복 응답·시기 관계·별도 저하 구간의 해석 경계를 일반·전문 문장과 그래프에서 구분했다.
- BPD 24문항: 감정 조절·관계 안정·자기 이미지·충동 조절을 AGREEMENT/PATTERN_ENDORSEMENT로 측정하며, 진단이 아닌 현재 응답 패턴이라는 경계를 유지한다.
- 감정 표현 20문항: 감정 알아차림·이름 붙이기·표현·표현 조절을 AGREEMENT/PERSONAL_RESOURCE로 해석한다. 부정 방향 문항 EMO-08/12는 역채점해 높은 점수가 자원 활용을 의미하도록 한다.
- 공감 능력 20문항: 관점 수용·정서적 공감·공감 상황 불편감·행동/경계를 구분한다. EMP-04 역채점, EMP-08 사실/해결 우선 패턴(좋고 나쁨으로 단정하지 않음), EMP-09/10 불편감, EMP-17/18 대처 자원으로 분리한다. 불편감과 대처 자원은 각기 다른 장면을 유지한다.
- 자폐 스펙트럼 특성 23문항: 사회적 의사소통·변화/예측 가능성·관심/반복·감각의 중립적 특성과 발달 맥락 AUT-15/16, 실제 기능 영향 AUT-17/22/23을 분리한다. 발견된 의미 매핑 결함을 수정해 AUT-17/22/23을 PATTERN_ENDORSEMENT가 아닌 SYMPTOM_EXPERIENCE/IMPACT로 분류했다. 따라서 중립 특성 동의 점수와 실제 생활 기능 영향 점수가 서로 다른 그래프 그룹으로 남는다.
- 맥락 전용 문항의 일반 안내가 단순 응답 건수만 알려주던 문제를 보완했다. PAN-16/17, TR-00, ALC-04/07, AUT-15/16, BIP-16/17은 각각 촉발 요인·반응 속도·사건 맥락·음주 상황/조절 시도·발달력/환경 범위·변화 시기 관계의 해석 역할을 설명한다. 답변 선택지 자체는 재인용하지 않으며 점수에는 합산하지 않는다.
- 추가 변경 커밋: 맥락 해석 `447f57078bfaffad2e29dda8d5ebf2b4de7b6a55`, BIP 맥락 `38760f5c0aeced1a94c133138524858f94fb7260`, AUT 의미 분리 `35b2e104aea81e5f613391493a990b5dcec7e4fe`, AUT 테스트 `233d1f118b6b97f7287bdd747a209ce160b9f507`, context test compile fix `3f53021e1acc06539cc11cddf1765e4cb781bc3e`.
- 현재 검증 대기: CI #3076 / `52026090663` (AUT source), #3077 / `52026106189` (AUT test), #3078 / `52026123067` (test assertion), #3079 / `52026203967` (context test correction) 모두 마지막 확인 시 in_progress. 이전 #3070–#3075 실패는 context test가 4개 인자를 Triple에 전달한 컴파일 오류 또는 그 이전 기대값 불일치였다. 해당 구조는 ContextCase 데이터 클래스로 수정했고 #3079 재검증 대기 중이다. 최신 성공 CI가 확인되기 전까지 통합 완료로 판정하지 않는다.
- 다음 행동: #3076–#3079 CI 및 후속 HEAD CI 결과 확인. 통과하면 ACTIVE 21개 전체의 일반/전문 본문 흐름, 전문 추가 가치, 그래프·본문 정합성 및 완료/미해당/차단 매트릭스를 최종 대조한다. 비리포트 기능 감사는 계속 보류한다.


### 14-6. 2026-12-27 리포트 문장·그래프 후속 심층 점검 및 CI 보정

- 스트레스(route 124) 그래프는 같은 해석 의미 안에서도 metric이 다른 빈도·영향 그룹을 분리한다. 기존 구현은 여러 metric이 있을 때 `record.title · metric` 형식으로 제목을 구성하므로, 테스트 fixture의 실제 제목 `스트레스`에 맞춰 기대값을 `스트레스 · 빈도`로 정합화했다. 그래프 점수·집계 로직은 변경하지 않았다.
- 자폐 스펙트럼 그래프는 중립 특성(동의), 발달 맥락(AUT-15/16), 생활 기능 영향(AUT-17/22/23)을 하나의 평균으로 섞지 않도록 별도 그룹을 유지한다. 해당 그룹 평균과 포함 영역을 검증하는 회귀 테스트를 추가했다.
- 자폐 발달 맥락 본문에서 발견한 문장 결함: 이전 문장은 응답 점수와 관계없이 어린 시절부터 여러 생활 장면에서 특성이 이어졌다고 단정적으로 읽힐 수 있었다. 실제 응답 문항 ID에 따라 발달 초기 지속성·여러 생활 장면 반복을 구분하고, 0–4 평균 구간에 맞춰 동의 수준을 표현하도록 수정했다. 한 문항만 점수화된 경우 근거 범위를 한 문항으로 제한하고, 미확정 응답은 낮은 동의나 특성 부재로 해석하지 않도록 처리한다. 미확정/부분 응답 및 낮은·높은 동의 회귀 테스트를 추가했다.
- 레이더 다각형은 동일 측정 의미·척도 안의 독립 영역 평균을 한눈에 보여주는 시각적 윤곽이다. 연결선이 축 사이의 상관·인과를 뜻하는 것으로 오해되지 않도록 일반/전문 안내와 접근성 contentDescription을 보완했다. 그래프 데이터와 점수는 변경하지 않았다.
- 주요 변경 SHA: 스트레스 라벨 테스트 `2404104647d105543336de1da27340fa77209ba3`, 자폐 그래프 분리 테스트 `14673862d295d9002f1f6be97816935ffc245d3d`, 자폐 문장 수정/테스트 `4324617043e124cde77255facab9d261b2bbc082`, Kotlin 보간 수정 `8b7684b6454f203b03cfe4fc3323f4c61030c49f` 및 `a18409e84f1c510f6035d6dcf02a045200ad9de0`, metric 라벨 테스트 정합화 `87eba17d2ea0150324f5aefd3d8da37a21768980`, 레이더 해석 안내 `aecc686a7d70563f7b61aff03862e6ad32a268cf`.
- CI 경과: #3087(HEAD `5442f66...`)은 430 tests 중 스트레스 metric 라벨 assertion 1건 실패. #3088/#3090/#3091은 해당 라벨 기대값의 단계적 불일치로 실패했고 최종 fixture 실제 라벨에 맞춰 `스트레스 · 빈도`로 수정했다. #3092/#3093은 `$focus에` Kotlin 문자열 보간 오류, #3094/#3096/#3098은 `$it개` 보간 오류로 실패했다. 두 오류를 각각 `${focus}에`, `${it}개`로 수정했다. 최신 보간 수정 SHA #3102 / `52027719970`는 in_progress, 최신 live HEAD `2b67853f02503bd24cac596ae6e64554f3db69ab`의 #3103 / `52027738458`는 queued다. 실패 run은 이전 SHA의 사실이며 최신 수정 SHA의 성공 여부를 대신하지 않는다.
- 이번 묶음에서 확인한 테스트 실행은 GitHub Actions 기반이며, 로컬 실행·APK 패키징·실기기 UI 검증은 수행하지 않았다. 미검증 상태를 완료로 표시하지 않는다.
- **다음 행동:** #3102와 #3103의 정확한 SHA별 CI 결과를 확인하고 실패 시 로그에서 원인을 재현·최소 수정한다. 그 뒤 ACTIVE 21개 각각의 일반/전문 리포트 전체 흐름, 전문 리포트의 추가 정보 가치, 그래프 축·범례·본문 정합성, 모바일 읽기 흐름을 마저 대조하고 최종 완료/미해당/차단 매트릭스를 갱신한다. 21개 전부 분류되고 재현 가능한 결함이 닫히기 전에는 전수 완결을 선언하지 않는다.


### 14-7. 2026-12-27 자폐 부분 응답 fixture 및 지수 해석 표시 후속

- CI #3102 / `52027719970`는 Kotlin 컴파일을 통과했지만 431 tests 중 `DraftAssessmentBankTest.autismOverviewSeparatesNeutralTraitsFromFunctionalImpact` 1건이 실패했다. 원인은 제품 로직이 아니라 부분 응답 fixture가 `options.lastIndex`를 사용해 score=4가 아닌 마지막 미확정 선택지를 고를 수 있었던 것이다. 테스트가 실제 score=4 옵션을 찾아 선택하고 존재 여부를 assertion하도록 SHA `43681674b3122f69eb8cdfd7c1af96b06c4a58d0`에서 수정했다.
- 전문 리포트의 `NeonReportIndexLabel` / `NeonReportIndexHero`는 0–4 평균을 0–100으로 단순 환산해 표시한다. 기존 안내는 원래 0–4 척도임을 설명했으나 0–100 표시가 백분위나 진단 점수가 아니라는 점을 명시하지 않았다. 두 UI 요소에 해당 안내를 추가했다. 계산식·점수·그래프 데이터는 변경하지 않았다. SHA `746f06c3e8fb8f11623599219ae077d3c56da80b`.
- 검증 상태: 자폐 부분 응답 fixture SHA run #3106 / `52027933886` in_progress; 지수 표시 SHA run #3108 / `52028109292` in_progress; 당시 최신 live HEAD `55facdea72875c95f4ca029c2a7e156ffa4f1744` run #3109 / `52028128112` in_progress. 완료/성공으로 간주하지 않는다.
- 다음 행동: #3106/#3108/#3109의 정확한 SHA별 CI를 확인하고 실패 시 로그를 읽어 최소 수정한다. 이후 남은 ACTIVE 21개 리포트의 일반·전문 본문 전체 흐름, 전문 추가 정보 가치, 그래프·본문·측정 단위 정합성, 모바일 읽기 흐름을 마무리하고 최종 완료/미해당/차단 매트릭스를 갱신한다. 리포트 완결 전 비리포트 검사는 보류한다.


### 14-8. 2026-12-27 공황 반응 PAN-17 맥락 문장의 응답별 분기

- route 129 PAN-17은 최고조까지 걸리는 시간을 묻는 비점수화 맥락 문항이다. 기존 context-only 서술은 모든 선택 응답에 동일하게 “반응이 가장 강해지기까지 걸린 시간”을 언급해, 해당 기간에 갑작스러운 불안 경험이 없었다거나 기억하기 어렵다는 응답도 실제 반응이 발생한 것처럼 읽힐 수 있었다.
- 이제 선택 응답에 따라 세 경로로 분리한다. (1) 해당 기간에 갑작스러운 불안 반응이 없었다면 최고조 시간은 해당되지 않으므로 해석하지 않는다. (2) 기억하기 어렵다면 시간 정보를 미확정으로 두고 빠름·느림을 추정하지 않는다. (3) 실제 시간 범주 응답이 있을 때만 반응 속도와 빈도·생활 영향의 차이를 설명한다. 선택지 원문은 리포트에 재인용하지 않는다.
- 일반·전문 리포트 각각에서 세 응답 조합(미발생, 미확정, 실제 시간 응답)을 검증하는 `panicPeakContextDoesNotAssumeAnEpisodeOrInventPeakTiming` 테스트를 추가했다. source/test 원자적 커밋: `753fe3a29b552413344a3e58526b2f7130eae345`.
- 자폐 발달 맥락 부분 응답 테스트는 실제 score=4 선택을 사용하도록 수정한 뒤, 전문 리포트의 기대 문구도 실제 “한 문항의 점수화 가능한 응답만으로” 표현에 맞췄다. 테스트 커밋 `9b538a9a76432d7c04b688dec233357e02d61a97`.
- CI 경과: #3106 / `52027933886` 및 #3108 / `52028109292`는 431 tests 중 자폐 부분 응답 테스트 1건이 실패했다. #3106은 부분 응답 fixture의 마지막 옵션 선택 문제, #3108은 전문 문구 assertion이 “점수화 가능한”을 누락한 기대값 문제였다. 두 문제를 수정한 #3112 / `52028273763`는 in_progress. PAN-17 source/test #3114 / `52028369476`와 당시 live HEAD `24434c1b37d4a50673e36f8ffc5fff91826734be`의 #3115 / `52028397645`도 in_progress다. 완료/성공으로 간주하지 않는다.
- 다음 행동: #3112/#3114/#3115의 SHA별 CI를 확인하고 실패 시 로그를 근거로 수정한다. 이어 남은 ACTIVE 21개 일반·전문 리포트 전체 문장 흐름, 그래프 정합성, 전문 리포트 추가 가치, 모바일 가독성을 최종 검토하고 완료/미해당/차단 매트릭스를 마감한다. 비리포트 감사는 보류한다.


### 14-9. 2026-12-27 context-only 문항 7개 응답별 서술 전수 점검

- `DraftAssessmentScoring.kt`에서 실제 `context(...)` 규칙으로 선언된 문항은 총 7개(TR-00, PAN-16, PAN-17, ALC-04, ALC-07, BIP-16, BIP-17)임을 코드에서 추출해 확인했다. AUT-15/16은 context-only가 아니라 점수화되는 중립 특성 지표로 별도 응답 수준 서술을 유지한다.
- 7개 문항 전부의 맥락 문장을 응답 상태에 맞게 분기했다. TR-00 사건 경험 미보고/미확정/보고, PAN-16 촉발 요인 없음/미확정/선택, PAN-17 반응 미발생/시간 미확정/실제 시간, ALC-04 해당 없음/상황 미확정/선택, ALC-07 시도 없음/생각만 함/시도 후 조기 중단/계획 기간 지속/미확정, BIP-16 별도 저하 시기 없음/있음/미확정, BIP-17 같은 시기/서로 다른 시기/미확정을 구분한다.
- 선택지 원문을 그대로 다시 쓰지 않고 응답 의미를 자연스럽게 설명한다. ALC-04의 다중 선택은 선택한 옵션 수가 아니라 답변한 질문 수를 표시하며, context-only 정보는 계속 점수·종합지수에서 제외한다.
- 표 기반 회귀 테스트는 17개 상태 조합을 일반·전문 리포트에서 확인하고, 긴 선택지 원문이 결과에 그대로 노출되지 않는지 검사한다. PAN-17은 별도 테스트에서 미발생·미확정·실제 시간 응답을 각각 검증한다.
- CI 이력: PAN-17 전용 SHA `753fe3a29b552413344a3e58526b2f7130eae345` #3114 completed/success. 자폐 부분 응답 테스트 SHA `9b538a9a76432d7c04b688dec233357e02d61a97` #3112 completed/success. 전체 context-only SHA `881b40480041e44e1ffb00c0a201f1e3cc37df84` #3118은 433 tests 중 4건 실패(기존 BIP 문구, BIP 미확정 기대값, ALC-04 응답 수/비합산 문구). #3120/#3122도 이전 기대값이 남은 상태로 같은 4건 실패. BIP·ALC 문구 및 count를 정합화한 SHA `48e8fe7c4d00f979f2eec0c332fdb71395b2cf4d` #3124, ALC-04 positive fixture 기대값까지 정합화한 SHA `cb2567f834b2df361dc0ea7f91ee13961e89cba2` #3126은 in_progress. 최신 live HEAD `c7cfebe6b61762f4c67593270e78833da0abf232` #3125도 in_progress. 완료/성공으로 간주하지 않는다.
- 다음 행동: #3124/#3126/#3125 결과를 SHA별로 확인하고 실패 시 로그의 정확한 assertion을 수정한다. 그 다음 ACTIVE 21개 전체의 일반·전문 리포트 문장 흐름, 전문 리포트 추가 가치, 그래프 정합성, 모바일 가독성 최종 감사를 계속한다. 전수 완료 전 비리포트 영역은 보류한다.


### 14-10. 2026-12-27 context-only 회귀 CI 원인 수렴 및 BIP-17 문장 최종 보정

- #3124 / `52029015001`은 433 tests 중 3건 실패했다. 원인은 BIP-17 일반 문구가 선택지 원문을 그대로 포함해 sanitization에서 잘릴 수 있었던 점, 미확정 BIP-17 응답에 점수 비합산 문구가 빠진 점, ALC-04 positive context fixture 기대값이 새 응답별 문구와 달랐던 점이다.
- ALC-04 기대값은 `cb2567f834b2df361dc0ea7f91ee13961e89cba2`에서 실제 문구로 수정했다. BIP-17 general 문구도 “한 시기”, “서로 다른 시기로 나뉨”으로 바꾸고 미확정 응답에 점수 비합산 맥락 안내를 추가한 source 수정은 `d78ed9703f5b27b0c8797a9af18e01622a97b2eb`에 반영했다.
- 그 전 단계 #3126 / `52029125436`은 433 tests 중 BIP-17 관련 2건이 실패했으며, 위 source 수정으로 해결을 시도한다. 최종 source SHA #3130 / `52029431273`은 in_progress, 최신 live HEAD `675285146c9b2c5e1243431c4098e561d729e0e3`의 #3131 / `52029454788`도 in_progress다. 완료/성공으로 간주하지 않는다.
- 이미 성공한 독립 검증: 자폐 부분 응답 test SHA #3112 / `52028273763` completed/success, 공황 PAN-17 response-aware test SHA #3114 / `52028369476` completed/success. 0–100 지수 설명 변경은 앱 컴파일을 통과했으며, 해당 SHA #3108의 단일 실패는 뒤이어 수정된 자폐 부분 응답 테스트 assertion이었다.
- 다음 행동: #3130/#3131 결과를 확인한다. 실패 시 새 로그에서 정확한 테스트와 assertion을 확인해 최소 수정한다. 전체 context-only 회귀가 성공하면 ACTIVE 21개 일반·전문 리포트의 나머지 본문 흐름과 그래프/전문 정보 가치를 계속 검토한다. 비리포트 영역은 리포트 완결 전 보류한다.


### 14-11. 2026-12-27 context-only 전체 회귀 통과 및 다음 리포트 감사 단계

- BIP-17 general 문구의 선택지 원문 중복 및 미확정 응답의 점수 비합산 안내 누락을 SHA `d78ed9703f5b27b0c8797a9af18e01622a97b2eb`에서 수정했다.
- 이 SHA의 Theme 2 validation run #3130 / `52029431273`는 completed/success다. context-only 문항 7개(TR-00, PAN-16/17, ALC-04/07, BIP-16/17)의 응답별 서술, 점수 비합산, 선택지 원문 재인용 방지 회귀가 포함된 코드 상태가 CI를 통과했다.
- 자폐 부분 응답 테스트 #3112 / `52028273763`와 공황 PAN-17 전용 테스트 #3114 / `52028369476`도 completed/success다.
- 최신 live HEAD는 `13a6eba37561cc0ff8786faca5412a46c5f33aa5`이며 #3133 / `52029645766` in_progress. RESUME/CURRENT_WORK_STATE 문서 SHA `97d894decbaf6a75050d69f57e6bae4abd52773a`의 #3132 / `52029623801`도 in_progress다. 이들은 #3130의 성공을 대체하거나 취소하지 않으며, 각 SHA별로 따로 확인한다.
- 다음 행동: 최신 HEAD #3133 결과를 확인한 뒤 ACTIVE 21개 전체의 일반·전문 리포트 흐름, 전문 리포트의 추가 정보 가치, 그래프 축·범례·본문 정합성, 모바일 가독성 최종 감사를 이어간다. 남은 Draft route 118–128을 우선 검토하고 기존 route 129–131/OneStage 3종의 완료 근거를 교차 확인한다. 모든 ACTIVE 21개가 완료/미해당/차단으로 분류되고 재현 가능한 결함이 닫히기 전에는 전수 완결을 선언하지 않는다. 비리포트 감사는 계속 보류한다.


### 14-12. 2026-12-27 최신 live HEAD 및 CI 포인터 재확인

- context-only 전체 회귀 코드 SHA `d78ed9703f5b27b0c8797a9af18e01622a97b2eb`의 run #3130 / `52029431273` completed/success 상태를 재확인했다.
- 최신 live HEAD는 `2b32feee85bb7cfffec2d40d16a385f5f5e2c205`이며 run #3135 / `52029785997` in_progress. 직전 RESUME/CURRENT_WORK_STATE 갱신 SHA `4013f7f48c950d907f2f33e2475867b502726093`의 #3134 / `52029764053`도 in_progress다. 두 실행은 #3130 코드 성공과 별도로 추적한다.
- 다음 행동: #3134/#3135 완료 상태를 확인하고, 이어 남은 Draft route 118–128의 일반·전문 리포트 본문과 그래프 축·metric·meaning 정합성을 최종 검토한다. 이미 확인된 context-only 7문항, route129–131 및 OneStage 3종의 기존 근거를 재사용해 중복 감사를 피한다. ACTIVE 21개 전체의 완료/미해당/차단 분류와 결함 종결 전까지 전수 완결을 선언하지 않는다.


### 14-13. 2026-12-27 Draft 18종 그래프 데이터 전수 검증 통과 및 안전 응답 수정

- route120 OCD 하루 시간 부담(DURATION)과 일상 영향(IMPACT), route127 음주량(QUANTITY)과 빈도(FREQUENCY)를 분리하는 특화 그래프 테스트 SHA `6d679430f66c2d9c75ef73b0bd3977e7e40b2523`의 run #3142 / `52030297114` completed/success.
- ACTIVE Draft 18개 전체를 실제 DraftAssessmentEngine으로 분석하고 ArchivedAssessmentReport를 구성해 그래프 signal이 점수화 domain과 정확히 일치하는지, metric·meaning이 섞이지 않는지, 각 signal weight가 scoredCount인지, 그룹 mean이 scoredCount 가중 평균인지 확인하는 테스트 SHA `089a26ff0aedbb2171cfec97d223f8e8c21c971e`의 run #3144 / `52030422943` completed/success. Gradle 로그: `BUILD SUCCESSFUL in 1m 38s`. APK 패키징·실기기 검증은 수행하지 않았다.
- 세 안전 확인 문항(MOOD-13, ALC-12, ATE-16)의 기존 구현은 `safetyConcern=true`만 분기해 “없었다”와 “답하기 어렵다”를 같은 불확실성 안내로 처리했다. 실제 선택 응답에 따라 미우려·우려·미확정을 분리하고 일반/전문 리포트 각각을 검증하는 테스트를 추가했다. source/test SHA `a11f0f02d4ce33b5415e1afd99783f0e19ee3442`의 #3146 / `52030735037` in_progress.
- 최신 live HEAD `a09294c54e94f22d7ba7961255223ebb1fc08f68`의 #3147 / `52030766949`도 in_progress. 완료/성공으로 간주하지 않는다.
- 다음 행동: #3146/#3147 CI를 확인하고 실패 시 정확한 assertion을 수정한다. 이어 route118–128의 실제 일반·전문 리포트 문장과 섹션 흐름, 일반/전문 정보 차이, 그래프 설명 및 모바일 가독성을 감사한다. ACTIVE 21개 전체 완료 전 비리포트 영역은 보류한다.


### 14-14. 2026-12-27 안전 확인 3종 및 문항 순서 회귀 통과

- MOOD-13, ALC-12, ATE-16의 안전 안내는 실제 선택 응답을 기준으로 미우려·우려·미확정 상태를 분리한다. 안전 응답은 전부 리포트에 전달하되 실제 우려 응답만 safetyFlags로 유지한다.
- 관찰 기간은 MOOD-13 최근 2주, ALC-12 최근 12개월, ATE-16 최근 4주로 질문과 일치한다. MOOD-13은 최근 2주 내 우려 응답이 있었다면 현재 상태가 괜찮더라도 신속한 전문가 상담과 안전 계획을 안내한다.
- “건강과 안전에 관한 응답” 섹션을 긴 영역별 해석보다 앞에 배치하고, 일반·전문 리포트에서 동일한 안전 상태 구분을 검증한다. 첫 점수화 영역을 포함한 fixture로 섹션 순서도 확인한다.
- source/test SHA `f1b4ac5c8fcab698dae923e73182e72786ebf549`의 Theme 2 validation run #3162 / `52031785007` completed/success. Gradle 로그: `BUILD SUCCESSFUL in 2m 3s`. APK 패키징·실기기 UI 검증은 수행하지 않았다.
- 문항 작성 순서에 따라 domain·meaning·metric 섹션을 정렬하는 변경도 ACTIVE Draft 18개 전체 route loop로 검증했다. #3159의 단일 실패는 MOOD-13 concern 문구 기대값이 강화된 실제 문장과 달랐던 테스트 문제였으며, 최신 테스트 기대값은 실제 문구와 일치한다.
- 그래프/맥락 관련 선행 성공: context-only 7문항 #3130 success, route120/127 metric 분리 #3142 success, Draft 18종 전체 그래프 signal·metric·meaning·scoredCount 가중 평균 #3144 success.
- 다음 행동: ACTIVE 21개 일반·전문 리포트의 문장력, 독자 발견 가치, 전문 정보 추가 가치, 섹션 연결과 그래프 설명·모바일 가독성을 계속 감사한다. 특히 route118–128의 실제 생성 문장과 route127의 문항 순서 개선을 교차 검토한다. 비리포트 영역은 리포트 전수 완결 전까지 보류한다.


### 14-15. 2026-12-27 문서 갱신 후 최신 live HEAD CI 포인터

- 최신 확인 live HEAD `4d53248c55d53840c9dd8393ecd3490b6e31401f`는 WORK_LOG 기록 커밋이며 #3167 / `52032238182` queued 상태다. 최신 앱/테스트 코드 SHA는 `f1b4ac5c8fcab698dae923e73182e72786ebf549`이며 #3162 / `52031785007` completed/success다.
- 다음 세션 시작 시 live HEAD와 그 SHA의 push CI를 재조회한다. RESUME의 SHA/CI는 마지막 확인 스냅샷이며 현재 사실을 대체하지 않는다.
- 다음 작업은 ACTIVE 21개 일반·전문 리포트 문장·구조·추가 정보 가치·그래프 설명·모바일 가독성 최종 감사다.


### 14-16. 2026-12-27 최신 재개 스냅샷 갱신

- 마지막 확인 live HEAD: `579ddaa7ac913501ca3f406af1c8334831a7f035`; push CI #3169 / `52032330928` queued.
- 최신 앱/테스트 코드 SHA `f1b4ac5c8fcab698dae923e73182e72786ebf549`의 #3162 / `52031785007` completed/success.
- 다음 세션 시작 시 live HEAD와 그 SHA의 CI를 재조회한다. 현재 우선순위는 ACTIVE 21개 리포트 문장·구조·전문 정보 가치·그래프 설명·모바일 가독성 최종 감사다.

### 14-17. 2026-12-27 ACTIVE 21개 리포트 품질 고도화 및 메타 재언급 금지 적용

- 사용자 기준: 독자는 이미 검사를 마쳤고 보고서가 그 결과를 분석한 산출물임을 안다. 따라서 질문·답변·응답·검사 과정을 다시 설명하거나 답변 기록을 재인용하지 않고, 도출된 성향·관계 패턴·영역 간 상호작용·강점·긴장·활용 조건을 첫 문장부터 직접 서술한다.
- 저장소 규칙: AI_WORK_RULES.md에 “완료된 검사 과정의 메타 재언급·답변 재인용 금지” 절을 추가했다. 질문/문항/선택지/응답을 다시 가리키는 동의어 문구, 전문 리포트의 “N개 응답” 등 재인용 표현을 피하고, 측정 투명성은 “N개 지표”, “측정값”, “세부 주제 사이의 차이”, “근거가 제한적” 등으로 전달하도록 규정했다.
- 코드 변경:
  - AssessmentNarrativeStylePolisher.kt 신규 공통 보조기: Draft 18종·OneStage 3종의 최종 일반/전문 텍스트에서 메타 재언급과 응답 기록 중심 문구를 정리하고 공백·줄바꿈을 정돈한다. 문구 치환은 보조 장치이며 원문 직접 수정 원칙을 유지한다.
  - DraftAssessmentScoring.kt, OneStageAssessment.kt, AssessmentNarrativeStoryComposer.kt의 최종 생성 경로와 일부 직접 서술·안전 문구를 개선했다.
  - NeonReportVisuals.kt 그래프 제목을 “전체 측정 지수”, “영역별 측정값”, “영역별 특성 분포”로 바꾸고 지표 항목 수 라벨을 정리했다. 기존 레이더/벡터 구조는 유지한다.
  - Draft/OneStage 21개 실제 생성 경로에 메타 표현 금지 회귀 가드를 추가하고 관련 테스트 기대값을 갱신했다.
- 주요 커밋: 98c8a9b0c8d09df054af11ed5a9e0d26623f5e1d, 7af79a236009a9a94e117e63574be5a13f382241, 84048c741dcfcc4e8e7c7deabcf197a47bec37b5, 4807be94986b5f6a6c864d0294b1940268316f00, de7890e1c1510b2a79025d242ea0753cbb15a36c, 79135d4abcea0c233db058b55f7383420bb92e42, a7c8608e7bd0407ddf14ca3c8560c404c2f8b8b1, 9db72560700119179f77cca5d36fdb36b23b0209, 372fc40e1a93b52328ee310ac85cbaeb0129a33b, b43d90473225ea5f28069d5519c36095301ee2f4, 8c8a05a58880aa92e171a7567758225152d9db29.
- CI 경과: #3172/#3173는 기존 21개 테스트 기대값이 이전 표현을 기대해 실패(441 tests 중 21 assertion failures). #3180/#3181/#3182는 Draft 테스트 금지 표현 목록의 쉼표 누락으로 Kotlin test compile 실패. 쉼표를 고친 b43d904...와 NBTI 문구 직접화 8c8a05...의 #3187 / 52034715962, #3188 / 52034745167은 마지막 확인 시 in_progress. 아직 최종 성공으로 판정하지 않는다.
- 최신 문서 HEAD: 537d23ec0d75bc5710724388f545f60bbb742286; 최신 코드 커밋: 8c8a05a58880aa92e171a7567758225152d9db29.
- 미완료: 남아 있는 Planner/Draft/OneStage의 응답·질문 재인용 문장을 직접 서술로 수정, 일반/전문 정보 깊이 차별화, 기존 벡터 그래프의 설명·본문 연결 및 모바일 가독성 검증, ACTIVE 21개 전체 품질 판정표 완료/미해당/차단 갱신.
- 다음 행동: #3187/#3188 CI 확인 → 남은 공통 Planner와 검사별 narrative literals 직접 개선 → 일반/전문·그래프 품질 개선 → 21개 전체 회귀·최종 HEAD CI. 비리포트 감사는 계속 보류한다. APK 패키징·실기기 검증은 수행하지 않았다.



### 14-18. 2026-12-27 전문 리포트 광고 OFF 시 접근 차단 원인 및 수정

- 사용자 보고: 관리자 페이지에서 광고를 OFF로 저장해도 전문 리포트가 열리지 않는다.
- 접근 경로 확인: 21개 검사 결과와 내 리포트 보관함의 전문 탭은 `AssessmentReportTabs`에서 진입 시 `AdRuntimeConfigApi.refresh()`로 서버 정책을 다시 확인한다. 정책 확인이 실패하면 `policyConfirmed=false`로 남아 광고 OFF여도 전문 내용을 fail-closed로 차단한다. 광고 ON/OFF에 따른 최종 접근 판정 함수 `assessmentReportCanOpen` 자체는 OFF + 정책 확인 성공이면 보상 없이 허용하도록 이미 구현되어 있었다.
- SQL 원인: `supabase/migrations/20261221080000_admin_remote_ad_runtime_configuration.sql`의 `public.get_ad_runtime_config()`는 `SECURITY INVOKER`로 실행하면서 EXECUTE 권한을 부여하지 않은 제한 스키마 함수 `private.get_ad_runtime_config()`를 호출했다. 따라서 일반 anon/authenticated 호출자가 내부 함수를 실행할 수 없는 권한 경계가 생겨 정책 조회가 실패할 수 있다.
- 수정: `supabase/migrations/20261227020000_fix_public_ad_runtime_config_permissions.sql`에서 공개 조회 wrapper를 `SECURITY DEFINER`로 교체하고 `search_path='' `를 고정했다. 기존 내부 함수는 입력 없이 공개 광고 운영 설정만 반환한다. anon/authenticated의 공개 wrapper EXECUTE 권한을 명시하고, SECURITY DEFINER 및 두 역할의 권한을 검사하는 migration assertion을 추가했다.
- 회귀 테스트: `app/src/test/java/com/lovematchai/AssessmentReportAdGateTest.kt`에 광고 OFF + 정책 확인 성공 시 무보상 열람, 정책 미확정 fail-closed, 광고 ON 시 보상 요구, 보상 완료 및 전문 탭 요청 여부를 검증하는 4개 테스트를 추가했다.
- 커밋: migration `71b96ec7e6953c723dc32e9d38910e82bca9ef79`; migration 로그 `fb490751ff5795f32f8a18479a0ab80ed8f80352`; 회귀 테스트 `9a6cdbf6613e52bd43e291625246f06518e58f1a`; 테스트 로그 `f2becc52a3a0d08bedeba42b51d16c700aff87fc`.
- 검증 제한: SQL migration은 저장소에 추가했으나 운영 Supabase DB에 적용하지 않았고, anon/authenticated 실 RPC 호출도 실행하지 않았다. Android CI #3193은 이 수정 전 HEAD에서 441개 테스트 중 21개 assertion 실패로 종료되었으며, 새 회귀 테스트 SHA 및 최신 HEAD CI 결과를 별도로 확인해야 한다. APK 패키징·실기기 UI 검증도 미수행이다.
- 다음 행동: 새 테스트 SHA와 최신 HEAD의 CI 결과를 확인한다. 이후 운영 Supabase SQL Editor에서 새 migration을 순서대로 적용한 뒤 일반 회원 세션으로 `get_ad_runtime_config` RPC가 성공하고, 광고 OFF 시 검사 결과·보관함 양쪽 전문 리포트가 무광고로 열리는지 확인한다. 기존 ACTIVE 21개 리포트 품질 작업은 이어서 진행한다.

- CI 후속 확인: migration commit `71b96ec7e6953c723dc32e9d38910e82bca9ef79`의 #3194 / `52035359941`는 441 tests 중 21개 기존 Draft/OneStage narrative assertion 실패로 종료됐다. SQL migration은 Android CI에서 실행되지 않으므로 이 결과는 RPC 권한 수정의 실패를 뜻하지 않는다. 게이트 테스트 commit `9a6cdbf6613e52bd43e291625246f06518e58f1a`의 #3196 / `52035395253`은 마지막 조회 시 in_progress이며, 후속 report narrative commit이 추가된 live HEAD `e529a98951aa6b6827dce88bbe63862a3836f56a`의 #3204 / `52035573043`도 in_progress다. #3196/#3204 완료 결과를 확인해야 새 4개 테스트의 실제 통과 여부를 판정할 수 있다.

- CI #3196 / `52035395253` 완료: 445 tests 중 21개 실패. 실패 목록은 기존 ACTIVE 리포트 서술 기대값 관련 테스트들이며, 새로 추가한 `AssessmentReportAdGateTest` 4개는 실패 목록에 없어 통과했다. 따라서 앱 접근 판정의 OFF/ON 상태 회귀는 통과했지만 전체 CI는 기존 21개 리포트 품질 실패로 실패 상태다. 최신 live HEAD #3204는 별도 확인 중이다.


### 14-19. 2026-12-27 운영 DB 실측 및 광고 정책 RPC 세션 갱신 결함 수정

- 운영 Supabase 프로젝트를 읽기 전용으로 조회했다. `private.ad_runtime_settings`의 실제 값은 `global_enabled=false`, `reports_enabled=true`, `points_enabled=true`, `test_mode=true`였다. 앱의 `AppFeatureFlags.reportAdsEnabled`는 `globalEnabled && reportsEnabled && countryAdsEnabled && (!adminSessionActive || adminAdsEnabled)`이므로, 전역 광고 OFF는 전문 리포트 광고도 OFF로 계산된다. `reports_enabled=true`만으로 광고가 켜지는 구조가 아니다.
- 운영 edge log에서 `get_ad_runtime_config` 호출의 토큰 만료 401/PGRST303 실패와 성공 응답을 대조했다. 이전 14-18의 SQL 권한 결함 가설은 당시 근거만으로 직접 원인으로 확정할 수 없었다. 실제 운영의 공개 RPC 권한은 별도로 조회했고, 현재까지 확인된 직접적인 앱 결함은 광고 RPC 호출이 만료 access token을 그대로 전송한다는 점이다.
- `AuthScreen.kt`의 `SupabaseConnection.authorizedRequest`는 401 시 저장된 refresh token으로 세션을 갱신하고 재시도하는 구현을 이미 갖고 있으며, 앱의 공통 연결 객체에도 refresh callback이 연결돼 있다. 그러나 기존 `AdRuntimeConfigApi.refresh/adminUpdate`는 이 경로를 우회해 `connection.accessToken`을 직접 Authorization 헤더에 넣었다.
- 수정 커밋 `f2073ca14c3f6852ab7dc5299794b04fda87afe7`: `AdRuntimeConfigApi.post` 공통 요청기를 추가하고 조회·관리자 저장 RPC 모두 `connection.authorizedRequest`를 사용하도록 변경했다. 401이면 새 access token으로 한 번 재시도한다.
- 회귀 테스트 커밋 `306e82fcaa2bbc80181ae9eaf6cfc9e1097a4858`: 만료 토큰 → refresh 1회 → 새 토큰 재시도 성공, 정상 200에서는 refresh 미호출을 검증하는 2개 테스트를 추가했다. 기존 광고 OFF/ON 게이트 4개 테스트는 유지했다.
- 최신 push CI는 해당 코드/테스트 커밋 이후 실행 대기 중이다. 아직 컴파일·단위 테스트 성공을 주장하지 않는다. 운영 DB migration 적용/변경은 하지 않았으며, APK 빌드·실기기 UI 확인도 미수행이다.
- 다음 행동: 최신 live HEAD의 CI가 완료될 때까지 상태를 확인한다. 실패하면 실제 테스트/컴파일 오류를 수정하고 재검증한다. 성공 후 앱 업데이트 배포 및 회원 세션에서 광고 OFF 전문 리포트 진입을 확인한다. 운영 DB에 남아 있는 권한 migration은 별도 필요성이 확인되기 전까지 적용하지 않는다.


### 14-20. 2026-12-27 광고 RPC 수정 CI 오류 및 구문 보정

- 최초 구현 SHA `f2073ca14c3f6852ab7dc5299794b04fda87afe7`의 #3249 / `52037450228`은 `AdRuntimeConfig.kt:84`의 중복 닫는 중괄호로 Kotlin 컴파일 실패했다.
- 동일한 구문 오류가 포함된 테스트 SHA `306e82fcaa2bbc80181ae9eaf6cfc9e1097a4858`의 #3252 / `52037488311`, 그 이후 문서 HEAD `2247c274dac081d58e05b8500b72d3de10d4c01b`의 #3254 / `52037507540`도 같은 이유로 실패했다. 이는 회귀 테스트 로직의 실패가 아니라 소스 구문 오류다.
- `AdRuntimeConfig.kt` object 종료부의 중복 괄호를 제거한 수정 SHA는 `a1fada91b49082100c4b7e7320ab7f6002f6f18e`. 해당 SHA의 #3264 / `52037680745`는 마지막 확인 시 `in_progress`이며 Gradle compile/unit tests 단계 실행 중이다. 아직 성공 판정하지 않는다.
- 테스트 2개는 기존 테스트 커밋 `306e82fcaa2bbc80181ae9eaf6cfc9e1097a4858`에 이미 포함되어 있다. #3252가 소스 구문 오류로 중단됐으므로 이 테스트들은 아직 실행·검증되지 않았다.
- 다음 행동: #3264 결과를 확인한다. 성공이면 현재 live HEAD 및 후속 CI 상태를 대조하고, 실패면 로그의 최초 실제 오류부터 수정한다. APK·실기기 검증 및 운영 DB 변경은 하지 않았다.


### 14-21. 2026-12-27 세션 갱신 수정 후 최신 CI 결과

- 구문 보정 SHA `a1fada91b49082100c4b7e7320ab7f6002f6f18e`의 #3264 / `52037680745`는 컴파일을 통과해 447개 테스트 실행까지 진행했다.
- #3264 결과는 447 tests completed, 10 failed로 전체 workflow failure다. 실패 10건은 기존 ACTIVE 리포트 서술 회귀(`AssessmentEvidenceTagsTest` 2건, `DraftAssessmentBankTest` 6건, `OneStageNarrativeContextTest` 2건)이며, `AssessmentReportAdGateTest`의 광고 게이트 및 새 세션 갱신 테스트는 실패 목록에 없다. 따라서 광고 RPC 수정은 컴파일됐고 새 테스트는 실패하지 않았지만, 전체 CI는 성공이 아니다.
- 최초 #3249/#3252/#3254는 중복 중괄호 구문 오류로 실패했으며, #3264는 그 오류를 제거한 소스로 실행된 결과다. 두 실패 유형을 혼동하지 않는다.
- #3264 로그에서 `:app:compileDebugKotlin`, `:app:compileDebugUnitTestKotlin`은 통과했고 `:app:testDebugUnitTest`에서 위 10건이 실패했다.
- 최신 문서 HEAD `78d54ebbcc58a5ae3d9867dafcd6ab574ee9fabb`의 push CI #3265 / `52037888022`는 마지막 확인 시 queued다. 최종 HEAD CI도 완료/성공으로 간주하지 않는다.
- 다음 행동: #3265의 정확한 SHA별 상태를 확인한다. 광고 수정 자체는 컴파일됐고 새 회귀 테스트는 실패 목록에 없으므로, 이번 문제의 수정은 소스 반영 완료·전체 CI는 기존 리포트 회귀 10건으로 실패 상태로 구분한다. 기존 ACTIVE 21개 리포트 작업에서 해당 실패를 계속 처리한다. 운영 DB 변경, APK 빌드 및 실기기 UI 확인은 미수행이다.


### 14-22. 2026-12-27 ACTIVE 21개 리포트 직접 서술·메타 재언급 제거

- 사용자 확정 기준: 독자는 이미 질문과 선택지에 답했고 보고서가 그 결과를 분석한 결과물임을 안다. 따라서 “응답을 살펴보면”, “질문에서 드러난”, “답변을 바탕으로”, “이번 응답에서”처럼 완료된 검사·질문·답변을 다시 인용하거나 분석 과정을 설명하는 모든 표현을 배제한다. 첫 문장부터 도출된 특징·관계·의미를 직접 서술한다.
- 반영한 생성 경로: `AssessmentNarrativePlanner.kt`의 분포·편중·중간 집중·맥락 그룹 대비, `DraftAssessmentScoring.kt`의 story level·근거 부족·비점수화 맥락·안전/미확정·시간 맥락·발달 이력, `OneStageAssessment.kt`의 NBTI/ADHD/사이코패시 도입·분포·영역 해석, `AssessmentEvidenceTags.kt`의 분포/영역 비교, `AssessmentNarrativeStoryComposer.kt`의 자원·부담 대비 및 전문 근거 문구, `AssessmentNarrativeStylePolisher.kt`의 공통 최종 정리.
- 문장 개선 원칙: 선택지 재인용 대신 경험의 양상과 작동 조건을 직접 설명하고, 점수·지표·근거 수는 필요한 방법론적 사실로만 제시한다. 미우려·우려·미확정 안전 구분, 비점수화 맥락, 측정 범위와 인과관계 제한은 유지한다. 일반·전문 리포트의 정보 차별성은 줄이지 않는다.
- 관련 Planner/Evidence/Story/Draft/OneStage 회귀 테스트 기대값을 직접 서술 기준에 맞춰 갱신했다. 5개 주요 생성 파일의 문자열 리터럴을 대상으로 `이번 응답`, `응답을/응답은/응답이/응답에서`, `질문에서`, `답변에서`, `답한`, `문항별/문항 간/문항 수/문항 사이`, `전체 답변`, `응답 신호`, `보고하지 않았다는` 패턴을 검사했을 때 일치 항목은 0건이었다. 이는 해당 패턴의 문자열 스캔 결과이며, 모든 문장 품질의 최종 완료 판정은 아니다.
- 주요 코드/테스트 커밋: `f252db38e951921b4bd0d3cdb9ee241b12b610a6`, `0761c6c9ce9627b05302f51212fae9f8880f9b7f`, `a5b410d17a464dac8cf22962da0e5baaadc1e072`, `624350a3f99057ce41553dea59c54e10be69c6d1`, `0f2f055408de5087a73c91055e7e381b341d0afa`, `ca1118c4e1aa96992bf6f50dd5d0d736f37d75d8`, `aa981943643a687e5e7e7be42541d128c5f8816f`, `91ecf1274b3be75cf6c73c41719371ca19136f39`, `aae2e0165133eda91da45e5d10d52c10e039613c`, `c322ac3d7d4b571c4bc60c2c338e01b87cb7ee32`, `80d3e3c18e06b04cf1551ca4594900cd40e57528`, `053ce531a65cc73e4b0e97ed33b8da0082f75ff3`, `e9b45a203cc5a5f968c2dddf0dae83d9c45245de`, `5f340b81537e9706d43346e0247df0e80ebefee4`, `afeab6a7bec73dd26251f1fd4bfb5c972abfce41`.
- CI 상태: #3248 / `52037258781`은 445 tests 중 16건 실패로 종료됐으나, 이는 후속 수정 전 SHA의 결과다. 코드 SHA `afeab6a7bec73dd26251f1fd4bfb5c972abfce41`의 #3275 / `52037958586`와 문서 포함 live HEAD `ba41b48ffb24388977d220b70679b9c68893062d`의 #3278 / `52037984888`은 마지막 확인 시 in_progress다. 이 결과를 성공으로 간주하지 않는다.
- 별도 광고 RPC 세션 갱신 수정은 CURRENT_WORK_STATE 14-19~14-21의 작업이다. 해당 CI 실패와 이번 리포트 서술 회귀를 혼동하지 않는다.
- 다음 행동: #3275 및 #3278 결과를 SHA별로 확인하고 남은 실패만 수정한다. 그 후 기존 벡터 그래프의 설명 캡션·영역 간 패턴 해석·일반/전문 시각화 차별화 및 ACTIVE 21개 전수 최종 품질 판정을 계속한다. APK 빌드·실기기 검증은 수행하지 않았다.


### 14-23. 2026-12-27 운영 광고 RPC 세션 만료 실증 및 리포트 회귀 후속 수정

- 운영 프로젝트 `isnltruaultbsvljhxsv`의 읽기 전용 실측값: `private.ad_runtime_settings`는 `global_enabled=false`, `reports_enabled=true`, `points_enabled=true`, `test_mode=true`. 앱 `AppFeatureFlags.reportAdsEnabled`는 `globalEnabled && reportsEnabled && countryAdsEnabled && (!adminSessionActive || adminAdsEnabled)`이므로 전역 OFF일 때 전문 리포트 광고도 OFF다. `reports_enabled=true`만으로 광고가 요구되지 않는다.
- 운영 DB 권한 확인: `public.get_ad_runtime_config()`는 SECURITY INVOKER이며 anon/authenticated EXECUTE 권한이 있다. 내부 `private.get_ad_runtime_config()`는 SECURITY DEFINER, `search_path=''`이며 anon/authenticated EXECUTE 권한도 확인했다. `20261227020000_fix_public_ad_runtime_config_permissions` migration은 운영 migration history에 없지만, 현재 확인된 권한은 정상이며 이번 401의 직접 원인으로 볼 근거가 없다. 운영 DB는 변경하지 않았다.
- 최근 24시간 edge log에서 해당 RPC는 401 27건, 200 6건. JWT `expires_at=1798323755`(2026-12-26 22:22:35 UTC)였고 200은 21:22~21:25 UTC, 401은 23:28 UTC 이후 발생했다. 토큰 만료 시각 이후 반복된 401이므로 만료 access token을 갱신 없이 보내던 앱 경로와 일치한다.
- 코드 수정은 이미 반영됨: `AdRuntimeConfigApi.post`가 `SupabaseConnection.authorizedRequest`를 사용해 정책 조회와 관리자 저장 모두 401 시 refresh token으로 갱신 후 새 access token으로 한 번 재시도한다. 세션 갱신은 DataStore의 access/refresh token을 함께 갱신한다. 관련 코드/구문 수정 SHA: `f2073ca14c3f6852ab7dc5299794b04fda87afe7`, `a1fada91b49082100c4b7e7320ab7f6002f6f18e`; 만료 토큰 재시도/정상 요청 미갱신 회귀는 `AssessmentReportAdGateTest`에 포함됐다.
- #3264 / `52037680745`: Kotlin main/test compile 통과, 447 tests 중 10건은 기존 리포트 서술 테스트 실패. 광고 게이트·세션 갱신 테스트는 실패 목록에 없었다. 최신 이전 HEAD #3278 / `52037984888`는 447 tests 중 9건의 기존 리포트 서술 assertion 실패로 종료.
- 후속 리포트 수정: `OneStageAssessment.kt`에서 측정 분포 insight가 같은 영역의 일반 요약 insight 때문에 사라지지 않도록 분포 해석을 우선 노출한다. `DraftAssessmentBankTest.kt`의 제한 근거·맥락 정보·미점수 안내 기대값을 현재 생성 문구에 맞췄다. `OneStageNarrativeContextTest.kt`의 사이코패시 중간 신호 fixture를 실제 choice.signal=2에 해당하는 인덱스 `[1,1,1]`로 정정했다.
- 후속 수정 커밋: OneStage 분포 표시 `91da753be4d1ccc50a659a0bc98f8c41c902a511`; Draft 기대값 `c024ce36626984f2c987c440c01270b6119fafd5`; 사이코패시 fixture `58359e889b383ef228cc028bc90cdff73df5deae`; fixture 변수 참조 정리 `afefa2813840fc7fcb38ae7ebd818a2c17e7f33d`. 각 변경 직후 WORK_LOG에 별도 기록했다.
- 최신 통합 CI: 문서/코드 HEAD `6924769b52b779d1ac7bca31e2ccb58b6eb07a2e`의 #3288 / `52038821830`은 마지막 확인 시 in_progress이며 Gradle compile/unit test 단계 실행 중이다. 성공으로 간주하지 않는다.
- 남은 확인: #3288 완료 후 실패 목록을 대조한다. #3278의 9건 중 현재 명확한 문구/fixture/분포 회귀는 수정했으며, `everyDraftAssessmentGeneratesARealNarrativeFromSelectedAnswers`의 report distinctness assertion은 남아 있을 수 있어 실제 결과를 확인한 뒤 route별 원인을 조사한다.
- 배포 후 실제 회원 세션으로 전문 리포트 재진입을 확인해야 한다. 현재 운영 앱 설치본 반영, 실제 기기 UI, APK 패키징은 미검증이며 운영 DB 변경은 하지 않았다.


### 14-24. 2026-12-27 최신 CI #3288 분석 및 잔여 회귀 재수정

- 코드/테스트 HEAD `6924769b52b779d1ac7bca31e2ccb58b6eb07a2e`의 #3288 / `52038821830`은 Kotlin compile을 통과했고 447 tests 중 5건 실패로 종료됐다. 이전 #3278의 9건에서 4건 감소했다.
- #3288 잔여 실패: `DraftAssessmentBankTest.everyDraftAssessmentGeneratesARealNarrativeFromSelectedAnswers`(일반/전문 본문 구분), `generalAndProfessionalReportsDiscloseExcludedUncertainResponses`(양극성 기간 미확정 분기), `contextOnlyItemsExplainTheirRoleWithoutRepeatingSelectedChoices`(PAN-17/ALC-04 문구), `OneStageNarrativeContextTest.oneStageReportsConnectRepeatedDifferencesToTheNarrativeLayer`(일반 인사이트 보존), `psychopathyDistributionUsesChoiceLanguageInsteadOfAdhdExecutionLanguage`(분포 문구 기대값).
- 추가 수정: OneStage 일반 리포트에서 일반 insight와 측정 분포가 같은 영역에 함께 있으면 하나의 영역 라벨 안에 두 문장을 병합한다. 기존 생활 장면 insight를 보존하면서 실제 선택 분포도 추가한다. 양극성 기간 특수 분기 테스트는 해당 분기가 실제 추가하는 “점수 산출에서 제외했습니다”를 기대하도록 맞췄다. PAN-17은 미발생 조건의 “최고조까지 걸리는 시간”, ALC-04는 “음주 상황을 이해하는 보조 정보” 문구로 기대값을 정합화했다. 사이코패시 분포 기대값은 실제 생성기의 “선호가 낮은 쪽과 높은 쪽으로 뚜렷하게 나뉘며” 표현으로 수정했다.
- 관련 변경 커밋: OneStage 인사이트 병합 `a4f9671ec6f1b9754cb3dca6c3959328696dcdc1`; Draft 맥락·양극성 기대값 `aa404ecdbdbae302e17d23b747f13f33db6806fa`; 사이코패시 분포 기대값 `68e9f9e55b35338f3ba590474a5f9d6bbd926882`. 각 변경은 WORK_LOG에 즉시 append했다.
- 최신 코드/테스트 HEAD `25dba8a29cadaf34983f84c8c627937f18f58ded`의 #3298 / `52039231031`은 마지막 확인 시 in_progress이며 Gradle compile/unit test 단계 실행 중이다. 이전 문서 HEAD #3292 / `52039051335`도 in_progress. 어느 것도 성공으로 간주하지 않는다.
- 남은 미확인 원인: `everyDraftAssessmentGeneratesARealNarrativeFromSelectedAnswers`의 일반/전문 본문 동일성 assertion은 아직 해결되지 않았다. #3298 결과에서 이 테스트가 계속 실패하면, 테스트 루프에 임시 route 진단 출력을 추가해 동일 본문이 발생하는 검사 ID를 확인하고 실제 전문 리포트 정보 차별성을 보완한다. 진단용 출력은 원인 확인 후 제거한다.
- 광고 OFF 원인과 수정은 14-23 근거를 따른다. 운영 DB는 읽기 전용 조회만 수행했고 migration·설정 변경 없음. 앱 업데이트 배포·실기기 전문 리포트 재진입은 아직 검증하지 않았다.


### 14-25. 2026-12-27 검사별 일반 리포트 구성 1차 — 우울감·불안·외상 반응

- 사용자 결정: 기존 서술방식과 문장 흐름은 유지한다. 공통 문체를 전면 교체하지 않고 검사별 목적·측정 구조·영역 관계에 맞춘 구성을 단계적으로 추가한다.
- 첫 적용 검사군:
  - route 118 우울감·기분 변화: 기분·흥미, 몸의 리듬, 생각, 관계·일상의 여러 층위를 연결해 읽도록 일반 리포트의 해석 프레임을 추가했다. 전문 리포트에는 최근 2주 빈도 척도(0~4 범주)와 해석 한계를 명시했다.
  - route 119 불안·걱정: 걱정의 확장, 긴장, 초조, 회피·일상 영향의 서로 다른 장면을 분리해 이해하도록 일반 프레임을 추가했다. 전문 리포트에는 최근 2주 빈도 범주와 진단 비동일성을 명시했다.
  - route 130 외상 후 스트레스 반응: 재경험, 회피, 감정·관계 변화, 경계·각성의 층위를 구분해 읽도록 일반 프레임을 추가했다. 전문 리포트에는 최근 한 달 불편감·일상 영향 척도, 비점수 사건 맥락, 진단 한계를 명시했다.
- 변경 파일: `DraftAssessmentScoring.kt`, `DraftAssessmentBankTest.kt`.
- 결과 커밋: 소스 `a8279ebf4c822dda2b48e6504c3bca1aea3db121`; 회귀 테스트 `1db26cfee5c2ec22148366e2f268c508748d46cb`; WORK_LOG `1b7c91e0dc69924fbe601a3901830398aab034af`.
- 기존 서술방식 보존: 제목·검사 안내·영역별 문단·story composer·그래프 렌더링 및 기존 general/professional voice는 유지했다. 세 검사만 읽기 프레임과 전문 측정 해석을 추가했다.
- 검증 상태: 새 회귀 테스트를 추가했으나 아직 실행 결과 없음. 선행 코드 HEAD `25dba8a29cadaf34983f84c8c627937f18f58ded`의 #3298 / `52039231031`은 completed/failure, 447 tests 중 2 failures(`everyDraftAssessmentGeneratesARealNarrativeFromSelectedAnswers`, `contextOnlyItemsExplainTheirRoleWithoutRepeatingSelectedChoices`). 문서 HEAD `232c94e9fcd30f35b46b3bc6010d403d2877d1c1`의 #3301 / `52039367713`도 동일 코드 계열에서 completed/failure다. 새 HEAD의 CI 결과는 미확인.
- 다음 행동:
  1. 새 프레임의 문구가 검사 범위·측정 단위와 일치하는지 재검토하고 테스트/컴파일 CI 확인.
  2. #3298의 남은 두 실패를 고친다. 특히 일반·전문 본문 동일성 실패는 검사별 route를 특정한 뒤 해당 검사에 실질적 전문 정보를 추가한다. context-only 실패는 해당 질문 ID와 실제 생성 본문을 진단해 기대값 또는 생성 분기를 정확히 수정한다.
  3. 다음 검사군은 route 120 OCD, route 121 사회불안, route 122 애착을 각기 다른 구조로 설계한다. 공통 문단 템플릿으로 평준화하지 않는다.
- 운영 DB 변경, APK 패키징, 실기기 UI 검증은 수행하지 않았다.


### 14-26. 2026-12-27 검사별 일반 리포트 구성 2·3차 — 9개 검사 적용

- 추가 적용:
  - route 120 강박적 사고·행동: 오염·청결, 책임감·확인, 침투 사고, 대칭·정돈을 구분하고 일일 시간 부담을 별도 지표로 설명.
  - route 121 사회적 상황 긴장·회피: 평가 걱정, 대화, 발표·주목, 회피·신체 반응의 상황별 차이와 불편/참여 영향 척도를 설명.
  - route 122 애착: 관계 불안과 친밀감 회피를 독립된 두 차원으로 설명하고 단일 유형으로 환산하지 않음.
  - route 123 자존감: 자기 수용, 판단 신뢰, 실수 후 자기 대우, 외부 비교의 영향을 구분.
  - route 124 스트레스: 부담 누적, 통제감·예측 가능성, 대처 자원, 일상 기능을 분리하고 대처 자원을 부담과 같은 방향의 점수로 취급하지 않음.
  - route 125 번아웃: 에너지 회복, 심리적 거리, 집중·사고, 정서 조절을 구분.
- 총 9개 Draft 검사(118–125 중 118–125의 8개 route 중 118,119,120,121,122,123,124,125 및 route 130) 중 9개 route에 검사별 읽기 프레임을 추가했다. route 126–129 및 131, 추가 4개 검사는 아직 미적용이다.
- 테스트: 첫 세 검사(118/119/130), 두 번째 세 검사(120/121/122), 세 번째 세 검사(123/124/125) 각각에 검사별 프레임 및 전문 측정 설명 회귀 테스트를 추가했다.
- 변경 커밋: route 120–122 source `1024d65e29f7c0fccff4f1c210029a3b44c6e198`, tests `f6a564771c963b64a7c1e62bedf057a0185d8599`; route 123–125 source `7d756a8f47bfc7960e05078ea5274b261f183c0b`, tests `dd7ae043d30077b0dfbaebd223b439e672c5df4d`; WORK_LOG latest `4e1d496d26cb028386db15b15f91ba2608e45316`.
- 기존 문체·영역 문단·그래프 생성 흐름은 유지. 일반 리포트에 검사별 읽기 초점을, 전문 리포트에 실제 측정 구조·해석 경계를 추가하는 점진적 변경이다.
- CI 상태: 첫 적용 source/test SHA `1db26cfee5c2ec22148366e2f268c508748d46cb`의 #3305 / `52041036431` completed/failure, 448 tests 중 2 failures로 확인. 실패는 이전과 동일한 Draft report distinctness 및 context-only test. route 120–125 변경을 포함한 #3312 / `52041237026`은 마지막 확인 시 in_progress. 새 묶음의 성공 여부는 미확인.
- 다음 행동:
  1. #3312 결과를 확인해 9개 검사별 프레임 신규 테스트 통과 여부와 기존 2개 실패의 잔존 여부를 확인한다.
  2. 두 잔여 실패의 정확한 route/실제 출력 차이를 진단해 수정한다. 테스트를 약화하거나 제거하지 않는다.
  3. 다음 검사군 route 126 수면, 127 음주, 128 섭식의 측정 특성과 안전/맥락 안내를 따로 설계한다.
- APK 패키징·실기기 UI 검증·운영 DB 변경은 수행하지 않았다.


### 14-27. 2026-12-27 ACTIVE 18개 Draft 검사별 구성 1차 전수 반영

- 사용자 확정 방향: 기존 서술방식·문장 흐름·기존 그래프를 유지하면서 검사별 목적과 측정 개념에 맞는 읽기 프레임 및 전문 해석 경계를 단계적으로 추가한다.
- 검사별 구성 프레임이 코드에 반영된 Draft 18개:
  1. route 118 우울감·기분 변화 — 기분·흥미 / 몸의 리듬 / 생각 / 관계·일상.
  2. route 119 불안·걱정 — 걱정 확장 / 긴장 / 초조 / 회피·일상 영향.
  3. route 120 강박 — 오염·청결 / 책임감·확인 / 침투 사고 / 대칭·정돈, 일일 시간 부담 분리.
  4. route 121 사회적 상황 긴장·회피 — 평가 걱정 / 대화 / 발표·주목 / 회피·신체 반응.
  5. route 122 애착 — 관계 불안과 친밀감 회피를 독립된 두 차원으로 설명.
  6. route 123 자존감 — 자기 수용 / 판단 신뢰 / 실수 후 자기 대우 / 외부 비교.
  7. route 124 스트레스 — 부담 누적 / 통제감·예측 / 대처 자원 / 일상 기능.
  8. route 125 번아웃 — 에너지 회복 / 심리적 거리 / 집중·사고 / 정서 조절.
  9. route 126 수면 — 잠들기·유지 / 리듬·환경 / 회복감 / 낮 기능.
  10. route 127 음주 — 빈도·양 / 상황 / 조절 시도 / 다음 날 영향, 비점수 맥락 및 안전 확인 분리.
  11. route 128 섭식 — 식사 리듬 / 감정 / 외부 단서 / 제한·조절, 안전 확인 분리.
  12. route 129 공황 — 신체·감정 반응 / 감각 해석·재발 걱정 / 회피·안전 행동 / 회복, 빈도와 최고조 시간 분리.
  13. route 130 외상 반응 — 재경험 / 회피 / 감정·관계 / 경계·각성, 사건 맥락 비점수화.
  14. route 131 양극성 기분 변화 — 기분·에너지·수면 / 생각·말·활동 / 자신감·충동 / 지속·반복·기능 영향, 미확정 횟수·기간·시간 관계 분리.
  15. BPD 특성 — 감정 회복 / 관계 안정감 / 자기 이미지 / 충동 조절.
  16. 감정 표현 — 알아차림 / 감정 명명 / 타인에게 표현 / 표현 조절.
  17. 공감 — 관점 수용 / 정서 공감 / 공감 상황 불편감 / 행동·경계 / 감정 구분·대처 자원.
  18. 자폐 스펙트럼 특성 — 사회적 의사소통 / 변화·예측 / 관심 집중·반복 / 감각 / 발달 맥락 / 생활 기능.
- 전문 리포트는 각 검사에 맞춰 실제 기간·척도·비점수 맥락·안전/진단 경계를 설명한다. 측정하지 않은 원인·진단·영역 간 인과를 추가하지 않는다.
- 기존 서술 구조 보존: DraftAssessmentScoring의 generalNarrative 및 professionalNarrative의 기존 제목·영역별 문단·story composer·pattern insights·그래프 흐름은 유지하고, assessmentSpecificReadingFrame으로 검사별 프레임만 추가했다.
- 일반/전문 차별성: 일반은 쉬운 언어의 읽기 초점, 전문은 측정 구조와 해석 한계를 추가하는 방식으로 확장한다. 18개 route별 품질 테스트로 일반/전문 차별성, 응답 복사 금지, 맥락 비합산 안내, 본문 구조를 확인한다.
- OneStage 3개(NBTI/ADHD/사이코패시)는 OneStageScoring.analyze와 oneStageDomainNarrative에 검사별 개별 서술 흐름이 이미 존재한다. NBTI는 네 선호 축과 방향/중앙 균형, ADHD는 집중·실행 장면, 사이코패시는 관계·정서·행동 선택을 구분한다. 이번 묶음에서는 이 기존 흐름을 공통 템플릿으로 바꾸지 않았다.
- 주요 코드/테스트 커밋:
  - route 118/119/130 source a8279ebf4c822dda2b48e6504c3bca1aea3db121, tests 1db26cfee5c2ec22148366e2f268c508748d46cb.
  - route 120–122 source 1024d65e29f7c0fccff4f1c210029a3b44c6e198, tests f6a564771c963b64a7c1e62bedf057a0185d8599.
  - route 123–125 source 7d756a8f47bfc7960e05078ea5274b261f183c0b, tests dd7ae043d30077b0dfbaebd223b439e672c5df4d.
  - route 126–128 source 5898f0478514201f8d900287617d94238dd00a8f, tests 18252fd2ec04d513956bd928ab6464f11232b593.
  - route 129/131/BPD source c598ffe11789f26342134363d8a5144e1fb652b9, tests 863d2fd36381649edfea7c827639684c0c20ffdb.
  - EMOTION/EMPATHY/AUTISM source 30afcfc95c5306b0de697dff10ccbbf71d720313, tests 701e2b603222394927d45ea0c493592fcd3ddcb9.
- 발견 및 수정한 회귀: PAN-17만 답한 경우 미응답 PAN-16의 question ID가 context-only 분기 선택을 가려 최고조 시간 해석을 누락하던 결함을 확인했다. contextOnlyNarrative가 실제 선택된 evidence만 사용하도록 수정했다. 코드 SHA fa857c646fc4ef4ca7335e18fb8e273d625f180d.
- 테스트 진단 개선: 5개 맥락 전용 문항 검증을 문항별 테스트로 분리했고, Draft 18개 일반·전문 품질 검증도 검사별 18개 테스트로 분리해 실패 route를 식별할 수 있도록 했다. 테스트 SHA ebd3e26d0978c069502a0436bab516da8c55cf71, 9b605d0e19f615e0dda35901f90a2edfa5deef7e.
- CI 상태: 이전 #3329 / 52041852332 및 #3332 / 52041936876은 PAN-17 맥락 테스트와 일반/전문 동일성 테스트 실패(이전 코드/테스트 SHA). PAN-17 수정 후 #3334 / 52042101205는 마지막 확인 시 in_progress. route별 품질 테스트 분리 HEAD #3336 / 52042188608도 마지막 확인 시 in_progress. 아직 18개 전수 통과를 주장하지 않는다.
- 다음 행동: #3334/#3336 CI 결과 확인 → PAN-17 문항별 회귀 및 18개 검사 중 일반/전문 본문 동일 route를 특정 → 해당 route의 전문 정보 차별화 또는 맥락 생성 결함을 최소 수정 → 전체 18개 Draft 및 OneStage 3개 리포트 통합 CI.
- APK 패키징·실기기 UI 검증·운영 DB 변경은 수행하지 않았다.


### 14-28. 2026-12-27 18개 Draft 검사별 일반·전문 리포트 구분 회귀 검증 후속

- #3336 / run `52042188608`은 474 tests 중 1개 실패만 남겼다. route별 18개 general/professional report quality tests는 실패 목록에 없으므로, 18개 Draft 검사에서 일반·전문 본문이 서로 구분되는 조건과 기존 품질 검증은 통과한 것으로 확인했다.
- 유일한 실패는 `panicPeakTimingContextOnlyNarrativeExplainsItsRoleWithoutRepeatingChoices`의 PAN-17 문구 기대값이다. 실제 생성기는 “반응이 가장 강해지기까지 걸린 시간”이라고 설명하고 있어 테스트의 이전 기대 문구 “최고조까지 걸리는 시간”을 현행 서술과 정합화했다. 테스트 SHA `8b0e7a2b47879b892df19bca8c052a877a663648`.
- PAN-17 관련 코드 결함 예방 수정은 별도로 유지한다: 같은 맥락 영역의 미응답 PAN-16이 분기 선택을 가리지 않도록 contextOnlyNarrative가 선택된 evidence만 사용한다. 코드 SHA `fa857c646fc4ef4ca7335e18fb8e273d625f180d`.
- 새 통합 CI: #3342 / `52042598938`은 마지막 확인 시 in_progress. 테스트 수정 후 통과 여부는 미확정.
- 다음 행동: #3342 결과 확인. 실패가 남으면 실제 assertion을 좁혀 수정하고 전체 CI를 다시 확인한다. 통과하면 다음 단계는 실제 리포트 화면에서 일반·전문 탭, 그래프/본문 일치, 모바일 가독성을 검증하는 것이다. 그 다음 리포트 본문 품질을 실제 대표 결과 조합별로 검토하고, 단순 프레임 문구를 넘어 영역별·교차 영역 서술의 질을 차근히 보강한다.
- 현재 단계의 성과: 18개 Draft 검사 각각에 고유한 읽기 초점과 전문 측정 경계를 반영했고, 일반/전문 본문 구분을 검사별로 검증하는 구조까지 마련했다. OneStage 3개 검사 고유 흐름은 보존했다.
- 검증 미완료: APK 빌드·실기기 UI·실제 사용자 데이터 리포트·그래프 시각 일치 검증은 수행하지 않았다.


### 14-29. 2026-12-27 첫 검사별 구성 배치 통합 CI 성공

- #3342 / run `52042598938` completed/success. GitHub Actions의 Kotlin compile, test Kotlin compile 및 `:app:testDebugUnitTest` 단계가 모두 성공했다. PAN-17 기대 문구 수정까지 포함된 코드·테스트 SHA `8b0e7a2b47879b892df19bca8c052a877a663648` 기준이다.
- 검사별 report quality 테스트 18개, 첫/두 번째/세 번째/네 번째/다섯 번째/여섯 번째 검사군의 신규 구성 테스트 및 context-only 문항 테스트를 포함한 통합 검증이 성공했다. 이전 #3336에서 확인된 474 tests 중 유일한 PAN-17 실패는 생성기 문구와 테스트 기대값 정합화 후 해소됐다.
- PAN-17 관련 생성 코드 개선: 실제 선택된 evidence만으로 context-only 분기를 선택해, 미응답 PAN-16이 PAN-17을 덮지 않도록 했다.
- 모듈 맵: `docs/APP_PAGE_MODULE_MAP.md`에 assessmentSpecificReadingFrame, 18개 Draft 검사별 구성, NeonReportDataVisual/ResponseRadar의 동일 측정 의미·척도별 벡터 그래프, 비합산 원칙 및 OneStage 3개 기존 개별 서술 흐름을 기록했다. 문서 SHA `da36c9118d96d891d38d5ec39197028d21063f13`.
- 현재 소스/테스트 검증: 성공. 다만 CI는 코드/테스트 SHA 기준이며, 그 뒤의 변경은 상태 문서·재개 문서·모듈 맵 문서만 해당한다.
- 다음 단계: 코드의 첫 단계 검증은 끝났으므로, 실제 리포트 UI에서 일반/전문 탭과 그래프가 본문 설명과 일치하는지 확인한다. 그 뒤 대표 결과 조합별로 서술의 구체성·반복·근거 부족을 검토하고, 검사별 구성 문구를 넘어 분석 깊이를 점진적으로 개선한다.
- 미수행: APK 패키징, 실제 Android 기기에서의 화면·스크롤·그래프 가독성 확인, 실사용자 결과 데이터 검증은 아직 하지 않았다.


### 14-30. 2026-12-27 NBTI·ADHD·사이코패시 종합 분석 구조 및 벡터 시각화 재설계

- 사용자 요청: 기존 18개 Draft 검사별 구성을 유지하면서 남은 OneStage 3개(NBTI·ADHD·사이코패시)도 LOVE MATCH AI의 개인화 분석 강점이 잘 드러나도록 검사별로 새롭게 구성한다.
- 우선순위 해석: 이 변경은 ACTIVE 21개 일반·전문 리포트 완결 작업의 하위 단계다. 21개 전체 품질 판정은 여전히 미완료이며, 비리포트 공통 기반·기능 감사로 넘어가지 않는다.
- 시작 기준 HEAD: `388a537abe572626956e9769f7a4c83140240eb3` (시작 시 push CI completed/success).

#### 구현 반영
1. `OneStageAssessment.kt` — `OneStageScoring.oneStageSpecializedSynthesis`를 추가했다.
   - NBTI: EI·SN의 생각/정보 처리 조합과 TF·JP의 판단/실행 조합을 별도 문장으로 연결한다. 네 축은 독립 선호 차원이며 새 합산 점수나 행동 예측이 아님을 명시한다.
   - ADHD: 주의 유지·정보 정리, 시작·마무리, 활동 조절·반응 전 멈춤·기다림/전환을 실행 단계로 연결한다. 충분한 근거가 없으면 이 합성 섹션을 생략하고, 여섯 영역을 총점·우열 순위로 합산하지 않는다.
   - 사이코패시: 자기 목적과 정서 신호, 보상 지향과 행동 전 멈춤을 각각 별개의 렌즈로 연결한다. 네 영역을 단일 성향 지수로 합산하지 않고 진단·범죄성·위험도 예측이 아님을 명시한다.
   - 기존 질문·선택지·점수 산식·응답 저장 구조는 변경하지 않았다. 사이코패시 분포 문구의 '선호' 오용을 '행동·선택 경향'으로 바로잡았다.
2. `NeonReportVisuals.kt` — ADHD·사이코패시 전문 리포트의 영역 평균 가중 합산 지수, 0–100 환산, 영역 레이더 연결을 제거했다. 각 영역의 0–4 평균과 점수화 항목 수를 독립 미터로 표시한다. NBTI의 네 축 선호 스펙트럼 및 Draft의 기존 동일 의미·척도 그래프는 유지한다.
3. 회귀 테스트 — `OneStageNarrativeContextTest.kt`에 실제 질문은행을 이용한 세 검사별 합성 구조 테스트를 추가하고 사이코패시 분포 문구 기대값을 갱신했다. `NeonAssessmentDesignTest.kt`에는 ADHD·사이코패시 독립 시각화 경로 테스트를 추가했다. 가중 평균 테스트 명칭과 함수 주석은 동일 측정 의미·척도 전제에 맞춰 정리했다.
4. `APP_PAGE_MODULE_MAP.md`에 검사별 합성 프레임과 그래프의 비합산 경계를 반영했다.

#### 변경 커밋
- OneStage 분석 구조: `52495a135f985157944c89322c6eb5ac123c6958`.
- 독립 영역 벡터 미터: `3b938500ee5f972337ab3ad6adfed082368a598a`.
- 검사별 합성 회귀 테스트: `df117694f0c73d8aa09581905929cd6af8f485ef`.
- 독립 그래프 회귀 테스트: `0924edc324e2a6ca8505526a9aef75a5bbdc1ee6`.
- 합성 코드 구문·문장 보정: `0235616c87b9d130a79fd81c6d7004525661f2f5`.
- 가중 평균 비교 가능성 주석: `edcbf94b55414bd27edfb8f5cb808bac173609b2`.
- 테스트 함수명 정리: `324be49b3833cdeb2033213e618e28e7ac369625`.
- 모듈 맵 갱신: `178098013052845bec3230c9a8d1d1ddf00f5b03`.
- 각 실제 변경은 직후 WORK_LOG에 append-only로 기록했다.

#### 검증 상태와 다음 행동
- 코드·테스트 파일은 GitHub 저장소에 반영됐다. 신규 테스트 및 전체 Kotlin 컴파일/단위 테스트의 성공 여부는 아직 미확인이다.
- 중간 코드/테스트 HEAD `d190daf397e511889444e8e6fe5b8aa97851c951`의 Actions run `52044605685`는 직전 확인에서 in_progress였다. 모듈 맵과 로그까지 포함한 현재 live HEAD `78f04f5ff07b03932c0e6b25dca4b8f80abeb2f5`의 push run `52044689699`는 queued다. 두 run의 SHA별 결과를 구분해 확인한다.
- 다음: (1) 현재 HEAD CI 완료 및 실패 원인 확인, (2) 세 검사별 신규 테스트 통과 확인, (3) NBTI 균형·혼합 축과 ADHD/사이코패시 영역별 조합의 문장 자연스러움 검토, (4) 일반/전문 중복·추가 정보 가치 및 그래프/본문 일치 확인, (5) ACTIVE 21개 최종 품질 판정표에 완료/미해당/차단을 반영한다.
- 미검증: 실제 기기 화면·모바일 가독성, 기존 저장 기록의 그래프 표시, 앱 배포 후 회원 세션. APK 패키징은 수행하지 않았다.


### 14-31. 2026-12-27 OneStage 3개 신규 분석 구조 — 컴파일 오류 수정 및 최신 검증

- 코드·시각화·테스트 변경은 14-30에 기록한 상태에서 이어졌다. 최신 코드 수정 SHA `b2da35c4b93a7f8185a74202178f14820e772791`.
- 첫 통합 CI `52044799551` / job `160921736398`은 Kotlin 컴파일 실패. 로그에서 OneStageAssessment.kt의 문자열 템플릿 변수 10개가 한글 조사와 붙어 미정의 식별자로 해석된 사실을 확인했다. `$name조사`를 `${name}조사` 형태로 고쳤다.
- 공통 가중 평균 테스트의 fixture도 실제 사이코패시 영역명 대신 중립 Metric A–D를 사용하도록 변경했다. 서로 다른 구성개념을 합산하는 사례처럼 보이지 않도록 하는 테스트 의미 정합화이며 계산 검증은 유지했다.
- 최신 소스·테스트·로그 포함 HEAD `35e9069c6364735fce796f7c50fc32871cef7e21`의 push run `52045019878`은 마지막 확인 시 compile/unit-test 단계 in_progress. 아직 성공/실패를 확정하지 않는다.
- 기존 분포 테스트에는 동일 평균이지만 영역 내 분포 폭이 다른 Psychopathy 사례를 비교하는 `psychopathyDistributionDistinguishesWideAndModerateSpreadAtTheSameMean`이 이미 존재한다. 새로 추가한 NBTI·ADHD·Psychopathy 합성 구조 테스트는 실제 질문은행 전체를 사용한다.
- 다음 행동: run `52045019878` 완료 및 상세 로그 확인 → 실패 시 원인별 수정 → 성공 시 현재 상태/재개 문서의 CI SHA 갱신 → ACTIVE 21개 전체 일반·전문 품질과 그래프 본문 일치 검토를 계속한다.
- 실기기 UI, 앱 배포 후 회원 세션, APK 패키징은 수행하지 않았다.


### 14-32. 2026-12-27 리포트 첫 화면 시그니처 아트워크 카드 1차 재설계

- 사용자 요청: 첫 화면 배경을 핵심으로 삼아 사람들이 저장·공유하고 싶을 만큼 리포트 디자인을 즉시 아름답게 바꾼다.
- 적용 페이지: ACTIVE 21개 검사 결과(114–116, 118–135) 및 내 리포트(11)의 일반·전문 상세. 두 결과 화면과 보관함 상세가 공유하는 `NeonReportOverview`를 수정했으므로 공통 적용된다.
- 변경: `NeonAssessmentDesign.kt`의 기존 단순 제목+소형 심벌 패널을 시그니처 히어로 카드로 교체했다. 검사별 21종 벡터 아트를 큰 배경으로 배치하고 네이비 딥 그라데이션, 블루·바이올렛·검사별 강조색 글로우, 유기적 궤적, 미세 입자, 그라데이션 테두리를 결합했다. 제목/리포트 유형/완료 링/응답 수를 한 카드 안에서 계층화했다.
- 보존: 기존 art 매핑, 응답 완료율·응답 수의 의미, 샘플 표시, 점수·진단 비해석 안내, 리포트 서술과 전문 접근 정책은 변경하지 않았다. 벡터 아트는 시각적 시그니처이며 개인 점수나 위험도를 나타내지 않는다.
- 검증 근거: 기존 `NeonSignatureArtworkTest.allTwentyOneAssessmentMastersAreOriginalMultiPassAndValid`가 21개 고유 경로 및 문법을 검증한다. 이 레이아웃 변경의 CI는 새 커밋 SHA에 대해 확인 전이다.
- 최신 소스 변경: `21a5e4d6e8219cb3981d406e59a4af169f27195f`; 레이아웃 간격 보정 커밋은 WORK_LOG 최신 항목 참조. 모듈 맵 `docs/APP_PAGE_MODULE_MAP.md`에 공통 페이지 연결을 추가했다.
- 다음: 새 HEAD CI 확인 및 Kotlin 컴파일/단위 테스트 실패 시 원인 수정. 이후 실제 Android 화면에서 카드 비율·글자 겹침·대형 글꼴·스크롤·캡처 공유 구도를 확인하고, 본문/영역 카드의 시각적 위계 개선을 이어간다.
- 미검증: APK 패키징, 실제 기기 렌더링/스크린샷, 회원 계정으로 일반·전문 리포트 실사용 검증은 수행하지 않았다.


### 14-33. 2026-12-27 시그니처 히어로 카드 반응형 보완 및 CI 실행

- 최신 레이아웃 소스 SHA: `1d4532b2bf541d41e37c53f37ac66bbaeb31a6d6`.
- 시스템 글꼴 배율이 커질수록 카드 높이를 늘리고 내부 Column을 전체 높이에 맞춰 응답 링을 하단에 배치하도록 보완했다. 무한 높이 스크롤 환경에서 가중 Spacer가 0으로 측정될 가능성을 피하기 위해 카드 전체 높이는 글꼴 배율 기반으로 고정 산정한다.
- 최신 push CI: run `52047580614` (#3390), workflow `Theme 2 validation`, 현재 `in_progress`. validate job `160930757900`에서 checkout 진행 상태를 확인했다. 성공으로 간주하지 않는다.
- 다음: run #3390의 Kotlin compile 및 `:app:testDebugUnitTest` 결과 확인. 실패 시 원인별 수정. 성공 후 실제 Android 화면 렌더링·큰 글꼴·스크롤·공유 캡처 검증은 별도 수행.
- APK 패키징 및 실기기 검증은 수행하지 않았다.


### 14-34. 2026-12-27 개인 측정 패턴 기반 시그니처 배경 연결

- 시그니처 배경은 이제 검사별 고정 벡터 작품만 표시하지 않는다. `assessmentReportSignatureSeed`가 검사 route, 응답 수, 각 영역의 점수화 응답 수, 영역 신호 및 공통 측정 라벨로 안정적인 시드를 생성한다.
- `NeonReportOverview`의 Canvas가 시드에 따라 곡선 궤적의 굴곡·위치와 미세 입자 배치를 변형한다. 검사별 기존 21종 벡터 실루엣은 유지한다.
- 신규 결과 화면과 보관함 상세 모두 같은 기록에서 같은 시드를 사용한다. record ID/생성 시각은 제외한다.
- Draft 18개, OneStage 3개 및 보관함 상세 호출에 연결했다. 점수·유형·응답 저장·광고 접근 정책은 변경하지 않았다.
- 회귀 테스트: `NeonAssessmentDesignTest.reportSignatureSeedIsStableForSamePatternAndChangesWithMeasuredValues`.
- 최신 코드/테스트 SHA: `64d3cce76872339fb8be70628d1d3df24244514e`. CI #3406 / `52047887065`는 마지막 확인 시 in_progress.
- 미검증: CI 최종 성공, 실제 기기 렌더링, 공유 캡처 UI, APK 패키징.


#### 14-34 SHA 기록 보완
- WORK_LOG의 상태 문서 갱신 항목에서 base HEAD를 표시하는 문자열이 잘못 남았다. 실제 기준 HEAD는 `54c5de1351bfece7eda107badcfeb0f154554319`, 상태 문서 결과 커밋은 `4448424a5fe91be200bae701cc920317368cc250`이다. 최신 live HEAD는 이후 append-only 로그/재개 포인터 커밋까지 포함한 `7712d159a8a1cdb51d84d1fa5935e3e1c2ef9ba5`이다.


### 14-35. 2026-12-27 개인별 시그니처 배경 컴파일 오류 보정

- 개인별 측정 시드 연결을 포함한 최초 CI #3406 / `52047887065`는 Kotlin 컴파일에서 `NeonAssessmentDesign.kt:472`의 `CircleShape` unresolved reference 1건으로 실패했다. 디자인 구현의 원형 강조 점에 필요한 Compose import가 누락된 단순 컴파일 오류다.
- `NeonAssessmentDesign.kt`에 `androidx.compose.foundation.shape.CircleShape` import를 추가했다. 수정 SHA `131cbdc05708e67234c7360ebe8a0e151cb4d2fd`.
- 수정 HEAD CI #3417 / `52048107181` 및 로그 포함 최신 HEAD CI #3418 / `52048120226`은 queued 상태로 확인했다. 성공 여부는 미확정이다.
- 다음: #3417/#3418 완료 후 compile/test 결과 확인. 실패 시 로그의 실제 원인만 수정하고 회귀 테스트를 약화하지 않는다.
- APK 빌드·실기기 UI·공유 캡처 검증은 수행하지 않았다.


### 14-36. 2026-12-27 시그니처 히어로 후속 — 측정 카드·서술 카드 시각 계층 강화

- 시작 기준 live HEAD: `3c852e576ad21dcf56ff0af98dd6d079d92eccd5`. 해당 SHA의 push CI #3424 / `52048220029`는 completed/success.
- 사용자 요청의 핵심: 배경 패턴뿐 아니라 리포트 카드 전체가 저장·공유하고 싶을 만큼 풍부해야 한다. 히어로 배경만으로 끝내지 않고 본문 측정 카드와 서술 카드까지 공통 시각 체계를 확장한다.

#### 구현 반영
1. `NeonReportVisuals.kt` — `NeonReportMetricTile` 추가.
   - 딥 네이비 다층 배경, 검사별 강조색 그라데이션 외곽, 번호 메달, 핵심 수치 강조, 기존 측정값을 반영한 벡터 진행 바로 개별 영역 카드를 구성했다.
   - OneStage의 독립 영역, Draft 전문 지표, 일반 리포트 영역별 신호, 레이더 아래 근거 목록에 적용했다.
   - 점수·척도·응답 수·측정 의미·그룹 구분은 변경하지 않았고, 서로 다른 구성개념의 합산은 하지 않았다.
   - 소스 커밋: `27864b2d23014b225c8149920d4fe8d7438184ba`; CI #3425 / `52048596692`.
2. `AssessmentArchive.kt` — `NeonReportNarrativeCard` 추가.
   - 기존 일반·전문 본문 문단과 순서를 유지하면서 문단마다 독립 카드로 분리했다. 검사별 강조색 그라데이션 테두리, 딥 네이비 레이어, 문단 인덱스, 제목·본문 타이포그래피 계층과 간격을 적용했다.
   - 문장 생성, 일반/전문 차별화, 근거, 안전 안내 내용은 변경하지 않았다.
   - 소스 커밋: `0d1cb0798573ec837d528b6097bf2b9bfd028dbb`; CI #3427 / `52048704853`.
3. `docs/APP_PAGE_MODULE_MAP.md` — 히어로·측정 카드·서술 카드의 실제 페이지/모듈 연결, 데이터 비해석 경계, 미검증 항목을 추가했다. 문서 커밋: `b85476291655878e455b075fd97eec958af6cd66`.

#### 최신 검증 및 다음 행동
- 측정 카드 CI #3425 / `52048596692`: 마지막 확인 시 in_progress.
- 서술 카드 CI #3427 / `52048704853`: 마지막 확인 시 in_progress.
- 모듈 맵·WORK_LOG 포함 최신 live HEAD CI #3428 / `52048741786`: 마지막 확인 시 in_progress.
- 기존 히어로 컴파일 보정 SHA #3417 / `52048107181` 및 #3418 / `52048120226`은 모두 completed/success. 기준 SHA는 각각 `131cbdc05708e67234c7360ebe8a0e151cb4d2fd`, `4af647872726b9ba07fd4faac9cf4a8b1de426f5`.
- 다음: (1) #3425/#3427/#3428의 최종 결과 및 Kotlin compile/test 로그 확인, (2) 실패 시 실제 원인만 최소 수정, (3) 리포트 섹션/본문/측정 카드의 시각적 위계·중복·본문 그래프 연결을 계속 검토, (4) 21개 검사 전체 품질 판정표를 완료/미해당/차단으로 채운다.
- 미검증: APK 패키징, 실제 Android 기기 렌더링, 글꼴 확대, 긴 본문 스크롤, 공유 캡처 구도, 실사용자 결과 데이터 검증. CI 성공만으로 UI 검증을 완료로 간주하지 않는다.
- 우선순위 유지: ACTIVE 21개 일반·전문 리포트 전수 완결 전까지 비리포트 공통 기반·인증/프로필/푸시/삭제·페이지 통합 감사는 보류한다.


### 14-37. 2026-12-27 검사 영역 근거 카드까지 시그니처 디자인 확장 및 CI 결과

- 14-36의 측정 카드 소스 SHA `27864b2d23014b225c8149920d4fe8d7438184ba`에 대한 #3425 / `52048596692`: completed/success. Kotlin compile 및 `:app:testDebugUnitTest` 단계 통과.
- 14-36의 본문 문단 카드 소스 SHA `0d1cb0798573ec837d528b6097bf2b9bfd028dbb`에 대한 #3427 / `52048704853`: completed/success. Kotlin compile 및 unit test 단계 통과.
- 모듈 맵·상태·로그 포함 SHA `dcb3d46d627ea02f6bc904d00a40a91e38cc1e6a`의 #3428 / `52048741786`: completed/success.
- 추가 구현: `AssessmentArchive.kt`의 `NeonReportSectionFrame`을 추가해 검사별 영역 응답 근거 카드에 다층 네이비 배경, 강조색 그라데이션 외곽, 번호 메달, 상단 장식선을 적용했다. 기존 응답 수·점수·척도·일반/전문 근거 문구는 유지했다.
- 근거 카드 소스 SHA: `a324e5c72725465e8e245c3f07aeb6b7c43ca53a`; CI #3435 / `52048941349`는 마지막 확인 시 in_progress.
- `docs/APP_PAGE_MODULE_MAP.md`에 `NeonReportSectionFrame` 연결을 추가했다. 문서 커밋 `a7cfb8bf08f5491c9b16b054b52fc035231f81c4`.
- 다음: #3435 완료·로그 확인 → 실패 시 원인별 수정 → 최신 HEAD CI 확인 → 리포트 카드 전체의 간격·가독성·본문과 그래프 관계를 점검한다. 이후 21개 ACTIVE 검사 전체 일반·전문 리포트 완료/미해당/차단 매트릭스를 채운다.
- 미검증: APK 패키징, 실제 Android 기기 렌더링, 글꼴 확대, 긴 본문 스크롤, 공유 캡처 구도, 실사용자 결과 데이터 검증.
- ACTIVE 21개 리포트 전수 완결 전 비리포트 공통 기반·인증/프로필/푸시/삭제·페이지 통합 감사는 계속 보류한다.


### 14-38. 2026-12-27 근거 카드 소스 및 최신 HEAD CI 재개 포인터

- 최신 영역 근거 카드 소스 SHA: `a324e5c72725465e8e245c3f07aeb6b7c43ca53a`; run #3435 / `52048941349`는 마지막 확인 시 in_progress이며 Kotlin compile/unit test 단계 실행 중이다.
- 문서·로그 포함 현재 live `theme2-current` HEAD: `f39052125d366d98bc511e2b304c4335ea6e2c2a`; push CI #3442 / `52049086614`도 마지막 확인 시 in_progress다.
- #3425 (측정 카드), #3427 (본문 서술 카드), #3428 (해당 시점의 문서 포함 HEAD)는 completed/success로 확인했다.
- 다음: #3435와 #3442가 완료될 때까지 결과를 확인하고, 실패 시 job log의 실제 컴파일/테스트 원인만 최소 수정한다. 성공하면 디자인 변경 묶음의 코드 검증을 닫고 ACTIVE 21개 일반·전문 리포트 품질 판정 매트릭스의 미완료 route를 계속한다.
- APK 패키징·실기기 UI 렌더링은 수행하지 않았다. 21개 리포트 전수 완결 전 비리포트 안정성 감사는 보류한다.


### 14-39. 2026-12-27 검사 영역 근거 카드 CI 통과 및 최신 HEAD 재확인

- `NeonReportSectionFrame` 구현 SHA `a324e5c72725465e8e245c3f07aeb6b7c43ca53a`의 run #3435 / `52048941349`: completed/success. validate job의 Kotlin compile 및 `:app:testDebugUnitTest` 단계가 모두 성공했다.
- 이전 결과도 유지: 측정 카드 #3425 / `52048596692`, 서술 문단 카드 #3427 / `52048704853`, 당시 문서 포함 HEAD #3428 / `52048741786` 모두 completed/success.
- #3442 / `52049086614`는 HEAD `f39052125d366d98bc511e2b304c4335ea6e2c2a` 기준으로 마지막 확인 시 in_progress.
- 현재 live HEAD는 재개 문서/로그까지 포함한 `e2b0e4c6d50d9d7bdd3d08514ea8634ff8e9fb00`; 해당 SHA의 push CI #3446 / `52049265807`는 queued 상태로 확인했다.
- 다음: #3442 및 #3446 완료 결과 확인. 성공하면 카드 디자인 변경 코드 검증을 닫고 ACTIVE 21개 일반·전문 리포트 전수 품질 판정표의 미완료 항목으로 복귀한다. 실패하면 실제 job log 원인에 한해 수정한다.
- 미검증: APK 패키징·실제 Android 기기 렌더링·큰 글꼴·긴 본문 스크롤·공유 캡처 UI·실사용자 결과 검증.
- 리포트 전수 완결 전 비리포트 공통 기반·인증/프로필/푸시/삭제·페이지 통합 감사는 보류한다.


### 14-40. 2026-12-27 카드 디자인 CI 최종 확인 및 재개 포인터 정리

- 영역별 근거 카드 소스 SHA `a324e5c72725465e8e245c3f07aeb6b7c43ca53a`의 #3435 / `52048941349`: completed/success. Kotlin compile 및 `:app:testDebugUnitTest` 모두 성공.
- 이전 HEAD SHA `f39052125d366d98bc511e2b304c4335ea6e2c2a`의 #3442 / `52049086614`: completed/success.
- 직전 확인 live HEAD `ff06a42cdd06a50975b7846d8f6e7fa6e7efea25`의 #3450 / `52049370003`: 마지막 확인 시 in_progress. #3446–#3449도 각 문서/로그 포함 고정 SHA로 실행 중이므로 서로의 결과를 섞지 않는다.
- 현재 카드 디자인 구현 범위: 히어로 개인별 벡터 배경, 영역별 측정 카드 `NeonReportMetricTile`, 본문 문단 카드 `NeonReportNarrativeCard`, 영역 근거 카드 `NeonReportSectionFrame`. 측정값·척도·응답 수·문장 데이터·일반/전문 구분·안전 안내는 보존했다.
- 다음: 최신 live HEAD와 해당 SHA의 CI 완료 결과 확인 → 디자인 코드 검증 종료 → ACTIVE 21개 일반·전문 리포트 전수 품질 판정 매트릭스의 미완료 항목을 계속한다.
- 미검증: APK 패키징, 실제 Android 기기 렌더링, 대형 글꼴·긴 본문 스크롤·공유 캡처 UI, 실사용자 결과 검증.
- 리포트 전수 완결 전 비리포트 안정성·인증/프로필/푸시/삭제·페이지 통합 감사는 계속 보류한다.


### 14-41. 2026-12-27 ACTIVE 21개 리포트 제목·서술 연결 감사 및 공감 영역 수정

- 사용자 요청: 새로 바뀐 서술형 제목에 실제 본문이 맞게 연결되는지 일반·전문 리포트 전체를 확인한다.
- 기준: ACTIVE 21개 검사(OneStage 3개 + Draft 18개), 일반·전문 42개 생성 경로. 제목이 가리키는 측정 주제와 첫 장면·핵심 해석이 일치하는지, 전문·일반 양쪽에 같은 연결이 적용되는지 확인한다.
- 정적 대조: Draft 18개 질문은행에서 75개 고유 영역 제목을 추출했다. 점수화 영역은 storyScene의 구체 장면 분기와 연결되며, 안전 확인과 외상 경험 맥락은 각각 별도 안전/맥락 경로를 사용하는 예외다. OneStage 3개 검사는 NBTI 4축, ADHD 6영역, 사이코패시 4영역의 전용 장면 문구를 대조했다.
- 발견: 공감 능력 검사의 새 영역명 '공감 상황의 감정 구분·대처 자원'은 EMP-17/18에서 감정 경계 구분과 도움 범위 판단을 측정하지만, 본문 장면이 이전의 일반 대처 자원 문구('잠깐 멈추고 도움이나 회복 방법을 찾을 수 있을 때는')에 연결되어 제목의 핵심을 충분히 반영하지 못했다.
- 수정: DraftAssessmentScoring.kt의 해당 영역 전용 장면을 '상대의 감정과 내 감정을 구분하고, 필요한 도움의 범위를 판단해야 할 때는'으로 분기했다. 일반·전문 서술의 점수·응답·척도·측정 의미는 변경하지 않았다.
- 회귀 테스트: AssessmentNarrativeStoryIntegrationTest에서 공감 영역의 새 제목과 새 장면이 일반·전문 양쪽에 연결되고 이전 장면은 나오지 않는지 확인. DraftAssessmentBankTest의 기존 장면 기대값을 새 제목에 맞게 갱신. AssessmentEvidenceTagsTest에 Draft 18개 전 검사의 점수화 영역 제목 존재 및 일반/전문 구체 장면 fallback 부재 검사를 추가. OneStageNarrativeContextTest에 NBTI·ADHD·사이코패시 14개 영역 제목-장면 일치 검사를 추가.
- 기준 HEAD SHA: 6e5aaadd0a71fddf2d42d52705c475d6484dc310.
- 코드 수정 커밋: dff1a7c54c56b188c7563f4002f71e8a10942a86. 후속 회귀 테스트·기대값 수정 포함 현재 소스 HEAD: 6e5aaadd0a71fddf2d42d52705c475d6484dc310.
- CI: 수정 초기에 기존 기대값이 새 장면을 여전히 요구해 #3452 / 52050568334 및 이전 테스트 기준 #3454 / 52050692705가 2개 테스트 실패했다. 이후 테스트 기대값과 문자열 개행 검증을 바로잡았다. 현재 HEAD의 #3456 / 52050835087은 마지막 확인 시 Kotlin 컴파일·단위 테스트 실행 중이며 최종 결과 미확정이다. 성공으로 간주하지 않는다.
- 남은 검증: 최신 HEAD CI 완료 및 실패 로그 확인. CI 통과 후 42개 일반·전문 생성 결과의 제목-본문 정합성을 추가 검토하고, 실제 Android 화면·큰 글꼴·공유 캡처는 별도 실기기 검증 대상으로 유지한다.


### 14-42. 2026-12-27 제목-장면 회귀 테스트 컴파일 보정

- #3456 / 52050835087에서 앱 소스 Kotlin 컴파일은 통과했으나 테스트 컴파일이 실패했다. 로그는 OneStageNarrativeContextTest.kt의 문자열 보간에서 `$heading에서는`이 변수명으로 해석되는 `Unresolved reference 'heading에서는'` 오류를 지목했다.
- 테스트 문자열을 `${heading}에서는` 형태로 수정했다. 제품 서술 로직 변경은 없으며, 공감 영역 장면 수정 및 21개 검사 제목-장면 회귀 검사는 그대로 유지한다.
- 수정 커밋: 94bae664280046f9245f2fc1ad57cc9f1b96de80. 현재 HEAD: 94bae664280046f9245f2fc1ad57cc9f1b96de80. 최신 소스 HEAD CI #3458 / 52051160118은 마지막 확인 시 in_progress 또는 대기 상태이며 최종 결과 미확정.


### 14-43. 2026-12-27 특별한 발견을 위한 태그·질문 보완 원칙 추가

- 사용자 확정 원칙: 리포트는 점수 요약이 아니라 독자가 자신도 몰랐던 의미 있는 특성을 발견하게 해야 한다. 기존 질문·응답으로 주제에 맞는 세부 태그를 충분히 도출할 수 없다면 질문을 새로 설계하거나 보완할 수 있다.
- AI_WORK_RULES.md에 발견 후보 정의 → 기존 근거/태그 분해능 조사 → 부족한 정보 구분 → 필요 시 새 질문 설계 → 질문/선택지 태그 명시 → 점수와 보고서 전용 태그 분리 → 충분한 반복 근거에서만 발견 노출 → 일반/전문 차별화 → 전 경로 회귀 검증 절차를 추가했다.
- 질문 추가는 허용되지만 자동으로 문항을 늘리지 않는다. 기존 문항으로 구분이 가능하면 재사용하고, 새 문항은 기존 문항의 반복이 아닌 새 해석 차이를 측정해야 한다. 점수 체계 편입은 별도 타당성 검토 전 보류한다.
- 현재 소스 감사 관찰: 공감 능력 검사에는 관점 수용, 정서적 공감, 공감 상황 불편감, 공감 행동·경계에 관한 20개 문항이 이미 존재한다. 다만 공통 질문 태그 생성기는 현재 프롬프트 키워드 기반의 넓은 맥락 태그(interpersonal, daily_function, body_or_sensory, situational_context 등)를 만들며, 세부 공감 행동·감정 경계·도움 유형 태그를 직접 구분하지 않는다. 따라서 문항 수를 즉시 늘리기보다 먼저 기존 20개 문항의 선택지별 의미·태그 연결과 일반/전문 출력이 실제로 특별한 발견을 만드는지 검증한다.
- 기준 HEAD: caf2c6158c2489f196f9711c759c5f4c24935971. 규칙/현재 상태 반영 커밋은 다음 로그/재개 문서 커밋에서 기록한다.
- 다음: 최신 HEAD CI 성공 여부를 확인한 후, 공감 검사 20개 문항을 태그 단위로 감사하고, 현재 문항으로 구분 가능한 발견과 추가 질문이 필요한 빈 영역을 나눈다. 이후 나머지 ACTIVE 20개 검사에도 같은 발견-근거-태그-질문 필요성 판정을 확장한다.


### 14-44. 2026-12-27 공감 검사 특별한 발견을 위한 태그·근거 공백 1차 감사

- 대상: 공감 능력 검사 EMP-01~EMP-20, 공통 태거 `AssessmentEvidenceTagger`, 발견 선별 `AssessmentNarrativePlanner`, 이야기 매칭 `AssessmentNarrativeStoryMatcher`, 본문 생성 `AssessmentNarrativeStoryComposer`.
- 현재 질문 구조: 관점 수용 6개(EMP-01~04, 13~14), 정서적 공감 4개(EMP-05~08, 이 중 EMP-08은 패턴 신호), 공감 상황 불편감 2개(EMP-09~10), 공감 행동·경계 4개(EMP-11~12, 19~20), 감정 구분·대처 자원 2개(EMP-17~18).
- 태그 공백: 공통 태거는 프롬프트 키워드로 interpersonal/daily_function/body_or_sensory/situational_context 등 넓은 맥락 태그를 만들고 facetId는 domain 제목에서 생성한다. 선택지 태그는 점수 방향·척도 위치·일반 해석만 보존하며 공감 특유의 행동·정서·경계 세부 태그를 직접 구분하지 않는다.
- 발견 로직 공백: 반복 근거 기반 핵심 패턴/자원 발견은 동일 facet에서 최소 3개 점수화 근거를 요구한다. 따라서 EMP-17/18의 2문항 영역은 현재 구조에서 반복 근거 기반 특별 발견으로 선별될 수 없다.
- 서사 매칭 공백: 공감 검사 전용 검토 매핑은 현재 관점 수용(perspective-taking)과 정서적 공감(attuned-support) 2개다. 공감 행동·경계 및 감정 구분·대처 자원은 전용 이야기 매핑이 없다.
- 현재 결론: 기존 20문항은 기본 구성개념의 점수화에는 활용되지만, 행동 유형·도움 방식·감정 경계·공감 후 회복을 세분화하는 태그가 부족하다. 특히 2문항 영역은 특별한 발견의 반복 근거 기준에 미달한다. 단순 문장 생성으로 이 공백을 메우면 근거 없는 개인화가 되므로 질문/태그 보완 후보로 분류한다.
- 질문 보완 후보(아직 문항 추가·점수 변경하지 않음): 공감 상황 이후 자신의 정서적 균형을 회복하는 방식 또는 상대의 감정을 자기 책임으로 떠안지 않는 경계 행동을 기존 EMP-17/18과 중복되지 않게 분리 측정하는 문항. 최종 문항은 문항 수 증가에 따른 평균/척도 변화, 구버전 저장 답안 20개와 신규 21개 문항 호환, 진행률/복원, 태그/리포트 재생성 경로를 확인한 후 설계한다.
- 기준 HEAD: bf5bd842b1b2c0edd4144e72d02fe533b45ec937. 원칙 반영 커밋: d8b3ffcf89bad6ec4f73cde60d6167797caaa54d. 최신 문서/로그 반영 커밋은 이 항목의 후속 커밋이다.
- CI: 규칙 커밋 #3460 / 52051934762 및 재개/로그 커밋 #3461 / 52051974276은 마지막 확인 시 in_progress. 이전 HEAD #3459 / 52051278497 completed/success.
- 다음: (1) #3460/#3461 CI 결과 확인, (2) EMP 저장/복원·과거 답안 호환 경로 조사, (3) 질문/선택지별 세부 태그 설계, (4) 질문 추가 없이 기존 문항을 재태깅하는 방식과 신규 문항 방식의 정보 가치 비교, (5) 공감 검사 일반·전문 출력에 실제 발견이 생기는지 테스트한다.


### 14-45. 2026-12-27 공감 검사 의미 태그 및 행동·경계 발견 구현

- 기준 소스 HEAD: `ad88c7f9059036e9f3a0f4f0e14637a3eddf9521`; 이 SHA의 push CI #3463 / `52053205619`: completed/success. Kotlin compile 및 `:app:testDebugUnitTest` 통과. APK 패키징은 실행하지 않았다.
- 사용자 확인: 공개 출시 전이며 과거 검사 데이터는 사용자 본인만 보유한다. 공개 회원의 구버전 호환성을 절대 제약으로 삼지 않고 구조 개편을 허용하되, 현재 보유 기록·보관함 스냅샷은 백업/마이그레이션/롤백과 회귀 테스트로 보호한다. 이 원칙을 AI_WORK_RULES.md에 추가했다.
- 소스 변경: EMP-01~20에 검사 주제별 semantic tag를 연결하고, 선택지 태그에는 역채점을 반영한 낮음/중간/높음 응답 방향을 추가했다. AssessmentEvidenceProfileBuilder까지 질문·선택지 의미 태그를 전달한다.
- 새 발견 매핑: EMP-11/12/19/20의 공감 행동·경계 영역은 4개 항목 각각이 점수화된 높은 자원 신호이고, 지원 선호 확인·자기 경계 태그가 모두 존재할 때만 `empathy-boundary` 서사를 노출한다. 일반은 상대가 원하는 도움과 자신이 지속할 수 있는 시간·에너지 범위를 함께 다루는 적용 장면을 제공하고, 전문은 4개 근거와 자기보고 측정의 한계를 설명한다.
- 회귀 테스트: EMP-01~20 질문별 의미 태그 및 선택지 응답 방향, EMP-04 역채점, 네 경계 문항 모두 높은 응답일 때만 서사 노출, 한 문항의 낮은 응답 또는 미응답 시 차단을 추가했다.
- 질문 수·점수·척도·채점 방향·기존 암호화 보관함 JSON 스키마는 변경하지 않았다. EMP-17/18의 2문항 영역은 여전히 반복 근거 3개 기준을 충족하지 못하므로, 감정 구분·도움 범위·공감 후 정서 회복의 구성개념을 분리해 새 문항이 필요한지 다음으로 설계한다.
- 소스 커밋: `ad88c7f9059036e9f3a0f4f0e14637a3eddf9521`; WORK_LOG append 커밋: `b4be627850d1e2e53756d1a8839085514eaf4398`.
- 문서 갱신 전 마지막 확인 HEAD: `b4be627850d1e2e53756d1a8839085514eaf4398`; 이 SHA의 push CI #3464 / `52053343687`는 마지막 확인 시 in_progress다.
- 다음: #3464 최종 결과 확인 → 공감 후 정서 회복의 독립 구성개념과 문항 후보 설계 → DraftAssessmentScreen의 저장된 답변 길이 정규화 및 진행 상태 복원 경로 확인 → 기존 보관함 스냅샷을 보존하는 버전 전환/마이그레이션 테스트 → 공감 검사 일반·전문 출력과 전체 21개 리포트 감사 확장.
- 미검증: 실기기 UI, 기존 사용자 암호화 보관함의 실제 기기 데이터 마이그레이션, APK 패키징.


### 14-46. 2026-12-27 공감 후 정서 회복 문항·특별 발견·저장 세션 전환 완료

- 사용자 조건: 공개 출시 전이며 과거 검사 데이터는 사용자 본인만 보유한다. 공개 회원 다중 버전 호환성은 절대 제약으로 삼지 않지만, 현재 개인 기록과 암호화 보관함 스냅샷은 보호한다. 해당 원칙은 AI_WORK_RULES.md에 반영했다.
- 질문 구조 변경: 공감 능력 검사에 EMP-21~23 세 문항을 추가해 20→23문항으로 확장했다. 새 영역은 '공감 후 정서 회복'이며 감정 알아차림(EMP-21), 마음 가라앉히기(EMP-22), 회복 시간 확보(EMP-23)를 각각 측정한다. 기존 점수 의미·척도·채점 방향은 그대로 PERSONAL_RESOURCE / AGREEMENT / FORWARD를 사용한다.
- 세부 태그: EMP-01~23 질문별 의미 태그와 선택지별 응답 방향(역채점 포함)을 연결했다. 새 세 문항은 각각 post-empathy emotion awareness, emotion regulation, recovery-time protection으로 구분한다.
- 특별 발견: EMP-21/22/23 세 문항이 모두 점수화되고 높은 자원 신호일 때만 'empathy-recovery' 서사를 생성한다. 별도 '공감 상황의 불편감'(EMP-09/10) 두 항목도 각각 높은 신호일 때에만 부담과 회복 자원의 공존을 일반·전문 리포트에 표시한다. 한 문항만 높아 평균이 높아지는 경우는 차단한다. 일반은 공감 후 자기 상태 확인·회복 방법·일상 복귀를 전달하고, 전문은 자원 근거 3개와 부담 근거 2개를 분리해 인과관계나 객관적 회복 속도를 단정하지 않는다.
- 기존 행동·경계 발견 유지: EMP-11/12/19/20 네 문항 모두 높은 자원 신호이고 지원 선호 확인·자기 경계 태그가 모두 확인될 때만 'empathy-boundary' 서사를 표시한다. 두 공감 서사는 서로 다른 근거 집합을 사용한다.
- 저장 답변 전환: DraftAssessmentScreen의 `normalizeDraftAnswerList`가 기존 rememberSaveable 답변을 보존하고 새 문항 수만큼 미응답(-1)을 추가한다. 진행 중 세션은 기존 답변을 유지한 채 이어간다. 완료된 세션에 이미 보관된 리포트 스냅샷이 있으면 그 스냅샷은 건드리지 않고 새 reportId로 새 검사 시도를 시작한다. 기존 스냅샷이 없으면 기존 답변을 유지한다. 보관함 JSON 스키마와 기존 ArchivedAssessmentReport는 변경하지 않았다.
- 전수 기대값: Draft 18개 질문 총수 381→384, ACTIVE 21개 전체 526→529, 공감 검사 23문항. route 123 자기평가 검사는 기존 20문항을 유지한다.
- 회귀 테스트: 공감 질문별 의미 태그·응답 방향, EMP-04 역채점, 새 영역의 점수 의미, 행동·경계 및 회복 서사의 반복 근거 조건, 부담 두 항목 각각의 높은 신호 요구, 부분·낮은 응답 시 교차 발견 차단, 저장 답변 목록 확장 시 기존 값 보존을 추가했다.
- 소스/테스트 묶음 최종 코드 커밋: `ba07039e8c2e822e5bf5074c47de6ff9796f2ea0`; 이 SHA의 #3475 / `52055092098`: completed/success. Kotlin compile 및 `:app:testDebugUnitTest` 통과.
- WORK_LOG 반영 및 현재 문서화 HEAD: `e3a275b84380553f037df8104fcc4b9137794b3d`; 이 SHA의 #3476 / `52055134304`: completed/success. #3475/#3476 외의 중간 SHA에서 발생한 질문 수 기대값 및 다중 서사 테스트 가정 실패는 최종 HEAD 전에 모두 수정하고 재검증했다.
- 미검증: APK 패키징, 실제 Android 기기에서 질문 수 증가·복원·완료 상태 전환, 기존 사용자 기기 보관함의 실제 스냅샷 재현. CI 성공을 실기기 검증 완료로 간주하지 않는다.
- 남은 영역: EMP-17/18 '감정 구분·대처 자원'은 여전히 2문항이므로 반복 근거 3개 기반 전용 발견은 아직 생성하지 않는다. 새 회복 영역과 혼합하지 않고 별도 구성개념으로 유지한다.
- 다음: (1) 최신 HEAD/CI 및 문서 포인터 확인, (2) 공감 23문항 일반·전문 실제 생성 결과의 제목·장면·근거·두 서사 순서 검토, (3) ACTIVE 21개 전체에서 특별 발견 후보·근거 수·태그·질문 보완 필요성 매트릭스 확장, (4) 미완료 검사부터 일반/전문 리포트 전수 품질 검증. APK/실기기 작업은 별도 요청 전 수행하지 않는다.


### 14-47. 2026-12-27 공감 회복 안내 정합성 및 애착 2축 발견 후속 검증

- 재개 시점 실제 live HEAD: a4e2ea48f760b7c396a8272c5dfdd3b59e8933df. 이후 본 절에서 기록하는 후속 변경이 추가되었다.
- 앞선 최신 구현 확인: 공감 EMP-21~23의 회복 문항·태그·일반/전문 특별 발견 및 기존 답변 세션 확장은 ba07039e8c2e822e5bf5074c47de6ff9796f2ea0에서 구현되었고 CI #3475 success, 문서 HEAD e3a275b84380553f037df8104fcc4b9137794b3d의 #3476 success로 검증되었다. 애착 검사 route 122의 관계 불안·친밀감 회피 두 축 분리 해석은 5880397c2ed9e693e473141839074830a7aa1348에서 구현되었고 #3479 success. 후속 문구 보정 a3c31db5ba2f363c87f4ace1b74f2edb14550a39의 #3480도 completed/success.
- 애착 2축 해석 검토: ATT-A01~12와 ATT-V01~12가 별도 semantic tag로 연결된다. 각 축에서 최소 6개 응답, 평균 3.00 이상/1.50 이하만 high/low로 해석하고 중간 구간은 조합 서사를 만들지 않는다. 네 가지 high/low 조합을 일반·전문 서술로 구분하며, 진단·고정 애착 유형·관계 결과 예측을 금지한다. 실제 DraftAssessmentEngine.analyze 경로에서 AssessmentNarrativeInsightComposer.compose가 일반·전문 본문 생성에 통합되는 것을 소스로 확인했다. Planner 테스트는 네 조합, 중간값, 5개 응답 미달 차단을 검증한다.
- 추가 결함 발견: EMP-21~23 회복 영역이 추가된 뒤에도 공감 검사 첫 읽기 프레임은 기존 5개 영역만 설명하고 회복을 언급하지 않았다.
- 수정: DraftAssessmentScoring.kt의 EMPATHY_TEST 일반 프레임에 감정 구분·도움 범위 판단 및 공감 후 회복 시간 확보를 추가하고, 전문 프레임에 공감 후 정서 회복을 별도 영역으로 명시했다. 점수·질문·척도는 변경하지 않았다. 소스 커밋 2f5fb117897c5caf63735ec833e397d1830c8ab5 (#3482 / 52056671708, 마지막 확인 in_progress).
- 회귀 가드: AssessmentEvidenceTagsTest.allDraftReportsSynthesizeResponsesWithoutQuestionOrChoiceExamples에 공감 일반/전문 생성 결과의 회복 안내 포함 검증을 추가했다. 테스트 커밋 ea585a71bc1353d2c835f0cb9fe0f5e7e8a2f752 (#3484 / 52056702182, 마지막 확인 in_progress).
- WORK_LOG 포함 최신 HEAD: 256d9d4ea4e2bd4435ecc5c59c8ab969503513df; #3485 / 52056721216 queued. 대기·실행 중 상태를 성공으로 간주하지 않는다.
- 미검증: 신규 읽기 프레임의 CI/테스트 결과, 실기기에서 23문항 진행·복원·완료 전환, 일반/전문 카드 UI와 공유 캡처. APK 패키징은 수행하지 않았다.
- 다음: (1) #3482/#3484/#3485 및 최신 HEAD CI 결과·로그 확인, 실패 시 실제 원인 수정, (2) 공감 23문항 전체 생성 결과에서 새 읽기 프레임·영역별 본문·경계/회복 서사의 중복과 순서를 확인, (3) ACTIVE 21개 특별 발견 후보·근거 수·semantic tag·추가 질문 필요성 매트릭스를 계속 확장, (4) 42개 일반/전문 생성 경로의 미완료 항목을 전수 검증한다. 출시 전 보유 데이터는 사용자 본인 기록/암호화 보관함 스냅샷을 백업·마이그레이션·롤백·회귀 테스트로 보호한다.


### 14-48. 2026-12-27 특별 발견 커버리지 및 공감 세부 구성 감사

- 조사 기준: 최신 source tree에서 AssessmentNarrativeStoryCatalog.kt, AssessmentNarrativeStoryMatcher.kt, AssessmentEvidenceTags.kt, AssessmentEvidenceProfile.kt, DraftAssessmentBank.kt, DraftAssessmentScoring.kt 및 관련 테스트를 확인했다.
- 스토리 카탈로그는 28개 고유 storyId를 보유한다. 현재 Draft matcher의 명시적 Rule은 11개뿐이다. 카탈로그의 나머지 17개(careful-review, slow-start, deep-focus, sensitive-attunement, quiet-listener, boundary-care, adaptable-planner, impulse-pause, change-sensitivity, self-criticism, high-standards, social-energy, sensory-environment, emotion-expression, conflict-avoidance, routine-support, uncertainty-tolerance)는 현재 matcher Rule에 직접 연결되어 있지 않다. 다만 이 17개가 기존 OneStage 세 검사에 속하는 후보인지, 폐기된/미사용 스토리인지, 실제 앱의 다른 호출 경로가 있는지는 추가 사용처 검색과 OneStage report pipeline 확인 전에는 단정하지 않는다.
- 공감 검사 구조 감사: EMP-17(자기-타인 감정 구분)과 EMP-18(도움 범위 판단)은 서로 다른 semantic tag를 가지지만 같은 facet/domain인 '공감 상황의 감정 구분·대처 자원'에 묶여 있다. 현재 각 세부 구성개념은 한 문항씩이므로, 공통 평균을 개별 능력의 안정된 지표처럼 제시하거나 반복근거 기반 특별 발견을 만들기 어렵다. 무조건 문항을 추가하지 않고 구성개념을 분리한 뒤, 각 개념을 실제로 구분하는 비중복 문항을 설계하고 3개 이상 독립 근거를 확보할 수 있는지 타당성 검토가 필요하다.
- 공감 회복(EMP-21~23)은 세 개의 서로 다른 회복 행동 태그를 가지며, 세 항목 모두 높은 자원 신호·완료 응답일 때만 empathy-recovery 스토리를 선별한다. 부담과 회복은 별도 구성개념으로 두고 인과관계를 주장하지 않는다.
- 일반/전문 리포트 생성 경로 확인: DraftAssessmentScoring에서 EvidenceProfileBuilder → StoryMatcher/Composer 및 InsightComposer가 일반·전문 본문 생성에 실제 연결된다. 공감 읽기 프레임 누락 수정은 #3482 success, 회귀 테스트 #3484 success로 확인했다. #3488 최신 문서 HEAD CI는 마지막 확인 시 in_progress이며 아직 최종 성공 확인 전이다.
- 다음 작업: (1) 카탈로그 17개 미연결 storyId의 실제 사용처·OneStage 연결 가능성 감사, (2) 21개 검사에서 검사별 특별 발견을 제공하는지 42개 일반/전문 출력 기준으로 표 작성, (3) 공감 EMP-17/18 구성개념 분리 및 신규 문항 초안은 기존 EMP-11/12/18/19/20/21~23과 중복 검토 후 구현, (4) CI #3488 완료 확인. 문항 추가 시 23→신규 개수로 진행 저장 답변 정규화, 완료/보관 리포트 스냅샷 분리, 질문 수 기대값·태그·일반/전문 서술·스토리 매처·테스트를 모두 함께 갱신한다.
- 미수행: 신규 문항 추가, 점수 체계 변경, 스토리 17개 연결, APK/실기기 검증.


### 14-49. 2026-12-27 CI 완료 상태 재확인

- CI #3488 / 52056811092 (HEAD 7ed824c05beb28e5f37fe1d62daf028c9bfe7826) completed/success 확인. 공감 읽기 프레임 보정 및 그 시점까지의 문서 상태를 포함한 검증이 통과했다.
- 최신 문서 커밋 이후 #3490 / 52057021674 (HEAD 4613132144bf8f4e65847ec78b9281d72958b709), #3491 / 52057047622 (HEAD 02dc698dd9fd0d96cb469b1408919545eea36224)는 마지막 확인 시 in_progress, 최신 HEAD cf02a04cffb30694c02dd319fb88801f155dce2c의 #3492 / 52057066659는 queued였다. 진행 중/대기 상태는 성공으로 간주하지 않는다.
- CI 성공은 해당 커밋의 자동화 검증 결과이며, 실기기 검사 흐름·리포트 카드 렌더링·공유 이미지 품질을 검증한 것은 아니다.


### 14-50. 2026-12-27 감정 이해-표현 간격 테스트 실패 원인과 보정 확인

- CI #3489 / 52056935303 (source 5ad3b393...) 및 #3490 / 52057021674 (source 4613132144...)에서 490개 중 1개 실패: AssessmentNarrativePlannerTest.emotionUnderstandingAndInterpersonalExpressionGapIsGroundedAndThresholded, line 30.
- 실패 지점은 내면 이해의 전문 근거 다음에 대인 전달 영역 4/4 근거가 표시되는지 확인하는 assertion이다. 이전 테스트 헬퍼는 문항 ID 끝의 숫자를 각 facet의 순번으로 사용했으나 EMO-13~20은 두 번째 묶음의 문항 ID이므로 6/4개 영역 순번과 일치하지 않았다. 그 결과 외부 표현 facet 답변이 모두 미응답 처리되어 테스트 입력이 잘못 구성됐다.
- 현재 브랜치의 AssessmentNarrativePlannerTest.kt를 재확인했으며, 질문 ID 숫자 대신 domain별 ordinal map으로 답변 개수를 계산하는 보정이 이미 반영되어 있다. 추가로 검증 대상은 InsightComposer 직접 호출에서 실제 DraftAssessmentEngine.analyze의 generalText/professionalText로 변경되어 실제 보고서 통합 경로를 확인한다. 최신 소스 커밋 5831eddcaa958b5e7f73ff5a0b2bd675f02fd2df 메시지: "Exercise emotion gap through complete report generation".
- 이 보정은 테스트 데이터 생성 오류를 바로잡는 것이며 제품의 감정 측정/점수/해석 코드는 변경하지 않는다.
- 최신 HEAD 5831eddcaa958b5e7f73ff5a0b2bd675f02fd2df의 CI #3498 / 52057233229는 마지막 확인 시 in_progress. 통과 전까지 실패 해결 완료로 단정하지 않는다.
- 다음: #3498 및 최신 후속 CI 결과/로그 확인. 실패가 지속되면 실패 assertion과 생성된 실제 보고서 텍스트를 대조해 최소 수정한다.


### 14-51. 2026-12-27 스토리 카탈로그 소비 경로와 CI 재확인

- CI 재확인: 테스트 보정 소스 #3498 / 52057233229 completed/success. #3499 / 52057282679 completed/success, #3501 / 52057328239 completed/success. #3500 / 52057302887 및 최신 HEAD #3502 / 52057348305는 마지막 확인 시 in_progress.
- 카탈로그 정확 재계산: `AssessmentNarrativeStoryCatalog.kt`의 `story(...)` 정의 28개. `AssessmentNarrativeStoryMatcher.kt`의 명시적 Rule 11개이며 전부 카탈로그 ID와 일치한다. 따라서 17개는 미연결이며 dangling/missing reference는 0개.
- 호출 경로 확인: `OneStageAssessment.kt`에는 `AssessmentNarrativeStoryCatalog`, `AssessmentNarrativeStoryMatcher`, `storyId`, `findByTags` 사용이 없다. 현재 확인된 실제 consumer는 Draft 검사 `AssessmentNarrativeStoryMatcher`이며, 이 matcher는 11개 Rule만 선택적으로 적용한다. 카탈로그 자체는 `all()`, 정확 태그 `findByTags()`, `findById()` 조회 기능을 제공하지만 앱 본문에서 일반 탐색 호출은 확인되지 않았다.
- 17개 미연결 스토리는 모두 상황·행동·자원에 대한 안전 주의문을 가진 reference story 자료다. 이들은 matcher에 연결되지 않았으므로 현재 자동 리포트에서 독자에게 제공되는 발견으로 취급하지 않는다. 질문 ID/facet/근거 요구사항을 검토하지 않고 임의로 연결하면, 예를 들어 말수 적음을 경청으로, 변화 민감성을 준비 능력으로, 갈등 회피를 배려로 오해하는 등 카탈로그 자체가 경고하는 과잉 해석이 발생할 수 있다.
- 판단: 17개를 제거하거나 11개 Rule을 늘리지 않는다. 각 미연결 story는 해당 ACTIVE 검사에서 독립된 반복 근거·반대 신호·상황 맥락이 확인될 때만 연결 후보가 된다. 실제 소비 경로가 없는 카탈로그 탐색 기능이 향후 필요한지도 별도 제품 설계 대상으로 남긴다.
- 감정 검사 테스트 보정은 domain별 ordinal 계산과 실제 DraftAssessmentEngine.analyze 일반/전문 본문 경로를 검증하도록 변경됐고 #3498 success로 통과했다. 이는 테스트 입력 구성 오류를 수정한 것으로 제품 채점 로직 변경은 아니다.
- 미완료: #3500 / 52057302887, #3502 / 52057348305 CI 진행 중. ACTIVE 21개 전체 42개 리포트의 특별 발견 품질 판정, OneStage 3개 검사 별도 경로의 전체 본문 감사, 17개 스토리별 유효한 근거 매핑, 실기기/공유 캡처 검증은 미완료.
- 다음: #3500/#3502 완료 결과 확인 → 21개 검사별 특별 발견/문항/태그/근거/반대 신호/일반·전문 출력 매트릭스 작성 → 공감 EMP-17/18 분리 측정안의 독립 문항·응답부담·비중복성 설계 → 충분한 근거가 없는 발견만 새 문항을 추가한다.


### 14-52. 2026-12-27 ACTIVE 검사 수량 재대조 — 인벤토리 차이 발견

- `DraftAssessmentBank.kt`를 괄호 균형 기준으로 실제 파싱해 top-level `DraftTest` 14개를 확인했다. route 118~131이며 각 질문 수는 19, 19, 20, 20, 24, 20, 20, 20, 20, 20, 20, 24, 24, 24개다.
- 별도 OneStageAssessment.kt에는 NBTI·ADHD·사이코패시 3개 단일검사 흐름이 존재한다. 따라서 이 두 소스만 기준으로 한 직접 확인 수량은 17개이며, 이전 작업 노트의 “Draft 18 + OneStage 3 = ACTIVE 21개”와 일치하지 않는다.
- 현재로서는 나머지 4개가 다른 question bank/assessment path에서 제공되는지, ACTIVE 노트의 수량이 구버전인지 확정하지 않는다. Theme2Routes enum은 상위 탭만 정의하며 검사 세부 route catalog가 아니므로 수량 근거로 쓰지 않았다.
- 질문 수 감사에서 route 131은 24문항·4개 영역이며, 이전 regex 기반 탐색에서 114문항으로 잘못 집계했던 것은 다음 DraftTest 경계를 고려하지 않은 파싱 오류였다. 이번 집계는 DraftTest 괄호를 균형 파싱해 중첩 DraftQuestion을 정확히 분리했다.
- 조치: 추가 검사은행·활성 메뉴 노출 목록·보관함 지원 route를 확인해 4개 차이를 해소하기 전까지 21개/42개 전수 범위 완료를 주장하지 않는다. 14개 Draft + 3개 OneStage의 확인된 범위와 나머지 4개 미확인 범위를 분리한다.


### 14-53. 2026-12-27 후속 CI 완료 재확인

- #3500 / 52057302887 (HEAD dd51a77e27784d9e807fd66fd71e40d44c3f892b) completed/success 확인.
- #3502 / 52057348305 (HEAD 1677040679a4a467c827e1e91c764aacef8c4572) completed/success 확인.
- 최신 문서 갱신 CI #3503 / 52057541305, #3504 / 52057560665, #3505 / 52057582354, #3506 / 52057675993, #3507 / 52057688212는 마지막 확인 시 in_progress. 이 중 #3503/#3504/#3505/#3506/#3507은 문서 커밋 이후 순차 실행된 상태이므로 최신 HEAD 검증 완료를 뜻하지 않는다.
- 최신 확인 HEAD: 9e59dbffad398051c0189db473e38b35f8426b16. 자동화 검증은 #3507 완료 후 결과를 다시 확인한다.


### 14-54. 2026-12-27 ACTIVE 검사 인벤토리 차이 해소 — 21개 전체 경로 확인

- 앞선 14-52의 Draft 14개 집계는 DraftAssessmentBank.kt의 route 118–131까지만 파싱한 불완전 집계였다. 동일 파일 후반부에 route 132–135의 BPD·감정·공감·자폐 DraftTest 4개가 더 존재한다.
- 공식 라우트 정의 Theme2Design.kt: OneStage route 114–116(NBTI, ADHD, 사이코패시) 3개 + draftRoutes = 118..135 18개 = assessmentRoutes 21개.
- DraftAssessmentBank.tests.size == 18, publicRoutes.size == 18은 DraftAssessmentBankTest에서 명시 검증된다. isPubliclyAvailable(route)는 publicRoutes membership이며 공개 18개를 모두 허용한다.
- AssessmentVisibility.defaults는 assessmentRoutes 전체를 visible로 초기화하고 대표 4개를 설정한다. AssessmentVisibilityTest.defaultCatalogMatchesAll21Routes는 visible 21개와 카탈로그 21개를 검증한다. testCategoryRoutes는 5개 범주에 21개를 나누어 배치한다.
- AssessmentMenuCatalog.entry(route)는 NBTI·ADHD·사이코패시 3개 OneStage를 분기하고, 나머지 18개는 DraftAssessmentBank.byRoute(route)를 사용한다. 관리자 노출 설정도 동일 카테고리 목록을 순회한다.
- MainActivity는 route 114–116을 OneStage로, draftRoutes를 DraftAssessmentScreen으로 라우팅한다. 검사 허브는 visibility와 isPubliclyAvailable을 함께 확인한다. 보관함은 assessmentArchiveCanPersist에서 assessmentRoutes에 속한 실제 기록만 저장 대상으로 허용한다.
- 따라서 4개 누락이나 다른 별도 검사은행은 없다. 14-52의 오류는 파일 끝부분의 132–135 네 DraftTest를 누락한 조사 범위 오류다. ACTIVE 범위는 정확히 21개 = 3 OneStage + 18 Draft이며, 일반/전문 42개 출력 감사 대상도 유지된다.
- 근거 파일: Theme2Design.kt, DraftAssessmentBank.kt, AssessmentVisibility.kt, MainActivity.kt, AssessmentJourney.kt, AssessmentArchive.kt, MENU_USAGE_STATUS.md, AssessmentVisibilityTest.kt, DraftAssessmentBankTest.kt.
- 최신 브랜치 HEAD 확인: 829b07f38382ec5ef158e1c404b60fad0b04f0fd; 해당 SHA push CI #3512 / 52057777080 completed/success.
- 검증은 GitHub 공식 소스·테스트 assertion 정적 대조와 CI 결과 확인이다. 이번 조사에서 앱 UI·APK·실기기 실행은 수행하지 않았다.
- 다음: 잘못된 14-52 결론을 정정한 뒤 21개 검사별 특별 발견 매트릭스(질문/태그/반복 근거/반대 신호/임계값/일반·전문 경로/그래프 의미)를 작성하고, 공감 EMP-17·18의 구성개념 분리 필요성을 포함해 근거 부족 지점만 추가 설계한다.


### 14-55. 2026-12-27 ACTIVE 21개 질문은행 구조 및 특별 발견 생성 경로 1차 매핑

#### 질문은행·측정 영역 인벤토리

| Route | 검사 | 문항 | 측정 영역(영역별 문항 수) |
|---:|---|---:|---|
| 114 | NBTI | 80 | EI 20, SN 20, TF 20, JP 20 |
| 115 | ADHD | 30 | 주의 유지 5, 정리·작업기억 5, 시작·마무리 5, 활동 조절 5, 즉각 반응·충동 조절 5, 기다림·전환 5 |
| 116 | 사이코패시 관련 성향 | 35 | 자기중심성 9, 물질·보상 지향 9, 냉담성 9, 충동성 8 |
| 118 | 우울감·기분 변화 | 19 | 기분과 흥미 5, 몸과 생활 리듬 5, 생각과 자기평가 4, 관계와 일상 기능 4, 안전 확인 1(점수 제외) |
| 119 | 불안·걱정 반응 | 19 | 걱정의 확장과 지속 5, 긴장과 경계 5, 초조와 감정 반응 5, 회피와 일상 영향 4 |
| 120 | 강박적 사고·행동 | 20 | 오염·청결 5, 책임감·확인 5, 원치 않는 생각의 침투 4, 대칭·정돈 6 |
| 121 | 사회적 상황 긴장·회피 | 20 | 부정적 평가·시선 걱정 5, 대화·관계 긴장 5, 발표·주목 부담 5, 회피·신체 반응 5 |
| 122 | 애착 패턴 | 24 | 관계 불안 12, 친밀감 회피 12 |
| 123 | 자존감·자기존중감 | 20 | 자기 수용·기본 가치감 5, 자기 신뢰·유능감 5, 실수 후 자기 대우 5, 비교·외부 평가 영향 5 |
| 124 | 스트레스·부담감 | 20 | 요구·부담 누적 5, 통제감·예측 가능성 5, 대처 자원·회복 여지 5, 일상 기능·긴장 영향 5 |
| 125 | 번아웃·소진 | 20 | 에너지 고갈·회복 지연 5, 심리적 거리·참여 저하 5, 집중·사고 조절 5, 정서 조절 5 |
| 126 | 수면 패턴·질 | 20 | 잠들기·수면 유지 5, 수면 리듬·환경 5, 주관적 수면 질·회복감 5, 낮 시간 기능·졸림 5 |
| 127 | 음주 습관·생활 영향 | 20 | 음주 빈도·양상 5, 동기·상황 5, 조절·반복 5, 다음 날 영향·생활 결과 5 |
| 128 | 식습관·섭식 패턴 | 20 | 식사 리듬·몸 신호 5, 감정과 식사 5, 외부·사회 단서 5, 제한·조절·생활 영향 5 |
| 129 | 공황 반응 | 24 | 갑작스러운 신체·감정 반응 7, 신체감각 해석·재발 걱정 6, 회피·안전 행동 6, 회복·일상 영향 5 |
| 130 | 외상 후 스트레스 반응 | 24 | 외상 경험 맥락 1(점수 제외), 원치 않는 기억·재경험 6, 회피·거리두기 6, 감정·생각·관계 변화 6, 경계·각성·일상 영향 5 |
| 131 | 양극성 기분 변화 | 24 | 기분·에너지·수면 욕구 6, 생각·말·활동 속도 6, 자신감·충동적 선택·결과 6, 변화 시기 지속·반복·기능 영향 6 |
| 132 | 경계선 성격 특성 | 24 | 감정 강도·회복 7, 관계 안정감·거리 7, 자기 이미지·정체감 5, 충동·행동 조절 5 |
| 133 | 감정 표현 | 20 | 감정 알아차림 6, 감정 명명 6, 타인에게 표현 4, 표현 조절 4 |
| 134 | 공감 능력 | 23 | 관점 수용 6, 정서적 공감 6, 공감 상황 불편감 2, 공감 행동·경계 4, 감정 구분·대처 자원 2, 공감 후 정서 회복 3 |
| 135 | 자폐 스펙트럼 특성 | 23 | 사회적 의사소통 5, 변화·예측 가능성 5, 관심 집중·반복 4, 감각 경험·환경 4, 발달 시기·생활 영향 2, 생활 기능 영향 3 |

- 합계: OneStage 145 + Draft 384 = 529문항. Draft route별 문항 수는 source의 DraftTest 괄호 경계와 DraftAssessmentBankTest의 전체 18개 assertion을 대조했다.

#### 실제 특별 발견 생성기 연결 상태

- Draft `analyze()`는 점수화 근거에서 EvidenceProfile을 만들고, 검사별 검토 Rule 11개를 가진 StoryMatcher/Composer와 공통 InsightComposer를 모두 호출해 일반·전문 본문에 결합한다.
- 공통 InsightPlanner는 동일 facet·meaning·metric에서 최소 3개의 독립 점수화 근거를 요구한다. 안전·맥락 전용과 개인 자원은 core-pattern 후보에서 제외한다. 일반은 반복 응답의 일관성이 높은 패턴을 숨기고, 전문은 분포·범위·평균·응답 상태를 더해 설명한다.
- OneStage도 EvidenceProfile과 공통 InsightComposer를 호출한다. 다만 OneStageAssessment에서 StoryCatalog/StoryMatcher를 직접 호출하는 경로는 없다. OneStage는 별도 영역 서술, 검사별 종합, 영역 간 대비 및 응답 분포 서사를 추가한다.
- 별도 검사 전용 복합 해석 중 코드에서 확인된 것은 route 122의 관계 불안×친밀감 회피 2축(각 12문항 중 6개 이상, 평균 3.00 이상/1.50 이하만 조합 해석)과 route 133의 내면 감정 이해×대인 표현 2단계 간격(4개 하위 영역 각각 최소 3개 근거, 높은/낮은 임계값 조합만 해석)이다.
- StoryMatcher의 명시 Rule은 11개이며 자존감(123), 스트레스 회복(124), 감정 알아차림/명명(133), 공감(134)의 특정 자원 발견에 집중한다. 나머지 검사는 일반 InsightComposer의 facet별 반복 패턴·맥락 그룹 대비·분포 해석이 중심이다. 이는 해당 검사에 전용 교차 발견이 없다는 뜻은 아니므로, 다음 단계에서 route별 실제 생성 결과를 추가 대조한다.

#### 공감 검사 EMP-17/18 구성개념 측정 공백

- EMP-17(자기 감정과 상대 감정 구분)과 EMP-18(도움 범위 판단)은 같은 facet에 1문항씩 들어가지만 서로 다른 semantic tag를 가진다. 현재 각각 독립된 반복 근거가 없으므로 두 구성개념을 각각 안정적인 특별 발견으로 설명할 수 없다.
- EMP-11/19는 상대가 원하는 지원 방식 확인, EMP-12/20은 자신의 경계, EMP-21~23은 공감 후 회복을 이미 다룬다. 신규 문항은 이들과 중복되면 안 된다.
- 설계 방향: EMP-17은 감정 전염·대화 후 잔여 감정의 소유 구분 등 자기-타인 정서 경계의 서로 다른 장면을, EMP-18은 지원 필요 수준·자신의 역량 범위·다른 지원 자원으로 연결할 시점 판단 등 도움 범위 판단의 서로 다른 장면을 분리한다. 각 구성개념에서 독립 점수화 근거 3개 이상이 가능한지 먼저 문항-의미-채점-역문항-태그 매핑을 설계한다. 지금 단계에서는 문항 수만 늘리지 않는다.

- 미완료: 21개 검사별 일반·전문 실제 출력 42개 전수 품질 판정, route별 특별 발견 후보의 데이터 근거·반대 신호·임계값 검토, 그래프와 발견 문장의 일치, EMP-17/18 추가 문항 설계·회귀 검증.


### 14-56. 2026-12-27 검사별 종합 서사·읽기 프레임의 실제 연결 추가 확인

- OneStage 3개 모두 `oneStageSpecializedSynthesis()`를 통해 검사 전용 종합을 생성한다. NBTI는 네 축을 두 개의 조합(생각 발전, 판단·실행)으로 연결하고 각 축의 근거가 최소 3개일 때만 표시한다. 네 축 비교는 모두 유효할 때만 수행하며 선호 방향의 절댓값 차이 0.5 이상에서만 선명도 차이를 설명한다. 축을 합산하거나 우열로 해석하지 않는다.
- ADHD는 여섯 실행 영역(주의 유지, 정리·작업기억, 시작·마무리, 활동 조절, 즉각 반응·충동 조절, 기다림·전환)이 모두 최소 3개 근거를 가질 때 집중·정리, 시작·마무리, 속도·전환의 단계 연결을 만든다. 각 단계의 1.6/2.4 밴드를 사용하되 여섯 영역을 하나의 총점이나 순위로 합산하지 않는다.
- 사이코패스 관련 성향은 네 영역(자기중심성, 물질·보상 지향, 냉담성, 충동성)이 모두 최소 3개 근거를 가질 때 관계·보상·정서·충동의 독립 구조를 종합한다. 각 영역은 1.6/2.4 밴드로 분리하고 진단·범죄성·위험도 예측을 금지한다.
- OneStage의 각 영역별 분포 서사는 최소 3개 근거와 신호 범위 2.0 이상에서만 생성한다. ADHD·사이코패스 영역은 서로 다른 구성개념이므로 NBTI 외 영역 간 순위 비교를 하지 않는다.
- Draft 18개 전부 `assessmentSpecificReadingFrame()`에 route별 일반/전문 읽기 프레임이 존재한다. 프레임은 검사별 측정 차원, 점수/맥락/안전의 경계, 비진단 해석을 소개한다. 공감 route 134는 관점 수용·정서 공감·불편감·행동/경계·감정 구분/도움 범위·공감 후 회복을 각각 구별한다.
- 따라서 현재는 전용 서사가 전혀 없는 구조가 아니다. 다만 읽기 프레임의 존재는 개인별 특별 발견의 충분성을 증명하지 않는다. 각 검사별 실제 결과 생성 fixture를 달리해 개인화 문장과 발견이 바뀌는지, 일반/전문이 반복을 넘어 정보 깊이를 확장하는지 검증해야 한다.
- Draft의 검사별 읽기 프레임, OneStage의 세 검사별 종합, 공통 분포/맥락 대비 및 StoryMatcher를 구분해 감사 매트릭스에 반영한다. 현재 확인된 검사 전용 복합 발견: route 114–116(각 전용 synthesis), route 122(애착 2축), route 133(감정 이해-표현 간격). 다른 Draft 검사도 일반 InsightComposer의 3개 이상 반복 근거 및 contextContrast(맥락 그룹당 최소 3개, 그룹 평균 차이 1.0 이상; 방향 선호는 0.75 이상)를 통해 개인별 차이를 설명할 수 있으나, 이를 검사 고유의 새로운 발견으로 자동 인정하지 않는다.
- 미완료: 각 검사에서 복수의 상이한 응답 패턴을 생성해 일반/전문 출력 비교, 개인별 발견의 실제 차별성 확인, 그래프·본문 동일 근거 검증, EMP-17/18 문항 설계.


### 14-57. 2026-12-27 개인별 영역 간 특별 발견의 구조적 공백 확인

- `DraftAssessmentScoring.analyzeCrossDomain()`은 현재 항상 빈 목록을 반환한다. 코드 주석은 DraftDomainResult에 검토된 comparisonGroup metadata가 없고, meaning/metric이 같다는 이유만으로 서로 다른 facet의 구성개념이 비교 가능하다고 추정하지 않도록 명시한다.
- Draft의 `narrativeEvidence()`도 모든 항목에 comparisonGroup=null, comparisonValue=null을 지정한다. 따라서 Draft의 일반 cross-domain comparison은 실제로 소비되지 않는다.
- 공통 `AssessmentNarrativeInsightComposer.contextContrast()`는 서로 다른 facet을 비교하는 기능이 아니다. 하나의 facet 안에서 대인관계/일상 기능/몸·감각/발달 이력/상황 맥락 태그로 나눈 그룹을 비교하며, 각 그룹 3개 이상·두 그룹 평균 차이 1.0 이상(방향 선호 0.75 이상)을 요구한다.
- 예외적인 복합 연결은 별도 승인된 route-specific path로 존재한다: NBTI 4축·ADHD 6단계·사이코패스 4영역 종합, route 122 애착 불안×회피, route 133 감정 이해×표현, StoryMatcher의 route 124 부담×회복 자원 및 route 134 공감 부담×회복 자원. 이들은 별도의 구성개념·근거·임계값으로 제한된다.
- 품질 기회: 동일한 meaning·metric·척도를 쓰는 서로 다른 facet 사이에서, 실제 측정상 비교가 타당한 검사만 골라 상대적 강약/균형/간격을 보여주는 개인별 프로필 대비를 설계할 수 있다. 예비 후보는 route 118·119·120·121·123·125·126·129·130·132·133이며, route 122는 이미 별도 2축 해석이 있다. 후보 확정 전 모든 문항의 customRule/domainSpecificRule, 점수 방향, 맥락·안전 제외, 질문 수와 측정 의미를 다시 확인해야 한다. route 124·127·128·131·134는 의미/metric이 혼합되므로 단순 비교 후보에서 제외한다. route 135는 문항별 규칙 검토 전 보류한다.
- 설계 원칙: 비교 그룹을 검사별로 명시하고 동일 meaning·metric일 때만 비교한다. 각 facet 최소 3개 독립 점수화 근거, 점수 차이 임계값(기본 후보 1.0; 방향 선호는 별도 기준), 점수 분포의 겹침/분산, context-only·safety 제외, 부분 응답과 반대 신호를 검토한다. 일반은 의미 있는 상대적 대비를 한두 문장으로 전달하고, 전문은 각 facet의 근거 수·평균·분포·차이와 해석 경계를 제공한다. 유효한 대비가 없으면 순위나 억지 발견을 만들지 않는다.
- 이 비교 설계는 아직 코드에 구현되지 않았다. 질문·점수·리포트 본문을 변경하지 않았으며, 다음 단계는 후보 route별 측정 비교 가능성 표를 확정하고 1개 검사에서 fixture 테스트로 검증한 뒤 확장 여부를 판단하는 것이다.


### 14-58. 2026-12-27T14:07:37.870+09:00 route 118·119의 검사 내 상대 빈도 프로필 발견 구현

- route 118 우울감·기분 변화와 route 119 불안·걱정 반응은 모두 최근 2주, 동일한 5단계 빈도 범주, SYMPTOM_EXPERIENCE/FREQUENCY를 사용한다. 네 영역은 각각 5·5·4·4문항이며 route 118의 MOOD-13 안전 확인은 별도 meaning으로 점수·비교에서 제외된다.
- 공통 Draft cross-domain analyzer를 켜지 않고 `AssessmentNarrativeInsightComposer.reviewedSymptomFrequencyFacetContrast`에 두 route만 명시한 별도 비교 경로를 추가했다. 정확한 facet ID·문항 수·meaning·metric·timeframe을 확인하고 네 영역 각각 점수화 응답 3개 이상, 0~4 유효 범위, 반대 양끝 응답 부재, 최고·최저 평균의 유일성, 차이 1.0단계 이상을 모두 만족할 때만 생성한다. 동률·부분 응답·양끝 집중·차이 미달은 생성하지 않는다.
- 일반은 최고·최저 영역의 상대적 응답 단계 차이를 직접 설명한다. 전문은 최고·최저 차이와 해당 두 영역의 근거 수를 추가하며, 1.0단계는 내부 보고 기준이지 임상적 절단점이 아니고 표준화 하위척도·심각도·진단·원인·인과를 뜻하지 않는다고 명시한다. 영역별 평균·분포는 기존 전문 영역 내 분포 섹션에 맡겨 중복 수치 나열을 피한다.
- 동일 작업 묶음에서 route118/119 빈도 분포의 '시간에 따른 변화' 오해 문장을 '세부 주제별 빈도 차이'로 수정하고 회귀 테스트를 추가했다. 레거시 `AssessmentNarrativeEngine.domainStory()`는 활성 Draft 리포트 경로에서 호출되지 않으므로 별도 보존했다.
- 변경 소스: `AssessmentNarrativePlanner.kt` (2132fa2a, 9d509572, e731d287); 테스트: `AssessmentNarrativeStoryIntegrationTest.kt` (e5185c7d, 5b247f82, 422da122); 작업 로그에 각 변경을 기록했다.
- 검증: 기존 프로필 기능 HEAD 0a7db2fa의 #3534 / 52060223554 completed/success. 이후 동률 억제·전문 문장 축약을 포함한 최종 코드/테스트 CI #3537 / 52060549774, #3538 / 52060625137, #3539 / 52060633955는 마지막 확인 시 in_progress. 최신 live HEAD와 CI를 다시 확인해야 한다. APK·실기기 UI 검증 미수행.
- 다음: 최신 HEAD CI 성공 확인 → route 121/123/125/126/129/130/132의 비교 가능성·개별 발견 매핑을 검사별로 검증하되, 척도·구성개념이 충분히 타당한 경우에만 별도 경로로 승인 → 42개 일반·전문 리포트 fixture 품질 감사와 그래프-본문 정합성 검증.


### 14-59. 2026-12-27 — route 121 사회적 상황 긴장·회피 검사 비교 가능성 감사

- 기준 HEAD: `74b7b55da3cc341dc637c4ae7b47184fdcfb140d`; 공식 브랜치 `theme2-current`.
- CI: Theme 2 validation #3543 / run `52060779784` completed/success. 최종 코드·테스트 및 문서 포함 HEAD에서 컴파일·단위 테스트 단계 성공을 확인했다.
- route 121은 최근 한 달, SOC-01~20 총 20문항이며 네 영역(부정적 평가와 시선에 대한 걱정, 대화와 관계 상황의 긴장, 발표·주목 상황의 부담, 회피와 신체 반응)에 각 5문항씩 배치되어 있다. 모든 문항은 같은 5단계 0~4 점수 범위를 사용하고, 현재 도메인 규칙은 `SYMPTOM_EXPERIENCE` + `IMPACT`다.
- 비교를 제한하는 핵심: 응답 선택지는 긴장·불편감과 행동·참여에 미친 영향을 하나의 단계로 결합한다. 각 문항도 두 요소를 함께 묻는다. 따라서 영역 평균은 상황별 복합 부담을 나타낼 뿐, 긴장 강도와 행동 회피/참여 저하를 서로 분리해 측정하지 않는다.
- 일반 읽기 프레임은 평가 걱정·대화·주목·신체 반응/회피라는 상황 차이를 설명하고, 전문 읽기 프레임은 복합 IMPACT 지표 및 비진단 경계를 밝힌다. 이 범위는 현재 척도와 부합한다.
- 결정: route 121에는 현재 영역 평균의 최고·최저를 비교하는 새 cross-facet 발견을 추가하지 않는다. 같은 지표 이름·응답 범주라는 이유만으로 결합된 두 구성요소를 분리 해석하면 과잉 추론이 된다. 기존 네 영역별 상황 서술과 분포 해석만 유지한다.
- 향후 특별 발견을 강화하려면 문항을 긴장·불편감과 실제 행동/참여 영향으로 분리하거나, 별도 태그·질문으로 두 구성개념을 독립 수집해야 한다. 현재는 질문·점수·리포트 코드를 변경하지 않았다.
- 다음 감사 후보는 route 123, 125, 126, 129, 130, 132이며 각 검사는 척도·meaning·metric·역채점·맥락/안전 문항·근거 수를 별도로 확인한다. route 118/119의 승인 기준을 그대로 일반화하지 않는다.
- 실제 이용자 데이터가 아닌 코드 구조만 검토했다. 실제 리포트 행동 및 사용자 효과는 아직 검증하지 않았다. APK·실기기 UI 검증은 수행하지 않았다.


### 14-60. 2026-12-27 — route 123/125/126/129/130/132 특별 발견 후보 1차 측정 감사

- 기준 소스 HEAD: `74b7b55da3cc341dc637c4ae7b47184fdcfb140d`; #3543 / `52060779784` completed/success. route121 이후 문서 커밋은 별도이며 새 CI run은 아직 확인하지 않았다.
- route 123 자존감: 20문항, 네 영역 각 5문항, 동일 AGREEMENT/PERSONAL_RESOURCE 구조. 역채점 문항(SE-04/08/10/12/14/16)이 명시되어 있다. StoryMatcher에는 자기 수용·자기 신뢰·실수 후 자기 대우·내적 기준의 전용 규칙이 있고, 기존 통합 테스트는 자기 수용/자기 신뢰의 특별 서사와 외부 평가 영역의 공통 대비가 한 번만 출력되는지 검증한다. 결론: 기존 검사 전용 서사를 우선 사용하고 공통 cross-facet 발견을 중복 추가하지 않는다.
- route 125 번아웃: 20문항, 에너지 고갈·심리적 거리·집중/사고·정서 조절 네 영역 각 5문항. 지난 한 달, 동일 5단계 FREQUENCY/SYMPTOM_EXPERIENCE 구조다. 주된 역할이라는 선택 맥락을 벗어나지 않는 조건에서 상대 빈도 대비 후보로 남긴다. 실제 원인이나 고정된 소진 심각도로 해석하지 않는다.
- route 126 수면: 20문항, 네 영역 각 5문항, 지난 한 달의 5단계 FREQUENCY/SYMPTOM_EXPERIENCE 구조다. 다만 수면 리듬·환경 영역에는 일정·공간·시간 확보 등 외부 제약이 포함되어 다른 영역의 수면 경험과 구성 내용이 다르다. 빈도 차이를 설명하더라도 내재적 수면 문제나 원인으로 단정하지 않는 조건부 후보로 둔다.
- route 129 공황 반응: 24문항. 네 영역의 질문 수는 7/6/6/5이며, PAN-16(맥락 요인)과 PAN-17(최고조까지의 시간)은 context-only로 점수에서 제외된다. 나머지 22문항은 최근 한 달의 동일 monthlyFrequency 0~4 FREQUENCY/SYMPTOM_EXPERIENCE 규칙이다. 각 영역의 점수화 근거 수는 6/6/6/4다. context-only 항목을 제외하고 네 영역 모두 최소 3개 근거를 확보하면 상대 빈도 프로필 후보로 적합하다.
- route 130 외상 후 반응: TR-00은 외상 경험 맥락으로 비점수 처리되고, 나머지 23문항은 최근 한 달 0~4 IMPACT/SYMPTOM_EXPERIENCE 구조다. 네 반응 영역은 6/6/6/5문항이다. 영역 간 비교는 불편감과 일상 영향이 결합된 복합 응답 단계의 상대 차이로만 표현할 수 있으며, 순수 증상 강도·기능 손상 각각으로 분리하지 않는다. 조건부 후보로 둔다.
- route 132 경계선 성격 특성: 최근 3개월, 24문항, 네 영역 7/7/5/5문항이며 동일 AGREEMENT/PATTERN_ENDORSEMENT 5단계 척도다. 영역별 상대 동의 프로필은 후보가 될 수 있으나 임상적 심각도, 성격 유형 확정 또는 진단 기준 충족으로 해석하지 않는다.
- 공통 승인 조건: route별 정확한 timeframe·facet ID·문항 수·meaning·metric·응답 척도·역채점·맥락/안전 제외를 고정하고, 각 영역 3개 이상 점수화 응답, 유효 점수 범위, 반대 양끝 분포 차단, 최고·최저 동률 차단, 최소 1.0단계 차이를 확인한다. 이 조건은 route별 질문 의미 검토를 대체하지 않는다.
- 다음 구현 우선순위: route 125 또는 129 중 맥락 게이트와 facet 근거가 가장 명확한 한 검사에서 별도 승인 경로와 합성 fixture를 먼저 만든다. 이후 route126의 외부 제약 facet, route130의 복합 IMPACT, route132의 동의 프로필을 별도 판단한다. route121은 분리 측정이 되기 전까지 비교 기능을 추가하지 않는다.
- 이번 항목은 질문·점수·리포트 코드를 수정하지 않은 정적 감사다. 실제 이용자 과거 데이터는 사용하지 않았고, 합성 fixture 검증도 아직 수행하지 않았다. APK·실기기 UI 검증 미수행.


### 14-61. 2026-12-27 — route 129 공황 반응 월간 빈도 범주 특별 발견 구현

- 기준 코드·테스트 HEAD: `3d52e74b4ec909bbe64739663e91ddbe56b3d9b3`; 공식 브랜치 `theme2-current`.
- CI: Theme 2 validation #3555 / run `52062282550` completed/success. 497개 단위 테스트 통과. 컴파일·테스트 워크플로만 실행했고 APK 패키징은 수행하지 않았다.
- route 129의 24문항은 최근 한 달의 갑작스러운 불안 반응을 다룬다. PAN-16(동반 맥락)과 PAN-17(반응이 가장 강해지기까지의 시간)은 context-only로 점수화에서 제외된다. 네 점수화 facet은 갑작스러운 신체·감정 반응 6문항, 신체감각 해석과 재발 걱정 6문항, 회피와 안전 행동 6문항, 회복과 일상 영향 4문항이다. 모두 SYMPTOM_EXPERIENCE/FREQUENCY 및 동일한 0~4 월간 빈도 순서형 범주를 사용한다.
- 월간 빈도 범주의 구간 폭은 동일하지 않으므로 평균이나 평균 차이를 실제 발생 횟수 차이처럼 표현하지 않는다. 네 facet의 중앙 응답 범주를 비교하며, 짝수 개 응답은 낮은 쪽 중앙 범주를 대표값으로 선택한다.
- 활성 조건: route ID와 instructions 정확 일치, 네 facet label/점수화 질문 수/meaning/metric 일치, 각 facet에 3개 이상 유효한 0~4 점수화 응답, 반대 양끝 응답이 없는 facet, 최고·최저 중앙 범주 각각 유일, 중앙 범주 차이 1단계 이상. PAN-16/17은 별도 context-only이므로 scored facet의 totalQuestions/evidence에 들어가지 않는다.
- 일반 리포트는 같은 검사 안에서의 상대적인 월간 빈도 범주 순서 차이만 설명하며 실제 발생 횟수·원인·임상적 심각도를 단정하지 않는다. 전문 리포트는 facet별 점수화 근거 수, PAN-16/17 제외, 낮은 쪽 중앙 범주 선택 규칙, 범주 간 실제 빈도 간격이 같지 않다는 한계를 밝힌다.
- 회귀 테스트: 합성 fixture로 특별 발견 출력, 점수화 근거 부족 억제, 최고 범주 동률 억제, 반대 양끝 분포 억제를 검증했다. 월간 빈도 범주의 ordinal 처리와 context-only 항목 제외도 전문 서술에 확인한다.
- 중간 CI 실패는 두 차례 테스트 기대값 문제였다. 초기 assertion은 context-only 문항을 포함한 domain 총수(7/5)를 facet 점수화 문항 수(6/4)로 잘못 기대했고, 이후 disclaimer 문구가 출력되는지 확인하면서 assertFalse를 사용했다. 둘 다 테스트 기대값만 수정했으며, 최종 HEAD #3555는 성공했다.
- 실제 이용자 과거 데이터는 사용하지 않았고 합성 응답만 사용했다. 이는 검사 내부의 탐색적 상대 프로필이지 표준화된 하위척도·진단·임상적 중증도·인과 추론이 아니다. 질문·채점 규칙은 변경하지 않았다.
- 다음: route125 역할 맥락 게이트를 검토하고, 역할 유형에 따른 문항 해석 차이가 facet 비교를 방해하지 않는지 질문별로 확인한다. route126/130/132는 별도 측정 검토를 유지한다.


### 14-62. 2026-12-27 — route 125 번아웃 역할 맥락 게이트형 빈도 프로필 구현

- 기준 코드·테스트 HEAD: `6e223598d441bb56e4be26c3edacdbd59574a997`; 공식 브랜치 `theme2-current`.
- CI: Theme 2 validation run `52062729816` completed/success. 컴파일·단위 테스트 성공, APK 패키징 없음.
- route125는 지난 한 달 동안 선택한 주된 역할 맥락에서 에너지 고갈·회복 지연, 심리적 거리·참여 저하, 집중·사고 조절, 정서 조절을 네 영역 각 5문항으로 다룬다. 모든 점수화 문항은 동일한 5단계 빈도 응답과 FREQUENCY/SYMPTOM_EXPERIENCE를 사용한다.
- 역할 맥락은 점수화하지 않는 참고 정보다. 특별 발견은 `selectedContext`가 실제 `contextOptions` 중 하나일 때만 작동한다: 직장·일, 학업·훈련, 돌봄·가족 책임, 가사·일상 운영, 기타 지속적으로 맡고 있는 역할. 맥락이 비어 있거나 허용되지 않은 값이면 표시하지 않는다. 실제 역할 선택값을 보고서 문장에 그대로 반복하지 않는다.
- 네 영역 모두 5문항의 facet 구조와 meaning/metric을 확인하고, 각 facet에 3개 이상 유효한 정수 0~4 점수화 응답, 중복되지 않는 문항 근거, 반대 양끝 분포 없음이 필요하다. 최고·최저 중앙 범주가 각각 유일하고 최소 한 범주 차이가 있어야 표시한다.
- 응답 선택지는 순서형 빈도 범주이므로 평균값이나 동일 간격을 가정하지 않는다. 중앙 범주를 비교하고 짝수 개 응답에서는 낮은 쪽 중앙 범주를 대표값으로 사용한다.
- 일반 서술은 주된 역할 안에서 나타난 상대 빈도 범주 차이로 한정한다. 전문 서술은 근거 수, 순서형 범주, 낮은 쪽 중앙값 규칙, 역할 맥락이 점수에 합산되지 않는 점과 비진단 경계를 설명한다. 소진 심각도, 직업 적합성, 수행 능력, 원인 또는 인과를 추론하지 않는다.
- 회귀 테스트는 유효 역할에서의 출력, 역할 누락/허용되지 않은 역할 억제, 동일 프로필 억제, 근거 부족 억제, 최고 범주 동률 억제, 반대 양끝 분포 억제를 검증한다.
- 질문은행과 채점 규칙은 변경하지 않았다. 실제 이용자 과거 데이터는 사용하지 않았고 합성 fixture만 사용했다. CI run `52062729816` 성공.
- 다음: route126 수면 검사의 환경·일정 facet이 수면 경험과 같은 구성개념으로 비교될 수 있는지 감사한다. 외부 제약이 섞인 facet을 별도 처리할 수 있는지 확인한 뒤 구현 여부를 결정한다.


### 14-63. 2026-12-27 — route 126 수면 경험 순서형 빈도 프로필 구현

- 기준 코드·테스트 HEAD: `af6401b4ae4ed6220dd5db401831d7d08b0728d2`; 공식 브랜치 `theme2-current`.
- CI: Theme 2 validation run `52063129649` completed/success. 컴파일·단위 테스트 성공, APK 패키징 없음.
- route126은 지난 한 달 동안의 수면 경험 20문항을 네 영역 각 5문항으로 구성한다: 잠들기·수면 유지, 수면 리듬·환경, 주관적 수면 질·회복감, 낮 시간 기능·졸림. 모든 영역은 동일한 5단계 빈도 범주와 FREQUENCY/SYMPTOM_EXPERIENCE를 사용한다.
- 수면 리듬·환경 facet은 일정, 돌봄·업무 여건, 빛·소음·온도·공간 등 외부 조건을 포함한다. 이를 개인 내부의 수면 증상이나 수면 능력으로 환원하지 않고, 그 영역에 보고된 경험의 빈도만 다른 영역과 비교한다.
- 월간 빈도 선택지는 실제 발생 횟수 구간 폭이 같지 않으므로 평균을 사용하지 않는다. 네 facet의 순서형 중앙 응답 범주를 비교하고, 짝수 개 응답은 낮은 쪽 중앙 범주를 대표값으로 사용한다.
- 활성 조건: route ID 및 timeframe 정확 일치, 네 facet label/5문항/meaning/metric 일치, 각 facet 3개 이상 유효한 정수 0~4 점수화 응답, 중복 문항 제거, 반대 양끝 응답 없음, 고유한 최고·최저 중앙 범주, 최소 한 범주 차이. 동률·근거 부족·양극화 facet은 비교하지 않는다.
- 일반 리포트는 서로 다른 수면 경험의 상대적 보고 빈도만 설명하며 원인이나 수면장애 진단을 추론하지 않는다. 전문 리포트는 외부 여건이 포함된 facet의 구성 차이, 순서형 범주, 낮은 쪽 중앙 범주 규칙, 비표준화·비진단 한계를 밝힌다.
- 합성 fixture 회귀 테스트: 정상 대비 출력, 동일 프로필 억제, 근거 부족 억제, 최고 범주 동률 억제, 반대 양끝 분포 억제를 확인했다. 질문은행과 채점 규칙은 변경하지 않았다.
- 실제 이용자 과거 데이터는 사용하지 않았다. CI run `52063129649` 성공.
- 다음: route130 외상 후 반응은 불편감과 일상 영향이 한 응답 단계에 결합되어 있다. 외상 맥락 확인(TR-00)과 응답 척도의 해석 범위를 먼저 검토하고, 순수 증상/순수 기능 손상으로 분리하지 않는 조건에서 비교할 수 있는지 판단한다.


### 14-64. 2026-12-27 — route 130 외상 관련 복합 불편·일상 영향 프로필 구현

- 기준 코드·테스트 HEAD: `aa58ac5613ecbff18033fe6e1a3e9426b19c7b9d`; 공식 브랜치 `theme2-current`.
- CI: Theme 2 validation run `52063590168` completed/success. 컴파일·단위 테스트 성공, APK 패키징 없음.
- route130은 최근 한 달의 외상 관련 반응을 네 영역으로 구분한다. 점수화 facet은 원치 않는 기억과 재경험 6문항, 회피와 거리두기 6문항, 감정·생각과 관계의 변화 6문항, 경계·각성과 일상 영향 5문항이다. 모두 동일한 5단계 IMPACT/SYMPTOM_EXPERIENCE 응답 범주를 사용한다.
- TR-00은 외상 경험 맥락 확인으로 context-only이며 점수에 합산하지 않는다. 특별 발견은 별도 `selectedContext`가 `떠올릴 수 있는 힘들었던 경험이 있음`이고, TR-00 응답이 명시적으로 `예`일 때만 실행한다. `아니오`, `판단하기 어렵다`, 맥락 미선택이면 억제한다. 이 맥락 게이트는 진단 기준 판정이 아니다.
- 각 문항 응답 범주는 불편감과 일상 영향이 하나로 결합된 복합 IMPACT 단계다. 따라서 이 비교는 두 구성요소 중 하나를 분리하거나 순수 증상 강도·기능 손상으로 해석하지 않는다.
- 네 facet의 label/점수화 질문 수/meaning/metric을 정확히 확인하고, 각 facet 3개 이상 유효한 정수 0~4 응답, 중복 문항 제거, 반대 양끝 응답 없음, 고유한 최고·최저 중앙 범주, 최소 한 범주 차이를 요구한다. 응답 범주는 순서형이므로 평균 대신 중앙 범주를 비교하고, 짝수 응답은 낮은 쪽 중앙 범주를 사용한다.
- 일반·전문 리포트는 불편감과 일상 영향의 결합 범주라는 점, 맥락 게이트, 비표준화·비진단 경계를 설명한다. 외상 사건 기준 충족, PTSD 진단, 임상적 심각도, 원인·인과를 추론하지 않는다.
- 합성 fixture 테스트: 유효한 두 맥락 게이트에서만 출력, 동일 프로필 억제, 점수 근거 부족 억제, 최고 범주 동률 억제, 반대 양끝 분포 억제를 검증했다.
- 질문은행 및 채점 규칙은 변경하지 않았다. 실제 이용자 과거 데이터는 사용하지 않았다. CI run `52063590168` 성공.
- 다음: route132 경계선 성격 특성의 최근 3개월 동의 범주를 영역별로 비교할 수 있는지 검토한다. 진단이나 성격 유형 확정으로 표현하지 않고, 자기보고 동의 프로필의 한계를 우선 확인한다.


### 14-65. 2026-12-27 — route 132 자기서술 동의 프로필 구현

- 기준 코드·테스트 HEAD: `03d276e6b91a9562112f27c0091a34406e9f2c82`; 공식 브랜치 `theme2-current`.
- CI: Theme 2 validation run `52064019270` completed/success. 컴파일·단위 테스트 성공, APK 패키징 없음.
- route132 경계선 성격 특성은 최근 3개월의 반복 경험에 관한 24문항이며 네 facet은 감정의 강도와 회복 7문항, 관계의 안정감과 거리 7문항, 자기 이미지와 정체감 5문항, 충동과 행동 조절 5문항이다. 모든 문항은 동일 AGREEMENT/PATTERN_ENDORSEMENT 5단계 응답을 사용한다.
- 중간 응답은 단순한 중립 동의가 아니라 상황·맥락에 따라 다르다는 의미를 가진다. 이를 등간격 수치나 trait severity로 취급하지 않는다.
- 네 facet의 label/count/meaning/metric을 정확히 확인하고, 각 facet에 3개 이상 유효한 정수 0~4 응답, 중복 문항 제거, 반대 양끝 응답 없음, 고유한 최고·최저 중앙 범주, 최소 한 범주 차이를 요구한다. 순서형 범주이므로 평균 대신 중앙 응답 범주를 비교하며, 짝수 개 응답은 낮은 쪽 중앙 범주를 사용한다.
- 일반 리포트는 각 설명에 대한 자기보고 동의 범주의 상대 차이만 설명한다. 전문 리포트는 범주 의미, 중간 응답의 상황 의존성, 순서형 해석, 비진단·비유형화 한계를 밝힌다. 고정된 성격 유형, 진단, 임상적 심각도, 대인관계 결과를 예측하지 않는다.
- 합성 fixture 회귀 테스트: 대비 출력, 동일 프로필 억제, 근거 부족 억제, 최고 범주 동률 억제, 반대 양끝 분포 억제를 검증했다.
- 질문은행·채점 규칙은 변경하지 않았다. 실제 이용자 과거 데이터는 사용하지 않았다. CI run `52064019270` 성공.
- 다음: 현재 감사 후보(121, 123, 125, 126, 129, 130, 132)를 완료했다. 이후 전체 21개 ACTIVE 검사에 대해 일반·전문 리포트 42개를 합성 fixture로 훑어 제목-서술 정합성, 특별 발견, 그래프-본문 정합성, 누락·중복·과잉 해석을 감사한다. APK·실기기 UI 검증은 별도 작업으로 유지한다.


### 14-66. 2026-12-27 — route 121·130·132 순서형 범주 서술·그래프 정합성 보완

- 기준 코드·테스트 HEAD: `962dc33ff76f57646f26b2fae5dbd228d6882908`; 공식 브랜치 `theme2-current`.
- CI: Theme 2 validation run `52066479611` completed/success. Compile and unit tests succeeded; APK packaging 없음.
- route121 사회적 상황 긴장·회피 체크는 최근 한 달, 네 facet(각 5문항), 동일 SYMPTOM_EXPERIENCE/IMPACT 5단계 복합 응답이다. 특별 발견은 각 영역 3개 이상 유효 범주, 정수 0~4, 중복 문항 제거, opposing 응답 없음, 고유한 최고·최저 중앙 범주, 최소 1범주 차이를 요구한다. 일반·전문 문구는 긴장·불편과 행동·참여 영향이 결합된 응답임을 밝히며 둘을 분리하거나 사회불안장애 진단·임상 심각도·원인·인과로 해석하지 않는다.
- route121·130의 IMPACT 및 route132의 AGREEMENT/PATTERN_ENDORSEMENT는 등간격을 가정하지 않는 순서형 범주로 취급한다. 전문 영역 내 분포도 평균 대신 중앙 응답 범주와 범주 분포를 사용한다.
- 그래프 정합성: route121·130·132는 평균 기반 레이더·지수 그룹을 만들지 않는다. 신규 기록의 signal 평균을 저장·표시하지 않고, 기존 보관함에 남은 legacy mean signal도 `reportSectionSignal`에서 숨긴다. 영역별 응답 수/응답 범위 시각화는 유지한다.
- 회귀 테스트: route121 대비 출력, 동일 프로필·근거 부족·동률·opposing 분포 억제, route121/130/132 mean visual 억제, legacy mean meter 억제, 전문 분포 audit 예외 처리, 3개 OneStage 일반·전문 서술 구분 테스트를 추가했다. 기존 18개 Draft 리포트 품질 테스트와 21개 그래프 검증도 유지한다.
- CI 중간 실패는 기존 테스트의 평균 그래프/평균 분포 기대값이 순서형 처리 변경을 반영하지 못한 것이었다. 테스트 기대값을 수정한 뒤 최종 CI run `52066479611` 성공.
- 실제 이용자 과거 데이터는 사용하지 않았다. 합성 fixture만 사용했다. 질문은행과 점수화 규칙은 변경하지 않았다.
- 다음: route123 자존감·자기존중감의 네 자원 영역이 순서형 동의 범주로 어떻게 보고되는지 검토하고, 이어 21개 ACTIVE 검사 일반·전문 42개 출력의 제목-본문·특별 발견·그래프-본문·가독성 통합 감사를 수행한다.


### 14-67. 2026-12-27 — route123 자기존중 자원 프로필 및 순서형 영역 서술 통합

- 기준 코드·테스트 HEAD: `817c7d70d3a7c9335b4f14774356cc62dc0f49ce`; 공식 브랜치 `theme2-current`.
- CI: Theme 2 validation run `52067635606` completed/success. Compile and unit tests succeeded; APK packaging 없음.
- route123은 평소 자신을 떠올리는 20문항, 네 facet(각 5문항), 동일 AGREEMENT/PERSONAL_RESOURCE 5단계 동의 범주다. 부정 방향 문항은 자기존중 자원 방향으로 환산한다. 중간 범주는 중립 동의가 아니라 상황·맥락에 따라 달라짐을 뜻한다.
- 특별 발견은 각 facet 3개 이상 유효한 정수 0~4 응답, 중복 문항 제거, opposing 응답 없음, 고유한 최고·최저 중앙 범주, 최소 1범주 차이를 요구한다. 자기 수용·기본 가치감, 자기 신뢰·유능감, 실수 후 자기 대우, 비교·외부 평가 영향의 상대적 자기보고 자원 프로필만 설명한다. 전체 자존감 단일 점수, 개인의 가치 평가, 진단·임상 판단으로 확대하지 않는다.
- route121·123·130·132의 영역별 본문도 평균 대신 중앙 응답 범주를 사용한다. 소수 응답만 있는 영역도 확인 가능한 응답의 중앙 범주와 근거 제한을 표시한다. 전문 안내에서 등간격을 가정하지 않고, 표시 임계값은 임상 절단점이 아님을 명시한다.
- route121/123/130/132는 평균 기반 레이더·지수 그룹 및 section meter를 제외한다. 신규 기록은 mean signal을 저장하지 않으며, `reportSectionSignal`이 기존 보관함 legacy mean도 숨긴다. 응답 수·응답 범위 벡터 표시는 유지한다.
- 테스트: route123 정상 대비, 역문항 방향 환산, 동일 프로필·근거 부족·동률·opposing 분포 억제, 평균 서술 억제. 제한된 근거의 중앙 범주 서술 테스트도 추가했다. 기존 route121/130/132 ordinal 테스트와 18개 Draft 품질·21개 그래프·3개 OneStage 서술 테스트를 유지한다.
- CI run `52067635606` 성공. 이전 run의 테스트 실패는 새 ordinal 서술과 맞지 않던 기존 assertion을 수정해 해결했다.
- 실제 이용자 과거 데이터 미사용, 합성 fixture만 사용. 질문은행 및 채점 규칙 변경 없음.
- 다음: route123까지 개별 특별 발견 검토를 확장했다. 이제 21개 ACTIVE 검사 일반·전문 42개 출력의 통합 감사를 계속한다. 특히 제목-본문 정합성, 특별 발견의 독자 가치와 중복, 그래프-본문 통계량, 일반·전문 차이, 메타 표현과 가독성을 확인한다.


### 14-66. 2026-12-27 — route 125/126/129 순서형 빈도 그래프·보관 데이터 정합성 수정

- 현재 공식 브랜치 HEAD: `2a012be27f9e9fc671732d4a329917a4b62b85ac` (`theme2-current`).
- 문제: 125(번아웃), 126(수면), 129(공황)의 본문 특별 발견은 중앙 응답 범주를 비교했지만, 저장 리포트 섹션은 기존 산술 평균을 저장하고 시각화가 평균 레이더/지수 경로를 탔다. 121/123/130/132는 이미 순서형 그래프 경로로 분리되어 있었음.
- 수정: DraftAssessmentScreen에서 125/126/129도 mean signal을 저장하지 않고 `ordinalDraftDomainMedian`으로 낮은 쪽 중앙 범주를 저장. 일반 설명은 순서형 해석을 안내하고, 전문 설명은 동일 5단계 순서형 빈도 범주임을 명시.
- 시각화: NeonReportVisuals의 mean section signal과 draft index/radar 경로에서 125/126/129를 제외하고, ordinal signal 경로에 포함. 일반·전문 모두 같은 중앙 범주 전용 표현을 사용하며 평균 레이더로 오인되지 않도록 함. 이전 보관 기록에 ordinalSignal이 없으면 평균에서 중앙값을 추정하지 않고 그래프를 생략하는 안전한 동작.
- 회귀 테스트: 125/126/129 각각 mean index group 비생성, mean section signal 비노출, ordinal signal 노출, 두 facet 중앙 범주 표시를 검증. 전체 18개 Draft 검사에 대해 일반·전문 본문 비어있음/동일함/내부 태그·원시 응답 메타 문구 유출/면책 누락을 점검하는 합성 통합 테스트 추가. 기존 그래프 계약 테스트의 ordinal route 기대 목록도 갱신.
- CI 상태: run `52068766029`는 SHA `f11053e8c0318e83291b053e85dcadc7e0284b4e`의 이전 스냅샷을 검증했고, `NeonAssessmentDesignTest.everyDraftReportGraphPreservesScoredDomainMetricMeaningAndWeightedMean`가 기존 기대 목록에 125/126/129가 없어 실패. 해당 테스트 기대 목록은 후속 커밋 `d232750f60ea5fd338034bcaa0783a871deae17d`에서 수정됨. 현재 HEAD `2a012be...`에는 새 push run이 연결되지 않았고, 사용 가능한 GitHub 작업 연결에는 workflow_dispatch 실행 기능이 없어 최신 HEAD의 CI는 아직 미검증. CI 성공으로 간주하지 말 것.
- 변경 커밋: builder `e0767e281847091dc9e7f99a097eb67dd5978f71`; visual `10ac25f973996a0b5a798a6db507fe95a5ce7c82`; visual regression test `f11053e8c0318e83291b053e85dcadc7e0284b4e`; all-draft narrative audit `0301abc87323dc21933fa827f8f7261af85b8fe5`; graph contract expectation `d232750f60ea5fd338034bcaa0783a871deae17d`; comment clarification/latest HEAD `2a012be27f9e9fc671732d4a329917a4b62b85ac`.
- 질문은행·채점 로직은 변경하지 않음. 실제 이용자 데이터 미사용. APK 패키징 없음.
- 다음 필수 단계: GitHub Actions에서 `Theme 2 validation`을 `theme2-current` 브랜치 대상으로 수동 실행하여 최신 HEAD `2a012be...`를 검증. 실패 시 최신 로그에서 실제 원인을 확인하고 수정. 성공 확인 전에는 기능 완료로 표기하지 않는다.


### 14-67. 2026-12-27 — route 125/126/129 정합성 수정 CI 최종 확인

- 코드·테스트 HEAD: `2a012be27f9e9fc671732d4a329917a4b62b85ac`; 해당 변경을 포함한 문서 HEAD: `86f54de6b1da1c5939ff7ac28f64443dd1426498`.
- Theme 2 validation run `52069569520` (#3636) completed/success. 검증 job `161001032395`, `Compile and run unit tests (no APK packaging)` 성공, 로그 `BUILD SUCCESSFUL in 1m 35s`.
- 앞선 run `52068766029`는 구버전 SHA `f11053e...`에서 테스트의 기대 route set이 구버전이라 실패했으며, 최신 검증은 후속 수정 커밋과 18개 Draft 전체 리포트 감사 테스트를 포함한 문서 HEAD에서 성공했다.
- 125/126/129는 이제 보관 데이터·그래프·본문 모두 순서형 중앙 범주를 사용한다. 전체 18개 Draft 검사 일반·전문 출력 감사와 기존 3개 OneStage 검사 일반·전문 구분 테스트가 함께 통과했다.
- APK 패키징 없음. 실제 이용자 데이터 미사용. 질문은행·채점 규칙 변경 없음.
- 다음: 21개 ACTIVE 검사 42개 출력에 대한 시각적 UI 실기기 확인은 별도. 콘텐츠/저장 데이터 통계 정합성 통합 테스트는 완료.


### 14-68. 2026-12-27 15:55:32 — 21개 ACTIVE 리포트 시각 디자인 1차 수정 및 검증 대기

- 대상: 21개 ACTIVE 검사(OneStage 3 + Draft 18)의 일반·전문 리포트 상세 화면. 실제 기기 캡처는 아직 수행하지 않았으며 코드/구조 기반 검토만 수행했다.
- 수정: AssessmentReportContent의 읽기 순서를 제목 → 서술형 본문 → 데이터 시각화 → 영역별 세부 응답으로 정리했다. 레이더 번호 안내는 그래프 아래에 한 번만 표시하며 측정 카드 안에 반복하지 않는다. 일반·전문 리포트의 레이더 모두 번호와 아래 영역 카드를 연결한다.
- 모바일 레이더: 긴 영역명은 그래프 외곽에서 말줄임하지 않고 번호 마커만 표시한다. 전체 영역명은 아래 번호가 붙은 측정 카드에서 읽는다. 그래프 반경을 확대하고 밝은 강조색 번호 마커의 글자색을 짙은 남색으로 변경해 대비를 높였다.
- 측정 의미는 유지한다. NBTI 선호 스펙트럼, ADHD/사이코패시 독립 측정, 순서형 중앙 범주, 동일 척도 영역 레이더를 서로 임의로 통합하지 않았다.
- 사용자 우선순위에 따라 화면낭독기 전용 semantics/contentDescription 추가는 보류했다. 남아 있던 PreferenceSpectrum semantics 참조를 제거해 컴파일 오류를 수정했다. 시각적 Canvas는 유지한다.
- 변경 파일: AssessmentArchive.kt, NeonReportVisuals.kt, NeonAssessmentDesignTest.kt(접근성 전용 테스트 제거), 본 문서 및 docs/WORK_LOG.md.
- 최신 브랜치 HEAD: cf13004de809ff0ac35b7997568b5d72fcf87c86. 소스 변경 커밋 29d8d5cf700277622f57b1eb182466fdcde71b10; 최신 WORK_LOG 문서 커밋 cf13004...
- CI: 52071439970 (semantics 제거 수정 전 커밋 d3f) 및 52071577159 (레이더 라벨·반경 변경 전 cdcb) / 52071649834 (마커 대비 변경 커밋 29d8) 실행 중 확인. 이전 run 52071133333은 미제거 semantics 참조가 남아 compileDebugKotlin에서 실패한 사실을 로그로 확인했고, 두 번째 참조도 제거했다. 최신 run의 최종 결과 확인 전에는 통과로 표시하지 않는다.
- 검증 한계: 실제 Android 기기/에뮬레이터 렌더링, APK 패키징, 스크린샷 검수 미실시. 저장소에서 screenshot/UI test 경로를 찾지 못했다. 사용자 실사용 데이터는 사용하지 않았다.
- 다음: 최신 CI 성공 여부 확인. 실패 시 로그에서 실제 원인을 수정. 그 다음 42개 일반·전문 출력의 카드/그래프/본문 간격을 합성 fixture와 코드로 더 대조하고, 실제 모바일 화면 캡처가 가능해지는 시점에 기기 검수를 별도로 수행한다.

### 14-69. 2026-12-27 — Draft 리포트 상단 제목·안내문 중복 표시 정리

- Draft 18개(route 118–135) 일반·전문 서술 생성기는 첫 문단에 검사 제목과 안내문을 저장한다. 상세 화면 상단에 같은 검사 제목이 이미 있으므로 표시용 문단에서만 첫 헤더를 제거한다.
- 저장된 report narrative는 변경하지 않는다. OneStage 3개(route 114–116)는 첫 발견/유형 문단을 그대로 보존한다. Draft라도 첫 문단이 정확히 record.title + 개행으로 시작하지 않으면 구형·특수 문구를 보존한다.
- 회귀 테스트 3개 추가: Draft 중복 헤더 제거, OneStage 첫 문단 유지, 정확히 일치하지 않는 Draft 문구 유지.
- 변경 커밋: AssessmentArchive source a88f7c26149c6a50c97f879b1fedb01aa772644f; NeonAssessmentDesignTest c8c639ee68d8f10ade75ea6f810cef65aaffc394; WORK_LOG c4cf674325d4a2ea37205cbf1998e409fc7ed82c.
- CI run 52071890414가 테스트 커밋 c8c639e에 대해 실행 중. 완료 전 통과로 기록하지 않는다.
- 다음: CI 최종 상태 확인 → 통과 시 42개 출력의 화면상 반복·정보 위계 검토 계속. 실제 기기 캡처는 아직 없다.


### 14-70. 2026-12-27 16:02 — OneStage 일반·전문 영역 서술 중복 수정 및 42개 출력 감사 재개

- CI run `52071890414`는 Draft 제목·안내문 중복 표시 수정의 테스트 커밋 `c8c639ee68d8f10ade75ea6f810cef65aaffc394`에서 completed/success로 확인했다.
- 42개 출력 정적 대조 중 OneStage 전문 리포트의 영역 문단이 일반 리포트와 동일한 고정 관찰 문장 및 일상 맥락 문장을 반복하는 결함을 발견했다. 소스 주석은 반복 금지를 명시했으나 실제 반환 문자열은 이를 위반했다.
- `OneStageAssessment.kt`: NBTI 전문 영역은 선호 방향·평균 신호(-2~+2)와 근거 항목 수로, ADHD·사이코패시 전문 영역은 평균(0~4)과 점수화 항목 수로 분리했다. 일반 고정 관찰·맥락 문장의 반복은 제거하고 변동성이 있을 때의 전문 조건 설명은 유지했다.
- `OneStageNarrativeContextTest.kt`: NBTI·ADHD·사이코패시에서 전문 리포트가 일반 고정 문장을 반복하지 않고 측정 근거를 제시하는지 회귀 가드를 추가했다.
- 소스 커밋: `2be6e1aa1b1d77eab45f12284ea1b64f886160b0`, `5602441f46590ea93e20f588faa05ed61a55fa1d`; 테스트 커밋: `bf54057852ff0dd0ab649c3f596c91112e211bcc`.
- 테스트 CI `52072401308`은 queued 상태로 미검증이다. 결과를 확인한 뒤 실패 시 로그를 근거로 수정한다.
- 최신 브랜치 HEAD(이 상태 문서 갱신 전): `17d41e80abbb61899882cd3dd8c82e2135efea5a`. 별도 MainActivity 배경 오버레이 커밋 `b4f0a4b24f21d0cd72c6642878c0d493a34a5078`는 이번 리포트 범위 밖이며 수정하지 않았다.
- 다음: 21개 ACTIVE 검사 일반·전문 42개 생성 경로에서 제목-본문 의미 일치, 일반/전문 중복·추가 정보, 특별 발견의 근거·반대 신호·미응답 분기, 그래프와 문장 정합성을 계속 대조한다. 실제 기기 렌더링은 여전히 미검증이다.



### 14-71. 2026-12-27 16:08 — Draft 도입부 중복 및 OneStage 전문 서술 차별화 후속 검증

- Draft 18개 일반 리포트는 중복되는 `testOverview` 문단을 생략하고 검사별 `읽을 핵심`을 바로 도입부로 사용한다. 전문 리포트는 짧은 전체 개요 뒤에 측정 구조·해석 범위를 설명한다.
- route 135 자폐 스펙트럼 특성 일반 프레임에는 구조화된 안내 선호·깊은 관심·반복 활동이 그 자체로 장애를 뜻하지 않으며 실제 생활 영향과 구분된다는 내용을 명시했다. overview 제거 후에도 해당 경계가 보존된다.
- OneStage 전문 리포트는 일반의 장면·고정 관찰 문장을 복제하지 않고, NBTI는 축별 선호 방향·평균 신호(-2~+2)·근거 수, ADHD/사이코패시는 영역별 평균(0~4)·점수화 항목 수와 변동 조건 설명을 제공한다. 각 전문 영역 문단 첫 문장은 영역명을 포함해 서로 구분된다.
- 테스트 계약도 실제 일반/전문 역할에 맞게 조정했다. 일반 장면은 일반 본문에서 확인하고, 전문 본문은 고유 영역 제목과 측정 근거 도입부를 검증한다.
- 이전 CI run `52072401308`은 523 tests 중 3개 실패, `52072735381`은 523 tests 중 4개 실패. 실패 원인과 수정은 WORK_LOG 16:08 항목에 상세 기록했다.
- 최신 변경 포함 CI: `52073039031` (Draft route 135 프레임 수정 포함) 실행 중. 별도 이전 실행 `52072973128`도 대기/실행 중이며, 어느 쪽도 완료 전 성공으로 간주하지 않는다.
- 최신 코드: OneStage `cb1d0715833ffe2344d383f2b653094f54873501`, Draft `b6e3860a55a2e1b56d51bbacc65202430092f3f1`; 회귀 테스트 후속 커밋은 WORK_LOG 참조.
- 다음: 최신 CI 완료 및 실패 로그 확인 → 18 Draft + 3 OneStage의 제목·본문 첫 카드·일반/전문 도입부 차별성 테스트 통과 확인 → 42개 생성 경로의 검사별 특별 발견·근거·그래프 정합성 전수 감사 지속. 실제 기기 렌더링 미검증.



### 14-72. 2026-12-27 16:11 — 최신 CI 실패 2건 수정 및 재검증 대기

- run `52073039031`은 523 tests 중 2개 실패. route 135 일반 프레임의 중립 특성·생활 기능 영향·발달 시기 문구가 기존 의미 검증 테스트와 정확히 일치하지 않았고, NBTI 축별 근거 수를 6개로 고정한 새 테스트가 실제 축별 데이터 수와 불일치했다.
- route 135 일반 읽기 핵심을 “그 자체로 장애를 뜻하지 않는 특성”과 “실제 생활 영향”의 구분, 발달 시기 및 여러 환경의 기능 영향 확인으로 명확히 보완했다.
- NBTI 전문 근거 수 테스트는 특정 개수를 가정하지 않고 실제 생성된 정수 항목 수를 검증하도록 수정했다.
- 최신 소스 커밋: Draft `8397bdc7ee7d354e9a6265341fc7ac4d673eeb09`; 테스트 `6f2b2761a7cf74a4028e4c3f8716297fe36ce121`.
- 최신 CI run `52073350300` 진행 중. 완료 전 성공으로 표시하지 않는다.
- 다음: CI 결과/실패 로그 확인 후 42개 일반·전문 출력에서 검사별 특별 발견, 근거 수·반대 신호·미확정/미응답 처리, 그래프 연결 및 서술 중복을 계속 감사한다.


### 14-73. 2026-12-27 16:24 — 순서형 서술 통계와 리포트 카드 중복 감사

- 21개 ACTIVE 검사(OneStage 3 + Draft 18)의 42개 일반·전문 출력 생성 경로를 계속 정적 대조했다. Draft 18개(route 118–135)의 검사별 읽기 핵심/전문 측정 프레임은 route별 분기와 통합 테스트를 확인했다. OneStage 3개는 일반·전문 서술 차별화 테스트를 기존 CI에서 확인했다.
- route 125(번아웃)·126(수면)·129(공황)의 저장 그래프는 순서형 중앙 범주를 쓰지만 일부 영역 본문과 전문 분포 문장이 산술평균을 사용하던 불일치를 수정했다. `DraftAssessmentScoring.kt`에서 BO-/SL-/PAN- 문항도 중앙값 경로로 분류하고, `AssessmentNarrativePlanner.kt`의 전문 분포도 5단계 경험 빈도 범주·중앙 응답 범주로 표시한다.
- 회귀 테스트: 수면 facet의 합성 응답 0·4·0·4·0에서 평균 1.6이 아니라 낮은 쪽 중앙값 0으로 서술하는지 확인. 번아웃·수면·공황 전문 분포 문구는 평균 기반 표현을 사용하지 않는지 검증한다.
- 통합 테스트의 분포 개수 기대값은 원시 facet 개수가 아니라 실제 planner CORE_PATTERN 후보를 기준으로 계산하도록 보완했다. 앞선 CI에서 이 새 문장 유형을 반영하지 않은 테스트 계약이 실패했으며, 테스트를 약화하지 않고 유형별 집계를 분리했다.
- 순서형 7개 검사(121/123/125/126/129/130/132)는 상단 요약 패널에서 이미 중앙값 meter를 표시하므로 상세 카드에서 같은 meter를 반복하지 않도록 했다. 미리보기에서는 상단 요약이 생략되므로 상세 meter를 유지한다.
- 소스 커밋: `f7e9ac353ffec78f2e08e3bcdd41c4bd556a2e98` (순서형 본문 정합성), `6f8895f5b93ff6093bec5e9652cbac84a6d4c0b4` (상세 카드 중복 제거). 테스트 후속 커밋: `c10f0815f4f5e44ef522999ff88623ab40d3efd8`, `6b7f253c5ffb7df848584c037b862d527604fcdb`.
- 최신 통합 CI run `52075129682`는 테스트 실행 중이다. 이전 run `52074347692`와 `52074790587`은 새 순서형 문구를 기존 평균 분포 집계가 세던 테스트 기대값 문제로 실패했다. 최신 planner 기반 기대값 수정 커밋을 포함한 run의 최종 결과 전까지 성공으로 표시하지 않는다.
- 검증 한계: Kotlin 컴파일/단위 테스트 CI만 수행 중이며 APK 패키징, 실제 Android 기기/에뮬레이터 렌더링, 실화면 캡처는 아직 하지 않았다.
- 다음: run `52075129682`의 최종 상태와 실패 로그 확인 → 통과 시 42개 출력의 검사별 특별 발견·근거·반대 신호·미응답 분기와 카드 간격/가독성 정적 대조 지속. 실기기 화면 검수는 별도 수행.


### 14-74. 2026-12-27 16:27 — 순서형 분포 통합 테스트 기대값 최종 보정

- run `52075129682`는 525 tests 중 1개 실패. planner 후보 수와 composer가 실제 문장으로 생성하는 후보 수가 항상 일치한다고 가정한 테스트 기대값이 과도했다.
- `DraftAssessmentBankTest.kt`에서 route125/126/129의 기대 분포 개수를 최종 `AssessmentNarrativeInsightComposer.compose(..., professional=true)`의 실제 ordinal 문단 수로 계산하도록 수정했다. 최종 professionalText에 composer 문단이 모두 포함되는지 비교하며, 각 route에서 최소 한 개의 순서형 insight가 생성되어야 한다는 가드와 평균 문구 미노출 가드는 유지한다.
- 테스트 커밋: `c14cae4e8532a975072c1c1970e0a6bf784c7c67`.
- 최신 Theme 2 validation run `52075429415`는 현재 실행 중이다. 완료 전 성공으로 표시하지 않는다.
- 다음: run 최종 결과와 실패 로그 확인. 통과 시 42개 출력의 특별 발견·근거·반대 신호·미응답 분기와 카드/그래프/본문 간격 감사를 이어간다.


### 14-75. 2026-12-27 16:30 — 순서형 빈도 전용 테스트 분리 후 최신 CI 대기

- run `52075429415`는 525 tests 중 1개 실패했다. 실패는 `professionalDomainRangeIsReportedOnlyOnce` 안에서 모든 Draft route에 순서형 빈도 후보가 항상 생성된다고 가정한 테스트 계약에 있었다.
- route125/126/129의 순서형 문구는 번아웃·수면·공황 전용 통합 테스트에서 직접 검증하고, 공통 등간격 분포 개수 테스트에서는 해당 3개 route를 분리했다. 공통 테스트는 interval-scale 분포만 세며, route 전용 테스트는 순서형 범주 문구·평균 미노출·수면 중앙값 반례를 계속 확인한다.
- 테스트 커밋: `8deeaf0aca4dc9e50b69b3e3e0ab12a33a5212b3`.
- 최신 Theme 2 validation run `52075654404`는 컴파일 후 단위 테스트 실행 중이다. 완료 전 성공으로 표시하지 않는다.
- 다음: 최신 CI의 완료 상태 및 실패 테스트명을 확인한다. 통과하면 42개 일반·전문 출력의 검사별 특별 발견·근거·반대 신호·미응답 분기, 그래프 연결과 카드 간격 감사를 계속한다.


### 14-76. 2026-12-27 16:35 — 평균 그래프와 상세 카드의 동일 meter 중복 제거

- 이전 CI run `52075654404` completed/success.
- 정적 화면 감사에서 등간척도 Draft 요약 타일/레이더와 상세 카드가 같은 영역 평균 meter를 반복하는 점을 발견했다. ADHD·사이코패시의 상단 영역별 평균 타일과 상세 meter도 중복됐다.
- `reportShouldShowSectionSignalMeter(record, section, professional)`를 추가했다. 일반 요약은 개별 영역 타일을 이미 보여주므로 상세 평균 meter를 숨긴다. 전문 요약은 3개 이상 축 레이더에 포함된 영역만 중복 meter를 숨기며, 1~2개 축 그룹은 상세 meter를 유지한다. ADHD·사이코패시 영역별 타일과 상세 meter 중복도 제거한다. 미리보기에서는 상단 요약이 없으므로 meter를 보존한다.
- 테스트: 3축 일반·전문, 2축 전문, ADHD, 미리보기 표시 계약.
- 변경 커밋 `5aba5607f4b4d92f75c687c17ceeb743e24b218f`. 새 CI 결과 대기. 실제 기기 렌더링 미검증.
- 다음: CI 통과 확인 후 요약 시각화와 본문이 제공하는 서로 다른 정보가 명확한지, 그래프 라벨·번호와 상세 카드 연결, 모바일 간격/스크롤을 계속 점검한다.


### 14-77. 2026-12-27 — 레이더 그래프에서 근거가 충분한 영역 대비를 직접 읽을 수 있도록 보완

- 그래프·범례 감사: `ResponseRadar`의 꼭짓점 번호와 아래 `NeonReportMetricTile` 번호는 동일한 `group.signals` 순서에서 생성된다. 각 그룹의 신호 순서는 보관 섹션 설계 순서를 유지하므로 번호-카드 연결이 일치한다. 최대 6개 색상 팔레트도 현재 Draft 영역 수 범위(2–6개)와 맞는다.
- 발견: 기존 그래프는 영역 간 모양을 보여주고 아래 카드와 번호를 연결하지만, 차이가 뚜렷한 경우에도 독자가 직접 값 두 개를 비교해야 했다. 그래프가 실제 특별 발견을 더 잘 전달하도록 동일 측정 의미·척도 안의 상대적 최고/최저 영역과 차이를 짧게 표시할 여지가 있다.
- 변경: 동일 그룹에서 각 영역 점수화 근거가 3개 이상이고, 고유한 최고·최저가 존재하며, 평균 차이가 1.00/4 이상일 때만 비교 문장을 표시한다. 동률, 작은 차이, 근거 부족, 범위 밖 값은 표시하지 않는다. 원인·인과·진단·임상적 의미를 추가하지 않고 관측된 평균 차이만 기술한다. 일반·전문 모두 동일 기준을 사용한다.
- 테스트: 충분한 근거·명확한 차이, 2개 영역, 근거 부족, 작은 차이, 최고 동률, 범위 밖 평균을 검증한다.
- 대상: 내 리포트(11) 및 ACTIVE 21개 검사 결과의 공통 Draft 리포트 시각화 → `NeonReportVisuals.kt`, `NeonAssessmentDesignTest.kt`.
- 기준 HEAD: `9623dc1d3145e181ebce4903592f5e6067260479`. 소스·테스트·상태/재개 문서 커밋 후 CI 확인 예정. APK 패키징 및 실제 Android 화면 렌더링은 미실시.
- 다음: 새 CI 통과 확인 후 42개 일반·전문 출력에서 그래프 대비 문구가 검사별 본문과 중복되거나 해석을 과장하지 않는지 fixture 기반으로 계속 감사한다. 실제 기기에서의 카드 간격·스크롤은 최종 화면 검수 단계로 남긴다.


### 14-78. 2026-12-27 — 본문과 그래프의 동일 영역 대비 문장 중복 방지

- 추가 감사: `AssessmentNarrativePlanner.kt`의 route별 영역 대비 및 `AssessmentNarrativeStoryComposer`의 맥락 기반 대비가 일부 검사에서 이미 일반·전문 본문에 같은 영역명을 사용해 제공된다.
- 위험: 새 그래프 보조 문장이 해당 본문과 동일한 두 영역의 비교를 다시 말하면 일반·전문 리포트 모두 정보 반복이 발생한다.
- 보완: 본문 한 문단 안에서 같은 두 영역명이 함께 나타나고 대비/차이/상대 표현이 확인되면 그래프 보조 문장을 숨긴다. 두 영역이 다른 문단에 따로 언급되거나 단순 나열된 경우에는 자동 중복으로 간주하지 않는다.
- 테스트: 동일 문단의 실제 비교 문장 억제, 서로 다른 문단에 분리된 영역 언급 유지, 비교 의미가 없는 단순 나열 유지.
- 기준 HEAD: `99cf5ccea363fe0a548a710f53a448b585111451`. 소스·테스트·상태/재개 문서 복구·보완 후 CI 재검증 예정. 이전 run `52076883679`는 변경 코드가 빠진 중간 tree를 대상으로 실행됐으므로 이번 대비 기능 검증으로 인정하지 않는다.


### 14-79. 2026-12-27 — 그래프·본문 중복 판정의 실제 출력 검증과 오탐 축소

- 이전 단위 테스트는 합성 문장만 사용해 중복 억제 함수를 검증했다. 실제 출력에서도 route 118/119의 일반·전문 본문이 동일 두 영역의 대비를 포함하고 그래프 보조 문장을 억제하는지 통합 테스트를 추가했다.
- 오탐 보완: 대비 키워드의 `상대` 부분 문자열은 `상대방` 같은 무관한 단어에도 반응할 수 있어 `상대적`으로 좁혔다. 기존 대비·차이·보다·높게·낮게 판정은 유지한다.
- 회귀 테스트: route 118/119 실제 생성 일반·전문 narrative 모두 억제 확인, 단순 나열과 상대방 문맥은 억제하지 않는지 확인.
- 기준 HEAD: `98a102e5523939b4219f60faeecef6cdcd4f716f`. 소스·테스트·문서 변경 후 CI 확인 예정.


### 14-80. 2026-12-27 — 레이더 대비 요약에 실제 평균 응답값 두 개를 명시

- 개선: 기존 보조 문장은 두 영역의 상대적 높낮이와 차이만 표시했다. 이제 비교 문장에 높은 영역의 평균 응답값, 낮은 영역의 평균 응답값, 차이를 함께 표시해 아래 카드의 수치와 즉시 대조할 수 있게 했다.
- 표현 원칙: 같은 metric·meaning 그룹의 원점수 평균만 숫자로 표시한다. 높음/낮음을 좋음/나쁨으로 해석하거나 원인·진단으로 확장하지 않는다.
- 테스트: reportSignalContrast가 실제 higherMean/lowerMean을 보존하는지 검증하고, route 118/119 fixture의 도메인 평균으로 실제 최고·최저를 산출한 뒤 기존 narrative가 해당 대비를 억제하는지 확인한다.
- 기준 HEAD: `39a75faa67718a2c9e23f2ff1bc93446d4554416`. 소스·테스트·문서 반영 후 CI 확인 예정.


### 14-81. 2026-12-27 — 레이더 축 범위와 번호 마커의 시각적 판독성 보완

- 발견: 레이더는 0~4 평균을 사용하지만 범위 안내가 없어 동심원과 다각형의 기준을 독자가 추론해야 했다. 또한 파랑·보라 계열 마커 위의 어두운 번호는 색상에 따라 대비가 약해질 수 있었다.
- 변경: 범위 안내를 중심 0·바깥 테두리 4로 명시하고, 번호 마커를 흰색 채움+영역별 색상 테두리로 바꿔 번호의 대비를 일정하게 유지한다. 레이더 값·색상 순서·카드 연결은 바꾸지 않는다.
- 검증 범위: 소스 수준의 축 값 계산 및 동일 signal 순서 연결 확인. 실제 Android 화면/기기 캡처는 아직 수행하지 않았다.
- 기준 HEAD: `53270b83a402451bacfd80af8ffc3f82e44cabad`. CI 대기 중인 이전 평균값 표시 커밋과 별도로 이번 UI 보완 커밋 CI를 확인한다.


### 14-82. 2026-12-27 — 21개 검사 42개 리포트 본문 카드 분할 회귀 테스트

- 목적: 사용자가 요청한 42개 일반·전문 출력의 카드 단위 서술 렌더링 전 단계(문단 분할)를 fixture로 일괄 확인한다.
- 범위: OneStage 3개 검사와 Draft 18개 검사 각각 일반·전문 텍스트를 생성해 `reportDisplayParagraphs`에 전달하고, 모든 출력이 비어 있지 않은 카드 목록을 만들며 빈 카드가 없는지 검증한다.
- 제한: 이는 실제 Compose/Android 화면 렌더링이나 글자 잘림 검증이 아니라 문단→카드 데이터 경계 테스트다. 실제 기기 캡처는 별도 최종 검수 단계로 남긴다.
- 기준 HEAD: `bebd11f8361af6f65e9cc7d1b4f958951c51157d`. 테스트·상태/재개 문서 반영 후 CI 확인 예정.


### 14-83. 2026-12-27 17:03:29 KST — 42개 리포트 카드 분할 회귀 테스트 통과

- 최신 소스 HEAD `aa43db350bed8abafe0b290ff04dd8490af4e469`에서 GitHub Actions run `52078429953` 성공.
- OneStage 3개 + Draft 18개, 일반·전문 각각을 생성하는 총 42개 narrative 출력을 fixture로 분할해 빈 카드/빈 결과가 없는지 확인하는 `allTwentyOneAssessmentsProduceNonEmptyGeneralAndProfessionalNarrativeCards` 통과.
- 함께 검증된 변경 CI: `52077827578`(실제 route 118/119 본문 대비 중복 억제), `52078141802`(양쪽 평균값 포함), `52078258872`(레이더 축 범위 안내·번호 마커 대비) 모두 성공.
- 검증 범위: canonical source 확인, Kotlin 컴파일, 전체 단위 테스트. APK 패키징과 실제 Android 화면 렌더링·모바일 잘림/스크롤 검수는 포함하지 않음.
- 다음: 42개 출력의 실제 카드 문장과 그래프 역할을 fixture 기준으로 검사별 추가 감사하고, 최종 실기기 렌더링은 별도 진행.


### 14-84. 2026-12-27 — 42개 카드 테스트의 출력 수와 제목 처리 계약 강화

- 42개 fixture 테스트에 명시적 출력 카운터와 `assertEquals(42)`를 추가했다.
- OneStage 3개 검사는 일반·전문 모두 첫 발견 문단이 카드 첫 항목으로 보존되는지 확인한다.
- Draft 18개 검사는 일반·전문 모두 카드 첫 항목에 중복 제목 헤더가 남지 않는지 확인한다. 모든 카드가 비어 있지 않은 조건은 유지한다.
- 이 검증은 본문 문단 분할·카드 데이터 계약이며 Compose/Android 실화면 렌더링 검증은 아니다.
- 기준 HEAD: `59071df6a8cb623eea3c1d69768e11f5f378745f`. CI 재실행 예정.


### 14-85. 2026-12-27 17:05:36 KST — 42개 카드 테스트의 Kotlin 개행 이스케이프 교정

- 정적 소스 재검토에서 테스트 문자열에 개행 이스케이프가 한 단계 더 들어가 실제 문단 분할이 아닌 문자 `\\n` 분할로 작성된 점을 발견했다.
- `narrative.split("\\n\\n")` 및 제목 접두사 비교를 Kotlin 개행 이스케이프로 바로잡았다. 테스트 의도와 앱 소스 동작은 변경하지 않았다.
- 이 교정 후 새 CI에서 42개 테스트를 검증한다. 이전 테스트 커밋 `4fcb3f5e7cbb57b5ad47e5fffcfd8eca42d07b6c`는 이 수정 전이므로 검증 기준으로 사용하지 않는다.


### 14-86. 2026-12-27 17:07:37 KST — 일반 리포트 레이더에도 0~4 축 범위 안내 적용

- 후속 코드 검토에서 축 범위 안내 문구가 전문 리포트 분기에는 반영됐지만 일반 리포트 분기에는 기존 문구가 남아 있음을 발견했다.
- 일반·전문 레이더 모두 중심 0·바깥 테두리 4, 번호-하단 카드 연결, 다각형의 평균 응답값 윤곽을 동일하게 안내하도록 맞췄다.
- 레이더 마커는 공통 Canvas라 양쪽 리포트에 흰색 채움+축 색상 테두리가 적용된다.
- 기준 HEAD: `9e37645747e8aab92dd5379116ca1abcfe216312`. 일반/전문 분기 모두 확인 후 새 CI 예정.


### 14-87. 2026-12-27 — ACTIVE Draft 18개 검사 저·고 응답 조합의 서술 반응 검증

- 기존 route별 `assertDraftReportQuality`는 각 검사에서 모든 단일 선택 문항을 0번으로 고정해 기본 출력 품질·제목·근거 노출을 확인했다. 다양한 응답 수준에 따라 서술이 실제로 달라지는지는 18개 전 검사에 걸친 공통 회귀 가드가 부족했다.
- `AssessmentNarrativeStoryIntegrationTest.kt`에 `everyDraftAssessmentProducesResponseSpecificGeneralAndProfessionalNarratives`를 추가했다. Draft 18개 모두에서 역채점 규칙을 반영해 각 점수화 문항의 최소·최대 해석값을 선택한 두 fixture를 생성한다. 안전 문항은 우려 없음/우려 선택으로 분리하고 맥락 문항은 점수에 합산하지 않는다.
- 각 검사에서 실제로 비교 가능한 영역 평균이 달라지는지, 일반·전문 리포트 문장이 각각 달라지는지 검증한다. 단순히 입력만 바뀌고 결과 문장이 고정되는 회귀를 탐지한다.
- 테스트 커밋 `6a4ba3f898087403c75575ee817ab95b11979998`; 해당 커밋 CI run `52079973766` completed/success. WORK_LOG 반영 커밋 `9477ce3e444068f91acba550d0dd9c4d4628fd63`의 최신 HEAD CI run `52079998920`도 completed/success.
- 검증은 canonical source 확인, Kotlin 컴파일 및 전체 unit test task 성공이다. 테스트 로그에는 `BUILD SUCCESSFUL`이 확인된다. APK 패키징·실제 Android 화면 렌더링은 수행하지 않았다.
- 다음: 18개 Draft의 동일 영역 내 혼합 응답(일관/변동/양극화)에서 특별 발견이 근거 수준에 맞게 나타나는지 전수 점검하고, 21개 검사별 특별 발견·필요 태그·질문 보완 여부 매트릭스를 완성한다. 이어 그래프-본문 중복, 미응답·저근거 분기와 실제 카드 간격을 점검한다.


### 14-88. 2026-12-27 — Draft 15개 CORE_PATTERN 검사 혼합 응답 특별 발견 검증

- `draftAssessmentsWithRepeatedCoreFacetsDescribeWithinFacetResponseContrasts`를 통해 반복 점수화 근거가 있는 Draft 15개 검사에서 동일 facet 안의 최소·최대·최소 응답 조합을 생성했다. 나머지 점수화 응답은 중간값에 가깝게 두어 한 영역의 혼합 신호가 다른 영역의 인위적 변동에 묻히지 않게 했다.
- 각 검사에서 실제 패턴 분석이 VARIABLE/OPPOSING 상태를 인식하고, 일반·전문 본문 모두 해당 세부 영역을 특정하며, 전문 본문이 낮은/높은 응답의 공존을 설명하는지 검증했다.
- 자기 수용(route 123), 감정 기술(`EMOTION_TEST`), 공감(`EMPATHY_TEST`)은 자원 중심 구조로 공통 비자원 CORE_PATTERN 대상이 아니다. 이 세 검사는 전용 자원·이야기 매칭 테스트 경로를 유지하며, 제외 라우트 집합도 테스트에서 정확히 확인한다.
- 범위 조정 전 초안 run `52080505731`은 532 tests 중 1개 실패했다. 실패 원인은 18개 모두가 CORE_PATTERN facet을 가진다는 테스트 기대값 오류였고, 앱 점수/서술 구현 실패가 아니었다. 범위를 코드 구조에 맞게 15개 + 전용 자원 3개로 나눈 후 최종 검증했다.
- 혼합 응답 테스트 커밋 `971a4f1924bfaab4b4e4184a5c3e85b048f80e7f`의 CI run `52080718186` completed/success. 후속 WORK_LOG 커밋 CI `52080747414`도 completed/success. 최신 HEAD `3de1d6c5c24d901437956258bd71256b71da3829`의 run `52080835509` 역시 completed/success 및 `BUILD SUCCESSFUL`.
- 검증은 canonical source 확인, Kotlin 컴파일 및 전체 unit test task다. APK 패키징·실제 Android 기기/에뮬레이터 화면 렌더링은 수행하지 않았다.
- 다음: ACTIVE 21개 전수 특별 발견 매트릭스를 완성한다. 검사별로 질문·태그·점수/지표·영역 연결, 일반/전문 차별화, 반대 신호·저근거·미응답, 그래프와 본문 관계, 안전/비진단 경계를 기록하고 부족한 질문·태그가 있는 경우에만 최소 보완한다.


### 14-89. 2026-12-27 18:20:36 KST — 21개 검사별 독자 질문 설계 및 데이터 충분성 1차 감사

- 작업 묶음: `2026-12-27-active-report-completion-01`.
- 앱 페이지: N/A — ACTIVE 21개 검사 일반·전문 리포트 설계 및 데이터 근거 감사.
- 현재 범위: 21개 검사 × 독자 핵심 질문 3개 설계, 기존 문항 ID·영역 연결, 생성 엔진의 측정/비교 가능 범위 판정.
- 신규 산출물: `docs/REPORT_21_PUBLIC_QUESTIONS.md` — 21개 검사별 고유 질문 63개와 문항 ID·영역·해석 경계, 코드 기반 데이터 충분성 1차 감사.
- 실행 추적: `docs/REPORT_21_EXECUTION_PLAN.md` — 21개 검사 모두 질문 설계 칸 [x], 단계 C 데이터 충분성 감사 [~]. 근거·태그의 검사별 세부 판정, 실제 일반/전문 출력, 그래프·화면, 통합 검증은 미완료.
- 확인한 코드: `OneStageAssessment.kt`, `DraftAssessmentBank.kt`, `DraftAssessmentScoring.kt`, `AssessmentEvidenceTags.kt`, `AssessmentNarrativePlanner.kt`.
- 핵심 발견: Draft 공통 `analyzeCrossDomain()`은 `emptyList()`이므로 서로 다른 domain 간 범용 관계 발견은 현재 생성하지 않는다. 반복 근거 3개 이상인 동일 facet 패턴과, 하나의 facet 안에서 명시 context group별 3개 이상 근거 및 차이 기준을 충족하는 context contrast는 지원한다. NBTI는 네 축 모두에 최소 3개 근거가 있을 때 축 조합/선명도 대비, ADHD는 여섯 실행 영역별 최소 3개 근거일 때 실행 단계 합성, 사이코패시는 네 독립 영역의 비합산 합성을 제공한다. 기존 120/127/128/122/131/134/135 전용 경계는 재사용한다.
- 코드 변경: 없음. 신규 문서와 실행 체크리스트/로그/상태 문서만 갱신했다.
- 기준 코드 HEAD: `b4f0a4b24f21d0cd72c6642878c0d493a34a5078` (당시 확인한 Android APK Build run `51014441178` completed/success; 이 결과를 최신 문서 커밋 CI 성공으로 혼동하지 않는다).
- 최신 문서/로그 커밋: `d1e0b32ae65d5528df81db181807d89746397951`; 해당 SHA의 Theme 2 validation run `52087225731`은 마지막 확인 시 queued이며 미검증이다.
- 제한: 실제 회원 응답 데이터는 사용하지 않았다. 실제 일반·전문 생성 문장 42개 출력의 전수 검수, fixture 회귀, APK 패키징, 실제 Android 화면 렌더링은 미실시.
- NEXT ACTION:
  1. 21개 질문 각각에 대해 실제 질문 ID의 `meaning/metric/polarity/context/safety/resource` 규칙을 매핑하고, 질문 2가 교차 영역 관계를 요구하는 경우 현재 전용 생성 경로가 있는지 판정한다.
  2. 실제 테스트 fixture 또는 명시적 합성 응답으로 검사별 일반·전문 생성 결과를 확인한다. 질문·응답을 되풀이하는 문장, 일반/전문 중복, 근거 부족·반대 신호·미응답에서 과장되는 문장을 기록한다.
  3. 현재 데이터로 답할 수 없는 질문만 context-only 태그 또는 최소 추가 질문 후보로 제안한다. 질문은행 변경 전 사용자 개인 기록·암호화 보관 스냅샷 보호와 회귀 계획을 마련한다.
  4. 실제 문장 검수가 끝난 뒤 벡터 그래프와 카드/본문의 연결, 42개 화면의 모바일 간격·가독성 QA를 이어간다.


### 14-90. 2026-12-27 18:38:22 KST — 21개 리포트 무응답 억제·검사 메타 문구 42개 출력 회귀 검증

- 작업 묶음: `2026-12-27-active-report-completion-01`.
- 앱 페이지: N/A — OneStage/Draft 결과 생성 및 통합 서술 단위 테스트.
- 기준 브랜치: `theme2-current`.
- 발견한 결함: OneStage는 모든 답변 인덱스가 유효하지 않아도 공통 소개·활용 문장이 생성되어, 개인별 분석 근거가 없다는 사실이 분명하지 않았다. Draft는 이미 근거 부족 문장을 제공했으나 이를 18개 전체에서 공통 회귀로 확인하는 검사가 부족했다.
- 코드 변경: `app/src/main/java/com/lovematchai/OneStageAssessment.kt` — NBTI/ADHD/사이코패시의 일반·전문 서술에서 유효 도메인이 없을 때 “응답 근거가 없어 개인별 특성이나 영역 간 차이를 해석할 수 없다”는 안내를 추가했다. 기존 유효 응답 경로는 유지했다.
- 회귀 테스트: `app/src/test/java/com/lovematchai/AssessmentNarrativeStoryIntegrationTest.kt`.
  - `allTwentyOneAssessmentsSuppressPersonalizedFindingsWithoutAnsweredEvidence`: OneStage 3개는 모든 답변을 invalid index(-1)로, Draft 18개는 `SKIPPED_ANSWER`로 구성한다. 측정 도메인이 비어 있고, 개인화 발견·영역 간 비교·세부 패턴 서사가 생성되지 않으며, 일반·전문 모두 근거 부족 안내가 유지되는지 확인한다.
  - `allTwentyOneAssessmentsProduceNonEmptyGeneralAndProfessionalNarrativeCards`에 검사 과정 메타 표현 8종 금지 가드를 추가했다. OneStage 3 + Draft 18의 일반·전문 총 42개 출력에 대해 “앞서 답한 내용”, “선택한 응답”, “질문에서 드러난”, “응답에서 드러난” 등의 표현이 포함되지 않는지 검사한다.
- 변경 커밋: OneStage 무응답 가드 `73e90f536056ddc937b725e8635fd73cea5a1f06`; 개행 이스케이프 교정 `3b430f006c59585118412636df4f415900d82f4f`; 무응답 회귀 테스트 `20a9b7e5f6b520173205720261a91c3264597267`; 42개 메타 문구 가드 `5c0442b61ff8732dcb6b57ac6454f242240f9659`; 최신 로그 커밋 `6ee36d223e75735053ef7fda28863d9a2884a9b5`.
- CI: no-answer test SHA run `52088522454` completed/success; newline-corrected source SHA run `52088625298` completed/success; 42-output meta guard latest HEAD SHA run `52088924825` completed/success. 최신 run에서 canonical source 확인 및 Kotlin compile + 전체 unit test task 성공, 로그 `BUILD SUCCESSFUL in 2m 6s`.
- 제한: CI는 Kotlin 컴파일 및 단위 테스트다. APK 패키징·실제 Android 화면 렌더링·모바일 간격 QA는 수행하지 않았다. 실제 회원 데이터는 사용하지 않았다.
- 다음 단계:
  1. 21개 검사별 부분 미응답·근거 1~2개·반대/상충 신호에서 개인화 발견이 억제되는지 추가 확인한다. 검사별 전용 대비 경로는 기존 최소 근거 기준을 유지한다.
  2. 안전 확인 문항의 우려 없음·우려·미응답이 일반/전문 리포트에서 분리되는지 3상태 회귀를 재검토한다.
  3. 42개 일반·전문 출력의 실제 문장 의미, 일반/전문 추가 정보 가치, 제목-본문 정합성, 응답 문장 재진술 여부를 검사별로 검수한다.
  4. 본문과 벡터 그래프의 축·단위·범례·발견 설명 정합성을 검사별로 연결해 확인하고, 이후 실제 화면 QA를 진행한다.


### 14-91. 2026-12-27 18:44:48 KST — 21개 검사 단일 응답·부분 미응답 발견 억제 회귀 검증

- 작업 묶음: `2026-12-27-active-report-completion-01`.
- 앱 페이지: N/A — OneStage/Draft 일반·전문 리포트 근거량 회귀 테스트.
- 세부 모듈: `AssessmentNarrativeStoryIntegrationTest.oneAnsweredItemDoesNotCreateCrossDomainOrRepeatedPatternDiscoveries`.
- 변경: OneStage 3개 검사에서 첫 문항만 유효 응답으로 남겨 단일 영역만 생성되고 영역 간 비교·반복 발견이 나타나지 않는지 검증한다. Draft 18개는 점수화 가능한 문항 한 개만 응답하고 나머지를 SKIPPED_ANSWER로 두어 답변 누락 안내, 반복 발견 억제, 자원 스토리·전문 분포 프로필 미생성을 확인한다. Draft pattern finding은 사라지는 것이 아니라 기존 계약대로 evidenceCount=1 및 INSUFFICIENT 상태로 보존되는지 검사한다.
- 테스트 수정 이력: 최초 초안은 patternFindings가 빈 목록이어야 한다고 가정해 CI run `52089521636`에서 536 tests 중 1개가 실패했다. 실제 분석 계약은 단일 응답을 INSUFFICIENT finding으로 보존하므로 테스트 기대값을 수정했다. 이는 앱 동작 결함이 아니라 테스트 기대값 오류였다.
- 최종 테스트 커밋: `b984bffb783967c8095743318a6e06959b83527d`; CI run `52089649439` completed/success, Kotlin compile 및 전체 unit test task 성공, `BUILD SUCCESSFUL in 1m 32s`.
- 최신 WORK_LOG 커밋 CI: `52089680138` completed/success.
- 제한: 실제 회원 응답이 아닌 명시적 합성 fixture만 사용했다. APK 패키징·실제 Android 화면 렌더링은 미실시.
- 다음: 동일 facet·meaning·metric에 점수화 근거 2개만 있을 때 LIMITED/INSUFFICIENT 상태가 서술상 반복 발견으로 승격되지 않는지 검사한다. 이어 안전 문항의 우려·미응답 분리, 42개 출력의 문장 의미·그래프 정합성 검수를 진행한다.


### 14-92. 2026-12-27 18:54:25 KST — 21개 검사에서 두 개 응답의 발견 승격 억제 회귀 검증

- 작업 묶음: `2026-12-27-active-report-completion-01`.
- 앱 페이지: N/A — OneStage/Draft 일반·전문 리포트 근거량·반복 패턴 통합 단위 테스트.
- 세부 모듈: `AssessmentNarrativeStoryIntegrationTest.twoResponsesRemainInsufficientForRepeatedOrCrossDomainDiscoveries`.
- 검증: OneStage 3개에서 동일 domain의 두 응답만 남겼을 때 영역 간 비교 및 반복 발견 섹션이 생성되지 않는지 확인했다. Draft 18개는 동일 facet/meaning/metric의 비자원 점수화 응답 2개만 남겨 finding이 INSUFFICIENT/evidenceCount=2로 유지되고, 일반 자원 story 및 전문 분포 프로필이 생성되지 않는지 검사했다. 반복 비자원 facet이 없는 검사도 명시적 제외로 포함해 18개 전체가 검토 또는 제외로 분류되는지 확인했다.
- 테스트 수정 이력: 첫 CI run `52090280543`은 537 tests 중 고정된 15개 대상 수 assertion 하나가 실패했다. 3개 이상의 근거를 요구하는 기존 CORE_PATTERN 검사 수를 2개 근거의 적격 검사 수로 오인한 기대값 문제였다. 15/3 고정 집계를 제거하고 18개 전체의 실제 적격/제외 분류를 확인하도록 수정했다.
- 최종 테스트 커밋: `9b8ced3a2ab12dec967f70acb2f11b7e414eb32b`; CI run `52090721211` completed/success, canonical source 확인·Kotlin compile·전체 unit test task 성공, `BUILD SUCCESSFUL in 2m 5s`.
- 최신 WORK_LOG HEAD CI: `52090757289` completed/success.
- 기존 안전 분기: `DraftAssessmentBankTest.kt`에서 우울감·음주·섭식 안전 문항의 우려 없음/우려 불확실/우려 안내 분리, 미응답·미확정 점수 제외, 맥락 전용 비합산 테스트가 이미 존재함을 재확인했다. 중복 테스트나 안전 로직 변경은 하지 않았다.
- 제한: 합성 fixture와 전체 단위 테스트만 사용했다. 실제 회원 데이터, APK 패키징, Android 화면 QA는 수행하지 않았다.
- 다음: 42개 실제 생성 문장의 검사별 의미·특별 발견·일반/전문 차별성·근거량을 검수하고, 그래프의 metric/축/범례와 본문 설명을 연결한다. 안전 3상태는 기존 테스트를 재사용한다.


### 14-93. 2026-12-27 18:59:19 KST — 21개 출력 검증 현황 재대조 및 최신 문서 HEAD CI 확인

- 앱 페이지: N/A — ACTIVE 21개 리포트 테스트·문서 인덱스 재대조.
- 기준 HEAD: `57e8fdda8df345fcbb59ffb5ba3cac3c7dd4af7a`; 해당 HEAD의 Theme 2 validation run `52091272264` completed/success. canonical source 확인, Kotlin compile 및 전체 unit test task 성공. `BUILD SUCCESSFUL in 1m 41s`.
- 변경 파일 범위 비교: 기준 커밋 `9190c82b771e80bc4467539c6d1cfbdc2445f4bf` 대비 7개 파일만 변경됨 — OneStage source 1, 통합 테스트 1, CURRENT_WORK_STATE/REPORT_21_EXECUTION_PLAN/REPORT_DISCOVERY_MATRIX/RESUME/WORK_LOG 문서 5. 앱 기능 범위를 넓히는 변경은 없다.
- 기존 출력 품질 테스트 재대조: Draft 18개 검사 각각의 route-specific `ReportQualityAndGeneralProfessionalDistinctness` 테스트가 `DraftAssessmentBankTest.kt`에 존재한다. 공유 서사 분석 테스트 `AssessmentNarrativePlannerTest.kt` 26개, 패턴 분석 테스트 `AssessmentPatternAnalyzerTest.kt` 6개, 안전/맥락·미응답 테스트를 재사용한다. OneStage 3개는 `AssessmentNarrativeStoryIntegrationTest.kt`의 21개 전체 일반·전문 출력·응답 변화·무응답·단일/두 응답 회귀로 포함한다.
- 신규 회귀 결과: 무응답 21개 CI run `52088522454` success, 단일 응답 21개 CI run `52089649439` success, 두 응답 21개 CI run `52090721211` success, 42개 출력 메타 표현 8종 가드 CI run `52088924825` success. 최신 문서 HEAD run `52091272264`도 success.
- 주의: 이 테스트 인벤토리는 생성 경로·fixture 품질 가드가 있다는 뜻이지, 42개 문장을 사람이 읽고 의미·문체·특별 발견을 최종 승인했다는 뜻은 아니다. APK 패키징·실제 Android 화면 렌더링·카드 간격 QA도 미실시다.
- 다음: 기존 18개 route-specific 품질 테스트와 3개 OneStage 생성 테스트가 어떤 구체 문장을 주장하는지 대조하고, 42개 출력에서 제목·본문·그래프가 동일한 측정 발견을 설명하는지 문장 단위로 검수한다. 테스트가 이미 충분한 항목은 중복 추가하지 않고, 누락된 측정 조합만 최소 보완한다.


### 14-94. 2026-12-27 19:03:42 KST — OneStage 3개 검사별 실제 서술 테스트 파일 확인

- 앱 페이지: N/A — OneStage 3개 리포트의 검사별 문장·특별 발견 테스트 인벤토리.
- 실제 테스트 파일: `app/src/test/java/com/lovematchai/OneStageNarrativeContextTest.kt` (17 tests).
- NBTI: 네 축 조합과 비합산 원칙, 일반/전문에서 측정 근거와 일상 장면의 역할 분리, 축별 전문 지표 및 대표 유형 경계 검증.
- ADHD: 여섯 실행 단계의 연결과 비서열화, 낮은 신호의 기존 자원 표현, 높은 신호의 실천 지원, 중간 신호의 과장 방지, 동일 영역 3개 응답의 분포/편차 문장 검증.
- 사이코패시: 관계·보상·정서·충동의 독립 측정, 같은 평균에서 분포 폭이 다를 때 문장 차이, 양극화 오판 방지, 행동 선택 언어와 비정체성·비진단 경계 검증.
- 공통: 실제 질문은행에서 3개 결과가 생성되는지, 전문 영역마다 충분한 근거가 있을 때만 분포를 한 번씩 설명하는지, 제목-장면 정합성, 일반/전문 장면 중복 방지, 검사 과정 메타 표현 금지를 확인한다.
- 기준 코드와 CI: 이 테스트 파일은 기준 HEAD `57e8fdda8df345fcbb59ffb5ba3cac3c7dd4af7a`의 전체 테스트에 포함되며 Theme 2 validation run `52091272264` completed/success.
- 판정: OneStage 3개 검사별 문장·발견 회귀 테스트는 이미 구체적으로 존재한다. 같은 테스트를 중복 추가하지 않는다. 남은 작업은 테스트 통과만으로 최종 문장 승인으로 간주하지 않고, 21개 전체 실제 출력의 특별 발견과 그래프-본문 정합성을 읽어 검수하는 것이다.
- 다음: Draft 18개 route quality helper가 보장하는 공통 문장 조건과 각 route별 특별 발견 테스트를 대조한 뒤, 42개 출력 중 검증이 약한 문장 조합만 추가 fixture로 보완한다.


### 14-95. 2026-12-27 19:06:45 KST — 벡터 그래프·소개 카드 회귀 테스트와 매트릭스 근거 참조 재대조

- 앱 페이지: N/A — ACTIVE 21개 리포트 시각화 데이터 계약·검사별 테스트 인벤토리.
- 실제 테스트 파일: app/src/test/java/com/lovematchai/NeonAssessmentDesignTest.kt.
- 확인한 그래프 회귀:
  - everyDraftReportGraphPreservesScoredDomainMetricMeaningAndWeightedMean: Draft 그래프 신호가 실제 domain·metric·meaning·scored weight 및 가중 평균과 일치하는지 확인하고, ordinal/composite route의 mean 기반 신호를 제외한다.
  - oneStageBehaviorDomainsRemainIndependentInProfessionalVisuals: ADHD·사이코패시 영역은 독립 그래프, NBTI는 4축 전용, Draft route 118은 다른 그래프 분류임을 확인한다.
  - nbtiBalancedAxesAreNotForcedIntoATypeLetter: 근거가 중앙에 가까운 축을 대표 유형 글자로 강제하지 않는다.
  - autismDevelopmentalContextAndFunctionalImpactRemainSeparateGraphGroups: 자폐 특성·발달 맥락·현재 기능 영향이 별도 그래프 그룹으로 유지된다.
  - graphContrastCaptionIsSuppressedWhenNarrativeAlreadyComparesTheSameDomains: 본문이 동일 영역 대비를 설명하면 그래프 캡션 중복을 억제한다.
  - 추가로 21개 검사별 artwork key 고유성, 검사 소개 headline/description 및 4개 정보 카드 존재를 검증한다.
- 매트릭스 참조 검증: REPORT_DISCOVERY_MATRIX.md의 테스트·함수 참조 31개를 Draft/OneStage/Planner/Pattern/Graph 테스트 파일과 실제 소스에 대조했다. 18개 route quality 테스트, OneStage 17개 특화 테스트, 그래프·근거·안전·패턴 회귀가 실제 존재한다. emotionSkillGapNarrative는 planner 함수, contextTags는 데이터 필드로 확인했다. 문서에 남은 미확인 테스트 참조는 발견하지 않았다.
- 판정: 그래프의 metric·meaning·weighted mean·축 분리·본문 대비 중복 억제는 자동 회귀 테스트로 보호된다. 다만 이는 Compose/Android 실제 렌더링, 축 라벨의 시각적 가독성, 카드 간격·스크롤·잘림 검증이 아니다.
- 기준 소스/CI: NeonAssessmentDesignTest.kt SHA 159bf499a2a11a1a536cb0dae5fadfb74c70e23c; 전체 테스트는 기준 HEAD 57e8fdda8df345fcbb59ffb5ba3cac3c7dd4af7a의 CI run 52091272264에서 success.
- 다음: 기존 자동 테스트가 보호하는 범위를 중복 구현하지 않는다. 42개 일반·전문 실제 생성 문장을 검사별로 읽어 특별 발견이 충분히 구체적인지, 전문판이 추가 정보 가치를 주는지, 그래프가 본문 설명을 보완하는지 검수한다. 실제 모바일 화면 QA는 별도 미검증 상태로 유지한다.


## 14-96. 2026-12-27 21:12:07 KST — 118/119 순서형 분포 assertion 및 CI 재개 상태

- 공식 저장소/브랜치: `mblur4140-bit/love-match-ai` / `theme2-current`.
- 최신 확인 HEAD: `0161df32c74e6568677a7a4d0f5f7e983dacd241` (WORK_LOG append 커밋). 테스트 소스 수정 커밋: `a7ffadd6c75be7bb92f82bb2361058b8270241e5`.
- 실패 원인 확정: `AssessmentNarrativeStylePolisher`가 `개 응답은`을 최종 문구 `개 지표는`으로 치환하는데, 테스트가 가공 전 문구를 기대했다. domain finding과 report facet 근거 수 차이는 첫 추정이었으며 직접 실패 원인으로 확정되지 않았다.
- 후속 수정: `DraftAssessmentBankTest.responsePatternAnalysisUsesComparableEvidenceAndReportsWithinFacetVariation`에서 profile의 `scoredResponses`로 출력 개수를 정합화하고 최종 문구 `개 지표는`을 검증한다. nullable finding은 `requireNotNull`로 확정해 Kotlin 컴파일 오류를 방지했다. 생산 코드·UI·채점은 변경하지 않았다.
- 검증 이력: run 3856은 최초 assertion 실패, run 3857/3858은 동일 테스트 assertion 실패, run 3859는 `assertNotNull` 이후 nullable 접근으로 unit-test Kotlin compile 실패. 후속 source SHA `a7ffadd6c75be7bb92f82bb2361058b8270241e5`의 run 3862와 latest HEAD `0161df32c74e6568677a7a4d0f5f7e983dacd241`의 run 3863은 마지막 확인 시 `in_progress`; 성공으로 간주하지 않는다.
- APK 패키징·실기기 테스트는 수행하지 않았다.
- 다음 행동: run 3863의 전체 테스트 결과와 해당 assertion을 확인한다. 성공하면 CI/로그 상태를 닫고 ACTIVE 21개 일반·전문 42개 출력의 실제 문장별 특별 발견·근거·중복·제목/본문·그래프 정합성 검수로 돌아간다. 실패하면 해당 CI 로그의 최초 원인만 최소 수정한다.


## 14-97. 2026-12-27 21:13:44 KST — 순서형 분포 회귀 수정 CI 성공

- 공식 브랜치: `theme2-current`.
- 테스트 소스 커밋: `a7ffadd6c75be7bb92f82bb2361058b8270241e5`.
- 검증: Theme 2 validation run `3862` completed/success. canonical source 검증 및 `:app:testDebugUnitTest` 전체 단위 테스트 단계가 모두 success, Gradle `BUILD SUCCESSFUL`을 확인했다. APK 패키징은 하지 않았다.
- 해결: 최종 문장 polisher의 `개 응답은` → `개 지표는` 치환에 맞춰 테스트 기대 문구를 수정했고, nullable finding은 `requireNotNull`로 처리했다. 생산 코드·채점·화면 변경 없음.
- 추가 확인: run `3863`은 SHA `0161df32c74e6568677a7a4d0f5f7e983dacd241`에서 시작된 동일 코드의 검증으로 마지막 확인 시 진행 중. source SHA run 3862는 이미 성공이므로 코드 변경 검증은 통과한 상태이며, 3863 결과는 별도 확인한다.
- 다음 행동: run 3863의 최종 결과 확인 후 WORK_LOG에 닫는다. 이후 21개 검사 일반·전문 42개 출력의 실제 문장 검수로 재개한다. 기존 테스트 인벤토리(OneStage 17개, 공통 서사 통합 57개 annotation, Planner 26개, Pattern 6개, Draft 18개 검사별 품질 테스트)는 재사용하고 중복 테스트를 만들지 않는다.
- 미검증: 실제 Android 화면 렌더링·카드 간격·줄바꿈·그래프 가독성, APK 패키징 및 실기기 QA.


## 14-98. 2026-12-27 21:14:56 KST — 118/119 순서형 분포 회귀 CI 묶음 종료

- 최신 확인 브랜치 HEAD 직전 코드 기준: `a7ffadd6c75be7bb92f82bb2361058b8270241e5`; 최신 문서/로그 HEAD는 별도 live 조회한다.
- Theme 2 validation run `3862` (source SHA a7ffadd) completed/success, run `3863` (SHA `0161df32c74e6568677a7a4d0f5f7e983dacd241`) completed/success. 두 run 모두 canonical source 확인과 `:app:testDebugUnitTest` success.
- 118/119 순서형 분포 테스트는 최종 polisher가 `개 응답은`을 `개 지표는`으로 변환하는 실제 사용자 노출 문구에 맞춰 assertion을 수정했다. nullable fixture 접근은 `requireNotNull`로 처리했다. 생산 코드·점수·화면은 변경하지 않았다.
- 이전 실패 run 3856–3859는 원인 추적 및 수정 이력으로 보존한다. 최종 검증은 성공했으므로 해당 단위 테스트 차단은 해제한다.
- 다음 작업: ACTIVE 21개 일반·전문 42개 출력의 실제 문장 검수. 우선 검사별 제목-본문 정합성, 특별 발견의 구체성, 전문판의 추가 정보 가치, 응답 근거·측정 단위·안전 경계, 본문-그래프 중복/보완 관계를 문장 단위로 점검한다. 기존 테스트는 재사용하고 자동 테스트 통과를 사람의 문장 승인으로 간주하지 않는다.
- 미검증: Android 실제 렌더링·카드 간격·줄바꿈·그래프 가독성, APK 패키징·실기기 QA.


## 14-99. 2026-12-27 21:50:08 KST — ACTIVE 21개 리포트 42개 생성 문장 1차 감사 및 재개 상태

- 공식 저장소/브랜치: `mblur4140-bit/love-match-ai` / `theme2-current`.
- 작업 묶음: `2026-12-27-active-report-completion-01`; ACTIVE 21개(OneStage 114–116 3개 + Draft 118–135 18개) 일반·전문 42개 실제 생성 텍스트 검수.
- 42개 텍스트 확보: CI run 3903 (`52109921778`), 코드 HEAD `107c5a799cc5eebe651371502fba846e8f306b9b`, 544 tests completed / success. 감사용 출력은 CI 로그에서 추출했다. 감사용 `ReportTextAuditDumpTest.kt`와 Gradle stdout 임시 설정은 출력 확보 후 제거됐다(비교 107c5a7...87ec423에서 삭제 확인). 감사용 테스트/설정은 현재 브랜치에 남아 있지 않다.
- 첫 문장 감사에서 수정한 재현 결함: (1) NBTI 네 축 조합에서 `방식가/시선가` 조사 결합 및 이중 의미, (2) ADHD 실행 단계의 `범위 입니다` 및 단계 연결 문장, (3) 최종 문장 polisher의 `점수화 근거이` 한국어 주격 조사 오류, (4) 제한 근거 PERSONAL_RESOURCE 문구가 높은/중간 측정값과 모순처럼 읽히는 문제. 각 변경에 회귀 테스트를 추가하거나 기존 assertion을 정합화했다.
- 제한 근거 자원 해석: 일반판은 해당 장면에 한정해 읽고 다른 상황으로 일반화하지 않는다는 문장, 전문판은 세부 주제의 근거만으로 다른 상황에 일반화할 수 없다는 문장으로 분리했다. 점수·문항·facet·metric·meaning은 변경하지 않았다.
- 실제 생성 결과에서 관찰한 구조: 119 불안, 120 강박, 121 사회불안, 122 애착, 123 자존감, 125 번아웃, 126 수면, 129 공황은 검사 내부에서 동일 metric/meaning/timeframe 기반 대비가 생성됐다. 123/124/133/134는 자원 기반 적용 장면과 근거/경계 서술이 포함된다. 131 양극성은 발생·지속·시간 관계를 점수와 분리한다. 135 자폐는 중립적 특성·발달 맥락·기능 영향을 분리한다.
- 비교가 생성되지 않은 route 127/128 등은 해당 감사 fixture의 동점/비교 조건 미충족으로 억제된 결과인지 실제 응답에서 부족한 데이터인지 구분해야 한다. 서로 다른 quantity/frequency/occurrence count/impact 척도를 임의로 비교하지 않는다. 모든 검사에서 특별 발견이 반드시 강제 생성돼야 한다고 판단하지 말고, 데이터가 실제로 구분을 뒷받침할 때만 표시한다.
- 검증 이력: run 3903 (`52109921778`) success; run 3904 (`52109968340`) success; run 3916 (`52110683494`) success. run 3917 (`52110715139`)은 마지막 확인 시 in_progress. run 3911은 ADHD assertion이 NBTI 테스트 함수에 잘못 배치된 테스트 실패였고, 해당 assertion을 ADHD 테스트로 이동했다. 후속 run 3916 success로 코드·테스트 수정 검증.
- 최신 문서 변경: `docs/REPORT_21_EXECUTION_PLAN.md`에서 42개 출력 수집과 1차 문장 감사 진행 상태를 갱신했다. 이 파일과 `RESUME.md`의 최신 live pointer는 다음 단계에서 함께 정합화한다.
- 현재 남은 일: 21개 검사별 42개 문장을 차례로 검토해 특별 발견의 구체성·일반/전문 정보 가치·문장 반복/모순·근거 수·안전 경계를 판정한다. 이어 벡터 그래프의 metric·축·범례·본문 설명 정합성을 검사별로 검토한다. Android 실제 화면 카드/그래프/줄바꿈 QA는 별도 미검증이다.
- 금지/제약: APK 패키징 금지. 질문·선택지·점수 체계는 결함 근거 없이 변경하지 않는다. 실제 회원 데이터가 아닌 합성 fixture 결과만으로 개인별 결과 품질이 완결됐다고 주장하지 않는다.
- 기준 HEAD: `9c434b8dcbce926ba3bfd502c767fd3678161d38`.


## 14-99. 2026-12-27 21:53:56 KST — ACTIVE 21개 검사 42개 대표 본문 1차 감사 및 수정 상태

- 작업 묶음: `2026-12-27-active-report-completion-01`; 공식 저장소/브랜치 `mblur4140-bit/love-match-ai` / `theme2-current`.
- 기준 확인 HEAD: `3a27f3175b4a33c2d8275dbf48c068d7c8ee77e1`. Theme 2 validation run `3918` / run ID `52111035148` / SHA `9c434b8dcbce926ba3bfd502c767fd3678161d38`: completed/success. Canonical source 확인 및 `:app:testDebugUnitTest` 성공. APK 패키징 없음.
- 실제 텍스트 근거: 임시 `ReportTextAuditDumpTest`로 OneStage 3개 + Draft 18개에서 일반·전문 각각 1개씩, 총 42개 본문을 실제 생성 경로로 수집했다. 감사 run `3883` / ID `52108327379` / SHA `e8914cad000c0c5279a7953b18609e60fd9e4a2d` completed/success. 입력은 대표 합성 fixture이며 실제 회원/개인 데이터가 아니고 모든 가능한 응답 조합을 뜻하지 않는다. 수집 후 임시 테스트 파일과 Gradle stdout 설정을 제거했다.
- 1차 품질 판정: NBTI·ADHD의 조합/실행 단계 설명은 유의미하나 조사·문장 연결 오류가 있었고 수정했다. Draft에서는 동일 척도 내 빈도·영향·양·지속시간·발생 횟수의 분리와 context-only/safety 경계가 다수 유지된다. 자존감(123), 감정 표현(133), 공감(134)은 상대적으로 구체적인 자원·단계 간격·실생활 적용 발견을 제공한다.
- 재현 결함 및 수정: (1) route 124 스트레스에서 부담 facet만 높을 때 일상 기능 영향까지 함께 높다고 서술하던 matcher/composer 문구를 실제 contrast facet에 따라 분기하고 회귀 테스트 추가, (2) route 134 공감의 PERSONAL_RESOURCE 저근거 안내가 자원 수준과 일반화 근거를 혼동하던 문구를 해당 장면에 한정된 근거로 명료화하고 회귀 테스트 보강, (3) NBTI(114) 네 축 결합의 조사/동사 연결과 ADHD(115) 실행 단계 문장을 자연스럽게 수정하고 회귀 가드 추가, (4) route 122/129/133 전문 문장에 노출된 `점수화 근거이`를 공통 polisher에서 `점수화 근거가`로 바로잡고 raw planner·최종 report 계층별 테스트 보강.
- CI 실패 이력: run 3890/3896은 ADHD Kotlin interpolation에서 조사·어미가 변수명으로 흡수된 compile 오류; `${startStage}` 등 중괄호 처리. run 3898은 raw planner 단계에서 최종 polisher 문구를 기대한 잘못 배치된 assertion; polisher 직접 테스트와 최종 Draft report 테스트로 계층을 분리. run 3909/3915는 ADHD assertion이 NBTI 테스트 함수에 잘못 배치된 문제; 해당 assertion을 ADHD 테스트로 이동. 최신 run 3918은 성공.
- 남은 주요 결함 후보: 118–132 및 135 다수에서 전문판의 영역별 본문이 일반판과 같은 `storyScene + storyLevel` 문장을 그대로 반복한다. 전문판의 측정 구조/분포 설명은 추가되지만, 각 영역의 개인화 서술이 새로운 정보로 바뀌지 않는 경우가 많다. 이는 단순 길이 문제가 아니라 정보 역할 중복이다. 다음 묶음에서 `DraftAssessmentScoring.domainNarrative(professional = true)` 경로를 재설계해 근거량·척도·분포·예외를 활용한 고유 정보로 대체하고, 18개 Draft 전체에서 일반 문단 verbatim 재사용이 억제되는지 테스트한다.
- 추가 미완료: 21개별 특별 발견 후보와 기존 문항/태그의 충분성 판정, 상충·저근거·미응답 fixture의 검사별 의미 검토, 42개 카드·벡터 그래프의 실제 Android 화면 QA. 그래프 데이터 계약/metric·meaning/축 분리/본문 캡션 중복 억제의 기존 테스트는 있으나 실제 렌더링은 확인하지 않았다.
- 범위 제외: 질문·선택지·점수·metric·meaning 변경 없음. 새 질문/태그 추가 없음. 비리포트 기능 변경 없음. APK 빌드/실기기 테스트 없음.
- 다음 행동: 전문판 반복 제거를 최우선으로 설계·수정하고, 실제 출력에서 일반/전문 정보 차별성 회귀 테스트 후 21개 검사별 발견·근거·질문/태그 필요성 매트릭스를 완료한다.


## 14-100. 2026-12-27 22:19:08 KST — ACTIVE 21개 리포트 전문판 정보 역할 분리 및 CI 재검증

- 공식 저장소/브랜치: `mblur4140-bit/love-match-ai` / `theme2-current`.
- 기준 HEAD: `625a9eea844f32d92e62b20382bba6d5c2963407`.
- 작업 묶음: `2026-12-27-active-report-completion-01`; ACTIVE 21개(OneStage 114–116 + Draft 118–135) 일반·전문 리포트.
- 42개 본문 감사에서 확인한 공통 문제: Draft 전문판의 충분한 근거 facet이 일반판과 동일한 `storyScene + storyLevel`을 그대로 반복하고, 뒤에 분포 설명만 추가하는 경우가 많았다. 이 구조는 전문판의 정보 역할이 일반판과 겹친다.
- 생산 코드 변경: `DraftAssessmentScoring.domainNarrative(professional=true)`의 충분한 근거 경로를 `professionalDomainEvidenceSummary`로 분리했다. 일반판은 기존 생활 장면·해석 서술을 유지한다. 전문판은 같은 storyLevel 문장을 재사용하지 않고 metric/meaning별 점수화 근거 수/전체 수와 중앙 응답 범주(순서형) 또는 평균(비순서형), 해석 경계를 제공한다. 자원 활용 빈도·자원 설명 동의·특성/패턴 빈도·특성/패턴 동의의 metric label과 boundary를 세분화했다. 전문판에도 해당 장면 맥락은 유지한다.
- 저근거 처리: 1~2개 근거 facet은 장면별 제한 근거 안내를 유지하고, 미점수화 항목 수를 계속 명시한다. 중복되는 일반 caveat는 제거했다. 증상·자원·패턴의 의미별 해석 경계를 유지하며, 순서형 범주는 평균 대신 중앙 범주를 사용한다.
- 문장 품질 후속: 음주 생활 차질의 '보고됐어요'를 '나타났어요'로 수정하고, 전문 행동 경험 metric의 '자기보고된'을 '행동 경험의 정도'로 정리했다. BIP 기간 facet 회귀 테스트는 해당 metric의 순서형 중앙 범주 한계를 검증한다.
- 관련 생산 커밋: `51f57b3c349fabb57f0f2a211d06023cfdffb98c`, `d3bc512b3a07eb67192ebcf53a6d0c53a529d6c4`, `fa28f42e32b0a62d9a8648b8ce27f8c668186fb0`, `f3697090ef1d7757803a624eddd035a74e207dae`, `97e46c9eda6bf3d80222e4f7900b0f86d303244b`, `6564f78bfbb1787a19f6482a090583c9445fb889`.
- 관련 테스트 커밋: `d4020fbd6b7f0edcfb03675b18e649cfe448b5c8`, `c6b075a139c6d3578d2371c6b118fb9df7b53262`, `bb41fb1717bd248848baedf559a164cab2728e05`, `b66f2ac380d9392d76c2b1108309c7f49f3ce89c`, `2a427738f6e34ecedd87e42925e3f94fdafd9a04`, `f145c05bab990ac8a65559082f8d3e02e88d3a4f`, `83ca5476787fa2e27f67a2f070d7e52fe8c87739`.
- 검증 이력: run 3946 (`52113281736`) 후속 수정 전 547개 중 2개 실패; run 3951 (`52113888130`)은 547개 중 1개 실패로, 공감 불편 facet 테스트가 symptom 저근거 문구 대신 ordinal 경계 문구를 잘못 기대한 assertion 오류였다. assertion을 symptom-specific 문구로 복구한 commit `83ca547`의 run 3953 (`52114304701`)이 최신 코드 검증이다. 이 문서 갱신으로 인한 추가 CI도 생성되므로 최종 HEAD run을 확인해야 한다.
- 현재 남은 일: run 3953 및 최신 HEAD CI 완료/로그 확인. 전문판 refactor 이후 42개 전문 출력은 재수집하지 않았으므로, 기존 42개 감사 출력은 최초 구조 진단 근거로만 취급하고, 신규 전문판은 18개 Draft 전수 테스트 및 이후 실제 텍스트 검수로 확인한다. 21개 검사별 특별 발견의 구체성/질문·태그 충분성 판정도 계속한다.
- 그래프: 기존 `NeonReportVisuals`의 ordinal routes는 `ordinalSignal` 중앙 범주를 사용하고 ADHD/사이코패시만 동일 0~4 축의 `reportResponseSignals`를 사용한다. metric/meaning group 분리 및 본문 대비 중복 캡션 억제 테스트가 있다. 신규 전문 요약의 중앙 범주/평균과 그래프 signal 정합성은 소스 계약·자동 테스트를 추가 확인하되, 실제 Android 렌더링은 미검증이다.
- 금지/제약: APK 패키징 금지. 질문·선택지·점수·metric·meaning은 결함 근거 없이 변경하지 않는다. 대표 fixture는 합성 데이터이며 실제 회원 결과의 품질 승인으로 간주하지 않는다.


## 14-101. 2026-12-27 23:13:44 KST — 검사별 도입 목소리 1차 반영 및 다섯 문장력 기준 작업 착수

- 공식 저장소/브랜치: `mblur4140-bit/love-match-ai` / `theme2-current`.
- 시작 기준 HEAD: `0fd5de18ff42c3b53fabffcd363337de8e927a30`; 현재 상태 문서 갱신 직전 HEAD: `a0477538b9125e0d2601053145107f2a42b73159`.
- 작업 묶음: `2026-12-27-active-report-completion-01`; ACTIVE 21개(OneStage 3 + Draft 18) 일반·전문 리포트 완결이 최우선이다.
- 사용자 추가 요구: 첫 문장 반복, 점수→의미→주의사항 고정 전개, 문장 길이·호흡 단조로움, 추상 용어 위주/구체적 장면 부족, 검사별 목소리 부족을 21개 리포트의 독립 품질 기준으로 적용한다.
- 규칙 확인: `AI_WORK_RULES.md`, `PROJECT_RULES.md`, `docs/PROJECT_RULES.md`, `docs/MENU_USAGE_STATUS.md`, `docs/MASTER_WORK_PLAN.md`, `docs/APP_PAGE_MODULE_MAP.md`, `docs/RESUME.md`, `docs/WORK_LOG.md`를 확인했다. ACTIVE 범위는 검사 허브 및 21개 검사 상세·질문·일반/전문 리포트(114–116, 118–135), 내 리포트(11)다. APK 패키징은 사용자 최종 요청 전 금지다.
- 수정 내용: `DraftAssessmentScoring.kt`에 Draft 18개 각 검사별 일반판 생활 장면 도입 제목과 전문판 측정 해석 도입 제목을 각각 고유하게 연결했다. 기존 읽기 프레임의 본문·측정 경계·점수·질문·응답·metric·meaning·안전 분기는 유지했다.
- 회귀 테스트: `DraftAssessmentBankTest`에 일반/전문 각 18개 고유 도입 제목 테스트를 추가하고, 기존 검사군 테스트의 전문 제목 기대값을 route별 제목으로 바꿨다. 자폐 발달 저근거 문구 및 `AssessmentEvidenceTagsTest`의 독자용 부제 기대값도 실제 생성 규칙에 맞게 정합화했다.
- 품질 계획: `docs/REPORT_21_EXECUTION_PLAN.md` 단계 D에 다섯 기준(도입 다양성, 해석 전개 다양성, 문장 호흡, 비유·구체성, 검사별 목소리)과 42개 출력 사람 검수 완료 조건을 추가했다.
- 검증 이력: 최초 구현 run `52119696396`은 Kotlin escape 컴파일 실패. 후속 run `52119764853`, `52119814680`, `52120075683`, `52120124373`, `52120364602`는 기존 테스트의 고정 제목/부제 기대값 오류였다. 수정 후 코드·테스트 SHA `29d39238c9b7b2b873c6567a35c6afbcb743b9f4` run `52120446484` completed/success. 직전 로그 HEAD `cdd8cdc0d0fee28077cce9dff316012d36f323d5` run `52120476598` (#4014) completed/success; canonical source 확인 및 `:app:testDebugUnitTest` 성공. APK 패키징 없음.
- 현재 확인 HEAD: `a0477538b9125e0d2601053145107f2a42b73159`; 이 HEAD의 CI는 상태 문서 갱신과 후속 로그 반영 후 다시 확인한다.
- 완료로 간주하지 않는 항목: 도입 제목 자동 고유성만 검증됐다. 실제 42개 본문의 첫 문장/문단 구조, 문장 길이 분포, 문장 호흡, 구체적 일상 장면, 검사별 어조 및 전문판 정보 가치에 대한 사람 검수는 미완료다. OneStage 3개도 이번 Draft 도입 제목 변경 범위에 포함되지 않았다.
- NEXT ACTION: (1) 현재 HEAD CI 확인, (2) 21개 일반·전문 42개 본문을 실제 생성 경로로 다시 수집, (3) 검사별 첫 문장·문단 시작·문장 길이·비유/일상 장면·해석 전개 반복을 비교, (4) 근거가 확인된 문장만 최소 수정하고 회귀 테스트 추가, (5) 3개 독립 작업 단위마다 통합 테스트/CI/log 확인. 일반/전문 차별성과 기존 안전·측정 경계는 유지한다.
- 미검증: Android 화면 렌더링, 카드/그래프 시각적 호흡·줄바꿈·가독성, 실기기 QA, APK 패키징.


### 14-102. 2026-12-28 00:35:09 KST — 검사별 도입 문장 구조 다양화 및 전문 장면 반복 완화

- 공식 저장소/브랜치: `mblur4140-bit/love-match-ai` / `theme2-current`.
- 작업 묶음: `2026-12-27-active-report-completion-01`; ACTIVE 21개 일반·전문 42개 리포트의 문장력 완결이 최우선이다.
- 시작 기준 스냅샷: `182c4cb7976e3dab9776a5c7f8845360c4cb20a8`; 그 시점의 마지막 코드 검증 run 4014 / `52120476598` completed/success. 당시 도입 제목 고유화는 반영됐지만 문장 구조와 본문 전개 사람 검수는 미완료였다.
- Draft 전문 영역 장면 도입에서 확인한 반복: `professionalStoryScene`이 “때는,”으로 끝나는 52개 facet 장면을 동일한 “때의 경험을 살펴봅니다” 구조로 변환하고 있었다. 질문은행의 고유 facet 77개 중 실제 해당 장면은 52개이며, 이 중 hash variant 분포는 14/18/6/14다.
- 수정: `DraftAssessmentScoring.kt`의 전문 장면 도입을 facet 이름 기반의 안정적 4개 문장 구조(경험을 영역별로 구분 / 반응 확인 / 특징 정리 / 생활에 남는 양상)로 분산했다. 랜덤이 아닌 Kotlin String.hashCode 기반이라 동일 facet의 보관·재열람 문장이 바뀌지 않는다. 점수·문항·metric·meaning·안전 분기는 변경하지 않았다.
- 회귀 테스트: `DraftAssessmentBankTest.professionalDraftSceneOpeningsUseDistinctSentenceStructures`가 Draft 18개 질문은행의 고유 facet 전체를 확인해 최소 3종 구조가 존재하고 기존 단일 종결형이 남지 않는지 검증한다. 기존 route 119/120 및 EMPATHY 장면 기대값도 실제 facet 이름의 variant에 맞춘다.
- 일반 도입 구조 감사: route 123–126/128의 첫 문장이 “X는 Y만으로 설명되지 않는다/결정되지 않는다”는 동일한 부정 교정형으로 반복됐다. 이를 자기 대우·외부 평가 장면(route123), 같은 부담 속 조정 여지·회복 자원 대비(route124), 회복되지 않는 날의 역할 거리·집중 변화(route125), 밤/기상 후/낮 시간대(route126), 몸·마음·환경이 만나는 식사 장면(route128)으로 각각 재작성했다. 점수·질문·측정 의미는 변경하지 않았다.
- 정적 비교: 현재 18개 Draft 일반 읽기 프레임의 첫 문장은 18/18 고유하다. 위 5개 부정 교정형 도입은 제거됐다. 이 비교는 도입 프레임에 한정되며 42개 전체 본문의 최종 사람 검수는 아니다.
- CI 이력: 전문 장면 변경 초기 SHA `da15582e2c4c1bd5b800f2b4012f32d25edc1f41`의 run 4080 / `52130203731`은 555 tests 중 4건 실패로 종료됐다. 실패는 NBTI/EMPATHY의 이전 장면 기대값 2건과 route119 전문 장면의 facet hash variant 기대값 2건이었다. NBTI/EMPATHY는 생성기 현행 문장과 테스트가 어긋난 오래된 assertion으로, route119는 축약 facet명이 아니라 실제 `걱정의 확장과 지속` 전체 이름의 hash variant를 테스트가 잘못 가정한 문제였다. 생산 점수·태그 로직 실패로 해석하지 않는다.
- 후속 테스트 기대값 수정: `AssessmentEvidenceTagsTest.kt`의 NBTI 장면, `AssessmentNarrativeStoryIntegrationTest.kt`의 EMPATHY 전문 장면, `DraftAssessmentBankTest.kt`의 route119 장면 2건을 실제 생성 문장과 일치시켰다. route123–126/128 새 도입 focus도 검사별 테스트에 반영했다.
- 최신 코드/테스트 SHA: `b42e12b74435b5b17aea85d40eeb192c37bf4312`; Theme 2 validation run 4090 / `52130869326` completed/success. canonical source 검증 및 `:app:testDebugUnitTest` 성공, Gradle `BUILD SUCCESSFUL in 1m 36s`. APK 패키징 없음. 현재 문서 HEAD `79887a31c0846d2d68237c4b331a13726a62912c`의 run 4097 / `52131315914`는 in_progress이며 별도 확인 대상이다.
- 다음 행동: 코드·테스트 SHA b42e12b의 run 4090은 성공했다. 현재 문서 HEAD 79887a3의 run 4097 결과를 확인하되, 코드 검증 기준은 run 4090의 성공 SHA를 명시적으로 유지한다. 이후 18개 전문 장면의 새 구조와 5개 일반 도입의 실제 문장을 재검토하고, 21개 일반·전문 42개 본문 전체에서 두 번째 문장 이후의 해석 전개·문장 길이·구체 장면·전문 추가 정보 가치를 비교한다. 특히 “지표 설명→의미→주의사항” 고정 전개와 “나누어 살펴봐요” 종결 반복을 찾는다.
- 제한: 실제 회원 응답이 아닌 합성 fixture 및 소스/테스트 대조만 사용했다. APK 패키징·Android 화면 렌더링·실기기 QA는 수행하지 않았다.

### 14-103. 2026-12-28 01:41:55 KST — 다섯 문장력 우려 재확인 및 Draft 본문 전개 개선

- 작업 묶음: `2026-12-27-active-report-completion-01`; 공식 브랜치 `theme2-current`. 사용자는 첫 문장 반복, 해석 반복, 문장 호흡, 구체적 장면, 검사별 목소리 부족을 다시 명시했다. ACTIVE 21개 일반/전문 리포트 완결 전 비리포트 작업은 보류한다.
- 재개 기준 live HEAD `6efe92ca42606d8495aad7fa6dd2b81795f998b2`의 Theme 2 validation #4152 / `52137387706` 및 직전 보간 수정 SHA `b3cb82050b22670d63ae6af4abe2077f443e0908`의 #4151 / `52137351974` completed/success. #4152의 canonical source 확인 및 단위 테스트 단계 성공 확인. 이전 #4149 컴파일 실패는 조사 보간 수정 이후 해소되었다.
- Draft 18개 일반 읽기 프레임의 두 번째 문장 이후를 주제별 생활 장면, 짧은 강조 문장, 차이의 의미와 시간 흐름으로 재작성했다. "나누어 살펴봐요/나누어 이해해요" 반복 종결 제거. 기존 측정·비진단·안전 경계 유지.
- 전문판의 동일 측정 경계 문장 반복을 보고서 단위로 제거했다. 첫 등장에 경계를 표시하며 서로 다른 경계 및 모든 영역별 수치·근거 수는 유지한다. 측정 요약의 "응답을 보면/값을 종합하면" 메타 도입을 직접 수치 설명으로 교체했다.
- 감정 표현(133) 일반판에 실제 4개 facet(알아차림, 이름 붙이기, 타인에게 표현, 표현 조절)의 5단계 고유 문장 20개를 추가했다. EMO 문항, PERSONAL_RESOURCE/AGREEMENT, 3개 이상 점수화, 75% 이상 근거, 값 범위 1 이하 조건에서만 사용한다. 상충·저근거는 기존 해석과 경계 유지. 자기평가를 객관적으로 관찰된 능력으로 단정하지 않는다.
- 코드/테스트 커밋 `999abe3ba1f564387db4fe5b1808678329cf938c`: `DraftAssessmentScoring.kt`, `DraftAssessmentBankTest.kt`. 실제 생성 프레임 18개 검사, 전문 빈도 경계 1회/모든 영역 수치 보존, 감정 표현 4 facet의 고·저·상충 fixture를 검증하는 회귀 테스트 3개 추가. #4153 / `52139352320` 마지막 확인 시 queued; 성공으로 간주하지 않는다.
- NEXT ACTION: #4153 및 최종 문서 HEAD CI 상태 확인. 실패 시 실제 assertion/컴파일 원인을 수정한다. 이어 42개 일반·전문 대표 출력을 최신 생성 경로로 재수집하고, 관계/성격/정서/행동/발달의 각 목소리와 본문 중복·문장 호흡을 직접 대조한다. 일반 facet의 고정 템플릿이 남은 검사부터 충분한 근거에서만 검사 고유 서술로 교체한다. OneStage 3종도 별도로 검수한다.
- 미검증: 최신 소스 CI 완료 전, 42개 전체 사람 검수·다양한 응답 조합 및 그래프/Android 렌더링 최종 QA 미완료. 질문·선택지·점수·안전 안내·저장 스냅샷·APK 및 HOLD/RETIRED 메뉴는 변경하지 않았다.

### 14-104. 2026-12-28 01:45:22 KST — CI #4153의 2건 정합화

- #4153 / 52139352320, source SHA `999abe3ba1f564387db4fe5b1808678329cf938c`: completed/failure. Kotlin compile 통과, 561 tests 중 2건 실패. `autismOverviewSeparatesNeutralTraitsFromFunctionalImpact`는 일반 읽기 프레임의 기존 중립 특성/생활 영향/발달 시기 구분 표현 누락, `actualUniformMidpointAnswersDoNotInventSituationalDifferences`는 신규 EMO 4 facet의 중간 수준 고유 서술 대신 이전 공통 `storyLevel` 한 문장을 기대한 assertion이었다.
- 자폐 프레임에 중립 특성, 실제 생활 영향 구분, 발달 시기를 직접 밝혀 원래 경계 검증을 보존했다. EMO 균일 중간값의 4개 영역별 정확한 고유 문장을 기존 테스트에서 확인하도록 분기했다. 다른 검사·전문판 미반복·수치 근거 검증은 변경하지 않았다.
- 코드/테스트 수정 SHA `9b1ce9a89df9703a32e54cdba36a62a9dc2706f5`; #4155 / 52139785245 queued. 새로 추가한 세 테스트는 #4153 실패 목록에 없어 통과했고, 전체 CI는 실패인 상태였다. 최신 수정 SHA와 문서 HEAD 검증을 별도로 확인한다.
- NEXT ACTION: #4155 최신 CI → 42개 실제 대표 출력 전체 재수집/검수, OneStage 도입 목소리 및 상황 차이 추정의 근거 확인. 질문·채점·안전·과거 데이터·APK는 변경하지 않음.

### 14-105. 2026-12-28 01:48:35 KST — OneStage 3종 독립 목소리와 전문 서술의 근거 범위 개선

- 이전 Draft 수정 SHA `9b1ce9a89df9703a32e54cdba36a62a9dc2706f5` (자폐 특성과 기능 영향 구분 보존, EMO 중간값 검증 보강) #4155 / 52139785245 completed/success. 문서 HEAD #4156 / 52139921068은 마지막 확인 시 in_progress. #4153의 2개 실패를 최신 수정 코드에서 해소했다.
- OneStage 114/115/116 일반·전문 본문의 도입을 성격 선호의 조합, 실행 과정의 시간 흐름, 관계와 행동 판단의 관점에 맞게 각각 재작성했다. NBTI 대표 유형/축 조합이 먼저 표시되는 기존 경로를 유지했다. 전문판은 점수의 해석 경계를 해당 검사에 맞게 직접 설명한다.
- 전문 영역 경로의 `livedDetail`은 단순히 영역 점수 범위가 넓다는 이유만으로 서로 다른 상황의 부담이나 선택 차이를 서술했다. 실제 상황 대비 근거가 없는 경우까지 구체 맥락 차이를 추정하는 문장을 제거했다. 실제 측정 분포 및 planner의 근거 있는 맥락 대비는 유지한다.
- 변경 경로: `app/src/main/java/com/lovematchai/OneStageAssessment.kt`, `app/src/test/java/com/lovematchai/OneStageNarrativeContextTest.kt`. 3개 은행의 실제 일반/전문 고유 도입 검증과 ADHD/psychopathy 인위적 분산 fixture의 무근거 맥락 추정 방지 회귀 2개를 추가했다. 질문, 채점, 그래프, 안전, 저장 데이터 변경 없음.
- 코드/테스트 SHA `863d859dc983b50bfae715db43d69017fefbec62`; #4157 / 52140174231 queued. 최신 42개 출력 전체 직접 검수 완료로 표시하지 않는다.
- NEXT ACTION: #4157 및 최종 문서 HEAD CI 확인 → 실제 생성 경로 21개 일반·전문 최신 42개 대표 본문 재수집 → 검사별 문단 흐름·호흡·구체성·발견·전문판 역할 확인. Draft EMO 이외의 일반 facet 목소리와 전문 근거 연결을 계속 고도화한다. Android 그래프 렌더링/실기기/APK는 별도 미검증.

### 14-106. 2026-12-28 01:51:38 KST — OneStage 전문 도입 생활 장면 회귀 정합화

- #4157 / 52140174231 (source SHA `863d859dc983b50bfae715db43d69017fefbec62`) completed/failure. Kotlin compile 통과, 563 tests 중 1건 실패: `AssessmentEvidenceTagsTest.reportNarrativesUseEverydayScenesAndSelectedEvidence` 846행에서 OneStage 전문판의 생활 장면 표지가 누락된 것을 검증했다. 신규 2개 테스트는 실패 목록에 없었다.
- NBTI(혼자/여럿이 생각을 정리하는 맥락), ADHD(일을 시작하거나 이어 가는 장면), 사이코패스 성향(의견이 엇갈리는 장면에서 판단과 정서 반응 구별)의 전문 도입에 명시적 생활 장면 예시를 추가했다. 이는 측정 개념의 예시일 뿐 개인이 그 상황에서 다르게 행동한다는 결론을 내리지 않는다. 무근거 livedDetail 복구 없음, 기존 테스트 변경/약화 없음.
- `app/src/main/java/com/lovematchai/OneStageAssessment.kt` 수정 SHA `a5ec9a46a2ab8f34d2102c0f5b7d2dd8958165aa`; #4159 / 52140559077 queued. 현재 SHA CI 완료 검증 대기.
- NEXT ACTION: 해당 소스+최종 문서 HEAD CI 재확인 → 42개 실제 대표 출력 전체 재수집/사람 검수 및 미완료 facet 목소리 계속 개선. 질문·점수·안전·저장·APK 변경 없음.

### 14-107. 2026-12-28 01:54:41 KST — ACTIVE 리포트 다섯 문장력 기준 소스 검증 통과

- 최신 코드 SHA `a5ec9a46a2ab8f34d2102c0f5b7d2dd8958165aa`, Theme 2 validation #4159 / `52140559077` completed/success: canonical source 및 Gradle `:app:testDebugUnitTest` success; job log `BUILD SUCCESSFUL in 2m 16s`. 이전 #4157의 전문 생활 장면 표지 회귀 해소. Draft 수정 #4155 및 그 문서 #4156도 success 확인.
- 마지막 확인 문서 HEAD `e29fb09b61ab11bc061bd34ed10592011dba5d11`, #4160 / `52140682063` in_progress. 본 상태 문서 갱신 다음 HEAD는 별도 확인. 소스 검증과 문서 SHA의 CI 상태를 구별한다.
- 이번 묶음 총 변경 범위: Draft 18개 일반 도입 후속 문장, 전문 경계 중복·메타 서술, EMO 4 facet×5단계 고유 서술, OneStage 3종 일반/전문 주제별 도입 및 상황차이 무근거 추정 제거, 약화 없는 5개 신규 회귀 테스트. 질문·채점·태그·기존 기록·그래프 디자인·HOLD/RETIRED 변경 없음. WORK_LOG 이전 전체 내용 유지 확인.
- NEXT ACTION: live HEAD CI를 확인한 뒤 최신 21개 검사별 일반·전문 42개 실제 대표 본문을 생성 경로로 재수집해 첫 문장, 전개, 호흡, 구체 장면, 주제별 목소리 및 전문판 추가 가치를 전수 직접 검수한다. 특히 122 애착·123 자존감·134 공감 및 민감 검사별 facet 고유 목소리를 비교하고 근거가 충분할 때만 개인화 문장 확장. 현재 자동 회귀 통과는 42개 전체 사람 평가 또는 모든 응답 조합·실제 화면 QA 완료를 뜻하지 않는다.
- APK 패키징·실기기 UI/그래프 렌더링 QA는 수행하지 않았다. 비리포트 작업은 여전히 보류한다.


### 14-108. 2026-12-28 02:10:22 KST — 최신 대표 42개 리포트 실출력 감사 재개

- 기준 공식 HEAD `8fd238e8e1ed96f46f1f6505073fa93a3a234d85`, Theme 2 validation #4161 / 52141055147 completed/success. Canonical source 확인 및 :app:testDebugUnitTest 성공. APK 없음.
- 동일 작업 묶음의 NEXT ACTION을 재개한다. 기존 성공 합성 fixture의 임시 출력 테스트를 복원하고 Gradle 표준출력을 활성화한다. 실제 최신 OneStage 3 + Draft 18 일반/전문 42개 본문을 수집하기 위한 테스트 전용 변경이다.
- 다음: 이 커밋 CI 확인 → 42개 출력 수집 및 5개 문장력 기준 직접 감사 → 출력 harness와 임시 로그 옵션 원복 → 재현된 문장 결함만 최소 수정하고 회귀 검증한다. 안전·질문·채점·기존 기록·HOLD/RETIRED 변경 없음. Android 화면/실기기 QA 미실시.


### 14-109. 2026-12-28 02:14:57 KST — 최신 42개 대표 본문 직접 감사 및 세 검사 고유 목소리 보강

- 감사 SHA `2f4f65fbb8988aace8f2e7a745a07d39fda73a6d`의 #4162 / 52142913835, job 161235796938 completed/success. CI 로그 AUDIT_REPORTS_BEGIN/END 사이 42개 본문(OneStage 3 + Draft 18, 일반·전문 각 1) 실제 수집·검토. 무응답 안전 항목을 포함한 대표 합성 fixture이며 전체 응답 조합·실제 회원·화면 QA를 대체하지 않는다.
- 42개 감사 판단: OneStage의 독립 도입 및 Draft의 생활 장면·별도 전문 측정 수치 확인. 일반판 122 애착 2영역의 '이 설명에 동의', 123 자기존중 4영역과 134 공감 4영역의 '이 자원에 관한 설명' 반복 확인. 일반 전문 차이가 있어도 동의 응답을 그대로 되풀이하여 실제 의미가 약했다. 131 양극성 기분 변화의 저근거 frequency/observation/impact를 '선호'라고 설명하는 측정 의미 오류 확인. 전문 분포 반복(OneStage 3종, Draft 빈도·영향 검사 등), 일반 118–121/124–130/132/135의 '이런 경험/이 설명' 후속 표현 및 그래프 의미 연결은 추가 개선 후보로 남김.
- 소스: DraftAssessmentScoring.kt의 relationalSelfAssessmentVoice에서 ATT(2), SE(4), EMP(4) 총 10 facet × 5수준의 고유 일반 서술 추가. AGREEMENT, 실제 문항 ID/meaning, 3개 이상·75% 이상 coverage, 범위 1 이하 근거에서만 노출. 중간 범주는 맥락/방향의 불확정을 명시하고 특정 상황을 발명하지 않음. EMP 저근거 2개 및 별도 비자원 패턴은 기존 분리 경로 유지. 양극성 저근거의 '선호'를 변화 시점·전체 양상의 해석 제한으로 수정. 전문점수·일반점수·질문·안전·저장·그래프 코드 변경 없음.
- 테스트: 10 facet의 다섯 밴드, 실제 점수 방향/역채점, 일반 전문 분리, 혼합·단일 근거 억제 테스트 추가. 기존 균일 중간값 검증의 기대값을 새 의미별 표현으로 갱신하며 점수·비반복·전문 수치 보존 assertion 유지. BIP 한 항목에서 선호 언어 금지, 변화 시기 해석 제한 검증 추가. 테스트 원래 강도 유지.
- 감사용 ReportTextAuditDumpTest 및 임시 Gradle stdout 설정 원복. 변경 후 제품 코드/테스트 CI는 아직 미검증. 다음: 최신 HEAD CI 결과 확인→실패 시 원인 수정→새 일반판 출력 검수 후 남은 118–121/124–130/132/135 facet의 고유 서사 및 전문 분포 반복/그래프-본문 정합성 감사.


### 14-110. 2026-12-28 02:18:32 KST — 21개 감사 매트릭스 및 10 facet/BIP 소스 CI 검증 닫기

- 최신 코드·테스트 SHA `62a957551b179fff94f5c2d0061c5926b82e0417`의 #4163 / 52143478202 completed/success, job 161237616585 canonical source·Gradle :app:testDebugUnitTest 성공, BUILD SUCCESSFUL in 1m 57s. 이전 감사 #4162 / 52142913835 completed/success, 대표 합성 42개 로그 직접 수집. WORK_LOG 완전 append-only 유지, 임시 테스트 404 확인 및 app/build.gradle.kts 기준 blob 복원 일치 확인.
- `docs/REPORT_DISCOVERY_MATRIX.md` 6절에 21개 모두의 일반/전문 실제 대표 문장 길이, 장면/전문 정보의 차이·반복·측정 경계 및 후속 작업을 명시했다. 테스트 성공은 전체 사람 검수·모든 조합·실제 화면 QA 완료가 아니다. 새 도입 10 facet 및 BIP 교정 후 42개 전량을 재수집하지 않았다.
- NEXT ACTION: 최신 문서 HEAD CI 확인 → 118–121의 질문·선택지·metric/meaning에 맞춘 구체적 일반 facet 목소리, 124–130/132/135의 반복 및 OneStage 전문판 분포 문장 반복 개선 → 42개 대표 본문 재수집 및 그래프-본문 의미 대조. 질문/태그 보완은 특정 발견의 부족 근거를 입증할 때만. APK, 실제 Android 화면·실기기 QA는 별도 미검증. 비리포트 영역 보류.


### 14-111. 2026-12-28 02:20:04 KST — OneStage 세 전문 분포의 반복 구조와 공통 경계 정리

- 기준 HEAD `1a0a92c7d19d534497c6d3c3bde6dbd0079e1d69` #4164 / 52143924807 in_progress, 이전 소스 #4163 / 52143478202 completed/success. 42개 감사 매트릭스 및 이전 작업 로그를 보존했다.
- #4162 실제 대표 출력 중 NBTI 전문 4개, ADHD 전문 6개, 사이코패스 성향 전문 4개 영역에서 동일값에도 0폭 범위/평균/집중형/일관성/해석 경계를 반복. OneStage 다중 영역 전문 경로의 동일값은 측정값·근거 수를 한 문장으로 표현하고 검사별 공통 해석 경계는 한 번만 표시. 비균일 실제 범위·평균·분포, 맥락 대비 및 기존 단일 영역과 Draft 경로는 유지했다.
- 변경: AssessmentNarrativeInsightComposer.compose 및 OneStageNarrativeContextTest의 실제 3개 은행 균일·혼합 fixture. 질문, 채점, 안전 안내, 일반판, 기존 기록, 그래프, APK 미변경.
- NEXT ACTION: 새 HEAD CI 확인 → 이전 14-110의 나머지 Draft 118–121/124–130/132/135 문장 검수 → 42개 전체 최신 대표 본문 및 그래프 의미 검수. APK·실기기 미수행.


### 14-112. 2026-12-28 02:23:14 KST — OneStage 전문 서술 반복 정리 CI 성공

- 소스·테스트 포함 SHA `a439ed26155f92f61240b0151e7f56ad304d1701`의 Theme 2 validation #4165 / 52144118733 completed/success, job 161239634026. canonical source 정확한 commit 검증 및 전체 :app:testDebugUnitTest, BUILD SUCCESSFUL in 1m 41s 확인. 14-111 신규 실제 은행 균일·혼합 회귀 포함. APK 없음.
- NEXT ACTION: 118–121 일반 세부 영역의 측정·생활 장면에 맞는 고유 서술, 124–130/132/135 추가 문장 개선, 최신 42개 대표 본문 재수집과 전문 차별성/그래프 의미 직접 검수. 질문·점수·안전·기존 보관 기록 보호. 전체 문장 품질 및 실기기 UI QA 미완료. 본 문서 갱신 후 HEAD CI는 별도 확인.


### 14-113. 2026-12-28 02:35:31 KST — 대중 기대 63개 수용 기준 및 기존 근거 기반 보완 착수

- 동일 ACTIVE 리포트 완결 묶음. 공식 기준 HEAD `04e88034750e6ea64dc135473c52b9b9cf6552a9` #4166 / 52144525234 completed/success. 사용자 승인: 대중 경험담·댓글에서 도출한 21개×3가지 기대를 검사별 요구사항에 반영.
- 범위: REPORT_21_PUBLIC_QUESTIONS의 63개 E/A/C/L 1차 근거 대조 및 검증 우선순위. 기존 매트릭스·실제 문장 감사 보존. 안전·비진단·근거 부족 경계, 질문/태그/기록/점수/그래프 변경 최소화. 비리포트 및 HOLD/RETIRED 제외.
- NEXT ACTION: 실제 OneStage 114 축 경계 민감도와 115 주의 유지/착수 직접 근거를 조건부 생성하고 회귀 검증 → Draft 119/125/126/135 특정 반복 근거의 주제별 고유 일반·전문 서술 및 대조·미응답·상충 fixture → 남은 63개 기대의 실제 출력 검증. 기존 14-112의 미완결 42개 전체 대표 본문·그래프/실기기 작업도 유지한다. 신규 질문/점수/저장/실기기/APK 변경 없음. 문서 변경 HEAD의 CI는 별도 확인.


### 14-114. 2026-12-28 02:38:46 KST — 대중 기대 1차 6개 검사 기존 근거 활용 구현

- 114 NBTI: 현재 실제 질문 은행의 축별 완전한 기록과 실제 허용 선택을 이용한 단일 항목 변경 가정 민감도, 현재 표시 경계 ±0.25 도달 가능 축만 안내. 다음 실제 결과/과거 변화 원인 추정 금지.
- 115 ADHD: 집중 유지 5개 전체 0~1과 직접 착수 07/09/23 모두 3~4일 때만 시작과 지속의 독립 양상, 일반은 구체적 생활 의미, 전문은 근거 수/범주 및 동기·진단 경계. 서로 다른 영역의 총점·순위 없음.
- 119/125/126/135: ANX-02/03/14, BO-02/04/17, SL-09/10/19, AUT-03/04/18 특정 직접 근거 3개가 모두 높은 범주, facet 75% 이상 coverage 및 모든 점수화된 근거 높은 값을 충족할 때만 실제 일반 문단을 고유 서술로 바꾸고 전문 측정 요약에 구체적 해석을 더한다. 원인·동시 발생·마스킹 외형은 미측정. 질문/채점/metric/그래프/기존 기록·안전 분기 미변경.
- 실제 은행의 양·음 경계 민감도/극단/미응답, ADHD 직접 근거 누락/반대, Draft 4종 고근거·누락·혼합·저신호·무응답 회귀 3개 추가. 기존 테스트 유지. 새 소스 SHA CI 확인 대기. NEXT ACTION: CI 정확 SHA 검증 → 실패 수정·로그 → 6종 실제 텍스트 및 나머지 63개/42개 전체 QA, 추가 맥락은 필요한 C만 검토. 실기기/APK 미검증.


### 14-115. 2026-12-28 02:42:13 KST — 6개 검사 대중 기대 1차 소스 CI 종료 및 다음 맥락 후보

- 공식 HEAD `cf984ca03240262e9ef621c9dbfaae46e834cfd2` #4168 / 52146432153 completed/success, job 161247049192 canonical source 및 Compile and run unit tests (no APK packaging) success(17:39:34~17:41:02 UTC). 이전 63개 설계 문서 #4167 / 52146075020 completed/success. 신규 실제 은행 회귀 3개 포함. 이전 WORK_LOG 보존.
- 6개 검사 신규 전용 발견은 직접 근거의 충분·불충분·반대 조건 회귀로 확인. 실제 대표 본문 전체/63 요구 전수 충족 및 그래프·Android 실기기 검수 미완료. 118/121/124/130/133/135 추가 맥락 후보는 REPORT_21_PUBLIC_QUESTIONS 마지막 절, 질문 추가하지 않음.
- NEXT ACTION: 새 문서 HEAD CI 확인 → 6개 신규 문단 포함 최신 본문 및 남은 21개×3 요구별 실제 출력 감사 → C 후보 기존 문항/태그/개인 기록 보호 확인 후 필요한 것만 반영 → 전체 42개 일반/전문 및 그래프·안전 검수. APK 패키징 및 실기기 미실시; 비리포트 범위 제외.


### 14-116. 2026-12-28 02:46:03 KST — 대중 기대 2차 9개 검사 직접 근거 해석 보완

- 사용자 신속 진행 요청. 공식 기준 HEAD `7d87cd18132dd9410515621c14dbde765ec103b2` #4169/52146845015 completed/success. 기존 6개 검사 source CI #4168 성공 보존. 기존 작업 묶음 안에서 9개 검사 118/120/121/124/127/128/129/130/132의 대중 기대를 우선 연결한다.
- 118 흥미·기대·만족감, 120 확인 불확실감과 꼼꼼함 구분, 121 타인 평가 부담과 교류 선호 구분, 124 대처 자원, 127 음주 계획·조절 경험, 128 식사와 정서 부담, 129 재발 걱정, 130 경계 반응 부담, 132 관계 친밀감과 거리. 기존 audienceFacetVoice 직접 3항목, 75% 이상 coverage, 모든 점수화 근거 높은 범주, 해당 metric/meaning 조건 유지. 혼합/누락/저근거/무응답 억제. 진단·원인·예후·섭식/체중/안전 추정 금지. 일반/전문 문단 분리, 기존 측정·안전·보관 기록 불변.
- 실제 은행 4기존+9추가=13 Draft 고/저/누락/반대/미응답 회귀 case 확장. 같은 facet의 맥락/안전/다른 metric/meaning은 fixture에서 분리. 새 SHA CI 대기. 다음: CI 확인 및 실제 결과 검수 → 63개 기대의 나머지 및 42개 일반/전문 대표 본문·그래프·안전. APK/실기기 미실시.


### 14-117. 2026-12-28 04:27 KST — 전문 리포트 63개 질문 Q&A 1차 실제 구현·CI 검증

- 기준 작업: ACTIVE 21개 검사 일반·전문 리포트 완결 묶음. 사용자 요청은 시각디자인을 적극 활용하고 전문가 해설 및 본인 비교를 포함해 63개 기대 질문을 완성하는 것.
- 구현 파일: `app/src/main/java/com/lovematchai/ProfessionalReportInsights.kt`에 21×3 질문 카탈로그, 개인 결과·본인 비교·생활 적용 답변 생성, 검사별 전문 해설, 수치 카드 및 시각화를 추가. `app/src/main/java/com/lovematchai/AssessmentArchive.kt`에서 전문판에만 노출. `app/src/main/java/com/lovematchai/NeonReportVisuals.kt`의 기존 NBTI 중앙 기준점 스펙트럼을 재사용. 테스트는 `app/src/test/java/com/lovematchai/ProfessionalReportInsightsTest.kt`.
- 현재 생성 원칙: NBTI 네 축은 독립 선호 스펙트럼, ADHD·사이코패시 네 영역은 별도 0–4 자기보고 평균, Draft는 같은 metric·meaning만 비교, 순서형은 중앙 범주로 표시. 자체 척도 비율과 인구 백분위 구분. 동일 도구·버전·채점법의 일반 인구 규준이 등록되지 않아 인구 평균·백분위는 표시하지 않는다.
- 비교 게이트: Draft 영역 각각 최소 3개 응답 및 동일 metric·meaning을 충족할 때만 비교 시각 요소를 노출. 근거량이 낮거나 서로 다른 기준이면 비교를 억제한다. 예시/미리보기는 Q&A 비노출. 일반 리포트 본문·탭 구조·점수·질문은행·암호화 기록 스키마 변경 없음.
- 검증: 소스·테스트 SHA `d5fb6ceb7cb69d406a04528038011c504dc0d2da` #4196 / 52159299571 completed/success, `:app:testDebugUnitTest`, BUILD SUCCESSFUL. 최신 작업 로그 문서 HEAD `f52d95c469acd3c392e5285c557ec49c18e28370` #4197 / 52159338447 completed/success. 앞선 실패 #4175(문자열 보간)와 #4184(신규 테스트 기대 문구)는 원인을 확인하고 각각 수정·회귀 재실행해 이후 성공했다.
- 변경 기록: REPORT_21_EXECUTION_PLAN 7절, WORK_LOG 2026-12-28 04:14~04:24 항목들.
- 미완료: 질문별 exact 문항 ID/facet/태그/coverage/상충/미응답을 63개 모두 개별 매핑하지 않았다. 전문가 해설은 1차 일반 원칙이며 외부 출처·연도·표본·적용 범위 레지스트리 연결이 남아 있다. 일반 인구 규준 없음. 42개 실제 생성 본문·Q&A 중복·그래프 수치 정합성 전수 확인과 Android 화면 QA 미완료. APK 없음.
- NEXT ACTION: 63개 각 질문을 실제 질문은행·facet·metric·meaning·태그와 대조해 개인 답변을 질문별로 세분화한다. 전문가 해설 출처 레지스트리를 연결하고, 고/저/혼합/누락/상충/안전 fixture를 추가한 뒤 42개 대표 본문·Q&A·그래프를 재수집해 비교한다. 비리포트 기능과 APK 패키징은 계속 보류한다.


### 14-118. 2026-12-28 06:40:42 KST — 63개 Q&A 근거 격리 및 검사별 측정 단위 정합 보완

- 기준 저장소/브랜치: mblur4140-bit/love-match-ai / theme2-current
- 최신 live HEAD: a5be05d021da8f3afd920f97f180ed54d332f184 (WORK_LOG 갱신 커밋). 최신 제품 코드 SHA: b0c8022534f3876371c60879f56dae9f1828801d.
- 63개 질문 카탈로그의 모든 근거 ID가 실제 OneStage/Draft 질문은행에 존재하는 기존 회귀를 유지했다.
- Draft 18개 × 3개 = 54개 질문에 실제 채점 규칙을 적용한 fixture를 만들고, 질문별 매핑 밖 distractor가 evidenceIds·측정 카드에 섞이지 않는지 통합 회귀를 추가했다. 테스트의 채점 엔진 심볼은 실제 객체 DraftAssessmentEngine으로 교정했다.
- OneStage NBTI·ADHD·사이코패시 9개 질문의 매핑이 section-level 평균에 사용되는 완전한 영역 집합인지 검증했다. PSY Q3의 기존 부분 냉담성 영역 매핑을 PSY-08~27 및 PSY-30~35의 보상 지향·냉담성·충동성 전체 문항으로 정렬하고 공개 근거 문서와 동기화했다.
- 음주 Q3는 ALC-10/19 다음 날 회복 빈도와 ALC-11/20 생활 차질 발생 횟수를 네 개의 독립 순서형 카드로 표시한다. 실제 선택 범주를 개인 답변에 노출하되 서로 평균·순위·통합 점수로 만들지 않는다.
- 스트레스 Q2는 SYMPTOM_EXPERIENCE 부담·통제 영역과 PERSONAL_RESOURCE 회복 자원을 카드·개인 답변에 함께 표시하되, 회복 자원을 부담 비교 문장에 포함하지 않도록 분리했다.
- Kotlin 문자열 종료 오류와 Draft Q&A 통합 테스트의 잘못된 채점기 심볼 오류는 원인을 확인해 수정했다. 테스트 삭제·약화는 하지 않았다.
- 최신 소스 run #4320 / 52175333059는 제품 코드 SHA b0c8022534f3876371c60879f56dae9f1828801d에서 in_progress. 이전 #4314 / 52175129871은 607개 테스트 중 스트레스 Q2 분리 assertion 1건 실패했으며, 해당 경계를 소스에서 수정한 뒤 재검증 중이다. 이전 #4300/#4309의 컴파일 오류도 각각 문법·심볼 수정으로 교정했다.
- 아직 완료가 아닌 범위: 최신 CI 성공 확인, 63개 각 질문의 facet/tag/coverage/상충/미응답 수용 기준 전수 검증, 42개 실제 일반·전문 생성 본문과 Q&A 중복 검수, 그래프-본문 수치 정합성, 작은 화면 Android QA. APK 패키징 및 실기기 검수는 수행하지 않았다.
- NEXT ACTION: #4320 결과와 최신 HEAD를 먼저 확인하고 실패가 있으면 실제 원인을 최소 수정한다. 이후 118–121 및 124–130/132/135 질문별 facet·metric·meaning·태그·coverage를 이어서 감사하고, 42개 실제 출력·그래프를 재수집해 본문과 대조한다. 비리포트 기능으로 확장하지 않는다.


### 14-119. 2026-12-28 06:43:52 KST — 스트레스 Q2 동률 비교 문장 보완 및 재검증 대기

- 기준 저장소/브랜치: mblur4140-bit/love-match-ai / theme2-current
- 최신 live HEAD: 85c0023996471b4575e430dfbbc9ce35cfaa4644. 최신 제품 코드 SHA: d66d548ec6a42b7a6eb96f176e490c1329e59ac0.
- 스트레스 Q2 비교 후보에서 PERSONAL_RESOURCE를 제외하고 SYMPTOM_EXPERIENCE 부담·통제 영역만 비교하도록 유지한다. 회복 자원은 측정 카드와 개인 답변에 계속 표시한다.
- 동일 점수로 비교 영역이 동률일 때 max/min이 동일한 첫 객체를 선택해 두 번째 영역명이 누락되는 문제를 수정했다. 동률 그룹의 모든 고유 영역명을 비교 문장에 표시한다.
- 이전 #4320 / 52175333059는 610개 테스트 중 스트레스 Q2 assertion 1건 실패했다. 원인은 동률 시 두 번째 영역명이 누락된 것이며, source SHA d66d548ec6a42b7a6eb96f176e490c1329e59ac0에서 수정했다.
- 최신 제품 코드 CI #4332 / 52175830099는 d66d548ec6a42b7a6eb96f176e490c1329e59ac0에 대해 in_progress. 성공으로 간주하지 않는다.
- 다음: #4332 결과 확인. 실패 시 실제 assertion/컴파일 로그를 확인하고 최소 수정한다. 성공 시 latest HEAD/CI를 확인하고 63개 매핑·42개 출력 검수의 다음 묶음으로 진행한다.
- APK 패키징, Android 화면 QA, 실기기 검수는 수행하지 않았다.


### 14-120. 2026-12-28 07:33:53 KST — 전문 Q&A 63개 개인화 구현 및 60개 반사실 회귀 성공

- 사용자 명시 요청: 나머지 60개 질문을 수정·테스트·커밋, 일반판·채점·저장 데이터 보호, 중간 APK 금지.
- 기준 HEAD ab017c7b94b91a87bf4a4d1d6d40782b9474465e의 CI run 52180713812 completed/success. 기존 애착 3개 분기를 유지했다.
- 소스 7ea7e671671433119855339495ebc1d26d18225d: questionPersonalInsight, questionVoices(19×3), preferencePersonalInsight(NBTI 3). 유효한 고유 문항의 동일 facet/metric/meaning/기간 반복을 고·저·혼합으로 별도 설명하고 독립 범주와 맥락을 분리한다. 결측/근거 부족에서는 반복 패턴을 주장하지 않는다. 일반판·채점·저장·안전 분기 변경 없음.
- 테스트 251dc7047ceda4cb0cc7c808339451bcd8c12194: additionalSixtyQuestionsUseQuestionSpecificHighLowMixedAndMissingEvidence. CI run 52181560021 (#4391) completed/success, job 161360022059, :app:testDebugUnitTest BUILD SUCCESSFUL. 최신 로그 HEAD 20ca7fad13e59565ccc07b1eeb32bfac1e7d8eff의 run 52181583890 마지막 확인 in_progress. 문서 수정 HEAD의 CI는 별도 조회.
- 검증 범위: 60개 질문의 고/저/혼합/결측 fixture 서로 다른 개인 답변, 기존 전체 단위 테스트. 전체 구현 63/63과 전체 리포트 단계 종료는 구분한다. 42개 실제 대표 본문·Q&A의 문장 및 그래프 전수 검수, 애착 5조합 별도 회귀, 동등한 외부 규준 적용 가능성 및 화면 가독성은 남음. APK/실기기 QA 없음.
- NEXT ACTION: 최신 HEAD CI 확인 → 63개 개별 실제 facet·태그·결측·상충 및 안전 상황 검수, 42개 최신 실제 출력 재수집·문장/그래프 비교. 검증되지 않은 인구 평균·백분위 금지. 이미 수정한 60개 분기 반복 구현 금지.


### 14-121. 2026-12-28 07:44:57 KST — 반복 도입·문장 호흡·검사별 목소리 개선 1차

- 사용자 지시: 문장 시작·해석 구조·호흡·구체성·검사별 목소리의 차별화. 기존 63개 전문 개인화 및 질문·채점·저장·안전 분기 유지. 일반판 문체 수정은 이번 사용자 요청 범위.
- 전문 Q&A source be3a50103769dbc12cd3861252daa9b8bd416820: 개인 해석 먼저, 근거와 기존 추가 설명을 별도 문단으로 배치. CI #4397 / 52182536677 completed/success.
- Draft 18개 일반 도입: 16af2e71cb6543143d30115742ffd27b21d721da, 자폐 보호 문구 복원 9662703b4a3e381d93fa8da96de99f4e48ab4978, 공감 회복 보호 구절 복원 0ec6a39a521c6eec7eeb020f162b98ce03c2b7bf. 각자의 생활 장면·단문·질문·대조·시간 흐름 사용. 정적 개념 프레임만 수정, 실제 개인 데이터가 없는 생활 경험은 가정하지 않음.
- 테스트 8610e8c6e06727f7d8aa4285bbe3d6081c63dfaa: 60개 의미 선행 + 애착 5조합 × 3질문. 6d92c2bd3479d14be6d58f8ba422abb7ace21380: 18개 첫 문장 고유성·호흡 차이, 94e4c88450eb6443db6202425fc24341e114968e: 의도적으로 바뀐 구절의 정확 기대값 동기화. 기존 테스트 삭제·약화 없음.
- 이전 #4399/#4401은 9건 문구 assertion 실패, 원인별 보완 완료. 최종 source run #4409/52183070962와 당시 로그 HEAD run #4410/52183095121은 마지막 확인 in_progress. CI 성공 전 전체 검증 완료 아님.
- NEXT ACTION: 최신 source/HEAD CI 결과 확인 및 남은 실패 교정 → 실제 42개 일반·전문 사용자 출력에서 반복되는 영역별 측정 설명과 Q&A 중복, 핵심 발견의 구체성, 그래프 연결 및 안전 경계를 검사별로 계속 고도화. NBTI/ADHD/사이코패시 기존 본문은 이번 일반 도입 18개 범위 밖이므로 다음 차에 직접 검수. 실기기·APK 미실시.


### 14-122. 2026-12-28 07:47:30 KST — 문체 개선 1차 최종 소스 CI 통과

- 최종 제품 소스 0ec6a39a521c6eec7eeb020f162b98ce03c2b7bf, run #4409 / 52183070962 completed/success. Job 161364871816에서 :app:testDebugUnitTest BUILD SUCCESSFUL 확인. 이전 9→2→1건 문구 회귀 실패 모두 교정. 60개 의미 선행·애착 5조합 ×3 질문·18개 일반 도입 회귀 포함. 저장·채점·안전 분기 변경 없음.
- 최신 문서 HEAD의 CI는 별도 확인. NEXT ACTION: 실제 42개 본문·Q&A에서 개별 검사 특유의 목소리, 반복 문단 순서, 실제 근거에 기초한 생활 장면·서술·그래프 연결을 계속 검수하고 개선. APK·실기기 미실시.


### 14-123. 2026-12-28 07:58:41 KST — 모호한 영역 도입과 ADHD 실행 서술 개선

- 기준 HEAD 38cfaebca225dd37c4d874563aadb5f21e463f47, CI #4416/52183492101 completed/success. ACTIVE 전문 리포트 18개 및 ADHD 일반·전문 서술만 변경. 질문은행·채점·저장·안전 분기·기존 일반 Draft 불변.
- source/test 26ab6d5b69b7590bde4d8d0a52bae4a87c70a628: 실제 질문은행 77개 고유 domain에 명확한 의미 설명을 직접 매핑. 해시 기반 네 가지 모호한 끝맺음 삭제, 같은 영역 중복 억제와 측정 요약 보존. 18개 실제 생성 output 회귀 추가. #4417/52184231659는 626개 테스트 중 공감의 기존 exact 문구 1건 실패.
- source/test 906109c1f45c785c265c2f2fdbdb7d78dc95e319: ADHD 여섯 실행 단계 종합 해석을 독립적 문장과 두 문단으로 정리, 중간 평균이 맥락별 편차를 뜻한다고 단정하는 표현 수정. mixed fixture의 각 단계 수준과 비합산 경계 검증. #4419/52184463563 실행 중.
- test 42e776f4a5aa88305664c81fe780e9726e4fb8da: AssessmentNarrativeStoryIntegrationTest 공감 제목/전문 도입 일치 테스트의 구문 동기화, 기존 검사 강도 유지. 통합 run #4421/52184537022 실행 중. 로그 HEAD a66ed9ce852a0ad190a46edb56d3f41cd9b60896. CI 결과는 해당 SHA로 재확인.
- 다음: #4421 통합 CI 결과 및 실패 원인 확인; 성공 후 NBTI·사이코패시 종합 해석 및 Draft 전문 측정 요약/개인 Q&A의 중복을 실제 생성 출력에서 검사. 42개 전체 사람 수준 문장 감사·그래프·실기기 미완료. APK 없음.


### 14-124. 2026-12-28 07:59:53 KST — 문장 명료화 최종 통합 CI 성공

- #4421 / 52184537022, source/test SHA 42e776f4a5aa88305664c81fe780e9726e4fb8da, job 161369615748 completed/success. :app:testDebugUnitTest BUILD SUCCESSFUL (1m 46s). 이전 #4419/52184463563도 #4417과 동일한 공감 전문 scene 과거 문구 1건만 실패(626개); 최종 통합 CI 성공 확인. 77개 영역 매핑, Draft 18개 실제 출력 가드와 ADHD 혼합 실행 단계 테스트 포함.
- 확인 당시 문서/로그 HEAD f3dc98d18bb782e76824225576b528b14d769b27, #4424 / 52184747375 in_progress. 이후 문서 전용 변경은 별도 SHA 검증. APK·실기기 없음.
- NEXT ACTION: NBTI·사이코패시 종합 문장 및 전문 측정 요약과 Q&A 중복의 실제 결과 감사, 42개 전체 출력·그래프·안전 측정 경계 검수. 점수·기록·기존 질문 보존.


### 14-125. 2026-12-28 08:08:02 KST — NBTI·사이코패시 종합 해석 및 전문 Q&A 중간/혼합 분포 정밀화

- 기준 HEAD 2f8453d51a00d04bda1dea639b8a5e38054a25d4 #4426 / 52184884291 completed/success. ACTIVE 일반·전문 NBTI/사이코패시와 전문 Q&A만 수정. 질문·채점·기록·안전 분기 보존.
- source/test b51fcdd34e91fc5a2e70e3781125fead35552d24: NBTI 중앙 평균의 중립/반대방향 혼합/한방향+중립/일치 분포 구분. 사이코패시 자기목적·감정 거리 및 보상·충동의 반대 수준 조합에 독립적인 해석. #4427/52185312279 completed/success, job 161372130267 :app:testDebugUnitTest BUILD SUCCESSFUL (2m 15s).
- source/test 709f0fbeec29664b26db7897b2bd84bb9305b472: 전문 Q&A MIDDLE 별도 분기, NBTI 방향 분포를 구체화. 스트레스 같은 평균의 서로 다른 분포, NBTI 중립·양방향·한 방향+중립 회귀. 통합 CI #4429/52185525110 in_progress. 로그 HEAD 9dda5202f6a21e986627effea02b424652ffaf44.
- NEXT ACTION: #4429 통합 CI 결과 확인 및 실패 시 실제 원인 최소 수정. 전문 Q&A 측정 수치·본문 반복의 안전한 중복 제거, 실제 42개 본문·그래프·근거/안전의 전수 비교를 계속한다. 실기기 QA 및 APK 없음.


### 14-126. 2026-12-28 08:08:44 KST — NBTI·사이코패시·Q&A 개인화 통합 CI 성공

- 최종 source/test 709f0fbeec29664b26db7897b2bd84bb9305b472, #4429/52185525110 completed/success. job 161372788890 :app:testDebugUnitTest BUILD SUCCESSFUL (2m 13s), 기존 #4427도 success. 4개 신규 counterfactual 회귀 포함. 확인 문서 HEAD 87f199daa00181313e6f25a40aa03b536f0d8a63 #4432/52185874251 queued.
- 미완료: 전문 Q&A와 다른 본문의 동일 근거 수치의 중복을 안전하게 제거하는 작업, 42개 실제 본문 전체의 사람 수준 재검수 및 그래프·실기기. 신규 질문·채점·저장 변경 없음. APK 없음.
- NEXT ACTION: 전문 Q&A 본문과 비교 카드의 실제 중복 여부를 검사별로 대조해 필요한 정보는 보존하며 문장을 개선한다. 실제 출력 fixture의 저·중·고·혼합 및 결측 안전 경계를 유지한다.


### 14-127. 2026-12-28 08:17:12 KST — Theme 2 리포트 기존 분위기 유지 시각 고도화

- 사용자 명시 요청: 기존 느낌 유지하며 아름다운 리포트 디자인 개선. ACTIVE 21개 일반·전문 결과 상세 및 보관함 상세만. 기준 HEAD c4d636cfa3802582c04055d2a180eb832d505972 #4434/52185955268 success.
- source/test f44d893b9b1fbabf261d17e4aa37af4bfc255c23: 고정 표지 높이 제거, 기존 21종 시그니처 벡터와 seed·accent 보존. 좁은 폭/큰 글꼴 적응형, 별도 완료율 카드, 본문 번호 장식 제거·제목/본문 계층·가독성 확대, 그래프 번호 연결 유지 및 전문 독립 측정 카드 중복 제거, Q&A 시각 구획. #4435/52186567371 completed/success, job 161376206873 :app:testDebugUnitTest BUILD SUCCESSFUL (1m 28s).
- source 3a07493396210ebababfc9a469fcda0c7235c547: 선호 스펙트럼·선호 강조 카드와 전문 측정 제목/값의 적응형 배치. #4437/52186717212 in_progress. 로그 기준 HEAD c2f55ac68f5713e7c22e226fa70208c86a31fd73.
- 질문·응답·채점·저장·권한/광고/안전·HOLD/RETIRED 변경 없음. 화면 실기기, 글자 배율별 실제 렌더·스크롤·공유 캡처 검증은 미실시. APK 없음.
- NEXT ACTION: #4437 결과 확인; 사용자 요청에 따라 디자인 실기기 검수를 최종 빌드 시 진행. 기존 서술 우선 단계의 Q&A 중복과 42개 실제 생성 출력·그래프 전수 검수는 계속 남음.


### 14-128. 2026-12-28 08:17:56 KST — Theme 2 리포트 디자인 통합 CI 성공

- 최종 제품 source 3a07493396210ebababfc9a469fcda0c7235c547, #4437/52186717212 completed/success. job 161376687286 :app:testDebugUnitTest BUILD SUCCESSFUL (1m 40s). #4435 source/test도 성공. 새 적응형 및 원문 보존 단위 테스트 포함. UI 이외의 전문 리포트 데이터/알고리즘과 보관 저장 코드 불변 정적 대조.
- 현재 확인 문서 HEAD 45c38d98f2caa49851ef7e62f8123a4ce447e481; 최종 문서 CI는 별도 조회. 중간 APK 및 실제 Android 화면 QA 미실시.
- NEXT ACTION: 원래 서술 작업(Q&A 중복 및 42개 전체 출력) 계속; 실제 기기에서 화면 색감·좁은 화면·큰 글자·스크롤/공유 배치 확인은 최종 APK 요청 시.


### 14-129. 2026-12-28 08:26:07 KST — Theme 2 ACTIVE 사용자 화면 디자인 고도화

- 사용자 요청: 리포트에 이어 앱 전체 디자인의 큰 틀만 유지하며 개선. 기준 HEAD 18bdf160c8ff886ffa8a8a49b6e403c9a4320fe1. B안 네이비·청록·보라, 검사별 벡터, 현재 메뉴와 실제 기능 유지.
- source/test 88e17deface9a3abdbdfb71bd375eb5575e450b9: 8개 파일 공통 카드/버튼/설명/문항·홈 1/2열·허브·하단바·설정·로그인 폭·보관함 큰 글자 1열·비교·공지·고객지원 UI 수정. 홈/카드 적응형 경계 테스트 추가. #4443/52187799896 in_progress 확인. 컴파일/단위 테스트 및 최종 HEAD 결과 추적 필요.
- 관리자 운영 화면, HOLD/RETIRED, 질문·점수·전문 개인화·기존 일반 리포트 원문·암호화 기록·인증·광고 동작 미변경. 이미지 및 APK 생성 없음. 실제 기기 UI 확인 안 됨.
- NEXT ACTION: 해당 CI 결과 확인 및 실패 시 원인별 교정. 최종 APK 요청 시 21개 검사 시작/질문/결과·홈/허브/보관함/비교/인증/서비스 화면 좁은 폭·글자 배율·스크롤 검수. 기존 서술 우선 단계는 여전히 42개 실제 출력과 Q&A 중복 감사 진행 대상.


### 14-130. 2026-12-28 08:27:40 KST — ACTIVE 전체 UI 고도화 소스 CI 성공

- source/test 88e17deface9a3abdbdfb71bd375eb5575e450b9, #4443 / 52187799896 completed/success, job 161380175382 :app:testDebugUnitTest BUILD SUCCESSFUL (1m 46s). 사용자가 요청한 큰 틀 유지 UI 개선 8개 파일 컴파일 및 전체 단위 테스트 성공. 확인 당시 문서 로그 HEAD 2a34a3539481b16b89e2e8e80545257e077299c4 #4446 in_progress. 이후 최종 HEAD의 CI 별도 확인.
- 다음: 최종 HEAD 확인, 원래 전문 리포트·42개 출력 서술 감사 계속. 관리자 운영, HOLD/RETIRED, 검사 채점/저장 및 정책 불변. 실기기 화면과 APK 미검증·미생성.


### 14-131. 2026-12-28 08:32:44 KST — 사용자 승인 고급 벡터 UI 작업 시작 (2026-12-28-vector-tech-01)

- 목표: 기존 B안 유지, 실제 공개 검사 완료 기반 다중 궤도·선택 강조와 결과 시드 기반 절차적 곡선 문양 및 렌더 캐시 적용. ACTIVE 홈(0), 보관함(11), 21개 일반·전문 리포트 표지만. 기존 채점·문장·저장·광고·관리·HOLD/RETIRED 불변. 임의 규준/상관/진단 도표 없음.
- 기준 HEAD 4fb9236269e4f94cb92c82ab7fea09aba77f903a, push CI #4448/52188128932 completed/success. 진행: 최신 렌더 코드 확인 완료; 구현/회귀·CI 미착수. 중간 APK 금지; 이전 42개 실제 출력 및 Q&A 감사 보류 지점 보존.
- NEXT ACTION: 절차적 도형·공개 분야별 궤도 모델/화면 연결/회귀를 하나의 소스 묶음으로 작성, 코드 정적 검토와 해당 SHA CI 확인. 실제 기기 UI QA 별도.


### 14-132. 2026-12-28 08:35:49 KST — 고급 벡터 UI 소스 및 회귀 반영

- 실제 변경: 홈 여정 기존 완료 링을 공개 분야 다중 궤도로 교체. 내 리포트 차트 기존 전체/분야/검사 셀 집계 보존, 분야 선택·해제 시 해당 궤도 강조, 외곽 전체 완료율·범례 및 날짜/카드 유지. 일반·전문 공통 리포트 표지에 기존 결과 시드 기반 12×120 정규화 절차적 폐곡선+기존 검사별 시그니처를 결합. drawWithCache 캐시·유한 애니메이션, 데이터/진단이 아닌 문양임을 표시. 신규 2개 단위 테스트(결정성·다른 시드·반경 순서·범위·분야별 분모/숨김/빈 상태).
- 소스/테스트 파일: app/src/main/java/com/lovematchai/NeonProceduralGraphics.kt, app/src/main/java/com/lovematchai/AssessmentArchiveDashboard.kt, app/src/main/java/com/lovematchai/AssessmentJourney.kt, app/src/main/java/com/lovematchai/NeonAssessmentDesign.kt, app/src/test/java/com/lovematchai/NeonProceduralGraphicsTest.kt. 기준 HEAD 2a1e32fe11e0675392ea65f8936db00500f1df66; 결과는 이 원자적 커밋. JS 독립 산술 검산 512개 시드 외곽 좌표 범위 0.0095~0.9905; Kotlin 컴파일/전체 단위 테스트는 push CI 결과 대기. 실제 화면 QA 미실시. 중간 APK 없음.
- NEXT ACTION: 이 source/test commit의 push CI 확인(실패 시 원인 수정). 이후 기존 42개 실제 출력 및 전문 Q&A 중복 검수를 재개. 저사양 성능과 작은 화면 실기기 검수는 최종 APK 단계. 정규분포·인구백분위·상관행렬은 적격 데이터 없어 미구현. 새 질문·채점·서술·기록·광고 변경 없음.


### 14-133. 2026-12-28 08:38:41 KST — 고급 벡터 UI 통합 CI 성공

- source/test SHA 4829da0c068839cb4221779afa8e166644ccf11e, Theme 2 validation #4450 / 52189042294 completed/success, job 161384132227: canonical Theme 2 source, compile and unit tests (no APK packaging) 단계 success. 실제 사용자 화면과 저사양 성능, 폰트 배율 검수는 미실시. 결과/진척도 원래 수치·저장·광고·권한 유지. 중간 APK 없음.
- NEXT ACTION: 원래 42개 실제 일반·전문 출력 및 Q&A 중복 검수 재개. 고급 UI의 실제 기기 렌더링 검증은 최종 APK 요청 이후 수행. 다음 세션에서 최신 live HEAD와 해당 SHA CI 확인.


### 14-134. 2026-12-28 08:44:22 KST — 검사 허브 기본 전체 보기 및 검색/탭 디자인 개선 착수 (2026-12-28-hub-tabs-01)

- 사용자 지시: 검사 진입 시 전체 검사 탭 기본 선택, 메뉴 카드는 보존하고 검색창과 탭의 밋밋함·강한 대비 개선. ACTIVE 검사 허브(117) 한정, 대표 검사 설정·분류·검색/완료 필터·카드·기록·기존 다른 페이지 공유 UI 불변. 기준 HEAD 4f0e1f06ab703b9b0286e60e7d47d188e47deca0, CI #4451/52189350420 completed/success.
- 조사 완료: Theme2TestHubScreen 초기 all=false 및 공용 NeonReportTabs의 밝은 선택 배경 확인. 구현/검증 미착수. 별도 허브 전용 컴포넌트와 기본 목록 함수 및 회귀 테스트 계획. 기존 42개 출력 감사 보류 지점 보존. 중간 APK 금지.


- 2026-12-28 08:45:48 KST 사용자 추가 요청: 메인 홈(0)에도 고급 기술 적용. 기존 다중 궤도와 대표 카드·메뉴는 보존하고 AssessmentHomeJourney의 기존 선형 완료 바를 실제 공개 검사 수 기반의 캐시된 그룹형 벡터 회로 셀로 개선. 범위에 홈 시각화만 추가, 다른 기능/데이터 불변.


## 15. 2026-12-29 리포트 엔진 테스트 메뉴 구현

- 사용자 요청: 검사 허브에 22번째 메뉴인 리포트 엔진 테스트를 추가하고, 하단에 기존 ACTIVE 21개 검사를 카드로 나열한다. 질문은 생략하며 각 검사 선택 시 기존 일반·전문 리포트 탭과 결과 출력만 표시한다.
- 승인 범위: 관리자/디버그 전용 메뉴. 기존 21개 검사별 분석 생성기와 보고서 렌더러를 재사용한다. OneStage 3개 및 Draft 18개에 대해 기존 샘플 응답 규칙으로 자동 결과를 생성한다. 테스트 샘플은 암호화 보관함이나 사용자 검사 이력에 저장하지 않는다.
- 신규 라우트: 137 (`REPORT_TEST`), 검사 허브(117)의 마지막 카드에서 진입. 뒤로 가기는 검사 허브로 복귀하며 하단 내비게이션은 숨긴다.
- 변경 예정 파일: `AssessmentReportTestMenu.kt`, `Theme2Design.kt`, `Theme2Screens.kt`, `MainActivity.kt`, `OneStageAssessment.kt`, `DraftAssessmentScreen.kt`, `AssessmentVisibilityTest.kt`, `MENU_USAGE_STATUS.md`, `APP_PAGE_MODULE_MAP.md`, `CURRENT_WORK_STATE.md`, `RESUME.md`, `WORK_LOG.md`.
- 기준 HEAD: `d81002df58e66e62950bd9e3adc71d89890a343d`. 구현 커밋과 CI 검증 결과는 완료 후 기록한다. 중간 APK는 생성하지 않는다.
- NEXT ACTION: Kotlin 컴파일·전체 단위 테스트 CI 확인 → 실패 시 실제 원인만 최소 수정 → 21개 각 카드의 질문 없는 일반/전문 출력 경로를 코드·테스트로 확인. APK 및 실기기 UI 검증은 수행하지 않는다.


### 15.1. 2026-12-29 00:50:57 KST — 구현 커밋 및 CI 실행 확인

- 공식 브랜치 `theme2-current`에 소스·테스트·범위 문서 변경을 원자적으로 반영했다.
- 구현 커밋: `55d44dab57aeb3da1c84ac41079af7a327a9d5ef` (기준 HEAD `d81002df58e66e62950bd9e3adc71d89890a343d`).
- Theme 2 validation run #4475 / 52330073719가 해당 정확한 SHA에서 시작됨을 확인했다. 00:50:57 KST 시점 job 161846566778은 in_progress이며 Gradle 설정 단계 진행 중, 컴파일·단위 테스트 단계는 대기 중이다.
- 코드 정적 재조회: route 137, 21개 고유 검사 경로, 관리자/디버그 전용 허브 카드, 기존 OneStage 3개 및 Draft 18개 생성 경로 연결, 테스트 샘플 보관 제외 및 테스트 모드 전용 출력 버튼을 확인했다.
- 아직 CI 성공, 실제 Android 화면, APK는 확인하지 않았다. 중간 APK 없음.
- NEXT ACTION: run #4475 완료 결과 확인 → 실패 시 실패 원인만 최소 수정 및 재검증. CI 성공 후에도 실제 기기 UI 검증과 최종 APK는 별도 단계다.


### 15.2. 2026-12-29 00:51:59 KST — 내부 테스트의 전문 리포트 접근 분리 보완

- 코드 검토에서 기존 `AssessmentReportTabs(preview=true)`는 테스트 광고 단위 ID만 사용하고 전문 리포트 접근 자체는 운영 광고 정책/원격 설정을 확인하는 것을 확인했다. 사용자가 요구한 “일반·전문 리포트 보기만” 하는 내부 테스트 흐름에 광고 대기·실제 광고가 끼어들지 않도록 전용 `testAccess` 경로를 추가한다.
- `testAccess`는 리포트 엔진 테스트 화면에서 생성한 샘플 결과에만 전달한다. 일반 검사 결과, 보관함, 실제 사용자 전문 리포트의 광고·정책 게이트는 그대로 유지한다.
- 변경 파일: `AssessmentReportAdGate.kt`, `OneStageAssessment.kt`, `DraftAssessmentScreen.kt`, `AssessmentReportAdGateTest.kt`, `RESUME.md`, `CURRENT_WORK_STATE.md`, `WORK_LOG.md`.
- 기존 구현 커밋 `55d44dab57aeb3da1c84ac41079af7a327a9d5ef`의 CI #4475 / 52330073719는 직전 확인 시 in_progress. 이번 보완 커밋의 CI는 새 SHA에서 확인한다.
- NEXT ACTION: 보완 소스 CI 성공 확인 → 21개 리포트 탭 전환/결과 출력 경로 점검. 실제 Android 화면·APK는 아직 검증/생성하지 않았다.


### 15.3. 2026-12-29 00:53:07 KST — CI 컴파일 오류 1건 원인 확인 및 수정

- CI #4475 / 52330073719의 `:app:compileDebugKotlin` 로그에서 MainActivity.kt:1131 구형 route 1 진입점이 변경된 `Theme2TestHubScreen` 시그니처에 필요한 `isAdmin`, `onReportTest` 인자를 전달하지 않는 오류를 확인했다.
- 신규 Theme2 route 117 호출은 이미 수정됐지만, Theme2 활성 시 legacy route 1 fallback도 같은 허브 컴포저블을 호출한다는 사실을 놓쳤다. 질문/검사 로직 문제가 아니라 호출부 인자 누락이다.
- 공식 브랜치의 다음 수정에서 legacy 호출부에도 `isAdmin` 및 137번 리포트 테스트 메뉴 콜백을 연결한다. 이 수정 후 새 SHA CI에서 재검증한다.
- 관련 CI: #4475 실패(컴파일 단계); 전문 리포트 테스트 전용 `testAccess` 보완 커밋 `ee1b8bc6434959ac28778b012ed6967f5fa31445`의 #4476 실행 상태는 별도 재조회 필요.
- APK 및 실기기 검증 없음. NEXT ACTION: 호출부 수정 커밋 → 최신 SHA CI 전체 단위 테스트 성공 확인.


### 15.4. 2026-12-29 00:56:05 KST — 신규 내부 페이지의 기존 route 계약 테스트 정합성 수정

- CI #4478 / 52330672072는 Kotlin 컴파일까지 성공했고, 전체 638개 단위 테스트 중 2개만 실패했다.
- 실패 1: `NeonAssessmentDesignTest.onlyActiveUserDetailRoutesUseTransparentHeader` — 신규 내부 도구 137번을 투명 헤더 허용 사용자 페이지 집합에 포함한 것이 기존 계약과 불일치했다. 내부 도구는 해당 사용자 페이지 집합에 포함하지 않도록 `usesTransparentHeader`에서 REPORT_TEST를 제거한다.
- 실패 2: `Theme2DesignIsolationTest.newLandingIdsDoNotReplaceExistingFeatureRoutes` — `presentationOnly` 집합의 기대값이 기존 100..135 및 136만 포함했다. 신규 137번 내부 페이지를 기대 집합에 추가하고 ID/상위 페이지 회귀 assertion을 보강한다.
- 두 실패는 새 route의 분류·기존 테스트 계약 불일치이며 검사 생성기/리포트 콘텐츠/광고 게이트의 결함은 아니다.
- 기준 HEAD `b1215f04526caf59b85b0ee7a2556c14a18c7b49`; 수정 커밋 및 최신 CI 결과는 후속 기록. APK·실기기 검증 미실시.
- NEXT ACTION: route 계약 최소 수정 커밋 → 최신 SHA의 전체 638개 이상 단위 테스트 성공 확인.


### 15.5. 2026-12-29 00:59:14 KST — 22번째 리포트 엔진 테스트 메뉴 CI 성공

- 최종 구현 HEAD: `356d170582cecd77abd1df927ab335af5feba3fb` on `theme2-current`.
- Theme 2 validation #4479 / 52331215979: completed / success. Job 161850505282의 canonical source 검증 및 `:app:testDebugUnitTest` 단계 성공, 로그에 `BUILD SUCCESSFUL in 1m 33s` 확인.
- 앞선 #4475 컴파일 실패는 legacy route 1의 누락 인자를 추가해 해결했다. #4478의 기존 route 계약 테스트 2건 실패는 내부 route 137을 투명 헤더 사용자 페이지 집합에서 제외하고 presentationOnly 기대값을 갱신해 해결했다.
- 내부 테스트 전문판은 `testAccess`를 통해 해당 샘플 결과에서만 광고/원격 정책 게이트 없이 열리며, 운영 리포트의 광고 정책은 유지된다.
- 21개 검사 경로 수, route 137의 상위 허브·하단바 정책, 전문판 테스트 접근을 위한 회귀 테스트를 추가했다.
- 검증 범위: Kotlin compile + 전체 `:app:testDebugUnitTest`. APK 패키징 없음, 실제 Android 화면/실기기 QA 없음, 운영 광고 설정 변경 없음.
- NEXT ACTION: 사용자 승인 후 디버그/관리자 빌드에서 실제 21개 카드와 일반·전문 리포트 출력 UI를 확인한다. 이 시점에는 APK를 만들지 않았다.


## 2026-12-29 사이코패스 전문 리포트 샘플 우선 서술 보강 — 진행 중

- 사용자 재지시: “샘플링에 나와있는 보고서처럼 하는게 우선”. 137 테스트검사에서 승인된 116번 사이코패스 전문 참고 샘플 7항목은 문장·수치·단락을 수정하지 않고, 실제 출력의 문체·구체적 생활 장면·해석의 풍부함을 높이는 기준으로 사용한다. 샘플 원문을 실제 사용자 데이터에 복제하거나 샘플 수치를 실제 점수처럼 쓰지 않는다.
- 기존 실제 출력(ACTUAL fixture) 7개를 CI 로그에서 추출해 문단 길이와 내용을 확인했다. Q1 635자, Q2 342자, Q3 297자, Q4 270자, Q5 258자, Q6 241자, Q7 358자. Q4~6은 승인 샘플의 장면·해석 전개에 비해 짧고 일반적이었으며, Q3도 근거의 범위를 설명하는 문장이 충분히 구체적이지 않았다. 권장 분량은 참고 기준이지 강제 길이 조건이 아니다.
- 실제 질문의 측정 범위를 유지하며 Q3~Q6에 주제별 생활 장면과 해석 차이를 보강했다: Q3 상대에게 생긴 영향과 후회 감정의 구분, Q4 공동 작업의 기여·동의·부담과 부당한 이용의 구분, Q5 약속 변경 시 사전 설명·재협의와 단기 이익/장기 신뢰의 차이, Q6 의견 충돌과 타인의 곤란 상황에서 관점 고려가 다르게 작동하는 맥락. 기존 점수·지표·질문·저장·광고 및 승인 샘플 원문은 불변.
- 회귀 테스트는 고정 글자 수를 강제하지 않고 Q3~Q6의 해당 주제별 장면 문구가 실제 출력에 존재하는지 확인한다. 변경 source SHA: `89974c836f0d19ac08158cdfb5c24f9069cac416`; test SHA: `2de992b8e6fdce8d7bd903db0adaa37c8ef5963e`. 이 기록 시점에는 새 HEAD CI 및 최신 감사 출력 재확인 전이므로 검증 성공으로 표시하지 않는다.
- 다음: 최종 HEAD CI 확인 → PSY_AUDIT_V1 ACTUAL/LIFE_V1 최신 출력 재추출 → 7항목을 승인 샘플과 질문·근거·문체·특별 발견·중복 관점에서 재검수. NBTI 243/ADHD 53 감사 마커 보존도 함께 확인. 실기기·실증 타당도·APK는 미실시.
