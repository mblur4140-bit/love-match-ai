package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveQuestionEngineTest {
    @Test
    fun contradictionIsPrioritizedOverGenericDeepening() {
        val plan = AdaptiveQuestionEngine.plan(
            listOf(QuestionEvidenceSnapshot(
                axisCode = "TF",
                answeredCount = 8,
                consistencyPercent = 80,
                hasContradictorySignals = true,
                hasBehaviorExample = true,
                hasMeaningExploration = true
            ))
        )

        assertEquals(QuestionEvidenceGap.POSSIBLE_CONTRADICTION, plan.primaryGap)
        assertTrue(plan.candidates.first().prompt.contains("실제 사례"))
    }

    @Test
    fun lowConsistencyAndContextDifferenceProduceTargetedQuestions() {
        val plan = AdaptiveQuestionEngine.plan(
            listOf(QuestionEvidenceSnapshot(
                axisCode = "EI",
                answeredCount = 8,
                consistencyPercent = 52,
                contextCount = 3,
                contextScoreRange = 24
            )),
            maxQuestions = 3
        )

        assertTrue(plan.candidates.any { it.gap == QuestionEvidenceGap.LOW_CONSISTENCY })
        assertTrue(plan.candidates.any { it.gap == QuestionEvidenceGap.CROSS_CONTEXT_DIFFERENCE })
    }

    @Test
    fun askedQuestionsAreNotRepeated() {
        val snapshot = QuestionEvidenceSnapshot(
            axisCode = "JP",
            answeredCount = 2,
            consistencyPercent = 50
        )
        val asked = "adaptive_jp_insufficient_responses"

        val plan = AdaptiveQuestionEngine.plan(listOf(snapshot), setOf(asked))

        assertTrue(plan.candidates.none { it.id == asked })
    }

    @Test
    fun plannerDoesNotCreateQuestionsForUnknownAxes() {
        val plan = AdaptiveQuestionEngine.plan(
            listOf(QuestionEvidenceSnapshot("UNKNOWN", 0, 0))
        )

        assertTrue(plan.candidates.isEmpty())
        assertEquals(null, plan.primaryGap)
    }
    @Test
    fun meaningQuestionsUseExistingNbtiAxisToExploreValuesAndBehaviorWithoutTypingTheUser() {
        val plan = AdaptiveQuestionEngine.plan(
            listOf(
                QuestionEvidenceSnapshot(
                    axisCode = "TF",
                    answeredCount = 8,
                    consistencyPercent = 82,
                    hasBehaviorExample = true,
                    hasMeaningExploration = false
                )
            )
        )
        val candidate = plan.candidates.first { it.gap == QuestionEvidenceGap.MOTIVATION_AND_MEANING }
        assertTrue(candidate.prompt.contains("원칙과 일관성"))
        assertTrue(candidate.prompt.contains("상대의 감정"))
        assertTrue(candidate.prompt.contains("실제 사례") || candidate.prompt.contains("실제"))
        assertTrue(candidate.rationale.contains("특정 성향을 전제하지"))
    }

}
