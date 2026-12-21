package com.lovematchai

/**
 * Public entry point for an assessment turn.
 *
 * It deliberately composes the existing analysis -> adaptive-question planner ->
 * orchestration pipeline without merging CORE DNA and NBTI scores. The caller
 * supplies the latest self-report NBTI profiles and lifecycle state; after the
 * user answers selected prompts, it calls this again with newEvidenceSinceLastAnalysis=true.
 */
object AssessmentIntelligenceCoordinator {
    fun nextStep(
        contextProfiles: List<ContextNbtiProfile>,
        alreadyAskedQuestionIds: Set<String> = emptySet(),
        newEvidenceSinceLastAnalysis: Boolean = false,
        userRequestedStop: Boolean = false,
        followUpRoundsUsed: Int = 0,
        maxFollowUpRounds: Int = 3,
        remainingQuestionBudget: Int = 6,
        minimumEvidenceSatisfied: Boolean = false,
        maxQuestionsPerTurn: Int = 3,
        completedFollowUpGaps: Set<QuestionEvidenceGap> = emptySet()
    ): IntelligenceCycleDirective {
        val analysisDrivenPlan = IntegratedPersonalityEngine.planFollowUpQuestions(
            contextProfiles = contextProfiles,
            alreadyAskedIds = alreadyAskedQuestionIds,
            maxQuestions = maxQuestionsPerTurn.coerceAtLeast(1),
            completedFollowUpGaps = completedFollowUpGaps
        )
        return QuestionAnalysisOrchestrator.coordinate(
            IntelligenceCycleSnapshot(
                questionPlan = analysisDrivenPlan,
                alreadyAskedQuestionIds = alreadyAskedQuestionIds,
                newEvidenceSinceLastAnalysis = newEvidenceSinceLastAnalysis,
                userRequestedStop = userRequestedStop,
                followUpRoundsUsed = followUpRoundsUsed,
                maxFollowUpRounds = maxFollowUpRounds,
                remainingQuestionBudget = remainingQuestionBudget,
                minimumEvidenceSatisfied = minimumEvidenceSatisfied
            )
        )
    }
}
