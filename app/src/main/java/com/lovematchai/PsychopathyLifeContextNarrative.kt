// App page: 테스트검사 (137) — 사이코패스 관련 생활 지표의 독립 서술
package com.lovematchai

import com.lovematchai.PsychopathyLifeContextBank.Facet
import com.lovematchai.PsychopathyLifeContextBank.Finding
import com.lovematchai.PsychopathyLifeContextBank.Frequency

internal object PsychopathyLifeContextNarrative {
    private class Evidence(private val findings: Map<Facet, Finding>) {
        fun high(f: Facet) = findings[f]?.frequency == Frequency.HIGH
        fun low(f: Facet) = findings[f]?.frequency == Frequency.LOW
        fun metricLead(vararg facets: Facet): String? {
            val measured = facets.mapNotNull { findings[it] }.distinctBy { it.facet }
            if (measured.isEmpty()) return null
            return if (measured.size == 1) {
                "${measured.single().facet.label} ${measured.single().percent}%로 나타나"
            } else {
                "${measured.joinToString(" · ") { it.evidence }}라는 조합이 드러나"
            }
        }
        fun withMetric(facets: List<Facet>, interpretation: String): String {
            val lead = metricLead(*facets.toTypedArray()) ?: return interpretation
            return "$lead, ${interpretation.trim().trimEnd('.').replaceFirstChar { it.lowercase() }}."
        }
        fun withMetricOrNull(facets: List<Facet>, interpretation: String?): String? =
            interpretation?.let { withMetric(facets, it) }
        fun combine(vararg narratives: String?): String? {
            val parts = narratives.filterNotNull().map { it.trim().trimEnd('.') }
            return parts.takeIf { it.isNotEmpty() }?.joinToString(". ")
        }
        fun pair(a: Facet, b: Facet, hh: String, hl: String, lh: String, ll: String, mixed: String): String? {
            val first = findings[a]
            val second = findings[b]
            if (first == null && second == null) return null
            if (first == null || second == null) {
                val valid = first ?: second!!
                val frequency = when (valid.frequency) {
                    Frequency.HIGH -> "높은 편입니다"
                    Frequency.LOW -> "낮은 편입니다"
                    Frequency.MIXED -> "장면마다 다릅니다"
                }
                return "${valid.facet.label} 경험의 빈도는 $frequency. 두 번째 지표는 확인 가능한 생활 정보가 부족해 비교하지 않습니다."
            }
            val interpretation = when {
                high(a) && high(b) -> hh
                high(a) && low(b) -> hl
                low(a) && high(b) -> lh
                low(a) && low(b) -> ll
                else -> mixed
            }
            return interpretation
        }
    }
    fun enrich(base: List<PsychopathyCuriosityProfessionalReport.Item>, findings: Map<Facet, Finding>): List<PsychopathyCuriosityProfessionalReport.Item> {
        if (findings.isEmpty()) return base
        val e = Evidence(findings)
        val resonance = e.pair(Facet.RESONANCE, Facet.CARE,
            "다른 사람이 힘들어할 때 마음이 함께 무거워지는 경험도 많고 필요한 도움을 주는 경험도 많습니다. 정서 반응이 실제 배려 행동과 함께 나타나는 장면입니다",
            "다른 사람의 아픔이 마음에 와닿는 경험은 많지만 실질적인 도움을 제안하거나 실행하는 경험은 적습니다. 함께 슬퍼하는 마음과 상대가 필요로 하는 행동은 다른 과정입니다",
            "상대의 슬픔이 내 마음에 그대로 번지는 경험은 적지만 필요한 도움을 주는 행동은 자주 나타납니다. 같은 감정을 느끼지 않아도 상대의 상황을 존중하는 행동을 선택하는 모습입니다",
            "상대의 아픔을 함께 느끼는 경험과 필요한 도움을 실행하는 경험이 모두 드문 편입니다. 관계에서 상대가 요구하는 반응을 확인하는 연습을 해볼 만합니다",
            "아픔을 느끼는 정도와 배려 행동이 상황마다 달라집니다. 감정의 크기 하나만으로 상대에게 어떻게 행동하는지 설명할 수는 없습니다")
        val remorse = e.pair(Facet.REMORSE, Facet.RESPONSIBILITY,
            "자신의 잘못이 상대에게 영향을 주었을 때 미안함을 느끼는 경험과 내 책임을 인정하는 경험이 모두 많습니다. 감정과 책임의 인식이 함께 나타나는 모습입니다",
            "잘못 뒤 미안함이 자주 느껴지지만 자신의 몫을 명확히 인정하는 경험은 적습니다. 마음이 힘든 것과 책임을 말하고 확인하는 행동은 구별됩니다",
            "미안함은 적게 나타나지만 책임을 인정하는 행동은 자주 나타납니다. 감정의 크기만으로 책임 행동을 판단하지 않는 것이 중요합니다",
            "미안함을 느끼고 자신의 책임을 인정하는 경험이 모두 드문 편입니다. 실수의 영향을 구체적으로 확인하고 필요한 책임을 말로 명확히 하는 경험이 중요할 수 있습니다",
            "상대에게 미안함을 느끼는 정도와 자신의 책임을 인정하는 모습이 장면별로 달라집니다. 두 경험을 나누어 살펴볼 만합니다")
        val repair = e.pair(Facet.REPAIR, Facet.REPEAT,
            "잘못을 수습하는 행동도 나타나지만 이전에 지적받은 일이 반복되는 경험도 많습니다. 사과와 개선이 실제로 지속되는지 확인할 부분입니다",
            "필요한 수습은 자주 나타나고 같은 실수의 반복은 드뭅니다. 책임을 행동으로 옮기는 모습입니다",
            "수습 행동은 드문데 이전에 지적받은 일이 반복되는 경험이 많습니다. 상대에게 발생한 영향을 확인하고 같은 문제가 다시 생기지 않도록 행동을 조정하는 과정에 주목할 만합니다",
            "수습 행동과 같은 실수의 반복 경험이 드뭅니다. 실수 자체가 적었는지, 수습할 상황이 있었는지는 별도 맥락을 확인할 필요가 있습니다",
            "수습과 재발 경험이 장면별로 다릅니다. 미안함을 느끼는지뿐 아니라 실제로 행동이 바뀌었는지를 살펴보세요")
        val gain = e.pair(Facet.GAIN, Facet.UNFAIR,
            "자기 이익을 먼저 고려하는 경험뿐 아니라 상대가 부당한 부담을 진다는 사실을 알면서 선택을 유지한 경험도 자주 나타납니다. 이 두 경향이 함께 나타날 때 상대의 권리와 실제 부담을 확인하고 수정하는 것이 중요합니다",
            "자기 이익을 우선 고려하는 경험은 많지만 상대가 부당한 부담을 진다는 것을 알면서 이득을 취한 경험은 적습니다. 목표 지향과 부당한 이용을 구분하는 단서입니다",
            "평소 내 이익을 먼저 고려하는 경험은 적지만 상대의 부당한 부담을 알고도 선택을 유지한 경험은 많습니다. 일상에서 실제 어떤 결과가 상대에게 돌아갔는지 각각 확인하는 것이 필요합니다",
            "자기 이익 우선과 상대가 부당하게 부담하는 선택을 유지한 경험이 모두 적습니다. 공동 판단에서 지키는 조건을 돌아볼 수 있는 결과입니다",
            "자기 이익을 먼저 생각하는 모습과 상대에게 돌아가는 부담을 받아들이는 모습이 상황별로 달라집니다. 어떤 공동 선택에서 실제 불공정이 생겼는지 확인해 보세요")
        val consent = e.pair(Facet.CONSENT, Facet.FAIRNESS,
            "상대가 거절하거나 조건을 바꿀 여지를 존중하고 공동의 몫을 공정하게 고려한 행동이 모두 많습니다",
            "상대의 선택권을 존중하는 경험은 많지만 공동의 부담과 기여를 공평하게 나누는 경험은 적습니다. 동의와 분배의 공정성은 각각 확인할 부분입니다",
            "공동의 몫을 공정하게 고려하는 경험은 많지만 상대가 거절하거나 조건을 바꿀 여지를 존중한 경험은 적습니다. 결과뿐 아니라 결정 과정의 자율성도 중요합니다",
            "상대의 선택권을 존중하는 행동과 공정한 분담을 고려하는 행동이 모두 드문 편입니다. 협력할 때 자발적 동의와 공정한 조건을 먼저 확인할 만합니다",
            "상대의 선택권과 공정한 분담에 관한 행동이 상황별로 다릅니다")
        val deception = e.pair(Facet.DECEPTION, Facet.DISCOMFORT,
            "사실과 다른 말을 한 경험도 많고 그 뒤 마음이 불편했던 경험도 많습니다. 거짓말을 했다는 행동과 그 뒤 느끼는 감정은 함께 나타날 수 있습니다",
            "사실과 다른 말을 한 경험은 많지만 그 뒤 마음이 불편했던 경험은 적습니다. 이 조합에서는 편안함과 별개로 상대에게 중요한 사실을 제대로 전달했는지 확인하는 일이 필요합니다",
            "사실과 다른 말을 한 경험은 적지만 해당 상황에서 마음이 불편했던 경험은 많습니다. 드문 행동이라도 불편하게 느꼈던 장면이 있었을 수 있습니다",
            "사실과 다른 말을 한 경험과 그 뒤 마음이 불편했던 경험이 모두 적습니다. 거짓말할 기회가 없었는지 여부와 마음의 편안함을 동일하게 해석하지 않습니다",
            "사실과 다른 말을 한 빈도와 그 뒤의 불편함이 장면에 따라 섞여 있습니다. 행동과 감정은 별도로 확인할 수 있습니다")
        val honesty = e.pair(Facet.HONESTY, Facet.TRUST,
            "내게 불리한 정보도 사실대로 전하고 합의한 약속이나 조건을 지키는 경험이 많습니다. 사실 전달과 신뢰 유지가 함께 나타난 행동입니다",
            "불리한 사실을 전달하는 경험은 많지만 약속이나 합의 조건을 유지하는 경험은 적습니다. 정직하게 말하는 일과 약속을 이행하는 일은 별개입니다",
            "약속을 지키거나 다시 협의하는 경험은 많지만 불리한 사실을 솔직하게 전하는 경험은 적습니다. 중요한 정보를 전달하는 순간을 별도로 돌아볼 만합니다",
            "불리한 정보의 사실 전달과 신뢰를 지키는 행동이 모두 드문 편입니다. 상대가 중요한 결정을 내리는 데 필요한 사실과 합의 조건을 우선 확인하는 것이 필요합니다",
            "사실 전달과 약속을 지키는 행동이 상황에 따라 다릅니다")
        val perspective = e.pair(Facet.PERSPECTIVE, Facet.VERIFY,
            "상대의 관점을 생각하는 경험과 이해한 내용이 맞는지 직접 확인하는 경험이 모두 많습니다. 감정을 추측하는 데 그치지 않고 확인하려는 행동이 나타납니다",
            "상대의 입장을 생각하는 경험은 많지만 추측이 맞는지 직접 확인하는 경험은 적습니다. 자신의 해석과 상대의 실제 생각이 다를 수 있으므로 확인하는 대화가 도움이 될 수 있습니다",
            "상대 입장을 혼자 생각하는 경험은 적지만 상대에게 직접 묻고 확인하는 행동은 많습니다. 짐작보다 실제 대화를 통해 상대의 입장을 알아가는 모습입니다",
            "상대 입장을 살펴보거나 직접 확인하는 경험이 모두 적습니다. 상대가 무엇을 느끼거나 원하는지 판단하기 전에 묻는 경험을 늘려볼 만합니다",
            "상대의 관점을 살피는 행동과 직접 묻는 행동이 장면마다 달라집니다. 감정의 정확한 인식 능력 자체는 평가하지 않았습니다")
        val rows = base.toMutableList()
        fun revise(index: Int, measuredInterpretation: String?, scene: String? = null) {
            if (measuredInterpretation == null) return
            val original = base[index]
            val scenes = scene?.let(::listOf) ?: original.paragraphs.drop(1).dropLast(1)
            rows[index] = original.copy(paragraphs = listOf(
                listOf(original.paragraphs.first(), measuredInterpretation).joinToString(" ")
            ) + scenes + original.paragraphs.last())
        }
        revise(1, e.withMetricOrNull(listOf(Facet.RESONANCE, Facet.CARE), resonance),
            when {
                e.low(Facet.RESONANCE) && e.high(Facet.CARE) ->
                    "가까운 친구가 이별 이야기를 꺼냈을 때, 마음이 똑같이 가라앉지 않더라도 식사를 챙기거나 필요한 연락을 함께 정리해 줄 수 있습니다. 지금은 이야기를 들어 주는 편이 좋은지, 해결 방법을 함께 찾는 편이 좋은지 묻는 행동은 감정의 크기와 별개로 상대를 배려하는 방식입니다."
                e.high(Facet.RESONANCE) && e.low(Facet.CARE) ->
                    "가까운 친구가 이별 이야기를 꺼냈을 때 마음이 함께 무거워지더라도, 그 친구가 어떤 도움을 원하는지 묻거나 실제로 곁에 있어 주는 행동은 적을 수 있습니다. 마음이 움직이는 것에서 한 걸음 더 나아가 상대가 원하는 도움을 확인하는 방식도 있습니다."
                e.high(Facet.RESONANCE) && e.high(Facet.CARE) ->
                    "가까운 친구가 이별 이야기를 꺼냈을 때 마음이 함께 가라앉고, 친구가 필요로 하는 것을 물어 실질적인 도움을 주는 모습이 함께 나타날 수 있습니다. 상대가 원하는 속도와 방식에 맞춰 배려를 표현하는 데 활용할 수 있는 경험입니다."
                e.low(Facet.RESONANCE) && e.low(Facet.CARE) ->
                    "가까운 친구가 이별 이야기를 꺼냈을 때 내 마음이 크게 흔들리지 않고 무엇을 해야 할지도 선뜻 떠오르지 않을 수 있습니다. 감정을 억지로 흉내 내기보다 이야기를 들어 주길 원하는지, 구체적인 도움이 필요한지 직접 물어볼 수 있습니다."
                else ->
                    "가까운 친구가 이별 이야기를 꺼냈을 때 같은 감정을 느끼는 일과 필요한 도움을 주는 일은 다른 경험입니다. 어느 쪽이 자주 나타나는지 충분한 근거가 없는 상황에서는 친구가 원하는 반응을 확인하는 것이 좋습니다."
            })
        revise(2, e.withMetricOrNull(listOf(Facet.REMORSE, Facet.RESPONSIBILITY, Facet.REPAIR, Facet.REPEAT),
            e.combine(remorse, repair)))
        revise(3, e.withMetricOrNull(listOf(Facet.GAIN, Facet.UNFAIR, Facet.CONSENT, Facet.FAIRNESS),
            e.combine(gain, consent)))
        revise(4, e.withMetricOrNull(listOf(Facet.DECEPTION, Facet.DISCOMFORT, Facet.HONESTY, Facet.TRUST),
            e.combine(deception, honesty, if (e.high(Facet.DECEPTION) && e.high(Facet.HONESTY))
                "사실과 다른 말을 하는 때와 불리한 사실도 그대로 전하는 때가 함께 존재하므로, 어떤 상황에서 정보 전달 방식이 달라지는지 구별해 볼 만합니다" else null)))
        revise(5, e.withMetricOrNull(listOf(Facet.PERSPECTIVE, Facet.VERIFY), perspective))
        val q1MetricFacets = when {
            e.low(Facet.RESONANCE) && e.high(Facet.CARE) && e.high(Facet.RESPONSIBILITY) ->
                listOf(Facet.RESONANCE, Facet.CARE, Facet.RESPONSIBILITY)
            e.high(Facet.UNFAIR) && e.low(Facet.CONSENT) ->
                listOf(Facet.UNFAIR, Facet.CONSENT)
            else -> emptyList()
        }
        val q1extra = when {
            e.low(Facet.RESONANCE) && e.high(Facet.CARE) && e.high(Facet.RESPONSIBILITY) ->
                "가까운 가족이 힘든 일을 털어놓을 때 감정을 깊이 함께 느끼지 않더라도 필요한 일을 묻고 도울 수 있고, 공동 생활에서 자신의 몫이 부족했다는 사실을 알게 되면 책임을 인정할 수 있습니다. 감정 체감과 관계에서 취하는 행동을 구분하는 것이 중요합니다."
            e.high(Facet.UNFAIR) && e.low(Facet.CONSENT) ->
                "상대가 부당한 부담을 지는 것을 알면서도 선택을 유지한 경험이 자주 나타나고 선택권 존중 행동은 드물게 나타납니다. 이 조합은 실제 공동 결정에서 상대의 의사와 부담을 확인하고 필요한 수정을 살펴볼 중요한 이유입니다."
            else -> null
        }
        if (q1extra != null) {
            val integrated = e.withMetric(q1MetricFacets, q1extra)
            rows[0] = base[0].copy(paragraphs = listOf(
                "${base[0].paragraphs.first()} $integrated"
            ) + base[0].paragraphs.drop(1))
        }
        val unfairConcern = e.high(Facet.UNFAIR) && e.low(Facet.CONSENT) && e.low(Facet.REPAIR)
        val trustConcern = e.high(Facet.DECEPTION) && e.low(Facet.DISCOMFORT) && e.low(Facet.TRUST)
        val q7extra = buildList {
            // Address concrete burdens and trust first when supported, rather than selecting a positive pattern first.
            // These are self-reported life patterns, not predictions or a risk/severity rank.
            if (unfairConcern) {
                add(e.withMetric(listOf(Facet.UNFAIR, Facet.CONSENT, Facet.REPAIR),
                    "상대의 부당한 부담을 알면서 선택을 유지하는 경험이 자주 나타나고, 선택권 존중과 피해 수습 행동은 드물게 나타납니다. 상대에게 돌아가는 부담을 줄이고 거절하거나 조건을 바꿀 권리를 보장하며, 이미 생긴 영향을 바로잡는 행동을 우선 확인해야 합니다."))
            }
            if (trustConcern) {
                add(e.withMetric(listOf(Facet.DECEPTION, Facet.DISCOMFORT, Facet.TRUST),
                    "사실과 다른 말 뒤 불편함은 적지만, 신뢰를 지키는 행동도 드뭅니다. 중요한 사실과 합의 조건을 분명히 해야 합니다."))
            }
            if (e.low(Facet.REMORSE) && e.high(Facet.RESPONSIBILITY) && e.high(Facet.REPAIR)) {
                add(e.withMetric(listOf(Facet.REMORSE, Facet.RESPONSIBILITY, Facet.REPAIR),
                    "미안함은 적어도 책임 인정과 피해 수습은 자주 나타납니다. 공동 작업에서 일정에 차질을 만든 뒤 수습을 했다면, 그 다음 관계에서 같은 문제가 줄었는지를 함께 확인하는 것이 중요합니다. 실수를 인정한 시점과 이후 실제 변화까지 이어지는지 살펴볼 만합니다."))
            }
            if (e.high(Facet.PERSPECTIVE) && e.high(Facet.VERIFY) && e.high(Facet.CARE)) {
                add(e.withMetric(listOf(Facet.PERSPECTIVE, Facet.VERIFY, Facet.CARE),
                    "상대 관점을 살피고 직접 확인하며 필요한 도움을 주는 행동이 함께 나타납니다."))
            }
            if (e.high(Facet.GAIN) && e.low(Facet.UNFAIR) && e.high(Facet.CONSENT) && e.high(Facet.FAIRNESS)) {
                add(e.withMetric(listOf(Facet.GAIN, Facet.UNFAIR, Facet.CONSENT, Facet.FAIRNESS),
                    "자기 이익을 먼저 고려해도 상대의 부담을 줄이고 선택권과 공정성을 지키는 모습입니다."))
            }
            if (e.high(Facet.DECEPTION) && e.low(Facet.DISCOMFORT) && e.high(Facet.HONESTY) && e.high(Facet.TRUST)) {
                add(e.withMetric(listOf(Facet.DECEPTION, Facet.DISCOMFORT, Facet.HONESTY, Facet.TRUST),
                    "사실과 다른 말을 한 경험과 달리, 불리한 사실을 전하고 약속을 지키는 행동도 자주 나타납니다."))
            }
            if (e.high(Facet.PERSPECTIVE) && e.low(Facet.VERIFY) && e.high(Facet.CARE)) {
                add(e.withMetric(listOf(Facet.PERSPECTIVE, Facet.VERIFY, Facet.CARE),
                    "상대의 입장을 살피고 돕지만, 실제 감정이나 필요를 직접 확인하는 행동은 드뭅니다."))
            }
        }
        if (q7extra.isNotEmpty()) {
            val item = base[6]
            // When both distinct concerns occur, retain both; otherwise select one cross-pattern.
            // Q2–Q6 already contain the individual measured facets.
            val boundary = item.paragraphs.last()
                .replace("35문항의 자기보고", "기본 검사와 생활 지표의 자기보고")
            val synthesis = q7extra.take(if (unfairConcern && trustConcern) 2 else 1).joinToString(" ")
            rows[6] = item.copy(paragraphs = listOf(item.paragraphs.first(), synthesis, boundary))
        }
        return rows
    }
}
