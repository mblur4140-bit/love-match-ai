// App page: 테스트검사 (137)
package com.lovematchai

import kotlin.math.roundToInt

/** Read-only trial: the existing 30 ADHD responses, not a diagnostic instrument or population norm. */
internal object AdhdCuriosityProfessionalReport {
    internal data class Item(val questionId: String?, val paragraphs: List<String>,
        val references: List<TrialQuestionReference> = emptyList()) {
        val body: String get() = paragraphs.joinToString("\n\n")
    }
    private enum class Pattern { EASY, DIFFICULT, CONDITIONAL, MIXED }
    private data class Group(val label: String, val values: List<Int>) {
        val high get() = values.count { it >= 3 }
        val low get() = values.count { it <= 1 }
        val conditional get() = values.count { it == 2 }
        val percent get() = (values.average() * 25).roundToInt()
        val pattern get() = when {
            high * 2 > values.size && low == 0 -> Pattern.DIFFICULT
            low * 2 > values.size && high == 0 -> Pattern.EASY
            conditional == values.size -> Pattern.CONDITIONAL
            else -> Pattern.MIXED
        }
        val evidence get() = "${label} ${percent}% (${values.size}개 장면 중 반복 부담 ${high}개, 비교적 수월 ${low}개, 상황에 따른 선택 ${conditional}개)"
        val labelPercent get() = "${label} ${percent}%"
    }
    private val bank get() = OneStageQuestionBank.questions(OneStageTestId.ADHD)
    private fun id(n: Int) = "ADHD-${n.toString().padStart(2, '0')}"

    fun generate(report: ArchivedAssessmentReport, lifeAnswers: Map<String, Int?> = emptyMap()): List<Item>? {
        if (report.route != 115 || report.preview || report.sample) return null
        val questions = bank
        if (questions.size != 30 || report.answered != questions.size || report.total != questions.size ||
            report.answerEvidence.size != questions.size) return null
        val evidence = report.answerEvidence.associateBy { it.questionId }
        if (evidence.keys != questions.map { it.id }.toSet()) return null
        val signals = linkedMapOf<String, Int>()
        for (q in questions) {
            val e = evidence[q.id] ?: return null
            val raw = e.interpretedScore ?: return null
            if (!raw.isFinite() || raw !in 0.0..4.0 || raw != raw.toInt().toDouble() ||
                e.metric != EvidenceMetric.ENDORSED_BEHAVIOR.name || e.meaning != "SELF_REPORT" ||
                e.prompt != q.prompt || e.selectedScores != listOf(raw) ||
                e.selectedTexts.size != 1 || q.choices.none { it.signal.toDouble() == raw && it.text == e.selectedTexts.single() }
            ) return null
            signals[q.id] = raw.toInt()
        }
        return fromVerifiedSignals(signals, lifeAnswers)
    }

    /** Exact question ids, not guessed percentages or a type selected from sample prose. */
    internal fun fromVerifiedSignals(signals: Map<String, Int>, lifeAnswers: Map<String, Int?> = emptyMap()): List<Item>? {
        if (signals.keys != (1..30).map(::id).toSet() || signals.values.any { it !in 0..4 }) return null
        fun group(label: String, vararg ids: Int) = Group(label, ids.map { signals.getValue(id(it)) })
        val focus = group("집중 유지", 1,2,3,19,20)
        val memory = group("정리·기억", 4,5,6,21,22)
        val execution = group("시작·마무리", 7,8,9,23,24)
        val movement = group("활동 조절", 10,11,12,25,26)
        val impulse = group("즉각 반응 조절", 13,14,15,27,28)
        val switching = group("기다림·전환", 16,17,18,29,30)
        val domains = listOf(focus,memory,execution,movement,impulse,switching)
        val start = group("착수",7,9,23)
        val finish = group("마무리",8,24)
        val reading = group("읽기·긴 설명",1,2,19)
        val routine = group("반복·장시간 과제",3,20)
        val belongings = group("물건 챙기기",4,22)
        val schedule = group("일정 기억",6)
        val interrupted = group("중단 후 순서 기억",5,21)
        val difficult = domains.filter { it.pattern == Pattern.DIFFICULT }
        val easy = domains.filter { it.pattern == Pattern.EASY }
        val q1Lead = when {
            difficult.isNotEmpty() -> "당신은 ADHD와 겹칠 수 있는 생활 특징 중 ${difficult.joinToString("·") { it.label }}에서 반복적인 어려움을 겪는 편입니다. ${difficult.joinToString(" · ") { it.labelPercent }}${if (easy.isNotEmpty()) "로 나타났습니다. 반면 상대적으로 수월한 영역은 ${easy.joinToString(" · ") { it.labelPercent }}입니다." else "로 나타났습니다."} ADHD 여부를 이 점수만으로 판단할 수는 없습니다."
            easy.size == domains.size -> "현재의 생활 응답에서는 주의나 행동을 조절하는 어려움이 전반적으로 낮게 나타납니다. 그렇지만 낮은 점수만으로 ADHD가 없다고 확정할 수는 없습니다."
            else -> "주의와 행동 조절에서 수월한 장면과 부담이 있는 장면이 함께 나타났습니다. 현재 생활의 특징을 설명하지만 ADHD 여부는 판정할 수 없습니다."
        }
        val q1Scene = when {
            difficult.isNotEmpty() && easy.isNotEmpty() -> "예를 들어 해야 할 서류는 잘 챙겨도 긴 회의에서 주의가 흩어질 수 있고, 반대로 대화에는 잘 집중하지만 준비물을 놓치기 쉬운 경우도 있습니다. 강한 영역과 어려운 영역의 차이가 생활에서 중요한 단서입니다."
            difficult.isNotEmpty() -> "하루가 복잡할 때 어려운 순간이 이어진다면 어느 과정에서 일이 멈추는지 따로 살펴보세요. 할 일을 정하는 순간, 시작하는 순간, 끝내는 순간은 서로 다른 과정입니다."
            easy.size == domains.size -> "읽고 듣는 일부터 필요한 정보를 챙기고 다음 일로 넘어가는 과정까지 비교적 수월한 장면이 많습니다. 현재 자신의 리듬을 만드는 데 도움이 되는 조건도 함께 기억해 두면 좋겠습니다."
            else -> "어떤 날은 일을 끝까지 이어 가기 쉽고 다른 날은 같은 일이 유난히 버거울 수 있습니다. 그 차이가 어떤 상황에서 생기는지를 찾는 것이 한 가지 큰 이름으로 자신을 설명하는 것보다 도움이 됩니다. 같은 서류 작업을 하더라도 조용한 오전에는 끝까지 진행하고, 알림이 쌓인 오후에는 여러 번 처음으로 돌아갈 수 있습니다."
        }
        val q1Integrated = when {
            focus.pattern == Pattern.DIFFICULT && memory.high > 0 ->
                "생활에서는 긴 설명을 듣고 나서 필요한 내용을 다시 확인하거나, 한 가지 일에 집중하던 중 필요한 물건을 챙기는 순서를 놓치는 일이 생길 수 있습니다. 집중을 이어 가는 어려움과 정리·기억의 부담이 함께 나타난 응답이 있기 때문에, 한 번에 모든 정보를 기억하려 하기보다 중요한 순서를 표시해 두는 방법을 살펴볼 만합니다."
            focus.pattern == Pattern.DIFFICULT && memory.pattern == Pattern.EASY ->
                "긴 설명이나 읽을 내용에서 주의가 끊기는 경험과 필요한 물건을 잘 챙기는 경험은 같은 사람이 충분히 함께 겪을 수 있습니다. 집중이 부담스럽다는 말이 기억과 정리까지 모두 어렵다는 뜻은 아닙니다. 잘 되는 장면의 조건을 다른 과제에도 적용할 수 있는지 돌아볼 만합니다."
            focus.pattern == Pattern.EASY && memory.high > 0 ->
                "한 가지 일에 집중하는 데 큰 어려움이 없더라도 필요한 물건이나 일정을 챙기는 순간은 다를 수 있습니다. 집중 유지와 생활 정보를 제때 떠올리는 행동을 분리해서 보면 어느 과정에 도움이 필요한지 더 정확히 찾을 수 있습니다."
            easy.size == domains.size ->
                "기존 생활 장면에서 일상의 여러 과정이 수월하게 나타났다는 점이 중요합니다. 잘 익숙해진 순서, 작업 방식이나 환경이 자신과 잘 맞았는지도 생각해 볼 수 있습니다. 현재의 자기보고만으로 과거의 발달 경험이나 다른 환경에서의 모습을 판단하지는 않습니다."
            else ->
                "하나의 점수만으로는 읽기, 물건 챙기기, 과제 시작, 기다리기의 모습을 모두 설명할 수 없습니다. 예컨대 대화를 잘 따라가는 날에도 외출 준비는 복잡하게 느껴질 수 있습니다. 현재 응답에서 수월했던 장면과 어려웠던 장면을 구별하는 것이 자신의 생활 방식을 이해하는 출발점입니다."
        }
        val q2Lead = when (start.pattern) {
            Pattern.DIFFICULT -> "해야 할 일을 알아도 첫발을 떼기까지 시간이 걸리는 쪽입니다. 흥미가 적은 일이나 마감까지 여유가 있는 일을 시작할 때 반복적인 부담이 나타납니다."
            Pattern.EASY -> "일을 미루는 모습이 늘 나타나는 것은 아닙니다. 해야 할 일을 시작하는 장면에서 비교적 수월한 선택이 많습니다."
            Pattern.CONDITIONAL -> "당신이 일을 시작하는 순간에는 과제의 흥미나 마감 같은 조건이 중요하게 작용할 수 있습니다. 세 가지 시작 장면 모두 조건에 따라 달라지는 쪽을 선택했습니다."
            Pattern.MIXED -> "일의 시작은 늘 어렵거나 늘 수월한 것이 아니라 과제별로 달랐습니다. 첫발을 떼기 쉬웠던 일과 미루게 된 일을 나눠 이해할 수 있습니다."
        }
        val q2Scene = when (start.pattern) {
            Pattern.DIFFICULT -> "예를 들어 해야 할 메일이 머릿속에 있는데도 열어 보기까지 오래 걸릴 수 있습니다. 일을 모두 끝내야 한다고 생각하면 부담스러울 수 있으니 메일을 열고 첫 문장만 써 보는 것처럼 시작 동작을 작게 정해 보는 방법이 있습니다."
            Pattern.EASY -> "해야 할 일을 정해 둔 시간에 시작하거나 작은 첫 단계를 정한 다음 움직이는 모습이 나타날 수 있습니다. 일이 늦어질 때에도 시작 때문인지, 끝까지 확인하는 과정 때문인지 구분해 볼 만합니다."
            else -> "서류를 정리하는 일은 미루다가 다른 활동은 자연스럽게 시작할 수 있습니다. 일의 길이, 마감 시간, 필요한 준비를 바꾸었을 때 시작하는 모습이 어떻게 달라지는지 비교해 볼 수 있습니다."
        }
        val q2Insight = "${start.evidence}. 마무리는 별개의 두 장면에서 반복 부담 ${finish.high}개, 수월한 선택 ${finish.low}개, 조건별 선택 ${finish.conditional}개였습니다. 시작을 미루는 것과 끝내지 못하는 것을 구분하면 어떤 순간에 도움이 필요한지 더 명확해집니다."
        val q3Lead = when {
            focus.conditional > 0 -> "당신의 집중은 모든 과제에서 같은 모습으로 나타나지 않습니다. 주의 유지 다섯 장면 중 ${focus.conditional}개에서는 흥미나 과제 방식에 따라 달라지는 특징이 나타납니다."
            routine.high > 0 -> "특히 반복되거나 오래 이어지는 일을 붙잡는 데에 부담스러운 선택이 나타납니다. 단조로운 일에서 집중이 어렵다고 좋아하는 일에서도 반드시 같은 어려움이 생기는 것은 아닙니다."
            focus.pattern == Pattern.EASY -> "현재 주의 유지 장면에서는 집중을 비교적 수월하게 이어 가는 응답이 많습니다. 좋아하는 일과 다른 일의 차이가 크다는 근거는 아직 확인되지 않습니다."
            else -> "과제마다 주의를 이어 가는 모습이 섞여 있습니다. 흥미가 집중에 미치는 영향이나 좋아하는 일에 얼마나 오래 몰입하는지는 이 자료만으로 명확하지 않습니다."
        }
        val q3Scene = if (focus.conditional > 0 || routine.high > 0)
            "관심 있는 영상이나 취미는 다음 내용을 자연스럽게 궁금해할 수 있지만, 같은 내용을 반복하는 서류 작업에서는 다음 단계가 잘 보이지 않을 수 있습니다. 이런 장면에서 목표를 작게 나누거나 중간에 진행한 분량을 확인해 보는 것이 한 가지 선택입니다."
            else "책 읽기나 취미와 반복 작업을 각각 해 볼 때 시작부터 끝까지 집중이 이어지는 조건이 같은지 살펴보세요. 재미, 시간, 주변 자극을 따로 기록하면 자신에게 맞는 조건을 구체적으로 구별할 수 있습니다."
        val q3Insight = "반복·장시간 과제 두 장면에서 부담스러운 선택 ${routine.high}개, 수월한 선택 ${routine.low}개, 조건별 선택 ${routine.conditional}개였습니다. 좋아하는 일에서 실제 몇 시간씩 몰입하는지, 단조로운 일과 집중 시간이 얼마나 다른지는 직접 측정하지 않았습니다."
        val q4Lead = when {
            belongings.high == belongings.values.size && schedule.high == 1 -> "물건을 챙기는 일과 약속·일정을 기억하는 일 모두 부담이 나타납니다. 물건의 위치를 확인하는 순간과 정해 둔 시간을 떠올리는 순간은 서로 다른 기억 과정입니다."
            belongings.high == belongings.values.size && schedule.low == 1 -> "물건을 챙기는 데는 어려움이 반복되지만 일정 기억은 상대적으로 수월한 장면이 있습니다. 무엇을 어디에 두었는지 떠올리는 일과 약속 시간을 기억하는 일은 구별됩니다."
            belongings.low == belongings.values.size && schedule.high == 1 -> "물건을 챙기는 두 장면은 수월하지만 일정을 기억하는 한 장면에는 부담이 나타납니다. 물건보다 시간이나 해야 할 일을 기억하는 과정에 주목할 만합니다."
            else -> when (memory.pattern) {
            Pattern.DIFFICULT -> "필요한 물건과 할 일을 챙기거나 중단된 일을 다시 이어 갈 때 확인할 것이 많아지는 편입니다. 기억을 붙들어 두는 과정에서 반복적인 부담이 나타납니다."
            Pattern.EASY -> "현재 자료에서는 물건을 챙기고 할 일을 기억하는 상황이 비교적 수월합니다. 일정이나 물건을 반복해서 잊는다고 단정할 근거는 없습니다."
            Pattern.CONDITIONAL -> "일이 겹치거나 흐름이 끊길 때 정리와 기억이 흔들릴 수 있는 모습입니다. 여유가 있는 상황과 급하게 처리할 때의 차이를 구별해 볼 만합니다."
            Pattern.MIXED -> "물건을 챙기는 일과 할 일을 기억하는 경험이 일정하지 않습니다. 수월한 장면과 어려운 장면을 구별하면, 기억 전체보다 어떤 생활 조건에서 부담이 생기는지 이해하기 좋습니다."
            }
        }
        val q4Scene = when {
            belongings.high > 0 -> "예를 들어 외출 전에 열쇠나 지갑을 챙겼는지 한 번 더 확인해야 할 수 있습니다. 출입문 근처에 필요한 물건의 자리를 정하거나 외출 목록을 두는 것은 기억 부담을 줄이기 위한 방법입니다."
            interrupted.high > 0 || schedule.high > 0 -> "누군가 다른 부탁을 중간에 하면 하던 일의 다음 순서가 흐릿해질 수 있습니다. 잠시 멈추기 전에 다음에 할 일을 적어 두거나 일정을 듣는 즉시 표시하는 방법도 시도해 볼 수 있습니다."
            else -> "평소 정해 둔 자리나 체크리스트가 도움이 되는지, 별도 장치 없이도 챙길 수 있는 상황인지 돌아보세요. 잘 되는 환경을 유지하는 것도 자신에게 맞는 방법입니다."
        }
        val q4Insight = "${memory.evidence}. 물건을 챙기는 두 장면 중 반복 부담은 ${belongings.high}개, 일정 기억 한 장면은 ${schedule.values.single()}/4였습니다. 실제 물건 분실 횟수나 기억력 검사의 결과는 아닙니다."
        val q5Lead = when (focus.pattern) {
            Pattern.DIFFICULT -> "한 가지 일에 집중을 붙들어 두거나 흐름이 끊긴 뒤 돌아오는 과정에서 어려움이 자주 나타납니다. 시작하는 능력과는 별도로 살펴볼 만한 부분입니다."
            Pattern.EASY -> "현재 주의 유지 장면에서 집중을 비교적 수월하게 이어 가는 모습이 많습니다. 집중이 어렵다고 느껴지는 특정 일이 있다면 그 상황만 따로 살펴볼 필요가 있습니다."
            Pattern.CONDITIONAL -> "일의 흥미와 진행 방식에 따라 집중을 붙들어 두는 경험이 달라지는 편입니다."
            Pattern.MIXED -> "집중을 이어 가는 장면과 흐름이 끊기는 장면이 함께 나타납니다. 읽을 때, 설명을 들을 때, 반복 작업을 할 때가 모두 같지는 않을 수 있습니다."
        }
        val q5Scene = if (reading.high > 0)
            "책이나 자료를 읽다가 같은 부분을 다시 보거나, 긴 설명의 중간을 놓쳐 앞부분을 다시 확인할 수 있습니다. 중요한 내용 하나를 메모하면서 따라가거나 잠시 끊어 진행하는 방법을 시험해 볼 만합니다."
            else if (routine.high > 0) "긴 작업을 이어 가야 할 때 중간에 흐름이 끊기면 나중에 어느 부분부터 할지 정하기 어려울 수 있습니다. 작업의 다음 순서를 눈에 보이게 표시해 보세요."
            else "한 가지 일을 하는 동안 방해를 줄였을 때와 짧게 쉬었다 이어 갈 때 중 어떤 조건이 편한지 비교해 보세요. 필요하지 않은 변화까지 강요할 이유는 없습니다."
        val q5Insight = "${reading.evidence}. 집중이 끊기는 응답은 주변 자극과 머릿속 생각을 함께 포함하므로, 어느 쪽이 더 큰 원인인지 별도 점수로 나눌 수는 없습니다."
        val q6Lead = when {
            start.pattern == Pattern.DIFFICULT && focus.pattern == Pattern.EASY -> "당신은 집중을 이어 가는 일 자체보다 해야 할 일의 첫발을 떼는 과정에서 더 많은 부담을 느끼는 모습입니다. 시작하고 나면 비교적 수월하게 이어 갈 수 있다는 점이 중요한 단서입니다."
            start.pattern == Pattern.EASY && focus.pattern == Pattern.DIFFICULT -> "당신은 일을 시작하는 것은 비교적 수월하지만, 시작한 뒤 집중을 붙들어 두는 데는 어려움이 반복되는 편입니다. 첫발을 떼는 능력과 꾸준히 이어 가는 능력이 같은 것은 아닙니다."
            start.pattern == Pattern.DIFFICULT && focus.pattern == Pattern.DIFFICULT -> "일을 시작하는 순간과 집중을 이어 가는 순간 모두 부담이 있는 모습입니다. 잘하고 싶은 마음이 있더라도 실천에 여러 단계의 노력이 필요할 수 있습니다."
            start.pattern == Pattern.EASY && focus.pattern == Pattern.EASY -> "현재 자료에서는 시작하고 집중을 유지하는 두 과정 모두 비교적 수월한 선택이 많습니다. 일을 하지 못하는 이유가 의지 부족이라고 판단할 근거는 없습니다."
            else -> "일을 시작할 때와 이미 시작한 일을 이어 갈 때는 경험이 다를 수 있습니다. 이 두 과정이 상황에 따라 달라지는 모습이 있습니다."
        }
        val q6Scene = when {
            start.pattern == Pattern.DIFFICULT && focus.pattern == Pattern.EASY -> "책상 앞에 앉기까지 오래 걸려도 일단 첫 페이지를 펴면 생각보다 일이 잘 이어질 수 있습니다. 시작을 돕는 작은 목표를 찾는 것이 이 모습과 잘 맞을 수 있습니다."
            start.pattern == Pattern.EASY && focus.pattern == Pattern.DIFFICULT -> "첫 페이지는 바로 펼쳐도 긴 내용을 따라가다 흐름이 끊길 수 있습니다. 해야 할 분량을 나누고 다시 시작할 지점을 남겨 두면 어떤 방식이 자신에게 맞는지 확인할 수 있습니다."
            else -> "일을 하기 전 마음이 어떤지와 실제로 어느 단계에서 어려움이 생기는지를 나누어 돌아보세요. 머릿속 계획을 행동으로 옮기는 순간에 필요한 도움과 하던 일을 유지하는 데 필요한 도움은 다를 수 있습니다. 예를 들어 서류를 열기까지 한참 걸리는 경우와, 서류를 열고 작성하다가 메신저 알림에 시선이 옮겨가는 경우에 도움이 되는 방법은 다를 수 있습니다."
        }
        val q6Insight = "착수 세 장면의 반복 부담은 ${start.high}개, 수월한 선택은 ${start.low}개입니다. 주의 유지 다섯 장면에서는 반복 부담 ${focus.high}개, 비교적 수월 ${focus.low}개, 조건별 선택 ${focus.conditional}개입니다. 의욕이나 게으름을 직접 평가한 자료는 아니므로 자신을 그런 말로 단정하지 않는 것이 좋겠습니다."
        val q7Core = when {
            start.pattern == Pattern.DIFFICULT && finish.pattern == Pattern.EASY ->
                "당신의 결과에서 특히 눈에 띄는 것은 첫발을 떼기까지의 부담과 시작한 일을 마무리하는 수월함이 함께 나타난다는 점입니다. 해야 할 일을 해내는 힘과 일을 시작하게 만드는 조건은 별개입니다."
            start.pattern == Pattern.EASY && focus.pattern == Pattern.DIFFICULT ->
                "일단 시작하는 것은 비교적 수월하지만 이미 시작한 일에 주의를 붙들어 두기 어려운 장면이 많습니다. 시작을 독려하기보다 중간에 흐름을 어떻게 유지할지에 초점을 맞추는 편이 더 구체적입니다."
            start.pattern == Pattern.DIFFICULT && focus.pattern == Pattern.DIFFICULT ->
                "일을 시작하는 순간과 진행하는 과정에 모두 부담이 나타났습니다. 하루를 하나의 큰 과제가 아니라 시작·유지·마무리의 작은 과정으로 나누면 필요한 도움을 찾기 쉽습니다."
            easy.size == domains.size ->
                "전반적으로 일상의 주의와 행동 조절이 수월한 장면이 많습니다. 지금 활용하는 습관과 환경을 유지하면서, 생활에 실제 지장이 생기는 상황이 있는지 살펴보는 것이 좋겠습니다."
            else ->
                "주의·기억·착수와 행동 조절의 경험이 일관되게 어렵거나 쉽지만은 않습니다. 서로 다른 생활 조건에서 나타나는 자신의 대응을 구별하는 것이 종합적인 자기 이해에 더 의미가 있습니다."
        }
        val q7Lead = "${movement.labelPercent} · ${impulse.labelPercent} · ${switching.labelPercent}. 움직임과 휴식, 즉각 반응, 다음 순서로 넘어가는 상황의 실제 응답 부담을 각각 보여 줍니다."
        val q7Scene = when {
            impulse.pattern == Pattern.DIFFICULT -> "말이나 결정을 바로 내리고 싶은 순간에 부담이 반복되는 모습입니다. 먼저 집중하기 어려운 시간을 살피고, 중요한 선택은 잠깐 멈춘 뒤 확인하는 방법을 별도로 시도할 수 있습니다."
            switching.pattern == Pattern.DIFFICULT -> "하던 일을 멈추고 새 일로 넘어가는 상황에서 어려움이 반복되는 모습입니다. 다음 단계가 미리 보이는 환경과 마무리 표시 등이 자신에게 도움이 되는지 살펴볼 만합니다."
            movement.pattern == Pattern.DIFFICULT -> "조용히 앉거나 쉬어야 할 때 활동을 조절하는 부담이 반복됩니다. 활동과 휴식의 균형을 자신에게 맞게 정해 보는 것이 유용할 수 있습니다."
            else -> "어려움이 크지 않은 장면에서 이미 활용하는 리듬을 기억하면 좋겠습니다. 모든 사람에게 같은 방법이 맞지는 않으므로 도움이 되는 조건을 구체적으로 찾아 보세요."
        }
        val base = listOf(
            Item("ADHD-01", listOf(q1Lead,q1Scene,q1Integrated,"현재 30개 생활 응답의 척도 내 위치는 ${domains.joinToString(" · ") { it.labelPercent }}입니다. 각 점수는 해당 영역에서 선택한 어려움의 정도를 나타내며 서로 다른 행동을 합산한 진단 확률이 아닙니다.")),
            Item("ADHD-02", listOf(q2Lead,q2Scene,q2Insight)),
            Item("ADHD-03", listOf("$q3Lead 실제로 좋아하는 일에 몇 시간씩 몰입하는지는 알 수 없습니다.",q3Scene,q3Insight)),
            Item("ADHD-04", listOf(q4Lead,q4Scene,q4Insight)),
            Item("ADHD-05", listOf(q5Lead,q5Scene,q5Insight)),
            Item("ADHD-06", listOf("$q6Lead 게으름이나 의지 부족 자체를 평가한 것은 아닙니다.",q6Scene,q6Insight)),
            Item(null, listOf(q7Core,q7Lead,q7Scene,
                "이 소견은 30개 생활 응답에서 자동 생성한 자기이해 자료입니다. ADHD 진단은 어린 시절의 어려움, 지속 기간, 집·학교·직장 등 여러 환경에서의 생활 영향과 함께 판단합니다. 수면 문제, 스트레스, 불안이나 우울 등도 비슷한 어려움을 일으킬 수 있습니다. 생활에 반복적으로 지장이 있으면 구체적인 경험을 정리해 정신건강 전문가와 상담하세요."))
        )
        val findings = AdhdLifeContextBank.analyze(lifeAnswers).orEmpty()
        fun basic(title: String, vararg groups: Group) = TrialQuestionReference(title,
            "기본 0–4 생활 선택값의 최대점 대비 비율입니다. 높을수록 해당 장면의 응답 부담이 높으며 서로 다른 과정은 합산하지 않습니다.",
            groups.map { TrialReferenceValue(it.label, it.percent, evidenceCount = it.values.size) })
        fun life(vararg facets: AdhdLifeContextBank.Facet) = trialLifeReference(facets.mapNotNull { facet ->
            findings[facet]?.let { TrialReferenceValue(facet.label, it.percent, evidenceCount = it.scores.size) }
        })
        val references = listOf(
            listOf(basic("6개 기본 생활 영역", *domains.toTypedArray())) +
                life(AdhdLifeContextBank.Facet.IMPACT, AdhdLifeContextBank.Facet.MOOD, AdhdLifeContextBank.Facet.SLEEP),
            listOf(basic("과제 착수·마무리 부담", start, finish)) +
                life(AdhdLifeContextBank.Facet.DELAY, AdhdLifeContextBank.Facet.URGENCY),
            listOf(basic("반복·장시간 과제 부담", routine)) +
                life(AdhdLifeContextBank.Facet.INTEREST, AdhdLifeContextBank.Facet.ROUTINE),
            listOf(basic("준비·기억 관련 장면", belongings, interrupted),
                TrialQuestionReference("기본 일정 기억", "일정 기억 한 장면의 원래 선택값입니다. 추가 빈도 척도와 별개입니다.",
                    listOf(TrialReferenceValue(schedule.label, schedule.values.single(), 4, evidenceCount = 1, unit = "점")))) +
                life(AdhdLifeContextBank.Facet.BELONGINGS, AdhdLifeContextBank.Facet.SCHEDULE),
            listOf(basic("읽기·긴 설명에서의 부담", reading)) +
                life(AdhdLifeContextBank.Facet.EXTERNAL, AdhdLifeContextBank.Facet.INTERNAL),
            listOf(basic("착수와 집중 유지 부담", start, focus)) +
                life(AdhdLifeContextBank.Facet.DESIRE, AdhdLifeContextBank.Facet.INITIATION),
            emptyList()
        )
        return AdhdLifeContextNarrative.enrich(base, findings, belongings.values, schedule.values.single())
            .mapIndexed { index, item -> item.copy(references = references[index]) }
    }
}
