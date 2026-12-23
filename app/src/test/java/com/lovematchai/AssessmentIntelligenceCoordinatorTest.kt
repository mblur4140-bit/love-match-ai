package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssessmentIntelligenceCoordinatorTest {
    @Test
    fun emptyEvidenceFinalizesWithTransparentLimitations() {
        val result = AssessmentIntelligenceCoordinator.nextStep(
            contextProfiles = emptyList(),
            minimumEvidenceSatisfied = false
        )

        assertEquals(IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS, result.action)
        assertTrue(result.analysisMustDiscloseInsufficientEvidence)
        assertTrue(result.nextQuestions.isEmpty())
    }

    @Test
    fun explicitStopOverridesQuestionPlanning() {
        val result = AssessmentIntelligenceCoordinator.nextStep(
            contextProfiles = emptyList(),
            userRequestedStop = true
        )

        assertEquals(IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS, result.action)
    }

    @Test
    fun newlySubmittedEvidenceAlwaysTriggersReanalysis() {
        val result = AssessmentIntelligenceCoordinator.nextStep(
            contextProfiles = emptyList(),
            newEvidenceSinceLastAnalysis = true
        )

        assertEquals(IntelligenceCycleAction.RUN_ANALYSIS, result.action)
    }

    @Test
    fun negativeQuestionLimitIsSafelyClamped() {
        val result = AssessmentIntelligenceCoordinator.nextStep(
            contextProfiles = emptyList(),
            maxQuestionsPerTurn = -5
        )

        assertEquals(IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS, result.action)
    }
}
