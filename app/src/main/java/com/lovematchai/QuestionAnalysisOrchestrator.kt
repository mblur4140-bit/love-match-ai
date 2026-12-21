package com.lovematchai

/**
 * Coordinates the question and analysis engines as one bounded feedback loop.
 *
 * This is a deterministic orchestration policy, not another personality scorer.
 * It decides which subsystem should act next, prevents repeated questions, and
 * ensures that a result can be finalized with explicit limitations when the
 * follow-up budget is exhausted or the user chooses to stop.
 */
enum class IntelligenceCycleAction {
    RUN_ANALYSIS,
    ASK_FOLLOW_UP,
    FINALIZE,
    FINALIZE_WITH_LIMITATIONS,
    PAUSE_FOR_USER
}

data class IntelligenceCycleSnapshot(
    val questionPlan: AdaptiveQuestionPlan,
    val alreadyAskedQuestionIds: Set<String> = emptySet(),
    val newEvidenceSinceLastAnalysis: Boolean = false,
    val userRequestedStop: Boolean = false,
    val followUpRoundsUsed: Int = 0,
    val maxFollowUpRounds: Int = 3,
    val remainingQuestionBudget: Int = 6,
    val minimumEvidenceSatisfied: Boolean = false
)

data class IntelligenceCycleDirective(
    val action: IntelligenceCycleAction,
    val nextQuestions: List<AdaptiveQuestionCandidate>,
    val reason: String,
    val analysisMustDiscloseInsufficientEvidence: Boolean
)

/**
 * The single coordination point between adaptive questioning and analysis.
 * Call again after each submitted answer batch, passing the updated analysis
 * plan, question history and remaining budgets.
 */
object QuestionAnalysisOrchestrator {
    fun coordinate(snapshot: IntelligenceCycleSnapshot): IntelligenceCycleDirective {
        require(snapshot.followUpRoundsUsed >= 0) { "followUpRoundsUsed cannot be negative" }
        require(snapshot.maxFollowUpRounds >= 0) { "maxFollowUpRounds cannot be negative" }
        require(snapshot.remainingQuestionBudget >= 0) { "remainingQuestionBudget cannot be negative" }

        if (snapshot.userRequestedStop) {
            return directive(
                IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS,
                "사용자가 질문을 중단했습니다. 확보된 응답 범위 안에서 한계를 명시해 분석합니다.",
                disclose = !snapshot.minimumEvidenceSatisfied
            )
        }

        // New answers always return to analysis before another question is chosen.
        if (snapshot.newEvidenceSinceLastAnalysis) {
            return directive(
                IntelligenceCycleAction.RUN_ANALYSIS,
                "새 응답이 들어왔습니다. 질문을 추가하기 전에 분석엔진이 근거를 다시 평가합니다."
            )
        }

        val unseenQuestions = snapshot.questionPlan.candidates
            .distinctBy { it.id }
            .filterNot { it.id in snapshot.alreadyAskedQuestionIds }

        if (unseenQuestions.isEmpty()) {
            return if (snapshot.minimumEvidenceSatisfied) {
                directive(
                    IntelligenceCycleAction.FINALIZE,
                    "현재 분석에서 우선 확인할 추가 질문이 없습니다. 확보된 근거로 결과를 확정합니다."
                )
            } else {
                directive(
                    IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS,
                    "추가 질문 후보가 없지만 근거가 충분하지 않습니다. 부족한 근거와 불확실성을 결과에 표시합니다.",
                    disclose = true
                )
            }
        }

        if (snapshot.followUpRoundsUsed >= snapshot.maxFollowUpRounds ||
            snapshot.remainingQuestionBudget == 0
        ) {
            return directive(
                IntelligenceCycleAction.FINALIZE_WITH_LIMITATIONS,
                "추가 질문 한도에 도달했습니다. 질문을 무한 반복하지 않고 현재 근거의 한계를 표시합니다.",
                disclose = !snapshot.minimumEvidenceSatisfied
            )
        }

        val selected = unseenQuestions.take(snapshot.remainingQuestionBudget)
        return IntelligenceCycleDirective(
            action = IntelligenceCycleAction.ASK_FOLLOW_UP,
            nextQuestions = selected,
            reason = snapshot.questionPlan.explanation,
            analysisMustDiscloseInsufficientEvidence = false
        )
    }

    private fun directive(
        action: IntelligenceCycleAction,
        reason: String,
        disclose: Boolean = false
    ) = IntelligenceCycleDirective(
        action = action,
        nextQuestions = emptyList(),
        reason = reason,
        analysisMustDiscloseInsufficientEvidence = disclose
    )
}
