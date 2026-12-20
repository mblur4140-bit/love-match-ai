package com.lovematchai

/**
 * Maps completed assessment depth to the level shown in the member profile.
 * The thresholds match the product's cumulative question counts: 16, 48, and 128.
 */
internal fun assessmentLevelForQuestionCount(totalQuestionCount: Int): Int = when {
    totalQuestionCount >= 128 -> 3
    totalQuestionCount >= 48 -> 2
    totalQuestionCount >= 16 -> 1
    else -> 0
}

/**
 * Keeps an interrupted assessment on an unanswered question after process recreation.
 * A previously selected answer remains editable by navigating backward, but a saved
 * pointer to an already answered question should not make the user repeat a step.
 */
internal fun resumeQuestionIndex(
    questionIds: List<String>,
    answers: Map<String, Int>,
    preferredIndex: Int
): Int {
    if (questionIds.isEmpty()) return 0
    val safePreferred = preferredIndex.coerceIn(0, questionIds.lastIndex)
    if (answers[questionIds[safePreferred]] == null) return safePreferred
    return questionIds.indexOfFirst { answers[it] == null }
        .takeIf { it >= 0 } ?: safePreferred
}

/** Validates a restored CORE DNA checkpoint against the selected assessment depth. */
internal fun isValidCoreAssessmentCheckpoint(
    questionIds: List<String>,
    answers: Map<String, Int>,
    depth: Int,
    started: Boolean
): Boolean {
    if (!started) return false
    val expectedCount = when (depth) {
        0 -> 16
        1 -> 48
        2 -> 128
        else -> return false
    }
    return questionIds.size == expectedCount &&
        questionIds.distinct().size == questionIds.size &&
        answers.keys.all { it in questionIds } &&
        answers.values.all { it in 1..5 } &&
        answers.size <= questionIds.size
}
