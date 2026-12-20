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

data class MbtiInsightLens(
    val field: String,
    val title: String,
    val explanation: String,
    val practicalExperiment: String
)

data class MbtiNuanceReport(
    val suggestedType: String,
    val typeHeading: String,
    val axes: List<MbtiAxisNuance>,
    val overallExplanation: String,
    val reflectionPrompt: String,
    val insightLenses: List<MbtiInsightLens>,
    val knowledgeCards: List<RelationshipKnowledgeCard>
)

/**
 * Describes answer tendencies in this session, not a permanent personality identity.
 * Consistency and mixed-direction responses are shown separately from preference strength.
 */
object MbtiNuanceEngine {
    private val prefixes = mapOf('I' to "ei", 'S' to "sn", 'T' to "tf", 'J' to "jp")

    fun analyze(
        answers: Map<String, Int>,
        selectedQuestions: List<MbtiQuestion> = RomanticMbtiEngine.questions
    ): MbtiNuanceReport {
        val scored = RomanticMbtiEngine.score(answers, selectedQuestions)
        val axes = scored.axes.map { axis ->
            val axisCode = prefixes.getValue(axis.leftCode).uppercase()
            val values = selectedQuestions
                .filter { it.axis == axisCode }
                .mapNotNull { question -> answers[question.id]?.takeIf { it in 1..5 } }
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
                hasBothDirections || consistency < 65 -> {
                    pattern = "상황에 따라 달라짐"
                    explanation = "답변에서 서로 다른 방향이 함께 나타났어요. 한 가지 성향으로 단정하기보다 관계의 상황, 상대, 당시의 여건에 따라 선택이 달라질 수 있다는 점을 살펴보면 좋아요."
                }
                distance <= 7 -> {
                    pattern = "균형에 가까움"
                    explanation = "두 방향 중 하나가 뚜렷하게 앞서지 않았어요. 상황과 상대에 따라 두 방식을 모두 활용할 수 있습니다."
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
        val lenses = buildInsightLenses(axes)
        // Do not fill unanswered axes with the engine's neutral fallback letter.
        // A question mark makes the provisional nature visible in the displayed type.
        val observedType = axes.joinToString("") { axis ->
            if (axis.pattern == "응답 더 필요" ||
                axis.pattern == "균형에 가까움" ||
                axis.pattern == "상황에 따라 달라짐"
            ) "?" else axis.preferredCode.toString()
        }
        val heading = if (lowCount > 0) {
            "응답 더 필요 · " + observedType
        } else {
            "이번 응답에서 가까웠던 유형 · " + observedType
        }
        return MbtiNuanceReport(
            suggestedType = observedType,
            typeHeading = heading,
            axes = axes,
            overallExplanation = overall,
            reflectionPrompt = "이 설명 중 실제 나와 잘 맞는 부분은 무엇인가요? 반대로 특정 사람이나 상황에서만 나타나는 모습은 무엇인가요?",
            insightLenses = lenses,
            knowledgeCards = RelationshipKnowledgeLibrary.select(axes)
        )
    }

    /** Selects complementary knowledge lenses from observed response patterns. */
    private fun buildInsightLenses(axes: List<MbtiAxisNuance>): List<MbtiInsightLens> {
        val selected = mutableListOf<MbtiInsightLens>()
        val mixed = axes.any { it.pattern == "상황에 따라 달라짐" }
        val balanced = axes.any { it.pattern == "균형에 가까움" }
        val consistent = axes.count { it.pattern == "비교적 일관된 경향" }

        if (mixed) selected += MbtiInsightLens(
            "상황심리", "사람은 상황에 따라 다른 모습을 보일 수 있어요",
            "성격을 설명할 때는 평소의 선호뿐 아니라 누구와 있는지, 무엇을 해야 하는지, 얼마나 안전하고 편안한지 같은 맥락도 함께 살펴야 합니다. 서로 다른 답변이 함께 나왔다고 해서 앞뒤가 맞지 않는 사람이라는 뜻은 아닙니다.",
            "최근 서로 다른 방식으로 행동했던 두 장면을 떠올리고, 상대·목표·컨디션 중 무엇이 달랐는지 적어보세요."
        )
        if (balanced) selected += MbtiInsightLens(
            "인지·의사결정", "중간의 선택은 망설임이 아니라 조절 능력일 수도 있어요",
            "양쪽을 비슷하게 선택했다면 어느 한쪽을 못 고른다고 단정할 수 없습니다. 두 기준을 모두 고려하거나 상황에 맞춰 판단 기준을 바꾸는 사람일 수 있습니다.",
            "결정을 앞두고 '이번에는 무엇이 더 중요한가?'를 먼저 정한 뒤 선택해 보세요."
        )
        if (consistent >= 2) selected += MbtiInsightLens(
            "습관과 선호", "반복되는 선택은 익숙한 강점의 단서가 됩니다",
            "여러 문항에서 비슷한 선택이 이어졌다면 그 방식이 평소 편안하거나 익숙할 가능성이 있습니다. 다만 익숙함이 언제나 최선이라는 뜻은 아니므로, 필요할 때 다른 방식을 연습할 여지도 남겨두세요.",
            "평소 잘하는 방식 하나와 의식적으로 연습하고 싶은 반대 방식 하나를 정해 작은 상황에서 번갈아 써보세요."
        )

        val preferred = axes.filter { it.pattern != "응답 더 필요" }
        if (preferred.any { it.preferredCode == 'F' || it.preferredCode == 'T' }) {
            selected += MbtiInsightLens(
                "대화와 갈등 조정", "공감과 해결은 순서가 중요할 수 있어요",
                "갈등 대화에서는 문제를 해결하려는 마음과 감정을 이해받고 싶은 마음이 동시에 존재할 수 있습니다. 어느 한쪽이 옳다기보다 대화 초반에 상대가 원하는 것이 경청인지, 해결책인지 확인하면 오해를 줄이는 데 도움이 됩니다.",
                "조언하기 전에 '지금은 내 이야기를 들어주는 게 좋을까, 같이 방법을 찾아볼까?'라고 물어보세요."
            )
        }
        if (preferred.any { it.preferredCode == 'J' || it.preferredCode == 'P' }) {
            selected += MbtiInsightLens(
                "행동 설계", "계획과 유연성은 함께 사용할 수 있습니다",
                "모든 일을 계획하거나 모두 즉흥적으로 처리할 필요는 없습니다. 약속과 안전처럼 예측 가능성이 중요한 부분은 정하고, 취향과 탐색이 중요한 부분은 여지를 두는 식으로 환경을 설계할 수 있습니다.",
                "이번 주 일정에서 반드시 지킬 약속 한 가지와 즉흥적으로 남겨둘 시간 한 가지를 정해보세요."
            )
        }
        if (selected.isEmpty()) selected += MbtiInsightLens(
            "자기성찰", "한 번의 결과보다 반복되는 경험을 살펴보세요",
            "짧은 검사 결과는 현재 답변의 요약입니다. 실제 생활에서 반복되는 선택과 주변 사람의 피드백, 상황별 차이를 함께 살펴볼 때 자신에 대한 이해가 더 구체적이 됩니다.",
            "일주일 동안 마음이 편안했던 순간과 불편했던 순간을 각각 기록하고 공통점을 찾아보세요."
        )
        return selected.distinctBy { it.field }.take(4)
    }

}
