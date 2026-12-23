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
                        facetIndex = facetIndex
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
