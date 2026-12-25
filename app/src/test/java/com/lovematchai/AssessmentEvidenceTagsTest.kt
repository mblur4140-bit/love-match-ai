// App page: 검사 허브·21개 검사 질문·일반/전문 리포트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentEvidenceTagsTest {
    @Test fun situationalContextTagSeparatesTemporalAndCausalPhrases() {
        val test = DraftTest(
            route = 999, title = "맥락 태그 검증", instructions = "평소 경험", art = "test",
            options = listOf("0", "1", "2", "3", "4"), contextOptions = emptyList(), questions = emptyList()
        )
        val causal = DraftQuestion("CTX-CAUSE", "일상", "이 문제 때문에 계획을 바꾸었다.")
        val temporal = DraftQuestion("CTX-TIME", "일상", "피곤할 때 잠시 쉬고 다시 시작한다.")
        val temporalPhrase = DraftQuestion("CTX-TIME-2", "일상", "그럴 때 잠시 대화를 멈춘다.")
        val demonstrative = DraftQuestion("CTX-THEN", "일상", "그때는 대화를 잠시 멈춘다.")

        assertFalse(AssessmentEvidenceTagger.forDraft(test, causal).contextTags.contains("situational_context"))
        assertTrue(AssessmentEvidenceTagger.forDraft(test, temporal).contextTags.contains("situational_context"))
        assertTrue(AssessmentEvidenceTagger.forDraft(test, temporalPhrase).contextTags.contains("situational_context"))
        assertTrue(AssessmentEvidenceTagger.forDraft(test, demonstrative).contextTags.contains("situational_context"))
    }
    @Test fun allDraftAssessmentQuestionsAndChoicesReceiveCautiousEvidenceTags() {
        val questions = DraftAssessmentBank.tests.flatMap { test ->
            test.questions.map { test to it }
        }
        assertEquals(256, questions.size)
        questions.forEach { (test, question) ->
            val tags = AssessmentEvidenceTagger.forDraft(test, question)
            assertEquals("assessment-route-${test.route}", tags.assessmentId)
            assertEquals(question.domain, tags.facetLabel)
            assertTrue(tags.facetId.isNotBlank())
            assertTrue(tags.contextTags.isNotEmpty())
            val expectedPolarity = when (DraftAssessmentEngine.ruleFor(test, question).polarity) {
                DraftScorePolarity.FORWARD -> EvidencePolarity.POSITIVE
                DraftScorePolarity.REVERSE -> EvidencePolarity.NEGATIVE
                DraftScorePolarity.NONE -> EvidencePolarity.MIXED
            }
            assertEquals(expectedPolarity, tags.polarity)
            assertEquals(test.instructions, tags.timeframe)
            assertEquals(question.domain, tags.reportSection)
            assertEquals(1.0, tags.evidenceWeight, 0.0)

            val rule = DraftAssessmentEngine.ruleFor(test, question)
            DraftAssessmentEngine.optionsFor(test, question).forEachIndexed { index, option ->
                val answerTags = AssessmentEvidenceTagger.forDraftChoice(test, question, index)
                assertEquals(index, answerTags.scalePosition)
                assertEquals(option.score.takeIf { rule.polarity != DraftScorePolarity.NONE }, answerTags.rawSignal)
                assertEquals(rule.metric, answerTags.metric)
                assertTrue(answerTags.interpretationNote.isNotBlank())
                val expectedDirection = when {
                    rule.meaning == DraftSignalMeaning.SAFETY_CHECK -> "separate_safety_signal"
                    rule.meaning == DraftSignalMeaning.CONTEXT_ONLY -> "context_only_not_scored"
                    option.score == null -> "uncertain_response_not_scored"
                    rule.polarity == DraftScorePolarity.REVERSE -> "reverse_scored_for_construct"
                    rule.polarity == DraftScorePolarity.FORWARD -> "forward_scored_for_construct"
                    else -> "context_only_not_scored"
                }
                assertEquals("question=${question.id}, choice=$index", expectedDirection, answerTags.signalDirection)
            }
        }
    }

    @Test fun oneStageProfessionalReportsSynthesizeResponsesWithoutQuestionOrChoiceExamples() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.mapIndexed { index, question -> index % question.choices.size }
            val result = OneStageScoring.analyze(test, questions, answers)

            questions.forEachIndexed { index, question ->
                assertFalse(
                    "Professional report must not quote question ${question.id} for ${test.name}",
                    result.professionalText.contains(question.prompt)
                )
                val selectedText = question.choices[answers[index]].text
                if (selectedText.length >= 16) {
                    assertFalse(
                        "Professional report must not quote a selected answer for ${test.name}",
                        result.professionalText.contains(selectedText)
                    )
                }
            }
            listOf("문항 근거", "선택 응답:", "질문 태그:", "응답 태그:", "해석 안내:")
                .forEach { label -> assertFalse(result.professionalText.contains(label)) }
            assertTrue(result.professionalText.contains("응답 패턴 검토:"))
        }
    }

    @Test fun oneStageGeneralReportsMentionObservedResponseVariation() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val result = OneStageScoring.analyze(test, questions, questions.map { 0 })
            val hasWideWithinDomainRange = result.domains.any { domain ->
                domain.evidence.filter { it.choiceTags.rawSignal != null }
                    .groupBy { it.choiceTags.metric }
                    .values.any { items ->
                        val signals = items.mapNotNull { it.choiceTags.rawSignal }
                        signals.size >= 3 && (signals.maxOrNull()!! - signals.minOrNull()!!) >= 2
                    }
            }
            if (hasWideWithinDomainRange) {
                assertTrue(
                    "General report should preserve observed response variation for ${test.name}",
                    result.generalText.contains("문항별 응답 폭")
                )
            }
        }
    }

    @Test fun oneStageProfessionalReportsDescribeWithinDomainResponseVariation() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val result = OneStageScoring.analyze(test, questions, questions.map { 0 })
            val domainsWithScoredEvidence = result.domains.count { domain ->
                domain.evidence.filter { it.choiceTags.rawSignal != null }
                    .groupBy { it.choiceTags.metric }
                    .values.any { it.size >= 3 }
            }
            val summaries = result.professionalText.split("응답 패턴 검토:").size - 1
            assertTrue(
                "Expected a pattern summary for each domain with at least three scored answers in ${test.name}",
                summaries >= domainsWithScoredEvidence
            )
            if (domainsWithScoredEvidence > 0) {
                assertTrue(result.professionalText.contains("검사 신뢰도나 응답의 진실성을 판정하는 지표는 아닙니다."))
            }
        }
    }

    @Test fun oneStageProfessionalReportsSelectEvidenceAcrossSignalRange() {
        var checkedExpandedDomain = false
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val result = OneStageScoring.analyze(test, questions, questions.map { 0 })

            result.domains.forEach { domain ->
                if (domain.evidence.size <= 3) return@forEach
                val ordered = domain.evidence.sortedBy { it.choiceTags.rawSignal ?: 0 }
                val expected = listOf(ordered.first(), ordered[ordered.size / 2], ordered.last())
                    .distinctBy { it.questionId }
                expected.forEach { item ->
                    assertTrue("Missing representative evidence ${item.questionId}", result.professionalText.contains(item.questionId))
                }
                val omitted = domain.evidence.firstOrNull { candidate ->
                    expected.none { it.questionId == candidate.questionId }
                }
                if (omitted != null) {
                    assertFalse("Non-representative evidence should not be selected arbitrarily: ${omitted.questionId}",
                        result.professionalText.contains(omitted.questionId))
                    checkedExpandedDomain = true
                }
            }
        }
        assertTrue("Expected at least one domain with representative evidence selection", checkedExpandedDomain)
    }

    @Test fun oneStageChoiceSignalDirectionsHaveReadableReportLabels() {
        val preferenceSignals = listOf(
            2 to "양의 방향 선호 신호",
            -2 to "음의 방향 선호 신호",
            0 to "균형·상황 의존 선호 신호"
        )
        preferenceSignals.forEach { (signal, expectedLabel) ->
            val choice = OneStageChoice("X", "선택", signal)
            val tags = AssessmentEvidenceTagger.forOneStageChoice(OneStageTestId.NBTI, choice)
            assertEquals(expectedLabel, AssessmentEvidenceTagger.signalDirectionLabel(tags.signalDirection))
        }

        val behavior = OneStageChoice("X", "선택", 1)
        val behaviorTags = AssessmentEvidenceTagger.forOneStageChoice(OneStageTestId.ADHD, behavior)
        assertEquals("자기보고 행동 경험 신호", AssessmentEvidenceTagger.signalDirectionLabel(behaviorTags.signalDirection))
        assertFalse(AssessmentEvidenceTagger.signalDirectionLabel(behaviorTags.signalDirection).contains("미분류"))
    }

    @Test fun allThreeLiveQuestionBanksReceiveQuestionAndResponseTags() {
        val taggedQuestions = OneStageTestId.values().flatMap { test ->
            OneStageQuestionBank.questions(test).map { test to it }
        }
        assertEquals(125, taggedQuestions.size)
        taggedQuestions.forEach { (test, question) ->
            val questionTags = AssessmentEvidenceTagger.forOneStage(test, question)
            assertEquals("assessment-${test.name.lowercase()}", questionTags.assessmentId)
            assertEquals(question.domain, questionTags.facetLabel)
            assertTrue(questionTags.contextTags.contains("self_report"))
            assertEquals(EvidencePolarity.UNASSESSED, questionTags.polarity)
            assertTrue(questionTags.timeframe.isNotBlank())

            question.choices.forEach { choice ->
                val answerTags = AssessmentEvidenceTagger.forOneStageChoice(test, choice)
                assertNotNull(answerTags.metric)
                assertEquals(choice.signal, answerTags.rawSignal)
                assertTrue(answerTags.interpretationNote.isNotBlank())
                if (test == OneStageTestId.NBTI) {
                    assertEquals(EvidenceMetric.DIRECTIONAL_PREFERENCE, answerTags.metric)
                } else {
                    assertEquals(EvidenceMetric.ENDORSED_BEHAVIOR, answerTags.metric)
                }
            }
        }
    }
}
