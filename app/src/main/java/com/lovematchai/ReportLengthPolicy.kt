package com.lovematchai

/**
 * Shared visible-character targets for every assessment and relationship context.
 * Counts include spaces and punctuation in the rendered Korean report.
 *
 * These are editorial targets, not truncation limits: report generation must keep
 * complete sentences and may exceed a band slightly when evidence requires it.
 */
data class ReportCharacterRange(
    val minimum: Int,
    val target: Int,
    val maximum: Int
) {
    init {
        require(minimum > 0)
        require(minimum <= target)
        require(target <= maximum)
    }

    fun contains(count: Int): Boolean = count in minimum..maximum
}

data class AssessmentReportLengthPolicy(
    val level: Int,
    val general: ReportCharacterRange,
    val professional: ReportCharacterRange
)

object ReportLengthPolicy {
    private val policies = mapOf(
        1 to AssessmentReportLengthPolicy(
            level = 1,
            general = ReportCharacterRange(700, 850, 1_000),
            professional = ReportCharacterRange(2_000, 2_250, 2_500)
        ),
        2 to AssessmentReportLengthPolicy(
            level = 2,
            general = ReportCharacterRange(1_200, 1_400, 1_600),
            professional = ReportCharacterRange(3_500, 4_000, 4_500)
        ),
        3 to AssessmentReportLengthPolicy(
            level = 3,
            general = ReportCharacterRange(1_800, 2_100, 2_400),
            professional = ReportCharacterRange(5_500, 6_250, 7_000)
        )
    )

    fun forLevel(level: Int): AssessmentReportLengthPolicy =
        policies[level] ?: throw IllegalArgumentException("지원하지 않는 검사 레벨입니다: $level")

    /** CORE DNA and all four relationship assessments share this exact policy. */
    fun forAssessment(
        level: Int,
        context: RelationshipContext? = null
    ): AssessmentReportLengthPolicy {
        // Context is intentionally not used to alter length. It changes report content only.
        return forLevel(level)
    }

    /** Counts user-visible characters, including spaces and punctuation. */
    fun visibleCharacterCount(text: String): Int = text.length
}
