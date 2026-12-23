package com.lovematchai

/** Normalized, non-scoring audit record for a question-bank item. */
data class QuestionQualityRecord(
    val id: String,
    val axisCode: String,
    val prompt: String,
    val context: String,
    val choiceA: String = "",
    val choiceB: String = "",
    val answerOptions: List<String> = emptyList()
)

enum class QuestionQualityIssue {
    BLANK_ID,
    BLANK_PROMPT,
    MISSING_AXIS,
    MISSING_CONTEXT,
    DUPLICATE_ID,
    DUPLICATE_PROMPT,
    VAGUE_FREQUENCY_WORDING,
    POSSIBLE_DOUBLE_BARREL,
    EXTREME_PROMPT_LENGTH,
    EMPTY_OR_DUPLICATE_CHOICES,
    MISSING_ANSWER_OPTIONS,
    ANSWER_OPTION_COUNT,
    DUPLICATE_ANSWER_OPTION,
    LOW_INFORMATION_ANSWER_OPTIONS
}

data class QuestionQualityFinding(
    val questionId: String,
    val issue: QuestionQualityIssue,
    val detail: String
)

data class QuestionQualityReport(
    val totalQuestions: Int,
    val auditedQuestions: Int,
    val findings: List<QuestionQualityFinding>
) {
    val blockingCount: Int get() = findings.count {
        it.issue in setOf(
            QuestionQualityIssue.BLANK_ID,
            QuestionQualityIssue.BLANK_PROMPT,
            QuestionQualityIssue.MISSING_AXIS,
            QuestionQualityIssue.MISSING_CONTEXT,
            QuestionQualityIssue.DUPLICATE_ID,
            QuestionQualityIssue.DUPLICATE_PROMPT
        )
    }

    val warningCount: Int get() = findings.size - blockingCount
    val isStructurallyValid: Boolean get() = blockingCount == 0
}

/**
 * Static quality checks are guardrails, not a substitute for expert review or
 * psychometric validation. Warnings never alter scores or silently rewrite items.
 */
object QuestionDataQualityAuditor {
    private val vagueTerms = listOf("자주", "보통", "적당히", "대체로", "많이", "잘하는 편")
    private val compoundMarkers = listOf("그리고", "또는", "하면서", "뿐 아니라", "뿐만 아니라")

    fun audit(records: List<QuestionQualityRecord>): QuestionQualityReport {
        val findings = mutableListOf<QuestionQualityFinding>()
        records.forEach { item ->
            if (item.id.isBlank()) findings += finding(item, QuestionQualityIssue.BLANK_ID, "문항 ID가 비어 있습니다.")
            if (item.prompt.isBlank()) findings += finding(item, QuestionQualityIssue.BLANK_PROMPT, "질문 문장이 비어 있습니다.")
            if (item.axisCode.isBlank()) findings += finding(item, QuestionQualityIssue.MISSING_AXIS, "측정 축 메타데이터가 없습니다.")
            if (item.context.isBlank()) findings += finding(item, QuestionQualityIssue.MISSING_CONTEXT, "상황 맥락 메타데이터가 없습니다.")
            val prompt = item.prompt.trim()
            if (prompt.length !in 12..180) {
                findings += finding(item, QuestionQualityIssue.EXTREME_PROMPT_LENGTH, "질문 길이가 12~180자 권장 범위를 벗어납니다.")
            }
            if (vagueTerms.any { prompt.contains(it) }) {
                findings += finding(item, QuestionQualityIssue.VAGUE_FREQUENCY_WORDING, "빈도나 정도를 구체화할 필요가 있는 표현이 포함되어 있습니다.")
            }
            if (compoundMarkers.any { prompt.contains(it) }) {
                findings += finding(item, QuestionQualityIssue.POSSIBLE_DOUBLE_BARREL, "두 가지 행동이나 판단을 한 문항에서 묻는지 검토해야 합니다.")
            }
            if (item.answerOptions.isEmpty()) {
                findings += finding(item, QuestionQualityIssue.MISSING_ANSWER_OPTIONS, "정보가 구별되는 5개 객관식 답안이 아직 작성되지 않았습니다.")
            } else {
                if (item.answerOptions.size != 5) {
                    findings += finding(item, QuestionQualityIssue.ANSWER_OPTION_COUNT, "객관식 선택지는 정확히 5개여야 합니다.")
                }
                val normalizedOptions = item.answerOptions.map(::normalize)
                if (normalizedOptions.distinct().size != normalizedOptions.size) {
                    findings += finding(item, QuestionQualityIssue.DUPLICATE_ANSWER_OPTION, "다섯 선택지 중 표현이 중복됩니다.")
                }
                if (item.answerOptions.size == 5 && item.answerOptions.count { it.trim().length >= 12 } < 4) {
                    findings += finding(item, QuestionQualityIssue.LOW_INFORMATION_ANSWER_OPTIONS, "선택지 대부분이 너무 짧아 행동 차이를 구분하기 어렵습니다.")
                }
            }
            if (item.choiceA.isNotBlank() || item.choiceB.isNotBlank()) {
                if (item.choiceA.isBlank() || item.choiceB.isBlank() ||
                    normalize(item.choiceA) == normalize(item.choiceB)) {
                    findings += finding(item, QuestionQualityIssue.EMPTY_OR_DUPLICATE_CHOICES, "양쪽 선택지가 비어 있거나 의미상 동일합니다.")
                }
            }
        }

        records.filter { it.id.isNotBlank() }.groupBy { it.id }.filterValues { it.size > 1 }
            .forEach { (id, duplicates) ->
                duplicates.forEach { item ->
                    findings += finding(item, QuestionQualityIssue.DUPLICATE_ID, "중복 문항 ID: $id")
                }
            }

        records.filter { it.prompt.isNotBlank() }
            .groupBy { "${it.axisCode}| ${it.context}| ${normalize(it.prompt)}" }
            .filterValues { it.size > 1 }
            .values.flatten().forEach { item ->
                findings += finding(item, QuestionQualityIssue.DUPLICATE_PROMPT, "같은 축과 맥락 안에 동일 문장이 반복됩니다.")
            }

        return QuestionQualityReport(records.size, records.size, findings.distinct())
    }

    private fun normalize(value: String): String =
        value.lowercase().replace(Regex("[\\s\\p{Punct}·ㆍ…“”‘’]"), "")

    private fun finding(
        item: QuestionQualityRecord,
        issue: QuestionQualityIssue,
        detail: String
    ) = QuestionQualityFinding(item.id, issue, detail)
}
