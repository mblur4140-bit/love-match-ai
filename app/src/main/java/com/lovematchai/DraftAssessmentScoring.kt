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
        val professional = professionalNarrative(test, domains, evidence, patterns, crossDomain, answered, coverage, safety, context)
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
        append("이번 검사에서는 총 ${test.questions.size}개 문항 중 ${answered}개에 응답했습니다. 기준 기간은 ${test.instructions}입니다. ")
        append("응답 범위는 ${(coverage * 100).toInt()}%이며, 결과는 선택한 기간과 상황을 바탕으로 한 자기이해 자료입니다.\n")
        selectedContext?.let { append("선택한 관계·생활 맥락: ${it}.\n") }
        append("\n")
        val scored = domains.filter { it.meanScore != null }
        if (scored.isNotEmpty()) {
            append(scored.joinToString(" ") { domain ->
                "${domain.domain}(${metricLabel(domain.metric)})에서는 점수화 가능한 ${domain.scoredCount}개 응답에서 ${scorePhrase(domain.meanScore!!, domain.meaning, domain.metric)} 응답이 확인되었습니다."
            })
            append(" 각 영역은 질문의 성격과 측정 방식이 다르므로 서로 다른 지표를 하나의 총점으로 합산하거나 순위로 비교하지 않았습니다.")
        } else if (domains.any { it.meaning == DraftSignalMeaning.CONTEXT_ONLY || it.meaning == DraftSignalMeaning.SAFETY_CHECK }) {
            append("이번 응답에는 점수로 합산하지 않는 상황·맥락 또는 안전 확인 정보가 포함되어 있습니다. 해당 내용은 아래 전문 리포트에서 점수와 분리해 확인할 수 있습니다.")
        } else {
            append("점수로 해석할 수 있는 응답이 충분하지 않습니다. 판단하기 어렵거나 불확실하다고 선택한 항목은 점수에서 제외했으며, 결과를 성향이나 상태로 단정하지 않습니다.")
        }
        crossDomain.filter { it.state == DraftCrossDomainState.DIFFERENT_LEVEL }.forEach { finding ->
            append("\n\n${finding.firstDomain}과 ${finding.secondDomain} 영역의 응답 수준에 차이가 함께 나타났습니다. 두 영역은 서로 다른 경험을 측정하므로 한 영역의 결과로 다른 영역을 설명하거나 원인으로 단정하지 않습니다.")
        }
        patterns.filter { it.state == DraftPatternState.VARIABLE }.forEach { finding ->
            append("\n\n${finding.facetLabel} 영역에서는 응답 간 차이가 함께 나타났습니다. 한 가지 성향으로 단정하기보다 문항별 상황과 경험을 나누어 살펴볼 필요가 있습니다.")
            if (finding.opposingQuestionIds.isNotEmpty()) append(" 일부 문항에서는 서로 다른 수준의 응답이 함께 확인되어, 상황에 따른 차이인지 추가로 살펴볼 필요가 있습니다.")
        }
        if (coverage < 0.8) append("\n\n응답하지 않은 문항이 있어 해석 범위가 제한됩니다. 현재 결과는 완료된 문항의 내용만 반영합니다.")
        if (safety.isNotEmpty()) append("\n\n일부 응답은 일반 점수와 분리해 안전 확인 항목으로 표시했습니다. 해당 내용이 현재도 이어지거나 걱정된다면 의료·정신건강 전문가와 상의하는 것이 좋습니다.")
        append("\n\n이 검사는 진단이나 위험도 판정이 아닙니다. 최근의 수면, 건강 상태, 스트레스, 환경과 역할에 따라서도 응답은 달라질 수 있습니다.")
    }

    private fun professionalNarrative(
        test: DraftTest, domains: List<DraftDomainResult>, evidence: List<DraftAnswerEvidence>,
        patterns: List<DraftPatternFinding>, crossDomain: List<DraftCrossDomainFinding>,
        answered: Int, coverage: Double, safety: List<DraftAnswerEvidence>, selectedContext: String?
    ): String = buildString {
        append("${test.title} — 응답 근거와 영역별 해석\n")
        append("응답 기준 기간: ${test.instructions}\n")
        append("응답 ${answered}/${test.questions.size}개 · 응답 범위 ${(coverage * 100).toInt()}%\n")
        selectedContext?.let { append("선택한 관계·생활 맥락: ${it}\n") }
        append("\n")
        append("해석 원칙: 문항의 주제, 응답 선택, 측정 방식과 상황 태그를 함께 읽습니다. 서로 다른 측정 방식의 점수는 하나로 합산하지 않으며, 상황 정보와 안전 확인 항목은 별도 근거로 취급합니다.\n\n")
        if (patterns.isNotEmpty()) {
            append("응답 패턴의 일관성 검토\n")
            patterns.forEach { finding ->
                val summary = when (finding.state) {
                    DraftPatternState.CONSISTENT -> "비교 가능한 응답 ${finding.evidenceCount}개에서 점수 차이가 크지 않았습니다."
                    DraftPatternState.VARIABLE -> "비교 가능한 응답 ${finding.evidenceCount}개 사이에 최대 ${String.format(Locale.US, "%.1f", finding.scoreRange ?: 0.0)}점 차이가 나타났습니다. 동일 영역 안에서도 경험이 달라질 수 있어 단일한 특성으로 단정하지 않습니다."
                    DraftPatternState.INSUFFICIENT -> "비교 가능한 응답이 ${finding.evidenceCount}개로 적어 반복 패턴을 판단하기 어렵습니다."
                }
                val opposing = if (finding.opposingQuestionIds.isNotEmpty()) " 낮은 수준과 높은 수준의 응답이 함께 확인된 문항은 ${finding.opposingQuestionIds.joinToString(", ")}이며, 이를 불성실 응답이나 거짓 응답으로 판단하지 않고 상황·맥락 차이 가능성으로 남겨 둡니다." else ""
                append("${finding.facetLabel} (${metricLabel(finding.metric)}): $summary$opposing 근거 문항 ${finding.questionIds.joinToString(", ")}\n")
            }
            append("이 패턴 검토는 응답 내부의 차이를 설명하기 위한 탐색적 요약이며, 통계적으로 검증된 일관성·신뢰도 지표가 아닙니다.\n\n")
        }
        if (crossDomain.isNotEmpty()) {
            append("영역 간 응답 수준 비교\n")
            crossDomain.forEach { finding ->
                val comparison = if (finding.state == DraftCrossDomainState.DIFFERENT_LEVEL) "두 영역의 평균 신호 차이는 ${String.format(Locale.US, "%.2f", finding.difference)}점입니다." else "두 영역의 평균 신호 차이가 크지 않았습니다."
                append("${finding.firstDomain} (${String.format(Locale.US, "%.2f", finding.firstMean)}) ↔ ${finding.secondDomain} (${String.format(Locale.US, "%.2f", finding.secondMean)}): $comparison 근거 문항 ${finding.questionIds.joinToString(", ")}\n")
            }
            append("이 비교는 동일한 응답 지표를 사용하는 영역의 기술적 대조입니다. 영역 간 인과관계, 심리적 연결 또는 임상적 의미를 입증하지 않습니다.\n\n")
        }
        domains.forEach { domain ->
            append("${domain.domain} — ${metricLabel(domain.metric)}\n")
            val mean = domain.meanScore
            if (mean != null) {
                append("이 영역에서 점수화 가능한 ${domain.scoredCount}개 응답의 평균 신호는 ${String.format(Locale.US, "%.2f", mean)}/4이며, ${scorePhrase(mean, domain.meaning, domain.metric)} 응답으로 요약됩니다. ")
                if (domain.scoredCount < domain.answered) append("판단이 어렵거나 점수에 해당하지 않는 선택은 평균에서 제외했습니다. ")
                append(meaningNote(domain.meaning, domain.metric))
                append(" 전체 해당 영역 문항 ${domain.total}개 중 ${domain.scoredCount}개 응답이 점수에 반영되어, 점수 자료 범위는 ${(domain.scoredCoverage * 100).toInt()}%입니다. 이는 검사 신뢰도나 정확도 점수가 아닙니다. ")
                if (domain.scoredCount < 3) append("점수 근거가 적어 이 영역의 해석은 제한적으로 다뤄야 합니다. ")
                val scores = domain.evidence.mapNotNull { it.interpretedScore }
                if (scores.size >= 2 && scores.maxOrNull()!! - scores.minOrNull()!! >= 2.0) {
                    append("다만 같은 영역 안에서도 문항별 응답 차이가 보여, 이 주제를 한 가지 방식으로만 설명하기는 어렵습니다. ")
                }
            } else if (domain.meaning == DraftSignalMeaning.CONTEXT_ONLY || domain.meaning == DraftSignalMeaning.SAFETY_CHECK) {
                append("이 항목은 점수 합산 대상이 아닌 맥락 또는 안전 확인 응답입니다. ")
            } else {
                append("선택한 응답은 판단하기 어려움 등 점수 산출이 가능한 값이 아니어서 평균에서 제외했습니다. ")
            }
            val context = domain.evidence.flatMap { it.contextTags }.toSet()
            val labels = context.mapNotNull(::contextLabel).distinct()
            if (labels.isNotEmpty()) append("문항 맥락에는 ${labels.joinToString("·")}이 포함됩니다. ")
            domain.evidence.forEach { item ->
                append("\n근거 ${item.questionId}: ${item.prompt}\n")
                append("질문 태그: ${item.questionTags.facetLabel} · ${AssessmentEvidenceTagger.polarityLabel(item.questionTags.polarity)} · 기준 기간 ${item.questionTags.timeframe}\n")
                append("선택 응답: ")
                append(item.selectedTexts.zip(item.choiceTags).joinToString(" / ") { (answer, tag) ->
                    "${answer} [${AssessmentEvidenceTagger.signalDirectionLabel(tag.signalDirection)}; ${tag.interpretationNote}]"
                })
                if (item.safetyConcern) append(" · 별도 안전 확인")
                append("\n")
            }
            append("\n")
        }
        if (safety.isNotEmpty()) {
            append("별도 안전 확인\n")
            safety.forEach { item -> append("${item.questionId}: 선택한 응답은 일반 점수에 포함하지 않았습니다.\n") }
            append("이 항목은 낙인이나 자동 진단을 위한 것이 아닙니다. 현재 안전이나 건강에 영향을 주고 있다면 혼자 감당하지 말고 적절한 전문가 또는 지역 지원기관과 상의해 주세요.\n\n")
        }
        if (coverage < 0.8) append("자료의 한계\n응답하지 않은 문항이 전체의 20%를 넘어 결과 해석의 범위가 제한됩니다. 추가 응답을 강요하지 않으며, 현재 자료만으로 결론을 확대하지 않습니다.\n\n")
        append("검사 해석의 한계\n자체 제작 문항이며 표준화된 규준, 진단 절단점, 임상적 민감도·특이도 또는 검사-재검사 신뢰도가 확립되지 않았습니다. 영역 평균은 응답 패턴을 정리하기 위한 내부 요약값일 뿐 임상 점수나 다른 사람과의 비교값이 아닙니다.")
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
