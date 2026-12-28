// App page: 테스트검사 (137)
package com.lovematchai

import kotlin.math.abs
import kotlin.math.roundToInt

/** Independent, read-only trial. Measures preferences, not clinical scores or type probabilities. */
internal object NbtiCuriosityProfessionalReport {
    internal data class Item(val questionId: String?, val paragraphs: List<String>) {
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
    fun generate(report: ArchivedAssessmentReport): List<Item>? {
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
        return fromVerifiedSignals(scores, bank.associate { it.id to it.domain })
    }

    /** Kept independently testable without touching local encrypted storage. */
    internal fun fromVerifiedSignals(scores: Map<String, Double>, domains: Map<String, String>): List<Item>? {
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
        val decision = tf.choice("결정의 일관성과 논리적 근거를 중시합니다.", "결정이 사람에게 어떤 의미인지도 중요하게 여깁니다.", "논리와 사람의 사정을 함께 고려하는 편입니다.")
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
        val candidateLead = when {
            balance == 0 && weak.size == 1 -> {
                val index = axes.indexOf(weakest)
                val opposite = if (weakest.letter == weakest.positive) weakest.negative else weakest.positive
                val other = flip(index, opposite)
                "$code 유형이 대표이고, 비교할 다음 후보는 ${other}입니다. 다른 축을 그대로 두면 ${weakest.label}로 이 방향의 선호 차이가 가장 작습니다."
            }
            balance == 1 -> {
                val a = axes.first { it.letter == '?' }
                val i = axes.indexOf(a)
                "가장 가까운 후보는 ${flip(i, a.positive)}와 ${flip(i, a.negative)}입니다. 나머지 세 축은 같지만 ${a.label}로 이 축은 중앙 범위에 있습니다."
            }
            balance > 1 -> "$code 조합에는 중앙에 가까운 축이 $balance 개 있어 두 유형만 골라낼 근거가 충분하지 않습니다. 한 가지 성격 이름으로 묶기보다 각 축을 살피는 것이 정확합니다."
            else -> "$code 유형이 대표입니다. ${weak.joinToString("·") { it.key }} 축의 선호 강도가 같아 두 번째 후보를 하나로 정할 근거가 없습니다. 유형을 억지로 순위화하지 않겠습니다."
        }
        val weakestScenario = when (weakest.key) {
            "EI" -> "편한 친구와 모임에서는 대화가 즐겁지만 지친 날에는 혼자 쉬고 싶을 수 있습니다."
            "SN" -> "업무에서는 구체적인 자료를 살피다가 새로운 관심사를 만날 때는 가능성을 상상할 수 있습니다."
            "TF" -> "일을 결정할 때는 논리를 중시하다가 가까운 사람과의 갈등에서는 감정과 사정을 먼저 볼 수도 있습니다."
            else -> "쉬는 날에는 자유롭게 움직이지만 업무나 중요한 약속에서는 계획을 꼼꼼히 세울 수도 있습니다."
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
            else -> "사회적인 장면과 개인 시간의 선택 방향 사이에 큰 간격은 없습니다. 생활 속 다른 모습이 있어도 전체적인 선호는 비슷한 편입니다."
        }
        val jpDifference = preparation.mean - change.mean
        val jpContrast = when {
            jpDifference >= 0.5 -> "준비해야 하는 일에서는 계획을 선호하지만 변수가 많은 상황에서는 선택을 더 열어 두는 경향이 나타납니다."
            jpDifference <= -0.5 -> "준비할 때는 비교적 유연하고 변수가 생기는 상황에서는 오히려 순서를 정리하는 방향으로 이동합니다."
            else -> "준비할 때와 변수가 생겼을 때 일정에 대한 선호에 큰 차이는 없습니다. 상황별 예외가 있어도 큰 방향이 비슷합니다."
        }
        val planningLine = preparation.choice(
            "기한이 있는 일을 준비할 때 순서와 계획을 먼저 세우는 선택이 많습니다.",
            "기한이 있는 일에서도 준비 순서를 유연하게 조정하는 선택이 많습니다.",
            "기한이 있는 일을 준비할 때 계획과 유연한 선택이 균형에 가깝습니다."
        )
        val q6Lead: String
        val q6Scene: String
        val q6Insight: String
        if (abs(eiDifference) >= 0.5 && abs(eiDifference) >= abs(jpDifference)) {
            q6Lead = "미처 몰랐을 수 있는 특징은 교류하는 장면과 개인 시간을 다루는 선호의 차이입니다. 사회 상황 ${social.label}, 개인 시간 ${personal.label}입니다."
            q6Scene = eiContrast + " 겉으로 보이는 사교성과 휴식을 선택하는 성향이 반드시 일치하지 않는 이유를 설명할 수 있습니다."
            q6Insight = "친구들 앞에서의 모습만으로 자신을 정하지 않아도 됩니다. 힘이 생기는 환경과 힘이 소모되는 환경을 구분하면 자신의 관계 리듬을 더 잘 설계할 수 있습니다."
        } else if (abs(jpDifference) >= 0.5) {
            q6Lead = "의외의 특징은 일정을 준비할 때와 변화에 대응할 때 선호가 다르다는 점입니다. 준비 ${preparation.label}, 변화 상황 ${change.label}입니다."
            q6Scene = jpContrast + " 계획을 즐기거나 싫어한다는 단순한 말보다 어떤 조건에서 태도가 달라지는지를 잘 보여 줍니다."
            q6Insight = "두 방식은 모순이라기보다 서로 다른 상황에 대응하는 자원일 수 있습니다. 준비가 편한 일과 여백이 필요한 일을 나누어 자신에게 맞는 방법을 찾아 보세요."
        } else {
            q6Lead = if (equalStrength) "네 축의 선호 강도가 비슷합니다. ${ei.label}, ${jp.label}처럼 서로 다른 선택 방식에서 중앙으로부터 떨어진 정도가 같습니다." else "선호가 강한 축은 ${strongestAxes.joinToString("·") { it.key }}이며 약한 축은 ${weak.joinToString("·") { it.key }}입니다. 예를 들어 ${strongest.leadingLabel}, ${weakest.leadingLabel}입니다. 같은 유형에서도 축마다 선호의 강도가 다릅니다."
            q6Scene = if (equalStrength)
                "네 축의 선호 강도가 비슷하여 특정 축을 특별히 강하거나 유연하다고 분리하기 어렵습니다. 사회와 일정의 맥락별 차이 또한 뚜렷하지 않습니다."
                else "$axisTip $weakestScenario 모든 성향이 같은 세기로 작동하지 않는다는 점이 특징입니다."
            q6Insight = "다른 사람과 같은 네 글자를 받아도 세부 선호가 같을 필요는 없습니다. 자신에게 자연스러운 방식을 활용하고 덜 뚜렷한 축에서는 상황에 맞춰 선택을 시도할 수 있습니다."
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
        return listOf(
            Item("NBTI-01", listOf(
                "$typeLead $leading. 비율은 선호 축의 상대적 위치입니다.",
                "$energy $perception 일상의 익숙한 장면에서 어떤 방식이 더 편안한지 이해하는 데 도움이 됩니다.",
                "$decision $schedule 네 글자는 능력의 등급이 아닙니다. 당신에게 잘 맞는 생활 방식이 무엇인지 발견하기 위한 지도에 가깝습니다."
            )),
            Item("NBTI-02", listOf(
                candidateLead,
                "$weakestScenario 직업, 관계, 생활환경, 스트레스, 당시의 기분이나 떠올린 상황에 따라 선택이 달라질 수도 있습니다.",
                "다른 글자가 나왔다고 성격 전체가 달라진 것은 아닙니다. 현재 선호의 강도와 과거 기록을 직접 비교하는 것이 더 정확합니다. 후보는 축을 비교한 결과이지 유형 확률이나 다음 검사 예측이 아닙니다."
            )),
            Item("NBTI-03", listOf(
                "사회적인 상황에서는 ${social.label}, 상대의 입장을 고려하는 대인 판단에서는 ${interaction.label}입니다. 타인이 볼 법한 모습은 이 두 방향으로 설명할 수 있습니다.",
                "$socialLine $interpersonalLine",
                "다만 타인의 평가 자체를 조사한 점수는 아닙니다. 상대가 본 모습과 당신이 마음속으로 느낀 것이 다를 수도 있으니, 가까운 사람에게 자신의 말과 행동이 어떻게 느껴졌는지 물어보면 더욱 흥미롭습니다."
            )),
            Item("NBTI-04", listOf(
                "사람들과 어울리는 장면의 교류 선호는 ${social.label}, 개인 시간의 선호는 ${personal.label}입니다. 모두 같은 E–I 축 안에서 비교한 값입니다.",
                "$eiContrast 같은 사람도 모임을 즐긴 뒤 집에서 쉬고 싶을 수 있습니다.",
                "어느 쪽이 진짜 모습인지 고를 필요는 없습니다. 사람들 앞의 모습과 혼자 회복하는 방식이 다르다면 에너지를 쓰는 환경도 다를 수 있습니다. 관계의 양보다 자신에게 편한 리듬을 찾아 보세요."
            )),
            Item("NBTI-05", listOf(
                "일정 관리와 준비 선호는 ${preparation.label}, 변화 상황은 ${change.label}입니다. $planningLine",
                "$jpContrast 계획의 크기와 일을 처리하는 순서에서 이러한 차이가 드러날 수 있습니다.",
                "다만 이 축은 실제 행동 속도나 충동성을 직접 측정하지 않습니다. 계획을 좋아해도 행동이 빠를 수 있고 유연한 사람도 오래 생각할 수 있습니다. 생각과 실행을 구별해서 이해하는 것이 중요합니다."
            )),
            Item("NBTI-06", listOf(q6Lead, q6Scene, q6Insight)),
            Item(null, listOf(
                summaryLead,
                summaryScene,
                "$axisTip 다음 일주일 동안 편하게 선택했던 순간과 부담이 컸던 순간을 비교해 보세요. 유형 이름보다 실제 경험과 선택이 자신을 더 구체적으로 설명합니다. 이 소견은 자동 생성된 자기이해 해석입니다."
            ))
        )
    }
}
