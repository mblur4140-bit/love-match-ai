package com.lovematchai

/**
 * RESPONSE DNA is a supplementary response-process signal, never a personality
 * score. Timing is interpreted relative to the same user's own baseline.
 */
data class ResponseTimingObservation(
    val questionId: String,
    val category: String,
    val elapsedMillis: Long,
    val confidencePercent: Int? = null,
    val answerChanged: Boolean = false,
    val interrupted: Boolean = false
)

enum class ResponseTempoPattern {
    FASTER_THAN_PERSONAL_BASELINE,
    SLOWER_THAN_PERSONAL_BASELINE,
    TYPICAL_FOR_PERSON,
    INSUFFICIENT_DATA
}

data class ResponseCategoryInsight(
    val category: String,
    val sampleCount: Int,
    val medianMillis: Long,
    val tempo: ResponseTempoPattern,
    val averageConfidencePercent: Int?,
    val answerChangeRatePercent: Int
)

data class ResponsePatternReport(
    val eligibleAnswerCount: Int,
    val personalMedianMillis: Long?,
    val categories: List<ResponseCategoryInsight>,
    val overallTempo: ResponseTempoPattern,
    val interpretation: String,
    val isSupplementaryOnly: Boolean = true
)

object ResponsePatternAnalyzer {
    private const val MIN_VALID_MILLIS = 250L
    private const val MAX_VALID_MILLIS = 120_000L
    private const val MIN_BASELINE_SAMPLES = 5
    private const val MIN_CATEGORY_SAMPLES = 3
    private const val FAST_RATIO = 0.65
    private const val SLOW_RATIO = 1.8

    fun analyze(observations: List<ResponseTimingObservation>): ResponsePatternReport {
        val valid = observations.filter {
            it.questionId.isNotBlank() &&
                it.category.isNotBlank() &&
                !it.interrupted &&
                it.elapsedMillis in MIN_VALID_MILLIS..MAX_VALID_MILLIS &&
                (it.confidencePercent == null || it.confidencePercent in 0..100)
        }
        val baseline = if (valid.size >= MIN_BASELINE_SAMPLES) median(valid.map { it.elapsedMillis }) else null

        val insights = valid.groupBy { it.category }.map { (category, answers) ->
            val categoryMedian = median(answers.map { it.elapsedMillis })
            val tempo = if (baseline == null || answers.size < MIN_CATEGORY_SAMPLES) {
                ResponseTempoPattern.INSUFFICIENT_DATA
            } else {
                classify(categoryMedian.toDouble() / baseline.toDouble())
            }
            val confidenceValues = answers.mapNotNull { it.confidencePercent }
            ResponseCategoryInsight(
                category = category,
                sampleCount = answers.size,
                medianMillis = categoryMedian,
                tempo = tempo,
                averageConfidencePercent = confidenceValues.takeIf { it.isNotEmpty() }?.average()?.toInt(),
                answerChangeRatePercent = (answers.count { it.answerChanged } * 100) / answers.size
            )
        }.sortedBy { it.category }

        val overall = if (baseline == null) ResponseTempoPattern.INSUFFICIENT_DATA
            else ResponseTempoPattern.TYPICAL_FOR_PERSON

        val interpretation = when {
            baseline == null ->
                "응답 패턴을 비교하기 위한 유효 응답이 아직 부족합니다. 성격 해석에는 사용하지 않습니다."
            else ->
                "응답 속도는 본인의 평소 속도와 비교한 보조 단서입니다. 빠르거나 느린 반응만으로 확신, 우유부단함 또는 성격을 단정하지 않습니다."
        }
        return ResponsePatternReport(valid.size, baseline, insights, overall, interpretation)
    }

    private fun classify(ratio: Double): ResponseTempoPattern = when {
        ratio <= FAST_RATIO -> ResponseTempoPattern.FASTER_THAN_PERSONAL_BASELINE
        ratio >= SLOW_RATIO -> ResponseTempoPattern.SLOWER_THAN_PERSONAL_BASELINE
        else -> ResponseTempoPattern.TYPICAL_FOR_PERSON
    }

    private fun median(values: List<Long>): Long {
        val sorted = values.sorted()
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[middle]
        else (sorted[middle - 1] + sorted[middle]) / 2
    }
}
