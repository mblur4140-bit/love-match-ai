package com.lovematchai

/**
 * Compares the user's own relationship-specific NBTI result with an explicitly
 * labelled observation-based estimate for the other person.
 */
data class ObservedNbtiAxisComparison(
    val title: String,
    val selfCode: Char,
    val observedCode: Char,
    val sameDirection: Boolean,
    val interpretation: String,
    val conversationPrompt: String
)

data class ObservedNbtiCompatibilityReport(
    val context: RelationshipContext,
    val selfType: String,
    val observedType: String,
    val sharedAxisCount: Int,
    val axes: List<ObservedNbtiAxisComparison>,
    val summary: String,
    val evidenceNote: String
)

object ObservedNbtiCompatibilityEngine {
    private val axisTitles = mapOf(
        RelationshipContext.ROMANTIC to listOf("교류와 에너지", "일상과 미래를 보는 관점", "갈등과 배려의 기준", "약속과 생활 리듬"),
        RelationshipContext.FRIENDSHIP to listOf("모임과 개인 시간", "관심사와 대화 관점", "의견 차이를 다루는 방식", "약속과 여가의 리듬"),
        RelationshipContext.WORKPLACE to listOf("협업과 소통 에너지", "업무 정보와 큰 그림", "의사결정과 피드백", "일정과 업무 진행 방식"),
        RelationshipContext.FAMILY to listOf("가족 교류와 개인 시간", "생활 경험과 가치 해석", "갈등과 배려의 기준", "가족 일정과 역할 조율")
    )

    private val prompts = mapOf(
        RelationshipContext.ROMANTIC to listOf(
            "함께 보내는 시간과 각자 쉬는 시간을 어떻게 조율하면 편안할까요?",
            "구체적인 계획과 새로운 가능성 중 데이트에서 무엇을 더 중요하게 느끼나요?",
            "의견이 다를 때 해결책과 감정 확인 중 무엇부터 하면 좋을까요?",
            "꼭 지킬 약속과 즉흥적으로 남겨둘 시간을 어떻게 나누면 좋을까요?"
        ),
        RelationshipContext.FRIENDSHIP to listOf(
            "함께 어울리는 시간과 각자만의 시간을 어떤 균형으로 두면 좋을까요?",
            "대화할 때 실제 경험과 새로운 아이디어 중 어떤 이야기가 더 즐거운가요?",
            "의견이 다를 때 서로 편하게 이야기하려면 어떤 방식이 좋을까요?",
            "모임과 여행을 미리 정하는 부분, 즉흥적으로 정하는 부분을 어떻게 나누면 좋을까요?"
        ),
        RelationshipContext.WORKPLACE to listOf(
            "회의와 협업에서 즉시 의견을 나누는 방식과 생각을 정리할 시간을 어떻게 함께 보장할까요?",
            "업무를 설명할 때 구체적인 사례와 전체 방향 중 무엇을 먼저 공유하면 좋을까요?",
            "피드백을 주고받을 때 근거와 상대가 받아들이는 방식을 어떻게 함께 고려할까요?",
            "마감과 절차를 명확히 할 부분, 상황에 따라 조정할 부분을 어떻게 합의할까요?"
        ),
        RelationshipContext.FAMILY to listOf(
            "가족이 함께하는 시간과 각자의 사생활을 어떻게 존중하면 좋을까요?",
            "가족 문제를 이야기할 때 구체적인 사실과 장기적인 의미 중 무엇부터 나누면 좋을까요?",
            "갈등이 생겼을 때 사실 확인과 감정 돌봄을 어떤 순서로 하면 좋을까요?",
            "가족 일정과 역할을 미리 정할 부분, 유연하게 조정할 부분은 무엇일까요?"
        )
    )

    fun analyze(
        selfType: String,
        observed: GuessNbtiResult,
        context: RelationshipContext
    ): ObservedNbtiCompatibilityReport {
        val self = selfType.uppercase()
        val other = observed.likelyType.uppercase()
        require(self.matches(Regex("[EI][SN][TF][JP]"))) { "나의 관계별 NBTI 결과를 먼저 확인해 주세요." }
        require(other.matches(Regex("[EI][SN][TF][JP]"))) { "관찰 추측 유형이 올바르지 않습니다." }

        val axes = (0..3).map { index ->
            val same = self[index] == other[index]
            val label = axisTitles.getValue(context)[index]
            val interpretation = if (same) {
                when (context) {
                    RelationshipContext.ROMANTIC -> "이번 자기 응답과 관찰 추측에서는 $label 방향이 같게 나타났어요. 실제로 편안함을 느끼는 방식도 같은지는 대화로 확인해 보세요."
                    RelationshipContext.FRIENDSHIP -> "이번 자기 응답과 관찰 추측에서는 $label 방향이 같게 나타났어요. 함께할 때도 같은 리듬이 편안한지 확인해 보세요."
                    RelationshipContext.WORKPLACE -> "이번 자기 응답과 관찰 추측에서는 $label 방향이 같게 나타났어요. 실제 업무 선호와 역할에 따라 차이가 있을 수 있어요."
                    RelationshipContext.FAMILY -> "이번 자기 응답과 관찰 추측에서는 $label 방향이 같게 나타났어요. 가족 안의 역할과 상황에 따라 다르게 표현될 수 있어요."
                }
            } else {
                when (context) {
                    RelationshipContext.ROMANTIC -> "이번 자기 응답과 관찰 추측에서는 $label 방향이 다르게 나타났어요. 어느 한쪽이 맞는 것이 아니라 서로 편안한 속도를 맞추는 것이 중요해요."
                    RelationshipContext.FRIENDSHIP -> "이번 자기 응답과 관찰 추측에서는 $label 방향이 다르게 나타났어요. 다름을 부담으로 보기보다 서로 원하는 방식을 물어보세요."
                    RelationshipContext.WORKPLACE -> "이번 자기 응답과 관찰 추측에서는 $label 방향이 다르게 나타났어요. 협업 규칙과 전달 방식을 구체적으로 합의하면 도움이 됩니다."
                    RelationshipContext.FAMILY -> "이번 자기 응답과 관찰 추측에서는 $label 방향이 다르게 나타났어요. 가족 역할과 기대를 한 번에 단정하지 말고 서로 확인해 보세요."
                }
            }
            ObservedNbtiAxisComparison(
                title = label,
                selfCode = self[index],
                observedCode = other[index],
                sameDirection = same,
                interpretation = interpretation,
                conversationPrompt = prompts.getValue(context)[index]
            )
        }
        val shared = axes.count { it.sameDirection }
        val summary = when (context) {
            RelationshipContext.ROMANTIC -> "네 가지 성향 축 중 ${shared}개 방향이 같게 나타났어요. 이는 관계의 성공 가능성이나 애정의 크기가 아니라, 자기 응답과 관찰 추측에서 나타난 방향의 비교입니다."
            RelationshipContext.FRIENDSHIP -> "네 가지 성향 축 중 ${shared}개 방향이 같게 나타났어요. 우정의 깊이를 평가하는 점수가 아니라, 함께 지낼 때 이야기해 볼 선호 차이를 찾는 참고 자료예요."
            RelationshipContext.WORKPLACE -> "네 가지 성향 축 중 ${shared}개 방향이 같게 나타났어요. 업무 능력이나 성과를 뜻하지 않으며, 소통과 협업 방식을 논의하기 위한 단서입니다."
            RelationshipContext.FAMILY -> "네 가지 성향 축 중 ${shared}개 방향이 같게 나타났어요. 가족 관계의 좋고 나쁨을 판단하지 않으며, 서로의 필요와 경계를 대화로 확인하기 위한 자료예요."
        }
        val evidence = "나의 유형은 해당 관계 검사의 자기 응답에서 계산했습니다. 상대방 유형은 관찰 응답 ${observed.answeredCount}개를 바탕으로 한 추측이며, ‘잘 모르겠어요’ ${observed.unknownCount}개는 계산에서 제외했습니다. 상대방이 직접 응시한 결과가 아닙니다. ${observed.coverage}"
        return ObservedNbtiCompatibilityReport(context, self, other, shared, axes, summary, evidence)
    }

    fun professionalReport(
        report: ObservedNbtiCompatibilityReport,
        observed: GuessNbtiResult
    ): ProfessionalRelationshipReport {
        val sections = report.axes.mapIndexed { index, axis ->
            ProfessionalReportSection(
                title = axis.title,
                finding = axis.interpretation,
                evidence = "나의 자기 응답 유형: ${report.selfType[index]} / 상대방 관찰 추측: ${report.observedType[index]}. 관찰 질문 유효 응답 ${observed.answeredCount}개, 모름 응답 ${observed.unknownCount}개(점수 제외).",
                practicalGuidance = axis.conversationPrompt
            )
        }
        val strengths = report.axes.filter { it.sameDirection }.map {
            "${it.title}: 두 응답 방향이 같게 나타났어요. 실제로도 편안한 방식인지 확인해 보세요."
        }
        val adjustments = report.axes.filterNot { it.sameDirection }.map {
            "${it.title}: 응답 방향이 다르게 나타났어요. 서로의 필요를 직접 물어보고 조율해 보세요."
        }
        val contextName = report.context.label
        return ProfessionalRelationshipReport(
            context = report.context,
            headline = "${contextName} · 관찰 추측 기반 NBTI 심층 리포트",
            overview = report.summary + " 상대방은 직접 응답하지 않았으므로 관찰 추측의 한계를 함께 고려합니다.",
            confidence = "상대방 관찰 응답 ${observed.answeredCount}개 · 모름 ${observed.unknownCount}개 제외 · ${observed.coverage}",
            sections = sections,
            sharedStrengths = strengths,
            adjustmentPoints = adjustments,
            conversationPlan = report.axes.map { it.conversationPrompt },
            weeklyPractice = listOf(
                "이번 주 한 번, 추측한 성향이 실제로 맞는지 상대에게 열린 질문으로 확인해 보세요.",
                "서로 다른 방식이 드러난 상황을 평가하지 말고, 각자 편안했던 조건을 함께 정리해 보세요.",
                "상대의 말과 행동을 관찰한 사실, 내가 해석한 의미, 직접 확인한 내용을 구분해 기록해 보세요."
            ),
            limitations = "상대방은 이 검사를 직접 응시하지 않았습니다. 상대방의 성향은 사용자의 제한된 관찰을 바탕으로 한 가설이며, 자기보고 결과나 객관적 성격 측정으로 취급할 수 없습니다. 이 비교는 네 글자 방향의 일치 여부를 설명할 뿐, 관계의 성공·안전·만족도나 업무 능력을 예측하지 않습니다. 상대방의 자기표현과 동의를 우선해 주세요.",
            unlockScope = report.context.name.lowercase(),
            isPairReport = true,
            isObservationBased = true
        )
    }
}
