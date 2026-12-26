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

data class QuestionAnswerOption(
    val value: Int,
    val text: String,
    val evidenceTags: Set<String> = emptySet(),
    val scoreValue: Int = value,
    /** Independent NBTI-axis score; never used by CORE DNA dimension scoring. */
    val nbtiScoreValue: Int = value
)

data class LoveQuestion(
    val id: String,
    val dimensionId: String,
    val prompt: String,
    val context: String,
    val leftChoice: String,
    val rightChoice: String,
    val reverse: Boolean = false,
    val facetIndex: Int = -1,
    val answerOptions: List<QuestionAnswerOption> = emptyList(),
    val contextKey: String = "",
    val nbtiAxis: String = ""
)

data class LoveAnswer(val questionId: String, val value: Int)

data class LoveResponseEvidence(
    val questionId: String,
    val dimensionId: String,
    val dimensionTitle: String,
    val facetName: String,
    val prompt: String,
    val context: String,
    val selectedChoice: String,
    val answerValue: Int,
    val evidenceTags: Set<String> = emptySet(),
    val scoredValue: Int = answerValue
)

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

data class CoreDnaContextDimensionResult(
    val dimensionId: String,
    val dimensionTitle: String,
    val rightPercent: Int,
    val answeredCount: Int,
    val facets: List<FacetResult>
)

data class CoreDnaContextProfile(
    val contextKey: String,
    val answeredCount: Int,
    val dimensions: List<CoreDnaContextDimensionResult>
)

data class CoreDnaNbtiStageDimensionResult(
    val dimensionId: String,
    val title: String,
    val rightPercent: Int,
    val answeredCount: Int
)

data class CoreDnaNbtiStageAxisResult(
    val axis: String,
    val preference: Char,
    val rightPercent: Int
)

data class CoreDnaNbtiStageResult(
    val stage: Int,
    val label: String,
    val type: String,
    val answeredCount: Int,
    val dimensions: List<CoreDnaNbtiStageDimensionResult> = emptyList(),
    val axes: List<CoreDnaNbtiStageAxisResult> = emptyList()
)

data class LoveDnaReport(
    val dimensions: List<DimensionResult>,
    val answeredCount: Int,
    val totalCount: Int,
    val responses: List<LoveResponseEvidence> = emptyList(),
    val contextProfiles: List<CoreDnaContextProfile> = emptyList(),
    val nbtiResult: MbtiResult? = null,
    val nbtiStageResults: List<CoreDnaNbtiStageResult> = emptyList()
) {
    val completionPercent: Int
        get() = if (totalCount == 0) 0 else answeredCount * 100 / totalCount
}

object LoveDnaEngine {
    // Universal, cross-life CORE DNA dimensions. IDs remain stable for report compatibility.
    val dimensions = listOf(
        LoveDimension("emotion", "정서 인식과 표현", "차분히 정리하는 편", "감정을 적극 표현하는 편", "자신의 감정을 알아차리고 표현하는 방식", listOf("감정 인식", "감정 언어화", "표현의 직접성", "감정 공유", "긍정 감정 표현", "불편감 표현", "정서 개방성", "표현 조절")),
        LoveDimension("conflict", "갈등·문제 대처", "숙고 후 대응", "즉시 해결 시도", "의견 차이와 문제를 다루는 방식", listOf("문제 직면", "진정 시간", "논점 유지", "대안 탐색", "타협 유연성", "책임 인정", "재발 예방", "감정 조절")),
        LoveDimension("affection", "인정과 안정 욕구", "내적 확신 중심", "외부 확인에 민감", "인정과 안정감을 얻는 방식", listOf("자기 확신", "피드백 민감도", "칭찬 수용", "성취 인정", "일관성 욕구", "확인 요청", "평가 영향", "자기 격려")),
        LoveDimension("independence", "자율성과 경계", "협력과 공유 선호", "독립과 자율 선호", "자율성과 공동 책임의 균형", listOf("독립적 판단", "개인 시간", "경계 설정", "도움 요청", "역할 분담", "의견 조율", "자기 주도", "상호 의존")),
        LoveDimension("communication", "소통과 이해", "맥락·공감 중심", "핵심·명료함 중심", "정보와 감정을 주고받는 방식", listOf("경청", "직접성", "공감 우선", "해결책 제시", "질문 방식", "맥락 파악", "대화 속도", "피드백 수용")),
        LoveDimension("trust", "신뢰와 책임", "시간과 관찰 중시", "명확한 약속 중시", "신뢰를 형성하고 책임지는 방식", listOf("약속 이행", "투명성", "일관성", "경계 존중", "위험 판단", "확인 욕구", "책임감", "신뢰 회복")),
        LoveDimension("romance", "새로움과 경험 추구", "익숙함과 안정 선호", "새로운 경험 선호", "익숙한 환경과 새로운 자극 사이의 선호", listOf("새로운 시도", "변화 수용", "탐험 성향", "일상 만족", "계획된 경험", "즉흥성", "호기심", "경험 확장")),
        LoveDimension("decision", "의사결정 방식", "숙고와 정보 수집", "빠른 판단과 실행", "선택지를 평가하고 실행하는 방식", listOf("결정 속도", "정보 수집", "의견 조율", "주도성", "위험 감수", "계획 수정", "우선순위", "결과 책임")),
        LoveDimension("future", "목표와 미래 설계", "현재와 유연성 중시", "장기 계획 중시", "현재의 필요와 장기 목표를 조율하는 방식", listOf("목표 설정", "장기 계획", "재정 계획", "시간 관리", "커리어 방향", "변화 수용", "진행 점검", "우선순위 조정")),
        LoveDimension("social", "사회적 에너지", "소수·깊은 교류 선호", "다양한 교류 선호", "사람들과 교류하며 에너지를 쓰는 방식", listOf("새로운 만남", "모임 선호", "소수 교류", "집단 참여", "관계 확장", "혼자 회복", "사회적 주도", "상황 적응")),
        LoveDimension("care", "배려와 협력", "정서적 지지 중심", "실질적 지원 중심", "타인을 돕고 공동의 일을 수행하는 방식", listOf("정서적 지지", "실질적 도움", "협력 행동", "도움 요청", "공정한 분담", "경계 유지", "상호성", "필요 파악")),
        LoveDimension("stress", "스트레스 대처", "혼자 회복 선호", "함께 나누며 회복", "압박과 긴장에 대응하고 회복하는 방식", listOf("감정 공유", "거리 두기", "휴식 선호", "조언 수용", "문제 분해", "감정 조절", "회복 속도", "도움 활용")),
        LoveDimension("intimacy", "개방성과 친밀감", "천천히 개방", "빠르게 개방", "타인에게 자신을 드러내고 가까워지는 방식", listOf("자기 공개", "취약함 공유", "신뢰 속도", "개인 경계", "도움 수용", "의견 표현", "관계 형성", "거리 조절")),
        LoveDimension("values", "가치관과 원칙", "개인 원칙 중시", "공동 기준 중시", "선택과 행동에서 중요하게 여기는 기준", listOf("정직", "성장", "안정", "자유", "책임", "성취", "공정함", "헌신")),
        LoveDimension("repair", "회복과 학습", "자연스러운 회복", "의식적 점검과 개선", "실수와 어려움에서 배우고 회복하는 방식", listOf("실수 인정", "피드백 반영", "행동 변화", "재시도", "감정 정리", "재발 예방", "책임 수용", "학습 지속")),
        LoveDimension("play", "즐거움과 유연성", "차분하고 익숙한 즐거움", "활동적이고 즉흥적인 즐거움", "여가와 일상에서 즐거움을 찾는 방식", listOf("유머", "즉흥 활동", "새로운 도전", "여가 선호", "놀이 참여", "일상 활력", "경쟁 선호", "함께 즐기기"))
    )

    private val prompts = listOf(
        "힘든 하루를 보낸 뒤 연인에게 가장 바라는 것은 무엇인가요?",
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
        "먼저 혼자 정리할 시간을 갖고 싶어요.", "잠시 진정한 뒤 차분히 이야기해요.",
        "평소의 꾸준한 행동에서 사랑을 느껴요.", "각자의 시간도 충분히 존중하고 싶어요.",
        "상황과 감정을 충분히 나누고 싶어요.", "변경된 이유와 서로의 사정을 이해하고 싶어요.",
        "소박하고 편안한 일상이 좋아요.", "충분히 생각하고 의견을 모으고 싶어요.",
        "현재를 잘 살아가며 자연스럽게 맞춰가요.", "둘만의 시간을 우선하고 싶어요.",
        "곁에 있어 주고 마음을 들어줘요.", "혼자 조용히 쉬며 회복해요.",
        "천천히 알아가며 신뢰를 쌓고 싶어요.", "나만의 원칙과 정체성을 지키는 게 중요해요.",
        "시간을 두고 자연스럽게 풀어가요.", "잔잔하고 편안한 즐거움이 좋아요."
    )
    private val rightChoices = listOf(
        "바로 마음을 나누고 위로받고 싶어요.", "가능하면 그 자리에서 대화로 풀어요.",
        "사랑한다는 말과 애정 표현을 자주 듣고 싶어요.", "함께 보내는 시간이 많을수록 좋아요.",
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
                val rawValue = answers.firstOrNull { it.questionId == question.id }?.value ?: return@mapNotNull null
                question.answerOptions.firstOrNull { it.value == rawValue }?.scoreValue?.coerceIn(1, 5)
                    ?: rawValue.coerceIn(1, 5)
            }
            val percent = if (values.isEmpty()) 50 else ((values.average() - 1.0) * 25).toInt().coerceIn(0, 100)
            val tendency = when {
                percent < 40 -> dimension.leftPole
                percent > 60 -> dimension.rightPole
                else -> "상황에 따라 균형 있게"
            }
            val facetScores = dimension.facets.mapIndexed { facetIndex, facetName ->
                val directValue = related.firstOrNull { it.facetIndex == facetIndex }
                    ?.let { question ->
                        val rawValue = answers.firstOrNull { it.questionId == question.id }?.value
                        rawValue?.let { value ->
                            question.answerOptions.firstOrNull { it.value == value }?.scoreValue?.coerceIn(1, 5)
                                ?: value.coerceIn(1, 5)
                        }
                    }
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
            val enoughEvidence = values.size >= 3
            val individualDetail = when {
                !enoughEvidence -> "아직 이 영역의 답변이 많지 않아 현재 해석은 임시 참고로 보는 편이 좋아요."
                hasOppositeChoices -> "특히 " + standoutFacets.joinToString("·") { it.name } +
                    "에서는 서로 다른 방향의 선택이 함께 나타났어요. 한 가지 성향으로 고정하기보다 상황과 상대에 따라 달라지는 조건을 살펴볼 필요가 있습니다."
                standoutFacets.isNotEmpty() -> "이번 답변에서 특히 " + standoutFacets.joinToString("·") { it.name } +
                    "에 관한 선택이 눈에 띄었어요. 이 부분은 이 영역 안에서도 당신다운 특징을 이해하는 단서가 될 수 있습니다."
                else -> ""
            }
            val directionLabel = when {
                percent < 40 -> dimension.leftPole
                percent > 60 -> dimension.rightPole
                else -> "두 방향을 상황에 따라 조절하는 방식"
            }
            val evidenceLabel = when {
                values.size < 3 -> "직접 응답이 아직 적어 이 해석은 잠정적입니다."
                hasOppositeChoices -> "서로 반대되는 선택도 함께 확인되어, 관계와 상황에 따른 차이를 살펴볼 필요가 있습니다."
                kotlin.math.abs(percent - 50) >= 20 -> "응답에서 한쪽 방향의 선호가 비교적 뚜렷하게 나타났습니다."
                else -> "양쪽 선택이 함께 나타나 한 가지 방식으로 단정하기 어렵습니다."
            }
            val baseInsight = when {
                percent < 40 -> "이 영역에서 당신은 '${dimension.leftPole}' 쪽을 더 편안하게 선택했어요. 이는 ${dimension.description}과 관련된 상황에서 먼저 이 방식을 고려할 가능성이 있다는 뜻입니다. 다만 반대 방식을 할 수 없다는 의미는 아니며, 필요와 환경에 따라 선택은 달라질 수 있어요."
                percent > 60 -> "이 영역에서 당신은 '${dimension.rightPole}' 쪽을 더 편안하게 선택했어요. 이는 ${dimension.description}과 관련된 상황에서 이 방식이 익숙하거나 만족스러울 가능성을 보여줍니다. 다만 모든 상황에서 같은 반응을 한다는 뜻은 아니에요."
                else -> "이 영역에서는 한쪽으로 강하게 기울기보다 '${dimension.leftPole}'와 '${dimension.rightPole}' 사이를 상황에 맞게 조절하는 모습이 나타났어요. 어떤 상황에서는 한쪽이, 다른 상황에서는 반대쪽이 더 적절할 수 있습니다."
            }
            val insight = listOf(baseInsight, evidenceLabel, individualDetail).filter { it.isNotBlank() }.joinToString(" ")
            val need = when {
                percent < 40 -> "당신에게는 충분히 생각하거나 감정을 정리할 여유, 그리고 자신의 속도와 경계를 존중받는 경험이 중요할 수 있어요. 상대에게 필요한 시간을 미리 설명하면 침묵이나 거리 두기가 무관심으로 오해되는 일을 줄일 수 있습니다."
                percent > 60 -> "당신에게는 기대와 마음을 주고받는 과정에서 상대의 반응을 확인하는 일이 중요할 수 있어요. 원하는 것을 구체적으로 말하되, 상대가 표현할 수 있는 방식과 여건도 함께 조율해 보세요."
                else -> "당신에게 필요한 방식은 상황의 긴급성, 상대와의 친밀도, 당시의 컨디션에 따라 달라질 수 있어요. 먼저 지금 원하는 것이 공감·시간·정보·실행 중 무엇인지 확인하면 선택이 쉬워집니다."
            }
            val tip = when {
                percent < 40 -> "“나는 '${directionLabel}' 방식이 조금 더 편안해. 마음이 없어서가 아니라 생각을 정리할 시간이 필요할 때가 있어. 언제 다시 이야기하면 좋을지 함께 정하자.”"
                percent > 60 -> "“나는 '${directionLabel}' 방식으로 마음을 나눌 때 안정감을 느껴. 내가 바라는 점을 구체적으로 말해볼게. 너에게 편안한 방식도 함께 듣고 싶어.”"
                else -> "“상황에 따라 나에게 필요한 방식이 달라질 수 있어. 지금은 어떤 도움이 좋을지 서로 먼저 물어보고 정하면 좋겠어.”"
            }
            DimensionResult(dimension, percent, tendency, insight, need, tip, facetScores)
        }
        val answerById = answers.associate { it.questionId to it.value.coerceIn(1, 5) }
        val responses = questions.mapNotNull { question ->
            val value = answerById[question.id] ?: return@mapNotNull null
            val dimension = dimensions.firstOrNull { it.id == question.dimensionId }
                ?: return@mapNotNull null
            val facetName = dimension.facets.getOrNull(question.facetIndex)
                ?: dimension.facets.firstOrNull().orEmpty()
            val selectedChoice = question.answerOptions.firstOrNull { it.value == value }?.text ?: when (value) {
                1 -> question.leftChoice
                2 -> "왼쪽 선택에 가까운 응답 (${question.leftChoice})"
                3 -> "두 선택지 사이에서 균형에 가까운 응답"
                4 -> "오른쪽 선택에 가까운 응답 (${question.rightChoice})"
                else -> question.rightChoice
            }
            LoveResponseEvidence(
                questionId = question.id,
                dimensionId = dimension.id,
                dimensionTitle = dimension.title,
                facetName = facetName,
                prompt = question.prompt,
                context = question.context,
                selectedChoice = selectedChoice,
                answerValue = value,
                evidenceTags = question.answerOptions.firstOrNull { it.value == value }?.evidenceTags.orEmpty(),
                scoredValue = question.answerOptions.firstOrNull { it.value == value }?.scoreValue?.coerceIn(1, 5) ?: value
            )
        }
        val answeredCount = responses.size
        val contextProfiles = questions
            .filter { it.contextKey.isNotBlank() }
            .groupBy { it.contextKey }
            .mapNotNull { (contextKey, contextQuestions) ->
                val contextAnsweredCount = contextQuestions.count { it.id in answerById }
                if (contextAnsweredCount == 0) return@mapNotNull null
                val contextDimensions = dimensions.mapNotNull { dimension ->
                    val related = contextQuestions.filter { it.dimensionId == dimension.id }
                    val values = related.mapNotNull { question ->
                        val value = answerById[question.id] ?: return@mapNotNull null
                        question.answerOptions.firstOrNull { it.value == value }?.scoreValue?.coerceIn(1, 5)
                            ?: value.coerceIn(1, 5)
                    }
                    if (values.isEmpty()) return@mapNotNull null
                    val percent = ((values.average() - 1.0) * 25).toInt().coerceIn(0, 100)
                    val facets = dimension.facets.mapIndexed { facetIndex, facetName ->
                        val question = related.firstOrNull { it.facetIndex == facetIndex }
                        val score = if (question == null) null else {
                            answerById[question.id]?.let { value ->
                                question.answerOptions.firstOrNull { it.value == value }?.scoreValue?.coerceIn(1, 5)
                                    ?: value.coerceIn(1, 5)
                            }
                        }
                        val facetPercent = score?.let { ((it - 1.0) * 25).toInt().coerceIn(0, 100) } ?: percent
                        FacetResult(facetName, facetPercent, score == null)
                    }
                    CoreDnaContextDimensionResult(dimension.id, dimension.title, percent, values.size, facets)
                }
                CoreDnaContextProfile(contextKey, contextAnsweredCount, contextDimensions)
            }
        val nbtiQuestions = questions.filter { it.nbtiAxis in CoreDnaNbtiIntegration.axisCodes }.map { question ->
            MbtiQuestion(
                id = question.id,
                axis = question.nbtiAxis,
                prompt = question.prompt,
                leftLabel = question.leftChoice,
                rightLabel = question.rightChoice,
                answerOptions = question.answerOptions.map { option ->
                    option.copy(scoreValue = option.nbtiScoreValue)
                }
            )
        }
        val nbtiResult = RomanticMbtiEngine.score(answerById, nbtiQuestions)
        return LoveDnaReport(results, answeredCount, questions.size, responses, contextProfiles, nbtiResult)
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
            dimension.facets.mapIndexed { index, name ->
                val firstFacet = a?.facets?.getOrNull(index)
                val secondFacet = b?.facets?.getOrNull(index)
                val firstScore = firstFacet?.rightPercent ?: a?.rightPercent ?: 50
                val secondScore = secondFacet?.rightPercent ?: b?.rightPercent ?: 50
                FacetCompatibilityResult(
                    dimension.title, name, firstScore, secondScore,
                    (100 - kotlin.math.abs(firstScore - secondScore)).coerceIn(0, 100),
                    firstFacet?.isEstimated != false || secondFacet?.isEstimated != false
                )
            }
        }
        val average = if (comparisons.isEmpty()) 0 else comparisons.map { it.similarityPercent }.average().toInt()
        val strongest = comparisons.sortedByDescending { it.similarityPercent }.take(8)
        val differences = comparisons.sortedBy { it.similarityPercent }.take(8)
        val estimatedCount = comparisons.count { it.isEstimated }
        val summary = "128개 세부 요소를 비교한 대화 참고 지표는 $average%입니다. " +
            "이 중 ${estimatedCount}개는 선택한 검사 깊이에서 직접 묻지 않은 요소라 상위 영역 점수를 바탕으로 추정했습니다. " +
            "높은 유사도는 관계의 성공을 보장하지 않으며, 차이가 큰 요소도 대화를 통해 조율할 수 있습니다."
        return LoveDnaCompatibilityReport(comparisons, average, strongest, differences, summary)
    }
}

/**
 * Converts measured CORE DNA dimensions into one concise, connected general-report narrative.
 * Only dimensions with direct responses are described; estimated facet values are never evidence.
 */
internal object CoreDnaGeneralNarrativeBuilder {
    fun build(report: LoveDnaReport): String {
        val responsesByDimension = report.responses.groupBy { it.dimensionId }
        val responseCount = report.responses.map { it.questionId }.distinct().size
        val measured = report.dimensions.filter { responsesByDimension[it.dimension.id].orEmpty().isNotEmpty() }
        if (measured.isEmpty()) {
            return "아직 직접 응답과 연결된 성향 영역이 없어 개인의 관계 패턴을 설명할 근거가 충분하지 않습니다. 응답이 쌓이면 실제 선택을 중심으로 해석할 수 있습니다."
        }
        val supported = measured.filter {
            responsesByDimension[it.dimension.id].orEmpty().distinctBy { response -> response.questionId }.size >= 3
        }

        val groups = listOf(
            "감정과 문제를 다루는 방식" to listOf("emotion", "conflict", "decision"),
            "소통과 관계를 형성하는 방식" to listOf("communication", "trust", "social", "care", "intimacy"),
            "안정감과 관계의 기준" to listOf("affection", "independence", "values"),
            "일상과 변화에 대응하는 방식" to listOf("romance", "future", "stress", "repair", "play")
        )
        val paragraphs = mutableListOf<String>()
        val prominent = supported
            .filter { kotlin.math.abs(it.rightPercent - 50) >= 15 }
            .sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }
            .take(3)
        paragraphs += if (prominent.isEmpty() && supported.isEmpty()) {
            "영역별 직접 응답이 3개 미만인 곳이 많아 아직 선호 방향을 정리하지 않습니다. 지금은 실제로 선택한 문항과 상황을 중심으로 살펴볼 수 있습니다."
        } else if (prominent.isEmpty()) {
            "현재까지의 응답에서는 한쪽으로 강하게 기운 영역보다 상황에 따라 선택을 조절할 여지가 있는 영역이 중심을 이룹니다. 이는 성향이 뚜렷하지 않다는 평가가 아니라, 지금까지의 답변만으로 한 가지 방식이 언제나 우세하다고 단정하기 어렵다는 뜻입니다."
        } else {
            "현재 응답에서 상대적으로 뚜렷한 선호가 나타난 부분은 " +
                prominent.joinToString(", ") { item ->
                    "${item.dimension.title}에서 ${if (item.rightPercent < 50) item.dimension.leftPole else item.dimension.rightPole}"
                } +
                "입니다. 이 선택은 그 방식이 모든 상황에서 고정적으로 나타난다는 의미가 아니라, 제시된 상황에서 상대적으로 편안하게 느낀 방향을 보여줍니다."
        }

        report.nbtiResult?.let { result ->
            paragraphs += "NBTI에서는 ${result.type}로 요약되는 선호 방향이 함께 제시됩니다. 이 유형 표기는 네 가지 축의 응답을 요약한 참고 정보이며, 실제 관계에서 드러나는 모습은 CORE DNA의 구체적인 질문과 선택을 중심으로 이해해야 합니다."
        }

        groups.forEach { (label, ids) ->
            val items = measured.filter { it.dimension.id in ids }
            if (items.isEmpty()) return@forEach
            val supportedItems = supported.filter { it.dimension.id in ids }
            val directional = supportedItems.filter { it.rightPercent <= 40 || it.rightPercent >= 60 }
            val balancedCount = supportedItems.size - directional.size
            val selectedEvidence = items.flatMap { item ->
                responsesByDimension[item.dimension.id].orEmpty()
            }.distinctBy { it.questionId }
                .sortedByDescending { kotlin.math.abs(it.scoredValue - 3) }
                .take(2)
            val variation = items.mapNotNull { item ->
                val answers = responsesByDimension[item.dimension.id].orEmpty()
                if (answers.size < 2) null else {
                    val low = answers.minByOrNull { it.scoredValue } ?: return@mapNotNull null
                    val high = answers.maxByOrNull { it.scoredValue } ?: return@mapNotNull null
                    if (high.scoredValue - low.scoredValue < 2) null else Triple(item, low, high)
                }
            }.maxByOrNull { it.third.scoredValue - it.second.scoredValue }

            paragraphs += buildString {
                append("${label}을 살펴보면 ")
                if (directional.isEmpty() && supportedItems.isEmpty()) {
                    append("직접 응답이 3개 미만인 영역은 선호 방향을 단정하지 않고, 실제 선택한 문항만 근거로 살펴봅니다.")
                } else if (directional.isEmpty()) {
                    append("충분한 응답이 확보된 영역에서는 한쪽으로 뚜렷하게 기운 선호가 확인되지 않았습니다.")
                } else {
                    append(directional.take(3).joinToString(" ") { item ->
                        val pole = if (item.rightPercent < 50) item.dimension.leftPole else item.dimension.rightPole
                        "${item.dimension.title}에서는 ${pole} 쪽 선택이 상대적으로 나타났습니다."
                    })
                }
                if (balancedCount > 0 && directional.isNotEmpty()) {
                    append(" 함께 살펴본 다른 영역에서는 한쪽으로 기울기보다 균형에 가까운 선택도 확인됐습니다.")
                }
                if (selectedEvidence.isNotEmpty()) {
                    append(" 실제 선택을 보면 ")
                    append(selectedEvidence.joinToString(" ") { response ->
                        "‘${response.prompt}’라는 상황에서 ‘${response.selectedChoice}’를 선택했습니다."
                    })
                }
                variation?.let { (item, low, high) ->
                    append(" 특히 ${item.dimension.title}에서는 같은 영역 안에서도 질문에 따라 선택이 달라졌습니다. ‘${low.prompt}’에서는 ‘${low.selectedChoice}’를, ‘${high.prompt}’에서는 ‘${high.selectedChoice}’를 선택해 상황의 차이를 함께 살펴볼 필요가 있습니다.")
                }
                val tags = selectedEvidence.flatMap { it.evidenceTags }.distinct().take(4)
                    .joinToString("·") { it.replace('_', ' ') }
                if (tags.isNotBlank()) append(" 선택지에서 드러난 세부 단서는 ${tags} 등으로 확인됩니다.")
            }
        }

        val repeated = supported
        val contrast = repeated.flatMapIndexed { index, first ->
            repeated.drop(index + 1).map { second -> first to second }
        }.firstOrNull { (first, second) ->
            (first.rightPercent <= 40 && second.rightPercent >= 60) ||
                (first.rightPercent >= 60 && second.rightPercent <= 40)
        }
        contrast?.let { (first, second) ->
            paragraphs += "${first.dimension.title}과 ${second.dimension.title}에서는 서로 다른 방향의 선호가 응답에서 함께 확인됩니다. 이는 한 사람 안에서 모순이 발생했다는 뜻이 아니라, 주제에 따라 중요하게 여기는 조건이나 편안한 선택이 달라질 수 있다는 단서입니다. 실제 생활에서 두 반응이 나타났던 장면을 비교해 보면 어떤 상황 요인이 선택에 영향을 주는지 더 구체적으로 이해할 수 있습니다."
        }

        paragraphs += "종합하면 이번 결과는 특정 유형이나 한두 개의 점수로 사람을 규정하기보다, 실제 응답에서 반복된 선택과 상황에 따라 달라진 선택을 함께 살펴보도록 돕는 자료입니다. 총 ${responseCount}개 응답을 바탕으로 직접 응답이 연결된 ${measured.size}개 영역을 중심으로 해석했으며, 직접 응답이 아직 적거나 비어 있는 영역은 성향으로 단정하지 않았습니다. 검사 결과와 실제 경험이 다르게 느껴진다면 실제 경험을 우선해 해석을 조정해 주세요."
        return paragraphs.joinToString("\n\n")
    }
}