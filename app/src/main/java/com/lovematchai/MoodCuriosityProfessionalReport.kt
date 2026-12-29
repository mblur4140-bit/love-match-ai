// App page: 테스트검사 (137) — 우울감·기분 변화 실제 전문 분석 시험
package com.lovematchai

import com.lovematchai.MoodLifeContextBank.Facet
import com.lovematchai.MoodLifeContextBank.Finding

/** Read-only interpretation of the verified two-week frequency categories. No percentile, diagnosis or total score. */
internal object MoodCuriosityProfessionalReport {
    enum class Safety { NO, YES, UNCERTAIN }
    data class Item(val questionId: String?, val paragraphs: List<String>, val references: List<TrialQuestionReference> = emptyList()) {
        val body: String get() = paragraphs.joinToString("\n\n")
    }
    data class Result(val items: List<Item>, val safety: Safety)
    private fun id(n: Int) = "MOOD-${n.toString().padStart(2, '0')}"
    private val scoredIds = (1..19).filter { it != 13 }.map(::id).toSet()
    private val bank get() = DraftAssessmentBank.tests.single { it.route == 118 }
    private val days = MoodLifeContextBank.categoryLabels
    fun generate(report: ArchivedAssessmentReport, lifeAnswers: Map<String, Int?> = emptyMap()): Result? {
        if (report.route != 118 || report.preview || report.sample ||
            report.answered != bank.questions.size || report.total != bank.questions.size ||
            report.answerEvidence.size != bank.questions.size) return null
        val evidence = report.answerEvidence.associateBy { it.questionId }
        if (evidence.keys != bank.questions.map { it.id }.toSet()) return null
        val values = linkedMapOf<String, Int>()
        var safety: Safety? = null
        for (q in bank.questions) {
            val e = evidence.getValue(q.id)
            val rule = DraftAssessmentEngine.ruleFor(bank, q)
            if (e.prompt != q.prompt || e.domain != q.domain || e.metric != rule.metric.name ||
                e.meaning != rule.meaning.name || e.selectedTexts.size != 1) return null
            val option = rule.options.singleOrNull { it.text == e.selectedTexts.single() } ?: return null
            if (e.safetyConcern != option.safetyConcern) return null
            if (q.id == id(13)) {
                if (rule.meaning != DraftSignalMeaning.SAFETY_CHECK || e.interpretedScore != null ||
                    e.selectedScores.isNotEmpty() || option.score != null) return null
                safety = when (option.text) {
                    "없었다" -> Safety.NO
                    "있었다" -> Safety.YES
                    "답하기 어렵다" -> Safety.UNCERTAIN
                    else -> return null
                }
            } else {
                val value = option.score ?: return null
                if (rule.metric != EvidenceMetric.FREQUENCY || rule.meaning != DraftSignalMeaning.SYMPTOM_EXPERIENCE ||
                    rule.polarity != DraftScorePolarity.FORWARD || value !in 0..4 ||
                    e.interpretedScore != value.toDouble() || e.selectedScores != listOf(value.toDouble()) ||
                    e.safetyConcern) return null
                values[q.id] = value
            }
        }
        return fromVerifiedSignals(values, safety ?: return null, lifeAnswers)
    }

    internal fun fromVerifiedSignals(values: Map<String, Int>, safety: Safety,
        lifeAnswers: Map<String, Int?> = emptyMap()): Result? {
        if (values.keys != scoredIds || values.values.any { it !in 0..4 }) return null
        fun v(i: Int) = values.getValue(id(i))
        fun freq(i: Int) = days[v(i)]
        fun high(i: Int) = v(i) >= 3
        fun low(i: Int) = v(i) <= 1
        fun ref(label: String, i: Int) = TrialReferenceValue(label, v(i), 4, evidenceCount = 1, categoryLabel = freq(i))
        fun group(title: String, vararg rows: TrialReferenceValue) = TrialQuestionReference(title,
            "최근 2주 동안 보고한 날짜 범주입니다. 항목마다 실제 선택 범주이며 퍼센트·중증도·진단 기준이 아닙니다.", rows.toList())
        val found = MoodLifeContextBank.analyze(lifeAnswers).orEmpty()
        fun f(facet: Facet) = found[facet]
        fun measured(f: Finding) = "${f.facet.label} 중앙 범주 ${days[f.median]}"
        fun evidence(vararg fs: Finding?) = fs.filterNotNull().joinToString(" · ") { measured(it) }
        fun extras(vararg facets: Facet): List<TrialQuestionReference> {
            val rows = facets.mapNotNull { f(it) }.map {
                TrialReferenceValue(it.facet.label, it.median, 4, evidenceCount = it.categories.size, categoryLabel = days[it.median])
            }
            return if (rows.isEmpty()) emptyList() else listOf(TrialQuestionReference(
                "현재 추가 생활 장면 · 3개 응답의 중앙 범주",
                "현재 최근 2주 선택 범주의 가운데 값입니다. 기존 검사 기간과 다를 수 있습니다. 정확한 일수 합계나 능력·진단 점수가 아니며 해당 없음·모름은 제외합니다.", rows))
        }
        val desire = f(Facet.DESIRE); val action = f(Facet.ACTION)
        val masking = f(Facet.MASKING); val disclosure = f(Facet.DISCLOSURE)
        val smile = f(Facet.SOCIAL_SMILE); val joy = f(Facet.FELT_JOY)
        val lonely = f(Facet.LONELINESS); val relief = f(Facet.CONNECTION_RELIEF)

        val q1Lead = when {
            high(1) && high(2) -> "최근 2주 동안 기분이 가라앉고 좋아하던 일에서도 만족하기 어려운 날이 모두 자주 나타났습니다. 기분 저하 ${freq(1)}, 흥미·만족 감소 ${freq(2)}로, 단순히 쉬는 시간만의 문제가 아니라 마음의 즐거움까지 달라진 응답입니다."
            high(6) && low(1) && low(2) -> "이번 응답에서는 기분이나 즐거움의 변화보다 쉬고 난 뒤에도 기운이 돌아오지 않는 경험이 두드러집니다. 회복 곤란 ${freq(6)}, 기분 저하 ${freq(1)}, 흥미·만족 감소 ${freq(2)}이었습니다. 지친 몸과 마음의 회복 상태를 먼저 돌아볼 만합니다."
            high(1) -> "마음이 가라앉은 날은 ${freq(1)}로 비교적 자주 나타났지만, 흥미·만족 감소는 ${freq(2)}이었습니다. 두 경험이 언제나 같은 강도로 나타나지는 않습니다."
            high(2) -> "이번에는 즐거움이 줄어든 날(${freq(2)})이 눈에 띕니다. 기분이 가라앉은 날은 ${freq(1)}로, 슬픔과 재미가 줄어드는 경험을 구별해서 읽을 필요가 있습니다."
            low(1) && low(2) && low(6) -> "최근 2주 응답에서는 기분 저하, 흥미 감소와 회복 곤란이 비교적 드물었습니다. 각각 ${freq(1)}, ${freq(2)}, ${freq(6)}입니다. 현재 반복되는 부담이 크지 않다고 보고한 부분입니다."
            else -> "기분 저하 ${freq(1)}, 흥미·만족 감소 ${freq(2)}, 쉬고도 회복하기 어려웠던 날 ${freq(6)}로 나타났습니다. 지금의 마음과 몸에 남은 부담을 이 세 경험의 빈도로 이해할 수 있습니다."
        }
        val q1Scene = when {
            high(1) && high(2) -> "예를 들어 퇴근 뒤 자유로운 시간이 생겨도 하고 싶었던 일이 예전만큼 마음을 끌지 않을 수 있습니다. 전에는 하루 끝에 작게나마 누리던 만족이 줄어들면 쉴 시간이 있어도 쉬는 것과 즐거워지는 일이 서로 다르게 느껴질 수 있겠습니다."
            high(6) && low(1) && low(2) -> "쉬는 날 좋아하는 콘텐츠를 즐기거나 사람과 이야기하는 마음은 남아 있는데, 몸은 쉽게 지치는 장면을 떠올려 볼 수 있습니다. 하고 싶은 일과 몸이 감당할 수 있는 분량을 나누면 무조건 의지를 탓하기보다 경험의 차이를 이해하기 쉽습니다."
            low(1) && low(2) -> "기분이 무겁지 않은 날에도 잠과 식사 리듬이 달라질 수 있고, 반대로 몸이 바쁜 날에도 마음이 편할 수 있습니다. 지금 잘 유지되는 생활의 모습과 힘들었던 장면을 각각 기억하는 것이 도움이 됩니다."
            else -> "가령 휴일에 누워 쉬는 동안 몸은 편안해도 마음은 여전히 무겁게 느껴지는 날이 있을 수 있습니다. 또는 좋아하는 일을 할 때는 기분이 나아지는데 다음 날 다시 지치는 경우도 있을 수 있습니다. 응답에서 실제로 차이가 났던 경험에 관심을 두어 보세요."
        }
        val q1Rhythm = "수면 변화 ${freq(4)}, 식사 변화 ${freq(5)}, 낮 기운 변화 ${freq(17)}, 기본 생활의 시작·유지 부담 ${freq(11)}이었습니다. 몸의 리듬과 마음의 경험이 함께 보고되었는지 살펴보는 근거입니다. 어느 쪽이 원인인지, 우울증인지 단순한 피로인지는 이 자기보고만으로 결정할 수 없습니다."
        val q2Lead = when {
            high(12) && high(11) -> "해야 할 일을 알고도 첫발을 떼는 과정이 자주 버거웠고 평소 생활을 유지하는 일도 힘들었다고 답했습니다. 착수 부담 ${freq(12)}, 기본 생활 부담 ${freq(11)}입니다. 하기 싫은 마음 자체와 행동을 시작하는 어려움은 같은 뜻이 아닙니다."
            high(12) -> "일을 전혀 해내지 못한다기보다는 첫 행동을 시작하는 순간에 부담이 모여 있습니다. 착수 부담 ${freq(12)}, 기본 생활 부담 ${freq(11)}이었습니다."
            high(11) -> "기본 생활을 시작하거나 이어 가는 부담이 두드러집니다. 첫 행동만을 묻는 응답과는 범주가 다릅니다. 기본 생활 부담 ${freq(11)}, 첫 행동 부담 ${freq(12)}이었습니다."
            else -> "착수 부담 ${freq(12)}, 기본 생활의 시작·유지 부담 ${freq(11)}로 나타났습니다. 이번 응답만으로 의욕이 전반적으로 사라졌다고 볼 근거는 없습니다."
        }
        val q2Extra = when {
            desire?.high == true && action?.low == true -> "하고 싶은 마음은 여러 장면에서 자주 생겼지만 실제 첫 행동은 드물었습니다. 마음속 동기와 실제 행동 사이의 차이가 드러납니다. 예를 들면 책을 읽고 싶어도 첫 페이지를 펼치지 못한 때입니다."
            desire?.low == true && action?.high == true -> "하고 싶은 마음은 드물지만 첫 행동을 실행한 날은 여러 장면에서 자주 나타났습니다. 마음에 흥미가 부족해도 일상의 행동을 이어 간 경험이 있다는 뜻입니다."
            desire?.high == true && action?.high == true -> "하고 싶은 마음과 첫 행동이 모두 여러 장면에서 자주 나타났습니다. 지금도 이어지는 생활 행동을 발견할 수 있습니다."
            desire?.low == true && action?.low == true -> "하고 싶은 마음과 첫 행동이 모두 드물게 나타났습니다. 마음과 행동 중 한쪽의 문제로만 설명하기보다 부담을 구체적으로 살펴볼 필요가 있습니다."
            desire != null && action != null -> "하고 싶은 마음과 실제 시작은 상황에 따라 다르게 나타났습니다. 어떤 순간의 행동이 수월했는지 비교해 보세요."
            desire != null || action != null -> "완료된 추가 지표만 확인했습니다. 다른 지표까지 직접 확인되어야 마음과 행동의 차이를 비교할 수 있습니다."
            else -> "하고 싶은 마음 자체나 실제로 행동한 날짜는 기본 문항만으로 직접 확인되지 않습니다. 하기 싫어 미뤘던 일과 하고 싶었지만 시작이 힘들었던 일을 구별하면 지금의 어려움이 어느 과정에 모여 있는지 더 분명해질 수 있습니다."
        }
        val q2Scene = if (high(9)) "설거지 한 가지를 시작하기 어렵고 그 일을 못 했다는 생각까지 반복하면, 해야 할 일과 스스로를 탓하는 마음을 한꺼번에 상대하게 될 수 있습니다. 자기비난 경험은 ${freq(9)}이었습니다."
            else "할 일을 머릿속에서 한꺼번에 펼치면 작은 시작도 크게 느껴질 수 있습니다. 반대로 물건 하나를 정리하듯 첫 행동의 부담과 나머지 일의 부담을 따로 생각해 볼 수도 있습니다. 회복 곤란은 ${freq(6)}이었습니다."

        val q3Lead = when {
            high(14) && high(2) -> "즐거운 일을 시작하기 전 기대가 잘 생기지 않았고, 실제 활동에서도 만족이 줄어든 날이 자주 나타났습니다. 기대 감소 ${freq(14)}, 흥미·만족 감소 ${freq(2)}입니다."
            high(14) && low(2) -> "시작하기 전의 기대는 줄었지만 실제로 활동할 때 만족이 줄어드는 경험은 드뭅니다. 기대 감소 ${freq(14)}, 활동 중 만족 감소 ${freq(2)}로, 시작 전과 경험하는 순간이 다릅니다."
            low(14) && high(2) -> "하고 나면 재미있을 것이라는 기대는 비교적 남아 있지만 실제 활동에서 예전만큼 만족하기 어려운 날이 자주 나타납니다. 기대 감소 ${freq(14)}, 만족 감소 ${freq(2)}입니다."
            high(15) -> "좋은 일이 생긴 뒤에도 기쁨이 오래 이어지지 않은 날은 ${freq(15)}로 눈에 띕니다. 시작 전 기대 감소 ${freq(14)}, 활동 중 만족 감소 ${freq(2)}과 비교하면 즐거움이 달라지는 순간을 좀 더 정확히 볼 수 있습니다."
            else -> "기대 감소 ${freq(14)}, 활동 중 만족 감소 ${freq(2)}, 기쁨이 오래 이어지지 않은 날 ${freq(15)}이었습니다. 재미가 줄어드는 경험을 기대·활동·그 뒤의 기분으로 나누어 볼 수 있습니다."
        }
        val q3Insight = when {
            (high(14) && high(2)) || (high(14) && low(2)) || (low(14) && high(2)) ->
                "이후에도 기쁨이 오래 이어지기 어려웠던 날은 ${freq(15)}이었습니다. 기대하는 순간과 실제로 즐기는 순간, 즐거움이 남는 시간이 모두 같지는 않을 수 있습니다."
            high(15) -> "잠깐 기분이 좋아지는 경험까지 사라졌다고 단정할 수는 없습니다. 여전히 즐거웠던 순간을 놓치지 않고 어떤 조건에서 마음이 편안했는지 확인하는 것이 좋겠습니다."
            else -> "기대, 실제 활동, 그 활동이 끝난 뒤의 기분을 따로 돌아보면 아직 즐거움을 얻고 있는 조건이 무엇인지 알아차리는 데 도움이 됩니다."
        }
        val q3Scene = when {
            high(14) && low(2) -> "좋아하던 음악을 틀기 전에는 별로 당기지 않아도 막상 듣고 나면 익숙한 즐거움이 남아 있는 모습일 수 있습니다. 시작 전의 마음만으로 활동의 결과를 미리 단정하지 않는 편이 맞을 수 있겠습니다."
            low(14) && high(2) -> "기다리던 드라마를 틀었는데 막상 내용이 예전처럼 재미있지 않을 수 있습니다. 기다리는 순간과 실제로 느끼는 만족이 다르다는 점이 중요합니다."
            high(14) && high(2) -> "좋아하던 음식을 주문할 때도 설렘이 줄어들고 먹으면서 느끼던 만족까지 옅어진 날이 있었을 수 있습니다. 마음의 화면에서 채도가 낮아진 느낌에 비유할 수 있겠습니다."
            high(15) -> "좋아하던 음식을 먹을 때 잠깐 기분이 풀렸다가 식사를 마친 뒤에는 그 즐거움이 금방 옅어지는 장면을 떠올려 볼 수 있습니다. 재미가 전혀 없었던 때와 즐거움이 짧게 남았던 때는 구별됩니다."
            else -> "하루에도 기대하던 순간, 무언가를 즐기는 순간, 그 즐거움을 기억하는 순간이 따로 있습니다. 모두 똑같지 않다면 여전히 편안해지는 작은 경험을 확인해 보세요. 좋아하는 드라마가 시작되기 전에는 기대가 없었지만 막상 보는 동안 잠시 몰입할 수 있는 날도 있습니다."
        }

        val q4Lead = when {
            masking?.high == true && disclosure?.low == true -> "힘든 마음을 숨기는 행동은 자주, 주변에 알리는 행동은 드물게 나타났습니다. 겉으로 일상을 유지하는 것과 마음의 부담을 나누는 것이 다를 수 있는 모습입니다."
            masking?.high == true && disclosure?.high == true -> "힘든 마음을 숨기는 때와 실제로 마음을 알리는 때가 모두 자주 나타났습니다. 누구에게나 같은 모습을 보이는 것이 아니라 상대나 상황에 따라 표현이 달라질 수 있습니다."
            masking?.low == true && disclosure?.high == true -> "힘든 마음을 숨기는 행동은 드물고 스스로 상태를 알리는 행동은 자주 나타났습니다. 부담을 혼자만 감당하려 하지 않는 방식이 확인됩니다."
            masking?.low == true && disclosure?.low == true -> "숨기거나 다른 사람에게 알린 행동 모두 드물었습니다. 힘든 일이 적었는지, 표현할 기회가 적었는지는 이 빈도만으로 단정하기 어렵습니다."
            masking != null && disclosure != null -> "힘든 마음을 숨기는 행동과 알리는 행동은 ${evidence(masking, disclosure)}입니다. 양쪽 행동의 빈도가 어느 한쪽으로 뚜렷하게 갈리는 조합은 아닙니다."
            masking != null || disclosure != null -> "확인된 표현 행동은 ${evidence(masking, disclosure)}입니다. ${if (masking == null) "힘든 마음을 숨기는 행동의 빈도는" else "다른 사람에게 알리는 행동의 빈도는"} 아직 알 수 없습니다."
            else -> "기분 저하 ${freq(1)}, 감정적으로 버거웠던 날 ${freq(3)}이었습니다. 다만 기본 검사는 마음을 숨겼는지, 주변에서 알아차렸는지를 직접 묻지 않았습니다. 괜찮은 척한다고 단정할 수는 없습니다."
        }
        val q4Scene = if (masking?.high == true && disclosure?.low == true)
            "힘드냐는 질문에 괜찮다고 답하고 돌아서서야 한숨이 나오는 장면을 떠올릴 수 있습니다. 속마음을 전하지 않으면 주변은 그 부담의 크기를 알기 어려울 수 있습니다."
            else "회사나 모임에서 대화를 마친 뒤 혼자 쉴 때 비로소 기분을 돌아보는 경우가 있습니다. 실제 마음과 보여 준 표정, 다른 사람에게 알린 행동은 서로 다른 정보입니다."
        val q4Notes = if (masking != null || disclosure != null) evidence(masking, disclosure) + ". 중요한 것은 모든 사람에게 속마음을 설명해야 한다는 것이 아닙니다. 믿을 만한 사람에게 오늘 마음이 무겁다거나 이야기를 조금 들어 달라고 표현하는 방식부터 스스로 선택할 수 있습니다."
            else "주변 사람이 내 마음을 모른다고 해서 내가 모든 감정을 숨기고 있다는 뜻은 아닙니다. 믿을 만한 한 사람에게 오늘 마음이 무겁다거나 이야기를 잠깐 들어 달라고 표현해 보는 것이 자신에게 맞는 방법인지 살펴보세요."

        val q5Lead = when {
            smile?.high == true && joy?.low == true -> "사람들과 함께 있을 때 웃는 날은 자주 나타났지만, 속으로 기쁨을 느끼는 날은 드물었습니다. 겉으로 웃는 모습과 마음으로 느끼는 즐거움이 분리되어 나타났습니다."
            smile?.low == true && joy?.high == true -> "사람들 앞에서 웃는 행동은 드물지만 마음으로 느끼는 즐거움은 자주 나타났습니다. 표현의 빈도와 실제 기쁨이 꼭 같은 모습일 필요는 없습니다."
            smile?.high == true && joy?.high == true -> "사람들 앞에서 웃는 모습과 마음으로 느낀 즐거움이 모두 여러 장면에서 자주 나타났습니다. 기쁨을 경험하고 표현하는 날이 현재에도 있음을 보여 줍니다."
            smile?.low == true && joy?.low == true -> "사람들 앞에서 웃는 모습과 마음으로 기뻐하는 경험이 모두 드물었습니다. 감정 경험뿐 아니라 만남의 기회도 함께 돌아볼 필요가 있습니다."
            smile != null && joy != null -> "웃는 행동과 실제 기쁨은 ${evidence(smile, joy)}입니다. 두 빈도가 뚜렷하게 엇갈리는 조합은 아닙니다."
            smile != null || joy != null -> "확인된 경험은 ${evidence(smile, joy)}입니다. ${if (smile == null) "사람들 앞에서 웃은 빈도는" else "마음으로 기쁨을 느낀 빈도는"} 아직 알 수 없습니다."
            high(15) -> "좋은 일이 생겨도 기쁨이 오래 이어지지 않은 날은 ${freq(15)}이었습니다. 흥미·만족 감소 ${freq(2)}과 함께 보되 실제 웃음의 빈도는 기본 검사에서 직접 측정하지 않았습니다."
            else -> "기쁨이 오래 이어지지 않은 날은 ${freq(15)}, 평소 활동에서 만족이 줄어든 날은 ${freq(2)}이었습니다. 마음에서 느끼는 즐거움의 변화를 보여 주지만 실제 웃음의 빈도는 별도로 확인해야 합니다."
        }
        val q5Scene = if (smile?.high == true && joy?.low == true) "친구의 농담에는 웃었는데 하루를 돌아보면 마음속으로 즐거웠던 장면은 잘 떠오르지 않는 경우에 비유할 수 있습니다. "
            else "친구와 있을 때의 표정과 집에서 좋아하는 활동을 혼자 즐길 때의 감정은 다를 수 있습니다. 웃음 자체를 억지로 늘리는 것보다 실제 어떤 순간이 편안했는지 발견하는 데 의미가 있습니다."

        val q6Lead = when {
            lonely?.high == true && relief?.high == true -> "외로움을 느낀 날이 자주 있는 동시에, 사람과 교류한 뒤 마음이 편해진 날도 자주 나타났습니다. 연결이 필요하다고 느끼는 순간과 실제로 도움을 얻는 장면이 함께 확인됩니다."
            lonely?.high == true && relief?.low == true -> "외로움을 느낀 날은 자주 있었지만 교류한 뒤 마음이 편해지는 경험은 드물었습니다. 사람을 만나는 일 자체와 정서적으로 연결되는 경험이 다를 수 있습니다."
            lonely?.low == true && relief?.high == true -> "외로움은 드물었고 교류 후 마음이 편해지는 경험은 자주 나타났습니다. 관계 안에서 편안함을 얻는 장면이 확인됩니다."
            lonely?.low == true && relief?.low == true -> "외로움과 교류 뒤 편안해진 경험 모두 드물었습니다. 만남이 적었는지, 혼자 있는 시간이 편했는지는 해당 응답만으로 단정하지 않습니다."
            lonely != null && relief != null -> "외로움과 교류 뒤 편안함은 ${evidence(lonely, relief)}입니다. 두 경험이 뚜렷하게 엇갈리는 조합은 아닙니다."
            lonely != null || relief != null -> "확인된 경험은 ${evidence(lonely, relief)}입니다. ${if (lonely == null) "외로움을 느낀 빈도는" else "교류 뒤 마음이 편해진 빈도는"} 아직 알 수 없어 두 경험을 비교할 자료는 아직 충분하지 않습니다."
            else -> "연락이나 만남을 미루고 싶었던 날은 ${freq(10)}, 함께 있는 시간이 부담스럽거나 말수가 줄었던 날은 ${freq(19)}, 기분 저하는 ${freq(1)}이었습니다. 만남이 부담스럽다는 말과 외로움은 같은 뜻이 아닙니다. 기본 문항은 외로움을 직접 측정하지 않았습니다."
        }
        val q6Scene = when {
            lonely?.high == true && relief?.high == true -> "연락하기 전에는 피곤하거나 망설여도 편안한 사람과 대화를 마치고 마음이 조금 가벼워지는 장면을 떠올려 볼 수 있습니다. 자신에게 잘 맞는 만남의 형태를 살펴볼 만합니다."
            lonely?.high == true && relief?.low == true -> "여럿이 있는 자리에서도 마음을 나누기 어려울 수 있습니다. 만남의 횟수보다 누구와 어떤 대화를 나누었는지 같은 관계의 질을 돌아보는 편이 구체적입니다."
            else -> "연락을 미룬 날이 혼자만의 휴식이 필요한 날이었는지, 누군가와 연결되고 싶지만 힘이 부족했던 날이었는지 구분해 보세요. 가령 친구의 메시지를 읽고 반가웠지만 답장을 쓸 기운이 없어 저녁까지 미뤄 둔 날과, 혼자 조용히 쉬고 싶었던 날은 다를 수 있습니다."
        }

        val baselineSummary = buildList<String> {
            when {
                high(1) && high(2) -> add("최근 검사에서는 마음이 가라앉는 경험과 좋아하던 일의 만족 감소가 함께 자주 나타났습니다.")
                high(6) && low(1) && low(2) -> add("기분과 흥미의 변화에 비해 쉬고 난 뒤 회복하기가 더 어려웠던 것으로 나타났습니다.")
                high(1) -> add("마음이 가라앉는 날이 두드러집니다.")
                high(2) -> add("평소 활동에서 만족을 얻기 어려웠던 날이 두드러집니다.")
            }
            if (high(11) || high(12)) add("일상의 시작이나 유지에도 부담이 보고되어, 마음의 상태뿐 아니라 실제 생활에서 어떤 도움이 필요한지 살펴볼 만합니다.")
            if (high(18)) add("미래를 생각할 때 막막함을 느낀 날도 자주 나타났습니다.")
        }.ifEmpty { listOf("기분, 회복, 행동, 관계의 응답에서 한 가지 조합이 모든 경험을 설명하지는 않습니다. 잘 유지되는 장면과 어려운 순간을 구별하는 것이 중요합니다.") }
        val currentSummary = buildList<String> {
            if (desire?.high == true && action?.low == true) add("하고 싶은 마음과 실제 첫 행동 사이의 차이가 확인됩니다. 의욕의 유무와 행동의 시작을 같은 문제로 보지 않는 것이 좋겠습니다.")
            if (masking?.high == true && disclosure?.low == true && smile?.high == true && joy?.low == true)
                add("힘든 마음을 숨기는 날은 많고 알리는 날은 드문 가운데 겉으로 웃는 행동은 자주, 속으로 기쁜 날은 드물었습니다. 겉으로 보이는 모습만으로 마음의 부담을 가늠하기는 어렵습니다.")
            else {
                if (masking?.high == true && disclosure?.low == true) add("힘든 마음이 있어도 주변에 알리는 빈도가 낮았습니다.")
                if (smile?.high == true && joy?.low == true) add("겉으로 웃는 행동과 마음속 기쁨이 서로 다르게 나타났습니다.")
            }
            if (lonely?.high == true && relief?.high == true) add("외로움이 있지만 교류 뒤 편안해지는 장면이 자원으로 남아 있습니다.")
            if (lonely?.high == true && relief?.low == true) add("외로움과 교류 후에도 편해지기 어려운 경험이 함께 나타났습니다.")
        }
        val summaryLead = baselineSummary.joinToString(" ")
        val summaryCurrent = if (currentSummary.isEmpty()) "각각의 어려움은 한 사람의 가치나 의지와 같은 뜻이 아닙니다. 잘 되는 행동이 아직 남아 있는지, 어려움이 반복되는 시간과 상황은 무엇인지 실제 응답에서 확인해 보세요."
            else "현재 추가 생활 응답에서는 " + currentSummary.joinToString(" ") + " 기존 검사와 응답 기간이 다를 수 있으므로 각각의 경험을 구별해서 읽어 주세요."
        val items = listOf(
            Item("MOOD-01", listOf(q1Lead, q1Scene, q1Rhythm,
                when {
                    high(7) || high(8) -> "책이나 대화를 따라가기 어려웠던 날은 ${freq(7)}, 평소 쉽게 정하던 일의 선택이나 마무리가 버거웠던 날은 ${freq(8)}이었습니다. 마음이 무거운 날과 생각을 정리하기 유난히 힘든 날이 겹치는지 돌아보면 지금 생활에서 어떤 부담을 먼저 덜어야 할지 구체적으로 이해할 수 있습니다."
                    high(18) -> "미래를 생각할 때 막막함이 앞선 날은 ${freq(18)}이었습니다. 지금의 기분과 앞으로를 바라보는 마음을 구별해 보세요. 오늘 힘든 경험이 미래 전체를 결정하는 것은 아닙니다."
                    else -> "요즘의 변화가 어느 시점부터 이어졌고 쉴 때 무엇이 달라지는지, 일상생활에 얼마나 영향을 주는지 함께 살펴보면 자신의 상태를 더 구체적으로 이해할 수 있습니다."
                }),
                listOf(group("기분·흥미·회복", ref("기분 저하",1),ref("흥미·만족 감소",2),ref("회복 곤란",6)),
                    group("생활 리듬·일상 영향",ref("수면 변화",4),ref("식사 변화",5),ref("낮 기운 변화",17),ref("기본 생활 부담",11))) +
                    when {
                        high(7) || high(8) -> listOf(group("생각과 판단의 생활 부담", ref("집중 유지 어려움",7),ref("선택·마무리 부담",8)))
                        high(18) -> listOf(group("앞으로에 대한 생각",ref("미래 막막함",18)))
                        else -> emptyList()
                    }),
            Item("MOOD-02", listOf(q2Lead, q2Scene,
                listOf(q2Extra, evidence(desire,action).takeIf { it.isNotBlank() }?.let { "$it." }).filterNotNull().joinToString(" ")),
                listOf(group("행동의 시작·유지와 자기비난",ref("첫 행동 부담",12),ref("생활 유지 부담",11),ref("자기비난",9),ref("회복 곤란",6))) + extras(Facet.DESIRE,Facet.ACTION)),
            Item("MOOD-03",listOf(q3Lead,q3Scene,
                "$q3Insight 세 경험의 날짜는 서로 겹칠 수도 있어 범주를 합산하지 않습니다."),
                listOf(group("즐거움의 세 순간",ref("시작 전 기대 감소",14),ref("활동 중 만족 감소",2),ref("이후 기쁨 유지 어려움",15)))),
            Item("MOOD-04",listOf(q4Lead,q4Scene,q4Notes),
                listOf(group("기본 마음의 부담",ref("기분 저하",1),ref("감정적으로 버거움",3))) + extras(Facet.MASKING,Facet.DISCLOSURE)),
            Item("MOOD-05",listOf(q5Lead,q5Scene,
                if (smile != null || joy != null) evidence(smile,joy) + ". 실제 즐거움과 표정 행동은 독립적인 자기보고입니다."
                else "이전에는 자주 미소 짓게 했던 일과 지금도 짧게나마 기분을 밝게 해 주는 일이 무엇인지 떠올려 보세요."),
                listOf(group("기쁨과 만족 변화",ref("흥미·만족 감소",2),ref("기쁨 유지 어려움",15))) + extras(Facet.SOCIAL_SMILE,Facet.FELT_JOY)),
            Item("MOOD-06",listOf(q6Lead,q6Scene,
                if (lonely != null || relief != null) evidence(lonely,relief) + ". 기존 검사에서 기분 저하는 ${freq(1)}이었습니다. 두 응답의 기간이 다를 수도 있으므로 어느 것이 다른 하나의 원인이라고 정할 수는 없습니다."
                else "만남의 수가 많다고 반드시 마음이 가벼워지는 것은 아닙니다. 어떤 대화 뒤에는 편안해지고 어떤 상황 뒤에는 더 혼자 있고 싶었는지 돌아보면, 자신의 마음에 필요한 관계와 휴식의 조건을 발견할 단서가 됩니다."),
                listOf(group("관계 부담과 기분",ref("연락·만남 회피 욕구",10),ref("교류 부담·말수 감소",19),ref("기분 저하",1))) + extras(Facet.LONELINESS,Facet.CONNECTION_RELIEF)),
            Item(null,listOf(summaryLead,
                summaryCurrent,
                "이 전문 소견은 최근 2주 자기보고를 해석한 자동 생성 자료입니다. 웃는 행동만으로 실제 기쁨이나 성격 전체를 판단할 수 없으며, 외로움과 기분 저하가 함께 나타나도 한쪽을 다른 쪽의 원인으로 확정하지 않습니다. 어려움이 이어지거나 일상에 지장이 있다면 의료진 또는 정신건강 전문가와 구체적인 경험을 상의하는 것이 좋겠습니다. 안전 확인 응답은 빈도 분석에 포함하지 않으며 기존 안전 안내를 우선합니다."))
        )
        return Result(items, safety)
    }
}
