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
)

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
)

object CoreDnaNbtiQuestionDesign {
    const val TOTAL_TARGET = 192
    const val BASE_TARGET = 16
    const val RELATIONSHIP_TARGET = 48
    const val DEEP_TARGET = 128

    // Positive signal means the first pole (E/S/T/J); negative means I/N/F/P.
    // Magnitude 2 = stronger behavioral evidence, magnitude 1 = weaker evidence.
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
                CoreDnaNbtiDraftOption(5, "상호작용과 혼자 돌아보는 과정을 함께 활용한다", -2, setOf("dual_cue_processing"))
            ),
            reportRationale = "이 문항은 정서 단서 감지에서 상호작용 중 확인과 독립 관찰·내적 추론의 비중를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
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
                CoreDnaNbtiDraftOption(5, "확인된 상황을 바탕으로 반복되는 맥락까지 함께 살핀다", -2, setOf("integrated_emotion_cues"))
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
                CoreDnaNbtiDraftOption(5, "내 감정의 진실성과 상대에게 미칠 영향을 함께 고려한다", -2, setOf("integrated_expression"))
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
            reportRationale = "이 문항은 반복 갈등 분석에서 구체적 사건·행동과 구조·패턴·숨은 전제 중 주목를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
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
                CoreDnaNbtiDraftOption(5, "실질적인 기여와 개인적인 의미를 모두 인정받을 때", -2, setOf("integrated_validation"))
            ),
            reportRationale = "이 문항은 인정 경험에서 능력·성과의 객관적 확인과 개인적 의미·정서적 수용 중 중심를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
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
                CoreDnaNbtiDraftOption(5, "구체적인 행동을 확인하면서 장기적인 일관성도 함께 본다", -2, setOf("integrated_trust_cues"))
            ),
            reportRationale = "이 문항은 애정·안정 판단에서 관찰 가능한 행동과 장기 패턴·상징적 의미 중 주목를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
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
            reportRationale = "이 문항은 자율성 조정에서 일관된 권리·원칙과 정서적 배려·관계적 영향 중 중심를 중심으로 해석하며, 선택지의 방향과 중간 응답을 구분해 개인의 관계 행동 근거로 활용한다."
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
                CoreDnaNbtiDraftOption(5, "구체적인 공통점과 앞으로 이어질 수 있는 관심을 함께 본다", -2, setOf("integrated_social_cues"))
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
                CoreDnaNbtiDraftOption(5, "직접 들은 내용과 비언어적·맥락적 단서를 종합한다", -2, setOf("integrated_cues"))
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
                CoreDnaNbtiDraftOption(5, "표현의 필요성과 관계에 미칠 영향을 함께 따져 결정한다", -2, setOf("integrated_judgment"))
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
                CoreDnaNbtiDraftOption(5, "개별 경험을 모아 장기적인 패턴과 의미를 함께 파악한다", -2, setOf("integrated_pattern"))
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
            reportRationale = "책임 인정과 조정 과정에서 대화적 상호작용과 독립적 숙고의 비중를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
            facetName = "인정 욕구가 충족되지 않을 때의 해석", primaryAxis = "SN",
            measurementFocus = "현재의 구체적 반응과 반복되는 관계 패턴·숨은 기대 중 주목",
            prompt = "상대가 자신의 노력을 알아주지 않는다고 느낄 때 그 이유를 어떻게 파악하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "최근 어떤 행동이 인정받지 못했는지 확인한다", 2, setOf("specific_incident")),
                CoreDnaNbtiDraftOption(2, "상대가 실제로 표현한 말과 반응을 살핀다", 1, setOf("explicit_feedback")),
                CoreDnaNbtiDraftOption(3, "이전에도 비슷한 일이 반복됐는지 돌아본다", 0, setOf("repeated_experience")),
                CoreDnaNbtiDraftOption(4, "서로 기대하는 인정의 의미가 다른 것은 아닌지 생각한다", -1, setOf("implicit_expectation")),
                CoreDnaNbtiDraftOption(5, "구체적인 사례와 관계 속 기대의 차이를 함께 살핀다", -2, setOf("integrated_expectation"))
            ),
            reportRationale = "현재의 구체적 반응과 반복되는 관계 패턴·숨은 기대 중 주목를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "대화로 확인한 뒤 혼자 안정감을 회복하는 시간을 갖는다", -2, setOf("combined_regulation"))
            ),
            reportRationale = "정서 안정에서 타인과의 확인·공유와 내적 자기 조절의 비중를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "현실적인 선택권과 장기적인 자기 성장 가능성을 함께 본다", -2, setOf("integrated_autonomy"))
            ),
            reportRationale = "독립성의 구체적 생활 조건과 추상적 가치·가능성 중 주목를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
            reportRationale = "복합 상황 설명에서 시간순 사실과 구체 사례 또는 개념·패턴·핵심 의미 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "실질적인 책임 이행과 관계를 향한 진정성을 함께 평가한다", -2, setOf("integrated_trust"))
            ),
            reportRationale = "신뢰 회복에서 검증 가능한 책임 이행과 정서적 진정성·관계 의미 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_012", stage = 3, dimensionId = "trust",
            facetName = "신뢰 형성의 장기적 증거", primaryAxis = "SN",
            measurementFocus = "신뢰의 구체적 반복 행동과 보이지 않는 일관성·관계의 의미 중 주목",
            prompt = "시간이 흐르며 신뢰가 깊어지는 관계에는 어떤 특징이 있다고 생각하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "작은 약속을 꾸준히 지키는 행동이 쌓인다", 2, setOf("small_commitments")),
                CoreDnaNbtiDraftOption(2, "어려운 상황에서도 말과 행동이 일치한다", 1, setOf("behavioral_alignment")),
                CoreDnaNbtiDraftOption(3, "시간이 지나도 관계의 태도와 패턴이 안정적이다", 0, setOf("stable_pattern")),
                CoreDnaNbtiDraftOption(4, "서로의 취약함을 이해하고 받아들이는 의미가 깊어진다", -1, setOf("mutual_vulnerability")),
                CoreDnaNbtiDraftOption(5, "일상 행동의 일관성과 서로를 이해하는 깊이가 함께 쌓인다", -2, setOf("integrated_depth"))
            ),
            reportRationale = "신뢰의 구체적 반복 행동과 보이지 않는 일관성·관계의 의미 중 주목를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "함께 회상하는 과정과 개인적인 성찰이 모두 필요하다", -2, setOf("dual_meaning"))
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
                CoreDnaNbtiDraftOption(5, "당장의 결과와 장기적 방향을 함께 검토한다", -2, setOf("integrated_horizon"))
            ),
            reportRationale = "선택 분석에서 구체적 결과와 제약 또는 장기적 파급·가능성 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        ),
        CoreDnaNbtiDraftQuestion(
            id = "core_deep_016", stage = 3, dimensionId = "decision",
            facetName = "결정에 대한 책임과 수정 원칙", primaryAxis = "TF",
            measurementFocus = "결정 수정에서 논리적 성과·책임과 당사자 가치·정서 영향 중 중심",
            prompt = "내린 결정이 예상과 다른 결과를 낳았을 때 무엇을 기준으로 수정하나요?",
            options = listOf(
                CoreDnaNbtiDraftOption(1, "결과가 기준에 미치지 못하면 원인을 분석해 수정한다", 2, setOf("outcome_review")),
                CoreDnaNbtiDraftOption(2, "결정 당시의 근거와 현재 결과를 비교해 책임 있게 판단한다", 1, setOf("accountable_reasoning")),
                CoreDnaNbtiDraftOption(3, "성과와 함께 관련된 사람들의 부담도 평가한다", 0, setOf("human_impact")),
                CoreDnaNbtiDraftOption(4, "누군가에게 중요한 가치가 훼손됐다면 방향을 다시 논의한다", -1, setOf("value_protection")),
                CoreDnaNbtiDraftOption(5, "결과의 타당성과 사람들에게 미친 영향을 함께 고려한다", -2, setOf("integrated_revision"))
            ),
            reportRationale = "결정 수정에서 논리적 성과·책임과 당사자 가치·정서 영향 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
            reportRationale = "관계망 이해에서 직접 관찰되는 역할·교류와 잠재 연결·전체 패턴 중 주목를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "지속 가능한 지원과 상대가 느낄 정서적 영향을 함께 고려한다", -2, setOf("balanced_care"))
            ),
            reportRationale = "도움의 지속 가능성에서 객관적 한계·공정성과 상대의 정서적 필요 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "세부 사실을 확보하면서 전체 흐름과 대안을 함께 살핀다", -2, setOf("dual_focus"))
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
                CoreDnaNbtiDraftOption(5, "현실적인 결과와 정서적 부담을 동시에 검토한다", -2, setOf("integrated_decision"))
            ),
            reportRationale = "피로 상황에서 객관적 기준·결과와 사람의 가치·정서 보호 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "일상의 신뢰와 내면의 이해가 함께 존재하기 때문이다", -2, setOf("integrated_intimacy"))
            ),
            reportRationale = "친밀감 판단에서 반복되는 구체 행동과 내면의 공명·상징적 의미 중 주목를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "구체적인 생활 방식과 근본 가치의 공통점을 함께 살핀다", -2, setOf("integrated_values"))
            ),
            reportRationale = "가치 차이 이해에서 실제 행동·생활 조건과 세계관·잠재적 공통 의미 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "지속적인 행동 변화와 정서적 진정성이 모두 필요하다", -2, setOf("integrated_forgiveness"))
            ),
            reportRationale = "용서·회복 판단에서 검증 가능한 변화와 진정성·정서적 인정 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "직접 만드는 경험과 상상력을 확장하는 과정이 모두 좋다", -2, setOf("integrated_play"))
            ),
            reportRationale = "놀이의 즐거움에서 감각적 완성·실제 경험과 상상·개념적 확장 중 중심를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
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
                CoreDnaNbtiDraftOption(5, "함께 정한 약속의 의미와 새로운 즐거움을 비교해 결정한다", -2, setOf("integrated_commitment"))
            ),
            reportRationale = "즉흥 제안 수용에서 기존 일정 준수와 재조정 가능성 중 선호를 중심으로 구체적 행동 근거와 내적 판단 기준을 함께 해석한다."
        )
    )

    init {
        require((relationshipDrafts + deepDrafts).map { it.id }.distinct().size == relationshipDrafts.size + deepDrafts.size) {
            "Draft question IDs must be unique."
        }
        require(relationshipDrafts.all { it.stage == 2 && it.options.size == 5 } && deepDrafts.all { it.stage == 3 && it.options.size == 5 }) {
            "Every relationship draft must be stage 2 and have exactly five options."
        }
        require((relationshipDrafts + deepDrafts).all { it.primaryAxis in setOf("EI", "SN", "TF", "JP") }) {
            "Unknown NBTI axis in draft question."
        }
        require((relationshipDrafts + deepDrafts).all { q -> q.options.map { it.value }.toSet() == setOf(1, 2, 3, 4, 5) }) {
            "Every question must have answer values 1 through 5."
        }
    }
}
