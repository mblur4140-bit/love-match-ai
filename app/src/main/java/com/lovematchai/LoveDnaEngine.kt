package com.lovematchai

/**
 * LOVE DNA scoring foundation.
 * Scores describe relationship preferences, not a clinical or fixed personality diagnosis.
 */
data class LoveDimension(
    val id: String,
    val title: String,
    val leftPole: String,
    val rightPole: String,
    val description: String,
    val facets: List<String>
)

data class LoveQuestion(
    val id: String,
    val dimensionId: String,
    val prompt: String,
    val context: String,
    val leftChoice: String,
    val rightChoice: String,
    val reverse: Boolean = false,
    val facetIndex: Int = -1
)

data class LoveAnswer(val questionId: String, val value: Int)

data class FacetResult(
    val name: String,
    val rightPercent: Int,
    val isEstimated: Boolean
)

data class DimensionResult(
    val dimension: LoveDimension,
    val rightPercent: Int,
    val tendency: String,
    val insight: String,
    val possibleNeed: String,
    val conversationTip: String,
    val facets: List<FacetResult> = emptyList()
)

data class FacetCompatibilityResult(
    val dimensionTitle: String,
    val facetName: String,
    val firstPercent: Int,
    val secondPercent: Int,
    val similarityPercent: Int,
    val isEstimated: Boolean
)

data class LoveDnaCompatibilityReport(
    val facets: List<FacetCompatibilityResult>,
    val averageSimilarity: Int,
    val strongestHarmony: List<FacetCompatibilityResult>,
    val biggestDifferences: List<FacetCompatibilityResult>,
    val summary: String
)

data class LoveDnaReport(
    val dimensions: List<DimensionResult>,
    val answeredCount: Int,
    val totalCount: Int
) {
    val completionPercent: Int
        get() = if (totalCount == 0) 0 else answeredCount * 100 / totalCount
}

object LoveDnaEngine {
    val dimensions = listOf(
        LoveDimension("emotion", "감정 표현", "차분한 표현", "풍부한 표현", "감정을 드러내고 나누는 방식", listOf("감정 언어화", "표현 빈도", "애정 표현", "감정 공유", "기쁨 표현", "서운함 표현", "감정 개방성", "표현의 직접성")),
        LoveDimension("conflict", "갈등 대처", "시간을 둠", "바로 대화", "갈등이 생겼을 때 회복하는 방식", listOf("대화 시작", "진정 시간", "문제 직면", "타협 방식", "사과 수용", "재발 방지", "논점 유지", "감정 조절")),
        LoveDimension("affection", "애정 확인", "자연스러운 신뢰", "자주 확인", "사랑받는다고 느끼는 신호", listOf("연락 확인", "말의 확신", "스킨십 선호", "함께하는 시간", "작은 선물", "칭찬 욕구", "일관성", "관심 표현")),
        LoveDimension("independence", "개인 공간", "함께하는 시간", "독립적인 시간", "친밀감과 자율성의 균형", listOf("혼자만의 시간", "취미 독립성", "연락 자율성", "친구 관계", "일정 공유", "의사결정 자율성", "경계 설정", "의존 편안함")),
        LoveDimension("communication", "소통 방식", "맥락과 공감", "핵심과 해결", "대화에서 중요하게 여기는 요소", listOf("경청", "직설성", "공감 우선", "해결책 우선", "질문 방식", "비언어 신호", "대화 속도", "피드백 선호")),
        LoveDimension("trust", "신뢰 형성", "시간을 통한 신뢰", "명확한 약속", "안심과 믿음을 쌓는 방식", listOf("약속 이행", "투명성", "일관성", "사생활 존중", "질투 반응", "확인 욕구", "책임감", "신뢰 회복")),
        LoveDimension("romance", "낭만 성향", "일상의 편안함", "특별한 이벤트", "설렘과 로맨스를 느끼는 방식", listOf("기념일", "깜짝 이벤트", "데이트 계획", "일상 애정", "분위기", "새로운 경험", "상징적 선물", "언어적 로맨스")),
        LoveDimension("decision", "의사결정", "함께 숙고", "빠른 실행", "커플의 선택을 내리는 방식", listOf("결정 속도", "정보 수집", "의견 조율", "주도성", "위험 감수", "계획 변경", "우선순위", "책임 분담")),
        LoveDimension("future", "미래 설계", "현재의 만족", "장기 계획", "관계의 미래를 바라보는 관점", listOf("결혼관", "동거관", "재정 계획", "가족 계획", "거주 계획", "커리어 조율", "장기 목표", "변화 수용")),
        LoveDimension("social", "사회적 관계", "둘만의 친밀함", "함께하는 교류", "친구와 가족을 관계에 포함하는 정도", listOf("친구 소개", "가족 교류", "모임 선호", "공개 연애", "사회적 에너지", "경조사 참여", "공동 친구", "관계 공개 범위")),
        LoveDimension("care", "배려와 돌봄", "말로 지지", "행동으로 지원", "상대를 돌보고 위로하는 방식", listOf("실질적 도움", "정서적 위로", "건강 염려", "일상 챙김", "문제 해결", "희생 경계", "도움 요청", "상호 돌봄")),
        LoveDimension("stress", "스트레스 반응", "혼자 회복", "함께 나눔", "힘든 시기의 회복 방식", listOf("감정 공유", "거리 두기", "위로 선호", "조언 선호", "휴식 방식", "예민함 표현", "회복 속도", "도움 수용")),
        LoveDimension("intimacy", "친밀감 속도", "천천히 깊어짐", "빠르게 가까워짐", "정서적 친밀감을 쌓는 속도", listOf("자기 공개", "신체적 거리", "관계 정의", "애칭 사용", "취약함 공유", "스킨십 대화", "신뢰 속도", "감정 몰입")),
        LoveDimension("values", "가치관 우선순위", "개인의 가치", "공동의 가치", "관계에서 중요하게 지키는 원칙", listOf("정직", "성장", "안정", "자유", "가족", "성취", "공정함", "헌신")),
        LoveDimension("repair", "관계 회복력", "자연스러운 회복", "의식적 점검", "문제 이후 관계를 회복하는 방식", listOf("사과 표현", "재확인 대화", "행동 변화", "용서 속도", "감정 정리", "재발 예방", "책임 인정", "회복 의지")),
        LoveDimension("play", "유머와 즐거움", "잔잔한 즐거움", "활발한 장난", "함께 웃고 노는 방식", listOf("장난 수용", "유머 코드", "즉흥 데이트", "놀이 선호", "새로운 도전", "일상 유쾌함", "놀림 경계", "함께 웃기"))
    )

    private val prompts = listOf(
        "내 감정이 복잡하거나 속상할 때, 나는 보통 어떻게 표현하나요?",
        "서로의 의견이 달라졌을 때 나는 보통 어떻게 하나요?",
        "연인이 나를 사랑한다고 느끼는 순간은 언제인가요?",
        "주말에 각자 시간을 보내자는 제안을 받으면 어떤가요?",
        "중요한 이야기를 나눌 때 내게 더 편한 방식은 무엇인가요?",
        "연인이 약속을 변경했을 때 무엇이 가장 중요하나요?",
        "기념일이나 특별한 날을 보내는 방식은 어떤가요?",
        "둘이 함께 큰 결정을 내려야 한다면 어떻게 하고 싶나요?",
        "미래 계획에 관해 연인과 얼마나 자주 이야기하고 싶나요?",
        "친구나 가족과 연인을 함께 만나는 것에 대해 어떻게 생각하나요?",
        "연인이 지쳐 있을 때 나는 주로 어떻게 돕나요?",
        "내가 스트레스를 받을 때 회복에 도움이 되는 것은 무엇인가요?",
        "관계가 깊어지는 속도는 어떤 편이 편안한가요?",
        "연애에서 절대 양보하기 어려운 가치는 무엇인가요?",
        "다툰 뒤 관계를 회복할 때 가장 필요한 것은 무엇인가요?",
        "연인과 즐거운 시간을 보낼 때 나는 어떤 분위기를 좋아하나요?"
    )

    private val leftChoices = listOf(
        "마음을 먼저 혼자 정리한 뒤 차분히 표현해요.", "잠시 생각한 뒤 차분히 이야기해요.",
        "평소의 꾸준한 행동에서 사랑을 느껴요.", "함께 보내는 시간이 많을수록 좋아요.",
        "상황과 감정을 충분히 나누고 싶어요.", "변경된 이유와 서로의 사정을 이해하고 싶어요.",
        "소박하고 편안한 일상이 좋아요.", "충분히 생각하고 의견을 모으고 싶어요.",
        "현재를 잘 살아가며 자연스럽게 맞춰가요.", "둘만의 시간을 우선하고 싶어요.",
        "곁에 있어 주고 마음을 들어줘요.", "혼자 조용히 쉬며 회복해요.",
        "천천히 알아가며 신뢰를 쌓고 싶어요.", "나만의 원칙과 정체성을 지키는 게 중요해요.",
        "시간을 두고 자연스럽게 풀어가요.", "잔잔하고 편안한 즐거움이 좋아요."
    )
    private val rightChoices = listOf(
        "바로 마음을 나누고 위로받고 싶어요.", "가능하면 그 자리에서 대화로 풀어요.",
        "사랑한다는 말과 애정 표현을 자주 듣고 싶어요.", "각자의 시간도 충분히 존중하고 싶어요.",
        "핵심을 분명히 말하고 해결책을 찾고 싶어요.", "서로 지킬 약속을 명확히 정하고 싶어요.",
        "기억에 남는 이벤트와 새로운 경험이 좋아요.", "방향을 정하고 빠르게 실행하고 싶어요.",
        "함께할 미래를 구체적으로 계획하고 싶어요.", "친구와 가족까지 자연스럽게 어울리고 싶어요.",
        "필요한 일을 직접 해결해 주고 싶어요.", "믿는 사람과 이야기하며 회복해요.",
        "마음이 통하면 빠르게 가까워져도 좋아요.", "함께 지킬 약속과 공동의 목표가 중요해요.",
        "서로의 마음을 확인하고 의식적으로 대화해요.", "장난과 활발한 활동으로 신나게 놀고 싶어요."
    )

    val coreQuestions: List<LoveQuestion> = dimensions.mapIndexed { index, dimension ->
        LoveQuestion("core_$index", dimension.id, prompts[index], "평소의 나를 떠올리고 가장 가까운 쪽을 골라주세요.", leftChoices[index], rightChoices[index], facetIndex = 0)
    }

    // Follow-up bank: each dimension has five distinct relationship situations.
    // The same two poles are measured through different contexts, not repeated questions.
    private val scenarios = listOf(
        listOf("연인이 힘든 일을 털어놓았지만 내가 감정을 말로 표현하기 어려운 날, 나는 어떻게 할까요?", "기쁜 소식을 들었을 때 나는 어떤 방식으로 기쁨을 나누고 싶나요?", "서운함이 생겼지만 분위기를 망칠까 걱정될 때 나는 어떻게 표현하나요?", "상대가 내 마음을 알아차리지 못했을 때 나는 무엇을 선택하나요?", "사랑을 표현하는 방식이 서로 다르다는 걸 알게 되면 어떻게 맞춰가나요?"),
        listOf("말다툼 직후 감정이 격해졌을 때 나에게 필요한 것은 무엇인가요?", "같은 문제가 반복될 때 나는 어떤 방식으로 해결을 시작하나요?", "상대가 지금 대화하기 어렵다고 하면 나는 어떻게 반응하나요?", "내가 잘못했음을 깨달았을 때 사과는 어떤 방식이 편한가요?", "갈등 후 평소처럼 지내기까지 나에게 필요한 과정은 무엇인가요?"),
        listOf("연락이 평소보다 줄어든 날 나는 무엇에서 안정감을 얻나요?", "상대가 말보다 행동으로 애정을 보여줄 때 나는 어떻게 느끼나요?", "서로 바쁜 시기에도 애정을 확인하는 가장 좋은 방법은 무엇인가요?", "상대가 애정 표현을 자주 원할 때 나는 어떻게 조율하나요?", "내가 사랑받고 있다고 확신하게 되는 반복적인 신호는 무엇인가요?"),
        listOf("연인이 주말 하루를 각자 보내고 싶다고 하면 나는 어떻게 느끼나요?", "연락 빈도에 대한 기대가 다를 때 어떤 합의가 편한가요?", "각자의 친구 모임과 커플 약속이 겹치면 무엇을 우선하나요?", "혼자만의 취미를 지키면서 친밀함을 유지하는 방법은 무엇인가요?", "상대가 나와 다른 독립성을 원할 때 어떻게 균형을 찾나요?"),
        listOf("내가 속상한 이야기를 할 때 상대가 해결책부터 제시하면 어떤가요?", "중요한 오해가 생겼을 때 어떤 대화가 가장 도움이 되나요?", "상대가 돌려 말할 때 나는 어떻게 이해하려 하나요?", "서로 말수가 줄어든 상황에서 대화를 어떻게 다시 시작하나요?", "조언을 주고받을 때 내가 가장 편안하게 느끼는 방식은 무엇인가요?"),
        listOf("작은 약속이 지켜지지 않았을 때 신뢰를 회복하려면 무엇이 필요할까요?", "상대가 사생활의 경계를 원할 때 나는 어떻게 받아들이나요?", "말과 행동이 다르게 느껴질 때 무엇을 확인하고 싶나요?", "오랜 시간 떨어져 지내야 할 때 신뢰를 유지하는 방법은 무엇인가요?", "실수 이후 상대가 다시 믿음을 얻으려면 어떤 행동이 중요할까요?"),
        listOf("특별한 날을 잊고 지나갔을 때 나는 무엇을 더 중요하게 생각하나요?", "평범한 데이트가 반복될 때 새로운 즐거움을 어떻게 만들고 싶나요?", "상대가 이벤트보다 일상을 선호한다면 어떻게 조율하나요?", "작은 선물이나 상징적인 행동은 나에게 어떤 의미인가요?", "함께한 시간을 오래 기억하게 만드는 요소는 무엇인가요?"),
        listOf("여행 계획을 갑자기 바꿔야 한다면 나는 어떻게 결정하나요?", "큰 지출을 앞두고 의견이 다를 때 어떤 절차가 편한가요?", "선택지가 너무 많을 때 나는 어떤 방식으로 결론을 내리나요?", "상대가 빠른 결정을 원하지만 나는 더 생각하고 싶다면 어떻게 하나요?", "결정 후 예상과 다른 결과가 생기면 어떻게 대응하나요?"),
        listOf("미래 계획에 대한 생각이 달라졌음을 알게 되면 어떻게 대화하나요?", "결혼이나 동거 같은 주제를 언제부터 나누는 게 편한가요?", "커리어와 관계의 일정이 충돌할 때 무엇을 고려하나요?", "경제 계획을 함께 세울 때 어느 정도 구체성이 필요한가요?", "미래가 불확실한 시기에도 관계에서 지키고 싶은 것은 무엇인가요?"),
        listOf("연인을 내 친구들에게 소개하는 상황에서 무엇이 편안한가요?", "가족 행사 참여에 대한 기대가 다르면 어떻게 조율하나요?", "함께하는 모임이 잦아질 때 나에게 필요한 균형은 무엇인가요?", "관계를 공개하는 범위에 대한 생각이 다르면 어떻게 하나요?", "둘만의 시간과 주변 사람들과의 시간을 어떻게 나누고 싶나요?"),
        listOf("상대가 아플 때 내가 가장 먼저 하고 싶은 행동은 무엇인가요?", "상대가 위로를 원하지만 해결 방법도 필요한 상황이라면 어떻게 하나요?", "내가 도와준 일이 당연하게 여겨진다고 느끼면 어떻게 말하나요?", "상대가 도움을 거절할 때 나는 어떻게 배려하나요?", "서로 지치지 않고 돌봄을 주고받으려면 무엇이 필요할까요?"),
        listOf("스트레스가 심한 날 상대가 말을 걸면 나는 어떻게 반응하나요?", "상대가 힘들어할 때 함께 이야기하는 것과 조용히 곁에 있는 것 중 무엇이 편한가요?", "혼자 회복하고 싶은 마음을 상대에게 어떻게 알리나요?", "위로보다 조언이 필요한 순간을 어떻게 표현하나요?", "서로의 회복 방식이 다를 때 어떤 약속이 도움이 될까요?"),
        listOf("관계 초기에 개인적인 이야기를 나누는 속도는 어느 정도가 편한가요?", "상대가 빠르게 가까워지려 할 때 나는 어떻게 느끼나요?", "약한 모습이나 실수를 보여주는 것이 편해지려면 무엇이 필요한가요?", "신체적 친밀감에 대한 속도가 다를 때 어떻게 대화하나요?", "관계가 깊어졌다고 느끼게 하는 결정적인 경험은 무엇인가요?"),
        listOf("중요한 가치가 서로 다를 때 무엇부터 확인하고 싶나요?", "정직함과 배려가 충돌하는 상황에서 무엇을 더 고려하나요?", "각자의 꿈을 지지하면서 공동 목표를 만드는 방법은 무엇인가요?", "돈이나 가족에 대한 가치관 차이를 어떻게 다루고 싶나요?", "오래 함께하기 위해 반드시 존중받아야 할 원칙은 무엇인가요?"),
        listOf("상대가 사과했지만 마음이 아직 풀리지 않았다면 어떻게 하나요?", "같은 실수가 반복될 때 어떤 변화가 있어야 안심할 수 있나요?", "내가 상처를 줬다는 사실을 알게 되면 어떻게 회복을 시작하나요?", "갈등이 끝난 뒤 다시 편안해지기 위해 어떤 확인이 필요한가요?", "관계를 회복하는 과정에서 서로 책임져야 할 부분은 무엇인가요?"),
        listOf("둘이 집에서 쉬는 날 어떤 즐거움이 가장 편안한가요?", "상대의 장난이 내 기분과 맞지 않을 때 어떻게 알리나요?", "새로운 활동을 제안받았을 때 나는 어떻게 반응하나요?", "함께 웃기 위해 서로 알아야 할 유머의 경계는 무엇인가요?", "바쁜 일상 속 즐거움을 유지하려면 어떤 시간이 필요할까요?")
    )

    // Two extra unique prompts per dimension extend each relationship area to seven follow-ups.
    private val extendedScenarios = listOf(
        listOf("내가 먼저 애정을 표현했는데 반응이 작으면 어떻게 느끼나요?", "말로 표현하기 어려운 마음을 상대에게 어떻게 전하고 싶나요?"),
        listOf("갈등의 원인이 서로 다르게 기억될 때 어떻게 풀고 싶나요?", "중요한 대화를 미루고 싶을 때 상대에게 무엇을 알려주나요?"),
        listOf("애정 표현의 양이 달라졌을 때 무엇을 확인하고 싶나요?", "상대가 사랑을 표현하는 새로운 방식을 시도하면 어떻게 받아들이나요?"),
        listOf("함께하는 시간이 줄어드는 시기에 나에게 필요한 것은 무엇인가요?", "각자의 선택을 존중하면서 공동의 약속을 지키려면 어떻게 하나요?"),
        listOf("대화 중 서로의 해석이 다를 때 어떻게 확인하나요?", "상대의 말에 동의하지 않아도 공감할 수 있는 방법은 무엇인가요?"),
        listOf("신뢰를 확인하고 싶지만 부담을 주고 싶지 않을 때 어떻게 하나요?", "예상하지 못한 상황에서 상대의 판단을 믿는 기준은 무엇인가요?"),
        listOf("기념일보다 평소의 마음이 중요하다고 느낄 때 어떻게 표현하나요?", "둘이 새로운 추억을 만들 때 내가 중요하게 여기는 것은 무엇인가요?"),
        listOf("결정한 계획이 현실과 맞지 않을 때 어떻게 수정하나요?", "서로의 선택에 책임을 나누는 방식은 어떤 것이 편한가요?"),
        listOf("미래에 대한 불안이 생길 때 연인과 어떻게 나누고 싶나요?", "장기 계획과 지금의 즐거움이 충돌하면 어떻게 균형을 찾나요?"),
        listOf("연인과 사회적 활동을 함께할 때 나에게 필요한 배려는 무엇인가요?", "주변의 기대와 우리 관계의 선택이 다를 때 어떻게 대응하나요?"),
        listOf("상대가 내 도움을 필요로 하는지 확신이 없을 때 어떻게 하나요?", "돌봄을 주고받는 과정에서 내 한계를 어떻게 알려주나요?"),
        listOf("힘든 일이 지나간 뒤 회복을 확인하는 방식은 무엇인가요?", "상대와 회복 속도가 다를 때 어떤 배려가 필요할까요?"),
        listOf("친밀함을 더 깊게 나누고 싶을 때 어떻게 신호를 보내나요?", "상대가 가까워지는 속도를 늦추고 싶어 하면 어떻게 조율하나요?"),
        listOf("서로 중요하게 여기는 가치가 다를 때 어떤 대화를 나누나요?", "개인의 원칙과 커플의 약속이 충돌하면 어떻게 결정하나요?"),
        listOf("상처를 준 뒤 말뿐 아니라 행동으로 회복을 보여주려면 무엇이 필요할까요?", "관계가 좋아진 뒤에도 문제를 점검하는 것이 나에게 편한가요?"),
        listOf("함께 즐기는 방식이 다를 때 새로운 공통점을 어떻게 찾나요?", "장난과 진지함의 균형이 필요할 때 어떻게 표현하나요?")
    )

    /** Cumulative unique question counts: stage 1 = 16, stage 2 = 48, stage 3 = 128. */
    fun questionsForDepth(depth: Int): List<LoveQuestion> {
        val followUpsPerDimension = when (depth) { 0 -> 0; 1 -> 2; else -> 7 }
        return coreQuestions + dimensions.flatMapIndexed { index, dimension ->
            (scenarios[index].take(5) + extendedScenarios[index]).take(followUpsPerDimension).mapIndexed { scenarioIndex, prompt ->
                LoveQuestion(
                    id = "followup_${dimension.id}_${scenarioIndex}",
                    dimensionId = dimension.id,
                    prompt = prompt,
                    context = "구체적인 상황을 떠올리고, 실제 나의 반응에 가까운 쪽을 선택해 주세요.",
                    leftChoice = coreQuestions[index].leftChoice,
                    rightChoice = coreQuestions[index].rightChoice,
                    facetIndex = scenarioIndex + 1
                )
            }
        }
    }

    fun buildReport(
        depth: Int,
        answers: List<LoveAnswer>,
        selectedQuestions: List<LoveQuestion> = questionsForDepth(depth)
    ): LoveDnaReport {
        val questions = selectedQuestions
        val results = dimensions.map { dimension ->
            val related = questions.filter { it.dimensionId == dimension.id }
            val values = related.mapNotNull { question ->
                answers.firstOrNull { it.questionId == question.id }?.value?.takeIf { it in 1..5 }
            }
            val enoughEvidence = values.size >= minOf(3, related.size)
            val percent = if (values.isEmpty()) 50 else ((values.average() - 1.0) * 25).toInt().coerceIn(0, 100)
            val tendency = when {
                !enoughEvidence -> "답변 더 필요 · 임시 참고"
                percent < 40 -> dimension.leftPole
                percent > 60 -> dimension.rightPole
                else -> "상황에 따라 균형 있게"
            }
            val facetScores = dimension.facets.mapIndexed { facetIndex, facetName ->
                val directValue = related.firstOrNull { it.facetIndex == facetIndex }
                    ?.let { question -> answers.firstOrNull { it.questionId == question.id }?.value?.takeIf { it in 1..5 } }
                val facetPercent = if (directValue == null) percent
                    else (((directValue - 1.0) * 25).toInt()).coerceIn(0, 100)
                FacetResult(facetName, facetPercent, directValue == null)
            }
            val observedFacets = facetScores.filterNot { it.isEstimated }
            val standoutFacets = when {
                percent >= 60 -> observedFacets.sortedByDescending { it.rightPercent }.take(2)
                percent <= 40 -> observedFacets.sortedBy { it.rightPercent }.take(2)
                else -> observedFacets.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }.take(2)
            }
            val hasOppositeChoices = values.count { it <= 2 } >= 2 && values.count { it >= 4 } >= 2
            val individualDetail = when {
                !enoughEvidence -> "아직 이 영역의 답변이 많지 않아 현재 해석은 임시 참고로 보는 편이 좋아요."
                hasOppositeChoices -> "특히 " + standoutFacets.joinToString("·") { it.name } +
                    "에서는 서로 다른 방향의 선택이 함께 나타났어요. 한 가지 성향으로 고정하기보다 상황과 상대에 따라 달라지는 조건을 살펴볼 필요가 있습니다."
                standoutFacets.isNotEmpty() -> "이번 답변에서 특히 " + standoutFacets.joinToString("·") { it.name } +
                    "에 관한 선택이 눈에 띄었어요. 이 부분은 이 영역 안에서도 당신다운 특징을 이해하는 단서가 될 수 있습니다."
                else -> ""
            }
            val baseInsight = when {
                !enoughEvidence -> "이 영역은 유효한 답변이 아직 충분하지 않아 성향을 판단하기 어려워요. 최소 3개 이상의 답변을 바탕으로 다시 확인해 주세요."
                percent < 40 -> "당신은 ${dimension.leftPole} 쪽에서 편안함을 느끼는 경향이 있어요. 이 방식은 관계에서 자신만의 리듬과 기준을 지키는 데 도움을 줄 수 있습니다."
                percent > 60 -> "당신은 ${dimension.rightPole} 쪽에서 편안함을 느끼는 경향이 있어요. 이 방식은 관계에서 원하는 것을 분명히 나누는 데 도움을 줄 수 있습니다."
                else -> "당신은 한쪽으로 고정되기보다 상황과 상대에 따라 방식을 조절하는 경향을 보였어요. 유연함이 장점이지만, 때로는 자신의 진짜 선호를 확인하는 것도 중요합니다."
            }
            val insight = listOf(baseInsight, individualDetail).filter { it.isNotBlank() }.joinToString(" ")
            val need = when {
                !enoughEvidence -> "이 영역은 아직 직접 답변이 충분하지 않아 필요한 지원이나 선호를 판단하기 어렵습니다."
                percent < 40 -> "상대가 당신의 속도와 경계를 존중해 주면 더 편안하게 마음을 열 수 있어요."
                percent > 60 -> "상대가 당신의 기대를 알아차릴 수 있도록 구체적으로 표현하고 반응해 주면 안정감을 느낄 수 있어요."
                else -> "상황에 따라 무엇이 필요한지 먼저 확인하고, 그때그때 솔직하게 나누는 것이 도움이 됩니다."
            }
            val tip = when {
                !enoughEvidence -> "이 영역의 질문에 조금 더 답한 뒤, 실제로 편안한 방식과 필요한 점을 확인해 보세요."
                percent < 40 -> "“나는 ${dimension.leftPole} 쪽이 조금 더 편해. 그렇다고 마음이 적다는 뜻은 아니야. 내 방식도 존중해 주면 고마워.”"
                percent > 60 -> "“나는 ${dimension.rightPole} 쪽에서 사랑을 더 잘 느껴. 가능할 때 이런 방식으로 마음을 나눠줄 수 있을까?”"
                else -> "“상황에 따라 내가 원하는 방식이 달라질 수 있어. 먼저 서로 어떤 상태인지 물어봐 주면 좋겠어.”"
            }
            DimensionResult(dimension, percent, tendency, insight, need, tip, facetScores)
        }
        val answeredCount = questions.count { question ->
            answers.any { it.questionId == question.id && it.value in 1..5 }
        }
        return LoveDnaReport(results, answeredCount, questions.size)
    }

    /**
     * Compares all 128 relationship facets. Facets with no dedicated answer at the
     * selected depth inherit their parent dimension score and are explicitly marked estimated.
     */
    fun compareReports(first: LoveDnaReport, second: LoveDnaReport): LoveDnaCompatibilityReport {
        val firstById = first.dimensions.associateBy { it.dimension.id }
        val secondById = second.dimensions.associateBy { it.dimension.id }
        val comparisons = dimensions.flatMap { dimension ->
            val a = firstById[dimension.id]
            val b = secondById[dimension.id]
            // Only compare a dimension when both people have at least one direct answer.
            // Within a measured dimension, unasked facets may still inherit an explicitly
            // marked estimate from the parent dimension.
            if (a == null || b == null ||
                a.facets.none { !it.isEstimated } || b.facets.none { !it.isEstimated }
            ) {
                emptyList()
            } else {
                dimension.facets.mapIndexed { index, name ->
                    val firstFacet = a.facets.getOrNull(index)
                    val secondFacet = b.facets.getOrNull(index)
                    val firstScore = firstFacet?.rightPercent ?: a.rightPercent
                    val secondScore = secondFacet?.rightPercent ?: b.rightPercent
                    FacetCompatibilityResult(
                        dimension.title, name, firstScore, secondScore,
                        (100 - kotlin.math.abs(firstScore - secondScore)).coerceIn(0, 100),
                        firstFacet?.isEstimated != false || secondFacet?.isEstimated != false
                    )
                }
            }
        }
        val average = if (comparisons.isEmpty()) 0 else comparisons.map { it.similarityPercent }.average().toInt()
        val strongest = comparisons.sortedByDescending { it.similarityPercent }.take(8)
        val differences = comparisons.sortedBy { it.similarityPercent }.take(8)
        val estimatedCount = comparisons.count { it.isEstimated }
        val summary = if (comparisons.isEmpty()) {
            "두 사람 모두 직접 답한 공통 영역이 없어 아직 비교할 수 없어요. 각 영역에 답한 뒤 다시 확인해 주세요."
        } else {
            "${comparisons.size}개 세부 요소를 비교한 대화 참고 지표는 $average%입니다. " +
                "이 중 ${estimatedCount}개는 선택한 검사 깊이에서 직접 묻지 않은 요소라 상위 영역 점수를 바탕으로 추정했습니다. " +
                "높은 유사도는 관계의 성공을 보장하지 않으며, 차이가 큰 요소도 대화를 통해 조율할 수 있습니다."
        }
        return LoveDnaCompatibilityReport(comparisons, average, strongest, differences, summary)
    }
}