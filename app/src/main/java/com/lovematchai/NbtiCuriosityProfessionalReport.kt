// App page: 테스트검사 (137)
package com.lovematchai

import kotlin.math.abs
import kotlin.math.roundToInt

/** Independent, read-only trial. Measures preferences, not clinical scores or type probabilities. */
internal object NbtiCuriosityProfessionalReport {
    internal data class Item(val questionId: String?, val paragraphs: List<String>,
        val references: List<TrialQuestionReference> = emptyList()) {
        val body: String get() = paragraphs.joinToString("\n\n")
    }
    private data class Axis(
        val key: String, val positive: Char, val negative: Char, val positiveName: String,
        val negativeName: String, val mean: Double
    ) {
        val letter: Char get() = when { mean > 0.25 -> positive; mean < -0.25 -> negative; else -> '?' }
        val positivePercent: Int get() = ((mean + 2.0) / 4.0 * 100).roundToInt()
        val negativePercent: Int get() = 100 - positivePercent
        val label: String get() = "$positiveName($positive) ${positivePercent}%, $negativeName($negative) ${negativePercent}%"
        val leadingLabel: String get() = if (mean >= 0) "$positiveName($positive) ${positivePercent}%" else "$negativeName($negative) ${negativePercent}%"
        val strength: Double get() = abs(mean)
        fun choice(pos: String, neg: String, balanced: String): String = when (letter) {
            positive -> pos
            negative -> neg
            else -> balanced
        }
    }

    private val definitions = listOf(
        listOf("EI", "E", "I", "외향", "내향"),
        listOf("SN", "S", "N", "감각", "직관"),
        listOf("TF", "T", "F", "사고", "감정"),
        listOf("JP", "J", "P", "판단", "인식")
    )
    private val names = mapOf(
        "ISTJ" to "차분한 책임가", "ISFJ" to "친절한 관찰자",
        "INFJ" to "깊이 보는 조언자", "INTJ" to "전략적인 설계자",
        "ISTP" to "침착한 해결사", "ISFP" to "섬세한 감성가",
        "INFP" to "따뜻한 이상가", "INTP" to "호기심 많은 분석가",
        "ESTP" to "대담한 실행가", "ESFP" to "활기찬 표현가",
        "ENFP" to "자유로운 영감가", "ENTP" to "재치 있는 발상가",
        "ESTJ" to "체계적인 추진가", "ESFJ" to "다정한 조율자",
        "ENFJ" to "사람을 잇는 조력자", "ENTJ" to "비전을 이끄는 전략가"
    )
    private val socialIds = listOf(1, 4, 8, 9, 12, 15, 18, 19)
    private val privateIds = listOf(3, 13, 16, 17, 20)
    private val interactionIds = listOf(41, 43, 49, 51, 55)
    private val preparationIds = listOf(61, 65, 67, 68, 70, 72, 74, 75, 79)
    private val changeIds = listOf(62, 63, 64, 69, 73, 76, 77, 78, 80)
    private fun id(number: Int) = "NBTI-${number.toString().padStart(2, '0')}"

    /**
     * A [null] result means that the original current-bank answers cannot be verified.
     * It is not safe to recover them from prose, an old rounded average or fictional goals.
     */
    fun generate(
        report: ArchivedAssessmentReport,
        lifeAnswers: Map<String, Int?> = emptyMap()
    ): List<Item>? {
        if (report.route != 114 || report.preview || report.sample) return null
        val bank = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        if (report.answered != bank.size || report.total != bank.size ||
            report.answerEvidence.size != bank.size) return null
        val byId = report.answerEvidence.associateBy { it.questionId }
        if (byId.size != bank.size || byId.keys != bank.map { it.id }.toSet()) return null
        val scores = linkedMapOf<String, Double>()
        for (question in bank) {
            val e = byId[question.id] ?: return null
            val value = e.interpretedScore ?: return null
            if (e.metric != EvidenceMetric.DIRECTIONAL_PREFERENCE.name || e.meaning != "PREFERENCE" ||
                e.prompt != question.prompt || e.selectedScores != listOf(value) ||
                e.selectedTexts.size != 1 || !value.isFinite() ||
                question.choices.none { it.signal.toDouble() == value && it.text == e.selectedTexts.single() }
            ) return null
            scores[question.id] = value
        }
        return fromVerifiedSignals(scores, bank.associate { it.id to it.domain }, lifeAnswers)
    }

    /** Kept independently testable without touching local encrypted storage. */
    internal fun fromVerifiedSignals(
        scores: Map<String, Double>,
        domains: Map<String, String>,
        lifeAnswers: Map<String, Int?> = emptyMap()
    ): List<Item>? {
        if (scores.keys != domains.keys || scores.values.any { !it.isFinite() || it !in -2.0..2.0 }) return null
        val axes = definitions.map { d ->
            val values = scores.filterKeys { domains[it] == d[0] }.values
            if (values.size < 3) return null
            Axis(d[0], d[1].single(), d[2].single(), d[3], d[4], values.average())
        }
        fun context(ids: List<Int>, axis: Axis): Axis? {
            val idsForAxis = ids.map(::id).filter { domains[it] == axis.key }
            val values = idsForAxis.mapNotNull { scores[it] }
            if (values.size < 3 || values.size != ids.size) return null
            return axis.copy(mean = values.average())
        }
        val (ei, sn, tf, jp) = axes
        val social = context(socialIds, ei) ?: return null
        val personal = context(privateIds, ei) ?: return null
        val interaction = context(interactionIds, tf) ?: return null
        val preparation = context(preparationIds, jp) ?: return null
        val change = context(changeIds, jp) ?: return null
        val code = axes.joinToString("") { it.letter.toString() }
        val ranked = axes.sortedByDescending { it.strength }
        val strongest = ranked.first()
        val equalStrength = abs(ranked.first().strength - ranked.last().strength) < 1e-8
        val strongestAxes = axes.filter { abs(it.strength - strongest.strength) < 1e-8 }
        val weakest = ranked.last()
        val weak = axes.filter { abs(it.strength - weakest.strength) < 1e-8 }
        val balance = axes.count { it.letter == '?' }
        val displayType = names[code]
        val typeLead = if (displayType != null) "당신의 대표 유형은 $code, $displayType 유형입니다." else
            "현재 가장 잘 설명되는 성향 조합은 ${code}입니다. ?는 선호가 중앙에 가까워 유형을 한쪽으로 정하기 어려운 축입니다."
        val leading = axes.joinToString(" · ") { if (it.letter == '?') it.label else it.leadingLabel }
        val energy = ei.choice("사람들과 이야기를 나누며 생각이 선명해집니다.", "혼자 생각할 시간이 있어야 마음의 힘이 돌아옵니다.", "함께 이야기하는 시간과 혼자 정리하는 시간을 모두 활용합니다.")
        val perception = sn.choice("직접 보고 확인한 사실을 발판으로 삼는 편입니다.", "눈앞의 사실에서 가능성과 숨은 연결을 발견하는 편입니다.", "구체적인 사실과 새로운 가능성을 상황에 따라 오갑니다.")
        val schedule = jp.choice("계획을 세워야 마음이 편해지는 편입니다.", "가능성을 열어 두고 조정할 때 편안합니다.", "계획과 즉흥적인 조정 사이에서 어느 한쪽이 고정되지 않습니다.")
        val axisTip = if (equalStrength) "각 축에서 자신에게 편한 조건을 찾아 보세요." else strongest.choice(
            when (strongest.key) {
                "EI" -> "대화로 생각을 키우는 힘을 활용해 보세요."
                "SN" -> "구체적 사실을 정리하는 힘을 활용해 보세요."
                "TF" -> "논리적으로 기준을 세우는 힘을 활용해 보세요."
                else -> "일의 순서를 정리하는 힘을 활용해 보세요."
            },
            when (strongest.key) {
                "EI" -> "혼자 몰입하는 시간을 확보해 보세요."
                "SN" -> "새로운 연결을 찾는 힘을 활용해 보세요."
                "TF" -> "상대에게 미치는 영향을 살피는 힘을 활용해 보세요."
                else -> "변화에 맞춰 선택을 조정하는 힘을 활용해 보세요."
            },
            "어떤 상황에서 어느 쪽이 편한지 비교해 보세요."
        )
        fun flip(index: Int, replacement: Char): String =
            code.toCharArray().apply { this[index] = replacement }.concatToString()
        // Q2: candidates are a comparison of measured axis preferences, not type probabilities.
        // A displayed gap of at most 25 percentage points is an editorial distinction for this
        // trial narrative only; it is not a validated threshold for predicting a retest.
        fun gap(axis: Axis): Int = abs(axis.positivePercent - axis.negativePercent)
        fun common(excluded: List<Axis>): String = axes.filter { it !in excluded && it.letter != '?' }
            .joinToString(" · ") { it.leadingLabel }
        fun alternate(axis: Axis): String = flip(axes.indexOf(axis),
            if (axis.letter == axis.positive) axis.negative else axis.positive)
        fun scene(axis: Axis): String = when (axis.key) {
            "EI" -> "익숙한 동료와 아이디어를 나누는 회의에서는 대화로 생각을 정리하고, 낯선 자리나 피곤한 날에는 혼자 충분히 정리한 뒤 의견을 내는 쪽이 편할 수 있습니다. 이처럼 에너지를 쓰고 회복하는 환경에 따라 E와 I의 응답이 달라질 수 있습니다."
            "SN" -> "정확한 처리가 필요한 업무에서는 실제 자료와 경험을 먼저 확인하지만, 새 프로젝트를 구상할 때는 아이디어의 연결과 앞으로의 가능성에 더 관심이 갈 수 있습니다. 무엇을 해결해야 하는 상황인지에 따라 S와 N의 응답이 달라질 수 있습니다."
            "TF" -> "공동 업무의 분담이나 판단에서는 일관된 기준과 결과를 먼저 살피지만, 가까운 사람과 의견이 엇갈릴 때는 상대의 사정과 관계에 미칠 영향을 더 중요하게 여길 수도 있습니다. 결정의 대상과 관계가 달라질 때 T와 F의 응답도 달라질 수 있습니다."
            else -> "마감이 있는 업무나 중요한 약속에서는 일정을 미리 잡고 움직이지만, 쉬는 날의 나들이에서는 선택을 열어 두고 현장에서 조정하는 쪽이 편할 수 있습니다. 정해진 책임이 있는 상황과 자유롭게 움직이는 상황에서 J와 P의 응답이 달라질 수 있습니다."
        }
        fun difference(axis: Axis): String = when (axis.key) {
            "EI" -> "차이는 생각을 정리하고 에너지를 얻는 방식입니다. E는 상호작용을, I는 혼자 정리하는 시간을 더 선호하는 방향입니다."
            "SN" -> "차이는 정보를 받아들이는 방식입니다. S는 확인할 수 있는 사실과 경험을, N은 연결과 가능성을 더 선호하는 방향입니다."
            "TF" -> "차이는 결정을 내릴 때 무엇을 먼저 고려하느냐입니다. T는 일관된 기준을, F는 가치와 사람에게 미치는 영향을 더 중시하는 방향입니다."
            else -> "차이는 일정을 다루는 방식입니다. J는 미리 정하고 진행하는 것을, P는 선택지를 열어 두고 조정하는 것을 더 선호하는 방향입니다."
        }
        val central = axes.filter { it.letter == '?' }
        val compared = if (central.isNotEmpty()) central else weak
        val candidateLead = when {
            balance == 0 && weak.size == 1 -> {
                val other = alternate(weakest)
                "$code 유형이 현재 대표이고, 다음으로 가까운 비교 후보는 ${other}입니다. 두 유형의 공통 성향은 ${common(listOf(weakest))}입니다. 달라지는 축은 ${weakest.label}(차이 ${gap(weakest)}%p)로 네 축 중 선호 차이가 가장 작습니다. ${difference(weakest)}"
            }
            balance == 1 -> {
                val a = central.single()
                val i = axes.indexOf(a)
                "가장 가까운 후보는 ${flip(i, a.positive)}와 ${flip(i, a.negative)}입니다. 두 유형의 공통 성향은 ${common(listOf(a))}입니다. ${a.label}(차이 ${gap(a)}%p)로 이 축은 중앙 범위에 있어 어느 쪽을 대표로 확정하기 어렵습니다. ${difference(a)}"
            }
            balance > 1 -> {
                val shared = common(central)
                val fixed = if (shared.isNotEmpty()) "비교적 뚜렷한 공통 성향은 ${shared}입니다." else "네 축 모두 중앙 범위에 있습니다."
                "$code 조합에는 중앙에 가까운 축이 ${balance}개 있어 두 유형만 골라낼 근거가 충분하지 않습니다. $fixed ${central.joinToString(" · ") { "${it.label}(차이 ${gap(it)}%p)" }}."
            }
            else -> "$code 유형이 현재 대표입니다. 다음으로 가까운 비교 후보는 ${weak.joinToString(" · ") { alternate(it) }}입니다. ${weak.joinToString(" · ") { "${it.label}(차이 ${gap(it)}%p)" }}의 선호 강도가 같아 두 번째 후보를 하나로 정할 근거가 없습니다. ${common(weak).let { if (it.isNotEmpty()) "모든 후보가 공유하는 성향은 ${it}입니다." else "후보별로 대표 유형과 나머지 세 글자를 공유합니다." }}"
        }
        val candidateScene = if (compared.size == 1) scene(compared.single()) else
            "예를 들어 " + compared.take(2).joinToString(" ") { scene(it) }
        val candidateInsight = when {
            balance > 0 || compared.all { gap(it) <= 25 } ->
                "현재는 양쪽 선호의 차이가 작아, 같은 경향을 가진 사람이라도 상황에 대한 응답이 달라지면 유형의 글자가 바뀔 수 있습니다."
            else ->
                "다음으로 가까운 후보가 있더라도 현재 선호 차이는 상당합니다. 환경에 따라 다른 모습을 보일 수 있지만, 이번 점수만으로 유형이 쉽게 바뀐다고 말할 수는 없습니다."
        }
        val socialLine = social.choice("사람들 앞에서 먼저 말을 꺼내거나 함께 의견을 키우는 모습이 드러날 수 있습니다.",
            "사람들 앞에서 먼저 관찰하고 생각을 정리하는 차분한 모습으로 비칠 수 있습니다.",
            "관계에 따라 말을 이끌기도 하고 상대의 이야기를 들으며 기다릴 수도 있습니다.")
        val interpersonalLine = interaction.choice("상대와 의견이 다를 때도 문제의 핵심과 해결 기준을 분명히 하려는 모습입니다.",
            "가까운 사람과의 갈등에서 상대의 사정과 감정을 고려하는 모습입니다.",
            "대인 판단에서 명확한 기준과 상대의 사정을 함께 고려하는 모습입니다.")
        val eiDifference = social.mean - personal.mean
        val eiContrast = when {
            eiDifference >= 0.5 -> "사람을 만나는 상황에서는 외향적 선택이 더 많이 나타나고 혼자 쉬는 상황에서는 내향 쪽으로 이동합니다."
            eiDifference <= -0.5 -> "사회적인 자리에서는 내향적 선택이 더 많고 개인 시간 관련 선택에서는 상대적으로 외향 쪽으로 이동합니다."
            else -> "사회적인 장면과 개인 시간의 선택 방향 사이에 큰 간격은 없습니다. 생활 속 다른 모습이 있어도 전체적인 선호는 비슷한 편입니다. 친구들과 시간을 보낸 뒤 혼자 쉬는 주말처럼, 사람을 만나는 선택과 혼자 있을 때의 편안함을 함께 떠올려 보면 됩니다."
        }
        val jpDifference = preparation.mean - change.mean
        val jpContrast = when {
            jpDifference >= 0.5 -> "준비해야 하는 일에서는 계획을 선호하지만 변수가 많은 상황에서는 선택을 더 열어 두는 경향이 나타납니다."
            jpDifference <= -0.5 -> "준비할 때는 비교적 유연하고 변수가 생기는 상황에서는 오히려 순서를 정리하는 방향으로 이동합니다."
            else -> "준비할 때와 변수가 생겼을 때 일정에 대한 선호에 큰 차이는 없습니다. 상황별 예외가 있어도 큰 방향이 비슷합니다. 가령 여행 계획을 세우는 방식과 당일 비가 와서 다른 장소를 찾는 방식이 서로 크게 어긋나지 않을 수 있습니다."
        }
        // Question 5: distinguish the actual JP answer wording. The -2 choice waits for
        // more information; it must not be mistaken for action-first simply because it is P.
        val decisionIds = listOf(61, 65, 66, 69, 70, 74, 78)
        val decisions = decisionIds.map { number ->
            val key = id(number)
            if (domains[key] != "JP") return null
            scores[key] ?: return null
        }
        val planFirst = decisions.count { it > 0.0 }
        val adjustWhileDoing = decisions.count { it < 0.0 && it > -1.5 }
        val waitForInformation = decisions.count { it <= -1.5 }
        val situational = decisions.size - planFirst - adjustWhileDoing - waitForInformation
        val decisionEvidence = "준비·결정 7개 장면에서 미리 순서 정하기 ${planFirst}개 · 진행 중 조정 ${adjustWhileDoing}개 · 추가 정보 기다리기 ${waitForInformation}개 · 상황별 선택 ${situational}개입니다."
        val q5Lead: String
        val q5Scene: String
        val q5Insight: String
        when {
            planFirst >= 4 -> {
                q5Lead = "당신은 일을 시작하기 전에 목표와 순서를 정하는 쪽에 더 가깝습니다."
                q5Scene = "새로운 과제를 맡았을 때 무엇부터 해야 할지 미리 정해 두면 다음 행동을 결정하기가 수월할 수 있습니다. 여행의 출발지와 목적지를 먼저 정하는 것처럼, 큰 줄기를 잡고 움직이는 방식입니다."
                q5Insight = "생각이 먼저 정리되는 준비 선호가 확인되지만, 실제 행동 속도나 오래 고민하는 정도까지 측정한 것은 아닙니다. 사전 숙고와 작은 시도에 대한 생활 응답이 있으면 그 차이를 더 분명하게 설명할 수 있습니다."
            }
            adjustWhileDoing >= 4 -> {
                q5Lead = "당신은 큰 방향을 잡은 뒤 진행하면서 세부 방법을 조정하는 쪽에 더 가깝습니다."
                q5Scene = "새로운 과제를 앞두고 모든 절차를 미리 정하기보다 진행하는 과정에서 필요한 부분을 찾아 바꾸는 방식입니다. 처음부터 완성된 지도보다 길을 따라가며 채워 넣는 지도에 가깝습니다."
                q5Insight = "이런 선택은 실행 과정에서 판단을 보완하는 선호입니다. 실제 행동 속도나 충동성을 뜻하지 않으며, 되돌릴 수 있는 작은 시도를 얼마나 자주 하는지는 별도의 생활 응답으로 구별할 수 있습니다."
            }
            waitForInformation >= 4 -> {
                q5Lead = "당신은 결정을 서두르기보다 필요한 정보가 더 들어올 때까지 선택지를 열어 두는 쪽에 가깝습니다."
                q5Scene = "물건을 비교하거나 새 과제를 맡았을 때 처음 보이는 방법을 곧바로 확정하기보다 다른 조건과 가능성을 살펴볼 수 있습니다. 유연하게 판단한다는 것이 반드시 먼저 행동한다는 의미는 아닙니다."
                q5Insight = "결론을 늦추는 선호와 실제 행동 속도는 다른 정보입니다. 사전 숙고와 작은 시도의 생활 응답을 더하면 어떤 일에서는 신중하고 어떤 일에서는 실행이 먼저인지 구별할 수 있습니다."
            }
            else -> {
                q5Lead = "당신은 모든 상황에서 생각이나 행동 중 한 가지를 먼저 택하기보다 준비 방식을 달리하는 편입니다."
                val scenes = mutableListOf<String>()
                if (planFirst > 0) scenes += "어떤 과제에서는 목표와 순서를 먼저 정합니다."
                if (adjustWhileDoing > 0) scenes += "다른 일은 진행하면서 세부 방법을 조정하는 쪽을 택합니다."
                if (waitForInformation > 0) scenes += "선택을 확정하기 전에 필요한 정보가 더 모이기를 기다리는 장면도 있습니다."
                if (situational > 0) scenes += "일의 성격에 맞춰 미리 정할 부분과 열어 둘 부분을 나누는 모습도 있습니다."
                q5Scene = scenes.joinToString(" ")
                q5Insight = "현재 정보는 일을 준비하는 선호를 설명하며 실제 행동 속도는 직접 측정하지 않습니다. 숙고와 작은 시도에 대한 생활 응답이 있으면 생각과 행동 중 무엇이 먼저인지 더 구체적으로 알 수 있습니다."
            }
        }

        // Question 6: a new contextual discovery independent of the social/private and
        // planning/change answers in Q4/Q5. SN/TF signals are preferences only.
        val practical = context(listOf(21, 24, 31, 34), sn) ?: return null
        val interpretation = context(listOf(23, 25, 28, 32), sn) ?: return null
        val principles = context(listOf(44, 46, 47, 52, 54, 58), tf) ?: return null
        val interpersonal = context(listOf(42, 50, 51, 55, 59, 60), tf) ?: return null
        val informationGap = practical.mean - interpretation.mean
        val judgementGap = principles.mean - interpersonal.mean
        val q6Lead: String
        val q6Scene: String
        val q6Insight: String
        when {
            abs(informationGap) >= 0.5 && abs(informationGap) >= abs(judgementGap) -> {
                q6Lead = if (informationGap > 0)
                    "당신은 실제로 해야 할 일을 만났을 때보다 이야기나 경험을 돌아볼 때 그 안에 담긴 의미와 가능성을 더 많이 생각하는 편입니다. 같은 사람 안에서도 현실적인 모습과 상상하는 모습이 상황에 따라 다른 비중으로 나타납니다."
                else "당신은 이야기를 들을 때보다 새로운 물건이나 방법을 알아볼 때 오히려 다른 가능성을 더 많이 떠올리는 편입니다. 익숙한 이야기는 사실부터 파악하면서도 새로운 것을 만나면 생각의 폭을 넓히는 면이 있습니다."
                q6Scene = if (informationGap > 0)
                    "예를 들어 새 기기를 사거나 처음 가는 길을 알아볼 때는 사용법과 실제 정보를 비교적 먼저 확인하는 반면, 영화를 보고 나면 결말에 담긴 의미나 다른 결말을 상상할 수도 있습니다."
                else "친구의 경험담을 들으면 무슨 일이 있었는지 먼저 궁금해하면서도, 새로운 기기를 보면 어디에 활용할 수 있을지 여러 방법을 떠올릴 수 있습니다."
                q6Insight = "구체적인 사실을 보는 성향(감각 S)은 새 도구·길 찾기에서 ${practical.positivePercent}%, 이야기·기억에서 ${interpretation.positivePercent}%입니다. 두 장면을 비교하면 어떤 때에 사실을 더 살피고 어떤 때에 가능성을 더 생각하는지 알 수 있습니다."
            }
            abs(judgementGap) >= 0.5 -> {
                q6Lead = if (judgementGap > 0)
                    "당신은 여럿이 함께 결정해야 할 때보다 가까운 사람의 사정이 걸린 일에서 그 사람에게 미칠 영향을 더 생각하는 편입니다. 같은 문제라도 누구와 어떤 상황에서 결정하느냐에 따라 판단 기준이 달라질 수 있습니다."
                else "당신은 여럿이 함께 결정할 때보다 가까운 사람과 약속을 조율할 때 오히려 분명한 기준을 더 중요하게 생각하는 편입니다. 친한 사이라는 이유만으로 언제나 같은 방식으로 결정하지는 않는다는 점이 의외입니다."
                q6Scene = if (judgementGap > 0)
                    "예를 들어 모임의 비용이나 일을 나눌 때는 모두에게 같이 적용할 기준을 살피지만, 친구가 어려운 사정을 털어놓으면 그 사정을 더 고려하고 싶을 수 있습니다."
                else "여럿이 모임 날짜를 정할 때는 각자의 사정을 살피다가도, 가까운 사람과 약속이 어긋나면 서로 납득할 수 있는 기준을 더 먼저 생각할 수 있습니다."
                q6Insight = "원칙과 기준을 중시하는 성향(사고 T)은 공동 결정에서 ${principles.positivePercent}%, 가까운 관계의 판단에서 ${interpersonal.positivePercent}%입니다. 원칙과 사람의 사정을 비교할 때 당신이 중요하게 여기는 것이 장면마다 달라지는 모습입니다."
            }
            practical.letter == interpretation.letter && practical.letter != '?' &&
                abs(practical.mean) + abs(interpretation.mean) > abs(principles.mean) + abs(interpersonal.mean) -> {
                q6Lead = if (practical.letter == 'S')
                    "당신은 새로 접하는 일이든 오래전 기억이든 막연한 이야기보다 실제로 있었던 일과 확인할 수 있는 사실에 먼저 관심이 가는 편입니다. 스스로 특별하게 여기지 않았을 수 있지만, 익숙하지 않은 상황에서도 구체적인 단서를 찾아 생각하는 모습이 이어집니다."
                else "당신은 눈앞에 보이는 것에 그치기보다 그 안에 담긴 의미나 새로운 가능성을 먼저 찾아보는 편입니다. 스스로는 평범하게 생각한다고 느낄 수 있지만, 익숙한 경험에서도 한 번 더 다른 관점을 떠올리는 모습이 당신의 숨은 특징일 수 있습니다."
                q6Scene = if (practical.letter == 'S')
                    "새 기기를 보더라도 직접 써 보는 방법이나 실제 기능이 먼저 궁금하고, 옛날 일을 떠올릴 때도 그때의 장소나 무슨 일이 있었는지를 먼저 기억할 수 있습니다."
                else "영화를 볼 때 줄거리뿐 아니라 장면에 담긴 의미를 생각하거나, 새로운 물건을 보면 원래의 용도 외에 다른 활용 방법을 떠올릴 수 있습니다. 서로 다른 일상에서 비슷한 생각의 습관이 반복되는 것입니다."
                q6Insight = if (practical.letter == 'S')
                    "실제 사실을 살피는 성향(감각 S)은 새 도구·길 찾기에서 ${practical.positivePercent}%, 이야기·기억에서 ${interpretation.positivePercent}%로 나타났습니다. 구체적인 단서를 바탕으로 생각하는 방식은 낯선 일을 이해할 때도 활용할 만한 당신의 자원입니다."
                else "새 도구·길 찾기에서 가능성을 보는 성향(직관 N)은 ${practical.negativePercent}%, 이야기·기억에서 같은 성향은 ${interpretation.negativePercent}%로 나타났습니다. 익숙한 것에서도 다른 관점을 발견하는 습관을 새로운 취미나 배움에 활용할 수 있겠습니다."
            }
            principles.letter == interpersonal.letter && principles.letter != '?' -> {
                q6Lead = if (principles.letter == 'T')
                    "당신은 여럿과 함께하는 일에서도 가까운 사람과의 약속에서도 무엇이 합리적이고 공평한지 먼저 생각하는 편입니다. 상대가 누구든 납득할 수 있는 기준이 있는지 살피는 모습이 여러 생활 장면에서 이어집니다."
                else "당신은 일의 결과만큼 그 결정이 사람들에게 어떤 영향을 주는지도 중요하게 생각하는 편입니다. 여럿이 함께할 때도 가까운 사람과 결정할 때도 각자의 사정과 마음을 살피려는 모습이 이어집니다."
                q6Scene = if (principles.letter == 'T')
                    "여행 경비를 나눌 때나 친구와 약속을 정할 때, 각자가 받아들일 수 있는 기준부터 생각할 수 있습니다. 친한 사이에서도 서로에게 명확한 기준이 있는 것이 편할 수 있겠습니다."
                else "모임 장소를 정할 때 참석하기 어려운 사람은 없는지 살피거나, 친구와 의견이 다를 때 그 선택이 서로에게 어떤 영향을 줄지 고려할 수 있습니다."
                q6Insight = if (principles.letter == 'T')
                    "원칙과 기준을 살피는 성향(사고 T)은 공동 결정에서 ${principles.positivePercent}%, 가까운 관계의 판단에서 ${interpersonal.positivePercent}%였습니다. 서로 다른 상황에서도 기준이 일관된다는 점을 자신의 판단 습관으로 이해할 수 있습니다."
                else "사람과 가치에 미칠 영향을 살피는 성향(감정 F)은 공동 결정에서 ${principles.negativePercent}%, 가까운 관계의 판단에서 ${interpersonal.negativePercent}%였습니다. 서로 다른 입장을 살피려는 습관은 함께 결정해야 할 때 활용할 수 있는 자신의 자원입니다."
            }
            else -> {
                q6Lead = "당신은 어떤 일을 만나느냐에 따라 구체적인 사실을 먼저 살피기도 하고 다른 가능성을 떠올리기도 합니다. 사람들과 함께 결정할 때도 원칙과 각자의 사정 중 어느 한쪽을 앞세우는 모습은 뚜렷하지 않습니다."
                q6Scene = "가령 새 물건을 볼 때는 실제로 쓸 수 있는 기능을 확인할 수도 있고, 관심 있는 분야라면 다른 쓰임새를 먼저 상상할 수도 있습니다. 어떤 상황에서 어느 쪽에 마음이 더 가는지 돌아보면 자신을 이해하는 새로운 단서가 생길 수 있습니다."
                q6Insight = "새 도구·길 찾기에서 사실과 가능성의 선호는 ${practical.label}, 공동 결정의 기준과 사람에 대한 선호는 ${principles.label}입니다. 뚜렷한 숨은 성향을 단정하기보다 서로 다른 모습이 나오는 상황을 살펴보는 편이 좋겠습니다."
            }
        }

        val summaryLead = if (equalStrength) {
            "네 축의 선호 강도가 비슷하고 ${ei.label}, ${jp.label}로 나타납니다. 특정 축 하나를 자신의 결정적인 특징이라고 정할 이유는 없습니다."
        } else {
            "선호가 강한 축은 ${strongestAxes.joinToString("·") { it.key }}, 덜 뚜렷한 축은 ${weak.joinToString("·") { it.key }}입니다. ${strongest.leadingLabel}와 ${weakest.leadingLabel}처럼 네 축의 선호는 같은 세기로 나타나지 않습니다."
        }
        val summaryScene = when {
            abs(eiDifference) >= 0.5 && abs(jpDifference) >= 0.5 -> "교류하는 장면과 개인 시간, 준비와 변화 상황 모두에서 기준이 달라집니다. 여러 역할을 소화할 때 환경에 따라 방식을 바꾸는 것이 당신만의 자원이 될 수 있습니다."
            abs(eiDifference) >= 0.5 -> "$eiContrast 사회적인 모습만으로 자신을 판단하면 개인 시간에 필요한 회복 방식이 가려질 수 있습니다."
            abs(jpDifference) >= 0.5 -> "$jpContrast 일을 잘해 내는 방법은 모든 상황에서 같은 순서를 지키는 것이 아닐 수 있습니다."
            else -> "$energy $schedule 두 방식이 함께 만드는 생활 리듬을 인정해 보세요."
        }
        // Question 1: combine repeated signals in related life contexts before writing a portrait.
        // Overall type alone never determines a specific scene; local contrary/mixed signals
        // select a different scene. These are preference patterns, not observed behaviors.
        fun repeatedDirection(ids: List<Int>, axis: Axis): Char {
            val local = context(ids, axis) ?: return '?'
            val direction = local.letter
            val supporting = ids.count { number ->
                val v = scores.getValue(id(number))
                (direction == axis.positive && v > 0.0) || (direction == axis.negative && v < 0.0)
            }
            return if (supporting * 3 >= ids.size * 2) direction else '?'
        }
        val thinking = repeatedDirection(listOf(2, 7, 11, 14), ei)
        val storytelling = repeatedDirection(listOf(23, 25, 28, 32), sn)
        val values = repeatedDirection(listOf(41, 43, 49, 51, 55), tf)
        val workStart = repeatedDirection(listOf(61, 65, 68, 70, 74), jp)
        val openDay = repeatedDirection(listOf(62, 63, 64, 76, 77), jp)
        val portraitCore = when {
            ei.letter == 'I' && sn.letter == 'N' -> "혼자 생각을 키우고 눈앞의 일에서 새로운 의미를 찾는 쪽에 마음이 더 끌립니다."
            ei.letter == 'I' && sn.letter == 'S' -> "혼자 차분히 정리하며 구체적인 사실과 익숙한 경험을 발판으로 삼는 사람입니다."
            ei.letter == 'E' && sn.letter == 'N' -> "사람들과 생각을 나누며 새로운 가능성을 발견하는 탐색에 힘이 실립니다."
            ei.letter == 'E' && sn.letter == 'S' -> "사람들과 활발히 교류하며 손에 잡히는 정보와 직접 경험을 중요하게 여깁니다."
            else -> "$energy $perception"
        }
        val portraitThought = when {
            thinking == 'I' && storytelling == 'N' -> "혼자 길을 걷다가 지나간 일을 떠올리거나, 영화 한 편을 보고 결말 너머의 이야기를 상상할지도 모릅니다. 누군가에게 설명하기 전 머릿속에서 여러 가능성을 연결합니다. 겉으로는 조용해도 생각 속에서는 작은 영화관이 열리는 셈입니다."
            thinking == 'I' && storytelling == 'S' -> "새로운 일을 배울 때 혼자 메모를 정리하거나 실제로 해 본 경험을 되짚는 방식이 잘 맞겠습니다. 영화나 여행 이야기를 떠올릴 때도 구체적인 장소와 장면부터 기억을 더듬을 수 있습니다. 조용히 살핀 정보가 생각의 뼈대가 됩니다."
            thinking == 'E' && storytelling == 'N' -> "흥미로운 이야기를 들으면 먼저 사람들에게 꺼내 놓고 서로의 아이디어를 이어 붙이고 싶을 수 있습니다. 영화의 결말을 두고 다른 해석을 토론하다가 처음과 전혀 다른 발상을 얻는 식입니다. 대화는 생각을 키우는 발판이 됩니다."
            thinking == 'E' && storytelling == 'S' -> "새로운 도구나 일을 익힐 때 직접 써 본 사람과 이야기를 나누고 구체적인 사례를 확인하는 모습이 어울립니다. 혼자 추상적인 가정을 늘리기보다 경험을 공유하면서 바로 쓸 수 있는 정보를 정돈하는 편입니다."
            storytelling == 'N' -> "이야기에서 사건 자체보다 등장인물의 선택이나 사건 사이의 연결이 더 오래 기억될 수 있습니다. 혼자 정리할 때도 누군가와 대화할 때도 눈앞의 사실에서 다음 가능성으로 생각을 뻗어 갑니다."
            storytelling == 'S' -> "이야기를 들으면 어떤 일이 있었고 무엇을 실제로 했는지가 궁금할 수 있습니다. 혼자 고민하는 시간과 대화를 상황에 맞춰 이용하면서도, 구체적인 경험을 토대로 생각을 이어갑니다."
            thinking == 'I' -> "복잡한 문제가 생기면 잠시 조용한 곳으로 물러나 생각을 정리하고 나서 설명할 내용을 고르는 방식이 어울립니다. 관심 주제에 따라 세부 내용부터 살필 때도, 큰 맥락을 먼저 보는 때도 있겠습니다."
            thinking == 'E' -> "문제의 실마리가 보이지 않으면 다른 사람과 이야기하는 동안 새로운 생각이 정리될 수 있습니다. 의견을 주고받으면서 구체적인 사례와 넓은 가능성 중 필요한 관점을 선택하겠습니다."
            else -> "어떤 주제는 혼자 정리해야 명확해지고 다른 일은 누군가와 이야기해야 실마리가 잡힐 수 있습니다. 모든 이야기를 같은 방식으로 받아들이기보다 필요한 정보와 상황에 맞춰 관점을 고르는 모습입니다."
        }
        val portraitPeople = when {
            values == 'F' && ei.letter == 'I' -> "친구가 고민을 털어놓을 때 쉽게 결론을 내리기보다 그 사람의 입장에서 어떤 의미인지 생각할 수 있습니다. 여러 사람 앞에서 자신을 크게 드러내는 것보다 차분한 대화 속에서 진심을 나누는 일이 더 편안할지도 모릅니다."
            values == 'F' && ei.letter == 'E' -> "친구의 고민을 들으면 대화를 이어 가며 상대가 받아들일 만한 답을 함께 찾는 모습이 자연스럽습니다. 여럿이 의견을 나눌 때도 관계에 미치는 영향을 함께 고려해 사람들을 잇는 역할을 맡을 수 있습니다."
            values == 'T' && ei.letter == 'I' -> "누군가 고민을 말하면 잠깐 생각을 정리한 뒤 문제를 해결할 기준부터 제시하기 쉽습니다. 요란하게 위로하기보다 혼자 따져 본 해결책을 건네는 모습으로 성의를 나타낼지도 모릅니다."
            values == 'T' && ei.letter == 'E' -> "친구와 의견이 부딪히면 대화를 통해 문제의 기준을 분명히 해 나가는 모습이 어울립니다. 필요한 근거를 바로 나누고 무엇을 바꿀 수 있을지 함께 논의하는 방식에 힘이 실립니다."
            values == 'F' -> "사람들과 중요한 결정을 나눌 때 누가 어떤 영향을 받는지 살피며 받아들일 수 있는 방법을 찾는 편입니다. 대화의 양이나 말수가 많고 적은 것과는 별개로 관계의 의미를 판단 기준으로 삼습니다."
            values == 'T' -> "친구들과 선택을 앞두면 누구에게나 적용할 수 있는 기준과 해결 가능성을 확인하려는 쪽입니다. 상대를 존중하는 동시에 결론이 납득되는지를 중요하게 볼 수 있습니다."
            else -> "사람과의 선택에서는 상황에 따라 원칙을 세우기도 하고 상대의 사정을 더 살피기도 합니다. 관계를 중요하게 여기는 순간과 명확한 기준이 필요한 순간을 서로 다르게 다룰 수 있겠습니다."
        }
        val portraitWork = when {
            workStart == 'J' && openDay == 'P' -> "중요한 과제를 받으면 마감부터 확인하고 큰 순서를 정해 두지만, 여유가 생긴 주말에는 갈 곳을 세세하게 정하지 않고 마음이 가는 대로 움직일 수 있습니다. 일의 조건에 맞춰 자신의 자유와 책임을 다르게 배치하는 사람입니다."
            workStart == 'P' && openDay == 'J' -> "일을 시작할 때에는 방법을 열어 두고 실제로 해 보며 고치는 편이지만, 여행이나 쉬는 날에 오히려 정해 놓은 일정이 편할 수 있습니다. 자유롭게 일하는 방식과 생활에 필요한 질서를 별개로 고르는 모습입니다."
            workStart == 'J' -> "새로운 과제가 생기면 맡을 일과 마감일을 먼저 정리하고 어떤 순서로 움직일지 밑그림을 그릴 수 있습니다. 여유가 있는 상황에서는 필요한 만큼 조정하면서도 중요한 약속의 틀은 지키는 방식이 잘 맞겠습니다."
            workStart == 'P' -> "새로운 과제의 큰 방향을 잡은 뒤 실제로 시작하며 방법을 바꿔 가는 일이 자연스럽습니다. 모든 세부 사항을 정하고 출발하기보다 필요한 정보가 들어올 때 선택을 조정할 여지를 두는 편입니다."
            openDay == 'P' -> "기한이 있는 일에서는 상황에 맞춰 준비 방식을 선택하지만, 특별히 정해진 일이 없는 날에는 일정을 비워 두고 새로운 기회를 맞이하는 편이 더 즐거울 수 있습니다."
            openDay == 'J' -> "일을 처리하는 방법은 과제마다 달라져도 휴일이나 여행에서는 계획을 세워 놓는 편이 편안할 수 있습니다. 필요한 일정을 미리 정해 두면 그 안에서 다른 활동을 즐기기가 수월할지도 모릅니다."
            else -> "일정에 대해서는 미리 정할 부분과 그때 결정해도 될 부분을 나누는 방식이 어울립니다. 마감과 환경에 따라 일의 틀을 먼저 잡거나 진행하면서 수정하는 두 가지 방식을 활용할 수 있습니다."
        }
        val portraitFinish = when {
            thinking == 'I' && storytelling == 'N' && values == 'F' -> "당신의 매력은 조용한 생각 속에서 새로운 의미와 사람의 입장을 함께 엮어 낼 수 있다는 점입니다. 다른 사람들은 지나쳐 버린 이야기도 당신에게는 새로운 관점이 될 수 있습니다. 혼자 발견한 것을 나눌 때 그 색깔이 더 잘 드러날 것입니다."
            thinking == 'E' && storytelling == 'N' -> "당신의 강점은 다른 사람의 생각을 새로운 발상으로 이어 가는 데 있습니다. 정답이 하나로 정해지지 않은 문제에서 서로의 관점을 연결하면 혼자서는 떠오르지 않았던 길을 발견할 가능성이 있습니다."
            storytelling == 'S' && values == 'T' -> "당신의 강점은 구체적인 경험과 납득할 수 있는 기준을 연결하는 데 있습니다. 복잡한 상황에서도 무엇이 확인되었고 무엇이 아직 해결되지 않았는지 구분하는 시각이 실용적인 결과로 이어질 수 있습니다."
            storytelling == 'S' && values == 'F' -> "구체적인 상황을 살피면서 사람에게 실제로 필요한 부분까지 고려하는 것이 당신의 강점으로 이어질 수 있습니다. 막연하게 좋을 것이라는 말보다 상대의 생활에 맞는 도움을 생각하는 모습입니다."
            workStart == 'J' && storytelling == 'N' -> "새로운 가능성을 생각하면서도 중요한 일에는 틀을 먼저 잡을 수 있다는 조합이 눈에 띕니다. 머릿속 아이디어를 구체적인 다음 단계로 옮기는 데 이 두 방식을 함께 활용할 수 있습니다."
            storytelling == 'N' -> "한 가지 답에 머무르지 않고 다른 가능성을 찾는 시각이 당신의 개성이 될 수 있습니다. 아직 정답이 정해지지 않은 과제나 여러 설명이 가능한 장면에서 생각의 폭을 활용해 보세요."
            else -> "당신의 성격은 네 글자만으로 끝나지 않습니다. 생각을 정리하는 방식, 사람을 대하는 판단 기준, 일을 준비하는 리듬이 만나는 지점에서 자신의 방식이 드러납니다. 그중 편안하게 반복되는 방식을 자신의 자원으로 삼을 수 있습니다."
        }
        val baseline = listOf(
            Item("NBTI-01", listOf(
                "$typeLead $leading. $portraitCore",
                portraitThought,
                portraitPeople,
                portraitWork,
                portraitFinish
            )),
            Item("NBTI-02", listOf(
                candidateLead,
                candidateScene,
                "$candidateInsight 직업이나 관계, 생활환경의 변화, 스트레스, 피로, 검사 당시의 기분과 떠올린 장면도 응답에 영향을 줄 수 있습니다. 다른 결과가 나오면 유형 이름만 비교하지 말고 어떤 축의 선호가 움직였는지 살펴보세요. "
            )),
            Item("NBTI-03", listOf(
                "사회적인 상황에서는 ${social.label}, 상대의 입장을 고려하는 대인 판단에서는 ${interaction.label}입니다. 사람들과 지낼 때 드러나는 교류 방식과 판단 기준이 당신의 인상을 설명하는 핵심입니다.",
                "$socialLine $interpersonalLine",
                "다만 타인의 평가 자체를 조사한 점수는 아닙니다. 상대가 본 모습과 당신이 마음속으로 느낀 것이 다를 수도 있으니, 가까운 사람에게 자신의 말과 행동이 어떻게 느껴졌는지 물어보면 더욱 흥미롭습니다."
            )),
            Item("NBTI-04", listOf(
                "사람들과 어울리는 장면의 교류 선호는 ${social.label}, 개인 시간의 선호는 ${personal.label}입니다. 모두 같은 E–I 축 안에서 비교한 값입니다.",
                "$eiContrast 같은 사람도 모임을 즐긴 뒤 집에서 쉬고 싶을 수 있습니다.",
                "어느 쪽이 진짜 모습인지 고를 필요는 없습니다. 사람들 앞의 모습과 혼자 회복하는 방식이 다르다면 에너지를 쓰는 환경도 다를 수 있습니다. 관계의 양보다 자신에게 편한 리듬을 찾아 보세요."
            )),
            Item("NBTI-05", listOf("$q5Lead $decisionEvidence", q5Scene, q5Insight)),
            Item("NBTI-06", listOf(q6Lead, q6Scene, q6Insight)),
            Item(null, listOf(
                summaryLead,
                summaryScene,
                "$axisTip 유형 결과에 차이가 생겨도 성격 전체가 바뀌었다고 볼 수는 없습니다. 다음 일주일 동안 편하게 선택했던 순간과 부담이 컸던 순간을 비교해 보세요. 유형 이름보다 실제 경험과 선택이 자신을 더 구체적으로 설명합니다. 이 소견은 자동 생성된 자기이해 해석입니다."
            ))
        )
        fun axisValue(axis: Axis, context: String? = null, count: Int? = null) = TrialReferenceValue(
            label = listOfNotNull(context, "${axis.positiveName}(${axis.positive})").joinToString(" · "),
            value = axis.positivePercent, evidenceCount = count ?: domains.values.count { it == axis.key }, opposite = "${axis.negativeName}(${axis.negative})")
        fun spectrum(title: String, rows: List<TrialReferenceValue>) = TrialQuestionReference(title,
            "기본 선호 축의 양쪽 비율입니다. 중앙은 우열이나 유형 확률이 아닌 선호의 중간 위치입니다.", rows)
        val references = listOf(
            listOf(spectrum("네 가지 선호 스펙트럼", axes.map { axisValue(it) })),
            listOf(spectrum("가장 가까운 비교 축 · " + compared.joinToString(" · ") { "${it.key} 차이 ${gap(it)}%p" },
                compared.map { axisValue(it) })),
            listOf(spectrum("사회적 교류와 대인 판단", listOf(axisValue(social, "교류 상황", socialIds.size), axisValue(interaction, "대인 판단", interactionIds.size)))),
            listOf(spectrum("교류 상황과 개인 시간", listOf(axisValue(social, "사람들과 함께", socialIds.size), axisValue(personal, "개인 시간", privateIds.size)))),
            listOf(TrialQuestionReference("준비·결정 7개 장면", "실제 선택 분포이며 생각이나 행동의 속도를 직접 측정한 값은 아닙니다.",
                listOf("미리 순서 정하기" to planFirst, "진행 중 조정" to adjustWhileDoing,
                    "추가 정보 기다리기" to waitForInformation, "상황별 선택" to situational).map { (label, count) ->
                    TrialReferenceValue(label, count, decisions.size, unit = "개")
                })),
            listOf(spectrum("도구·이야기 속 정보 선호", listOf(axisValue(practical, "새 도구·길 찾기", 4), axisValue(interpretation, "이야기·기억", 4))),
                spectrum("공동 결정·가까운 관계 판단", listOf(axisValue(principles, "공동 결정", 6), axisValue(interpersonal, "가까운 관계", 6)))),
            emptyList()
        )
        val findings = NbtiLifeContextBank.analyze(lifeAnswers).orEmpty()
        fun life(vararg facets: NbtiLifeContextBank.Facet): List<TrialQuestionReference> {
            if (facets.any { it !in findings }) return emptyList()
            return trialLifeReference(facets.map { facet ->
                val finding = findings.getValue(facet)
                TrialReferenceValue(facet.label, finding.percent, evidenceCount = finding.evidenceIds.size)
            })
        }
        return NbtiLifeContextNarrative.enrich(baseline, lifeAnswers, weakest.key.takeIf { weak.size == 1 })
            .mapIndexed { index, item ->
                val contextual = if (item.paragraphs == baseline[index].paragraphs) emptyList() else when (index) {
                    2 -> life(NbtiLifeContextBank.Facet.CONSIDERATION, NbtiLifeContextBank.Facet.ASSERTION)
                    3 -> life(NbtiLifeContextBank.Facet.RECOVERY, NbtiLifeContextBank.Facet.ADAPTATION)
                    4 -> life(NbtiLifeContextBank.Facet.DELIBERATION, NbtiLifeContextBank.Facet.TRIAL)
                    5 -> life(NbtiLifeContextBank.Facet.FEELING, NbtiLifeContextBank.Facet.EXPRESSION)
                    else -> emptyList()
                }
                item.copy(references = references[index] + contextual)
            }
    }
}
