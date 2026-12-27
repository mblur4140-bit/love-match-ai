// App page: N/A — ACTIVE 21개 검사 공통 이야기·비유 자료 라이브러리
package com.lovematchai

/**
 * A grounded reference story is an optional explanatory analogy, never evidence
 * about the report subject. Composite examples are explicitly fictional everyday
 * situations; historical/classic entries must carry a verifiable source.
 */
internal enum class AssessmentStorySourceKind {
    COMPOSITE_EVERYDAY,
    HISTORICAL,
    CLASSIC_WORK
}

internal enum class AssessmentStoryReferenceKind {
    PERSON,
    SCENE
}

internal data class AssessmentNarrativeStory(
    val id: String,
    val tags: Set<String>,
    val sourceKind: AssessmentStorySourceKind,
    val reference: String,
    val referenceKind: AssessmentStoryReferenceKind,
    val sourceNote: String,
    val difficulty: String,
    val activationCondition: String,
    val additionalBenefit: String,
    val evidenceRequirements: Set<String>,
    val caution: String
)

internal object AssessmentNarrativeStoryCatalog {
    private val stories = listOf(
        story("careful-review", setOf("decision.deliberation", "thinking.analysis", "strength.risk_scan"),
            "회의 전 여러 선택지를 검토하는 사람", "검토 시간이 보장되고 판단 기준이 분명한 상황",
            "놓치기 쉬운 위험과 빠진 조건을 먼저 발견해 실행 후의 수정 비용을 줄인다.",
            setOf("repeated_decision_evidence"), "실제 응답에서 신중함과 위험 검토가 함께 확인될 때만 사용한다."),
        story("slow-start", setOf("execution.start_delay", "thinking.perfectionism", "strength.quality_control"),
            "첫 초안을 오래 다듬는 프로젝트 참여자", "초안과 최종본을 분리하고 중간 점검 시점을 정한 상황",
            "완성도뿐 아니라 오류를 일찍 발견하고 다른 사람도 믿고 활용할 수 있는 결과물을 만든다.",
            setOf("repeated_start_difficulty", "quality_resource_evidence"), "지연의 원인을 완벽주의라고 단정하지 않는다."),
        story("deep-focus", setOf("attention.deep_focus", "strength.persistence", "thinking.special_interest"),
            "한 주제를 오래 파고드는 학습자", "방해가 적고 몰입 시간을 스스로 조절할 수 있는 환경",
            "표면적인 이해를 넘어 복잡한 연결을 찾아 전문성과 독창적인 해결책을 축적한다.",
            setOf("focus_evidence", "context_or_resource_evidence"), "집중의 어려움이나 과몰입 자체를 재능으로 미화하지 않는다."),
        story("sensitive-attunement", setOf("emotion.sensitivity", "relationship.empathy", "strength.emotional_attunement"),
            "대화 중 말투와 표정의 변화를 알아차리는 동료", "상대의 감정을 확인하고 자신의 경계도 표현할 수 있는 관계",
            "갈등이 커지기 전 불편함을 알아차리고 대화를 조정해 신뢰를 쌓는다.",
            setOf("empathy_or_emotion_evidence", "relationship_context_evidence"), "민감성만으로 공감 능력을 추정하지 않는다."),
        story("quiet-listener", setOf("communication.quiet", "relationship.listening", "strength.synthesis"),
            "회의에서 먼저 듣고 마지막에 핵심을 정리하는 구성원", "발언 속도 경쟁보다 충분히 듣고 정리하는 시간이 허용되는 자리",
            "여러 사람의 의견에서 공통점과 빠진 쟁점을 찾아 합의의 질을 높인다.",
            setOf("listening_evidence", "synthesis_resource_evidence"), "말수가 적다는 이유만으로 경청을 단정하지 않는다."),
        story("boundary-care", setOf("relationship.overaccommodation", "relationship.boundaries", "strength.reliable_support"),
            "부탁을 거절하기 어려웠던 사람이 가능한 범위를 먼저 설명하는 장면", "도움을 줄 범위와 자신의 한계를 함께 말하는 연습을 한 상황",
            "배려를 오래 지속하면서도 약속을 지키고 관계의 피로를 줄인다.",
            setOf("accommodation_evidence", "boundary_or_self_regulation_evidence"), "거절 어려움을 이타심으로 단정하지 않는다.",
            AssessmentStoryReferenceKind.SCENE),
        story("adaptable-planner", setOf("planning.rigidity", "planning.flexibility", "strength.contingency"),
            "여행 계획에 대안 경로를 함께 준비하는 사람", "핵심 일정은 정하되 변수가 생길 여지를 남긴 상황",
            "계획이 틀어져도 우선순위를 빠르게 재정렬해 일행의 혼란을 줄인다.",
            setOf("planning_evidence", "adaptation_evidence"), "계획 선호와 유연성을 동일한 능력으로 취급하지 않는다."),
        story("impulse-pause", setOf("behavior.impulsivity", "selfregulation.pause", "strength.quick_response"),
            "즉시 반응하기 전 짧은 확인 절차를 두는 사람", "중요도에 따라 빠른 결정과 재확인을 구분하는 상황",
            "행동의 추진력은 살리면서 되돌리기 어려운 실수를 줄이고 긴급 상황에는 신속히 움직인다.",
            setOf("impulse_signal", "self_regulation_resource"), "충동 신호 자체를 용기나 추진력으로 미화하지 않는다."),
        story("change-sensitivity", setOf("adaptation.change_sensitivity", "environment.predictability", "strength.preparation"),
            "변경 사항을 미리 알면 안정적으로 움직이는 팀원", "변경 예고와 구체적인 다음 단계가 제공되는 환경",
            "미리 준비한 체크리스트로 전환 과정의 누락을 줄이고 주변 사람에게도 예측 가능성을 제공한다.",
            setOf("change_context_evidence", "preparation_resource_evidence"), "변화 민감성을 고집이나 결함으로 낙인찍지 않는다."),
        story("self-criticism", setOf("selfview.self_criticism", "strength.reflection", "growth.learning"),
            "실수를 기록해 다음 시도에 반영하는 학습자", "자책 대신 구체적인 개선 항목을 정하고 다시 시도하는 환경",
            "경험에서 패턴을 찾아 같은 실수를 줄이고 자신의 성장 과정을 스스로 확인한다.",
            setOf("self_criticism_evidence", "learning_or_reflection_resource"), "자기비판을 성실함이나 성장 의지로 자동 해석하지 않는다."),
        story("high-standards", setOf("thinking.high_standards", "strength.quality_control", "growth.prioritization"),
            "모든 일을 같은 완성도로 처리하던 사람이 중요도별 기준을 세우는 장면", "핵심 과제와 충분한 수준이면 되는 과제를 구분한 상황",
            "중요한 곳에는 높은 완성도를 집중하고 전체 일정과 에너지도 지킨다.",
            setOf("high_standard_evidence", "prioritization_resource"), "높은 기준과 실제 성취를 동일시하지 않는다.",
            AssessmentStoryReferenceKind.SCENE),
        story("social-energy", setOf("social.stimulation", "social.recovery", "strength.energy_management"),
            "모임 뒤 혼자 정리하는 시간을 일정에 포함하는 사람", "교류와 회복 시간을 모두 계획할 수 있는 생활",
            "사람들과의 교류에서 얻은 아이디어를 혼자 정리해 다음 대화와 실행으로 연결한다.",
            setOf("social_preference_evidence", "recovery_context_evidence"), "외향·내향 선호를 사회성의 높고 낮음으로 해석하지 않는다."),
        story("sensory-environment", setOf("sensory.sensitivity", "environment.adjustment", "strength.detail_detection"),
            "소음이 적은 자리에서 세부 작업을 수행하는 사람", "감각 자극을 조절할 선택권이 있는 환경",
            "불필요한 자극을 줄여 세부 변화와 오류를 더 안정적으로 살핀다.",
            setOf("sensory_experience_evidence", "environment_or_function_evidence"), "감각 민감성을 특별한 능력으로 일반화하지 않는다."),
        story("emotion-expression", setOf("emotion.expression_difficulty", "communication.named_feelings", "strength.clear_request"),
            "감정을 바로 설명하기 어려워 메모로 정리한 뒤 대화하는 사람", "생각을 정리할 시간과 표현 방식을 선택할 수 있는 관계",
            "감정과 요청을 구분해 전달하면서 오해를 줄이고 대화를 구체적으로 만든다.",
            setOf("expression_evidence", "communication_resource_evidence"), "표현의 어려움을 깊은 감정의 증거로 단정하지 않는다."),
        story("conflict-avoidance", setOf("relationship.conflict_avoidance", "communication.assertiveness", "strength.deescalation"),
            "갈등을 피하던 사람이 쟁점을 작게 나누어 말하는 장면", "비난 없이 사실·영향·요청을 차례로 표현하는 상황",
            "불필요한 대립은 낮추면서도 중요한 문제를 미루지 않고 해결의 실마리를 만든다.",
            setOf("conflict_response_evidence", "assertive_communication_evidence"), "갈등 회피를 평화주의나 배려로 미화하지 않는다.",
            AssessmentStoryReferenceKind.SCENE),
        story("routine-support", setOf("execution.routine_dependence", "environment.structure", "strength.reliable_system"),
            "해야 할 일을 눈에 보이는 순서로 배치한 사람", "외부 구조와 알림을 스스로 선택해 사용할 수 있는 환경",
            "기억 부담을 낮추고 반복 업무의 누락을 줄여 꾸준한 실행을 돕는다.",
            setOf("execution_difficulty_evidence", "structure_resource_evidence"), "외부 도구 사용을 의지 부족으로 보지 않는다."),
        story("uncertainty-tolerance", setOf("thinking.uncertainty", "decision.flexibility", "strength.scenario_planning"),
            "정답이 없는 문제에서 몇 가지 가능성을 나누어 검토하는 사람", "결론을 서두르지 않고 작은 실험으로 확인할 수 있는 상황",
            "불확실성을 없애려 하기보다 여러 경로를 준비해 변화에 대응한다.",
            setOf("uncertainty_evidence", "scenario_planning_resource"), "걱정이나 불안을 전략적 사고로 둔갑시키지 않는다."),
        story("recovery-rhythm", setOf("stress.overload", "stress.recovery_resource", "recovery.self_care", "strength.pacing"),
            "일정 사이에 짧은 회복 구간을 두는 사람", "부담 신호를 알아차리고 업무량을 조정할 수 있는 환경",
            "한 번에 무리하는 대신 에너지를 배분해 장기적으로 지속 가능한 속도를 만든다.",
            setOf("stress_or_impact_evidence", "recovery_strategy_evidence"), "스트레스·증상·안전 신호 자체를 강점으로 바꾸지 않는다."),
        story("self-acceptance", setOf("selfview.self_acceptance", "strength.self_respect"),
            "성과와 관계없이 자신을 존중할 기준을 세워 가는 사람", "실수나 평가를 자기 가치 전체와 분리해 바라볼 수 있는 상황",
            "타인의 반응에 따라 자신을 과도하게 흔들지 않고, 필요한 피드백을 선택해 성장에 활용한다.",
            setOf("self_acceptance_resource_evidence"), "자기 수용 응답만으로 모든 상황에서 높은 자신감을 단정하지 않는다."),
        story("self-trust", setOf("selfview.self_trust", "strength.self_efficacy"),
            "정답을 바로 알 수 없는 일도 작은 단계로 해결해 가는 사람", "완벽한 확신보다 시도와 점검을 반복할 수 있는 환경",
            "결정을 미루는 시간을 줄이고, 경험을 통해 자신에게 맞는 해결 방식을 축적한다.",
            setOf("self_trust_resource_evidence"), "자기 신뢰를 실제 전문성이나 성공 보장으로 확대하지 않는다."),
        story("self-kindness", setOf("selfview.self_compassion", "growth.learning"),
            "실수한 뒤 자신을 몰아붙이기보다 다음 시도를 준비하는 사람", "행동의 결과와 사람의 가치를 구분하고 수정할 기회를 확보한 상황",
            "실패를 숨기거나 회피하는 대신 필요한 부분을 고쳐 다시 시도할 여지가 커진다.",
            setOf("self_compassion_resource_evidence"), "자기비판이 강하다는 사실을 성실함이나 성장 의지로 해석하지 않는다."),
        story("inner-standard", setOf("selfview.external_validation", "strength.internal_standard"),
            "주변의 평가를 참고하되 자신의 기준으로 최종 판단하는 사람", "칭찬과 비판을 모두 정보로 다루고 자기 가치의 기준은 따로 지킬 수 있는 상황",
            "피드백을 유용하게 받아들이면서도 비교에 소모되는 에너지를 줄이고 선택의 일관성을 높인다.",
            setOf("internal_standard_resource_evidence"), "타인의 평가에 민감한 응답을 야심이나 경쟁심으로 미화하지 않는다."),
        story("emotion-noticing", setOf("emotion.awareness", "strength.self_awareness"),
            "감정이 커지기 전에 몸과 마음의 변화를 알아차리는 사람", "감정을 억누르기보다 잠시 멈춰 상태를 살펴볼 수 있는 상황",
            "필요한 휴식이나 대화를 더 이른 시점에 선택해 감정이 쌓인 뒤 대응하는 부담을 줄인다.",
            setOf("emotion_awareness_resource_evidence"), "감정 알아차림만으로 감정 조절 능력 전체를 단정하지 않는다."),
        story("emotion-labeling", setOf("emotion.labeling", "communication.named_feelings", "strength.clear_expression"),
            "복잡한 마음에 알맞은 이름을 붙여 설명하는 사람", "서두르지 않고 감정을 구분해 말할 시간과 안전한 대화 상대가 있는 상황",
            "막연한 불편함을 구체적인 필요와 요청으로 바꾸어 오해를 줄이고 대화를 이어가기 쉬워진다.",
            setOf("emotion_labeling_resource_evidence"), "감정을 잘 설명한다는 응답만으로 갈등 해결 능력을 단정하지 않는다."),
        story("empathy-recovery", setOf("empathy.post_empathy_recovery", "recovery.emotional_regulation", "strength.recovery_resource"),
            "감정적으로 무거운 대화 뒤 자신의 상태를 살피고 회복 방법을 선택하는 사람", "상대의 감정을 존중하면서도 대화 이후 자신의 마음을 돌볼 수 있는 시간과 선택지가 있는 환경",
            "감정을 억누르거나 상대를 외면하지 않으면서도 다음 일상에 필요한 에너지를 회복할 여지를 만든다.",
            setOf("empathy_recovery_resource_evidence"),
            "자기보고상 회복 자원 활용 가능성을 나타내며, 실제 회복 속도나 스트레스 회복력 또는 타인의 감정을 정확히 이해하는 능력을 직접 측정하지 않는다.",
            AssessmentStoryReferenceKind.SCENE),
        story("empathy-boundary", setOf("empathy.support_preference_check", "empathy.boundary_resource", "relationship.autonomy", "strength.respectful_support"),
            "상대가 원하는 도움과 자신이 맡을 수 있는 범위를 함께 살피는 사람", "상대의 감정과 필요를 존중하면서도 자신의 시간과 에너지를 고려할 수 있는 대화",
            "상대에게 필요한 지원을 확인하고 가능한 범위를 분명히 해, 도움의 적합성과 지속 가능성을 함께 높인다.",
            setOf("empathy_support_choice_evidence", "empathy_boundary_resource_evidence"),
            "자기보고상 지원 방식과 경계 활용 가능성을 나타내며, 실제 도움 행동의 빈도나 상대의 만족도를 측정하지는 않는다.",
            AssessmentStoryReferenceKind.SCENE),
        story("perspective-taking", setOf("empathy.perspective_taking", "relationship.listening", "strength.synthesis"),
            "의견이 다른 사람의 이유를 먼저 확인한 뒤 핵심 쟁점을 정리하는 사람", "상대의 관점을 충분히 듣고 자신의 생각도 함께 표현할 수 있는 대화",
            "성급한 오해를 줄이고 서로 다른 의견에서 합의 가능한 부분과 남은 쟁점을 찾아낸다.",
            setOf("perspective_taking_resource_evidence"), "관점 수용을 상대 의견에 무조건 동의하거나 양보하는 태도로 묘사하지 않는다."),
        story("attuned-support", setOf("empathy.emotional_attunement", "relationship.attunement", "strength.supportive_presence"),
            "상대의 감정 변화를 알아차리고 필요한 반응을 살피는 사람", "상대가 원하는 도움이 공감인지 조언인지 확인할 수 있는 관계",
            "상대에게 실제로 필요한 방식으로 반응해 불필요한 조언이나 과잉 개입을 줄인다.",
            setOf("emotional_attunement_resource_evidence"), "공감 응답을 타인의 마음을 항상 정확히 읽는 능력으로 과장하지 않는다."),
    )

    fun all(): List<AssessmentNarrativeStory> = stories

    /** Returns only exact semantic-tag matches; no fuzzy matching on question text. */
    fun findByTags(tags: Set<String>): List<AssessmentNarrativeStory> {
        if (tags.isEmpty()) return emptyList()
        return stories.filter { story -> story.tags.any(tags::contains) }
    }

    fun findById(id: String): AssessmentNarrativeStory? = stories.firstOrNull { it.id == id }

    private fun difficultyFor(id: String): String = when (id) {
        "careful-review" -> "정보가 충분하지 않은데 실수의 책임까지 혼자 감당해야 하는 결정 상황"
        "slow-start" -> "첫 결과부터 완성본이어야 한다고 느껴 시작 시점을 계속 늦추는 상황"
        "deep-focus" -> "흥미가 낮거나 방해가 잦은 환경에서 주의를 전환해야 하는 상황"
        "sensitive-attunement" -> "상대의 표정과 말투 변화가 많지만 의도를 직접 확인하기 어려운 대화"
        "quiet-listener" -> "말할 틈이 적고 여러 의견이 빠르게 오가 핵심을 놓치기 쉬운 자리"
        "boundary-care" -> "요청을 거절하기 어렵고 자신의 시간과 에너지가 계속 뒤로 밀리는 상황"
        "adaptable-planner" -> "예상 밖의 변수가 생겼는데도 처음 계획을 그대로 지켜야 한다고 느끼는 상황"
        "impulse-pause" -> "감정이나 시간 압박이 커져 결과를 살피기 전에 행동이 앞서기 쉬운 순간"
        "change-sensitivity" -> "예고 없이 일정과 역할이 바뀌어 다음 행동을 준비할 여유가 부족한 환경"
        "self-criticism" -> "실수 하나를 자신의 능력이나 가치 전체에 대한 평가로 받아들이는 순간"
        "high-standards" -> "중요도가 다른 일에도 같은 완성도와 시간을 쏟아야 한다고 느끼는 상황"
        "social-energy" -> "사람들과의 교류가 길어져 혼자 정리하고 회복할 시간이 부족한 일정"
        "sensory-environment" -> "소리·빛·촉감 등 여러 감각 자극이 겹쳐 중요한 정보에 집중하기 어려운 환경"
        "emotion-expression" -> "감정은 분명하지만 어떤 말로 설명하고 무엇을 요청할지 정리하기 어려운 대화"
        "conflict-avoidance" -> "관계가 불편해질까 걱정해 해결해야 할 쟁점을 계속 미루는 상황"
        "routine-support" -> "여러 단계를 기억해야 하고 외부 일정까지 자주 끼어드는 반복 업무"
        "uncertainty-tolerance" -> "정답과 결과가 정해지지 않아 하나의 선택을 확정하기 어려운 상황"
        "recovery-rhythm" -> "요구가 한꺼번에 몰리고 휴식이나 도움을 요청할 여지가 줄어드는 시기"
        "self-acceptance" -> "성과나 타인의 반응이 기대에 미치지 못해 자신의 가치까지 흔들리는 순간"
        "self-trust" -> "정답이 보이지 않고 스스로 첫 단계를 정해야 하는 새로운 과제"
        "self-kindness" -> "실수 뒤 자책이 길어져 수정과 재시도에 쓸 에너지가 줄어드는 상황"
        "inner-standard" -> "주변의 칭찬과 비판이 엇갈려 자신의 판단 기준을 세우기 어려운 순간"
        "emotion-noticing" -> "감정이 쌓이는 초기 신호를 지나쳐 뒤늦게 부담을 알아차리는 상황"
        "emotion-labeling" -> "여러 감정이 한꺼번에 올라와 무엇이 필요한지 말로 구분하기 어려운 순간"
        "perspective-taking" -> "서로 다른 입장이 맞서 상대의 이유를 확인하기 전에 결론부터 내리기 쉬운 대화"
        "attuned-support" -> "상대가 힘들어하지만 원하는 도움이 공감인지 조언인지 분명하지 않은 순간"
        "empathy-boundary" -> "상대의 필요를 확인하는 일과 자신의 시간·에너지 한계를 함께 고려해야 하는 대화"
        "empathy-recovery" -> "감정적으로 무거운 대화가 끝난 뒤에도 상대의 감정이 마음에 남아 자신의 일상으로 돌아갈 여지가 필요한 순간"
        else -> "관련 특성이 부담으로 나타날 수 있는 상황"
    }

    private fun story(
        id: String,
        tags: Set<String>,
        reference: String,
        activationCondition: String,
        additionalBenefit: String,
        evidenceRequirements: Set<String>,
        caution: String,
        referenceKind: AssessmentStoryReferenceKind = AssessmentStoryReferenceKind.PERSON
    ) = AssessmentNarrativeStory(
        id = id,
        tags = tags,
        sourceKind = AssessmentStorySourceKind.COMPOSITE_EVERYDAY,
        reference = reference,
        referenceKind = referenceKind,
        sourceNote = "여러 일상 상황을 바탕으로 구성한 가상 예시이며 실제 인물의 일화가 아님",
        difficulty = difficultyFor(id),
        activationCondition = activationCondition,
        additionalBenefit = additionalBenefit,
        evidenceRequirements = evidenceRequirements,
        caution = caution
    )
}
