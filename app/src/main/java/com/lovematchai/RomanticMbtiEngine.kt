package com.lovematchai

data class MbtiQuestion(
    val id: String,
    val axis: String,
    val prompt: String,
    val leftLabel: String,
    val rightLabel: String,
    val answerOptions: List<QuestionAnswerOption> = emptyList()
)

data class MbtiAxisResult(
    val axis: String,
    val leftCode: Char,
    val rightCode: Char,
    val rightPercent: Int,
    val preference: Char
)

data class MbtiTypeMatch(
    val type: String,
    val similarityPercent: Int,
    val description: String
)

data class MbtiResponseEvidence(
    val questionId: String,
    val axis: String,
    val prompt: String,
    val selectedChoice: String,
    val answerValue: Int,
    val scoredValue: Int,
    val evidenceTags: Set<String> = emptySet()
)

data class MbtiResult(
    val type: String,
    val axes: List<MbtiAxisResult>,
    val answeredCount: Int,
    val responses: List<MbtiResponseEvidence> = emptyList()
)

data class CompatibilityInsight(
    val sharedStrengths: List<String>,
    val watchPoints: List<String>,
    val conversationGuide: List<String>,
    val summary: String
)

/**
 * Informal MBTI-style preference estimate for self-reflection.
 * It is not the official MBTI instrument and does not diagnose personality.
 */
object RomanticMbtiEngine {
    private val axisDefinitions = listOf(
        Triple("에너지 방향", 'I', 'E'),
        Triple("정보를 받아들이는 방식", 'S', 'N'),
        Triple("판단의 기준", 'T', 'F'),
        Triple("생활을 정리하는 방식", 'J', 'P')
    )

    val questions = listOf(
        MbtiQuestion("ei1","EI","데이트가 끝난 뒤 더 나를 충전해 주는 시간은?","혼자 조용히 쉬는 시간","마음 맞는 사람과 더 이야기하는 시간"),
        MbtiQuestion("ei2","EI","좋아하는 사람과 처음 만나는 자리에서 나는?","천천히 분위기를 살핀다","먼저 말을 건네며 분위기를 연다"),
        MbtiQuestion("ei3","EI","좋은 일이 생겼을 때 가장 먼저 하고 싶은 일은?","혼자 기쁨을 음미한다","누군가에게 바로 이야기한다"),
        MbtiQuestion("ei4","EI","연인과 하루를 보낸 뒤 편안한 느낌은?","각자만의 시간도 충분히 가진 상태","함께 오래 이야기하고 교류한 상태"),
        MbtiQuestion("ei5","EI","모임에서 내 모습에 가까운 것은?","소수와 깊게 대화한다","여러 사람과 폭넓게 어울린다"),
        MbtiQuestion("sn1","SN","연인의 이야기를 들을 때 먼저 관심이 가는 것은?","실제로 있었던 일과 구체적인 사실","그 일이 가진 의미와 앞으로의 가능성"),
        MbtiQuestion("sn2","SN","데이트 계획을 세울 때 더 설레는 것은?","검증된 장소와 구체적인 일정","새로운 장소와 즉흥적인 가능성"),
        MbtiQuestion("sn3","SN","사랑을 표현하는 말 중 더 와닿는 것은?","오늘 해준 구체적인 행동에 대한 고마움","우리의 미래와 가능성에 대한 이야기"),
        MbtiQuestion("sn4","SN","문제를 해결할 때 먼저 살피는 것은?","지금 확인할 수 있는 사실과 경험","전체 흐름과 숨은 의미"),
        MbtiQuestion("sn5","SN","함께 여행할 때 더 선호하는 것은?","동선과 필요한 정보를 미리 확인하기","현지에서 끌리는 대로 발견하기"),
        MbtiQuestion("tf1","TF","의견 충돌이 생겼을 때 먼저 확인하는 것은?","무엇이 합리적이고 일관적인가","서로 어떤 감정을 느끼고 있는가"),
        MbtiQuestion("tf2","TF","연인이 고민을 털어놓으면 나는?","문제의 원인과 해결책을 함께 찾는다","먼저 마음을 공감하고 안심시킨다"),
        MbtiQuestion("tf3","TF","중요한 결정을 내릴 때 더 크게 고려하는 것은?","객관적인 기준과 논리","사람에게 미칠 영향과 가치"),
        MbtiQuestion("tf4","TF","솔직한 피드백을 줄 때 나는?","핵심을 직접적이고 분명하게 말한다","상대가 받아들일 감정을 고려해 표현한다"),
        MbtiQuestion("tf5","TF","연인에게 더 고마움을 느끼는 순간은?","공정하고 일관되게 대해줄 때","내 마음을 세심하게 헤아려줄 때"),
        MbtiQuestion("jp1","JP","여행 전 준비 방식은?","일정과 예약을 미리 정해둔다","큰 방향만 정하고 여지를 남긴다"),
        MbtiQuestion("jp2","JP","약속 시간이 바뀌면 나는?","변경된 계획을 다시 정리하고 싶다","상황에 맞춰 유연하게 움직인다"),
        MbtiQuestion("jp3","JP","해야 할 일이 있을 때 더 편한 방식은?","순서와 마감일을 정해 처리한다","그때그때 우선순위에 따라 처리한다"),
        MbtiQuestion("jp4","JP","주말을 맞이할 때 더 좋은 느낌은?","무엇을 할지 대략 정해져 있다","아직 정하지 않아 자유롭다"),
        MbtiQuestion("jp5","JP","연인과 공동 목표를 세울 때 나는?","구체적인 단계와 일정을 정한다","진행하며 함께 방향을 조정한다")
    )

    fun score(
        answers: Map<String, Int>,
        selectedQuestions: List<MbtiQuestion> = questions
    ): MbtiResult {
        val axes = axisDefinitions.map { (label, left, right) ->
            val axisCode = when (left) { 'I' -> "EI"; 'S' -> "SN"; 'T' -> "TF"; else -> "JP" }
            val values = selectedQuestions.filter { it.axis == axisCode }
                .mapNotNull { question ->
                    val rawValue = answers[question.id] ?: return@mapNotNull null
                    question.answerOptions.firstOrNull { it.value == rawValue }?.scoreValue?.coerceIn(1, 5)
                        ?: rawValue.coerceIn(1, 5)
                }
            val average = if (values.isEmpty()) 3.0 else values.average()
            val percent = ((average - 1.0) * 25).toInt().coerceIn(0,100)
            val preference = if (percent >= 50) right else left
            MbtiAxisResult(label,left,right,percent,preference)
        }
        val responses = selectedQuestions.mapNotNull { question ->
            val rawValue = answers[question.id]?.coerceIn(1, 5) ?: return@mapNotNull null
            val option = question.answerOptions.firstOrNull { it.value == rawValue }
            val selectedChoice = option?.text ?: when (rawValue) {
                1 -> question.leftLabel
                2 -> "왼쪽 선택에 가까운 응답 (${question.leftLabel})"
                3 -> "두 선택지 사이에서 균형에 가까운 응답"
                4 -> "오른쪽 선택에 가까운 응답 (${question.rightLabel})"
                else -> question.rightLabel
            }
            MbtiResponseEvidence(
                questionId = question.id,
                axis = question.axis,
                prompt = question.prompt,
                selectedChoice = selectedChoice,
                answerValue = rawValue,
                scoredValue = option?.scoreValue?.coerceIn(1, 5) ?: rawValue,
                evidenceTags = option?.evidenceTags.orEmpty()
            )
        }
        val answeredCount = responses.size
        return MbtiResult(axes.joinToString("") { it.preference.toString() }, axes, answeredCount, responses)
    }

    /**
     * Ranks all 16 MBTI letter combinations by how closely the four observed
     * axis scores align with each type. Percentages are relative fit indicators,
     * not probabilities, diagnostic accuracy, or population norms.
     */
    fun topThreeTypes(result: MbtiResult): List<MbtiTypeMatch> {
        val codes = listOf('I','E').flatMap { e ->
            listOf('S','N').flatMap { s ->
                listOf('T','F').flatMap { t ->
                    listOf('J','P').map { j -> "$e$s$t$j" }
                }
            }
        }
        val axisScores = result.axes
        return codes.map { code ->
            val fit = axisScores.mapIndexed { index, axis ->
                val observed = if (axis.rightCode == code[index]) axis.rightPercent
                    else 100 - axis.rightPercent
                observed.toDouble()
            }.average().toInt().coerceIn(0, 100)
            MbtiTypeMatch(code, fit, typeDescription(code))
        }.sortedWith(compareByDescending<MbtiTypeMatch> { it.similarityPercent }.thenBy { it.type })
            .take(3)
    }

    private fun typeDescription(type: String): String = when (type) {
        "ISTJ" -> "차분하게 책임을 지키는 현실적인 정리자"
        "ISFJ" -> "세심하게 살피고 꾸준히 돌보는 배려자"
        "INFJ" -> "깊은 의미와 사람의 마음을 함께 보는 통찰가"
        "INTJ" -> "큰 그림을 그리고 체계적으로 실행하는 전략가"
        "ISTP" -> "상황을 관찰하고 실용적으로 해결하는 탐구자"
        "ISFP" -> "자신의 가치와 감각을 소중히 여기는 온화한 실천가"
        "INFP" -> "진정성과 가능성을 소중히 여기는 이상주의자"
        "INTP" -> "원리를 탐구하고 새로운 관점을 찾는 분석가"
        "ESTP" -> "현장에서 빠르게 판단하고 움직이는 실행가"
        "ESFP" -> "현재의 즐거움과 사람 사이의 활기를 만드는 표현가"
        "ENFP" -> "가능성을 발견하고 사람을 연결하는 열정가"
        "ENTP" -> "질문과 아이디어로 새로운 길을 여는 발상가"
        "ESTJ" -> "목표와 기준을 분명히 세우는 조직가"
        "ESFJ" -> "사람들과 협력하며 조화를 만드는 연결자"
        "ENFJ" -> "사람의 성장을 격려하고 관계를 이끄는 조율자"
        else -> "논리와 비전을 바탕으로 변화를 설계하는 주도자"
    }

    fun analyzeCompatibility(first: String, second: String): CompatibilityInsight {
        val a = first.uppercase()
        val b = second.uppercase()
        require(a.matches(Regex("[EI][SN][TF][JP]")) && b.matches(Regex("[EI][SN][TF][JP]")))
        val shared = mutableListOf<String>()
        val watch = mutableListOf<String>()
        val guide = mutableListOf<String>()
        val axisNames = listOf("에너지 충전","정보를 이해하는 관점","결정할 때 중요하게 보는 기준","계획과 즉흥성")
        for (i in 0..3) {
            if (a[i] == b[i]) {
                shared += when (i) {
                    0 -> "두 사람 모두 비슷한 방식으로 에너지를 회복할 가능성이 있어 함께 쉬는 리듬을 맞추기 쉽습니다."
                    1 -> "상황을 해석하는 출발점이 비슷해 일상적인 설명과 계획에서 공감대를 만들기 쉽습니다."
                    2 -> "결정의 우선순위가 비슷할 수 있어 서로의 판단 이유를 이해하는 데 도움이 됩니다."
                    else -> "일정과 변화에 대한 기대가 비슷해 생활 리듬을 조율하기 수월할 수 있습니다."
                }
            } else {
                watch += when (i) {
                    0 -> "한 사람은 혼자 회복하고 다른 사람은 교류로 충전될 수 있어 연락과 혼자 있는 시간을 미리 조율하면 좋습니다."
                    1 -> "한 사람은 구체적 사실, 다른 사람은 가능성과 의미에 주목할 수 있어 설명할 때 사례와 큰 그림을 함께 나눠보세요."
                    2 -> "한 사람은 논리와 일관성, 다른 사람은 감정과 관계의 영향을 먼저 볼 수 있어 해결책 전에 서로의 기준을 확인하세요."
                    else -> "한 사람은 계획의 안정감, 다른 사람은 선택의 유연함을 원할 수 있어 필수 일정과 자유 시간을 구분해 보세요."
                }
            }
            guide += when (i) {
                0 -> "에너지 충전: 함께하는 시간과 혼자 쉬는 시간을 모두 관계의 일부로 존중하기"
                1 -> "관점 차이: 사실·사례와 의미·가능성을 번갈아 설명해 서로의 언어로 연결하기"
                2 -> "의사결정: 해결책을 정하기 전에 감정과 판단 기준을 각각 한 번씩 확인하기"
                else -> "생활 리듬: 반드시 지킬 약속은 합의하고 나머지는 유연하게 남겨두기"
            }
        }
        val summary = if (watch.isEmpty()) {
            "네 가지 선호 축이 모두 같게 나타났어요. 익숙함이 편안함을 줄 수 있지만, 같은 유형이어도 개인의 경험과 가치관은 다를 수 있습니다."
        } else {
            "서로 다른 선호가 관계의 약점이라는 뜻은 아닙니다. 차이를 미리 이해하고 구체적인 약속을 만들수록 서로에게 맞는 방식을 찾기 쉬워집니다."
        }
        return CompatibilityInsight(shared,watch,guide,summary)
    }
}
