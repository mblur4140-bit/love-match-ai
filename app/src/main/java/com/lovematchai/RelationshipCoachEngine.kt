package com.lovematchai

import kotlin.math.roundToInt

data class RelationshipCoachPlan(
    val focusTitle: String,
    val sharedUnderstanding: String,
    val firstRequest: String,
    val secondRequest: String,
    val nextConversation: String,
    val weeklyPractice: List<String>,
    val firstLetter: String,
    val secondLetter: String
)

/** Practical, non-clinical guidance based on both people's self-reported patterns. */
object RelationshipCoachEngine {
    private data class RankedDimensionEvidence(
        val dimension: LoveDimension,
        val first: DimensionResult,
        val second: DimensionResult,
        val observedFacetCount: Int,
        val averageDifference: Double,
        val firstMeasuredPercent: Double,
        val secondMeasuredPercent: Double
    )

    fun create(first: LoveDnaReport, second: LoveDnaReport): RelationshipCoachPlan {
        val firstById = first.dimensions.associateBy { it.dimension.id }
        val secondById = second.dimensions.associateBy { it.dimension.id }
        val evidenceByDimension = LoveDnaEngine.dimensions.mapNotNull { dimension ->
            val a = firstById[dimension.id] ?: return@mapNotNull null
            val b = secondById[dimension.id] ?: return@mapNotNull null
            val firstFacets = a.facets.associateBy { it.name }
            val secondFacets = b.facets.associateBy { it.name }
            val observedNames = dimension.facets.filter { name ->
                firstFacets[name]?.isEstimated == false &&
                    secondFacets[name]?.isEstimated == false
            }
            val firstMeasuredPercent = observedNames.map { firstFacets.getValue(it).rightPercent.toDouble() }
                .average().takeIf { observedNames.isNotEmpty() } ?: 50.0
            val secondMeasuredPercent = observedNames.map { secondFacets.getValue(it).rightPercent.toDouble() }
                .average().takeIf { observedNames.isNotEmpty() } ?: 50.0
            val averageDifference = observedNames.map { name ->
                kotlin.math.abs(
                    firstFacets.getValue(name).rightPercent -
                        secondFacets.getValue(name).rightPercent
                )
            }.average().takeIf { observedNames.isNotEmpty() } ?: 0.0
            RankedDimensionEvidence(
                dimension, a, b, observedNames.size, averageDifference,
                firstMeasuredPercent, secondMeasuredPercent
            )
        }
        val observedCount = evidenceByDimension.sumOf { it.observedFacetCount }
        val expectedCount = LoveDnaEngine.dimensions.sumOf { it.facets.size }
        val coverage = if (expectedCount == 0) 0 else
            ((observedCount * 100.0 / expectedCount).roundToInt()).coerceIn(0, 100)
        val reportable = evidenceByDimension.filter { it.observedFacetCount >= 2 }
        val ranked = if (coverage >= 35 && reportable.size >= 2) {
            reportable.sortedByDescending { it.averageDifference }
        } else emptyList()
        val largest = ranked.firstOrNull()
        val strongest = ranked.minByOrNull { it.averageDifference }
        val title = largest?.dimension?.title ?: "서로의 표현 방식"
        val shared = when {
            largest == null ->
                "서로의 답변을 더 모으면 두 사람에게 중요한 관계의 리듬을 더 구체적으로 살펴볼 수 있어요."
            largest.averageDifference > 40 ->
                "‘${largest.dimension.title}’ 영역의 직접 비교 가능한 세부 응답에서 차이가 비교적 크게 나타났어요. 각자 어떤 장면에서 해당 방식이 편안한지 서로 물어보세요. 이 차이만으로 관계의 적합성을 판단할 수는 없습니다."
            largest.averageDifference > 20 ->
                "‘${largest.dimension.title}’ 영역에서는 공통점과 차이가 함께 확인됐어요. 서로 편안한 부분과 조율이 필요한 부분을 나누어 살펴보세요."
            else ->
                "‘${largest.dimension.title}’ 영역의 직접 비교 가능한 세부 응답은 비교적 비슷하게 나타났어요. 서로에게 편안한 이유와 유지하고 싶은 방식을 함께 확인해 보세요."
        }
        val firstRequest = largest?.first?.conversationTip ?: "“내가 편안하게 느끼는 방식은 이런 쪽이야. 네 생각도 듣고 싶어.”"
        val secondRequest = largest?.second?.conversationTip ?: "“네가 편안하게 느끼는 방식을 알고 싶어. 어떤 도움이 될까?”"
        val nextConversation = when {
            largest == null ->
                "“우리에게 편안한 관계 방식이 무엇인지 함께 알아가고 싶어. 먼저 네가 중요하게 생각하는 점을 듣고, 나에게 필요한 점도 차분히 나눠볼게.”"
            largest.averageDifference > 40 ->
                "“${title} 영역에서 직접 응답 차이가 확인됐어. 각자 어떤 상황에서 그 방식이 편안한지 먼저 듣고, 나에게 필요한 점도 차분히 나눠볼게.”"
            largest.averageDifference > 20 ->
                "“${title} 영역에서 공통점과 차이가 함께 확인됐어. 서로 편안한 점과 조율이 필요한 점을 차분히 나눠볼게.”"
            else ->
                "“${title} 영역의 직접 응답은 비슷하게 나타났어. 서로에게 편안한 이유와 계속 지키고 싶은 방식을 함께 이야기해 볼게.”"
        }
        val practice = listOf(
            "서로에게 ‘오늘 내가 가장 고마웠던 순간 한 가지’를 말하고, 중간에 반박하거나 해명하지 않고 끝까지 들어주세요.",
            "연락·혼자만의 시간·애정 표현처럼 작은 주제 하나를 골라 각자 원하는 점과 가능한 범위를 말해 보세요.",
            "합의한 작은 행동을 일주일 동안 실천한 뒤, 잘된 점 한 가지와 조정할 점 한 가지를 함께 확인하세요."
        )
        val firstLetter = strongest?.let { evidence ->
            val tendency = measuredTendency(evidence.dimension, evidence.firstMeasuredPercent)
            "당신의 직접 응답한 세부 항목에서는 ‘${tendency}’ 쪽 선택이 상대적으로 나타났어요. 이 결과를 관계에서 소중히 여기는 리듬을 살펴보는 출발점으로 삼아 보세요. 다름을 설명할 때 자신을 변호해야 한다고 느끼지 않아도 괜찮아요. 원하는 것을 구체적으로 나누고, 상대의 방식에도 호기심을 가져보세요. 당신의 마음은 존중받을 가치가 있고, 상대의 마음도 알아갈 가치가 있습니다."
        } ?: "당신의 마음을 이해하는 가장 좋은 출발점은 스스로에게 무엇이 편안하고 필요한지 묻는 일입니다."
        val secondLetter = strongest?.let { evidence ->
            val tendency = measuredTendency(evidence.dimension, evidence.secondMeasuredPercent)
            "당신의 직접 응답한 세부 항목에서는 ‘${tendency}’ 쪽 선택이 상대적으로 나타났어요. 이것은 당신의 전부가 아니라 관계에서 중요하게 여기는 단서입니다. 원하는 것을 말하는 일은 부담을 주는 행동이 아니라 서로를 이해할 기회를 만드는 일일 수 있어요. 당신의 방식도 존중받을 가치가 있고, 두 사람은 작은 합의를 통해 함께 배워갈 수 있습니다."
        } ?: "상대에게 자신을 설명하기 전에, 먼저 자신의 마음이 무엇을 원하는지 천천히 살펴보세요."
        return RelationshipCoachPlan(title, shared, firstRequest, secondRequest, nextConversation, practice, firstLetter, secondLetter)
    }

    private fun measuredTendency(dimension: LoveDimension, percent: Double): String = when {
        percent < 40 -> dimension.leftPole
        percent > 60 -> dimension.rightPole
        else -> "두 방향을 상황에 따라 조절하는 선택"
    }
}
