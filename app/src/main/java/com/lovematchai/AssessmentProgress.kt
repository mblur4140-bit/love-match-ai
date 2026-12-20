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
