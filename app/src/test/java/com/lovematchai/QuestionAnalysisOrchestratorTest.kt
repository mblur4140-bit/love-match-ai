package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionAnalysisOrchestratorTest {
    private fun plan(vararg candidates: AdaptiveQuestionCandidate) = AdaptiveQuestionPlan(
        candidates = candidates.toList(),
        primaryGap = candidates.firstOrNull()?.gap,
        explanation = "근거 보완 질문"
    )

    private fun candidate(id: String) = AdaptiveQuestionCandidate(
        id = id,
        axisCode = "EI",
        gap = QuestionEvidenceGap.INSUFFICIENT_RESPONSES,
        prompt = "실제 경험을 설명해 주세요.",
        rationale = "근거 보완",
        priority = 80
    )

    @Test
    fun newAnswersReturnToAnalysisBeforeMoreQuestions() {
        val result = QuestionAnalysisOrchestrator.coordinate(
            IntelligenceCycleSnapshot(
                questionPlan = plan(candidate("q1")),
                newEvidenceSinceLastAnalysis = true
            )
        )

        assertEquals(IntelligenceCycleAction.RUN_ANALYSIS, result.action)
        assertTrue(result.nextQuestions.isEmpty())
    }

    @Test
    fun asksOnlyUnseenQuestionsWithinRemainingBudget() {
        val result = QuestionAnalysisOrchestrator.coordinate(
            IntelligenceCycleSnapshot(
                questionPlan = plan(candidate("q1"), candidate("q2")),
                alreadyAskedQuestionIds = setOf("q1"),
                remainingQuestionBudget = 1
            )
        )

        assertEquals(IntelligenceCycleAction.ASK_FOLLOW_UP, result.action)
        assertEquals(listOf("q2"), result.nextQuestions.map { it.id })
    }

    @Test
    fun stopsWithLimitationsWhenQuestionBudgetIsExhausted() {
        val result = QuestionAnalysisOrchestrator.coordinate(
            IntelligenceCycleSnapshot(
                questionPlan = plan(candidate("q1")),
                remainingQuestionBudget = 0,
                minimumEvidenceSatisfied = false
            )
        )

        assertEquals(IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS, result.action)
        assertTrue(result.analysisMustDiscloseInsufficientEvidence)
    }

    @Test
    fun userCanStopTheLoopAtAnyTime() {
        val result = QuestionAnalysisOrchestrator.coordinate(
            IntelligenceCycleSnapshot(
                questionPlan = plan(candidate("q1")),
                userRequestedStop = true
            )
        )

        assertEquals(IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS, result.action)
    }

    @Test
    fun noMoreQuestionsFinalizesWhenEvidenceIsSufficient() {
        val result = QuestionAnalysisOrchestrator.coordinate(
            IntelligenceCycleSnapshot(
                questionPlan = plan(),
                minimumEvidenceSatisfied = true
            )
        )

        assertEquals(IntelligenceCycleAction.FINALIZE, result.action)
    }

    @Test
    fun duplicateCandidateIdsAreCollapsed() {
        val result = QuestionAnalysisOrchestrator.coordinate(
            IntelligenceCycleSnapshot(
                questionPlan = plan(candidate("q1"), candidate("q1")),
                remainingQuestionBudget = 3
            )
        )

        assertEquals(1, result.nextQuestions.size)
    }
}
