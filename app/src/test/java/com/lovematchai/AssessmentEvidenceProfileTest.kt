// App page: N/A — ACTIVE 21개 검사 공통 근거 프로필 단위 테스트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentEvidenceProfileTest {
    @Test
    fun allTwentyOneAssessmentProfilesRetainQuestionAndFacetCoverage() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.map { question ->
                val preferredSignal = if (test == OneStageTestId.NBTI) 0 else 0
                question.choices.indexOfFirst { it.signal == preferredSignal }
                    .takeIf { it >= 0 } ?: 0
            }
            val result = OneStageScoring.analyze(test, questions, answers)
            val profile = AssessmentEvidenceProfileBuilder.fromOneStage(test, questions, result)

            assertEquals(questions.size, profile.totalQuestions)
            assertEquals(questions.size, profile.answeredQuestions)
            assertEquals(questions.size, profile.facets.sumOf { it.totalQuestions })
            assertEquals(1.0, profile.answerCoverage, 0.0)
            assertTrue(profile.facets.isNotEmpty())
            assertEquals(
                if (test == OneStageTestId.NBTI) EvidenceMetric.DIRECTIONAL_PREFERENCE
                else EvidenceMetric.ENDORSED_BEHAVIOR,
                profile.facets.first().metric
            )
        }

        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                } else {
                    0
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)

            assertEquals(test.questions.size, profile.totalQuestions)
            assertEquals(result.answered, profile.answeredQuestions)
            assertEquals(test.questions.size, profile.facets.sumOf { it.totalQuestions })
            assertEquals(result.coverage, profile.answerCoverage, 0.0)
            assertTrue(profile.facets.isNotEmpty())
        }
    }

    @Test
    fun reversedAnswersKeepRawAndInterpretedSignalsSeparate() {
        val test = DraftAssessmentBank.byRoute(123)!!
        val question = test.questions.first { it.id == "SE-04" }
        val answers = test.questions.map { if (it.id == question.id) 0 else 0 }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val evidence = profile.evidence.first { it.questionId == question.id }

        assertEquals(listOf(0), evidence.rawSignals)
        assertEquals(4.0, evidence.interpretedSignal!!, 0.0)
        assertEquals(EvidencePolarity.NEGATIVE, evidence.polarity)
    }

    @Test
    fun contextAndSafetyEvidenceStayOutsideScoredSignals() {
        val test = DraftAssessmentBank.byRoute(127)!!
        val answers = test.questions.map { question ->
            when {
                question.id == "ALC-12" -> 1
                DraftAssessmentEngine.ruleFor(test, question).mode == DraftAnswerMode.MULTI_SELECT ->
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                else -> 0
            }
        }
        val result = DraftAssessmentEngine.analyze(test, answers)
        val profile = AssessmentEvidenceProfileBuilder.fromDraft(test, result)
        val safety = profile.safetyEvidence.single { it.questionId == "ALC-12" }
        val context = profile.contextEvidence.first { it.questionId == "ALC-04" }

        assertTrue(safety.isSafetySignal)
        assertNull(safety.interpretedSignal)
        assertTrue(context.isContextOnly)
        assertNull(context.interpretedSignal)
    }

    @Test
    fun unansweredOneStageProfileStillRetainsItsTimeframeAndFacetDefinitions() {
        val test = OneStageTestId.NBTI
        val questions = OneStageQuestionBank.questions(test)
        val result = OneStageScoring.analyze(test, questions, emptyList())
        val profile = AssessmentEvidenceProfileBuilder.fromOneStage(test, questions, result)

        assertEquals(questions.size, profile.totalQuestions)
        assertEquals(0, profile.answeredQuestions)
        assertEquals(0.0, profile.answerCoverage, 0.0)
        assertEquals("평소의 선호와 일상 선택", profile.timeframe)
        assertEquals(4, profile.facets.size)
        assertTrue(profile.facets.all { it.answeredQuestions == 0 && it.meanSignal == null })
    }
}
