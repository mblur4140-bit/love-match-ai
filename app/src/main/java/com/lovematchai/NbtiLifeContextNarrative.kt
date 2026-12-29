// App page: 테스트검사 (137)
package com.lovematchai

import com.lovematchai.NbtiLifeContextBank.Facet
import com.lovematchai.NbtiLifeContextBank.Finding

/** Selects original, evidence-gated living stories. No guessing of missing facet scores. */
internal object NbtiLifeContextNarrative {
    private data class Story(val answer: String, val scene: String, val meaning: String)
    private fun metric(a: Finding, b: Finding) = "${a.metric} · ${b.metric}."
    private fun pattern(a: Finding, b: Finding, hh: Story, hl: Story, lh: Story, ll: Story, mixed: Story): Story = when {
        a.high && b.high -> hh
        a.high && b.low -> hl
        a.low && b.high -> lh
        a.low && b.low -> ll
        else -> mixed
    }

    private fun description(f: Finding): String = when {
        f.high -> "‘${f.facet.label}’ 관련 모습은 자주 나타납니다"
        f.low -> "‘${f.facet.label}’ 관련 모습은 자주 나타나지 않습니다"
        else -> "‘${f.facet.label}’ 관련 모습은 상황에 따라 빈도가 다릅니다"
    }

    // Every pair uses 3 independent context items per side. Unanswered/unknown facets leave
    // the prior report unchanged; their values never come from the 4-letter type or the goal.
    fun enrich(
        baseline: List<NbtiCuriosityProfessionalReport.Item>,
        answers: Map<String, Int?>,
        closestAxis: String?
    ): List<NbtiCuriosityProfessionalReport.Item> {
        val findings = NbtiLifeContextBank.analyze(answers) ?: return baseline
        if (findings.isEmpty() || baseline.size != 7) return baseline
        val result = baseline.toMutableList()
        fun replace(index: Int, paragraphs: List<String>) {
            result[index] = result[index].copy(paragraphs = paragraphs)
        }
        fun usePair(a: Facet, b: Facet, block: (Finding, Finding) -> Unit) {
            val x = findings[a] ?: return
            val y = findings[b] ?: return
            block(x, y)
        }
        fun mixed(a: Finding, b: Finding, meaning: String): Story =
            Story("${description(a)}. ${description(b)}.",
                "일상의 모습이 언제나 같은 방향으로 이어지지는 않습니다. 어느 쪽이 자주 나타나는지 상황의 차이를 살피는 편이 잘 맞겠습니다.",
                meaning)
        fun compose(s: Story, a: Finding, b: Finding): List<String> =
            listOf("${s.answer} ${metric(a, b)}", s.scene, s.meaning)

        // 1. Direct everyday imagination/meaning and interest, not a generic INFP stereotype.
        val portrait = result[0].paragraphs.toMutableList()
        usePair(Facet.NARRATIVE, Facet.MEANING) { a, b ->
            val story = pattern(a, b,
                Story("당신의 생각은 일상에서 시작해 새로운 이야기와 의미로 뻗어 가는 편입니다.",
                    "퇴근길에 눈에 들어온 풍경 하나가 머릿속의 장면을 바꿔 놓을 수 있습니다. 문득 예전에 겪은 일과 연결되면 그날 겪은 사건이 전혀 다른 의미로 읽히기도 하겠군요. 영화가 끝난 뒤에도 이야기 속 사람의 다음 장면을 그려 보듯, 생각을 한 번 더 이어 가는 시간 자체를 즐길 수 있습니다.",
                    "상상으로 새로운 가능성을 만드는 일과 지나간 경험에서 의미를 찾는 일이 함께 나타납니다. 익숙한 일에도 다른 관점을 덧붙일 수 있는 것이 당신만의 사고 자원입니다."),
                Story("당신은 이야기 자체를 새롭게 만드는 일을 즐기지만 모든 경험에서 뜻을 찾아내려 하지는 않습니다.",
                    "마음에 드는 장면을 본 뒤 다른 결말을 생각해 볼 수 있습니다. 그렇다고 사람의 말 하나하나를 깊은 의미와 연결하는 일이 늘 즐거운 것은 아닙니다. 상상은 탐구나 해석의 숙제보다는 마음껏 펼쳐 볼 수 있는 재미에 가까울 수 있습니다.",
                    "창작적 상상과 의미 분석은 다른 모습입니다. 당신에게는 새로운 이야기를 자유롭게 펼치는 경험이 특히 잘 어울립니다."),
                Story("머릿속으로 새로운 장면을 만들어 내기보다 실제 경험 사이의 연결을 찾는 쪽이 뚜렷합니다.",
                    "지나간 일을 돌아보다가 서로 별개였던 두 경험의 공통점을 발견할 수 있습니다. 이야기의 또 다른 결말을 만드는 것보다는 왜 그런 일이 일어났는지, 다음 선택에는 무엇을 활용할 수 있는지를 생각하는 시간이 더 흥미로울 수 있습니다.",
                    "상상 활동이 적다고 사고의 깊이가 얕은 것은 아닙니다. 실제 정보와 기억을 엮어 자신의 판단 기준을 만들어 가는 방식입니다."),
                Story("일상에서 이야기를 길게 상상하거나 경험의 의미를 다시 연결하는 일이 자주 나타나는 편은 아닙니다.",
                    "책이나 영화를 보고 나면 그 순간의 즐거움을 누리고 다른 활동으로 넘어가는 모습도 자연스럽겠습니다. 오래 생각을 이어 가지 않는 일이 곧 창의성이나 이해력의 부족을 의미하는 것은 아닙니다.",
                    "새로운 경험을 그 자체로 즐기는 방식과 생각을 계속 확장하는 방식은 구별됩니다."),
                mixed(a, b, "상상 활동과 의미 연결을 하나의 성향으로 묶기보다는 어떤 생각 방식이 어떤 상황에서 나타나는지를 구별합니다."))
            portrait[1] = "${story.answer} ${metric(a, b)} ${story.scene}"
            portrait[portrait.lastIndex] = story.meaning
        }
        findings[Facet.INTEREST]?.let { f ->
            val paragraph = when {
                f.high -> "마음이 움직인 일이라면 계획한 시간이나 분량을 넘어 스스로 한 걸음 더 들어가는 모습이 두드러집니다. ${f.metric}. 처음에는 자료 하나만 보려던 관심사가 어느새 새로운 배움이나 개인 프로젝트로 이어질지도 모릅니다. 누가 시켜서가 아니라 주제 자체가 다음 행동의 이유가 되는 경험입니다."
                f.low -> "관심을 느낀 뒤 곧바로 자료를 더 찾거나 활동을 계속 이어 가는 모습은 자주 나타나지 않습니다. ${f.metric}. 재미있는 주제를 만나도 필요한 만큼 즐긴 뒤 다른 일로 넘어갈 수 있습니다. 흥미가 생기는 것과 시간을 써서 깊이 파고드는 것은 구별되는 생활 방식입니다."
                else -> "흥미가 생겼을 때 활동을 더 이어 가는 정도에는 차이가 있습니다. ${f.metric}. 어떤 취미는 한 번 시작하면 다음 정보를 찾아보지만, 다른 주제는 잠깐 경험하는 것으로 충분할 수 있습니다. 흥미 자체보다 어떤 활동에서 자발적인 탐색이 이어지는지가 당신을 더 잘 설명합니다."
            }
            portrait.add(portrait.lastIndex, paragraph)
        }
        replace(0, portrait)

        // 2. Only add context flexibility to the question about the J/P boundary when relevant.
        if (closestAxis == "JP") findings[Facet.FLEXIBILITY]?.let { f ->
            val paragraphs = result[1].paragraphs.toMutableList()
            val detail = when {
                f.high -> "새로운 정보가 들어왔을 때 계획을 다시 검토하거나 일정을 조정하는 일도 자주 나타납니다. ${f.metric}. 여행에서는 출발할 때 생각했던 목적지와 실제 도착한 곳이 다를 수 있듯, 생활에서 계획을 세우는 모습과 그 계획을 바꾸는 모습이 함께 존재할 수 있습니다."
                f.low -> "계획을 바꿔 새 일정으로 이어 가는 행동은 상대적으로 자주 나타나지 않습니다. ${f.metric}. 즉흥적으로 일정이 바뀌는 것보다 기준이 정해진 상황이 편할 수 있으나, 이 지표만으로 과거 검사의 결과가 달라진 원인을 특정하지는 않습니다."
                else -> "일정에 변수가 생겼을 때의 대응은 상황에 따라 다릅니다. ${f.metric}. 정해진 순서를 지키는 장면과 새로운 방법을 찾는 장면을 구별해 보면 J/P 응답이 생활의 어떤 조건에서 달라질 수 있는지 이해하는 데 도움이 됩니다."
            }
            paragraphs.add(paragraphs.lastIndex, detail)
            replace(1, paragraphs)
        }

        // 3. Both consideration and assertion are directly measured as actions, unlike T/F.
        usePair(Facet.CONSIDERATION, Facet.ASSERTION) { a, b ->
            val story = pattern(a, b,
                Story("주변에서는 상대를 존중하면서도 자기 생각이 분명한 사람으로 느낄 수 있습니다.",
                    "친구들이 저녁 메뉴를 정할 때 상대의 사정을 살피면서도 본인이 원하는 메뉴를 자연스럽게 이야기하는 모습입니다. 의견이 달라도 누가 옳은지 겨루기보다 무엇이 서로 편한지 함께 정할 수 있겠습니다.",
                    "배려와 자기표현이 함께 나타나는 조합입니다. 자신의 기준을 감추지 않으면서 관계를 조정할 수 있다는 점이 대화의 강점으로 이어질 수 있습니다."),
                Story("주변에서는 편안하고 잘 맞춰 주는 사람으로 느끼기 쉽지만 정작 당신이 무엇을 원하는지는 늦게 알 수도 있겠습니다.",
                    "친구들이 저녁 메뉴를 고를 때 상대가 먹고 싶은 것을 먼저 듣고, 자신은 다른 메뉴를 원해도 말을 뒤로 미룰 수 있습니다. 모임이 순조롭게 끝난 뒤에야 내가 원하던 것을 제대로 말하지 않았다는 사실이 떠오를지도 모릅니다.",
                    "상대의 입장을 확인하는 행동이 자기 의견을 전하는 행동보다 자주 나타납니다. 상대는 당신의 말이 적은 것을 만족이나 동의로 받아들일 수 있으므로, 작은 선택부터 취향을 드러낼 때 배려와 자신의 색깔이 함께 보일 것입니다."),
                Story("주변에서는 자기 생각을 분명하게 표현하는 사람으로 느낄 수 있습니다.",
                    "여럿이 일을 나눌 때 무엇을 맡을 수 있고 무엇은 어렵다고 생각하는지 먼저 알릴 수 있습니다. 상대의 사정을 묻는 일이 상대적으로 적으면, 가까운 사람에게는 명확한 태도가 때로 단호하게 들릴 수 있습니다.",
                    "자신의 선택을 알리는 데 익숙한 것과 상대의 내면을 알아차리는 능력은 서로 다른 정보입니다. 질문으로 상대의 상황을 확인하면 분명한 표현이 협의의 출발점이 될 수 있습니다."),
                Story("자신의 의견을 직접 내세우거나 상대의 상황을 먼저 확인하는 행동 모두 자주 나타나지는 않는 편입니다.",
                    "여러 사람이 한꺼번에 의견을 말하는 자리에서 바로 대화를 주도하기보다 각자의 이야기가 지나가기를 기다릴 수 있습니다. 이런 모습을 주변에서는 말수가 적거나 신중하다고 받아들일 가능성이 있습니다.",
                    "두 행동의 빈도가 낮다는 것만으로 무관심이나 소극성을 판단할 수는 없습니다. 익숙한 관계와 낯선 관계에서 표현하는 방식이 달라지는지도 함께 살필 부분입니다."),
                mixed(a, b, "대인 장면의 성향은 하나의 첫인상으로 고정되지 않습니다. 자신의 의견을 말하는지와 상대의 사정을 확인하는지를 별개로 해석합니다."))
            replace(2, compose(story, a, b))
        }

        // 4. Role adjustment and private recovery are different constructs.
        usePair(Facet.RECOVERY, Facet.ADAPTATION) { a, b ->
            val story = pattern(a, b,
                Story("사람들 앞에서의 표현과 혼자 있을 때의 생활 리듬이 꽤 다를 수 있는 사람입니다.",
                    "회사나 모임에서는 상대에게 맞는 말투로 자연스럽게 대화를 이어 가다가 문을 닫고 집에 들어서면 휴대폰을 잠시 내려놓고 혼자 쓸 시간을 만들 수 있습니다. 새 약속을 잡기보다 조용히 하루를 마무리하는 순간에 마음이 편안해질지도 모르겠습니다.",
                    "사람들에게 맞춰 표현하는 행동과 혼자 쉬는 행동이 모두 자주 나타납니다. 사회에서 입는 옷의 색깔은 자리에 따라 달라져도 집에서 자기 리듬을 되찾는 모습 역시 당신입니다."),
                Story("혼자 쉬는 시간을 자주 원하지만 관계에 따라 자신의 표현까지 크게 바꾸는 편은 아닙니다.",
                    "사람들과 어울릴 때도 평소의 말투와 취향을 비교적 자연스럽게 드러내다가, 일정이 끝나면 아무런 약속이 없는 시간을 남겨 둘 수 있습니다.",
                    "사람 앞에서 다른 역할을 연기하기보다 혼자 있는 시간을 별도로 확보하는 것이 주요 특징입니다. 교류에 필요한 시간과 휴식에 필요한 시간을 따로 생각할 수 있습니다."),
                Story("상황에 알맞게 자신을 표현하는 모습은 뚜렷하지만 혼자 쉬는 시간을 자주 필요로 하는 편은 아닙니다.",
                    "오랜만에 만난 친구와 직장 동료에게 같은 이야기를 서로 다른 말투로 전할 수 있습니다. 자리가 끝난 후에도 다른 대화나 활동으로 하루를 이어갈 수 있겠습니다.",
                    "사람에 따라 표현을 조절한다고 해서 반드시 혼자 회복해야 한다는 뜻은 아닙니다. 두 행동을 나누어 보면 겉과 속의 차이를 더 입체적으로 이해할 수 있습니다."),
                Story("관계에 따라 표현을 바꾸거나 교류 뒤 혼자 쉬는 행동 모두 자주 나타나지 않습니다.",
                    "누구를 만나든 익숙한 말투와 표현을 비교적 유지하고 만남이 끝난 뒤에 다른 활동으로 이어 가는 장면이 있을 수 있습니다.",
                    "이 두 생활 지표에서는 사람들 앞과 혼자 있을 때의 큰 전환이 두드러지지 않습니다. 상황별 표현 조절과 회복을 다른 성향들과 구별합니다."),
                mixed(a, b, "표현을 조절하는 빈도와 혼자 쉬는 선택을 각각 살피면 사람들과 어울리는 모습과 개인 생활의 리듬을 한쪽 성격으로 묶지 않을 수 있습니다."))
            replace(3, compose(story, a, b))
        }

        // 5. Directly asks deliberation AND trying reversible actions; no JP-as-action-speed proxy.
        usePair(Facet.DELIBERATION, Facet.TRIAL) { a, b ->
            val story = pattern(a, b,
                Story("당신은 중요한 결정에서는 생각이 먼저이고, 작게 시험할 수 있는 일에서는 행동도 먼저 나오는 사람입니다.",
                    "비용이 큰 물건을 살 때는 오래 사용할 수 있을지 따져 보지만 새로운 앱의 기능처럼 쉽게 되돌릴 수 있는 선택은 눌러 보고 판단할 수 있습니다. 머릿속으로 먼저 길을 그리는 때와 발을 내디딘 뒤 다음 길을 찾는 때가 서로 다릅니다.",
                    "이 두 모습이 서로 충돌하는 것은 아닙니다. 공들여 확인할 가치가 있는 선택과 한번 해 보아도 괜찮은 선택을 나누면, 신중함을 유지하면서 새로운 경험을 넓힐 수 있겠습니다."),
                Story("당신은 행동하기 전에 생각을 정리하는 쪽이 더 뚜렷한 편입니다.",
                    "새로운 선택을 앞두면 일단 시도해 보겠다는 사람들과 달리, 그 선택을 하고 난 뒤 어떤 일이 생길지 몇 가지 장면을 먼저 떠올릴 수 있습니다. 급하게 결론이 나야 하는 자리에서도 잠깐 멈추어 조건을 확인하고 싶어질 수 있습니다.",
                    "무엇을 미리 알아야 마음이 놓이는지 스스로 정해 두면 좋겠습니다. 모든 정보를 확인하는 대신 결정에 꼭 필요한 조건을 정하는 것이 첫 행동으로 넘어갈 실마리가 될 수 있습니다."),
                Story("당신은 작게 행동해 보고 방향을 찾는 쪽이 더 뚜렷합니다.",
                    "낯선 프로그램을 만나면 설명서를 처음부터 끝까지 읽기보다 먼저 간단한 기능을 시험하고, 실제 화면에서 생기는 질문을 그때 확인할 수 있습니다. 직접 겪어 보는 일이 생각을 구체적으로 만드는 발판이 됩니다.",
                    "당신에게 작은 실험은 생각을 생략하는 일이 아니라 생각에 필요한 재료를 얻는 방법일 수 있습니다. 위험이 적고 쉽게 수정할 수 있는 상황에서 이런 방식을 활용할 수 있겠습니다."),
                Story("중요한 결정에서 오래 숙고하거나 작은 시험 행동을 먼저 하는 모습 모두 자주 나타나지는 않습니다.",
                    "새로운 활동을 만나면 그때 필요한 정보나 익숙한 방법을 이용할 수 있습니다. 항상 오래 생각한 뒤 시작하는 사람이나 매번 직접 시험해 보는 사람으로 자신을 분류하기는 어렵습니다.",
                    "이미 잘 알고 있는 일과 처음 만나는 일을 나누어 보면, 자신이 언제 별다른 준비 없이 움직이고 어떤 때 다른 정보를 필요로 하는지 더 선명하게 알아차릴 수 있습니다."),
                Story("생각과 행동의 순서가 모든 장면에서 같지는 않습니다. ${description(a)}. ${description(b)}.", "부담이 큰 물건을 살 때는 결과를 따져 보면서도 되돌릴 수 있는 새 도구는 우선 시험해 볼 수 있습니다. 답변에서 나타난 이러한 상황 차이가 한 가지 이름으로 자신을 정하기 어려운 이유입니다.", "결정 자체의 위험과 되돌릴 수 있는 정도에 따라 자신이 무엇을 먼저 하는지 구별해 보면, 생각과 실행의 실제 리듬을 발견할 수 있습니다."))
            replace(4, compose(story, a, b))
        }

        // 6. Distinct from social/style and planning: the inner intensity/expression gap.
        usePair(Facet.FEELING, Facet.EXPRESSION) { a, b ->
            val story = pattern(a, b,
                Story("당신은 마음의 변화를 크게 느끼고 그 감정을 가까운 사람에게 전하는 편입니다.",
                    "좋은 소식을 들으면 혼자 기뻐하는 데서 그치지 않고 믿는 사람과 나누고 싶어질 수 있습니다. 서운한 일이 있을 때도 아무렇지 않은 척하기보다 어떤 순간이 마음에 걸렸는지 말로 풀어낼 수 있겠습니다.",
                    "좋은 순간을 함께 기억할 수 있고 불편했던 순간에는 서로의 생각을 확인할 수 있다는 점이 이 방식의 관계를 이어 가는 데 도움이 될 수 있습니다. 느낀 마음을 어떤 말로 표현할지는 상황에 맞게 선택할 수 있습니다."),
                Story("당신은 겉으로 보이는 것보다 마음속에서 감정을 크게 느끼는 편입니다. 느끼는 마음과 밖으로 표현하는 모습 사이에 간격이 있습니다.",
                    "가까운 사람이 무심코 한 말이 마음에 크게 걸려도 그 자리에서 자신의 서운함을 바로 이야기하지 않을 수 있습니다. 나중에 주변 사람이 별일 없었느냐고 물을 때야 그때의 마음을 떠올릴지도 모르겠습니다. 기쁜 일이 생겨도 마음속에서 먼저 충분히 느끼고 나서 혼자 간직하는 장면이 있을 수 있습니다.",
                    "조용한 표정이 당신 마음의 전부가 아닐 수 있습니다. 상대가 그 순간의 마음을 알기 어려울 때는 무엇이 좋았고 무엇이 마음에 걸렸는지 한마디로 전하는 것만으로도 가까운 사람이 당신을 이해할 기회가 생깁니다."),
                Story("당신은 감정이 크게 흔들리지 않더라도 자신의 기분을 솔직하게 말하는 편입니다.",
                    "크게 기분이 상하지 않은 일이라도 조금 마음에 걸렸다면 그 정도를 솔직하게 말할 수 있습니다. 기쁜 소식을 과장하지 않고 있는 그대로 공유하는 모습도 자연스럽겠습니다.",
                    "크게 불편해진 뒤에야 이야기하는 것이 아니라 작은 마음의 변화를 말할 수 있다는 점이 관계에서 새로운 대화를 열어 줄 수 있습니다. 감정이 얼마나 큰지와 표현 빈도는 서로 다른 특징입니다."),
                Story("당신은 감정의 변화가 비교적 크지 않고 마음을 말로 자주 드러내지도 않는 편입니다.",
                    "좋은 일이 생겨도 차분히 지나가고, 주변 사람이 기분을 물으면 짧게만 답할 수 있습니다. 모든 상황에서 감정이 없다는 뜻은 아니며 평소의 감정 체감과 전달 빈도가 낮은 편이라는 의미입니다.",
                    "짧은 말 대신 함께 있는 시간이나 행동으로 마음을 전할 수도 있습니다. 표현의 양이 적다는 이유만으로 정서의 깊이나 타인에 대한 관심까지 평가할 수는 없습니다."),
                Story("당신이 느끼는 마음과 그것을 밖으로 표현하는 모습은 상황에 따라 다릅니다.", "기쁜 소식을 나눌 때와 서운함을 말할 때의 모습은 서로 다를 수 있습니다. 본인이 편하게 마음을 전하는 장면과 표현을 잠시 미루는 장면을 구별해 보세요.", "감정을 많이 느끼는지와 많이 말하는지를 한 가지 성격으로 합치기보다, 어떤 상황에서 각 방향이 나타나는지 살피는 편이 당신을 더 잘 설명합니다."))
            replace(5, listOf(story.answer, story.scene, "${story.meaning} ${metric(a, b)}"))
        }

        // 7. A cross-domain insight not just a repeat of the six answers; use jointly measured
        // behaviors and frame as a possible application, never claim ability or causation.
        usePair(Facet.ASSERTION, Facet.TRIAL) { a, b ->
            val story = pattern(a, b,
                Story("새로운 일을 실제로 시험해 보고 자신의 생각도 알리는 두 행동이 함께 두드러집니다.",
                    "혼자 해 본 작은 경험을 팀이나 친구에게 설명하고 다음 시도를 함께 논의하는 상황에서 이 조합을 활용할 수 있겠습니다.",
                    "행동과 의견 표현의 연결은 공동의 문제 해결에서 자신의 몫을 만드는 데 유용할 수 있습니다."),
                Story("새로운 일에서 작은 시도를 먼저 하는 빈도는 낮지만 자신의 의견 표현은 자주 나타납니다.",
                    "회의에서 의견을 충분히 설명한 뒤 실제 실행 방법을 다른 사람과 논의하는 방식이 맞을 수 있습니다.",
                    "생각을 공유하는 행동을 실행 준비에 활용하는 것이 하나의 가능성입니다."),
                Story("작은 시도를 하는 빈도가 높으면서도 자신의 요구를 표현하는 빈도는 낮습니다.",
                    "직접 알아낸 방법이나 경험을 주변과 나누는 시간을 조금 더 확보하면 행동으로 발견한 내용이 자신의 의견을 전하는 데도 쓰일 수 있습니다.",
                    "실행 경험을 자기표현의 근거로 활용할 가능성이 있습니다."),
                Story("작은 시도와 자기 의견 표현이라는 두 행동이 모두 자주 나타나지 않는 편입니다.",
                    "새로운 일을 접할 때 부담이 적은 첫 단계와 자신의 의견을 전달하기 좋은 방식은 서로 독립적으로 탐색할 수 있습니다.",
                    "자주 하지 않는 행동만으로 능력을 평가하지 않고 어떤 조건에서 자연스럽게 나타나는지 살펴봅니다."),
                mixed(a, b, "실제로 시도하는 방식과 자신의 생각을 전하는 방식은 서로 다른 정보입니다. 두 행동이 모두 편안한 조건을 찾아 보는 것이 종합 해석의 방향입니다."))
            val paragraphs = result[6].paragraphs.toMutableList()
            paragraphs.add(paragraphs.lastIndex, "${story.answer} ${metric(a,b)} ${story.scene} ${story.meaning}")
            replace(6, paragraphs)
        }
        return NbtiLifeContextDepthNarrative.enrich(result, findings)
    }
}
