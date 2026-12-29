// App page: 테스트검사 (137)
package com.lovematchai

import com.lovematchai.NbtiLifeContextBank.Facet
import com.lovematchai.NbtiLifeContextBank.Finding

/** v3 personal values, relationships and self-evaluation, based on measured pairs only. */
internal object NbtiLifeContextPersonalNarrative {
    private data class Scene(val conclusion: String, val life: String)
    private data class PairStory(
        val first: Facet, val second: Facet, val section: Int,
        val earlier: List<Pair<Facet, Facet>>, val scenes: List<Scene>
    )
    private val stories = listOf(
        PairStory(Facet.VALUE_CONSISTENCY, Facet.VALUE_REASSESS, 0, listOf(), listOf(
            Scene("당신은 중요하게 생각하는 기준을 지키면서도 필요할 때 그 기준을 다시 살펴보는 사람입니다.", "가령 소비를 할 때 가격만 보고 고르지 않되, 새로운 사실을 알게 되면 예전에 세웠던 기준을 바꿀 수 있습니다. 쉽게 휩쓸리지 않는 모습과 배우면서 수정하는 태도가 함께 나타납니다."),
            Scene("당신에게는 쉽게 바꾸지 않는 중요한 생활 기준이 있는 편입니다.", "다른 사람들이 더 편한 선택을 권하더라도 본인이 중요하게 여기는 이유가 분명하면 다른 길을 택할 수 있습니다. 어떤 선택에서 이 기준이 특히 도움이 되는지 알아두면 자신다운 결정에 활용할 수 있습니다."),
            Scene("생각의 기준을 다시 검토하는 일은 자주 하지만 그 기준을 실제 선택에서 계속 지키는 빈도는 낮습니다.", "새로운 의견을 들으며 생각을 넓히는 데 익숙해도 실제로 시간이나 비용을 써야 하는 때에는 다른 조건을 우선할 수 있습니다. 생각을 바꾸는 자유와 생활에서 선택을 이어 가는 것은 서로 다른 모습입니다."),
            Scene("정해 둔 가치를 선택에 반영하거나 판단 기준 자체를 다시 검토하는 행동은 둘 다 드물게 나타납니다.", "그때그때 필요한 상황을 기준으로 결정할 수 있겠습니다. 특히 시간이 부족하거나 선택지가 적을 때 어떤 이유로 결정하는지를 살피면 자신의 우선순위를 더 선명하게 발견할 수 있습니다."),
            Scene("생활에서 지키는 기준과 다시 생각해 보는 기준의 빈도가 상황마다 다릅니다.", "어떤 일은 오래 간직해 온 기준으로 선택하고 어떤 일은 새로운 정보를 통해 다른 관점을 받아들일 수 있습니다. 어떤 기준이 내게 중요하고 무엇은 바꿀 수 있는지 구별되는 모습입니다.")
        )),
        PairStory(Facet.TRUST_GRANT, Facet.TRUST_CHECK, 2, listOf(Facet.CONSIDERATION to Facet.ASSERTION, Facet.HELP_OFFER to Facet.HELP_SEEK), listOf(
            Scene("낯선 사람에게도 작은 기회를 열어 주되 중요한 신뢰는 근거를 확인하며 쌓는 편입니다.", "새 모임에서는 가벼운 공동 활동을 먼저 해 보고, 더 중요한 부탁을 할 때는 그 사람이 작은 약속을 어떻게 지켰는지 살필 수 있습니다. 문을 열어 주는 태도와 신중하게 관계를 깊게 하는 태도가 함께 있습니다."),
            Scene("작은 신뢰를 먼저 건네는 일에 익숙하고, 더 중요한 신뢰를 앞두고 이전 행동을 확인하는 빈도는 낮습니다.", "처음 같이 일하는 사람에게 부담 없는 역할을 맡기며 관계를 시작할 수 있습니다. 중요한 결정에서는 가벼운 역할을 함께 해 본 경험을 활용하면 열린 태도를 유지하면서도 판단할 근거가 생기겠습니다."),
            Scene("새로운 관계에 작은 신뢰를 먼저 건네는 빈도는 낮지만 중요한 일에서는 상대의 이전 행동을 잘 확인하는 편입니다.", "처음 만난 사람에게 금방 역할을 맡기기보다 약속을 지키는 모습을 보고 관계를 발전시킬 수 있겠습니다. 상대를 알아가는 초기 시간이 중요한 신뢰의 재료가 되는 방식입니다."),
            Scene("작은 역할을 먼저 맡기거나 중요한 결정을 앞두고 상대의 과거 행동을 확인하는 모습이 모두 드물게 나타납니다.", "새로운 공동 활동에서는 역할을 직접 정하고 각자 할 일을 수행하는 관계가 편할 수 있습니다. 상대에게 맡길 일과 내가 직접 할 일을 나누어 보면 신뢰를 어떻게 사용하는지 이해하는 데 도움이 됩니다."),
            Scene("작은 신뢰를 건네는 행동과 중요한 신뢰의 근거를 확인하는 행동은 상대나 상황에 따라 달라집니다.", "가벼운 취미 모임과 책임이 큰 공동 과제는 같은 방식으로 신뢰할 필요가 없습니다. 신뢰의 문을 여는 상황과 중요한 판단을 맡기는 상황을 구별해 읽는 것이 잘 맞겠습니다.")
        )),
        PairStory(Facet.SHARED_TIME, Facet.PRIVATE_TIME, 3, listOf(Facet.RECOVERY to Facet.ADAPTATION, Facet.SOCIAL_START to Facet.CLOSE_DISCLOSURE), listOf(
            Scene("가까운 사람과 함께할 시간을 만드는 일과 나만의 시간을 지키는 일이 함께 뚜렷합니다.", "주말에 함께 식사를 하기로 해도 따로 좋아하는 일에 쓸 시간을 남길 수 있습니다. 가까워진다고 모든 시간을 공유해야 하는 것은 아니며, 두 리듬을 함께 지키는 생활 방식이 두드러집니다."),
            Scene("가까운 사람과 함께할 시간을 만드는 모습에 비해 나만의 시간을 따로 확보하는 행동은 드문 편입니다.", "바쁜 일정을 지나고도 함께 이야기할 시간을 마련할 수 있겠군요. 함께할 시간을 자주 마련하는 생활에서는 미리 자신을 위한 시간도 일정에 넣어 두면 서로 다른 필요를 놓치지 않을 수 있습니다."),
            Scene("함께할 시간을 계획하는 모습보다 가까운 관계 안에서도 개인 시간을 남겨 두는 행동이 뚜렷합니다.", "친한 사람을 만나더라도 때에 따라 혼자 취미를 하거나 개인적인 일을 먼저 정할 수 있습니다. 개인 생활의 리듬을 지키려는 모습과 상대에 대한 애정은 구별되는 정보입니다."),
            Scene("가까운 사람과 함께할 시간이나 혼자 쓸 시간을 일부러 마련하는 행동은 둘 다 자주 나타나지 않습니다.", "정해 둔 일정 없이 그날의 여유에 따라 함께 시간을 보내거나 각자 할 일을 할 수 있겠습니다. 관계를 위한 시간의 형식이 반드시 정해진 약속일 필요는 없습니다."),
            Scene("함께할 시간과 개인 시간을 만드는 행동은 상황마다 다르게 나타납니다.", "평일에는 혼자 할 일을 먼저 챙기지만 여유로운 날에는 가까운 사람과 오래 함께할 수 있습니다. 두 가지 생활 리듬을 어떤 때에 조정하는지가 당신의 친밀감을 더 구체적으로 설명합니다.")
        )),
        PairStory(Facet.PROMISE_TRACK, Facet.PROMISE_UPDATE, 4, listOf(Facet.DELIBERATION to Facet.TRIAL, Facet.TASK_START to Facet.FOLLOW_THROUGH), listOf(
            Scene("약속을 미리 챙기는 모습과 지키기 어려워졌을 때 상대에게 상황을 알리는 모습이 함께 나타납니다.", "공동 과제의 전달 시간을 확인해 두고 변수가 생기면 새로운 시간을 의논할 수 있습니다. 마감 자체를 지키려는 행동뿐 아니라 상대가 다음 일을 준비할 수 있게 정보를 주는 태도도 뚜렷합니다."),
            Scene("다른 사람과의 약속은 챙기는 편이지만, 변경이 필요해졌을 때 미리 알리는 행동은 드뭅니다.", "정해진 시간에 맞추려고 일정을 계속 확인하면서도 늦어질 것 같다는 말은 뒤로 미룰 수 있겠습니다. 약속을 기억하는 행동에 변경 가능성을 일찍 공유하는 습관을 더하면 공동 활동에서 서로의 선택이 넓어질 수 있습니다."),
            Scene("약속을 별도로 챙기는 행동은 드물어도 지키기 어려워졌을 때 먼저 조율하는 모습은 자주 나타납니다.", "시간표를 일일이 기록하지 않지만 늦을 것 같을 때 연락해 새 일정을 정할 수 있겠습니다. 사전 관리와 변수가 생겼을 때의 소통을 구분하면 자신의 강점을 더 정확히 이해할 수 있습니다."),
            Scene("약속을 따로 챙기거나 어려워진 약속을 미리 조율하는 행동은 둘 다 드물게 나타납니다.", "공동 일정에서 서로 기대하는 시간이나 결과를 한 번 정리해 두는 방법이 유용할 수 있습니다. 약속의 관리 방식은 개인의 의도나 인격과 구별해 읽습니다."),
            Scene("약속을 기억해 두는 행동과 계획 변경을 알리는 행동의 빈도는 상황에 따라 다릅니다.", "중요한 업무 약속은 별도로 챙기지만 친한 사람과의 가벼운 약속은 유연하게 조율할 수도 있습니다. 어떤 관계나 일정에서 각각의 행동이 나타나는지 구별하는 것이 중요합니다.")
        )),
        PairStory(Facet.PRESSURE_PLAN, Facet.PRESSURE_PAUSE, 5, listOf(Facet.FEELING to Facet.EXPRESSION, Facet.EVENT_REVISIT to Facet.REPAIR), listOf(
            Scene("당신은 일이 벅찰 때 할 일을 작게 나누면서 중간에 숨을 돌리는 두 가지 방법을 자주 사용합니다.", "해야 할 일이 몰리면 당장 처리할 부분을 골라낸 뒤 잠깐 숨을 돌릴 수 있겠습니다. 부담에 대응하는 두 방법을 함께 갖고 있다는 것은 일마다 다른 접근을 선택할 수 있는 자원입니다."),
            Scene("당신은 일이 벅찰 때 잠시 쉬는 것보다 당장 해낼 수 있는 작은 일부터 정리하는 편입니다.", "여러 일이 겹치면 한꺼번에 생각하기보다 지금 할 수 있는 한 가지를 정리해 나갈 수 있겠습니다. 여기에 일의 상태를 다시 확인할 잠깐의 여유까지 더하면 자신의 처리 리듬을 발견할 여지가 있습니다."),
            Scene("당신은 일이 벅찰 때 할 일을 작은 단계로 나누기보다 잠시 멈춰 쉬는 쪽을 더 자주 택합니다.", "할 일이 몰리면 우선 작업에서 잠시 벗어날 수 있겠습니다. 쉬는 시간 뒤에 무엇부터 시작할지 한 가지를 정해 두면 휴식과 다음 행동을 자연스럽게 연결하는 방법이 될 수 있습니다."),
            Scene("당신은 일이 벅찰 때 일을 나누거나 잠깐 쉬는 두 가지 방법을 자주 사용하지는 않는 편입니다.", "부담이 생기는 상황에서 다른 사람과 의논하거나 일의 순서를 바꾸는 등 아직 측정하지 않은 대응도 있을 수 있습니다. 어떤 방식이 실제로 잘 맞는지 알아보는 것이 다음 자기이해의 단서입니다."),
            Scene("당신은 일이 벅찰 때 상황에 따라 잠시 쉬거나 할 일을 나누어 처리하는 편입니다.", "과제가 몰릴 때에는 순서를 정리하고 긴장되는 대화에서는 잠시 쉬는 방식이 자연스러울 수 있습니다. 문제 종류에 따라 선택하는 대응을 구별하면 부담을 대하는 자신의 모습을 더 잘 알 수 있습니다.")
        )),
        PairStory(Facet.SELF_RECOGNITION, Facet.SELF_CORRECTION, 6, listOf(), listOf(
            Scene("스스로 해낸 일에서 잘한 부분을 찾으면서 다음에 바꿀 점도 살펴보는 자기평가 방식이 뚜렷합니다.", "좋은 결과를 마주하면 자신의 기여를 인정하고, 예상과 다르게 끝난 일에서는 다음 행동을 정할 수 있습니다. 현재의 성취를 알아차리는 일과 다음 가능성을 찾는 일이 함께 나타나는 조합입니다."),
            Scene("자신이 잘한 부분은 구체적으로 알아차리지만 다음에 바꿀 행동을 찾는 빈도는 낮습니다.", "예를 들어 일을 끝낸 뒤 성취한 부분을 충분히 즐기고 다음 활동으로 넘어갈 수 있습니다. 마음에 들었던 부분을 유지하면서 한 가지 더 해 볼 방법을 정하는 과정이 흥미로운 다음 단계가 될 수 있겠습니다."),
            Scene("다음에 바꿀 점을 찾는 모습은 뚜렷하지만 자신이 잘한 점을 알아차리는 행동은 드문 편입니다.", "과제를 마치자마자 아쉬웠던 부분과 다음에 시도할 방법을 먼저 떠올릴 수 있습니다. 다음 기회를 찾는 행동과 이미 이룬 성과를 알아보는 습관은 다른 자원입니다. 작은 성과의 기록을 남기면 두 방향을 함께 활용할 수 있겠습니다."),
            Scene("해낸 일의 장점을 되짚거나 다음에 바꿀 행동을 찾는 모습은 둘 다 드물게 나타납니다.", "활동이 끝나면 그 일에서 벗어나 다음 일상으로 이어 갈 수 있겠습니다. 경험을 다시 평가하는 빈도가 낮다는 것만으로 자신의 가치나 능력을 판단하지는 않습니다."),
            Scene("자신의 잘한 점과 바꿀 점을 알아보는 행동은 상황에 따라 다릅니다.", "좋아하는 일에서는 작은 성과를 발견하지만 익숙하지 않은 과제에서는 수정할 점부터 찾을 수 있습니다. 어떤 경험에서 각각의 시선이 자주 나타나는지 구별하면 자신을 바라보는 방식이 선명해집니다.")
        ))
    )

    fun enrich(
        baseline: List<NbtiCuriosityProfessionalReport.Item>,
        findings: Map<Facet, Finding>
    ): List<NbtiCuriosityProfessionalReport.Item> {
        val rows = baseline.toMutableList()
        for (story in stories) {
            val a = findings[story.first] ?: continue
            val b = findings[story.second] ?: continue
            val branch = when {
                a.high && b.high -> 0
                a.high && b.low -> 1
                a.low && b.high -> 2
                a.low && b.low -> 3
                else -> 4
            }
            val scene = story.scenes[branch]
            fun direction(f: Finding): String = when {
                f.high -> "‘${f.facet.label}’: 자주 나타나는 모습"
                f.low -> "‘${f.facet.label}’: 드물게 나타나는 모습"
                else -> "‘${f.facet.label}’: 상황에 따른 차이"
            }
            fun pressureDirection(f: Finding, phrase: String): String = when {
                f.high -> "${phrase}은 자주 나타납니다."
                f.low -> "${phrase}은 드물게 나타납니다."
                else -> "${phrase}에는 상황에 따른 차이가 있습니다."
            }
            val conclusion = if (branch == 4 && story.section == 5)
                "당신은 일이 벅찰 때 상황에 따라 대응하는 방식이 달라집니다. " +
                    pressureDirection(a, "일을 작게 나누는 모습") + " " + pressureDirection(b, "잠시 멈춰 쉬는 모습")
                else if (branch == 4) "${direction(a)} / ${direction(b)}." else scene.conclusion
            val lead = "$conclusion ${a.metric} · ${b.metric}."
            val row = rows[story.section]
            val paragraphs = when {
                story.section == 0 -> row.paragraphs.toMutableList().apply { add(lastIndex, "$lead ${scene.life}") }
                story.section == 6 -> {
                    val hasMotivation = findings.containsKey(Facet.AUTONOMY) && findings.containsKey(Facet.ACHIEVEMENT)
                    val hasAction = findings.containsKey(Facet.ASSERTION) && findings.containsKey(Facet.TRIAL)
                    val current = if (hasMotivation || hasAction) row.paragraphs.toMutableList()
                        else mutableListOf("자동 생성된 자기이해 해석입니다. 각 생활 지표는 응답한 상황의 빈도이며 인구 백분위나 전문가 진단이 아닙니다.")
                    val cross = selfEvaluationSynthesis(findings, a, b)
                    current.add(current.lastIndex, "$lead ${scene.life}")
                    if (cross != null) current.add(current.lastIndex, cross)
                    current
                }
                // Keeping commitments is evidence of coordination, not proof that thoughts
                // or actions come first. Preserve the existing Q5 lead in partial surveys.
                story.section == 4 -> row.paragraphs + "$lead ${scene.life}"
                story.section == 5 -> {
                    val detail = "$conclusion ${scene.life} ${a.metric} · ${b.metric}."
                    if (story.earlier.any { (x,y) -> findings.containsKey(x) && findings.containsKey(y) })
                        row.paragraphs + detail
                    else listOf(conclusion, "${scene.life} ${a.metric} · ${b.metric}.")
                }
                story.earlier.any { (x,y) -> findings.containsKey(x) && findings.containsKey(y) } ->
                    row.paragraphs + "$lead ${scene.life}"
                else -> listOf(lead, scene.life)
            }
            rows[story.section] = row.copy(paragraphs = paragraphs)
        }
        return rows
    }

    private fun selfEvaluationSynthesis(findings: Map<Facet, Finding>, recognition: Finding, correction: Finding): String? {
        val achievement = findings[Facet.ACHIEVEMENT]
        val start = findings[Facet.TASK_START]
        val finish = findings[Facet.FOLLOW_THROUGH]
        val pressurePlan = findings[Facet.PRESSURE_PLAN]
        val pause = findings[Facet.PRESSURE_PAUSE]
        return when {
            recognition.low && correction.high && achievement?.high == true ->
                "눈에 보이는 진척에서 의욕을 얻는 모습과 자신의 잘한 점을 알아차리는 행동 사이에 차이가 있습니다. 완료한 결과 옆에 내가 잘 처리한 한 가지를 적어 두면, 다음 개선을 찾는 눈을 이미 이룬 성과에도 돌려 볼 수 있겠습니다."
            recognition.high && correction.high && start?.low == true && finish?.high == true ->
                "일을 일단 시작하면 끝까지 이어 가는 모습과 스스로 성취와 개선점을 함께 발견하는 습관이 어우러집니다. 마무리한 뒤에 찾아낸 다음 행동을 작은 시작 단계로 정해 두는 방식이 어울리겠습니다."
            correction.high && pressurePlan?.high == true && pause?.low == true ->
                "부담이 커질 때 작은 과제로 나누는 행동과 다음번의 개선점을 찾는 행동이 모두 뚜렷합니다. 일을 처리하는 과정에 짧은 점검 시간을 넣어 두면 무엇을 더 해야 하는지뿐 아니라 무엇을 이미 해결했는지도 살피기 좋겠습니다."
            else -> null
        }
    }
}
