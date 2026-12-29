// App page: 테스트검사 (137) — 사이코패스 관련 성향 선택형 생활 맥락 보강
package com.lovematchai

import kotlin.math.roundToInt

/** Experimental self-report frequency only; not a diagnostic scale, norm, or validated cut-off. */
internal object PsychopathyLifeContextBank {
    enum class Facet(val label: String) {
        RESONANCE("정서 함께 느끼기"),
        CARE("배려·실질적 도움"),
        PERSPECTIVE("상대 관점 살피기"),
        VERIFY("감정 직접 확인"),
        REMORSE("잘못 뒤 미안함"),
        RESPONSIBILITY("책임 인정"),
        REPAIR("피해 수습 행동"),
        REPEAT("알고도 같은 실수 반복"),
        GAIN("자기 이익 우선"),
        UNFAIR("상대 부담을 알면서 이득 취함"),
        CONSENT("상대 선택권 존중"),
        FAIRNESS("공정한 몫 고려"),
        DECEPTION("사실과 다른 말"),
        DISCOMFORT("거짓말 뒤 불편함"),
        HONESTY("불리해도 사실 전달"),
        TRUST("신뢰·약속 지키기")
    }
    data class Question(val id: String, val facet: Facet, val context: String, val prompt: String)
    data class Choice(val label: String, val score: Int?)
    data class Block(val title: String, val start: Int, val endExclusive: Int)
    enum class Frequency { LOW, HIGH, MIXED }
    data class Finding(val facet: Facet, val scores: List<Int>) {
        val percent: Int get() = (scores.average() * 100 / 3).roundToInt()
        val frequency: Frequency get() = when {
            scores.count { it >= 2 } >= 2 && scores.none { it == 0 } -> Frequency.HIGH
            scores.count { it <= 1 } >= 2 && scores.none { it == 3 } -> Frequency.LOW
            else -> Frequency.MIXED
        }
        val evidence: String get() = "${facet.label} ${percent}%"
    }
    val choices = listOf(Choice("거의 없었다",0),Choice("가끔 있었다",1),Choice("자주 있었다",2),
        Choice("거의 매번 그랬다",3),Choice("해당 상황이 없었거나 잘 모르겠다",null))

    private fun scenes(facet: Facet, vararg pairs: Pair<String,String>) = pairs.mapIndexed { index, (context,prompt) ->
        Question("PSY-LIFE-V1-${facet.name}-${index + 1}", facet, context, prompt)
    }
    val questions = listOf(
        scenes(Facet.RESONANCE,
            "지인 소식" to "가까운 사람이 속상한 일을 말할 때 나도 마음이 무거워졌다.",
            "동료의 실망" to "함께 일하는 사람이 실망해하는 모습을 보고 나도 속상함을 느꼈다.",
            "타인의 어려움" to "누군가 힘겨운 일을 겪었다는 이야기를 들으며 그 감정이 내게도 와닿았다."),
        scenes(Facet.CARE,
            "친구 고민" to "친구가 힘든 일을 말했을 때 그 사람이 원하는 도움을 확인하고 가능한 만큼 도왔다.",
            "동료 어려움" to "동료가 곤란해할 때 내가 할 수 있는 도움을 제안했다.",
            "가족 부담" to "가족이 힘들어할 때 상대가 원하면 시간을 내어 들어 주거나 필요한 일을 도왔다."),
        scenes(Facet.PERSPECTIVE,
            "의견 차이" to "내 의견과 다른 사람의 말을 들으며 그 사람이 왜 그렇게 생각했는지 살펴봤다.",
            "오해" to "나와 상대의 기억이 달랐을 때 상대 입장에서 어떤 상황이었는지 생각했다.",
            "새로운 관계" to "나와 생활 방식이 다른 사람이 무엇을 중요하게 여기는지 알아보려 했다."),
        scenes(Facet.VERIFY,
            "표정 변화" to "상대 표정이 달라진 때 내 추측으로 단정하지 않고 기분을 물어봤다.",
            "대화 갈등" to "대화가 어긋났을 때 내가 이해한 내용이 맞는지 상대에게 확인했다.",
            "도움 선택" to "상대가 힘들어할 때 내가 생각한 해결 방법보다 상대가 원하는 반응을 물어봤다."),
        scenes(Facet.REMORSE,
            "약속 위반" to "내 잘못으로 약속을 지키지 못했을 때 상대에게 미안함을 느꼈다.",
            "상처 준 말" to "내가 한 말이 다른 사람에게 상처가 됐다는 사실을 알고 마음이 무거웠다.",
            "부담 발생" to "내 잘못으로 다른 사람에게 일이 더 생긴 때 미안함을 느꼈다."),
        scenes(Facet.RESPONSIBILITY,
            "공동 작업" to "내 실수로 공동 작업에 문제가 생겼을 때 내가 책임질 부분을 인정했다.",
            "오해 발생" to "내 말 때문에 오해가 생겼을 때 내 설명이나 행동 중 잘못된 부분을 인정했다.",
            "약속 차질" to "내 선택 때문에 약속에 차질이 생긴 때 상대 탓으로 돌리지 않고 내 몫을 확인했다."),
        scenes(Facet.REPAIR,
            "시간 손실" to "내 실수로 상대의 시간이 낭비됐을 때 가능한 보완 방법을 실행했다.",
            "말실수" to "상대에게 상처를 준 뒤 사과하고 후속 행동을 바꿨다.",
            "공동 부담" to "내 행동으로 상대에게 추가 부담이 생긴 뒤 부담을 줄이는 조치를 실제로 했다."),
        scenes(Facet.REPEAT,
            "약속" to "이전에 지적받았던 약속 관련 잘못을 다시 반복했다.",
            "대화" to "상대가 불편하다고 말한 대화 방식이 반복되는 것을 알아차렸다.",
            "공동 업무" to "내 방식 때문에 상대에게 부담이 생긴 것을 안 뒤에도 같은 일을 다시 반복했다."),
        scenes(Facet.GAIN,
            "성과 선택" to "공동의 목표와 내 성과가 충돌할 때 내 성과를 먼저 고려했다.",
            "시간 배분" to "협력에 필요한 시간과 내 편의를 비교할 때 내 편의를 우선했다.",
            "비용 분담" to "공동 비용을 나눌 때 내게 유리한 조건을 먼저 살폈다."),
        scenes(Facet.UNFAIR,
            "공동 기여" to "내가 이익을 얻고 상대가 부당하게 부담을 지는 것을 알면서도 그 선택을 유지했다.",
            "역할 분담" to "상대가 원하지 않는 몫을 떠맡아야 한다는 점을 알면서도 내 편의를 우선했다.",
            "성과 분배" to "공동의 기여에 비해 내 몫이 부당하게 많다는 사실을 알면서도 조정하지 않았다."),
        scenes(Facet.CONSENT,
            "부탁" to "상대에게 부탁할 때 상대가 거절하거나 조건을 바꿀 여지를 존중했다.",
            "협력" to "계획을 바꿀 때 관련된 사람이 동의하는지 확인했다.",
            "개인 경계" to "상대가 원하지 않는다는 뜻을 밝힌 뒤 그 선택을 존중했다."),
        scenes(Facet.FAIRNESS,
            "공동 정산" to "공동 비용을 정할 때 각자의 실제 부담을 살펴 공정한 조건을 찾았다.",
            "성과 인정" to "공동 성과를 나눌 때 다른 사람의 기여를 인정하는 쪽으로 행동했다.",
            "일 배분" to "함께 맡은 일을 나눌 때 각자의 여건과 책임을 고려했다."),
        scenes(Facet.DECEPTION,
            "잘못 설명" to "나에게 불리한 상황에서 사실과 다른 내용을 사실인 것처럼 말한 적이 있었다.",
            "약속 설명" to "약속을 지키지 못한 뒤 실제 이유와 다른 사실을 상대에게 전한 적이 있었다.",
            "공동 선택" to "상대의 결정에 중요한 사실을 알고도 사실과 다른 설명을 한 적이 있었다."),
        scenes(Facet.DISCOMFORT,
            "잘못 설명 이후" to "사실과 다른 말을 한 뒤 마음이 불편하거나 신경이 쓰였다.",
            "약속 설명 이후" to "약속과 관련해 사실과 다른 내용을 말한 뒤 찜찜함을 느꼈다.",
            "공동 선택 이후" to "중요한 사실과 다른 설명을 한 뒤 상대를 생각하며 마음이 무거웠다."),
        scenes(Facet.HONESTY,
            "실수 설명" to "내게 불리할 수 있어도 내 실수의 중요한 사실을 있는 그대로 설명했다.",
            "거절" to "부탁을 들어주기 어려울 때 사실과 다른 이유를 만들기보다 가능한 범위에서 솔직하게 전달했다.",
            "공동 결정" to "함께 결정해야 하는 일에서 내게 불리한 중요한 정보도 사실대로 알렸다."),
        scenes(Facet.TRUST,
            "일정" to "지키기 어렵게 된 중요한 약속은 상대에게 미리 알리고 다시 조정했다.",
            "공동 약속" to "함께 정한 조건을 내게 유리하다는 이유만으로 일방적으로 바꾸지 않았다.",
            "책임 완료" to "맡기로 합의한 책임을 마무리하거나 어려움이 생겼을 때 상대와 협의했다.")
    ).flatten()
    val blocks = listOf("정서 공감·상대 이해","미안함·책임·수습","이익·공정성·선택권","사실 전달·신뢰")
        .mapIndexed { index, title -> Block(title, index * 12, (index + 1) * 12) }
    fun blockFor(step: Int): Block? = blocks.firstOrNull { step in it.start until it.endExclusive }
    fun analyze(answers: Map<String, Int?>): Map<Facet, Finding>? {
        val ids = questions.map { it.id }.toSet()
        if (answers.keys.any { it !in ids } || answers.values.any { it != null && it !in 0..3 }) return null
        return questions.groupBy { it.facet }.mapNotNull { (facet, items) ->
            val values = items.mapNotNull { answers[it.id] }
            if (values.size == items.size) facet to Finding(facet, values) else null
        }.toMap()
    }
}
