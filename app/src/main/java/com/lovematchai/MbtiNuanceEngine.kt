package com.lovematchai

import kotlin.math.abs
import kotlin.math.sqrt

/** Adds response-pattern nuance to an informal MBTI-style estimate. */
data class MbtiAxisNuance(
    val axisLabel: String,
    val preferredCode: Char,
    val rightPercent: Int,
    val answeredCount: Int,
    val directionalConsistencyPercent: Int,
    val standardDeviation: Double,
    val pattern: String,
    val explanation: String
)

data class MbtiNuanceReport(
    val suggestedType: String,
    val typeHeading: String,
    val axes: List<MbtiAxisNuance>,
    val overallExplanation: String,
    val reflectionPrompt: String
)

/**
 * Describes answer tendencies in this session, not a permanent personality identity.
 * Consistency and mixed-direction responses are shown separately from preference strength.
 */
object MbtiNuanceEngine {
    private val prefixes = mapOf('I' to "ei", 'S' to "sn", 'T' to "tf", 'J' to "jp")

    fun analyze(answers: Map<String, Int>): MbtiNuanceReport {
        val scored = RomanticMbtiEngine.score(answers)
        val axes = scored.axes.map { axis ->
            val prefix = prefixes.getValue(axis.leftCode)
            val values = RomanticMbtiEngine.questions
                .filter { it.id.startsWith(prefix) }
                .mapNotNull { question -> answers[question.id]?.coerceIn(1, 5) }
            val nonNeutral = values.filter { it != 3 }
            val dominantCount = nonNeutral.count { value ->
                if (axis.preference == axis.rightCode) value > 3 else value < 3
            }
            val consistency = if (nonNeutral.isEmpty()) 0
                else (dominantCount * 100.0 / nonNeutral.size).toInt()
            val mean = values.average().takeIf { values.isNotEmpty() } ?: 3.0
            val deviation = if (values.size < 2) 0.0 else
                sqrt(values.sumOf { (it - mean) * (it - mean) } / values.size)
            val hasBothDirections = values.count { it <= 2 } >= 2 && values.count { it >= 4 } >= 2
            val distance = abs(axis.rightPercent - 50)
            val pattern: String
            val explanation: String

            when {
                values.size < 4 -> {
                    pattern = "응답 더 필요"
                    explanation = "이 영역은 아직 답변이 충분하지 않아 방향을 조심스럽게 살펴보는 단계예요."
                }
                distance <= 7 -> {
                    pattern = "균형에 가까움"
                    explanation = "두 방향 중 하나가 뚜렷하게 앞서지 않았어요. 상황과 상대에 따라 두 방식을 모두 활용할 수 있습니다."
                }
                hasBothDirections || consistency < 65 -> {
                    pattern = "상황에 따라 달라짐"
                    explanation = "답변에서 서로 다른 방향이 함께 나타났어요. 한 가지 성향으로 단정하기보다 관계의 상황, 상대, 당시의 여건에 따라 선택이 달라질 수 있다는 점을 살펴보면 좋아요."
                }
                distance < 20 -> {
                    pattern = "완만한 기울기"
                    explanation = "‘" + axis.preference + "’ 방향을 조금 더 편안하게 선택했지만 반대 방향도 충분히 사용할 수 있어요. 선호라기보다 현재의 작은 기울기에 가깝습니다."
                }
                consistency >= 80 && deviation <= 1.1 -> {
                    pattern = "비교적 일관된 경향"
                    explanation = "이번 문항들에서 ‘" + axis.preference + "’ 방향의 선택이 비교적 꾸준했어요. 익숙한 선호일 수 있지만 모든 관계와 상황에서 늘 같다는 뜻은 아닙니다."
                }
                else -> {
                    pattern = "뚜렷한 기울기"
                    explanation = "이번 응답에서는 ‘" + axis.preference + "’ 방향을 더 자주 선택했어요. 다만 이 결과는 현재 질문에 대한 반응이며, 경험과 환경에 따라 달라질 수 있습니다."
                }
            }
            MbtiAxisNuance(axis.axis, axis.preference, axis.rightPercent, values.size, consistency, deviation, pattern, explanation)
        }

        val mixedCount = axes.count { it.pattern == "상황에 따라 달라짐" || it.pattern == "균형에 가까움" }
        val lowCount = axes.count { it.pattern == "응답 더 필요" }
        val overall = when {
            lowCount > 0 -> "아직 답변이 충분하지 않은 영역이 있어요. 현재 유형 표시는 임시 참고값으로 보고, 더 많은 상황에 답하면 해석이 달라질 수 있습니다."
            mixedCount >= 2 -> "여러 영역에서 균형 또는 상황에 따른 변화가 함께 보입니다. 한 가지 유형에 자신을 맞추기보다 상황에 맞춰 여러 방식을 활용하는 유연함에 주목해 보세요."
            else -> "이번 응답에서 상대적으로 자주 선택한 방향을 네 글자로 요약했어요. 이 코드는 당신의 정체성을 규정하지 않으며, 관계에서 자신을 이해하는 하나의 출발점입니다."
        }
        return MbtiNuanceReport(
            suggestedType = scored.type,
            typeHeading = "이번 응답에서 가까웠던 유형 · " + scored.type,
            axes = axes,
            overallExplanation = overall,
            reflectionPrompt = "이 설명 중 실제 나와 잘 맞는 부분은 무엇인가요? 반대로 특정 사람이나 상황에서만 나타나는 모습은 무엇인가요?"
        )
    }
}
