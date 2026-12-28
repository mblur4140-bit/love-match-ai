// App page: 테스트검사 (137)
package com.lovematchai

import kotlin.math.roundToInt

/** Original, experimental self-report items; independent of the four NBTI type axes. */
internal object NbtiLifeContextBank {
    const val VERSION = 2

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
        FLEXIBILITY("변화에 따른 조정", "환경·계획"),
        ROUTINE("반복 생활 정돈", "생활·습관"),
        NOVELTY("새로운 경험 탐색", "생활·탐색"),
        HELP_OFFER("자발적 도움 제안", "관계·도움"),
        HELP_SEEK("필요한 도움 요청", "관계·도움"),
        SOCIAL_START("먼저 대화 시작", "사회·교류"),
        CLOSE_DISCLOSURE("가까운 사람과 개인 이야기 공유", "관계·친밀"),
        TASK_START("계획한 일 시작", "실행·시작"),
        FOLLOW_THROUGH("정한 분량 마무리", "실행·완료"),
        EVENT_REVISIT("지나간 갈등 돌아보기", "갈등·회상"),
        REPAIR("관계 풀기 위한 행동", "갈등·회복"),
        AUTONOMY("선택의 자유에서 얻는 동기", "동기·자율"),
        ACHIEVEMENT("진척과 완료에서 얻는 동기", "동기·성취");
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
        Question("NLC-FLEXIBILITY-03", Facet.FLEXIBILITY, "여행", "예상했던 길이나 장소를 이용할 수 없을 때 다른 방법을 찾아 일정을 이어간다."),
        Question("NLC-ROUTINE-01", Facet.ROUTINE, "아침", "평소의 아침 준비는 익숙한 순서대로 진행한다."),
        Question("NLC-ROUTINE-02", Facet.ROUTINE, "물건", "자주 쓰는 물건을 정해 둔 자리에 다시 놓는다."),
        Question("NLC-ROUTINE-03", Facet.ROUTINE, "하루", "매일 반복되는 일은 일정한 시간대에 처리한다."),
        Question("NLC-NOVELTY-01", Facet.NOVELTY, "외출", "시간에 여유가 있을 때 익숙하지 않은 길이나 장소를 일부러 찾아간다."),
        Question("NLC-NOVELTY-02", Facet.NOVELTY, "식사", "평소 즐기는 메뉴 외에 먹어 보지 않은 음식을 골라 본다."),
        Question("NLC-NOVELTY-03", Facet.NOVELTY, "취미", "쉬는 날에 해 보지 않은 활동을 시도한다."),
        Question("NLC-HELP_OFFER-01", Facet.HELP_OFFER, "친구", "친구가 어려운 일을 하고 있으면 필요한 도움을 먼저 제안한다."),
        Question("NLC-HELP_OFFER-02", Facet.HELP_OFFER, "공동 과제", "함께 맡은 일에서 다른 사람이 힘들어하면 일부를 도울 수 있는지 먼저 묻는다."),
        Question("NLC-HELP_OFFER-03", Facet.HELP_OFFER, "가족", "가족이 바쁜 모습을 보면 내가 할 수 있는 일을 먼저 제안한다."),
        Question("NLC-HELP_SEEK-01", Facet.HELP_SEEK, "생활", "혼자 해결하기 어려운 생활 문제는 도움을 줄 수 있는 사람에게 부탁한다."),
        Question("NLC-HELP_SEEK-02", Facet.HELP_SEEK, "과제", "어려운 과제에서 방법을 모르겠을 때 경험 있는 사람에게 질문한다."),
        Question("NLC-HELP_SEEK-03", Facet.HELP_SEEK, "고민", "혼자 판단하기 어려운 개인 문제를 믿을 만한 사람에게 상의한다."),
        Question("NLC-SOCIAL_START-01", Facet.SOCIAL_START, "첫 만남", "처음 만난 사람과 둘이 있을 때 내가 먼저 대화를 시작한다."),
        Question("NLC-SOCIAL_START-02", Facet.SOCIAL_START, "모임", "여러 사람이 모였을 때 새로운 대화 주제를 먼저 꺼낸다."),
        Question("NLC-SOCIAL_START-03", Facet.SOCIAL_START, "공동 활동", "새로운 공동 활동에서 아직 친하지 않은 사람에게 먼저 말을 건넨다."),
        Question("NLC-CLOSE_DISCLOSURE-01", Facet.CLOSE_DISCLOSURE, "기억", "가까운 사람에게 내 어린 시절이나 지나간 개인 경험을 이야기한다."),
        Question("NLC-CLOSE_DISCLOSURE-02", Facet.CLOSE_DISCLOSURE, "취향", "믿는 사람에게 평소 다른 사람에게는 잘 이야기하지 않는 개인적 취향을 말한다."),
        Question("NLC-CLOSE_DISCLOSURE-03", Facet.CLOSE_DISCLOSURE, "가치", "친한 사람과 이야기할 때 내가 중요하게 여기는 삶의 기준을 나눈다."),
        Question("NLC-TASK_START-01", Facet.TASK_START, "집안일", "스스로 정한 시간에 미루지 않고 집안일을 시작한다."),
        Question("NLC-TASK_START-02", Facet.TASK_START, "개인 일정", "하기로 정한 개인 활동을 예정한 시간에 시작한다."),
        Question("NLC-TASK_START-03", Facet.TASK_START, "업무·학습", "미리 정해 둔 과제의 시작 시점에 실제로 첫 작업을 시작한다."),
        Question("NLC-FOLLOW_THROUGH-01", Facet.FOLLOW_THROUGH, "집안일", "시작한 집안일은 처음 정한 범위까지 마친다."),
        Question("NLC-FOLLOW_THROUGH-02", Facet.FOLLOW_THROUGH, "개인 활동", "하기로 정한 개인 활동을 예정한 분량까지 수행한다."),
        Question("NLC-FOLLOW_THROUGH-03", Facet.FOLLOW_THROUGH, "업무·학습", "맡은 과제는 시작할 때 목표로 삼은 단계까지 마무리한다."),
        Question("NLC-EVENT_REVISIT-01", Facet.EVENT_REVISIT, "친구", "친구와 의견이 부딪힌 뒤 그때 나눈 말을 다시 떠올려 본다."),
        Question("NLC-EVENT_REVISIT-02", Facet.EVENT_REVISIT, "가족", "가족과 불편한 대화를 마친 후 어떤 부분에서 말이 엇갈렸는지 돌아본다."),
        Question("NLC-EVENT_REVISIT-03", Facet.EVENT_REVISIT, "공동 활동", "함께 일하다 오해가 생긴 뒤 어떤 일이 있었는지 혼자 다시 정리한다."),
        Question("NLC-REPAIR-01", Facet.REPAIR, "친구", "친구와 의견 충돌이 끝난 뒤 관계를 풀기 위한 대화를 먼저 제안한다."),
        Question("NLC-REPAIR-02", Facet.REPAIR, "가족", "가족과 오해가 생기면 서로의 뜻을 확인하기 위한 대화를 다시 시도한다."),
        Question("NLC-REPAIR-03", Facet.REPAIR, "공동 활동", "함께 일하다 오해가 생겼을 때 해결 방법을 의논하는 자리를 제안한다."),
        Question("NLC-AUTONOMY-01", Facet.AUTONOMY, "과제", "일하는 방법을 내가 선택할 수 있으면 과제를 더 적극적으로 해 보고 싶어진다."),
        Question("NLC-AUTONOMY-02", Facet.AUTONOMY, "학습", "배우고 싶은 내용과 순서를 스스로 고를 때 학습 의욕이 높아진다."),
        Question("NLC-AUTONOMY-03", Facet.AUTONOMY, "취미", "다른 사람의 지시 없이 내 방식으로 진행할 수 있는 활동에 의욕이 생긴다."),
        Question("NLC-ACHIEVEMENT-01", Facet.ACHIEVEMENT, "일상", "해야 할 일을 하나 마칠 때 다음 일을 할 의욕이 생긴다."),
        Question("NLC-ACHIEVEMENT-02", Facet.ACHIEVEMENT, "학습", "실력이 어느 정도 늘었는지 확인하면 더 계속해 보고 싶어진다."),
        Question("NLC-ACHIEVEMENT-03", Facet.ACHIEVEMENT, "개인 목표", "목표에 가까워지는 결과를 눈으로 확인하면 활동에 의욕이 생긴다.")
    )

    data class Block(val title: String, val start: Int, val endExclusive: Int)
    val blocks = listOf(
        Block("생각·관계·휴식", 0, 18),
        Block("상황·판단·감정", 18, 36),
        Block("생활 습관·관계 행동", 36, 54),
        Block("실행·갈등·동기", 54, 72)
    )
    fun blockFor(index: Int): Block? = blocks.firstOrNull { index in it.start until it.endExclusive }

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
