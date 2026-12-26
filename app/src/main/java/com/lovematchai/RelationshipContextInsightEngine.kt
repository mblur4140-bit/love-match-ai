package com.lovematchai

data class RelationshipContextAxisInsight(
    val axisLabel: String,
    val pattern: String,
    val tendency: String,
    val helpfulSide: String,
    val watchPoint: String,
    val conversationPrompt: String
)

data class RelationshipContextInsightReport(
    val contextTitle: String,
    val overview: String,
    val axisInsights: List<RelationshipContextAxisInsight>,
    val sharedStrengths: List<String>,
    val carePoints: List<String>,
    val conversationExamples: List<String>,
    val weeklyPractice: List<String>
)

/** Context-specific interpretation of self-reported NBTI answers; not a diagnosis. */
object RelationshipContextInsightEngine {
    private data class PairCopy(
        val left: String, val right: String,
        val leftStrength: String, val rightStrength: String,
        val leftWatch: String, val rightWatch: String,
        val leftPrompt: String, val rightPrompt: String
    )

    private val copy = mapOf(
        RelationshipContext.ROMANTIC to mapOf(
            "EI" to PairCopy("혼자 감정을 정리한 뒤 나누는 편", "대화하며 마음을 정리하는 편", "서로에게 생각할 여백을 주고 감정을 깊이 살필 수 있어요.", "애정과 관심을 말과 교류로 자주 표현할 수 있어요.", "말하지 않은 마음을 상대가 알아주길 기대하지 않는지 살펴보세요.", "상대가 혼자 쉬고 싶을 때 거절로 받아들이지 않도록 확인해 보세요.", "“조금 정리한 뒤 이야기하고 싶어.”", "“잠깐 이야기 나누면 마음이 편해질 것 같아.”"),
            "SN" to PairCopy("구체적인 행동과 사실을 중심으로 이해하는 편", "관계의 의미와 가능성을 중심으로 이해하는 편", "작은 약속과 일상적인 배려를 꾸준히 쌓을 수 있어요.", "두 사람의 미래와 관계의 방향을 함께 상상할 수 있어요.", "상대가 말하지 않은 의미까지 추측하지 않도록 해요.", "미래 이야기만큼 지금 필요한 구체적인 행동도 확인해 보세요.", "“우리 함께 실천할 수 있는 방법을 정해볼까?”", "“우리 관계에서 앞으로 기대하는 모습은 뭐야?”"),
            "TF" to PairCopy("문제를 공정하고 논리적으로 정리하려는 편", "감정과 관계에 미치는 영향을 먼저 살피는 편", "갈등의 쟁점을 명확히 하고 해결책을 찾는 데 도움이 돼요.", "상대가 존중받고 이해받는다고 느끼게 할 수 있어요.", "해결책을 서두르기 전에 상대가 원하는 대화 방식을 확인해 보세요.", "배려하느라 필요한 경계나 사실을 말하지 못하고 있지 않은지 살펴보세요.", "“지금은 해결 방법을 함께 찾고 싶어, 괜찮을까?”", "“먼저 네 마음을 듣고 싶어. 어떤 부분이 힘들었어?”"),
            "JP" to PairCopy("약속과 계획을 미리 정리하면 편안한 편", "상황에 따라 계획을 유연하게 바꾸면 편안한 편", "기념일과 공동 목표를 꾸준히 챙길 수 있어요.", "예상 밖의 순간에도 함께 즐거움을 발견할 수 있어요.", "계획이 바뀌면 이유와 새 일정을 공유해 보세요.", "즉흥적인 변화가 상대에게 불안이 되지 않는지 확인해 보세요.", "“우리에게 중요한 약속은 미리 정해두면 좋겠어.”", "“큰 약속만 정하고 나머지는 함께 정해가면 어떨까?”")
        ),
        RelationshipContext.FRIENDSHIP to mapOf(
            "EI" to PairCopy("친구와 만난 뒤 혼자 회복하는 시간이 필요한 편", "친구와 이야기하고 활동하며 활력을 얻는 편", "친구의 개인 시간을 존중하고 깊은 대화를 이어갈 수 있어요.", "먼저 연락하고 모임을 연결해 우정을 활발하게 만들 수 있어요.", "연락이 뜸한 기간이 우정의 약화라는 뜻은 아닐 수 있어요.", "친구의 휴식 시간과 연락 빈도를 존중해 보세요.", "“이번 주는 쉬고 다음 주에 여유 있게 만나자.”", "“이번 주에 잠깐 만나 근황 나눌래?”"),
            "SN" to PairCopy("구체적인 경험과 실제 도움을 중시하는 편", "공통 관심사의 의미와 새로운 경험을 중시하는 편", "약속을 지키고 실질적으로 도움을 주는 우정을 만들 수 있어요.", "새로운 취미와 관점을 나누며 관계를 넓힐 수 있어요.", "친구의 말에 담긴 감정과 더 큰 맥락도 확인해 보세요.", "아이디어를 실행 가능한 작은 단계로 연결해 보세요.", "“필요한 게 있으면 내가 도울 일을 구체적으로 말해줘.”", "“우리 같이 새로운 경험 하나 해보면 어떨까?”"),
            "TF" to PairCopy("약속과 공정한 기준을 중시하는 편", "친구의 상황과 감정을 헤아리는 편", "오해를 사실에 근거해 풀고 신뢰를 지킬 수 있어요.", "힘든 시기에 친구가 정서적으로 지지받는다고 느끼게 해요.", "정확한 말도 전달 방식에 따라 차갑게 들릴 수 있어요.", "배려하면서 자신의 한계와 부탁도 분명히 말해 보세요.", "“내가 이해한 게 맞는지 함께 확인해 볼까?”", "“네 입장도 듣고 싶어. 어떤 점이 서운했어?”"),
            "JP" to PairCopy("약속과 모임 일정을 미리 정하면 편안한 편", "상황에 맞춰 일정을 조정하는 편", "정기적인 만남을 안정적으로 이어갈 수 있어요.", "부담 없는 즉흥 만남으로 관계에 활기를 더할 수 있어요.", "일정 변경이 생기면 가능한 한 일찍 알려주세요.", "상대에게 미리 준비할 시간이 필요한지 확인해 보세요.", "“날짜를 미리 정해두면 시간을 잘 비울 수 있어.”", "“이번 주 편한 날에 가볍게 만나자.”")
        ),
        RelationshipContext.WORKPLACE to mapOf(
            "EI" to PairCopy("혼자 집중해 정리한 뒤 협업하는 편", "논의와 피드백으로 업무를 발전시키는 편", "집중 업무와 독립적인 문제 해결에 강점을 발휘할 수 있어요.", "정보 공유와 협업 분위기를 만드는 데 기여할 수 있어요.", "진행 상황을 공유하지 않으면 협업자가 상태를 알기 어려워요.", "동료의 집중 시간을 고려해 대화 시점을 맞춰보세요.", "“초안을 정리한 뒤 공유하겠습니다.”", "“초기 아이디어를 함께 검토하면 좋겠습니다.”"),
            "SN" to PairCopy("구체적인 기준과 사례를 바탕으로 일하는 편", "큰 목표와 패턴을 파악해 새 방향을 찾는 편", "품질과 세부 절차를 점검해 실행 안정성을 높일 수 있어요.", "장기적인 개선점과 새로운 기회를 발견할 수 있어요.", "세부 절차에 집중하다 전체 목표를 놓치지 않는지 확인하세요.", "아이디어를 실행 단계와 측정 기준으로 연결해 보세요.", "“완료 기준과 참고 사례를 먼저 확인하겠습니다.”", "“목표를 기준으로 다른 접근도 검토해보겠습니다.”"),
            "TF" to PairCopy("업무 원칙과 논리적 기준을 분명히 하려는 편", "구성원의 상황과 협업 관계를 함께 고려하는 편", "역할과 기준을 명확히 하고 일관된 판단을 도울 수 있어요.", "피드백을 수용하기 쉬운 협력 관계를 만들 수 있어요.", "피드백이 사람에 대한 평가가 아니라 업무 의견임을 분명히 해보세요.", "관계 배려와 함께 필요한 업무 기준도 합의해 보세요.", "“결과물의 이 부분을 수정하면 좋겠습니다.”", "“현재 부담되는 부분을 듣고 역할을 조정하겠습니다.”"),
            "JP" to PairCopy("일정과 담당을 정리해 예측 가능하게 일하는 편", "변화에 맞춰 우선순위를 조정하며 일하는 편", "마감과 책임을 관리해 팀의 실행력을 높일 수 있어요.", "예상 밖의 요청과 변화에 유연하게 대응할 수 있어요.", "계획 변경의 영향과 새 마감일을 공유하세요.", "결정 사항을 기록해 누락을 예방해 보세요.", "“담당자와 마감일을 정리해 공유하겠습니다.”", "“우선순위를 다시 맞춰 일정 변경안을 제안하겠습니다.”")
        ),
        RelationshipContext.FAMILY to mapOf(
            "EI" to PairCopy("가족과 대화하기 전 혼자 마음을 정리하는 편", "가족과 이야기하며 마음을 정리하는 편", "서로의 개인 공간과 감정 정리 시간을 존중할 수 있어요.", "가족 구성원 사이의 소통과 정서적 연결을 도울 수 있어요.", "침묵이 길어질 때 대화를 다시 시작할 시점을 알려주세요.", "가족이 혼자 생각할 시간이 필요한지 먼저 물어보세요.", "“조금 생각한 뒤 오늘 저녁에 다시 이야기하고 싶어.”", "“지금 함께 이야기하면 서로 이해하는 데 도움이 될 것 같아.”"),
            "SN" to PairCopy("생활의 구체적인 문제와 실제 경험을 중시하는 편", "가족의 장기적인 변화와 전체 맥락을 중시하는 편", "생활 문제를 현실적으로 해결하고 꾸준히 돌볼 수 있어요.", "가족의 미래를 함께 상상하고 변화의 방향을 제안할 수 있어요.", "익숙한 방식이 지금도 모두에게 적합한지 확인해 보세요.", "큰 계획을 가족이 실행할 수 있는 작은 단계로 나눠보세요.", "“이번 주에 바꿀 수 있는 한 가지부터 정해보자.”", "“우리 가족이 앞으로 어떤 모습이면 좋을지 이야기해보자.”"),
            "TF" to PairCopy("가족 간 역할과 약속의 공정성을 중시하는 편", "가족 구성원의 감정과 형편을 중시하는 편", "역할과 책임을 명확히 해 반복되는 갈등을 줄일 수 있어요.", "가족 구성원이 존중받는다고 느끼게 도울 수 있어요.", "원칙을 이야기할 때 상대의 상황도 함께 확인해 보세요.", "배려가 한 사람의 부담으로 쌓이지 않도록 역할을 구체화해 보세요.", "“서로 납득할 수 있도록 역할과 기준을 다시 정해보자.”", "“각자 어떤 점이 부담인지 듣고 조정해보자.”"),
            "JP" to PairCopy("가족 일정과 생활 역할을 미리 정리하면 편안한 편", "가족 상황에 맞춰 일정을 유연하게 조정하는 편", "가족 행사와 생활 루틴을 안정적으로 운영할 수 있어요.", "가족 구성원의 변화와 돌발 상황에 맞춰 조정할 수 있어요.", "계획을 정할 때 모든 구성원의 가능 시간을 확인해 보세요.", "갑작스러운 변경이 다른 가족에게 미치는 영향을 공유해 보세요.", "“이번 달 일정과 맡을 일을 함께 정리해두자.”", "“큰 일정만 정하고 나머지는 상황에 맞게 조정하자.”")
        )
    )

    fun analyze(context: RelationshipContext, nuance: MbtiNuanceReport): RelationshipContextInsightReport {
        val contextCopy = copy.getValue(context)
        val behaviorAreas = listOf("대화와 에너지 사용", "정보를 이해하고 공유하는 방식", "갈등과 의사결정 방식", "약속과 일정 조율")
        val insights = nuance.axes.mapIndexed { index, axis ->
            val key = listOf("EI", "SN", "TF", "JP")[index]
            val item = contextCopy.getValue(key)
            val left = axis.preferredCode in "ISTJ"
            val mixed = axis.pattern == "상황에 따라 달라짐" || axis.pattern == "균형에 가까움"
            val insufficient = axis.pattern == "응답 더 필요"
            val tendency = when {
                insufficient -> "응답이 더 쌓이면 이 영역의 경향을 살펴볼 수 있어요."
                mixed -> "한 방향으로 고정하기보다 상황에 따라 두 방식을 활용하는 경향이 보여요."
                left -> item.left
                else -> item.right
            }
            val strength = when {
                insufficient -> "이 영역은 아직 강점이나 선호를 판단하지 않아요."
                mixed -> "두 방식을 모두 활용할 수 있다는 점이 상황에 맞춘 조율에 도움이 될 수 있어요."
                left -> item.leftStrength
                else -> item.rightStrength
            }
            val watch = when {
                insufficient -> "다음 검사에서 다양한 상황에 답해보면 해석이 더 구체적일 수 있어요."
                mixed -> "상대와 기준이 달라질 때 어떤 방식이 필요한지 먼저 확인해 보세요."
                left -> item.leftWatch
                else -> item.rightWatch
            }
            val prompt = when {
                insufficient || mixed -> "“이 상황에서는 어떤 방식이 서로에게 더 편할까?”"
                left -> item.leftPrompt
                else -> item.rightPrompt
            }
            RelationshipContextAxisInsight(behaviorAreas[index], axis.pattern, tendency, strength, watch, prompt)
        }
        val usable = insights.filter { it.pattern != "응답 더 필요" }
        val mixedCount = usable.count { it.pattern == "상황에 따라 달라짐" || it.pattern == "균형에 가까움" }
        val consistentCount = usable.count { it.pattern == "비교적 일관된 경향" || it.pattern == "뚜렷한 기울기" }
        val lowCount = insights.count { it.pattern == "응답 더 필요" }
        val strongest = usable.maxByOrNull { kotlin.math.abs(nuance.axes.firstOrNull { axis -> axis.axisLabel == it.axisLabel }?.rightPercent?.minus(50) ?: 0) }
        val overview = when {
            usable.isEmpty() -> "아직 관계 행동을 해석할 직접 응답이 충분하지 않습니다. 지금은 유형을 정하지 않고, 추가 응답과 실제 경험을 통해 편안한 소통 방식·판단 기준·일정 조율 방식을 확인하는 단계입니다."
            else -> buildString {
                append("${context.label} 관계에서 제출한 응답을 네 가지 행동 영역으로 나누어 살펴봤습니다. ")
                append("현재 해석 가능한 축은 ${usable.size}/4개이며, 비교적 일관된 선택 방향이 확인된 축은 ${consistentCount}개, 상황에 따라 달라지거나 균형에 가까운 축은 ${mixedCount}개입니다. ")
                if (lowCount > 0) append("${lowCount}개 축은 응답 근거가 부족해 잠정 해석에서 제외하거나 제한적으로 참고해야 합니다. ")
                strongest?.let { append("상대적으로 눈에 띄는 영역은 '${it.axisLabel}'이며, 선택 패턴은 '${it.tendency}'에 가깝습니다. ") }
                append("이 결과는 고정된 성격 유형을 판정하지 않습니다. 어떤 사람과 어떤 상황에서 이 방식이 편안하거나 부담스러운지 실제 장면을 함께 확인하는 것이 중요합니다.")
            }
        }
        val practice = when (context) {
            RelationshipContext.ROMANTIC -> listOf("상대가 원하는 것이 공감인지 해결책인지 먼저 물어보기", "서로 편안한 연락 빈도와 혼자 쉬는 시간을 함께 정하기", "서운함이 생기면 추측보다 구체적인 상황과 감정을 나누기")
            RelationshipContext.FRIENDSHIP -> listOf("연락 빈도 차이를 우정의 크기로 단정하지 않기", "부담 없는 정기 연락이나 함께할 활동 하나 정하기", "도움을 주기 전 경청과 조언 중 무엇을 원하는지 확인하기")
            RelationshipContext.WORKPLACE -> listOf("업무 목표·완료 기준·담당자를 짧게 합의하기", "피드백은 관찰한 사실·업무 영향·다음 제안 순서로 전달하기", "계획 변경 시 우선순위와 새 마감일을 함께 공유하기")
            RelationshipContext.FAMILY -> listOf("가족 일정과 역할을 정할 때 각자의 가능 시간부터 확인하기", "갈등 대화에서는 한 번에 한 가지 주제만 다루기", "도움을 주고받을 때 고마움과 부담을 구체적으로 표현하기")
        }
        return RelationshipContextInsightReport(
            context.label, overview, insights,
            usable.map { it.helpfulSide }.distinct().take(3),
            usable.map { it.watchPoint }.distinct().take(3),
            usable.map { it.conversationPrompt }.distinct().take(3),
            practice
        )
    }
}
