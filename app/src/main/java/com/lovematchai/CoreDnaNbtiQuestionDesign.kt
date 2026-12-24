package com.lovematchai

/**
 * Draft source for the redesigned 192-item CORE DNA + NBTI question bank.
 *
 * This file is intentionally separate from CoreDnaQuestionBank and is not wired
 * into the live assessment yet. It preserves the new question/option evidence
 * without changing the currently shipped 384-question flow.
 *
 * Structure: base 16 + relationship 48 + deep 128 = 192.
 * Relationship items use one primary NBTI axis per question. The five choices
 * encode distinct response strategies; nbtiSignal is independent metadata,
 * not a clinical or official MBTI score.
 */
data class CoreDnaNbtiDraftOption(
    val value: Int,
    val text: String,
    val nbtiSignal: Int,
    val evidenceTags: Set<String>
) {
}

data class CoreDnaNbtiDraftQuestion(
    val id: String,
    val stage: Int,
    val dimensionId: String,
    val facetName: String,
    val primaryAxis: String,
    val measurementFocus: String,
    val prompt: String,
    val options: List<CoreDnaNbtiDraftOption>,
    val reportRationale: String
) {
    /**
     * Positive draft signals represent the first pole E/S/T/J.
     * The current scorer uses right-pole percentages I→E, S→N, T→F, J→P.
     */
    fun nbtiScoreValue(option: CoreDnaNbtiDraftOption): Int {
        val rightPoleSignal = when (primaryAxis) {
            "EI" -> option.nbtiSignal
            "SN", "TF", "JP" -> -option.nbtiSignal
            else -> 0
        }
        return (rightPoleSignal + 3).coerceIn(1, 5)
    }
}

object CoreDnaNbtiQuestionDesign {
    const val TOTAL_TARGET = 192
    const val BASE_TARGET = 16
    const val RELATIONSHIP_TARGET = 48
    const val DEEP_TARGET = 128

    // Positive signal means the first pole (E/S/T/J); negative means I/N/F/P.
    // Magnitude 2 = stronger behavioral evidence, magnitude 1 = weaker evidence.
    val baseDrafts: List<CoreDnaNbtiDraftQuestion> = listOf(
        CoreDnaNbtiDraftQuestion(
            id = "core_base_001", stage = 1, dimensionId = "emotion",
            facetName = "정서 신호를 처음 알아차리는 방식", primaryAxis = "EI",
            measurementFocus = "정서 변화의 단서를 포착할 때 상호작용을 통한 확인과 독립적인 관찰·숙고 중 어떤 경로를 주로 활용하는지 살핀다.",
            prompt = "가까운 사람이 평소와 다르게 반응할 때, 당신은 무엇을 통해 그 변화를 가장 먼저 알아차리나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화를 나누며 말투와 반응의 변화를 바로 감지한다", 2, setOf("interactive_cue")),
                CoreDnaNbtiDraftOption(2, "표정과 행동을 살피고 먼저 안부를 물어 확인한다", 1, setOf("direct_checkin")),
                CoreDnaNbtiDraftOption(3, "눈에 띄는 변화가 있는지 관찰한 뒤 판단한다", 0, setOf("observable_cue")),
                CoreDnaNbtiDraftOption(4, "혼자 최근 상황을 되짚으며 변화의 이유를 정리한다", -1, setOf("private_reflection")),
                CoreDnaNbtiDraftOption(5, "직접 확인하는 과정과 혼자 돌아보는 과정을 함께 활용한다", 0, setOf("integrated_detection"))
            ),
            reportRationale = "정서 변화의 단서를 포착할 때 상호작용을 통한 확인과 독립적인 관찰·숙고 중 어떤 경로를 주로 활용하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_002", stage = 1, dimensionId = "conflict",
            facetName = "문제를 다룰 때 우선하는 판단 기준", primaryAxis = "TF",
            measurementFocus = "문제 해결에서 논리적 일관성과 효율, 사람의 정서적 영향과 관계적 가치를 어떻게 저울질하는지 살핀다.",
            prompt = "중요한 문제를 해결해야 할 때, 무엇을 가장 먼저 기준으로 삼나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "문제를 일으킨 사실과 원인을 정확히 구분한다", 2, setOf("fact_analysis")),
                CoreDnaNbtiDraftOption(2, "효과가 검증된 해결책과 현실적인 결과를 우선한다", 1, setOf("effectiveness")),
                CoreDnaNbtiDraftOption(3, "원칙과 관련된 사람들의 입장을 함께 비교한다", 0, setOf("balanced_criteria")),
                CoreDnaNbtiDraftOption(4, "당사자들이 느끼는 영향과 관계의 회복 가능성을 먼저 살핀다", -1, setOf("relational_impact")),
                CoreDnaNbtiDraftOption(5, "객관적인 해결 가능성과 사람들에게 미칠 영향을 함께 따진다", 0, setOf("integrated_judgment"))
            ),
            reportRationale = "문제 해결에서 논리적 일관성과 효율, 사람의 정서적 영향과 관계적 가치를 어떻게 저울질하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_003", stage = 1, dimensionId = "affection",
            facetName = "인정받는 순간에 중요하게 느끼는 상호작용", primaryAxis = "EI",
            measurementFocus = "인정 경험에서 상호작용과 외부 표현을 통해 의미를 확인하는 방식과 내면에서 의미를 정리하고 받아들이는 방식의 비중을 살핀다.",
            prompt = "상대에게 인정받고 있다고 느끼는 순간은 어떤 때인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대가 바로 반응하며 내 기여를 함께 기뻐해 줄 때", 2, setOf("immediate_exchange")),
                CoreDnaNbtiDraftOption(2, "대화와 표현을 통해 내 노력을 구체적으로 알아줄 때", 1, setOf("expressive_recognition")),
                CoreDnaNbtiDraftOption(3, "직접적인 표현과 조용한 배려가 모두 전해질 때", 0, setOf("balanced_validation")),
                CoreDnaNbtiDraftOption(4, "말이 많지 않아도 상대가 내 마음을 깊이 이해해 줄 때", -1, setOf("quiet_understanding")),
                CoreDnaNbtiDraftOption(5, "혼자 돌아보는 시간에 상대의 진심과 지지를 실감할 때", -2, setOf("internalized_support"))
            ),
            reportRationale = "인정 경험에서 상호작용과 외부 표현을 통해 의미를 확인하는 방식과 내면에서 의미를 정리하고 받아들이는 방식의 비중을 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_004", stage = 1, dimensionId = "independence",
            facetName = "자율성과 관계의 경계를 조율하는 방식", primaryAxis = "JP",
            measurementFocus = "경계와 자율성을 지키는 과정에서 사전 구조화와 유동적 조정 중 어떤 방식을 편안하게 사용하는지 살핀다.",
            prompt = "관계에서 서로의 개인 시간과 공동 시간을 조율해야 한다면 어떻게 하는 편인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "각자의 시간과 함께할 시간을 미리 구분해 정한다", 2, setOf("planned_boundaries")),
                CoreDnaNbtiDraftOption(2, "기본적인 약속을 정하고 나머지는 상황에 맞춘다", 1, setOf("protected_time")),
                CoreDnaNbtiDraftOption(3, "필요한 시점마다 서로의 일정을 확인해 조정한다", 0, setOf("ongoing_coordination")),
                CoreDnaNbtiDraftOption(4, "계획을 고정하기보다 자연스러운 흐름을 우선한다", -1, setOf("spontaneous_flexibility")),
                CoreDnaNbtiDraftOption(5, "중요한 공동 시간은 확보하되 변화에 맞춰 유연하게 조정한다", -2, setOf("adaptive_structure"))
            ),
            reportRationale = "경계와 자율성을 지키는 과정에서 사전 구조화와 유동적 조정 중 어떤 방식을 편안하게 사용하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_005", stage = 1, dimensionId = "communication",
            facetName = "의견을 전달하고 조율하는 판단 기준", primaryAxis = "TF",
            measurementFocus = "의견 전달에서 논리·정확성·일관성과 상대의 감정·관계적 수용을 어떤 기준으로 조정하는지 살핀다.",
            prompt = "상대와 의견이 다를 때 자신의 생각을 설명하는 과정에서 무엇을 가장 중요하게 여기나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "주장의 근거와 논리적 일관성을 명확하게 제시한다", 2, setOf("logical_clarity")),
                CoreDnaNbtiDraftOption(2, "사실과 해석을 구분해 오해가 없도록 설명한다", 1, setOf("fact_separation")),
                CoreDnaNbtiDraftOption(3, "핵심을 분명히 하면서 상대의 관점도 확인한다", 0, setOf("balanced_dialogue")),
                CoreDnaNbtiDraftOption(4, "상대가 어떻게 받아들일지 고려해 표현과 순서를 조절한다", -1, setOf("emotional_attunement")),
                CoreDnaNbtiDraftOption(5, "정확한 전달과 상대가 느낄 정서적 영향을 함께 고려한다", 0, setOf("integrated_communication"))
            ),
            reportRationale = "의견 전달에서 논리·정확성·일관성과 상대의 감정·관계적 수용을 어떤 기준으로 조정하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_006", stage = 1, dimensionId = "trust",
            facetName = "신뢰를 판단하는 기준", primaryAxis = "JP",
            measurementFocus = "신뢰 형성에서 명확한 합의와 일관된 이행, 상황에 따른 재협상과 자율성 중 어떤 구조를 선호하는지 살핀다.",
            prompt = "누군가와 중요한 약속을 맺을 때 신뢰를 형성하는 데 가장 중요한 것은 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "약속의 내용과 책임 범위를 처음부터 명확히 정하는 것", 2, setOf("explicit_commitment")),
                CoreDnaNbtiDraftOption(2, "정한 기준을 꾸준히 지키고 결과를 확인하는 것", 1, setOf("consistent_followthrough")),
                CoreDnaNbtiDraftOption(3, "상황이 달라지면 서로 합의해 약속을 조정하는 것", 0, setOf("renegotiation")),
                CoreDnaNbtiDraftOption(4, "상대의 자율성을 존중하며 필요할 때 믿고 맡기는 것", -1, setOf("autonomous_trust")),
                CoreDnaNbtiDraftOption(5, "핵심 책임은 분명히 하면서 변화에 맞춰 함께 조정하는 것", -2, setOf("flexible_accountability"))
            ),
            reportRationale = "신뢰 형성에서 명확한 합의와 일관된 이행, 상황에 따른 재협상과 자율성 중 어떤 구조를 선호하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_007", stage = 1, dimensionId = "romance",
            facetName = "새로운 경험을 이해하는 정보의 초점", primaryAxis = "SN",
            measurementFocus = "새로운 경험을 이해할 때 감각적·구체적 정보와 맥락·상징·미래 가능성 중 어디에 주로 주목하는지 살핀다.",
            prompt = "새로운 활동이나 경험을 돌아볼 때 무엇이 가장 오래 기억에 남나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "직접 보고 듣고 느낀 구체적인 장면과 감각", 2, setOf("sensory_detail")),
                CoreDnaNbtiDraftOption(2, "함께 경험한 장소와 활동에서 실제로 있었던 일", 1, setOf("concrete_event")),
                CoreDnaNbtiDraftOption(3, "경험의 구체적인 장면과 그 안에서 발견한 의미", 0, setOf("event_and_meaning")),
                CoreDnaNbtiDraftOption(4, "그 경험이 앞으로 열어줄 가능성과 새로운 관점", -1, setOf("future_implication")),
                CoreDnaNbtiDraftOption(5, "눈에 보인 사실을 바탕으로 경험 전체의 의미와 가능성을 연결한다", 0, setOf("integrated_interpretation"))
            ),
            reportRationale = "새로운 경험을 이해할 때 감각적·구체적 정보와 맥락·상징·미래 가능성 중 어디에 주로 주목하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_008", stage = 1, dimensionId = "decision",
            facetName = "선택의 우선 판단 기준", primaryAxis = "TF",
            measurementFocus = "선택을 내릴 때 객관적 기준과 논리적 일관성, 개인적 가치와 정서적 영향을 어떻게 비교하고 통합하는지 살핀다.",
            prompt = "중요한 선택에서 서로 다른 기준이 충돌할 때 무엇을 가장 우선하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "누구에게나 적용할 수 있는 일관된 원칙과 논리", 2, setOf("objective_principle")),
                CoreDnaNbtiDraftOption(2, "실행 결과와 효율, 객관적으로 확인할 수 있는 근거", 1, setOf("result_efficiency")),
                CoreDnaNbtiDraftOption(3, "원칙과 관련된 사람들의 필요를 함께 비교", 0, setOf("balanced_judgment")),
                CoreDnaNbtiDraftOption(4, "선택이 사람들에게 미칠 감정적 영향과 관계의 의미", -1, setOf("human_impact")),
                CoreDnaNbtiDraftOption(5, "객관적인 타당성과 개인에게 중요한 가치를 함께 고려", 0, setOf("integrated_values"))
            ),
            reportRationale = "선택을 내릴 때 객관적 기준과 논리적 일관성, 개인적 가치와 정서적 영향을 어떻게 비교하고 통합하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_009", stage = 1, dimensionId = "future",
            facetName = "미래 목표를 구체화하는 방식", primaryAxis = "SN",
            measurementFocus = "미래를 설계할 때 구체적인 조건과 실행 단계를 중심으로 접근하는지, 가능성과 큰 방향을 먼저 탐색하는지 살핀다.",
            prompt = "앞으로 이루고 싶은 목표를 세울 때 어떤 방식이 가장 자연스러운가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실현 가능한 목표와 필요한 행동을 구체적으로 정한다", 2, setOf("concrete_goal")),
                CoreDnaNbtiDraftOption(2, "기간과 자원을 계산해 단계별 계획을 세운다", 1, setOf("stepwise_planning")),
                CoreDnaNbtiDraftOption(3, "큰 방향을 정하고 상황에 맞춰 세부 목표를 조정한다", 0, setOf("directional_adaptation")),
                CoreDnaNbtiDraftOption(4, "가능성을 넓게 탐색하며 아직 정해지지 않은 방향도 열어둔다", -1, setOf("open_possibilities")),
                CoreDnaNbtiDraftOption(5, "장기적인 비전을 세우고 현실적인 단계로 구체화한다", -2, setOf("vision_to_action"))
            ),
            reportRationale = "미래를 설계할 때 구체적인 조건과 실행 단계를 중심으로 접근하는지, 가능성과 큰 방향을 먼저 탐색하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_010", stage = 1, dimensionId = "social",
            facetName = "사회적 상황에서 에너지를 회복하는 방식", primaryAxis = "EI",
            measurementFocus = "사회적 활동 이후 에너지를 회복하는 과정에서 교류의 지속과 독립적인 휴식 중 어떤 조건이 필요한지 살핀다.",
            prompt = "사람들과 많은 시간을 보낸 뒤 에너지를 회복하는 데 무엇이 가장 도움이 되나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "친한 사람과 대화를 이어가며 기분을 전환한다", 2, setOf("social_recharge")),
                CoreDnaNbtiDraftOption(2, "가벼운 모임이나 활동에 참여해 활력을 얻는다", 1, setOf("group_activation")),
                CoreDnaNbtiDraftOption(3, "사람들과의 시간과 혼자 있는 시간을 적절히 섞는다", 0, setOf("mixed_recovery")),
                CoreDnaNbtiDraftOption(4, "혼자 조용히 쉬며 자극을 줄이고 생각을 정리한다", -1, setOf("solitary_recovery")),
                CoreDnaNbtiDraftOption(5, "상황에 따라 교류를 이어가거나 혼자 쉬는 방식을 선택한다", -2, setOf("contextual_recovery"))
            ),
            reportRationale = "사회적 활동 이후 에너지를 회복하는 과정에서 교류의 지속과 독립적인 휴식 중 어떤 조건이 필요한지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_011", stage = 1, dimensionId = "care",
            facetName = "타인을 배려할 때 우선하는 기준", primaryAxis = "TF",
            measurementFocus = "배려에서 문제 해결과 실질적 지원, 정서적 공감과 수용 중 무엇을 우선하며 상대의 필요에 맞춰 조정하는지 살핀다.",
            prompt = "가까운 사람이 어려움을 겪을 때 어떤 도움을 주는 것이 가장 중요하다고 느끼나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "문제의 원인을 파악하고 실질적인 해결책을 제시한다", 2, setOf("solution_support")),
                CoreDnaNbtiDraftOption(2, "필요한 자원이나 구체적인 행동으로 부담을 덜어준다", 1, setOf("practical_help")),
                CoreDnaNbtiDraftOption(3, "상대가 원하는 도움의 방식부터 확인한다", 0, setOf("needs_assessment")),
                CoreDnaNbtiDraftOption(4, "감정을 충분히 듣고 혼자가 아니라는 안정감을 준다", -1, setOf("emotional_presence")),
                CoreDnaNbtiDraftOption(5, "현실적인 도움과 정서적인 지지를 상대의 필요에 맞춰 조합한다", 0, setOf("integrated_care"))
            ),
            reportRationale = "배려에서 문제 해결과 실질적 지원, 정서적 공감과 수용 중 무엇을 우선하며 상대의 필요에 맞춰 조정하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_012", stage = 1, dimensionId = "stress",
            facetName = "압박 상황에서 대응 순서를 정하는 방식", primaryAxis = "JP",
            measurementFocus = "스트레스 상황에서 구조화와 통제 가능성 확보, 즉각적 적응과 유동적 대응 중 어떤 전략을 사용하는지 살핀다.",
            prompt = "여러 문제가 한꺼번에 생겨 부담이 커졌을 때 어떻게 대응하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "문제를 목록으로 정리하고 우선순위와 일정을 정한다", 2, setOf("structured_triage")),
                CoreDnaNbtiDraftOption(2, "가장 시급한 일부터 처리하며 진행 상황을 확인한다", 1, setOf("priority_execution")),
                CoreDnaNbtiDraftOption(3, "상황을 파악하면서 우선순위를 계속 조정한다", 0, setOf("dynamic_reprioritization")),
                CoreDnaNbtiDraftOption(4, "당장 가능한 일부터 시작하고 흐름에 따라 대응한다", -1, setOf("immediate_adaptation")),
                CoreDnaNbtiDraftOption(5, "최소한의 틀을 만든 뒤 예상치 못한 변화에 맞춰 조정한다", -2, setOf("flexible_structure"))
            ),
            reportRationale = "스트레스 상황에서 구조화와 통제 가능성 확보, 즉각적 적응과 유동적 대응 중 어떤 전략을 사용하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_013", stage = 1, dimensionId = "intimacy",
            facetName = "친밀감을 형성하는 대화의 출발점", primaryAxis = "EI",
            measurementFocus = "친밀감 형성에서 상호작용을 통한 개방과 관계 경험의 확장, 내적 숙고와 점진적인 자기 공개 중 편안한 경로를 살핀다.",
            prompt = "누군가와 더 깊이 가까워지고 싶을 때 어떤 방식으로 관계를 시작하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "관심 있는 주제를 먼저 꺼내 자연스럽게 대화를 넓힌다", 2, setOf("active_openness")),
                CoreDnaNbtiDraftOption(2, "함께 시간을 보내며 경험과 생각을 주고받는다", 1, setOf("shared_experience")),
                CoreDnaNbtiDraftOption(3, "상대의 반응을 살피며 조금씩 개인적인 이야기를 나눈다", 0, setOf("gradual_disclosure")),
                CoreDnaNbtiDraftOption(4, "혼자 생각을 정리한 뒤 신뢰가 생겼을 때 속마음을 전한다", -1, setOf("reflective_disclosure")),
                CoreDnaNbtiDraftOption(5, "함께하는 경험과 차분한 일대일 대화를 상황에 맞게 오간다", -2, setOf("adaptive_intimacy"))
            ),
            reportRationale = "친밀감 형성에서 상호작용을 통한 개방과 관계 경험의 확장, 내적 숙고와 점진적인 자기 공개 중 편안한 경로를 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_014", stage = 1, dimensionId = "values",
            facetName = "가치관을 이해하는 정보의 초점", primaryAxis = "SN",
            measurementFocus = "가치관을 이해할 때 관찰 가능한 행동과 구체적 사례, 추상적 원칙과 근본 의미 중 어떤 정보에 주로 주목하는지 살핀다.",
            prompt = "자신과 다른 가치관을 이해해야 할 때 무엇을 중심으로 살펴보나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "그 사람이 실제로 한 선택과 행동의 구체적인 사례", 2, setOf("observable_action")),
                CoreDnaNbtiDraftOption(2, "일상에서 반복되는 행동과 일관된 실천", 1, setOf("behavioral_consistency")),
                CoreDnaNbtiDraftOption(3, "구체적인 행동이 어떤 원칙과 연결되는지", 0, setOf("action_principle_link")),
                CoreDnaNbtiDraftOption(4, "그 가치관이 담고 있는 철학과 근본적인 의미", -1, setOf("abstract_meaning")),
                CoreDnaNbtiDraftOption(5, "실제 행동을 확인하면서 그 배경의 원칙과 의미까지 함께 살핀다", 0, setOf("integrated_value_reading"))
            ),
            reportRationale = "가치관을 이해할 때 관찰 가능한 행동과 구체적 사례, 추상적 원칙과 근본 의미 중 어떤 정보에 주로 주목하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_015", stage = 1, dimensionId = "repair",
            facetName = "실패 경험에서 회복의 단서를 찾는 방식", primaryAxis = "SN",
            measurementFocus = "회복과 학습에서 구체적 사건·사례와 반복 패턴·근본 구조 중 어떤 정보 수준을 활용하는지 살핀다.",
            prompt = "관계에서 실패한 경험을 돌아볼 때 무엇을 중심으로 다음 행동을 배워가나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "당시 실제로 일어난 말과 행동을 구체적으로 되짚는다", 2, setOf("event_recall")),
                CoreDnaNbtiDraftOption(2, "어떤 조건에서 문제가 생겼는지 사례별로 비교한다", 1, setOf("condition_comparison")),
                CoreDnaNbtiDraftOption(3, "여러 경험에서 반복되는 공통점을 찾아본다", 0, setOf("pattern_learning")),
                CoreDnaNbtiDraftOption(4, "사건 아래에 있는 기대와 관계의 구조를 해석한다", -1, setOf("structural_interpretation")),
                CoreDnaNbtiDraftOption(5, "구체적인 사례를 확인하면서 반복되는 패턴과 근본 의미를 함께 살핀다", 0, setOf("integrated_learning"))
            ),
            reportRationale = "회복과 학습에서 구체적 사건·사례와 반복 패턴·근본 구조 중 어떤 정보 수준을 활용하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_base_016", stage = 1, dimensionId = "play",
            facetName = "즐거움과 공동 계획을 조율하는 방식", primaryAxis = "JP",
            measurementFocus = "여가와 공동 활동에서 사전 계획과 약속의 일관성, 즉흥적 선택과 유동적 조정 중 어떤 방식을 선호하는지 살핀다.",
            prompt = "여가 시간에 즉흥적인 제안과 이미 정한 계획이 겹친다면 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "기존 계획을 우선하고 새로운 제안은 다음 기회로 미룬다", 2, setOf("plan_commitment")),
                CoreDnaNbtiDraftOption(2, "약속에 영향이 적은 범위에서만 새로운 제안을 반영한다", 1, setOf("limited_adjustment")),
                CoreDnaNbtiDraftOption(3, "함께하는 사람들과 상의해 계획을 다시 조정한다", 0, setOf("joint_replanning")),
                CoreDnaNbtiDraftOption(4, "정해둔 계획보다 지금 더 즐거운 선택을 우선한다", -1, setOf("spontaneous_choice")),
                CoreDnaNbtiDraftOption(5, "중요한 약속은 지키되 모두가 원하면 유연하게 바꾼다", -2, setOf("flexible_commitment"))
            ),
            reportRationale = "여가와 공동 활동에서 사전 계획과 약속의 일관성, 즉흥적 선택과 유동적 조정 중 어떤 방식을 선호하는지 살핀다."
        )
    )

    val relationshipDrafts: List<CoreDnaNbtiDraftQuestion> = listOf(
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_001", stage = 2, dimensionId = "emotion",
            facetName = "감정 신호를 알아차리는 출발점", primaryAxis = "EI",
            measurementFocus = "정서 단서 감지에서 상호작용 중 확인과 독립 관찰·내적 추론의 비중",
            prompt = "가까운 사람의 감정이 달라졌다고 느낄 때, 가장 먼저 어떻게 알아차리나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화를 나누며 상대의 말투와 반응이 달라지는 순간 알아차린다", 2, setOf("interactive_detection")),
                CoreDnaNbtiDraftOption(2, "표정이나 말의 변화를 보고 바로 안부를 묻는다", 1, setOf("direct_checkin")),
                CoreDnaNbtiDraftOption(3, "상대의 행동을 관찰하며 감정의 변화를 짐작한다", 0, setOf("behavioral_observation")),
                CoreDnaNbtiDraftOption(4, "혼자 상황을 되짚어 감정 변화의 이유를 정리한다", -1, setOf("private_reflection")),
                CoreDnaNbtiDraftOption(5, "상호작용과 혼자 돌아보는 과정을 함께 활용한다", 0, setOf("dual_cue_processing"))
            ),
            reportRationale = "이 문항은 정서 단서 감지에서 상호작용 중 확인과 독립 관찰·내적 추론의 어느 쪽에 더 무게를 두는지를 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_002", stage = 2, dimensionId = "emotion",
            facetName = "감정의 의미를 해석하는 기준", primaryAxis = "SN",
            measurementFocus = "구체적 사건·표현과 맥락·패턴·잠재 의미 중 주목 정보",
            prompt = "상대가 평소와 다르게 반응했을 때 그 감정의 이유를 어떻게 이해하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "직전에 있었던 일과 상대가 직접 한 말을 먼저 확인한다", 2, setOf("immediate_event")),
                CoreDnaNbtiDraftOption(2, "표정과 행동 등 눈에 보이는 변화를 구체적으로 살핀다", 1, setOf("observable_change")),
                CoreDnaNbtiDraftOption(3, "최근 반복된 상황과 감정 변화의 흐름을 연결한다", 0, setOf("recurring_context")),
                CoreDnaNbtiDraftOption(4, "말로 드러나지 않은 마음이나 근본적인 의미를 생각한다", -1, setOf("implicit_emotion")),
                CoreDnaNbtiDraftOption(5, "확인된 상황을 바탕으로 반복되는 맥락까지 함께 살핀다", 0, setOf("integrated_emotion_cues"))
            ),
            reportRationale = "이 문항은 구체적 사건·표현과 맥락·패턴·잠재 의미 중 주목 정보를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_003", stage = 2, dimensionId = "emotion",
            facetName = "감정을 표현하는 판단 기준", primaryAxis = "TF",
            measurementFocus = "감정 표현에서 명료성과 사실성 또는 상대의 정서적 수용과 관계 영향",
            prompt = "자신의 감정을 상대에게 전할 때 가장 중요하게 생각하는 것은 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "감정이 생긴 이유와 원하는 변화를 정확하게 설명한다", 2, setOf("clarity_first")),
                CoreDnaNbtiDraftOption(2, "오해가 없도록 사실과 감정을 구분해 전달한다", 1, setOf("fact_emotion_separation")),
                CoreDnaNbtiDraftOption(3, "핵심은 분명히 말하되 상대가 받아들일 여지를 고려한다", 0, setOf("balanced_expression")),
                CoreDnaNbtiDraftOption(4, "상대가 상처받지 않도록 표현의 온도와 타이밍을 세심히 살핀다", -1, setOf("relational_sensitivity")),
                CoreDnaNbtiDraftOption(5, "내 감정의 진실성과 상대에게 미칠 영향을 함께 고려한다", 0, setOf("integrated_expression"))
            ),
            reportRationale = "이 문항은 감정 표현에서 명료성과 사실성 또는 상대의 정서적 수용과 관계 영향를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_004", stage = 2, dimensionId = "conflict",
            facetName = "갈등 상황에서 해결 순서를 정하는 방식", primaryAxis = "JP",
            measurementFocus = "갈등 해결에서 절차·우선순위 확정과 탐색적·유동적 접근 중 선호",
            prompt = "의견 충돌이 생기면 문제를 해결하기 위해 어떤 순서로 움직이나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "쟁점을 정리하고 해결 순서와 기준부터 정한다", 2, setOf("defined_process")),
                CoreDnaNbtiDraftOption(2, "가장 시급한 문제를 정해 하나씩 해결한다", 1, setOf("priority_sequence")),
                CoreDnaNbtiDraftOption(3, "대화를 진행하며 핵심 쟁점이 무엇인지 구체화한다", 0, setOf("emergent_clarity")),
                CoreDnaNbtiDraftOption(4, "여러 가능성을 열어두고 그때 효과적인 방법을 선택한다", -1, setOf("open_options")),
                CoreDnaNbtiDraftOption(5, "큰 방향은 정하되 대화 흐름에 따라 순서를 조정한다", -2, setOf("flexible_structure"))
            ),
            reportRationale = "이 문항은 갈등 해결에서 절차·우선순위 확정과 탐색적·유동적 접근 중 선호를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_005", stage = 2, dimensionId = "conflict",
            facetName = "갈등을 대화로 풀어가는 에너지", primaryAxis = "EI",
            measurementFocus = "문제 해결 과정에서 즉각적 대화와 상호작용 또는 숙고 후 대화 중 선호",
            prompt = "갈등이 생긴 뒤 상대와 문제를 풀어갈 때 어떤 방식이 자연스러운가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "가능하면 바로 대화를 시작해 서로의 입장을 확인한다", 2, setOf("immediate_dialogue")),
                CoreDnaNbtiDraftOption(2, "상대와 의견을 주고받으며 해결 방향을 함께 찾는다", 1, setOf("interactive_resolution")),
                CoreDnaNbtiDraftOption(3, "생각을 정리하면서 대화할 내용을 조금씩 준비한다", 0, setOf("prepared_conversation")),
                CoreDnaNbtiDraftOption(4, "혼자 충분히 정리한 뒤 차분한 상태에서 대화한다", -1, setOf("private_processing")),
                CoreDnaNbtiDraftOption(5, "갈등의 강도와 관계 상황에 따라 대화 시점을 조절한다", -2, setOf("adaptive_engagement"))
            ),
            reportRationale = "이 문항은 문제 해결 과정에서 즉각적 대화와 상호작용 또는 숙고 후 대화 중 선호를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_006", stage = 2, dimensionId = "conflict",
            facetName = "갈등 원인을 파악하는 정보 방식", primaryAxis = "SN",
            measurementFocus = "반복 갈등 분석에서 구체적 사건·행동과 구조·패턴·숨은 전제 중 주목",
            prompt = "갈등이 반복될 때 근본 원인을 찾기 위해 무엇을 살피나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "각 갈등에서 실제로 오간 말과 행동을 비교한다", 2, setOf("event_comparison")),
                CoreDnaNbtiDraftOption(2, "언제 어떤 조건에서 문제가 생기는지 구체적으로 기록한다", 1, setOf("condition_tracking")),
                CoreDnaNbtiDraftOption(3, "여러 사건에 공통으로 나타나는 관계 패턴을 찾는다", 0, setOf("pattern_detection")),
                CoreDnaNbtiDraftOption(4, "표면적 사건 아래에 있는 기대나 전제를 추론한다", -1, setOf("underlying_assumption")),
                CoreDnaNbtiDraftOption(5, "구체적 사례를 비교해 반복되는 구조와 맥락을 파악한다", -2, setOf("evidence_pattern_synthesis"))
            ),
            reportRationale = "이 문항은 반복 갈등 분석에서 구체적 사건·행동과 구조·패턴·숨은 전제 중 무엇에 더 주목하는지를 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_007", stage = 2, dimensionId = "affection",
            facetName = "인정받고 싶은 마음의 판단 기준", primaryAxis = "TF",
            measurementFocus = "인정 경험에서 능력·성과의 객관적 확인과 개인적 의미·정서적 수용 중 중심",
            prompt = "상대에게 인정받았다고 느끼는 순간은 어떤 때인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "내가 해낸 일이나 기여를 구체적으로 알아봐 줄 때", 2, setOf("competence_recognition")),
                CoreDnaNbtiDraftOption(2, "노력과 결과를 공정하고 정확하게 평가해 줄 때", 1, setOf("fair_evaluation")),
                CoreDnaNbtiDraftOption(3, "성과뿐 아니라 그 과정에서의 마음도 이해해 줄 때", 0, setOf("effort_empathy")),
                CoreDnaNbtiDraftOption(4, "있는 모습 그대로 소중하게 여긴다는 표현을 들을 때", -1, setOf("unconditional_acceptance")),
                CoreDnaNbtiDraftOption(5, "실질적인 기여와 개인적인 의미를 모두 인정받을 때", 0, setOf("integrated_validation"))
            ),
            reportRationale = "이 문항은 인정 경험에서 능력·성과의 객관적 확인과 개인적 의미·정서적 수용 중 무엇을 우선하는지를 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_008", stage = 2, dimensionId = "affection",
            facetName = "안정감을 만드는 약속의 구조", primaryAxis = "JP",
            measurementFocus = "안정 욕구에서 명시적 합의·일관된 구조와 자율적 조정·열린 합의 중 선호",
            prompt = "관계에서 안정감을 느끼기 위해 상대와 어떤 약속을 나누는 것이 좋나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "연락과 만남 등 기본적인 약속을 구체적으로 정한다", 2, setOf("explicit_agreement")),
                CoreDnaNbtiDraftOption(2, "서로 지킬 수 있는 기준과 예외 상황을 미리 합의한다", 1, setOf("defined_boundaries")),
                CoreDnaNbtiDraftOption(3, "중요한 기대만 공유하고 세부 방식은 조정한다", 0, setOf("flexible_expectations")),
                CoreDnaNbtiDraftOption(4, "상황이 달라질 수 있으니 약속을 고정하지 않는 편이 편하다", -1, setOf("open_commitment")),
                CoreDnaNbtiDraftOption(5, "핵심 약속은 분명히 하되 변화가 생기면 함께 다시 정한다", -2, setOf("adaptive_agreement"))
            ),
            reportRationale = "이 문항은 안정 욕구에서 명시적 합의·일관된 구조와 자율적 조정·열린 합의 중 선호를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_009", stage = 2, dimensionId = "affection",
            facetName = "관계의 안정성을 해석하는 단서", primaryAxis = "SN",
            measurementFocus = "애정·안정 판단에서 관찰 가능한 행동과 장기 패턴·상징적 의미 중 주목",
            prompt = "상대가 자신을 소중히 여기는지 판단할 때 무엇을 가장 신뢰하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "말보다 실제로 보여주는 행동과 약속 이행을 본다", 2, setOf("observable_care")),
                CoreDnaNbtiDraftOption(2, "일상에서 반복되는 작은 배려와 관심을 살핀다", 1, setOf("daily_consistency")),
                CoreDnaNbtiDraftOption(3, "시간이 지나도 변하지 않는 관계의 흐름을 본다", 0, setOf("longitudinal_pattern")),
                CoreDnaNbtiDraftOption(4, "직접 표현하지 않아도 느껴지는 마음과 관계의 의미를 생각한다", -1, setOf("implicit_bond")),
                CoreDnaNbtiDraftOption(5, "구체적인 행동을 확인하면서 장기적인 일관성도 함께 본다", 0, setOf("integrated_trust_cues"))
            ),
            reportRationale = "이 문항은 애정·안정 판단에서 관찰 가능한 행동과 장기 패턴·상징적 의미 중 무엇에 더 주목하는지를 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_010", stage = 2, dimensionId = "independence",
            facetName = "개인 경계를 전달하는 방식", primaryAxis = "EI",
            measurementFocus = "경계 표현에서 대화 중 직접 조율과 사전 숙고 후 명료화 중 선호",
            prompt = "자신에게 필요한 거리나 혼자만의 시간을 상대에게 알릴 때 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "필요하다고 느끼는 순간 바로 이야기하며 조율한다", 2, setOf("direct_boundary")),
                CoreDnaNbtiDraftOption(2, "대화를 통해 서로 편안한 거리와 방식을 찾아간다", 1, setOf("dialogic_negotiation")),
                CoreDnaNbtiDraftOption(3, "내가 원하는 경계를 정리한 뒤 설명한다", 0, setOf("self_clarification")),
                CoreDnaNbtiDraftOption(4, "혼자 생각을 충분히 정리하고 적절한 시점에 전달한다", -1, setOf("private_boundary")),
                CoreDnaNbtiDraftOption(5, "상대 반응을 살피며 직접 말하기와 숙고를 병행한다", -2, setOf("adaptive_disclosure"))
            ),
            reportRationale = "이 문항은 경계 표현에서 대화 중 직접 조율과 사전 숙고 후 명료화 중 선호를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_011", stage = 2, dimensionId = "independence",
            facetName = "자율성과 배려가 충돌할 때의 판단", primaryAxis = "TF",
            measurementFocus = "자율성 조정에서 일관된 권리·원칙과 정서적 배려·관계적 영향 중 중심",
            prompt = "서로 원하는 방식이 달라 각자의 자유를 조정해야 한다면 무엇을 우선하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "각자의 선택권과 합의된 규칙을 공평하게 적용한다", 2, setOf("equal_autonomy")),
                CoreDnaNbtiDraftOption(2, "서로에게 동일하게 적용할 수 있는 기준을 마련한다", 1, setOf("consistent_rules")),
                CoreDnaNbtiDraftOption(3, "자율성과 상대가 느끼는 불안을 함께 고려해 조정한다", 0, setOf("dual_needs")),
                CoreDnaNbtiDraftOption(4, "상대가 관계에서 안전하다고 느끼도록 배려하는 쪽을 택한다", -1, setOf("emotional_security")),
                CoreDnaNbtiDraftOption(5, "각자의 권리를 지키면서 정서적 부담도 최소화하는 방법을 찾는다", -2, setOf("rights_and_care"))
            ),
            reportRationale = "이 문항은 자율성 조정에서 일관된 권리·원칙과 정서적 배려·관계적 영향 중 무엇을 우선하는지를 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_012", stage = 2, dimensionId = "independence",
            facetName = "함께함과 독립성의 균형", primaryAxis = "JP",
            measurementFocus = "개인·공동 일정 조율에서 사전 구조화와 유동적 조정 중 선호",
            prompt = "각자의 생활과 공동 시간을 조율할 때 어떤 방식이 가장 편안한가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "개인 시간과 함께할 시간을 미리 나누어 계획한다", 2, setOf("time_blocking")),
                CoreDnaNbtiDraftOption(2, "정기적인 공동 시간은 확보하고 나머지는 각자 조정한다", 1, setOf("protected_shared_time")),
                CoreDnaNbtiDraftOption(3, "그 주의 상황을 보며 함께할 시간을 정한다", 0, setOf("weekly_adaptation")),
                CoreDnaNbtiDraftOption(4, "일정을 미리 고정하기보다 자연스럽게 만날 기회를 만든다", -1, setOf("spontaneous_togetherness")),
                CoreDnaNbtiDraftOption(5, "기본적인 공동 시간은 정하되 개인 일정 변화에 맞춰 조정한다", -2, setOf("structured_flexibility"))
            ),
            reportRationale = "이 문항은 개인·공동 일정 조율에서 사전 구조화와 유동적 조정 중 선호를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_013", stage = 2, dimensionId = "communication",
            facetName = "소통의 에너지 방향", primaryAxis = "EI",
            measurementFocus = "대화 과정에서 사고와 표현이 활성화되는 방식",
            prompt = "상대와 중요한 이야기를 나눌 때, 자신의 생각이 가장 잘 정리되고 전달되는 순간은 언제인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화를 주고받는 과정에서 생각이 정리되고 새로운 의견도 떠오른다.", 2, setOf("dialogue_thinking", "interactive_processing")),
                CoreDnaNbtiDraftOption(2, "상대의 반응을 살피며 이야기할수록 표현하고 싶은 내용이 선명해진다.", 1, setOf("responsive_expression", "social_feedback")),
                CoreDnaNbtiDraftOption(3, "대화 전에 생각을 정리해 두면 상대에게 더 정확하게 전달할 수 있다.", -1, setOf("prepared_expression", "prior_processing")),
                CoreDnaNbtiDraftOption(4, "혼자 충분히 생각한 뒤 대화해야 내 의도를 제대로 설명할 수 있다.", -2, setOf("internal_processing", "independent_reflection")),
                CoreDnaNbtiDraftOption(5, "상황에 따라 다르지만, 중요한 이야기일수록 혼자 정리하는 시간이 필요하다.", 0, setOf("contextual_communication", "mixed_processing"))
            ),
            reportRationale = "생각을 대화 중에 발전시키는지, 독립적으로 정리한 뒤 표현하는지 구분한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_014", stage = 2, dimensionId = "communication",
            facetName = "언어 정보와 맥락 해석", primaryAxis = "SN",
            measurementFocus = "직접 관찰한 사실과 배경·패턴·잠재 의미 중 우선하는 정보",
            prompt = "상대가 자신의 생각이나 경험을 설명할 때, 가장 먼저 주목하는 것은 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실제로 어떤 일이 있었고 상대가 구체적으로 무엇을 말했는지 살핀다.", 2, setOf("concrete_information", "direct_evidence")),
                CoreDnaNbtiDraftOption(2, "말의 내용과 당시의 상황을 함께 살펴 의미를 파악한다.", 1, setOf("situational_context", "observable_context")),
                CoreDnaNbtiDraftOption(3, "상대가 그 말을 하게 된 배경과 반복되는 행동의 특징을 생각한다.", -1, setOf("pattern_interpretation", "background_inference")),
                CoreDnaNbtiDraftOption(4, "말로 직접 표현하지 않은 의도나 그 안에 담긴 가능성을 떠올린다.", -2, setOf("implicit_meaning", "possibility_inference")),
                CoreDnaNbtiDraftOption(5, "구체적인 사실을 먼저 확인한 뒤 전체적인 의미를 해석한다.", 0, setOf("fact_to_pattern", "integrated_interpretation"))
            ),
            reportRationale = "직접 표현된 정보에 머무르는지, 맥락과 반복 패턴 및 잠재 의미까지 확장하는지 분석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_015", stage = 2, dimensionId = "communication",
            facetName = "의견 조율의 판단 기준", primaryAxis = "TF",
            measurementFocus = "의견 차이를 전달하고 조율할 때 우선하는 판단 기준",
            prompt = "상대와 중요한 문제에 대해 의견이 다를 때, 자신의 생각을 전달하는 데 가장 중요하게 여기는 것은 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "서로의 주장이 타당한지 확인하고 근거를 분명하게 제시하는 것", 2, setOf("reasoning_first", "evidence_based_judgment")),
                CoreDnaNbtiDraftOption(2, "감정적인 오해가 생기지 않도록 표현을 조심하면서 핵심을 전달하는 것", -1, setOf("emotional_impact", "careful_expression")),
                CoreDnaNbtiDraftOption(3, "각자의 입장에서 무엇이 중요한지 이해한 뒤 공통점을 찾는 것", -2, setOf("mutual_understanding", "relational_harmony")),
                CoreDnaNbtiDraftOption(4, "불편한 내용이라도 문제의 핵심을 정확하게 짚고 솔직하게 말하는 것", 1, setOf("direct_accuracy", "issue_clarity")),
                CoreDnaNbtiDraftOption(5, "사실관계와 상대의 감정을 모두 고려해 받아들일 수 있는 방식으로 설명하는 것", 0, setOf("balanced_judgment", "integrated_communication"))
            ),
            reportRationale = "논리적 타당성과 문제의 정확성을 우선하는지, 정서적 영향과 상호 이해를 우선하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_016", stage = 2, dimensionId = "trust",
            facetName = "책임 이행의 구조와 유연성", primaryAxis = "JP",
            measurementFocus = "예상 밖의 변경 상황에서 약속을 유지하고 실행을 재조정하는 방식",
            prompt = "상대와 함께하기로 한 일이 예상과 다르게 진행될 때, 가장 자연스럽게 취하는 태도는 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "기존 약속을 지킬 수 있도록 우선순위를 조정하고 계획을 다시 세운다.", 2, setOf("planned_commitment", "structured_replanning")),
                CoreDnaNbtiDraftOption(2, "변경된 상황을 확인하고 서로 합의할 수 있는 새로운 일정을 정한다.", 1, setOf("structured_adjustment", "mutual_agreement")),
                CoreDnaNbtiDraftOption(3, "상황이 어떻게 전개되는지 조금 더 살펴본 뒤 필요한 대응을 결정한다.", -1, setOf("adaptive_observation", "delayed_commitment")),
                CoreDnaNbtiDraftOption(4, "기존 방식에 얽매이지 않고 현재 가능한 방법으로 일을 진행한다.", -2, setOf("flexible_execution", "situational_action")),
                CoreDnaNbtiDraftOption(5, "약속의 중요한 부분은 유지하되 세부적인 진행 방식은 상황에 맞게 바꾼다.", 0, setOf("stable_flexibility", "core_commitment"))
            ),
            reportRationale = "약속을 지키기 위해 계획을 재정비하는 경향과 변화에 맞춰 실행 방식을 조정하는 경향을 구분한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_017", stage = 2, dimensionId = "trust",
            facetName = "책임 문제를 다루는 소통 방식", primaryAxis = "EI",
            measurementFocus = "약속 불이행 상황에서 대화로 확인하는지 내부적으로 정리한 뒤 접근하는지",
            prompt = "상대가 약속한 일을 제대로 이행하지 못했을 때 어떻게 반응하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "바로 대화를 시작해 서로의 생각과 상황을 확인한다.", 2, setOf("direct_engagement", "immediate_dialogue")),
                CoreDnaNbtiDraftOption(2, "상대의 설명을 들으며 함께 해결책을 찾아간다.", 1, setOf("collaborative_resolution", "interactive_problem_solving")),
                CoreDnaNbtiDraftOption(3, "먼저 상황을 정리하고 필요한 내용을 차분하게 전달한다.", -1, setOf("measured_expression", "prior_reflection")),
                CoreDnaNbtiDraftOption(4, "혼자 원인을 충분히 생각한 뒤 대화할 시점을 정한다.", -2, setOf("internal_reflection", "deliberate_timing")),
                CoreDnaNbtiDraftOption(5, "문제의 심각성과 상대의 상태에 따라 대화 시점을 조절한다.", 0, setOf("contextual_response", "adaptive_timing"))
            ),
            reportRationale = "책임 문제를 대화 속에서 처리하는지, 혼자 정리한 뒤 접근하는지와 상황별 조절을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_018", stage = 2, dimensionId = "trust",
            facetName = "신뢰 판단의 정보 처리", primaryAxis = "SN",
            measurementFocus = "신뢰를 판단할 때 구체적 행동과 반복 패턴·숨은 의도 중 우선하는 정보",
            prompt = "상대가 말과 다른 행동을 보였을 때 무엇을 중심으로 신뢰를 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실제로 약속을 지켰는지와 행동의 일관성을 살핀다.", 2, setOf("behavioral_consistency", "observable_evidence")),
                CoreDnaNbtiDraftOption(2, "최근의 행동과 구체적인 상황을 함께 확인한다.", 1, setOf("situational_evidence", "recent_behavior")),
                CoreDnaNbtiDraftOption(3, "행동이 달라진 배경과 반복되는 패턴을 살핀다.", -1, setOf("pattern_recognition", "background_analysis")),
                CoreDnaNbtiDraftOption(4, "말과 행동 사이에 숨겨진 의도나 관계의 변화를 생각한다.", -2, setOf("implicit_intention", "relational_inference")),
                CoreDnaNbtiDraftOption(5, "실제 행동을 확인하면서 변화의 이유도 함께 살핀다.", 0, setOf("integrated_interpretation", "evidence_and_context"))
            ),
            reportRationale = "관찰 가능한 행동 증거와 행동 변화의 배경·패턴을 신뢰 판단에 사용하는 비중을 분석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_019", stage = 2, dimensionId = "romance",
            facetName = "새로운 경험을 선택하는 동기", primaryAxis = "TF",
            measurementFocus = "새로운 경험의 실용적 가치와 관계 구성원의 정서적 만족 중 우선하는 기준",
            prompt = "관계에서 새로운 활동이나 경험을 시도할 때 가장 중요하게 생각하는 것은 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실제로 도움이 되거나 가치 있는 경험인지 판단한다.", 2, setOf("practical_value", "utility_judgment")),
                CoreDnaNbtiDraftOption(2, "새로운 경험이 관계에 어떤 긍정적인 변화를 줄지 생각한다.", 1, setOf("relational_benefit", "outcome_evaluation")),
                CoreDnaNbtiDraftOption(3, "함께하는 사람이 즐겁고 편안하게 느낄 수 있는지 살핀다.", -1, setOf("shared_comfort", "emotional_consideration")),
                CoreDnaNbtiDraftOption(4, "서로의 유대감과 특별한 추억을 만들 수 있는지가 중요하다.", -2, setOf("emotional_bonding", "shared_meaning")),
                CoreDnaNbtiDraftOption(5, "경험 자체의 가치와 함께하는 사람의 만족을 모두 고려한다.", 0, setOf("balanced_experience", "integrated_motivation"))
            ),
            reportRationale = "새로운 경험의 가치·효용을 중심으로 판단하는지, 함께하는 사람의 정서와 유대 형성을 중심으로 판단하는지 분석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_020", stage = 2, dimensionId = "romance",
            facetName = "공동 경험의 계획과 즉흥성", primaryAxis = "JP",
            measurementFocus = "새로운 활동에서 사전 구조화와 현장 적응 중 편안하게 선택하는 방식",
            prompt = "함께 여행이나 새로운 활동을 계획할 때 어떤 방식이 가장 편안한가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "일정과 준비사항을 미리 정해 안정적으로 진행한다.", 2, setOf("advance_planning", "structured_preparation")),
                CoreDnaNbtiDraftOption(2, "중요한 일정은 정하되 세부사항은 여유 있게 조정한다.", 1, setOf("flexible_structure", "planned_core")),
                CoreDnaNbtiDraftOption(3, "대략적인 방향만 정하고 현장에서 선택한다.", -1, setOf("situational_choice", "open_schedule")),
                CoreDnaNbtiDraftOption(4, "미리 정해두기보다 그날의 기분과 상황에 따라 움직인다.", -2, setOf("spontaneous_action", "emergent_planning")),
                CoreDnaNbtiDraftOption(5, "기본 계획을 마련하되 예상 밖의 기회도 적극적으로 받아들인다.", 0, setOf("adaptive_planning", "planned_openness"))
            ),
            reportRationale = "계획을 통한 예측 가능성을 선호하는지, 현장 상황과 새로운 기회에 맞춰 유연하게 움직이는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_021", stage = 2, dimensionId = "romance",
            facetName = "새로운 경험 후 에너지 회복", primaryAxis = "EI",
            measurementFocus = "경험 후 사회적 공유와 개인적 숙고 중 에너지가 충전되는 방식",
            prompt = "새로운 장소나 활동을 경험한 뒤 가장 만족스럽게 느끼는 순간은 언제인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "사람들과 경험을 나누며 즐거움이 커질 때", 2, setOf("shared_excitement", "social_reinforcement")),
                CoreDnaNbtiDraftOption(2, "함께한 사람들과 이야기를 나누며 여운을 느낄 때", 1, setOf("social_reflection", "shared_memory")),
                CoreDnaNbtiDraftOption(3, "경험을 되돌아보며 의미를 정리할 때", -1, setOf("personal_processing", "reflective_integration")),
                CoreDnaNbtiDraftOption(4, "혼자만의 시간에 경험을 깊이 음미할 때", -2, setOf("solitary_appreciation", "internal_reflection")),
                CoreDnaNbtiDraftOption(5, "사람들과 나누는 시간과 혼자 돌아보는 시간이 적절히 어우러질 때", 0, setOf("balanced_recovery", "social_internal_balance"))
            ),
            reportRationale = "새로운 경험의 만족을 타인과의 공유에서 얻는지, 혼자 되짚고 내면화하는 과정에서 얻는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_022", stage = 2, dimensionId = "decision",
            facetName = "결정에 필요한 정보의 구체성", primaryAxis = "SN",
            measurementFocus = "관계의 선택을 내릴 때 확인 가능한 현재 정보와 장기적 가능성 중 우선하는 근거",
            prompt = "두 사람의 관계에 영향을 줄 선택을 해야 할 때, 무엇을 먼저 확인하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "현재 상황과 실제로 확인된 조건을 빠짐없이 살핀다.", 2, setOf("current_facts", "verifiable_conditions")),
                CoreDnaNbtiDraftOption(2, "지금까지의 경험과 현실적인 여건을 비교해 판단한다.", 1, setOf("past_experience", "practical_comparison")),
                CoreDnaNbtiDraftOption(3, "이 선택이 앞으로 관계에 만들 변화와 흐름을 생각한다.", -1, setOf("future_implications", "relationship_trajectory")),
                CoreDnaNbtiDraftOption(4, "아직 드러나지 않은 가능성과 여러 선택이 열어둘 방향을 상상한다.", -2, setOf("latent_possibilities", "alternative_futures")),
                CoreDnaNbtiDraftOption(5, "확인된 조건을 바탕으로 장기적인 가능성까지 함께 비교한다.", 0, setOf("evidence_and_projection", "integrated_decision"))
            ),
            reportRationale = "구체적이고 검증 가능한 현재 정보를 중심으로 결정하는지, 미래의 흐름과 가능성까지 확장해 판단하는지 분석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_023", stage = 2, dimensionId = "decision",
            facetName = "선택의 우선 판단 기준", primaryAxis = "TF",
            measurementFocus = "상충하는 선택지 사이에서 일관된 원칙·효율과 관계 당사자의 정서적 필요 중 우선하는 기준",
            prompt = "서로에게 중요한 두 선택지 중 하나를 골라야 할 때, 무엇을 가장 우선하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "기준을 일관되게 적용했을 때 더 합리적이고 타당한 선택", 2, setOf("consistent_criteria", "rational_validity")),
                CoreDnaNbtiDraftOption(2, "장기적으로 문제를 줄이고 현실적인 결과를 만드는 선택", 1, setOf("long_term_outcome", "problem_reduction")),
                CoreDnaNbtiDraftOption(3, "서로의 입장과 감정적 부담을 균형 있게 고려한 선택", -1, setOf("mutual_impact", "emotional_balance")),
                CoreDnaNbtiDraftOption(4, "당장 불리하더라도 상대에게 중요한 가치와 마음을 지켜주는 선택", -2, setOf("personal_values", "empathic_priority")),
                CoreDnaNbtiDraftOption(5, "결과의 타당성과 각자가 감당할 정서적 영향을 함께 비교한 선택", 0, setOf("integrated_criteria", "balanced_consequence"))
            ),
            reportRationale = "원칙의 일관성과 결과의 합리성을 우선하는지, 개인의 가치와 정서적 영향을 우선하는지 살핀다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_024", stage = 2, dimensionId = "decision",
            facetName = "결정 이후의 확정과 재검토", primaryAxis = "JP",
            measurementFocus = "결정 후 실행 계획을 확정하는 경향과 새 정보에 따라 선택을 열어두는 경향",
            prompt = "두 사람이 중요한 결정을 내린 뒤, 새로운 정보나 변수가 생기면 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "결정한 기준과 실행 일정을 유지하고 필요한 부분만 수정한다.", 2, setOf("decision_commitment", "controlled_revision")),
                CoreDnaNbtiDraftOption(2, "핵심 결정은 유지하되 바뀐 조건에 맞춰 세부 계획을 조정한다.", 1, setOf("core_commitment", "planned_adaptation")),
                CoreDnaNbtiDraftOption(3, "새로운 정보가 충분히 모일 때까지 선택을 유연하게 열어둔다.", -1, setOf("open_decision", "information_gathering")),
                CoreDnaNbtiDraftOption(4, "상황이 달라졌다면 기존 결정도 다시 검토해 더 나은 방향을 찾는다.", -2, setOf("revisable_choice", "emergent_adjustment")),
                CoreDnaNbtiDraftOption(5, "결정의 중요도와 새 정보의 영향에 따라 유지하거나 다시 논의한다.", 0, setOf("conditional_revision", "contextual_commitment"))
            ),
            reportRationale = "결정을 확정하고 실행을 안정화하는지, 변화하는 정보에 맞춰 선택지를 계속 재검토하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_025", stage = 2, dimensionId = "future",
            facetName = "미래 계획을 공유하는 방식", primaryAxis = "EI",
            measurementFocus = "공동의 미래를 구상할 때 대화 속 공동 사고와 개인 숙고 중 주로 사용하는 방식",
            prompt = "두 사람의 미래에 관해 생각할 때, 자신의 바람과 계획을 가장 자연스럽게 구체화하는 방법은 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대와 생각을 주고받으며 함께 이야기하는 과정에서 원하는 미래가 선명해진다.", 2, setOf("collaborative_visioning", "interactive_ideation")),
                CoreDnaNbtiDraftOption(2, "먼저 큰 방향을 이야기하고 상대의 의견을 들으며 세부 계획을 발전시킨다.", 1, setOf("shared_direction", "responsive_planning")),
                CoreDnaNbtiDraftOption(3, "혼자 원하는 삶의 모습을 정리한 뒤 상대와 현실적으로 맞춰본다.", -1, setOf("independent_clarification", "deliberate_sharing")),
                CoreDnaNbtiDraftOption(4, "충분히 혼자 생각해 내 기준이 분명해진 다음에 미래 이야기를 꺼낸다.", -2, setOf("private_reflection", "internal_clarity")),
                CoreDnaNbtiDraftOption(5, "혼자 생각하는 시간과 함께 의견을 나누는 시간이 모두 있어야 방향이 잡힌다.", 0, setOf("balanced_ideation", "dual_processing"))
            ),
            reportRationale = "미래상을 관계적 대화 속에서 형성하는지, 개인의 숙고를 거쳐 공유하는지 구분한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_026", stage = 2, dimensionId = "future",
            facetName = "장기 목표를 바라보는 관점", primaryAxis = "SN",
            measurementFocus = "미래 목표를 세울 때 구체적 조건과 실행 가능한 단계 또는 잠재적 방향성과 변화 가능성 중 주목하는 정보",
            prompt = "함께 이루고 싶은 장기 목표를 세울 때, 무엇을 중심으로 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "현재 자원과 여건을 확인하고 실현 가능한 목표부터 정한다.", 2, setOf("current_resources", "feasible_targets")),
                CoreDnaNbtiDraftOption(2, "과거 경험과 지금의 조건을 바탕으로 단계별 가능성을 따져본다.", 1, setOf("experience_based_projection", "stepwise_feasibility")),
                CoreDnaNbtiDraftOption(3, "목표가 두 사람의 삶을 어떤 방향으로 바꿀지 큰 흐름을 살핀다.", -1, setOf("long_range_direction", "transformational_view")),
                CoreDnaNbtiDraftOption(4, "아직 정해지지 않은 기회와 새로운 가능성을 열어두고 목표를 상상한다.", -2, setOf("emerging_opportunities", "possibility_orientation")),
                CoreDnaNbtiDraftOption(5, "현실적인 실행 조건을 확인하면서 목표가 확장할 가능성도 함께 고려한다.", 0, setOf("grounded_vision", "integrated_projection"))
            ),
            reportRationale = "목표를 구체적인 조건과 단계로 구성하는지, 장기적인 방향과 아직 드러나지 않은 가능성을 중심으로 구상하는지 분석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_027", stage = 2, dimensionId = "future",
            facetName = "미래 선택에서 서로의 가치 조율", primaryAxis = "TF",
            measurementFocus = "미래의 중요한 선택에서 효율·일관성 중심의 판단과 각자의 가치·정서적 영향 중심의 판단 중 우선하는 기준",
            prompt = "두 사람의 미래를 위해 한쪽의 희망을 조정해야 하는 상황이라면, 어떤 기준으로 결정하는 것이 가장 중요하다고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "장기적인 결과와 현실적인 부담을 비교해 가장 타당한 방안을 선택한다.", 2, setOf("outcome_analysis", "practical_tradeoff")),
                CoreDnaNbtiDraftOption(2, "두 사람에게 적용할 기준을 분명히 세우고 공평하게 조정한다.", 1, setOf("consistent_standards", "fair_allocation")),
                CoreDnaNbtiDraftOption(3, "각자가 포기하기 어려운 이유와 감정적 부담을 충분히 이해한다.", -1, setOf("emotional_cost", "perspective_taking")),
                CoreDnaNbtiDraftOption(4, "당장의 효율보다 서로에게 중요한 가치와 관계의 의미를 지키는 쪽을 택한다.", -2, setOf("shared_values", "relational_meaning")),
                CoreDnaNbtiDraftOption(5, "현실적인 결과와 각자의 가치가 훼손되는 정도를 함께 비교해 조정한다.", 0, setOf("integrated_tradeoff", "value_outcome_balance"))
            ),
            reportRationale = "미래 계획의 조정에서 객관적 결과와 공평한 기준을 우선하는지, 개인의 가치와 정서적 의미를 우선하는지 살핀다."
        )
,
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_028", stage = 2, dimensionId = "social",
            facetName = "사회적 만남 이후의 회복", primaryAxis = "JP",
            measurementFocus = "사회적 활동 이후 다음 일정의 확정성과 여지를 다루는 방식",
            prompt = "사람들과 시간을 보낸 뒤 다음 일정을 정할 때 어떤 방식이 편안한가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "회복 시간을 미리 확보하고 다음 일정을 정해 둔다", 2, setOf("planned_recovery")),
                CoreDnaNbtiDraftOption(2, "중요한 약속부터 정하고 나머지는 조정한다", 1, setOf("priority_scheduling")),
                CoreDnaNbtiDraftOption(3, "컨디션을 살핀 뒤 다음 활동을 결정한다", 0, setOf("energy_check")),
                CoreDnaNbtiDraftOption(4, "당일의 에너지와 기분에 따라 일정을 새로 정한다", -1, setOf("spontaneous_pacing")),
                CoreDnaNbtiDraftOption(5, "필요한 휴식은 확보하되 상황에 따라 계획을 바꾼다", -2, setOf("adaptive_balance"))
            ),
            reportRationale = "계획·확정·구조를 통해 진행을 안정화하는 방식와 상황 변화에 열어두고 유연하게 조정하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_029", stage = 2, dimensionId = "social",
            facetName = "모임에서 에너지를 얻는 상호작용", primaryAxis = "EI",
            measurementFocus = "집단 상호작용 참여와 관찰·내적 정리 중 에너지 활성 방식",
            prompt = "여럿이 함께하는 자리에서 자연스럽게 활기를 느끼는 순간은 언제인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "여러 사람과 대화를 이어가며 분위기를 만들어 갈 때", 2, setOf("group_engagement")),
                CoreDnaNbtiDraftOption(2, "관심 있는 사람들과 대화를 넓혀 갈 때", 1, setOf("selective_interaction")),
                CoreDnaNbtiDraftOption(3, "대화에 참여하면서도 주변 흐름을 살필 때", 0, setOf("social_observation")),
                CoreDnaNbtiDraftOption(4, "소수와 깊게 이야기하거나 조용히 관찰할 때", -1, setOf("focused_exchange")),
                CoreDnaNbtiDraftOption(5, "혼자 편안히 머물 수 있는 여백이 있을 때", -2, setOf("solitary_space"))
            ),
            reportRationale = "사람들과 상호작용하며 표현하고 반응하는 방식와 혼자 생각을 정리하고 내면에서 의미를 구성하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_030", stage = 2, dimensionId = "social",
            facetName = "새로운 관계망에 접근하는 방식", primaryAxis = "SN",
            measurementFocus = "관계 형성 시 직접 드러난 공통점과 잠재적 연결 가능성 중 주목 정보",
            prompt = "처음 만나는 사람들이 모인 자리에서 누구와 어떻게 관계를 시작하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "공통 관심사나 현재 상황처럼 확인되는 주제로 말을 건다", 2, setOf("observable_commonality")),
                CoreDnaNbtiDraftOption(2, "상대의 말과 행동에서 편안한 대화 소재를 찾는다", 1, setOf("conversational_cues")),
                CoreDnaNbtiDraftOption(3, "대화의 분위기와 사람들 사이의 연결을 살핀다", 0, setOf("group_dynamics")),
                CoreDnaNbtiDraftOption(4, "상대의 관점이나 독특한 생각에서 새로운 가능성을 발견한다", -1, setOf("latent_connections")),
                CoreDnaNbtiDraftOption(5, "구체적인 공통점과 앞으로 이어질 수 있는 관심을 함께 본다", 0, setOf("integrated_social_cues"))
            ),
            reportRationale = "직접 확인되는 사실과 구체적인 경험을 우선하는 정보 처리와 맥락·패턴·잠재적 의미와 가능성을 확장하는 정보 처리의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_031", stage = 2, dimensionId = "care",
            facetName = "도움이 필요한 순간의 지원 방식", primaryAxis = "TF",
            measurementFocus = "도움 제공에서 문제 해결의 효율과 정서적 지지 중 우선 기준",
            prompt = "가까운 사람이 어려움을 겪을 때 어떤 도움을 먼저 제공하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "문제의 원인을 파악하고 실행 가능한 해결책을 제시한다", 2, setOf("solution_first")),
                CoreDnaNbtiDraftOption(2, "필요한 자원이나 구체적인 일을 직접 도와준다", 1, setOf("practical_support")),
                CoreDnaNbtiDraftOption(3, "무엇이 필요한지 물어보고 해결과 위로를 조절한다", 0, setOf("needs_assessment")),
                CoreDnaNbtiDraftOption(4, "먼저 감정을 충분히 들어주고 마음을 지지한다", -1, setOf("emotional_validation")),
                CoreDnaNbtiDraftOption(5, "상대가 중요하게 여기는 방식으로 곁을 지키고 돕는다", -2, setOf("person_centered_care"))
            ),
            reportRationale = "논리적 일관성·효율·객관적 기준을 우선하는 판단와 사람의 감정·가치·관계적 영향을 우선하는 판단의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_032", stage = 2, dimensionId = "care",
            facetName = "협력 과정의 역할과 책임", primaryAxis = "JP",
            measurementFocus = "공동 과업의 역할·기준 명료화와 유동적 분담 중 선호",
            prompt = "함께 일을 맡았을 때 협력이 원활해지도록 어떤 방식을 선택하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "역할과 마감, 완료 기준을 초기에 분명히 정한다", 2, setOf("role_definition")),
                CoreDnaNbtiDraftOption(2, "핵심 담당을 정하고 진행 상황을 주기적으로 확인한다", 1, setOf("progress_tracking")),
                CoreDnaNbtiDraftOption(3, "큰 틀만 합의하고 각자 편한 방식으로 진행한다", 0, setOf("autonomous_execution")),
                CoreDnaNbtiDraftOption(4, "상황에 따라 역할을 바꾸며 필요한 일을 먼저 맡는다", -1, setOf("fluid_roles")),
                CoreDnaNbtiDraftOption(5, "책임 범위는 명확히 하되 실행 방식은 유연하게 둔다", -2, setOf("bounded_flexibility"))
            ),
            reportRationale = "계획·확정·구조를 통해 진행을 안정화하는 방식와 상황 변화에 열어두고 유연하게 조정하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_033", stage = 2, dimensionId = "care",
            facetName = "배려를 표현하는 주도성", primaryAxis = "EI",
            measurementFocus = "배려를 즉시 상호작용으로 표현하는지 독립적으로 판단해 전달하는지",
            prompt = "상대가 말하지 않아도 필요를 알아차렸을 때 어떻게 행동하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "먼저 다가가 필요한 것을 확인하고 바로 도와준다", 2, setOf("proactive_contact")),
                CoreDnaNbtiDraftOption(2, "가볍게 말을 건네 상대가 원하는 도움을 묻는다", 1, setOf("direct_offer")),
                CoreDnaNbtiDraftOption(3, "상대의 반응을 살피며 적절한 시점을 기다린다", 0, setOf("responsive_timing")),
                CoreDnaNbtiDraftOption(4, "혼자 상황을 판단해 부담스럽지 않은 방식으로 준비한다", -1, setOf("quiet_preparation")),
                CoreDnaNbtiDraftOption(5, "상대의 성향과 상황에 따라 직접 묻거나 조용히 돕는다", -2, setOf("adaptive_care"))
            ),
            reportRationale = "사람들과 상호작용하며 표현하고 반응하는 방식와 혼자 생각을 정리하고 내면에서 의미를 구성하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_034", stage = 2, dimensionId = "stress",
            facetName = "압박 상황에서 문제를 파악하는 관점", primaryAxis = "SN",
            measurementFocus = "스트레스 원인 분석에서 확인 가능한 사건과 반복 패턴·의미 중 주목",
            prompt = "관계에 긴장이나 압박이 생겼을 때 무엇부터 살피나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "최근에 실제로 일어난 사건과 바뀐 조건을 확인한다", 2, setOf("recent_events")),
                CoreDnaNbtiDraftOption(2, "누가 무엇을 했는지 구체적인 흐름을 정리한다", 1, setOf("behavior_sequence")),
                CoreDnaNbtiDraftOption(3, "비슷한 상황이 반복되는 이유와 관계의 패턴을 살핀다", 0, setOf("recurring_pattern")),
                CoreDnaNbtiDraftOption(4, "현재 사건이 드러내는 더 근본적인 문제를 생각한다", -1, setOf("root_cause")),
                CoreDnaNbtiDraftOption(5, "당장의 사실을 확인하면서 장기적인 패턴도 함께 살핀다", -2, setOf("multi_level_analysis"))
            ),
            reportRationale = "직접 확인되는 사실과 구체적인 경험을 우선하는 정보 처리와 맥락·패턴·잠재적 의미와 가능성을 확장하는 정보 처리의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_035", stage = 2, dimensionId = "stress",
            facetName = "긴장 상황에서 우선하는 판단 기준", primaryAxis = "TF",
            measurementFocus = "압박 속 판단에서 원칙·논리와 정서적 안전·관계 영향 중 우선",
            prompt = "감정이 격해진 상황에서 문제를 해결할 때 무엇을 가장 우선하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "쟁점을 분리하고 사실과 책임을 명확히 한다", 2, setOf("issue_separation")),
                CoreDnaNbtiDraftOption(2, "감정과 별개로 해결에 필요한 기준을 세운다", 1, setOf("objective_criteria")),
                CoreDnaNbtiDraftOption(3, "문제 해결과 감정 안정의 순서를 상황에 맞게 조정한다", 0, setOf("sequenced_response")),
                CoreDnaNbtiDraftOption(4, "서로 상처받지 않도록 감정을 진정시키는 것을 우선한다", -1, setOf("emotional_safety")),
                CoreDnaNbtiDraftOption(5, "당사자들이 존중받는다고 느끼는 방식으로 해결을 이끈다", -2, setOf("relational_respect"))
            ),
            reportRationale = "논리적 일관성·효율·객관적 기준을 우선하는 판단와 사람의 감정·가치·관계적 영향을 우선하는 판단의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_036", stage = 2, dimensionId = "stress",
            facetName = "예상치 못한 위기에서 대응 구조", primaryAxis = "JP",
            measurementFocus = "위기 대응에서 단계적 통제와 즉흥적 조정 중 선호",
            prompt = "갑작스러운 문제가 생겼을 때 대응을 어떻게 진행하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "우선순위와 역할을 정하고 순서대로 처리한다", 2, setOf("ordered_response")),
                CoreDnaNbtiDraftOption(2, "필수 조치를 정한 뒤 진행 상황에 따라 계획을 보완한다", 1, setOf("contingency_plan")),
                CoreDnaNbtiDraftOption(3, "상황을 더 파악하면서 가능한 대응을 열어둔다", 0, setOf("option_preservation")),
                CoreDnaNbtiDraftOption(4, "그때 가장 효과적인 행동부터 즉시 실행한다", -1, setOf("immediate_action")),
                CoreDnaNbtiDraftOption(5, "핵심 원칙은 유지하면서 대응 순서는 유동적으로 바꾼다", -2, setOf("adaptive_structure"))
            ),
            reportRationale = "계획·확정·구조를 통해 진행을 안정화하는 방식와 상황 변화에 열어두고 유연하게 조정하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_037", stage = 2, dimensionId = "intimacy",
            facetName = "개인적인 이야기를 꺼내는 시점", primaryAxis = "EI",
            measurementFocus = "자기 개방이 대화 중 활성화되는지 충분한 내적 정리 후 이루어지는지",
            prompt = "자신에게 중요한 개인적인 이야기를 상대와 나눌 때 어떤 흐름이 자연스러운가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화를 나누다 신뢰가 느껴지면 자연스럽게 이야기한다", 2, setOf("spontaneous_disclosure")),
                CoreDnaNbtiDraftOption(2, "상대가 자신의 이야기를 나누면 나도 이어서 표현한다", 1, setOf("reciprocal_disclosure")),
                CoreDnaNbtiDraftOption(3, "말하고 싶은 내용이 정리될 때 조금씩 꺼낸다", 0, setOf("gradual_expression")),
                CoreDnaNbtiDraftOption(4, "혼자 충분히 생각한 뒤 꼭 필요한 부분을 선택해 말한다", -1, setOf("considered_disclosure")),
                CoreDnaNbtiDraftOption(5, "주제의 민감도와 상대의 반응에 따라 속도를 조절한다", -2, setOf("contextual_openness"))
            ),
            reportRationale = "사람들과 상호작용하며 표현하고 반응하는 방식와 혼자 생각을 정리하고 내면에서 의미를 구성하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_038", stage = 2, dimensionId = "intimacy",
            facetName = "상대의 내면을 이해하는 단서", primaryAxis = "SN",
            measurementFocus = "내면 이해에서 명시적 표현과 관찰 사실 또는 함축·상징적 패턴 중 주목",
            prompt = "상대의 진짜 생각이나 감정을 이해하고 싶을 때 무엇을 주로 살피나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대가 직접 말한 감정과 구체적인 경험을 확인한다", 2, setOf("explicit_feelings")),
                CoreDnaNbtiDraftOption(2, "표정과 행동 등 실제로 관찰되는 단서를 함께 본다", 1, setOf("observable_signals")),
                CoreDnaNbtiDraftOption(3, "말과 행동의 반복되는 흐름에서 마음의 변화를 추측한다", 0, setOf("behavioral_patterns")),
                CoreDnaNbtiDraftOption(4, "직접 표현되지 않은 상징이나 숨은 의미까지 생각한다", -1, setOf("implicit_meaning")),
                CoreDnaNbtiDraftOption(5, "직접 들은 내용과 비언어적·맥락적 단서를 종합한다", 0, setOf("integrated_cues"))
            ),
            reportRationale = "직접 확인되는 사실과 구체적인 경험을 우선하는 정보 처리와 맥락·패턴·잠재적 의미와 가능성을 확장하는 정보 처리의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_039", stage = 2, dimensionId = "intimacy",
            facetName = "친밀한 관계에서 솔직함의 기준", primaryAxis = "TF",
            measurementFocus = "솔직함의 우선 기준에서 정확성·일관성과 배려·가치 존중 중 중심",
            prompt = "서로에게 솔직해야 하지만 말이 상처가 될 수도 있을 때 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "불편하더라도 사실을 정확히 말하는 것이 중요하다", 2, setOf("truth_accuracy")),
                CoreDnaNbtiDraftOption(2, "문제를 분명히 전달하되 표현은 최대한 절제한다", 1, setOf("measured_honesty")),
                CoreDnaNbtiDraftOption(3, "진실성과 상대가 받아들일 수 있는 방식을 함께 고려한다", 0, setOf("balanced_truth")),
                CoreDnaNbtiDraftOption(4, "상대의 감정과 관계의 안전을 해치지 않는 표현을 찾는다", -1, setOf("empathic_delivery")),
                CoreDnaNbtiDraftOption(5, "서로에게 중요한 가치와 마음을 존중하는 방식으로 솔직해진다", -2, setOf("value_sensitive_honesty"))
            ),
            reportRationale = "논리적 일관성·효율·객관적 기준을 우선하는 판단와 사람의 감정·가치·관계적 영향을 우선하는 판단의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_040", stage = 2, dimensionId = "values",
            facetName = "원칙이 충돌할 때의 결정", primaryAxis = "JP",
            measurementFocus = "원칙 적용의 일관된 기준 확정과 상황에 따른 재해석 중 선호",
            prompt = "서로 중요한 원칙이 충돌하는 상황에서 어떤 방식으로 결론을 내리나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "먼저 적용할 원칙과 판단 순서를 정해 결론을 내린다", 2, setOf("principle_hierarchy")),
                CoreDnaNbtiDraftOption(2, "핵심 원칙을 기준으로 예외 조건을 명확히 구분한다", 1, setOf("defined_exceptions")),
                CoreDnaNbtiDraftOption(3, "상황의 맥락을 더 살핀 뒤 적용 방식을 결정한다", 0, setOf("contextual_review")),
                CoreDnaNbtiDraftOption(4, "원칙의 의미를 다시 검토하고 새로운 해석을 열어둔다", -1, setOf("reinterpretation")),
                CoreDnaNbtiDraftOption(5, "지켜야 할 핵심은 확정하되 적용은 상황에 맞게 조정한다", -2, setOf("stable_adaptation"))
            ),
            reportRationale = "계획·확정·구조를 통해 진행을 안정화하는 방식와 상황 변화에 열어두고 유연하게 조정하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_041", stage = 2, dimensionId = "values",
            facetName = "가치관을 설명하고 공유하는 방식", primaryAxis = "EI",
            measurementFocus = "가치 명료화의 대화 기반 표현과 개인적 숙고 기반 표현 중 주된 경향",
            prompt = "자신에게 중요한 가치관을 상대에게 전달할 때 어떤 방식이 편안한가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화하며 생각을 설명하는 과정에서 내 가치가 더 분명해진다", 2, setOf("dialogic_clarification")),
                CoreDnaNbtiDraftOption(2, "상대의 질문과 의견을 주고받으며 관점을 구체화한다", 1, setOf("interactive_values")),
                CoreDnaNbtiDraftOption(3, "먼저 핵심을 정리하고 대화에서 필요한 부분을 보충한다", 0, setOf("prepared_sharing")),
                CoreDnaNbtiDraftOption(4, "혼자 충분히 정리한 뒤 확신이 생겼을 때 공유한다", -1, setOf("private_conviction")),
                CoreDnaNbtiDraftOption(5, "대화와 혼자 생각하는 시간을 번갈아 활용한다", -2, setOf("alternating_reflection"))
            ),
            reportRationale = "사람들과 상호작용하며 표현하고 반응하는 방식와 혼자 생각을 정리하고 내면에서 의미를 구성하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_042", stage = 2, dimensionId = "values",
            facetName = "가치 판단에 사용하는 근거", primaryAxis = "SN",
            measurementFocus = "가치 해석에서 구체적 경험·행동과 상위 원리·의도·가능성 중 주목",
            prompt = "상대의 선택이 자신의 가치관과 다를 때 무엇을 통해 그 선택을 이해하려 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실제 선택과 그에 따른 결과를 확인한다", 2, setOf("observed_choice")),
                CoreDnaNbtiDraftOption(2, "그 사람이 처한 구체적인 조건과 경험을 살핀다", 1, setOf("situational_experience")),
                CoreDnaNbtiDraftOption(3, "선택 뒤에 있는 신념과 반복되는 기준을 추론한다", 0, setOf("underlying_beliefs")),
                CoreDnaNbtiDraftOption(4, "그 선택이 상징하는 삶의 방향과 잠재적 의미를 생각한다", -1, setOf("symbolic_direction")),
                CoreDnaNbtiDraftOption(5, "실제 행동과 그 행동을 이끄는 원리를 함께 살핀다", -2, setOf("action_and_principle"))
            ),
            reportRationale = "직접 확인되는 사실과 구체적인 경험을 우선하는 정보 처리와 맥락·패턴·잠재적 의미와 가능성을 확장하는 정보 처리의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_043", stage = 2, dimensionId = "repair",
            facetName = "관계 회복을 시작하는 계기", primaryAxis = "TF",
            measurementFocus = "회복의 출발점에서 책임·문제 해결과 정서적 인정·관계 복원 중 우선",
            prompt = "관계에 상처가 생긴 뒤 다시 가까워지려면 무엇이 가장 먼저 필요하다고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "무슨 일이 잘못됐는지 인정하고 재발 방안을 마련해야 한다", 2, setOf("accountability_repair")),
                CoreDnaNbtiDraftOption(2, "서로의 책임과 기대를 분명히 정리해야 한다", 1, setOf("expectation_clarity")),
                CoreDnaNbtiDraftOption(3, "사실 확인과 감정 회복이 함께 진행되어야 한다", 0, setOf("dual_repair")),
                CoreDnaNbtiDraftOption(4, "상처받은 마음을 충분히 이해하고 인정하는 것이 먼저다", -1, setOf("emotional_acknowledgment")),
                CoreDnaNbtiDraftOption(5, "서로의 소중함과 관계를 지키려는 의지를 확인해야 한다", -2, setOf("bond_restoration"))
            ),
            reportRationale = "논리적 일관성·효율·객관적 기준을 우선하는 판단와 사람의 감정·가치·관계적 영향을 우선하는 판단의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_044", stage = 2, dimensionId = "repair",
            facetName = "경험에서 배우고 적용하는 방식", primaryAxis = "JP",
            measurementFocus = "학습 내용을 규칙·실행 계획으로 고정하는지 지속적으로 조정하는지",
            prompt = "관계에서 같은 문제가 반복되지 않도록 배운 점을 어떻게 활용하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "배운 점을 구체적인 약속과 행동 기준으로 정리한다", 2, setOf("explicit_lessons")),
                CoreDnaNbtiDraftOption(2, "다음에 실천할 항목을 정하고 일정 기간 점검한다", 1, setOf("action_commitment")),
                CoreDnaNbtiDraftOption(3, "상황이 생길 때마다 배운 점을 떠올려 적용한다", 0, setOf("situational_recall")),
                CoreDnaNbtiDraftOption(4, "고정된 규칙보다 경험에 따라 대응 방식을 계속 바꾼다", -1, setOf("iterative_learning")),
                CoreDnaNbtiDraftOption(5, "핵심 교훈은 유지하면서 실제 상황에 맞게 적용법을 조정한다", -2, setOf("principled_adaptation"))
            ),
            reportRationale = "계획·확정·구조를 통해 진행을 안정화하는 방식와 상황 변화에 열어두고 유연하게 조정하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_045", stage = 2, dimensionId = "repair",
            facetName = "변화 과정에서 도움을 주고받는 방식", primaryAxis = "EI",
            measurementFocus = "변화 동력에서 공동 대화와 피드백 또는 개인 성찰과 독립 실천 중 선호",
            prompt = "서로 변화하려고 노력하는 과정에서 어떤 상호작용이 가장 도움이 되나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "자주 이야기를 나누며 서로의 변화를 확인하고 격려한다", 2, setOf("shared_progress")),
                CoreDnaNbtiDraftOption(2, "작은 진전을 공유하고 즉각적인 피드백을 주고받는다", 1, setOf("interactive_feedback")),
                CoreDnaNbtiDraftOption(3, "각자 실천한 뒤 정기적으로 경험을 나눈다", 0, setOf("periodic_review")),
                CoreDnaNbtiDraftOption(4, "혼자 시도하고 돌아볼 시간이 있어야 변화가 지속된다", -1, setOf("independent_practice")),
                CoreDnaNbtiDraftOption(5, "함께 점검하는 시간과 각자의 독립적인 실천이 모두 필요하다", -2, setOf("coordinated_growth"))
            ),
            reportRationale = "사람들과 상호작용하며 표현하고 반응하는 방식와 혼자 생각을 정리하고 내면에서 의미를 구성하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_046", stage = 2, dimensionId = "play",
            facetName = "함께 즐길 활동을 고르는 기준", primaryAxis = "SN",
            measurementFocus = "즐거움 선택에서 익숙하고 감각적인 경험과 새로운 개념·상상 가능성 중 주목",
            prompt = "둘이 함께 즐길 활동을 찾을 때 어떤 요소에 가장 끌리나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "직접 해봤거나 구체적으로 어떤 즐거움인지 알 수 있는 활동", 2, setOf("known_experience")),
                CoreDnaNbtiDraftOption(2, "편안한 장소와 실제 경험의 만족도가 높은 활동", 1, setOf("sensory_comfort")),
                CoreDnaNbtiDraftOption(3, "새로운 방식이나 독특한 주제가 있는 활동", 0, setOf("novel_theme")),
                CoreDnaNbtiDraftOption(4, "상상력을 자극하고 예상 밖의 경험을 열어주는 활동", -1, setOf("imaginative_possibility")),
                CoreDnaNbtiDraftOption(5, "익숙한 즐거움에 새로운 요소가 더해진 활동", -2, setOf("familiar_novel_mix"))
            ),
            reportRationale = "직접 확인되는 사실과 구체적인 경험을 우선하는 정보 처리와 맥락·패턴·잠재적 의미와 가능성을 확장하는 정보 처리의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_047", stage = 2, dimensionId = "play",
            facetName = "놀이와 여가에서의 배려 판단", primaryAxis = "TF",
            measurementFocus = "여가 선택에서 효율·기준의 공정성과 개인별 정서적 만족 중 우선",
            prompt = "함께 즐기는 활동에서 취향이 다를 때 어떻게 선택하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "시간과 비용을 고려해 가장 합리적인 활동을 고른다", 2, setOf("resource_efficiency")),
                CoreDnaNbtiDraftOption(2, "번갈아 선택하는 등 모두에게 공평한 기준을 적용한다", 1, setOf("procedural_fairness")),
                CoreDnaNbtiDraftOption(3, "각자의 선호와 현실 조건을 함께 비교해 정한다", 0, setOf("preference_comparison")),
                CoreDnaNbtiDraftOption(4, "상대가 특히 기대하는 경험을 우선해 선택한다", -1, setOf("partner_delight")),
                CoreDnaNbtiDraftOption(5, "함께 즐거울 수 있는 정서적 의미와 실질 조건을 함께 살핀다", -2, setOf("shared_satisfaction"))
            ),
            reportRationale = "논리적 일관성·효율·객관적 기준을 우선하는 판단와 사람의 감정·가치·관계적 영향을 우선하는 판단의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_rel_048", stage = 2, dimensionId = "play",
            facetName = "즐거움의 흐름을 유지하는 방식", primaryAxis = "JP",
            measurementFocus = "여가 진행에서 일정·마무리 구조와 열린 전개·즉흥적 전환 중 선호",
            prompt = "함께하는 여가 시간이 예상과 다르게 흘러갈 때 어떻게 하는 편인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "정해둔 활동과 시간을 지키며 계획대로 마무리한다", 2, setOf("scheduled_leisure")),
                CoreDnaNbtiDraftOption(2, "주요 일정은 유지하고 세부 흐름만 조정한다", 1, setOf("bounded_adjustment")),
                CoreDnaNbtiDraftOption(3, "재미있는 선택지가 생기면 기존 계획을 다시 살핀다", 0, setOf("option_reassessment")),
                CoreDnaNbtiDraftOption(4, "계획과 달라도 그 순간 끌리는 활동을 따라간다", -1, setOf("spontaneous_play")),
                CoreDnaNbtiDraftOption(5, "함께 정한 중요한 약속을 지키면서 즐거운 변화를 받아들인다", -2, setOf("committed_flexibility"))
            ),
            reportRationale = "계획·확정·구조를 통해 진행을 안정화하는 방식와 상황 변화에 열어두고 유연하게 조정하는 방식의 상대적 비중을 중심으로 해석하되, 중간 응답은 두 처리 방식의 결합 또는 상황 조절 근거로 활용한다."
        )
    )

    val deepDrafts: List<CoreDnaNbtiDraftQuestion> = listOf(
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_001", stage = 3, dimensionId = "emotion",
            facetName = "감정 억제와 표현의 내적 갈등", primaryAxis = "TF",
            measurementFocus = "감정의 정확한 전달과 관계 안정 사이에서 판단 우선순위",
            prompt = "감정을 드러내면 관계가 불편해질 수 있는 상황에서 어떤 기준으로 표현 여부를 결정하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "문제를 해결하려면 감정을 분명히 말해야 한다고 판단한다", 2, setOf("expression_clarity")),
                CoreDnaNbtiDraftOption(2, "감정과 사실을 나누어 필요한 내용만 전달한다", 1, setOf("fact_filtering")),
                CoreDnaNbtiDraftOption(3, "상대가 받아들일 수 있는 시점과 방식을 고민한다", 0, setOf("timing_sensitivity")),
                CoreDnaNbtiDraftOption(4, "관계가 안전해질 때까지 감정을 표현하지 않고 조절한다", -1, setOf("emotional_regulation")),
                CoreDnaNbtiDraftOption(5, "표현의 필요성과 관계에 미칠 영향을 함께 따져 결정한다", 0, setOf("integrated_judgment"))
            ),
            reportRationale = "감정의 정확한 전달과 관계 안정 사이에서 판단 우선순위를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_002", stage = 3, dimensionId = "emotion",
            facetName = "감정 변화의 시간적 패턴", primaryAxis = "SN",
            measurementFocus = "개별 사건의 감각적 단서와 장기적 패턴·상징적 의미",
            prompt = "특정 관계에서 감정이 반복해서 달라진다면 그 변화를 어떻게 이해하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "감정이 달라진 날의 구체적인 사건부터 비교한다", 2, setOf("episode_detail")),
                CoreDnaNbtiDraftOption(2, "상황별 반응과 당시 조건을 자세히 기록한다", 1, setOf("situational_tracking")),
                CoreDnaNbtiDraftOption(3, "시간이 지나며 반복되는 감정의 흐름을 찾는다", 0, setOf("longitudinal_pattern")),
                CoreDnaNbtiDraftOption(4, "감정 변화가 관계 전체에서 의미하는 바를 해석한다", -1, setOf("relational_meaning")),
                CoreDnaNbtiDraftOption(5, "개별 경험을 모아 장기적인 패턴과 의미를 함께 파악한다", 0, setOf("integrated_pattern"))
            ),
            reportRationale = "개별 사건의 감각적 단서와 장기적 패턴·상징적 의미를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_003", stage = 3, dimensionId = "conflict",
            facetName = "갈등에서 책임을 수용하는 방식", primaryAxis = "EI",
            measurementFocus = "책임 인정과 조정 과정에서 대화적 상호작용과 독립적 숙고의 비중",
            prompt = "내 잘못도 갈등의 원인에 포함되어 있음을 깨달았을 때 어떻게 대응하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "바로 상대에게 인정하고 함께 수습 방법을 논의한다", 2, setOf("immediate_accountability")),
                CoreDnaNbtiDraftOption(2, "상대의 반응을 들으며 책임질 부분을 구체화한다", 1, setOf("interactive_clarification")),
                CoreDnaNbtiDraftOption(3, "먼저 무엇을 잘못했는지 정리한 뒤 이야기한다", 0, setOf("self_review")),
                CoreDnaNbtiDraftOption(4, "혼자 원인과 재발 방지를 충분히 생각한 뒤 사과한다", -1, setOf("private_accountability")),
                CoreDnaNbtiDraftOption(5, "즉시 인정할 부분은 말하고 나머지는 정리해 다시 논의한다", -2, setOf("staged_dialogue"))
            ),
            reportRationale = "책임 인정과 조정 과정에서 대화적 상호작용과 독립적 숙고의 어느 쪽에 더 무게를 두는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_004", stage = 3, dimensionId = "conflict",
            facetName = "갈등 해결에서 원칙과 관계의 균형", primaryAxis = "TF",
            measurementFocus = "문제 재발 방지의 객관적 기준과 관계적 수용 가능성의 균형",
            prompt = "관계를 유지하려면 양보해야 하지만 같은 문제가 다시 생길 수 있다면 어떻게 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "재발 가능성을 낮추는 원칙과 조치를 우선한다", 2, setOf("prevention_principle")),
                CoreDnaNbtiDraftOption(2, "누구에게나 적용 가능한 기준을 세워 타협한다", 1, setOf("fair_compromise")),
                CoreDnaNbtiDraftOption(3, "문제 해결과 관계 회복이 함께 가능한 방안을 찾는다", 0, setOf("dual_outcome")),
                CoreDnaNbtiDraftOption(4, "상대가 감당하기 어려운 부분을 고려해 조정한다", -1, setOf("emotional_capacity")),
                CoreDnaNbtiDraftOption(5, "핵심 원칙을 지키면서 서로의 정서적 한계도 반영한다", -2, setOf("principled_empathy"))
            ),
            reportRationale = "문제 재발 방지의 객관적 기준과 관계적 수용 가능성의 균형를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_005", stage = 3, dimensionId = "affection",
            facetName = "인정받지 못한 감정을 정리하는 상호작용 방식", primaryAxis = "EI",
            measurementFocus = "인정 욕구가 충족되지 않았을 때 타인과의 대화·교류를 통해 감정을 정리하는지 혼자 숙고하며 정리하는지 살핀다.",
            prompt = "상대가 자신의 노력을 알아주지 않는다고 느낄 때 마음을 정리하는 데 어떤 방식이 가장 도움이 되나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "믿을 만한 사람에게 바로 이야기하며 생각을 정리한다", 2, setOf("talk_immediately")),
                CoreDnaNbtiDraftOption(2, "상대와 직접 대화하며 인정받고 싶은 부분을 설명한다", 1, setOf("direct_dialogue")),
                CoreDnaNbtiDraftOption(3, "대화와 혼자 생각하는 시간을 번갈아 활용한다", 0, setOf("mixed_processing")),
                CoreDnaNbtiDraftOption(4, "혼자 조용히 상황과 감정을 되짚어 본다", -1, setOf("private_reflection")),
                CoreDnaNbtiDraftOption(5, "글이나 생각 정리로 충분히 숙고한 뒤 필요할 때만 이야기한다", -2, setOf("solitary_processing"))
            ),
            reportRationale = "인정 욕구가 충족되지 않았을 때 대화와 상호작용을 통한 정서 처리, 독립적인 숙고를 통한 정서 처리 중 어떤 경로를 주로 사용하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_006", stage = 3, dimensionId = "affection",
            facetName = "안정 욕구와 자기 가치의 관계", primaryAxis = "EI",
            measurementFocus = "정서 안정에서 타인과의 확인·공유와 내적 자기 조절의 비중",
            prompt = "관계가 불안정해질 때 자신의 마음을 회복하는 데 어떤 과정이 도움이 되나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대와 대화해 관계의 상태를 직접 확인한다", 2, setOf("relational_confirmation")),
                CoreDnaNbtiDraftOption(2, "신뢰하는 사람에게 마음을 이야기하며 정리한다", 1, setOf("social_support")),
                CoreDnaNbtiDraftOption(3, "혼자 감정을 살피고 필요한 reassurance를 정리한다", 0, setOf("self_reflection")),
                CoreDnaNbtiDraftOption(4, "타인의 반응과 무관하게 내 기준과 일상을 회복한다", -1, setOf("self_stabilization")),
                CoreDnaNbtiDraftOption(5, "대화로 확인한 뒤 혼자 안정감을 회복하는 시간을 갖는다", 0, setOf("combined_regulation"))
            ),
            reportRationale = "정서 안정에서 타인과의 확인·공유와 내적 자기 조절의 어느 쪽에 더 무게를 두는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_007", stage = 3, dimensionId = "independence",
            facetName = "경계 침해에 대한 누적 반응", primaryAxis = "JP",
            measurementFocus = "경계 대응에서 단계·기준을 명확히 설정하는 방식과 상황별 유연 조정",
            prompt = "상대가 자신의 경계를 반복해서 넘는다면 어떤 방식으로 대응하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "침해 기준을 분명히 알리고 지켜야 할 선을 정한다", 2, setOf("explicit_limit")),
                CoreDnaNbtiDraftOption(2, "반복 횟수와 영향에 따라 단계적으로 대응한다", 1, setOf("graduated_response")),
                CoreDnaNbtiDraftOption(3, "상대의 의도와 상황을 더 확인한 뒤 대응을 정한다", 0, setOf("intent_review")),
                CoreDnaNbtiDraftOption(4, "관계와 상황에 따라 경계의 형태를 유연하게 바꾼다", -1, setOf("contextual_boundary")),
                CoreDnaNbtiDraftOption(5, "핵심 경계는 확정하고 구체적인 적용은 상황에 맞춘다", -2, setOf("stable_core"))
            ),
            reportRationale = "경계 대응에서 단계·기준을 명확히 설정하는 방식과 상황별 유연 조정를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_008", stage = 3, dimensionId = "independence",
            facetName = "자율성의 의미와 미래 가능성", primaryAxis = "SN",
            measurementFocus = "독립성의 구체적 생활 조건과 추상적 가치·가능성 중 주목",
            prompt = "자신에게 중요한 독립성을 설명할 때 무엇이 핵심이라고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "시간과 공간을 스스로 결정할 수 있는 상태가 중요하다", 2, setOf("time_space_autonomy")),
                CoreDnaNbtiDraftOption(2, "경제·생활 선택에서 실제 선택권을 갖는 것이 중요하다", 1, setOf("practical_choice")),
                CoreDnaNbtiDraftOption(3, "각자의 정체성과 성장 방향을 지키는 것이 중요하다", 0, setOf("identity_growth")),
                CoreDnaNbtiDraftOption(4, "관계 안에서도 서로의 가능성을 제한하지 않는 것이 중요하다", -1, setOf("mutual_potential")),
                CoreDnaNbtiDraftOption(5, "현실적인 선택권과 장기적인 자기 성장 가능성을 함께 본다", 0, setOf("integrated_autonomy"))
            ),
            reportRationale = "독립성의 구체적 생활 조건과 추상적 가치·가능성 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_009", stage = 3, dimensionId = "communication",
            facetName = "말하지 않은 기대를 조율하는 방식", primaryAxis = "EI",
            measurementFocus = "암묵적 기대를 상호작용에서 확인하는지 독립적으로 해석한 뒤 접근하는지",
            prompt = "상대가 말하지 않은 기대가 있다는 것을 알아차렸을 때 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "바로 질문해 상대가 기대하는 바를 확인한다", 2, setOf("direct_inquiry")),
                CoreDnaNbtiDraftOption(2, "대화를 이어가며 서로의 생각을 자연스럽게 드러낸다", 1, setOf("dialogic_discovery")),
                CoreDnaNbtiDraftOption(3, "상대의 말과 행동을 정리해 어떤 기대인지 추측한다", 0, setOf("behavioral_inference")),
                CoreDnaNbtiDraftOption(4, "혼자 가능한 의미를 충분히 생각한 뒤 확인한다", -1, setOf("private_interpretation")),
                CoreDnaNbtiDraftOption(5, "우선 짐작하되 중요한 부분은 대화로 확인한다", -2, setOf("hypothesis_confirmation"))
            ),
            reportRationale = "암묵적 기대를 상호작용에서 확인하는지 독립적으로 해석한 뒤 접근하는지를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_010", stage = 3, dimensionId = "communication",
            facetName = "복잡한 감정과 생각을 설명하는 구조", primaryAxis = "SN",
            measurementFocus = "복합 상황 설명에서 시간순 사실과 구체 사례 또는 개념·패턴·핵심 의미 중 중심",
            prompt = "서로 다른 감정과 생각이 얽힌 문제를 설명할 때 어떻게 구성하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "일어난 순서와 구체적인 사실을 차례로 설명한다", 2, setOf("chronological_detail")),
                CoreDnaNbtiDraftOption(2, "사례를 들어 무엇이 문제였는지 보여준다", 1, setOf("example_based")),
                CoreDnaNbtiDraftOption(3, "여러 사건의 공통 원인을 묶어 설명한다", 0, setOf("causal_pattern")),
                CoreDnaNbtiDraftOption(4, "핵심 개념과 관계의 구조를 먼저 설명한다", -1, setOf("conceptual_structure")),
                CoreDnaNbtiDraftOption(5, "대표 사례와 전체적인 패턴을 연결해 설명한다", -2, setOf("case_pattern_link"))
            ),
            reportRationale = "복합 상황 설명에서 시간순 사실과 구체 사례 또는 개념·패턴·핵심 의미 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_011", stage = 3, dimensionId = "trust",
            facetName = "신뢰가 손상된 뒤 회복 가능성 판단", primaryAxis = "TF",
            measurementFocus = "신뢰 회복에서 검증 가능한 책임 이행과 정서적 진정성·관계 의미 중 중심",
            prompt = "큰 약속이 지켜지지 않아 신뢰가 흔들렸을 때 회복 가능성을 무엇으로 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "잘못을 인정하고 구체적인 보완 행동을 지속하는지 본다", 2, setOf("observable_repair")),
                CoreDnaNbtiDraftOption(2, "재발 방지 약속이 현실적으로 실행되는지 확인한다", 1, setOf("reliable_followthrough")),
                CoreDnaNbtiDraftOption(3, "행동의 변화와 진심 어린 태도를 함께 살핀다", 0, setOf("behavior_intention")),
                CoreDnaNbtiDraftOption(4, "상대가 관계를 회복하려는 마음을 얼마나 보여주는지 본다", -1, setOf("relational_sincerity")),
                CoreDnaNbtiDraftOption(5, "실질적인 책임 이행과 관계를 향한 진정성을 함께 평가한다", 0, setOf("integrated_trust"))
            ),
            reportRationale = "신뢰 회복에서 검증 가능한 책임 이행과 정서적 진정성·관계 의미 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_012", stage = 3, dimensionId = "trust",
            facetName = "신뢰를 형성하는 상호작용의 선호", primaryAxis = "EI",
            measurementFocus = "신뢰가 형성되는 과정에서 직접적인 교류와 공동 경험을 통해 확신을 얻는지 독립적인 관찰과 숙고를 통해 확신을 얻는지 살핀다.",
            prompt = "누군가를 신뢰하게 되는 과정에서 어떤 방식이 가장 자연스럽나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화를 자주 나누며 서로의 생각을 확인한다", 2, setOf("frequent_dialogue")),
                CoreDnaNbtiDraftOption(2, "함께 무언가를 해보며 호흡과 반응을 확인한다", 1, setOf("shared_activity")),
                CoreDnaNbtiDraftOption(3, "함께하는 시간과 각자의 관찰을 함께 활용한다", 0, setOf("combined_interaction")),
                CoreDnaNbtiDraftOption(4, "시간을 두고 상대의 행동을 조용히 관찰한다", -1, setOf("quiet_observation")),
                CoreDnaNbtiDraftOption(5, "혼자 관계를 돌아보며 신뢰할 수 있는지 충분히 판단한다", -2, setOf("private_evaluation"))
            ),
            reportRationale = "신뢰 형성에서 대화와 공동 활동을 통한 외부 교류, 독립적인 관찰과 내적 판단 중 어떤 경로를 더 편안하게 활용하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_013", stage = 3, dimensionId = "romance",
            facetName = "새로운 경험에 대한 불확실성 수용", primaryAxis = "JP",
            measurementFocus = "불확실한 경험에서 준비·조건 설정과 탐색·현장 조정 중 선호",
            prompt = "함께 시도하려는 경험의 결과를 예측하기 어려울 때 어떻게 결정하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "위험과 준비 조건을 확인한 뒤 실행 여부를 정한다", 2, setOf("risk_assessment")),
                CoreDnaNbtiDraftOption(2, "최소한의 안전 장치와 계획을 마련하고 시작한다", 1, setOf("minimum_structure")),
                CoreDnaNbtiDraftOption(3, "큰 방향만 정하고 경험하면서 판단한다", 0, setOf("experiential_decision")),
                CoreDnaNbtiDraftOption(4, "결과를 미리 정하지 않고 가능성을 탐색하는 편을 택한다", -1, setOf("open_exploration")),
                CoreDnaNbtiDraftOption(5, "필수 조건은 확인하되 나머지는 경험 중 조정한다", -2, setOf("bounded_uncertainty"))
            ),
            reportRationale = "불확실한 경험에서 준비·조건 설정과 탐색·현장 조정 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_014", stage = 3, dimensionId = "romance",
            facetName = "경험을 통해 관계 의미를 발견하는 방식", primaryAxis = "EI",
            measurementFocus = "경험 의미화에서 공동 회상·대화와 개인적 내면화 중 주된 방식",
            prompt = "함께한 특별한 경험이 관계에 어떤 의미였는지 이해할 때 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "경험 직후 함께 이야기하며 의미를 발견한다", 2, setOf("shared_meaning")),
                CoreDnaNbtiDraftOption(2, "사진이나 기억을 나누며 서로의 느낌을 확인한다", 1, setOf("co_reminiscence")),
                CoreDnaNbtiDraftOption(3, "혼자 경험을 되짚으며 나에게 어떤 의미였는지 정리한다", 0, setOf("private_meaning")),
                CoreDnaNbtiDraftOption(4, "시간을 두고 생각한 뒤 중요한 의미를 상대와 나눈다", -1, setOf("delayed_sharing")),
                CoreDnaNbtiDraftOption(5, "함께 회상하는 과정과 개인적인 성찰이 모두 필요하다", 0, setOf("dual_meaning"))
            ),
            reportRationale = "경험 의미화에서 공동 회상·대화와 개인적 내면화 중 주된 방식를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_015", stage = 3, dimensionId = "decision",
            facetName = "가치가 충돌하는 선택의 분석", primaryAxis = "SN",
            measurementFocus = "선택 분석에서 구체적 결과와 제약 또는 장기적 파급·가능성 중 중심",
            prompt = "두 선택 모두 중요한 가치를 지키지만 결과가 다를 때 어떤 방식으로 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "각 선택의 비용과 실제 결과를 비교한다", 2, setOf("concrete_consequence")),
                CoreDnaNbtiDraftOption(2, "현재 조건에서 감당 가능한 손익을 따진다", 1, setOf("current_tradeoff")),
                CoreDnaNbtiDraftOption(3, "선택이 장기적으로 만들 변화와 파급을 생각한다", 0, setOf("long_term_impact")),
                CoreDnaNbtiDraftOption(4, "각 선택이 열어줄 새로운 삶의 가능성을 비교한다", -1, setOf("future_possibility")),
                CoreDnaNbtiDraftOption(5, "당장의 결과와 장기적 방향을 함께 검토한다", 0, setOf("integrated_horizon"))
            ),
            reportRationale = "선택 분석에서 구체적 결과와 제약 또는 장기적 파급·가능성 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_016", stage = 3, dimensionId = "decision",
            facetName = "결정한 일을 실행하고 점검하는 구조", primaryAxis = "JP",
            measurementFocus = "결정 이후 실행 단계와 점검 시점을 미리 구조화하는지 진행 과정에 맞춰 유연하게 조정하는지 살핀다.",
            prompt = "결정한 일을 실제로 실행하고 진행 상황을 점검할 때 어떤 방식이 가장 잘 맞나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실행 순서와 마감 시점을 미리 정해 그대로 진행한다", 2, setOf("fixed_schedule")),
                CoreDnaNbtiDraftOption(2, "중간 점검 시점을 정하고 계획 대비 진행을 확인한다", 1, setOf("scheduled_review")),
                CoreDnaNbtiDraftOption(3, "큰 일정만 정하고 세부 순서는 상황에 따라 조정한다", 0, setOf("flexible_milestones")),
                CoreDnaNbtiDraftOption(4, "진행하면서 필요한 일을 찾아 우선순위를 바꾼다", -1, setOf("adaptive_execution")),
                CoreDnaNbtiDraftOption(5, "세부 계획을 고정하지 않고 흐름에 맞춰 실행한다", -2, setOf("open_ended_execution"))
            ),
            reportRationale = "결정 실행에서 사전 계획과 일정·점검 구조를 선호하는지 진행 중 상황에 따라 유연하게 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_017", stage = 3, dimensionId = "social",
            facetName = "소속감과 개인성의 긴장", primaryAxis = "EI",
            measurementFocus = "집단 안에서 정체성을 표현하는 상호작용과 개인적 독립성 중 에너지·표현 방식",
            prompt = "집단에 속해 있으면서도 자신만의 관점을 지키고 싶을 때 어떻게 행동하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "토론과 활동에 참여하며 내 관점을 적극적으로 드러낸다", 2, setOf("active_participation")),
                CoreDnaNbtiDraftOption(2, "사람들과 교류하면서 차이를 자연스럽게 설명한다", 1, setOf("social_expression")),
                CoreDnaNbtiDraftOption(3, "집단의 흐름을 살핀 뒤 필요한 순간 의견을 낸다", 0, setOf("selective_contribution")),
                CoreDnaNbtiDraftOption(4, "혼자 관점을 정리하고 집단과 거리를 두며 지킨다", -1, setOf("independent_stance")),
                CoreDnaNbtiDraftOption(5, "교류에 참여하되 개인적으로 생각할 공간을 확보한다", -2, setOf("engaged_autonomy"))
            ),
            reportRationale = "집단 안에서 정체성을 표현하는 상호작용과 개인적 독립성 중 에너지·표현 방식를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_018", stage = 3, dimensionId = "social",
            facetName = "관계망의 구조와 연결 가능성", primaryAxis = "SN",
            measurementFocus = "관계망 이해에서 직접 관찰되는 역할·교류와 잠재 연결·전체 패턴 중 주목",
            prompt = "여러 관계가 얽힌 모임에서 사람들 사이의 관계를 어떻게 파악하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "누가 누구와 자주 교류하는지 실제 상호작용을 본다", 2, setOf("observed_interaction")),
                CoreDnaNbtiDraftOption(2, "각자의 역할과 대화 주제를 구체적으로 파악한다", 1, setOf("role_mapping")),
                CoreDnaNbtiDraftOption(3, "사람들 사이에 반복되는 연결 패턴을 찾는다", 0, setOf("network_pattern")),
                CoreDnaNbtiDraftOption(4, "아직 드러나지 않은 협력 가능성과 관계의 흐름을 상상한다", -1, setOf("latent_connection")),
                CoreDnaNbtiDraftOption(5, "현재 연결을 살피면서 앞으로 생길 수 있는 관계도 함께 본다", -2, setOf("network_projection"))
            ),
            reportRationale = "관계망 이해에서 직접 관찰되는 역할·교류와 잠재 연결·전체 패턴 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_019", stage = 3, dimensionId = "care",
            facetName = "배려의 한계와 자기 보호", primaryAxis = "TF",
            measurementFocus = "도움의 지속 가능성에서 객관적 한계·공정성과 상대의 정서적 필요 중 중심",
            prompt = "상대에게 도움을 주는 일이 자신의 한계를 넘어서기 시작하면 어떻게 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "내가 감당할 수 있는 범위를 명확히 정하고 알린다", 2, setOf("capacity_boundary")),
                CoreDnaNbtiDraftOption(2, "도움의 책임과 역할을 공평하게 다시 나눈다", 1, setOf("fair_responsibility")),
                CoreDnaNbtiDraftOption(3, "상대의 필요와 내 한계를 함께 고려해 대안을 찾는다", 0, setOf("sustainable_support")),
                CoreDnaNbtiDraftOption(4, "상대가 힘든 시기라면 내 부담을 감수해서라도 돕는다", -1, setOf("sacrificial_care")),
                CoreDnaNbtiDraftOption(5, "지속 가능한 지원과 상대가 느낄 정서적 영향을 함께 고려한다", 0, setOf("balanced_care"))
            ),
            reportRationale = "도움의 지속 가능성에서 객관적 한계·공정성과 상대의 정서적 필요 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_020", stage = 3, dimensionId = "care",
            facetName = "협력의 변화에 대응하는 구조", primaryAxis = "JP",
            measurementFocus = "협력 변경에서 역할·절차 재확정과 유동적 재배치 중 선호",
            prompt = "공동으로 맡은 일의 조건이 중간에 크게 바뀌면 협력을 어떻게 재구성하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "변경된 목표와 역할, 마감 기준을 다시 확정한다", 2, setOf("redefined_roles")),
                CoreDnaNbtiDraftOption(2, "핵심 책임자를 정하고 세부 업무를 재분배한다", 1, setOf("accountable_reallocation")),
                CoreDnaNbtiDraftOption(3, "각자의 상황을 확인하며 필요한 일을 조정한다", 0, setOf("situational_coordination")),
                CoreDnaNbtiDraftOption(4, "고정된 역할 없이 당장 필요한 일에 따라 움직인다", -1, setOf("fluid_collaboration")),
                CoreDnaNbtiDraftOption(5, "책임의 경계는 분명히 하되 업무 배치는 유연하게 바꾼다", -2, setOf("stable_responsibility"))
            ),
            reportRationale = "협력 변경에서 역할·절차 재확정과 유동적 재배치 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_021", stage = 3, dimensionId = "stress",
            facetName = "스트레스가 사고에 미치는 영향", primaryAxis = "SN",
            measurementFocus = "스트레스 상황의 구체 정보 집중과 추상 패턴·가능성 탐색 중 변화",
            prompt = "압박이 커질수록 문제를 이해하는 방식이 어떻게 달라지나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "당장 확인할 수 있는 사실과 해야 할 일을 좁혀 본다", 2, setOf("immediate_facts")),
                CoreDnaNbtiDraftOption(2, "세부 조건을 하나씩 확인해 불확실성을 줄인다", 1, setOf("detail_control")),
                CoreDnaNbtiDraftOption(3, "여러 원인이 어떻게 연결됐는지 전체 구조를 본다", 0, setOf("systemic_view")),
                CoreDnaNbtiDraftOption(4, "위기 속에서도 장기적인 의미와 대안을 떠올린다", -1, setOf("future_reframing")),
                CoreDnaNbtiDraftOption(5, "세부 사실을 확보하면서 전체 흐름과 대안을 함께 살핀다", 0, setOf("dual_focus"))
            ),
            reportRationale = "스트레스 상황의 구체 정보 집중과 추상 패턴·가능성 탐색 중 변화를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_022", stage = 3, dimensionId = "stress",
            facetName = "정서적 압박 속 의사결정", primaryAxis = "TF",
            measurementFocus = "피로 상황에서 객관적 기준·결과와 사람의 가치·정서 보호 중 중심",
            prompt = "감정적으로 지친 상태에서 중요한 결정을 내려야 한다면 무엇을 기준으로 삼나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "감정과 분리해 가장 타당한 기준으로 판단한다", 2, setOf("detached_criteria")),
                CoreDnaNbtiDraftOption(2, "결정의 장기적 결과와 책임을 우선 검토한다", 1, setOf("consequence_focus")),
                CoreDnaNbtiDraftOption(3, "결과와 관련된 사람들의 상태를 함께 살핀다", 0, setOf("human_context")),
                CoreDnaNbtiDraftOption(4, "당사자의 정서적 안전과 중요한 가치를 먼저 보호한다", -1, setOf("emotional_protection")),
                CoreDnaNbtiDraftOption(5, "현실적인 결과와 정서적 부담을 동시에 검토한다", 0, setOf("integrated_decision"))
            ),
            reportRationale = "피로 상황에서 객관적 기준·결과와 사람의 가치·정서 보호 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_023", stage = 3, dimensionId = "intimacy",
            facetName = "취약함을 드러낸 뒤의 자기 조절", primaryAxis = "EI",
            measurementFocus = "취약성 공유 후 안정에서 상호 대화와 개인적 회복 중 선호",
            prompt = "자신의 약한 모습이나 두려움을 드러낸 뒤 어떤 과정이 있어야 편안해지나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대와 계속 이야기하며 이해받았는지 확인한다", 2, setOf("continued_dialogue")),
                CoreDnaNbtiDraftOption(2, "상대의 반응을 주고받으며 긴장을 풀어간다", 1, setOf("reciprocal_reassurance")),
                CoreDnaNbtiDraftOption(3, "혼자 시간을 가지며 드러낸 감정을 정리한다", 0, setOf("private_recovery")),
                CoreDnaNbtiDraftOption(4, "공유한 내용을 되짚고 내적으로 안정된 뒤 일상으로 돌아간다", -1, setOf("self_integration")),
                CoreDnaNbtiDraftOption(5, "상대와 확인하는 시간과 혼자 회복하는 시간이 모두 필요하다", -2, setOf("shared_private_regulation"))
            ),
            reportRationale = "취약성 공유 후 안정에서 상호 대화와 개인적 회복 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_024", stage = 3, dimensionId = "intimacy",
            facetName = "친밀감의 깊이를 판단하는 의미", primaryAxis = "SN",
            measurementFocus = "친밀감 판단에서 반복되는 구체 행동과 내면의 공명·상징적 의미 중 주목",
            prompt = "누군가와 깊이 연결되어 있다고 느끼는 이유를 어떻게 설명하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "서로 약속을 지키고 일상을 함께 나누기 때문이다", 2, setOf("daily_reliability")),
                CoreDnaNbtiDraftOption(2, "힘든 순간에도 실제로 곁을 지켜주기 때문이다", 1, setOf("practical_presence")),
                CoreDnaNbtiDraftOption(3, "말하지 않아도 서로의 반응과 패턴을 이해하기 때문이다", 0, setOf("implicit_understanding")),
                CoreDnaNbtiDraftOption(4, "삶의 중요한 의미와 관점을 깊이 공유하기 때문이다", -1, setOf("shared_worldview")),
                CoreDnaNbtiDraftOption(5, "일상의 신뢰와 내면의 이해가 함께 존재하기 때문이다", 0, setOf("integrated_intimacy"))
            ),
            reportRationale = "친밀감 판단에서 반복되는 구체 행동과 내면의 공명·상징적 의미 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_025", stage = 3, dimensionId = "values",
            facetName = "상황에 따라 원칙을 조정하는 한계", primaryAxis = "JP",
            measurementFocus = "원칙 적용의 경계 확정과 상황별 재해석·예외 허용 중 선호",
            prompt = "원칙을 지키는 것이 현실적으로 어려운 상황에서 어디까지 조정할 수 있나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "예외를 두지 않고 원칙을 지키는 방법을 찾는다", 2, setOf("fixed_principle")),
                CoreDnaNbtiDraftOption(2, "허용 가능한 예외 조건을 미리 명확히 정한다", 1, setOf("bounded_exception")),
                CoreDnaNbtiDraftOption(3, "상황의 맥락을 확인해 적용 범위를 조정한다", 0, setOf("contextual_application")),
                CoreDnaNbtiDraftOption(4, "원칙의 근본 목적에 맞는 새로운 방식을 찾는다", -1, setOf("purpose_reinterpretation")),
                CoreDnaNbtiDraftOption(5, "핵심 가치는 유지하되 실행 방식은 상황에 따라 조정한다", -2, setOf("core_value_flexibility"))
            ),
            reportRationale = "원칙 적용의 경계 확정과 상황별 재해석·예외 허용 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_026", stage = 3, dimensionId = "values",
            facetName = "타인의 가치관과 공존하는 해석", primaryAxis = "SN",
            measurementFocus = "가치 차이 이해에서 실제 행동·생활 조건과 세계관·잠재적 공통 의미 중 중심",
            prompt = "자신과 다른 가치관을 가진 사람과 장기적으로 관계를 맺을 때 무엇을 살피나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "일상에서 서로 어떤 선택을 하는지 구체적으로 본다", 2, setOf("daily_practice")),
                CoreDnaNbtiDraftOption(2, "가치관 차이가 생활에 어떤 영향을 주는지 확인한다", 1, setOf("practical_compatibility")),
                CoreDnaNbtiDraftOption(3, "서로 다른 신념이 형성된 배경과 패턴을 이해한다", 0, setOf("belief_origins")),
                CoreDnaNbtiDraftOption(4, "차이 아래에 공존할 수 있는 더 큰 의미를 찾는다", -1, setOf("shared_meaning")),
                CoreDnaNbtiDraftOption(5, "구체적인 생활 방식과 근본 가치의 공통점을 함께 살핀다", 0, setOf("integrated_values"))
            ),
            reportRationale = "가치 차이 이해에서 실제 행동·생활 조건과 세계관·잠재적 공통 의미 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_027", stage = 3, dimensionId = "repair",
            facetName = "사과를 받아들이는 조건", primaryAxis = "TF",
            measurementFocus = "용서·회복 판단에서 검증 가능한 변화와 진정성·정서적 인정 중 중심",
            prompt = "상대가 사과했지만 행동 변화가 아직 충분히 보이지 않는다면 어떻게 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "재발 방지 행동이 실제로 확인될 때 신뢰를 회복한다", 2, setOf("behavioral_proof")),
                CoreDnaNbtiDraftOption(2, "책임을 인정하고 약속을 지키는 과정을 지켜본다", 1, setOf("accountability_consistency")),
                CoreDnaNbtiDraftOption(3, "행동 변화와 상처를 이해하는 태도를 함께 본다", 0, setOf("dual_evidence")),
                CoreDnaNbtiDraftOption(4, "내가 받은 상처를 진심으로 이해하고 인정하는지가 중요하다", -1, setOf("emotional_recognition")),
                CoreDnaNbtiDraftOption(5, "지속적인 행동 변화와 정서적 진정성이 모두 필요하다", 0, setOf("integrated_forgiveness"))
            ),
            reportRationale = "용서·회복 판단에서 검증 가능한 변화와 진정성·정서적 인정 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_028", stage = 3, dimensionId = "repair",
            facetName = "실패 경험의 재구성과 다음 행동", primaryAxis = "JP",
            measurementFocus = "재시도에서 구체 계획·점검 구조와 탐색적 실험·수정 중 선호",
            prompt = "관계에서 실패한 시도를 다시 해보려 할 때 어떤 방식으로 준비하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실패 원인을 정리하고 새 계획과 기준을 세운다", 2, setOf("failure_analysis")),
                CoreDnaNbtiDraftOption(2, "작은 목표와 점검 시점을 정해 단계적으로 시도한다", 1, setOf("incremental_plan")),
                CoreDnaNbtiDraftOption(3, "우선 다시 시도해 보고 필요한 부분을 조정한다", 0, setOf("iterative_trial")),
                CoreDnaNbtiDraftOption(4, "정해진 계획 없이 새로운 방법을 다양하게 실험한다", -1, setOf("open_experiment")),
                CoreDnaNbtiDraftOption(5, "핵심 교훈과 안전장치는 정하고 세부 실행은 열어둔다", -2, setOf("guided_flexibility"))
            ),
            reportRationale = "재시도에서 구체 계획·점검 구조와 탐색적 실험·수정 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_029", stage = 3, dimensionId = "play",
            facetName = "놀이에서 드러나는 상상과 현실 감각", primaryAxis = "SN",
            measurementFocus = "놀이의 즐거움에서 감각적 완성·실제 경험과 상상·개념적 확장 중 중심",
            prompt = "함께 무언가를 만들거나 놀이할 때 어떤 과정에서 가장 큰 즐거움을 느끼나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "손으로 만들고 결과가 눈에 보이는 과정이 즐겁다", 2, setOf("tangible_creation")),
                CoreDnaNbtiDraftOption(2, "재료와 도구를 직접 다루며 완성도를 높이는 것이 좋다", 1, setOf("sensory_mastery")),
                CoreDnaNbtiDraftOption(3, "새로운 규칙이나 조합을 떠올리는 과정이 즐겁다", 0, setOf("rule_invention")),
                CoreDnaNbtiDraftOption(4, "현실에 없는 설정과 이야기를 함께 상상하는 것이 좋다", -1, setOf("imaginative_world")),
                CoreDnaNbtiDraftOption(5, "직접 만드는 경험과 상상력을 확장하는 과정이 모두 좋다", 0, setOf("integrated_play"))
            ),
            reportRationale = "놀이의 즐거움에서 감각적 완성·실제 경험과 상상·개념적 확장 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_030", stage = 3, dimensionId = "play",
            facetName = "여가 선택에서의 가치 충돌", primaryAxis = "TF",
            measurementFocus = "여가 조정에서 효율·공정성과 정서적 만족·개인적 의미 중 우선",
            prompt = "함께 쉬는 시간이 서로 다른 방식으로 즐거워야 하는 상황이라면 어떻게 정하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "시간과 비용을 고려해 효율적인 선택을 한다", 2, setOf("efficient_choice")),
                CoreDnaNbtiDraftOption(2, "서로 번갈아 원하는 활동을 선택하는 공정한 방식을 택한다", 1, setOf("turn_taking")),
                CoreDnaNbtiDraftOption(3, "각자의 만족도와 현실 조건을 비교해 조정한다", 0, setOf("preference_balance")),
                CoreDnaNbtiDraftOption(4, "이번에는 더 간절히 원하는 사람의 바람을 우선한다", -1, setOf("emotional_priority")),
                CoreDnaNbtiDraftOption(5, "공평함과 각자에게 중요한 경험의 의미를 함께 고려한다", -2, setOf("fair_meaning"))
            ),
            reportRationale = "여가 조정에서 효율·공정성과 정서적 만족·개인적 의미 중 우선를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_031", stage = 3, dimensionId = "play",
            facetName = "즉흥적 즐거움과 공동 약속의 균형", primaryAxis = "JP",
            measurementFocus = "즉흥 제안 수용에서 기존 일정 준수와 재조정 가능성 중 선호",
            prompt = "즐거운 즉흥 제안이 이미 정한 공동 계획과 겹친다면 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "기존 계획을 우선하고 즉흥 제안은 다음으로 미룬다", 2, setOf("plan_commitment")),
                CoreDnaNbtiDraftOption(2, "중요한 약속을 지키면서 가능한 시간만 조정한다", 1, setOf("limited_adjustment")),
                CoreDnaNbtiDraftOption(3, "기존 계획의 중요도를 다시 살펴 변경 여부를 논의한다", 0, setOf("joint_reassessment")),
                CoreDnaNbtiDraftOption(4, "새로운 제안이 더 끌리면 계획을 바꾸는 편이다", -1, setOf("spontaneous_preference")),
                CoreDnaNbtiDraftOption(5, "함께 정한 약속의 의미와 새로운 즐거움을 비교해 결정한다", 0, setOf("integrated_commitment"))
            ),
            reportRationale = "즉흥 제안 수용에서 기존 일정 준수와 재조정 가능성 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_032", stage = 3, dimensionId = "emotion",
            facetName = "감정 표현의 일관성과 맥락", primaryAxis = "EI",
            measurementFocus = "대화 속 표현과 개인적 성찰을 통한 감정 명료화",
            prompt = "감정 표현이 상황마다 달라질 때 자신의 마음을 어떻게 확인하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대와 이야기하며 실제로 느끼는 감정을 확인한다", 2, setOf("dialogic_emotion")),
                CoreDnaNbtiDraftOption(2, "말하는 과정에서 감정의 차이를 발견하고 표현을 조정한다", 1, setOf("verbal_clarification")),
                CoreDnaNbtiDraftOption(3, "잠시 거리를 두고 감정의 원인을 생각한다", 0, setOf("reflective_distance")),
                CoreDnaNbtiDraftOption(4, "혼자 기록하거나 되짚으며 감정의 핵심을 찾는다", -1, setOf("private_emotion_mapping")),
                CoreDnaNbtiDraftOption(5, "대화와 혼자만의 성찰을 번갈아 활용한다", 0, setOf("dual_emotion_processing"))
            ),
            reportRationale = "대화 속 표현과 개인적 성찰을 통한 감정 명료화를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_033", stage = 3, dimensionId = "emotion",
            facetName = "감정과 신체 반응의 연결", primaryAxis = "SN",
            measurementFocus = "구체적 신체·상황 단서와 감정 패턴·상징적 의미 중 주목",
            prompt = "감정이 복잡할 때 무엇을 단서로 자신의 상태를 파악하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "몸의 긴장이나 피로처럼 직접 느껴지는 변화를 살핀다", 2, setOf("somatic_cues")),
                CoreDnaNbtiDraftOption(2, "감정이 생긴 상황과 당시 반응을 구체적으로 확인한다", 1, setOf("situational_cues")),
                CoreDnaNbtiDraftOption(3, "비슷한 감정이 나타나는 상황의 공통점을 찾는다", 0, setOf("recurring_triggers")),
                CoreDnaNbtiDraftOption(4, "감정이 내게 알리는 근본적인 욕구나 의미를 해석한다", -1, setOf("underlying_need")),
                CoreDnaNbtiDraftOption(5, "신체 감각과 반복되는 상황의 의미를 함께 살핀다", 0, setOf("integrated_awareness"))
            ),
            reportRationale = "구체적 신체·상황 단서와 감정 패턴·상징적 의미 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_034", stage = 3, dimensionId = "emotion",
            facetName = "감정적 진실과 관계적 책임", primaryAxis = "TF",
            measurementFocus = "자기 감정의 사실성·책임과 상대의 정서적 영향 고려",
            prompt = "자신의 감정이 상대에게 부담을 줄 수 있을 때 어떻게 표현하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "내 감정을 숨기지 않고 정확하게 전달한다", 2, setOf("emotional_truth")),
                CoreDnaNbtiDraftOption(2, "상대에게 책임을 전가하지 않도록 사실과 요구를 구분한다", 1, setOf("ownership_of_feeling")),
                CoreDnaNbtiDraftOption(3, "내 감정과 상대의 상황을 함께 설명한다", 0, setOf("mutual_context")),
                CoreDnaNbtiDraftOption(4, "상대가 감당할 수 있는 만큼만 조심스럽게 나눈다", -1, setOf("paced_disclosure")),
                CoreDnaNbtiDraftOption(5, "솔직함을 유지하면서 표현의 영향과 책임을 함께 고려한다", -2, setOf("responsible_honesty"))
            ),
            reportRationale = "자기 감정의 사실성·책임과 상대의 정서적 영향 고려를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_035", stage = 3, dimensionId = "emotion",
            facetName = "감정 조절의 회복 루틴", primaryAxis = "JP",
            measurementFocus = "회복 루틴의 계획·반복 구조와 유동적 조절 중 선호",
            prompt = "감정적으로 소진된 뒤 평소의 균형을 회복하려면 어떤 방식이 필요한가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "정해둔 휴식과 회복 루틴을 지킨다", 2, setOf("routine_recovery")),
                CoreDnaNbtiDraftOption(2, "필요한 회복 활동을 순서대로 진행한다", 1, setOf("sequenced_rest")),
                CoreDnaNbtiDraftOption(3, "그날의 상태를 살펴 필요한 것을 선택한다", 0, setOf("state_assessment")),
                CoreDnaNbtiDraftOption(4, "정해진 방식 없이 가장 편안한 활동을 따라간다", -1, setOf("spontaneous_rest")),
                CoreDnaNbtiDraftOption(5, "기본 루틴은 두되 상태에 맞게 세부 방식을 바꾼다", -2, setOf("adaptive_routine"))
            ),
            reportRationale = "회복 루틴의 계획·반복 구조와 유동적 조절 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_036", stage = 3, dimensionId = "conflict",
            facetName = "갈등의 핵심을 정리하는 상호작용 방식", primaryAxis = "EI",
            measurementFocus = "복잡한 갈등을 이해할 때 대화를 통해 생각을 확장하고 정리하는지 혼자 쟁점을 정리한 뒤 의견을 나누는지 살핀다.",
            prompt = "여러 문제가 한꺼번에 얽힌 갈등의 핵심을 파악할 때 어떻게 생각을 정리하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "관련된 사람들과 대화하며 쟁점을 하나씩 정리한다", 2, setOf("dialogue_mapping")),
                CoreDnaNbtiDraftOption(2, "신뢰하는 사람에게 설명하면서 핵심을 발견한다", 1, setOf("verbal_processing")),
                CoreDnaNbtiDraftOption(3, "먼저 혼자 정리한 뒤 대화로 관점을 보완한다", 0, setOf("alternating_processing")),
                CoreDnaNbtiDraftOption(4, "혼자 문제를 나누어 적고 우선순위를 정한다", -1, setOf("private_structuring")),
                CoreDnaNbtiDraftOption(5, "충분히 혼자 생각을 정리한 뒤 필요한 부분만 공유한다", -2, setOf("independent_reflection"))
            ),
            reportRationale = "복잡한 갈등을 정리하는 과정에서 대화와 상호작용을 통한 사고 전개, 독립적인 숙고를 통한 사고 정리 중 어떤 방식을 주로 사용하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_037", stage = 3, dimensionId = "conflict",
            facetName = "갈등 중 경청의 판단 기준", primaryAxis = "TF",
            measurementFocus = "논증의 정확성·반론 검토와 상대의 관점·정서 이해 중 중심",
            prompt = "상대의 주장이 납득되지 않더라도 끝까지 들어야 하는 이유는 무엇이라고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "주장의 근거를 정확히 파악해야 타당성을 판단할 수 있다", 2, setOf("argument_accuracy")),
                CoreDnaNbtiDraftOption(2, "잘못 이해한 부분이 없는지 확인하는 것이 중요하다", 1, setOf("comprehension_check")),
                CoreDnaNbtiDraftOption(3, "상대가 중요하게 여기는 이유를 이해해야 해결할 수 있다", 0, setOf("perspective_understanding")),
                CoreDnaNbtiDraftOption(4, "상대가 존중받는다고 느껴야 대화가 이어질 수 있다", -1, setOf("relational_safety")),
                CoreDnaNbtiDraftOption(5, "주장의 타당성과 상대의 관점을 모두 이해해야 한다", 0, setOf("integrated_listening"))
            ),
            reportRationale = "논증의 정확성·반론 검토와 상대의 관점·정서 이해 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_038", stage = 3, dimensionId = "conflict",
            facetName = "갈등 후 합의의 실행 구조", primaryAxis = "JP",
            measurementFocus = "합의 실행의 명확한 약속·점검과 자율적 조정 중 선호",
            prompt = "갈등을 해결하기로 합의한 뒤 실제 변화가 이어지도록 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실행 항목과 확인 시점을 구체적으로 정한다", 2, setOf("action_contract")),
                CoreDnaNbtiDraftOption(2, "각자의 책임을 나누고 진행 상황을 점검한다", 1, setOf("shared_accountability")),
                CoreDnaNbtiDraftOption(3, "핵심 약속만 정하고 실천 과정은 맡긴다", 0, setOf("core_agreement")),
                CoreDnaNbtiDraftOption(4, "상황이 달라지면 합의 내용도 자연스럽게 바꾼다", -1, setOf("fluid_agreement")),
                CoreDnaNbtiDraftOption(5, "핵심 책임과 점검 기준은 두되 방법은 조정한다", -2, setOf("bounded_review"))
            ),
            reportRationale = "합의 실행의 명확한 약속·점검과 자율적 조정 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_039", stage = 3, dimensionId = "affection",
            facetName = "애정 표현을 받아들이는 감각", primaryAxis = "EI",
            measurementFocus = "애정 수용에서 즉각적 상호작용과 개인적 내면화 중 주된 방식",
            prompt = "상대의 애정 표현을 가장 잘 느끼고 반응하는 순간은 언제인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "표현을 주고받는 대화 속에서 애정을 실감한다", 2, setOf("reciprocal_affection")),
                CoreDnaNbtiDraftOption(2, "상대의 반응을 보며 애정이 오가는 느낌을 받는다", 1, setOf("interactive_warmth")),
                CoreDnaNbtiDraftOption(3, "표현을 받은 뒤 혼자 그 의미를 되새긴다", 0, setOf("private_appreciation")),
                CoreDnaNbtiDraftOption(4, "조용히 마음에 담아두고 시간이 지나며 깊이 느낀다", -1, setOf("internalized_affection")),
                CoreDnaNbtiDraftOption(5, "함께 나누는 순간과 혼자 음미하는 시간이 모두 중요하다", 0, setOf("dual_affection"))
            ),
            reportRationale = "애정 수용에서 즉각적 상호작용과 개인적 내면화 중 주된 방식를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_040", stage = 3, dimensionId = "affection",
            facetName = "애정의 지속성을 해석하는 관점", primaryAxis = "SN",
            measurementFocus = "현재 관찰 가능한 행동 변화와 장기적 관계 패턴·내재된 의미 중 주목",
            prompt = "일상적인 애정 표현이 줄어들었을 때 관계를 어떻게 이해하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "최근 표현 빈도와 실제 행동이 어떻게 바뀌었는지 본다", 2, setOf("recent_behavior")),
                CoreDnaNbtiDraftOption(2, "일상에서 관심을 보여주는 구체적 행동을 살핀다", 1, setOf("daily_signals")),
                CoreDnaNbtiDraftOption(3, "시간이 지나며 애정 표현이 달라진 흐름을 비교한다", 0, setOf("temporal_comparison")),
                CoreDnaNbtiDraftOption(4, "표현 방식은 달라도 관계의 근본적인 마음이 유지되는지 생각한다", -1, setOf("underlying_bond")),
                CoreDnaNbtiDraftOption(5, "현재 행동과 장기적인 관계의 흐름을 함께 확인한다", 0, setOf("integrated_affection_cues"))
            ),
            reportRationale = "현재 관찰 가능한 행동 변화와 장기적 관계 패턴·내재된 의미 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_041", stage = 3, dimensionId = "affection",
            facetName = "애정과 공정성의 균형", primaryAxis = "TF",
            measurementFocus = "상호성의 공정한 기준과 개인별 정서적 필요 중 우선",
            prompt = "서로 애정을 표현하는 방식과 양이 다를 때 무엇을 기준으로 조율하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "서로 주고받는 노력의 균형을 확인한다", 2, setOf("reciprocity_balance")),
                CoreDnaNbtiDraftOption(2, "각자 기대하는 표현 수준을 공평하게 조정한다", 1, setOf("fair_expectation")),
                CoreDnaNbtiDraftOption(3, "표현의 양보다 각자가 느끼는 만족을 함께 살핀다", 0, setOf("satisfaction_focus")),
                CoreDnaNbtiDraftOption(4, "상대가 사랑받는다고 느끼는 방식을 우선 존중한다", -1, setOf("emotional_need")),
                CoreDnaNbtiDraftOption(5, "상호성의 균형과 개인의 정서적 필요를 함께 고려한다", 0, setOf("integrated_reciprocity"))
            ),
            reportRationale = "상호성의 공정한 기준과 개인별 정서적 필요 중 우선를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_042", stage = 3, dimensionId = "affection",
            facetName = "관계 안정감을 위한 연락과 만남의 리듬", primaryAxis = "JP",
            measurementFocus = "관계의 안정감을 위해 연락·만남의 주기와 약속을 정해두는지 상황과 필요에 따라 조정하는지 살핀다.",
            prompt = "관계의 안정감을 유지하기 위해 연락이나 만남의 리듬을 어떻게 만드는 편인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "서로 편안한 연락·만남의 주기를 구체적으로 정한다", 2, setOf("fixed_rhythm")),
                CoreDnaNbtiDraftOption(2, "정기적인 시간을 확보하고 가능한 한 지키려 한다", 1, setOf("regular_commitment")),
                CoreDnaNbtiDraftOption(3, "기본적인 리듬을 두되 일정과 필요에 따라 바꾼다", 0, setOf("adjustable_rhythm")),
                CoreDnaNbtiDraftOption(4, "그때그때 서로의 상황과 마음에 맞춰 정한다", -1, setOf("situational_contact")),
                CoreDnaNbtiDraftOption(5, "정해진 빈도보다 자연스럽게 연락하고 만나는 흐름을 중시한다", -2, setOf("spontaneous_rhythm"))
            ),
            reportRationale = "관계의 안정감을 만드는 과정에서 연락과 만남의 주기를 계획하고 유지하는지 상황과 관계의 흐름에 따라 유연하게 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_043", stage = 3, dimensionId = "independence",
            facetName = "개인 시간의 필요를 알아차리는 방식", primaryAxis = "EI",
            measurementFocus = "자기 상태를 상호작용 중 확인하는지 개인적으로 인식한 뒤 알리는지",
            prompt = "혼자만의 시간이 필요해지는 순간을 어떻게 알아차리고 상대에게 알리나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화나 활동 중 피로를 느끼면 바로 말한다", 2, setOf("interactive_self_check")),
                CoreDnaNbtiDraftOption(2, "상대와 상태를 나누며 필요한 시간을 조율한다", 1, setOf("shared_boundary")),
                CoreDnaNbtiDraftOption(3, "혼자 상태를 파악한 뒤 필요한 시간을 설명한다", 0, setOf("private_need_awareness")),
                CoreDnaNbtiDraftOption(4, "충분히 생각한 뒤 구체적인 이유와 범위를 전달한다", -1, setOf("considered_request")),
                CoreDnaNbtiDraftOption(5, "상황에 따라 즉시 말하거나 혼자 정리한 뒤 공유한다", -2, setOf("adaptive_boundary_expression"))
            ),
            reportRationale = "자기 상태를 상호작용 중 확인하는지 개인적으로 인식한 뒤 알리는지를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_044", stage = 3, dimensionId = "independence",
            facetName = "경계의 맥락적 의미", primaryAxis = "SN",
            measurementFocus = "행동의 구체 조건과 관계 맥락·의도·패턴 중 주목",
            prompt = "같은 행동도 상황에 따라 경계 침해로 느껴질 수 있다면 무엇을 살피나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "어떤 행동이 실제로 있었는지 구체적으로 확인한다", 2, setOf("behavior_detail")),
                CoreDnaNbtiDraftOption(2, "시점과 장소, 사전에 합의한 내용을 살핀다", 1, setOf("situational_boundary")),
                CoreDnaNbtiDraftOption(3, "비슷한 행동이 반복되는 맥락을 파악한다", 0, setOf("repeated_context")),
                CoreDnaNbtiDraftOption(4, "그 행동이 관계에서 어떤 의미와 의도를 가질지 생각한다", -1, setOf("relational_intent")),
                CoreDnaNbtiDraftOption(5, "구체적 행동과 반복 맥락, 관계의 의미를 함께 본다", 0, setOf("integrated_boundary"))
            ),
            reportRationale = "행동의 구체 조건과 관계 맥락·의도·패턴 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_045", stage = 3, dimensionId = "independence",
            facetName = "독립적 선택과 상호 책임", primaryAxis = "TF",
            measurementFocus = "개인 선택권과 객관적 책임 또는 관계적 배려의 우선 기준",
            prompt = "자신의 선택이 상대에게 영향을 줄 때 어디까지 조정해야 한다고 보나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "내 선택의 책임을 지되 상대의 선택권도 침해하지 않는다", 2, setOf("personal_responsibility")),
                CoreDnaNbtiDraftOption(2, "서로에게 적용할 수 있는 공정한 기준을 정한다", 1, setOf("mutual_fairness")),
                CoreDnaNbtiDraftOption(3, "개인의 자유와 상대가 받는 영향을 함께 비교한다", 0, setOf("impact_assessment")),
                CoreDnaNbtiDraftOption(4, "관계에 큰 부담을 주는 선택은 상대의 마음을 우선 고려한다", -1, setOf("relational_priority")),
                CoreDnaNbtiDraftOption(5, "자율성을 보장하면서 상호 책임과 정서적 영향을 함께 고려한다", -2, setOf("autonomy_with_care"))
            ),
            reportRationale = "개인 선택권과 객관적 책임 또는 관계적 배려의 우선 기준를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_046", stage = 3, dimensionId = "independence",
            facetName = "공동 결정에서 자율성 보장", primaryAxis = "JP",
            measurementFocus = "공동 계획의 고정된 역할·기준과 개인별 선택 여지의 조정",
            prompt = "둘이 함께 정한 계획 안에서 각자의 선택권을 어떻게 보장하는 것이 좋나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "공동 목표와 각자의 역할을 미리 정한다", 2, setOf("shared_structure")),
                CoreDnaNbtiDraftOption(2, "필수 합의 사항과 개인 재량 범위를 구분한다", 1, setOf("defined_discretion")),
                CoreDnaNbtiDraftOption(3, "진행 중 각자의 선택권을 다시 조정한다", 0, setOf("ongoing_negotiation")),
                CoreDnaNbtiDraftOption(4, "역할을 고정하지 않고 각자 원하는 방식으로 참여한다", -1, setOf("open_participation")),
                CoreDnaNbtiDraftOption(5, "공동 기준은 정하되 실행의 선택권을 넓게 둔다", -2, setOf("structured_autonomy"))
            ),
            reportRationale = "공동 계획의 고정된 역할·기준과 개인별 선택 여지의 조정를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_047", stage = 3, dimensionId = "communication",
            facetName = "대화의 속도와 이해의 깊이", primaryAxis = "EI",
            measurementFocus = "대화 중 생각을 확장하는 방식과 숙고 후 표현하는 방식",
            prompt = "중요한 주제를 대화할 때 어떤 속도로 이야기를 이어가는 것이 편안한가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "생각나는 내용을 주고받으며 대화 속에서 깊어진다", 2, setOf("rapid_exchange")),
                CoreDnaNbtiDraftOption(2, "질문과 반응이 이어질수록 더 많은 생각을 표현한다", 1, setOf("interactive_depth")),
                CoreDnaNbtiDraftOption(3, "잠시 생각할 시간을 두고 한 가지씩 이야기한다", 0, setOf("paced_reflection")),
                CoreDnaNbtiDraftOption(4, "충분히 정리된 뒤 길고 깊은 대화를 나누는 편이다", -1, setOf("prepared_depth")),
                CoreDnaNbtiDraftOption(5, "대화와 숙고를 오가며 속도를 조절한다", -2, setOf("alternating_pace"))
            ),
            reportRationale = "대화 중 생각을 확장하는 방식과 숙고 후 표현하는 방식를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_048", stage = 3, dimensionId = "communication",
            facetName = "비유와 구체 사례의 사용", primaryAxis = "SN",
            measurementFocus = "설명 방식에서 실제 사례·세부 정보와 비유·개념적 연결 중 선호",
            prompt = "복잡한 관계 문제를 상대에게 이해시키려 할 때 어떤 설명을 주로 사용하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실제로 있었던 상황을 구체적으로 설명한다", 2, setOf("concrete_example")),
                CoreDnaNbtiDraftOption(2, "행동과 결과를 예로 들어 차근차근 전달한다", 1, setOf("stepwise_detail")),
                CoreDnaNbtiDraftOption(3, "비슷한 사례나 패턴을 연결해 설명한다", 0, setOf("analogical_pattern")),
                CoreDnaNbtiDraftOption(4, "비유나 큰 개념을 사용해 핵심 의미를 전달한다", -1, setOf("conceptual_metaphor")),
                CoreDnaNbtiDraftOption(5, "구체 사례를 제시한 뒤 비유나 전체 맥락으로 확장한다", -2, setOf("example_to_abstraction"))
            ),
            reportRationale = "설명 방식에서 실제 사례·세부 정보와 비유·개념적 연결 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_049", stage = 3, dimensionId = "communication",
            facetName = "오해를 바로잡는 판단", primaryAxis = "TF",
            measurementFocus = "오해 수정에서 의미의 정확성과 상대의 체감·관계적 수용 중 중심",
            prompt = "상대가 자신의 말을 다르게 이해했을 때 무엇을 우선하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "내가 전달하려던 의미를 정확하게 다시 설명한다", 2, setOf("intent_accuracy")),
                CoreDnaNbtiDraftOption(2, "어떤 부분에서 해석이 달라졌는지 논리적으로 확인한다", 1, setOf("interpretation_gap")),
                CoreDnaNbtiDraftOption(3, "상대가 그렇게 받아들인 이유를 먼저 이해한다", 0, setOf("receiver_perspective")),
                CoreDnaNbtiDraftOption(4, "상대의 감정을 안정시킨 뒤 오해를 풀어간다", -1, setOf("emotional_repair")),
                CoreDnaNbtiDraftOption(5, "원래 의도와 상대가 받은 영향을 함께 확인한다", 0, setOf("dual_validation"))
            ),
            reportRationale = "오해 수정에서 의미의 정확성과 상대의 체감·관계적 수용 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_050", stage = 3, dimensionId = "communication",
            facetName = "대화 주제의 개방성과 마무리", primaryAxis = "JP",
            measurementFocus = "대화의 결론·합의 확정과 탐색적 열린 종료 중 선호",
            prompt = "중요한 대화를 시작했을 때 어느 정도까지 결론을 내야 편안한가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "핵심 쟁점과 다음 행동까지 정리하고 마무리한다", 2, setOf("closure_preference")),
                CoreDnaNbtiDraftOption(2, "잠정 결론과 후속 논의 시점을 정한다", 1, setOf("provisional_agreement")),
                CoreDnaNbtiDraftOption(3, "충분히 이해했다면 결론을 미루고 대화를 마칠 수 있다", 0, setOf("open_followup")),
                CoreDnaNbtiDraftOption(4, "새로운 생각이 이어질 수 있도록 결론을 열어둔다", -1, setOf("exploratory_dialogue")),
                CoreDnaNbtiDraftOption(5, "필요한 합의는 정하되 더 탐색할 주제는 남겨둔다", -2, setOf("selective_closure"))
            ),
            reportRationale = "대화의 결론·합의 확정과 탐색적 열린 종료 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_051", stage = 3, dimensionId = "trust",
            facetName = "충돌하는 약속의 우선순위와 재조정 방식", primaryAxis = "JP",
            measurementFocus = "여러 약속이 충돌할 때 우선순위와 변경 절차를 명확히 정하는지 상황과 관계의 필요에 따라 유연하게 재조정하는지 살핀다.",
            prompt = "서로에게 한 약속 두 가지를 동시에 지키기 어려워졌다면 어떻게 조정하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "약속의 중요도와 기한을 비교해 우선순위를 정한다", 2, setOf("priority_order")),
                CoreDnaNbtiDraftOption(2, "영향을 받는 사람에게 알리고 대체 일정을 제안한다", 1, setOf("formal_reschedule")),
                CoreDnaNbtiDraftOption(3, "핵심 약속을 지키면서 나머지 일정을 조정한다", 0, setOf("core_commitment")),
                CoreDnaNbtiDraftOption(4, "상황과 당사자들의 필요를 확인하며 해결책을 바꾼다", -1, setOf("adaptive_negotiation")),
                CoreDnaNbtiDraftOption(5, "정해진 순서보다 그때 가장 필요한 일부터 처리한다", -2, setOf("situational_priority"))
            ),
            reportRationale = "약속이 충돌할 때 우선순위와 변경 절차를 구조화하는지 상황에 따라 실행 순서와 약속을 유연하게 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_052", stage = 3, dimensionId = "trust",
            facetName = "신뢰의 불확실성을 다루는 정보", primaryAxis = "SN",
            measurementFocus = "초기 신뢰에서 관찰 가능한 증거 축적과 잠재 패턴·가능성 추론 중 중심",
            prompt = "상대의 행동을 아직 충분히 알 수 없을 때 신뢰를 어떻게 형성하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "작은 약속을 실제로 지키는지 확인하며 판단한다", 2, setOf("small_evidence")),
                CoreDnaNbtiDraftOption(2, "시간을 두고 여러 상황에서의 행동을 살핀다", 1, setOf("cross_situational_observation")),
                CoreDnaNbtiDraftOption(3, "행동의 공통된 방향과 일관성을 추론한다", 0, setOf("consistency_inference")),
                CoreDnaNbtiDraftOption(4, "상대의 가치와 의도를 이해해 앞으로의 가능성을 판단한다", -1, setOf("intention_projection")),
                CoreDnaNbtiDraftOption(5, "실제 행동을 관찰하면서 의도와 장기 패턴도 함께 고려한다", 0, setOf("integrated_trust_building"))
            ),
            reportRationale = "초기 신뢰에서 관찰 가능한 증거 축적과 잠재 패턴·가능성 추론 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_053", stage = 3, dimensionId = "trust",
            facetName = "신뢰가 쌓이는 상호작용 방식", primaryAxis = "EI",
            measurementFocus = "신뢰 형성의 대화·공유 기반과 독립적 행동·시간 기반 중 주된 경향",
            prompt = "서로 신뢰를 쌓아가는 과정에서 어떤 상호작용이 가장 중요하다고 느끼나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "자주 대화하며 서로의 생각을 확인하는 과정이 중요하다", 2, setOf("ongoing_dialogue")),
                CoreDnaNbtiDraftOption(2, "경험을 공유하고 반응을 주고받으며 가까워진다", 1, setOf("shared_experience")),
                CoreDnaNbtiDraftOption(3, "각자 맡은 일을 꾸준히 해내는 모습을 보는 것이 중요하다", 0, setOf("independent_reliability")),
                CoreDnaNbtiDraftOption(4, "말보다 시간을 두고 행동을 지켜보며 신뢰가 생긴다", -1, setOf("time_based_trust")),
                CoreDnaNbtiDraftOption(5, "대화로 확인하는 과정과 지속적인 행동이 모두 중요하다", 0, setOf("dual_trust_process"))
            ),
            reportRationale = "신뢰 형성의 대화·공유 기반과 독립적 행동·시간 기반 중 주된 경향를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_054", stage = 3, dimensionId = "romance",
            facetName = "익숙함과 새로움의 전환 기준", primaryAxis = "JP",
            measurementFocus = "경험 변화에서 사전 설계와 자연스러운 탐색 중 선호",
            prompt = "함께하는 경험이 익숙해져 새로움을 더하고 싶을 때 어떻게 바꾸나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "새로운 활동을 정하고 구체적으로 계획한다", 2, setOf("planned_novelty")),
                CoreDnaNbtiDraftOption(2, "기존 활동에 새 요소를 하나씩 추가한다", 1, setOf("incremental_change")),
                CoreDnaNbtiDraftOption(3, "흥미로운 기회가 생기면 그때 시도한다", 0, setOf("opportunity_trial")),
                CoreDnaNbtiDraftOption(4, "정해진 변화 없이 자연스럽게 새로운 것을 발견한다", -1, setOf("organic_discovery")),
                CoreDnaNbtiDraftOption(5, "기본적인 취향은 유지하면서 기회에 따라 변화를 준다", -2, setOf("stable_exploration"))
            ),
            reportRationale = "경험 변화에서 사전 설계와 자연스러운 탐색 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_055", stage = 3, dimensionId = "romance",
            facetName = "공동 경험의 의미를 나누는 방식", primaryAxis = "EI",
            measurementFocus = "함께한 도전적 경험의 의미를 타인과 이야기하며 정리하는지 혼자 되돌아보며 정리하는지 살핀다.",
            prompt = "함께 도전적인 경험을 한 뒤 그 경험의 의미를 어떻게 정리하는 편인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "함께한 사람들과 바로 이야기를 나누며 여운을 이어간다", 2, setOf("immediate_sharing")),
                CoreDnaNbtiDraftOption(2, "주변 사람들에게 경험을 들려주며 생각을 확장한다", 1, setOf("social_reflection")),
                CoreDnaNbtiDraftOption(3, "함께 나누는 시간과 혼자 돌아보는 시간을 모두 갖는다", 0, setOf("shared_private_reflection")),
                CoreDnaNbtiDraftOption(4, "혼자 조용히 경험을 되짚으며 의미를 찾는다", -1, setOf("solitary_reflection")),
                CoreDnaNbtiDraftOption(5, "기록하거나 생각을 정리한 뒤 나중에 필요한 사람과 나눈다", -2, setOf("delayed_sharing"))
            ),
            reportRationale = "공동 경험의 의미를 형성할 때 대화와 사회적 공유를 통해 정리하는지 독립적인 회고를 통해 정리하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_056", stage = 3, dimensionId = "romance",
            facetName = "경험 선택의 관계적 판단", primaryAxis = "TF",
            measurementFocus = "도전 선택에서 효용·위험 평가와 개인의 정서·가치 고려 중 중심",
            prompt = "새로운 도전을 함께할 때 한 사람에게 부담이 클 수 있다면 어떻게 결정하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "기대 효과와 부담을 비교해 합리적으로 결정한다", 2, setOf("benefit_risk")),
                CoreDnaNbtiDraftOption(2, "위험을 줄일 수 있는 조건을 마련한 뒤 선택한다", 1, setOf("risk_mitigation")),
                CoreDnaNbtiDraftOption(3, "각자의 기대와 불안을 함께 고려해 조정한다", 0, setOf("shared_expectation")),
                CoreDnaNbtiDraftOption(4, "상대가 불편하다면 도전을 미루거나 다른 경험을 택한다", -1, setOf("emotional_limit")),
                CoreDnaNbtiDraftOption(5, "도전의 가치와 각자의 감당 가능성을 함께 판단한다", 0, setOf("integrated_consent"))
            ),
            reportRationale = "도전 선택에서 효용·위험 평가와 개인의 정서·가치 고려 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_057", stage = 3, dimensionId = "decision",
            facetName = "결정 전 탐색 범위", primaryAxis = "EI",
            measurementFocus = "의견 탐색을 통한 사고 활성화와 개인 판단을 위한 내적 숙고 중 비중",
            prompt = "중요한 선택을 앞두고 다른 사람의 의견을 구하는 과정은 어떤 역할을 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "여러 사람과 이야기하며 선택 기준이 만들어진다", 2, setOf("social_brainstorming")),
                CoreDnaNbtiDraftOption(2, "의견을 주고받으며 생각하지 못한 대안을 발견한다", 1, setOf("interactive_options")),
                CoreDnaNbtiDraftOption(3, "먼저 혼자 선택지를 정리한 뒤 의견을 구한다", 0, setOf("prior_analysis")),
                CoreDnaNbtiDraftOption(4, "내 판단을 충분히 세운 후 필요한 확인만 요청한다", -1, setOf("independent_judgment")),
                CoreDnaNbtiDraftOption(5, "개인적으로 검토하고 대화로 관점을 확장하는 과정이 모두 필요하다", 0, setOf("dual_decision_process"))
            ),
            reportRationale = "의견 탐색을 통한 사고 활성화와 개인 판단을 위한 내적 숙고 중 어느 쪽에 더 무게를 두는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_058", stage = 3, dimensionId = "decision",
            facetName = "중요한 선택의 정보를 정리하는 방식", primaryAxis = "EI",
            measurementFocus = "중요한 선택에 필요한 정보를 타인과 대화하며 정리하는지 독립적으로 검토한 뒤 공유하는지 살핀다.",
            prompt = "중요한 선택을 앞두고 여러 정보를 정리할 때 어떤 방식이 가장 잘 맞나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "여러 사람과 의견을 주고받으며 생각을 발전시킨다", 2, setOf("collaborative_discussion")),
                CoreDnaNbtiDraftOption(2, "전문가나 신뢰하는 사람에게 질문하며 관점을 넓힌다", 1, setOf("consultative_search")),
                CoreDnaNbtiDraftOption(3, "혼자 검토한 뒤 다른 사람의 의견으로 보완한다", 0, setOf("independent_then_social")),
                CoreDnaNbtiDraftOption(4, "자료를 혼자 충분히 읽고 비교한 뒤 결론을 정리한다", -1, setOf("private_analysis")),
                CoreDnaNbtiDraftOption(5, "혼자 판단할 수 있을 만큼 정리된 뒤에만 의견을 나눈다", -2, setOf("delayed_consultation"))
            ),
            reportRationale = "의사결정 정보를 처리할 때 사회적 교류와 대화를 통해 사고를 발전시키는지 독립적인 검토와 숙고를 거쳐 결론을 만드는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_059", stage = 3, dimensionId = "decision",
            facetName = "불완전한 정보에서의 선택", primaryAxis = "JP",
            measurementFocus = "불확실한 결정에서 마감·충분조건 설정과 열린 탐색·수정 가능성 중 선호",
            prompt = "모든 정보를 얻기 어려운 상황에서 결정을 내려야 한다면 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "필요한 정보의 기준을 정하고 충족되면 결정한다", 2, setOf("sufficiency_threshold")),
                CoreDnaNbtiDraftOption(2, "결정 시한을 정해 그 안에서 비교를 마친다", 1, setOf("decision_deadline")),
                CoreDnaNbtiDraftOption(3, "추가 정보가 들어올 가능성을 고려해 결정을 유보한다", 0, setOf("deferred_choice")),
                CoreDnaNbtiDraftOption(4, "우선 잠정적으로 선택하고 상황에 따라 바꾼다", -1, setOf("provisional_action")),
                CoreDnaNbtiDraftOption(5, "최소한의 결정 기준은 정하되 수정 여지를 남긴다", -2, setOf("revisable_commitment"))
            ),
            reportRationale = "불확실한 결정에서 마감·충분조건 설정과 열린 탐색·수정 가능성 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_060", stage = 3, dimensionId = "social",
            facetName = "사회적 역할과 에너지 분배", primaryAxis = "EI",
            measurementFocus = "사회적 역할 수행에서 상호작용 주도와 선택적 참여·관찰 중 주된 경향",
            prompt = "여러 사람과 함께하는 활동에서 자신에게 맞는 참여 방식은 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "사람들을 연결하고 대화나 활동을 주도하는 편이다", 2, setOf("social_leadership")),
                CoreDnaNbtiDraftOption(2, "필요한 역할을 맡아 여러 사람과 활발히 교류한다", 1, setOf("active_role")),
                CoreDnaNbtiDraftOption(3, "상황에 맞는 역할을 맡되 혼자 집중할 시간도 둔다", 0, setOf("balanced_participation")),
                CoreDnaNbtiDraftOption(4, "관찰하거나 소수와 교류하는 역할이 편안하다", -1, setOf("observational_role")),
                CoreDnaNbtiDraftOption(5, "필요할 때 적극 참여하고 나머지는 독립적으로 움직인다", -2, setOf("selective_engagement"))
            ),
            reportRationale = "사회적 역할 수행에서 상호작용 주도와 선택적 참여·관찰 중 주된 경향를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_061", stage = 3, dimensionId = "social",
            facetName = "집단 내 분위기의 해석", primaryAxis = "SN",
            measurementFocus = "집단 분위기에서 직접 관찰 단서와 관계 패턴·잠재 흐름 중 주목",
            prompt = "모임에서 말로 드러나지 않는 분위기 변화를 어떻게 알아차리나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화량이나 표정처럼 눈에 보이는 변화를 살핀다", 2, setOf("visible_mood")),
                CoreDnaNbtiDraftOption(2, "누가 말하고 누가 조용해졌는지 구체적으로 본다", 1, setOf("participation_cues")),
                CoreDnaNbtiDraftOption(3, "사람들 사이의 긴장이나 편안함이 반복되는 패턴을 느낀다", 0, setOf("recurring_dynamics")),
                CoreDnaNbtiDraftOption(4, "집단 전체의 숨은 역학과 앞으로의 흐름을 직관적으로 파악한다", -1, setOf("latent_group_field")),
                CoreDnaNbtiDraftOption(5, "눈에 보이는 단서와 관계의 전체 흐름을 함께 읽는다", 0, setOf("integrated_group_reading"))
            ),
            reportRationale = "집단 분위기에서 직접 관찰 단서와 관계 패턴·잠재 흐름 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_062", stage = 3, dimensionId = "social",
            facetName = "관계망 유지의 공정성과 배려", primaryAxis = "TF",
            measurementFocus = "관계 자원 배분에서 일관된 기준과 개인별 정서적 필요 중 중심",
            prompt = "여러 관계를 유지하는 데 시간과 관심이 부족할 때 어떻게 우선순위를 정하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "약속과 책임의 중요도에 따라 시간을 배분한다", 2, setOf("responsibility_priority")),
                CoreDnaNbtiDraftOption(2, "관계마다 공평하게 연락과 만남의 기회를 마련한다", 1, setOf("equal_attention")),
                CoreDnaNbtiDraftOption(3, "각 관계의 현재 상황과 필요를 함께 고려한다", 0, setOf("contextual_needs")),
                CoreDnaNbtiDraftOption(4, "지금 가장 힘들거나 나를 필요로 하는 사람에게 집중한다", -1, setOf("urgent_empathy")),
                CoreDnaNbtiDraftOption(5, "책임의 균형과 각 사람의 정서적 필요를 함께 고려한다", 0, setOf("balanced_allocation"))
            ),
            reportRationale = "관계 자원 배분에서 일관된 기준과 개인별 정서적 필요 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_063", stage = 3, dimensionId = "future",
            facetName = "장기적인 사회적 관계와 약속을 유지하는 방식", primaryAxis = "JP",
            measurementFocus = "장기적으로 유지하고 싶은 관계와 사회적 약속을 일정·우선순위로 관리하는지 관계의 흐름에 따라 조정하는지 살핀다.",
            prompt = "오랫동안 이어가고 싶은 관계와 모임이 많아질 때 어떻게 유지하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "정기적인 만남과 연락 일정을 미리 확보한다", 2, setOf("scheduled_contact")),
                CoreDnaNbtiDraftOption(2, "중요한 관계와 약속의 우선순위를 정해 관리한다", 1, setOf("priority_management")),
                CoreDnaNbtiDraftOption(3, "기본적인 리듬을 두고 상황에 따라 조정한다", 0, setOf("flexible_rhythm")),
                CoreDnaNbtiDraftOption(4, "그때그때 관계의 필요와 여건에 맞춰 연락한다", -1, setOf("situational_contact")),
                CoreDnaNbtiDraftOption(5, "일정 관리보다 자연스럽게 이어지는 관계를 중시한다", -2, setOf("organic_connection"))
            ),
            reportRationale = "장기적인 사회적 관계를 유지할 때 정기적인 약속과 우선순위를 구조화하는지 관계의 흐름과 상황에 따라 유연하게 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_064", stage = 3, dimensionId = "care",
            facetName = "상대의 필요를 확인하는 상호작용 방식", primaryAxis = "EI",
            measurementFocus = "도움이 필요한 사람의 상태를 직접 대화하고 확인하는지 관찰과 독립적인 판단을 먼저 하는지 살핀다.",
            prompt = "상대가 도움을 요청하지 않았지만 어려워 보일 때 어떻게 필요를 확인하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "먼저 다가가 말을 걸고 무엇이 필요한지 묻는다", 2, setOf("direct_checkin")),
                CoreDnaNbtiDraftOption(2, "대화를 이어가며 상대가 편하게 도움을 요청하도록 한다", 1, setOf("supportive_conversation")),
                CoreDnaNbtiDraftOption(3, "상대의 반응을 살피면서 대화와 관찰을 함께 한다", 0, setOf("combined_checkin")),
                CoreDnaNbtiDraftOption(4, "상대가 먼저 말할 수 있도록 거리를 두고 관찰한다", -1, setOf("respectful_observation")),
                CoreDnaNbtiDraftOption(5, "혼자 상황을 충분히 살핀 뒤 개입이 필요한지 판단한다", -2, setOf("independent_assessment"))
            ),
            reportRationale = "타인의 필요를 파악할 때 직접적인 대화와 상호작용을 통해 확인하는지 독립적인 관찰과 숙고를 먼저 활용하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_065", stage = 3, dimensionId = "care",
            facetName = "도움 제공의 방식과 책임", primaryAxis = "TF",
            measurementFocus = "지원 판단에서 효과·현실성 기준과 상대의 자율성·정서적 수용 중 중심",
            prompt = "상대가 원하는 도움과 실제로 필요한 도움이 다르다고 느낄 때 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실질적으로 문제를 해결할 수 있는 도움을 제안한다", 2, setOf("effective_support")),
                CoreDnaNbtiDraftOption(2, "효과와 지속 가능성을 따져 현실적인 대안을 제시한다", 1, setOf("sustainable_solution")),
                CoreDnaNbtiDraftOption(3, "필요한 도움과 상대가 받아들일 수 있는 방식을 함께 찾는다", 0, setOf("collaborative_support")),
                CoreDnaNbtiDraftOption(4, "상대가 원하는 방식을 존중하고 선택권을 맡긴다", -1, setOf("recipient_autonomy")),
                CoreDnaNbtiDraftOption(5, "도움의 효과와 상대의 자율성 및 감정적 수용을 함께 고려한다", 0, setOf("integrated_help"))
            ),
            reportRationale = "지원 판단에서 효과·현실성 기준과 상대의 자율성·정서적 수용 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_066", stage = 3, dimensionId = "care",
            facetName = "협력에서의 자발성과 계획", primaryAxis = "EI",
            measurementFocus = "협력 주도에서 집단 상호작용의 활성화와 개인 판단 후 기여 중 비중",
            prompt = "공동체나 관계를 위해 누군가 먼저 나서야 할 때 어떻게 참여하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "필요한 일을 발견하면 사람들을 모아 바로 시작한다", 2, setOf("collective_initiative")),
                CoreDnaNbtiDraftOption(2, "함께할 사람과 이야기하며 역할을 만들어 간다", 1, setOf("shared_mobilization")),
                CoreDnaNbtiDraftOption(3, "상황을 파악한 뒤 내가 맡을 수 있는 부분을 정한다", 0, setOf("situational_contribution")),
                CoreDnaNbtiDraftOption(4, "혼자 준비할 수 있는 일을 먼저 처리해 기여한다", -1, setOf("independent_contribution")),
                CoreDnaNbtiDraftOption(5, "공동 논의와 독립적인 준비를 상황에 따라 병행한다", -2, setOf("hybrid_cooperation"))
            ),
            reportRationale = "협력 주도에서 집단 상호작용의 활성화와 개인 판단 후 기여 중 어느 쪽에 더 무게를 두는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_067", stage = 3, dimensionId = "stress",
            facetName = "스트레스가 쌓일 때 사용하는 회복 경로", primaryAxis = "EI",
            measurementFocus = "스트레스가 누적될 때 사람들과 대화하고 교류하며 회복하는지 혼자 자극을 줄이고 정리하며 회복하는지 살핀다.",
            prompt = "스트레스가 쌓이고 있다는 것을 느낄 때 회복을 위해 가장 먼저 무엇을 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "믿을 만한 사람과 이야기하며 마음을 풀어낸다", 2, setOf("talk_for_relief")),
                CoreDnaNbtiDraftOption(2, "사람들과 함께하는 활동으로 기분과 에너지를 전환한다", 1, setOf("social_recharge")),
                CoreDnaNbtiDraftOption(3, "대화와 혼자 쉬는 시간을 상황에 맞게 조합한다", 0, setOf("mixed_recovery")),
                CoreDnaNbtiDraftOption(4, "혼자 조용히 쉬며 자극을 줄인다", -1, setOf("solitary_rest")),
                CoreDnaNbtiDraftOption(5, "혼자 감정과 생각을 충분히 정리한 뒤 일상으로 돌아간다", -2, setOf("private_recovery"))
            ),
            reportRationale = "스트레스 회복에서 대화와 사회적 교류를 통한 에너지 회복, 혼자 쉬고 숙고하는 회복 중 어떤 경로가 주로 필요한지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_068", stage = 3, dimensionId = "stress",
            facetName = "압박 속 공감과 문제 해결의 우선순위", primaryAxis = "TF",
            measurementFocus = "위기 우선순위에서 문제 해결의 객관적 필요와 정서적 안전 중 중심",
            prompt = "상대도 자신도 지쳐 있는 갈등 상황에서 무엇을 먼저 회복해야 한다고 보나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "더 큰 문제를 막기 위해 해결해야 할 쟁점을 먼저 처리한다", 2, setOf("urgent_resolution")),
                CoreDnaNbtiDraftOption(2, "역할과 책임을 분명히 해 혼란을 줄인다", 1, setOf("role_clarity")),
                CoreDnaNbtiDraftOption(3, "문제 해결과 감정 회복을 함께 진행한다", 0, setOf("parallel_repair")),
                CoreDnaNbtiDraftOption(4, "서로 진정하고 존중받는 느낌을 회복하는 것이 먼저다", -1, setOf("emotional_first")),
                CoreDnaNbtiDraftOption(5, "긴급한 문제를 막으면서 정서적 안전도 확보한다", 0, setOf("dual_priority"))
            ),
            reportRationale = "위기 우선순위에서 문제 해결의 객관적 필요와 정서적 안전 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_069", stage = 3, dimensionId = "stress",
            facetName = "회복 계획의 실행 유연성", primaryAxis = "JP",
            measurementFocus = "회복 계획에서 규칙 유지·재설계와 유동적 실험 중 선호",
            prompt = "스트레스 회복을 위해 세운 계획이 잘 지켜지지 않을 때 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "계획을 다시 정리하고 지킬 수 있는 구조를 만든다", 2, setOf("plan_rebuild")),
                CoreDnaNbtiDraftOption(2, "실패한 원인을 찾아 시간과 순서를 수정한다", 1, setOf("structured_adjustment")),
                CoreDnaNbtiDraftOption(3, "계획을 느슨하게 바꾸고 가능한 활동부터 한다", 0, setOf("minimum_action")),
                CoreDnaNbtiDraftOption(4, "계획 자체를 내려놓고 그때 필요한 회복을 선택한다", -1, setOf("open_recovery")),
                CoreDnaNbtiDraftOption(5, "핵심 회복 습관은 유지하고 실행 방식은 유연하게 바꾼다", -2, setOf("core_habit_flexibility"))
            ),
            reportRationale = "회복 계획에서 규칙 유지·재설계와 유동적 실험 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_070", stage = 3, dimensionId = "intimacy",
            facetName = "친밀한 대화의 상호성", primaryAxis = "EI",
            measurementFocus = "친밀 대화에서 즉각적 상호 공유와 순차적 내면 정리 중 선호",
            prompt = "깊은 대화를 나눌 때 서로의 이야기를 어떤 방식으로 주고받는 것이 좋은가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "생각나는 감정을 자연스럽게 주고받으며 깊어진다", 2, setOf("reciprocal_depth")),
                CoreDnaNbtiDraftOption(2, "상대의 이야기에 반응하면서 내 경험도 이어서 나눈다", 1, setOf("responsive_sharing")),
                CoreDnaNbtiDraftOption(3, "한 사람씩 충분히 이야기하고 서로 생각할 시간을 둔다", 0, setOf("turn_based_reflection")),
                CoreDnaNbtiDraftOption(4, "혼자 정리한 뒤 준비된 이야기를 깊게 나누는 편이다", -1, setOf("prepared_vulnerability")),
                CoreDnaNbtiDraftOption(5, "즉각적인 교류와 각자의 숙고 시간을 번갈아 갖는다", -2, setOf("alternating_intimacy"))
            ),
            reportRationale = "친밀 대화에서 즉각적 상호 공유와 순차적 내면 정리 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_071", stage = 3, dimensionId = "intimacy",
            facetName = "상대의 침묵에 접근하는 상호작용 방식", primaryAxis = "EI",
            measurementFocus = "가까운 사람의 침묵을 마주했을 때 대화를 통해 상태를 확인하는지 공간을 두고 혼자 관찰·숙고하는지 살핀다.",
            prompt = "가까운 사람이 말없이 있을 때 보통 어떻게 반응하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "먼저 말을 걸어 지금 어떤 마음인지 물어본다", 2, setOf("direct_conversation")),
                CoreDnaNbtiDraftOption(2, "함께 시간을 보내며 자연스럽게 이야기할 기회를 만든다", 1, setOf("gentle_engagement")),
                CoreDnaNbtiDraftOption(3, "상대의 반응을 보며 대화와 기다림을 조절한다", 0, setOf("adaptive_contact")),
                CoreDnaNbtiDraftOption(4, "당장 묻기보다 혼자 생각할 시간을 존중한다", -1, setOf("space_giving")),
                CoreDnaNbtiDraftOption(5, "상대가 먼저 말할 때까지 조용히 기다리며 상황을 살핀다", -2, setOf("quiet_waiting"))
            ),
            reportRationale = "상대의 침묵에 대응할 때 직접적인 대화와 교류를 통해 상태를 확인하는지 거리를 두고 관찰하며 독립적인 시간을 존중하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_072", stage = 3, dimensionId = "intimacy",
            facetName = "친밀감 속 판단의 배려", primaryAxis = "TF",
            measurementFocus = "정보 취급에서 원칙·책임과 신뢰·정서적 보호 중 중심",
            prompt = "상대의 비밀이나 약점을 알게 되었을 때 어떻게 행동하는 것이 옳다고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "알게 된 정보를 엄격히 보호하고 책임 있게 다룬다", 2, setOf("confidentiality_rule")),
                CoreDnaNbtiDraftOption(2, "필요한 경우에도 공유 범위와 목적을 분명히 한다", 1, setOf("purpose_limitation")),
                CoreDnaNbtiDraftOption(3, "상대의 의사와 상황을 확인해 함께 결정한다", 0, setOf("consent_check")),
                CoreDnaNbtiDraftOption(4, "상대가 안전하다고 느끼도록 판단보다 보호를 우선한다", -1, setOf("emotional_protection")),
                CoreDnaNbtiDraftOption(5, "정보 보호 원칙과 상대의 정서적 안전을 함께 지킨다", -2, setOf("ethical_care"))
            ),
            reportRationale = "정보 취급에서 원칙·책임과 신뢰·정서적 보호 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_073", stage = 3, dimensionId = "values",
            facetName = "가치의 우선순위 변화", primaryAxis = "EI",
            measurementFocus = "가치 변화의 명료화에서 대화적 탐색과 독립적 성찰 중 비중",
            prompt = "삶의 경험이 쌓이며 자신의 가치 우선순위가 달라졌을 때 어떻게 정리하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "사람들과 이야기하며 달라진 생각을 확인한다", 2, setOf("dialogic_reassessment")),
                CoreDnaNbtiDraftOption(2, "다른 관점을 듣고 내 가치의 우선순위를 재구성한다", 1, setOf("perspective_exchange")),
                CoreDnaNbtiDraftOption(3, "혼자 과거와 현재의 선택을 비교해 본다", 0, setOf("private_comparison")),
                CoreDnaNbtiDraftOption(4, "충분히 성찰한 뒤 내 기준을 스스로 정리한다", -1, setOf("independent_values")),
                CoreDnaNbtiDraftOption(5, "대화로 관점을 넓히고 혼자 숙고해 최종 기준을 세운다", 0, setOf("combined_reflection"))
            ),
            reportRationale = "가치 변화의 명료화에서 대화적 탐색과 독립적 성찰 중 어느 쪽에 더 무게를 두는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_074", stage = 3, dimensionId = "values",
            facetName = "가치 충돌의 추상적 구조", primaryAxis = "SN",
            measurementFocus = "구체 사례와 직접 결과 또는 보편 원리·개념 구조 중 주목",
            prompt = "서로 다른 가치가 충돌하는 문제를 이해할 때 어떤 수준에서 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실제 사례와 관련된 사람들의 상황을 살핀다", 2, setOf("case_context")),
                CoreDnaNbtiDraftOption(2, "각 선택이 만들어낼 구체적인 결과를 비교한다", 1, setOf("concrete_outcome")),
                CoreDnaNbtiDraftOption(3, "충돌하는 가치가 어떤 원리에서 비롯됐는지 분석한다", 0, setOf("principle_analysis")),
                CoreDnaNbtiDraftOption(4, "서로 다른 가치가 공존할 수 있는 더 큰 틀을 찾는다", -1, setOf("meta_framework")),
                CoreDnaNbtiDraftOption(5, "구체 사례를 통해 원리를 이해하고 적용 가능성을 검토한다", -2, setOf("case_to_principle"))
            ),
            reportRationale = "구체 사례와 직접 결과 또는 보편 원리·개념 구조 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_075", stage = 3, dimensionId = "values",
            facetName = "가치 실천의 일관성과 예외", primaryAxis = "TF",
            measurementFocus = "원칙 일관성·공정성과 개인별 맥락·배려 중 판단 중심",
            prompt = "자신의 원칙을 지키는 것이 누군가에게 불리하게 작용할 때 무엇을 우선하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "같은 원칙을 적용해야 공정하다고 본다", 2, setOf("consistency_fairness")),
                CoreDnaNbtiDraftOption(2, "예외를 허용하면 기준이 무너질 수 있어 신중해야 한다", 1, setOf("rule_integrity")),
                CoreDnaNbtiDraftOption(3, "원칙의 목적과 상대가 처한 상황을 함께 고려한다", 0, setOf("purpose_context")),
                CoreDnaNbtiDraftOption(4, "원칙보다 당사자의 어려움과 회복을 우선한다", -1, setOf("compassion_priority")),
                CoreDnaNbtiDraftOption(5, "공정한 기준을 유지하면서 정당한 예외와 지원을 검토한다", -2, setOf("equitable_exception"))
            ),
            reportRationale = "원칙 일관성·공정성과 개인별 맥락·배려 중 어떤 판단 기준을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_076", stage = 3, dimensionId = "repair",
            facetName = "회복 속도의 차이를 조율하는 방식", primaryAxis = "EI",
            measurementFocus = "회복 대화에서 즉각적 상호 조정과 각자 숙고 시간의 균형",
            prompt = "한 사람은 빨리 화해하고 싶고 다른 사람은 시간이 필요할 때 어떻게 조율하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "바로 대화해 서로 가능한 회복 속도를 맞춘다", 2, setOf("immediate_reconciliation")),
                CoreDnaNbtiDraftOption(2, "짧게라도 현재 상태를 공유하고 다음 대화를 정한다", 1, setOf("shared_timing")),
                CoreDnaNbtiDraftOption(3, "각자 필요한 시간을 가진 뒤 다시 이야기한다", 0, setOf("separate_processing")),
                CoreDnaNbtiDraftOption(4, "충분히 혼자 정리될 때까지 회복 논의를 미룬다", -1, setOf("extended_space")),
                CoreDnaNbtiDraftOption(5, "연결은 유지하면서 각자의 회복 속도를 존중한다", -2, setOf("connected_autonomy"))
            ),
            reportRationale = "회복 대화에서 즉각적 상호 조정과 각자 숙고 시간의 균형를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_077", stage = 3, dimensionId = "repair",
            facetName = "성장 증거의 해석", primaryAxis = "SN",
            measurementFocus = "성장 평가에서 관찰 가능한 행동 변화와 장기적 패턴·내면적 전환 중 중심",
            prompt = "관계가 실제로 나아지고 있다고 판단할 때 무엇을 가장 중요하게 보나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "이전과 다른 구체적인 행동이 나타나는지 본다", 2, setOf("observable_change")),
                CoreDnaNbtiDraftOption(2, "약속한 개선 행동이 반복해서 실천되는지 확인한다", 1, setOf("repeated_practice")),
                CoreDnaNbtiDraftOption(3, "갈등을 다루는 전체 패턴이 달라졌는지 살핀다", 0, setOf("pattern_shift")),
                CoreDnaNbtiDraftOption(4, "서로를 이해하는 관점과 관계의 의미가 깊어졌는지 본다", -1, setOf("perspective_growth")),
                CoreDnaNbtiDraftOption(5, "행동 변화와 관계를 바라보는 내면의 변화가 함께 있는지 본다", 0, setOf("integrated_growth"))
            ),
            reportRationale = "성장 평가에서 관찰 가능한 행동 변화와 장기적 패턴·내면적 전환 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_078", stage = 3, dimensionId = "repair",
            facetName = "관계 회복 과제의 분담과 진행 관리", primaryAxis = "JP",
            measurementFocus = "관계 회복에 필요한 행동과 책임을 미리 나누고 점검하는지 진행 상황에 맞춰 역할을 조정하는지 살핀다.",
            prompt = "관계 회복을 위해 해야 할 일이 여러 가지라면 어떻게 나누고 진행하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "해야 할 일과 담당자를 구체적으로 정한다", 2, setOf("explicit_roles")),
                CoreDnaNbtiDraftOption(2, "역할과 기한을 정하고 진행 상황을 함께 확인한다", 1, setOf("tracked_responsibility")),
                CoreDnaNbtiDraftOption(3, "큰 방향만 합의하고 세부 역할은 상황에 맞게 조정한다", 0, setOf("flexible_roles")),
                CoreDnaNbtiDraftOption(4, "각자 가능한 일을 먼저 맡고 필요하면 역할을 바꾼다", -1, setOf("adaptive_distribution")),
                CoreDnaNbtiDraftOption(5, "정해진 분담보다 서로 필요한 일을 자연스럽게 채우는 편이다", -2, setOf("emergent_support"))
            ),
            reportRationale = "관계 회복 과제를 수행할 때 역할·책임·일정을 구조화하는지 상황에 따라 역할과 진행 방식을 유연하게 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_079", stage = 3, dimensionId = "play",
            facetName = "놀이의 규칙과 자유도", primaryAxis = "JP",
            measurementFocus = "놀이 구조에서 명확한 규칙과 열린 변형·즉흥성 중 선호",
            prompt = "함께하는 게임이나 놀이에서 규칙을 어느 정도 정해두는 것이 좋은가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "규칙과 진행 순서를 미리 정해야 즐겁다", 2, setOf("rule_clarity")),
                CoreDnaNbtiDraftOption(2, "기본 규칙은 정하고 변형은 제한적으로 허용한다", 1, setOf("bounded_variation")),
                CoreDnaNbtiDraftOption(3, "하다가 재미있는 방식이 생기면 규칙을 바꾼다", 0, setOf("emergent_rules")),
                CoreDnaNbtiDraftOption(4, "정해진 규칙 없이 자유롭게 만들어 가는 편이 좋다", -1, setOf("free_form_play")),
                CoreDnaNbtiDraftOption(5, "공정성을 위한 핵심 규칙은 두고 나머지는 자유롭게 둔다", -2, setOf("core_rules_flexibility"))
            ),
            reportRationale = "놀이 구조에서 명확한 규칙과 열린 변형·즉흥성 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_080", stage = 3, dimensionId = "play",
            facetName = "유머의 의미와 맥락 이해", primaryAxis = "SN",
            measurementFocus = "유머 이해에서 즉각적·구체적 상황과 언어적 패턴·추상적 연결 중 주목",
            prompt = "상대의 농담이나 유머가 재미있게 느껴지는 이유는 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상황에서 벌어진 구체적인 반전이나 행동이 재미있다", 2, setOf("situational_comedy")),
                CoreDnaNbtiDraftOption(2, "일상에서 익숙한 장면을 재치 있게 표현한 점이 좋다", 1, setOf("familiar_observation")),
                CoreDnaNbtiDraftOption(3, "말의 이중 의미나 예상 밖의 연결을 발견할 때 웃음이 난다", 0, setOf("double_meaning")),
                CoreDnaNbtiDraftOption(4, "추상적인 발상이나 관점의 전환이 독특할 때 즐겁다", -1, setOf("abstract_wit")),
                CoreDnaNbtiDraftOption(5, "구체적인 상황과 예상 밖의 의미 연결이 함께 있을 때 좋다", -2, setOf("contextual_wordplay"))
            ),
            reportRationale = "유머 이해에서 즉각적·구체적 상황과 언어적 패턴·추상적 연결 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_081", stage = 3, dimensionId = "play",
            facetName = "함께 웃는 상황의 배려 기준", primaryAxis = "TF",
            measurementFocus = "유머 판단에서 표현의 자유·맥락과 상대의 존엄·정서적 영향 중 중심",
            prompt = "농담이 누군가에게 불편하게 들릴 수 있을 때 어떻게 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "농담의 의도와 맥락을 기준으로 판단한다", 2, setOf("intent_context")),
                CoreDnaNbtiDraftOption(2, "모두에게 같은 기준을 적용해 선을 정한다", 1, setOf("consistent_limits")),
                CoreDnaNbtiDraftOption(3, "상대의 반응과 관계의 친밀도를 함께 살핀다", 0, setOf("relational_cues")),
                CoreDnaNbtiDraftOption(4, "누군가 상처받을 가능성이 있으면 농담을 삼간다", -1, setOf("harm_avoidance")),
                CoreDnaNbtiDraftOption(5, "유머의 맥락을 살리면서도 상대의 존엄과 감정을 우선 보호한다", -2, setOf("respectful_humor"))
            ),
            reportRationale = "유머 판단에서 표현의 자유·맥락과 상대의 존엄·정서적 영향 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_082", stage = 3, dimensionId = "emotion",
            facetName = "감정의 복합성 수용", primaryAxis = "EI",
            measurementFocus = "감정 명료화의 대화적 탐색과 독립적 성찰",
            prompt = "서로 다른 감정이 동시에 들 때 어떻게 정리하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "대화를 나누며 감정의 여러 면을 발견한다", 2, setOf("dialogic_emotion")),
                CoreDnaNbtiDraftOption(2, "상대의 질문에 답하면서 감정을 구체화한다", 1, setOf("responsive_clarification")),
                CoreDnaNbtiDraftOption(3, "혼자 감정을 나누어 각각의 이유를 살핀다", 0, setOf("emotion_differentiation")),
                CoreDnaNbtiDraftOption(4, "혼자 충분히 생각한 뒤 감정의 우선순위를 정한다", -1, setOf("private_prioritization")),
                CoreDnaNbtiDraftOption(5, "대화로 확인하고 혼자 정리하는 과정을 함께 거친다", 0, setOf("dual_reflection"))
            ),
            reportRationale = "감정 명료화의 대화적 탐색과 독립적 성찰를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_083", stage = 3, dimensionId = "emotion",
            facetName = "감정 신호의 패턴 인식", primaryAxis = "SN",
            measurementFocus = "관찰 가능한 표현과 장기적 맥락·내적 의미 중 주목",
            prompt = "상대의 감정이 겉으로 드러나는 것과 다르게 느껴질 때 무엇을 살피나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "말과 표정이 실제로 어떻게 달랐는지 확인한다", 2, setOf("expression_observation")),
                CoreDnaNbtiDraftOption(2, "최근의 구체적인 행동 변화를 비교한다", 1, setOf("behavior_comparison")),
                CoreDnaNbtiDraftOption(3, "반복되는 반응과 상황의 연결을 찾는다", 0, setOf("pattern_link")),
                CoreDnaNbtiDraftOption(4, "표현 뒤에 있는 감정의 갈등이나 숨은 욕구를 생각한다", -1, setOf("hidden_need")),
                CoreDnaNbtiDraftOption(5, "현재 단서와 반복 패턴을 함께 검토한다", 0, setOf("integrated_emotion_signal"))
            ),
            reportRationale = "관찰 가능한 표현과 장기적 맥락·내적 의미 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_084", stage = 3, dimensionId = "future",
            facetName = "미래 선택에서 개인적 가치와 관계적 영향을 조율하는 기준", primaryAxis = "TF",
            measurementFocus = "장기적인 선택에서 객관적인 실현 가능성과 개인의 가치·관계에 미치는 영향을 어떻게 비교하는지 살핀다.",
            prompt = "앞으로의 삶에 큰 영향을 줄 선택을 할 때 무엇을 가장 중요하게 고려하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실현 가능성과 객관적으로 확인할 수 있는 결과", 2, setOf("feasibility")),
                CoreDnaNbtiDraftOption(2, "장기적으로 얻을 수 있는 성과와 효율", 1, setOf("long_term_result")),
                CoreDnaNbtiDraftOption(3, "현실적인 조건과 개인적 의미를 함께 비교", 0, setOf("balanced_future")),
                CoreDnaNbtiDraftOption(4, "나와 가까운 사람들에게 미칠 정서적 영향", -1, setOf("relational_impact")),
                CoreDnaNbtiDraftOption(5, "내가 중요하게 여기는 가치와 삶의 방향에 부합하는지", -2, setOf("personal_values"))
            ),
            reportRationale = "미래 선택에서 논리적 타당성과 실현 가능성, 개인적 가치와 관계적 영향을 어떤 기준으로 저울질하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_085", stage = 3, dimensionId = "future",
            facetName = "장기 목표를 지속시키는 실행 구조", primaryAxis = "JP",
            measurementFocus = "장기 목표를 유지하기 위해 일정·점검·단계별 실행을 구조화하는지 상황에 따라 목표와 방법을 조정하는지 살핀다.",
            prompt = "오랫동안 이어가야 하는 목표를 실제로 지속하기 위해 어떤 방식을 사용하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "최종 목표와 단계별 마감 시점을 미리 정한다", 2, setOf("milestone_plan")),
                CoreDnaNbtiDraftOption(2, "주기적으로 진행 상황을 점검하고 계획을 수정한다", 1, setOf("scheduled_review")),
                CoreDnaNbtiDraftOption(3, "큰 방향과 핵심 일정만 정하고 세부 방법은 조정한다", 0, setOf("flexible_plan")),
                CoreDnaNbtiDraftOption(4, "상황에 따라 우선순위를 바꾸며 가능한 일을 이어간다", -1, setOf("adaptive_progress")),
                CoreDnaNbtiDraftOption(5, "정해진 계획보다 그때그때의 동기와 기회를 따라간다", -2, setOf("open_progress"))
            ),
            reportRationale = "장기 목표를 지속하는 과정에서 사전 구조화와 정기 점검, 진행 중 유연한 조정 중 어떤 실행 방식을 선호하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_086", stage = 3, dimensionId = "conflict",
            facetName = "갈등의 숨은 전제 발견", primaryAxis = "SN",
            measurementFocus = "표면 주장·사실과 배후 전제·개념 차이 중 주목",
            prompt = "서로 같은 말을 반복하지만 합의에 이르지 못할 때 무엇을 확인하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "서로 주장하는 사실이 어디서 다른지 확인한다", 2, setOf("claim_comparison")),
                CoreDnaNbtiDraftOption(2, "각자가 사용한 단어와 기준을 구체적으로 비교한다", 1, setOf("definition_check")),
                CoreDnaNbtiDraftOption(3, "서로 당연하다고 여기는 전제가 다른지 살핀다", 0, setOf("assumption_gap")),
                CoreDnaNbtiDraftOption(4, "문제를 바라보는 관점 자체가 다른 이유를 탐색한다", -1, setOf("framework_difference")),
                CoreDnaNbtiDraftOption(5, "구체적 주장과 그 아래 전제를 함께 확인한다", 0, setOf("integrated_conflict_analysis"))
            ),
            reportRationale = "표면 주장·사실과 배후 전제·개념 차이 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_087", stage = 3, dimensionId = "conflict",
            facetName = "갈등 중 객관성과 배려", primaryAxis = "TF",
            measurementFocus = "책임 판단의 기준 일관성과 맥락·정서적 배려 중 중심",
            prompt = "상대의 행동이 잘못됐다고 판단되지만 사정도 이해되는 경우 어떻게 대응하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "잘못된 행동의 책임을 분명하게 구분한다", 2, setOf("accountability")),
                CoreDnaNbtiDraftOption(2, "사정을 이해하더라도 재발 방지 기준은 지킨다", 1, setOf("consistent_standard")),
                CoreDnaNbtiDraftOption(3, "책임과 상황적 어려움을 함께 고려해 해결한다", 0, setOf("contextual_fairness")),
                CoreDnaNbtiDraftOption(4, "상대의 사정을 우선 이해하고 비난을 줄인다", -1, setOf("compassionate_understanding")),
                CoreDnaNbtiDraftOption(5, "책임을 명확히 하면서 회복 가능한 방식을 찾는다", -2, setOf("responsible_repair"))
            ),
            reportRationale = "책임 판단의 기준 일관성과 맥락·정서적 배려 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_088", stage = 3, dimensionId = "conflict",
            facetName = "갈등 해결의 마감과 재논의", primaryAxis = "JP",
            measurementFocus = "합의 종결 유지와 새 정보에 따른 재개방 중 선호",
            prompt = "갈등을 일단 마무리한 뒤 새로운 문제가 발견되면 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "합의한 내용을 유지하고 다음 문제로 구분한다", 2, setOf("closure_maintenance")),
                CoreDnaNbtiDraftOption(2, "새 문제의 영향이 명확할 때만 합의를 수정한다", 1, setOf("conditional_revision")),
                CoreDnaNbtiDraftOption(3, "새로운 사실이 나오면 합의를 다시 논의한다", 0, setOf("new_evidence_review")),
                CoreDnaNbtiDraftOption(4, "기존 결론에 얽매이지 않고 처음부터 검토한다", -1, setOf("full_reopening")),
                CoreDnaNbtiDraftOption(5, "핵심 합의는 유지하되 중요한 새 정보는 반영한다", -2, setOf("stable_reassessment"))
            ),
            reportRationale = "합의 종결 유지와 새 정보에 따른 재개방 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_089", stage = 3, dimensionId = "affection",
            facetName = "인정의 구체성과 상징성", primaryAxis = "SN",
            measurementFocus = "구체적 행동·성과 인정과 상징적 의미·정체성 이해 중 주목",
            prompt = "상대가 자신을 인정한다고 느끼게 하는 표현은 어떤 특징이 있나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "내가 해낸 일을 구체적으로 언급해 주는 표현", 2, setOf("specific_acknowledgment")),
                CoreDnaNbtiDraftOption(2, "노력과 기여를 실제 사례로 알아주는 표현", 1, setOf("effort_evidence")),
                CoreDnaNbtiDraftOption(3, "내가 중요하게 여기는 가치를 이해하는 표현", 0, setOf("value_recognition")),
                CoreDnaNbtiDraftOption(4, "말하지 않은 마음과 나다운 모습을 알아주는 표현", -1, setOf("identity_understanding")),
                CoreDnaNbtiDraftOption(5, "구체적 기여와 내면의 의미를 함께 알아주는 표현", 0, setOf("integrated_validation"))
            ),
            reportRationale = "구체적 행동·성과 인정과 상징적 의미·정체성 이해 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_090", stage = 3, dimensionId = "affection",
            facetName = "애정 결핍의 원인 판단", primaryAxis = "TF",
            measurementFocus = "애정 부족 해석에서 기대·행동의 객관적 비교와 정서적 필요 중 중심",
            prompt = "관계에서 애정이 부족하다고 느낄 때 무엇을 먼저 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "서로 약속한 애정 표현이 실제로 지켜지는지 본다", 2, setOf("agreement_review")),
                CoreDnaNbtiDraftOption(2, "주고받는 관심과 노력의 균형을 살핀다", 1, setOf("reciprocity_check")),
                CoreDnaNbtiDraftOption(3, "내가 원하는 애정 방식과 상대 방식의 차이를 확인한다", 0, setOf("style_difference")),
                CoreDnaNbtiDraftOption(4, "내가 정서적으로 필요로 하는 안정과 위로를 살핀다", -1, setOf("emotional_need")),
                CoreDnaNbtiDraftOption(5, "행동의 차이와 각자의 정서적 필요를 함께 검토한다", 0, setOf("integrated_affection_gap"))
            ),
            reportRationale = "애정 부족 해석에서 기대·행동의 객관적 비교와 정서적 필요 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_091", stage = 3, dimensionId = "future",
            facetName = "관계의 미래 불확실성을 다루는 계획 방식", primaryAxis = "JP",
            measurementFocus = "관계의 미래를 안정적으로 느끼기 위해 공동 방향과 약속을 구체화하는지 가능성을 열어두고 상황에 맞춰 조정하는지 살핀다.",
            prompt = "관계의 미래가 불확실하게 느껴질 때 안정감을 얻기 위해 무엇을 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "앞으로의 방향과 서로의 기대를 구체적으로 합의한다", 2, setOf("explicit_direction")),
                CoreDnaNbtiDraftOption(2, "가까운 시기의 계획과 약속부터 정리한다", 1, setOf("near_term_plan")),
                CoreDnaNbtiDraftOption(3, "공동의 방향을 정하되 세부 일정은 유연하게 둔다", 0, setOf("flexible_agreement")),
                CoreDnaNbtiDraftOption(4, "상황이 변할 때마다 함께 논의하며 방향을 조정한다", -1, setOf("ongoing_adjustment")),
                CoreDnaNbtiDraftOption(5, "미래를 미리 정하기보다 현재의 관계 경험을 신뢰한다", -2, setOf("present_trust"))
            ),
            reportRationale = "관계의 미래를 다룰 때 구체적인 방향과 약속을 설정하는지 변화 가능성을 열어두고 유동적으로 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_092", stage = 3, dimensionId = "independence",
            facetName = "자율성 요구의 표현", primaryAxis = "EI",
            measurementFocus = "자율성 요구를 상호작용에서 즉시 표현하는지 내적으로 정리 후 전달하는지",
            prompt = "자신의 선택을 존중받지 못한다고 느낄 때 어떻게 대응하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "그 순간 바로 내 입장을 말하고 조율한다", 2, setOf("immediate_assertion")),
                CoreDnaNbtiDraftOption(2, "대화로 서로의 선택 범위를 확인한다", 1, setOf("dialogic_boundary")),
                CoreDnaNbtiDraftOption(3, "내가 원하는 자율성의 범위를 먼저 정리한다", 0, setOf("self_definition")),
                CoreDnaNbtiDraftOption(4, "혼자 기준을 세운 뒤 차분히 설명한다", -1, setOf("private_assertion")),
                CoreDnaNbtiDraftOption(5, "필요하면 바로 말하고 복잡한 문제는 숙고 후 논의한다", -2, setOf("adaptive_assertion"))
            ),
            reportRationale = "자율성 요구를 상호작용에서 즉시 표현하는지 내적으로 정리 후 전달하는지를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_093", stage = 3, dimensionId = "independence",
            facetName = "개인 공간의 구체적 조건", primaryAxis = "SN",
            measurementFocus = "공간의 물리적·행동적 조건과 정체성·심리적 의미 중 주목",
            prompt = "자신에게 필요한 개인 공간을 설명할 때 어떤 요소를 중심으로 말하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "혼자 있을 시간과 장소처럼 구체적인 조건을 말한다", 2, setOf("time_place_need")),
                CoreDnaNbtiDraftOption(2, "방해받지 않을 활동과 생활 리듬을 설명한다", 1, setOf("activity_rhythm")),
                CoreDnaNbtiDraftOption(3, "개인 공간이 내 감정과 생각에 주는 영향을 말한다", 0, setOf("psychological_effect")),
                CoreDnaNbtiDraftOption(4, "자기다움을 유지하고 성장하기 위한 의미를 설명한다", -1, setOf("identity_growth")),
                CoreDnaNbtiDraftOption(5, "구체적 조건과 개인 공간의 심리적 의미를 함께 말한다", 0, setOf("integrated_space"))
            ),
            reportRationale = "공간의 물리적·행동적 조건과 정체성·심리적 의미 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_094", stage = 3, dimensionId = "play",
            facetName = "함께하는 여가에서 자율성과 공동의 즐거움을 조율하는 기준", primaryAxis = "TF",
            measurementFocus = "공동 여가에서 각자의 선호와 선택권, 함께하는 사람들의 정서적 경험을 어떤 기준으로 조율하는지 살핀다.",
            prompt = "함께하는 여가에서 각자 원하는 방식이 다를 때 무엇을 가장 중요하게 고려하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "모두에게 공평하게 선택 기회가 돌아가는지", 2, setOf("equal_choice")),
                CoreDnaNbtiDraftOption(2, "각자의 선호를 존중하면서 현실적인 대안을 찾는지", 1, setOf("preference_balance")),
                CoreDnaNbtiDraftOption(3, "함께하는 사람들의 만족과 즐거움이 균형을 이루는지", 0, setOf("shared_satisfaction")),
                CoreDnaNbtiDraftOption(4, "누군가 소외되거나 불편해지지 않는지", -1, setOf("emotional_inclusion")),
                CoreDnaNbtiDraftOption(5, "개인의 자유와 함께하는 즐거움을 모두 지킬 수 있는지", -2, setOf("autonomy_and_belonging"))
            ),
            reportRationale = "함께하는 여가에서 공정한 선택권과 개인의 자율성, 구성원의 정서적 만족을 어떻게 조율하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_095", stage = 3, dimensionId = "future",
            facetName = "장기적인 공동생활에서 개인 영역과 공동 책임을 설계하는 방식", primaryAxis = "JP",
            measurementFocus = "장기적인 공동생활을 준비할 때 개인 영역·공동 책임·생활 규칙을 미리 구조화하는지 필요에 따라 조정하는지 살핀다.",
            prompt = "누군가와 장기간 함께 생활할 미래를 생각할 때 어떤 부분을 먼저 정리하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "개인 공간과 공동 공간의 기준을 구체적으로 정한다", 2, setOf("space_rules")),
                CoreDnaNbtiDraftOption(2, "생활비·집안일·시간 등 책임을 미리 나눈다", 1, setOf("shared_responsibility")),
                CoreDnaNbtiDraftOption(3, "핵심 규칙만 합의하고 생활하며 세부 사항을 조정한다", 0, setOf("core_agreement")),
                CoreDnaNbtiDraftOption(4, "서로의 변화에 맞춰 역할과 경계를 계속 조정한다", -1, setOf("adaptive_boundaries")),
                CoreDnaNbtiDraftOption(5, "정해진 규칙보다 서로의 자율성과 신뢰를 우선한다", -2, setOf("autonomous_coexistence"))
            ),
            reportRationale = "장기적인 공동생활을 설계할 때 생활 규칙과 책임을 사전에 구조화하는지 실제 상황과 변화에 맞춰 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_096", stage = 3, dimensionId = "communication",
            facetName = "대화에서 질문을 사용하는 방식", primaryAxis = "EI",
            measurementFocus = "이해 과정에서 즉각적인 질문·상호 탐색과 개인적 관찰·숙고 중 비중",
            prompt = "상대의 생각을 더 깊이 이해하고 싶을 때 질문을 어떻게 활용하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "궁금한 점이 생기면 바로 질문하며 대화를 이어간다", 2, setOf("spontaneous_inquiry")),
                CoreDnaNbtiDraftOption(2, "질문과 답을 주고받으며 함께 생각을 발전시킨다", 1, setOf("collaborative_inquiry")),
                CoreDnaNbtiDraftOption(3, "상대의 말을 듣고 질문할 내용을 정리한다", 0, setOf("question_preparation")),
                CoreDnaNbtiDraftOption(4, "충분히 관찰한 뒤 핵심 질문을 선택해 묻는다", -1, setOf("selective_inquiry")),
                CoreDnaNbtiDraftOption(5, "대화 중 질문과 혼자 정리한 질문을 함께 활용한다", 0, setOf("dual_inquiry"))
            ),
            reportRationale = "이해 과정에서 즉각적인 질문·상호 탐색과 개인적 관찰·숙고 중 어느 쪽에 더 무게를 두는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_097", stage = 3, dimensionId = "communication",
            facetName = "말의 문자적 의미와 함축", primaryAxis = "SN",
            measurementFocus = "문자적 표현·사실과 함축·맥락·상징 중 주목",
            prompt = "상대의 말이 여러 의미로 해석될 수 있을 때 무엇을 기준으로 이해하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "말 그대로 표현된 내용과 단어의 의미를 확인한다", 2, setOf("literal_meaning")),
                CoreDnaNbtiDraftOption(2, "앞뒤 문장과 구체적인 상황을 연결한다", 1, setOf("sentence_context")),
                CoreDnaNbtiDraftOption(3, "말투와 반복되는 표현에서 숨은 의도를 추론한다", 0, setOf("implicit_intent")),
                CoreDnaNbtiDraftOption(4, "직접 말하지 않은 상징적 의미나 가능성을 생각한다", -1, setOf("symbolic_meaning")),
                CoreDnaNbtiDraftOption(5, "문자적 의미를 확인한 뒤 맥락과 함축을 함께 해석한다", -2, setOf("layered_interpretation"))
            ),
            reportRationale = "문자적 표현·사실과 함축·맥락·상징 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_098", stage = 3, dimensionId = "social",
            facetName = "사회적 관계에서 불편한 사실을 전달하는 책임", primaryAxis = "TF",
            measurementFocus = "전달 의무·정확성과 상대의 감정·관계 보호 중 중심",
            prompt = "모임이나 공동체에서 다른 사람에게 불편할 수 있는 중요한 사실을 전달해야 한다면 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "사실과 확인 가능한 근거를 정확하게 전달한다", 2, setOf("fact_clarity")),
                CoreDnaNbtiDraftOption(2, "공동체에 미칠 영향과 전달의 필요성을 함께 설명한다", 1, setOf("contextual_explanation")),
                CoreDnaNbtiDraftOption(3, "사실을 분명히 하면서 구성원들의 반응도 살핀다", 0, setOf("balanced_delivery")),
                CoreDnaNbtiDraftOption(4, "상대가 받아들일 수 있도록 표현과 전달 순서를 조정한다", -1, setOf("considerate_delivery")),
                CoreDnaNbtiDraftOption(5, "공동체의 신뢰를 지키면서 당사자의 감정과 권리를 함께 고려한다", 0, setOf("integrated_responsibility"))
            ),
            reportRationale = "사회적 관계에서 사실의 정확성과 공동체 구성원의 정서·관계적 영향을 어떤 기준으로 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_099", stage = 3, dimensionId = "future",
            facetName = "미래 계획을 위한 중요한 대화를 준비하고 마무리하는 방식", primaryAxis = "JP",
            measurementFocus = "미래 계획을 논의할 때 의제와 결론을 사전에 준비하는지 대화의 흐름에 따라 쟁점과 결론을 조정하는지 살핀다.",
            prompt = "앞으로의 진로나 공동 계획처럼 중요한 미래 이야기를 나눌 때 어떻게 준비하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "논의할 주제와 결정해야 할 사항을 미리 정리한다", 2, setOf("agenda_preparation")),
                CoreDnaNbtiDraftOption(2, "필요한 정보와 선택지를 준비해 대화한다", 1, setOf("prepared_options")),
                CoreDnaNbtiDraftOption(3, "핵심 주제만 정하고 대화 중 세부 내용을 조정한다", 0, setOf("flexible_agenda")),
                CoreDnaNbtiDraftOption(4, "대화를 시작한 뒤 중요한 쟁점이 드러나는 대로 다룬다", -1, setOf("emergent_discussion")),
                CoreDnaNbtiDraftOption(5, "결론을 서두르지 않고 충분히 이야기할 여지를 둔다", -2, setOf("open_discussion"))
            ),
            reportRationale = "미래 계획을 논의할 때 대화의 의제와 결론을 사전에 구조화하는지 상호작용의 흐름에 따라 유연하게 정리하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_100", stage = 3, dimensionId = "trust",
            facetName = "책임을 맡길 수 있는 사람의 기준", primaryAxis = "TF",
            measurementFocus = "책임 평가에서 성과·일관성과 상대의 의도·배려·가치 중 중심",
            prompt = "중요한 일을 상대에게 맡길 때 무엇을 가장 신뢰의 기준으로 삼나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "맡은 일을 정확하고 제때 완수하는지를 본다", 2, setOf("task_reliability")),
                CoreDnaNbtiDraftOption(2, "예상치 못한 문제에도 책임 있게 대응하는지를 본다", 1, setOf("accountability_under_pressure")),
                CoreDnaNbtiDraftOption(3, "성과와 함께 상대가 관계를 고려하는 태도를 본다", 0, setOf("relational_responsibility")),
                CoreDnaNbtiDraftOption(4, "나의 상황과 중요하게 여기는 가치를 존중하는지를 본다", -1, setOf("value_respect")),
                CoreDnaNbtiDraftOption(5, "실행의 신뢰성과 사람을 대하는 태도를 함께 평가한다", 0, setOf("integrated_reliability"))
            ),
            reportRationale = "책임 평가에서 성과·일관성과 상대의 의도·배려·가치 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_101", stage = 3, dimensionId = "trust",
            facetName = "신뢰를 시험하는 상황의 해석", primaryAxis = "SN",
            measurementFocus = "단일 행동의 사실과 장기적 맥락·잠재 원인 중 중심",
            prompt = "상대가 평소와 다른 선택을 했을 때 신뢰에 미치는 영향을 어떻게 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "이번 선택에서 실제로 달라진 행동을 확인한다", 2, setOf("single_behavior")),
                CoreDnaNbtiDraftOption(2, "결정 당시 조건과 구체적인 이유를 살핀다", 1, setOf("decision_context")),
                CoreDnaNbtiDraftOption(3, "이전 행동과 비교해 변화가 일시적인지 본다", 0, setOf("temporal_change")),
                CoreDnaNbtiDraftOption(4, "그 선택이 드러내는 가치관이나 관계의 변화를 생각한다", -1, setOf("value_shift")),
                CoreDnaNbtiDraftOption(5, "행동의 사실과 반복 흐름, 내면의 이유를 함께 살핀다", 0, setOf("integrated_trust_signal"))
            ),
            reportRationale = "단일 행동의 사실과 장기적 맥락·잠재 원인 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_102", stage = 3, dimensionId = "trust",
            facetName = "약속 변경의 상호작용", primaryAxis = "EI",
            measurementFocus = "약속 변경을 즉시 대화로 조율하는지 숙고 후 설명하는지",
            prompt = "상대와 한 약속을 바꿔야 할 때 어떻게 소통하는 것이 자연스러운가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "변경이 필요해지면 바로 연락해 함께 조정한다", 2, setOf("immediate_notice")),
                CoreDnaNbtiDraftOption(2, "상대와 대안을 주고받으며 새 약속을 정한다", 1, setOf("collaborative_reschedule")),
                CoreDnaNbtiDraftOption(3, "가능한 대안을 먼저 정리한 뒤 변경을 알린다", 0, setOf("alternative_preparation")),
                CoreDnaNbtiDraftOption(4, "혼자 영향과 이유를 충분히 생각한 뒤 설명한다", -1, setOf("considered_explanation")),
                CoreDnaNbtiDraftOption(5, "긴급한 변경은 즉시 공유하고 복잡한 조정은 정리 후 논의한다", -2, setOf("adaptive_communication"))
            ),
            reportRationale = "약속 변경을 즉시 대화로 조율하는지 숙고 후 설명하는지를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_103", stage = 3, dimensionId = "future",
            facetName = "장기 공동 목표의 책임 분담과 진행 관리", primaryAxis = "JP",
            measurementFocus = "장기 공동 목표를 실행할 때 역할·책임·일정을 명확히 나누고 점검하는지 상황 변화에 맞춰 재배분하는지 살핀다.",
            prompt = "다른 사람과 장기적인 목표를 함께 추진한다면 책임과 진행 상황을 어떻게 관리하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "역할과 책임 범위를 처음부터 구체적으로 나눈다", 2, setOf("defined_roles")),
                CoreDnaNbtiDraftOption(2, "일정과 중간 점검 시점을 정해 진행을 확인한다", 1, setOf("progress_checkpoints")),
                CoreDnaNbtiDraftOption(3, "핵심 책임만 정하고 세부 역할은 조정한다", 0, setOf("flexible_roles")),
                CoreDnaNbtiDraftOption(4, "진행 상황에 따라 서로의 역할을 바꾸며 대응한다", -1, setOf("role_adaptation")),
                CoreDnaNbtiDraftOption(5, "정해진 분담보다 필요할 때 서로 보완하는 방식을 선호한다", -2, setOf("shared_responsiveness"))
            ),
            reportRationale = "장기 공동 목표에서 책임과 일정을 사전에 구조화하고 관리하는지 진행 과정에 따라 역할과 방식을 유연하게 바꾸는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_104", stage = 3, dimensionId = "romance",
            facetName = "새로운 경험의 가치 발견", primaryAxis = "SN",
            measurementFocus = "경험 평가에서 구체적 성취·감각과 의미·관점 확장 중 주목",
            prompt = "새로운 활동을 시도한 뒤 그 경험이 가치 있었다고 판단하는 기준은 무엇인가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실제로 해낸 일과 눈에 보이는 결과가 남았는지 본다", 2, setOf("tangible_result")),
                CoreDnaNbtiDraftOption(2, "새로운 기술이나 실질적인 경험을 얻었는지 살핀다", 1, setOf("skill_gain")),
                CoreDnaNbtiDraftOption(3, "관계와 자신에 대한 이해가 넓어졌는지 생각한다", 0, setOf("relational_insight")),
                CoreDnaNbtiDraftOption(4, "이전에는 몰랐던 관점과 삶의 가능성을 발견했는지 본다", -1, setOf("new_worldview")),
                CoreDnaNbtiDraftOption(5, "구체적 성취와 내면의 확장을 함께 평가한다", 0, setOf("integrated_value"))
            ),
            reportRationale = "경험 평가에서 구체적 성취·감각과 의미·관점 확장 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_105", stage = 3, dimensionId = "romance",
            facetName = "경험에 투자하는 판단", primaryAxis = "TF",
            measurementFocus = "투자 판단의 효용·비용과 정서적 의미·관계 가치 중 중심",
            prompt = "시간과 비용을 들여 특별한 경험을 선택할 때 무엇을 우선하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "비용 대비 얻을 수 있는 가치와 결과를 따진다", 2, setOf("cost_benefit")),
                CoreDnaNbtiDraftOption(2, "장기적으로 도움이 되는 경험인지 판단한다", 1, setOf("long_term_utility")),
                CoreDnaNbtiDraftOption(3, "함께하는 사람에게 줄 즐거움과 의미를 고려한다", 0, setOf("shared_enjoyment")),
                CoreDnaNbtiDraftOption(4, "오래 기억할 추억과 정서적 가치를 우선한다", -1, setOf("memory_value")),
                CoreDnaNbtiDraftOption(5, "현실적인 비용과 관계에 남길 의미를 함께 비교한다", 0, setOf("integrated_investment"))
            ),
            reportRationale = "투자 판단의 효용·비용과 정서적 의미·관계 가치 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_106", stage = 3, dimensionId = "romance",
            facetName = "경험 계획의 수정 범위", primaryAxis = "JP",
            measurementFocus = "기존 계획 유지와 새로운 기회에 따른 재설계 중 선호",
            prompt = "함께 준비한 특별한 경험에 예상치 못한 기회가 생기면 어떻게 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "준비한 계획을 유지하고 기회는 다음으로 미룬다", 2, setOf("plan_preservation")),
                CoreDnaNbtiDraftOption(2, "핵심 일정은 지키며 일부만 바꿀 수 있는지 본다", 1, setOf("partial_revision")),
                CoreDnaNbtiDraftOption(3, "새 기회가 주는 이점을 비교해 계획을 조정한다", 0, setOf("benefit_comparison")),
                CoreDnaNbtiDraftOption(4, "새로운 기회가 생기면 기존 계획을 과감히 바꾼다", -1, setOf("opportunity_shift")),
                CoreDnaNbtiDraftOption(5, "준비한 노력과 새 기회의 가치를 함께 비교해 결정한다", 0, setOf("integrated_adaptation"))
            ),
            reportRationale = "기존 계획 유지와 새로운 기회에 따른 재설계 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_107", stage = 3, dimensionId = "decision",
            facetName = "판단 기준의 우선순위 설정", primaryAxis = "TF",
            measurementFocus = "판단 기준의 논리적 우선순위와 사람별 가치·정서 고려 중 중심",
            prompt = "여러 기준이 서로 다른 결론을 가리킬 때 어떤 방식으로 선택하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "가장 중요한 객관적 기준을 정해 나머지를 평가한다", 2, setOf("criterion_hierarchy")),
                CoreDnaNbtiDraftOption(2, "기준별 가중치를 정하고 일관되게 비교한다", 1, setOf("weighted_analysis")),
                CoreDnaNbtiDraftOption(3, "결과와 관련된 사람들의 상황을 함께 반영한다", 0, setOf("stakeholder_context")),
                CoreDnaNbtiDraftOption(4, "누구에게 어떤 의미인지에 따라 기준의 중요도를 조정한다", -1, setOf("meaning_sensitive")),
                CoreDnaNbtiDraftOption(5, "공통 기준을 세우되 개인적 영향도 함께 반영한다", 0, setOf("integrated_criteria"))
            ),
            reportRationale = "판단 기준의 논리적 우선순위와 사람별 가치·정서 고려 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_108", stage = 3, dimensionId = "decision",
            facetName = "선택지의 확장과 구체화", primaryAxis = "SN",
            measurementFocus = "기존 선택지의 현실적 비교와 새로운 대안·가능성 탐색 중 중심",
            prompt = "선택지가 제한적이라고 느껴질 때 어떻게 접근하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "주어진 선택지의 조건과 결과를 자세히 비교한다", 2, setOf("given_options")),
                CoreDnaNbtiDraftOption(2, "현재 가능한 범위에서 가장 나은 대안을 찾는다", 1, setOf("feasible_alternative")),
                CoreDnaNbtiDraftOption(3, "문제의 조건을 바꾸면 다른 선택지가 있는지 생각한다", 0, setOf("reframe_conditions")),
                CoreDnaNbtiDraftOption(4, "아직 보이지 않는 새로운 방향과 가능성을 상상한다", -1, setOf("novel_possibility")),
                CoreDnaNbtiDraftOption(5, "기존 대안을 검토하면서 선택의 틀 자체도 확장한다", 0, setOf("dual_search"))
            ),
            reportRationale = "기존 선택지의 현실적 비교와 새로운 대안·가능성 탐색 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_109", stage = 3, dimensionId = "decision",
            facetName = "결정 실행의 책임감", primaryAxis = "JP",
            measurementFocus = "실행의 단계·일정 관리와 상황 반응·유연한 조정 중 선호",
            prompt = "결정한 일을 실제로 실행할 때 어떤 방식이 가장 잘 맞나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "실행 순서와 완료 시점을 정해 진행한다", 2, setOf("execution_sequence")),
                CoreDnaNbtiDraftOption(2, "중간 목표를 설정하고 진행 상황을 확인한다", 1, setOf("milestone_tracking")),
                CoreDnaNbtiDraftOption(3, "상황을 보며 필요한 일부터 처리한다", 0, setOf("situational_execution")),
                CoreDnaNbtiDraftOption(4, "계획보다 흐름과 기회에 맞춰 실행한다", -1, setOf("opportunity_driven")),
                CoreDnaNbtiDraftOption(5, "핵심 목표와 점검 기준은 두고 방법은 조정한다", -2, setOf("goal_flexibility"))
            ),
            reportRationale = "실행의 단계·일정 관리와 상황 반응·유연한 조정 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_110", stage = 3, dimensionId = "social",
            facetName = "낯선 집단에서의 첫 참여", primaryAxis = "EI",
            measurementFocus = "초기 참여에서 적극적 교류와 관찰 후 선택적 접근 중 선호",
            prompt = "처음 참여하는 모임에서 관계를 시작할 때 어떤 방식이 편안한가요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "먼저 여러 사람에게 말을 걸며 분위기에 참여한다", 2, setOf("broad_initiation")),
                CoreDnaNbtiDraftOption(2, "관심 있는 사람과 대화를 시작해 연결을 넓힌다", 1, setOf("selective_initiation")),
                CoreDnaNbtiDraftOption(3, "분위기와 사람들을 살핀 뒤 자연스럽게 참여한다", 0, setOf("situational_entry")),
                CoreDnaNbtiDraftOption(4, "조용히 관찰하며 편안한 사람을 찾는다", -1, setOf("quiet_observation")),
                CoreDnaNbtiDraftOption(5, "처음에는 살피고 익숙해지면 적극적으로 교류한다", 0, setOf("gradual_engagement"))
            ),
            reportRationale = "초기 참여에서 적극적 교류와 관찰 후 선택적 접근 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_111", stage = 3, dimensionId = "social",
            facetName = "사회적 소속의 의미 해석", primaryAxis = "SN",
            measurementFocus = "소속감의 구체적 참여 경험과 공유 가치·미래 방향 중 주목",
            prompt = "어떤 집단에 소속감을 느끼게 되는 이유를 어떻게 이해하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "함께 활동하고 일상을 나누는 경험이 쌓이기 때문이다", 2, setOf("shared_activity")),
                CoreDnaNbtiDraftOption(2, "서로 실제로 도움을 주고받기 때문이다", 1, setOf("mutual_support")),
                CoreDnaNbtiDraftOption(3, "공통된 관심과 반복되는 관계 패턴이 있기 때문이다", 0, setOf("common_interest")),
                CoreDnaNbtiDraftOption(4, "삶을 바라보는 가치와 앞으로의 방향이 맞기 때문이다", -1, setOf("shared_vision")),
                CoreDnaNbtiDraftOption(5, "공동 경험과 공유하는 가치가 함께 있을 때 소속감을 느낀다", 0, setOf("integrated_belonging"))
            ),
            reportRationale = "소속감의 구체적 참여 경험과 공유 가치·미래 방향 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_112", stage = 3, dimensionId = "play",
            facetName = "함께하는 놀이에서 공정함과 배려를 판단하는 기준", primaryAxis = "TF",
            measurementFocus = "여럿이 함께하는 놀이에서 규칙의 공정성과 참여자의 감정·소속감을 어떻게 함께 고려하는지 살핀다.",
            prompt = "여럿이 함께하는 놀이에서 한 사람이 불편하거나 소외되는 상황이 생기면 어떻게 판단하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "모두에게 동일한 규칙이 적용되는지 먼저 확인한다", 2, setOf("equal_rules")),
                CoreDnaNbtiDraftOption(2, "규칙을 지키면서 참여 기회를 공평하게 조정한다", 1, setOf("fair_participation")),
                CoreDnaNbtiDraftOption(3, "놀이의 즐거움과 구성원들의 관계를 함께 살핀다", 0, setOf("shared_enjoyment")),
                CoreDnaNbtiDraftOption(4, "소외된 사람이 느끼는 감정을 우선적으로 살핀다", -1, setOf("emotional_inclusion")),
                CoreDnaNbtiDraftOption(5, "공정한 규칙과 누구나 즐길 수 있는 분위기를 함께 만든다", 0, setOf("integrated_fairness"))
            ),
            reportRationale = "공동 놀이에서 규칙의 일관성과 공정성, 참여자의 감정과 소속감을 어떤 기준으로 조정하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_113", stage = 3, dimensionId = "future",
            facetName = "미래의 공동 활동을 지속시키는 운영 구조", primaryAxis = "JP",
            measurementFocus = "장기간 지속할 공동 활동을 위해 정기 일정과 역할을 설정하는지 참여자의 상황에 맞춰 운영 방식을 조정하는지 살핀다.",
            prompt = "앞으로도 오래 이어가고 싶은 공동 활동이나 모임이 있다면 어떻게 운영하는 것이 좋다고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "정기 일정과 참여 기준을 미리 정해둔다", 2, setOf("fixed_schedule")),
                CoreDnaNbtiDraftOption(2, "역할과 준비 사항을 나누고 주기적으로 점검한다", 1, setOf("shared_operations")),
                CoreDnaNbtiDraftOption(3, "기본 운영 원칙만 두고 세부 일정은 조정한다", 0, setOf("flexible_operations")),
                CoreDnaNbtiDraftOption(4, "참여자의 상황에 따라 모임 방식과 빈도를 바꾼다", -1, setOf("adaptive_format")),
                CoreDnaNbtiDraftOption(5, "정해진 운영 방식보다 자발성과 자연스러운 참여를 중시한다", -2, setOf("spontaneous_participation"))
            ),
            reportRationale = "장기적인 공동 활동을 지속할 때 운영 구조와 역할을 사전에 정하는지 참여 상황과 변화에 맞춰 유연하게 운영하는지 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_114", stage = 3, dimensionId = "care",
            facetName = "배려 행동의 효과 확인", primaryAxis = "SN",
            measurementFocus = "도움의 효과에서 즉각적 결과와 장기적 변화·잠재 욕구 충족 중 주목",
            prompt = "상대에게 도움이 되었는지 확인할 때 무엇을 살피나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대의 상황이 실제로 나아졌는지 확인한다", 2, setOf("immediate_outcome")),
                CoreDnaNbtiDraftOption(2, "문제가 해결되거나 부담이 줄었는지 살핀다", 1, setOf("burden_reduction")),
                CoreDnaNbtiDraftOption(3, "시간이 지나도 도움이 지속되는지 관찰한다", 0, setOf("lasting_effect")),
                CoreDnaNbtiDraftOption(4, "상대가 스스로 성장하거나 선택할 힘을 얻었는지 생각한다", -1, setOf("empowerment")),
                CoreDnaNbtiDraftOption(5, "당장의 효과와 장기적인 자립·변화를 함께 본다", 0, setOf("integrated_impact"))
            ),
            reportRationale = "도움의 효과에서 즉각적 결과와 장기적 변화·잠재 욕구 충족 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_115", stage = 3, dimensionId = "care",
            facetName = "배려의 우선순위와 원칙", primaryAxis = "TF",
            measurementFocus = "지원 배분에서 긴급도·공정성 기준과 개인별 취약성·정서적 필요 중 중심",
            prompt = "여러 사람이 동시에 도움을 요청하면 어떤 기준으로 우선순위를 정하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "긴급성과 실제 피해 규모를 기준으로 정한다", 2, setOf("urgency_scale")),
                CoreDnaNbtiDraftOption(2, "같은 기준을 적용해 공정하게 순서를 정한다", 1, setOf("equal_process")),
                CoreDnaNbtiDraftOption(3, "상황의 심각성과 각자의 부담을 함께 비교한다", 0, setOf("contextual_priority")),
                CoreDnaNbtiDraftOption(4, "가장 취약하거나 정서적으로 힘든 사람을 먼저 돕는다", -1, setOf("vulnerability_focus")),
                CoreDnaNbtiDraftOption(5, "객관적 긴급도와 개인별 필요를 함께 반영한다", 0, setOf("integrated_allocation"))
            ),
            reportRationale = "지원 배분에서 긴급도·공정성 기준과 개인별 취약성·정서적 필요 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_116", stage = 3, dimensionId = "care",
            facetName = "공동체 기여의 지속 구조", primaryAxis = "JP",
            measurementFocus = "지속 기여에서 역할·주기 구조와 상황별 자발적 참여 중 선호",
            prompt = "오랫동안 다른 사람을 돕거나 공동체에 기여하려면 어떻게 해야 한다고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "정기적인 역할과 참여 시간을 정해 유지한다", 2, setOf("scheduled_contribution")),
                CoreDnaNbtiDraftOption(2, "기여 목표와 점검 주기를 마련한다", 1, setOf("goal_review")),
                CoreDnaNbtiDraftOption(3, "필요가 생길 때마다 가능한 만큼 참여한다", 0, setOf("responsive_contribution")),
                CoreDnaNbtiDraftOption(4, "정해진 책임 없이 관심이 생기는 일에 자유롭게 참여한다", -1, setOf("voluntary_participation")),
                CoreDnaNbtiDraftOption(5, "기본적인 참여 약속은 두고 상황에 따라 기여를 조정한다", -2, setOf("sustainable_flexibility"))
            ),
            reportRationale = "지속 기여에서 역할·주기 구조와 상황별 자발적 참여 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_117", stage = 3, dimensionId = "stress",
            facetName = "스트레스 원인의 층위 분석", primaryAxis = "SN",
            measurementFocus = "직접 원인과 연쇄적 패턴·시스템적 의미 중 주목",
            prompt = "한 가지 문제로 시작된 스트레스가 다른 영역까지 번질 때 어떻게 이해하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "처음 스트레스를 만든 사건을 구체적으로 확인한다", 2, setOf("trigger_identification")),
                CoreDnaNbtiDraftOption(2, "영향을 받은 생활 영역과 변화를 하나씩 정리한다", 1, setOf("impact_mapping")),
                CoreDnaNbtiDraftOption(3, "문제들이 서로 영향을 주는 반복 구조를 찾는다", 0, setOf("feedback_pattern")),
                CoreDnaNbtiDraftOption(4, "현재 스트레스가 삶의 방향이나 가치와 어떻게 연결되는지 본다", -1, setOf("life_context")),
                CoreDnaNbtiDraftOption(5, "직접 원인과 파급 경로, 더 큰 의미를 함께 살핀다", -2, setOf("multilevel_analysis"))
            ),
            reportRationale = "직접 원인과 연쇄적 패턴·시스템적 의미 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_118", stage = 3, dimensionId = "stress",
            facetName = "스트레스 상황의 책임 판단", primaryAxis = "TF",
            measurementFocus = "행동 책임과 상황 이해·정서적 회복의 균형",
            prompt = "스트레스 때문에 상대에게 날카롭게 반응했을 때 무엇을 우선하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "스트레스와 무관하게 내 행동에 책임을 진다", 2, setOf("behavioral_accountability")),
                CoreDnaNbtiDraftOption(2, "잘못한 표현을 인정하고 구체적으로 사과한다", 1, setOf("direct_apology")),
                CoreDnaNbtiDraftOption(3, "상황의 부담과 상대가 받은 영향을 함께 설명한다", 0, setOf("contextual_ownership")),
                CoreDnaNbtiDraftOption(4, "서로의 감정을 진정시키고 이해하는 것을 먼저 한다", -1, setOf("mutual_soothing")),
                CoreDnaNbtiDraftOption(5, "행동 책임을 분명히 하면서 스트레스 원인과 회복을 함께 다룬다", 0, setOf("integrated_repair"))
            ),
            reportRationale = "행동 책임과 상황 이해·정서적 회복의 균형를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_119", stage = 3, dimensionId = "stress",
            facetName = "위기 대응의 통제 수준", primaryAxis = "JP",
            measurementFocus = "위기 관리에서 최소 통제 구조와 개방적 적응 중 선호",
            prompt = "통제할 수 없는 변수가 많은 상황에서 어떻게 대응하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "통제 가능한 항목을 구분하고 대응 계획을 세운다", 2, setOf("control_mapping")),
                CoreDnaNbtiDraftOption(2, "핵심 절차와 점검 시점을 정해 불확실성을 관리한다", 1, setOf("contingency_structure")),
                CoreDnaNbtiDraftOption(3, "상황이 바뀔 때마다 대응 방식을 조정한다", 0, setOf("iterative_adaptation")),
                CoreDnaNbtiDraftOption(4, "계획을 최소화하고 나타나는 상황에 즉시 반응한다", -1, setOf("responsive_action")),
                CoreDnaNbtiDraftOption(5, "핵심 안전 기준은 정하고 나머지는 유연하게 대응한다", -2, setOf("minimum_structure"))
            ),
            reportRationale = "위기 관리에서 최소 통제 구조와 개방적 적응 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_120", stage = 3, dimensionId = "intimacy",
            facetName = "자기 개방의 깊이를 결정하는 단서", primaryAxis = "SN",
            measurementFocus = "개방 판단에서 실제 반응·행동 증거와 관계의 장기 패턴·잠재적 수용성 중 주목",
            prompt = "상대에게 더 깊은 개인사를 공유해도 될지 판단할 때 무엇을 살피나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대가 이전에 내 이야기를 어떻게 다뤘는지 확인한다", 2, setOf("past_response")),
                CoreDnaNbtiDraftOption(2, "비밀과 약속을 실제로 지키는 행동을 본다", 1, setOf("confidentiality_evidence")),
                CoreDnaNbtiDraftOption(3, "시간이 지나며 형성된 신뢰의 패턴을 살핀다", 0, setOf("trust_pattern")),
                CoreDnaNbtiDraftOption(4, "상대가 나의 복잡한 면까지 이해할 가능성을 생각한다", -1, setOf("acceptance_potential")),
                CoreDnaNbtiDraftOption(5, "구체적인 신뢰 행동과 관계의 깊이를 함께 판단한다", 0, setOf("integrated_disclosure"))
            ),
            reportRationale = "개방 판단에서 실제 반응·행동 증거와 관계의 장기 패턴·잠재적 수용성 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_121", stage = 3, dimensionId = "intimacy",
            facetName = "친밀감과 솔직함의 책임", primaryAxis = "TF",
            measurementFocus = "진실 공개의 원칙과 타인의 권리·정서적 영향 중 중심",
            prompt = "깊은 관계에서 자신의 진실을 모두 말하는 것이 항상 옳다고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "중요한 사실은 관계의 신뢰를 위해 숨기지 않아야 한다", 2, setOf("truth_obligation")),
                CoreDnaNbtiDraftOption(2, "상대가 알아야 할 정보와 사생활을 구분해야 한다", 1, setOf("privacy_boundary")),
                CoreDnaNbtiDraftOption(3, "진실성과 상대가 감당할 수 있는 상황을 함께 고려한다", 0, setOf("contextual_honesty")),
                CoreDnaNbtiDraftOption(4, "상처만 줄 수 있는 정보는 공유 목적을 신중히 판단한다", -1, setOf("purposeful_disclosure")),
                CoreDnaNbtiDraftOption(5, "정직의 책임과 상대의 권리·정서적 안전을 함께 고려한다", -2, setOf("ethical_intimacy"))
            ),
            reportRationale = "진실 공개의 원칙과 타인의 권리·정서적 영향 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_122", stage = 3, dimensionId = "intimacy",
            facetName = "친밀한 시간의 구조와 여백", primaryAxis = "JP",
            measurementFocus = "친밀한 시간의 사전 약속과 자연스러운 흐름 중 선호",
            prompt = "가까운 사람과 깊은 시간을 보내는 방식을 어떻게 정하는 것이 좋나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "함께할 시간과 활동을 미리 계획한다", 2, setOf("planned_intimacy")),
                CoreDnaNbtiDraftOption(2, "정기적인 시간을 확보하고 세부는 조정한다", 1, setOf("regular_time")),
                CoreDnaNbtiDraftOption(3, "시간을 정해두되 무엇을 할지는 그때 결정한다", 0, setOf("open_activity")),
                CoreDnaNbtiDraftOption(4, "계획 없이 자연스럽게 함께하는 시간을 선호한다", -1, setOf("organic_presence")),
                CoreDnaNbtiDraftOption(5, "만날 시간은 약속하되 그 안의 흐름은 자유롭게 둔다", -2, setOf("bounded_spontaneity"))
            ),
            reportRationale = "친밀한 시간의 사전 약속과 자연스러운 흐름 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_123", stage = 3, dimensionId = "values",
            facetName = "원칙을 타인에게 설명하는 방식", primaryAxis = "EI",
            measurementFocus = "가치 설명에서 대화적 탐색과 개인적 논리 구성 중 비중",
            prompt = "자신의 원칙을 상대가 이해하지 못할 때 어떻게 설명하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "상대와 대화하며 서로 다른 관점을 확인한다", 2, setOf("dialogic_values")),
                CoreDnaNbtiDraftOption(2, "질문을 주고받으며 원칙의 의미를 함께 정리한다", 1, setOf("shared_definition")),
                CoreDnaNbtiDraftOption(3, "내가 중요하게 여기는 이유를 먼저 정리한다", 0, setOf("private_reasoning")),
                CoreDnaNbtiDraftOption(4, "충분히 생각한 뒤 핵심 논거를 설명한다", -1, setOf("prepared_argument")),
                CoreDnaNbtiDraftOption(5, "상대와 대화하되 내 기준을 정리할 시간도 확보한다", 0, setOf("dual_value_explanation"))
            ),
            reportRationale = "가치 설명에서 대화적 탐색과 개인적 논리 구성 중 어느 쪽에 더 무게를 두는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_124", stage = 3, dimensionId = "values",
            facetName = "가치와 행동의 불일치 해석", primaryAxis = "SN",
            measurementFocus = "표면적 불일치의 구체 사례와 내적 갈등·패턴 중 주목",
            prompt = "누군가 말하는 가치와 실제 행동이 다를 때 무엇을 통해 이해하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "말과 다른 행동이 실제로 무엇인지 확인한다", 2, setOf("behavior_gap")),
                CoreDnaNbtiDraftOption(2, "어떤 상황에서 불일치가 생기는지 살핀다", 1, setOf("situational_gap")),
                CoreDnaNbtiDraftOption(3, "반복되는 행동에서 우선순위가 무엇인지 추론한다", 0, setOf("priority_inference")),
                CoreDnaNbtiDraftOption(4, "말로 표현한 가치와 내면의 갈등이 어떻게 다른지 생각한다", -1, setOf("inner_conflict")),
                CoreDnaNbtiDraftOption(5, "구체적인 행동과 반복 패턴, 내적 이유를 함께 살핀다", 0, setOf("integrated_value_reading"))
            ),
            reportRationale = "표면적 불일치의 구체 사례와 내적 갈등·패턴 중 무엇에 더 주목하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_125", stage = 3, dimensionId = "values",
            facetName = "가치 판단에서 타협의 한계", primaryAxis = "TF",
            measurementFocus = "가치 타협에서 일관된 원칙과 관계적 필요·상호 존중 중 중심",
            prompt = "중요한 가치에 대해 타협해야 하는 상황에서 어디까지 양보할 수 있나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "핵심 가치와 충돌하면 타협하지 않는다", 2, setOf("nonnegotiable_value")),
                CoreDnaNbtiDraftOption(2, "실행 방식은 조정해도 원칙의 기준은 지킨다", 1, setOf("principle_preservation")),
                CoreDnaNbtiDraftOption(3, "서로의 핵심 가치를 확인해 양립 가능한 지점을 찾는다", 0, setOf("mutual_compatibility")),
                CoreDnaNbtiDraftOption(4, "관계와 상호 존중을 위해 일부 가치 표현을 양보할 수 있다", -1, setOf("relational_concession")),
                CoreDnaNbtiDraftOption(5, "핵심 가치를 지키면서 상대의 가치도 존중할 수 있는 범위를 찾는다", -2, setOf("respectful_boundary"))
            ),
            reportRationale = "가치 타협에서 일관된 원칙과 관계적 필요·상호 존중 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_126", stage = 3, dimensionId = "repair",
            facetName = "상처 회복의 개인차 이해", primaryAxis = "EI",
            measurementFocus = "회복 속도 조율에서 대화적 확인과 개인적 처리 시간 중 비중",
            prompt = "상대와 자신이 상처를 회복하는 속도가 다를 때 어떻게 소통하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "자주 대화하며 서로의 상태를 확인한다", 2, setOf("frequent_checkin")),
                CoreDnaNbtiDraftOption(2, "상대의 회복 속도에 맞춰 표현과 행동을 조정한다", 1, setOf("responsive_pacing")),
                CoreDnaNbtiDraftOption(3, "각자 필요한 시간을 가진 뒤 상태를 공유한다", 0, setOf("separate_time")),
                CoreDnaNbtiDraftOption(4, "혼자 충분히 회복한 다음 관계 논의를 시작한다", -1, setOf("private_recovery")),
                CoreDnaNbtiDraftOption(5, "연결을 유지하면서 각자에게 필요한 회복 시간을 보장한다", -2, setOf("connected_space"))
            ),
            reportRationale = "회복 속도 조율에서 대화적 확인과 개인적 처리 시간 중 어느 쪽에 더 무게를 두는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_127", stage = 3, dimensionId = "repair",
            facetName = "관계 학습의 일반화", primaryAxis = "SN",
            measurementFocus = "학습 전이에서 구체 사례의 재현과 원리·패턴의 일반화 중 중심",
            prompt = "한 관계에서 배운 점을 다른 상황에도 적용할 때 무엇을 중심으로 하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "비슷한 상황에서 이전에 효과가 있었던 행동을 적용한다", 2, setOf("case_reuse")),
                CoreDnaNbtiDraftOption(2, "상황의 공통 조건을 확인해 경험을 활용한다", 1, setOf("condition_matching")),
                CoreDnaNbtiDraftOption(3, "여러 경험에서 반복되는 원리를 찾아 적용한다", 0, setOf("principle_transfer")),
                CoreDnaNbtiDraftOption(4, "경험의 근본 의미를 이해해 새로운 상황에 맞게 해석한다", -1, setOf("meaning_transfer")),
                CoreDnaNbtiDraftOption(5, "구체 사례를 참고하되 공통 원리와 맥락을 함께 고려한다", -2, setOf("contextual_learning"))
            ),
            reportRationale = "학습 전이에서 구체 사례의 재현과 원리·패턴의 일반화 중 무엇을 우선하는지를 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_128", stage = 3, dimensionId = "repair",
            facetName = "변화 약속의 점검 시점과 실행 기준", primaryAxis = "JP",
            measurementFocus = "관계 변화 약속을 구체적인 행동·점검 시점·진행 기준으로 관리하는지 실제 변화에 맞춰 기준을 조정하는지 살핀다.",
            prompt = "서로 변화하기로 약속한 뒤 실제 진전을 어떻게 확인하고 관리하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "변화할 행동과 확인 시점을 구체적으로 합의한다", 2, setOf("defined_behavior")),
                CoreDnaNbtiDraftOption(2, "정기적으로 진행 상황을 돌아보고 약속을 점검한다", 1, setOf("scheduled_review")),
                CoreDnaNbtiDraftOption(3, "핵심 방향을 정하고 구체적인 기준은 상황에 맞춰 조정한다", 0, setOf("flexible_criteria")),
                CoreDnaNbtiDraftOption(4, "변화가 나타나는 과정을 지켜보며 필요할 때 논의한다", -1, setOf("ongoing_observation")),
                CoreDnaNbtiDraftOption(5, "정해진 평가보다 서로의 체감과 관계의 흐름을 중시한다", -2, setOf("relational_feedback"))
            ),
            reportRationale = "변화 약속을 실행할 때 구체적인 행동과 점검 기준을 구조화하는지 실제 변화와 관계의 흐름에 맞춰 유연하게 조정하는지 해석한다."
        )
    )

    val allDrafts: List<CoreDnaNbtiDraftQuestion>
        get() = baseDrafts + relationshipDrafts + deepDrafts

    init {
        val dimensions = setOf(
            "emotion", "conflict", "affection", "independence",
            "communication", "trust", "romance", "decision",
            "future", "social", "care", "stress",
            "intimacy", "values", "repair", "play"
        )
        require(allDrafts.size == TOTAL_TARGET) {
            "The draft bank must contain exactly 192 questions."
        }
        require(allDrafts.map { it.id }.distinct().size == allDrafts.size) {
            "Draft question IDs must be unique across all stages."
        }
        require(baseDrafts.all { it.stage == 1 && it.options.size == 5 } &&
            relationshipDrafts.all { it.stage == 2 && it.options.size == 5 } &&
            deepDrafts.all { it.stage == 3 && it.options.size == 5 }) {
            "Every draft question must belong to its correct stage and have exactly five options."
        }
        require(allDrafts.all { it.primaryAxis in setOf("EI", "SN", "TF", "JP") }) {
            "Unknown NBTI axis in draft question."
        }
        require(allDrafts.all { question ->
            question.options.map { it.value }.toSet() == setOf(1, 2, 3, 4, 5) &&
                question.options.all { it.evidenceTags.isNotEmpty() && it.nbtiSignal in -2..2 } &&
                question.prompt.isNotBlank() &&
                question.facetName.isNotBlank() &&
                question.measurementFocus.isNotBlank() &&
                question.reportRationale.isNotBlank()
        }) {
            "Every question must have five ordered answer values and complete evidence metadata."
        }
        require(baseDrafts.groupingBy { it.primaryAxis }.eachCount() ==
            mapOf("EI" to 4, "SN" to 4, "TF" to 4, "JP" to 4)) {
            "Base questions must be balanced across the four NBTI axes."
        }
        require(relationshipDrafts.groupingBy { it.primaryAxis }.eachCount() ==
            mapOf("EI" to 12, "SN" to 12, "TF" to 12, "JP" to 12)) {
            "Relationship questions must be balanced across the four NBTI axes."
        }
        require(deepDrafts.groupingBy { it.primaryAxis }.eachCount() ==
            mapOf("EI" to 32, "SN" to 32, "TF" to 32, "JP" to 32)) {
            "Deep questions must be balanced across the four NBTI axes."
        }
        require(deepDrafts.groupingBy { it.dimensionId }.eachCount() ==
            dimensions.associateWith { 8 }) {
            "Deep questions must cover all 16 CORE DNA dimensions with eight questions each."
        }
    }
}
