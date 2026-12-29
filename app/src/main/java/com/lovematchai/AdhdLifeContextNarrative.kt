// App page: 테스트검사 (137) — ADHD 독립 생활지표 서술
package com.lovematchai

import com.lovematchai.AdhdLifeContextBank.Facet
import com.lovematchai.AdhdLifeContextBank.Finding
import com.lovematchai.AdhdLifeContextBank.Frequency

/** Only complete three-scene facets are used; unequal contexts are not causal or normative comparisons. */
internal object AdhdLifeContextNarrative {
    private class Evidence(private val findings: Map<Facet, Finding>) {
        fun has(f: Facet) = findings.containsKey(f)
        fun high(f: Facet) = findings[f]?.frequency == Frequency.HIGH
        fun low(f: Facet) = findings[f]?.frequency == Frequency.LOW
        fun text(f: Facet) = findings[f]?.evidence
        fun pair(a: Facet, b: Facet, hh: String, hl: String, lh: String, ll: String, mixed: String,
                 onlyA: String, onlyB: String): String? {
            val first = findings[a]
            val second = findings[b]
            if (first == null && second == null) return null
            if (first == null) return "$onlyB (추가 응답: ${second!!.evidence})."
            if (second == null) return "$onlyA (추가 응답: ${first.evidence})."
            val interpretation = when {
                high(a) && high(b) -> hh
                high(a) && low(b) -> hl
                low(a) && high(b) -> lh
                low(a) && low(b) -> ll
                else -> mixed
            }
            return "$interpretation (추가 응답: ${first.evidence} · ${second.evidence})."
        }
        fun single(f: Facet, high: String, low: String, mixed: String): String? {
            val item = findings[f] ?: return null
            val sentence = when (item.frequency) {
                Frequency.HIGH -> high
                Frequency.LOW -> low
                Frequency.MIXED -> mixed
            }
            return "$sentence (${item.evidence})."
        }
    }

    fun enrich(base: List<AdhdCuriosityProfessionalReport.Item>, findings: Map<Facet, Finding>): List<AdhdCuriosityProfessionalReport.Item> {
        if (findings.isEmpty()) return base
        val e = Evidence(findings)
        val delay = e.pair(Facet.DELAY, Facet.URGENCY,
            "해야 한다는 것을 알면서도 미루다가 마감이 다가오면 첫 동작을 시작하는 모습이 자주 겹칩니다. 평소 미루는 과정과 촉박할 때 실제로 움직이는 과정은 구분됩니다",
            "미루는 장면이 반복되지만 마감이 가까워졌다고 해서 쉽게 시작하는 편은 아닙니다. 마감 알림 하나만으로는 부족할 수 있습니다",
            "평소 미루는 경험은 적지만 마감이 다가왔을 때 해야 할 일을 시작하는 모습은 자주 나타납니다. 촉박함이 꼭 평소 지연을 뜻하지는 않습니다",
            "평소 착수 지연과 마감 직전 착수가 모두 드문 편입니다. 마감에 의존해 첫발을 떼는 모습이 뚜렷하지 않습니다",
            "일을 미루는 정도와 마감 직전 착수는 상황마다 다릅니다. 일의 종류나 남은 시간에 따라 시작이 달라질 수 있습니다",
            "해야 할 일을 미루는 세 장면을 따로 확인했습니다. 마감 임박의 효과는 아직 비교할 수 없습니다",
            "마감이 임박한 때 실제로 시작하는 세 장면을 확인했습니다. 평소 지연 정도는 별도 근거가 필요합니다")
        val interest = e.pair(Facet.INTEREST, Facet.ROUTINE,
            "재미있는 일과 반복적인 일 모두 집중을 이어 가는 장면이 많습니다. 흥미가 없어도 정한 구간을 마치는 힘을 보여 주는 응답입니다",
            "좋아하는 일에는 주의가 오래 머무르는 경험이 많지만 단조로운 일에서는 정한 구간을 이어 가기 어렵습니다. 재미와 진척이 보이는지에 따라 집중의 모습이 달라질 수 있습니다",
            "오히려 반복 과제를 이어 가는 경험이 많고 좋아하는 활동에서는 주의가 자주 옮겨 가는 편입니다. 재미만으로 집중을 설명하기는 어렵습니다",
            "좋아하는 일과 반복적인 일 모두 정한 범위까지 집중을 이어 가는 경험이 적습니다. 관심이 있다는 사실만으로 집중이 쉽게 유지되는 것은 아닙니다",
            "흥미로운 활동과 단조로운 과제에서 집중을 유지하는 모습이 섞여 있습니다. 어느 한쪽에서 늘 잘한다고 보기는 어렵습니다",
            "좋아하는 활동에서 집중을 이어 가는 빈도를 별도로 확인했습니다. 단조로운 과제의 응답이 충분하면 비교할 수 있습니다",
            "재미가 적은 반복 과제를 이어 가는 빈도를 확인했습니다. 좋아하는 활동의 집중과는 아직 비교할 수 없습니다")
        val memory = e.pair(Facet.BELONGINGS, Facet.SCHEDULE,
            "물건의 위치·준비와 일정·약속을 챙기는 두 상황에서 실수가 반복됩니다. 열쇠를 두고 나오는 일과 약속 시간 자체를 놓치는 일은 서로 다른 과정입니다",
            "필요한 물건을 놓치거나 위치를 찾는 경험은 잦은데 약속 시간 자체를 놓치는 경험은 적습니다. 외출할 때 챙겨야 하는 물건의 흐름에서 부담이 더 구체적으로 드러납니다",
            "물건을 놓치는 경험은 적지만 일정이나 해야 할 일을 잊는 장면은 자주 나타납니다. 물건을 정리하는 것보다 시간을 기억해 두는 과정에 주목할 만합니다",
            "물건과 일정을 놓치는 경험이 모두 적습니다. 현재의 정리 습관이나 기억을 돕는 방법을 잘 유지할 수 있는 단서입니다",
            "어떤 물건이나 일정에서는 실수가 있고 다른 장면은 수월합니다. 기억 전체가 아니라 실제로 놓치는 상황을 구별할 필요가 있습니다",
            "외출 준비와 물건 위치를 놓치는 장면의 빈도를 별도로 확인했습니다",
            "약속·해야 할 일·정기 일정에서 기억 실수가 생기는 빈도를 별도로 확인했습니다")
        val distraction = e.pair(Facet.EXTERNAL, Facet.INTERNAL,
            "주변 알림이나 소리뿐 아니라 조용한 곳에서 떠오르는 생각에도 주의가 흔들리는 편입니다. 바깥 소리를 없애도 머릿속 생각이 남는 두 가지 경험이 함께 나타납니다",
            "주변 알림·소리·움직임에 주의가 옮겨 가는 장면이 많지만 조용한 곳에서 생각 때문에 흐름이 끊기는 경험은 적습니다. 외부 환경을 정리하는 방법이 우선 실험할 만한 단서입니다",
            "주변 알림이나 소리의 영향은 적지만 조용한 상태에서도 생각이나 걱정이 끼어드는 장면이 자주 나타납니다. 책상 주변을 정리하는 것만으로는 설명되지 않는 부분입니다",
            "외부 자극과 내부 생각 때문에 집중 흐름이 끊기는 경험이 모두 적습니다. 특정 과제에서 힘들다면 그 과제의 길이와 진행 방식도 살펴볼 만합니다",
            "외부 자극과 머릿속 생각의 영향이 장면마다 섞여 있습니다. 두 가지 방해를 한 가지 문제로 묶지 않는 편이 좋습니다",
            "알림·소리·움직임에 주의가 옮겨 가는 경험을 직접 확인했습니다. 내부 생각의 영향은 아직 비교하지 않았습니다",
            "조용한 곳에서 떠오르는 생각이나 걱정 때문에 흐름이 끊기는 경험을 따로 확인했습니다. 외부 자극은 아직 비교하지 않았습니다")
        val motivation = e.pair(Facet.DESIRE, Facet.INITIATION,
            "하고 싶은 마음도 자주 생기고 계획한 때 실제 첫 행동을 시작하는 경험도 많습니다. 마음과 행동이 연결되는 장면을 이미 갖고 있는 모습입니다",
            "해내고 싶은 마음은 자주 있지만 정한 때에 첫 행동을 실행하는 경험은 적습니다. 마음이 없어서 안 하는 것과 마음은 있는데 행동이 늦어지는 것은 다릅니다",
            "해내고 싶은 마음을 느끼는 빈도는 낮지만 실제 첫 행동은 비교적 자주 시작합니다. 일이 재미있지 않아도 정한 일을 실행하는 장면이 있다는 뜻입니다",
            "수행 의욕과 실제 착수 경험이 모두 적은 쪽입니다. 지금의 과제에 대한 관심, 생활 부담과 쉬는 조건을 별도로 살펴볼 만합니다",
            "하고 싶은 마음과 실제 첫 행동이 항상 같이 움직이지는 않습니다. 각 과제의 의미와 구체적인 시작 조건을 나누어 살펴볼 만합니다",
            "맡은 일과 목표를 해내고 싶은 마음의 빈도를 확인했습니다. 실제 착수 경험이 부족해 둘의 차이는 아직 비교하지 않습니다",
            "계획한 시간에 실제 첫 행동을 하는 빈도를 확인했습니다. 수행 의욕의 응답이 부족해 마음 자체를 해석하지 않습니다")
        val recovery = e.pair(Facet.RESUME, Facet.COMPLETION,
            "일이 중단되어도 돌아오고 마지막 단계까지 끝내는 경험이 많습니다. 실행을 시작한 뒤 이어 가는 방법은 이미 갖고 있을 가능성이 있습니다",
            "중단 후 다시 돌아오는 경험은 많지만 마무리 행동은 적습니다. 흐름을 되찾는 것과 마지막 확인·제출은 구분됩니다",
            "중단 후 돌아오는 경험은 적지만 시작한 일의 마무리 경험은 많습니다. 일을 자주 끊지 않는 환경이 자신에게 맞는지 확인해 보세요",
            "중단 뒤 복귀와 마무리 행동이 모두 적은 편입니다. 지금 하던 위치와 다음 동작을 남기는 방법을 시험해 볼 가치가 있습니다",
            "중단 후 복귀와 마지막 확인의 경험이 장면마다 다릅니다. 일이 멈춘 뒤 무엇을 해야 하는지가 보이는 환경을 찾아볼 수 있습니다",
            "중단되었던 작업을 다시 이어 가는 경험의 빈도를 확인했습니다",
            "시작한 일을 마지막 단계까지 끝내는 경험을 따로 확인했습니다")
        val impact = e.single(Facet.IMPACT,
            "시간 손실과 약속 조정, 맡은 일의 지장처럼 실제 생활에 영향을 받은 경험이 자주 나타납니다. 어떤 상황이 얼마나 반복되는지 기록해 두면 도움이 됩니다",
            "추가로 확인한 시간·약속·책임 장면에서 실제 지장이 생긴 경험은 적었습니다. 어려움을 느끼는 정도와 생활에 나타난 영향을 구분할 수 있는 단서입니다",
            "생활에 지장이 생긴 경험은 장면마다 다릅니다. 일상에서 반복되는 구체적인 영향부터 살펴볼 만합니다")
        val conditions = e.pair(Facet.MOOD, Facet.SLEEP,
            "기분이 달라지거나 잠을 충분히 자지 못한 때 집중이 흔들리는 경험이 모두 자주 나타납니다. 평소 모습과 컨디션이 좋지 않은 날의 모습을 나누어 볼 만합니다",
            "기분의 변화와 집중 흔들림이 함께 나타난 장면이 많고 수면 부족 상황에서는 그런 경험이 적습니다. 두 조건을 따로 관찰하는 것이 좋겠습니다",
            "잠을 설친 때 집중이 더 흔들리는 장면이 많고 기분 변화 상황에서는 그런 경험이 적습니다. 쉬었을 때와 피곤한 날을 구별해 볼 만합니다",
            "기분 변화나 잠을 설친 때 집중이 더 흔들리는 경험은 모두 적습니다. 현재 응답에서는 두 조건과 집중 변화의 연결이 뚜렷하지 않습니다",
            "기분과 수면 상태에 따른 집중 변화가 다양한 장면에서 섞여 있습니다. 어떤 조건이 먼저 달라지는지 기록하면 구체적으로 구별할 수 있습니다",
            "기분 변화와 함께 집중이 흔들린 경험을 별도로 확인했습니다. 원인을 확정하지는 않습니다",
            "잠을 충분히 자지 못했을 때 집중이 흔들린 경험을 확인했습니다. 원인을 확정하지는 않습니다")
        val structure = e.single(Facet.STRUCTURE,
            "목록·알림·작업 위치 같은 외부 장치가 도움이 된 경험이 많습니다. 스스로의 리듬을 만드는 데 이미 활용해 본 방법이 있다는 뜻입니다",
            "목록·알림·작업 환경을 바꿨을 때 도움이 된 경험은 적었습니다. 같은 방법을 일률적으로 권하기보다 자신에게 편한 조건을 찾아볼 수 있습니다",
            "목록이나 작업 환경의 도움은 상황에 따라 달랐습니다. 자신에게 도움이 됐던 구체적인 방법을 중심으로 유지할 만합니다")
        fun merge(index: Int, add: List<String>): AdhdCuriosityProfessionalReport.Item {
            val item = base[index]
            return if (add.isEmpty()) item else item.copy(paragraphs = item.paragraphs + add)
        }
        fun replace(index: Int, lead: String?, evidence: String, scene: String?): AdhdCuriosityProfessionalReport.Item {
            val item = base[index]
            return if (lead == null) item else item.copy(paragraphs = listOfNotNull(lead, scene, evidence))
        }
        val rows = base.toMutableList()
        // Q1: life impact and context, without changing original 30-item scores.
        rows[0] = merge(0, listOfNotNull(impact, conditions))
        if (delay != null) rows[1] = replace(1, delay,
            base[1].paragraphs.last(), "예를 들어 미뤄 둔 메일을 언제 처음 열었는지, 마감이 다가온 뒤에야 시작했는지를 구별하면 언제 첫 동작에 도움이 필요한지 더 쉽게 알 수 있습니다. 마감 전 몰입 시간이나 처리 속도를 측정한 값은 아닙니다.")
        if (interest != null) rows[2] = replace(2, interest,
            base[2].paragraphs.last(), "영상·취미와 단순 기록처럼 관심도가 다른 일을 떠올려 보세요. 집중이 잘 이어지는 조건을 단조로운 일에도 작은 목표나 눈에 보이는 진척으로 옮겨 보고, 실제 머문 시간은 별도로 관찰할 수 있습니다.")
        if (memory != null) rows[3] = replace(3, memory, base[3].paragraphs.last(),
            when {
                e.high(Facet.BELONGINGS) -> "외출 전에 물건의 자리가 정해져 있으면 기억을 매번 붙들어 둘 필요가 줄어들 수 있습니다. 실제로 무엇을 놓쳤는지 표시해 두는 것도 도움이 됩니다."
                e.high(Facet.SCHEDULE) -> "일정을 들은 직후 기록하고 다시 확인할 시점을 정해 보는 방법이 있습니다. 기억을 돕는 환경을 만드는 일은 능력 부족을 뜻하지 않습니다."
                else -> "잘 챙겼던 환경과 놓쳤던 환경의 차이를 돌아보면 필요한 도움을 구체적으로 찾을 수 있습니다."
            })
        if (distraction != null) rows[4] = replace(4, distraction,
            base[4].paragraphs.last().substringBefore("집중이 끊기는 응답은").trim(),
            when {
                e.high(Facet.EXTERNAL) && e.high(Facet.INTERNAL) -> "알림을 잠시 끄고 떠오르는 생각은 짧게 적어 둔 뒤 원래 일로 돌아오는 방법을 각각 시험해 보세요."
                e.high(Facet.EXTERNAL) -> "작업할 때 알림과 주변 소리를 줄인 조건을 비교해 보세요. 외부 자극에 주의가 옮겨 가는 순간을 구별할 수 있습니다."
                e.high(Facet.INTERNAL) -> "떠오르는 생각을 짧게 메모하고 지금 읽던 줄로 돌아오는 방법을 시험해 보세요. 조용한 곳에서도 생기는 방해를 다루는 방식입니다."
                else -> "집중이 흐트러진 때 어떤 상황이었는지 구체적으로 기록하면 두 경험을 구별하는 데 도움이 됩니다."
            })
        if (motivation != null) rows[5] = replace(5, motivation,
            base[5].paragraphs.last().substringBefore("의욕이나 게으름을").trim() +
                " 이 응답만으로 게으름이나 의지의 가치를 판정할 수는 없습니다.",
            "책상 앞에서 해내고 싶은 마음이 느껴지는 순간과 실제 첫 페이지를 펼치는 순간을 따로 떠올려 보세요. ${if (e.high(Facet.DESIRE) && e.low(Facet.INITIATION)) "시작 동작을 작게 정해 두는 방식이 이 차이와 잘 맞을 수 있습니다." else "마음이 생기기까지의 과정과 첫 행동에 필요한 조건은 서로 다를 수 있습니다."}")
        // Q7 integrates action, recovery and usable supports; it is not another symptom list.
        val synthesis = buildList {
            if (e.high(Facet.DELAY) && e.high(Facet.COMPLETION))
                add("미루는 경험이 자주 있지만 이미 시작한 일의 마무리 경험도 많습니다. 모든 실행 과정이 약한 것이 아니라 첫 단계를 돕는 조건을 발견하는 것이 중요해 보입니다.")
            if (e.high(Facet.INTEREST) && e.low(Facet.ROUTINE) && e.high(Facet.EXTERNAL))
                add("관심이 있는 활동에서는 집중이 이어지고 단조로운 작업과 외부 자극에서는 흔들리는 조합입니다. 과제 조건과 환경을 각각 바꿔 보며 자신의 집중 방식에 맞는 조합을 찾아볼 만합니다.")
            if (e.high(Facet.DESIRE) && e.low(Facet.INITIATION) && e.high(Facet.RESUME))
                add("해내고 싶은 마음과 첫 행동은 엇갈리지만 일단 끊긴 뒤 돌아오는 경험은 많습니다. 시작이 어려운 것과 실행 능력 전체가 부족한 것은 구별해야 합니다.")
        }
        val extra = listOfNotNull(recovery, structure) + synthesis
        if (extra.isNotEmpty()) {
            val item = base[6]
            rows[6] = item.copy(paragraphs = item.paragraphs.dropLast(1) + extra + item.paragraphs.last().replace("30개 생활 응답에서", "기존 30개와 유효한 보강 생활 응답에서"))
        }
        return rows
    }
}
