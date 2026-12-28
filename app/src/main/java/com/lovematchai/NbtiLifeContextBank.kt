// App page: 테스트검사 (137)
package com.lovematchai

import kotlin.math.roundToInt

/** Original, experimental self-report items; independent of the four NBTI type axes. */
internal object NbtiLifeContextBank {
    const val VERSION = 1

    enum class Facet(val label: String, val area: String) {
        NARRATIVE("내적 이야기", "생각·상상"),
        MEANING("경험의 의미 연결", "생각·기억"),
        INTEREST("흥미 기반 자발적 탐색", "일·취미"),
        CONSIDERATION("상대 입장 확인", "관계·선택"),
        ASSERTION("자기 의견 표현", "관계·경계"),
        RECOVERY("혼자 쉬는 회복 선호", "사회·휴식"),
        ADAPTATION("상황별 표현 조절", "사회·표현"),
        DELIBERATION("사전 숙고 행동", "결정·숙고"),
        TRIAL("작은 행동으로 탐색", "결정·실행"),
        FEELING("감정 체감 강도", "감정·내면"),
        EXPRESSION("감정 전달 행동", "감정·표현"),
        FLEXIBILITY("변화에 따른 조정", "환경·계획");
    }

    data class Question(val id: String, val facet: Facet, val context: String, val prompt: String)
    data class Choice(val score: Int?, val label: String)
    enum class Level { HIGH, LOW, MIXED }
    data class Finding(
        val facet: Facet,
        val percent: Int,
        val level: Level,
        val evidenceIds: List<String>
    ) {
        val high: Boolean get() = level == Level.HIGH
        val low: Boolean get() = level == Level.LOW
        val metric: String get() = "${facet.label} ${percent}%"
    }

    val choices = listOf(
        Choice(0, "거의 없다"), Choice(1, "가끔 그렇다"), Choice(2, "자주 그렇다"),
        Choice(3, "거의 항상 그렇다"), Choice(null, "잘 모르겠어요 / 해당 상황 없음")
    )

    // Each facet has three deliberately different situations. Stable IDs and a version identify
    // the exact meanings; these items never alter the existing 80-item type or stored scores.
    val questions = listOf(
        Question("NLC-NARRATIVE-01", Facet.NARRATIVE, "이동", "혼자 걷거나 이동할 때 머릿속에서 실제와는 다른 이야기를 상상하곤 한다."),
        Question("NLC-NARRATIVE-02", Facet.NARRATIVE, "감상", "영화나 책이 끝난 뒤 등장인물에게 이어질 이야기를 상상한다."),
        Question("NLC-NARRATIVE-03", Facet.NARRATIVE, "일상", "평범한 풍경이나 우연히 들은 말에서 새로운 이야기를 떠올린다."),
        Question("NLC-MEANING-01", Facet.MEANING, "회상", "지난 일을 떠올릴 때 그 경험이 지금의 나와 어떤 관련이 있는지 생각한다."),
        Question("NLC-MEANING-02", Facet.MEANING, "대화", "여러 사람의 경험담에서 공통된 흐름이나 의미를 발견하려 한다."),
        Question("NLC-MEANING-03", Facet.MEANING, "학습", "새로운 정보를 접하면 예전에 알던 내용과 연결해 이해한다."),
        Question("NLC-INTEREST-01", Facet.INTEREST, "취미", "흥미가 생긴 주제는 누가 시키지 않아도 관련 자료를 더 찾아본다."),
        Question("NLC-INTEREST-02", Facet.INTEREST, "과제", "마음이 끌리는 개인 활동은 처음 계획한 분량보다 더 이어서 해 보곤 한다."),
        Question("NLC-INTEREST-03", Facet.INTEREST, "학습", "좋아하는 분야의 새로운 정보를 스스로 배워 활용한다."),
        Question("NLC-CONSIDERATION-01", Facet.CONSIDERATION, "일정", "공동 일정을 정할 때 함께하는 사람이 불편하지 않은지 먼저 확인한다."),
        Question("NLC-CONSIDERATION-02", Facet.CONSIDERATION, "조언", "친구가 고민을 말하면 내가 원하는 답보다 그 사람이 원하는 도움을 알아보려 한다."),
        Question("NLC-CONSIDERATION-03", Facet.CONSIDERATION, "갈등", "의견이 부딪힐 때 상대가 그 의견을 내는 이유를 직접 물어본다."),
        Question("NLC-ASSERTION-01", Facet.ASSERTION, "선택", "친구의 선택과 내가 원하는 것이 다를 때 내 의견도 말한다."),
        Question("NLC-ASSERTION-02", Facet.ASSERTION, "부탁", "내가 감당하기 어려운 부탁을 받으면 어렵다는 뜻을 분명하게 전한다."),
        Question("NLC-ASSERTION-03", Facet.ASSERTION, "협의", "함께 일하는 중 내 역할이나 몫이 불합리하다고 느끼면 조정을 요청한다."),
        Question("NLC-RECOVERY-01", Facet.RECOVERY, "만남 후", "즐거운 모임 뒤에도 일부 시간을 혼자 보내고 싶어진다."),
        Question("NLC-RECOVERY-02", Facet.RECOVERY, "여유", "갑자기 빈 시간이 생기면 다른 약속을 잡기보다 혼자 쓸 시간을 남긴다."),
        Question("NLC-RECOVERY-03", Facet.RECOVERY, "피로", "사람들과 많이 교류한 날에는 추가 연락을 잠시 줄이고 혼자 쉰다."),
        Question("NLC-ADAPTATION-01", Facet.ADAPTATION, "공식 자리", "친한 사람과 있을 때와 공식적인 자리에서 말투를 다르게 쓴다."),
        Question("NLC-ADAPTATION-02", Facet.ADAPTATION, "관계", "같은 이야기도 상대와의 친밀도에 따라 표현하는 방식을 바꾼다."),
        Question("NLC-ADAPTATION-03", Facet.ADAPTATION, "집", "외부에서 사람들과 있을 때보다 집에서 평소의 취향이나 기분을 더 자유롭게 드러낸다."),
        Question("NLC-DELIBERATION-01", Facet.DELIBERATION, "소비", "가격 부담이 있는 물건을 결정하기 전에 여러 선택의 장단점을 따져 본다."),
        Question("NLC-DELIBERATION-02", Facet.DELIBERATION, "선택", "중요한 결정을 내리기 전 그 선택이 가져올 결과를 머릿속에 그려 본다."),
        Question("NLC-DELIBERATION-03", Facet.DELIBERATION, "갈등", "의견 충돌이 생겼을 때 반응하기 전에 내가 전하고 싶은 핵심을 생각한다."),
        Question("NLC-TRIAL-01", Facet.TRIAL, "도구", "쉽게 되돌릴 수 있는 낯선 도구의 기능은 직접 눌러 보며 익힌다."),
        Question("NLC-TRIAL-02", Facet.TRIAL, "과제", "새 아이디어가 생기면 완벽한 계획을 세우기 전에 작은 시도를 해 본다."),
        Question("NLC-TRIAL-03", Facet.TRIAL, "선택", "큰 손해 없이 되돌릴 수 있는 선택이라면 직접 경험해 본 뒤 판단한다."),
        Question("NLC-FEELING-01", Facet.FEELING, "긍정", "좋은 소식이나 기쁜 일이 있을 때 마음의 들뜸을 크게 느낀다."),
        Question("NLC-FEELING-02", Facet.FEELING, "서운함", "나에게 중요한 사람이 무심한 말을 했을 때 서운함을 강하게 느낀다."),
        Question("NLC-FEELING-03", Facet.FEELING, "변화", "예상하지 못한 중요한 일이 생길 때 마음의 감정 변화를 강하게 느낀다."),
        Question("NLC-EXPRESSION-01", Facet.EXPRESSION, "기쁨", "기쁜 일이 있으면 가까운 사람에게 그때의 기분을 말한다."),
        Question("NLC-EXPRESSION-02", Facet.EXPRESSION, "서운함", "가까운 사람에게 서운한 일이 생기면 내가 느낀 감정을 말로 전한다."),
        Question("NLC-EXPRESSION-03", Facet.EXPRESSION, "부담", "부담스럽거나 긴장되는 상황에서 믿을 만한 사람에게 내 기분을 알린다."),
        Question("NLC-FLEXIBILITY-01", Facet.FLEXIBILITY, "일정", "계획한 일정이 바뀌면 대안을 찾아 새로운 일정으로 바꾸는 편이다."),
        Question("NLC-FLEXIBILITY-02", Facet.FLEXIBILITY, "업무", "새로운 정보가 기존 계획에 맞지 않으면 원래 방법을 다시 검토한다."),
        Question("NLC-FLEXIBILITY-03", Facet.FLEXIBILITY, "여행", "예상했던 길이나 장소를 이용할 수 없을 때 다른 방법을 찾아 일정을 이어간다.")
    )

    private val knownIds = questions.map { it.id }.toSet()

    /**
     * The value is the position on a 0..3 self-reported frequency scale, not an external norm.
     * Unknown/missing answers are not zero. A facet requires three valid observations.
     * Opposite extreme observations must not become a high or low stable pattern.
     * This is an experimental interpretation heuristic, not psychometric validation.
     */
    fun analyze(answers: Map<String, Int?>): Map<Facet, Finding>? {
        if (answers.keys.any { it !in knownIds } || answers.values.any { it != null && it !in 0..3 }) return null
        val result = linkedMapOf<Facet, Finding>()
        for (facet in Facet.values()) {
            val items = questions.filter { it.facet == facet }
            val values = items.mapNotNull { answers[it.id] }
            if (items.size != 3 || values.size != items.size) continue
            val mean = values.average()
            val level = when {
                values.count { it >= 2 } >= 2 && mean >= 2.0 && 0 !in values -> Level.HIGH
                values.count { it <= 1 } >= 2 && mean <= 1.0 && 3 !in values -> Level.LOW
                else -> Level.MIXED
            }
            result[facet] = Finding(facet, (mean / 3.0 * 100).roundToInt(), level, items.map { it.id })
        }
        return result
    }
}
