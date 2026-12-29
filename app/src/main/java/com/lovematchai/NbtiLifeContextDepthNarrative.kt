// App page: 테스트검사 (137)
package com.lovematchai

import com.lovematchai.NbtiLifeContextBank.Facet
import com.lovematchai.NbtiLifeContextBank.Finding

/** v2 contextual stories; only explicitly measured pairs affect the trial report. */
internal object NbtiLifeContextDepthNarrative {
    private data class Scene(val lead: String, val detail: String)
    private data class PairStory(
        val a: Facet, val b: Facet, val index: Int,
        val earlierA: Facet?, val earlierB: Facet?, val scenes: List<Scene>
    )
    private val stories = listOf(
        PairStory(Facet.ROUTINE, Facet.NOVELTY, 0, Facet.NARRATIVE, Facet.MEANING, listOf(
            Scene("당신에게 정해진 일상과 새로운 경험은 서로 경쟁하는 관계가 아닙니다.", "아침은 늘 같은 순서로 준비하면서도 쉬는 날에는 가 보지 않은 골목으로 걸음을 옮길 수 있습니다. 익숙한 생활이 바닥을 잡아 주고 새로운 경험은 그 위에 재미를 더하는 셈입니다."),
            Scene("하루의 리듬이 익숙할 때 생활이 한결 편안한 사람입니다.", "물건을 두는 자리나 아침 준비 순서가 정해져 있으면 불필요한 선택을 줄일 수 있습니다. 주말에도 이미 마음에 들었던 장소나 메뉴를 다시 찾는 편일 수 있겠군요."),
            Scene("당신의 생활에는 정해진 순서보다 직접 골라 보는 재미가 더 많이 나타납니다.", "늘 먹던 메뉴 대신 처음 보는 음식을 고르고, 여유가 생기면 다른 길을 걸어 봅니다. 작은 새로움이 하루를 다르게 보내는 계기가 될 수 있습니다."),
            Scene("일상을 일정한 규칙으로 정돈하거나 일부러 새 경험을 찾는 모습은 모두 드물게 나타납니다.", "익숙한 방식에 꼭 얽매이지 않지만 그렇다고 매번 새로운 계획을 세우지도 않을 수 있습니다. 눈앞의 필요나 함께하는 사람에 맞추어 하루를 보내는 모습도 가능하겠습니다."),
            Scene("정리하는 습관과 새로운 경험에 대한 행동 빈도가 장면마다 다릅니다.", "집에서는 물건을 제자리에 놓지만 외출할 때는 즉흥적인 선택을 즐길 수 있듯, 두 습관이 어떤 공간에서 나타나는지 구별하면 일상의 리듬을 더 잘 이해할 수 있습니다.")
        )),
        PairStory(Facet.HELP_OFFER, Facet.HELP_SEEK, 2, Facet.CONSIDERATION, Facet.ASSERTION, listOf(
            Scene("당신에게는 도움을 주는 일과 도움을 받는 일이 비교적 자연스럽게 함께 나타납니다.", "동료가 막히면 먼저 도울 일을 묻고, 반대로 내가 어려울 때도 경험 있는 사람에게 질문할 수 있겠습니다. 관계에서 혼자 버티기보다 필요한 부분을 함께 해결하는 모습이 두드러집니다."),
            Scene("남이 어려울 때 먼저 손을 내미는 것에 비해 내가 도움을 부탁하는 일은 드문 편입니다.", "친구의 고민에는 시간을 내어 주면서도 자신의 문제가 생기면 직접 해결할 방법부터 찾아볼 수 있겠군요. 주변에서는 든든한 사람이라고 느끼지만 당신에게 어떤 도움이 필요한지는 놓칠 수 있습니다."),
            Scene("필요한 도움을 요청하는 행동은 자주 하지만 내가 먼저 도울 일을 제안하는 빈도는 낮습니다.", "낯선 업무에 막히면 잘 아는 사람에게 질문하는 것이 자연스러울 수 있습니다. 상대가 직접 부탁하기 전까지는 그 사람의 일을 건드리지 않는 방식으로 관계를 유지할 수도 있습니다."),
            Scene("도움을 먼저 제안하거나 요청으로 표현하는 행동이 모두 많지는 않습니다.", "친구를 만나면 각자의 일을 직접 해결하다가 필요한 때에만 협의하는 관계가 편할 수 있습니다. 도움을 주고받는 빈도와 상대를 아끼는 마음은 같은 정보가 아닙니다."),
            Scene("도움을 제안하는 장면과 도움을 청하는 장면의 빈도가 서로 다릅니다.", "가족에게는 먼저 도움을 제안해도 낯선 공동 활동에서는 누가 무엇을 맡을지 확인할 때까지 기다릴 수 있습니다. 친밀도와 역할에 따라 협력 방식이 어떻게 달라지는지 살펴볼 만합니다.")
        )),
        PairStory(Facet.SOCIAL_START, Facet.CLOSE_DISCLOSURE, 3, Facet.RECOVERY, Facet.ADAPTATION, listOf(
            Scene("먼저 대화의 문을 열고 친한 사람에게는 개인적인 이야기도 나누는 편입니다.", "처음 참여하는 모임에서 말을 건넨 뒤, 가까워진 상대에게는 오래 간직해 온 취향이나 가치관을 이야기할 수 있습니다. 가벼운 교류가 더 깊은 이해로 이어질 여지가 있습니다."),
            Scene("사람들과 대화를 시작하는 일은 익숙하지만 자신의 깊은 이야기를 꺼내는 일은 드문 편입니다.", "모임에서는 먼저 분위기를 풀어도 친해진 상대에게 과거의 경험이나 개인적인 기준을 많이 이야기하지 않을 수 있겠습니다. 주변이 보는 친근한 모습과 당신이 지키는 사적인 영역은 별개입니다."),
            Scene("낯선 사람 앞에서는 먼저 말을 꺼내는 일이 드물어도 친밀한 관계에서는 자기 이야기를 많이 나눌 수 있습니다.", "첫 모임에서는 대화를 들으며 자리를 익히고, 오래 알고 지낸 친구 앞에서는 어린 시절 경험이나 삶에서 중요하게 여기는 것을 자연스럽게 이야기할 수 있습니다. 친밀함이 표현의 폭을 넓히는 모습입니다."),
            Scene("먼저 대화를 열거나 가까운 사람에게 개인 이야기를 나누는 빈도가 모두 낮게 나타납니다.", "필요한 대화를 하고 함께 시간을 보내되 사적인 경험을 자세히 공유하지 않는 관계가 편할 수도 있습니다. 말의 양만으로 관계의 깊이를 정할 수는 없습니다."),
            Scene("대화를 먼저 시작하는 행동과 개인적 내용을 나누는 행동은 상황에 따라 달라집니다.", "공동 취미에서는 쉽게 말을 걸어도 개인 이야기는 상대를 충분히 알고 난 다음에 할 수 있습니다. 어떤 자리에서 문을 열고 어떤 관계에서 자신을 보여 주는지 나누어 보세요.")
        )),
        PairStory(Facet.TASK_START, Facet.FOLLOW_THROUGH, 4, Facet.DELIBERATION, Facet.TRIAL, listOf(
            Scene("계획한 일에 제때 손을 대고 정한 분량을 마치는 모습이 모두 뚜렷합니다.", "정해 둔 시간에 자료를 펼친 뒤 오늘 완료하기로 한 범위까지 진행할 수 있겠습니다. 시작과 마무리라는 두 단계가 이어지면서 작은 일들이 쌓여 결과로 남는 생활 방식입니다."),
            Scene("일을 제때 시작하는 모습은 자주 나타나지만 처음 정한 분량까지 마치는 모습은 상대적으로 드뭅니다.", "책상에 앉아 작업을 시작하기는 어렵지 않아도 다른 일이나 새로운 관심사가 생기면 원래 목표를 바꿀 수 있습니다. 무엇을 시작하는가와 어디까지 끝내는가를 따로 관리할 때 자신의 실행 방식을 더 잘 활용할 수 있습니다."),
            Scene("예정한 시점에 일을 시작하는 빈도는 낮지만 시작한 뒤에 정해 둔 분량을 마치는 편입니다.", "시작하기로 한 시간을 넘겨서 책상을 정리할 수 있지만, 일단 손을 대고 나면 처음 목표했던 단계까지 이어 갈지도 모릅니다. 숨을 고르는 구간과 마무리를 향해 집중하는 구간의 차이가 당신의 일상에서 중요한 단서입니다."),
            Scene("예정한 시점에 시작하거나 정한 분량을 끝내는 행동은 모두 자주 나타나지 않습니다.", "일이 필요한 시점에 나누어 진행하다가 상황에 맞춰 목표를 바꾸는 날도 있겠습니다. 실제로 잘 돌아가는 시작 조건과 마칠 수 있는 분량은 별도로 살펴볼 문제입니다."),
            Scene("시작 시간과 마무리 범위를 지키는 빈도가 과제나 상황에 따라 다릅니다.", "집안일은 바로 끝내도 개인 프로젝트는 시간을 두고 여러 차례 이어 갈 수 있습니다. 무엇을 할 때 시작이 쉬운지, 무엇을 끝낼 때 집중이 잘 이어지는지가 더 중요한 정보입니다.")
        )),
        PairStory(Facet.EVENT_REVISIT, Facet.REPAIR, 5, Facet.FEELING, Facet.EXPRESSION, listOf(
            Scene("당신은 불편했던 대화를 돌아본 뒤 관계를 풀기 위해 다시 말을 건네는 편입니다.", "친구와 의견이 어긋난 뒤 그날 어떤 말이 엇갈렸는지 생각하고 나중에 뜻을 확인하는 대화를 제안할 수 있겠습니다. 마음속에서 사건을 정리하는 시간이 다음 대화의 재료로 이어지는 모습입니다."),
            Scene("당신은 다툰 뒤 마음속으로 그 일을 오래 생각하는 데 비해 상대에게 먼저 연락하는 일은 드문 편입니다.", "집에 돌아와 대화의 어느 지점에서 뜻이 달라졌는지 여러 번 생각하더라도 먼저 연락하지 않을 수 있겠군요. 관계가 끝났다는 뜻은 아닙니다. 마음속 정리와 상대에게 전달하는 일이 다른 속도로 움직이는 모습입니다."),
            Scene("당신은 다툰 일을 오래 되짚기보다 오해를 풀기 위해 다시 대화를 시작하는 편입니다.", "함께 일하다 생긴 오해가 있다면 지나간 말을 하나하나 떠올리기보다 다시 이야기를 나눌 시간을 제안할 수 있습니다. 지나간 장면보다 지금 확인할 수 있는 내용에 초점을 두는 방식입니다."),
            Scene("당신은 다툰 일을 자세히 되짚거나 먼저 화해를 제안하는 일이 비교적 드문 편입니다.", "의견이 맞지 않았던 일이 끝나면 각자의 시간을 가진 뒤 다시 평소의 일상으로 돌아갈 수 있겠습니다. 시간이 지나기를 기다리는 방식과 적극적으로 대화를 여는 방식은 서로 다른 관계 행동입니다."),
            Scene("당신은 다툰 뒤 어떤 때에는 혼자 생각하고 어떤 때에는 대화로 풀어 가는 편입니다.", "가벼운 오해는 바로 이야기하고 중요한 대화의 경우에는 혼자 차분히 정리하는 시간을 먼저 가질 수도 있습니다. 불편했던 장면마다 어떤 방식이 자연스러웠는지 살펴보면 자신의 관계 회복 방식을 알 수 있습니다.")
        )),
        PairStory(Facet.AUTONOMY, Facet.ACHIEVEMENT, 6, null, null, listOf(
            Scene("당신에게는 내 방식으로 선택할 자유와 목표에 가까워지는 기쁨이 모두 동기를 만드는 요소입니다.", "방법을 스스로 정한 뒤 눈에 보이는 결과까지 확인할 수 있는 일에서 의욕을 이어 갈 여지가 있습니다. 자유롭게 방향을 잡고 작은 진척을 확인하면 흥미가 구체적인 성과로 이어지는 과정을 즐길 수 있겠습니다."),
            Scene("당신을 움직이는 힘은 눈에 보이는 진척보다는 자기 방식으로 할 수 있는 자유에 더 가깝습니다.", "같은 과제라도 내용과 방법을 직접 고를 수 있으면 더 적극적으로 접근할 수 있습니다. 정해진 성과표를 채우는 기쁨보다 선택하는 과정 자체가 활동을 지속할 이유가 될 수 있겠습니다."),
            Scene("스스로 방식을 정하는 자유보다 결과가 한 단계씩 쌓이는 경험에서 얻는 동기가 뚜렷합니다.", "구체적으로 마친 분량이나 늘어난 실력을 눈으로 확인하면 다음 목표를 향해 다시 마음을 낼 수 있겠습니다. 가능한 선택지를 계속 늘리는 것보다 완료한 부분이 보이는 환경이 매력적으로 느껴질 수 있습니다."),
            Scene("선택의 자유나 진척을 확인하는 일이 의욕으로 이어지는 모습은 두 지표 모두 자주 나타나지 않습니다.", "내가 방식을 직접 정하거나 완료한 일을 세는 것 외에 함께하는 사람, 주제의 재미, 당장의 필요 등 다른 조건이 행동의 이유가 될 수 있습니다. 현재 응답에서 특히 반응이 잘 나타나는 조건을 더 찾아볼 여지가 있습니다."),
            Scene("어떤 활동은 선택할 수 있을 때, 다른 활동은 결과가 눈에 보일 때 의욕이 달라집니다.", "취미에서 내 방식이 중요하더라도 일에서는 결과를 확인하는 순간이 더 만족스러울 수 있습니다. 앞서 답한 구체적인 활동들을 구별하면 어떤 환경이 동기를 만드는지 더 선명해집니다.")
        ))
    )

    fun enrich(
        baseline: List<NbtiCuriosityProfessionalReport.Item>,
        findings: Map<Facet, Finding>
    ): List<NbtiCuriosityProfessionalReport.Item> {
        val rows = baseline.toMutableList()
        // Direct life answers take precedence over axis-derived portrait examples.
        // Keep the representative type and original axis lead intact.
        rows[0] = refreshPortrait(rows[0], findings)
        for (story in stories) {
            val a = findings[story.a] ?: continue
            val b = findings[story.b] ?: continue
            val scene = story.scenes[when {
                a.high && b.high -> 0
                a.high && b.low -> 1
                a.low && b.high -> 2
                a.low && b.low -> 3
                else -> 4
            }]
            val description = if (!a.high && !a.low || !b.high && !b.low) {
                fun direction(f: Finding) = when {
                    f.high -> "${f.facet.label}은 높은 빈도로 나타납니다"
                    f.low -> "${f.facet.label}은 낮은 빈도로 나타납니다"
                    else -> "${f.facet.label}은 장면마다 응답이 다릅니다"
                }
                if (story.index == 5) scene.lead + " ${direction(a)}. ${direction(b)}."
                else "${direction(a)}. ${direction(b)}."
            } else scene.lead
            val lead = "$description ${a.metric} · ${b.metric}."
            val row = rows[story.index]
            val paragraphs = when {
                story.index == 0 -> row.paragraphs.toMutableList().apply {
                    add(lastIndex, lead + " " + scene.detail)
                }
                story.index == 6 -> {
                    val synthesis = motivationSynthesis(findings, a, b)
                    listOf(lead, scene.detail, synthesis,
                        "자동 생성된 자기이해 해석으로, 답한 생활 장면의 빈도와 네 가지 선호 축을 구분해 읽습니다. 인구 백분위나 전문가 진단은 아닙니다.")
                }
                // Start/finish evidence enriches Q5 but cannot replace a direct answer about
                // thought versus action. Combine later examples into one new paragraph.
                story.index == 4 -> row.paragraphs + "$lead ${scene.detail}"
                story.index == 5 -> {
                    val detail = "$description ${scene.detail} ${a.metric} · ${b.metric}."
                    if (findings.containsKey(Facet.FEELING) && findings.containsKey(Facet.EXPRESSION))
                        row.paragraphs + detail
                    else listOf(description, "${scene.detail} ${a.metric} · ${b.metric}.")
                }
                story.earlierA != null && story.earlierB != null && findings.containsKey(story.earlierA) && findings.containsKey(story.earlierB) ->
                    row.paragraphs + listOf(lead, scene.detail)
                else -> listOf(lead, scene.detail)
            }
            rows[story.index] = row.copy(paragraphs = paragraphs)
        }
        return NbtiLifeContextPersonalNarrative.enrich(rows, findings)
    }

    private fun refreshPortrait(
        row: NbtiCuriosityProfessionalReport.Item,
        findings: Map<Facet, Finding>
    ): NbtiCuriosityProfessionalReport.Item {
        val paragraphs = row.paragraphs.toMutableList()
        if (paragraphs.size < 5) return row
        val consideration = findings[Facet.CONSIDERATION]
        val assertion = findings[Facet.ASSERTION]
        val social = findings[Facet.SOCIAL_START]
        val disclosure = findings[Facet.CLOSE_DISCLOSURE]
        val relationship = mutableListOf<String>()
        if (consideration != null && assertion != null) {
            relationship += when {
                consideration.high && assertion.high -> "관계에서는 상대의 사정을 알아보면서도 내가 원하는 것을 함께 이야기하는 모습이 뚜렷합니다."
                consideration.high && assertion.low -> "관계에서 다른 사람의 사정을 알아보는 일은 자연스럽지만, 정작 내 취향을 밝혀야 하는 순간에는 말이 줄어들 수 있습니다."
                consideration.low && assertion.high -> "함께 결정을 내릴 때 상대의 사정을 먼저 확인하는 행동보다 자신의 선택이나 역할을 명확히 알리는 모습이 더 자주 나타납니다."
                consideration.low && assertion.low -> "상대의 의견을 직접 묻거나 나의 입장을 명시하는 행동은 모두 자주 나타나지 않았습니다."
                else -> "상대의 사정을 알아보거나 내 의견을 밝히는 모습은 상황마다 다르게 나타났습니다."
            }
        }
        if (social != null && disclosure != null) {
            relationship += when {
                social.high && disclosure.high -> "낯선 자리에서도 대화를 열고, 가까워진 사람에게는 사적인 이야기까지 나눌 수 있겠습니다."
                social.high && disclosure.low -> "처음 만난 사람과도 먼저 말을 나누지만 개인의 경험이나 가치관은 사적인 영역으로 남겨 두는 편입니다."
                social.low && disclosure.high -> "처음에는 말을 아껴도 가까운 사람에게는 자신의 경험과 생각을 풍부하게 나누는 면이 있습니다."
                social.low && disclosure.low -> "새로운 대화를 시작하거나 개인사를 나누기보다는 함께 지내는 다른 방식에서 편안함을 찾을 수도 있습니다."
                else -> "대화를 여는 일과 개인 이야기를 나누는 일은 상대와 상황에 따라 달라집니다."
            }
        }
        if (relationship.isNotEmpty()) paragraphs[2] = relationship.joinToString(" ")
        val deliberation = findings[Facet.DELIBERATION]
        val trial = findings[Facet.TRIAL]
        val start = findings[Facet.TASK_START]
        val finish = findings[Facet.FOLLOW_THROUGH]
        val work = mutableListOf<String>()
        if (deliberation != null && trial != null) {
            work += when {
                deliberation.high && trial.high -> "새로운 일을 앞두고 생각을 정리하는 행동과 작은 시도를 통해 알아보는 행동이 함께 나타납니다."
                deliberation.high && trial.low -> "새로운 일을 앞두면 첫 행동부터 시도하기보다 머릿속으로 선택을 정리하는 시간이 자연스럽습니다."
                deliberation.low && trial.high -> "새로운 일의 방법을 알아 갈 때에는 여러 가능성을 오래 검토하기보다 작은 실행으로 정보를 얻는 쪽이 두드러집니다."
                deliberation.low && trial.low -> "새로운 선택에서 사전 숙고와 작은 탐색 행동은 모두 자주 나타나지 않았습니다."
                else -> "일에 앞서 생각을 정리하는 과정과 직접 시도하는 과정의 비중은 상황에 따라 달라집니다."
            }
        }
        if (start != null && finish != null) {
            work += when {
                start.high && finish.high -> "하기로 정한 시간에 손을 대고 목표했던 범위까지 진행하는 습관이 함께 보입니다."
                start.high && finish.low -> "예정된 시점에 일을 시작하는 모습은 분명하지만 처음 정한 범위까지 이어 가는 빈도는 낮았습니다."
                start.low && finish.high -> "일에 손을 대는 시점은 예정과 달라질 수 있지만, 시작한 뒤에는 정했던 범위까지 이어 가는 모습이 뚜렷합니다."
                start.low && finish.low -> "처음 정한 시작 시간과 완료 범위를 지키는 행동은 두 가지 모두 드문 편입니다."
                else -> "일을 시작하는 시점과 정해 둔 분량을 끝내는 방식은 과제마다 차이가 납니다."
            }
        }
        if (work.isNotEmpty()) paragraphs[3] = work.joinToString(" ")
        return row.copy(paragraphs = paragraphs)
    }

    private fun motivationSynthesis(findings: Map<Facet, Finding>, autonomy: Finding, achievement: Finding): String {
        val start = findings[Facet.TASK_START]
        val finish = findings[Facet.FOLLOW_THROUGH]
        return when {
            start != null && finish != null && autonomy.high && start.low ->
                "하고 싶은 마음이 생기는 것과 실제 시작하는 시점은 다른 정보입니다. 방법을 선택하는 여유가 동기를 만들더라도 계획했던 시간에 첫 행동을 옮기는 빈도는 낮았습니다. 자유롭게 고른 목표에 구체적인 첫 단계를 붙여 보는 방법이 어울릴 수 있습니다."
            start != null && finish != null && achievement.high && finish.low ->
                "진척을 확인하는 일에 의욕을 느끼는 것과 처음 정한 범위까지 마무리하는 행동에는 차이가 있습니다. 성취의 기쁨을 더 자주 만날 수 있도록 완료 기준을 작은 단위로 정하는 방식이 어울리겠습니다."
            start != null && finish != null && start.high && finish.high ->
                "시작과 완료에 대한 응답도 꾸준한 방향을 보입니다. 마음이 움직이는 조건과 실제 일의 진행 방식이 연결될 수 있는 구조입니다. 선택의 폭과 눈에 보이는 완료 기준 중 본인에게 더 중요한 요소를 활용해 보세요."
            start != null && finish != null && start.low && finish.high ->
                "특히 시작과 마무리를 구분해 읽을 필요가 있습니다. 예정된 시작 시점보다 일단 시작한 뒤 목표 범위까지 진행하는 모습이 더 뚜렷합니다. 의욕이 생긴 순간 작은 첫 행동을 정해 두면 자신에게 맞는 실행 리듬을 찾을 단서가 될 수 있습니다."
            else -> "동기의 원천은 유형을 결정하는 네 가지 선호와 별개의 생활 정보입니다. 의욕이 생겼던 활동의 구체적인 조건을 기억해 두면 다음 선택에서 자신에게 필요한 환경을 찾는 데 활용할 수 있습니다."
        }
    }
}
