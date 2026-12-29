// App page: 테스트검사 (137) — 우울감·기분 변화 생활 맥락
package com.lovematchai

/** Optional two-week ordinal observations; not part of the existing assessment score. */
internal object MoodLifeContextBank {
    enum class Facet(val label: String) {
        DESIRE("하고 싶은 마음"), ACTION("첫 행동 실행"),
        MASKING("힘든 마음을 숨김"), DISCLOSURE("힘든 마음을 알림"),
        SOCIAL_SMILE("사람들 앞에서 웃음"), FELT_JOY("마음으로 느낀 즐거움"),
        LONELINESS("외로움 경험"), CONNECTION_RELIEF("교류 뒤 마음이 편해짐")
    }
    data class Question(val id: String, val facet: Facet, val prompt: String)
    data class Block(val title: String, val start: Int, val endExclusive: Int)
    data class Finding(val facet: Facet, val categories: List<Int>) {
        val median: Int get() = categories.sorted()[categories.size / 2]
        val high: Boolean get() = categories.count { it >= 3 } >= 2 && categories.none { it <= 1 }
        val low: Boolean get() = categories.count { it <= 1 } >= 2 && categories.none { it >= 3 }
    }
    val categoryLabels = listOf("0일", "1~2일", "3~6일", "7~11일", "12~14일")
    private fun scenes(facet: Facet, vararg prompts: String) = prompts.mapIndexed { i, prompt ->
        Question("MOOD-LIFE-V1-${facet.name}-${i + 1}", facet, prompt)
    }
    val questions = listOf(
        scenes(Facet.DESIRE,
            "최근 2주 동안 여유 시간이 생겼을 때 스스로 하고 싶은 활동이 떠오른 날은 며칠인가요?",
            "평소 소중하게 여기던 취미를 해 보고 싶다는 마음이 생긴 날은 며칠인가요?",
            "일상에서 자신을 위해 작은 일을 해 보고 싶다는 마음이 든 날은 며칠인가요?"),
        scenes(Facet.ACTION,
            "최근 2주 동안 하려던 집안일의 첫 단계에 실제로 손을 댄 날은 며칠인가요?",
            "하려고 마음먹은 여가 활동을 실제로 시작한 날은 며칠인가요?",
            "미리 정해 두었던 일의 첫 행동을 실행한 날은 며칠인가요?"),
        scenes(Facet.MASKING,
            "최근 2주 동안 안부를 물었을 때 속마음과 달리 괜찮다고 답한 날은 며칠인가요?",
            "힘든 마음이 있었는데도 다른 사람 앞에서 아무렇지 않은 척한 날은 며칠인가요?",
            "마음이 무거웠지만 가까운 사람에게 그 사실을 숨긴 날은 며칠인가요?"),
        scenes(Facet.DISCLOSURE,
            "최근 2주 동안 신뢰하는 사람에게 마음이 힘들다고 직접 말한 날은 며칠인가요?",
            "말이나 메시지로 지금 느끼는 부담을 솔직히 알린 날은 며칠인가요?",
            "가까운 사람에게 마음의 상태를 나누며 들어 달라고 요청한 날은 며칠인가요?"),
        scenes(Facet.SOCIAL_SMILE,
            "최근 2주 동안 사람들과 대화하며 미소를 지은 날은 며칠인가요?",
            "다른 사람과 함께 있을 때 농담이나 이야기에 웃은 날은 며칠인가요?",
            "인사하거나 만나는 자리에서 밝은 표정을 보인 날은 며칠인가요?"),
        scenes(Facet.FELT_JOY,
            "최근 2주 동안 일상에서 마음부터 기쁘다고 느낀 순간이 있었던 날은 며칠인가요?",
            "좋아하는 활동에서 실제로 즐거움을 느낀 날은 며칠인가요?",
            "작은 좋은 일이 생겼을 때 속으로 기분이 밝아진 날은 며칠인가요?"),
        scenes(Facet.LONELINESS,
            "최근 2주 동안 혼자 있을 때 사람과 마음을 나누고 싶어 외로웠던 날은 며칠인가요?",
            "사람들과 함께 있어도 마음이 연결되지 않아 외롭게 느낀 날은 며칠인가요?",
            "마음속 이야기를 나눌 사람이 없다고 느낀 날은 며칠인가요?"),
        scenes(Facet.CONNECTION_RELIEF,
            "최근 2주 동안 편안한 사람과 이야기를 나눈 뒤 마음이 한결 편해진 날은 며칠인가요?",
            "가까운 사람과 연락을 주고받은 뒤 정서적인 부담이 줄어든 날은 며칠인가요?",
            "누군가와 부담 없이 시간을 보낸 뒤 마음이 편안해진 날은 며칠인가요?")
    ).flatten()
    val blocks = listOf(Block("하고 싶은 마음과 실제 행동", 0, 6), Block("감정 표현과 숨김", 6, 12),
        Block("겉으로 웃는 모습과 실제 기쁨", 12, 18), Block("외로움과 관계에서 얻는 편안함", 18, 24))
    fun blockFor(index: Int) = blocks.firstOrNull { index in it.start until it.endExclusive }
    fun analyze(answers: Map<String, Int?>): Map<Facet, Finding>? {
        val ids = questions.map { it.id }.toSet()
        if (answers.keys.any { it !in ids } || answers.values.any { it != null && it !in 0..4 }) return null
        return questions.groupBy { it.facet }.mapNotNull { (facet, items) ->
            val values = items.mapNotNull { answers[it.id] }
            if (items.size == 3 && values.size == 3) facet to Finding(facet, values) else null
        }.toMap()
    }
}
