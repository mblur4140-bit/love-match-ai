// App page: 테스트검사 (137) — ADHD 선택형 생활 맥락 보강
package com.lovematchai

import kotlin.math.roundToInt

/** Experimental self-report frequency only; not a diagnostic scale, norm, or validated cut-off. */
internal object AdhdLifeContextBank {
    enum class Facet(val label: String) {
        DELAY("착수 지연"), URGENCY("마감 임박 시 착수"), DESIRE("수행 의욕"), INITIATION("실제 착수"),
        INTEREST("관심 활동 집중 유지"), ROUTINE("반복 과제 집중 유지"), EXTERNAL("외부 자극 분산"), INTERNAL("내부 생각 분산"),
        BELONGINGS("물건 위치·준비 실수"), SCHEDULE("일정·약속 기억 실수"), RESUME("중단 후 복귀"), COMPLETION("마무리 행동"),
        IMPACT("생활 영향 경험"), MOOD("기분 변화 시 집중 흔들림"), SLEEP("수면 부족 시 집중 흔들림"), STRUCTURE("구조화 환경 활용")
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
        Question("ADHD-LIFE-V1-${facet.name}-${index + 1}", facet, context, prompt)
    }
    val questions = listOf(
        scenes(Facet.DELAY,
            "집안일" to "해야 할 집안일을 알고도 첫 동작을 나중으로 미뤘다.",
            "서류·업무" to "필요한 서류나 업무를 앞에 두고도 손을 대기까지 시간이 오래 걸렸다.",
            "연락" to "답해야 할 연락을 기억하고 있었지만 답장을 시작하지 않고 미뤘다."),
        scenes(Facet.URGENCY,
            "제출" to "제출 시간이 가까워지자 미뤄 둔 과제에 손을 대기 시작했다.",
            "외출" to "출발 시간이 임박하자 미뤄 둔 준비를 실제로 시작했다.",
            "예약·납부" to "마감 알림을 받은 뒤에야 필요한 예약이나 납부를 시작했다."),
        scenes(Facet.DESIRE,
            "개인 목표" to "개인적으로 정한 목표를 끝까지 해내고 싶은 마음이 들었다.",
            "책임" to "맡은 일을 제대로 마치고 싶다는 마음이 있었다.",
            "배움" to "배우기로 한 것을 꾸준히 해 보고 싶다는 마음이 있었다."),
        scenes(Facet.INITIATION,
            "개인 목표 실천" to "하기로 정한 개인 목표의 첫 행동을 계획한 때에 시작했다.",
            "맡은 일" to "맡은 일을 시작하기로 한 시간에 첫 단계를 실행했다.",
            "학습 시작" to "배우기로 한 활동을 정한 때에 실제로 열거나 준비했다."),
        scenes(Facet.INTEREST,
            "즐기는 활동" to "좋아하는 활동을 하는 동안 다른 일로 자주 옮겨 가지 않고 이어 갔다.",
            "관심 주제" to "관심 있는 내용을 읽거나 볼 때 정한 구간을 집중해서 마쳤다.",
            "취미 프로젝트" to "흥미로운 취미 작업을 중간에 다른 일을 하지 않고 이어 갔다."),
        scenes(Facet.ROUTINE,
            "반복 정리" to "재미가 적은 반복 정리 작업도 하기로 한 범위까지 집중을 이어 갔다.",
            "단순 기록" to "단순한 기록이나 입력을 하는 동안 다른 일로 옮겨 가지 않고 계속했다.",
            "일상 확인" to "반복되는 확인 작업을 하면서 정한 구간을 집중해서 마쳤다."),
        scenes(Facet.EXTERNAL,
            "알림" to "한 가지 일을 하는 중 휴대전화 알림 때문에 주의가 다른 곳으로 향했다.",
            "주변 소리" to "해야 할 일에 집중하다 주변 대화나 소리에 정신이 팔렸다.",
            "시각 자극" to "작업 도중 화면이나 주변의 움직임에 주의가 옮겨 갔다."),
        scenes(Facet.INTERNAL,
            "조용한 작업" to "주변이 조용해도 떠오른 생각 때문에 하던 일에 집중하기 어려웠다.",
            "걱정" to "해야 할 일과 무관한 걱정이나 계획이 떠올라 작업의 흐름이 끊겼다.",
            "연상" to "읽거나 듣던 내용에서 다른 생각이 이어져 원래 내용으로 돌아오기 어려웠다."),
        scenes(Facet.BELONGINGS,
            "열쇠·지갑" to "사용한 물건을 어디에 두었는지 떠오르지 않아 한동안 찾았다.",
            "외출 준비" to "외출한 뒤 필요한 물건을 두고 왔다는 것을 알아차렸다.",
            "공용 공간" to "일시적으로 내려둔 물건을 챙기지 않아 다시 찾으러 갔다."),
        scenes(Facet.SCHEDULE,
            "약속" to "이미 알고 있던 약속 시간을 놓치거나 직전에 알아차렸다.",
            "해야 할 일" to "기억해 두려던 일을 다른 활동 중 잊어버렸다.",
            "정기 일정" to "반복되는 일정인데도 날짜나 시간을 깜빡했다."),
        scenes(Facet.RESUME,
            "인터럽트" to "다른 부탁으로 작업을 멈춘 뒤 원래 하던 일로 돌아왔다.",
            "통화 후" to "통화나 메시지로 끊겼던 작업을 이전 단계부터 다시 이어 갔다.",
            "휴식 후" to "쉬는 시간을 마친 뒤 하던 활동을 정한 시간에 재개했다."),
        scenes(Facet.COMPLETION,
            "정리 마무리" to "시작한 정리 작업의 마지막 확인까지 마쳤다.",
            "서류 제출" to "시작한 서류나 과제의 마지막 단계를 끝내고 제출했다.",
            "개인 프로젝트" to "이미 시작한 개인 작업의 남은 단계를 끝내고 마무리했다."),
        scenes(Facet.IMPACT,
            "시간 손실" to "주의나 실행이 흐트러져 예정한 시간보다 늦게 중요한 일을 마쳤다.",
            "관계·약속" to "깜빡하거나 흐름을 놓친 일 때문에 상대와 약속을 다시 조정해야 했다.",
            "일상 책임" to "시작이나 집중이 어려워 맡은 일의 일정이나 결과에 실제 지장이 생겼다."),
        scenes(Facet.MOOD,
            "걱정 많은 날" to "걱정이 많았던 날은 평소 하던 일에도 집중하기 더 어려웠다.",
            "기분 변화" to "기분이 크게 달라진 날은 할 일의 흐름도 평소와 달라졌다.",
            "긴장 상황" to "긴장한 뒤에 평소 쉽게 하던 과제의 집중을 이어 가기 더 어려웠다."),
        scenes(Facet.SLEEP,
            "늦게 잠든 다음 날" to "잠을 평소보다 적게 잔 다음 날 집중을 유지하기 더 어려웠다.",
            "수면 중 깨기" to "잠을 설친 뒤에는 평소 기억하던 순서나 내용을 더 자주 놓쳤다.",
            "피곤한 날" to "충분히 쉬지 못한 날은 과제를 이어 가기 더 어려웠다."),
        scenes(Facet.STRUCTURE,
            "목록" to "해야 할 일을 작은 순서로 적어 둔 때 실행에 도움이 됐다.",
            "알림 일정" to "약속이나 준비 시간에 알림을 설정한 때 필요한 행동을 챙기는 데 도움이 됐다.",
            "작업 환경" to "작업 공간을 정리하거나 다음 단계를 표시한 때 하던 일을 이어 가기 쉬웠다.")
    ).flatten()
    val blocks = listOf("미루기·마감·실행","흥미·몰입·주의 분산","기억·복귀·마무리","생활 영향·기분·수면·환경")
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
