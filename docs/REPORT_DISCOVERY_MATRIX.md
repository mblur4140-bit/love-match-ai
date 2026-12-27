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
