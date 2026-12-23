package com.lovematchai

/**
 * Versioned universal CORE DNA question pool.
 * Each of 16 dimensions has 8 distinct prompts in 3 everyday-life contexts.
 * The same underlying preference is sampled across daily life, work/learning,
 * and social/community situations to reduce dependence on romantic scenarios.
 */
object CoreDnaQuestionBank {
    private val contexts = listOf(
        "일상생활에서",
        "일이나 학습을 수행할 때",
        "친구·모임·공동 활동에서"
    )

    private val prompts = mapOf(
        "emotion" to listOf(
            "내 감정이 복잡할 때 먼저 감정의 이름을 붙여보는 편인가요?",
            "기쁜 일이 생기면 주변 사람에게 바로 알리고 싶은가요?",
            "불편한 감정을 느껴도 상황에 맞게 표현하는 편인가요?",
            "내 마음을 설명하기 어려울 때 다른 표현 방법을 찾나요?",
            "다른 사람의 감정 변화를 알아차리는 편인가요?",
            "감정이 격해졌을 때 표현을 잠시 늦출 수 있나요?",
            "고마움이나 만족감을 말이나 행동으로 자주 나타내나요?",
            "감정 표현의 양을 상대와 상황에 맞게 조절하나요?"
        ),
        "conflict" to listOf(
            "의견이 다를 때 문제를 바로 다루기보다 먼저 생각을 정리하나요?",
            "긴장이 높아지면 대화를 잠시 멈추고 진정하는 편인가요?",
            "논쟁 중에도 핵심 쟁점을 놓치지 않으려 하나요?",
            "막힌 문제가 생기면 여러 해결책을 찾아보나요?",
            "내 방식이 최선이 아닐 수 있음을 인정하고 조정하나요?",
            "내 실수로 문제가 생겼을 때 책임을 인정하나요?",
            "비슷한 문제가 반복되지 않도록 원인을 점검하나요?",
            "압박을 받아도 감정과 행동을 조절하려 노력하나요?"
        ),
        "affection" to listOf(
            "칭찬이나 평가가 없어도 스스로 잘하고 있다고 느끼는 편인가요?",
            "다른 사람의 반응이 기대와 다르면 오래 신경 쓰이나요?",
            "잘한 일을 인정받으면 동기와 자신감이 크게 높아지나요?",
            "작은 성취도 스스로 의미 있게 받아들이나요?",
            "주변의 태도가 일관될 때 안정감을 느끼나요?",
            "결정 전에 다른 사람의 확인을 자주 구하나요?",
            "타인의 평가와 내 기준이 다르면 내 기준을 지킬 수 있나요?",
            "실수했을 때 자신을 격려하며 다시 시도하나요?"
        ),
        "independence" to listOf(
            "공동으로 결정하더라도 내 판단을 독립적으로 유지하나요?",
            "바쁜 일정 속에서도 혼자 집중하거나 쉬는 시간이 필요한가요?",
            "부탁을 거절하거나 한계를 설명하는 것이 가능한가요?",
            "혼자 해결하기 어려울 때 주변에 도움을 요청하나요?",
            "공동 과제에서 역할을 명확히 나누는 편인가요?",
            "다른 사람의 의견을 듣고 내 결정을 조정할 수 있나요?",
            "누가 시키지 않아도 스스로 일을 시작하나요?",
            "필요할 때 협력과 독립 사이의 균형을 조절하나요?"
        ),
        "communication" to listOf(
            "상대의 말을 끊지 않고 충분히 듣는 편인가요?",
            "내 생각을 돌려 말하기보다 명확하게 전달하나요?",
            "문제를 논의하기 전에 상대의 감정을 먼저 살피나요?",
            "대화에서 실행 가능한 해결책을 제안하는 편인가요?",
            "이해가 되지 않는 부분은 질문으로 확인하나요?",
            "말의 내용뿐 아니라 상황과 배경도 함께 고려하나요?",
            "상대가 이해하기 쉽도록 말의 속도와 양을 조절하나요?",
            "비판이나 피드백을 들은 뒤 내용을 검토할 수 있나요?"
        ),
        "trust" to listOf(
            "작은 약속도 가능한 한 지키려고 노력하나요?",
            "실수나 불리한 사실도 솔직하게 알리는 편인가요?",
            "말보다 반복되는 행동의 일관성을 중요하게 보나요?",
            "다른 사람의 사생활과 개인 경계를 존중하나요?",
            "불확실한 상황에서 위험과 이익을 차분히 따져보나요?",
            "불안할 때 사실을 확인하기 전부터 최악을 예상하나요?",
            "맡은 일의 결과에 책임을 지려고 하나요?",
            "신뢰가 깨졌을 때 회복을 위해 필요한 행동을 찾나요?"
        ),
        "romance" to listOf(
            "익숙한 방식보다 새로운 방법을 시도하는 편인가요?",
            "계획에 없던 변화가 생겨도 호기심을 느끼나요?",
            "가보지 않은 장소나 새로운 주제를 탐색하는 것을 좋아하나요?",
            "반복되는 일상에서도 만족과 편안함을 느끼나요?",
            "새로운 경험을 할 때 사전 계획을 세우는 편인가요?",
            "기회가 생기면 즉흥적으로 시도해보나요?",
            "관심이 생긴 주제를 깊이 알아보려 하나요?",
            "기존 방식에 머무르지 않고 경험의 범위를 넓히나요?"
        ),
        "decision" to listOf(
            "선택을 내리기 전에 충분한 시간을 들이는 편인가요?",
            "결정에 필요한 정보를 적극적으로 수집하나요?",
            "공동 결정에서 여러 사람의 의견을 조율하나요?",
            "필요한 순간에는 먼저 방향을 정하고 실행하나요?",
            "불확실성이 있어도 감당 가능한 위험을 선택하나요?",
            "새로운 정보가 생기면 기존 계획을 수정하나요?",
            "여러 과제 중 중요한 순서를 먼저 정하나요?",
            "선택의 결과가 좋지 않아도 내 몫의 책임을 지나요?"
        ),
        "future" to listOf(
            "장기적으로 이루고 싶은 목표를 구체적으로 정하나요?",
            "먼 미래보다 지금 필요한 일에 집중하는 편인가요?",
            "돈과 자원을 미리 계획하고 관리하나요?",
            "목표를 달성하기 위한 일정을 세우나요?",
            "일이나 학습에서 장기적인 방향을 고민하나요?",
            "환경이 바뀌면 목표와 계획도 유연하게 조정하나요?",
            "진행 상황을 주기적으로 확인하고 수정하나요?",
            "여러 목표가 충돌할 때 우선순위를 다시 정하나요?"
        ),
        "social" to listOf(
            "처음 만나는 사람과 대화를 시작하는 것이 편한가요?",
            "여럿이 함께하는 모임에서 에너지를 얻나요?",
            "많은 사람보다 소수와 깊게 대화하는 편인가요?",
            "팀이나 공동체 활동에 적극적으로 참여하나요?",
            "새로운 사람을 만나 관계를 넓히는 것을 즐기나요?",
            "사람들과 오래 어울린 뒤 혼자 회복할 시간이 필요한가요?",
            "모임에서 의견을 내거나 진행을 이끄는 편인가요?",
            "상대와 장소에 따라 사교 방식을 자연스럽게 바꾸나요?"
        ),
        "care" to listOf(
            "상대가 힘들어할 때 먼저 마음을 들어주는 편인가요?",
            "필요한 일이 보이면 직접 도와주는 편인가요?",
            "공동 목표를 위해 다른 사람과 협력하는 것을 좋아하나요?",
            "혼자 감당하기 어려운 일은 도움을 요청하나요?",
            "공동 작업에서 부담이 한쪽에 쏠리지 않게 살피나요?",
            "돕고 싶어도 내 한계와 시간을 지키나요?",
            "도움을 주고받을 때 상호성을 중요하게 생각하나요?",
            "상대가 실제로 필요로 하는 것이 무엇인지 먼저 확인하나요?"
        ),
        "stress" to listOf(
            "스트레스를 받으면 혼자 조용히 정리할 시간이 필요한가요?",
            "힘든 일을 신뢰하는 사람과 이야기하면 마음이 가벼워지나요?",
            "피로가 쌓이면 약속이나 일정을 줄여 쉬는 편인가요?",
            "문제가 생기면 다른 사람의 조언을 구하는 편인가요?",
            "큰 문제를 작은 단계로 나누어 해결하나요?",
            "긴장된 상황에서도 감정과 행동을 조절하려 하나요?",
            "스트레스를 받은 뒤 평소 리듬으로 회복하는 데 시간이 얼마나 필요한가요?",
            "필요할 때 사람·도구·전문 자원을 활용하나요?"
        ),
        "intimacy" to listOf(
            "새로운 사람에게 내 생각과 경험을 자연스럽게 이야기하나요?",
            "개인적인 이야기를 나누기까지 시간이 필요한가요?",
            "약한 모습이나 실수를 다른 사람에게 보여줄 수 있나요?",
            "가까운 사이에서도 개인적인 경계를 중요하게 여기나요?",
            "다른 사람의 도움을 편안하게 받아들이나요?",
            "내 의견이 다를 때 관계가 불편해져도 표현하나요?",
            "새로운 관계를 형성하는 데 적극적인 편인가요?",
            "상대와 상황에 따라 적절한 심리적 거리를 조절하나요?"
        ),
        "values" to listOf(
            "불편하더라도 사실대로 말하는 것을 중요하게 생각하나요?",
            "배우고 성장하는 기회를 중요한 가치로 여기나요?",
            "예측 가능하고 안정적인 환경을 선호하나요?",
            "스스로 선택하고 행동할 자유를 중요하게 생각하나요?",
            "맡은 역할과 책임을 다하는 것을 중요하게 여기나요?",
            "목표를 이루고 성과를 내는 것을 중요하게 생각하나요?",
            "사람을 공정하게 대하는 것을 중요한 원칙으로 삼나요?",
            "공동의 목표를 위해 꾸준히 기여하는 편인가요?"
        ),
        "repair" to listOf(
            "잘못을 발견하면 변명보다 먼저 인정하려 하나요?",
            "다른 사람의 피드백을 실제 행동에 반영하나요?",
            "문제를 해결한 뒤 행동을 바꾸려고 노력하나요?",
            "실패해도 방법을 바꾸어 다시 시도하나요?",
            "어려운 일을 겪은 뒤 감정을 정리하는 시간이 필요한가요?",
            "같은 실수를 줄이기 위해 원인과 과정을 점검하나요?",
            "결과가 기대와 달라도 내 책임을 돌아보나요?",
            "새로운 경험에서 배운 점을 다음 선택에 활용하나요?"
        ),
        "play" to listOf(
            "여가 시간을 미리 계획하는 편인가요?",
            "갑작스러운 활동 제안에도 즐겁게 참여하나요?",
            "새로운 취미나 도전을 시작하는 것을 좋아하나요?",
            "조용하고 익숙한 방식으로 쉬는 것을 선호하나요?",
            "게임이나 활동에서 직접 참여하는 편인가요?",
            "유머와 가벼운 대화로 분위기를 밝게 만드는 편인가요?",
            "승패나 성과가 있는 활동을 즐기나요?",
            "함께하는 사람의 취향에 맞춰 즐기는 방식을 바꾸나요?"
        )
    )


    private val emotionAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "감정이 뒤섞이면 일단 판단을 미루고 조용히 시간을 보낸다.", setOf("감정_거리두기", "숙고")),
            QuestionAnswerOption(2, "몸의 긴장이나 기분 변화부터 살피며 어떤 상태인지 짐작한다.", setOf("신체신호_인식", "내적관찰")),
            QuestionAnswerOption(3, "지금 느끼는 감정을 몇 가지 익숙한 단어로 구분해 본다.", setOf("감정_명명", "자기인식")),
            QuestionAnswerOption(4, "감정이 생긴 이유와 원하는 것을 말이나 글로 정리한다.", setOf("감정_언어화", "욕구인식")),
            QuestionAnswerOption(5, "감정의 원인과 필요를 구체적으로 파악해 다른 사람에게 설명한다.", setOf("감정_명료화", "감정_공유"))
        ),
        listOf(
            QuestionAnswerOption(1, "좋은 일을 혼자 간직하며 마음속으로 충분히 즐긴다.", setOf("긍정감정_내적경험", "사적표현")),
            QuestionAnswerOption(2, "가까운 사람 한 명에게 나중에 조용히 알린다.", setOf("선택적_공유", "친밀관계")),
            QuestionAnswerOption(3, "상대가 물어보거나 자연스러운 계기가 생기면 이야기한다.", setOf("상황기반_공유", "반응관찰")),
            QuestionAnswerOption(4, "기쁜 마음이 들면 가까운 사람에게 먼저 소식을 전한다.", setOf("자발적_공유", "긍정표현")),
            QuestionAnswerOption(5, "기쁨을 주변 사람들과 적극적으로 나누며 함께 축하한다.", setOf("확장된_공유", "사회적_표현"))
        ),
        listOf(
            QuestionAnswerOption(1, "불편해도 바로 드러내지 않고 혼자 감당하거나 넘긴다.", setOf("불편감_억제", "갈등회피")),
            QuestionAnswerOption(2, "표정이나 말투에 조금 드러나지만 이유는 설명하지 않는다.", setOf("간접표현", "비언어표현")),
            QuestionAnswerOption(3, "상대가 알아차리거나 물으면 불편했던 점을 말한다.", setOf("반응후_표현", "조건부_표현")),
            QuestionAnswerOption(4, "상황이 적절할 때 무엇이 불편했는지 차분히 설명한다.", setOf("직접표현", "상황조절")),
            QuestionAnswerOption(5, "불편함을 느끼면 이유와 바라는 변화를 분명하게 전달한다.", setOf("명확한_표현", "요구전달"))
        ),
        listOf(
            QuestionAnswerOption(1, "말로 설명하기보다 혼자 생각하며 감정이 가라앉기를 기다린다.", setOf("비언어_정리", "내적처리")),
            QuestionAnswerOption(2, "짧은 말이나 표정으로 상태만 알리고 자세한 설명은 미룬다.", setOf("간결표현", "설명유보")),
            QuestionAnswerOption(3, "무슨 감정인지 대략 설명하고 정확한 표현은 나중에 찾는다.", setOf("부분적_언어화", "점진적_정리")),
            QuestionAnswerOption(4, "상황과 감정을 구분해 상대가 이해할 수 있게 설명한다.", setOf("맥락화", "감정_설명")),
            QuestionAnswerOption(5, "감정의 미묘한 차이와 그 배경까지 구체적인 말로 표현한다.", setOf("정교한_언어화", "자기이해"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대의 감정 변화가 드러나도 알아차리는 데 시간이 걸린다.", setOf("정서신호_늦은인식", "관찰시간")),
            QuestionAnswerOption(2, "표정이나 말투가 평소와 크게 달라질 때 변화를 눈치챈다.", setOf("명확한_신호인식", "비언어단서")),
            QuestionAnswerOption(3, "말과 행동이 평소와 다른 점을 살피며 상태를 짐작한다.", setOf("행동변화_관찰", "맥락관찰")),
            QuestionAnswerOption(4, "작은 말투나 반응의 변화에서도 감정의 단서를 알아차린다.", setOf("미세신호_인식", "정서민감성")),
            QuestionAnswerOption(5, "표현되지 않은 감정도 맥락을 살펴 조심스럽게 확인한다.", setOf("맥락기반_추론", "확인질문"))
        ),
        listOf(
            QuestionAnswerOption(1, "감정이 강해지면 일단 표현을 멈추고 혼자 진정한다.", setOf("표현중단", "자기진정")),
            QuestionAnswerOption(2, "말을 줄이거나 자리를 잠시 벗어나 감정이 가라앉기를 기다린다.", setOf("거리두기", "충동조절")),
            QuestionAnswerOption(3, "핵심 감정만 짧게 말하고 자세한 대화는 뒤로 미룬다.", setOf("부분표현", "대화유보")),
            QuestionAnswerOption(4, "감정은 알리되 표현의 강도와 시점을 조절한다.", setOf("조절된_표현", "시점선택")),
            QuestionAnswerOption(5, "감정이 강해도 현재 느끼는 점과 필요한 대화를 분명히 전한다.", setOf("감정표현_유지", "명시적_소통"))
        ),
        listOf(
            QuestionAnswerOption(1, "고마움이나 만족을 느껴도 마음속으로만 간직하는 편이다.", setOf("긍정감정_내면화", "비표현")),
            QuestionAnswerOption(2, "특별한 계기가 있을 때 짧게 고마움을 표현한다.", setOf("간헐적_감사표현", "계기중심")),
            QuestionAnswerOption(3, "상대가 알아주었으면 하는 순간에 말이나 행동으로 전한다.", setOf("필요기반_표현", "선택적_표현")),
            QuestionAnswerOption(4, "작은 배려나 성취에도 고마움과 만족을 자주 표현한다.", setOf("일상적_긍정표현", "감사표현")),
            QuestionAnswerOption(5, "구체적으로 무엇이 좋았는지 말하며 긍정적인 마음을 적극 나눈다.", setOf("구체적_인정", "적극적_공유"))
        ),
        listOf(
            QuestionAnswerOption(1, "감정 표현을 거의 하지 않고 상황이 지나가도록 둔다.", setOf("표현최소화", "상황의존")),
            QuestionAnswerOption(2, "상대나 장소가 안전하다고 느껴질 때만 표현한다.", setOf("안전조건", "선택적_개방")),
            QuestionAnswerOption(3, "상황에 따라 표현하되 조절 기준이 뚜렷하지는 않다.", setOf("상황반응", "조절기준_유동")),
            QuestionAnswerOption(4, "상대의 이해도와 대화 목적에 맞춰 표현의 양을 조절한다.", setOf("상대맞춤", "목적기반_조절")),
            QuestionAnswerOption(5, "상대와 상황을 살피면서도 필요한 감정과 요구는 빠뜨리지 않고 전한다.", setOf("맥락조절", "핵심전달"))
        )
    )


    private val conflictAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "의견이 다르면 바로 반응하지 않고 대화를 멈춘 뒤 혼자 생각한다.", setOf("즉시대응_유보", "내적숙고")),
            QuestionAnswerOption(2, "상대의 말을 끝까지 들은 다음 내 생각을 정리한다.", setOf("경청후_정리", "정보수집")),
            QuestionAnswerOption(3, "서로 다른 지점을 확인하고 쟁점을 나누어 본다.", setOf("쟁점분리", "관점비교")),
            QuestionAnswerOption(4, "내 입장을 설명하면서 상대가 중요하게 보는 점을 확인한다.", setOf("상호설명", "관점확인")),
            QuestionAnswerOption(5, "의견 차이가 생기면 대화를 주도해 해결 방향을 바로 찾는다.", setOf("즉시논의", "해결주도"))
        ),
        listOf(
            QuestionAnswerOption(1, "긴장이 높아지면 대화를 중단하고 진정될 때까지 거리를 둔다.", setOf("대화중단", "정서적_거리두기")),
            QuestionAnswerOption(2, "감정이 가라앉을 시간을 요청하고 다시 이야기할 시점을 정한다.", setOf("시간요청", "재논의_약속")),
            QuestionAnswerOption(3, "잠시 쉬면서도 논의해야 할 문제를 메모해 둔다.", setOf("일시중단", "쟁점보존")),
            QuestionAnswerOption(4, "긴장된 상태임을 알리고 말의 속도와 강도를 낮춰 대화를 이어간다.", setOf("긴장_명시", "표현강도_조절")),
            QuestionAnswerOption(5, "감정이 올라와도 핵심 쟁점을 바로 확인하며 해결을 시도한다.", setOf("감정상태_수용", "즉시해결"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대의 말에 반응하느라 논의의 핵심을 놓치는 경우가 있다.", setOf("반응중심", "논점유지_어려움")),
            QuestionAnswerOption(2, "대화가 길어지면 처음에 무엇을 해결하려 했는지 다시 확인한다.", setOf("목표재확인", "논점복귀")),
            QuestionAnswerOption(3, "서로의 주장 중 공통점과 차이점을 구분해 정리한다.", setOf("공통점_차이점", "구조화")),
            QuestionAnswerOption(4, "논의가 벗어나면 해결할 쟁점을 다시 제안한다.", setOf("논점회복", "대화조율")),
            QuestionAnswerOption(5, "핵심 문제와 결정해야 할 사항을 분명히 정하고 논의를 이끈다.", setOf("핵심정의", "논의주도"))
        ),
        listOf(
            QuestionAnswerOption(1, "문제가 생기면 당장 해결책을 찾기보다 상황이 지나가길 기다린다.", setOf("해결유보", "상황관망")),
            QuestionAnswerOption(2, "익숙한 방법이나 이전에 효과가 있었던 해결책을 먼저 떠올린다.", setOf("기존해법", "경험활용")),
            QuestionAnswerOption(3, "가능한 방법을 두세 가지 비교한 뒤 실행할 것을 고른다.", setOf("대안비교", "선택숙고")),
            QuestionAnswerOption(4, "상대와 역할을 나누어 해결책을 하나씩 시험해 본다.", setOf("공동실험", "역할분담")),
            QuestionAnswerOption(5, "여러 대안을 빠르게 제시하고 실행 가능한 방법부터 시도한다.", setOf("대안확장", "빠른실행"))
        ),
        listOf(
            QuestionAnswerOption(1, "내 방식이 틀렸을 수 있어도 바꾸기보다 기존 판단을 유지한다.", setOf("기존판단_고수", "변경저항")),
            QuestionAnswerOption(2, "상대의 지적을 들은 뒤 혼자 검토할 시간이 필요하다.", setOf("피드백_숙고", "독립검토")),
            QuestionAnswerOption(3, "상대 의견에서 타당한 부분을 찾아 내 방식과 비교한다.", setOf("타당성_검토", "비교평가")),
            QuestionAnswerOption(4, "더 나은 근거가 있으면 내 방법을 일부 수정한다.", setOf("근거기반_수정", "유연성")),
            QuestionAnswerOption(5, "내 방식이 최선이 아니라고 판단되면 대안을 받아들이고 바꾼다.", setOf("판단수정", "대안수용"))
        ),
        listOf(
            QuestionAnswerOption(1, "내 실수로 문제가 생겨도 먼저 상황이나 다른 원인을 설명한다.", setOf("책임인정_지연", "외부요인_주목")),
            QuestionAnswerOption(2, "상대가 문제를 제기하면 그때 내 책임이 있는지 살펴본다.", setOf("요청후_성찰", "책임검토")),
            QuestionAnswerOption(3, "내가 한 행동과 상황의 영향을 나누어 확인한다.", setOf("행동분석", "상황요인_분리")),
            QuestionAnswerOption(4, "내 잘못이 확인되면 이유를 설명하고 먼저 인정한다.", setOf("책임인정", "이유설명")),
            QuestionAnswerOption(5, "잘못을 인정한 뒤 상대에게 미친 영향과 수습 방법까지 제안한다.", setOf("영향인식", "회복행동"))
        ),
        listOf(
            QuestionAnswerOption(1, "비슷한 문제가 반복돼도 그때그때 상황에 맞춰 넘긴다.", setOf("반복패턴_미점검", "즉시대응")),
            QuestionAnswerOption(2, "문제가 생긴 뒤 무엇이 잘못됐는지 간단히 돌아본다.", setOf("사후회고", "원인탐색")),
            QuestionAnswerOption(3, "반복되는 상황과 그때의 조건을 비교해 공통점을 찾는다.", setOf("반복조건_비교", "패턴인식")),
            QuestionAnswerOption(4, "원인을 찾으면 다음에 바꿀 행동이나 절차를 정한다.", setOf("개선행동_설계", "예방계획")),
            QuestionAnswerOption(5, "변경한 방법을 실제로 적용하고 결과를 확인해 다시 조정한다.", setOf("개선실행", "결과점검"))
        ),
        listOf(
            QuestionAnswerOption(1, "압박을 받으면 감정에 휩쓸려 말이나 행동이 빨라진다.", setOf("압박반응", "충동조절_어려움")),
            QuestionAnswerOption(2, "상황을 피하거나 말을 줄여 긴장이 커지지 않게 한다.", setOf("회피적_조절", "표현축소")),
            QuestionAnswerOption(3, "잠시 멈춰 감정을 가라앉힌 뒤 필요한 행동을 고른다.", setOf("일시정지", "자기진정")),
            QuestionAnswerOption(4, "압박의 원인을 구분하고 지금 처리할 일부터 정한다.", setOf("문제분해", "우선순위")),
            QuestionAnswerOption(5, "긴장된 상태에서도 감정을 인식하고 의도한 방식으로 대응한다.", setOf("감정인식", "의도적_대응"))
        )
    )


    private val affectionAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "다른 사람의 평가와 관계없이 내가 중요하게 여기는 기준으로 나를 판단한다.", setOf("내적기준", "자기확신")),
            QuestionAnswerOption(2, "주변의 의견을 참고하지만 최종적으로는 스스로 납득한 판단을 따른다.", setOf("참고후_자기판단", "독립적평가")),
            QuestionAnswerOption(3, "내 기준과 주변의 반응을 비슷한 비중으로 고려한다.", setOf("내외부_균형", "평가조율")),
            QuestionAnswerOption(4, "중요한 사람의 인정이나 반응이 내 판단에 꽤 큰 영향을 준다.", setOf("관계기반_확신", "인정민감")),
            QuestionAnswerOption(5, "주변에서 잘하고 있다고 확인해 주어야 내 선택에 확신이 생긴다.", setOf("외부확인_의존", "인정욕구"))
        ),
        listOf(
            QuestionAnswerOption(1, "기대와 다른 반응을 받아도 이유를 확인한 뒤 비교적 쉽게 마음을 정리한다.", setOf("반응수용", "빠른정리")),
            QuestionAnswerOption(2, "잠시 신경 쓰이지만 다른 일에 집중하며 자연스럽게 넘긴다.", setOf("일시적_민감", "주의전환")),
            QuestionAnswerOption(3, "상대의 의도와 상황을 생각해 본 뒤 반응의 의미를 판단한다.", setOf("맥락해석", "의도확인")),
            QuestionAnswerOption(4, "왜 그런 반응이었는지 여러 번 떠올리며 내 행동을 돌아본다.", setOf("반응반추", "자기검토")),
            QuestionAnswerOption(5, "기대와 다른 반응이 오래 마음에 남고 내 가치까지 의심하게 된다.", setOf("평가영향_지속", "자기가치_흔들림"))
        ),
        listOf(
            QuestionAnswerOption(1, "칭찬을 들으면 고맙게 여기지만 이후 행동이나 동기는 크게 달라지지 않는다.", setOf("칭찬수용", "내적동기")),
            QuestionAnswerOption(2, "칭찬은 기분을 좋게 하지만 스스로 세운 기준을 더 중요하게 여긴다.", setOf("긍정반응", "자기기준")),
            QuestionAnswerOption(3, "칭찬과 내 평가가 모두 비슷하게 동기와 자신감에 영향을 준다.", setOf("내외부_동기균형", "자신감조율")),
            QuestionAnswerOption(4, "구체적인 인정을 받으면 다음에도 더 잘하고 싶은 마음이 커진다.", setOf("인정기반_동기", "성취강화")),
            QuestionAnswerOption(5, "주변의 칭찬과 인정이 있어야 내가 잘하고 있다는 확신과 의욕이 크게 생긴다.", setOf("외부인정_동기", "칭찬민감"))
        ),
        listOf(
            QuestionAnswerOption(1, "작은 성취는 당연한 과정으로 여기고 다음 과제로 넘어간다.", setOf("성취_내면화", "성과절제")),
            QuestionAnswerOption(2, "결과를 스스로 확인하며 잘한 점을 조용히 인정한다.", setOf("자기인정", "내적보상")),
            QuestionAnswerOption(3, "성취의 의미를 돌아보고 필요하면 가까운 사람과 기쁨을 나눈다.", setOf("성취성찰", "선택적_공유")),
            QuestionAnswerOption(4, "노력과 결과를 주변에 알리고 축하받는 과정도 중요하게 여긴다.", setOf("성취공유", "사회적_인정")),
            QuestionAnswerOption(5, "다른 사람이 성취를 알아주고 구체적으로 인정해 줄 때 가장 큰 만족을 느낀다.", setOf("외부인정_추구", "성과확인"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대의 반응이 일정하지 않아도 각자의 상황을 고려하며 유연하게 받아들인다.", setOf("변동수용", "유연성")),
            QuestionAnswerOption(2, "기본적인 신뢰가 있다면 연락이나 태도의 작은 차이는 크게 문제 삼지 않는다.", setOf("기본신뢰", "낮은확인욕구")),
            QuestionAnswerOption(3, "중요한 약속과 평소 태도에서 일정한 일관성이 있으면 편안하다.", setOf("핵심일관성", "기준선")),
            QuestionAnswerOption(4, "관계에서 예측 가능한 연락과 반응이 유지되어야 안정감을 느낀다.", setOf("예측가능성", "일관성욕구")),
            QuestionAnswerOption(5, "상대의 태도나 관심이 조금만 달라져도 이유를 확인해야 마음이 놓인다.", setOf("변화민감", "안정확인욕구"))
        ),
        listOf(
            QuestionAnswerOption(1, "정보를 충분히 확인했다면 다른 사람의 동의 없이도 결정하고 실행한다.", setOf("독립결정", "자기확신")),
            QuestionAnswerOption(2, "필요한 경우에만 신뢰하는 한두 사람에게 의견을 묻는다.", setOf("선택적_확인", "제한적_의견수렴")),
            QuestionAnswerOption(3, "결정의 중요도에 따라 혼자 판단할지 함께 확인할지 정한다.", setOf("중요도기반_확인", "상황조절")),
            QuestionAnswerOption(4, "결정하기 전에 주변 사람들의 생각을 폭넓게 듣는 편이다.", setOf("폭넓은_의견수렴", "외부참고")),
            QuestionAnswerOption(5, "다른 사람의 확인이나 동의가 없으면 결정한 뒤에도 불안한 편이다.", setOf("확인필요", "결정불안"))
        ),
        listOf(
            QuestionAnswerOption(1, "타인의 평가와 다른 결론이어도 내 기준과 근거가 분명하면 그대로 선택한다.", setOf("자기기준_유지", "평가독립")),
            QuestionAnswerOption(2, "평가를 듣고 검토하되 근거가 부족하면 기존 판단을 유지한다.", setOf("비판적_수용", "근거중심")),
            QuestionAnswerOption(3, "외부 평가와 내 판단이 다르면 각각의 근거를 비교해 조정한다.", setOf("근거비교", "판단조율")),
            QuestionAnswerOption(4, "주변의 반응을 고려해 내 선택이나 표현을 일부 수정하는 편이다.", setOf("평가반영", "행동조정")),
            QuestionAnswerOption(5, "주변의 부정적인 평가를 받으면 내 판단이 틀렸다고 느껴 바꾸고 싶어진다.", setOf("평가민감", "외부기준_영향"))
        ),
        listOf(
            QuestionAnswerOption(1, "실수했을 때 자신을 강하게 비판하며 부족한 점부터 떠올린다.", setOf("자기비판", "실수반추")),
            QuestionAnswerOption(2, "실수를 인정하지만 스스로를 격려하는 말은 쉽게 나오지 않는다.", setOf("자기격려_어려움", "책임수용")),
            QuestionAnswerOption(3, "잘못한 점과 잘한 점을 함께 돌아보며 균형 있게 평가한다.", setOf("균형적_자기평가", "자기성찰")),
            QuestionAnswerOption(4, "실수의 원인을 살핀 뒤 다음에 시도할 방법을 스스로 제안한다.", setOf("건설적_자기격려", "재시도")),
            QuestionAnswerOption(5, "결과가 좋지 않아도 노력과 배움을 인정하며 자신에게 따뜻하게 말한다.", setOf("자기연민", "내적지지"))
        )
    )

    private val independenceAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "중요한 결정은 관련된 사람들과 충분히 상의해 공동으로 정하는 편이다.", setOf("공동판단", "의견수렴")),
            QuestionAnswerOption(2, "주변 의견을 먼저 듣고 공통된 방향 안에서 내 선택을 정한다.", setOf("협의후_선택", "합의중심")),
            QuestionAnswerOption(3, "함께 논의하되 사안에 따라 개인 판단과 공동 판단을 나눈다.", setOf("공동_개인_균형", "상황판단")),
            QuestionAnswerOption(4, "내가 맡은 부분은 스스로 결정하고 결과를 공유하는 편이다.", setOf("담당영역_자율", "책임분리")),
            QuestionAnswerOption(5, "다른 사람과 상의하기보다 내 기준으로 빠르게 판단하고 실행한다.", setOf("독립판단", "자기결정"))
        ),
        listOf(
            QuestionAnswerOption(1, "쉬는 시간에도 가까운 사람과 함께 보내는 편이 더 편안하다.", setOf("동행선호", "공유시간")),
            QuestionAnswerOption(2, "혼자 있는 시간도 좋지만 누군가 곁에 있으면 더 안정된다.", setOf("동반안정", "낮은_개인시간")),
            QuestionAnswerOption(3, "함께하는 시간과 혼자 있는 시간이 비슷하게 필요하다.", setOf("개인시간_균형", "시간조율")),
            QuestionAnswerOption(4, "일정한 개인 시간이 있어야 다른 사람과의 시간도 즐길 수 있다.", setOf("개인시간_필요", "회복공간")),
            QuestionAnswerOption(5, "방해받지 않고 혼자 집중하거나 쉬는 시간이 충분해야 편안하다.", setOf("독립시간_중시", "개인공간"))
        ),
        listOf(
            QuestionAnswerOption(1, "관계를 유지하기 위해 내 일정이나 선호를 자주 양보하는 편이다.", setOf("경계유연", "양보중심")),
            QuestionAnswerOption(2, "부담이 크지 않다면 부탁을 우선 들어주고 나중에 내 사정을 조정한다.", setOf("수용후_조정", "관계우선")),
            QuestionAnswerOption(3, "상대의 필요와 내 여건을 비교해 가능한 범위를 정한다.", setOf("상호조율", "경계균형")),
            QuestionAnswerOption(4, "어려운 부탁에는 가능한 범위와 이유를 분명히 설명한다.", setOf("명확한_경계", "한계설명")),
            QuestionAnswerOption(5, "관계가 불편해지더라도 내 시간과 기준을 침해하는 요구는 거절한다.", setOf("강한_경계", "자기보호"))
        ),
        listOf(
            QuestionAnswerOption(1, "어려움이 생기면 주변에 바로 알리고 함께 해결하는 편이다.", setOf("도움요청_개방", "협력활용")),
            QuestionAnswerOption(2, "혼자 해보다가 막히면 비교적 편하게 도움을 구한다.", setOf("필요시_요청", "유연한_의존")),
            QuestionAnswerOption(3, "문제의 중요도와 상대의 여건을 살펴 도움을 요청할지 정한다.", setOf("상황기반_요청", "자원판단")),
            QuestionAnswerOption(4, "가능한 한 스스로 해결하고 꼭 필요한 부분만 도움을 청한다.", setOf("제한적_요청", "자기해결")),
            QuestionAnswerOption(5, "다른 사람에게 맡기기보다 시간이 걸려도 혼자 해결하는 편이다.", setOf("독립해결", "도움요청_억제"))
        ),
        listOf(
            QuestionAnswerOption(1, "공동 과제에서는 역할을 함께 조정하며 서로의 일을 유연하게 돕는다.", setOf("유동적_협력", "상호지원")),
            QuestionAnswerOption(2, "큰 역할은 나누되 진행 중 필요한 일은 서로 보완한다.", setOf("역할분담_협력", "상호보완")),
            QuestionAnswerOption(3, "공동 책임과 개인 책임을 함께 정해 균형 있게 수행한다.", setOf("공동개인_책임", "역할균형")),
            QuestionAnswerOption(4, "각자 맡은 범위와 결과를 명확히 정해 독립적으로 수행한다.", setOf("명확한_분담", "개별책임")),
            QuestionAnswerOption(5, "다른 사람의 방식에 맞추기보다 내 담당 영역을 독자적으로 완성한다.", setOf("독립수행", "자율책임"))
        ),
        listOf(
            QuestionAnswerOption(1, "함께 정한 방향이라면 내 의견과 달라도 적극적으로 맞춰가는 편이다.", setOf("합의우선", "의견조정")),
            QuestionAnswerOption(2, "상대의 근거가 설득력 있으면 내 생각을 비교적 쉽게 바꾼다.", setOf("유연한_수정", "근거수용")),
            QuestionAnswerOption(3, "공통 목표와 개인 기준을 함께 고려해 조정점을 찾는다.", setOf("상호조정", "기준균형")),
            QuestionAnswerOption(4, "내가 중요하게 보는 기준은 설명하고 가능한 부분만 조정한다.", setOf("자기기준_설명", "부분조정")),
            QuestionAnswerOption(5, "충분히 검토한 내 의견은 합의가 어렵더라도 쉽게 바꾸지 않는다.", setOf("독립의견_유지", "판단고수"))
        ),
        listOf(
            QuestionAnswerOption(1, "주변에서 역할이나 순서를 정해주면 그에 맞춰 시작하는 편이다.", setOf("외부구조_활용", "지시기반")),
            QuestionAnswerOption(2, "함께 계획을 세우면 그 안에서 맡은 일을 먼저 시작한다.", setOf("공동계획_실행", "역할기반")),
            QuestionAnswerOption(3, "필요한 방향을 확인한 뒤 상황에 맞게 스스로 시작한다.", setOf("상황확인후_주도", "자율착수")),
            QuestionAnswerOption(4, "해야 할 일을 스스로 정리하고 먼저 실행하는 편이다.", setOf("자기주도_착수", "계획실행")),
            QuestionAnswerOption(5, "목표와 방법을 직접 정하고 다른 사람의 지시 없이도 추진한다.", setOf("독립주도", "자기설계"))
        ),
        listOf(
            QuestionAnswerOption(1, "서로의 도움과 의지에 자연스럽게 기대며 함께 해결하는 것이 편하다.", setOf("상호의존", "공동해결")),
            QuestionAnswerOption(2, "필요할 때 서로 기대고 각자 맡은 일은 독립적으로 처리한다.", setOf("상호지원_균형", "역할자율")),
            QuestionAnswerOption(3, "함께할 일과 각자 해결할 일을 상황에 따라 나눈다.", setOf("상황기반_의존", "협력자율_조절")),
            QuestionAnswerOption(4, "가능한 일은 각자 처리하고 필요한 부분만 서로 돕는 편이다.", setOf("제한적_상호의존", "독립처리")),
            QuestionAnswerOption(5, "서로에게 기대기보다 각자 책임지고 해결하는 관계가 가장 편안하다.", setOf("독립성_우선", "낮은_상호의존"))
        )
    )


    private val communicationAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "상대의 말을 듣는 동안 내 생각을 정리하고 필요한 순간에만 짧게 반응한다.", setOf("숙고형_경청", "반응절제")),
            QuestionAnswerOption(2, "상대의 말을 끊지 않고 들은 뒤 이해한 내용을 간단히 되짚는다.", setOf("확인형_경청", "요약반응")),
            QuestionAnswerOption(3, "상대의 말을 들으며 질문과 반응을 섞어 대화를 이어간다.", setOf("상호작용_경청", "질문반응")),
            QuestionAnswerOption(4, "상대의 말뿐 아니라 감정과 말하지 않은 의도까지 살피며 듣는다.", setOf("공감형_경청", "정서단서_관찰")),
            QuestionAnswerOption(5, "상대가 충분히 이해받았다고 느끼도록 감정과 관점을 적극 확인한다.", setOf("적극적_공감", "관점반영"))
        ),
        listOf(
            QuestionAnswerOption(1, "오해를 피하려고 표현을 완곡하게 하고 상대가 불편하지 않을지 먼저 살핀다.", setOf("완곡표현", "관계배려")),
            QuestionAnswerOption(2, "핵심은 말하되 상대가 받아들이기 쉬운 표현을 골라 전달한다.", setOf("배려있는_직접성", "표현조절")),
            QuestionAnswerOption(3, "상황의 중요도에 따라 돌려 말하거나 분명하게 말하는 방식을 바꾼다.", setOf("상황기반_직접성", "표현선택")),
            QuestionAnswerOption(4, "불필요한 오해가 생기지 않도록 내 생각과 요구를 분명하게 말한다.", setOf("명료한_표현", "요구명시")),
            QuestionAnswerOption(5, "불편한 주제라도 핵심을 바로 말하고 모호한 표현을 남기지 않는다.", setOf("강한_직접성", "모호성_최소화"))
        ),
        listOf(
            QuestionAnswerOption(1, "문제를 해결할 방법부터 찾고 감정은 필요할 때만 다룬다.", setOf("해결우선", "정서논의_후순위")),
            QuestionAnswerOption(2, "상대의 감정을 짧게 확인한 뒤 해결 방향을 함께 살핀다.", setOf("감정확인_후해결", "균형적_접근")),
            QuestionAnswerOption(3, "감정과 사실을 모두 듣고 대화의 목적에 따라 순서를 정한다.", setOf("감정사실_통합", "목적기반_순서")),
            QuestionAnswerOption(4, "해결책을 말하기 전에 상대가 어떤 마음인지 충분히 이해하려 한다.", setOf("공감우선", "정서적_경청")),
            QuestionAnswerOption(5, "상대가 감정을 충분히 표현하고 이해받았다고 느낄 때까지 공감을 우선한다.", setOf("정서공감_최우선", "감정수용"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대가 요청하기 전에는 해결책을 제안하기보다 이야기를 들어준다.", setOf("요청대기", "비지시적_경청")),
            QuestionAnswerOption(2, "상대가 원하는 도움의 종류를 먼저 물어본 뒤 필요한 제안을 한다.", setOf("필요확인", "맞춤형_조언")),
            QuestionAnswerOption(3, "상황에 따라 공감과 해결책 제시의 비중을 조절한다.", setOf("공감해결_균형", "상황조절")),
            QuestionAnswerOption(4, "문제의 원인과 가능한 대안을 정리해 실행할 방법을 제안한다.", setOf("분석형_해결제안", "대안구성")),
            QuestionAnswerOption(5, "상대가 막막해하면 먼저 구체적인 해결책과 실행 순서를 제시한다.", setOf("선제적_해결제안", "실행주도"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대의 말을 우선 받아들이고 추가 질문은 꼭 필요할 때만 한다.", setOf("수용적_대화", "낮은_질문빈도")),
            QuestionAnswerOption(2, "모르는 부분이 있어도 대화 흐름을 끊지 않도록 나중에 확인한다.", setOf("흐름우선", "질문유보")),
            QuestionAnswerOption(3, "중요한 부분에서만 질문해 이해를 확인한다.", setOf("핵심확인", "선별질문")),
            QuestionAnswerOption(4, "정확히 이해하기 위해 배경과 이유를 구체적으로 질문한다.", setOf("맥락질문", "이유탐색")),
            QuestionAnswerOption(5, "상대의 의미를 놓치지 않도록 세부 내용까지 질문하며 확인한다.", setOf("정밀확인", "적극적_질문"))
        ),
        listOf(
            QuestionAnswerOption(1, "말로 표현된 내용과 명시된 사실을 중심으로 이해한다.", setOf("표면정보_중심", "명시적_단서")),
            QuestionAnswerOption(2, "말의 내용에 더해 당시의 상황과 역할을 함께 고려한다.", setOf("상황맥락_고려", "역할인식")),
            QuestionAnswerOption(3, "말과 행동, 상황을 함께 살펴 의미를 종합한다.", setOf("다중단서_통합", "행동관찰")),
            QuestionAnswerOption(4, "상대의 말투와 관계의 흐름에서 숨은 전제나 감정을 추론한다.", setOf("암묵맥락_추론", "정서맥락")),
            QuestionAnswerOption(5, "말하지 않은 기대와 관계의 역사까지 고려해 대화의 의미를 해석한다.", setOf("관계맥락_통합", "장기맥락"))
        ),
        listOf(
            QuestionAnswerOption(1, "생각을 충분히 정리한 뒤 한 번에 길게 설명하는 편이다.", setOf("숙고후_발화", "긴호흡_설명")),
            QuestionAnswerOption(2, "핵심을 먼저 짧게 말하고 질문을 받으며 내용을 보충한다.", setOf("핵심선행", "단계적_보충")),
            QuestionAnswerOption(3, "상대의 반응에 맞춰 설명의 속도와 길이를 조절한다.", setOf("상대반응_조절", "대화속도_유연성")),
            QuestionAnswerOption(4, "대화가 끊기지 않도록 생각나는 내용을 자연스럽게 이어 말한다.", setOf("즉시표현", "연속발화")),
            QuestionAnswerOption(5, "떠오른 생각과 감정을 빠르게 공유하며 대화의 흐름을 적극적으로 만든다.", setOf("빠른_표현", "대화주도"))
        ),
        listOf(
            QuestionAnswerOption(1, "피드백을 들으면 일단 거리를 두고 혼자 생각할 시간이 필요하다.", setOf("피드백_유보", "독립검토")),
            QuestionAnswerOption(2, "감정이 가라앉은 뒤 피드백의 타당성을 차분히 살핀다.", setOf("정서안정후_검토", "숙고")),
            QuestionAnswerOption(3, "상대의 의도와 근거를 확인하고 수용할 부분을 구분한다.", setOf("의도근거_확인", "선별수용")),
            QuestionAnswerOption(4, "유용한 피드백은 대화 중 바로 질문하며 적용 방법을 찾는다.", setOf("즉시검토", "적용탐색")),
            QuestionAnswerOption(5, "비판도 성장의 자료로 받아들이고 구체적인 개선 행동을 바로 정한다.", setOf("적극적_피드백수용", "개선실행"))
        )
    )

    private val trustAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "약속을 지키기 어려워지면 가능한 한 빨리 알리고 대안을 함께 찾는다.", setOf("사전고지", "대안제시")),
            QuestionAnswerOption(2, "예상치 못한 사정이 생겨도 약속을 지키려 노력하고 필요한 경우 설명한다.", setOf("약속유지_노력", "상황설명")),
            QuestionAnswerOption(3, "약속의 중요도와 현실적인 여건을 고려해 지킬 범위를 다시 합의한다.", setOf("현실기반_재합의", "기대조정")),
            QuestionAnswerOption(4, "작은 약속도 정확히 지키도록 미리 일정과 준비를 관리한다.", setOf("체계적_이행", "사전관리")),
            QuestionAnswerOption(5, "약속은 어떤 상황에서도 우선 지켜야 한다고 생각하며 예외를 최소화한다.", setOf("엄격한_약속준수", "원칙중심"))
        ),
        listOf(
            QuestionAnswerOption(1, "불리한 사실은 상황이 정리된 뒤 필요한 범위에서 설명하는 편이다.", setOf("정보공개_유보", "선별공개")),
            QuestionAnswerOption(2, "상대가 물어보면 사실대로 답하고 먼저 알릴 필요는 판단한다.", setOf("요청기반_공개", "공개판단")),
            QuestionAnswerOption(3, "상대에게 영향을 주는 사실은 적절한 시점에 솔직하게 알린다.", setOf("영향기반_공개", "시점조절")),
            QuestionAnswerOption(4, "불편하더라도 오해를 막기 위해 중요한 사실을 먼저 공유한다.", setOf("선제적_공개", "오해예방")),
            QuestionAnswerOption(5, "내게 불리한 내용도 숨기지 않고 관련된 사실을 투명하게 설명한다.", setOf("높은_투명성", "전면적_솔직함"))
        ),
        listOf(
            QuestionAnswerOption(1, "말과 행동이 달라도 각자의 사정이 있을 수 있다고 보고 상황을 살핀다.", setOf("변동수용", "상황고려")),
            QuestionAnswerOption(2, "한두 번의 차이는 넘기지만 반복되는지 지켜본다.", setOf("반복관찰", "유예판단")),
            QuestionAnswerOption(3, "중요한 약속과 행동이 대체로 일치하는지를 기준으로 신뢰한다.", setOf("핵심일치", "행동기준")),
            QuestionAnswerOption(4, "말한 내용이 실제 행동으로 이어지는지 꾸준히 확인한다.", setOf("행동검증", "지속관찰")),
            QuestionAnswerOption(5, "말과 행동이 조금이라도 자주 다르면 신뢰하기 어렵다고 느낀다.", setOf("불일치민감", "높은_일관성기준"))
        ),
        listOf(
            QuestionAnswerOption(1, "가까운 사이에서는 사적인 정보와 시간을 자연스럽게 공유하는 편이다.", setOf("경계개방", "높은_공유")),
            QuestionAnswerOption(2, "상대가 편안해하는 범위 안에서 사생활을 공유한다.", setOf("상대기반_공유", "경계배려")),
            QuestionAnswerOption(3, "친밀도와 정보의 성격에 따라 공유 범위를 정한다.", setOf("친밀도기반_경계", "정보선별")),
            QuestionAnswerOption(4, "가까운 사이여도 개인적인 공간과 정보는 분명히 구분한다.", setOf("개인경계_명확", "사생활보호")),
            QuestionAnswerOption(5, "친밀함과 별개로 사생활과 개인 영역은 엄격히 지켜져야 한다고 본다.", setOf("강한_사생활경계", "독립영역"))
        ),
        listOf(
            QuestionAnswerOption(1, "위험이 있더라도 관계와 기회를 믿고 먼저 시도하는 편이다.", setOf("낙관적_위험수용", "기회우선")),
            QuestionAnswerOption(2, "큰 문제가 없을 것으로 보이면 세부 확인을 줄이고 진행한다.", setOf("간편검토", "낮은_위험회피")),
            QuestionAnswerOption(3, "얻을 수 있는 것과 감수할 위험을 비교해 결정한다.", setOf("위험편익_균형", "비교판단")),
            QuestionAnswerOption(4, "불확실한 부분을 확인하고 안전장치를 마련한 뒤 진행한다.", setOf("사전확인", "위험관리")),
            QuestionAnswerOption(5, "충분히 검증되지 않은 상황은 피하고 확실한 근거가 있을 때만 선택한다.", setOf("높은_위험회피", "검증우선"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대가 평소와 다르게 행동해도 먼저 믿고 기다리는 편이다.", setOf("기본신뢰", "확인유보")),
            QuestionAnswerOption(2, "특별한 징후가 없다면 추가 확인 없이 상황을 받아들인다.", setOf("낮은_확인욕구", "상황수용")),
            QuestionAnswerOption(3, "걱정이 생기면 필요한 사실만 확인하고 판단을 마친다.", setOf("필요기반_확인", "사실점검")),
            QuestionAnswerOption(4, "불확실한 점이 남으면 직접 물어보거나 근거를 확인한다.", setOf("적극적_확인", "불확실성_해소")),
            QuestionAnswerOption(5, "마음이 놓일 때까지 상대의 설명과 행동을 반복해서 확인하고 싶다.", setOf("반복확인", "높은_확인욕구"))
        ),
        listOf(
            QuestionAnswerOption(1, "맡은 일은 내 몫으로 여기고 별도 요청이 없어도 끝까지 책임진다.", setOf("내적책임", "자발적_완수")),
            QuestionAnswerOption(2, "내 역할을 우선 마무리하고 필요한 부분은 주변과 협의한다.", setOf("역할책임", "협의")),
            QuestionAnswerOption(3, "책임 범위와 공동 책임을 구분해 합의한 만큼 수행한다.", setOf("책임범위_명확", "공동책임")),
            QuestionAnswerOption(4, "문제가 생기면 내 몫뿐 아니라 전체 결과를 위해 추가로 움직인다.", setOf("확장된_책임", "문제수습")),
            QuestionAnswerOption(5, "결과가 기대에 못 미치면 원인과 관계없이 해결될 때까지 주도적으로 책임진다.", setOf("강한_책임주도", "결과책임"))
        ),
        listOf(
            QuestionAnswerOption(1, "신뢰가 깨지면 관계를 유지하기 어렵다고 보고 거리를 두는 편이다.", setOf("신뢰손상_거리두기", "관계보호")),
            QuestionAnswerOption(2, "시간을 두고 상대의 행동이 달라지는지 지켜본다.", setOf("시간기반_회복", "행동관찰")),
            QuestionAnswerOption(3, "무엇이 잘못됐는지 확인하고 회복 가능성과 한계를 함께 판단한다.", setOf("원인확인", "회복가능성_평가")),
            QuestionAnswerOption(4, "상대가 책임을 인정하고 구체적으로 행동을 바꾸면 다시 신뢰를 쌓는다.", setOf("책임기반_회복", "행동변화")),
            QuestionAnswerOption(5, "문제를 직접 대화로 다루고 서로의 약속과 회복 과정을 명확히 정한다.", setOf("대화기반_회복", "공동약속"))
        )
    )


    private val noveltyAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "익숙한 방법이 검증되어 있다면 굳이 새로운 방식을 시도하지 않는다.", setOf("검증방식_선호", "변화절제")),
            QuestionAnswerOption(2, "기존 방식에 불편이 있을 때 필요한 부분만 새롭게 바꿔 본다.", setOf("필요기반_변화", "점진적_시도")),
            QuestionAnswerOption(3, "익숙한 방법과 새로운 방법의 장단점을 비교해 선택한다.", setOf("비교후_선택", "균형적_탐색")),
            QuestionAnswerOption(4, "흥미로운 방법이 있으면 기존 방식과 함께 시험해 보는 편이다.", setOf("탐색적_시도", "병행실험")),
            QuestionAnswerOption(5, "효율이나 재미를 높일 수 있다면 낯선 방법도 적극적으로 시도한다.", setOf("적극적_실험", "새로움_추구"))
        ),
        listOf(
            QuestionAnswerOption(1, "계획에 없던 변화가 생기면 원래 일정과 방식을 유지하려 한다.", setOf("계획유지", "변화저항")),
            QuestionAnswerOption(2, "변화의 이유와 영향을 확인한 뒤 필요한 만큼만 조정한다.", setOf("변화검토", "선택적_수용")),
            QuestionAnswerOption(3, "상황에 따라 계획을 유지하거나 바꾸는 편이다.", setOf("상황기반_수용", "유연한_판단")),
            QuestionAnswerOption(4, "새로운 가능성이 보이면 계획을 수정해 경험해 보려 한다.", setOf("가능성_탐색", "계획수정")),
            QuestionAnswerOption(5, "예상하지 못한 변화도 새로운 기회로 여기며 적극적으로 받아들인다.", setOf("변화환영", "기회지향"))
        ),
        listOf(
            QuestionAnswerOption(1, "가본 곳이나 잘 아는 주제를 다시 경험하는 것이 가장 편안하다.", setOf("익숙한_탐색", "반복선호")),
            QuestionAnswerOption(2, "새로운 장소나 주제도 관심이 생기면 충분히 알아본 뒤 접근한다.", setOf("정보확인후_탐색", "신중한_호기심")),
            QuestionAnswerOption(3, "익숙한 경험과 새로운 경험을 번갈아 선택한다.", setOf("탐색균형", "경험다양성")),
            QuestionAnswerOption(4, "낯선 장소나 주제를 발견하면 관련 정보를 찾아 직접 경험한다.", setOf("적극적_탐색", "현장경험")),
            QuestionAnswerOption(5, "잘 모르는 분야일수록 먼저 뛰어들어 폭넓게 경험하고 싶어진다.", setOf("강한_호기심", "개척적_탐험"))
        ),
        listOf(
            QuestionAnswerOption(1, "일상이 반복되어도 익숙한 리듬과 안정감에서 만족을 느낀다.", setOf("일상안정", "반복만족")),
            QuestionAnswerOption(2, "익숙한 일상에 작은 변화가 가끔 더해지면 충분히 즐겁다.", setOf("소규모_변화", "안정속_새로움")),
            QuestionAnswerOption(3, "일상의 안정과 새로운 경험이 비슷하게 필요하다.", setOf("일상경험_균형", "변화조절")),
            QuestionAnswerOption(4, "반복이 길어지면 새로운 활동이나 환경을 찾아 활력을 얻는다.", setOf("반복탈피", "새활동_탐색")),
            QuestionAnswerOption(5, "매일 다른 경험과 자극이 있어야 생활이 흥미롭다고 느낀다.", setOf("높은_자극욕구", "다양성_추구"))
        ),
        listOf(
            QuestionAnswerOption(1, "새로운 경험은 세부 계획이 충분히 정리된 뒤 시작하고 싶다.", setOf("사전계획_중시", "불확실성_관리")),
            QuestionAnswerOption(2, "중요한 일정과 준비물만 정하고 나머지는 현장에서 결정한다.", setOf("핵심계획", "부분적_유연성")),
            QuestionAnswerOption(3, "계획과 자유시간을 적절히 섞어 경험을 구성한다.", setOf("계획자유_균형", "유연한_구성")),
            QuestionAnswerOption(4, "큰 방향만 정하고 세부 내용은 경험하면서 채워간다.", setOf("방향중심_계획", "현장조정")),
            QuestionAnswerOption(5, "계획을 최소화하고 그때그때 끌리는 선택을 따라가는 편이다.", setOf("즉흥적_경험", "낮은_계획의존"))
        ),
        listOf(
            QuestionAnswerOption(1, "충분히 생각하지 못한 제안은 즉흥적으로 시작하지 않는 편이다.", setOf("즉흥성_낮음", "사전검토")),
            QuestionAnswerOption(2, "위험이 작고 부담이 적은 일이라면 가볍게 시도한다.", setOf("저위험_즉흥", "가벼운_시도")),
            QuestionAnswerOption(3, "기분과 여건을 살펴 즉흥적으로 움직일지 정한다.", setOf("조건부_즉흥", "상황판단")),
            QuestionAnswerOption(4, "흥미가 생기면 세부 계획 없이도 일단 시작해 본다.", setOf("자발적_시작", "즉시행동")),
            QuestionAnswerOption(5, "예상 밖의 제안이나 기회가 생기면 망설이지 않고 바로 경험한다.", setOf("높은_즉흥성", "기회즉시_활용"))
        ),
        listOf(
            QuestionAnswerOption(1, "관심이 생겨도 필요한 정보만 확인하고 깊게 파고들지는 않는다.", setOf("제한적_호기심", "필요정보_중심")),
            QuestionAnswerOption(2, "실제 도움이 될 만한 주제라면 관련 내용을 찾아본다.", setOf("실용적_탐색", "목적기반_학습")),
            QuestionAnswerOption(3, "관심 분야는 기본 원리와 배경까지 알아보려 한다.", setOf("원리탐색", "중간깊이_탐구")),
            QuestionAnswerOption(4, "흥미로운 주제는 여러 관점과 자료를 비교하며 깊이 알아본다.", setOf("다각도_탐구", "심층학습")),
            QuestionAnswerOption(5, "당장 쓸모가 없어도 궁금한 주제라면 오랫동안 파고드는 편이다.", setOf("자발적_심층탐구", "지식호기심"))
        ),
        listOf(
            QuestionAnswerOption(1, "익숙한 방식이 잘 작동하면 경험의 범위를 넓힐 필요를 크게 느끼지 않는다.", setOf("현재방식_유지", "확장욕구_낮음")),
            QuestionAnswerOption(2, "필요한 경우에만 새로운 경험을 추가해 기존 생활에 적용한다.", setOf("필요기반_확장", "점진적_적용")),
            QuestionAnswerOption(3, "익숙함을 유지하면서 정기적으로 새로운 경험을 찾아본다.", setOf("균형적_확장", "주기적_탐색")),
            QuestionAnswerOption(4, "새로운 사람이나 활동을 만나며 경험의 범위를 넓히려 한다.", setOf("관계활동_확장", "경험확대")),
            QuestionAnswerOption(5, "일부러 낯선 환경과 도전을 찾아 기존의 한계를 넘어보려 한다.", setOf("의도적_확장", "도전추구"))
        )
    )

    private val decisionAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "결정을 서두르지 않고 충분히 검토할 시간이 확보될 때 선택한다.", setOf("숙고중심", "결정유보")),
            QuestionAnswerOption(2, "핵심 정보를 확인하고 큰 문제가 없으면 결정한다.", setOf("핵심검토", "신중한_결정")),
            QuestionAnswerOption(3, "결정의 중요도와 시간 여유에 따라 속도를 조절한다.", setOf("상황기반_속도", "결정조절")),
            QuestionAnswerOption(4, "대체로 빠르게 방향을 정하고 실행하면서 필요한 부분을 보완한다.", setOf("신속결정", "실행중_보완")),
            QuestionAnswerOption(5, "기회가 있을 때 빠르게 선택하고 결과를 보며 다음 판단을 한다.", setOf("즉시결정", "행동우선"))
        ),
        listOf(
            QuestionAnswerOption(1, "이미 가진 정보로 판단할 수 있다면 추가 자료를 많이 찾지 않는다.", setOf("기존정보_활용", "정보수집_절제")),
            QuestionAnswerOption(2, "결정에 직접 필요한 핵심 자료만 찾아 확인한다.", setOf("핵심정보_수집", "목적기반_검색")),
            QuestionAnswerOption(3, "중요한 선택에서는 여러 출처의 정보를 비교한다.", setOf("다중출처_비교", "정보검증")),
            QuestionAnswerOption(4, "놓친 변수가 없는지 관련 자료와 사례를 폭넓게 살핀다.", setOf("폭넓은_수집", "변수탐색")),
            QuestionAnswerOption(5, "불확실성을 줄이기 위해 가능한 자료를 충분히 모은 뒤 결정한다.", setOf("광범위한_수집", "불확실성_최소화"))
        ),
        listOf(
            QuestionAnswerOption(1, "공동 결정에서도 내 판단을 우선하고 다른 의견은 참고로 듣는다.", setOf("개인판단_우선", "제한적_조율")),
            QuestionAnswerOption(2, "책임을 맡은 사람이 방향을 정하고 필요한 의견만 반영하는 것이 편하다.", setOf("책임자_결정", "선별의견")),
            QuestionAnswerOption(3, "각자의 의견을 듣고 사안에 맞는 수준에서 합의점을 찾는다.", setOf("합의점_탐색", "의견균형")),
            QuestionAnswerOption(4, "결정에 영향을 받는 사람들과 충분히 논의해 방향을 정한다.", setOf("참여형_결정", "폭넓은_조율")),
            QuestionAnswerOption(5, "모두가 납득할 때까지 논의하고 공동의 동의를 얻는 것을 중요하게 여긴다.", setOf("합의중심", "공동동의"))
        ),
        listOf(
            QuestionAnswerOption(1, "방향이 정해져 있지 않으면 누군가 먼저 제안할 때까지 기다리는 편이다.", setOf("주도성_낮음", "방향대기")),
            QuestionAnswerOption(2, "필요한 역할이 분명할 때 맡은 부분에서 먼저 움직인다.", setOf("역할기반_주도", "제한적_착수")),
            QuestionAnswerOption(3, "상황을 살펴 내가 나서는 것이 적절할 때 방향을 제안한다.", setOf("상황판단_주도", "선택적_제안")),
            QuestionAnswerOption(4, "문제가 생기면 해결 방향을 먼저 제시하고 실행을 시작한다.", setOf("선제적_주도", "실행개시")),
            QuestionAnswerOption(5, "불확실한 상황에서도 목표를 정하고 다른 사람을 이끌어 결정을 진행한다.", setOf("강한_주도성", "방향설정"))
        ),
        listOf(
            QuestionAnswerOption(1, "실패 가능성이 크면 익숙하고 안전한 선택을 우선한다.", setOf("위험회피", "안전우선")),
            QuestionAnswerOption(2, "손실을 감당할 수 있는 범위에서만 새로운 선택을 한다.", setOf("제한적_위험수용", "손실한도")),
            QuestionAnswerOption(3, "예상 이익과 위험을 비교해 감당할 만한 수준을 선택한다.", setOf("위험편익_비교", "균형판단")),
            QuestionAnswerOption(4, "불확실성이 있어도 기대효과가 크면 시도해 보는 편이다.", setOf("적극적_위험수용", "기회중심")),
            QuestionAnswerOption(5, "성공 가능성이 완전히 확실하지 않아도 큰 기회라면 과감히 선택한다.", setOf("높은_위험감수", "과감한_선택"))
        ),
        listOf(
            QuestionAnswerOption(1, "한번 정한 계획은 특별한 문제가 없는 한 그대로 유지한다.", setOf("계획유지", "변경절제")),
            QuestionAnswerOption(2, "변경이 필요해도 영향이 적은 부분만 수정한다.", setOf("최소수정", "안정적_운영")),
            QuestionAnswerOption(3, "새로운 정보와 기존 계획의 타당성을 비교해 수정 여부를 정한다.", setOf("근거기반_수정", "계획검토")),
            QuestionAnswerOption(4, "상황이 달라지면 목표를 유지하되 실행 방법은 유연하게 바꾼다.", setOf("방법유연성", "목표유지")),
            QuestionAnswerOption(5, "기존 계획보다 나은 방향이 보이면 목표와 방법을 모두 과감히 재설계한다.", setOf("적극적_재설계", "방향전환"))
        ),
        listOf(
            QuestionAnswerOption(1, "해야 할 일을 그때그때 처리하며 우선순위를 따로 정하지 않는 편이다.", setOf("즉시대응", "우선순위_낮음")),
            QuestionAnswerOption(2, "마감이나 긴급한 일을 먼저 처리하고 나머지는 여유에 따라 진행한다.", setOf("긴급도_중심", "마감우선")),
            QuestionAnswerOption(3, "중요도와 긴급도를 함께 고려해 순서를 정한다.", setOf("중요긴급_균형", "우선순위_설정")),
            QuestionAnswerOption(4, "장기 목표에 기여하는 일을 먼저 배치하고 일정을 관리한다.", setOf("목표기여_우선", "계획적_배치")),
            QuestionAnswerOption(5, "여러 과제의 영향과 자원까지 비교해 가장 효과가 큰 일부터 집중한다.", setOf("전략적_우선순위", "자원배분"))
        ),
        listOf(
            QuestionAnswerOption(1, "결과가 좋지 않으면 당시의 환경이나 다른 사람의 영향부터 살핀다.", setOf("외부요인_주목", "책임거리두기")),
            QuestionAnswerOption(2, "내가 맡은 부분과 외부 조건을 나누어 책임을 판단한다.", setOf("책임범위_구분", "상황분석")),
            QuestionAnswerOption(3, "결과를 돌아보며 내 선택이 미친 영향을 함께 확인한다.", setOf("선택영향_성찰", "책임검토")),
            QuestionAnswerOption(4, "내 판단의 결과는 인정하고 필요한 수정이나 보완을 직접 진행한다.", setOf("결과책임", "수정실행")),
            QuestionAnswerOption(5, "예상과 다른 결과가 나와도 최종 해결까지 주도적으로 책임진다.", setOf("강한_결과책임", "완결주도"))
        )
    )


    private val futureAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "먼 미래의 목표를 정하기보다 지금 필요한 일에 집중하며 방향을 찾아간다.", setOf("현재중심", "목표유동")),
            QuestionAnswerOption(2, "가까운 시기에 이루고 싶은 목표를 정하고 상황에 맞춰 바꾼다.", setOf("단기목표", "유연한_조정")),
            QuestionAnswerOption(3, "중요한 목표 몇 가지를 정하고 단기 계획과 연결한다.", setOf("중기목표", "목표연결")),
            QuestionAnswerOption(4, "장기 목표를 구체적으로 세우고 단계별로 나누어 추진한다.", setOf("장기목표", "단계적_추진")),
            QuestionAnswerOption(5, "여러 해 뒤의 방향까지 미리 정하고 현재 선택을 그 목표에 맞춘다.", setOf("장기비전", "미래정렬"))
        ),
        listOf(
            QuestionAnswerOption(1, "먼 미래를 세세하게 계획하기보다 당장의 기회와 필요에 따라 움직인다.", setOf("현재대응", "장기계획_낮음")),
            QuestionAnswerOption(2, "큰 방향만 생각하고 구체적인 일정은 가까워졌을 때 정한다.", setOf("방향중심", "단기계획")),
            QuestionAnswerOption(3, "중요한 일은 미리 계획하되 세부 일정은 상황에 따라 조정한다.", setOf("핵심계획", "일정유연성")),
            QuestionAnswerOption(4, "장기 목표와 중간 점검 시점을 미리 정해 두는 편이다.", setOf("장기일정", "중간점검")),
            QuestionAnswerOption(5, "여러 단계의 일정과 예상 변수를 미리 고려해 구체적인 계획을 세운다.", setOf("세부계획", "변수예측"))
        ),
        listOf(
            QuestionAnswerOption(1, "수입과 지출을 그때그때 관리하며 현재 필요한 소비를 우선한다.", setOf("현재소비", "즉시관리")),
            QuestionAnswerOption(2, "큰 지출이 있을 때만 예산을 확인하고 평소에는 유연하게 쓴다.", setOf("필요시_예산", "소비유연")),
            QuestionAnswerOption(3, "정기 지출과 저축 목표를 정하되 여유 범위 안에서 조정한다.", setOf("기본예산", "저축균형")),
            QuestionAnswerOption(4, "월별 예산과 저축 계획을 세우고 지출을 주기적으로 확인한다.", setOf("정기예산", "지출점검")),
            QuestionAnswerOption(5, "장기 재무 목표와 위험 요소까지 고려해 자금 계획을 세밀하게 관리한다.", setOf("장기재무", "위험고려"))
        ),
        listOf(
            QuestionAnswerOption(1, "일정은 미리 정하기보다 그날의 상황과 에너지에 맞춰 움직인다.", setOf("유동일정", "현재상태_반영")),
            QuestionAnswerOption(2, "꼭 필요한 일정만 정하고 나머지는 여유 있게 남겨둔다.", setOf("핵심일정", "여유시간")),
            QuestionAnswerOption(3, "중요한 일정은 계획하고 예상치 못한 일을 위한 여지도 둔다.", setOf("계획여유_균형", "일정조절")),
            QuestionAnswerOption(4, "목표에 맞춰 주간 일정을 정하고 진행 상황을 확인한다.", setOf("주간계획", "진행관리")),
            QuestionAnswerOption(5, "시간을 세분화해 우선순위와 마감에 맞춰 체계적으로 관리한다.", setOf("시간세분화", "체계적_관리"))
        ),
        listOf(
            QuestionAnswerOption(1, "직업이나 학습의 방향은 현재 만족도와 기회에 따라 유연하게 정한다.", setOf("현재만족", "경로유연")),
            QuestionAnswerOption(2, "당장 필요한 역량을 쌓으며 다음 기회를 살펴보는 편이다.", setOf("단기역량", "기회탐색")),
            QuestionAnswerOption(3, "관심 분야를 정하고 일정 기간 경험하며 적성을 확인한다.", setOf("분야탐색", "경험검증")),
            QuestionAnswerOption(4, "장기적인 전문성이나 경력 목표를 정해 필요한 단계를 준비한다.", setOf("전문성_목표", "경력설계")),
            QuestionAnswerOption(5, "장기 비전과 역할을 구체화하고 현재의 선택을 전략적으로 연결한다.", setOf("커리어비전", "전략적_준비"))
        ),
        listOf(
            QuestionAnswerOption(1, "환경이 바뀌어도 원래 목표를 가능한 한 유지하려 한다.", setOf("목표고수", "변경절제")),
            QuestionAnswerOption(2, "목표의 핵심은 유지하고 일정이나 방법만 필요한 만큼 바꾼다.", setOf("핵심유지", "수단조정")),
            QuestionAnswerOption(3, "새로운 조건이 생기면 기존 목표와 새 가능성을 비교해 조정한다.", setOf("조건비교", "목표재평가")),
            QuestionAnswerOption(4, "환경 변화에 맞춰 목표를 현실적으로 다시 설정하는 편이다.", setOf("목표수정", "현실적_적응")),
            QuestionAnswerOption(5, "변화 자체를 새로운 방향을 찾는 계기로 삼아 목표를 적극적으로 재설계한다.", setOf("방향전환", "기회기반_재설계"))
        ),
        listOf(
            QuestionAnswerOption(1, "진행 상황을 따로 점검하기보다 마감이나 결과가 다가올 때 확인한다.", setOf("결과시점_확인", "낮은_점검빈도")),
            QuestionAnswerOption(2, "중요한 단계가 끝났을 때만 목표에 얼마나 가까워졌는지 살핀다.", setOf("단계별_점검", "간헐적_확인")),
            QuestionAnswerOption(3, "일정한 간격으로 진행 상황을 확인하고 필요한 부분을 조정한다.", setOf("정기점검", "중간조정")),
            QuestionAnswerOption(4, "계획 대비 진행률을 기록하며 작은 지연도 일찍 확인한다.", setOf("진행률_기록", "조기확인")),
            QuestionAnswerOption(5, "수치와 결과를 지속적으로 추적하고 점검 결과에 따라 계획을 재구성한다.", setOf("지속측정", "데이터기반_조정"))
        ),
        listOf(
            QuestionAnswerOption(1, "여러 목표가 겹치면 당장 급한 일부터 처리하며 순서를 유동적으로 바꾼다.", setOf("긴급대응", "유동우선순위")),
            QuestionAnswerOption(2, "현재 부담이 큰 목표를 먼저 끝내고 나머지는 이후에 조정한다.", setOf("부담우선", "순차완료")),
            QuestionAnswerOption(3, "중요도와 시급성을 비교해 현실적인 우선순위를 정한다.", setOf("중요도비교", "우선순위_균형")),
            QuestionAnswerOption(4, "장기 목표에 미치는 영향을 고려해 단기 과제의 순서를 바꾼다.", setOf("장기영향", "전략적_재배치")),
            QuestionAnswerOption(5, "시간과 자원을 재배분해 가장 중요한 목표에 집중하도록 전체 계획을 조정한다.", setOf("자원재배분", "핵심목표_집중"))
        )
    )

    private val socialAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "처음 만난 사람에게 먼저 다가가기보다 상대가 말을 걸 때까지 기다린다.", setOf("초면_관망", "접근신중")),
            QuestionAnswerOption(2, "공통 관심사나 소개가 있을 때 자연스럽게 대화를 시작한다.", setOf("계기기반_접근", "공통점_활용")),
            QuestionAnswerOption(3, "상황이 편안하면 먼저 인사하고 대화를 이어간다.", setOf("상황기반_접근", "선택적_주도")),
            QuestionAnswerOption(4, "관심 있는 사람이 있으면 먼저 말을 걸어 관계를 시작한다.", setOf("적극적_접근", "관계개시")),
            QuestionAnswerOption(5, "낯선 자리에서도 여러 사람에게 먼저 다가가 대화를 넓힌다.", setOf("폭넓은_접근", "사회적_주도"))
        ),
        listOf(
            QuestionAnswerOption(1, "여럿이 모이는 자리는 피하고 소수나 혼자 보내는 시간을 더 편하게 느낀다.", setOf("모임비선호", "소규모_선호")),
            QuestionAnswerOption(2, "목적이나 참석자가 익숙한 모임이라면 가끔 참여한다.", setOf("조건부_참여", "익숙한_모임")),
            QuestionAnswerOption(3, "모임의 분위기와 컨디션에 따라 참여 여부를 정한다.", setOf("상황기반_참여", "에너지_조절")),
            QuestionAnswerOption(4, "사람들과 어울리는 모임을 정기적으로 즐기는 편이다.", setOf("정기적_참여", "교류선호")),
            QuestionAnswerOption(5, "새로운 모임이나 큰 모임에도 적극적으로 참여하며 에너지를 얻는다.", setOf("높은_모임선호", "집단교류"))
        ),
        listOf(
            QuestionAnswerOption(1, "여러 사람과 폭넓게 교류하는 편이 더 즐겁고 편안하다.", setOf("다수교류", "관계폭")),
            QuestionAnswerOption(2, "다양한 사람을 만나되 마음을 나누는 관계는 자연스럽게 좁혀간다.", setOf("폭넓은_만남", "선별적_친밀")),
            QuestionAnswerOption(3, "여러 관계와 소수의 깊은 관계를 비슷하게 유지한다.", setOf("관계폭_깊이_균형", "관계다양성")),
            QuestionAnswerOption(4, "많은 사람보다 소수와 시간을 들여 깊게 교류하는 편이다.", setOf("소수관계", "관계깊이")),
            QuestionAnswerOption(5, "아주 가까운 몇 사람과 꾸준히 깊은 관계를 유지하는 것이 가장 편하다.", setOf("좁고_깊은_관계", "친밀집중"))
        ),
        listOf(
            QuestionAnswerOption(1, "팀이나 공동체 활동에서는 맡은 역할만 수행하고 앞에 나서지는 않는다.", setOf("역할중심_참여", "낮은_집단주도")),
            QuestionAnswerOption(2, "필요한 일이 있을 때 요청을 받아 맡은 부분을 돕는다.", setOf("요청기반_참여", "지원역할")),
            QuestionAnswerOption(3, "관심 있는 활동에는 참여하고 상황에 따라 의견을 보탠다.", setOf("선택적_참여", "의견기여")),
            QuestionAnswerOption(4, "공동 활동의 진행과 준비에 먼저 참여하는 편이다.", setOf("적극적_기여", "준비참여")),
            QuestionAnswerOption(5, "팀의 목표를 위해 역할을 제안하고 사람들을 연결하며 활동을 이끈다.", setOf("집단주도", "조직화"))
        ),
        listOf(
            QuestionAnswerOption(1, "새로운 사람을 넓게 만나기보다 이미 알고 있는 관계를 유지하는 편이다.", setOf("기존관계_유지", "확장욕구_낮음")),
            QuestionAnswerOption(2, "필요한 목적이나 공통 관심사가 있을 때 새로운 관계를 만든다.", setOf("목적기반_확장", "선택적_연결")),
            QuestionAnswerOption(3, "기회가 있으면 새로운 사람을 만나되 관계의 깊이는 천천히 정한다.", setOf("기회기반_확장", "점진적_관계")),
            QuestionAnswerOption(4, "새로운 모임과 활동에 참여하며 다양한 사람을 알아가는 편이다.", setOf("적극적_관계확장", "네트워킹")),
            QuestionAnswerOption(5, "일부러 새로운 환경에 참여해 폭넓은 인맥과 교류 기회를 만든다.", setOf("의도적_확장", "넓은_네트워크"))
        ),
        listOf(
            QuestionAnswerOption(1, "사람들과 오래 어울려도 혼자 쉬어야 할 필요를 거의 느끼지 않는다.", setOf("사회활동_지속", "낮은_혼자회복")),
            QuestionAnswerOption(2, "피곤할 때만 잠시 혼자 쉬면 다시 사람들과 어울릴 수 있다.", setOf("짧은_혼자회복", "빠른_재충전")),
            QuestionAnswerOption(3, "사회적 활동과 혼자 쉬는 시간을 번갈아 가져야 균형이 맞는다.", setOf("교류회복_균형", "시간배분")),
            QuestionAnswerOption(4, "사람들과 오래 보낸 뒤에는 혼자 조용히 회복할 시간이 필요하다.", setOf("혼자회복_필요", "사회피로")),
            QuestionAnswerOption(5, "많은 교류 후에는 충분한 혼자만의 시간이 있어야 에너지가 돌아온다.", setOf("긴_혼자회복", "독립적_재충전"))
        ),
        listOf(
            QuestionAnswerOption(1, "모임에서 다른 사람의 의견을 듣고 정해진 흐름에 맞춰 참여한다.", setOf("참여자_역할", "진행비주도")),
            QuestionAnswerOption(2, "필요한 순간에만 의견을 내고 진행은 다른 사람에게 맡긴다.", setOf("선택적_발언", "진행위임")),
            QuestionAnswerOption(3, "상황에 따라 의견을 내거나 진행을 도우며 역할을 바꾼다.", setOf("유동적_역할", "상황적_기여")),
            QuestionAnswerOption(4, "논의가 정체되면 의견을 제안하고 다음 순서를 정리한다.", setOf("진행지원", "논의촉진")),
            QuestionAnswerOption(5, "모임의 방향과 분위기를 주도하며 사람들의 참여를 이끈다.", setOf("진행주도", "집단리더십"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대가 누구든 비슷한 방식으로 대하며 행동을 크게 바꾸지 않는다.", setOf("일관된_사회방식", "낮은_상황조정")),
            QuestionAnswerOption(2, "익숙한 사람과 낯선 사람을 구분해 기본적인 태도만 조정한다.", setOf("관계기반_조정", "제한적_적응")),
            QuestionAnswerOption(3, "장소와 상대에 따라 말투와 참여 정도를 적절히 바꾼다.", setOf("상황기반_적응", "표현조절")),
            QuestionAnswerOption(4, "상대의 성향과 모임의 목적에 맞춰 대화 방식과 역할을 유연하게 바꾼다.", setOf("상대맞춤_적응", "역할유연성")),
            QuestionAnswerOption(5, "낯선 환경에서도 분위기와 규칙을 빠르게 파악해 자연스럽게 어울린다.", setOf("빠른_사회적응", "맥락민감성"))
        )
    )


    private val careAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "상대가 힘들어하면 해결 방법보다 먼저 곁에 머물며 이야기를 들어준다.", setOf("정서적_동행", "경청지원")),
            QuestionAnswerOption(2, "상대가 원하는 위로의 방식을 물어보고 그에 맞춰 반응한다.", setOf("요구확인", "맞춤형_정서지원")),
            QuestionAnswerOption(3, "감정을 들어주면서 필요한 현실적 도움도 함께 살핀다.", setOf("정서실무_균형", "통합지원")),
            QuestionAnswerOption(4, "상대의 부담을 줄일 수 있는 구체적인 일을 찾아 대신 처리한다.", setOf("실무적_지원", "부담경감")),
            QuestionAnswerOption(5, "문제를 해결할 수 있도록 자원과 방법을 마련해 적극적으로 돕는다.", setOf("해결중심_지원", "자원연결"))
        ),
        listOf(
            QuestionAnswerOption(1, "도움이 필요해 보여도 먼저 상대의 마음을 살피며 곁에 있어 준다.", setOf("정서동행", "비개입적_지지")),
            QuestionAnswerOption(2, "상대가 원하는지 확인한 뒤 필요한 작은 일을 도와준다.", setOf("요청확인", "선택적_실무지원")),
            QuestionAnswerOption(3, "상대의 감정과 실제 필요를 함께 확인해 도움의 방식을 정한다.", setOf("필요통합_파악", "정서실무_연결")),
            QuestionAnswerOption(4, "상대가 말하지 않아도 필요한 일을 발견하면 먼저 처리한다.", setOf("선제적_도움", "실행지원")),
            QuestionAnswerOption(5, "문제가 해결될 때까지 계획을 세우고 구체적인 행동을 이어간다.", setOf("지속적_실행지원", "문제해결_책임"))
        ),
        listOf(
            QuestionAnswerOption(1, "공동 목표에서도 각자 맡은 일을 분리해 독립적으로 진행하는 편이다.", setOf("분리수행", "개별책임")),
            QuestionAnswerOption(2, "필요한 부분에서만 서로 돕고 대부분은 각자 해결한다.", setOf("선택적_협력", "제한적_지원")),
            QuestionAnswerOption(3, "역할을 나누되 진행 상황을 공유하며 필요한 때 협력한다.", setOf("역할분담_협력", "진행공유")),
            QuestionAnswerOption(4, "서로의 강점을 살려 일을 나누고 진행 과정에서도 적극적으로 돕는다.", setOf("강점기반_협력", "상호지원")),
            QuestionAnswerOption(5, "공동의 결과를 위해 역할 경계를 넘어서도 함께 해결하는 편이다.", setOf("공동책임", "높은_협력"))
        ),
        listOf(
            QuestionAnswerOption(1, "도움이 필요해도 우선 혼자 해결할 방법을 충분히 찾아본다.", setOf("자기해결_우선", "도움요청_지연")),
            QuestionAnswerOption(2, "혼자 해결하기 어렵다고 판단되면 가까운 사람에게 제한적으로 요청한다.", setOf("필요시_요청", "선택적_의존")),
            QuestionAnswerOption(3, "문제의 성격과 상대의 여건을 살펴 도움을 구할지 결정한다.", setOf("상황기반_요청", "상호배려")),
            QuestionAnswerOption(4, "함께 해결하면 나은 일은 비교적 일찍 도움을 요청한다.", setOf("조기_요청", "협력활용")),
            QuestionAnswerOption(5, "혼자 감당하기 어렵다면 부담을 숨기지 않고 필요한 지원을 구체적으로 부탁한다.", setOf("명확한_지원요청", "필요표현"))
        ),
        listOf(
            QuestionAnswerOption(1, "각자 맡은 몫을 명확히 나누고 정해진 범위 안에서 책임지는 것이 공정하다.", setOf("개별분담", "책임경계")),
            QuestionAnswerOption(2, "기본 역할은 나누되 사정이 생기면 가능한 범위에서 서로 보완한다.", setOf("기본분담", "조건부_보완")),
            QuestionAnswerOption(3, "업무량과 여건을 함께 살펴 역할을 다시 조정한다.", setOf("부담기반_조정", "공정성")),
            QuestionAnswerOption(4, "상대의 부담이 커지면 내 몫을 늘려 전체 균형을 맞춘다.", setOf("균형회복", "추가분담")),
            QuestionAnswerOption(5, "공동의 결과가 중요하다면 역할 구분보다 서로 필요한 일을 먼저 처리한다.", setOf("공동결과_우선", "유연한_분담"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대의 부탁을 거절하기 어렵고 내 일정이나 에너지를 뒤로 미루는 편이다.", setOf("경계약함", "자기필요_후순위")),
            QuestionAnswerOption(2, "부담이 있어도 관계가 불편해질까 봐 가능한 범위 이상으로 돕기도 한다.", setOf("관계우선_수용", "과잉지원")),
            QuestionAnswerOption(3, "상대의 필요와 내 여건을 함께 고려해 도울 범위를 정한다.", setOf("상호고려", "경계균형")),
            QuestionAnswerOption(4, "도울 수 있는 시간과 한계를 미리 설명하고 그 안에서 지원한다.", setOf("한계설명", "조건부_지원")),
            QuestionAnswerOption(5, "도움이 필요해도 내 책임과 여건을 넘는 요구는 분명히 거절한다.", setOf("경계유지", "자기보호"))
        ),
        listOf(
            QuestionAnswerOption(1, "받은 도움을 기억하지만 돌려주어야 한다는 기대는 크게 두지 않는다.", setOf("비대칭_수용", "낮은_교환기대")),
            QuestionAnswerOption(2, "고마움을 표현하고 여유가 생기면 자연스럽게 보답한다.", setOf("감사표현", "자발적_보답")),
            QuestionAnswerOption(3, "서로 주고받는 정도가 장기적으로 균형을 이루는지 살핀다.", setOf("장기적_상호성", "균형인식")),
            QuestionAnswerOption(4, "도움을 받으면 가능한 한 비슷한 수준으로 돌려주려 한다.", setOf("직접적_보답", "교환균형")),
            QuestionAnswerOption(5, "한쪽만 계속 돕는 관계가 되지 않도록 상호 책임과 기여를 분명히 한다.", setOf("명시적_상호성", "기여공정성"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대가 말한 요청을 중심으로 필요한 것을 파악한다.", setOf("명시요청_중심", "직접정보")),
            QuestionAnswerOption(2, "평소 알고 있는 상대의 취향과 습관을 바탕으로 필요를 짐작한다.", setOf("개인정보_활용", "경험기반_추론")),
            QuestionAnswerOption(3, "상대의 말과 현재 상황을 함께 살펴 필요한 것을 확인한다.", setOf("상황통합_파악", "확인질문")),
            QuestionAnswerOption(4, "표정과 행동의 작은 변화에서 말하지 않은 필요를 알아차리려 한다.", setOf("비언어단서_관찰", "잠재요구_추론")),
            QuestionAnswerOption(5, "상대가 직접 요청하기 전에 맥락과 반복되는 패턴을 살펴 먼저 지원한다.", setOf("선제적_필요파악", "패턴기반_지원"))
        )
    )

    private val stressAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "힘든 일을 겪으면 혼자 생각을 정리하고 감정을 가라앉히는 편이다.", setOf("혼자_정리", "내적회복")),
            QuestionAnswerOption(2, "가까운 사람 한 명에게만 상황을 말하고 나머지는 혼자 처리한다.", setOf("선택적_공유", "제한적_도움")),
            QuestionAnswerOption(3, "혼자 정리하는 시간과 믿는 사람에게 이야기하는 시간이 모두 필요하다.", setOf("혼자공유_균형", "복합회복")),
            QuestionAnswerOption(4, "신뢰하는 사람과 이야기하며 감정과 생각을 정리한다.", setOf("대화기반_회복", "정서공유")),
            QuestionAnswerOption(5, "힘든 일이 생기면 주변 사람들과 적극적으로 나누고 함께 해결한다.", setOf("폭넓은_공유", "공동대처"))
        ),
        listOf(
            QuestionAnswerOption(1, "스트레스가 커지면 연락과 만남을 줄이고 혼자 있는 시간을 확보한다.", setOf("강한_거리두기", "사회적_휴식")),
            QuestionAnswerOption(2, "잠시 혼자 쉬며 긴장이 풀린 뒤 다시 사람들과 소통한다.", setOf("일시적_거리두기", "회복후_복귀")),
            QuestionAnswerOption(3, "상황에 따라 혼자 있을지 누군가와 함께할지 선택한다.", setOf("상황기반_거리", "회복방식_선택")),
            QuestionAnswerOption(4, "힘든 시기에도 필요한 연락과 관계는 유지하며 도움을 주고받는다.", setOf("관계유지", "연결기반_대처")),
            QuestionAnswerOption(5, "혼자 버티기보다 사람들과 계속 연결되어 함께 대응하는 편이다.", setOf("연결유지", "공동대처"))
        ),
        listOf(
            QuestionAnswerOption(1, "피곤해도 일정을 유지하고 쉬는 것은 모든 일을 마친 뒤로 미룬다.", setOf("휴식후순위", "지속수행")),
            QuestionAnswerOption(2, "몸이 힘들어지면 짧게 쉬고 다시 해야 할 일을 이어간다.", setOf("짧은_휴식", "빠른_복귀")),
            QuestionAnswerOption(3, "일의 중요도와 피로 수준을 보고 휴식 시간을 조절한다.", setOf("필요기반_휴식", "균형조절")),
            QuestionAnswerOption(4, "피로가 쌓이기 전에 일정과 활동을 줄여 회복 시간을 확보한다.", setOf("예방적_휴식", "부하조절")),
            QuestionAnswerOption(5, "회복이 충분할 때까지 약속과 일을 과감히 줄이고 휴식을 우선한다.", setOf("휴식우선", "회복시간_보장"))
        ),
        listOf(
            QuestionAnswerOption(1, "다른 사람의 조언보다 혼자 판단하고 직접 시도해 보는 것이 편하다.", setOf("독립판단", "조언_비선호")),
            QuestionAnswerOption(2, "필요할 때만 한두 사람에게 의견을 물어 참고한다.", setOf("선택적_조언", "제한적_수용")),
            QuestionAnswerOption(3, "조언을 듣되 내 상황에 맞는 부분을 골라 적용한다.", setOf("선별적_수용", "상황적용")),
            QuestionAnswerOption(4, "신뢰하는 사람의 경험과 조언을 적극적으로 구해 해결에 활용한다.", setOf("적극적_조언활용", "경험학습")),
            QuestionAnswerOption(5, "혼자 결정하기 어려운 스트레스 상황에서는 주변의 조언과 지원을 폭넓게 구한다.", setOf("폭넓은_조언", "지원활용"))
        ),
        listOf(
            QuestionAnswerOption(1, "큰 문제를 한꺼번에 다루려다 무엇부터 해야 할지 막막해지는 편이다.", setOf("문제압도", "분해전략_낮음")),
            QuestionAnswerOption(2, "가장 급한 부분부터 처리하고 나머지는 이후에 생각한다.", setOf("긴급부분_우선", "순차대응")),
            QuestionAnswerOption(3, "문제를 몇 가지로 나누어 순서를 정한 뒤 처리한다.", setOf("문제분해", "순서설정")),
            QuestionAnswerOption(4, "원인과 결과를 구분하고 해결 가능한 작은 행동부터 시작한다.", setOf("원인분석", "실행단위")),
            QuestionAnswerOption(5, "복잡한 문제를 체계적으로 분해해 우선순위와 대안을 동시에 설계한다.", setOf("체계적_분해", "전략적_대안"))
        ),
        listOf(
            QuestionAnswerOption(1, "감정이 커지면 행동을 멈추기보다 떠오르는 반응을 그대로 드러내는 편이다.", setOf("즉각반응", "조절어려움")),
            QuestionAnswerOption(2, "감정을 표현한 뒤 시간이 지나면서 스스로 진정되는 편이다.", setOf("사후진정", "시간기반_조절")),
            QuestionAnswerOption(3, "감정을 알아차리고 잠시 멈춰 반응을 선택하려 한다.", setOf("자기인식", "반응유예")),
            QuestionAnswerOption(4, "호흡이나 생각 정리 등 나만의 방법으로 감정 강도를 낮춘다.", setOf("자기진정", "조절전략")),
            QuestionAnswerOption(5, "감정을 인정하면서도 상황에 맞는 행동을 의식적으로 선택한다.", setOf("의도적_조절", "행동선택"))
        ),
        listOf(
            QuestionAnswerOption(1, "스트레스가 끝나도 한동안 긴장과 피로가 오래 남는 편이다.", setOf("느린_회복", "잔여긴장")),
            QuestionAnswerOption(2, "일상에 복귀하지만 평소 컨디션을 되찾는 데 며칠이 필요하다.", setOf("점진적_회복", "회복시간")),
            QuestionAnswerOption(3, "휴식과 정리가 있으면 상황에 따라 회복 속도가 달라진다.", setOf("조건부_회복", "회복변동")),
            QuestionAnswerOption(4, "원인을 정리하고 충분히 쉬면 비교적 빠르게 평소 리듬을 찾는다.", setOf("빠른_회복", "리듬복귀")),
            QuestionAnswerOption(5, "어려운 일을 겪어도 필요한 도움과 회복 방법을 활용해 빠르게 균형을 되찾는다.", setOf("회복탄력", "자원활용"))
        ),
        listOf(
            QuestionAnswerOption(1, "외부 자원을 활용하기보다 스스로 해결할 수 있는 범위에서 처리한다.", setOf("자기자원_우선", "외부활용_낮음")),
            QuestionAnswerOption(2, "문제가 커질 때만 가까운 사람이나 익숙한 도구를 활용한다.", setOf("필요시_자원활용", "제한적_연결")),
            QuestionAnswerOption(3, "상황에 맞춰 사람과 도구 중 적절한 자원을 선택한다.", setOf("상황기반_활용", "자원선택")),
            QuestionAnswerOption(4, "도움이 될 만한 사람이나 제도를 적극적으로 찾아 활용한다.", setOf("적극적_자원탐색", "지원연결")),
            QuestionAnswerOption(5, "혼자 해결하기 어려운 문제는 전문적인 지원까지 폭넓게 찾아 연결한다.", setOf("전문자원_활용", "적극적_지원요청"))
        )
    )


    private val intimacyAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "새로운 사람에게는 개인적인 생각보다 가벼운 일상 이야기부터 나눈다.", setOf("점진적_자기공개", "일상정보")),
            QuestionAnswerOption(2, "상대가 먼저 자신의 이야기를 나누면 나도 조금씩 경험을 공유한다.", setOf("상호적_개방", "반응기반_공유")),
            QuestionAnswerOption(3, "관계의 분위기와 신뢰를 살피며 개인적인 이야기를 선택해 나눈다.", setOf("신뢰기반_공개", "선택적_공유")),
            QuestionAnswerOption(4, "관심과 공감이 느껴지면 내 생각과 경험을 비교적 솔직하게 이야기한다.", setOf("자발적_자기공개", "정서적_개방")),
            QuestionAnswerOption(5, "처음 만난 사람과도 나의 가치관과 개인적인 경험을 자연스럽게 나눈다.", setOf("빠른_자기공개", "높은_개방성"))
        ),
        listOf(
            QuestionAnswerOption(1, "힘든 경험이나 약한 모습은 가까운 사람에게도 거의 이야기하지 않는다.", setOf("취약성_비공개", "자기보호")),
            QuestionAnswerOption(2, "상대가 충분히 신뢰할 만하다고 느껴질 때만 어려움을 조금 나눈다.", setOf("신중한_취약성공유", "신뢰확인")),
            QuestionAnswerOption(3, "상황과 상대에 따라 어느 정도까지 이야기할지 조절한다.", setOf("조건부_공유", "공개범위_조절")),
            QuestionAnswerOption(4, "어려움을 숨기기보다 믿을 수 있는 사람에게 솔직히 털어놓는다.", setOf("솔직한_취약성공유", "정서적_신뢰")),
            QuestionAnswerOption(5, "불안이나 실수도 자연스럽게 나누며 서로의 약한 모습을 함께 받아들인다.", setOf("개방적_취약성공유", "상호수용"))
        ),
        listOf(
            QuestionAnswerOption(1, "오랜 시간 상대를 지켜보고 여러 경험을 거친 뒤에야 깊이 신뢰한다.", setOf("장기검증", "느린_신뢰")),
            QuestionAnswerOption(2, "상대의 작은 약속과 반복 행동을 확인하며 조금씩 신뢰를 쌓는다.", setOf("점진적_신뢰", "행동관찰")),
            QuestionAnswerOption(3, "기본적인 태도와 상황을 살펴 관계의 속도를 조절한다.", setOf("상황기반_신뢰", "속도조절")),
            QuestionAnswerOption(4, "대화가 잘 통하고 일관성이 보이면 비교적 빠르게 마음을 연다.", setOf("빠른_신뢰", "일관성_확인")),
            QuestionAnswerOption(5, "처음부터 상대를 긍정적으로 믿고 깊은 관계로 발전할 가능성을 열어둔다.", setOf("초기신뢰", "높은_신뢰개방"))
        ),
        listOf(
            QuestionAnswerOption(1, "가까운 사이에서는 개인적인 일정과 정보를 대부분 공유해도 괜찮다.", setOf("개인경계_낮음", "높은_공유허용")),
            QuestionAnswerOption(2, "상대가 궁금해하는 부분은 공유하지만 혼자 간직할 영역도 남겨둔다.", setOf("선택적_경계", "부분공유")),
            QuestionAnswerOption(3, "관계의 친밀도와 주제에 따라 개인 영역을 조절한다.", setOf("상황기반_경계", "친밀도_조절")),
            QuestionAnswerOption(4, "가까운 사이여도 개인 시간과 사생활을 분명히 구분한다.", setOf("명확한_개인경계", "사생활보호")),
            QuestionAnswerOption(5, "친밀한 관계에서도 독립된 공간과 사적인 영역은 반드시 보장되어야 한다.", setOf("강한_개인경계", "독립영역_보호"))
        ),
        listOf(
            QuestionAnswerOption(1, "도움을 받으면 부담을 느껴 가능한 한 혼자 해결하려 한다.", setOf("도움수용_어려움", "자기해결")),
            QuestionAnswerOption(2, "작은 도움은 받지만 중요한 문제는 스스로 해결하고 싶다.", setOf("제한적_도움수용", "독립유지")),
            QuestionAnswerOption(3, "상대의 상황과 도움의 성격을 살펴 받아들일지 정한다.", setOf("선별적_수용", "상호배려")),
            QuestionAnswerOption(4, "신뢰하는 사람이 건네는 도움은 고맙게 받아들이고 필요한 점을 설명한다.", setOf("개방적_도움수용", "필요표현")),
            QuestionAnswerOption(5, "도움이 필요할 때 편하게 요청하고 상대의 지원도 자연스럽게 받아들인다.", setOf("적극적_도움수용", "상호의존"))
        ),
        listOf(
            QuestionAnswerOption(1, "관계를 불편하게 만들지 않으려고 다른 의견을 말하지 않는 편이다.", setOf("의견표현_억제", "관계불편_회피")),
            QuestionAnswerOption(2, "중요한 차이가 있을 때만 조심스럽게 내 의견을 이야기한다.", setOf("선별적_의견표현", "완곡표현")),
            QuestionAnswerOption(3, "상대와 상황을 고려해 표현의 시점과 강도를 정한다.", setOf("상황기반_표현", "표현조절")),
            QuestionAnswerOption(4, "생각이 다르면 관계를 존중하면서도 내 입장을 분명히 설명한다.", setOf("존중기반_주장", "명확한_표현")),
            QuestionAnswerOption(5, "가까운 사이일수록 숨김없이 의견과 불편함을 직접 나누는 편이다.", setOf("높은_자기주장", "개방적_소통"))
        ),
        listOf(
            QuestionAnswerOption(1, "새로운 관계를 넓히기보다 이미 형성된 관계 안에서 편안함을 느낀다.", setOf("기존관계_선호", "관계확장_낮음")),
            QuestionAnswerOption(2, "공통 관심사나 목적이 있을 때 새로운 관계를 천천히 시작한다.", setOf("목적기반_관계형성", "신중한_접근")),
            QuestionAnswerOption(3, "상대와의 호흡을 살피며 친밀해질 가능성을 열어둔다.", setOf("상호작용_관찰", "관계형성_유연성")),
            QuestionAnswerOption(4, "관심이 생기면 먼저 대화를 이어가며 관계를 발전시킨다.", setOf("적극적_관계형성", "친밀감_표현")),
            QuestionAnswerOption(5, "새로운 사람과도 빠르게 공통점을 찾고 깊은 관계로 이어가려 한다.", setOf("빠른_관계형성", "친밀감_확장"))
        ),
        listOf(
            QuestionAnswerOption(1, "상대가 가까워지려 해도 내 심리적 거리를 거의 바꾸지 않는다.", setOf("거리유지", "경계고정")),
            QuestionAnswerOption(2, "상대가 편안함을 보여주면 조금씩 거리를 좁힌다.", setOf("상대반응_기반", "점진적_친밀")),
            QuestionAnswerOption(3, "서로의 필요와 상황에 따라 가까워졌다가 거리를 조절한다.", setOf("상호조절", "거리유연성")),
            QuestionAnswerOption(4, "신뢰가 쌓이면 정서적으로 가까운 관계를 적극적으로 유지한다.", setOf("친밀유지", "신뢰기반_접근")),
            QuestionAnswerOption(5, "마음이 통하는 사람과는 깊이 연결되고 일상과 감정을 폭넓게 공유한다.", setOf("높은_친밀성", "전면적_교류"))
        )
    )

    private val valuesAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "관계가 불편해질 수 있어도 사실을 왜곡하지 않고 그대로 말한다.", setOf("진실우선", "정직원칙")),
            QuestionAnswerOption(2, "사실을 말하되 상대가 받아들일 수 있도록 표현과 시점을 조절한다.", setOf("배려있는_정직", "표현조절")),
            QuestionAnswerOption(3, "정직함과 상대에게 미칠 영향을 함께 고려해 전달 방식을 정한다.", setOf("정직배려_균형", "영향고려")),
            QuestionAnswerOption(4, "불필요한 상처를 주지 않는 범위에서 핵심 사실을 분명히 알린다.", setOf("명료한_사실전달", "배려표현")),
            QuestionAnswerOption(5, "불편한 결과가 예상되어도 중요한 사실은 숨기지 않고 투명하게 공개한다.", setOf("투명성_중시", "완전한_솔직함"))
        ),
        listOf(
            QuestionAnswerOption(1, "새로운 것을 배우기보다 현재 잘하는 일을 안정적으로 유지하는 편이 좋다.", setOf("숙련유지", "안정중심")),
            QuestionAnswerOption(2, "필요한 역량을 중심으로 실용적인 배움을 이어간다.", setOf("실용적_성장", "필요기반_학습")),
            QuestionAnswerOption(3, "현재의 안정과 새로운 성장 기회를 비슷하게 중요하게 여긴다.", setOf("안정성장_균형", "선택적_도전")),
            QuestionAnswerOption(4, "익숙하지 않은 일도 배우며 역량을 넓히는 과정에 의미를 둔다.", setOf("성장지향", "역량확장")),
            QuestionAnswerOption(5, "계속 배우고 한계를 넓히는 것이 삶에서 가장 중요한 동력 중 하나다.", setOf("지속성장", "도전중심"))
        ),
        listOf(
            QuestionAnswerOption(1, "변화가 적고 예측 가능한 생활을 유지하는 것이 가장 중요하다.", setOf("안정우선", "예측가능성")),
            QuestionAnswerOption(2, "기본적인 생활 기반이 확보되면 새로운 시도도 받아들인다.", setOf("기반안정", "조건부_변화")),
            QuestionAnswerOption(3, "안정과 변화의 필요를 상황에 맞게 조절한다.", setOf("안정변화_균형", "상황판단")),
            QuestionAnswerOption(4, "일정한 불확실성은 감수하더라도 더 나은 가능성을 찾아 움직인다.", setOf("변화수용", "가능성_추구")),
            QuestionAnswerOption(5, "안정보다 자유로운 선택과 새로운 가능성을 넓히는 것을 더 중요하게 여긴다.", setOf("변화우선", "자유지향"))
        ),
        listOf(
            QuestionAnswerOption(1, "정해진 방식과 역할 안에서 안정적으로 움직이는 것이 편안하다.", setOf("구조선호", "역할안정")),
            QuestionAnswerOption(2, "기본적인 규칙은 필요하지만 내 방식으로 조정할 여지도 원한다.", setOf("규칙과_자율", "제한적_자유")),
            QuestionAnswerOption(3, "공동 기준과 개인 선택의 범위를 함께 확보하는 것이 좋다.", setOf("자유책임_균형", "공동기준")),
            QuestionAnswerOption(4, "내가 선택한 방식으로 일하고 생활할 수 있는 자율성을 중요하게 여긴다.", setOf("자율성_중시", "자기결정")),
            QuestionAnswerOption(5, "다른 사람의 기대보다 스스로 정한 기준과 자유를 우선한다.", setOf("자유우선", "외부기대_독립"))
        ),
        listOf(
            QuestionAnswerOption(1, "맡은 책임은 정해진 범위 안에서 수행하고 추가 역할은 신중히 맡는다.", setOf("책임범위_명확", "역할한정")),
            QuestionAnswerOption(2, "내 역할을 우선 다하고 필요한 경우 주변과 책임을 나눈다.", setOf("역할책임", "협력적_분담")),
            QuestionAnswerOption(3, "개인 책임과 공동 책임을 함께 고려해 역할을 조정한다.", setOf("책임균형", "공동기여")),
            QuestionAnswerOption(4, "공동의 결과에 영향을 주는 일이라면 내 역할 밖에서도 적극 돕는다.", setOf("확장된_책임", "공동성과")),
            QuestionAnswerOption(5, "결과에 필요한 일이라면 역할 구분을 넘어 끝까지 책임지고 해결한다.", setOf("강한_책임감", "완결책임"))
        ),
        listOf(
            QuestionAnswerOption(1, "성과보다 일상에서 느끼는 만족과 안정적인 삶을 더 중요하게 여긴다.", setOf("삶의_만족", "성과비중_낮음")),
            QuestionAnswerOption(2, "성과도 중요하지만 과정에서 얻는 경험과 균형을 함께 본다.", setOf("과정중심", "성과균형")),
            QuestionAnswerOption(3, "성취와 개인 생활의 만족을 비슷한 비중으로 고려한다.", setOf("성과생활_균형", "균형가치")),
            QuestionAnswerOption(4, "분명한 목표를 이루고 결과를 만들어 내는 과정에서 큰 보람을 느낀다.", setOf("성취지향", "목표달성")),
            QuestionAnswerOption(5, "높은 성과와 탁월한 결과를 내는 것이 중요한 삶의 기준이다.", setOf("성과우선", "탁월성_추구"))
        ),
        listOf(
            QuestionAnswerOption(1, "모든 사람에게 같은 기준을 적용하는 것보다 각자의 사정을 먼저 고려한다.", setOf("맥락적_공정", "개별사정")),
            QuestionAnswerOption(2, "공통 기준을 지키되 특별한 사정이 있으면 예외를 검토한다.", setOf("원칙과_예외", "상황고려")),
            QuestionAnswerOption(3, "일관된 기준과 개인별 상황을 함께 살펴 공정성을 판단한다.", setOf("균형적_공정", "기준조정")),
            QuestionAnswerOption(4, "친분이나 사정과 관계없이 같은 기준을 적용하는 것이 중요하다.", setOf("동일기준", "절차적_공정")),
            QuestionAnswerOption(5, "불리한 사람에게도 같은 권리와 기준이 보장되도록 적극적으로 확인한다.", setOf("권리보호", "적극적_공정"))
        ),
        listOf(
            QuestionAnswerOption(1, "공동의 의무보다 내 삶의 방향과 개인 목표를 우선하는 편이다.", setOf("개인목표_우선", "헌신비중_낮음")),
            QuestionAnswerOption(2, "내 여건이 허락하는 범위에서 공동의 일에 참여한다.", setOf("조건부_기여", "자원한도")),
            QuestionAnswerOption(3, "개인 목표와 공동의 책임을 상황에 맞게 조율한다.", setOf("개인공동_균형", "역할조율")),
            QuestionAnswerOption(4, "함께 정한 목표를 위해 꾸준히 시간을 내고 기여한다.", setOf("지속적_헌신", "공동목표")),
            QuestionAnswerOption(5, "공동체나 소중한 사람을 위해 개인적인 편의를 기꺼이 양보한다.", setOf("높은_헌신", "공동체_우선"))
        )
    )

    private val repairAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "실수를 지적받으면 먼저 상황이나 다른 사람의 영향을 설명하고 싶어진다.", setOf("외부요인_설명", "책임인정_지연")),
            QuestionAnswerOption(2, "상대의 이야기를 들은 뒤 내 책임이 있는 부분을 살펴본다.", setOf("피드백후_성찰", "책임검토")),
            QuestionAnswerOption(3, "내 행동과 당시 상황을 나누어 잘못된 부분을 확인한다.", setOf("행동상황_분리", "원인분석")),
            QuestionAnswerOption(4, "내 잘못이 확인되면 변명하지 않고 인정하며 필요한 조치를 찾는다.", setOf("책임인정", "수정의지")),
            QuestionAnswerOption(5, "실수를 인정하고 상대에게 미친 영향과 회복 방법까지 먼저 제안한다.", setOf("영향인식", "회복주도"))
        ),
        listOf(
            QuestionAnswerOption(1, "피드백을 들으면 불편함이 커져 일단 거리를 두는 편이다.", setOf("피드백_방어", "정서적_거리")),
            QuestionAnswerOption(2, "시간을 두고 생각한 뒤 받아들일 부분이 있는지 검토한다.", setOf("숙고후_수용", "독립검토")),
            QuestionAnswerOption(3, "피드백의 근거와 내 경험을 비교해 타당한 부분을 찾는다.", setOf("근거비교", "선별수용")),
            QuestionAnswerOption(4, "유용한 피드백은 다음 행동에 반영할 방법을 구체적으로 정한다.", setOf("행동반영", "개선계획")),
            QuestionAnswerOption(5, "불편한 지적도 성장 자료로 받아들이고 적용 결과까지 확인한다.", setOf("적극적_수용", "결과점검"))
        ),
        listOf(
            QuestionAnswerOption(1, "문제가 생긴 뒤에도 익숙한 행동을 유지하며 상황이 나아지길 기다린다.", setOf("행동유지", "변화유보")),
            QuestionAnswerOption(2, "같은 문제가 다시 생기면 그때 한 가지 행동을 바꿔 본다.", setOf("문제발생후_수정", "단일변경")),
            QuestionAnswerOption(3, "문제의 원인을 살펴 반복을 줄일 수 있는 행동을 정한다.", setOf("원인기반_변화", "예방행동")),
            QuestionAnswerOption(4, "바꿀 행동을 구체적으로 정하고 일정 기간 꾸준히 실천한다.", setOf("계획적_변화", "지속실행")),
            QuestionAnswerOption(5, "새로운 행동을 실험하고 결과를 점검하며 효과가 날 때까지 조정한다.", setOf("반복실험", "행동최적화"))
        ),
        listOf(
            QuestionAnswerOption(1, "실패한 뒤에는 같은 시도를 반복하기보다 한동안 다른 일을 하는 편이다.", setOf("재시도_유보", "회피적_회복")),
            QuestionAnswerOption(2, "다시 시도할 수 있을 만큼 마음이 정리될 때까지 기다린다.", setOf("회복후_재시도", "시간필요")),
            QuestionAnswerOption(3, "이전 경험에서 바꿀 점을 정리한 뒤 비슷한 방법으로 다시 시도한다.", setOf("학습후_재시도", "부분수정")),
            QuestionAnswerOption(4, "실패 원인에 맞춰 방법을 바꾸고 비교적 빠르게 다시 도전한다.", setOf("전략수정", "빠른_재도전")),
            QuestionAnswerOption(5, "실패를 실험 과정으로 보고 여러 대안을 시도하며 끝까지 방법을 찾는다.", setOf("높은_재도전", "대안탐색"))
        ),
        listOf(
            QuestionAnswerOption(1, "힘든 경험이 지나가면 자세히 돌아보기보다 일상으로 복귀하는 편이다.", setOf("감정정리_간소화", "일상복귀")),
            QuestionAnswerOption(2, "혼자 생각할 시간을 가지며 감정을 천천히 가라앉힌다.", setOf("혼자_정리", "시간기반_회복")),
            QuestionAnswerOption(3, "감정과 사건을 구분해 무엇이 힘들었는지 정리한다.", setOf("감정사건_분리", "자기성찰")),
            QuestionAnswerOption(4, "믿는 사람과 이야기하거나 기록하며 경험의 의미를 정리한다.", setOf("대화기반_정리", "기록성찰")),
            QuestionAnswerOption(5, "감정의 원인과 남은 영향을 깊이 살펴 다음 선택에 활용한다.", setOf("심층_정리", "경험통합"))
        ),
        listOf(
            QuestionAnswerOption(1, "비슷한 실수가 반복되어도 매번 상황에 맞춰 대응하는 편이다.", setOf("반복원인_미점검", "즉시대응")),
            QuestionAnswerOption(2, "문제가 다시 생기면 이전에 무엇이 달랐는지 간단히 돌아본다.", setOf("사후비교", "간헐적_점검")),
            QuestionAnswerOption(3, "반복되는 조건과 행동을 비교해 공통 원인을 찾는다.", setOf("패턴인식", "조건비교")),
            QuestionAnswerOption(4, "재발 원인을 찾으면 예방을 위한 절차나 행동을 정한다.", setOf("예방절차", "원인기반_개선")),
            QuestionAnswerOption(5, "예방 방법을 적용하고 실제로 반복이 줄었는지 지속적으로 확인한다.", setOf("재발측정", "지속개선"))
        ),
        listOf(
            QuestionAnswerOption(1, "결과가 좋지 않으면 내 책임보다 당시 환경의 영향을 먼저 생각한다.", setOf("외부귀인", "책임회피_가능성")),
            QuestionAnswerOption(2, "내가 통제할 수 있었던 부분과 그렇지 않은 부분을 구분한다.", setOf("통제가능성_분리", "책임범위")),
            QuestionAnswerOption(3, "내 선택이 결과에 미친 영향과 외부 조건을 함께 돌아본다.", setOf("복합귀인", "자기성찰")),
            QuestionAnswerOption(4, "내가 바꿀 수 있었던 부분은 인정하고 다음 행동을 수정한다.", setOf("책임수용", "행동수정")),
            QuestionAnswerOption(5, "결과를 수습하고 같은 문제가 반복되지 않도록 끝까지 책임진다.", setOf("결과책임", "재발방지"))
        ),
        listOf(
            QuestionAnswerOption(1, "배운 점을 따로 정리하기보다 다음에 비슷한 일이 생기면 그때 판단한다.", setOf("경험학습_비구조", "상황기반_적용")),
            QuestionAnswerOption(2, "중요한 경험에서 얻은 교훈을 기억해 두었다가 필요할 때 떠올린다.", setOf("선택적_학습", "경험기억")),
            QuestionAnswerOption(3, "경험을 돌아보며 다음에 적용할 한두 가지 원칙을 정한다.", setOf("교훈정리", "원칙도출")),
            QuestionAnswerOption(4, "배운 내용을 일상이나 업무의 구체적인 행동으로 옮긴다.", setOf("학습전이", "실천적용")),
            QuestionAnswerOption(5, "새로운 경험을 계속 기록하고 비교해 내 판단 방식과 행동을 발전시킨다.", setOf("지속학습", "경험통합"))
        )
    )

    private val playAnswerOptions = listOf(
        listOf(
            QuestionAnswerOption(1, "웃기거나 장난스러운 표현보다 차분하고 진지한 대화를 더 편하게 느낀다.", setOf("차분한_표현", "유머절제")),
            QuestionAnswerOption(2, "상황이 편안할 때 가까운 사람과 가벼운 농담을 나눈다.", setOf("친밀상황_유머", "선택적_표현")),
            QuestionAnswerOption(3, "상대와 분위기에 맞춰 유머와 진지함을 오간다.", setOf("상황기반_유머", "분위기조절")),
            QuestionAnswerOption(4, "일상에서 농담과 재치 있는 말로 분위기를 밝히는 편이다.", setOf("일상적_유머", "분위기환기")),
            QuestionAnswerOption(5, "유머와 장난을 적극적으로 활용해 사람들과 즐거운 분위기를 만든다.", setOf("적극적_유머", "사회적_활력"))
        ),
        listOf(
            QuestionAnswerOption(1, "갑작스러운 활동 제안은 부담스러워 미리 정해진 일정을 선호한다.", setOf("즉흥활동_낮음", "사전일정")),
            QuestionAnswerOption(2, "부담이 적고 익숙한 활동이라면 갑자기 참여할 수 있다.", setOf("저부담_즉흥", "조건부_참여")),
            QuestionAnswerOption(3, "컨디션과 일정에 따라 즉흥적인 활동을 선택한다.", setOf("상황기반_즉흥", "에너지_판단")),
            QuestionAnswerOption(4, "재미있는 제안이면 계획을 바꾸어 새로운 활동을 즐긴다.", setOf("즉흥참여", "계획변경")),
            QuestionAnswerOption(5, "예상하지 못한 활동을 먼저 제안하고 사람들을 모아 바로 실행하는 편이다.", setOf("즉흥주도", "활동개시"))
        ),
        listOf(
            QuestionAnswerOption(1, "새로운 도전보다 익숙하고 잘하는 활동을 반복하는 것이 편안하다.", setOf("익숙한_활동", "도전선호_낮음")),
            QuestionAnswerOption(2, "필요하거나 관심이 생긴 분야에서만 새로운 도전을 한다.", setOf("선택적_도전", "관심기반")),
            QuestionAnswerOption(3, "익숙한 취미와 새로운 도전을 번갈아 경험한다.", setOf("도전균형", "경험다양성")),
            QuestionAnswerOption(4, "새로운 기술이나 활동을 배우는 과정 자체를 즐긴다.", setOf("학습형_도전", "새기술_습득")),
            QuestionAnswerOption(5, "실패 가능성이 있어도 낯선 활동과 어려운 도전을 적극적으로 찾아 나선다.", setOf("도전추구", "실패수용"))
        ),
        listOf(
            QuestionAnswerOption(1, "여가 시간에는 집이나 익숙한 공간에서 조용히 쉬는 것을 가장 좋아한다.", setOf("정적_여가", "익숙한_공간")),
            QuestionAnswerOption(2, "가까운 사람과 부담 없는 활동을 하며 편안하게 시간을 보낸다.", setOf("소규모_여가", "낮은_자극")),
            QuestionAnswerOption(3, "휴식과 활동을 적절히 섞어 여가를 보내는 편이다.", setOf("여가균형", "활동조절")),
            QuestionAnswerOption(4, "밖에서 움직이거나 새로운 장소를 방문하며 활력을 얻는다.", setOf("활동적_여가", "외부경험")),
            QuestionAnswerOption(5, "다양한 일정과 자극이 있는 활동적인 여가를 선호한다.", setOf("고활동_여가", "다양한_자극"))
        ),
        listOf(
            QuestionAnswerOption(1, "게임이나 놀이에서는 직접 참여하기보다 다른 사람의 활동을 지켜보는 편이다.", setOf("관찰자_역할", "낮은_참여")),
            QuestionAnswerOption(2, "규칙이 익숙하고 편안한 활동이면 가끔 참여한다.", setOf("조건부_참여", "익숙한_놀이")),
            QuestionAnswerOption(3, "함께하는 사람과 활동의 성격에 따라 참여 정도를 정한다.", setOf("상황기반_참여", "참여조절")),
            QuestionAnswerOption(4, "놀이가 시작되면 적극적으로 참여하며 역할을 맡는 편이다.", setOf("적극적_참여", "역할수행")),
            QuestionAnswerOption(5, "새로운 놀이를 제안하고 규칙이나 진행을 이끌며 즐기는 편이다.", setOf("놀이주도", "활동설계"))
        ),
        listOf(
            QuestionAnswerOption(1, "기분이 좋아도 감정이나 반응을 크게 드러내지 않는 편이다.", setOf("활력표현_절제", "낮은_표현강도")),
            QuestionAnswerOption(2, "가까운 사람과 있을 때만 밝은 반응과 에너지를 표현한다.", setOf("친밀상황_표현", "선택적_활력")),
            QuestionAnswerOption(3, "장소와 상대에 따라 활력을 표현하는 정도가 달라진다.", setOf("상황기반_활력", "표현조절")),
            QuestionAnswerOption(4, "즐거운 일이 있으면 표정과 말로 기분을 적극적으로 나타낸다.", setOf("긍정활력_표현", "정서표현")),
            QuestionAnswerOption(5, "주변 사람들도 즐거워지도록 높은 에너지와 밝은 분위기를 적극적으로 만든다.", setOf("활력확산", "분위기주도"))
        ),
        listOf(
            QuestionAnswerOption(1, "승패가 나뉘는 활동보다 함께 즐기고 과정에 집중하는 활동을 선호한다.", setOf("비경쟁_선호", "과정중심")),
            QuestionAnswerOption(2, "경쟁이 있더라도 가볍고 부담 없는 수준이면 즐길 수 있다.", setOf("저강도_경쟁", "놀이중심")),
            QuestionAnswerOption(3, "활동의 목적과 상대에 따라 경쟁과 협력을 선택한다.", setOf("경쟁협력_균형", "목적기반")),
            QuestionAnswerOption(4, "규칙이 공정하다면 승패가 있는 게임이나 활동도 즐긴다.", setOf("경쟁수용", "공정규칙")),
            QuestionAnswerOption(5, "실력을 겨루고 기록이나 순위를 높이는 과정에서 큰 재미를 느낀다.", setOf("경쟁추구", "성과동기"))
        ),
        listOf(
            QuestionAnswerOption(1, "함께하는 사람의 취향에 맞추기보다 내가 편한 방식으로 즐긴다.", setOf("개인취향_우선", "낮은_맞춤")),
            QuestionAnswerOption(2, "상대가 원하는 활동을 일부 반영하되 내 선호도 유지한다.", setOf("부분적_맞춤", "취향조율")),
            QuestionAnswerOption(3, "서로 원하는 것을 번갈아 선택해 함께 즐긴다.", setOf("상호선택", "교대조율")),
            QuestionAnswerOption(4, "상대가 좋아하는 활동과 분위기를 고려해 즐기는 방식을 바꾼다.", setOf("상대취향_배려", "유연한_조정")),
            QuestionAnswerOption(5, "함께하는 사람이 가장 즐거워할 수 있도록 활동과 분위기를 적극적으로 맞춘다.", setOf("상대중심_맞춤", "공동즐거움"))
        )
    )

    private val choiceLabels = mapOf(
        "emotion" to ("감정을 차분히 정리해요" to "감정을 적극적으로 나눠요"),
        "conflict" to ("충분히 생각한 뒤 대응해요" to "바로 해결을 시도해요"),
        "affection" to ("스스로 기준을 세워요" to "주변의 확인과 인정을 중요하게 여겨요"),
        "independence" to ("협력과 공유를 선호해요" to "독립적으로 판단하고 실행해요"),
        "communication" to ("맥락과 공감을 먼저 살펴요" to "핵심을 명확하게 전달해요"),
        "trust" to ("시간을 두고 행동을 살펴요" to "약속과 기준을 분명히 해요"),
        "romance" to ("익숙함과 안정이 편안해요" to "새로운 경험이 즐거워요"),
        "decision" to ("정보를 모아 숙고해요" to "방향을 정해 빠르게 실행해요"),
        "future" to ("현재에 맞춰 유연하게 가요" to "장기 목표를 세워 계획해요"),
        "social" to ("소수와 깊게 교류해요" to "다양한 사람과 교류해요"),
        "care" to ("마음을 듣고 지지해요" to "실질적인 행동으로 도와요"),
        "stress" to ("혼자 정리하며 회복해요" to "사람들과 나누며 회복해요"),
        "intimacy" to ("천천히 자신을 드러내요" to "비교적 빠르게 자신을 나눠요"),
        "values" to ("개인의 원칙을 중시해요" to "공동의 기준과 책임을 중시해요"),
        "repair" to ("시간을 두고 자연스럽게 회복해요" to "점검하고 개선하며 회복해요"),
        "play" to ("차분하고 익숙한 활동이 좋아요" to "활동적이고 즉흥적인 활동이 좋아요")
    )

    val allQuestions: List<LoveQuestion> by lazy {
        LoveDnaEngine.dimensions.flatMap { dimension ->
            val items = prompts.getValue(dimension.id)
            val labels = choiceLabels.getValue(dimension.id)
            items.flatMapIndexed { facetIndex, prompt ->
                contexts.mapIndexed { contextIndex, contextLabel ->
                    LoveQuestion(
                        id = "corev2_${dimension.id}_${facetIndex}_${contextIndex}",
                        dimensionId = dimension.id,
                        prompt = prompt,
                        context = "${contextLabel} 자신이 실제로 보이는 모습을 떠올려 주세요. 이상적인 모습보다 평소 행동에 가까운 답을 선택해 주세요.",
                        leftChoice = labels.first,
                        rightChoice = labels.second,
                        facetIndex = facetIndex,
                        contextKey = contextLabel,
                        nbtiAxis = CoreDnaNbtiIntegration.axisFor(dimension.id),
                        answerOptions = (when (dimension.id) {
                            "emotion" -> emotionAnswerOptions[facetIndex]
                            "conflict" -> conflictAnswerOptions[facetIndex]
                            "affection" -> affectionAnswerOptions[facetIndex]
                            "independence" -> independenceAnswerOptions[facetIndex]
                            "communication" -> communicationAnswerOptions[facetIndex]
                            "trust" -> trustAnswerOptions[facetIndex]
                            "romance" -> noveltyAnswerOptions[facetIndex]
                            "decision" -> decisionAnswerOptions[facetIndex]
                            "future" -> futureAnswerOptions[facetIndex]
                            "social" -> socialAnswerOptions[facetIndex]
                            "care" -> careAnswerOptions[facetIndex]
                            "stress" -> stressAnswerOptions[facetIndex]
                            "intimacy" -> intimacyAnswerOptions[facetIndex]
                            "values" -> valuesAnswerOptions[facetIndex]
                            "repair" -> repairAnswerOptions[facetIndex]
                            "play" -> playAnswerOptions[facetIndex]
                            else -> emptyList()
                        }).map { option ->
                            option.copy(nbtiScoreValue = CoreDnaNbtiIntegration.scoreValue(dimension.id, option.scoreValue))
                        }
                    )
                }
            }
        }.also { questions ->
            check(questions.size == 384) { "CORE DNA v2 must contain 384 questions." }
            check(questions.map { it.id }.distinct().size == questions.size) { "CORE DNA question IDs must be unique." }
            check(LoveDnaEngine.dimensions.all { d -> questions.count { it.dimensionId == d.id } == 24 }) {
                "Every CORE DNA dimension must contain 24 questions."
            }
        }
    }

    /** Static lint report; warnings are review prompts and never affect scoring. */
    fun qualityReport(): QuestionQualityReport = QuestionDataQualityAuditor.audit(
        allQuestions.map { question ->
            QuestionQualityRecord(
                id = question.id,
                axisCode = question.dimensionId,
                prompt = question.prompt,
                context = question.context,
                choiceA = question.leftChoice,
                choiceB = question.rightChoice,
                answerOptions = question.answerOptions.map { it.text }
            )
        }
    )

}
