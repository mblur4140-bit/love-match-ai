// App page: 테스트검사 (137) — 사이코패스 관련 자기보고 전문 시험판
package com.lovematchai

import kotlin.math.roundToInt

/** Independent, read-only trial. No diagnostic, population norm or violence/risk inference. */
internal object PsychopathyCuriosityProfessionalReport {
    internal data class Item(val questionId: String?, val paragraphs: List<String>,
        val references: List<TrialQuestionReference> = emptyList()) {
        val body: String get() = paragraphs.joinToString("\n\n")
    }
    private enum class Pattern { LOW, HIGH, MIXED }
    private data class Group(val label: String, val values: List<Int>) {
        val high get() = values.count { it >= 3 }
        val low get() = values.count { it <= 1 }
        val middle get() = values.count { it == 2 }
        val percent get() = (values.average() * 25).roundToInt()
        val pattern get() = when {
            high * 2 > values.size && low == 0 -> Pattern.HIGH
            low * 2 > values.size && high == 0 -> Pattern.LOW
            else -> Pattern.MIXED
        }
        val evidence get() = "$label ${percent}% (${values.size}개 중 높은 선택 ${high}개, 낮은 선택 ${low}개, 상황별 선택 ${middle}개)"
        val score get() = "$label ${percent}%"
    }
    private val bank get() = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)
    private fun id(n: Int) = "PSY-${n.toString().padStart(2, '0')}"
    fun generate(report: ArchivedAssessmentReport, lifeAnswers: Map<String, Int?> = emptyMap()): List<Item>? {
        if (report.route != 116 || report.preview || report.sample) return null
        val questions = bank
        if (questions.size != 35 || report.answered != 35 || report.total != 35 || report.answerEvidence.size != 35) return null
        val byId = report.answerEvidence.associateBy { it.questionId }
        if (byId.keys != questions.map { it.id }.toSet()) return null
        val signals = linkedMapOf<String, Int>()
        for (q in questions) {
            val e = byId[q.id] ?: return null
            val raw = e.interpretedScore ?: return null
            if (!raw.isFinite() || raw !in 0.0..4.0 || raw != raw.toInt().toDouble() ||
                e.metric != EvidenceMetric.ENDORSED_BEHAVIOR.name || e.meaning != "SELF_REPORT" ||
                e.prompt != q.prompt || e.selectedScores != listOf(raw) ||
                e.selectedTexts.size != 1 || q.choices.none { it.signal.toDouble() == raw && it.text == e.selectedTexts.single() }) return null
            signals[q.id] = raw.toInt()
        }
        return fromVerifiedSignals(signals, lifeAnswers)
    }
    internal fun fromVerifiedSignals(signals: Map<String, Int>, lifeAnswers: Map<String, Int?> = emptyMap()): List<Item>? {
        if (signals.keys != (1..35).map(::id).toSet() || signals.values.any { it !in 0..4 }) return null
        fun group(label: String, vararg ids: Int) = Group(label, ids.map { signals.getValue(id(it)) })
        val self = group("자기중심성 관련 선택",1,2,3,4,5,6,7,28,29)
        val reward = group("물질·보상 지향 관련 선택",8,9,10,11,12,13,14,30,31)
        val cold = group("냉담성 관련 선택",15,16,17,18,19,20,21,32,33)
        val impulse = group("충동성 관련 선택",22,23,24,25,26,27,34,35)
        val domains = listOf(self,reward,cold,impulse)
        val responseToDistress = group("속상함·곤란·도움 요청 장면",15,16,18,20,32)
        val harmResponse = group("상처·불편을 알게 된 장면",5,17,28,33)
        val fairness = group("공정성·상대 부담 장면",8,11,28,29)
        val trust = group("눈앞의 이익과 장기 신뢰 선택",31)
        val perspective = group("다른 입장·곤란한 상대 장면",19,32)
        val strong = domains.filter { it.pattern == Pattern.HIGH }
        val low = domains.filter { it.pattern == Pattern.LOW }
        val domainScores = domains.joinToString(" · ") { it.score }
        val distressSummary = when (responseToDistress.pattern) {
            Pattern.HIGH -> "힘든 사람을 마주할 때 감정이나 불편을 먼저 살피기보다 사실·해결책 또는 자신의 일을 앞세우는 선택이 반복됩니다."
            Pattern.LOW -> "힘든 사람의 상황을 살피거나 도움을 고려하는 선택이 여러 장면에 나타납니다."
            Pattern.MIXED -> "힘든 사람을 대할 때 상대 입장을 살피는 장면과 자신의 판단을 우선하는 장면이 섞여 있습니다."
        }
        val q1Lead = when {
            strong.isNotEmpty() ->
                "${domainScores}라는 결과에서는 ${strong.joinToString("·") { it.label }} 영역에서 높은 방향의 선택이 반복됩니다. 각 비율은 해당 영역의 자기보고 선택을 최대점 대비로 나타내므로 서로 다른 영역의 우열을 뜻하지 않습니다. 어떤 상황에서 그러한 반응이 나타나는지 구체적으로 살펴볼 만합니다. 이 검사로 사이코패스 여부를 판정할 수는 없습니다."
            low.size == domains.size ->
                "${domainScores}라는 결과에서는 네 영역 모두 높은 방향의 선택이 드물게 나타납니다. 각 비율은 서로 다른 상황에서의 자기보고 선택을 나타내며, 낮은 값만으로 특정 성향의 유무나 사람의 가치를 판단할 수는 없습니다."
            else ->
                "${domainScores}입니다. $distressSummary 각 비율은 해당 영역 안의 선택을 요약하며 서로 다른 영역의 우열을 뜻하지 않습니다. 이 검사로 사이코패스 여부를 판정할 수는 없습니다."
        }
        val q1Scene = when {
            self.pattern == Pattern.HIGH && reward.pattern == Pattern.LOW ->
                "공동 계획에서 자신의 목표를 앞에 두는 모습이 반복되지만, 보상이나 이익이 걸린 상황에서는 높은 방향의 선택이 적었습니다. 자신이 원하는 방향을 정하는 모습과 보상을 우선하는 모습이 반드시 함께 나타나는 것은 아니라는 단서입니다. 친구들과 여행지를 정할 때 자신이 가고 싶은 곳을 적극적으로 제안하더라도 경비를 나눌 때 자신의 몫을 공평하게 부담할 수 있는 모습입니다."
            self.pattern == Pattern.LOW && cold.pattern == Pattern.HIGH ->
                "공동 목표와 상대의 여건을 고려하는 선택이 많은 동시에, 속상한 사람에게 반응하는 상황에서는 감정이나 불편을 뒤로 미루는 선택이 나타날 수 있습니다. 관계의 합의를 고려하는 일과 상대가 느끼는 감정에 반응하는 일은 따로 살펴볼 부분입니다. 회의에서는 모두의 일정을 고려해 시간을 정하지만, 동료가 속상한 일을 이야기하면 위로보다 해결책을 먼저 건넬 수도 있습니다."
            responseToDistress.pattern == Pattern.HIGH && impulse.pattern == Pattern.LOW ->
                "친구가 괴로운 일을 털어놓을 때 사실이나 해결 방안을 먼저 생각할 수 있지만, 자신의 중요한 선택에서는 결과를 확인하고 움직이는 모습을 보일 수 있습니다. 타인의 정서에 반응하는 방식과 행동을 결정하는 방식이 다르게 나타나는 조합입니다."
            cold.pattern == Pattern.HIGH && impulse.pattern == Pattern.LOW ->
                "상대가 속상해하는 장면에서 사실이나 자신의 일을 우선하는 선택이 반복되더라도 행동을 결정할 때에는 결과를 고려하는 선택이 많습니다. 정서적 반응과 결정 전에 멈추는 방식이 한 가지 모습으로 움직이지는 않습니다."
            impulse.pattern == Pattern.HIGH ->
                "감정이 올라오거나 시간이 급할 때 먼저 반응하는 선택이 나타났습니다. 그 순간에 어떻게 말하고 행동하는지와 평소 상대의 입장을 얼마나 고려하는지는 서로 다른 반응 방식이므로 각각 살펴보는 것이 중요합니다."
            low.size == domains.size ->
                "공동의 계획이 달라지거나 보상 조건이 바뀌는 순간에도 조정·확인을 선택하는 경우가 많습니다. 평소 갈등 상황에서 지키고 있는 기준과 행동을 이해하는 자료로 활용할 수 있습니다."
            else ->
                "팀에서 역할과 마감 일정을 다시 정하거나 친구가 힘든 이야기를 꺼내는 순간처럼, 함께하는 사람과 내 목표가 동시에 걸린 장면에서는 무엇을 먼저 고려하는지가 드러납니다. 자신의 몫을 계산하는 일, 상대의 부담을 확인하는 일, 필요한 도움을 묻는 일은 서로 다른 행동입니다."
        }
        val q2Lead = "속상하거나 곤란한 사람을 마주한 장면은 ${responseToDistress.percent}%로, " + when (responseToDistress.pattern) {
            Pattern.HIGH -> "상대가 힘든 모습을 보았을 때 감정이나 불편을 우선 살피기보다는 사실·해결 방법 또는 자신의 일을 앞세우는 방향의 선택이 반복되었습니다. 그렇다고 상대의 아픔을 실제로 느끼지 않는다고 단정할 수는 없습니다."
            Pattern.LOW -> "속상하거나 곤란한 상대를 마주했을 때 감정 신호를 알아차리고 가능한 범위에서 반응하는 방향의 선택이 많았습니다. 상대와 같은 슬픔을 얼마나 체감하는지는 이 자료만으로 확인할 수 없습니다."
            Pattern.MIXED -> "힘든 상대에게 반응하는 방식이 상황에 따라 달라집니다. 친구의 이야기를 들어 주는 때와 해결책을 먼저 찾는 때를 구별해 보는 것이 좋겠습니다."
        }
        val q3Lead = "내 말이나 선택이 상대에게 상처나 불편을 주었다는 사실을 알게 된 장면은 ${harmResponse.percent}%로, " + when (harmResponse.pattern) {
            Pattern.HIGH -> "상대에게 생긴 영향을 뒤로 미루는 방향의 반응이 반복되었습니다. 그 뒤 느끼는 미안함의 크기나 죄책감 자체를 측정한 결과는 아닙니다."
            Pattern.LOW -> "내 행동이 상대에게 영향을 주었다는 말을 들었을 때 상대의 입장과 필요한 대응을 고려하는 선택이 많았습니다. 잘못을 인정하는 태도와 그 뒤 느끼는 죄책감은 구별됩니다."
            Pattern.MIXED -> "상처와 불편을 알게 됐을 때 상대의 반응을 살피는 경우와 자신의 입장을 먼저 고려하는 경우가 섞여 있습니다. 실제로 어느 정도 미안했는지는 현재의 선택만으로 알 수 없습니다."
        }
        val q4Lead = "공동의 이익과 부담을 나누는 장면은 ${fairness.percent}%로, " + when(fairness.pattern) {
            Pattern.HIGH -> "자신에게 좋은 결과와 공동의 공정한 조건이 충돌할 때 상대의 부담보다 자신의 목표나 편의를 우선하는 방향의 선택이 나타났습니다. 실제로 사람을 이용했거나 부당하게 이득을 취했다고 추정하지는 않습니다."
            Pattern.LOW -> "공동의 부담이나 이익을 나눌 때 상대의 여건과 공정한 조건을 고려하는 방향의 선택이 많습니다. 이익에 관심을 갖는 사실과 다른 사람의 권리를 무시하는 행동은 구별됩니다."
            Pattern.MIXED -> "공동의 이익과 내 목표 사이에서 선택이 상황별로 달라지는 모습입니다. 이익을 얼마나 원하는지보다 상대가 감수하는 부담과 선택권을 함께 고려하는지를 구체적으로 살펴볼 만합니다."
        }
        val q5Lead = "눈앞의 이익과 장기 신뢰가 맞서는 장면은 ${trust.percent}%로, " + when (trust.pattern) {
            Pattern.HIGH -> "빠른 이익 쪽에 가까운 선택이 나타났습니다. 실제로 사실과 다른 말을 얼마나 자주 하는지, 그 뒤 마음이 얼마나 불편한지는 이 결과만으로 알 수 없습니다."
            Pattern.LOW -> "장기 결과를 고려하는 방향의 선택이 나타났습니다. 이 한 가지 선택만으로 거짓말 뒤 마음이 편한지, 사실대로 말하는 빈도를 알 수는 없습니다."
            Pattern.MIXED -> "이익과 신뢰가 충돌할 때 상황에 맞춰 결정하겠다는 방향을 선택하는 모습입니다. 거짓말 여부와 거짓말 뒤의 감정은 별도로 직접 확인해야 할 내용입니다."
        }
        val q6Lead = "다른 입장이나 곤란한 상대를 마주한 장면은 ${perspective.percent}%로, " + when (perspective.pattern) {
            Pattern.HIGH -> "의견이 다른 갈등이나 곤란한 사람을 만난 장면에서 상대 감정보다 사실 또는 자신의 일을 우선하는 방향의 선택이 나타났습니다. 상대의 감정을 정확히 읽는 능력 자체를 측정한 결과는 아닙니다."
            Pattern.LOW -> "다른 입장과 곤란한 사람을 만날 때 상대의 상황을 살피거나 반응하는 방향의 선택이 많습니다. 상대가 실제로 어떤 감정을 느끼는지 정확히 맞히는 능력과 이런 태도는 구별됩니다."
            Pattern.MIXED -> "상대의 관점을 고려하는 반응과 자신의 판단을 앞에 두는 반응이 함께 나타났습니다. 말과 행동에서 감정의 맥락을 읽는 실제 능력은 아직 직접 확인하지 않았습니다."
        }
        val q7Core = when {
            self.pattern == Pattern.HIGH && impulse.pattern == Pattern.LOW ->
                "자기 목표를 앞세우는 선택은 많지만 행동 전에 결과를 살피는 방향의 선택도 많습니다. 자신의 목표를 정하는 일과 그 목표를 어떻게 실행할지는 별개의 과정입니다."
            cold.pattern == Pattern.HIGH && self.pattern == Pattern.LOW ->
                "상대의 정서 신호에 반응하는 방식과 공동의 계획에서 합의를 고려하는 방식이 다르게 나타납니다. 같은 감정을 체감하는지와 실제로 공정하게 행동하는지를 독립적으로 보는 것이 중요합니다."
            reward.pattern == Pattern.HIGH && impulse.pattern == Pattern.HIGH ->
                "눈앞의 보상과 빠르게 행동하는 방향의 선택이 함께 나타납니다. 중요한 공동 선택에서는 자신에게 돌아올 이익과 다른 사람에게 돌아갈 결과를 나누어 확인할 수 있습니다."
            low.size == domains.size -> "네 영역에서 높은 방향의 선택이 드문 현재 자료에서는 상대와 합의점을 찾거나 장기 결과를 살피는 장면이 확인됩니다. 앞으로도 실제 갈등에서 그런 기준이 어떻게 유지되는지 돌아볼 만합니다."
            else -> "상대의 감정에 반응하는 방식, 공동의 조건을 결정하는 방식, 자신의 선택을 실행하는 방식은 한 사람이 관계 속에서 다르게 보일 수 있는 부분입니다."
        }
        val base = listOf(
            Item("PSY-01", listOf(q1Lead, q1Scene,
                "관계를 이해할 때에는 상대의 감정을 얼마나 크게 느끼는지만 보지 않고, 함께 결정할 때 상대의 선택권을 존중하는지와 자신의 행동이 상대에게 어떤 영향을 주는지도 구별하는 편이 좋습니다.",
                "이 수치는 임상 확률이나 일반 인구 순위가 아닙니다. 각 영역은 서로 다른 맥락의 자기보고 선택을 요약합니다.")),
            Item("PSY-02", listOf(q2Lead,
                "친구가 걱정을 이야기할 때 함께 마음이 무거워지는 경험과, 그 친구가 필요한 도움을 찾아 주는 행동은 같은 일이 아닙니다. 반응이 차분할 때에도 먼저 상대의 기분이나 원하는 도움을 확인해 볼 수 있습니다.",
                "이 측정치는 타인의 실제 감정을 함께 느낀 강도가 아니라 각 장면에서 선택한 반응 방향입니다.")),
            Item("PSY-03", listOf(q3Lead,
                "공동 작업에서 전달이 늦어 동료 일정이 밀렸다면, 처음에는 왜 늦었는지 설명하고 싶을 수 있습니다. 그러나 이후 밀린 부분을 맡아 처리하고 새 마감 시점을 합의하며 같은 지연을 막는 행동은 책임 인정과 수습을 보여 줍니다.",
                "책임을 인정하고 피해를 수습하는 행동은 마음속 죄책감과 다른 차원입니다. 실제로 무엇을 바로잡았는지, 같은 문제가 반복되지 않도록 무엇을 바꾸었는지를 함께 보면 더 구체적인 설명이 됩니다. 이 점수만으로 후회나 사과의 진정성을 단정하지 않습니다.")),
            Item("PSY-04", listOf(q4Lead,
                "친구와 여행 경비를 나누거나 팀 과제의 역할을 정할 때, 자신의 비용과 기여를 먼저 계산할 수 있습니다. 그렇더라도 상대가 그 조건에 동의했는지, 누가 더 많은 시간과 비용을 부담하는지 확인한다면 자기 이익을 고려하는 일과 부당하게 부담을 넘기는 일은 구별됩니다.",
                "공정성은 결과뿐 아니라 결정 전에 상대의 동의와 실제 부담을 확인하는 과정에서도 드러납니다. 실제 피해나 이용 행위를 이 결과만으로 단정할 수는 없습니다.")),
            Item("PSY-05", listOf(q5Lead,
                "예약 변경이나 업무 지연이 생겼을 때, 편의를 위해 사실을 흐리는 선택과 불리해도 사정을 알리고 약속을 다시 조정하는 선택은 다릅니다. 어떤 정보를 생략했고 어떻게 협의했는지 살펴보세요.",
                "눈앞의 이익을 택한 것만으로 거짓말을 단정할 수는 없습니다. 사실 전달과 약속 이행은 나누어 살펴야 합니다.")),
            Item("PSY-06", listOf(q6Lead,
                "회의에서 동료가 말수가 줄었을 때 업무량이 많아서인지, 앞선 대화에서 불편한 일이 있었는지 두 가지 이유를 떠올릴 수 있습니다. 가령 오늘 회의가 부담스러웠는지, 따로 이야기하고 싶은 일이 있는지 차분하게 물어볼 수 있습니다. 상대가 말한 이유가 자신의 예상과 다를 때 그 차이를 받아들이는 것도 이해의 한 과정입니다.",
                "상대의 입장을 고려하려는 태도만으로 감정을 정확히 읽는 능력을 판단할 수는 없습니다. 자신의 해석을 사실로 단정하지 않고 상대에게 직접 확인하는 과정이 함께 있을 때 오해를 줄일 수 있습니다.")),
            Item(null, listOf("네 영역은 관계의 기준, 보상 우선순위, 정서 반응, 행동 속도를 각각 보여 줍니다. $q7Core 한 장면을 전체 성격이나 모든 관계에 일반화하지 않는 것이 중요합니다.",
                "관계에서는 상대가 동의한 조건을 존중하는 것, 자신의 행동으로 생긴 영향을 인정하는 것, 필요하면 수습하는 것이 각각 중요한 부분입니다. 마음이 크게 흔들리는지보다 실제로 어떤 행동을 하는지 살펴보세요.",
                "이 소견은 자체 제작 검사와 생활 지표의 자기보고 해석이며 임상 진단이나 범죄·위험도를 판정하지 않습니다. 반복되는 갈등이나 피해로 어려움이 이어진다면 구체적 행동을 중심으로 전문가와 상의할 수 있습니다."))
        )
        val findings = PsychopathyLifeContextBank.analyze(lifeAnswers).orEmpty()
        fun basic(title: String, direction: String, vararg groups: Group) = TrialQuestionReference(title,
            "기본 0–4 자기보고 선택값의 최대점 대비입니다. $direction 실제 감정·위험·능력 점수가 아닙니다.",
            groups.map { TrialReferenceValue(it.label, it.percent, evidenceCount = it.values.size) })
        fun life(vararg facets: PsychopathyLifeContextBank.Facet) = trialLifeReference(facets.mapNotNull { facet ->
            findings[facet]?.let { TrialReferenceValue(facet.label, it.percent, evidenceCount = it.scores.size) }
        })
        val references = listOf(
            listOf(basic("네 가지 기본 행동 주제", "각 지표는 독립된 행동 주제입니다.", *domains.toTypedArray())),
            listOf(basic("힘든 상대를 마주한 장면", "높을수록 사실·해결 또는 자신의 일을 우선한 선택입니다.", responseToDistress)) +
                life(PsychopathyLifeContextBank.Facet.RESONANCE, PsychopathyLifeContextBank.Facet.CARE),
            listOf(basic("상대의 상처·불편을 알게 된 장면", "높을수록 상대에게 생긴 영향을 뒤로 미루는 선택입니다.", harmResponse)) +
                life(PsychopathyLifeContextBank.Facet.REMORSE, PsychopathyLifeContextBank.Facet.RESPONSIBILITY,
                    PsychopathyLifeContextBank.Facet.REPAIR, PsychopathyLifeContextBank.Facet.REPEAT),
            listOf(basic("공동의 이익과 부담", "높을수록 자신의 목표·편의를 먼저 고려한 선택입니다.", fairness)) +
                life(PsychopathyLifeContextBank.Facet.GAIN, PsychopathyLifeContextBank.Facet.UNFAIR,
                    PsychopathyLifeContextBank.Facet.CONSENT, PsychopathyLifeContextBank.Facet.FAIRNESS),
            listOf(TrialQuestionReference("기본 이익·신뢰 선택", "한 장면의 선택값이며 거짓말 행동을 직접 측정한 값이 아닙니다.",
                listOf(TrialReferenceValue(trust.label, trust.values.single(), 4, evidenceCount = 1, unit = "점")))) +
                life(PsychopathyLifeContextBank.Facet.DECEPTION, PsychopathyLifeContextBank.Facet.DISCOMFORT,
                    PsychopathyLifeContextBank.Facet.HONESTY, PsychopathyLifeContextBank.Facet.TRUST),
            listOf(basic("다른 입장·곤란한 상대 장면", "높을수록 사실 또는 자신의 일을 먼저 고려한 선택입니다.", perspective)) +
                life(PsychopathyLifeContextBank.Facet.PERSPECTIVE, PsychopathyLifeContextBank.Facet.VERIFY),
            emptyList()
        )
        return PsychopathyLifeContextNarrative.enrich(base, findings)
            .mapIndexed { index, item -> item.copy(references = references[index]) }
    }
}
