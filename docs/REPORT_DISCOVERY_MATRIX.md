<!--
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
App page: 검사 허브 → 검사별 결과 → 내 리포트(11).
-->

# 21개 검사 특별 발견·근거 매트릭스

- 앱 페이지: 검사 허브 → 검사별 결과 → 내 리포트(11).
- 기준 브랜치: `theme2-current`.
- 목적: 리포트가 점수 요약을 넘어 검사 주제에 맞는 특별 발견을 제공하는지, 그 발견이 실제 질문·태그·점수 의미·측정 단위로 뒷받침되는지 전수 점검한다.
- 상태: 1차 소스/테스트 기반 매핑. 실제 Android 화면 렌더링과 최종 문장별 의미 검수는 아직 남아 있다. 이 표의 '추가 검토'는 결함 확정이 아니라 다음 감사 후보이다.

## 1. 21개 검사별 발견 설계

| 검사 | 특별 발견의 중심 | 해석·측정 경계 | 현재 검증 근거 | 추가 질문·태그 검토 |
|---|---|---|---|---|
| NBTI | EI/SN/TF/JP 네 선호 축의 조합과 축별 차이 | 양극 선호 축이며 우열·단일 합성 유형 점수로 강제하지 않음 | `nbtiReportsExplainTheFourAxisCombinationWithoutAddingACompositeScore`, `nbtiBalancedAxesAreNotForcedIntoATypeLetter` | 현 구조 유지. 네 축 조합이 실제 문장에 빠짐없이 반영되는지 화면 검수 |
| ADHD | 주의 유지→정리·작업기억→시작·마무리→활동 조절 등 실행 단계 연결 | 서로 다른 실행 영역을 하나의 총점으로 서열화하지 않음. 낮음/중간/높음 밴드별 지원 언어 구분 | `adhdReportsConnectExecutionStagesWithoutRankingDifferentDomains`, 저·중·고 신호 테스트 | 현 구조 유지. 단계 사이 관계를 과장하지 않는지 검수 |
| 사이코패시 특성 | 자기중심성·보상·냉담성·충동성의 서로 다른 선택 경향과 영역 내 분포 모양 | 고정된 인격 정체성·진단으로 표현하지 않음. 같은 평균의 분포 폭 차이를 구분 | `psychopathyReportsSeparateRelationshipRewardEmotionAndImpulseLenses`, `psychopathyDistributionDistinguishesWideAndModerateSpreadAtTheSameMean` | 현 구조 유지. 관계·보상·정서·충동을 한 특성으로 합치지 않는지 검수 |
| 우울감·기분 변화 (118) | 기분·흥미, 몸·생활 리듬, 생각·자기평가, 관계·기능의 빈도 대비 | 최근 2주 빈도. 안전 확인 문항은 점수·레이더에서 제외 | `reviewedMoodAndAnxietyReportsDescribeRelativeFacetFrequencyProfiles`, 안전 문항 분리 테스트, 15개 혼합 패턴 테스트 | 현 구조 유지. 그래프와 본문이 같은 영역 대비를 중복 설명하지 않는지 확인 |
| 불안·걱정 반응 (119) | 걱정 지속, 긴장, 초조, 회피·일상 영향의 상대 빈도와 영역 내 편차 | 최근 2주 빈도. 세부 주제 차이를 시간대별 변화로 오인하지 않음 | `anxietyFrequencyPolarizationDescribesSubtopicDifferencesNotTimeVariation`, 상대 빈도 대비 테스트 | 현 구조 유지. 걱정→긴장→회피를 인과관계처럼 단정하지 않는지 확인 |
| 강박적 사고·행동 (120) | 오염·확인·침투 사고·정돈 등 주제별 부담과 별도 일일 시간 지표 | IMPACT와 DURATION 분리. 소요 시간을 에피소드 지속시간으로 바꾸어 말하지 않음 | `obsessiveDailyTimeBurdenIsNotDescribedAsEpisodeDuration`, `moodAnxietyOcdAndSocialPromptsMatchTheirResponseMetrics` | 추가 반영: 동일 IMPACT 척도 4개 주제의 중앙 범주 대비를 생성하고 OCD-13 하루 시간 부담(DURATION)은 별도 축으로 유지. 시간과 주제 부담의 인과·상관은 추정하지 않음 |
| 사회적 상황 긴장·회피 (121) | 평가·대화·발표·회피의 5단계 복합 영향 범주 대비 | 서열형 응답의 산술 평균 대신 중앙 범주·고유한 양끝 비교 | `reviewedSocialAnxietyReportComparesOrdinalCompositeImpactCategories`, 고유 endpoint/evidence gate 테스트 | 현 구조 유지. 긴장·회피·신체 반응을 같은 구성개념으로 뭉치지 않는지 확인 |
| 애착 패턴 (122) | 관계 불안과 친밀감 회피의 독립된 두 축 조합 | 두 축을 합성 점수나 단일 애착 유형으로 강제하지 않음. 선택 관계 맥락 유지 | `attachmentAnxietyAndIntimacyAvoidanceAreNotCollapsedIntoOneNarrativeScore`, 별도 그래프 축 테스트 | 현 구조 유지. 관계 맥락별 결과 표현 검수 |
| 자존감·자기존중감 (123) | 자기 수용·신뢰·실수 후 자기 대우·외부 평가 영향 중 자원별 차이와 근거 기반 이야기 | 자원 신호를 인격 결함으로 바꾸지 않음. 반복 근거·측정 범주가 부족하면 이야기 미생성 | `reviewedSelfEsteemReportComparesOrdinalResourceCategories`, `supportedSelfViewResourcesProduceDistinctGeneralAndProfessionalStorySections` | 자원 이야기의 문장 다양성과 실제 문항 근거 연결 검수 |
| 스트레스·부담감 (124) | 반복되는 부담과 별도 회복 자원 사이의 대비 | 회복 자원은 부담 점수에 합산하지 않음. 부담 근거가 충분할 때만 회복 이야기와 연결 | `stressReportConnectsRepeatedBurdenWithSeparateRecoveryResources`, `everyReviewedResourceStoryHasItsOwnPracticalActionAndPositiveOutcome` | 현 구조 유지. 회복 자원과 부담 신호의 인과를 단정하지 않는지 확인 |
| 번아웃·소진 패턴 (125) | 에너지·거리감·집중·정서 영역의 빈도 차이와 역할 맥락 | 선택한 주된 역할이 있을 때만 역할 기반 비교. 5단계 빈도 중앙값 사용 | `reviewedBurnoutReportUsesRoleGatedOrdinalFacetMedians`, 역할/evidence gate 테스트 | 현 구조 유지. 역할 미선택 시 역할 가정이 생기지 않는지 확인 |
| 수면 패턴·수면의 질 (126) | 잠들기·유지, 리듬·환경, 회복감, 낮 기능 사이의 상대 빈도 | 5단계 범주형 빈도. 평균·양끝 집중이 중앙값 비교를 왜곡하지 않도록 함 | `reviewedSleepReportComparesOrdinalExperienceFrequencyCategories`, `reviewedSleepFrequencyContrastRejectsPolarizedFacetAverages` | 현 구조 유지. 수면 시간과 수면의 질을 같은 값으로 취급하지 않는지 확인 |
| 음주 습관·생활 영향 (127) | 빈도·양·동기·조절·다음 날 영향의 서로 다른 장면 | QUANTITY와 FREQUENCY 분리. 상황·조절 맥락 및 안전 문항은 점수에 합산하지 않음 | `alcoholQuantityMetricUsesDrinkAmountLanguageInReports`, 상황/조절 context-only 및 안전 가이드 테스트 | 추가 반영: 동일 월간 FREQUENCY 척도의 빈도·동기·조절 3개 영역 대비. ALC-11/20은 OCCURRENCE_COUNT로 분리하고 양·안전·다음 날 혼합 metric은 비교에서 제외 |
| 식습관·섭식 패턴 (128) | 식사 리듬·감정·사회적 단서·제한/조절 경험의 구분 | 안전 문항 별도 처리. 자원·맥락 항목은 점수화 근거가 부족하면 독립 facet으로 보존 | `eatingResourceItemsRemainSeparateLimitedEvidenceFacets`, `eatingRestrictionAndAlcoholControlUseTheirOwnNarrativeScenes` | 추가 반영: 동일 4주 FREQUENCY 척도의 감정·외부 단서·제한/조절 3개 영역 대비. 몸의 신호 자원, 패턴 endorsement, 안전 확인은 별도 유지 |
| 공황 반응 (129) | 월별 경험 빈도와 세부 영역의 중앙 범주 대비 | 촉발 상황·최고조 시점은 context-only. 사건·발생 시점·횟수를 임의로 추정하지 않음 | `reviewedPanicReportUsesOrdinalMonthlyFrequencyFacetMedians`, trigger/peak context-only 테스트 | 현 구조 유지. context-only 답변이 점수·발생 사실로 변환되지 않는지 확인 |
| 외상 후 스트레스 반응 (130) | 재경험·회피·정서 변화·경계/각성의 복합 영향 범주 대비 | 경험 맥락 gate가 있을 때만 비교. 맥락 전용 답변을 증상 점수로 합산하지 않음 | `reviewedTraumaReportComparesOnlyCompositeDiscomfortAndImpactCategories`, `reviewedTraumaImpactContrastRequiresBothContextGates` | 현 구조 유지. 사건의 구체적 내용을 추측하지 않는지 확인 |
| 양극성 기분 변화 (131) | 기분·에너지·수면, 생각·말·활동, 충동·결과, 지속·반복의 시간 구조 | 같은 시기/다른 시기, 연간 횟수, 지속시간, 외부 관찰을 분리. 미상 횟수는 만들지 않음 | `bipolarNarrativeSeparatesSamePeriodFromDifferentPeriods`, 연간 횟수·기간·불확실 응답 테스트 | 추가 감사 완료: OCCURRENCE_COUNT(개별 변화 경험), OBSERVATION_COUNT(주변 관찰), DURATION(지속 기간), IMPACT(생활 영향), context-only 시간 관계를 각각 분리한다. 새 태그·문항 추가는 불필요하며 기존 검증을 유지 |
| 경계선 성격 특성 (BPD) | 감정·관계·자기 이미지·충동의 5단계 동의 범주 대비 + 감정 회복을 돕는 자기보고 맥락 | 서열형 범주 중앙값과 고유 endpoint만 비교. BPD-25 회복 방법은 CONTEXT_ONLY이며 점수·그래프·유형 판정에 합산하지 않고 실제 효과를 입증하지 않음. 진단·고정 성격 유형 아님 | `reviewedBorderlineReportComparesOrdinalSelfDescriptionCategories`, 고유 endpoint/evidence gate 테스트, `borderlineRecoveryResourceIsContextOnlyAndDoesNotClaimAnUnmeasuredEffect` | BPD-25 선택 범주가 일반/전문에 비점수 맥락으로만 나타나고 효과를 단정하지 않는지 검증 |
| 감정 표현 (133) | 감정 알아차림·이름 붙이기와 타인에게 표현·조절 사이의 기술 단계 간격 | 각 facet에 반복 점수화 근거가 있을 때만 내면 이해와 대인 전달을 비교 | `emotionSkillGapNarrative` 구현, `emotionExpressionReportQualityAndGeneralProfessionalDistinctness` | 자원 story 매칭과 단계 간격의 문장 중복 여부 검수 |
| 공감 능력 (134) | 관점 수용·정서 공감·공감 상황의 불편감·경계·회복 자원의 조합 | 불편감과 회복 자원은 별도. 경계 story는 지정된 4개 문항의 높은 자원 신호가 모두 필요 | `empathyBoundaryStoryRequiresAllFourSpecificHighResourceItems`, `empathyRecoveryDiscoverySeparatesEmotionalBurdenFromRecoveryResource` | 현 구조 유지. 공감과 정서적 압도, 회복 능력을 혼동하지 않는지 확인 |
| 자폐 스펙트럼 특성 (135) | 사회적 의사소통·변화/예측·관심·감각 특성과 발달 시기·현재 기능 영향의 분리 | 발달 맥락과 기능 영향은 별도. 특성 점수를 진단으로 표현하지 않음 | `autismOverviewSeparatesNeutralTraitsFromFunctionalImpact`, `autismDevelopmentalContextAndFunctionalImpactRemainSeparateGraphGroups` | 추가 감사 완료: 중립적 특성(AGREEMENT), 발달 시기/다환경 맥락, 현재 기능 영향(IMPACT)을 분리하고 진단 추론을 금지한다. AUT-15/16의 발달 맥락과 AUT-17/22/23의 기능 영향이 별도 서술·그래프 축으로 유지됨. 새 태그·문항 추가는 불필요 |

## 2. 태그 체계 1차 감사

- `AssessmentEvidenceTagger.forDraft`는 질문 domain에서 `facetId/facetLabel`을 만들고, 프롬프트의 일반 단서로 `contextTags`를 부여한다. 이 facet·meaning·metric 조합은 현재 15개 CORE_PATTERN 혼합 응답 경로의 근거가 된다.
- 문항별 `semanticTags`는 현재 `draftSemanticTags`에서 EMP·EMO·ATT 계열을 중심으로 명시 매핑된다. NBTI/ADHD/사이코패시 및 118–131, 135의 다수 문항은 의미 태그 대신 facet ID, question ID, metric, meaning을 사용한다.
- 이는 즉시 점수 결함을 뜻하지 않는다. 현재 core-pattern 발견은 facet·metric·meaning으로 작동한다. 다만 120 강박, 127 음주, 128 섭식, 131 양극성, 135 자폐 등에서 추가적인 주제 간 관계를 발견으로 만들려면 구체적 관계 태그가 필요한지 별도 판단해야 한다.
- 태그를 채우기 위한 일괄·장식성 태깅은 하지 않는다. 각 태그는 해석할 관계, 필요한 반복 문항 수, 허용되는 서술, 금지되는 추론을 함께 정의하고 테스트할 때만 추가한다.
- 질문을 추가하는 경우도 같은 원칙을 적용한다. 기존 문항으로 구분할 수 없는 특별 발견이 구체적으로 정의된 경우에만 최소 문항을 보완한다.

## 3. 공통 검증 상태와 남은 단계

- 일반·전문 42개 출력의 카드 생성/비어 있지 않은 본문 테스트 존재.
- OneStage 3개 + Draft 18개 전량 미응답 fixture에서 측정 도메인·개인화 발견이 억제되고 근거 부족 안내가 유지되는 회귀 테스트 통과.
- OneStage 3개 + Draft 18개 단일 응답 fixture에서 영역 간 비교·반복 패턴·자원 스토리·전문 분포 프로필이 생성되지 않는 회귀 테스트 통과. Draft 단일 finding은 INSUFFICIENT/evidenceCount=1로 보존.
- OneStage 3개 + Draft 18개 두 응답 fixture에서 영역 간 비교·반복 패턴·story·전문 분포 프로필이 생성되지 않는 회귀 테스트 통과. Draft 단일 facet finding은 INSUFFICIENT/evidenceCount=2로 보존하며 18개 전체를 검토 또는 적격 facet 부재로 분류.
- 일반·전문 42개 출력에 검사 과정 메타 표현 8종 금지 회귀 가드 추가 및 CI 통과.
- Draft 18개 전체에서 최소/최대 해석 응답에 따라 일반·전문 서술이 달라지는 테스트 통과.
- 반복 비자원 facet이 있는 Draft 15개에서 혼합 응답이 세부 발견으로 이어지는 테스트 통과. 자원 중심 3개는 별도 이야기 매칭 경로로 검증.
- 21개 프로필의 문항·facet coverage, 역채점 raw/interpreted signal 분리, context/safety 비합산 테스트 존재.
- 벡터 그래프의 metric/meaning 그룹 분리, ordinal route의 mean tile 제외, narrative와 동일 대비 그래프 캡션 중복 억제 테스트 존재.
- 미실시: APK 패키징, 실제 Android 기기/에뮬레이터 렌더링, 42개 화면의 카드 높이·간격·긴 문장 줄바꿈·스크롤·그래프 가독성 확인.
- 추가 소스 감사 완료: 120/127/128의 동일 척도 특별 발견과 metric 경계를 보강했고, 131/135는 기존의 시간·발달·기능 구분과 회귀 테스트가 충분해 불필요한 태그·문항 추가를 하지 않았다.
- 다음 우선순위: 21개 전반의 저근거·미응답·반대 신호·일반/전문 중복을 실제 생성 문장으로 검수한다. APK 패키징과 실제 Android 화면의 42개 출력 시각 QA도 별도 수행한다.


## 4. 2026-12-27 — 일반·전문 실제 생성 본문 42개 1차 감사

**감사 근거와 한계**
- 임시 `ReportTextAuditDumpTest`로 OneStage 3종 + Draft 18종에서 일반/전문 각 1개씩 총 42개 본문을 실제 생성 엔진으로 수집했다. Theme 2 validation run 3883, SHA `e8914cad000c0c5279a7953b18609e60fd9e4a2d`, completed/success.
- 모든 입력은 비교 가능한 대표 합성 fixture다. 실제 회원 데이터가 아니며, 각 검사의 가능한 모든 응답 조합·미응답·반대 신호를 전부 포함하지 않는다. 출력 수집 후 임시 harness와 Gradle 표준출력 설정을 제거했다.

| 검사 / 라우트 | 일반판에서 확인한 발견·강점 | 전문판 / 공통 문제 및 조치 |
|---|---|---|
| NBTI / 114 | 네 축의 서로 다른 조합을 대표 이름과 함께 설명 | 병렬 명사구 조사 오류를 동사 중심 문장으로 수정. 축별 실제 수치·균형은 기존 테스트가 보호하나 시각 렌더링은 미확인 |
| ADHD / 115 | 주의 유지·정리·시작·활동·반응 억제를 실행 흐름으로 연결 | 단계 문장 조사/보간 오류 및 이중 주어를 수정. 전문판은 영역 독립성과 측정 경계를 추가 |
| 사이코패시 / 116 | 보상·관계·정서·충동의 선택 경향을 서로 다른 측정 영역으로 유지 | 낙인 대신 선택 경향 언어 사용. 특별 발견의 개인화 깊이는 추가 검수 대상 |
| 우울감 / 118 | 기분·흥미·신체·생각·관계의 빈도 차이를 구분 | 전문판이 일반판 영역 문장을 그대로 반복하고 분포 설명을 덧붙이는 구조가 관찰됨 |
| 불안 / 119 | 걱정·긴장·초조·회피의 상대적 빈도 대비 | 순서형 중앙 범주 비교는 적절하나 전문판 영역 문장 반복이 큼 |
| 강박 / 120 | 불편감·생활 영향과 하루 중 반복 사고/행동 시간 부담을 별도 지표로 구분 | 시간 부담을 사건 지속 기간으로 오해하지 않는 경계는 양호. 전문판의 일반 문장 반복 개선 필요 |
| 사회적 긴장 / 121 | 긴장·불편과 행동·참여 영향이 결합된 응답으로 설명 | 복합 척도를 두 개의 독립 점수처럼 분해하지 않는 경계는 양호. 전문판 문장 반복 개선 필요 |
| 애착 / 122 | 관계 불안과 친밀감 회피를 독립 축으로 설명 | 전문 문구의 `점수화 근거이` 조사 오류를 polisher에서 수정하고 raw/final 계층 회귀 테스트 추가 |
| 자존감 / 123 | 자기 수용·판단 신뢰·실수 뒤 자기 대우·비교 영향을 실제 활용 장면과 연결 | 실생활 적용 예시는 강점. 전문판이 영역별 일반 문장을 재사용하는 구간이 남음 |
| 스트레스 / 124 | 부담·통제감·대처 자원·기능 영향을 구분 | 부담 facet만 높은 경우 기능 영향까지 함께 높다고 서술하던 결함을 실제 contrast facet별 문구 분기로 수정하고 회귀 테스트 추가 |
| 번아웃 / 125 | 역할 맥락과 에너지·거리·집중·정서 조절을 구분 | 역할 gate와 순서형 분포 설명은 유지. 전문판의 영역 문장 반복 개선 필요 |
| 수면 / 126 | 잠들기·유지·리듬·회복감·낮 기능을 서로 다른 측면으로 구분 | 빈도 범주 해석은 유지. 전문판의 일반 문장 반복 개선 필요 |
| 음주 / 127 | 빈도·양·상황·조절 시도·안전 정보를 분리 | 양과 빈도를 같은 metric으로 합치지 않고 안전 안내를 별도 유지. 전문판 반복 개선 필요 |
| 섭식 / 128 | 식사 리듬·감정/외부 단서·제한/조절·안전 정보를 분리 | 저근거·안전 분기 표현은 보수적으로 유지. 전문판 반복 개선 필요 |
| 공황 / 129 | 월간 경험 빈도와 세부 영역의 순서형 중앙 범주 대비 | 촉발 상황·최고조 시점은 context-only. `점수화 근거이` 조사 오류를 수정하고 최종 Draft report 테스트 추가 |
| 외상 반응 / 130 | 재경험·회피·정서 변화·경계/각성의 복합 영향 구분 | 맥락 gate와 불편감/기능 영향의 측정 경계는 유지. 전문판 영역 문장 반복 개선 필요 |
| 양극성 기분 변화 / 131 | 발생 횟수·주변 관찰·지속 기간·생활 영향·시간 관계를 분리 | 미상 횟수나 삽화를 추정하지 않는 경계는 양호. 전문판 반복 개선 필요 |
| 경계선 성격 특성 / 132 | 감정·관계·자기 이미지·충동의 순서형 동의 범주와 회복 맥락을 구분 | 회복 맥락은 점수/유형에 합산하지 않고 효과를 단정하지 않음. 전문판 반복 개선 필요 |
| 감정 표현 / 133 | 내면의 감정 이해와 대인 전달 사이의 기술 단계 간격이 구체적 발견 | `점수화 근거이` 조사 오류를 공통 polisher에서 수정하고 planner/panic 통합 테스트로 회귀 보호 |
| 공감 / 134 | 정서적 부담과 공감 후 회복 자원을 별도 구성으로 설명 | PERSONAL_RESOURCE 저근거 안내가 자원 수준과 일반화 근거를 혼동하던 문구를 장면 한정 근거로 수정하고 회귀 테스트 보강 |
| 자폐 특성 / 135 | 중립적 특성·발달 맥락·현재 기능 영향을 구분 | 발달/기능 정보의 비점수 경계는 유지. 전문판 영역 문장 반복 개선 필요 |

**공통 판정 및 다음 단계**
- 최초 42개 출력 감사에서 Draft 전문판이 `storyScene + storyLevel`을 일반판과 그대로 공유하는 문제가 확인됐다. 후속 구현에서 충분한 근거가 있는 전문판의 영역 문장을 `professionalDomainEvidenceSummary`로 교체해 metric/meaning별 점수화 근거 수·전체 수, 중앙 응답 범주 또는 평균, 척도별 해석 경계를 제공하도록 재설계했다. 일반판은 생활 장면 중심 서술을 유지하고 전문판은 장면 맥락 뒤에 별도 측정 요약을 제공한다. 저근거 facet은 의미별 경계 문장과 미점수화 항목 수를 유지하며 중복 caveat를 줄였다. 18개 Draft를 순회하는 일반/전문 문장·opening·scene 테스트와 route 118/126의 중앙 범주 테스트를 갱신했다. 코드/테스트는 run 3953·3956·3958 success로 검증됐다. 최신 실행계획 문서 갱신 HEAD의 CI run 3961은 진행 중이며, 전문판 변경 후 42개 전체 출력은 아직 재수집하지 않았다.
- NBTI/ADHD 조사 및 문장 연결, route 122/129/133의 `점수화 근거가` 조사, route 124의 근거 없는 기능 영향 결합, route 134의 저근거 자원 설명은 수정/테스트를 추가했다. 해당 변경의 CI 이력과 최신 SHA는 `docs/WORK_LOG.md` 및 `docs/CURRENT_WORK_STATE.md`를 따른다.
- 질문·태그 추가는 이 42개 대표 출력 감사만으로 결정하지 않았다. 21개 검사별 대중 질문, 기존 질문/태그의 구분 능력, 상충·저근거·미응답 조합을 별도 판정한 뒤 필요한 경우에만 추가한다.
- 그래프 데이터 계약·metric/meaning·축 분리·본문과 동일 대비 캡션 억제의 기존 자동 테스트는 확인되어 있다. 그러나 실제 Android 화면의 42개 카드/그래프 라벨·간격·줄바꿈·스크롤·가독성은 미검증이다.


## 5. 2026-12-27 — 전문판 refactor 후 실제 생성 본문 42개 2차 감사

**감사 근거**
- 임시 CI 감사 harness로 OneStage 3개(114–116) + Draft 18개(118–135)의 일반/전문 각 1개씩 총 42개 본문을 다시 생성했다. run 3987 / ID 52117721986 / SHA bd6457193ece5735b9198fcaa9fd2f1ea92a6605 completed/success; WORK_LOG 반영 HEAD run 3988 / ID 52117902976 / SHA 137d708bfcbd4cd770dc83a57d38e7d4c3560a2d completed/success. 두 run 모두 canonical source 검증과 unit-test CI 성공.
- 이 출력은 Draft 전문판의 storyLevel 반복을 metric·meaning별 근거량/중앙 범주/평균/해석 경계로 분리한 refactor와 후속 저근거 metric label 개선 이후의 실제 생성 결과다. 이전 1차 출력은 refactor 이전 구조 진단 근거로 보존한다.
- 감사 종료 후 임시 ReportTextAuditDumpTest.kt 및 app/build.gradle.kts의 showStandardStreams = true 설정을 제거했다. 제품 테스트/빌드 설정에 임시 출력 변경이 남지 않도록 clean HEAD CI를 별도 확인한다.

**2차 검수 판정 및 재현 결함 수정**
- Draft 전문판의 충분한 근거 영역은 일반판의 생활 장면·해석 문장을 반복하지 않고, metric/meaning별 점수화 근거 수/전체 수, 순서형 중앙 응답 범주 또는 비순서형 평균, 측정 의미의 경계를 제공한다. 저근거 영역은 의미별 metric label과 실제 근거량/전체 수를 표시하며, 자원·증상·패턴을 구분한다.
- route 120 강박은 IMPACT를 동일 5단계 복합 영향 범주의 중앙 응답 범주로 표시하고, OCD-13 하루 시간 부담은 별도 DURATION 지표로 유지한다. route 127 음주는 FREQUENCY·QUANTITY·OCCURRENCE_COUNT를 혼합하지 않고 분리한다. route 128 섭식은 SYMPTOM_EXPERIENCE 빈도와 PERSONAL_RESOURCE 자원 활용 빈도를 서로 다른 meaning으로 표시한다.
- 실제 출력에서 route 120의 복합 영향, route 127/128의 경험 빈도는 분포 profile이 중앙 범주를 사용하면서 영역별 전문 요약이 평균을 표시하는 불일치를 발견했다. ordinalNarrativeMedian에 OCD의 SYMPTOM_EXPERIENCE IMPACT/DURATION, ALC·ATE의 SYMPTOM_EXPERIENCE FREQUENCY를 추가했고, mixed 0/4 response regression reviewedOcdAlcoholAndEatingFacetsUseOrdinalMedianInProfessionalSummaries로 보호했다. route 120/127/128 전문 요약이 중앙 범주를 표시하고 평균을 사용하지 않는 것을 확인했다.
- 저근거 professional summary의 metric label을 자원 활용 빈도·자원 설명 동의·패턴 빈도·특성/패턴 동의 등 meaning에 맞게 분리하고 점수화 근거 수/전체 수를 포함한다. 일반판 metric 조사, NBTI/ADHD 문장 연결, 점수화 근거이 오류, 이전 저근거 generic label과 검사 과정 메타 표현은 42개 출력 감사에서 재현되지 않았다.
- 21개 검사별 특별 발견은 점수 요약만으로 강제하지 않는다. 같은 metric/meaning/timeframe을 공유하고 반복 근거가 충분한 경우에만 비교하며, 자원·안전·맥락 정보는 증상 점수와 분리한다. route 123/133/134의 자원·단계 간격 발견, route 131 시간 구조, route 135 발달 맥락/기능 영향 분리는 기존 측정 경계를 유지했다.

**검증 한계와 다음 단계**
- 42개 출력은 대표 합성 fixture다. 가능한 모든 응답 조합, 미응답·반대 신호, 실제 회원별 개인화 품질을 전부 증명하지 않는다.
- 미실시: 42개 실제 Android 카드·벡터 그래프 렌더링, 제목/축/범례·본문 설명의 화면 정합성, 줄바꿈·간격·카드 높이·스크롤·가독성 및 실기기 QA.
- 다음: 21개 검사별 대중 질문 3개와 기존 질문/태그의 측정 구분 능력을 실제 세부 facet·metric·meaning에 연결해 판정한다. 기존 질문으로 특별 발견을 충분히 구분하지 못하는 검사만 추가 태그/질문 필요성을 검토한다. 그래프 계약 테스트는 확인하되 실제 Android 화면은 별도 미검증으로 유지한다.


## 6. 2026-12-28 02:18:32 KST — 최신 42개 대표 출력 문장력 감사 현황

- 실제 생성 경로, 합성 fixture: audit SHA `2f4f65fbb8988aace8f2e7a745a07d39fda73a6d`, #4162 / 52142913835 성공, job 161235796938의 AUDIT_REPORTS_BEGIN/END 사이 21개 일반 + 21개 전문 본문 42개(추출 정리 후 총 57,149자). 아래 분량은 개행 포함 대표 텍스트 길이이며 품질 점수나 화면 높이는 아니다. 자동 금지 메타 표현 5개(이번 응답/이번 검사/응답을 살펴보면/답변을 살펴보면/답변을 바탕으로)는 해당 42개 출력에서 0회였으나 의미상 유사 표현 전부의 부재를 증명하지 않는다.
- 모든 행은 대표 일반·전문 문장 검수 상태 및 추가 보완 후보이며 전체 조합에 대한 완료 판정이 아니다. 122/123/134 10 facet 및 131 저근거 서술을 후속 SHA `62a957551b179fff94f5c2d0061c5926b82e0417`에서 개선하고 #4163 / 52143478202 canonical source 및 전체 단위 테스트 성공(BUILD SUCCESSFUL in 1m 57s) 확인. 새 세부 테스트로 문장/근거 회귀를 보호했지만 후속 SHA의 42개 본문 전량은 재수집하지 않았다. 임시 감사 테스트 제거 및 Gradle 원복 확인.

| 검사 | 일반/전문 문자 수 | 일반판 관찰 | 전문판 관찰 | 후속 판정·작업 |
|---|---:|---|---|---|
| 114 NBTI | 849/1874 | 유형→4축→두 조합 순서 보존; 4개 영역이 모두 '더 편안하게 선택하는 모습' 종결 | 전문판에 ±척도·근거수·분포 추가, 조합 해석 및 경계 문장 4회 반복 | 축별 말투와 전문 분포·조합의 추가 관점 개선 |
| 115 ADHD | 1532/2227 | 실행 과정의 시간 흐름과 각 단계별 조절 부담/도움 예시 확인; 결말에서 같은 영역 해석 반복 | 수치, 근거 수, 기능 구별은 보존; 분포 및 일반판 6단계 연결 문장 반복 | 중간·저근거에서는 과제/마감 영향 단정하지 않는지 다시 점검; 전문 반복 축소 |
| 116 사이코패시 특성 | 1148/1617 | 도덕·범죄 위험의 정체성 단정 없음; 관계, 보상, 행동 조절 분리; '선택 경향' 반복 | 4개 독립 지표 수치 및 분포, 비진단 경계 확인; 동일 분포 경계 반복 | 낮은 신호를 타인의 감정 이해 능력으로 과잉 확대하지 않는지 재검수 |
| 118 우울감·기분 변화 | 459/1485 | 기분/몸/생각/관계 구분; 4개 '이런 경험' 빈도 템플릿 | 최근 2주 중앙 범주·근거수, 분포·강도 구분; 4영역 동일 종결 | 주제별 빈도 문장, 특화 안전 경로·그래프 확인 |
| 119 불안·걱정 반응 | 579/1815 | 걱정 높은 빈도와 회피 낮은 빈도 대비; 4개 빈도 문장 동일 전개 | 중앙 범주·빈도 분포·비인과 경계 보존; 분포 반복 | 걱정/긴장/초조/회피 각 장면 고유 문장 개선 |
| 120 강박적 사고·행동 | 719/2122 | 오염/확인/침투/정돈의 복합 영향 대비, 하루 시간 부담 별도 | 중앙 범주 및 DURATION 분리; 내부 metric/ID 노출 | 일상 영향의 공통 후속 문장을 각 주제별 해석으로 교체, ID·영어 개발 용어 가독성 개선 |
| 121 사회적 상황 긴장·회피 | 649/2126 | 부정적 평가와 회피 대비, 복합 불편·행동 영향 경계 확인; 동일 '일상에 미친 영향' 전개 | 복합 영향 중앙 범주 및 독립 요소 해석 금지; 동일 caveat 반복 | 불편·참여 복합 척도를 유지한 고유 장면과 전문 설명 간결화 |
| 122 애착 | 521/1199 | 독립 축 조합 확인; 2개 영역 '이 설명' 반복 | 점수·분포·조합 임계 및 비유형 경계 확인; 조합 의미가 일반판과 중복 | 2 facet×5단계 개선 및 회귀 CI 이후 출력 확인 |
| 123 자존감 | 1071/1883 | 자기 수용과 비교 대비·실제 적용 장면 확인; 4개 모호한 자원 설명 반복 | 중앙 범주·근거수·맥락 명료화, 전문 활용 조건 존재; 상투적 비유 설명 반복 | 4 facet×5단계 개선 및 회귀 CI 이후 출력 확인 |
| 124 스트레스 | 790/1941 | 부담과 회복 자원 별도 유지; 공통 빈도 및 '대처 자원과 회복 여지 자원' 중복 | 부담과 자원 metric 분리 및 비인과 경계; 분포와 caveat 반복 | 빈도/자원 고유 서술 및 명사 중복 수정 |
| 125 번아웃 | 681/1997 | 역할 맥락과 에너지·정서 차이, 4개 '이런 경험' 반복 | 역할 맥락과 중앙 범주 보존; 분포·경계 반복 | 선택 역할 범위에서 구체적 소진 서술, 역할 추정 금지 |
| 126 수면 | 617/1926 | 밤/아침/낮 시간 흐름; 4개 '이런 경험' 반복 | 빈도 중앙 범주와 수면 리듬·환경 구분; 전문 분포 반복 | 수면 질·시간·주간 기능을 섞지 않는 영역 목소리 개선 |
| 127 음주 | 766/1637 | 빈도·양·맥락·안전 분리, 그러나 빈도 문장에 '날과 양'이 함께 쓰임 | 빈도 중앙 범주 및 양/횟수 별도 저근거 설명; 안전 별도 | 같은 장면에서 빈도/양 혼동을 줄이고 정확한 음주량 범주 언어 검수 |
| 128 식습관·섭식 | 717/1882 | 리듬/감정/외부/제한 분리; 자원/경험 빈도 문장 반복 | 빈도·자원·안전 분리, 분포 caveat 반복 | 체중·식사 조절을 모범/결함으로 평가하지 않는 주제별 문장, 안전 경계 유지 |
| 129 공황 | 789/2051 | 발생 빈도·최고조 시간·회복 분리; 4개 '이런 경험' 반복 | 중앙 범주, 시간 맥락 비점수화 및 임상 진단 한계 확인 | 신체 반응·재발 걱정·회피·회복의 구체적 의미 |
| 130 외상 후 스트레스 | 655/1847 | 사건 맥락 별도, 재경험·회피·정서·각성 각기 다른 경험; 반복 영향 문장 | 복합 영향 중앙 범주와 사건 기준·진단 경계 유지; 분포 caveat 반복 | 안전하고 존중하는 장면 표현, 원인·사건 추정 없이 개선 |
| 131 양극성 기분 변화 | 1288/2228 | 발생 수·기간·별도 저하 맥락 구별; 저근거 '선호' 개념 오류 | 발생/관찰/기간/영향 분리 및 비진단 경계, 저근거 '선호' 반복 | 저근거 개념 교정 후 CI 검증 및 시간 관계 문장 확인 |
| 132 경계선 성격 특성 | 566/1727 | 감정/관계/자기 이미지/충동 구분, 네 영역 '이 설명' 반복 | 순서형 중앙 범주·회복 맥락·비진단 명시; 분포 반복 | 관계·감정 어조와 중간 범주 의미를 고유하게 서술 |
| 133 감정 표현 | 1002/1549 | 4 facet 고유 서술 확인, 이해와 전달 차이 및 실제 적용 제안 | 4개 측정 수치, 두 탐색적 평균 관계·한계 및 추가 조건 | 현재 대표 검수에서 영역별 차별성 확인; 다른 조합/그래프 QA 미완료 |
| 134 공감 | 1267/1859 | 공감 관련 불편감 및 자원 분리, 4개 자원 반복과 저근거 영역 분리 확인 | 별도 자원 수치 및 부담/대처 1~2 근거 보존; 비유·조건 반복 | 4 facet×5단계 개선, 자원/별도 패턴 누락 없이 확인 |
| 135 자폐 스펙트럼 특성 | 1029/2463 | 중립 특성과 실제 기능 영향·발달 맥락 차이 보존; '이 설명' 4회 | 자기보고·기능 지표 분리, 발달 저근거 및 평가 경계; 분포 반복 | 특성별 비낙인 고유 서술, 기능/특성 단정 분리 |

- 공통 다음: 약한 근거·상충·미응답·안전 경계와 수치를 보호하면서 118–121의 일반 영역 문장부터 실제 질문 의미에 맞게 개선한다. 다음으로 124–130/132/135의 고유 서술·OneStage 전문 분포 반복과 그래프/본문 정합성을 검수한다. 질문·태그 추가는 실제 발견 후보에 부족한 근거가 확인될 때만 진행한다. Android 카드/벡터 그래프/실기기 렌더링, APK 및 전체 완료 게이트는 미검증.
