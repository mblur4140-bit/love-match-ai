// App page: N/A — ACTIVE 추가 검사 일반·전문 리포트 이야기 연결 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentNarrativeStoryIntegrationTest {
    @Test fun allOneStageReportsKeepGeneralAndProfessionalNarrativesDistinct() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.map { 0 }
            val result = OneStageScoring.analyze(test, questions, answers)

            assertTrue("${test.title}: general report must not be empty", result.generalText.isNotBlank())
            assertTrue("${test.title}: professional report must not be empty", result.professionalText.isNotBlank())
            assertNotEquals("${test.title}: general and professional reports must remain distinct",
                result.generalText, result.professionalText)
            assertTrue("${test.title}: report must contain a readable domain narrative",
                result.generalText.contains("에서는") && result.professionalText.contains("에서는"))
            assertEquals(
                questions.map { it.domain }.distinct().sorted(),
                result.domains.map { it.domain }
            )
            listOf(result.generalText, result.professionalText).forEach { report ->
                assertFalse(report.contains("질문 태그:"))
                assertFalse(report.contains("선택 응답:"))
                assertFalse(report.contains("응답 근거"))
            }
            assertTrue("${test.title}: assessment-specific notice must be present",
                OneStageScoring.disclaimerFor(test).isNotBlank())
        }
    }

    @Test fun allDraftAssessmentRoutesProduceDistinctReadableGeneralAndProfessionalReports() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                } else {
                    rule.options.indices.firstOrNull { rule.options[it].score != null } ?: 0
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)

            assertTrue("${test.title}: general report must not be empty", result.generalText.isNotBlank())
            assertTrue("${test.title}: professional report must not be empty", result.professionalText.isNotBlank())
            assertNotEquals("${test.title}: report levels must remain distinct",
                result.generalText, result.professionalText)
            assertTrue("${test.title}: domain evidence must be represented",
                result.generalText.contains("에서는") && result.professionalText.contains("에서는"))
            assertTrue("${test.title}: disclaimer must be present", result.disclaimer.isNotBlank())
            listOf(result.generalText, result.professionalText).forEach { report ->
                assertFalse("${test.title}: internal tag metadata leaked", report.contains("질문 태그:"))
                assertFalse("${test.title}: raw answer metadata leaked", report.contains("선택 응답:"))
                assertFalse("${test.title}: evidence dump leaked", report.contains("응답 근거"))
                assertFalse("${test.title}: prior-answer meta language leaked", report.contains("앞서 답한 내용"))
            }
        }
    }


    @Test fun everyDraftAssessmentProducesResponseSpecificGeneralAndProfessionalNarratives() {
        val assessments = DraftAssessmentBank.tests
        assertEquals("ACTIVE Draft assessment inventory", 18, assessments.size)

        assessments.forEach { assessment ->
            fun answerFor(question: DraftQuestion, preferHigh: Boolean): Int {
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                val selectedIndex = when (rule.meaning) {
                    DraftSignalMeaning.SAFETY_CHECK -> {
                        val desired = options.indexOfFirst { it.safetyConcern == preferHigh }
                        if (desired >= 0) desired else if (preferHigh) options.lastIndex else 0
                    }
                    DraftSignalMeaning.CONTEXT_ONLY -> 0
                    else -> {
                        val scoreable = options.indices.filter { options[it].score != null }
                        val chosen = if (preferHigh) {
                            scoreable.maxByOrNull { index ->
                                val score = options[index].score!!
                                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - score else score
                            }
                        } else {
                            scoreable.minByOrNull { index ->
                                val score = options[index].score!!
                                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - score else score
                            }
                        }
                        chosen ?: 0
                    }
                }
                return if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(selectedIndex))
                } else selectedIndex
            }

            val lowAnswers = assessment.questions.map { answerFor(it, preferHigh = false) }
            val highAnswers = assessment.questions.map { answerFor(it, preferHigh = true) }
            val context = assessment.contextOptions.firstOrNull()
            val low = DraftAssessmentEngine.analyze(assessment, lowAnswers, context)
            val high = DraftAssessmentEngine.analyze(assessment, highAnswers, context)

            assertEquals("${assessment.title}: low fixture coverage", assessment.questions.size, low.answered)
            assertEquals("${assessment.title}: high fixture coverage", assessment.questions.size, high.answered)
            val highDomains = high.domains.associateBy { Triple(it.domain, it.meaning, it.metric) }
            val changedDomain = low.domains.any { lowDomain ->
                val highDomain = highDomains[Triple(lowDomain.domain, lowDomain.meaning, lowDomain.metric)]
                lowDomain.meanScore != null && highDomain?.meanScore != null &&
                    highDomain.meanScore!! > lowDomain.meanScore!!
            }
            assertTrue("${assessment.title}: low/high fixtures must change at least one comparable scored domain", changedDomain)
            assertNotEquals("${assessment.title}: general narrative must respond to changed answers",
                low.generalText, high.generalText)
            assertNotEquals("${assessment.title}: professional narrative must respond to changed answers",
                low.professionalText, high.professionalText)
        }
    }

    @Test fun draftAssessmentsWithRepeatedCoreFacetsDescribeWithinFacetResponseContrasts() {
        var reviewedAssessments = 0
        val resourceLedAssessmentsWithoutCorePatternFacets = mutableSetOf<Int>()

        DraftAssessmentBank.tests.forEach { assessment ->
            val eligible = assessment.questions.filter { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                rule.mode == DraftAnswerMode.SINGLE_CHOICE &&
                    rule.meaning !in setOf(
                        DraftSignalMeaning.PERSONAL_RESOURCE,
                        DraftSignalMeaning.CONTEXT_ONLY,
                        DraftSignalMeaning.SAFETY_CHECK
                    ) &&
                    DraftAssessmentEngine.optionsFor(assessment, question).count { it.score != null } >= 2
            }
            val targetGroup = eligible.groupBy { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val tags = AssessmentEvidenceTagger.forDraft(assessment, question)
                Triple(tags.facetId, rule.meaning, rule.metric)
            }.values.firstOrNull { it.size >= 3 }
            if (targetGroup == null) {
                resourceLedAssessmentsWithoutCorePatternFacets += assessment.route
                return@forEach
            }
            val targetQuestions = targetGroup.take(3)
            val targetPositions = targetQuestions.mapIndexed { index, question -> question.id to index }.toMap()
            val targetFacet = AssessmentEvidenceTagger.forDraft(assessment, targetQuestions.first())

            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                val scoreable = options.indices.filter { options[it].score != null }
                val selectedIndex = when {
                    rule.meaning == DraftSignalMeaning.CONTEXT_ONLY -> 0
                    rule.meaning == DraftSignalMeaning.SAFETY_CHECK ->
                        options.indexOfFirst { !it.safetyConcern }.coerceAtLeast(0)
                    question.id in targetPositions -> {
                        val position = targetPositions.getValue(question.id)
                        val preferHigh = position == 1
                        val chosen = if (preferHigh) {
                            scoreable.maxByOrNull { index ->
                                val score = options[index].score!!
                                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - score else score
                            }
                        } else {
                            scoreable.minByOrNull { index ->
                                val score = options[index].score!!
                                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - score else score
                            }
                        }
                        chosen ?: 0
                    }
                    else -> scoreable.minByOrNull { index ->
                        val score = options[index].score!!
                        kotlin.math.abs(
                            (if (rule.polarity == DraftScorePolarity.REVERSE) 4 - score else score) - 2
                        )
                    } ?: 0
                }
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(selectedIndex))
                } else selectedIndex
            }

            val result = DraftAssessmentEngine.analyze(assessment, answers)
            val profile = AssessmentEvidenceProfileBuilder.fromDraft(assessment, result)
            val finding = AssessmentPatternAnalyzer.analyze(profile).facets.single {
                it.facetId == targetFacet.facetId &&
                    it.meaning == DraftAssessmentEngine.ruleFor(assessment, targetQuestions.first()).meaning.name &&
                    it.metric == DraftAssessmentEngine.ruleFor(assessment, targetQuestions.first()).metric
            }

            assertEquals("${assessment.title}: three target items create repeated evidence", 3,
                targetQuestions.size)
            assertTrue("${assessment.title}: mixed low/high responses must be recognized",
                finding.state == AssessmentFacetPatternState.OPPOSING_RESPONSES ||
                    finding.state == AssessmentFacetPatternState.VARIABLE_RESPONSES)
            assertTrue("${assessment.title}: general report must surface the facet-specific discovery",
                result.generalText.contains(finding.facetLabel))
            assertTrue("${assessment.title}: professional report must expose the same measured facet",
                result.professionalText.contains(finding.facetLabel))
            assertTrue("${assessment.title}: professional report must describe both ends of the distribution",
                result.professionalText.contains("낮은") && result.professionalText.contains("높은"))
            reviewedAssessments++
        }

        assertEquals("resource-led assessments use dedicated story matching, not symptom/core-pattern contrast prose",
            setOf(123, Theme2Routes.EMOTION_TEST, Theme2Routes.EMPATHY_TEST),
            resourceLedAssessmentsWithoutCorePatternFacets)
        assertEquals("all Draft assessments with repeated non-resource facets need a contrast fixture", 15,
            reviewedAssessments)
    }

    @Test fun allTwentyOneAssessmentsProduceNonEmptyGeneralAndProfessionalNarrativeCards() {
        val forbiddenMetaPhrases = listOf(
            "앞서 답한 내용", "선택한 응답", "질문에서 드러난", "응답에서 드러난",
            "문항에서 확인된", "답변에서 나타난", "질문에 답한 결과", "앞서 선택한"
        )
        var outputCount = 0
        OneStageTestId.values().forEach { assessment ->
            val questions = OneStageQuestionBank.questions(assessment)
            val result = OneStageScoring.analyze(assessment, questions, questions.map { 0 })
            val route = when (assessment) {
                OneStageTestId.NBTI -> Theme2Routes.NBTI_TEST
                OneStageTestId.ADHD -> Theme2Routes.ADHD_TEST
                OneStageTestId.PSYCHOPATHY -> Theme2Routes.PSYCHOPATHY_TEST
            }
            listOf(result.generalText, result.professionalText).forEachIndexed { index, narrative ->
                val firstParagraph = narrative.split("\n\n").first { it.isNotBlank() }
                val cards = reportDisplayParagraphs(route, assessment.title, narrative)
                outputCount++
                assertTrue("${assessment.title} output=$index must produce narrative cards", cards.isNotEmpty())
                assertTrue("${assessment.title} output=$index must not produce blank cards", cards.all { it.isNotBlank() })
                assertEquals("${assessment.title} output=$index must retain its opening discovery", firstParagraph, cards.first())
                forbiddenMetaPhrases.forEach { phrase ->
                    assertFalse("${assessment.title} output=$index must not narrate the testing process",
                        narrative.contains(phrase))
                }
            }
        }

        DraftAssessmentBank.tests.forEach { assessment ->
            val answers = assessment.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(0))
                } else {
                    rule.options.indices.firstOrNull { rule.options[it].score != null } ?: 0
                }
            }
            val result = DraftAssessmentEngine.analyze(assessment, answers)
            listOf(result.generalText, result.professionalText).forEachIndexed { index, narrative ->
                val cards = reportDisplayParagraphs(assessment.route, assessment.title, narrative)
                outputCount++
                assertTrue("${assessment.title} output=$index must produce narrative cards", cards.isNotEmpty())
                assertTrue("${assessment.title} output=$index must not produce blank cards", cards.all { it.isNotBlank() })
                assertFalse("${assessment.title} output=$index must not repeat its title header",
                    cards.first().startsWith("${assessment.title}\n"))
                forbiddenMetaPhrases.forEach { phrase ->
                    assertFalse("${assessment.title} output=$index must not narrate the testing process",
                        narrative.contains(phrase))
                }
            }
        }
        assertEquals("3 OneStage + 18 Draft, each with general and professional output", 42, outputCount)
    }
    @Test fun draftAssessmentReportsUsePlannerPatternsFromActualItemResponses() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val seenByDomain = mutableMapOf<String, Int>()
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val scored = rule.options.indices.filter { rule.options[it].score != null }
            val ordinal = seenByDomain.getOrDefault(question.domain, 0)
            seenByDomain[question.domain] = ordinal + 1
            val targetHigh = ordinal % 2 == 1
            val high = scored.maxByOrNull { index ->
                val raw = rule.options[index].score!!
                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            }
            val low = scored.minByOrNull { index ->
                val raw = rule.options[index].score!!
                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            }
            if (targetHigh) high ?: -1 else low ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("세부 경험의 차이"))
        assertTrue(result.professionalText.contains("영역 내 분포와 편차"))
        assertTrue(result.generalText.contains("세부 주제에 따라 경험 빈도 차이가 뚜렷해요."))
        assertTrue(result.professionalText.contains("동일한 5단계 경험 빈도 범주에서"))
    }

    @Test fun anxietyFrequencyPolarizationDescribesSubtopicDifferencesNotTimeVariation() {
        val test = DraftAssessmentBank.byRoute(119)!!
        val seenByDomain = mutableMapOf<String, Int>()
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val scored = rule.options.indices.filter { rule.options[it].score != null }
            val ordinal = seenByDomain.getOrDefault(question.domain, 0)
            seenByDomain[question.domain] = ordinal + 1
            val targetHigh = ordinal % 2 == 1
            if (targetHigh) {
                scored.maxByOrNull { index ->
                    val raw = rule.options[index].score!!
                    if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                } ?: -1
            } else {
                scored.minByOrNull { index ->
                    val raw = rule.options[index].score!!
                    if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                } ?: -1
            }
        }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("세부 주제에 따라 경험 빈도 차이가 뚜렷해요."))
        assertFalse(result.generalText.contains("경험이 거의 없는 때와 자주 나타나는 때가 함께 있어요."))
        assertTrue(result.professionalText.contains("동일한 5단계 경험 빈도 범주에서"))
        assertTrue(result.professionalText.contains("낮은 경험 빈도 범주와 높은 경험 빈도 범주가 함께 나타나"))
    }

    @Test fun reviewedMoodAndAnxietyReportsDescribeRelativeFacetFrequencyProfiles() {
        val cases = listOf(
            Triple(118, "기분과 흥미", "관계와 일상 기능"),
            Triple(119, "걱정의 확장과 지속", "회피와 일상 영향")
        )
        cases.forEach { (route, higherDomain, lowerDomain) ->
            val test = DraftAssessmentBank.byRoute(route)!!
            val answers = frequencyContrastAnswers(test, higherDomain, lowerDomain)
            val result = DraftAssessmentEngine.analyze(test, answers)

            assertTrue("route=$route", result.generalText.contains("영역별 빈도 범주 대비"))
            assertTrue("route=$route", result.generalText.contains(higherDomain))
            assertTrue("route=$route", result.generalText.contains(lowerDomain))
            assertTrue("route=$route", result.professionalText.contains("영역 간 빈도 범주 대비"))
            assertTrue("route=$route", result.professionalText.contains("중앙 응답 범주"))
            assertTrue("route=$route", result.professionalText.contains("범주 간 간격이 같다고 가정하지 않습니다"))
            assertTrue("route=$route", result.professionalText.contains("표준화된 하위척도 점수"))
            assertFalse("route=$route", result.professionalText.contains("평균 응답 단계"))
        }
    }

    @Test fun reviewedOcdAlcoholAndEatingFacetsUseOrdinalMedianInProfessionalSummaries() {
        val cases = listOf(
            Triple(120, "책임감·확인 관련 부담", EvidenceMetric.IMPACT),
            Triple(127, "음주 빈도와 양상", EvidenceMetric.FREQUENCY),
            Triple(128, "식사 리듬과 몸의 신호", EvidenceMetric.FREQUENCY)
        )
        cases.forEach { (route, targetDomain, targetMetric) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val targetQuestions = assessment.questions.filter { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                question.domain == targetDomain &&
                    rule.meaning == DraftSignalMeaning.SYMPTOM_EXPERIENCE &&
                    rule.metric == targetMetric
            }
            assertTrue("route=$route needs repeated ordinal evidence", targetQuestions.size >= 3)

            val answers = MutableList(assessment.questions.size) {
                DraftAssessmentEngine.SKIPPED_ANSWER
            }
            targetQuestions.forEachIndexed { index, question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val interpreted = if (index < (targetQuestions.size + 1) / 2) 0 else 4
                val raw = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - interpreted else interpreted
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                val selected = options.indices.first { options[it].score == raw }
                answers[assessment.questions.indexOf(question)] =
                    if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                        DraftAssessmentEngine.encodeSelection(assessment, question, setOf(selected))
                    } else selected
            }

            val result = DraftAssessmentEngine.analyze(assessment, answers)
            val facetNarrative = result.professionalText
                .substringAfter("${targetDomain}에서는")
                .substringBefore("\n\n")
            assertTrue("route=$route must report the lower ordinal median: $facetNarrative",
                (facetNarrative.contains("중앙 응답 범주가 0") ||
                    facetNarrative.contains("중앙 응답 범주는 0") ||
                    facetNarrative.contains("중앙 범주가 0") ||
                    facetNarrative.contains("중앙 범주는 0")))
            assertFalse("route=$route must not average ordinal categories: $facetNarrative",
                facetNarrative.contains("평균 "))
        }
    }



    @Test fun reviewedMoodAndAnxietyContrastsUseOrdinalMediansForUnequalDayBands() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val categories = mapOf(
            "기분과 흥미" to listOf(1, 4, 4, 4, 4),
            "몸과 생활 리듬" to listOf(2, 2, 2, 2, 2),
            "생각과 자기평가" to listOf(1, 1, 1, 1),
            "관계와 일상 기능" to listOf(3, 3, 4, 4)
        )
        val positions = mutableMapOf<String, Int>()
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY ||
                rule.meaning == DraftSignalMeaning.SAFETY_CHECK
            ) {
                DraftAssessmentEngine.SKIPPED_ANSWER
            } else {
                val position = positions.getOrDefault(question.domain, 0)
                positions[question.domain] = position + 1
                val interpreted = categories.getValue(question.domain)[position]
                val raw = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - interpreted else interpreted
                rule.options.indices.first { rule.options[it].score == raw }
            }
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val generalContrast = result.generalText.substringAfter("영역별 빈도 범주 대비:").substringBefore(".")
        val professionalContrast = result.professionalText.substringAfter("영역 간 빈도 범주 대비:").substringBefore(".")
        assertTrue(generalContrast.contains("기분과 흥미"))
        assertTrue(generalContrast.contains("생각과 자기평가"))
        assertFalse(generalContrast.contains("관계와 일상 기능"))
        assertTrue(professionalContrast.contains("기분과 흥미"))
        assertTrue(professionalContrast.contains("생각과 자기평가"))
        assertFalse(professionalContrast.contains("관계와 일상 기능"))
        // The response-category mean would rank "관계와 일상 기능" above "기분과 흥미";
        // the ordered median correctly identifies the higher and lower categories.
    }

    @Test fun moodAndAnxietyFacetNarrativesUseMedianCategoriesNotMeanBands() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val positions = mutableMapOf<String, Int>()
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY ||
                rule.meaning == DraftSignalMeaning.SAFETY_CHECK
            ) {
                DraftAssessmentEngine.SKIPPED_ANSWER
            } else {
                val position = positions.getOrDefault(question.domain, 0)
                positions[question.domain] = position + 1
                val interpreted = if (question.domain == "기분과 흥미") {
                    listOf(0, 0, 3, 3, 3)[position]
                } else {
                    0
                }
                val raw = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - interpreted else interpreted
                rule.options.indices.first { rule.options[it].score == raw }
            }
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        assertTrue(result.generalText.contains("이런 경험은 자주 나타났어요."))
        assertFalse(result.professionalText.contains("이런 경험은 자주 나타났어요."))
        assertTrue(result.professionalText.contains("측정 요약:"))
        assertTrue(result.professionalText.contains("경험 빈도"))
        assertTrue(result.professionalText.contains("5/5개"))
        assertTrue(
            result.professionalText.contains("중앙 응답 범주가 3") ||
                result.professionalText.contains("중앙 응답 범주는 3") ||
                result.professionalText.contains("중앙 범주는 3")
        )
        assertFalse(result.generalText.contains("이런 경험의 빈도는 중간 정도로 나타났어요."))
        assertFalse(result.professionalText.contains("이런 경험의 빈도는 중간 정도로 나타났어요."))
    }

    @Test fun radarContrastCaptionSuppressionUsesActualReviewedReportParagraphs() {
        val cases = listOf(
            Triple(118, "기분과 흥미", "관계와 일상 기능"),
            Triple(119, "걱정의 확장과 지속", "회피와 일상 영향")
        )
        cases.forEach { (route, higherDomain, lowerDomain) ->
            val assessment = DraftAssessmentBank.byRoute(route)!!
            val result = DraftAssessmentEngine.analyze(
                assessment,
                frequencyContrastAnswers(assessment, higherDomain, lowerDomain)
            )
            val signalContrast = requireNotNull(reportSignalContrast(result.domains.mapNotNull { domain ->
                domain.meanScore?.let { ReportResponseSignal(domain.domain, it, domain.scoredCount) }
            }))
            assertEquals("route=$route higher", higherDomain, signalContrast.higherTitle)
            assertEquals("route=$route lower", lowerDomain, signalContrast.lowerTitle)
            assertTrue(
                "route=$route general",
                reportNarrativeAlreadyExplainsSignalContrast(
                    result.generalText, higherDomain, lowerDomain
                )
            )
            assertTrue(
                "route=$route professional",
                reportNarrativeAlreadyExplainsSignalContrast(
                    result.professionalText, higherDomain, lowerDomain
                )
            )
        }
    }

    @Test fun reviewedPanicReportUsesOrdinalMonthlyFrequencyFacetMedians() {
        val test = DraftAssessmentBank.byRoute(129)!!
        val answers = frequencyContrastAnswers(
            test,
            higherDomain = "갑작스러운 신체·감정 반응",
            lowerDomain = "회복과 일상 영향"
        )
        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("영역별 월간 빈도 범주 대비"))
        assertTrue(result.generalText.contains("갑작스러운 신체·감정 반응"))
        assertTrue(result.generalText.contains("회복과 일상 영향"))
        assertTrue(result.professionalText.contains("영역 간 월간 빈도 범주 대비"))
        assertTrue(result.professionalText.contains("6/6개"))
        assertTrue(result.professionalText.contains("4/4개"))
        assertTrue(result.professionalText.contains("PAN-16·PAN-17은 비교에서 제외"))
        assertTrue(result.professionalText.contains("순서형 구간"))
        assertTrue(result.professionalText.contains("표준화된 하위척도 점수"))
        assertTrue(result.professionalText.contains("동일한 5단계 경험 빈도 범주"))
        assertTrue(result.professionalText.contains("각 영역에 3개 이상의 점수화 근거가 있고"))
        assertFalse(result.professionalText.contains("점수화 근거이"))
        assertFalse(result.professionalText.contains("평균은"))
    }

    @Test fun reviewedPanicFrequencyContrastRequiresEvidenceAndUniqueEndpoints() {
        val test = DraftAssessmentBank.byRoute(129)!!
        val equalAnswers = frequencyContrastAnswers(test, higherDomain = null, lowerDomain = null)
        val equalResult = DraftAssessmentEngine.analyze(test, equalAnswers)
        assertFalse(equalResult.generalText.contains("영역별 월간 빈도 범주 대비"))

        val partialAnswers = frequencyContrastAnswers(
            test, "갑작스러운 신체·감정 반응", "회복과 일상 영향"
        ).toMutableList()
        test.questions.filter {
            it.domain == "회복과 일상 영향" && it.id != "PAN-16"
        }.take(2).forEach { question ->
            partialAnswers[test.questions.indexOf(question)] = -1
        }
        val partialResult = DraftAssessmentEngine.analyze(test, partialAnswers)
        assertFalse(partialResult.generalText.contains("영역별 월간 빈도 범주 대비"))
        assertFalse(partialResult.professionalText.contains("영역 간 월간 빈도 범주 대비"))

        val tiedAnswers = frequencyContrastAnswers(
            test, "갑작스러운 신체·감정 반응", "회복과 일상 영향"
        ).toMutableList()
        val secondHighAnswers = frequencyContrastAnswers(
            test, "신체감각 해석과 재발 걱정", null
        )
        test.questions.filter { it.domain == "신체감각 해석과 재발 걱정" }.forEach { question ->
            val index = test.questions.indexOf(question)
            tiedAnswers[index] = secondHighAnswers[index]
        }
        val tiedResult = DraftAssessmentEngine.analyze(test, tiedAnswers)
        assertFalse(tiedResult.generalText.contains("영역별 월간 빈도 범주 대비"))
        assertFalse(tiedResult.professionalText.contains("영역 간 월간 빈도 범주 대비"))
    }

    @Test fun reviewedPanicFrequencyContrastRejectsPolarizedFacetAverages() {
        val test = DraftAssessmentBank.byRoute(129)!!
        val answers = frequencyContrastAnswers(
            test, "갑작스러운 신체·감정 반응", "회복과 일상 영향"
        ).toMutableList()
        val firstHighQuestion = test.questions.indexOfFirst {
            it.domain == "갑작스러운 신체·감정 반응" && it.id != "PAN-17"
        }
        answers[firstHighQuestion] = frequencyContrastAnswers(
            test, "회복과 일상 영향", "갑작스러운 신체·감정 반응"
        )[firstHighQuestion]
        val result = DraftAssessmentEngine.analyze(test, answers)
        assertFalse(result.generalText.contains("영역별 월간 빈도 범주 대비"))
        assertFalse(result.professionalText.contains("영역 간 월간 빈도 범주 대비"))
    }

    @Test fun reviewedBurnoutReportUsesRoleGatedOrdinalFacetMedians() {
        val test = DraftAssessmentBank.byRoute(125)!!
        val answers = frequencyContrastAnswers(
            test,
            higherDomain = "에너지 고갈과 회복 지연",
            lowerDomain = "심리적 거리와 참여 저하"
        )
        val result = DraftAssessmentEngine.analyze(
            test, answers, selectedContext = "직장·일"
        )

        assertEquals("직장·일", result.selectedContext)
        assertTrue(result.generalText.contains("역할 내 경험 빈도 범주 대비"))
        assertTrue(result.generalText.contains("에너지 고갈과 회복 지연"))
        assertTrue(result.generalText.contains("심리적 거리와 참여 저하"))
        assertTrue(result.professionalText.contains("주된 역할 맥락 내 빈도 범주 대비"))
        assertTrue(result.professionalText.contains("5/5개"))
        assertTrue(result.professionalText.contains("순서형"))
        assertTrue(result.professionalText.contains("직업 적합성"))
        assertTrue(result.professionalText.contains("동일한 5단계 경험 빈도 범주"))
        assertFalse(result.professionalText.contains("평균은"))
        assertFalse(result.generalText.contains("직장·일"))
    }

    @Test fun reviewedBurnoutFrequencyContrastRequiresValidRoleAndEvidence() {
        val test = DraftAssessmentBank.byRoute(125)!!
        val answers = frequencyContrastAnswers(
            test, "에너지 고갈과 회복 지연", "심리적 거리와 참여 저하"
        )

        val missingRole = DraftAssessmentEngine.analyze(test, answers)
        assertFalse(missingRole.generalText.contains("역할 내 경험 빈도 범주 대비"))
        val invalidRole = DraftAssessmentEngine.analyze(
            test, answers, selectedContext = "잠깐 맡은 일"
        )
        assertFalse(invalidRole.generalText.contains("역할 내 경험 빈도 범주 대비"))

        val equalAnswers = frequencyContrastAnswers(test, null, null)
        val equalResult = DraftAssessmentEngine.analyze(
            test, equalAnswers, selectedContext = "학업·훈련"
        )
        assertFalse(equalResult.generalText.contains("역할 내 경험 빈도 범주 대비"))

        val partialAnswers = answers.toMutableList()
        test.questions.filter {
            it.domain == "심리적 거리와 참여 저하"
        }.take(3).forEach { question ->
            partialAnswers[test.questions.indexOf(question)] = -1
        }
        val partialResult = DraftAssessmentEngine.analyze(
            test, partialAnswers, selectedContext = "돌봄·가족 책임"
        )
        assertFalse(partialResult.generalText.contains("역할 내 경험 빈도 범주 대비"))
        assertFalse(partialResult.professionalText.contains("주된 역할 맥락 내 빈도 범주 대비"))
    }

    @Test fun reviewedBurnoutFrequencyContrastRejectsTiedAndPolarizedFacets() {
        val test = DraftAssessmentBank.byRoute(125)!!
        val answers = frequencyContrastAnswers(
            test, "에너지 고갈과 회복 지연", "심리적 거리와 참여 저하"
        ).toMutableList()
        val cognitiveHigh = frequencyContrastAnswers(
            test, "집중과 사고 조절의 어려움", null
        )
        test.questions.filter {
            it.domain == "집중과 사고 조절의 어려움"
        }.forEach { question ->
            val index = test.questions.indexOf(question)
            answers[index] = cognitiveHigh[index]
        }
        val tiedResult = DraftAssessmentEngine.analyze(
            test, answers, selectedContext = "가사·일상 운영"
        )
        assertFalse(tiedResult.generalText.contains("역할 내 경험 빈도 범주 대비"))

        val polarizedAnswers = frequencyContrastAnswers(
            test, "에너지 고갈과 회복 지연", "심리적 거리와 참여 저하"
        ).toMutableList()
        val firstEnergyQuestion = test.questions.indexOfFirst {
            it.domain == "에너지 고갈과 회복 지연"
        }
        polarizedAnswers[firstEnergyQuestion] = frequencyContrastAnswers(
            test, "심리적 거리와 참여 저하", "에너지 고갈과 회복 지연"
        )[firstEnergyQuestion]
        val polarizedResult = DraftAssessmentEngine.analyze(
            test, polarizedAnswers, selectedContext = "기타 지속적으로 맡고 있는 역할"
        )
        assertFalse(polarizedResult.generalText.contains("역할 내 경험 빈도 범주 대비"))
        assertFalse(polarizedResult.professionalText.contains("주된 역할 맥락 내 빈도 범주 대비"))
    }

    @Test fun reviewedSleepReportComparesOrdinalExperienceFrequencyCategories() {
        val test = DraftAssessmentBank.byRoute(126)!!
        val answers = frequencyContrastAnswers(
            test,
            higherDomain = "수면 리듬과 환경",
            lowerDomain = "잠들기와 수면 유지"
        )
        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("세부 수면 경험의 빈도 대비"))
        assertTrue(result.generalText.contains("수면 리듬과 환경"))
        assertTrue(result.generalText.contains("잠들기와 수면 유지"))
        assertTrue(result.professionalText.contains("세부 수면 경험의 순서형 빈도 대비"))
        assertTrue(result.professionalText.contains("5/5개"))
        assertTrue(result.professionalText.contains("외부 여건"))
        assertTrue(result.professionalText.contains("표준화된 하위척도"))
        assertTrue(result.professionalText.contains("동일한 5단계 경험 빈도 범주"))
        assertFalse(result.professionalText.contains("평균은"))
    }

    @Test fun reviewedSleepFrequencyContrastRequiresFourValidFacetsAndUniqueEndpoints() {
        val test = DraftAssessmentBank.byRoute(126)!!
        val equalAnswers = frequencyContrastAnswers(test, null, null)
        val equalResult = DraftAssessmentEngine.analyze(test, equalAnswers)
        assertFalse(equalResult.generalText.contains("세부 수면 경험의 빈도 대비"))

        val partialAnswers = frequencyContrastAnswers(
            test, "수면 리듬과 환경", "잠들기와 수면 유지"
        ).toMutableList()
        test.questions.filter { it.domain == "잠들기와 수면 유지" }.take(3).forEach { question ->
            partialAnswers[test.questions.indexOf(question)] = -1
        }
        val partialResult = DraftAssessmentEngine.analyze(test, partialAnswers)
        assertFalse(partialResult.generalText.contains("세부 수면 경험의 빈도 대비"))
        assertFalse(partialResult.professionalText.contains("세부 수면 경험의 순서형 빈도 대비"))

        val tiedAnswers = frequencyContrastAnswers(
            test, "수면 리듬과 환경", "잠들기와 수면 유지"
        ).toMutableList()
        val daytimeHigh = frequencyContrastAnswers(test, "낮 시간 기능과 졸림", null)
        test.questions.filter { it.domain == "낮 시간 기능과 졸림" }.forEach { question ->
            val index = test.questions.indexOf(question)
            tiedAnswers[index] = daytimeHigh[index]
        }
        val tiedResult = DraftAssessmentEngine.analyze(test, tiedAnswers)
        assertFalse(tiedResult.generalText.contains("세부 수면 경험의 빈도 대비"))
        assertFalse(tiedResult.professionalText.contains("세부 수면 경험의 순서형 빈도 대비"))
    }

    @Test fun reviewedSleepFrequencyContrastRejectsPolarizedFacetAverages() {
        val test = DraftAssessmentBank.byRoute(126)!!
        val answers = frequencyContrastAnswers(
            test, "수면 리듬과 환경", "잠들기와 수면 유지"
        ).toMutableList()
        val firstEnvironmentQuestion = test.questions.indexOfFirst {
            it.domain == "수면 리듬과 환경"
        }
        answers[firstEnvironmentQuestion] = frequencyContrastAnswers(
            test, "잠들기와 수면 유지", "수면 리듬과 환경"
        )[firstEnvironmentQuestion]
        val result = DraftAssessmentEngine.analyze(test, answers)
        assertFalse(result.generalText.contains("세부 수면 경험의 빈도 대비"))
        assertFalse(result.professionalText.contains("세부 수면 경험의 순서형 빈도 대비"))
    }


    @Test fun reviewedSleepFacetNarrativeUsesLowerOrdinalMedianNotArithmeticMean() {
        val test = DraftAssessmentBank.byRoute(126)!!
        val answers = frequencyContrastAnswers(test, null, null).toMutableList()
        val facetQuestions = test.questions.filter { it.domain == "잠들기와 수면 유지" }
        facetQuestions.forEachIndexed { index, question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = if (index % 2 == 0) 0 else 4
            val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - target else target
            answers[test.questions.indexOf(question)] =
                rule.options.indices.firstOrNull { rule.options[it].score == rawTarget } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val facetNarrative = result.professionalText
            .substringAfter("잠들기와 수면 유지에서는")
            .substringBefore("\n\n")

        assertTrue(facetNarrative.contains("측정 요약:"))
        assertTrue(facetNarrative.contains("경험 빈도"))
        assertTrue(
            facetNarrative.contains("중앙 응답 범주가 0") ||
                facetNarrative.contains("중앙 응답 범주는 0") ||
                facetNarrative.contains("중앙 범주는 0")
        )
        assertFalse(facetNarrative.contains("이런 경험은 거의 나타나지 않았어요."))
        assertFalse(facetNarrative.contains("이런 경험의 빈도는 중간 정도로 나타났어요."))
        assertTrue(result.professionalText.contains("동일한 5단계 경험 빈도 범주"))
        assertFalse(result.professionalText.contains("평균은"))
    }

    @Test fun reviewedSelfEsteemReportComparesOrdinalResourceCategories() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                "자기 수용과 기본 가치감" -> 4
                "비교와 외부 평가의 영향" -> 0
                else -> 2
            }
            val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - target else target
            rule.options.indices.firstOrNull { rule.options[it].score == rawTarget } ?: -1
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        assertEquals(4, ordinalDraftDomainMedian(result.domains.single {
            it.domain == "자기 수용과 기본 가치감"
        }))
        assertEquals(0, ordinalDraftDomainMedian(result.domains.single {
            it.domain == "비교와 외부 평가의 영향"
        }))

        assertTrue(result.generalText.contains("자기존중 자원 영역의 상대 차이"))
        assertTrue(result.generalText.contains("자기 수용과 기본 가치감"))
        assertTrue(result.generalText.contains("비교와 외부 평가의 영향"))
        assertTrue(result.professionalText.contains("자기존중 자원 프로필"))
        assertTrue(result.professionalText.contains("5/5개"))
        assertTrue(result.professionalText.contains("역문항은 자기존중 자원 방향으로 환산"))
        assertTrue(result.professionalText.contains("중간 응답은 중립 동의가 아니라"))
        assertTrue(result.professionalText.contains("개인의 가치 평가가 아닙니다"))
        assertFalse(result.professionalText.contains("평균"))
    }

    @Test fun reviewedSelfEsteemResourceContrastRequiresEvidenceAndUniqueEndpoints() {
        val test = DraftAssessmentBank.byRoute(123)!!
        fun fixture(higher: String?, lower: String?): List<Int> = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                higher -> 4
                lower -> 0
                else -> 2
            }
            val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - target else target
            rule.options.indices.firstOrNull { rule.options[it].score == rawTarget } ?: -1
        }

        val equalResult = DraftAssessmentEngine.analyze(test, fixture(null, null))
        assertFalse(equalResult.generalText.contains("자기존중 자원 영역의 상대 차이"))

        val partialAnswers = fixture(
            "자기 수용과 기본 가치감",
            "비교와 외부 평가의 영향"
        ).toMutableList()
        test.questions.filter { it.domain == "비교와 외부 평가의 영향" }.take(3).forEach { question ->
            partialAnswers[test.questions.indexOf(question)] = -1
        }
        val partialResult = DraftAssessmentEngine.analyze(test, partialAnswers)
        assertFalse(partialResult.generalText.contains("자기존중 자원 영역의 상대 차이"))
        assertFalse(partialResult.professionalText.contains("자기존중 자원 프로필"))

        val tiedAnswers = fixture(
            "자기 수용과 기본 가치감",
            "비교와 외부 평가의 영향"
        ).toMutableList()
        test.questions.filter { it.domain == "실수 후 자기 대우" }.forEach { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 0 else 4
            tiedAnswers[test.questions.indexOf(question)] =
                rule.options.indexOfFirst { it.score == rawTarget }
        }
        val tiedResult = DraftAssessmentEngine.analyze(test, tiedAnswers)
        assertFalse(tiedResult.generalText.contains("자기존중 자원 영역의 상대 차이"))
        assertFalse(tiedResult.professionalText.contains("자기존중 자원 프로필"))

        val polarizedAnswers = fixture(
            "자기 수용과 기본 가치감",
            "비교와 외부 평가의 영향"
        ).toMutableList()
        val firstAcceptance = test.questions.indexOfFirst {
            it.domain == "자기 수용과 기본 가치감"
        }
        polarizedAnswers[firstAcceptance] = 0
        val polarizedResult = DraftAssessmentEngine.analyze(test, polarizedAnswers)
        assertFalse(polarizedResult.generalText.contains("자기존중 자원 영역의 상대 차이"))
        assertFalse(polarizedResult.professionalText.contains("자기존중 자원 프로필"))
    }

    @Test fun reviewedSocialAnxietyReportComparesOrdinalCompositeImpactCategories() {
        val test = DraftAssessmentBank.byRoute(121)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                "부정적 평가와 시선에 대한 걱정" -> 4
                "대화와 관계 상황의 긴장" -> 0
                else -> 2
            }
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: -1
        }
        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("사회적 상황별 복합 불편·참여 영향 대비"))
        assertTrue(result.generalText.contains("부정적 평가와 시선에 대한 걱정"))
        assertTrue(result.generalText.contains("대화와 관계 상황의 긴장"))
        assertTrue(result.professionalText.contains("사회적 상황의 복합 영향 프로필"))
        assertTrue(result.professionalText.contains("5/5개"))
        assertTrue(result.professionalText.contains("긴장·불편과 행동·참여 영향이 결합된 값"))
        assertTrue(result.professionalText.contains("범주 간 간격이 같다고 가정하지 않습니다"))
        assertTrue(result.professionalText.contains("사회불안장애 진단"))
        assertFalse(result.professionalText.contains("평균은"))
        assertFalse(result.professionalText.contains("평균만으로"))
        assertFalse(result.professionalText.contains("평균"))
    }

    @Test fun reviewedSocialAnxietyImpactContrastRequiresEvidenceAndUniqueEndpoints() {
        val test = DraftAssessmentBank.byRoute(121)!!
        fun fixture(higher: String?, lower: String?): List<Int> = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                higher -> 4
                lower -> 0
                else -> 2
            }
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: -1
        }

        val equalResult = DraftAssessmentEngine.analyze(test, fixture(null, null))
        assertFalse(equalResult.generalText.contains("사회적 상황별 복합 불편·참여 영향 대비"))

        val partialAnswers = fixture(
            "부정적 평가와 시선에 대한 걱정",
            "대화와 관계 상황의 긴장"
        ).toMutableList()
        test.questions.filter { it.domain == "대화와 관계 상황의 긴장" }.take(3).forEach { question ->
            partialAnswers[test.questions.indexOf(question)] = -1
        }
        val partialResult = DraftAssessmentEngine.analyze(test, partialAnswers)
        assertFalse(partialResult.generalText.contains("사회적 상황별 복합 불편·참여 영향 대비"))
        assertFalse(partialResult.professionalText.contains("사회적 상황의 복합 영향 프로필"))

        val ordinalNarrativeAnswers = fixture(
            "부정적 평가와 시선에 대한 걱정",
            "대화와 관계 상황의 긴장"
        ).toMutableList()
        test.questions.filter { it.domain == "부정적 평가와 시선에 대한 걱정" }.take(3).forEach { question ->
            ordinalNarrativeAnswers[test.questions.indexOf(question)] = -1
        }
        val ordinalNarrativeResult = DraftAssessmentEngine.analyze(test, ordinalNarrativeAnswers)
        val ordinalDomain = ordinalNarrativeResult.domains.single {
            it.domain == "부정적 평가와 시선에 대한 걱정"
        }
        assertTrue(ordinalNarrativeResult.professionalText.contains(
            "점수화된 불편·생활 영향 지표는 ${ordinalDomain.scoredCount}/${ordinalDomain.total}개이며, 중앙 응답 범주는"
        ))
        assertTrue(ordinalNarrativeResult.professionalText.contains("근거가 적어 영역 전체를 대표하지 않으며"))
        assertFalse(ordinalNarrativeResult.professionalText.contains("평균"))

        val tiedAnswers = fixture(
            "부정적 평가와 시선에 대한 걱정",
            "대화와 관계 상황의 긴장"
        ).toMutableList()
        test.questions.filter { it.domain == "발표·주목 상황의 부담" }.forEach { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            tiedAnswers[test.questions.indexOf(question)] =
                rule.options.indexOfFirst { it.score == 4 }
        }
        val tiedResult = DraftAssessmentEngine.analyze(test, tiedAnswers)
        assertFalse(tiedResult.generalText.contains("사회적 상황별 복합 불편·참여 영향 대비"))
        assertFalse(tiedResult.professionalText.contains("사회적 상황의 복합 영향 프로필"))

        val polarizedAnswers = fixture(
            "부정적 평가와 시선에 대한 걱정",
            "대화와 관계 상황의 긴장"
        ).toMutableList()
        val firstHighFacetItem = test.questions.indexOfFirst {
            it.domain == "부정적 평가와 시선에 대한 걱정"
        }
        polarizedAnswers[firstHighFacetItem] = 0
        val polarizedResult = DraftAssessmentEngine.analyze(test, polarizedAnswers)
        assertFalse(polarizedResult.generalText.contains("사회적 상황별 복합 불편·참여 영향 대비"))
        assertFalse(polarizedResult.professionalText.contains("사회적 상황의 복합 영향 프로필"))
    }

    @Test fun reviewedTraumaReportComparesOnlyCompositeDiscomfortAndImpactCategories() {
        val test = DraftAssessmentBank.byRoute(130)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                "원치 않는 기억과 재경험" -> 4
                "경계·각성과 일상 영향" -> 0
                else -> 2
            }
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: 0
        }
        val result = DraftAssessmentEngine.analyze(
            test,
            answers,
            selectedContext = "떠올릴 수 있는 힘들었던 경험이 있음"
        )

        assertTrue(result.generalText.contains("영역별 복합 불편·일상 영향 범주 대비"))
        assertTrue(result.generalText.contains("원치 않는 기억과 재경험"))
        assertTrue(result.generalText.contains("경계·각성과 일상 영향"))
        assertTrue(result.professionalText.contains("외상 관련 복합 영향 프로필"))
        assertTrue(result.professionalText.contains("6/6개"))
        assertTrue(result.professionalText.contains("5/5개"))
        assertTrue(result.professionalText.contains("불편감과 일상 영향이 결합된 값"))
        assertTrue(result.professionalText.contains("PTSD 진단"))
        assertFalse(result.professionalText.contains("평균은"))
        assertFalse(result.professionalText.contains("평균만으로"))
        assertFalse(result.professionalText.contains("평균"))
    }

    @Test fun reviewedTraumaImpactContrastRequiresBothContextGates() {
        val test = DraftAssessmentBank.byRoute(130)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = if (question.domain == "원치 않는 기억과 재경험") 4 else 0
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: 0
        }
        val missingSelectedContext = DraftAssessmentEngine.analyze(test, answers)
        assertFalse(missingSelectedContext.generalText.contains("영역별 복합 불편·일상 영향 범주 대비"))

        val noTraumaContext = answers.toMutableList()
        noTraumaContext[test.questions.indexOfFirst { it.id == "TR-00" }] = 1
        val noTraumaResult = DraftAssessmentEngine.analyze(
            test, noTraumaContext,
            selectedContext = "떠올릴 수 있는 힘들었던 경험이 있음"
        )
        assertFalse(noTraumaResult.generalText.contains("영역별 복합 불편·일상 영향 범주 대비"))

        val uncertainTraumaContext = answers.toMutableList()
        uncertainTraumaContext[test.questions.indexOfFirst { it.id == "TR-00" }] = 2
        val uncertainResult = DraftAssessmentEngine.analyze(
            test, uncertainTraumaContext,
            selectedContext = "떠올릴 수 있는 힘들었던 경험이 있음"
        )
        assertFalse(uncertainResult.generalText.contains("영역별 복합 불편·일상 영향 범주 대비"))
    }

    @Test fun reviewedTraumaImpactContrastRequiresEvidenceAndUniqueEndpoints() {
        val test = DraftAssessmentBank.byRoute(130)!!
        fun fixture(high: String?, low: String?): List<Int> = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                high -> 4
                low -> 0
                else -> 2
            }
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: 0
        }
        val context = "떠올릴 수 있는 힘들었던 경험이 있음"
        val equalResult = DraftAssessmentEngine.analyze(
            test, fixture(null, null), selectedContext = context
        )
        assertFalse(equalResult.generalText.contains("영역별 복합 불편·일상 영향 범주 대비"))

        val partialAnswers = fixture("원치 않는 기억과 재경험", "경계·각성과 일상 영향").toMutableList()
        test.questions.filter { it.domain == "경계·각성과 일상 영향" }.take(3).forEach { question ->
            partialAnswers[test.questions.indexOf(question)] = -1
        }
        val partialResult = DraftAssessmentEngine.analyze(
            test, partialAnswers, selectedContext = context
        )
        assertFalse(partialResult.generalText.contains("영역별 복합 불편·일상 영향 범주 대비"))
        assertFalse(partialResult.professionalText.contains("외상 관련 복합 영향 프로필"))

        val tiedAnswers = fixture("원치 않는 기억과 재경험", "경계·각성과 일상 영향").toMutableList()
        val otherHigh = fixture("회피와 거리두기", null)
        test.questions.filter { it.domain == "회피와 거리두기" }.forEach { question ->
            val index = test.questions.indexOf(question)
            tiedAnswers[index] = otherHigh[index]
        }
        val tiedResult = DraftAssessmentEngine.analyze(
            test, tiedAnswers, selectedContext = context
        )
        assertFalse(tiedResult.generalText.contains("영역별 복합 불편·일상 영향 범주 대비"))
    }

    @Test fun reviewedTraumaImpactContrastRejectsPolarizedFacetResponses() {
        val test = DraftAssessmentBank.byRoute(130)!!
        val context = "떠올릴 수 있는 힘들었던 경험이 있음"
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                "원치 않는 기억과 재경험" -> 4
                "경계·각성과 일상 영향" -> 0
                else -> 2
            }
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: 0
        }.toMutableList()
        val firstHigh = test.questions.indexOfFirst {
            it.domain == "원치 않는 기억과 재경험"
        }
        answers[firstHigh] = 0
        val result = DraftAssessmentEngine.analyze(test, answers, selectedContext = context)
        assertFalse(result.generalText.contains("영역별 복합 불편·일상 영향 범주 대비"))
        assertFalse(result.professionalText.contains("외상 관련 복합 영향 프로필"))
    }

    @Test fun reviewedBorderlineReportComparesOrdinalSelfDescriptionCategories() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                "관계의 안정감과 거리" -> 4
                "자기 이미지와 정체감" -> 0
                else -> 2
            }
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: -1
        }
        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("영역별 자기서술 동의 범주 대비"))
        assertTrue(result.generalText.contains("관계의 안정감과 거리"))
        assertTrue(result.generalText.contains("자기 이미지와 정체감"))
        assertTrue(result.professionalText.contains("영역 간 자기서술 동의 프로필"))
        assertTrue(result.professionalText.contains("7/7개"))
        assertTrue(result.professionalText.contains("5/5개"))
        assertTrue(result.professionalText.contains("중립 동의가 아니라"))
        assertTrue(result.professionalText.contains("중앙 응답 범주는"))
        assertFalse(result.professionalText.contains("평균은"))
        assertFalse(result.professionalText.contains("평균만으로"))
        assertFalse(result.professionalText.contains("평균"))
        assertTrue(result.professionalText.contains("성격 유형 확정"))
    }

    @Test fun reviewedBorderlineAgreementContrastRequiresFourFacetsAndUniqueEndpoints() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        fun fixture(higher: String?, lower: String?): List<Int> = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                higher -> 4
                lower -> 0
                else -> 2
            }
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: -1
        }
        val equalResult = DraftAssessmentEngine.analyze(test, fixture(null, null))
        assertFalse(equalResult.generalText.contains("영역별 자기서술 동의 범주 대비"))

        val partialAnswers = fixture("관계의 안정감과 거리", "자기 이미지와 정체감").toMutableList()
        test.questions.filter { it.domain == "자기 이미지와 정체감" }.take(3).forEach { question ->
            partialAnswers[test.questions.indexOf(question)] = -1
        }
        val partialResult = DraftAssessmentEngine.analyze(test, partialAnswers)
        assertFalse(partialResult.generalText.contains("영역별 자기서술 동의 범주 대비"))
        assertFalse(partialResult.professionalText.contains("영역 간 자기서술 동의 프로필"))

        val tiedAnswers = fixture("관계의 안정감과 거리", "자기 이미지와 정체감").toMutableList()
        val emotionHigh = fixture("감정의 강도와 회복", null)
        test.questions.filter { it.domain == "감정의 강도와 회복" }.forEach { question ->
            val index = test.questions.indexOf(question)
            tiedAnswers[index] = emotionHigh[index]
        }
        val tiedResult = DraftAssessmentEngine.analyze(test, tiedAnswers)
        assertFalse(tiedResult.generalText.contains("영역별 자기서술 동의 범주 대비"))
        assertFalse(tiedResult.professionalText.contains("영역 간 자기서술 동의 프로필"))
    }

    @Test fun reviewedBorderlineAgreementContrastRejectsPolarizedFacets() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                "관계의 안정감과 거리" -> 4
                "자기 이미지와 정체감" -> 0
                else -> 2
            }
            rule.options.indices.firstOrNull { rule.options[it].score == target } ?: -1
        }.toMutableList()
        val firstRelationshipItem = test.questions.indexOfFirst {
            it.domain == "관계의 안정감과 거리"
        }
        answers[firstRelationshipItem] = 0
        val result = DraftAssessmentEngine.analyze(test, answers)
        assertFalse(result.generalText.contains("영역별 자기서술 동의 범주 대비"))
        assertFalse(result.professionalText.contains("영역 간 자기서술 동의 프로필"))
    }

    @Test fun reviewedFrequencyProfileContrastRequiresThreeScoredAnswersPerFacet() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val equalAnswers = frequencyContrastAnswers(test, higherDomain = null, lowerDomain = null)
        val equalResult = DraftAssessmentEngine.analyze(test, equalAnswers)
        assertFalse(equalResult.generalText.contains("영역별 빈도 범주 대비"))

        val partialAnswers = frequencyContrastAnswers(test, "기분과 흥미", "관계와 일상 기능").toMutableList()
        test.questions.filter { it.domain == "관계와 일상 기능" }.take(2).forEach { question ->
            partialAnswers[test.questions.indexOf(question)] = -1
        }
        val partialResult = DraftAssessmentEngine.analyze(test, partialAnswers)
        assertFalse(partialResult.generalText.contains("영역별 빈도 범주 대비"))
        assertFalse(partialResult.professionalText.contains("영역 간 빈도 범주 대비"))

        val tiedAnswers = frequencyContrastAnswers(test, "기분과 흥미", "관계와 일상 기능").toMutableList()
        val bodyHighAnswers = frequencyContrastAnswers(test, "몸과 생활 리듬", null)
        test.questions.filter { it.domain == "몸과 생활 리듬" }.forEach { question ->
            val index = test.questions.indexOf(question)
            tiedAnswers[index] = bodyHighAnswers[index]
        }
        val tiedResult = DraftAssessmentEngine.analyze(test, tiedAnswers)
        assertFalse(tiedResult.generalText.contains("영역별 빈도 범주 대비"))
        assertFalse(tiedResult.professionalText.contains("영역 간 빈도 범주 대비"))
    }

    @Test fun reviewedFrequencyProfileContrastRejectsPolarizedFacets() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val answers = frequencyContrastAnswers(test, "기분과 흥미", "관계와 일상 기능").toMutableList()
        val firstHigherQuestion = test.questions.indexOfFirst { it.domain == "기분과 흥미" }
        answers[firstHigherQuestion] = frequencyContrastAnswers(
            test, higherDomain = "관계와 일상 기능", lowerDomain = "기분과 흥미"
        )[firstHigherQuestion]
        val result = DraftAssessmentEngine.analyze(test, answers)
        assertFalse(result.generalText.contains("영역별 빈도 범주 대비"))
    }

    @Test fun opposingResponsesAreDistinguishedFromOrdinaryVariation() {
        val evidence = listOf(0.0, 2.0, 4.0).mapIndexed { index, score ->
            AssessmentNarrativeEvidence(
                domain = "정서 경험",
                prompt = "정서 경험 문항 ${index + 1}",
                selectedText = "",
                score = score,
                meaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE.name,
                metric = EvidenceMetric.FREQUENCY,
                contextTags = emptySet(),
                comparisonGroup = null,
                comparisonValue = null
            )
        }

        val general = AssessmentNarrativeEngine.domainStory(evidence, professional = false)
        val professional = AssessmentNarrativeEngine.domainStory(evidence, professional = true)

        assertNotNull(general)
        assertTrue(general!!.contains("경험이 거의 없는 때와 자주 나타나는 때가 함께 있어요."))
        assertNotNull(professional)
        assertTrue(professional!!.contains("낮은 측정값과 높은 측정값이 함께"))
        assertTrue(professional.contains("평균만으로 하나의 양상으로 묶기 어렵습니다"))
    }

    @Test fun empathyBoundaryStoryRequiresAllFourSpecificHighResourceItems() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMPATHY_TEST)!!
        fun highestAnswers(): List<Int> = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.filter { rule.options[it].score != null }.maxByOrNull { index ->
                val raw = rule.options[index].score!!
                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }
        val answers = highestAnswers()
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val matches = AssessmentNarrativeStoryMatcher.match(profile)
        val boundary = matches.first { it.storyId == "empathy-boundary" }

        assertEquals(setOf("EMP-11", "EMP-12", "EMP-19", "EMP-20"), boundary.evidenceQuestionIds.toSet())
        val boundarySection = AssessmentNarrativeStoryComposer.compose(profile, listOf(boundary)).single()
        assertTrue(boundarySection.generalText.contains("내가 지속해서 맡을 수 있는 시간과 에너지의 범위"))
        assertTrue(boundarySection.professionalText.contains("점수화된 자원 항목 4개"))
        assertTrue(boundarySection.professionalText.contains("실제 도움 행동의 빈도나 상대의 만족도를 측정하지는 않는다"))

        val mixed = answers.toMutableList()
        val weakBoundaryIndex = test.questions.indexOfFirst { it.id == "EMP-20" }
        mixed[weakBoundaryIndex] = 0
        val mixedProfile = AssessmentEvidenceProfileBuilder.fromDraft(test, DraftAssessmentEngine.analyze(test, mixed))
        assertFalse(AssessmentNarrativeStoryMatcher.match(mixedProfile).any { it.storyId == "empathy-boundary" })

        val partial = answers.toMutableList()
        partial[test.questions.indexOfFirst { it.id == "EMP-20" }] = -1
        val partialProfile = AssessmentEvidenceProfileBuilder.fromDraft(test, DraftAssessmentEngine.analyze(test, partial))
        assertFalse(AssessmentNarrativeStoryMatcher.match(partialProfile).any { it.storyId == "empathy-boundary" })
    }

    @Test fun empathyRecoveryDiscoverySeparatesEmotionalBurdenFromRecoveryResource() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMPATHY_TEST)!!
        val highAnswers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.filter { rule.options[it].score != null }.maxByOrNull { index ->
                val raw = rule.options[index].score!!
                if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }
        val result = DraftAssessmentEngine.analyze(test, highAnswers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val matches = AssessmentNarrativeStoryMatcher.match(profile)
        val recovery = matches.single { it.storyId == "empathy-recovery" }

        assertEquals(setOf("EMP-21", "EMP-22", "EMP-23"), recovery.evidenceQuestionIds.toSet())
        assertEquals(AssessmentStoryContrastKind.EMPATHY_DISTRESS_WITH_RECOVERY, recovery.contrastKind)
        assertEquals(listOf("공감-상황의-불편감"), recovery.contrastFacetIds)
        assertTrue(result.generalText.contains("공감 상황의 불편감에서 감정적 부담 신호도 함께 나타났어요."))
        assertTrue(result.generalText.contains("다음 일상으로 돌아갈 여지"))
        assertTrue(result.professionalText.contains("점수화된 자원 항목 3개"))
        assertTrue(result.professionalText.contains("높은 동의 수준의 정서적 부담 신호 2개"))
        assertTrue(result.professionalText.contains("회복 자원이 부담을 줄였거나 객관적 회복 속도가 빠르다고 단정할 수 없습니다."))

        val lowerDistress = highAnswers.toMutableList()
        listOf("EMP-09", "EMP-10").forEach { id ->
            lowerDistress[test.questions.indexOfFirst { it.id == id }] = 0
        }
        val lowerResult = DraftAssessmentEngine.analyze(test, lowerDistress)
        assertTrue(lowerResult.generalText.contains("감정적으로 무거운 대화가 끝난 뒤 잠시 자신의 상태를 확인하고"))
        assertFalse(lowerResult.generalText.contains("공감 상황의 불편감에서 감정적 부담 신호도 함께 나타났어요."))

        val mixedDistress = highAnswers.toMutableList()
        mixedDistress[test.questions.indexOfFirst { it.id == "EMP-10" }] = 1
        val mixedResult = DraftAssessmentEngine.analyze(test, mixedDistress)
        assertFalse(mixedResult.generalText.contains("공감 상황의 불편감에서 감정적 부담 신호도 함께 나타났어요."))

        val partial = highAnswers.toMutableList()
        partial[test.questions.indexOfFirst { it.id == "EMP-23" }] = -1
        val partialProfile = AssessmentEvidenceProfileBuilder.fromDraft(test, DraftAssessmentEngine.analyze(test, partial))
        assertFalse(AssessmentNarrativeStoryMatcher.match(partialProfile).any { it.storyId == "empathy-recovery" })
    }

    @Test fun supportedSelfViewResourcesProduceDistinctGeneralAndProfessionalStorySections() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val resourceFacet = profile.facets.firstOrNull {
            it.facetId == "자기-수용과-기본-가치감" &&
                it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name
        }
        assertNotNull(resourceFacet)
        assertTrue(resourceFacet!!.scoredResponses >= 3)
        assertTrue(AssessmentNarrativePlanner.plan(profile).generalInsights.any {
            it.kind == AssessmentNarrativeInsightKind.PERSONAL_RESOURCE
        })
        assertTrue(AssessmentNarrativeStoryMatcher.match(profile).isNotEmpty())

        assertTrue(result.generalText.contains("예를 들어"))
        assertTrue(result.generalText.contains("자원이 대응의 실마리가 될 수 있어요"))
        assertFalse(result.generalText.contains("부담으로 이어질 수 있어요"))
        assertTrue(result.professionalText.contains("자원 항목"))
        assertTrue(result.professionalText.contains("실제 인물의 일화"))
        assertNotEquals(result.generalText, result.professionalText)
    }

    @Test fun multipleStrengthStoriesVaryTheirOpeningsAndShareOneEvidenceCaveat() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val sections = AssessmentNarrativeStoryComposer.compose(
            profile,
            AssessmentNarrativeStoryMatcher.match(profile)
        )

        assertEquals(2, sections.size)
        assertTrue(sections[0].generalText.startsWith("예를 들어,"))
        assertTrue(sections[1].generalText.startsWith("또 하나의 활용 장면은"))
        assertTrue(sections[0].professionalText.startsWith("전환 조건:"))
        assertTrue(sections[1].professionalText.startsWith("다른 적용 장면:"))
        val professionalText = sections.joinToString(" ") { it.professionalText }
        assertEquals(1, Regex("실제 인물의 일화").findAll(professionalText).count())
        assertEquals(1, Regex("직접 측정된 결과가 아니라").findAll(professionalText).count())
        sections.forEach { section ->
            val story = AssessmentNarrativeStoryCatalog.findById(section.storyId)!!
            assertTrue("Missing caution for ${section.storyId}", section.professionalText.contains(story.caution))
            assertTrue(section.professionalText.contains("추가 긍정적 변화의 예시는 다음과 같습니다."))
            assertTrue(section.professionalText.contains(story.additionalBenefit))
            assertFalse("General report repeats the professional benefit", section.generalText.contains(story.additionalBenefit))
            val expectedOutcome = when (section.storyId) {
                "self-acceptance" -> "자기 가치 전체로 번지는 일을 줄이는 데 도움이 될 수 있어요."
                "self-trust" -> "작은 성공 경험을 쌓을 수 있어요."
                "self-kindness" -> "다음 시도를 준비하기 쉬워질 수 있어요."
                "inner-standard" -> "필요한 배움은 가져올 수 있어요."
                "recovery-rhythm" -> "다음 일을 이어가기 쉬워질 수 있어요."
                "emotion-noticing" -> "대응할 여지가 생길 수 있어요."
                "emotion-labeling" -> "구체적인 말로 바꾸는 데 도움이 될 수 있어요."
                "perspective-taking" -> "함께 선택할 수 있는 방법을 넓힐 수 있어요."
                "attuned-support" -> "필요한 도움을 건넬 수 있어요."
                else -> error("No reviewed general outcome for \${section.storyId}")
            }
            assertTrue("General story should show an additional positive outcome: \${section.storyId}", section.generalText.contains(expectedOutcome))
        }
    }

    @Test fun selfViewStoriesShareOneContrastWithoutRepeatingItInEitherReport() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val targetHigh = !question.domain.contains("비교와 외부 평가")
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else {
                    val interpreted = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                    if (targetHigh) interpreted else 4 - interpreted
                }
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val matches = AssessmentNarrativeStoryMatcher.match(profile)

        assertEquals(listOf("self-acceptance", "self-trust"), matches.map { it.storyId })
        assertEquals(listOf("비교와-외부-평가의-영향"), matches[0].contrastFacetIds)
        assertEquals(matches[0].contrastFacetIds, matches[1].contrastFacetIds)

        val sections = AssessmentNarrativeStoryComposer.compose(profile, matches)
        assertEquals(2, sections.size)
        val generalContrast =
            "비교와 외부 평가의 영향에서는 자원에 관한 설명과 자신의 모습이 맞닿는 정도가 상대적으로 낮아요."
        val professionalContrast =
            "영역별 차이: 비교와 외부 평가의 영향에서 자원에 관한 설명과 자신의 모습이 맞닿는 정도는 상대적으로 낮았습니다."

        assertEquals(1, Regex(Regex.escape(generalContrast)).findAll(result.generalText).count())
        assertEquals(1, Regex(Regex.escape(professionalContrast)).findAll(result.professionalText).count())
        assertFalse(sections[1].generalText.contains(generalContrast))
        assertFalse(sections[1].professionalText.contains(professionalContrast))
        assertFalse(result.professionalText.contains("영향의 자원에 관한"))
        assertNotEquals(result.generalText, result.professionalText)
    }

    @Test fun storyReferencesReadAsPersonCenteredEverydayScenes() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertTrue(result.generalText.contains("예를 들어,"))
        assertFalse(result.generalText.contains("사람를 떠올릴 수 있어요."))
        assertFalse(result.generalText.contains("같은 장면을 떠올릴 수 있어요."))
        assertTrue(result.professionalText.contains("인물 예시로는"))
        assertTrue(result.professionalText.contains("사람을 들 수 있습니다."))
        assertFalse(result.professionalText.contains("사람를 들 수 있습니다."))
        assertTrue(result.professionalText.contains("실제 인물의 일화"))
    }

    @Test fun sceneReferencesUseSceneSpecificEvidenceCaveats() {
        val evidence = (1..3).map { index ->
            AssessmentEvidenceUnit(
                questionId = "SCENE-$index",
                facetId = "scene-resource",
                facetLabel = "관계 경계 자원",
                prompt = "관계에서 가능한 범위를 어떻게 설명하나요?",
                selectedResponses = listOf("가능한 범위를 설명한다."),
                rawSignals = listOf(2),
                interpretedSignal = 2.0,
                meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                metric = EvidenceMetric.FREQUENCY,
                polarity = EvidencePolarity.POSITIVE,
                contextTags = emptySet(),
                signalDirections = listOf("positive"),
                isContextOnly = false,
                isSafetySignal = false
            )
        }
        val facet = AssessmentFacetProfile(
            facetId = "scene-resource",
            facetLabel = "관계 경계 자원",
            meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
            metric = EvidenceMetric.FREQUENCY,
            totalQuestions = 3,
            answeredQuestions = 3,
            scoredResponses = 3,
            meanSignal = 2.0,
            signalRange = 0.0,
            evidence = evidence
        )
        val profile = AssessmentEvidenceProfile(
            assessmentId = "scene-reference-test",
            title = "장면 비유 검증",
            timeframe = "최근 경험",
            totalQuestions = 3,
            answeredQuestions = 3,
            answerCoverage = 1.0,
            facets = listOf(facet),
            evidence = evidence
        )
        val match = AssessmentNarrativeStoryMatch(
            storyId = "boundary-care",
            facetId = "scene-resource",
            metric = EvidenceMetric.FREQUENCY,
            evidenceQuestionIds = evidence.map { it.questionId },
            semanticTags = emptySet(),
            contrastFacetIds = emptyList(),
            contrastKind = null
        )

        val personMatch = match.copy(storyId = "self-acceptance")
        val sections = AssessmentNarrativeStoryComposer.compose(profile, listOf(match, personMatch))
        val section = sections.first()
        val personSection = sections.last()
        val professionalText = sections.joinToString(" ") { it.professionalText }

        assertEquals(2, sections.size)
        assertTrue(section.professionalText.contains("일상 장면의 예로는"))
        assertTrue(section.professionalText.contains("특정 개인의 실제 경험을 재현한 이야기가 아니라"))
        assertTrue(section.professionalText.contains("거절 어려움을 이타심으로 단정하지 않는다."))
        assertTrue(personSection.professionalText.contains("인물 예시로는"))
        assertTrue(personSection.professionalText.contains("실제 인물의 일화나 개인의 성과를 입증하는 자료가 아니라"))
        val personStory = AssessmentNarrativeStoryCatalog.findById("self-acceptance")!!
        assertTrue(personSection.professionalText.contains(personStory.caution))
        assertEquals(1, Regex("특정 개인의 실제 경험을 재현한 이야기가 아니라").findAll(professionalText).count())
        assertEquals(1, Regex("실제 인물의 일화나 개인의 성과를 입증하는 자료가 아니라").findAll(professionalText).count())
        assertFalse(professionalText.contains("\${story.caution}"))
    }

    @Test fun secondStoryUsesCorrectObjectParticleForVowelEndingResourceLabel() {
        fun evidence(prefix: String, label: String): List<AssessmentEvidenceUnit> =
            (1..3).map { index ->
                AssessmentEvidenceUnit(
                    questionId = prefix + "-" + index,
                    facetId = prefix,
                    facetLabel = label,
                    prompt = "감정 경험을 살펴보는 문항",
                    selectedResponses = listOf("응답"),
                    rawSignals = listOf(2),
                    interpretedSignal = 2.0,
                    meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                    metric = EvidenceMetric.FREQUENCY,
                    polarity = EvidencePolarity.POSITIVE,
                    contextTags = emptySet(),
                    signalDirections = listOf("forward"),
                    isContextOnly = false,
                    isSafetySignal = false
                )
            }

        val awareness = evidence("emotion-awareness", "감정 알아차림")
        val labeling = evidence("emotion-labeling", "감정에 이름 붙이기")
        fun facet(id: String, label: String, items: List<AssessmentEvidenceUnit>) =
            AssessmentFacetProfile(
                facetId = id,
                facetLabel = label,
                meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                metric = EvidenceMetric.FREQUENCY,
                totalQuestions = 3,
                answeredQuestions = 3,
                scoredResponses = 3,
                meanSignal = 2.0,
                signalRange = 0.0,
                evidence = items
            )

        val profile = AssessmentEvidenceProfile(
            assessmentId = "story-particle-test",
            title = "이야기 조사 검증",
            timeframe = "평소 경험",
            totalQuestions = 6,
            answeredQuestions = 6,
            answerCoverage = 1.0,
            facets = listOf(
                facet("emotion-awareness", "감정 알아차림", awareness),
                facet("emotion-labeling", "감정에 이름 붙이기", labeling)
            ),
            evidence = awareness + labeling
        )
        fun match(id: String, items: List<AssessmentEvidenceUnit>) =
            AssessmentNarrativeStoryMatch(
                storyId = id,
                facetId = items.first().facetId,
                metric = EvidenceMetric.FREQUENCY,
                evidenceQuestionIds = items.map { it.questionId },
                semanticTags = emptySet(),
                contrastFacetIds = emptyList(),
                contrastKind = null
            )

        val sections = AssessmentNarrativeStoryComposer.compose(
            profile,
            listOf(match("emotion-noticing", awareness), match("emotion-labeling", labeling))
        )

        assertEquals(2, sections.size)
        assertTrue(sections[0].generalText.contains("몸의 긴장이나 필요한 것이 무엇인지"))
        assertTrue(sections[1].generalText.contains("감정에 이름 붙이기를 적절히 활용해 볼 수 있어요."))
        assertFalse(sections[1].generalText.contains("감정에 이름 붙이기을"))
        assertTrue(sections[1].generalText.contains("상대에게 전하고 싶은 요청"))
        assertTrue(sections[0].generalText.contains("대응할 여지가 생길 수 있어요."))
        assertTrue(sections[1].generalText.contains("구체적인 말로 바꾸는 데 도움이 될 수 있어요."))
        assertFalse(sections[1].professionalText.contains("짧게 메모해 보세요"))
    }

    @Test fun lessEstablishedResourceChallengeUsesGentleResponseBasedLanguage() {
        val storyEvidence = (1..3).map { index ->
            AssessmentEvidenceUnit(
                questionId = "STORY-$index",
                facetId = "reviewed-resource",
                facetLabel = "자기 수용",
                prompt = "자원을 어떻게 활용하나요?",
                selectedResponses = listOf("자원을 활용한다."),
                rawSignals = listOf(2),
                interpretedSignal = 2.0,
                meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                metric = EvidenceMetric.FREQUENCY,
                polarity = EvidencePolarity.POSITIVE,
                contextTags = emptySet(),
                signalDirections = listOf("positive"),
                isContextOnly = false,
                isSafetySignal = false
            )
        }
        val contrastEvidence = (1..3).map { index ->
            AssessmentEvidenceUnit(
                questionId = "CONTRAST-$index",
                facetId = "contrast-resource",
                facetLabel = "관계 경계",
                prompt = "관계에서 경계를 어떻게 세우나요?",
                selectedResponses = listOf("경계를 세운다."),
                rawSignals = listOf(0),
                interpretedSignal = 0.0,
                meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                metric = EvidenceMetric.FREQUENCY,
                polarity = EvidencePolarity.POSITIVE,
                contextTags = emptySet(),
                signalDirections = listOf("neutral"),
                isContextOnly = false,
                isSafetySignal = false
            )
        }
        fun facet(id: String, label: String, evidence: List<AssessmentEvidenceUnit>, mean: Double) =
            AssessmentFacetProfile(
                facetId = id,
                facetLabel = label,
                meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                metric = EvidenceMetric.FREQUENCY,
                totalQuestions = 3,
                answeredQuestions = 3,
                scoredResponses = 3,
                meanSignal = mean,
                signalRange = 0.0,
                evidence = evidence
            )
        val facets = listOf(
            facet("reviewed-resource", "자기 수용", storyEvidence, 2.0),
            facet("contrast-resource", "관계 경계", contrastEvidence, 0.0)
        )
        val profile = AssessmentEvidenceProfile(
            assessmentId = "resource-contrast-audit",
            title = "자원 대비 표현 검증",
            timeframe = "평소 경험",
            totalQuestions = 6,
            answeredQuestions = 6,
            answerCoverage = 1.0,
            facets = facets,
            evidence = storyEvidence + contrastEvidence
        )
        val match = AssessmentNarrativeStoryMatch(
            storyId = "self-acceptance",
            facetId = "reviewed-resource",
            metric = EvidenceMetric.FREQUENCY,
            evidenceQuestionIds = storyEvidence.map { it.questionId },
            semanticTags = emptySet(),
            contrastFacetIds = listOf("contrast-resource"),
            contrastKind = AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE,
            contrastMeaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
            contrastMetric = EvidenceMetric.FREQUENCY
        )

        val section = AssessmentNarrativeStoryComposer.compose(profile, listOf(match)).single()
        assertTrue(section.generalText.contains("관계 경계에서는 자원 활용 빈도가 상대적으로 낮아요."))
        assertFalse(section.generalText.contains("긍정적인 응답은 상대적으로 적었어요."))
        assertTrue(section.professionalText.contains("영역별 차이: 관계 경계에서 자원 활용 빈도는 상대적으로 낮았습니다."))
    }

    @Test fun lessEstablishedResourceChallengeUsesItsActualMeasurementMetric() {
        val expected = mapOf(
            EvidenceMetric.FREQUENCY to ("자원 활용 빈도가 상대적으로 낮아요." to "자원 활용 빈도는 상대적으로 낮았습니다."),
            EvidenceMetric.AGREEMENT to ("자원에 관한 설명과 자신의 모습이 맞닿는 정도가 상대적으로 낮아요." to "자원에 관한 설명과 자신의 모습이 맞닿는 정도는 상대적으로 낮았습니다."),
            EvidenceMetric.IMPACT to ("자원이 일상에 보탬이 되는 정도가 상대적으로 낮아요." to "자원이 일상에 보탬이 되는 정도는 상대적으로 낮았습니다."),
            EvidenceMetric.DURATION to ("자원을 활용하는 기간이 상대적으로 짧아요." to "자원을 활용하는 기간은 상대적으로 짧았습니다."),
            EvidenceMetric.EXPERIENCE_INTENSITY to ("자원이 도움이 된다고 체감하는 정도가 상대적으로 낮아요." to "자원이 도움이 된다고 체감하는 정도는 상대적으로 낮았습니다."),
            EvidenceMetric.QUANTITY to ("자원 활용량이 상대적으로 적어요." to "자원 활용량은 상대적으로 적었습니다."),
            EvidenceMetric.DIRECTIONAL_PREFERENCE to ("해당 방식에 대한 선호가 상대적으로 약해요." to "해당 방식에 대한 선호는 상대적으로 약했습니다."),
            EvidenceMetric.ENDORSED_BEHAVIOR to ("자원을 행동으로 옮기는 정도가 상대적으로 낮아요." to "자원을 행동으로 옮기는 정도는 상대적으로 낮았습니다.")
        )

        expected.forEach { (metric, phrases) ->
            val storyEvidence = (1..3).map { index ->
                AssessmentEvidenceUnit(
                    questionId = "STORY-$index",
                    facetId = "reviewed-resource",
                    facetLabel = "자기 수용",
                    prompt = "자원을 어떻게 활용하나요?",
                    selectedResponses = listOf("자원을 활용한다."),
                    rawSignals = listOf(2),
                    interpretedSignal = 2.0,
                    meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                    metric = metric,
                    polarity = EvidencePolarity.POSITIVE,
                    contextTags = emptySet(),
                    signalDirections = listOf("positive"),
                    isContextOnly = false,
                    isSafetySignal = false
                )
            }
            val contrastEvidence = (1..3).map { index ->
                AssessmentEvidenceUnit(
                    questionId = "CONTRAST-$index",
                    facetId = "contrast-resource",
                    facetLabel = "관계 경계",
                    prompt = "관계에서 자원을 어떻게 활용하나요?",
                    selectedResponses = listOf("자원을 활용한다."),
                    rawSignals = listOf(0),
                    interpretedSignal = 0.0,
                    meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                    metric = metric,
                    polarity = EvidencePolarity.POSITIVE,
                    contextTags = emptySet(),
                    signalDirections = listOf("neutral"),
                    isContextOnly = false,
                    isSafetySignal = false
                )
            }
            fun facet(
                id: String,
                label: String,
                evidence: List<AssessmentEvidenceUnit>,
                mean: Double
            ) = AssessmentFacetProfile(
                facetId = id,
                facetLabel = label,
                meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                metric = metric,
                totalQuestions = 3,
                answeredQuestions = 3,
                scoredResponses = 3,
                meanSignal = mean,
                signalRange = 0.0,
                evidence = evidence
            )
            val facets = listOf(
                facet("reviewed-resource", "자기 수용", storyEvidence, 2.0),
                facet("contrast-resource", "관계 경계", contrastEvidence, 0.0)
            )
            val profile = AssessmentEvidenceProfile(
                assessmentId = "resource-metric-contrast-audit",
                title = "지표별 자원 대비 표현 검증",
                timeframe = "평소 경험",
                totalQuestions = 6,
                answeredQuestions = 6,
                answerCoverage = 1.0,
                facets = facets,
                evidence = storyEvidence + contrastEvidence
            )
            val match = AssessmentNarrativeStoryMatch(
                storyId = "self-acceptance",
                facetId = "reviewed-resource",
                metric = metric,
                evidenceQuestionIds = storyEvidence.map { it.questionId },
                semanticTags = emptySet(),
                contrastFacetIds = listOf("contrast-resource"),
                contrastKind = AssessmentStoryContrastKind.LESS_ESTABLISHED_RESOURCE,
                contrastMeaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                contrastMetric = metric
            )
            val section = AssessmentNarrativeStoryComposer.compose(profile, listOf(match)).single()
            assertTrue("$metric general: ${section.generalText}", section.generalText.contains("관계 경계에서는 ${phrases.first}"))
            assertTrue("$metric professional: ${section.professionalText}", section.professionalText.contains("영역별 차이: 관계 경계에서 ${phrases.second}"))
            assertFalse(section.professionalText.contains("긍정적 자기보고는 낮은 편"))
            // Both facets have three scored responses. A lower signal is not fewer answers.
            assertFalse("$metric general must not imply fewer responses", section.generalText.contains("응답이 이번 검사에서 상대적으로 적었어요"))
            assertFalse("$metric professional must not imply fewer responses", section.professionalText.contains("응답은 상대적으로 적은 편"))
        }
    }

    @Test fun everyReviewedResourceStoryHasItsOwnPracticalActionAndPositiveOutcome() {
        val evidence = (1..3).map { index ->
            AssessmentEvidenceUnit(
                questionId = "RESOURCE-$index",
                facetId = "reviewed-resource",
                facetLabel = "개인 자원",
                prompt = "자원을 어떻게 활용하나요?",
                selectedResponses = listOf("자원을 활용한다."),
                rawSignals = listOf(2),
                interpretedSignal = 2.0,
                meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
                metric = EvidenceMetric.FREQUENCY,
                polarity = EvidencePolarity.POSITIVE,
                contextTags = emptySet(),
                signalDirections = listOf("positive"),
                isContextOnly = false,
                isSafetySignal = false
            )
        }
        val facet = AssessmentFacetProfile(
            facetId = "reviewed-resource",
            facetLabel = "개인 자원",
            meaning = DraftSignalMeaning.PERSONAL_RESOURCE.name,
            metric = EvidenceMetric.FREQUENCY,
            totalQuestions = 3,
            answeredQuestions = 3,
            scoredResponses = 3,
            meanSignal = 2.0,
            signalRange = 0.0,
            evidence = evidence
        )
        val profile = AssessmentEvidenceProfile(
            assessmentId = "resource-application-audit",
            title = "자원 활용 문장 검증",
            timeframe = "평소 경험",
            totalQuestions = 3,
            answeredQuestions = 3,
            answerCoverage = 1.0,
            facets = listOf(facet),
            evidence = evidence
        )
        val expectedOutcomes = mapOf(
            "self-acceptance" to "자기 가치 전체로 번지는 일을 줄이는 데 도움이 될 수 있어요.",
            "self-trust" to "작은 성공 경험을 쌓을 수 있어요.",
            "self-kindness" to "다음 시도를 준비하기 쉬워질 수 있어요.",
            "inner-standard" to "필요한 배움은 가져올 수 있어요.",
            "recovery-rhythm" to "다음 일을 이어가기 쉬워질 수 있어요.",
            "emotion-noticing" to "대응할 여지가 생길 수 있어요.",
            "emotion-labeling" to "구체적인 말로 바꾸는 데 도움이 될 수 있어요.",
            "perspective-taking" to "함께 선택할 수 있는 방법을 넓힐 수 있어요.",
            "attuned-support" to "필요한 도움을 건넬 수 있어요."
        )

        expectedOutcomes.forEach { (storyId, expectedOutcome) ->
            val match = AssessmentNarrativeStoryMatch(
                storyId = storyId,
                facetId = "reviewed-resource",
                metric = EvidenceMetric.FREQUENCY,
                evidenceQuestionIds = evidence.map { it.questionId },
                semanticTags = emptySet(),
                contrastFacetIds = emptyList(),
                contrastKind = null
            )
            val section = AssessmentNarrativeStoryComposer.compose(profile, listOf(match)).single()
            val story = AssessmentNarrativeStoryCatalog.findById(storyId)!!

            assertTrue("$storyId: practical action/outcome missing", section.generalText.contains(expectedOutcome))
            assertTrue("$storyId: professional benefit missing", section.professionalText.contains(story.additionalBenefit))
            assertTrue("$storyId: illustrative benefit caveat missing", section.professionalText.contains("직접 측정된 결과가 아니라"))
            assertFalse("$storyId: professional benefit duplicated in general", section.generalText.contains(story.additionalBenefit))
        }
    }

    @Test fun storyCatalogDistinguishesPersonReferencesFromSceneReferences() {
        assertEquals(
            AssessmentStoryReferenceKind.PERSON,
            AssessmentNarrativeStoryCatalog.findById("self-acceptance")?.referenceKind
        )
        assertEquals(
            AssessmentStoryReferenceKind.SCENE,
            AssessmentNarrativeStoryCatalog.findById("boundary-care")?.referenceKind
        )
        assertEquals(
            AssessmentStoryReferenceKind.SCENE,
            AssessmentNarrativeStoryCatalog.findById("high-standards")?.referenceKind
        )
        assertEquals(
            AssessmentStoryReferenceKind.SCENE,
            AssessmentNarrativeStoryCatalog.findById("conflict-avoidance")?.referenceKind
        )
    }

    @Test fun stressReportConnectsRepeatedBurdenWithSeparateRecoveryResources() {
        val test = DraftAssessmentBank.byRoute(124)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        assertTrue(profile.facets.any {
            it.facetId == "대처-자원과-회복-여지" &&
                it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name &&
                it.scoredResponses >= 3
        })
        assertTrue(AssessmentNarrativeStoryMatcher.match(profile).any { it.storyId == "recovery-rhythm" })

        assertTrue(result.generalText.contains("부담이 쌓이거나 일상에 영향을 준 경험도 자주 나타났어요."))
        assertTrue(result.generalText.contains("해야 할 일 사이에 잠시 쉬는 구간"))
        assertTrue(result.generalText.contains("다음 일을 이어가기 쉬워질 수 있어요."))
        assertFalse(result.generalText.contains("반복된 부담 신호"))
        assertTrue(result.professionalText.contains("인과관계를 단정할 근거는 없으므로"))
        assertTrue(result.generalText.contains("대처 자원과 회복 여지"))
        assertTrue(result.professionalText.contains("전환 조건"))
    }

    @Test fun stressRecoveryStoryNamesOnlyTheHigherBurdenFacets() {
        val test = DraftAssessmentBank.byRoute(124)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            val target = when (question.domain) {
                "요구와 부담의 누적" -> 4
                "대처 자원과 회복 여지" -> 4
                "일상 기능과 긴장의 영향" -> 0
                else -> 2
            }
            val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - target else target
            rule.options.indices.firstOrNull { rule.options[it].score == rawTarget } ?: -1
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val match = AssessmentNarrativeStoryMatcher.match(profile).single { it.storyId == "recovery-rhythm" }

        assertEquals(listOf("요구와-부담의-누적"), match.contrastFacetIds)
        assertTrue(result.generalText.contains("요구와 부담의 누적에서 부담이 쌓이는 경험도 자주 나타났어요."))
        assertFalse(result.generalText.contains("일상에 영향을 준 경험도 자주 나타났어요."))
        assertTrue(result.professionalText.contains("요구와 부담의 누적에서는 부담 신호가 상대적으로 두드러집니다."))
        assertFalse(result.professionalText.contains("일상 기능의 제약"))
    }

    @Test fun nonResourceDraftAssessmentsNeverReceiveForcedStrengthStories() {
        val routesWithoutRepeatedResourceFacets = listOf(
            118, 119, 120, 121, 122, 125, 126, 127, 128, 129, 130, 131,
            Theme2Routes.BPD_TEST, Theme2Routes.AUTISM_TEST
        )

        routesWithoutRepeatedResourceFacets.forEach { route ->
            val test = DraftAssessmentBank.byRoute(route)!!
            val answers = test.questions.map { 0 }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)

            assertTrue("route=$route", AssessmentNarrativeStoryMatcher.match(profile).isEmpty())
            assertFalse("route=$route", result.generalText.contains("전환 조건:"))
            assertFalse("route=$route", result.professionalText.contains("실제 인물의 일화"))
        }
    }

    @Test fun eatingResourceItemsRemainSeparateLimitedEvidenceFacets() {
        val test = DraftAssessmentBank.byRoute(128)!!
        val resourceQuestions = test.questions.filter { question ->
            DraftAssessmentEngine.ruleFor(test, question).meaning == DraftSignalMeaning.PERSONAL_RESOURCE
        }

        assertEquals(listOf("ATE-17", "ATE-18", "ATE-19"), resourceQuestions.map { it.id }.sorted())
        resourceQuestions.forEach { question ->
            assertEquals(EvidenceMetric.FREQUENCY, DraftAssessmentEngine.ruleFor(test, question).metric)
        }

        val result = DraftAssessmentEngine.analyze(test, List(test.questions.size) { 0 })
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val resourceFacets = profile.facets.filter {
            it.meaning == DraftSignalMeaning.PERSONAL_RESOURCE.name
        }

        assertEquals(3, resourceFacets.size)
        assertEquals(
            setOf("식사 리듬과 몸의 신호", "감정과 식사의 관계", "외부·사회적 단서의 영향"),
            resourceFacets.map { it.facetLabel }.toSet()
        )
        assertTrue(resourceFacets.all { it.totalQuestions == 1 && it.scoredResponses == 1 })
        assertTrue(AssessmentNarrativeStoryMatcher.match(profile).isEmpty())
        assertFalse(result.generalText.contains("전환 조건:"))
        assertFalse(result.professionalText.contains("실제 인물의 일화"))
    }

    @Test fun symptomOnlyAssessmentDoesNotReceiveAResourceStory() {
        val test = DraftAssessmentBank.byRoute(118)!!
        val answers = test.questions.map { 0 }

        val result = DraftAssessmentEngine.analyze(test, answers)

        assertFalse(result.generalText.contains("전환 조건:"))
        assertFalse(result.professionalText.contains("자원 항목"))
    }

    @Test fun empathyEmotionBoundaryTitleMatchesItsNarrativeSceneInBothReports() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMPATHY_TEST)!!
        val answers = test.questions.map { question ->
            val rule = DraftAssessmentEngine.ruleFor(test, question)
            rule.options.indices.maxByOrNull { index ->
                val raw = rule.options[index].score ?: Int.MIN_VALUE
                if (raw == Int.MIN_VALUE) raw
                else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
            } ?: -1
        }

        val result = DraftAssessmentEngine.analyze(test, answers)
        val expectedScene = "상대의 감정과 내 감정을 구분하고, 필요한 도움의 범위를 판단해야 할 때는,"
        val expectedProfessionalScene =
            "상대의 감정과 내 감정을 구분하고, 필요한 도움의 범위를 판단해야 할 때 생활에 남는 양상을 살펴봅니다."

        assertTrue(result.generalText.contains("공감 상황의 감정 구분·대처 자원에서는\n$expectedScene"))
        assertTrue(result.professionalText.contains(
            "공감 상황의 감정 구분·대처 자원에서는\n$expectedProfessionalScene"
        ))
        assertFalse(result.generalText.contains("공감 상황의 감정 구분·대처 자원에서는\n잠깐 멈추고 도움이나 회복 방법을 찾을 수 있을 때는,"))
        assertFalse(result.professionalText.contains("공감 상황의 감정 구분·대처 자원에서는\n잠깐 멈추고 도움이나 회복 방법을 찾을 수 있을 때는,"))
    }

    private fun frequencyContrastAnswers(
        test: DraftTest,
        higherDomain: String?,
        lowerDomain: String?
    ): List<Int> = test.questions.map { question ->
        val rule = DraftAssessmentEngine.ruleFor(test, question)
        val target = when (question.domain) {
            higherDomain -> 4
            lowerDomain -> 0
            else -> 2
        }
        val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - target else target
        rule.options.indices.firstOrNull { rule.options[it].score == rawTarget }
            ?: rule.options.indices.firstOrNull()
            ?: -1
    }

    @Test fun reviewedOcdAlcoholAndEatingContrastsUseOnlySameScaleFacets() {
        val ocd = DraftAssessmentBank.byRoute(120)!!
        val ocdResult = DraftAssessmentEngine.analyze(
            ocd, ordinalContrastAnswers(ocd, "책임감·확인 관련 부담", "원치 않는 생각의 침투")
        )
        assertTrue(ocdResult.generalText.contains("영역별 일상 영향 범주 대비"))
        assertTrue(ocdResult.professionalText.contains("OCD-13의 하루 시간 부담"))
        assertTrue(ocdResult.professionalText.contains("중앙 응답 범주"))

        val alcohol = DraftAssessmentBank.byRoute(127)!!
        val alcoholResult = DraftAssessmentEngine.analyze(
            alcohol, ordinalContrastAnswers(alcohol, "음주 동기와 상황", "음주 빈도와 양상")
        )
        assertTrue(alcoholResult.generalText.contains("음주 경험의 세부 빈도 대비"))
        assertTrue(alcoholResult.professionalText.contains("ALC-11·ALC-20의 발생 횟수"))
        assertTrue(alcoholResult.professionalText.contains("다음 날 영향 영역은"))
        listOf("ALC-11", "ALC-20").forEach { id ->
            val domain = alcoholResult.domains.single { result ->
                result.evidence.any { it.questionId == id }
            }
            assertEquals(id, EvidenceMetric.OCCURRENCE_COUNT, domain.metric)
        }

        val eating = DraftAssessmentBank.byRoute(128)!!
        val eatingResult = DraftAssessmentEngine.analyze(
            eating, ordinalContrastAnswers(eating, "감정과 식사의 관계", "외부·사회적 단서의 영향")
        )
        assertTrue(eatingResult.generalText.contains("식사 경험의 세부 빈도 대비"))
        assertTrue(eatingResult.professionalText.contains("식사 리듬과 몸의 신호"))
        assertTrue(eatingResult.professionalText.contains("ATE-16의 안전 확인"))
    }

    @Test fun reviewedOrdinalContrastsSuppressTiedPolarizedAndLowEvidenceOcdProfiles() {
        val assessment = DraftAssessmentBank.byRoute(120)!!

        val tied = DraftAssessmentEngine.analyze(
            assessment, ordinalContrastAnswers(assessment, tieAll = true)
        )
        assertFalse(tied.generalText.contains("영역별 일상 영향 범주 대비"))

        val polarized = DraftAssessmentEngine.analyze(
            assessment,
            ordinalContrastAnswers(
                assessment,
                highFacet = "책임감·확인 관련 부담",
                lowFacet = "원치 않는 생각의 침투",
                polarizedFacet = "대칭·정돈 관련 부담"
            )
        )
        assertFalse(polarized.generalText.contains("영역별 일상 영향 범주 대비"))

        val lowEvidenceFacet = assessment.questions
            .filter { it.domain == "책임감·확인 관련 부담" }
            .filter { DraftAssessmentEngine.ruleFor(assessment, it).metric == EvidenceMetric.IMPACT }
            .drop(2)
            .map { it.id }
            .toSet()
        val lowEvidence = DraftAssessmentEngine.analyze(
            assessment,
            ordinalContrastAnswers(
                assessment,
                highFacet = "책임감·확인 관련 부담",
                lowFacet = "원치 않는 생각의 침투",
                skippedQuestionIds = lowEvidenceFacet
            )
        )
        assertFalse(lowEvidence.generalText.contains("영역별 일상 영향 범주 대비"))
    }

    private fun ordinalContrastAnswers(
        assessment: DraftTest,
        highFacet: String? = null,
        lowFacet: String? = null,
        tieAll: Boolean = false,
        polarizedFacet: String? = null,
        skippedQuestionIds: Set<String> = emptySet()
    ): List<Int> {
        val targetMetric = when (assessment.route) {
            120 -> EvidenceMetric.IMPACT
            127, 128 -> EvidenceMetric.FREQUENCY
            else -> error("Unsupported ordinal contrast route=${assessment.route}")
        }
        val polarizedPositions = mutableMapOf<String, Int>()
        return assessment.questions.map { question ->
            if (question.id in skippedQuestionIds) return@map DraftAssessmentEngine.SKIPPED_ANSWER
            val rule = DraftAssessmentEngine.ruleFor(assessment, question)
            val options = DraftAssessmentEngine.optionsFor(assessment, question)
            if (rule.meaning == DraftSignalMeaning.CONTEXT_ONLY ||
                rule.meaning == DraftSignalMeaning.SAFETY_CHECK
            ) {
                val index = if (rule.meaning == DraftSignalMeaning.SAFETY_CHECK) {
                    options.indexOfFirst { !it.safetyConcern }.coerceAtLeast(0)
                } else 0
                return@map if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(assessment, question, setOf(index))
                } else index
            }

            val target = when {
                tieAll -> 2
                rule.meaning != DraftSignalMeaning.SYMPTOM_EXPERIENCE || rule.metric != targetMetric -> 2
                question.domain == polarizedFacet -> {
                    val position = polarizedPositions.getOrDefault(question.domain, 0)
                    polarizedPositions[question.domain] = position + 1
                    if (position % 2 == 0) 0 else 4
                }
                question.domain == highFacet -> 4
                question.domain == lowFacet -> 0
                else -> 2
            }
            val scored = options.indices.filter { options[it].score != null }
            val selected = scored.minByOrNull { index ->
                val raw = options[index].score!!
                val interpreted = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                kotlin.math.abs(interpreted - target)
            } ?: 0
            if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                DraftAssessmentEngine.encodeSelection(assessment, question, setOf(selected))
            } else selected
        }
    }


    @Test fun allTwentyOneAssessmentsSuppressPersonalizedFindingsWithoutAnsweredEvidence() {
        OneStageTestId.values().forEach { assessment ->
            val questions = OneStageQuestionBank.questions(assessment)
            val result = OneStageScoring.analyze(
                assessment, questions, List(questions.size) { -1 }
            )

            assertTrue("${assessment.title}: no valid answers must produce no measured domains",
                result.domains.isEmpty())
            listOf(result.generalText, result.professionalText).forEach { narrative ->
                assertTrue("${assessment.title}: missing evidence must be explicit",
                    narrative.contains("응답 근거가 없어 개인별 특성"))
                assertFalse("${assessment.title}: no-evidence output must not claim cross-domain comparison",
                    narrative.contains("영역 간 비교"))
                assertFalse("${assessment.title}: no-evidence output must not claim response-pattern discovery",
                    narrative.contains("세부 경험의 차이"))
            }
        }

        DraftAssessmentBank.tests.forEach { assessment ->
            val result = DraftAssessmentEngine.analyze(
                assessment, List(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            )

            assertEquals("${assessment.title}: every item is unanswered", 0, result.answered)
            assertTrue("${assessment.title}: no answered items must produce no measured domains",
                result.domains.isEmpty())
            assertTrue("${assessment.title}: general report must state the evidence limit",
                result.generalText.contains("점수화할 근거가 충분하지 않아"))
            assertTrue("${assessment.title}: professional report must state the evidence limit",
                result.professionalText.contains("점수화할 근거가 충분하지 않아"))
            assertFalse("${assessment.title}: no-evidence output must not invent a pattern story",
                result.generalText.contains("전환 조건:"))
            assertFalse("${assessment.title}: no-evidence output must not invent a professional pattern profile",
                result.professionalText.contains("영역 내 분포와 편차"))
        }
    }


    @Test fun oneAnsweredItemDoesNotCreateCrossDomainOrRepeatedPatternDiscoveries() {
        OneStageTestId.values().forEach { assessment ->
            val questions = OneStageQuestionBank.questions(assessment)
            val answers = MutableList(questions.size) { -1 }
            answers[0] = 0
            val result = OneStageScoring.analyze(assessment, questions, answers)

            assertEquals("${assessment.title}: exactly one measured domain", 1, result.domains.size)
            listOf(result.generalText, result.professionalText).forEach { narrative ->
                assertFalse("${assessment.title}: one answer cannot support cross-domain comparison",
                    narrative.contains("영역 간 비교"))
                assertFalse("${assessment.title}: one answer cannot support repeated-pattern discovery",
                    narrative.contains("세부 경험의 차이"))
            }
        }

        DraftAssessmentBank.tests.forEach { assessment ->
            val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            val selected = assessment.questions.indices.firstOrNull { index ->
                val question = assessment.questions[index]
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                rule.meaning !in setOf(DraftSignalMeaning.CONTEXT_ONLY, DraftSignalMeaning.SAFETY_CHECK) &&
                    rule.options.any { it.score != null }
            } ?: error("${assessment.title}: expected at least one scoreable item")
            val question = assessment.questions[selected]
            val rule = DraftAssessmentEngine.ruleFor(assessment, question)
            val option = rule.options.indices.first { rule.options[it].score != null }
            answers[selected] = if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                DraftAssessmentEngine.encodeSelection(assessment, question, setOf(option))
            } else option

            val result = DraftAssessmentEngine.analyze(assessment, answers)

            assertEquals("${assessment.title}: exactly one answered item", 1, result.answered)
            assertTrue("${assessment.title}: one item must remain explicitly insufficient evidence",
                result.patternFindings.all {
                    it.state == DraftPatternState.INSUFFICIENT && it.evidenceCount == 1
                })
            assertTrue("${assessment.title}: general report must disclose omitted answers",
                result.generalText.contains("답하지 않은 문항은 결과에 반영하지 않았습니다."))
            assertTrue("${assessment.title}: professional report must disclose omitted answers",
                result.professionalText.contains("답하지 않은 문항은 분석에 포함하지 않았습니다."))
            assertFalse("${assessment.title}: one item cannot produce a multi-item pattern story",
                result.generalText.contains("전환 조건:"))
            assertFalse("${assessment.title}: one item cannot produce a professional distribution profile",
                result.professionalText.contains("영역 내 분포와 편차"))
        }
    }


    @Test fun twoResponsesRemainInsufficientForRepeatedOrCrossDomainDiscoveries() {
        OneStageTestId.values().forEach { assessment ->
            val questions = OneStageQuestionBank.questions(assessment)
            val targetDomain = questions.groupBy { it.domain }.values.first { it.size >= 2 }
            val answers = MutableList(questions.size) { -1 }
            targetDomain.take(2).forEachIndexed { index, question ->
                val position = questions.indexOf(question)
                answers[position] = if (index == 0) {
                    question.choices.indices.minBy { question.choices[it].signal }
                } else {
                    question.choices.indices.maxBy { question.choices[it].signal }
                }
            }
            val result = OneStageScoring.analyze(assessment, questions, answers)

            assertEquals("${assessment.title}: only one domain has two responses", 1, result.domains.size)
            assertEquals("${assessment.title}: two responses are retained as evidence", 2,
                result.domains.single().evidence.size)
            listOf(result.generalText, result.professionalText).forEach { narrative ->
                assertFalse("${assessment.title}: two items cannot support cross-domain comparison",
                    narrative.contains("영역 간 비교"))
                assertFalse("${assessment.title}: two items cannot support repeated-pattern discovery",
                    narrative.contains("세부 경험의 차이"))
            }
        }

        var reviewedDrafts = 0
        val routesWithoutRepeatedNonResourceFacet = mutableSetOf<Int>()
        DraftAssessmentBank.tests.forEach { assessment ->
            val eligible = assessment.questions.filter { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                rule.mode == DraftAnswerMode.SINGLE_CHOICE &&
                    rule.meaning !in setOf(
                        DraftSignalMeaning.PERSONAL_RESOURCE,
                        DraftSignalMeaning.CONTEXT_ONLY,
                        DraftSignalMeaning.SAFETY_CHECK
                    ) &&
                    rule.options.count { it.score != null } >= 2
            }
            val group = eligible.groupBy { question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val tags = AssessmentEvidenceTagger.forDraft(assessment, question)
                Triple(tags.facetId, rule.meaning, rule.metric)
            }.values.firstOrNull { it.size >= 2 }
            if (group == null) {
                routesWithoutRepeatedNonResourceFacet += assessment.route
                return@forEach
            }

            val targets = group.take(2)
            val firstRule = DraftAssessmentEngine.ruleFor(assessment, targets.first())
            val firstTags = AssessmentEvidenceTagger.forDraft(assessment, targets.first())
            val answers = MutableList(assessment.questions.size) { DraftAssessmentEngine.SKIPPED_ANSWER }
            targets.forEachIndexed { index, question ->
                val rule = DraftAssessmentEngine.ruleFor(assessment, question)
                val options = DraftAssessmentEngine.optionsFor(assessment, question)
                val scoreable = options.indices.filter { options[it].score != null }
                val selected = if (index == 0) {
                    scoreable.minBy { option ->
                        val raw = options[option].score!!
                        if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                    }
                } else {
                    scoreable.maxBy { option ->
                        val raw = options[option].score!!
                        if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                    }
                }
                answers[assessment.questions.indexOf(question)] = selected
            }

            val result = DraftAssessmentEngine.analyze(assessment, answers)
            val finding = result.patternFindings.single {
                it.facetId == firstTags.facetId &&
                    it.meaning == firstRule.meaning &&
                    it.metric == firstRule.metric
            }

            assertEquals("${assessment.title}: exactly two items answered", 2, result.answered)
            assertEquals("${assessment.title}: two items remain insufficient evidence",
                DraftPatternState.INSUFFICIENT, finding.state)
            assertEquals("${assessment.title}: only two scored responses", 2, finding.evidenceCount)
            assertFalse("${assessment.title}: two items cannot support a general repeated-pattern story",
                result.generalText.contains("전환 조건:"))
            assertFalse("${assessment.title}: two items cannot support a professional distribution profile",
                result.professionalText.contains("영역 내 분포와 편차"))
            reviewedDrafts++
        }

        assertEquals("all 18 Draft assessments must be reviewed or explicitly excluded",
            18, reviewedDrafts + routesWithoutRepeatedNonResourceFacet.size)
    }

}
