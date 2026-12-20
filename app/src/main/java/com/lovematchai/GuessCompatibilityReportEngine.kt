package com.lovematchai

data class GuessCompatibilityReport(
    val generalTitle: String, val generalSummary: String,
    val professionalTitle: String, val professionalSummary: String,
    val strengths: List<String>, val watchPoints: List<String>,
    val actions: List<String>, val analysis: List<Pair<String, String>>
)

/** Context-specific interpretation of an observed (not self-reported) partner type. */
object GuessCompatibilityReportEngine {
    fun create(context: RelationshipContext, myType: String, observed: GuessNbtiResult): GuessCompatibilityReport {
        require(myType.matches(Regex("[EI][SN][TF][JP]")))
        require(observed.likelyType.matches(Regex("[EI][SN][TF][JP]")))
        val other = observed.likelyType
        val axisNames = listOf("에너지와 교류", "정보를 이해하는 관점", "의사결정 기준", "계획과 변화")
        val same = (0..3).filter { myType[it] == other[it] }
        val different = (0..3).filter { myType[it] != other[it] }
        val relationship = when (context) {
            RelationshipContext.FRIENDSHIP -> "친구 관계에서는 서로 편안한 연락 빈도와 함께하는 활동을 조율하는 것이 중요합니다."
            RelationshipContext.ROMANTIC -> "연인 관계에서는 애정 표현, 감정 대화, 개인 시간과 공동 계획을 함께 조율하는 것이 중요합니다."
            RelationshipContext.WORKPLACE -> "직장 관계에서는 역할·기대 결과·피드백 방식·마감 기준을 명확히 합의하는 것이 중요합니다."
            RelationshipContext.FAMILY -> "가족 관계에서는 오래된 역할 기대를 당연하게 여기지 않고 서로의 경계와 생활 방식을 존중하는 것이 중요합니다."
        }
        val strengths = same.map { axis -> when (axis) {
            0 -> "에너지와 교류 방식의 선호가 비슷해 함께하는 시간과 휴식 리듬을 맞추기 수월할 수 있습니다."
            1 -> "정보를 이해하는 출발점이 비슷해 경험이나 아이디어를 설명할 때 공감대를 만들기 쉽습니다."
            2 -> "판단 기준이 비슷해 선택의 이유를 이해하고 합의점을 찾는 데 도움이 될 수 있습니다."
            else -> "계획과 변화에 대한 기대가 비슷해 약속과 일정을 조율하기 편할 수 있습니다."
        }}.ifEmpty { listOf("서로 다른 관점이 새로운 아이디어와 보완적인 역할로 이어질 수 있습니다.") }
        val watch = different.map { axis -> when (axis) {
            0 -> "한쪽은 혼자 정리할 시간이, 다른 쪽은 대화와 교류가 더 필요할 수 있습니다. 연락이나 대화 시점을 미리 확인해 보세요."
            1 -> "구체적인 사례를 중시하는 관점과 큰 흐름·가능성을 중시하는 관점이 다를 수 있습니다. 사례와 전체 방향을 함께 설명해 보세요."
            2 -> "논리와 일관성을 먼저 보는 방식과 감정·관계의 영향을 먼저 보는 방식이 다를 수 있습니다. 해결책 전에 서로의 우선순위를 확인하세요."
            else -> "미리 정한 계획을 선호하는 방식과 상황에 따른 조정을 선호하는 방식이 다를 수 있습니다. 반드시 지킬 약속과 유연하게 둘 부분을 나누세요."
        }}
        val actions = when (context) {
            RelationshipContext.FRIENDSHIP -> listOf("연락 빈도와 답장 속도를 우정의 척도로 단정하지 않기", "함께할 활동은 상대의 에너지와 취향을 확인한 뒤 정하기", "서운함은 추측보다 구체적인 상황과 바라는 점으로 전달하기")
            RelationshipContext.ROMANTIC -> listOf("상대가 원하는 애정 표현과 내가 편안한 표현 방식을 구체적으로 나누기", "갈등 중에는 해결책을 서두르기 전에 감정을 확인하기", "함께하는 시간과 각자의 시간을 모두 합의된 약속으로 존중하기")
            RelationshipContext.WORKPLACE -> listOf("업무 목표·담당·완료 기준·마감일을 문장으로 합의하기", "피드백은 사람의 성격이 아니라 관찰 가능한 업무 행동에 초점을 맞추기", "집중 시간과 협의 시간을 구분해 소통하기")
            RelationshipContext.FAMILY -> listOf("가족이라는 이유로 상대의 시간과 선택을 당연히 공유할 수 있다고 여기지 않기", "도움이 필요할 때 원하는 도움의 범위를 먼저 묻기", "반복되는 갈등은 비난보다 구체적인 생활 규칙으로 조정하기")
        }
        val analysis = (0..3).map { axis ->
            axisNames[axis] to when (axis) {
                0 -> if (myType[axis] == other[axis]) "두 사람의 에너지 선호가 같은 방향으로 추정됩니다. 다만 실제 친밀도와 상황에 따라 필요한 교류량은 달라질 수 있습니다." else "두 사람의 에너지 선호가 다르게 추정됩니다. 교류를 원하는 시점과 혼자 회복할 시간을 말로 확인하는 것이 좋습니다."
                1 -> if (myType[axis] == other[axis]) "정보를 받아들이는 선호가 같은 방향으로 추정됩니다. 공통의 설명 방식이 생길 수 있지만 경험과 전문성 차이는 별도로 존중해야 합니다." else "한 사람은 구체적 정보, 다른 사람은 맥락과 가능성에 더 주목할 수 있습니다. 설명에 실제 사례와 전체 목적을 함께 담아보세요."
                2 -> if (myType[axis] == other[axis]) "판단 기준의 선호가 같은 방향으로 추정됩니다. 그렇더라도 가치관과 결론이 항상 같다는 뜻은 아닙니다." else "논리적 기준과 사람에게 미치는 영향을 함께 검토하면 한쪽 기준만으로 놓칠 수 있는 부분을 보완할 수 있습니다."
                else -> if (myType[axis] == other[axis]) "계획과 유연성에 대한 선호가 같은 방향으로 추정됩니다. 실제 일정 관리 습관은 개인의 환경에 따라 달라질 수 있습니다." else "계획의 확정 시점과 변경 가능 범위를 미리 정하면 서로의 불편을 줄일 수 있습니다."
            }
        }
        val summary = "$relationship 서로의 선호가 같은 축은 협력의 출발점이 될 수 있고, 다른 축은 대화로 조율할 영역입니다. 유형보다 실제 행동과 당사자의 설명을 우선해 주세요."
        return GuessCompatibilityReport(
            "${context.label} 일반 궁합 리포트", summary,
            "${context.label} 심층 분석 리포트",
            "현재 자료에서 같은 방향으로 추정된 축은 ${same.size}개, 다른 방향으로 추정된 축은 ${different.size}개입니다. 이는 관계의 질이나 성공 가능성을 점수화한 값이 아니라 대화 주제를 정리한 참고 정보입니다.",
            strengths, watch.ifEmpty { listOf("네 가지 선호 축이 같게 추정되어도 개인의 가치관·경험·상황은 다를 수 있습니다. 서로의 실제 필요를 확인해 주세요.") },
            actions, analysis
        )
    }
}
