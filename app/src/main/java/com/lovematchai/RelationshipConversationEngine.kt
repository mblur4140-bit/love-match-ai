package com.lovematchai

enum class ConversationGoal(val label: String) {
    UNDERSTAND("서로 이해하기"), REQUEST("부탁·요청 전하기"), APOLOGIZE("사과와 회복"),
    SET_BOUNDARY("경계와 거절 표현"), DEESCALATE("감정 진정"), DECIDE("함께 결정하기")
}
enum class ConversationTone(val label: String) {
    GENTLE("부드럽고 다정하게"), CLEAR("분명하고 담백하게"), WARM("따뜻하고 진솔하게")
}
data class ConversationCoachInput(
    val context: RelationshipContext, val situation: String, val desiredOutcome: String,
    val goal: ConversationGoal, val tone: ConversationTone = ConversationTone.WARM
)
data class ConversationCoachResult(
    val headline: String, val contextLens: String, val observedSignals: List<String>,
    val suggestedMessage: String, val alternativeMessage: String, val avoidExpressions: List<String>,
    val nextSteps: List<String>, val reflectionQuestions: List<String>, val safetyNote: String,
    val methodNote: String
)

/**
 * Offline, deterministic communication guidance. No network/API key is used.
 * It is an explainable rule engine, not an LLM, therapist, or mind-reading tool.
 */
object RelationshipConversationEngine {
    private data class Signal(val words: List<String>, val insight: String)
    private val signals = listOf(
        Signal(listOf("답장", "연락", "읽씹", "연락이 없", "늦게 답"), "연락의 빈도보다 서로 기대하는 기준과 가능한 시간을 먼저 맞추는 것이 중요해 보여요."),
        Signal(listOf("약속", "시간을 바꾸", "취소", "늦었", "지각"), "약속 자체뿐 아니라 변경 사실을 언제, 어떻게 공유하는지가 핵심일 수 있어요."),
        Signal(listOf("말투", "무시", "차갑", "비꼬", "상처"), "표현의 의도와 실제로 전달된 영향이 달랐는지 확인할 필요가 있어요."),
        Signal(listOf("돈", "비용", "지출", "생활비", "더치"), "공정함의 기준과 각자의 여건을 함께 확인하는 편이 좋아요."),
        Signal(listOf("시간", "혼자", "개인 시간", "만나는 횟수", "바쁘"), "함께하는 시간과 각자의 회복 시간을 동시에 존중하는 합의가 필요할 수 있어요."),
        Signal(listOf("부모", "가족", "시댁", "처가", "형제"), "가족에 대한 애정과 두 사람의 선택·경계를 구분해 대화하는 것이 도움이 될 수 있어요."),
        Signal(listOf("업무", "직장", "상사", "동료", "보고", "역할"), "업무 관계에서는 인격 평가보다 역할, 기대 결과, 일정과 책임을 구체화하는 것이 중요해요."),
        Signal(listOf("거짓말", "숨겼", "신뢰", "의심", "비밀"), "신뢰를 회복하려면 확인 가능한 사실, 영향, 앞으로의 약속을 나누는 편이 좋아요.")
    )
    private val safetyTerms = listOf("때리", "폭행", "위협", "죽이", "죽겠", "자해", "감금", "스토킹", "강제로", "성폭력")

    fun analyze(input: ConversationCoachInput): ConversationCoachResult {
        val situation = input.situation.trim().take(1200)
        val outcome = input.desiredOutcome.trim().take(300).ifBlank { defaultOutcome(input.goal) }
        val normalized = situation.lowercase()
        val matched = signals.filter { signal -> signal.words.any { normalized.contains(it) } }
        val risk = safetyTerms.any { normalized.contains(it) }
        val contextLens = when (input.context) {
            RelationshipContext.ROMANTIC -> "연인 관계에서는 애정의 크기를 단정하기보다 친밀감, 기대, 개인의 경계를 함께 살펴보세요."
            RelationshipContext.FRIENDSHIP -> "친구 관계에서는 친밀함을 증명하도록 요구하기보다 서로 가능한 연락과 만남의 리듬을 조율해 보세요."
            RelationshipContext.WORKPLACE -> "직장 관계에서는 업무 사실·영향·요청·기한을 분리해 전달하는 것이 안전하고 명확해요."
            RelationshipContext.FAMILY -> "가족 관계에서는 오래된 역할이나 의무감과 현재 내가 선택할 수 있는 범위를 구분해 보세요."
        }
        val fact = situation.ifBlank { "최근 서로의 기대가 달랐던 상황" }
        val opening = when (input.tone) {
            ConversationTone.GENTLE -> "잠깐 내 마음을 차분히 나눠도 괜찮을까?"
            ConversationTone.CLEAR -> "이 상황을 서로 오해 없이 정리하고 싶어."
            ConversationTone.WARM -> "우리 사이를 소중하게 생각해서 이 이야기를 꺼내고 싶어."
        }
        val message = when (input.goal) {
            ConversationGoal.UNDERSTAND -> "$opening\n\n'$fact' 상황에서 나는 여러 생각이 들었어. 네 입장에서는 어떻게 느꼈는지 먼저 듣고 싶어. 내가 이해한 내용이 맞는지도 확인해 줬으면 해. $outcome"
            ConversationGoal.REQUEST -> "$opening\n\n'$fact' 상황에서 나는 이런 영향이 있었어. 다음에는 무엇을 어떻게 해주면 서로 편할지 함께 정하고 싶어. $outcome"
            ConversationGoal.APOLOGIZE -> "$opening\n\n'$fact' 상황에서 내 행동이 준 영향을 가볍게 여기지 않을게. 잘못한 부분은 변명하지 않고 인정하고 싶어. 앞으로 구체적으로 바꾸고 네가 받아들일 시간을 존중할게. $outcome"
            ConversationGoal.SET_BOUNDARY -> "$opening\n\n나는 이 상황과 관련해 지키고 싶은 기준이 있어. 너를 거절하거나 벌주려는 뜻이 아니라 서로를 존중하기 위한 경계야. 가능한 대안을 함께 찾아보자. $outcome"
            ConversationGoal.DEESCALATE -> "$opening\n\n지금은 감정이 커져 서로의 말을 정확히 듣기 어려울 수 있어. 잠시 쉬고 다시 이야기하자. 재개할 시간을 구체적으로 정하고 한 가지씩 차분히 다루고 싶어. $outcome"
            ConversationGoal.DECIDE -> "$opening\n\n이 상황에 대해 각자 중요하게 생각하는 기준을 나눠보자. 꼭 필요한 조건과 조정 가능한 조건을 구분한 뒤 작은 단계부터 합의하고 싶어. $outcome"
        }
        val alternative = when (input.goal) {
            ConversationGoal.UNDERSTAND -> "서로를 더 잘 이해하기 위해 한 가지를 확인하고 싶어. 이 상황에서 네가 가장 중요하게 생각한 점은 무엇이었어?"
            ConversationGoal.REQUEST -> "다음에 비슷한 상황이 생기면 어떤 방법이 현실적으로 가능할까? 서로 지킬 수 있는 한 가지를 정해보자."
            ConversationGoal.APOLOGIZE -> "내가 놓친 부분을 더 듣고 싶어. 지금 당장 용서해 달라고 요구하지 않고, 말한 내용을 행동으로 바꿔 보일게."
            ConversationGoal.SET_BOUNDARY -> "내가 할 수 있는 범위는 여기까지야. 대신 가능한 선택지는 함께 찾아볼 수 있어. 서로의 한계를 존중했으면 해."
            ConversationGoal.DEESCALATE -> "지금 결론을 내리기보다 잠시 멈추자. 오늘 중 서로 괜찮은 시간에 다시 이야기할 수 있을까?"
            ConversationGoal.DECIDE -> "선택지를 두세 가지로 나누고 장단점을 함께 살펴보자. 우선 시험해 볼 작은 방법부터 정하면 좋겠어."
        } + "\n\n원하는 변화: $outcome"
        val generalAvoid = listOf("너는 항상 그래", "네가 문제야", "내 마음을 알면서 왜 그래?")
        val goalAvoid = when (input.goal) {
            ConversationGoal.APOLOGIZE -> listOf("그럴 의도는 아니었어, 그러니 그만해", "너도 똑같이 했잖아")
            ConversationGoal.SET_BOUNDARY -> listOf("당장 내 방식대로 해", "싫으면 관계를 끝내")
            ConversationGoal.DEESCALATE -> listOf("지금 당장 결론 내", "말하기 싫으면 평생 말하지 마")
            ConversationGoal.REQUEST -> listOf("당연히 이 정도는 해줘야지", "말 안 해도 알았어야지")
            ConversationGoal.UNDERSTAND -> listOf("네가 왜 그런지 다 알아", "그건 말도 안 돼")
            ConversationGoal.DECIDE -> listOf("내 의견이 정답이야", "그냥 내가 정한 대로 해")
        }
        val steps = when (input.goal) {
            ConversationGoal.UNDERSTAND -> listOf("한 번에 한 가지 상황만 다루기", "상대의 말을 들은 뒤 내 말로 요약해 확인하기", "서로의 관점에서 맞게 이해한 부분 말하기")
            ConversationGoal.REQUEST -> listOf("요청을 관찰 가능한 행동으로 바꾸기", "상대가 가능한지와 대안이 있는지 묻기", "언제부터 어떻게 해볼지 작은 약속 정하기")
            ConversationGoal.APOLOGIZE -> listOf("상대가 받은 영향을 먼저 인정하기", "내 책임과 변명·상대 탓을 분리하기", "구체적인 재발 방지 행동을 정하고 시간을 주기")
            ConversationGoal.SET_BOUNDARY -> listOf("내가 지킬 기준과 이유를 짧게 설명하기", "상대가 선택할 수 있는 범위와 내가 할 행동을 분명히 하기", "압박 없이 가능한 대안 제시하기")
            ConversationGoal.DEESCALATE -> listOf("대화를 멈추는 이유를 설명하고 재개 시간을 정하기", "진정한 뒤 사실·감정·요청을 한 가지씩 나누기", "서로 안전하고 존중받는 방식인지 확인하기")
            ConversationGoal.DECIDE -> listOf("각자 꼭 필요한 조건과 조정 가능한 조건 적기", "선택지별 비용·시간·영향 비교하기", "시험 기간과 다시 점검할 날짜 정하기")
        }
        val safeSteps = if (risk) listOf("대면 대화보다 안전한 장소와 지원을 먼저 확보하기", "신뢰할 수 있는 사람 또는 전문 지원에 상황 알리기") else steps
        val safety = if (risk) {
            "입력 내용에 위협·폭력 또는 안전 우려를 나타낼 수 있는 표현이 있어요. 대화 기술보다 신체적 안전이 우선입니다. 혼자 대면해 해결하려 하지 말고 안전한 장소와 신뢰할 수 있는 사람, 현지 긴급 지원을 먼저 이용하세요. 즉각적인 위험이면 긴급전화에 연락하세요."
        } else {
            "위협·통제·반복적인 폭력이나 강압이 있다면 이 문구로 관계를 해결하려 하지 마세요. 안전과 전문적인 도움을 우선하세요."
        }
        return ConversationCoachResult(
            headline = when (input.goal) {
                ConversationGoal.UNDERSTAND -> "서로의 관점을 연결하는 대화"
                ConversationGoal.REQUEST -> "부담을 줄이고 요청을 분명히 하는 대화"
                ConversationGoal.APOLOGIZE -> "책임과 회복을 담는 사과"
                ConversationGoal.SET_BOUNDARY -> "관계를 존중하면서 경계를 세우는 대화"
                ConversationGoal.DEESCALATE -> "감정을 가라앉히고 대화를 다시 여는 방법"
                ConversationGoal.DECIDE -> "함께 실행할 수 있는 합의 만들기"
            },
            contextLens = contextLens,
            observedSignals = matched.map { it.insight }.ifEmpty { listOf("구체적인 사실과 각자의 해석을 나누어 확인하면 대화의 초점을 잡는 데 도움이 돼요.") },
            suggestedMessage = message,
            alternativeMessage = alternative,
            avoidExpressions = (generalAvoid + goalAvoid + if (input.context == RelationshipContext.WORKPLACE) listOf("사람들 앞에서 책임을 몰아가는 표현") else emptyList()).distinct(),
            nextSteps = safeSteps,
            reflectionQuestions = listOf("직접 확인한 사실과 추측을 구분했을까?", "상대의 입장을 이해하기 위해 어떤 질문을 할 수 있을까?", "서로 실제로 지킬 수 있는 가장 작은 합의는 무엇일까?"),
            safetyNote = safety,
            methodNote = "입력한 문장과 관계 유형·대화 목표를 바탕으로 규칙을 조합한 오프라인 안내입니다. 상대의 속마음이나 사실관계를 판정하지 않으며, 생성형 언어모델과 동일한 기능은 아닙니다."
        )
    }

    private fun defaultOutcome(goal: ConversationGoal) = when (goal) {
        ConversationGoal.UNDERSTAND -> "서로의 생각을 판단하지 않고 이해하고 싶어."
        ConversationGoal.REQUEST -> "다음에는 서로 부담이 적은 방법을 정하고 싶어."
        ConversationGoal.APOLOGIZE -> "내 책임을 인정하고 다시 신뢰를 쌓고 싶어."
        ConversationGoal.SET_BOUNDARY -> "서로 존중할 수 있는 기준을 정하고 싶어."
        ConversationGoal.DEESCALATE -> "잠시 진정한 뒤 차분하게 다시 이야기하고 싶어."
        ConversationGoal.DECIDE -> "두 사람 모두 납득할 다음 행동을 정하고 싶어."
    }
}
