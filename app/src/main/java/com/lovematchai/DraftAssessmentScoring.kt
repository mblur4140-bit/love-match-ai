// App page: 검사 허브·추가 18개 검사 질문·진행·일반/전문 리포트
package com.lovematchai

import java.util.Locale

internal enum class DraftAnswerMode { SINGLE_CHOICE, MULTI_SELECT }
internal enum class DraftSignalMeaning { SYMPTOM_EXPERIENCE, PERSONAL_RESOURCE, PATTERN_ENDORSEMENT, CONTEXT_ONLY, SAFETY_CHECK }
internal enum class DraftScorePolarity { FORWARD, REVERSE, NONE }

internal data class DraftAnswerOption(
    val text: String,
    val score: Int? = null,
    val safetyConcern: Boolean = false
)

internal data class DraftQuestionRule(
    val options: List<DraftAnswerOption>,
    val mode: DraftAnswerMode = DraftAnswerMode.SINGLE_CHOICE,
    val meaning: DraftSignalMeaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE,
    val polarity: DraftScorePolarity = DraftScorePolarity.FORWARD,
    val metric: EvidenceMetric = EvidenceMetric.AGREEMENT,
    val interpretation: String = "",
    val exclusiveOptionIndexes: Set<Int> = emptySet()
)

internal data class DraftAnswerEvidence(
    val questionId: String,
    val domain: String,
    val prompt: String,
    val selectedTexts: List<String>,
    val selectedScores: List<Int>,
    val interpretedScore: Double?,
    val meaning: DraftSignalMeaning,
    val metric: EvidenceMetric,
    val contextTags: Set<String>,
    val questionTags: AssessmentQuestionTags,
    val choiceTags: List<AssessmentChoiceTags>,
    val safetyConcern: Boolean
)

internal data class DraftDomainResult(
    val domain: String,
    val meaning: DraftSignalMeaning,
    val metric: EvidenceMetric,
    val meanScore: Double?,
    val scoredCount: Int,
    val answered: Int,
    val total: Int,
    val scoredCoverage: Double,
    val evidence: List<DraftAnswerEvidence>
)

internal enum class DraftPatternState { CONSISTENT, VARIABLE, INSUFFICIENT }

internal data class DraftPatternFinding(
    val facetId: String,
    val facetLabel: String,
    val meaning: DraftSignalMeaning,
    val metric: EvidenceMetric,
    val state: DraftPatternState,
    val evidenceCount: Int,
    val scoreRange: Double?,
    val questionIds: List<String>,
    val opposingQuestionIds: List<String>
)

internal enum class DraftCrossDomainState { SIMILAR_LEVEL, DIFFERENT_LEVEL }

internal data class DraftCrossDomainFinding(
    val firstDomain: String,
    val secondDomain: String,
    val meaning: DraftSignalMeaning,
    val metric: EvidenceMetric,
    val firstMean: Double,
    val secondMean: Double,
    val difference: Double,
    val state: DraftCrossDomainState,
    val firstEvidenceCount: Int,
    val secondEvidenceCount: Int,
    val questionIds: List<String>
)

internal data class DraftAssessmentResult(
    val route: Int,
    val title: String,
    val answered: Int,
    val total: Int,
    val coverage: Double,
    val domains: List<DraftDomainResult>,
    val safetyFlags: List<DraftAnswerEvidence>,
    val patternFindings: List<DraftPatternFinding>,
    val crossDomainFindings: List<DraftCrossDomainFinding>,
    val selectedContext: String?,
    val generalText: String,
    val professionalText: String,
    val disclaimer: String
)

internal object DraftAssessmentEngine {
    const val SKIPPED_ANSWER = -2
    private val frequency = listOf(
        DraftAnswerOption("전혀 없었다", 0),
        DraftAnswerOption("드물게 있었다", 1),
        DraftAnswerOption("때때로 있었다", 2),
        DraftAnswerOption("자주 있었다", 3),
        DraftAnswerOption("거의 항상 있었다", 4)
    )
    private val monthlyFrequency = listOf(
        DraftAnswerOption("없었다", 0),
        DraftAnswerOption("한 달에 1회 미만", 1),
        DraftAnswerOption("한 달에 1~3회", 2),
        DraftAnswerOption("일주일에 1~2회", 3),
        DraftAnswerOption("일주일에 3회 이상", 4)
    )
    private val unsure = DraftAnswerOption("잘 모르겠다 / 판단하기 어렵다", null)
    private val safetyOptions = listOf(
        DraftAnswerOption("없었다", 0),
        DraftAnswerOption("있었다", null, safetyConcern = true),
        DraftAnswerOption("답하기 어렵다", null)
    )

    fun ruleFor(test: DraftTest, question: DraftQuestion): DraftQuestionRule {
        val id = question.id
        val custom = customRule(id)
        if (custom != null) return custom

        val options = test.options.mapIndexed { index, label ->
            DraftAnswerOption(label, index)
        }
        val metric = when (test.route) {
            118, 119, 124, 125, 126 -> EvidenceMetric.FREQUENCY
            120, 121, 130 -> EvidenceMetric.IMPACT
            else -> EvidenceMetric.AGREEMENT
        }
        val meaning = when {
            test.route == 123 || id.startsWith("EMO-") -> DraftSignalMeaning.PERSONAL_RESOURCE
            test.route == 122 || test.route == Theme2Routes.BPD_TEST -> DraftSignalMeaning.PATTERN_ENDORSEMENT
            id.startsWith("EMP-") && id !in setOf("EMP-09", "EMP-10", "EMP-08") ->
                DraftSignalMeaning.PERSONAL_RESOURCE
            id.startsWith("EMP-09") || id.startsWith("EMP-10") ->
                DraftSignalMeaning.SYMPTOM_EXPERIENCE
            id.startsWith("AUT-") -> DraftSignalMeaning.PATTERN_ENDORSEMENT
            test.route == 124 && id in setOf("STR-07", "STR-09", "STR-10", "STR-11", "STR-12") ->
                DraftSignalMeaning.PERSONAL_RESOURCE
            else -> DraftSignalMeaning.SYMPTOM_EXPERIENCE
        }
        val polarity = when {
            id in setOf("SE-04", "SE-08", "SE-10", "SE-12", "SE-14", "SE-16",
                "EMO-08", "EMO-12", "EMP-04") -> DraftScorePolarity.REVERSE
            else -> DraftScorePolarity.FORWARD
        }
        val finalMeaning = if (id == "EMP-08") DraftSignalMeaning.CONTEXT_ONLY else meaning
        return DraftQuestionRule(
            options = options,
            meaning = finalMeaning,
            polarity = if (finalMeaning == DraftSignalMeaning.CONTEXT_ONLY) DraftScorePolarity.NONE else polarity,
            metric = metric,
            interpretation = when (finalMeaning) {
                DraftSignalMeaning.SYMPTOM_EXPERIENCE -> "경험의 빈도·불편·생활 영향에 관한 자기보고"
                DraftSignalMeaning.PERSONAL_RESOURCE -> "개인이 활용하거나 경험하는 심리적 자원·기술에 관한 자기보고"
                DraftSignalMeaning.PATTERN_ENDORSEMENT -> "특정 경험·선호 패턴에 대한 동의 정도이며 좋고 나쁨의 점수가 아님"
                DraftSignalMeaning.CONTEXT_ONLY -> "개별 맥락을 설명하기 위한 응답이며 점수에 합산하지 않음"
                DraftSignalMeaning.SAFETY_CHECK -> "안전 확인 응답이며 점수에 합산하지 않음"
            }
        )
    }

    private fun customRule(id: String): DraftQuestionRule? {
        fun scored(
            options: List<DraftAnswerOption>,
            metric: EvidenceMetric,
            meaning: DraftSignalMeaning = DraftSignalMeaning.SYMPTOM_EXPERIENCE
        ): DraftQuestionRule {
            val note = when (meaning) {
                DraftSignalMeaning.SYMPTOM_EXPERIENCE ->
                    "해당 경험의 빈도·강도·생활 영향에 관한 자기보고 신호이며 진단을 뜻하지 않습니다."
                DraftSignalMeaning.PERSONAL_RESOURCE ->
                    "심리적 자원이나 기술을 활용하는 정도에 관한 자기보고 신호입니다."
                DraftSignalMeaning.PATTERN_ENDORSEMENT ->
                    "경험 패턴의 빈도·지속·동의에 관한 응답이며 임상 진단이나 중증도 점수가 아닙니다."
                else -> "이 응답은 점수나 유형 판정에 사용하지 않습니다."
            }
            return DraftQuestionRule(
                options = options, meaning = meaning, metric = metric, interpretation = note
            )
        }
        fun context(
            options: List<String>,
            mode: DraftAnswerMode = DraftAnswerMode.SINGLE_CHOICE,
            exclusiveLast: Int = 0
        ) = DraftQuestionRule(
            options = options.map { DraftAnswerOption(it) },
            mode = mode,
            meaning = DraftSignalMeaning.CONTEXT_ONLY,
            polarity = DraftScorePolarity.NONE,
            metric = EvidenceMetric.ENDORSED_BEHAVIOR,
            interpretation = "상황을 설명하기 위한 맥락 정보이며 위험도나 성향 점수에 합산하지 않습니다.",
            exclusiveOptionIndexes = if (exclusiveLast > 0) (options.size - exclusiveLast until options.size).toSet() else emptySet()
        )

        return when (id) {
            "ALC-01" -> scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "ALC-02" -> scored(listOf(
                DraftAnswerOption("보통 1잔 이하", 0),
                DraftAnswerOption("보통 2~3잔", 1),
                DraftAnswerOption("보통 4~5잔", 2),
                DraftAnswerOption("보통 6~7잔", 3),
                DraftAnswerOption("보통 8잔 이상", 4), unsure
            ), EvidenceMetric.EXPERIENCE_INTENSITY)
            "ALC-03", "ALC-05", "ALC-06", "ALC-08", "ALC-09", "ALC-10" ->
                scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "ALC-04" -> context(listOf(
                "모임·식사 자리", "혼자 쉬는 시간", "긴장·속상함 등 감정을 줄이고 싶을 때",
                "습관적으로 마시던 시간대", "기념일·특별한 상황", "기타", "해당 없음", "판단하기 어려움"
            ), DraftAnswerMode.MULTI_SELECT, exclusiveLast = 2)
            "ALC-07" -> context(listOf(
                "줄이거나 쉬려고 시도한 적이 없다", "생각만 해보았다",
                "시도했지만 계획한 기간보다 일찍 중단했다",
                "계획한 기간 동안 줄이거나 쉬는 것을 이어갔다", "판단하기 어렵다"
            ))
            "ALC-11" -> scored(listOf(
                DraftAnswerOption("없었다", 0), DraftAnswerOption("한 번 있었다", 1),
                DraftAnswerOption("2~3회 있었다", 2), DraftAnswerOption("4~5회 있었다", 3),
                DraftAnswerOption("6회 이상 있었다", 4)
            ), EvidenceMetric.IMPACT)
            "ALC-12", "ATE-16" -> DraftQuestionRule(
                safetyOptions, meaning = DraftSignalMeaning.SAFETY_CHECK,
                polarity = DraftScorePolarity.NONE, metric = EvidenceMetric.IMPACT,
                interpretation = "안전 확인 항목입니다. 전체 점수나 진단 판단에 합산하지 않습니다."
            )

            "ATE-01", "ATE-02", "ATE-04", "ATE-05", "ATE-06", "ATE-07", "ATE-08",
            "ATE-09", "ATE-10", "ATE-11", "ATE-12", "ATE-13", "ATE-14", "ATE-15" ->
                scored(frequency, EvidenceMetric.FREQUENCY)
            "ATE-03" -> scored(listOf(
                DraftAnswerOption("배고픔 신호를 알아차리기 매우 어려웠다", 0),
                DraftAnswerOption("알아차려도 먹을 시점이나 양을 조절하기 어려웠다", 1),
                DraftAnswerOption("상황에 따라 알아차리거나 놓치는 차이가 있었다", 2),
                DraftAnswerOption("대체로 알아차리고 식사에 반영할 수 있었다", 3),
                DraftAnswerOption("대부분 알아차리고 내 몸에 맞게 조절할 수 있었다", 4)
            ), EvidenceMetric.ENDORSED_BEHAVIOR, DraftSignalMeaning.PERSONAL_RESOURCE)
            "PAN-01", "PAN-02", "PAN-03", "PAN-04", "PAN-05", "PAN-06", "PAN-07",
            "PAN-08", "PAN-09", "PAN-10", "PAN-11", "PAN-12", "PAN-13", "PAN-14", "PAN-15" ->
                scored(monthlyFrequency, EvidenceMetric.FREQUENCY)
            "PAN-16" -> context(listOf(
                "수면 부족", "과로·휴식 부족", "카페인 섭취", "음주", "복용 약물의 시작·중단·변경",
                "신체 질환이나 몸 상태 변화", "큰 스트레스", "기타", "해당 없음", "판단하기 어려움"
            ), DraftAnswerMode.MULTI_SELECT, exclusiveLast = 2)

            "BIP-01", "BIP-02", "BIP-03", "BIP-04", "BIP-05", "BIP-06",
            "BIP-07", "BIP-08", "BIP-09", "BIP-10", "BIP-11", "BIP-12" ->
                scored(listOf(
                    DraftAnswerOption("없었다", 0), DraftAnswerOption("한 차례 있었다", 1),
                    DraftAnswerOption("두 차례 있었다", 2), DraftAnswerOption("세 차례 있었다", 3),
                    DraftAnswerOption("네 차례 이상 반복되었다", 4),
                    DraftAnswerOption("반복되었으나 횟수는 기억하기 어렵다", null), unsure
                ), EvidenceMetric.FREQUENCY, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-13" -> scored(listOf(
                DraftAnswerOption("해당 시기가 없었다", 0), DraftAnswerOption("하루 이내", 1),
                DraftAnswerOption("2~3일", 2), DraftAnswerOption("4~6일", 3),
                DraftAnswerOption("일주일 이상", 4), unsure
            ), EvidenceMetric.DURATION, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-14" -> scored(listOf(
                DraftAnswerOption("주변에서 다르다고 말한 적이 없다", 0),
                DraftAnswerOption("한 차례 들었다", 1), DraftAnswerOption("두 차례 들었다", 2),
                DraftAnswerOption("세 차례 들었다", 3), DraftAnswerOption("네 차례 이상 반복해서 들었다", 4),
                DraftAnswerOption("기억하기 어렵다", null)
            ), EvidenceMetric.FREQUENCY, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-15" -> scored(listOf(
                DraftAnswerOption("생활에 영향이 없었다", 0), DraftAnswerOption("약간 신경 쓰이는 정도였다", 1),
                DraftAnswerOption("일부 일정이나 관계에 영향이 있었다", 2),
                DraftAnswerOption("여러 생활 영역에 뚜렷한 영향이 있었다", 3),
                DraftAnswerOption("감당하기 어려운 큰 영향이 있었다", 4)
            ), EvidenceMetric.IMPACT, DraftSignalMeaning.PATTERN_ENDORSEMENT)
            "BIP-16" -> context(listOf("별도의 기분·에너지 저하 시기는 없었다", "그런 시기가 있었다", "잘 모르겠다"))
            else -> null
        }
    }

    fun optionsFor(test: DraftTest, question: DraftQuestion): List<DraftAnswerOption> =
        ruleFor(test, question).options

    fun selectedIndexes(test: DraftTest, question: DraftQuestion, encodedAnswer: Int): List<Int> {
        if (encodedAnswer < 0) return emptyList()
        val rule = ruleFor(test, question)
        return when (rule.mode) {
            DraftAnswerMode.SINGLE_CHOICE -> listOf(encodedAnswer).filter { it in rule.options.indices }
            DraftAnswerMode.MULTI_SELECT -> rule.options.indices.filter { index ->
                (encodedAnswer and (1 shl index)) != 0
            }
        }
    }

    fun encodeSelection(test: DraftTest, question: DraftQuestion, selected: Set<Int>): Int {
        val rule = ruleFor(test, question)
        val valid = selected.filter { it in rule.options.indices }
        return when (rule.mode) {
            DraftAnswerMode.SINGLE_CHOICE -> valid.firstOrNull() ?: -1
            DraftAnswerMode.MULTI_SELECT -> valid.fold(0) { mask, index -> mask or (1 shl index) }.takeIf { it != 0 } ?: -1
        }
    }

    fun isAnswered(test: DraftTest, question: DraftQuestion, encodedAnswer: Int): Boolean =
        selectedIndexes(test, question, encodedAnswer).isNotEmpty()

    fun isComplete(test: DraftTest, question: DraftQuestion, encodedAnswer: Int): Boolean =
        encodedAnswer == SKIPPED_ANSWER || isAnswered(test, question, encodedAnswer)

    fun analyze(test: DraftTest, answers: List<Int>, selectedContext: String? = null): DraftAssessmentResult {
        val evidence = test.questions.mapIndexedNotNull { index, question ->
            val rule = ruleFor(test, question)
            val selected = selectedIndexes(test, question, answers.getOrNull(index) ?: -1)
            if (selected.isEmpty()) return@mapIndexedNotNull null
            val selectedOptions = selected.map { rule.options[it] }
            val rawScores = selectedOptions.mapNotNull { it.score }
            val interpreted = if (rule.polarity == DraftScorePolarity.NONE || rawScores.isEmpty()) null
                else rawScores.map { if (rule.polarity == DraftScorePolarity.REVERSE) 4 - it else it }.average()
            val tags = AssessmentEvidenceTagger.forDraft(test, question)
            val selectedChoiceTags = selected.map { choiceIndex ->
                AssessmentEvidenceTagger.forDraftChoice(test, question, choiceIndex)
            }
            DraftAnswerEvidence(
                questionId = question.id, domain = question.domain, prompt = question.prompt,
                selectedTexts = selectedOptions.map { it.text }, selectedScores = rawScores.takeIf { rule.polarity != DraftScorePolarity.NONE }.orEmpty(),
                interpretedScore = interpreted, meaning = rule.meaning, metric = rule.metric,
                contextTags = tags.contextTags, questionTags = tags, choiceTags = selectedChoiceTags,
                safetyConcern = selectedOptions.any { it.safetyConcern }
            )
        }
        val grouped = evidence.groupBy { Triple(it.domain, it.meaning, it.metric) }
        val domains = grouped.map { (key, items) ->
            val scored = items.mapNotNull { it.interpretedScore }
            val total = test.questions.count { q ->
                q.domain == key.first && ruleFor(test, q).meaning == key.second && ruleFor(test, q).metric == key.third
            }
            DraftDomainResult(
                domain = key.first, meaning = key.second, metric = key.third,
                meanScore = scored.takeIf { it.isNotEmpty() }?.average(),
                scoredCount = scored.size,
                answered = items.size, total = total,
                scoredCoverage = if (total == 0) 0.0 else scored.size.toDouble() / total,
                evidence = items
            )
        }.sortedWith(compareBy<DraftDomainResult>({ it.domain }, { it.meaning.name }, { it.metric.name }))
        val safety = evidence.filter { it.safetyConcern }
        val patterns = analyzePatterns(evidence)
        val crossDomain = analyzeCrossDomain(domains)
        val answered = test.questions.indices.count { isAnswered(test, test.questions[it], answers.getOrNull(it) ?: -1) }
        val coverage = if (test.questions.isEmpty()) 0.0 else answered.toDouble() / test.questions.size
        val context = selectedContext?.takeIf { it.isNotBlank() }
        val general = generalNarrative(test, domains, patterns, crossDomain, answered, coverage, safety, context)
        val professional = professionalNarrative(test, domains, patterns, crossDomain, answered, coverage, safety, context)
        return DraftAssessmentResult(
            route = test.route, title = test.title, answered = answered, total = test.questions.size,
            coverage = coverage, domains = domains, safetyFlags = safety, patternFindings = patterns,
            crossDomainFindings = crossDomain, selectedContext = context, generalText = general, professionalText = professional,
            disclaimer = "이 결과는 자체 제작 자기보고 문항의 탐색적 요약입니다. 표준화·타당도·신뢰도 검증을 마친 임상검사나 진단 결과가 아니며, 점수만으로 질환이나 성격 특성을 확정할 수 없습니다."
        )
    }

    private fun generalNarrative(
        test: DraftTest, domains: List<DraftDomainResult>, patterns: List<DraftPatternFinding>,
        crossDomain: List<DraftCrossDomainFinding>, answered: Int, coverage: Double,
        safety: List<DraftAnswerEvidence>, selectedContext: String?
    ): String = buildString {
        append("이번 결과를 함께 살펴볼게요. 전체 ${test.questions.size}개 문항 가운데 ${answered}개에 답해 주셨고, ${test.instructions} 동안의 경험을 바탕으로 정리했습니다.\n")
        append("${testOverview(test)}\n")
        selectedContext?.let { append("말씀해 주신 생활 맥락은 ${it}입니다. 이 배경도 결과를 이해할 때 함께 고려했어요.\n") }
        append("\n")
        val scored = domains.filter { it.meanScore != null }
        if (scored.isNotEmpty()) {
            append(scored.joinToString("\n\n") { domain ->
                "${domain.domain}에서는\n${friendlyScoreDescription(domain.meanScore!!, domain.meaning, domain.metric)} ${domainFocus(domain.domain)}"
            })
            append("\n\n각 영역은 서로 다른 경험을 살펴보기 때문에 하나의 점수로 합쳐 우열을 정하지 않았습니다. 어느 영역이 더 높다는 사실만으로 그 이유까지 알 수 있는 것은 아니에요.")
        } else if (domains.any { it.meaning == DraftSignalMeaning.CONTEXT_ONLY || it.meaning == DraftSignalMeaning.SAFETY_CHECK }) {
            append("이번 응답에는 점수로 바꾸지 않고 별도로 살펴봐야 하는 상황 정보가 포함되어 있어요. 이런 내용은 숫자로 단순화하지 않고 필요한 안내와 함께 다루겠습니다.")
        } else {
            append("현재는 경험의 경향을 설명할 만큼 점수화할 수 있는 응답이 충분하지 않아요. 판단하기 어렵거나 확신이 없는 응답을 억지로 해석하지 않았습니다.")
        }
        crossDomain.filter { it.state == DraftCrossDomainState.DIFFERENT_LEVEL }.forEach { finding ->
            append("\n\n${finding.firstDomain}과 ${finding.secondDomain}에서는 응답 양상이 서로 다르게 나타났어요. 두 경험이 각기 다른 상황에서 나타날 수 있다는 뜻으로 이해해 주세요. 어느 한쪽이 다른 쪽의 원인이라고 볼 근거는 아닙니다.")
        }
        patterns.filter { it.state == DraftPatternState.VARIABLE }.forEach { finding ->
            append("\n\n${finding.facetLabel}에서는 응답이 한 방향으로만 모이지 않았어요. 사람은 상황이나 상대, 피로도에 따라 다르게 반응할 수 있습니다. 이 차이를 모순으로 보기보다 어떤 때에 달라지는지 살펴보면 자신을 이해하는 데 도움이 됩니다.")
        }
        if (coverage < 0.8) append("\n\n아직 답하지 않은 문항이 있어 일부 내용은 충분히 살펴보지 못했어요. 지금 확인된 응답 범위 안에서만 조심스럽게 해석했습니다.")
        if (safety.isNotEmpty()) append("\n\n건강이나 안전과 관련해 따로 살펴볼 응답도 포함되어 있어요. 이런 어려움이 지금도 이어지거나 스스로 감당하기 버겁다면 혼자 견디기보다 의료·정신건강 전문가 또는 지역 지원기관에 도움을 요청해 주세요.")
        append("\n\n이 결과는 당신을 진단하거나 규정하기 위한 것이 아닙니다. 수면과 건강 상태, 스트레스, 주변 환경과 맡은 역할에 따라 경험은 달라질 수 있어요. 지금의 결과를 자신을 이해하는 하나의 출발점으로 활용해 주세요.")
    }

    private fun professionalNarrative(
        test: DraftTest, domains: List<DraftDomainResult>,
        patterns: List<DraftPatternFinding>, crossDomain: List<DraftCrossDomainFinding>,
        answered: Int, coverage: Double, safety: List<DraftAnswerEvidence>, selectedContext: String?
    ): String = buildString {
        append("먼저 이번 검사에서 살펴본 내용을 설명드릴게요. ${test.title}은 ${test.instructions} 동안의 경험을 바탕으로 ${testOverview(test)}\n")
        append("전체 ${test.questions.size}개 문항 중 ${answered}개에 답해 주셨습니다. ")
        selectedContext?.let { append("말씀해 주신 생활 맥락은 ${it}이며, 아래 해석에서도 이 배경을 함께 고려했습니다. ") }
        append("아래 내용은 응답을 종합해 이해하기 쉽게 풀어 쓴 것으로, 질문이나 선택한 답변을 그대로 보여주는 방식은 사용하지 않습니다.\n\n")

        if (patterns.isNotEmpty()) {
            append("응답에서 살펴볼 수 있는 차이\n")
            patterns.filter { it.state != DraftPatternState.INSUFFICIENT }.forEach { finding ->
                if (finding.state == DraftPatternState.VARIABLE) {
                    append("${finding.facetLabel}과 관련해서는 응답이 한결같은 방향으로 모이지 않았어요. 같은 주제라도 경험하는 상황에 따라 다르게 느낄 수 있다는 뜻일 수 있습니다. ")
                } else {
                    append("${finding.facetLabel}에서는 살펴본 응답들이 비교적 비슷한 방향을 보였어요. 다만 이것이 성격이 늘 일정하다거나 검사 자체의 신뢰도가 검증되었다는 뜻은 아닙니다. ")
                }
                append("\n")
            }
            if (patterns.all { it.state == DraftPatternState.INSUFFICIENT }) {
                append("비교할 수 있는 응답이 충분하지 않아 반복되는 양상을 설명하기는 어렵습니다.\n")
            }
            append("이 차이는 응답 안에서 관찰된 경향을 설명하기 위한 것이며, 심리검사의 통계적 신뢰도나 일관성을 판정하는 결과는 아닙니다.\n\n")
        }

        val meaningfulComparisons = crossDomain.filter { it.state == DraftCrossDomainState.DIFFERENT_LEVEL }
        if (meaningfulComparisons.isNotEmpty()) {
            append("서로 다른 생활 영역을 함께 볼 때\n")
            meaningfulComparisons.forEach { finding ->
                append("${finding.firstDomain}과 ${finding.secondDomain}은 응답 양상이 달랐어요. 이는 두 영역에서 경험하는 부담이나 편안함이 같지 않을 수 있음을 보여줍니다. 한 영역의 결과로 다른 영역의 원인을 설명할 수는 없으므로, 각각의 생활 장면을 나누어 살펴보는 편이 정확합니다.\n")
            }
            append("\n")
        }

        domains.forEach { domain ->
            append("${domain.domain}에서는\n")
            val mean = domain.meanScore
            if (mean != null) {
                append(friendlyScoreDescription(mean, domain.meaning, domain.metric) + " ")
                append(domainFocus(domain.domain))
                if (domain.scoredCount < domain.answered) {
                    append(" 일부 응답은 판단하기 어렵거나 점수로 바꾸기 어려워 해석에 포함하지 않았습니다.")
                }
                if (domain.scoredCount < 3) {
                    append(" 이 영역은 해석에 활용할 수 있는 응답이 적으므로, 현재 결과만으로 뚜렷한 경향을 말하기는 어렵습니다.")
                }
                val scores = domain.evidence.mapNotNull { it.interpretedScore }
                if (scores.size >= 2 && scores.maxOrNull()!! - scores.minOrNull()!! >= 2.0) {
                    append(" 다만 이 주제 안에서도 응답 차이가 보여요. 늘 같은 방식으로 경험한다고 보기보다 어떤 상황에서 달라지는지 함께 살펴보는 것이 좋겠습니다.")
                }
            } else if (domain.meaning == DraftSignalMeaning.CONTEXT_ONLY || domain.meaning == DraftSignalMeaning.SAFETY_CHECK) {
                append("이 내용은 점수로 환산하지 않고 상황을 이해하기 위한 정보로 다루었습니다. 숫자로 표현하지 않는 편이 더 적절한 응답입니다.")
            } else {
                append("판단하기 어렵거나 점수로 해석할 수 없는 응답이어서 이 영역의 경향을 설명하기에는 자료가 충분하지 않습니다.")
            }
            append("\n\n")
        }

        if (safety.isNotEmpty()) {
            append("따로 살펴볼 필요가 있는 내용\n")
            append("일부 응답은 일반적인 성향 점수와 분리해 안전·건강과 관련된 확인 정보로 다루었습니다. 개별 답변을 공개하거나 낙인을 붙이지 않습니다. 현재 자신이나 주변 사람의 안전이 걱정되거나 일상 유지가 어려울 정도라면, 혼자 해결하려 하지 말고 의료·정신건강 전문가 또는 지역 지원기관에 바로 도움을 요청해 주세요.\n\n")
        }
        if (coverage < 0.8) {
            append("이번 결과를 해석할 때 참고할 점\n")
            append("답하지 않은 문항이 있어 모든 영역을 충분히 확인하지 못했습니다. 현재 확인된 내용만 설명했으며, 비어 있는 응답을 임의로 추정하지 않았습니다.\n\n")
        }
        append("검사 해석의 한계\n")
        append("이 검사는 자체 제작 자기보고 문항으로, 표준화된 규준이나 진단 기준이 확립된 임상 도구가 아닙니다. 여기에 담긴 설명은 현재 응답을 이해하기 위한 참고 자료이며, 질환의 유무나 심각도를 판정하지 않습니다. 실제 어려움이 지속되거나 생활에 큰 영향을 준다면 전문가와 함께 구체적인 상황을 살펴보는 것이 좋습니다.")
    }

    private fun testOverview(test: DraftTest): String = when (test.route) {
        118 -> "기분과 흥미, 신체 리듬, 자기평가, 관계와 일상 기능에 보고된 변화를 함께 살펴봅니다."
        119 -> "걱정이 이어지는 양상, 신체적 긴장, 초조, 회피와 일상 영향을 구분해 살펴봅니다."
        120 -> "반복되는 생각과 행동이 어떤 주제에서 나타나며 시간·집중·일상에 어떤 부담을 주는지 살펴봅니다."
        121 -> "타인의 평가, 대화, 주목받는 상황, 회피와 신체 반응을 나누어 사회적 긴장의 양상을 살펴봅니다."
        122 -> "가까운 관계에서 확인을 원하는 마음과 정서적 거리를 선호하는 경향을 별개의 두 축으로 살펴봅니다."
        123 -> "자기 가치감, 자기 신뢰, 실수 후 자기 대우, 외부 평가의 영향을 구분해 자기존중의 기반을 살펴봅니다."
        124 -> "요구의 누적뿐 아니라 통제감, 활용 가능한 대처 자원, 일상 기능에 나타난 부담을 함께 살펴봅니다."
        125 -> "선택한 역할에서의 에너지 회복, 심리적 거리, 사고 부담, 정서 조절 경험을 나누어 살펴봅니다."
        126 -> "잠들기와 수면 유지, 리듬, 회복감, 낮 시간 기능을 구분해 수면 경험을 살펴봅니다."
        127 -> "음주 빈도와 양, 음주 동기, 조절 경험, 다음 날과 생활에 미친 영향을 구분해 살펴봅니다."
        128 -> "식사 리듬과 몸의 신호, 감정·환경 단서, 제한과 조절 경험을 함께 살펴봅니다."
        129 -> "갑작스러운 신체·감정 반응, 재발 걱정, 회피, 회복과 일상 영향을 나누어 살펴봅니다."
        130 -> "원치 않는 기억, 회피, 생각과 감정의 변화, 경계·각성 및 일상 영향을 구분해 살펴봅니다."
        131 -> "기분·에너지·수면 욕구와 생각·활동 속도, 선택의 변화, 지속 기간과 기능 영향을 함께 살펴봅니다."
        Theme2Routes.BPD_TEST -> "감정의 강도와 회복, 관계의 안정감, 자기 이미지, 충동 조절이라는 서로 다른 주제를 살펴봅니다."
        Theme2Routes.EMOTION_TEST -> "감정을 알아차리고 이름 붙이는 과정, 타인에게 표현하는 방식, 표현을 조절하는 방식을 구분합니다."
        Theme2Routes.EMPATHY_TEST -> "타인의 관점을 이해하는 과정, 정서적 공감, 공감 상황의 부담, 행동과 경계를 나누어 살펴봅니다."
        Theme2Routes.AUTISM_TEST -> "사회적 의사소통, 변화와 예측 가능성, 관심과 반복, 감각 경험 및 발달 맥락을 살펴봅니다."
        else -> "각 영역의 응답을 측정 주제와 기준 기간에 맞춰 종합합니다."
    }

    private fun domainFocus(domain: String): String = when {
        domain.contains("기분") || domain.contains("흥미") -> "정서적 활력과 평소 즐거움을 느끼는 경험에 관한 영역입니다."
        domain.contains("몸과 생활") || domain.contains("수면 리듬") || domain.contains("수면 유지") -> "신체 리듬과 휴식이 일상에서 어떻게 경험되는지 살펴보는 영역입니다."
        domain.contains("생각") || domain.contains("자기평가") || domain.contains("집중과 사고") -> "생각의 흐름과 자신을 평가하는 방식, 인지적 부담을 살펴보는 영역입니다."
        domain.contains("관계") || domain.contains("친밀감") || domain.contains("대화") -> "가까운 사람과 상호작용하거나 정서적 거리를 조절하는 경험을 살펴보는 영역입니다."
        domain.contains("일상 기능") || domain.contains("생활 영향") || domain.contains("회복") -> "해당 경험이 일상 활동과 회복 과정에 미치는 영향을 살펴보는 영역입니다."
        domain.contains("걱정") || domain.contains("긴장") || domain.contains("초조") -> "예상과 불확실성에 반응하는 생각·신체 긴장의 양상을 살펴보는 영역입니다."
        domain.contains("회피") || domain.contains("거리두기") -> "불편한 경험에서 거리를 두거나 참여를 줄이는 양상을 살펴보는 영역입니다."
        domain.contains("오염") || domain.contains("청결") || domain.contains("확인") || domain.contains("정돈") || domain.contains("침투") -> "반복되는 생각이나 확인·정돈 행동이 차지하는 부담을 살펴보는 영역입니다."
        domain.contains("평가") || domain.contains("시선") || domain.contains("발표") || domain.contains("주목") -> "타인의 평가나 주목이 예상되는 상황에서의 긴장과 참여 경험을 살펴보는 영역입니다."
        domain.contains("자기 수용") || domain.contains("가치감") || domain.contains("자기 신뢰") || domain.contains("유능감") || domain.contains("실수 후") || domain.contains("비교") -> "자신의 가치를 받아들이고 평가하는 방식과 자기 대우를 살펴보는 영역입니다."
        domain.contains("요구") || domain.contains("부담") || domain.contains("통제감") -> "요구의 크기와 예측 가능성, 상황을 조정할 수 있다고 느끼는 정도를 살펴보는 영역입니다."
        domain.contains("대처 자원") -> "도움 요청과 휴식, 회복에 활용할 수 있는 자원을 살펴보는 영역입니다."
        domain.contains("에너지") || domain.contains("소진") -> "에너지 소모와 휴식 후 회복되는 경험을 살펴보는 영역입니다."
        domain.contains("심리적 거리") || domain.contains("참여 저하") -> "맡은 역할에 관여하고 의미를 느끼는 정도의 변화를 살펴보는 영역입니다."
        domain.contains("음주") || domain.contains("조절 경험") -> "음주 양상과 스스로 조절하려는 경험을 살펴보는 영역입니다."
        domain.contains("식사") || domain.contains("섭식") || domain.contains("체형") -> "식사 행동과 몸의 신호, 음식·체형에 관한 생각을 살펴보는 영역입니다."
        domain.contains("공황") || domain.contains("신체감각") -> "갑작스러운 신체 감각과 그 의미를 받아들이는 경험을 살펴보는 영역입니다."
        domain.contains("기억") || domain.contains("재경험") || domain.contains("각성") -> "기억의 재경험과 경계 상태, 휴식하기 어려운 경험을 살펴보는 영역입니다."
        domain.contains("충동") || domain.contains("행동 조절") -> "행동하기 전 멈추고 결과를 고려하는 경험을 살펴보는 영역입니다."
        domain.contains("기분·에너지") || domain.contains("활동 속도") || domain.contains("지속·반복") -> "기분과 에너지 변화가 이어지는 기간 및 생활 영향에 관한 영역입니다."
        domain.contains("감정") || domain.contains("표현") -> "감정을 알아차리고 표현하거나 조절하는 과정을 살펴보는 영역입니다."
        domain.contains("공감") || domain.contains("관점") -> "타인의 관점과 감정에 반응하는 방식을 살펴보는 영역입니다."
        domain.contains("사회적 의사소통") -> "사회적 신호를 주고받고 상호작용하는 경험을 살펴보는 영역입니다."
        domain.contains("변화") || domain.contains("예측 가능성") -> "예상하지 못한 변화와 일과의 전환을 경험하는 방식을 살펴보는 영역입니다."
        domain.contains("관심") || domain.contains("반복") -> "관심을 유지하고 반복되는 방식이나 활동을 경험하는 양상을 살펴보는 영역입니다."
        domain.contains("감각") -> "감각 자극과 주변 환경에 반응하는 경험을 살펴보는 영역입니다."
        domain.contains("발달") -> "발달 시기와 현재 생활 맥락을 함께 확인해야 하는 영역입니다."
        else -> "이 영역은 ${domain}에 관한 응답 경향을 살펴봅니다."
    }

    private fun analyzePatterns(evidence: List<DraftAnswerEvidence>): List<DraftPatternFinding> =
        evidence.filter { it.interpretedScore != null }
            .groupBy { Triple(it.questionTags.facetId, it.meaning, it.metric) }
            .map { (key, items) ->
                val scores = items.mapNotNull { it.interpretedScore }
                val range = (scores.maxOrNull() ?: 0.0) - (scores.minOrNull() ?: 0.0)
                val state = when {
                    scores.size < 3 -> DraftPatternState.INSUFFICIENT
                    range >= 2.0 -> DraftPatternState.VARIABLE
                    else -> DraftPatternState.CONSISTENT
                }
                val lowEvidence = items.filter { (it.interpretedScore ?: 4.0) <= 1.0 }
                val highEvidence = items.filter { (it.interpretedScore ?: -1.0) >= 3.0 }
                val opposingIds = if (lowEvidence.isNotEmpty() && highEvidence.isNotEmpty()) {
                    (lowEvidence + highEvidence).map { it.questionId }.distinct()
                } else emptyList()
                DraftPatternFinding(
                    facetId = key.first,
                    facetLabel = items.first().questionTags.facetLabel,
                    meaning = key.second,
                    metric = key.third,
                    state = state,
                    evidenceCount = scores.size,
                    scoreRange = range.takeIf { scores.size >= 2 },
                    questionIds = items.map { it.questionId },
                    opposingQuestionIds = opposingIds
                )
            }
            .sortedWith(compareBy<DraftPatternFinding>({ it.facetLabel }, { it.meaning.name }, { it.metric.name }))

    private fun analyzeCrossDomain(domains: List<DraftDomainResult>): List<DraftCrossDomainFinding> {
        val comparable = domains.filter { it.meanScore != null && it.scoredCount >= 2 }
            .groupBy { it.meaning to it.metric }
        return comparable.values.flatMap { group ->
            val ordered = group.sortedBy { it.domain }
            buildList {
                for (firstIndex in 0 until ordered.size) {
                    for (secondIndex in firstIndex + 1 until ordered.size) {
                        val first = ordered[firstIndex]
                        val second = ordered[secondIndex]
                        val difference = kotlin.math.abs(first.meanScore!! - second.meanScore!!)
                        add(DraftCrossDomainFinding(
                            firstDomain = first.domain, secondDomain = second.domain,
                            meaning = first.meaning, metric = first.metric,
                            firstMean = first.meanScore, secondMean = second.meanScore,
                            difference = difference,
                            state = if (difference >= 1.5) DraftCrossDomainState.DIFFERENT_LEVEL else DraftCrossDomainState.SIMILAR_LEVEL,
                            firstEvidenceCount = first.scoredCount, secondEvidenceCount = second.scoredCount,
                            questionIds = first.evidence.map { it.questionId } + second.evidence.map { it.questionId }
                        ))
                    }
                }
            }
        }.sortedWith(compareBy<DraftCrossDomainFinding>({ it.firstDomain }, { it.secondDomain }))
    }

    private fun friendlyScoreDescription(
        score: Double, meaning: DraftSignalMeaning, metric: EvidenceMetric
    ): String {
        val band = when {
            score < 0.8 -> 0
            score < 1.6 -> 1
            score < 2.4 -> 2
            score < 3.2 -> 3
            else -> 4
        }
        val phrase = when (meaning) {
            DraftSignalMeaning.SYMPTOM_EXPERIENCE -> when (metric) {
                EvidenceMetric.FREQUENCY -> listOf("거의 나타나지 않는", "드물게 나타나는", "상황에 따라 나타나는", "비교적 자주 나타나는", "자주 나타나는")[band]
                EvidenceMetric.AGREEMENT -> listOf("동의 정도가 매우 낮은", "동의 정도가 낮은", "중간 정도인", "동의 정도가 비교적 높은", "동의 정도가 높은")[band]
                EvidenceMetric.IMPACT -> listOf("일상에 미치는 영향이 거의 없는", "영향이 적은", "영향이 상황에 따라 다른", "영향이 비교적 큰", "영향이 큰")[band]
                EvidenceMetric.DURATION -> listOf("지속 기간이 매우 짧은", "지속 기간이 짧은", "며칠 이어지는", "비교적 오래 이어지는", "오래 이어지는")[band]
                else -> listOf("거의 확인되지 않는", "드물게 확인되는", "상황에 따라 확인되는", "비교적 자주 확인되는", "자주 확인되는")[band]
            }
            DraftSignalMeaning.PERSONAL_RESOURCE -> when (metric) {
                EvidenceMetric.AGREEMENT -> listOf("자신의 대처 자원이나 기술을 활용할 수 있다고 느끼는 정도가 매우 낮은", "낮은", "중간 정도인", "비교적 높은", "높은")[band]
                else -> listOf("거의 활용되지 않는", "드물게 활용되는", "상황에 따라 활용되는", "비교적 자주 활용되는", "자주 활용되는")[band]
            }
            DraftSignalMeaning.PATTERN_ENDORSEMENT -> when (metric) {
                EvidenceMetric.FREQUENCY -> listOf("거의 나타나지 않는", "드물게 나타나는", "간헐적으로 나타나는", "반복해서 나타나는", "자주 나타나는")[band]
                EvidenceMetric.DURATION -> listOf("지속되지 않거나 매우 짧은", "하루 이내로 짧은", "2~3일 이어지는", "4~6일 이어지는", "일주일 이상 이어지는")[band]
                EvidenceMetric.IMPACT -> listOf("생활에 미치는 영향이 거의 없는", "영향이 적은", "일부 영향이 있는", "영향이 비교적 큰", "영향이 큰")[band]
                else -> listOf("동의 정도가 낮은", "동의 정도가 다소 낮은", "상황에 따라 달라지는", "동의 정도가 비교적 높은", "동의 정도가 높은")[band]
            }
            else -> "점수로 해석하지 않는"
        }
        return if (meaning == DraftSignalMeaning.PERSONAL_RESOURCE && metric == EvidenceMetric.AGREEMENT) {
            "이 영역에서는 $phrase 모습이 응답에서 나타났어요."
        } else {
            "이 영역과 관련된 경험은 $phrase 모습으로 응답에서 나타났어요."
        }
    }

    private fun scorePhrase(score: Double, meaning: DraftSignalMeaning, metric: EvidenceMetric): String {
        val band = when {
            score < 0.8 -> 0
            score < 1.6 -> 1
            score < 2.4 -> 2
            score < 3.2 -> 3
            else -> 4
        }
        val base = when (meaning) {
            DraftSignalMeaning.SYMPTOM_EXPERIENCE -> when (metric) {
                EvidenceMetric.FREQUENCY -> listOf("거의 보고되지 않은", "드물게 보고된", "상황에 따라 보고된", "비교적 자주 보고된", "자주 보고된")
                EvidenceMetric.AGREEMENT -> listOf("동의가 매우 낮은", "동의가 낮은", "중간 정도로 동의한", "동의가 비교적 높은", "동의가 높은")
                EvidenceMetric.IMPACT -> listOf("영향이 거의 없었던", "영향이 적었던", "영향이 상황에 따라 달랐던", "영향이 비교적 컸던", "영향이 매우 컸던")
                EvidenceMetric.EXPERIENCE_INTENSITY -> listOf("양·강도가 매우 낮은", "양·강도가 낮은", "양·강도가 중간 정도인", "양·강도가 비교적 높은", "양·강도가 높은")
                else -> listOf("거의 확인되지 않은", "드물게 확인된", "상황에 따라 확인된", "비교적 자주 확인된", "자주 확인된")
            }
            DraftSignalMeaning.PERSONAL_RESOURCE -> if (metric == EvidenceMetric.AGREEMENT) {
                listOf("자원·기술에 대한 동의가 매우 낮은", "자원·기술에 대한 동의가 낮은", "상황에 따라 동의가 달라지는", "자원·기술에 대한 동의가 비교적 높은", "자원·기술에 대한 동의가 높은")
            } else {
                listOf("거의 확인되지 않은", "드물게 활용된", "상황에 따라 활용된", "비교적 자주 활용된", "자주 활용된")
            }
            DraftSignalMeaning.PATTERN_ENDORSEMENT -> when (metric) {
                EvidenceMetric.FREQUENCY -> listOf("거의 보고되지 않은", "드물게 보고된", "간헐적으로 보고된", "반복해서 보고된", "여러 차례 보고된")
                EvidenceMetric.DURATION -> listOf("지속 시기가 없거나 매우 짧은", "하루 이내로 짧은", "2~3일 이어진", "4~6일 이어진", "일주일 이상 이어진")
                EvidenceMetric.IMPACT -> listOf("생활 영향이 거의 없었던", "생활 영향이 적었던", "생활 영향이 일부 있었던", "생활 영향이 비교적 컸던", "생활 영향이 매우 컸던")
                else -> listOf("동의가 낮은", "동의가 다소 낮은", "상황에 따라 달라지는", "동의가 비교적 높은", "동의가 높은")
            }
            else -> listOf("점수로 해석하지 않는", "점수로 해석하지 않는", "점수로 해석하지 않는", "점수로 해석하지 않는", "점수로 해석하지 않는")
        }
        return base[band]
    }

    private fun meaningNote(meaning: DraftSignalMeaning, metric: EvidenceMetric): String = when (meaning) {
        DraftSignalMeaning.SYMPTOM_EXPERIENCE -> if (metric == EvidenceMetric.AGREEMENT) {
            "높은 값은 해당 경험을 설명하는 문장에 더 동의했다는 뜻이며, 질환의 중증도나 진단을 뜻하지 않습니다. "
        } else {
            "높은 값은 해당 경험을 더 자주 또는 더 크게 보고했다는 뜻이며, 질환의 중증도나 진단을 뜻하지 않습니다. "
        }
        DraftSignalMeaning.PERSONAL_RESOURCE -> if (metric == EvidenceMetric.AGREEMENT) {
            "높은 값은 해당 자원이나 기술을 활용한다는 진술에 더 동의했다는 뜻이며, 개인의 우열을 의미하지 않습니다. "
        } else {
            "높은 값은 해당 자원이나 기술을 더 자주 활용한다고 보고했다는 뜻이며, 개인의 우열을 의미하지 않습니다. "
        }
        DraftSignalMeaning.PATTERN_ENDORSEMENT -> if (metric == EvidenceMetric.AGREEMENT) {
            "높은 값은 해당 경험이나 패턴에 더 동의했다는 뜻이며, 문제나 장애의 정도를 의미하지 않습니다. "
        } else {
            "높은 값은 해당 변화의 빈도·지속 기간·생활 영향이 더 컸다고 보고했다는 뜻이며, 진단을 의미하지 않습니다. "
        }
        else -> "이 응답은 점수나 유형 판정에 사용하지 않습니다. "
    }

    private fun metricLabel(metric: EvidenceMetric): String = when (metric) {
        EvidenceMetric.FREQUENCY -> "경험 빈도"
        EvidenceMetric.AGREEMENT -> "동의 정도"
        EvidenceMetric.IMPACT -> "불편·생활 영향"
        EvidenceMetric.DURATION -> "지속 기간"
        EvidenceMetric.EXPERIENCE_INTENSITY -> "경험 강도"
        EvidenceMetric.DIRECTIONAL_PREFERENCE -> "선호 방향"
        EvidenceMetric.ENDORSED_BEHAVIOR -> "행동·경험 신호"
    }

    private fun contextLabel(tag: String): String? = when (tag) {
        "interpersonal" -> "대인관계"
        "daily_function" -> "일상 기능"
        "body_or_sensory" -> "신체·감각"
        "developmental_history" -> "발달 시기"
        "situational_context" -> "상황 맥락"
        "general_experience" -> "일반 경험"
        else -> null
    }
}
