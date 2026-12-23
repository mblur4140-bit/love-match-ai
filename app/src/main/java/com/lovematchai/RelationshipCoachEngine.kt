package com.lovematchai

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
    fun create(first: LoveDnaReport, second: LoveDnaReport): RelationshipCoachPlan {
        val firstById = first.dimensions.associateBy { it.dimension.id }
        val secondById = second.dimensions.associateBy { it.dimension.id }
        val ranked = LoveDnaEngine.dimensions.mapNotNull { dimension ->
            val a = firstById[dimension.id] ?: return@mapNotNull null
            val b = secondById[dimension.id] ?: return@mapNotNull null
            Triple(dimension, a, b)
        }.sortedByDescending { (_, a, b) -> kotlin.math.abs(a.rightPercent - b.rightPercent) }
        val largest = ranked.firstOrNull()
        val strongest = ranked.minByOrNull { (_, a, b) -> kotlin.math.abs(a.rightPercent - b.rightPercent) }
        val title = largest?.first?.title ?: "서로의 표현 방식"
        val shared = if ( largest == null) {
            "서로의 답변을 더 모으면 두 사람에게 중요한 관계의 리듬을 더 구체적으로 살펴볼 수 있어요."
        } else {
            val (dimension, a, b) = largest
            "‘${dimension.title}’에서 두 사람의 선호가 다르게 나타났어요. 한 사람은 ${a.tendency} 쪽을, 다른 사람은 ${b.tendency} 쪽을 더 편안하게 느낄 수 있습니다. 어느 쪽이 더 사랑하는 방식인지는 아니며, 상황에 따라 달라질 수 있어요."
        }
        val firstRequest = largest?.second?.conversationTip ?: "“내가 편안하게 느끼는 방식은 이런 쪽이야. 네 생각도 듣고 싶어.”"
        val secondRequest = largest?.third?.conversationTip ?: "“네가 편안하게 느끼는 방식을 알고 싶어. 어떤 도움이 될까?”"
        val nextConversation = "“${title}에서 우리는 방식이 조금 다를 수 있어. 네가 원하는 걸 먼저 듣고, 나에게 필요한 것도 비난 없이 설명해 볼게.”"
        val practice = listOf(
            "서로에게 ‘오늘 내가 가장 고마웠던 순간 한 가지’를 말하고, 중간에 반박하거나 해명하지 않고 끝까지 들어주세요.",
            "연락·혼자만의 시간·애정 표현처럼 작은 주제 하나를 골라 각자 원하는 점과 가능한 범위를 말해 보세요.",
            "합의한 작은 행동을 일주일 동안 실천한 뒤, 잘된 점 한 가지와 조정할 점 한 가지를 함께 확인하세요."
        )
        val firstLetter = strongest?.let { (dimension, a, _) ->
            "당신의 응답에서는 ‘${dimension.title}’ 영역의 ‘${a.tendency}’ 경향이 비교적 편안한 방식으로 나타났어요. 이 방식은 당신이 관계에서 소중히 여기는 리듬일 수 있습니다. 다름을 설명할 때 자신을 변호해야 한다고 느끼지 않아도 괜찮아요. 원하는 것을 구체적으로 나누고, 상대의 방식에도 호기심을 가져보세요. 당신의 마음은 존중받을 가치가 있고, 상대의 마음도 알아갈 가치가 있습니다."
        } ?: "당신의 마음을 이해하는 가장 좋은 출발점은 스스로에게 무엇이 편안하고 필요한지 묻는 일입니다."
        val secondLetter = strongest?.let { (dimension, _, b) ->
            "당신의 응답에서는 ‘${dimension.title}’ 영역의 ‘${b.tendency}’ 경향이 비교적 편안한 방식으로 나타났어요. 이것은 당신의 전부가 아니라 관계에서 중요하게 여기는 단서입니다. 원하는 것을 말하는 일은 부담을 주는 행동이 아니라 서로를 이해할 기회를 만드는 일일 수 있어요. 당신의 방식도 존중받을 가치가 있고, 두 사람은 작은 합의를 통해 함께 배워갈 수 있습니다."
        } ?: "상대에게 자신을 설명하기 전에, 먼저 자신의 마음이 무엇을 원하는지 천천히 살펴보세요."
        return RelationshipCoachPlan(title, shared, firstRequest, secondRequest, nextConversation, practice, firstLetter, secondLetter)
    }
}
