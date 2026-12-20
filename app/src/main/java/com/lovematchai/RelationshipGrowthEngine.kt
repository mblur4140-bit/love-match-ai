package com.lovematchai

enum class GrowthFocus(val label: String) {
    LISTENING("경청과 이해"), APPRECIATION("감사와 표현"), TRUST("신뢰와 약속"),
    CONFLICT_REPAIR("갈등 회복"), BOUNDARIES("건강한 경계"), QUALITY_TIME("함께하는 시간")
}
data class GrowthPlanInput(val context: RelationshipContext, val focus: GrowthFocus,
    val durationDays: Int = 7, val availableMinutesPerDay: Int = 10, val personalGoal: String = "")
data class GrowthDayTask(val day: Int, val title: String, val action: String,
    val reflection: String, val estimatedMinutes: Int)
data class RelationshipGrowthPlan(val title: String, val introduction: String, val durationDays: Int,
    val weeklyMilestones: List<String>, val tasks: List<GrowthDayTask>,
    val progressGuidance: String, val limitation: String)

/** Offline habit-plan generator: small, measurable relationship exercises. */
object RelationshipGrowthEngine {
    private data class Practice(val title: String, val action: String, val reflection: String)
    private val practices = mapOf(
        GrowthFocus.LISTENING to listOf(
            Practice("판단 없이 듣기", "상대의 이야기를 5분 동안 듣고 해결책을 말하기 전에 핵심을 한 문장으로 요약해 보세요.", "상대가 내 말을 정확히 이해했다고 느꼈을까?"),
            Practice("확인 질문 하나", "추측 대신 열린 질문을 하나 해보세요. 예: '그때 가장 중요했던 점은 무엇이었어?'", "질문이 대화를 넓혔을까?"),
            Practice("다른 관점 적기", "같은 사건을 내 관점과 상대 관점에서 각각 적고 차이를 찾아보세요.", "새롭게 알게 된 사실은 무엇일까?")
        ),
        GrowthFocus.APPRECIATION to listOf(
            Practice("구체적인 감사", "상대의 실제 행동 한 가지를 짚어 고마움을 전해 보세요.", "상대가 어떤 부분에서 인정받았다고 느꼈을까?"),
            Practice("작은 표현", "상대가 편안하게 받아들이는 방식인지 확인하고 부담 없는 표현을 건네 보세요.", "상대가 편안한 표현이었을까?"),
            Practice("좋았던 순간", "최근 함께한 좋은 순간을 하나 말하고 좋았던 이유를 나눠보세요.", "반복하고 싶은 요소는 무엇일까?")
        ),
        GrowthFocus.TRUST to listOf(
            Practice("작은 약속", "이번 주 지킬 수 있는 작고 구체적인 약속을 하나 정하세요.", "약속이 현실적으로 지킬 수 있는 크기였을까?"),
            Practice("진행 상황 공유", "약속을 지키기 어렵다면 미리 알리고 가능한 대안을 제안해 보세요.", "예측 가능성을 높이는 데 무엇이 도움이 됐을까?"),
            Practice("책임 있는 점검", "잘된 점과 어려웠던 점을 나누고 다음 약속을 조정하세요.", "서로 책임을 나누었을까?")
        ),
        GrowthFocus.CONFLICT_REPAIR to listOf(
            Practice("사실과 해석", "불편했던 일을 관찰한 사실과 내가 붙인 해석으로 나눠 적어보세요.", "확인되지 않은 추측은 무엇이었을까?"),
            Practice("영향 인정", "상대가 받은 영향을 먼저 듣고, 내 몫이 있다면 인정해 보세요.", "상대의 경험을 충분히 들었을까?"),
            Practice("다음 행동 합의", "다음에 비슷한 일이 생겼을 때 각자 할 행동을 하나씩 정하세요.", "합의가 구체적이고 실행 가능할까?")
        ),
        GrowthFocus.BOUNDARIES to listOf(
            Practice("나의 한계 확인", "지키고 싶은 시간·공간·역할의 경계를 하나 적으세요.", "내가 지키려는 필요는 무엇일까?"),
            Practice("존중하는 표현", "'나는 ___이 필요해. ___까지는 가능해' 형식으로 말해 보세요.", "경계를 분명하면서 존중 있게 전달했을까?"),
            Practice("대안 찾기", "서로의 한계를 확인하고 동의하는 대안을 하나 찾아보세요.", "누구 한쪽의 희생만으로 유지되는 합의는 아닐까?")
        ),
        GrowthFocus.QUALITY_TIME to listOf(
            Practice("함께할 시간", "둘 다 부담 없는 시간과 활동을 정하고 상대의 동의를 확인하세요.", "시간과 활동이 서로에게 현실적이었을까?"),
            Practice("방해 없는 대화", "가능하다면 10분 동안 알림을 끄고 한 가지 주제로 이야기해 보세요.", "집중과 편안함이 있었을까?"),
            Practice("다음 활동 제안", "함께하고 싶은 활동을 각자 하나씩 제안하고 공통점을 찾아보세요.", "함께하고 싶은 이유를 알게 되었을까?")
        )
    )
    fun create(input: GrowthPlanInput): RelationshipGrowthPlan {
        val duration = if (input.durationDays >= 30) 30 else 7
        val minutes = input.availableMinutesPerDay.coerceIn(5, 30)
        val set = practices.getValue(input.focus)
        val contextIntro = when (input.context) {
            RelationshipContext.ROMANTIC -> "연인 관계의 친밀감과 자율성을 함께 존중하는 실천입니다."
            RelationshipContext.FRIENDSHIP -> "친구 사이의 신뢰와 각자의 생활 리듬을 존중하는 실천입니다."
            RelationshipContext.WORKPLACE -> "직장 내 역할과 전문적 경계를 지키며 협업을 개선하는 실천입니다."
            RelationshipContext.FAMILY -> "가족 구성원 각자의 선택과 경계를 존중하는 실천입니다."
        }
        val tasks = (1..duration).map { day ->
            val p = set[(day - 1) % set.size]
            val action = if (input.context == RelationshipContext.WORKPLACE)
                p.action.replace("상대", "동료").replace("함께한 좋은 순간", "협업에서 좋았던 순간")
                else if (input.context == RelationshipContext.FAMILY) p.action.replace("상대", "가족 구성원") else p.action
            GrowthDayTask(day, p.title, action, p.reflection, minutes)
        }
        val milestones = if (duration == 7) listOf(
            "1~2일: 현재 관계의 필요와 기대 관찰", "3~5일: 작고 구체적인 행동 시도", "6~7일: 경험을 점검하고 다음 실천 정하기"
        ) else listOf(
            "1주차: 현재 패턴과 서로의 필요 파악", "2주차: 작은 행동 반복 및 실행 가능성 점검",
            "3주차: 어려웠던 상황에 맞춰 실천 조정", "4주차: 변화와 남은 과제 정리"
        )
        val goal = input.personalGoal.trim().take(120)
        return RelationshipGrowthPlan(
            title = "${input.context.label} · ${input.focus.label} ${duration}일 성장 플랜",
            introduction = "$contextIntro 하루 약 ${minutes}분, 부담이 적은 행동으로 시작합니다." +
                if (goal.isNotBlank()) " 개인 목표: $goal" else "",
            durationDays = duration, weeklyMilestones = milestones, tasks = tasks,
            progressGuidance = "완료 여부보다 서로 동의했는지, 실행이 현실적이었는지, 어떤 점이 편안하거나 어려웠는지 기록하세요. 놓친 날은 벌점 없이 다음 실천부터 이어가면 됩니다.",
            limitation = "이 계획은 선택한 목표에 맞춘 오프라인 행동 제안이며 관계 개선이나 상대의 참여를 보장하지 않습니다. 상대의 동의 없이 과제를 강요하지 마세요. 폭력·위협·강압이 있는 관계에서는 안전과 전문 지원이 우선입니다."
        )
    }
}
