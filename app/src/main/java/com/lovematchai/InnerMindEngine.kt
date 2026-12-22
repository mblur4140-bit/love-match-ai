package com.lovematchai

/**
 * INNER MIND is a guided self-reflection module. It does not diagnose,
 * infer unconscious motives, or alter CORE DNA/NBTI scores.
 */
enum class InnerMindDomain(val code: String, val title: String, val description: String) {
    EMOTIONAL_ROOTS("emotion", "감정의 뿌리", "특정 관계 상황에서 반복되는 감정과 그 의미"),
    ATTACHMENT_SECURITY("attachment", "애착과 불안", "가까워짐, 거리두기, 신뢰와 안전감"),
    RELATIONSHIP_REPETITION("repetition", "반복되는 관계", "관계에서 되풀이되는 선택과 갈등"),
    LOVE_NEEDS("needs", "인정과 사랑의 욕구", "사랑받고 존중받는다고 느끼는 조건"),
    PROTECTIVE_PATTERNS("protection", "방어와 회피", "상처받았을 때 자신을 보호하는 반응"),
    INNER_CONFLICT("conflict", "내면의 갈등", "원하는 마음과 실제 행동 사이의 차이")
}

data class InnerMindQuestion(
    val id: String,
    val domain: InnerMindDomain,
    val prompt: String,
    val followUpPrompt: String
)

data class InnerMindAnswer(
    val questionId: String,
    val domain: InnerMindDomain,
    val answer: String
)

data class InnerMindDomainEvidence(
    val domain: InnerMindDomain,
    val answerCount: Int,
    val substantiveAnswerCount: Int,
    val needsConcreteExample: Boolean,
    val suggestedFollowUp: String?
)

data class InnerMindAnalysisReport(
    val domains: List<InnerMindDomainEvidence>,
    val answeredDomainCount: Int,
    val sufficientlyExploredDomainCount: Int,
    val limitations: String
)

data class InnerMindQuestionPlan(
    val questions: List<InnerMindQuestion>,
    val explanation: String,
    val shouldFinalize: Boolean
)

/** Question engine: balances six domains and asks only unanswered questions. */
object InnerMindQuestionEngine {
    private val questions = listOf(
        InnerMindQuestion("im_emotion_1", InnerMindDomain.EMOTIONAL_ROOTS,
            "상대방의 말이나 행동 중 유독 오래 마음에 남는 것은 무엇인가요? 최근 실제 장면과 그때 느낀 감정을 이야기해 주세요.",
            "그 감정이 강해졌을 때 마음속으로 가장 걱정했던 일은 무엇이었나요?"),
        InnerMindQuestion("im_emotion_2", InnerMindDomain.EMOTIONAL_ROOTS,
            "비슷한 상황에서도 다른 사람보다 더 크게 반응하게 되는 순간이 있나요? 어떤 상황인지 설명해 주세요.",
            "그 순간 감정 아래에 바랐던 것이 있었다면 무엇이었나요?"),
        InnerMindQuestion("im_emotion_3", InnerMindDomain.EMOTIONAL_ROOTS,
            "서운함, 질투, 외로움, 분노 중 관계에서 자주 경험하는 감정이 있다면 언제 나타나나요?",
            "그 감정이 지나간 뒤에도 남는 생각이나 바람이 있나요?"),
        InnerMindQuestion("im_emotion_4", InnerMindDomain.EMOTIONAL_ROOTS,
            "상대가 내 마음을 알아주지 못한다고 느낄 때 어떤 생각이 가장 먼저 떠오르나요?",
            "그 생각을 뒷받침했던 실제 경험과 그렇지 않았던 경험을 각각 떠올려 볼 수 있나요?"),

        InnerMindQuestion("im_attachment_1", InnerMindDomain.ATTACHMENT_SECURITY,
            "누군가와 가까워질수록 편안해지나요, 아니면 잃을까 봐 걱정되거나 거리를 두고 싶어지나요? 경험을 들어주세요.",
            "그때 상대에게 확인받고 싶었던 것은 무엇이었나요?"),
        InnerMindQuestion("im_attachment_2", InnerMindDomain.ATTACHMENT_SECURITY,
            "연락이 늦거나 상대의 태도가 달라졌을 때 보통 어떻게 해석하고 행동하나요?",
            "다른 설명이 가능하다고 생각하면 어떤 설명이 떠오르나요?"),
        InnerMindQuestion("im_attachment_3", InnerMindDomain.ATTACHMENT_SECURITY,
            "관계에서 마음을 열고 도움을 요청하기 어려웠던 순간이 있나요? 무엇이 망설이게 했나요?",
            "안전하다고 느끼려면 상대가 어떤 태도를 보여주는 것이 중요할까요?"),
        InnerMindQuestion("im_attachment_4", InnerMindDomain.ATTACHMENT_SECURITY,
            "혼자만의 시간이 필요할 때와 상대와 함께 있고 싶을 때를 어떻게 구분하나요?",
            "그 필요를 상대에게 표현할 때 어려운 점이 있나요?"),

        InnerMindQuestion("im_repetition_1", InnerMindDomain.RELATIONSHIP_REPETITION,
            "연애나 가까운 관계에서 비슷하게 반복되었던 갈등이 있다면 어떤 상황이었나요?",
            "그 갈등이 반복되기 전후에 내가 자주 하는 행동은 무엇인가요?"),
        InnerMindQuestion("im_repetition_2", InnerMindDomain.RELATIONSHIP_REPETITION,
            "마음이 끌리는 사람에게서 반복해서 중요하게 보는 특징이 있나요? 실제 경험을 바탕으로 말해 주세요.",
            "그 특징이 관계에 도움이 된 점과 어려움을 만든 점은 각각 무엇인가요?"),
        InnerMindQuestion("im_repetition_3", InnerMindDomain.RELATIONSHIP_REPETITION,
            "관계가 불편해질 때 문제를 해결하려고 먼저 하는 행동은 무엇인가요?",
            "그 행동이 문제를 풀어준 경우와 오히려 꼬이게 한 경우가 있었나요?"),
        InnerMindQuestion("im_repetition_4", InnerMindDomain.RELATIONSHIP_REPETITION,
            "이전 관계와 현재 관계에서 비슷하게 느낀 감정이 있다면 무엇이 같고 무엇이 달랐나요?",
            "다음 관계에서는 다르게 해보고 싶은 행동이 있나요?"),

        InnerMindQuestion("im_needs_1", InnerMindDomain.LOVE_NEEDS,
            "상대의 어떤 말이나 행동을 통해 사랑받고 존중받는다고 가장 분명하게 느끼나요?",
            "그 행동이 없을 때 상대에게 어떻게 알려주고 싶나요?"),
        InnerMindQuestion("im_needs_2", InnerMindDomain.LOVE_NEEDS,
            "칭찬, 관심, 신뢰, 함께하는 시간, 실질적인 도움 중 관계에서 특히 중요한 것은 무엇인가요? 이유도 말해 주세요.",
            "그 욕구가 충족되었다고 느꼈던 구체적인 순간은 언제였나요?"),
        InnerMindQuestion("im_needs_3", InnerMindDomain.LOVE_NEEDS,
            "상대에게 바라는 것을 말하지 않고 알아주기를 기다린 적이 있나요? 그때 어떤 마음이었나요?",
            "부담 없이 직접 표현한다면 어떤 말로 전할 수 있을까요?"),
        InnerMindQuestion("im_needs_4", InnerMindDomain.LOVE_NEEDS,
            "관계에서 양보할 수 있는 것과 지켜야 하는 경계는 각각 무엇인가요?",
            "그 경계가 존중되지 않았을 때 어떤 방식으로 대응하나요?"),

        InnerMindQuestion("im_protection_1", InnerMindDomain.PROTECTIVE_PATTERNS,
            "상처를 받았을 때 솔직히 말하기, 침묵하기, 농담으로 넘기기, 거리를 두기 중 어떤 반응이 자주 나타나나요?",
            "그 반응이 당시 나를 어떻게 보호해 주었고, 이후 관계에는 어떤 영향을 주었나요?"),
        InnerMindQuestion("im_protection_2", InnerMindDomain.PROTECTIVE_PATTERNS,
            "갈등이 생겼을 때 감정을 숨기거나 괜찮은 척했던 경험이 있나요? 왜 그렇게 했나요?",
            "그때 안전하게 표현할 수 있었다면 실제로 하고 싶었던 말은 무엇인가요?"),
        InnerMindQuestion("im_protection_3", InnerMindDomain.PROTECTIVE_PATTERNS,
            "상대의 실망이나 거절을 예상해 먼저 포기하거나 물러난 적이 있나요?",
            "그 예상은 실제 상대의 반응으로 확인된 것이었나요, 내 추측에 가까웠나요?"),
        InnerMindQuestion("im_protection_4", InnerMindDomain.PROTECTIVE_PATTERNS,
            "내가 잘못했다고 느끼면 설명하거나 사과하기보다 방어적으로 반응하는 순간이 있나요?",
            "그 순간 가장 지키고 싶었던 것은 무엇이었나요?"),

        InnerMindQuestion("im_conflict_1", InnerMindDomain.INNER_CONFLICT,
            "머리로는 관계를 이어가는 것이 좋다고 생각하지만 마음은 달랐던 경험이 있나요?",
            "그때 서로 다른 두 마음이 각각 원했던 것은 무엇이었나요?"),
        InnerMindQuestion("im_conflict_2", InnerMindDomain.INNER_CONFLICT,
            "상대에게 다가가고 싶으면서도 동시에 피하고 싶었던 순간이 있다면 무엇 때문이었나요?",
            "두 마음 중 어느 쪽을 따랐고, 그 선택의 결과는 어땠나요?"),
        InnerMindQuestion("im_conflict_3", InnerMindDomain.INNER_CONFLICT,
            "관계에서 내가 원하는 모습과 실제 행동이 달랐던 순간은 언제였나요?",
            "다음에 비슷한 상황이 오면 어떤 작은 행동부터 바꿔보고 싶나요?"),
        InnerMindQuestion("im_conflict_4", InnerMindDomain.INNER_CONFLICT,
            "관계를 지키기 위해 참는 것과 나를 지키기 위해 말하는 것 사이에서 고민한 적이 있나요?",
            "두 가지 모두를 존중하는 선택이 가능하다면 어떤 모습일까요?")
    )

    fun initialPlan(alreadyAskedIds: Set<String> = emptySet(), maxQuestions: Int = 3): InnerMindQuestionPlan {
        require(maxQuestions > 0)
        val alreadyCoveredDomains = questions
            .filter { it.id in alreadyAskedIds }
            .map { it.domain }
            .toSet()
        val domainOrder = InnerMindDomain.values().sortedBy { domain ->
            if (domain in alreadyCoveredDomains) 1 else 0
        }
        val selected = domainOrder.mapNotNull { domain ->
            questions.firstOrNull { it.domain == domain && it.id !in alreadyAskedIds }
        }.take(maxQuestions)
        return InnerMindQuestionPlan(selected, "여섯 영역을 고르게 살펴보기 위해 아직 다루지 않은 영역부터 질문합니다.", selected.isEmpty())
    }

    fun followUpPlan(
        report: InnerMindAnalysisReport,
        alreadyAskedIds: Set<String>,
        maxQuestions: Int = 3
    ): InnerMindQuestionPlan {
        require(maxQuestions > 0)
        val selected = report.domains
            .filter { it.needsConcreteExample || it.answerCount == 0 }
            .sortedWith(compareBy<InnerMindDomainEvidence> { if (it.needsConcreteExample) 0 else 1 }.thenBy { it.substantiveAnswerCount })
            .mapNotNull { evidence ->
                questions.firstOrNull { it.domain == evidence.domain && it.id !in alreadyAskedIds }
                    ?.let { question ->
                        if (evidence.needsConcreteExample) question.copy(prompt = question.followUpPrompt) else question
                    }
            }
            .distinctBy { it.id }
            .take(maxQuestions)
        return InnerMindQuestionPlan(
            selected,
            if (selected.isEmpty()) "여섯 영역에서 현재 확인할 추가 질문이 없습니다." else "답변이 짧거나 구체적인 경험이 부족한 영역을 우선 확인합니다.",
            selected.isEmpty()
        )
    }

    /** Shared multiple-choice options used by every theme's INNER MIND panel. */
    fun optionsFor(domain: InnerMindDomain): List<String> = when (domain) {
        InnerMindDomain.EMOTIONAL_ROOTS -> listOf(
            "서운함이나 상처가 가장 크게 남는다", "불안하거나 걱정되는 마음이 오래 간다",
            "질투나 비교하는 마음이 생긴다", "외롭거나 소외된 느낌이 든다",
            "화나고 답답한 감정이 먼저 든다", "상황에 따라 다르거나 크게 흔들리지 않는다"
        )
        InnerMindDomain.ATTACHMENT_SECURITY -> listOf(
            "가까워질수록 편안하고 안정된다", "가까워질수록 잃을까 봐 불안해진다",
            "상대의 반응과 마음을 자주 확인하고 싶다", "혼자만의 시간과 거리가 필요해진다",
            "다가가고 싶지만 동시에 조심스러워진다", "상대와 상황에 따라 달라진다"
        )
        InnerMindDomain.RELATIONSHIP_REPETITION -> listOf(
            "문제가 생기면 먼저 대화로 풀려고 한다", "참고 넘기다가 감정이 쌓인 뒤 표현한다",
            "불편해지면 연락이나 만남을 줄인다", "상대에게 맞추거나 양보하는 편이다",
            "비슷한 갈등이나 선택이 반복되는 편이다", "상황에 따라 다르게 행동한다"
        )
        InnerMindDomain.LOVE_NEEDS -> listOf(
            "애정 표현과 따뜻한 말", "함께 보내는 시간과 관심",
            "약속을 지키는 신뢰와 일관성", "존중과 나의 입장을 이해해 주는 태도",
            "필요할 때 보여주는 실질적인 도움", "상황에 따라 중요도가 달라진다"
        )
        InnerMindDomain.PROTECTIVE_PATTERNS -> listOf(
            "내 감정을 솔직하게 말한다", "일단 참거나 괜찮은 척한다",
            "혼자 생각할 시간을 가지며 거리를 둔다", "농담이나 다른 이야기로 넘긴다",
            "상대의 반응을 살피며 먼저 방어한다", "상황에 따라 반응이 달라진다"
        )
        InnerMindDomain.INNER_CONFLICT -> listOf(
            "원하는 마음을 우선해 행동한다", "현실적인 조건과 책임을 우선한다",
            "상대와 관계에 미칠 영향을 먼저 고려한다", "상처받지 않으려고 망설이거나 미룬다",
            "다가가고 싶지만 동시에 피하고 싶어진다", "상황에 따라 선택이 달라진다"
        )
    }

    fun questionById(id: String): InnerMindQuestion? = questions.firstOrNull { it.id == id }
    fun allQuestions(): List<InnerMindQuestion> = questions.toList()
}

/** Analysis engine evaluates answer coverage, not hidden personality or diagnoses. */
object InnerMindAnalysisEngine {
    private const val MIN_SUBSTANTIVE_CHARS = 40
    private val concreteMarkers = listOf("예를 들어", "지난", "어제", "최근", "그때", "당시", "경험", "상황", "말했", "행동")

    fun analyze(answers: List<InnerMindAnswer>): InnerMindAnalysisReport {
        val valid = answers.filter { it.answer.trim().isNotEmpty() }
        val domains = InnerMindDomain.values().map { domain ->
            val domainAnswers = valid.filter { it.domain == domain }
            val substantive = domainAnswers.filter {
                it.answer.trim().length >= MIN_SUBSTANTIVE_CHARS ||
                    InnerMindQuestionEngine.optionsFor(domain).contains(it.answer.trim())
            }
            val hasExample = substantive.any { answer ->
                InnerMindQuestionEngine.optionsFor(domain).contains(answer.answer.trim()) ||
                    concreteMarkers.any { marker -> answer.answer.contains(marker, ignoreCase = true) }
            }
            InnerMindDomainEvidence(
                domain = domain,
                answerCount = domainAnswers.size,
                substantiveAnswerCount = substantive.size,
                needsConcreteExample = domainAnswers.isNotEmpty() && !hasExample,
                suggestedFollowUp = if (domainAnswers.isEmpty()) null else
                    if (!hasExample) "실제로 있었던 장면을 하나 떠올려 당시 상황, 감정, 행동을 설명해 주세요." else null
            )
        }
        return InnerMindAnalysisReport(
            domains = domains,
            answeredDomainCount = domains.count { it.answerCount > 0 },
            sufficientlyExploredDomainCount = domains.count { it.substantiveAnswerCount > 0 && !it.needsConcreteExample },
            limitations = "이 평가는 답변의 구체성과 영역별 탐색 범위만 확인합니다. 무의식, 애착유형, 트라우마 또는 정신질환을 진단하지 않습니다. 숨은 동기를 확정하지 않습니다."
        )
    }
}

/** Orchestration engine bounds follow-ups and prevents repeated or endless probing. */
object InnerMindCycleEngine {
    fun nextPlan(
        answers: List<InnerMindAnswer>,
        alreadyAskedIds: Set<String>,
        roundsUsed: Int,
        userRequestedStop: Boolean = false,
        maxRounds: Int = 3,
        maxQuestions: Int = 3
    ): InnerMindQuestionPlan {
        require(roundsUsed >= 0 && maxRounds >= 0)
        if (userRequestedStop || roundsUsed >= maxRounds) {
            return InnerMindQuestionPlan(emptyList(), "사용자가 멈추었거나 추가 질문 한도에 도달했습니다. 현재 답변 범위에서 탐색을 마칩니다.", true)
        }
        val report = InnerMindAnalysisEngine.analyze(answers)
        return if (report.answeredDomainCount < InnerMindDomain.values().size) {
            InnerMindQuestionEngine.initialPlan(alreadyAskedIds, maxQuestions)
        } else {
            InnerMindQuestionEngine.followUpPlan(report, alreadyAskedIds, maxQuestions)
        }
    }
}
