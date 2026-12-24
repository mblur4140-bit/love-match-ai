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
    )

    init {
        require(relationshipDrafts.map { it.id }.distinct().size == relationshipDrafts.size) {
            "Draft question IDs must be unique."
        }
        require(relationshipDrafts.all { it.stage == 2 && it.options.size == 5 }) {
            "Every relationship draft must be stage 2 and have exactly five options."
        }
        require(relationshipDrafts.all { it.primaryAxis in setOf("EI", "SN", "TF", "JP") }) {
            "Unknown NBTI axis in draft question."
        }
        require(relationshipDrafts.all { q -> q.options.map { it.value }.toSet() == setOf(1, 2, 3, 4, 5) }) {
            "Every question must have answer values 1 through 5."
        }
    }
}
