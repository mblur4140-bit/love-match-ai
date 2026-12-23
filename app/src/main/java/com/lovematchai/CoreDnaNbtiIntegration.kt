package com.lovematchai

/**
 * CORE DNA and NBTI share the same five-choice response, but retain independent
 * scoring vectors. This is an initial behavioral crosswalk, not a validated
 * clinical or official MBTI instrument.
 */
object CoreDnaNbtiIntegration {
    val axisCodes = setOf("EI", "SN", "TF", "JP")

    private data class Mapping(val axis: String, val reverse: Boolean)

    // One primary NBTI axis is linked to each CORE DNA dimension. Direction is
    // calibrated to RomanticMbtiEngine's right-hand pole (E, N, F, P).
    private val mappings = mapOf(
        "emotion" to Mapping("EI", false),
        "social" to Mapping("EI", false),
        "stress" to Mapping("EI", false),
        "intimacy" to Mapping("EI", false),
        "romance" to Mapping("SN", false),
        "play" to Mapping("SN", false),
        "future" to Mapping("SN", false),
        "trust" to Mapping("SN", true),
        "communication" to Mapping("TF", true),
        "care" to Mapping("TF", true),
        "conflict" to Mapping("TF", true),
        "values" to Mapping("TF", false),
        "decision" to Mapping("JP", false),
        "independence" to Mapping("JP", false),
        "repair" to Mapping("JP", true),
        "affection" to Mapping("JP", true)
    )

    fun axisFor(dimensionId: String): String = mappings[dimensionId]?.axis.orEmpty()

    fun scoreValue(dimensionId: String, coreScore: Int): Int {
        val mapping = mappings[dimensionId] ?: return 3
        val value = coreScore.coerceIn(1, 5)
        return if (mapping.reverse) 6 - value else value
    }

    /** Short, response-grounded explanation for each ranked candidate type. */
    fun typeInsight(result: MbtiResult, type: String): String {
        if (!type.matches(Regex("[EI][SN][TF][JP]"))) return ""
        val codes = listOf("EI", "SN", "TF", "JP")
        val aligned = result.axes.mapIndexedNotNull { index, axis ->
            if (type[index] == axis.preference) index to axis else null
        }
        val contrasting = result.axes.mapIndexedNotNull { index, axis ->
            if (type[index] != axis.preference) index to axis else null
        }
        val evidence = aligned.mapNotNull { (index, axis) ->
            result.responses.firstOrNull { it.axis == codes[index] }?.selectedChoice
                ?.let { "${axis.axis}: $it" }
        }.take(2)
        val alignedNames = aligned.joinToString("·") { it.second.axis }
        val contrastNames = contrasting.joinToString("·") { it.second.axis }
        val first = if (alignedNames.isBlank()) {
            "이 후보 유형은 현재 관찰된 네 축의 대표 선호와 일치하는 부분이 제한적입니다."
        } else {
            "${alignedNames}에서 나타난 선택 경향이 ${type}의 선호 방향과 맞닿아 있습니다."
        }
        val second = if (evidence.isNotEmpty()) {
            "실제 응답에서는 ${evidence.joinToString(" / ")} 같은 반응이 근거로 확인됩니다."
        } else {
            "현재 응답 근거가 충분하지 않아 이 해석은 잠정적입니다."
        }
        val third = if (contrastNames.isNotBlank()) {
            "${contrastNames}에서는 다른 선택도 나타나므로, 한 가지 유형으로 단정하기보다 상황에 따른 차이도 함께 보는 것이 좋습니다."
        } else {
            "네 축의 응답이 비교적 같은 방향을 보여도 개인의 모든 행동을 설명하는 고정된 유형은 아닙니다."
        }
        return listOf(first, second, third).joinToString(" ")
    }
}
