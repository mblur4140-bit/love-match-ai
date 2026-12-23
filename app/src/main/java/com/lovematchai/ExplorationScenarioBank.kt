package com.lovematchai

/**
 * Relationship exploration content.
 * These scenarios are reflective learning prompts, not validated psychometric tests
 * or clinical assessments. A choice is never treated as a right/wrong answer.
 */
internal data class ExplorationChoice(
    val id: String,
    val label: String,
    val reflection: String,
    val practicalStep: String,
    val isUnsure: Boolean = false
)

internal data class ExplorationScenario(
    val id: String,
    val realmId: String,
    val realmName: String,
    val title: String,
    val situation: String,
    val question: String,
    val choices: List<ExplorationChoice>,
    val learningFocus: String,
    val attributeKey: String,
    val completionXp: Int = 25
)

internal object ExplorationScenarioBank {
    val scenarios: List<ExplorationScenario> = listOf(
        ExplorationScenario(
            id = "romantic_communication_01",
            realmId = "romantic",
            realmName = "연인의 성",
            title = "답장이 늦어진 저녁",
            situation = "평소 자주 연락하던 연인이 오늘은 몇 시간째 답이 없습니다. 최근 서로 바쁜 시기를 보내고 있다는 사실은 알고 있습니다.",
            question = "이 상황에서 가장 먼저 하고 싶은 행동은 무엇인가요?",
            choices = listOf(
                ExplorationChoice("ask_gently", "괜찮은지 부담 없이 안부를 묻는다.", "상대의 상황을 확인하면서도 연결을 시도하는 방식입니다. 질문의 말투와 빈도가 상대에게 부담이 되지 않는지도 함께 살펴보세요.", "“오늘 바쁜가 봐. 여유 될 때 연락 줘. 잘 지내고 있길 바라.”처럼 짧고 열린 메시지를 보내 보세요."),
                ExplorationChoice("wait_space", "상대가 여유를 찾을 때까지 기다린다.", "상대의 시간과 자율성을 존중하려는 반응일 수 있습니다. 다만 기다리는 동안 불안이 커진다면 자신의 감정도 돌볼 필요가 있습니다.", "기다리는 시간을 정하고, 그동안 내 일상과 감정을 안정시키는 활동을 해보세요."),
                ExplorationChoice("share_feeling", "연락이 뜸해져 서운했다고 솔직히 말한다.", "자신의 욕구를 표현하려는 접근입니다. 비난보다 관찰한 사실과 내 감정을 중심으로 말하면 대화가 쉬워집니다.", "“연락이 없어서 조금 걱정되고 서운했어. 서로 편한 연락 방식을 이야기해 볼까?”라고 표현해 보세요."),
                ExplorationChoice("check_pattern", "최근 연락 방식에 반복적인 변화가 있었는지 살펴본다.", "한 번의 사건보다 반복되는 흐름을 확인하려는 태도입니다. 다만 추측만으로 결론 내리지 않고 실제 대화를 통해 확인하는 것이 중요합니다.", "최근의 구체적인 사례를 정리한 뒤, 단정하지 않는 질문으로 확인해 보세요."),
                ExplorationChoice("unsure", "잘 모르겠어요.", "지금은 정보가 부족하거나 감정이 복잡할 수 있습니다. 모른다는 응답은 성향 판단이나 점수 계산에 사용하지 않습니다.", "당장 결론을 내리지 않아도 괜찮습니다. 내가 걱정하는 점과 확인하고 싶은 점을 천천히 구분해 보세요.", true)
            ),
            learningFocus = "연락 빈도 차이, 정서적 욕구 표현, 자율성과 친밀감의 균형",
            attributeKey = "empathy"
        ),
        ExplorationScenario(
            id = "romantic_conflict_01",
            realmId = "romantic",
            realmName = "연인의 성",
            title = "대화가 엇갈린 순간",
            situation = "데이트 계획을 정하다가 서로 원하는 방식이 달라졌습니다. 대화가 길어지면서 두 사람 모두 말수가 줄었습니다.",
            question = "관계를 해치지 않으면서 의견 차이를 다루려면 어떻게 하겠습니까?",
            choices = listOf(
                ExplorationChoice("listen_first", "상대가 중요하게 생각하는 이유부터 듣는다.", "상대의 관점을 이해하려는 시도입니다. 듣는 것이 동의한다는 뜻은 아니며, 내 입장도 이어서 설명할 수 있습니다.", "상대의 말을 요약해 확인한 다음 내 생각을 덧붙여 보세요."),
                ExplorationChoice("state_need", "내가 원하는 것과 양보하기 어려운 점을 설명한다.", "자기표현과 경계 설정에 초점을 둔 방식입니다. 요구를 분명히 하되 상대의 선택권도 인정하면 협의에 도움이 됩니다.", "원하는 것, 그 이유, 조정 가능한 부분을 나누어 말해 보세요."),
                ExplorationChoice("pause", "감정이 가라앉을 때까지 잠시 대화를 멈춘다.", "감정 조절을 위한 휴식일 수 있습니다. 다만 대화를 회피하는 것으로 느껴지지 않도록 다시 이야기할 시점을 합의하는 편이 좋습니다.", "“잠깐 쉬고 30분 뒤에 다시 이야기하자”고 구체적으로 제안해 보세요."),
                ExplorationChoice("find_option", "두 사람 모두 받아들일 수 있는 대안을 함께 찾는다.", "협력적 문제 해결을 시도하는 방식입니다. 모든 상황에서 완벽한 절충안이 있는 것은 아니므로 각자의 핵심 욕구를 먼저 확인해 보세요.", "각자 꼭 필요한 조건 한 가지와 조정 가능한 조건 한 가지를 말해 보세요."),
                ExplorationChoice("unsure", "잘 모르겠어요.", "갈등 상황에서는 선택이 바로 떠오르지 않을 수 있습니다. 이 응답은 성향 점수에 반영하지 않습니다.", "지금 당장 해결하기보다 대화를 안전하게 이어갈 조건부터 생각해 보세요.", true)
            ),
            learningFocus = "갈등 조정, 적극적 경청, 자기표현과 협상",
            attributeKey = "boundaries"
        ),
        ExplorationScenario(
            id = "friendship_support_01",
            realmId = "friendship",
            realmName = "우정의 숲",
            title = "친구의 무거운 고민",
            situation = "친구가 같은 고민을 여러 번 이야기합니다. 도와주고 싶지만 나 역시 지쳐 있고, 당장 해결책이 떠오르지 않습니다.",
            question = "친구와 나 모두를 존중하는 방법은 무엇일까요?",
            choices = listOf(
                ExplorationChoice("ask_support", "지금은 들어주길 원하는지, 함께 방법을 찾길 원하는지 묻는다.", "상대가 원하는 도움의 형태를 확인하는 접근입니다. 조언이 항상 위로가 되는 것은 아니므로 먼저 필요를 묻는 것이 유용합니다.", "“오늘은 그냥 들어주면 좋을까, 아니면 같이 방법을 생각해 볼까?”라고 물어보세요."),
                ExplorationChoice("honest_limit", "내가 들어줄 수 있는 시간과 에너지를 솔직히 알린다.", "관계를 지속하기 위한 건강한 경계 설정일 수 있습니다. 거절과 무관심은 다르며, 가능한 범위를 구체적으로 말할 수 있습니다.", "“오늘은 20분 정도는 괜찮아. 그 뒤에는 쉬어야 할 것 같아.”처럼 알려 보세요."),
                ExplorationChoice("connect_help", "필요하다면 다른 지원 자원이나 믿을 만한 사람을 함께 찾아본다.", "혼자 모든 책임을 지지 않고 지원망을 넓히려는 방식입니다. 친구의 동의와 상황의 심각성을 고려해야 합니다.", "친구가 원한다면 상담기관이나 신뢰하는 주변 사람 등 추가 지원을 함께 알아보세요."),
                ExplorationChoice("take_space", "당장은 대화를 미루고 내 컨디션을 회복한다.", "자신의 한계를 알아차리고 회복 시간을 확보하는 선택입니다. 갑작스러운 단절로 오해되지 않도록 가능한 때를 알려주면 좋습니다.", "“너를 소중하게 생각해. 지금은 지쳐서 내일 다시 이야기해도 될까?”라고 전해 보세요."),
                ExplorationChoice("unsure", "잘 모르겠어요.", "친구를 돕고 싶은 마음과 자신의 피로가 함께 있을 수 있습니다. 모름 응답은 성향 평가에서 제외합니다.", "내가 지금 제공할 수 있는 도움의 범위를 먼저 확인해도 괜찮습니다.", true)
            ),
            learningFocus = "정서적 지지, 공감적 경청, 도움 제공의 한계와 자기돌봄",
            attributeKey = "empathy"
        ),
        ExplorationScenario(
            id = "friendship_trust_01",
            realmId = "friendship",
            realmName = "우정의 숲",
            title = "전해 들은 이야기",
            situation = "친구에 관한 좋지 않은 이야기를 다른 사람에게서 들었습니다. 당사자에게 직접 확인한 사실은 아직 없습니다.",
            question = "어떻게 사실을 확인하고 우정을 지키겠습니까?",
            choices = listOf(
                ExplorationChoice("verify_direct", "소문을 사실로 여기지 않고 당사자에게 차분히 확인한다.", "확인되지 않은 정보를 분리하려는 태도입니다. 추궁하는 말투보다 사실 확인을 위한 열린 질문이 중요합니다.", "“이런 이야기를 들었는데 사실인지 직접 확인하고 싶어. 네 입장을 들려줄래?”라고 물어보세요."),
                ExplorationChoice("avoid_spread", "추가로 퍼뜨리지 않고 판단을 보류한다.", "불확실한 정보로 피해를 키우지 않으려는 선택입니다. 다만 중요한 안전 문제가 포함되어 있다면 적절한 확인과 도움 요청이 필요할 수 있습니다.", "다른 사람에게 전달하지 말고, 확인 가능한 사실과 추측을 구분해 두세요."),
                ExplorationChoice("consider_context", "이야기의 출처와 맥락, 근거가 있는지 살펴본다.", "정보의 신뢰도를 점검하는 접근입니다. 출처가 여러 개라고 해서 반드시 사실인 것은 아니므로 독립적인 근거가 중요합니다.", "누가 어떤 상황에서 말했는지, 직접 확인된 내용인지 구분해 보세요."),
                ExplorationChoice("seek_neutral", "감정이 격해지지 않도록 중립적인 사람에게 조언을 구한다.", "혼자 판단하기 어려울 때 다른 관점을 얻으려는 방식입니다. 사생활을 과도하게 공개하지 않도록 필요한 내용만 공유하세요.", "친구의 신원을 불필요하게 드러내지 않고, 내가 어떻게 대화하면 좋을지 조언을 구해 보세요."),
                ExplorationChoice("unsure", "잘 모르겠어요.", "정보가 부족한 상황에서 판단을 보류하는 것은 자연스럽습니다. 이 응답은 성향 점수에 포함하지 않습니다.", "확인되지 않은 이야기에 즉시 반응하지 않고 시간을 두어도 괜찮습니다.", true)
            ),
            learningFocus = "정보 검증, 신뢰 형성, 소문과 사실의 구분",
            attributeKey = "evidence"
        ),
        ExplorationScenario(
            id = "workplace_feedback_01",
            realmId = "workplace",
            realmName = "일의 탑",
            title = "회의에서 받은 지적",
            situation = "회의 중 동료가 당신의 업무 결과에 문제를 제기했습니다. 지적에는 일부 타당한 내용이 있지만 표현 방식은 다소 날카로웠습니다.",
            question = "업무의 개선과 상호 존중을 함께 지키려면 어떻게 하겠습니까?",
            choices = listOf(
                ExplorationChoice("clarify_fact", "구체적으로 어떤 부분이 문제인지 사례와 기준을 확인한다.", "사람에 대한 평가와 업무 결과에 대한 피드백을 분리하려는 방식입니다. 구체적인 기준을 확인하면 개선 행동을 정하기 쉬워집니다.", "“수정이 필요한 부분과 기대 기준을 구체적으로 알려주실 수 있을까요?”라고 질문해 보세요."),
                ExplorationChoice("acknowledge_valid", "타당한 부분은 인정하고 개선 계획을 제시한다.", "피드백에서 활용 가능한 정보를 찾는 접근입니다. 모든 표현 방식까지 받아들일 필요는 없으며, 사실에 근거한 부분만 다룰 수 있습니다.", "수정할 항목과 완료 시점을 짧게 정리해 공유해 보세요."),
                ExplorationChoice("set_respectful_boundary", "내용은 논의하되 표현 방식은 존중해 달라고 요청한다.", "업무 피드백과 상호 존중을 함께 중요하게 보는 선택입니다. 상대를 공격하지 않고 대화 방식에 대한 구체적인 요청을 할 수 있습니다.", "“내용은 검토하겠습니다. 다만 다음에는 개선점을 구체적으로 말씀해 주시면 좋겠습니다.”라고 말해 보세요."),
                ExplorationChoice("follow_up_private", "회의 후 따로 대화해 오해와 개선점을 정리한다.", "공개된 자리의 긴장을 낮추고 구체적인 논의를 이어가려는 방식입니다. 필요한 경우 회의 기록과 업무 기준을 근거로 대화하세요.", "감정이 가라앉은 뒤 사실, 영향, 다음 행동 순서로 대화를 정리해 보세요."),
                ExplorationChoice("unsure", "잘 모르겠어요.", "공개적인 지적을 받으면 즉시 대응하기 어려울 수 있습니다. 이 응답은 성향 평가에 반영하지 않습니다.", "잠시 생각할 시간을 요청하고, 확인한 뒤 답변해도 괜찮습니다.", true)
            ),
            learningFocus = "피드백 수용, 사실 기반 문제 해결, 존중하는 경계 표현",
            attributeKey = "evidence"
        ),
        ExplorationScenario(
            id = "workplace_collaboration_01",
            realmId = "workplace",
            realmName = "일의 탑",
            title = "업무가 한쪽으로 쏠릴 때",
            situation = "팀 프로젝트에서 일부 업무가 반복해서 당신에게 집중되고 있습니다. 마감은 다가오지만 역할 분담을 다시 논의한 적은 없습니다.",
            question = "팀의 목표와 지속 가능한 업무 분담을 위해 어떤 행동을 하겠습니까?",
            choices = listOf(
                ExplorationChoice("map_workload", "현재 업무와 소요 시간을 정리해 팀과 공유한다.", "막연한 불만을 확인 가능한 정보로 바꾸는 접근입니다. 실제 업무량과 우선순위를 함께 살피면 조정의 근거가 생깁니다.", "담당 업무, 예상 시간, 마감일을 간단히 정리해 공유해 보세요."),
                ExplorationChoice("request_rebalance", "구체적으로 어떤 업무를 나눌 수 있는지 제안한다.", "문제 제기와 해결 제안을 함께 하는 방식입니다. 상대의 상황도 확인하면서 현실적인 분담안을 제시해 보세요.", "업무 두세 가지를 나누어 맡는 대안을 제안하고 합의 내용을 기록해 보세요."),
                ExplorationChoice("raise_priority", "관리자와 우선순위 및 지원 필요성을 논의한다.", "자원과 책임 범위를 조정하려는 접근입니다. 개인 간 갈등으로만 다루기보다 업무 목표와 위험을 중심으로 이야기할 수 있습니다.", "현재 일정에서 모두 완료하기 어려운 항목과 필요한 지원을 명확히 알려 보세요."),
                ExplorationChoice("set_capacity", "새 업무를 맡기 전에 현재 가능한 범위를 알린다.", "과부하를 예방하기 위한 경계 설정입니다. 단순히 거절하기보다 우선순위 조정이 필요하다는 점을 함께 설명하면 좋습니다.", "“이 업무를 추가하려면 기존 A와 B 중 무엇을 먼저 진행할지 정해야 합니다.”라고 말해 보세요."),
                ExplorationChoice("unsure", "잘 모르겠어요.", "팀의 위계나 업무 환경에 따라 선택이 쉽지 않을 수 있습니다. 이 응답은 성향 점수에서 제외합니다.", "당장 대립하기보다 현재 업무량과 마감 위험을 기록하는 것부터 시작해 보세요.", true)
            ),
            learningFocus = "협업, 역할 명료화, 업무 경계와 자원 조정",
            attributeKey = "boundaries"
        ),
        ExplorationScenario(
            id = "family_expectation_01",
            realmId = "family",
            realmName = "가족의 정원",
            title = "가족의 기대와 나의 계획",
            situation = "가족이 당신의 중요한 계획에 반대하며 안정적인 다른 선택을 권합니다. 가족의 걱정은 이해하지만 당신에게도 포기하기 어려운 이유가 있습니다.",
            question = "가족과의 관계를 존중하면서 자신의 선택을 설명하려면 어떻게 하겠습니까?",
            choices = listOf(
                ExplorationChoice("understand_concern", "가족이 걱정하는 구체적인 이유부터 듣는다.", "반대의 배경에 있는 염려를 이해하려는 접근입니다. 이해하는 것과 동의하는 것은 다르므로 자신의 입장도 함께 유지할 수 있습니다.", "가족이 가장 걱정하는 위험이 무엇인지 묻고, 들은 내용을 확인해 보세요."),
                ExplorationChoice("explain_plan", "내 계획과 준비 상황, 위험 대비책을 차분히 설명한다.", "자율성과 책임을 함께 보여주려는 방식입니다. 장점뿐 아니라 불확실성과 대비책도 솔직히 말하면 신뢰에 도움이 됩니다.", "목표, 준비한 내용, 예상 위험, 대안 계획을 간단히 정리해 설명해 보세요."),
                ExplorationChoice("seek_trial", "일정 기간 시도한 뒤 함께 점검하는 방법을 제안한다.", "의견 차이를 작은 실험으로 다루려는 접근입니다. 기간과 점검 기준을 현실적으로 합의하는 것이 중요합니다.", "한 달 또는 한 분기처럼 점검 시점을 정하고, 확인할 기준을 함께 정해 보세요."),
                ExplorationChoice("state_boundary", "최종 결정은 내가 내리겠다는 점을 존중 있게 전달한다.", "자기결정권을 분명히 하는 선택입니다. 관계를 끊겠다는 위협보다 결정권과 가족의 의견을 듣겠다는 태도를 함께 표현할 수 있습니다.", "“걱정해 주는 마음은 고마워. 충분히 듣되 이 결정은 내가 책임지고 내리고 싶어.”라고 말해 보세요."),
                ExplorationChoice("unsure", "잘 모르겠어요.", "가족의 기대와 자신의 바람이 충돌하면 마음이 복잡해질 수 있습니다. 모름 응답은 성향 판단에 사용하지 않습니다.", "누구를 만족시킬지보다 내가 중요하게 여기는 가치와 감당 가능한 책임을 먼저 적어 보세요.", true)
            ),
            learningFocus = "가족 체계 안의 자율성, 가치 명료화, 존중하는 의사소통",
            attributeKey = "insight"
        ),
        ExplorationScenario(
            id = "family_care_01",
            realmId = "family",
            realmName = "가족의 정원",
            title = "돌봄이 버겁게 느껴질 때",
            situation = "가족을 돕는 일이 늘어나면서 개인 일정과 휴식이 자주 미뤄지고 있습니다. 가족에게 미안한 마음 때문에 부담을 말하기도 어렵습니다.",
            question = "돌봄을 지속하면서 자신도 보호하기 위한 방법은 무엇일까요?",
            choices = listOf(
                ExplorationChoice("share_feeling", "가족에게 현재의 부담과 감정을 솔직히 이야기한다.", "감정을 숨기지 않고 지원 필요성을 알리는 접근입니다. 비난보다 구체적인 상황과 필요한 도움을 설명하면 대화가 쉬워집니다.", "“돕고 싶은 마음은 있지만 요즘은 혼자 감당하기 벅차. 역할을 나눌 수 있을까?”라고 말해 보세요."),
                ExplorationChoice("divide_tasks", "가족 구성원들과 가능한 역할을 나눈다.", "돌봄을 개인의 의무가 아닌 공동의 과제로 다루는 방식입니다. 각자의 시간과 능력을 고려해 현실적으로 나누는 것이 중요합니다.", "반복 업무를 목록으로 만들고 각자가 맡을 수 있는 항목을 함께 정해 보세요."),
                ExplorationChoice("outside_support", "지역사회나 전문 지원 서비스를 알아본다.", "가족 내부만으로 해결하기 어려울 때 외부 자원을 활용하려는 선택입니다. 이용 가능성과 비용, 당사자의 동의를 확인해야 합니다.", "필요한 지원 종류를 정리한 뒤 공공 돌봄·상담·복지 자원을 확인해 보세요."),
                ExplorationChoice("protect_rest", "정기적으로 쉴 수 있는 시간을 먼저 확보한다.", "돌봄 제공자의 회복을 돌봄의 일부로 보는 접근입니다. 휴식은 이기적인 행동이 아니라 지속 가능성을 위한 조건일 수 있습니다.", "주간 일정에 실제로 지킬 수 있는 휴식 시간을 정하고 가족에게 미리 공유해 보세요."),
                ExplorationChoice("unsure", "잘 모르겠어요.", "가족 문제는 책임감과 미안함이 얽혀 결정하기 어려울 수 있습니다. 이 응답은 성향 점수에서 제외합니다.", "모든 문제를 한 번에 해결하려 하지 말고 가장 부담이 큰 한 가지부터 도움을 요청해 보세요.", true)
            ),
            learningFocus = "돌봄 부담, 상호 지원, 자기돌봄과 역할 분담",
            attributeKey = "empathy"
        )
    )

    val realmIds: List<String> = listOf("romantic", "friendship", "workplace", "family")

    fun forRealm(realmId: String): List<ExplorationScenario> =
        scenarios.filter { it.realmId == realmId }

    fun find(scenarioId: String): ExplorationScenario? =
        scenarios.firstOrNull { it.id == scenarioId }
}
