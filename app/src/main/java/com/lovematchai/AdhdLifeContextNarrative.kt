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
            if (first == null) return second!!.let { "${partial(it)} $onlyB (추가 응답: ${it.evidence})." }
            if (second == null) return "${partial(first)} $onlyA (추가 응답: ${first.evidence})."
            val interpretation = when {
                high(a) && high(b) -> hh
                high(a) && low(b) -> hl
                low(a) && high(b) -> lh
                low(a) && low(b) -> ll
                else -> mixed
            }
            return "$interpretation (추가 응답: ${first.evidence} · ${second.evidence})."
        }
        private fun partial(item: Finding): String = when (item.frequency) {
            Frequency.HIGH -> "${item.facet.label}의 빈도가 높은 편입니다."
            Frequency.LOW -> "${item.facet.label}의 빈도가 낮은 편입니다."
            Frequency.MIXED -> "${item.facet.label} 빈도는 상황마다 다릅니다."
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

    fun enrich(base: List<AdhdCuriosityProfessionalReport.Item>, findings: Map<Facet, Finding>, originalBelongings: List<Int>, originalSchedule: Int): List<AdhdCuriosityProfessionalReport.Item> {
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
            "좋아하는 일에는 주의가 오래 머무르는 경험이 많지만 단조로운 일에서는 정한 구간을 이어 가기 어렵습니다. 관심을 끄는 과제와 스스로 주의를 붙들어야 하는 과제에서 서로 다른 모습이 나타납니다",
            "오히려 반복 과제를 이어 가는 경험이 많고 좋아하는 활동에서는 주의가 자주 옮겨 가는 편입니다. 재미만으로 집중을 설명하기는 어렵습니다",
            "좋아하는 일과 반복적인 일 모두 정한 범위까지 집중을 이어 가는 경험이 적습니다. 관심이 있다는 사실만으로 집중이 쉽게 유지되는 것은 아닙니다",
            "흥미로운 활동과 단조로운 과제에서 집중을 유지하는 모습이 섞여 있습니다. 어느 한쪽에서 늘 잘한다고 보기는 어렵습니다",
            "좋아하는 활동에서 집중을 이어 가는 빈도를 별도로 확인했습니다. 단조로운 과제의 응답이 충분하면 비교할 수 있습니다",
            "재미가 적은 반복 과제를 이어 가는 빈도를 확인했습니다. 좋아하는 활동의 집중과는 아직 비교할 수 없습니다")
        val memory = e.pair(Facet.BELONGINGS, Facet.SCHEDULE,
            "물건의 위치·준비와 일정·약속을 챙기는 두 상황에서 실수가 반복됩니다. 열쇠를 두고 나오는 일과 약속 시간 자체를 놓치는 일은 서로 다른 과정입니다",
            "필요한 물건을 놓치거나 위치를 찾는 경험은 잦은데 최근 석 달 동안 일정이나 약속을 잊는 경험은 적습니다. 외출할 때 챙겨야 하는 물건의 흐름에서 부담이 더 구체적으로 드러납니다",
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
            "해내고 싶은 마음은 자주 있지만 정한 때에 첫 행동을 실행하는 경험은 적습니다. 마음은 있는데 행동이 늦어지는 모습이므로, 의욕과 실행을 하나의 성실함으로 평가하기에는 맞지 않습니다",
            "해내고 싶은 마음을 느끼는 빈도는 낮지만 실제 첫 행동은 비교적 자주 시작합니다. 일이 재미있지 않아도 정한 일을 실행하는 장면이 있다는 뜻입니다",
            "수행 의욕과 실제 착수 경험이 모두 적은 쪽입니다. 지금의 과제에 대한 관심, 생활 부담과 쉬는 조건을 별도로 살펴볼 만합니다",
            "하고 싶은 마음과 실제 첫 행동이 항상 같이 움직이지는 않습니다. 각 과제의 의미와 구체적인 시작 조건을 나누어 살펴볼 만합니다",
            "맡은 일과 목표를 해내고 싶은 마음의 빈도를 확인했습니다. 실제 착수 경험이 부족해 둘의 차이는 아직 비교하지 않습니다",
            "계획한 시간에 실제 첫 행동을 하는 빈도를 확인했습니다. 수행 의욕의 응답이 부족해 마음 자체를 해석하지 않습니다")
        val recovery = e.pair(Facet.RESUME, Facet.COMPLETION,
            "중단된 일을 다시 이어 가고 마지막 단계까지 끝내는 경험이 많습니다. 작업의 흐름을 되찾고 완성하는 힘은 활용할 수 있는 자원입니다",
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
            "목록·알림·작업 위치를 활용했을 때 도움이 된 경험도 많습니다. 기억하거나 결심하는 데만 의존하지 않고 환경을 정리하는 방식이 도움이 됐다는 단서입니다",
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
            base[2].paragraphs.last(), when {
                e.high(Facet.INTEREST) && e.low(Facet.ROUTINE) ->
                    "가령 좋아하는 영상은 다음 편이 궁금해 자연스럽게 이어 보지만, 끝이 잘 보이지 않는 서류 작업에서는 마음이 다른 곳으로 향할 수 있습니다. 결과에 가까워지는 느낌이 다를 수 있는 장면입니다. 반복 작업에서도 한 구간이 끝났음을 눈으로 확인하게 만들면 자신에게 맞는 집중 조건을 찾는 데 도움이 될 수 있습니다."
                e.low(Facet.INTEREST) && e.high(Facet.ROUTINE) ->
                    "좋아하는 영상도 중간에 다른 내용으로 넘어갈 수 있는 반면, 정해진 칸을 채우는 기록 업무에는 주의가 머물 수 있습니다. 흥미 외에도 순서가 분명하고 끝이 보이는 조건이 자신에게 맞는지 살펴볼 만합니다."
                e.high(Facet.INTEREST) && e.high(Facet.ROUTINE) ->
                    "재미있는 영상뿐 아니라 정해진 분량의 기록도 끝까지 해낼 수 있는 모습입니다. 관심과 반복 과제 양쪽에서 유지되는 집중은 활용할 만한 생활 자원입니다."
                e.low(Facet.INTEREST) && e.low(Facet.ROUTINE) ->
                    "재미있는 취미라도 자주 다른 활동으로 옮겨 가고, 단순한 기록 작업도 흐름을 붙들기 어려울 수 있습니다. 흥미만 바꾸기보다 작업 길이나 주변 조건을 하나씩 조정해 보는 편이 적절합니다."
                else -> "영상·취미와 단순 기록처럼 관심도가 다른 일에서 어느 구간까지 집중이 이어지는지 살펴보세요. 실제 머문 시간과 작업의 길이, 진척이 보였는지는 별도로 관찰할 수 있습니다."
            })
        // Different original and supplementary scene scales must not be treated as equivalent.
        val memoryDifferences = buildList {
            if ((originalSchedule >= 3 && e.low(Facet.SCHEDULE)) || (originalSchedule <= 1 && e.high(Facet.SCHEDULE)))
                add("기본 검사의 일정 기억 한 장면과 보강 일정·약속 지표는 방향이 다릅니다. 한 장면의 어려움과 최근 3개월 여러 생활 상황의 실수 빈도는 같은 측정이 아닙니다. 어떤 일정에서 실제로 놓치는 일이 생기는지 구분해 볼 만합니다.")
            if ((originalBelongings.all { it >= 3 } && e.low(Facet.BELONGINGS)) ||
                (originalBelongings.all { it <= 1 } && e.high(Facet.BELONGINGS)))
                add("기본 검사의 물건 챙기기 두 장면과 보강 물건 위치·준비 실수의 방향이 다릅니다. 준비 과정의 부담과 실제로 놓치거나 다시 찾게 되는 빈도를 구별해 해석하는 편이 정확합니다.")
        }
        if (memory != null) rows[3] = replace(3, memory, (listOf(base[3].paragraphs.last()) + memoryDifferences).joinToString(" "),
            when {
                e.high(Facet.BELONGINGS) -> "열쇠를 내려놓은 곳이 기억나지 않거나 나선 뒤 필요한 물건이 떠오르는 상황에서는, 다시 확인하고 찾는 일이 늘어날 수 있습니다. 물건을 찾고 준비하는 과정에 초점을 맞추면 어떤 순간에 기억 부담을 줄일 수 있을지 구체적으로 보입니다. 출입문 근처의 고정된 보관 장소처럼 물건의 흐름을 단순하게 만드는 방법을 시험해 볼 만합니다."
                e.high(Facet.SCHEDULE) -> "약속 시간이나 해야 할 일을 머릿속에만 남겼다가 다음 활동으로 넘어갈 때 놓칠 수 있습니다. 물건의 위치를 정하는 방법과 달리, 일정을 들은 직후 기록하고 필요한 시간에 다시 확인할 수 있도록 만드는 편이 적합할 수 있습니다."
                else -> "잘 챙겼던 환경과 놓쳤던 환경의 차이를 돌아보면 필요한 도움을 구체적으로 찾을 수 있습니다."
            })
        if (distraction != null) rows[4] = replace(4, distraction,
            base[4].paragraphs.last().substringBefore("집중이 끊기는 응답은").trim(),
            when {
                e.high(Facet.EXTERNAL) && e.high(Facet.INTERNAL) -> "책을 읽다 알림에 눈길이 가고, 알림을 꺼도 머릿속에서 다른 이야기가 이어질 수 있습니다. 밖에서 오는 방해와 안에서 생기는 방해가 모두 있으므로, 책상 주변을 정리하는 것과 떠오른 생각을 잠시 메모해 두는 방식을 따로 시험해 보세요. 어느 조건에서 읽던 내용으로 돌아오기 쉬운지 비교할 수 있습니다."
                e.high(Facet.EXTERNAL) -> "예를 들어 한 페이지를 읽는 동안 휴대전화가 울리거나 옆에서 대화가 들리면, 읽던 줄을 다시 찾아야 할 수 있습니다. 이때 마음속에서 다른 생각이 떠오르는 문제와 주변 환경 때문에 흐름이 끊기는 문제는 다릅니다. 알림을 잠시 끄고 주변 움직임을 줄였을 때 같은 분량의 작업을 얼마나 이어 갈 수 있는지 비교하면 도움이 되는 환경을 구체적으로 찾을 수 있습니다."
                e.high(Facet.INTERNAL) -> "조용한 책상에서도 읽던 내용과 무관한 계획이나 걱정이 떠오르면, 시선은 책에 있지만 이야기의 흐름이 사라질 수 있습니다. 주변 소리만 없애서는 해결되지 않는 부분입니다. 떠오른 생각을 짧게 메모해 나중에 다루고, 지금 읽던 줄로 돌아오는 방법을 시험해 볼 만합니다."
                else -> "읽거나 설명을 듣는 상황에서 흐름이 끊겼다면 주변 자극, 떠오른 생각, 과제의 길이를 각각 구별해 보세요. 두 종류의 방해가 모두 낮거나 한쪽 지표만 있는 경우에도 긴 내용을 따라가는 부담은 별개의 문제일 수 있습니다."
            })
        if (motivation != null) rows[5] = replace(5, motivation,
            base[5].paragraphs.last().substringBefore("의욕이나 게으름을").trim() +
                " 이 응답만으로 게으름이나 의지의 가치를 판정할 수는 없습니다.",
            when {
                e.high(Facet.DESIRE) && e.low(Facet.INITIATION) ->
                    "책상 앞에서 목표를 이루고 싶은 마음이 크더라도 실제 첫 페이지가 쉽게 열리지는 않을 수 있습니다. 의욕은 목적지를 정하는 나침반에 가깝고, 실행은 그 방향으로 발을 내딛는 별개의 과정입니다. 원하는 만큼 행동하지 못했다는 사실을 자신의 마음이나 가치가 부족하다는 증거로 삼기보다, 실제로 행동하기 쉬웠던 조건을 찾아보는 편이 좋습니다."
                e.low(Facet.DESIRE) && e.high(Facet.INITIATION) ->
                    "일에 마음이 크게 끌리지 않더라도 정해 둔 시간에 첫 동작을 시작할 수 있습니다. 하고 싶은 마음에만 의존하지 않고 일정이나 역할에 따라 움직이는 경험은 활용할 만한 자원입니다."
                e.high(Facet.DESIRE) && e.high(Facet.INITIATION) ->
                    "원하는 일을 정하고 계획한 시점에 행동으로 옮기는 과정이 비교적 잘 연결됩니다. 다른 과제에서 어려움이 생기더라도 이때의 조건을 살펴볼 가치가 있습니다."
                e.low(Facet.DESIRE) && e.low(Facet.INITIATION) ->
                    "마음이 생기는 빈도와 계획한 때 행동하는 빈도가 함께 낮습니다. 지금 맡은 일의 의미나 피로, 부담과 쉬는 조건을 나누어 살펴보는 편이 단순한 자기 비난보다 유용합니다."
                else -> "마음이 생기기까지의 과정과 정해 둔 때 행동하기까지의 조건은 서로 다를 수 있습니다. 두 가지가 모두 확인되지 않았다면 의욕과 실행 사이의 차이를 단정하지 않습니다."
            })
        // Q7 adds recovery and environmental resources. Avoid re-listing Q2–6.
        val extra = listOfNotNull(recovery, structure)
        if (extra.isNotEmpty()) {
            val item = base[6]
            val core = when {
                e.high(Facet.DELAY) && e.high(Facet.COMPLETION) && e.high(Facet.RESUME) ->
                    "당신에게 필요한 도움은 실행의 전 과정을 대신해 주는 것보다, 첫 단계에서 흐름을 만들고 다시 이어 갈 수 있게 돕는 데 초점을 맞출 만합니다."
                e.high(Facet.INTEREST) && e.low(Facet.ROUTINE) && e.high(Facet.EXTERNAL) ->
                    "집중을 일률적으로 높이려 하기보다 과제의 특성과 작업 환경을 구분해 자신에게 맞는 조건을 만드는 편이 구체적입니다."
                recovery != null -> "단순한 어려움의 크기뿐 아니라 중단된 일을 어떻게 되찾고 마무리하는지를 함께 살펴보면 필요한 도움의 위치가 더 분명해집니다."
                else -> item.paragraphs.first()
            }
            rows[6] = item.copy(paragraphs = listOf(core, extra.joinToString(" ")) +
                item.paragraphs.last().replace("30개 생활 응답에서", "기존 30개와 유효한 보강 생활 응답에서"))
        }
        return rows
    }
}
