// App page: N/A — ACTIVE 추가 18개 검사 공통 강점 서사 선별 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentNarrativePlannerTest {
    @Test fun emotionUnderstandingAndInterpersonalExpressionGapIsGroundedAndThresholded() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMOTION_TEST)!!
        fun report(innerSignal: Int, outerSignal: Int, answeredPerFacet: Int = 6): Pair<String, String> {
            val domainOrdinals = mutableMapOf<String, Int>()
            val answers = test.questions.map { question ->
                val internalDomain = question.domain in setOf("감정 알아차림", "감정에 이름 붙이기")
                val target = if (internalDomain) innerSignal else outerSignal
                val ordinal = (domainOrdinals[question.domain] ?: 0) + 1
                domainOrdinals[question.domain] = ordinal
                if (ordinal > answeredPerFacet) -1 else {
                    val rule = DraftAssessmentEngine.ruleFor(test, question)
                    rule.options.indexOfFirst { option ->
                        val raw = option.score ?: return@indexOfFirst false
                        val interpreted = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                        interpreted == target
                    }
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            return result.generalText to result.professionalText
        }
        val innerStrong = report(4, 0)
        assertTrue(innerStrong.first.contains("감정을 알아차리고 구체적인 말로 정리하는 내면의 이해 자원은 높은 편"))
        assertTrue(innerStrong.second.contains("내면 이해(감정 알아차림 6/6"))
        assertTrue(innerStrong.second.contains("대인 전달(타인에게 표현하기 4/4"))
        assertTrue(innerStrong.second.contains("각 영역에 3개 이상의 점수화 근거가 있을 때만 비교"))
        assertFalse(innerStrong.second.contains("점수화 근거이"))

        val outerStrong = report(0, 4)
        assertTrue(outerStrong.first.contains("대인 전달 자원은 높은 편"))

        val balanced = report(4, 4)
        assertFalse(balanced.first.contains("감정 이해와 전달의 간격"))

        val middle = report(4, 2)
        assertFalse(middle.first.contains("감정 이해와 전달의 간격"))

        val insufficient = report(4, 0, answeredPerFacet = 2)
        assertFalse(insufficient.first.contains("감정 이해와 전달의 간격"))
    }

    @Test fun evidenceWordingPolisherPreservesTheKoreanSubjectParticle() {
        val polished = AssessmentNarrativeStylePolisher.polish(
            "각 축에 6개 이상의 점수화 응답이 있을 때만 조합을 해석합니다."
        )
        assertTrue(polished.contains("점수화 근거가 있을 때만"))
        assertFalse(polished.contains("점수화 근거이"))
    }

    @Test fun limitedEvidencePolisherDoesNotRestoreGenericRepeatedDisclaimers() {
        val polished = AssessmentNarrativeStylePolisher.polish(
            "이번 응답은 해당 경험의 보고 수준을 보여주는 단서예요. " +
                "이번 응답은 활용 가능한 자원이나 기술에 관한 단서예요. " +
                "이번 응답은 특정 경험이나 선호 패턴에 관한 단서예요."
        )
        assertTrue(polished.contains("이 세부 장면의 경험은 영역 전체의 반복 양상으로 일반화하지 않습니다."))
        assertTrue(polished.contains("자원 신호는 해당 세부 주제에 한정해 해석하며"))
        assertTrue(polished.contains("이 세부 장면의 패턴은 안정된 선호"))
        assertFalse(polished.contains("아직 일부 장면에서만 뚜렷합니다"))
        assertFalse(polished.contains("활용 가능한 자원과 기술은 아직 일부 장면에서만"))
    }

    @Test fun attachmentAnxietyAndAvoidanceProduceFourDistinctGroundedCombinations() {
        val test = DraftAssessmentBank.byRoute(122)!!
        fun report(anxietySignal: Int, avoidanceSignal: Int, answeredPerAxis: Int = 12): Pair<String, String> {
            val answers = test.questions.map { question ->
                val axis = if (question.id.startsWith("ATT-A")) anxietySignal else avoidanceSignal
                val ordinal = question.id.takeLast(2).toInt()
                if (ordinal > answeredPerAxis) -1 else {
                    val rule = DraftAssessmentEngine.ruleFor(test, question)
                    rule.options.indexOfFirst { option ->
                        val raw = option.score ?: return@indexOfFirst false
                        val interpreted = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                        interpreted == axis
                    }
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
            val general = AssessmentNarrativeInsightComposer.compose(profile, professional = false)
            val professional = AssessmentNarrativeInsightComposer.compose(profile, professional = true)
            return general.joinToString(" ") to professional.joinToString(" ")
        }

        val highHigh = report(4, 4)
        assertTrue(highHigh.first.contains("가까워지고 싶은 마음과 거리를 두고 싶은 반응이 함께 높게 나타나요."))
        assertTrue(highHigh.second.contains("관계 불안은 12/12개 점수화 항목"))
        assertTrue(highHigh.second.contains("친밀감 회피는 12/12개 점수화 항목"))

        val highLow = report(4, 0)
        assertTrue("attachment highLow general: ${highLow.first}", highLow.first.contains("연결·확인을 찾는 반응은 높은 편"))
        assertFalse(highLow.first.contains("거리를 두고 싶은 반응이 함께 높게"))

        val lowHigh = report(0, 4)
        assertTrue(lowHigh.first.contains("속마음을 드러내거나 도움을 받는 상황에서는 거리를 확보"))

        val lowLow = report(0, 0)
        assertTrue(lowLow.first.contains("가까워짐과 개인 공간을 비교적 유연하게 조율"))

        val middle = report(2, 4)
        assertFalse(middle.first.contains("관계 불안과 친밀감 회피의 조합"))

        val insufficient = report(4, 0, answeredPerAxis = 5)
        assertFalse(insufficient.first.contains("관계 불안과 친밀감 회피의 조합"))
    }

    @Test fun repeatedBehaviorEvidenceCanBecomeACorePattern() {
        val profile = profile(listOf(facet("focus", "집중", "BEHAVIOR", listOf(1.0, 3.0, 4.0), 3)))
        val plan = AssessmentNarrativePlanner.plan(profile)
        assertEquals(AssessmentNarrativeInsightKind.CORE_PATTERN, plan.generalInsights.single().kind)
        assertEquals(3, plan.generalInsights.single().evidenceCount)
    }

    @Test fun supportedResourceEvidenceIsSelectedOnlyForTheExistingStoryMatcher() {
        val profile = profile(listOf(facet(
            "resource", "자기조절 자원", DraftSignalMeaning.PERSONAL_RESOURCE.name,
            listOf(3.0, 3.0, 3.0), 3
        )))
        val plan = AssessmentNarrativePlanner.plan(profile)
        assertEquals(1, plan.generalInsights.size)
        assertEquals(AssessmentNarrativeInsightKind.PERSONAL_RESOURCE, plan.generalInsights.single().kind)
        assertTrue(plan.generalInsights.none { it.kind == AssessmentNarrativeInsightKind.CORE_PATTERN })
    }

    @Test fun variableCorePatternsBecomeReadableGeneralAndProfessionalProse() {
        val profile = profile(listOf(facet("focus", "집중과 실행", "BEHAVIOR", listOf(0.0, 2.0, 4.0), 3)))
        val general = AssessmentNarrativeInsightComposer.compose(profile, professional = false)
        val professional = AssessmentNarrativeInsightComposer.compose(profile, professional = true)

        assertEquals(1, general.size)
        assertTrue(general.single().contains("경험이 거의 없는 때와 자주 나타나는 때가 함께 있어요."))
        assertEquals(1, professional.size)
        assertTrue(professional.single().contains("3개 지표는 0.00~4.00 범위에 분포하며, 평균은 2.00"))
        assertTrue(professional.single().contains("평균만으로 세부 양상의 차이를 대표하기 어렵습니다"))
    }

    @Test fun sameMeanAndRangeWithDifferentDistributionShapesProduceDifferentNarratives() {
        val polarized = profile(listOf(facet("focus", "집중과 실행", "BEHAVIOR", listOf(0.0, 0.0, 4.0, 4.0), 4)))
        val centered = profile(listOf(facet("focus", "집중과 실행", "BEHAVIOR", listOf(0.0, 2.0, 2.0, 4.0), 4)))

        assertEquals(polarized.facets.single().meanSignal, centered.facets.single().meanSignal)
        assertEquals(polarized.facets.single().signalRange, centered.facets.single().signalRange)

        val polarizedGeneral = AssessmentNarrativeInsightComposer.compose(polarized, professional = false).single()
        val centeredGeneral = AssessmentNarrativeInsightComposer.compose(centered, professional = false).single()
        val polarizedProfessional = AssessmentNarrativeInsightComposer.compose(polarized, professional = true).single()
        val centeredProfessional = AssessmentNarrativeInsightComposer.compose(centered, professional = true).single()

        assertNotEquals(polarizedGeneral, centeredGeneral)
        assertTrue(polarizedGeneral.contains("중간 정도의 빈도는 드문 편이에요"))
        assertTrue(centeredGeneral.contains("경험 빈도는 중간 수준이 중심이지만, 일부 세부 주제에서는 발생 빈도가 크게 달라져요."))
        assertNotEquals(polarizedProfessional, centeredProfessional)
        assertTrue(polarizedProfessional.contains("양끝 집중형"))
        assertTrue(centeredProfessional.contains("중간 수준의 값이 절반 이상을 차지하는 분포입니다."))
    }

    @Test fun psychopathyBehaviorPatternsUseChoiceLanguageInTheSharedComposer() {
        val baseFacet = facet(
            "self-centeredness", "자기중심성", "BEHAVIOR", listOf(0.0, 2.0, 4.0), 3
        )
        val behaviorFacet = baseFacet.copy(
            metric = EvidenceMetric.ENDORSED_BEHAVIOR,
            evidence = baseFacet.evidence.map { it.copy(metric = EvidenceMetric.ENDORSED_BEHAVIOR) }
        )
        val psychopathy = profile(listOf(behaviorFacet)).copy(assessmentId = "assessment-psychopathy")
        val general = AssessmentNarrativeInsightComposer.compose(psychopathy, professional = false).single()

        assertTrue(general.contains("선택 경향"))
        assertFalse(general.contains("실행이 수월한"))
        assertFalse(general.contains("실행이 쉽지 않은"))
    }

    @Test fun psychopathyDistributionUsesResponseLevelLanguageWithoutReportVerbs() {
        fun narrative(signals: List<Double>): String {
            val base = facet("behavior", "행동 선택", "BEHAVIOR", signals, signals.size)
            val behavior = base.copy(
                metric = EvidenceMetric.ENDORSED_BEHAVIOR,
                evidence = base.evidence.map { it.copy(metric = EvidenceMetric.ENDORSED_BEHAVIOR) }
            )
            return AssessmentNarrativeInsightComposer.compose(
                profile(listOf(behavior)).copy(assessmentId = "assessment-psychopathy"),
                professional = false
            ).single()
        }

        val low = narrative(listOf(0.0, 0.0, 0.0, 2.0))
        val high = narrative(listOf(2.0, 4.0, 4.0, 4.0))
        val mixed = narrative(listOf(0.0, 2.0, 2.0, 4.0, 4.0, 4.0))

        assertTrue(low.contains("해당 행동이나 선택 경향은 낮은 편이에요."))
        assertFalse(low.contains("낮게 보고한 응답"))
        assertTrue(high.contains("해당 행동이나 선택 경향은 높은 편이에요."))
        assertFalse(high.contains("높게 보고한 응답"))
        assertTrue(mixed.contains("세부 주제에 따라 해당 행동이나 선택 경향의 강도가 크게 달라져요."))
        assertFalse(mixed.contains("보고한 정도"))
    }

    @Test fun consistentBehaviorResponsesAreNotDescribedAsVariableInProfessionalNarrative() {
        for (assessmentId in listOf("assessment-psychopathy", "assessment-adhd")) {
            val base = facet("behavior", "행동 영역", "BEHAVIOR", listOf(0.0, 0.0, 0.0), 3)
            val behavior = base.copy(
                metric = EvidenceMetric.ENDORSED_BEHAVIOR,
                evidence = base.evidence.map { it.copy(metric = EvidenceMetric.ENDORSED_BEHAVIOR) }
            )
            val consistent = profile(listOf(behavior)).copy(assessmentId = assessmentId)
            // General does not repeat consistent signals already described by the domain.
            assertTrue(assessmentId, AssessmentNarrativeInsightComposer.compose(
                consistent, professional = false
            ).isEmpty())
            // Professional returns rendered strings, not paired narrative objects.
            val professional = AssessmentNarrativeInsightComposer.compose(
                consistent, professional = true
            ).single()
            assertTrue(assessmentId, professional.contains("행동 경험 값이 좁은 범위에 모여, 이번 영역 안에서 선택 경향은 비교적 일정합니다."))
            assertTrue(assessmentId, professional.contains("측정값이 낮은 구간에 상대적으로 많이 모인 분포입니다."))
            assertFalse(assessmentId, professional.contains("평균만으로 세부 양상의 차이를 대표하기 어렵습니다"))
            assertFalse(assessmentId, professional.contains("세부 주제 사이의 행동 경험 차이가 확인됩니다"))
        }
    }

    @Test fun professionalInterpretationLimitsNameTheMeasuredMetricAndAvoidOneUniversalDisclaimer() {
        data class Case(
            val assessmentId: String,
            val title: String,
            val meaning: String,
            val metric: EvidenceMetric,
            val signals: List<Double>,
            val expectedLimit: String
        )
        val cases = listOf(
            Case(
                "assessment-route-${Theme2Routes.BPD_TEST}", "관계 패턴 동의", "PATTERN_ENDORSEMENT",
                EvidenceMetric.AGREEMENT, listOf(0.0, 2.0, 4.0),
                "관계 패턴 동의의 동의 차이는 진술에 대한 반응을 보여 줄 뿐, 실제 행동이나 성격을 확정하지 않습니다."
            ),
            Case(
                "assessment-route-130", "외상 관련 생활 영향", "SYMPTOM_EXPERIENCE",
                EvidenceMetric.IMPACT, listOf(0.0, 2.0, 4.0),
                "외상 관련 생활 영향의 영향 차이는 생활에서 느끼는 부담의 상대적 차이를 보여 주며, 원인이나 임상적 심각도를 판정하지 않습니다."
            ),
            Case(
                "assessment-route-125", "회복 지연 경험", "SYMPTOM_EXPERIENCE",
                EvidenceMetric.FREQUENCY, listOf(0.0, 2.0, 4.0),
                "회복 지연 경험의 빈도 차이는 경험이 나타난 정도를 보여 줄 뿐, 그 원인이나 진단을 설명하지 않습니다."
            ),
            Case(
                "assessment-nbti", "관계 선택 방향", "PREFERENCE",
                EvidenceMetric.DIRECTIONAL_PREFERENCE, listOf(-2.0, 0.0, 2.0),
                "관계 선택 방향의 선호 방향은 선택 경향을 보여 주며, 실제 행동이나 관계의 결과를 예측하지 않습니다."
            ),
            Case(
                "assessment-synthetic", "집중 유지", "IMPACT",
                EvidenceMetric.IMPACT, listOf(0.0, 2.0, 4.0),
                "집중 유지에서 나타난 측정 차이만으로 특정 상황의 원인이나 고정된 특성을 단정할 수 없습니다."
            )
        )

        val renderedLimits = cases.map { case ->
            val base = profile(listOf(
                facet("metric-boundary", case.title, case.meaning, case.signals, case.signals.size)
            )).copy(assessmentId = case.assessmentId)
            val measured = base.facets.map { facet ->
                facet.copy(
                    metric = case.metric,
                    evidence = facet.evidence.map { it.copy(metric = case.metric) }
                )
            }
            val report = AssessmentNarrativeInsightComposer.compose(
                base.copy(facets = measured, evidence = measured.flatMap { it.evidence }),
                professional = true
            ).single()
            assertTrue("${case.metric}: $report", report.contains(case.expectedLimit))
            case.expectedLimit
        }

        assertEquals(cases.size, renderedLimits.distinct().size)
    }

    @Test fun consistentProfessionalInterpretationsUseMetricSpecificBoundaries() {
        data class Case(
            val assessmentId: String,
            val title: String,
            val meaning: String,
            val metric: EvidenceMetric,
            val expected: String
        )
        val cases = listOf(
            Case(
                "assessment-route-${Theme2Routes.BPD_TEST}", "관계 패턴 동의", "PATTERN_ENDORSEMENT",
                EvidenceMetric.AGREEMENT, "동의 범주가 좁게 모여 제시된 설명 사이의 반응 차이는 크지 않습니다."
            ),
            Case(
                "assessment-route-130", "외상 관련 생활 영향", "SYMPTOM_EXPERIENCE",
                EvidenceMetric.IMPACT, "영향 범주가 좁게 모여 이 영역에서 다룬 생활 부담의 차이는 크지 않습니다."
            ),
            Case(
                "assessment-route-125", "회복 지연 경험", "SYMPTOM_EXPERIENCE",
                EvidenceMetric.FREQUENCY, "경험 빈도 범주가 좁게 모여 이 영역의 장면 사이에 큰 차이는 없습니다."
            ),
            Case(
                "assessment-synthetic", "일상 부담", "IMPACT",
                EvidenceMetric.IMPACT, "생활 영향 값이 좁은 범위에 모여, 이번 영역 안의 부담 수준은 비교적 고른 편입니다."
            ),
            Case(
                "assessment-nbti", "관계 선택 방향", "PREFERENCE",
                EvidenceMetric.DIRECTIONAL_PREFERENCE, "선호 방향 값이 좁은 범위에 모여, 이 영역에서 다룬 선택 기준은 비교적 일정합니다."
            )
        )

        cases.forEach { case ->
            val base = profile(listOf(
                facet("consistent-metric", case.title, case.meaning, listOf(2.0, 2.0, 2.0), 3)
            )).copy(assessmentId = case.assessmentId)
            val measured = base.facets.map { facet ->
                facet.copy(
                    metric = case.metric,
                    evidence = facet.evidence.map { it.copy(metric = case.metric) }
                )
            }
            val report = AssessmentNarrativeInsightComposer.compose(
                base.copy(facets = measured, evidence = measured.flatMap { it.evidence }),
                professional = true
            ).single()
            assertTrue("${case.metric}: $report", report.contains(case.expected))
            assertFalse(report.contains("측정값의 범위가 좁아 해당 영역 안에서 양상이 비교적 일정합니다."))
        }
    }

    @Test fun centeredGeneralNarrativesNameTheMeasuredMetric() {
        val frequency = profile(listOf(
            facet("frequency", "경험 빈도", "SYMPTOM_EXPERIENCE", listOf(0.0, 2.0, 2.0, 4.0), 4)
        ))
        val frequencyGeneral = AssessmentNarrativeInsightComposer.compose(frequency, professional = false).single()

        val preferenceBase = facet(
            "preference", "선호 방향", "PREFERENCE", listOf(-2.0, 0.0, 0.0, 2.0), 4
        )
        val preferenceFacet = preferenceBase.copy(
            metric = EvidenceMetric.DIRECTIONAL_PREFERENCE,
            evidence = preferenceBase.evidence.map { it.copy(metric = EvidenceMetric.DIRECTIONAL_PREFERENCE) }
        )
        val preference = profile(listOf(preferenceFacet))
        val preferenceGeneral = AssessmentNarrativeInsightComposer.compose(preference, professional = false).single()

        assertTrue(frequencyGeneral.contains("경험 빈도는 중간 수준이 중심이지만, 일부 세부 주제에서는 발생 빈도가 크게 달라져요."))
        assertTrue(preferenceGeneral.contains("중간 선택이 중심이지만, 일부 세부 주제에서는 선호 방향이 크게 달라져요."))
        assertFalse(preferenceGeneral.contains("경험의 정도"))

        val behaviorBase = facet(
            "behavior", "실행 수월함", "BEHAVIOR", listOf(0.0, 2.0, 2.0, 4.0), 4
        )
        val behaviorFacet = behaviorBase.copy(
            metric = EvidenceMetric.ENDORSED_BEHAVIOR,
            evidence = behaviorBase.evidence.map { it.copy(metric = EvidenceMetric.ENDORSED_BEHAVIOR) }
        )
        val behaviorProfile = profile(listOf(behaviorFacet)).copy(assessmentId = "assessment-adhd")
        val behaviorGeneral = AssessmentNarrativeInsightComposer.compose(behaviorProfile, professional = false).single()
        assertTrue(behaviorGeneral.contains("실행의 수월함은 중간 수준이 중심이지만, 일부 세부 주제에서는 어려움의 크기가 달라져요."))
    }

    @Test fun oneSidedDirectionalPreferenceUsesAxisDirectionRatherThanStrength() {
        fun preference(signals: List<Double>): String {
            val base = facet("preference", "선호 방향", "PREFERENCE", signals, signals.size)
            val directional = base.copy(
                metric = EvidenceMetric.DIRECTIONAL_PREFERENCE,
                evidence = base.evidence.map {
                    it.copy(metric = EvidenceMetric.DIRECTIONAL_PREFERENCE)
                }
            )
            return AssessmentNarrativeInsightComposer.compose(
                profile(listOf(directional)).copy(assessmentId = "assessment-nbti"),
                professional = false
            ).single()
        }

        val negativeSignals = listOf(-2.0, -2.0, -1.0, 0.0)
        val positiveSignals = listOf(0.0, 1.0, 2.0, 2.0)
        val negative = preference(negativeSignals)
        val positive = preference(positiveSignals)

        assertTrue(negative.contains("한쪽 방향의 선호가 여러 세부 주제에서 더 자주 나타나요."))
        assertFalse(negative.contains("음의 방향 선호"))
        assertFalse(negative.contains("선호의 강도가 낮거나 균형에 가까운"))
        assertTrue(positive.contains("한쪽 방향의 선호가 여러 세부 주제에서 더 자주 나타나요."))
        assertFalse(positive.contains("양의 방향 선호"))
        assertFalse(positive.contains("선호의 강도가 낮거나 균형에 가까운"))

        fun professional(signals: List<Double>): String {
            val base = facet("preference", "선호 방향", "PREFERENCE", signals, signals.size)
            val directional = base.copy(
                metric = EvidenceMetric.DIRECTIONAL_PREFERENCE,
                evidence = base.evidence.map {
                    it.copy(metric = EvidenceMetric.DIRECTIONAL_PREFERENCE)
                }
            )
            return AssessmentNarrativeInsightComposer.compose(
                profile(listOf(directional)).copy(assessmentId = "assessment-nbti"),
                professional = true
            ).single()
        }
        assertTrue(professional(negativeSignals).contains("음의 방향 선호가 중심을 이루는 분포입니다."))
        assertTrue(professional(positiveSignals).contains("양의 방향 선호가 중심을 이루는 분포입니다."))

        val polarizedSignals = listOf(-2.0, -2.0, 2.0, 2.0)
        assertTrue(preference(polarizedSignals).contains("서로 반대되는 선호가 뚜렷하게 나타나며, 중간 선택은 드문 편이에요."))
        assertTrue(professional(polarizedSignals).contains(
            "음의 방향과 양의 방향 선호가 함께 나타나고 중간 선택은 드문 양끝 집중형입니다."
        ))
    }

    @Test fun oneSidedExtremeResponsesAreNotPolarized() {
        val low = profile(listOf(facet("focus", "집중과 실행", "BEHAVIOR", listOf(0.0, 0.0, 0.0, 0.0), 4)))
        val high = profile(listOf(facet("focus", "집중과 실행", "BEHAVIOR", listOf(4.0, 4.0, 4.0, 4.0), 4)))
        val lowProfessional = AssessmentNarrativeInsightComposer.compose(low, professional = true).single()
        val highProfessional = AssessmentNarrativeInsightComposer.compose(high, professional = true).single()

        assertTrue(lowProfessional.contains("측정값이 낮은 구간에 상대적으로 많이 모인 분포입니다."))
        assertFalse(lowProfessional.contains("양끝 집중형"))
        assertTrue(highProfessional.contains("측정값이 높은 구간에 상대적으로 많이 모인 분포입니다."))
        assertFalse(highProfessional.contains("양끝 집중형"))
    }

    @Test fun rareOppositeEndAnswersDoNotBecomeASecondConcentration() {
        fun texts(values: List<Double>, metric: EvidenceMetric): Pair<String, String> {
            val base = facet("facet", "측정 영역", "BEHAVIOR", values, values.size)
            val measured = base.copy(
                metric = metric,
                evidence = base.evidence.map { it.copy(metric = metric) }
            )
            val input = profile(listOf(measured))
            return AssessmentNarrativeInsightComposer.compose(input, professional = false).single() to
                AssessmentNarrativeInsightComposer.compose(input, professional = true).single()
        }

        val low = texts(listOf(0.0, 0.0, 0.0, 0.0, 4.0), EvidenceMetric.FREQUENCY)
        assertTrue(low.first.contains("이런 경험은 드물게 나타나는 편이에요"))
        assertTrue(low.first.contains("다만 1개 세부 주제에서는 자주 경험하는 모습이 나타나요."))
        assertTrue(low.second.contains("측정값이 낮은 구간에 상대적으로 많이 모인 분포"))
        assertTrue(low.second.contains("낮은 측정값과 높은 측정값이 함께 나타나 평균만으로 세부 양상의 차이를 대표하기 어렵습니다."))
        assertFalse(low.second.contains("양끝 집중형"))

        val high = texts(listOf(0.0, 4.0, 4.0, 4.0, 4.0), EvidenceMetric.FREQUENCY)
        assertTrue(high.first.contains("이런 경험은 자주 나타나는 편이에요"))
        assertTrue(high.first.contains("다만 1개 세부 주제에서는 드물게 경험하는 모습이 나타나요."))
        assertTrue(high.second.contains("측정값이 높은 구간에 상대적으로 많이 모인 분포"))
        assertFalse(high.second.contains("양끝 집중형"))

        val minority = texts(List(8) { 0.0 } + listOf(4.0, 4.0), EvidenceMetric.FREQUENCY)
        assertFalse(minority.second.contains("양끝 집중형"))

        val preference = texts(listOf(-2.0, -2.0, -2.0, -2.0, 2.0), EvidenceMetric.DIRECTIONAL_PREFERENCE)
        assertTrue(preference.second.contains("음의 방향 선호가 중심을 이루는 분포"))
        assertFalse(preference.second.contains("양끝 집중형"))
        assertTrue(preference.first.contains("다만 1개 세부 주제에서는 반대 방향의 선호가 나타나요."))

        val genuine = texts(listOf(0.0, 0.0, 4.0, 4.0), EvidenceMetric.FREQUENCY)
        assertTrue(genuine.second.contains("양끝 집중형"))
    }

    @Test fun middleDominantResponsesDoNotInventBothEnds() {
        val profile = profile(listOf(
            facet("focus", "집중과 실행", "BEHAVIOR", listOf(0.0, 2.0, 2.0, 2.0), 4)
        ))
        val general = AssessmentNarrativeInsightComposer.compose(profile, professional = false).single()
        val professional = AssessmentNarrativeInsightComposer.compose(profile, professional = true).single()

        assertTrue(general.contains("중간 수준이 중심을 이루고 있어요."))
        assertFalse(general.contains("양끝의 선택도 함께 나타나요"))
        assertTrue(professional.contains("중간 수준의 값이 절반 이상을 차지하는 분포입니다."))
        assertFalse(professional.contains("양끝 응답도 함께 포함된 분포"))
    }

    @Test fun mixedResponsesWithoutContextTagsDescribeQuestionDifferencesNotSituationalCauses() {
        val cases = listOf(
            EvidenceMetric.FREQUENCY to "경험 빈도는 대체로 비슷하지만, 일부 세부 주제에서는 더 자주 나타나요.",
            EvidenceMetric.OCCURRENCE_COUNT to "변화가 나타나는 횟수는 대체로 비슷하지만, 세부 주제에 따라 차이가 있어요.",
            EvidenceMetric.OBSERVATION_COUNT to "주변에서 변화를 알아차리는 일은 대체로 비슷하지만, 세부 주제에 따라 차이가 있어요.",
            EvidenceMetric.IMPACT to "일상에 미치는 영향은 대체로 비슷하지만, 세부 주제에 따라 무게가 달라져요.",
            EvidenceMetric.DURATION to "경험이 이어지는 시간은 대체로 비슷하지만, 세부 주제에 따라 지속 시간이 달라져요.",
            EvidenceMetric.EXPERIENCE_INTENSITY to "경험이 다가오는 강도는 대체로 비슷하지만, 세부 주제에 따라 체감 강도가 달라요.",
            EvidenceMetric.ENDORSED_BEHAVIOR to "실행의 수월함은 대체로 비슷하지만, 세부 주제에 따라 차이가 있어요."
        )
        cases.forEach { (metric, expected) ->
            val base = facet("facet", "측정 영역", "BEHAVIOR", listOf(1.0, 3.0, 3.0, 2.0, 2.0), 5)
            val measured = base.copy(
                metric = metric,
                evidence = base.evidence.map { it.copy(metric = metric) }
            )
            val assessmentId = if (metric == EvidenceMetric.ENDORSED_BEHAVIOR) {
                "assessment-adhd"
            } else {
                "assessment-route-118"
            }
            val report = AssessmentNarrativeInsightComposer.compose(
                profile(listOf(measured)).copy(assessmentId = assessmentId),
                professional = false
            ).single()
            assertTrue("$metric: $report", report.contains(expected))
            assertFalse("$metric invented context: $report", report.contains("상황에 따라"))
            assertFalse("$metric invented time variation: $report", report.contains("때에 따라"))
        }
    }

    @Test fun sameOpposingPreferenceDirectionWithDifferentStrengthGetsDifferentGeneralNarratives() {
        fun preferenceProfile(signals: List<Double>): AssessmentEvidenceProfile {
            val base = facet("preference", "선호 방향", "PREFERENCE", signals, signals.size)
            val preferenceFacet = base.copy(
                metric = EvidenceMetric.DIRECTIONAL_PREFERENCE,
                evidence = base.evidence.map { it.copy(metric = EvidenceMetric.DIRECTIONAL_PREFERENCE) }
            )
            return profile(listOf(preferenceFacet))
        }

        val broad = AssessmentNarrativeInsightComposer.compose(
            preferenceProfile(listOf(-2.0, 0.0, 2.0)), professional = false
        ).single()
        val moderate = AssessmentNarrativeInsightComposer.compose(
            preferenceProfile(listOf(-1.0, 0.0, 1.0)), professional = false
        ).single()

        assertNotEquals(broad, moderate)
        assertTrue(broad.contains("큰 폭으로 나타나며"))
        assertTrue(moderate.contains("강도 차이는 비교적 완만해요"))
    }

    @Test fun safetyAndContextOnlyFacetsNeverBecomeCorePatternProse() {
        val safetyBase = facet("safety", "안전 확인", DraftSignalMeaning.SAFETY_CHECK.name, listOf(0.0, 4.0, 4.0), 3)
        val safety = safetyBase.copy(evidence = safetyBase.evidence.map { it.copy(isSafetySignal = true) })
        val context = facet("context", "맥락 정보", DraftSignalMeaning.CONTEXT_ONLY.name, listOf(0.0, 4.0, 4.0), 3)
        val profile = profile(listOf(safety, context))

        assertTrue(AssessmentNarrativeInsightComposer.compose(profile, professional = false).isEmpty())
        assertTrue(AssessmentNarrativeInsightComposer.compose(profile, professional = true).isEmpty())
    }

    @Test fun unscoredEvidenceNeverEntersSelectedStoryEvidence() {
        val base = profile(listOf(facet("focus", "집중", "BEHAVIOR", listOf(3.0, 3.0, 3.0), 4)))
        val unscored = evidence("unscored", "focus", 0.0).copy(interpretedSignal = null)
        val updated = base.copy(
            facets = base.facets.map { it.copy(evidence = it.evidence + unscored) },
            evidence = base.evidence + unscored
        )
        val insight = AssessmentNarrativePlanner.plan(updated).generalInsights.single()
        assertEquals(3, insight.evidenceCount)
        assertEquals(setOf("focus-0", "focus-1", "focus-2"), insight.evidenceQuestionIds.toSet())
        assertFalse("unscored" in insight.evidenceQuestionIds)
    }

    @Test fun safetyEvidenceIsExcludedFromNarrativeCandidates() {
        val base = profile(listOf(facet("ordinary", "일반 영역", "BEHAVIOR", listOf(3.0, 3.0, 3.0), 3)))
        val safety = evidence("safety-question", "ordinary", 4.0).copy(
            meaning = DraftSignalMeaning.SAFETY_CHECK.name, isSafetySignal = true
        )
        val updated = base.copy(
            evidence = base.evidence + safety,
            facets = base.facets.map { it.copy(evidence = it.evidence + safety) }
        )
        val plan = AssessmentNarrativePlanner.plan(updated)
        assertEquals(listOf("safety-question"), plan.safetyReviewQuestionIds)
        assertTrue(plan.generalInsights.flatMap { it.evidenceQuestionIds }.none { it == "safety-question" })
    }

    @Test fun duplicateResourceFacetIdsRemainSeparatedByMetric() {
        fun resourceFacet(label: String, metric: EvidenceMetric, prefix: String): AssessmentFacetProfile {
            val items = (1..3).map { index ->
                AssessmentEvidenceUnit(
                    "${prefix}-${index}", "shared-resource", label, "합성 자원 질문",
                    emptyList(), listOf(3), 3.0, DraftSignalMeaning.PERSONAL_RESOURCE.name,
                    metric, EvidencePolarity.UNASSESSED, emptySet(), emptyList(), false, false
                )
            }
            return AssessmentFacetProfile(
                "shared-resource", label, DraftSignalMeaning.PERSONAL_RESOURCE.name, metric,
                3, 3, 3, 3.0, 0.0, items
            )
        }

        val frequency = resourceFacet("자원 활용 빈도", EvidenceMetric.FREQUENCY, "frequency")
        val impact = resourceFacet("자원 활용 영향", EvidenceMetric.IMPACT, "impact")
        val plan = AssessmentNarrativePlanner.plan(profile(listOf(frequency, impact)))

        assertEquals(2, plan.generalInsights.size)
        assertEquals(
            frequency.evidence.map { it.questionId }.toSet(),
            plan.generalInsights.single { it.title == "자원 활용 빈도" }.evidenceQuestionIds.toSet()
        )
        assertEquals(
            impact.evidence.map { it.questionId }.toSet(),
            plan.generalInsights.single { it.title == "자원 활용 영향" }.evidenceQuestionIds.toSet()
        )
    }

    @Test fun explicitNonOverlappingContextTagsAddGroundedSceneContrast() {
        val base = profile(listOf(
            facet("focus", "집중과 실행", "BEHAVIOR", listOf(4.0, 4.0, 4.0, 0.0, 0.0, 0.0), 6)
        ))
        val taggedFacets = base.facets.map { facet ->
            facet.copy(evidence = facet.evidence.mapIndexed { index, item ->
                item.copy(
                    contextTags = if (index < 3) {
                        setOf("self_report", "interpersonal")
                    } else {
                        setOf("self_report", "daily_function")
                    }
                )
            })
        }
        val tagged = base.copy(facets = taggedFacets, evidence = taggedFacets.flatMap { it.evidence })

        val general = AssessmentNarrativeInsightComposer.compose(tagged, professional = false).single()
        val professional = AssessmentNarrativeInsightComposer.compose(tagged, professional = true).single()

        assertTrue(general.contains("세부 주제에 따라 차이도 보여요"))
        assertTrue(general.contains("대인관계 장면에서는 이런 경험이 더 자주 나타났고"))
        assertTrue(general.contains("일상 기능 장면에서는 상대적으로 덜 자주 나타났어요"))
        assertFalse(general.contains("응답 신호"))
        assertTrue(professional.contains("대인관계 장면으로 분류된 3개 세부 주제"))
        assertTrue(professional.contains("일상 기능 장면으로 분류된 3개 세부 주제"))
        assertTrue(professional.contains("차이는 4.00점"))
        assertTrue(professional.contains("평균 측정값은"))
        assertFalse(professional.contains("평균 신호는"))
    }

    @Test fun directionalContextContrastUsesSignedPreferenceInsteadOfInventingOpposites() {
        fun report(signals: List<Double>): String {
            val base = facet("preference", "선호 방향", "PREFERENCE", signals, signals.size)
            val directional = base.copy(
                metric = EvidenceMetric.DIRECTIONAL_PREFERENCE,
                evidence = base.evidence.mapIndexed { index, item ->
                    item.copy(
                        metric = EvidenceMetric.DIRECTIONAL_PREFERENCE,
                        contextTags = if (index < 3) {
                            setOf("self_report", "interpersonal")
                        } else {
                            setOf("self_report", "daily_function")
                        }
                    )
                }
            )
            return AssessmentNarrativeInsightComposer.compose(
                profile(listOf(directional)).copy(assessmentId = "assessment-nbti"),
                professional = false
            ).single()
        }

        val opposite = report(listOf(2.0, 2.0, 2.0, -2.0, -2.0, -2.0))
        assertTrue(opposite.contains("대인관계 장면에서는 한쪽 방향의 선호가 나타났고"))
        assertTrue(opposite.contains("일상 기능 장면에서는 반대 방향의 선호가 나타났어요"))
        assertFalse(opposite.contains("양의 방향 선호"))
        assertFalse(opposite.contains("음의 방향 선호"))

        val samePositive = report(listOf(2.0, 2.0, 2.0, 0.0, 1.0, 1.0))
        assertTrue(samePositive.contains("같은 방향의 선호가 더 뚜렷했고"))
        assertTrue(samePositive.contains("같은 방향의 선호가 상대적으로 완만했어요"))

        val sameNegative = report(listOf(-1.0, -1.0, 0.0, -2.0, -2.0, -2.0))
        assertTrue(sameNegative.contains("같은 방향의 선호가 상대적으로 완만했고"))
        assertTrue(sameNegative.contains("같은 방향의 선호가 더 뚜렷했어요"))

        val balanced = report(listOf(2.0, 2.0, 2.0, 0.0, 0.0, 0.0))
        assertTrue(balanced.contains("한쪽 방향의 선호가 나타났고"))
        assertTrue(balanced.contains("양쪽 선택이 균형에 가까웠어요"))
    }

    @Test fun contextContrastUsesAssessmentSpecificBehaviorLanguage() {
        fun report(assessmentId: String): String {
            val base = profile(listOf(
                facet("focus", "집중과 실행", "BEHAVIOR", listOf(4.0, 4.0, 4.0, 0.0, 0.0, 0.0), 6)
            )).copy(assessmentId = assessmentId)
            val taggedFacets = base.facets.map { facet ->
                facet.copy(
                    metric = EvidenceMetric.ENDORSED_BEHAVIOR,
                    evidence = facet.evidence.mapIndexed { index, item ->
                        item.copy(
                            metric = EvidenceMetric.ENDORSED_BEHAVIOR,
                            contextTags = if (index < 3) setOf("self_report", "interpersonal")
                                else setOf("self_report", "daily_function")
                        )
                    }
                )
            }
            val tagged = base.copy(facets = taggedFacets, evidence = taggedFacets.flatMap { it.evidence })
            return AssessmentNarrativeInsightComposer.compose(tagged, professional = false).single()
        }

        val adhd = report("assessment-adhd")
        assertTrue(adhd.contains("대인관계 장면에서는 실행의 어려움이 더 크게 나타났고"))
        assertTrue(adhd.contains("일상 기능 장면에서는 그 어려움은 상대적으로 덜 두드러졌어요"))

        val psychopathy = report("assessment-psychopathy")
        assertTrue(psychopathy.contains("대인관계 장면에서는 해당 행동이나 선택 경향이 더 뚜렷하게 나타났고"))
        assertTrue(psychopathy.contains("일상 기능 장면에서는 그 경향은 상대적으로 덜 두드러졌어요"))
        assertFalse(psychopathy.contains("실행의 어려움을 더 크게 보고했고"))
    }
    @Test fun contextContrastUsesMetricSpecificLanguageAcrossAllMeasurementTypes() {
        val cases = listOf(
            Triple(EvidenceMetric.FREQUENCY, "BEHAVIOR", "이런 경험이 더 자주 나타났고" to "상대적으로 덜 자주 나타났어요"),
            Triple(EvidenceMetric.OCCURRENCE_COUNT, "EPISODE_COUNT", "서로 구분되는 변화 시기가 더 자주 나타났고" to "변화 시기는 상대적으로 적었어요"),
            Triple(EvidenceMetric.OBSERVATION_COUNT, "OBSERVATION_COUNT", "주변에서 변화를 알아차렸다고 언급한 횟수가 더 많았고" to "그런 언급은 상대적으로 적었어요"),
            Triple(EvidenceMetric.AGREEMENT, "BELIEF", "이 설명에 더 동의하는 반응이 많았고" to "상대적으로 동의가 적은 반응이 많았어요"),
            Triple(EvidenceMetric.IMPACT, "IMPACT", "일상에 미치는 영향이 더 크게 느껴졌고" to "상대적으로 덜 크게 느껴졌어요"),
            Triple(EvidenceMetric.DURATION, "DURATION", "경험이 더 오래 이어졌고" to "더 짧게 이어졌어요"),
            Triple(EvidenceMetric.EXPERIENCE_INTENSITY, "INTENSITY", "경험이 더 강하게 다가왔고" to "상대적으로 덜 강하게 느껴졌어요"),
            Triple(EvidenceMetric.DIRECTIONAL_PREFERENCE, "PREFERENCE", "한쪽 방향의 선호가 나타났고" to "반대 방향의 선호가 나타났어요"),
            Triple(EvidenceMetric.ENDORSED_BEHAVIOR, "BEHAVIOR", "실행의 어려움이 더 크게 나타났고" to "그 어려움은 상대적으로 덜 두드러졌어요")
        )

        cases.forEach { (metric, meaning, expected) ->
            val assessmentId = if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) "assessment-nbti" else "assessment-adhd"
            val signals = if (metric == EvidenceMetric.DIRECTIONAL_PREFERENCE) {
                listOf(2.0, 2.0, 2.0, -2.0, -2.0, -2.0)
            } else {
                listOf(4.0, 4.0, 4.0, 0.0, 0.0, 0.0)
            }
            val base = profile(listOf(
                facet("facet", "측정 영역", meaning, signals, 6)
            )).copy(assessmentId = assessmentId)
            val taggedFacets = base.facets.map { facet ->
                facet.copy(
                    metric = metric,
                    evidence = facet.evidence.mapIndexed { index, item ->
                        item.copy(
                            metric = metric,
                            contextTags = if (index < 3) setOf("self_report", "interpersonal")
                                else setOf("self_report", "daily_function")
                        )
                    }
                )
            }
            val tagged = base.copy(facets = taggedFacets, evidence = taggedFacets.flatMap { it.evidence })
            val general = AssessmentNarrativeInsightComposer.compose(tagged, professional = false).single()

            assertTrue("$metric higher context", general.contains(expected.first))
            assertTrue("$metric lower context", general.contains(expected.second))
            assertFalse("$metric must not expose internal signal jargon", general.contains("응답 신호"))
        }
    }
    @Test fun contextContrastDoesNotCallRelativelyLowerHighResponsesRareOrEasy() {
        fun report(metric: EvidenceMetric, assessmentId: String): String {
            // Both context means are on the high half of the scale: 4.0 vs 2.67.
            // Their relative difference does not establish rare experiences or easy execution.
            val base = profile(listOf(
                facet("facet", "측정 영역", "BEHAVIOR", listOf(4.0, 4.0, 4.0, 2.0, 3.0, 3.0), 6)
            )).copy(assessmentId = assessmentId)
            val taggedFacets = base.facets.map { facet ->
                facet.copy(
                    metric = metric,
                    evidence = facet.evidence.mapIndexed { index, item ->
                        item.copy(
                            metric = metric,
                            contextTags = if (index < 3) setOf("interpersonal") else setOf("daily_function")
                        )
                    }
                )
            }
            val tagged = base.copy(facets = taggedFacets, evidence = taggedFacets.flatMap { it.evidence })
            return AssessmentNarrativeInsightComposer.compose(tagged, professional = false).single()
        }

        val frequency = report(EvidenceMetric.FREQUENCY, "assessment-route-124")
        assertTrue(frequency.contains("일상 기능 장면에서는 상대적으로 덜 자주 나타났어요"))
        assertFalse(frequency.contains("드물게 나타났어요"))

        val behavior = report(EvidenceMetric.ENDORSED_BEHAVIOR, "assessment-adhd")
        assertTrue(behavior.contains("일상 기능 장면에서는 그 어려움은 상대적으로 덜 두드러졌어요"))
        assertFalse(behavior.contains("실행이 비교적 수월하다는 응답"))
    }

    @Test fun overlappingContextTagsAreExcludedFromSceneContrast() {
        val base = profile(listOf(
            facet("focus", "집중과 실행", "BEHAVIOR", listOf(4.0, 4.0, 4.0, 0.0, 0.0, 0.0), 6)
        ))
        val taggedFacets = base.facets.map { facet ->
            facet.copy(evidence = facet.evidence.mapIndexed { index, item ->
                item.copy(
                    contextTags = if (index < 3) {
                        setOf("self_report", "interpersonal", "situational_context")
                    } else {
                        setOf("self_report", "daily_function", "situational_context")
                    }
                )
            })
        }
        val tagged = base.copy(facets = taggedFacets, evidence = taggedFacets.flatMap { it.evidence })

        val general = AssessmentNarrativeInsightComposer.compose(tagged, professional = false).single()
        assertFalse(general.contains("세부 주제에 따라 차이도 보여요"))
    }

    private fun profile(facets: List<AssessmentFacetProfile>): AssessmentEvidenceProfile {
        val all = facets.flatMap { it.evidence }
        return AssessmentEvidenceProfile(
            "synthetic", "합성 검사", "최근",
            facets.sumOf { it.totalQuestions }, all.map { it.questionId }.distinct().size,
            1.0, facets, all
        )
    }

    private fun facet(id: String, label: String, meaning: String, signals: List<Double>, total: Int): AssessmentFacetProfile {
        val items = signals.mapIndexed { index, signal -> evidence("$id-$index", id, signal).copy(meaning = meaning) }
        return AssessmentFacetProfile(
            id, label, meaning, EvidenceMetric.FREQUENCY, total, signals.size,
            signals.size, signals.average(),
            if (signals.size > 1) signals.maxOrNull()!! - signals.minOrNull()!! else null,
            items
        )
    }

    private fun evidence(id: String, facetId: String, signal: Double) = AssessmentEvidenceUnit(
        id, facetId, facetId, "합성 질문", emptyList(), listOf(signal.toInt()), signal, "BEHAVIOR",
        EvidenceMetric.FREQUENCY, EvidencePolarity.UNASSESSED, emptySet(), emptyList(), false, false
    )
}
