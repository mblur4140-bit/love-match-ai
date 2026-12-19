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
    val reverse: Boolean = false
)

data class LoveAnswer(val questionId: String, val value: Int)

data class DimensionResult(
    val dimension: LoveDimension,
    val rightPercent: Int,
    val tendency: String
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
        LoveQuestion("core_$index", dimension.id, prompts[index], "평소의 나를 떠올리고 가장 가까운 쪽을 골라주세요.", leftChoices[index], rightChoices[index])
    }

    /** Each depth adds situational follow-ups while preserving the same 16 core dimensions. */
    fun questionsForDepth(depth: Int): List<LoveQuestion> {
        val total = when (depth) { 0 -> 16; 2 -> 96; else -> 48 }
        if (total == 16) return coreQuestions
        val scenarioFrames = listOf(
            "실제 연애 상황에서 비슷한 일이 생긴다면 어떻게 반응할까요?",
            "상대가 나와 다른 방식으로 행동한다면 무엇이 더 편할까요?",
            "오래 만난 관계에서도 나에게 중요한 선택은 무엇일까요?",
            "내가 피곤하거나 예민한 날에는 어떤 쪽에 가까울까요?",
            "서로의 기대가 다를 때 나는 무엇을 우선할까요?"
        )
        return (0 until total).map { index ->
            val base = coreQuestions[index % coreQuestions.size]
            val round = index / coreQuestions.size
            base.copy(
                id = "depth${depth}_q$index",
                prompt = if (round == 0) base.prompt else base.prompt + " · " + scenarioFrames[(round - 1) % scenarioFrames.size],
                context = if (round == 0) base.context else scenarioFrames[(round - 1) % scenarioFrames.size]
            )
        }
    }

    fun buildReport(depth: Int, answers: List<LoveAnswer>): LoveDnaReport {
        val questions = questionsForDepth(depth)
        val results = dimensions.map { dimension ->
            val related = questions.filter { it.dimensionId == dimension.id }
            val values = related.mapNotNull { question ->
                answers.firstOrNull { it.questionId == question.id }?.value
            }
            val percent = if (values.isEmpty()) 50 else ((values.average() - 1.0) * 25).toInt().coerceIn(0, 100)
            val tendency = when {
                percent < 40 -> dimension.leftPole
                percent > 60 -> dimension.rightPole
                else -> "상황에 따라 균형 있게"
            }
            DimensionResult(dimension, percent, tendency)
        }
        return LoveDnaReport(results, answers.size, questions.size)
    }
}