package com.lovematchai

import org.json.JSONArray

/** A completed, user-consented relationship NBTI answer shared for pair analysis. */
internal data class SharedNbtiAnswer(
    val id: String,
    val axis: String,
    val prompt: String,
    val leftLabel: String,
    val rightLabel: String,
    val value: Int
)

internal data class PairAnswerInsight(
    val summary: String,
    val sections: List<ProfessionalReportSection>,
    val sharedStrengths: List<String>,
    val adjustmentPoints: List<String>,
    val conversationPlan: List<String>,
    val weeklyPractice: List<String>
)

/**
 * Compares the two directly submitted answer sets. Different question IDs are
 * not treated as identical scenarios; comparisons are made by axis, with
 * each person's own prompt/choice shown as evidence.
 */
internal object PairAnswerAnalysisEngine {
    private val axes = listOf(
        "EI" to "교류와 에너지 회복",
        "SN" to "정보를 이해하는 방식",
        "TF" to "판단과 배려의 기준",
        "JP" to "계획과 변화에 대한 태도"
    )

    fun analyze(context: RelationshipContext, first: List<SharedNbtiAnswer>, second: JSONArray): PairAnswerInsight {
        val theirs = (0 until second.length()).mapNotNull { i ->
            second.optJSONObject(i)?.let { o ->
                SharedNbtiAnswer(
                    id = o.optString("question_id"),
                    axis = o.optString("axis"),
                    prompt = o.optString("prompt"),
                    leftLabel = o.optString("left_label"),
                    rightLabel = o.optString("right_label"),
                    value = o.optInt("value", 0)
                )
            }
        }
        return analyze(context, first, theirs)
    }

    /** Pure Kotlin overload keeps the comparison engine independently testable on the JVM. */
    fun analyze(context: RelationshipContext, first: List<SharedNbtiAnswer>, second: List<SharedNbtiAnswer>): PairAnswerInsight {
        require(first.isNotEmpty() && second.isNotEmpty()) { "양쪽의 직접 답안이 모두 필요해요." }
        val theirs = second.filter { it.axis in axes.map { axis -> axis.first } && it.value in 1..5 && it.prompt.isNotBlank() }
        val ours = first.filter { it.axis in axes.map { axis -> axis.first } && it.value in 1..5 && it.prompt.isNotBlank() }
        require(ours.isNotEmpty() && theirs.isNotEmpty()) { "공유된 답안 형식을 확인할 수 없어요." }
        fun tendency(items: List<SharedNbtiAnswer>): String {
            val average = items.map { it.value }.average()
            return when {
                average <= 2.25 -> "왼쪽 선택지 쪽 선호"
                average >= 3.75 -> "오른쪽 선택지 쪽 선호"
                average in 2.6..3.4 -> "양쪽 선택지를 균형 있게 선택"
                else -> "상황에 따라 선택이 달라지는 경향"
            }
        }
        val sections = axes.mapNotNull { (axis, title) ->
            val a = ours.filter { it.axis == axis }
            val b = theirs.filter { it.axis == axis }
            if (a.isEmpty() || b.isEmpty()) return@mapNotNull null
            val at = tendency(a)
            val bt = tendency(b)
            val avgA = a.map { it.value }.average()
            val avgB = b.map { it.value }.average()
            val difference = kotlin.math.abs(avgA - avgB)
            val finding = when {
                difference < 0.75 -> "두 사람 모두 이 축에서 비슷한 응답 경향을 보였어요. 다만 비슷한 평균이 모든 상황에서 같은 반응을 뜻하지는 않아요."
                else -> "이 축에서 두 사람의 응답 경향이 다르게 나타났어요. 한쪽은 $at, 다른 한쪽은 $bt 경향이 있어 서로 편안한 방식이 다를 수 있어요."
            }
            val evidenceA = a.take(2).joinToString(" / ") { "“${it.prompt}” → ${choice(it)}" }
            val evidenceB = b.take(2).joinToString(" / ") { "“${it.prompt}” → ${choice(it)}" }
            ProfessionalReportSection(
                title = title,
                finding = finding,
                evidence = "내 응답 (${a.size}문항, 평균 ${"%.2f".format(java.util.Locale.KOREA, avgA)}): $evidenceA. 상대 응답 (${b.size}문항, 평균 ${"%.2f".format(java.util.Locale.KOREA, avgB)}): $evidenceB. 서로 다른 문항을 축별 경향으로 비교했어요.",
                practicalGuidance = guidance(context, axis, difference)
            )
        }
        val matching = sections.filter { it.finding.contains("비슷한 응답 경향") }
        val differences = sections.filter { it.finding.contains("다르게 나타났어요") }
        val contextName = context.label
        val summary = "두 사람의 $contextName 실제 답안 ${ours.size}개와 상대 답안 ${theirs.size}개를 비교했어요. 네 가지 성향 축별로 선택 경향과 실제 문항 근거를 확인하고, 차이가 나타난 영역에는 조율 방법을 제안합니다. 이 결과는 답안에서 확인되는 경향이지 관계의 적합성 판정은 아니에요."
        return PairAnswerInsight(
            summary = summary,
            sections = sections,
            sharedStrengths = matching.map { "${it.title}: ${it.finding}" }.take(4).ifEmpty { listOf("현재 답안에서는 뚜렷한 동일 경향을 단정하기 어려워요. 서로 편안한 방식을 직접 확인하는 대화가 도움이 됩니다.") },
            adjustmentPoints = differences.map { "${it.title}: ${it.finding} ${it.practicalGuidance}" }.take(4).ifEmpty { listOf("응답이 비슷해 보여도 실제 상황에서 원하는 반응은 다를 수 있어 구체적인 사례를 확인해 보세요.") },
            conversationPlan = sections.map { "${it.title}: ${it.practicalGuidance}" }.take(4),
            weeklyPractice = listOf(
                "이번 주 실제 상황 한 가지를 골라 서로의 선택 이유를 평가 없이 들어보기",
                "상대가 원하는 도움을 먼저 묻고, 내가 선호하는 방식도 분명히 말하기",
                "다음 대화에서 효과 있었던 조율 방법 한 가지를 함께 점검하기"
            )
        )
    }

    private fun choice(answer: SharedNbtiAnswer): String = when (answer.value) {
        1 -> answer.leftLabel
        2 -> "조금 더 왼쪽 · ${answer.leftLabel}"
        3 -> "중간 선택"
        4 -> "조금 더 오른쪽 · ${answer.rightLabel}"
        else -> answer.rightLabel
    }

    private fun guidance(context: RelationshipContext, axis: String, difference: Double): String {
        val relation = when (context) {
            RelationshipContext.ROMANTIC -> "연인 사이"
            RelationshipContext.FRIENDSHIP -> "친구 사이"
            RelationshipContext.WORKPLACE -> "업무 협업에서"
            RelationshipContext.FAMILY -> "가족 사이"
        }
        val advice = when (axis) {
            "EI" -> "대화나 함께하는 시간 뒤 각자 회복에 필요한 시간을 확인하고, 혼자 쉴 시간과 함께할 시간을 미리 조율해 보세요."
            "SN" -> "설명할 때 구체적인 사실과 전체 의미를 함께 나누고, 서로 어떤 정보가 더 필요한지 물어보세요."
            "TF" -> "문제를 해결하기 전에 공감이 필요한지, 해결책이 필요한지 먼저 확인하고 판단 기준도 함께 설명해 보세요."
            else -> "계획을 미리 정할 부분과 현장에서 바꿔도 되는 부분을 나누어 약속하고, 변경 시 서로 알려주세요."
        }
        return "$relation ${if (difference >= 0.75) "응답 차이를 조율하기 위해 " else "서로의 방식을 존중하며 "} $advice"
    }
}
