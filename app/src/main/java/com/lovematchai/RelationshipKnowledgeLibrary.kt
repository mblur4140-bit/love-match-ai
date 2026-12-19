package com.lovematchai

/**
 * Offline, evidence-informed learning cards.
 * These are educational concepts, not clinical assessments or diagnoses.
 */
data class RelationshipKnowledgeCard(
    val domain: String,
    val title: String,
    val explanation: String,
    val practice: String,
    val relevance: String,
    val sourceNotes: List<String>
)

object RelationshipKnowledgeLibrary {
    private data class Entry(
        val domain: String,
        val title: String,
        val explanation: String,
        val practice: String,
        val tags: Set<String>
    )

    private val entries = listOf(
        Entry("상황심리", "사람은 맥락에 따라 다르게 행동합니다",
            "행동은 개인의 선호뿐 아니라 역할, 주변 사람, 목표, 피로도와 안전감의 영향을 받습니다. 서로 다른 상황에서 다른 모습을 보이는 것은 곧 모순이나 가식이라는 뜻이 아닙니다.",
            "최근 편안했던 상황과 긴장했던 상황을 하나씩 적고, 사람·목표·환경 중 무엇이 달랐는지 찾아보세요.", setOf("MIXED", "BALANCED")),
        Entry("자기이해", "선호와 능력은 같은 개념이 아닙니다",
            "어떤 방식이 편하다는 사실이 반대 방식을 못한다는 뜻은 아닙니다. 익숙한 선택과 실제로 잘 해내는 능력을 구분하면 자기평가가 더 정확해집니다.",
            "편한 방식 하나와 필요할 때 잘 해내는 반대 방식 하나를 각각 기록해 보세요.", setOf("CONSISTENT", "BALANCED")),
        Entry("인지심리", "첫 해석을 사실과 분리해 보세요",
            "상대의 짧은 답장을 보고 '나에게 화가 났다'고 생각할 수 있지만, 이는 관찰이 아니라 해석일 수 있습니다. 마음 읽기와 성급한 일반화는 오해를 키울 수 있습니다.",
            "관찰한 사실, 내가 붙인 해석, 확인할 질문을 세 칸으로 나눠 적어보세요.", setOf("T", "F", "MIXED")),
        Entry("감정 이해", "감정은 정보이지 명령은 아닙니다",
            "감정은 중요한 욕구나 경계가 무엇인지 알려주는 단서가 될 수 있습니다. 다만 감정이 강하다고 해서 그 순간 떠오른 결론이 반드시 사실인 것은 아닙니다.",
            "'나는 지금 ___을 느낀다. 왜냐하면 ___이 중요하기 때문이다' 문장으로 감정과 욕구를 구분해 보세요.", setOf("F", "MIXED")),
        Entry("대화 기술", "경청은 해결책보다 먼저일 때가 있습니다",
            "문제를 해결하고 싶은 사람과 먼저 이해받고 싶은 사람은 같은 대화에서도 서로 다른 도움을 기대할 수 있습니다. 대화의 목적을 확인하면 선의의 조언이 간섭으로 들리는 일을 줄일 수 있습니다.",
            "조언하기 전에 '지금은 들어주길 원해, 아니면 같이 방법을 찾을까?'라고 물어보세요.", setOf("T", "F")),
        Entry("갈등 조정", "비난 대신 관찰·감정·요청으로 말해보세요",
            "상대의 인격을 평가하면 방어가 커지기 쉽습니다. 구체적인 상황, 내 감정, 중요한 필요, 실행 가능한 요청을 나누어 말하면 대화의 초점을 행동과 해결로 옮길 수 있습니다.",
            "'네가 항상' 대신 '어제 약속 시간이 바뀌었을 때 걱정됐어. 다음에는 미리 알려줄 수 있을까?'처럼 표현해 보세요.", setOf("F", "T", "MIXED")),
        Entry("관계 경계", "배려와 자기희생은 다릅니다",
            "건강한 친밀감에는 연결뿐 아니라 각자의 시간, 선택, 사생활을 존중하는 경계도 포함됩니다. 경계를 말하는 것은 관계를 거부하는 행동과 같지 않습니다.",
            "이번 주 지키고 싶은 개인 시간 한 가지와 함께 보내고 싶은 시간 한 가지를 모두 제안해 보세요.", setOf("I", "E", "MIXED")),
        Entry("친밀감", "신뢰는 작은 약속의 반복에서 자랍니다",
            "신뢰는 큰 말보다 예측 가능한 행동, 약속을 지키는 태도, 실수했을 때 책임지는 방식에서 쌓일 수 있습니다. 한 번의 실수보다 이후의 수습 과정도 함께 살펴야 합니다.",
            "상대가 지켜주면 안심되는 작은 약속 한 가지를 구체적으로 이야기해 보세요.", setOf("CONSISTENT", "BALANCED")),
        Entry("의사결정", "기준을 먼저 정하면 선택이 쉬워집니다",
            "결정이 어려울 때는 정보가 부족해서가 아니라 서로 다른 가치가 경쟁하기 때문일 수 있습니다. 속도, 안정, 즐거움, 공정성처럼 이번 선택에서 중요한 기준을 먼저 정해보세요.",
            "선택 전에 가장 중요한 기준 두 가지를 정하고, 나머지는 이번 결정에서 잠시 내려놓아 보세요.", setOf("T", "N", "BALANCED")),
        Entry("행동 설계", "계획은 방향을, 여유는 적응력을 줍니다",
            "세부 계획은 불확실성을 줄이는 데 도움이 되고, 여유 공간은 예상 밖의 상황과 새로운 기회를 받아들이게 합니다. 둘 중 하나만 고집할 필요는 없습니다.",
            "이번 주 일정에서 꼭 지킬 약속 하나와 비워둘 시간 하나를 함께 정해보세요.", setOf("J", "P")),
        Entry("관점 전환", "상대의 방식은 나를 향한 평가가 아닐 수 있습니다",
            "사람마다 정보를 정리하고 애정을 표현하는 방식이 다릅니다. 표현 방식의 차이를 관심의 크기나 존중의 유무로 곧바로 해석하지 말고, 상대가 실제로 무엇을 의도했는지 확인해 보세요.",
            "상대의 행동을 한 가지 방식으로만 해석하지 말고 가능한 설명을 두 가지 더 적어보세요.", setOf("S", "N", "MIXED")),
        Entry("관계 회복", "사과에는 책임과 변화가 함께 있어야 합니다",
            "관계 회복을 돕는 사과는 상대가 받은 영향을 인정하고, 변명보다 자신의 몫을 설명하며, 다음 행동을 구체화합니다. 사과를 받아들이는 속도는 사람마다 다를 수 있습니다.",
            "'무엇이 상처였는지 이해한 점'과 '다음에 바꿀 행동'을 각각 한 문장으로 말해보세요.", setOf("F", "T")),
        Entry("자기돌봄", "피로한 날의 대화는 평소와 다를 수 있습니다",
            "수면 부족, 스트레스, 과부하가 있으면 주의와 감정 조절이 어려워질 수 있습니다. 중요한 대화는 가능한 한 서로 집중할 수 있는 시간에 나누는 편이 좋습니다.",
            "감정이 격해졌다면 대화를 끊기보다 다시 이야기할 시간을 구체적으로 약속하고 잠시 쉬어보세요.", setOf("MIXED", "BALANCED")),
        Entry("관계 성장", "작은 행동 실험이 추상적인 다짐보다 구체적입니다",
            "관계 습관은 한 번의 결심보다 작고 반복 가능한 행동으로 바꾸기 쉽습니다. 결과를 평가할 때는 성공·실패만 보지 말고 어떤 조건에서 수월했는지도 살펴보세요.",
            "일주일 동안 실천할 행동을 10분 이내의 작은 단위로 정하고, 실행 후 느낀 점을 기록해 보세요.", setOf("CONSISTENT", "J", "P")),
        Entry("대화 균형", "말하는 양보다 서로 이해했는지가 중요합니다",
            "대화가 한쪽의 설명으로만 채워지면 정보는 전달되어도 연결감은 약해질 수 있습니다. 질문과 요약을 번갈아 사용하면 서로의 의미를 확인할 기회가 생깁니다.",
            "상대의 말을 들은 뒤 해결책을 말하기 전에 '내가 이해한 게 맞다면…'으로 한 번 요약해 보세요.", setOf("E", "I", "F")),
        Entry("가치관", "다름을 없애기보다 협의 가능한 규칙을 만드세요",
            "돈, 시간, 가족, 개인 공간처럼 중요한 가치가 다를 때는 누가 옳은지 판정하기보다 함께 지킬 수 있는 기준을 만드는 편이 현실적입니다. 모든 차이를 타협할 필요는 없지만 영향이 큰 차이는 솔직히 다뤄야 합니다.",
            "서로 양보하기 어려운 기준 하나와 조정 가능한 기준 하나를 나눠 이야기해 보세요.", setOf("S", "N", "T", "F"))
    )

    private val sourceCatalog = mapOf(
        "상황심리" to listOf("Walter Mischel · Personality and Assessment (1968): 개인과 상황의 상호작용"),
        "자기이해" to listOf("Carl Rogers · On Becoming a Person (1961): 자기이해와 경험"),
        "인지심리" to listOf("Aaron T. Beck · Cognitive Therapy and the Emotional Disorders (1976): 자동적 사고"),
        "감정 이해" to listOf("James J. Gross · The Emerging Field of Emotion Regulation (1998): 감정 조절 연구"),
        "대화 기술" to listOf("Carl Rogers · On Becoming a Person (1961): 공감적 경청"),
        "갈등 조정" to listOf("Marshall B. Rosenberg · Nonviolent Communication (2003): 관찰·감정·욕구·요청"),
        "관계 경계" to listOf("Edward L. Deci & Richard M. Ryan · Self-Determination Theory (2000): 자율성과 관계성"),
        "친밀감" to listOf("John M. Gottman & Nan Silver · The Seven Principles for Making Marriage Work (1999): 관계의 상호작용"),
        "의사결정" to listOf("Daniel Kahneman · Thinking, Fast and Slow (2011): 판단과 의사결정"),
        "행동 설계" to listOf("Peter M. Gollwitzer · Implementation Intentions (1999): 실행 의도"),
        "관점 전환" to listOf("Ethan Kross · Chatter (2021): 관점 전환과 자기대화"),
        "관계 회복" to listOf("John M. Gottman · The Relationship Cure (2001): 관계 회복"),
        "자기돌봄" to listOf("James J. Gross · Handbook of Emotion Regulation (2007): 감정 조절 연구"),
        "관계 성장" to listOf("Peter M. Gollwitzer · Implementation Intentions (1999): 작은 행동 계획"),
        "대화 균형" to listOf("Carl Rogers · On Becoming a Person (1961): 공감적 이해"),
        "가치관" to listOf("Edward L. Deci & Richard M. Ryan · Self-Determination Theory (2000): 자율성")
    )

    fun select(axes: List<MbtiAxisNuance>, limit: Int = 5): List<RelationshipKnowledgeCard> {
        val signals = buildSet {
            axes.forEach { axis ->
                add(axis.preferredCode.toString())
                when (axis.pattern) {
                    "상황에 따라 달라짐" -> add("MIXED")
                    "균형에 가까움" -> add("BALANCED")
                    "비교적 일관된 경향", "뚜렷한 기울기", "완만한 기울기" -> add("CONSISTENT")
                }
            }
        }
        // Stable for the same result, varied across different response patterns.
        val seed = axes.joinToString("|") { it.axisLabel + ":" + it.preferredCode + ":" + it.pattern }.hashCode()
        return entries.map { entry ->
            val score = entry.tags.count { it in signals }
            entry to score
        }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<Entry, Int>> { it.second }
                .thenBy { it.first.title.hashCode() xor seed })
            .take(limit.coerceIn(1, 8))
            .map { (entry, _) ->
                RelationshipKnowledgeCard(
                    entry.domain, entry.title, entry.explanation, entry.practice,
                    "현재 응답에서 관찰된 선호와 답변 패턴을 바탕으로 골랐어요.",
                    sourceCatalog[entry.domain].orEmpty()
                )
            }
    }
}
