// App page: 검사 허브·21개 검사 질문·일반/전문 리포트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentEvidenceTagsTest {
    @Test fun situationalContextTagSeparatesTemporalAndCausalPhrases() {
        val test = DraftTest(
            route = 999, title = "맥락 태그 검증", instructions = "평소 경험", art = "test",
            options = listOf("0", "1", "2", "3", "4"), contextOptions = emptyList(), questions = emptyList()
        )
        val causal = DraftQuestion("CTX-CAUSE", "일상", "이 문제 때문에 계획을 바꾸었다.")
        val temporal = DraftQuestion("CTX-TIME", "일상", "피곤할 때 잠시 쉬고 다시 시작한다.")
        val temporalPhrase = DraftQuestion("CTX-TIME-2", "일상", "그럴 때 잠시 대화를 멈춘다.")
        val demonstrative = DraftQuestion("CTX-THEN", "일상", "그때는 대화를 잠시 멈춘다.")

        assertFalse(AssessmentEvidenceTagger.forDraft(test, causal).contextTags.contains("situational_context"))
        assertTrue(AssessmentEvidenceTagger.forDraft(test, temporal).contextTags.contains("situational_context"))
        assertTrue(AssessmentEvidenceTagger.forDraft(test, temporalPhrase).contextTags.contains("situational_context"))
        assertTrue(AssessmentEvidenceTagger.forDraft(test, demonstrative).contextTags.contains("situational_context"))
    }
    @Test fun allDraftAssessmentQuestionsAndChoicesReceiveCautiousEvidenceTags() {
        val questions = DraftAssessmentBank.tests.flatMap { test ->
            test.questions.map { test to it }
        }
        assertEquals(385, questions.size)
        questions.forEach { (test, question) ->
            val tags = AssessmentEvidenceTagger.forDraft(test, question)
            assertEquals("assessment-route-${test.route}", tags.assessmentId)
            assertEquals(question.domain, tags.facetLabel)
            assertTrue(tags.facetId.isNotBlank())
            assertTrue(tags.contextTags.isNotEmpty())
            val expectedPolarity = when (DraftAssessmentEngine.ruleFor(test, question).polarity) {
                DraftScorePolarity.FORWARD -> EvidencePolarity.POSITIVE
                DraftScorePolarity.REVERSE -> EvidencePolarity.NEGATIVE
                DraftScorePolarity.NONE -> EvidencePolarity.MIXED
            }
            assertEquals(expectedPolarity, tags.polarity)
            assertEquals(test.instructions, tags.timeframe)
            assertEquals(question.domain, tags.reportSection)
            assertEquals(1.0, tags.evidenceWeight, 0.0)

            val rule = DraftAssessmentEngine.ruleFor(test, question)
            DraftAssessmentEngine.optionsFor(test, question).forEachIndexed { index, option ->
                val answerTags = AssessmentEvidenceTagger.forDraftChoice(test, question, index)
                assertEquals(index, answerTags.scalePosition)
                assertEquals(option.score.takeIf { rule.polarity != DraftScorePolarity.NONE }, answerTags.rawSignal)
                assertEquals(rule.metric, answerTags.metric)
                assertTrue(answerTags.interpretationNote.isNotBlank())
                val expectedDirection = when {
                    rule.meaning == DraftSignalMeaning.SAFETY_CHECK -> "separate_safety_signal"
                    rule.meaning == DraftSignalMeaning.CONTEXT_ONLY -> "context_only_not_scored"
                    option.score == null -> "uncertain_response_not_scored"
                    rule.polarity == DraftScorePolarity.REVERSE -> "reverse_scored_for_construct"
                    rule.polarity == DraftScorePolarity.FORWARD -> "forward_scored_for_construct"
                    else -> "context_only_not_scored"
                }
                assertEquals("question=${question.id}, choice=$index", expectedDirection, answerTags.signalDirection)
            }
        }
    }

    @Test fun empathyItemsHaveDistinctConstructTagsAndResponseDirectionTags() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMPATHY_TEST)!!
        val expected = mapOf(
            "EMP-01" to setOf("empathy.cognitive_perspective"),
            "EMP-02" to setOf("empathy.cognitive_perspective", "empathy.context_inquiry"),
            "EMP-03" to setOf("empathy.cognitive_perspective"),
            "EMP-04" to setOf("empathy.cognitive_perspective", "empathy.perspective_gap"),
            "EMP-05" to setOf("empathy.emotional_resonance"),
            "EMP-06" to setOf("empathy.compassion_motivation"),
            "EMP-07" to setOf("empathy.emotion_cue_detection"),
            "EMP-08" to setOf("empathy.solution_first_preference"),
            "EMP-09" to setOf("empathy.emotional_distress"),
            "EMP-10" to setOf("empathy.emotional_distress"),
            "EMP-11" to setOf("empathy.support_preference_check"),
            "EMP-12" to setOf("empathy.boundary_resource"),
            "EMP-13" to setOf("empathy.cognitive_perspective"),
            "EMP-14" to setOf("empathy.cognitive_perspective", "empathy.context_inquiry"),
            "EMP-15" to setOf("empathy.emotional_resonance"),
            "EMP-16" to setOf("empathy.response_adjustment"),
            "EMP-17" to setOf("empathy.self_other_differentiation"),
            "EMP-18" to setOf("empathy.help_scope_judgment"),
            "EMP-19" to setOf("empathy.support_preference_check"),
            "EMP-20" to setOf("empathy.boundary_resource"),
            "EMP-21" to setOf("empathy.post_empathy_emotion_awareness"),
            "EMP-22" to setOf("empathy.emotion_regulation"),
            "EMP-23" to setOf("empathy.recovery_time_protection")
        )
        assertEquals(23, expected.size)
        expected.forEach { (questionId, semanticTags) ->
            val question = test.questions.single { it.id == questionId }
            assertEquals(questionId, semanticTags, AssessmentEvidenceTagger.forDraft(test, question).semanticTags)
            val low = AssessmentEvidenceTagger.forDraftChoice(test, question, 0)
            val high = AssessmentEvidenceTagger.forDraftChoice(test, question, 4)
            assertTrue(questionId, low.semanticTags.containsAll(semanticTags))
            assertTrue(questionId, high.semanticTags.containsAll(semanticTags))
            assertTrue(questionId, low.semanticTags.any { it.startsWith("response.") })
            assertTrue(questionId, high.semanticTags.any { it.startsWith("response.") })
        }
        val reverse = test.questions.single { it.id == "EMP-04" }
        assertTrue(AssessmentEvidenceTagger.forDraftChoice(test, reverse, 0).semanticTags.contains("response.high_endorsement"))
        assertTrue(AssessmentEvidenceTagger.forDraftChoice(test, reverse, 4).semanticTags.contains("response.low_endorsement"))
    }

    @Test fun attachmentItemsKeepAnxietyAndAvoidanceAsSeparateSemanticAxes() {
        val test = DraftAssessmentBank.byRoute(122)!!
        val anxiety = test.questions.filter { it.id.startsWith("ATT-A") }
        val avoidance = test.questions.filter { it.id.startsWith("ATT-V") }
        assertEquals(12, anxiety.size)
        assertEquals(12, avoidance.size)
        anxiety.forEach { question ->
            assertEquals(setOf("attachment.anxiety"), AssessmentEvidenceTagger.forDraft(test, question).semanticTags)
        }
        avoidance.forEach { question ->
            assertEquals(setOf("attachment.avoidance"), AssessmentEvidenceTagger.forDraft(test, question).semanticTags)
        }
        assertTrue(AssessmentEvidenceTagger.forDraftChoice(test, anxiety.first(), 4).semanticTags.contains("response.high_endorsement"))
        assertTrue(AssessmentEvidenceTagger.forDraftChoice(test, avoidance.first(), 0).semanticTags.contains("response.low_endorsement"))
    }

    @Test fun emotionQuestionsReceiveStageSpecificSemanticTagsAndReverseScoringDirections() {
        val test = DraftAssessmentBank.byRoute(Theme2Routes.EMOTION_TEST)!!
        val expected = mapOf(
            "감정 알아차림" to setOf("emotion.awareness"),
            "감정에 이름 붙이기" to setOf("emotion.labeling"),
            "타인에게 표현하기" to setOf("emotion.expression"),
            "표현 조절" to setOf("emotion.regulation")
        )
        expected.forEach { (domain, tags) ->
            val questions = test.questions.filter { it.domain == domain }
            assertTrue(questions.isNotEmpty())
            questions.forEach { question ->
                assertEquals(question.id, tags, AssessmentEvidenceTagger.forDraft(test, question).semanticTags)
            }
        }
        listOf("EMO-08", "EMO-12").forEach { id ->
            val question = test.questions.single { it.id == id }
            assertTrue(AssessmentEvidenceTagger.forDraftChoice(test, question, 0).semanticTags.contains("response.high_endorsement"))
            assertTrue(AssessmentEvidenceTagger.forDraftChoice(test, question, 4).semanticTags.contains("response.low_endorsement"))
        }
    }

    @Test fun allDraftReportsSynthesizeResponsesWithoutQuestionOrChoiceExamples() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                val options = DraftAssessmentEngine.optionsFor(test, question)
                when (DraftAssessmentEngine.ruleFor(test, question).mode) {
                    DraftAnswerMode.SINGLE_CHOICE -> options.lastIndex
                    DraftAnswerMode.MULTI_SELECT -> DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val reportInstruction = test.instructions.trim()
                .replace(Regex("(?:을|를) 떠올리며 답하기$"), "")
                .replace(Regex("에 대해 답하기$"), "")
                .replace(Regex("답하기$"), "")
                .trim()
            if (reportInstruction.length >= 8) {
                assertTrue("General report should begin with the measured timeframe for ${test.title}",
                    result.generalText.contains(reportInstruction))
            }
            assertTrue("Professional report should introduce the test purpose for ${test.title}", result.professionalText.contains(test.title))
            if (test.route == Theme2Routes.EMPATHY_TEST) {
                assertTrue(result.generalText.contains("공감 후 마음을 가라앉히고 회복할 시간을 확보하는 일"))
                assertTrue(result.professionalText.contains("공감 후 정서 회복"))
            }

            test.questions.forEachIndexed { index, question ->
                assertFalse(
                    "General report must not quote question ${question.id}",
                    result.generalText.contains(question.prompt)
                )
                assertFalse(
                    "Professional report must not quote question ${question.id}",
                    result.professionalText.contains(question.prompt)
                )
                val selected = DraftAssessmentEngine.selectedIndexes(test, question, answers[index])
                    .map { DraftAssessmentEngine.optionsFor(test, question)[it].text }
                selected.filter { it.length >= 16 }.forEach { selectedText ->
                    assertFalse("General report must not quote selected answer for ${test.title}/${question.id}: $selectedText", result.generalText.contains(selectedText))
                    assertFalse("Professional report must not quote selected answer for ${test.title}/${question.id}: $selectedText", result.professionalText.contains(selectedText))
                }
                assertFalse(result.professionalText.contains(question.id))
            }

            listOf("근거 ", "질문 태그:", "선택 응답:", "응답 태그:", "해석 안내:")
                .forEach { label -> assertFalse("Unexpected evidence excerpt label: $label", result.professionalText.contains(label)) }
            result.domains.forEach { domain ->
                val shouldAppearInProfessional = domain.scoredCount > 0 ||
                    domain.meaning == DraftSignalMeaning.CONTEXT_ONLY
                if (shouldAppearInProfessional) {
                    assertTrue("Professional report must introduce ${domain.domain} as a conversational heading", result.professionalText.contains("${domain.domain}에서는\n"))
                }
                if (domain.meanScore != null) {
                    assertTrue("General report must introduce ${domain.domain} as a larger section heading", result.generalText.contains("${domain.domain}에서는\n"))
                }
            }
            assertFalse(result.professionalText.contains("검사 해석의 한계"))
            listOf("경향이 있습니다", "반드시 그런 것은 아닙니다", "참고용", "테스트용", "참고 자료")
                .forEach { phrase ->
                    assertFalse("General report should avoid repetitive caveat phrase: $phrase", result.generalText.contains(phrase))
                    assertFalse("Professional report should avoid repetitive caveat phrase: $phrase", result.professionalText.contains(phrase))
                }
        }
    }

    @Test fun oneStageProfessionalReportsSynthesizeResponsesWithoutQuestionOrChoiceExamples() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.mapIndexed { index, question -> index % question.choices.size }
            val result = OneStageScoring.analyze(test, questions, answers)
            assertTrue("General report should contain a readable domain narrative for ${test.name}", result.generalText.contains("에서는\n"))
            assertTrue("Professional report should contain a readable domain narrative for ${test.name}", result.professionalText.contains("에서는\n"))

            questions.forEachIndexed { index, question ->
                assertFalse(
                    "Professional report must not quote question ${question.id} for ${test.name}",
                    result.professionalText.contains(question.prompt)
                )
                val selectedText = question.choices[answers[index]].text
                if (selectedText.length >= 16) {
                    assertFalse(
                        "General report must not quote selected answer for ${test.name}/${question.id}: $selectedText",
                        result.generalText.contains(selectedText)
                    )
                    assertFalse(
                        "Professional report must not quote selected answer for ${test.name}/${question.id}: $selectedText",
                        result.professionalText.contains(selectedText)
                    )
                }
            }
            listOf("문항 근거", "선택 응답:", "질문 태그:", "응답 태그:", "해석 안내:")
                .forEach { label -> assertFalse(result.professionalText.contains(label)) }
            assertFalse(result.professionalText.contains("응답 패턴 검토:"))
            listOf("경향이 있습니다", "반드시 그런 것은 아닙니다", "참고용", "테스트용", "참고 자료")
                .forEach { phrase ->
                    assertFalse("General report should avoid repetitive caveat phrase: $phrase", result.generalText.contains(phrase))
                    assertFalse("Professional report should avoid repetitive caveat phrase: $phrase", result.professionalText.contains(phrase))
                }
        }
    }

    @Test fun oneStageADHDAndPsychopathyReportsPersonalizeEveryDomain() {
        listOf(OneStageTestId.ADHD, OneStageTestId.PSYCHOPATHY).forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.mapIndexed { index, question -> index % question.choices.size }
            val result = OneStageScoring.analyze(test, questions, answers)

            result.domains.forEach { domain ->
                assertTrue("General report must introduce ${domain.domain} as a conversational heading", result.generalText.contains("${domain.domain}에서는\n"))
                assertTrue("Professional report must introduce ${domain.domain} as a conversational heading", result.professionalText.contains("${domain.domain}에서는\n"))
            }
            assertFalse(result.generalText.contains("자기보고 신호"))
            assertFalse(result.professionalText.contains("자기보고 신호"))
            assertFalse(result.professionalText.contains("해석의 한계:"))
        }
    }


    @Test fun adhd03OptionsMeasureSustainedAttentionInRepetitiveTasks() {
        val question = OneStageQuestionBank.all.single { it.id == "ADHD-03" }

        assertEquals("주의 유지", question.domain)
        assertTrue(question.prompt.contains("반복적") && question.prompt.contains("집중"))
        assertEquals(setOf(0, 1, 2, 3, 4), question.choices.map { it.signal }.toSet())
        assertTrue(question.choices.all { choice ->
            listOf("반복", "작업", "집중", "단조").any(choice.text::contains)
        })
        assertTrue(question.choices.none { choice ->
            listOf("상대의 말", "대화", "끼어들", "차례", "내 의견").any(choice.text::contains)
        })
    }

    @Test fun oneStageResponseOptionsMatchEachMeasuredDomain() {
        val nbti = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        assertEquals(80, nbti.size)
        val nbtiAxes = listOf("EI", "SN", "TF", "JP")
        nbtiAxes.forEach { axis ->
            val axisQuestions = nbti.filter { it.domain == axis }
            assertEquals("$axis must have twenty questions", 20, axisQuestions.size)
            axisQuestions.forEach { question ->
                val signals = question.choices.map { it.signal }
                assertEquals("${question.id} must represent both directions and the balanced midpoint", setOf(-2, -1, 0, 1, 2), signals.toSet())
                assertTrue("${question.id} must connect every answer to its own daily-life context",
                    question.choices.all { it.text.startsWith("선택 맥락 · ") })
                assertEquals("${question.id} must not duplicate answer signals", 5, signals.distinct().size)
            }
        }

        val adhd = OneStageQuestionBank.questions(OneStageTestId.ADHD)
        assertEquals(30, adhd.size)
        val adhdKeywords = mapOf(
            "주의 유지" to listOf("집중", "흐름", "내용", "자극"),
            "정리·작업기억" to listOf("기억", "물건", "순서", "목록", "단계"),
            "시작·마무리" to listOf("시작", "마무리", "단계", "완료"),
            "활동 조절" to listOf("몸", "움직임", "앉아", "자세"),
            "즉각 반응·충동 조절" to listOf("멈추", "반응", "행동", "결정"),
            "기다림·전환" to listOf("차례", "전환", "기다림", "일정")
        )
        adhd.forEach { question ->
            val signals = question.choices.map { it.signal }
            assertEquals("${question.id} must have five options", 5, signals.size)
            assertEquals("${question.id} signals=$signals", setOf(0, 1, 2, 3, 4), signals.toSet())
            assertTrue(question.id, question.choices.all { it.text.startsWith("선택 맥락 · ") })
            val keywords = adhdKeywords.getValue(question.domain)
            question.choices.forEach { choice ->
                assertTrue(
                    "${question.id} option does not describe ${question.domain}: ${choice.text}",
                    keywords.any(choice.text::contains)
                )
            }
        }

        val psychopathy = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)
        assertEquals(35, psychopathy.size)
        val psychopathyKeywords = mapOf(
            "자기중심성" to listOf("목표", "상대", "배려"),
            "물질·보상 지향" to listOf("보상", "이익", "공정성", "비용"),
            "냉담성" to listOf("감정", "공감", "정서"),
            "충동성" to listOf("행동", "결과", "반응", "멈추")
        )
        psychopathy.forEach { question ->
            val signals = question.choices.map { it.signal }
            assertEquals("${question.id} must have five options", 5, signals.size)
            assertEquals("${question.id} signals=$signals", setOf(0, 1, 2, 3, 4), signals.toSet())
            assertTrue(question.id, question.choices.all { it.text.startsWith("선택 맥락 · ") })
            val keywords = psychopathyKeywords.getValue(question.domain)
            question.choices.forEach { choice ->
                assertTrue(
                    "${question.id} option does not describe ${question.domain}: ${choice.text}",
                    keywords.any(choice.text::contains)
                )
            }
        }

        val eating = DraftAssessmentBank.byRoute(128)!!
        val ate03 = eating.questions.first { it.id == "ATE-03" }
        assertFalse(ate03.prompt.contains("인지면접"))
        assertFalse(ate03.prompt.contains("예정"))
    }

    @Test fun nbtiTypeWaitsForThreeScoredAnswersOnEveryAxis() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val sparse = MutableList(questions.size) { -1 }
        listOf("EI", "SN", "TF", "JP").forEach { axis ->
            questions.indices.filter { questions[it].domain == axis }.take(2).forEach { sparse[it] = 0 }
        }
        val limited = OneStageScoring.analyze(OneStageTestId.NBTI, questions, sparse)
        assertFalse(limited.generalText.contains("나의 NBTI 유형"))
        assertFalse(limited.professionalText.contains("대표 유형 ·"))
        assertTrue(limited.generalText.contains("네 축 각각에서 충분한 근거가 확보될 때만 대표 유형을 제시합니다."))
        assertTrue(limited.professionalText.contains("네 축 각각에서 충분한 근거가 확보될 때만 대표 유형을 제시합니다."))
        assertTrue(limited.generalText.contains("이 영역은 반복되는 선택 방향을 판단하기에 근거가 충분하지 않습니다."))

        val sufficient = sparse.toMutableList()
        listOf("EI", "SN", "TF", "JP").forEach { axis ->
            questions.indices.filter { questions[it].domain == axis }.take(3).forEach { sufficient[it] = 0 }
        }
        val confirmed = OneStageScoring.analyze(OneStageTestId.NBTI, questions, sufficient)
        assertTrue(confirmed.generalText.contains("나의 NBTI 유형"))
        assertTrue(confirmed.professionalText.contains("대표 유형 ·"))
    }

    @Test fun nbtiAxisContrastRequiresThreeResponsesOnAllFourAxes() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)

        fun answers(includeAllFourAxes: Boolean): List<Int> {
            val selected = MutableList(questions.size) { -1 }
            val axes = if (includeAllFourAxes) {
                listOf("EI", "SN", "TF", "JP")
            } else {
                listOf("EI", "SN", "TF")
            }
            axes.forEach { axis ->
                val signal = if (axis == "EI") 2 else 0
                questions.indices.filter { questions[it].domain == axis }.take(3).forEach { index ->
                    val choiceIndex = questions[index].choices.indexOfFirst { it.signal == signal }
                    assertTrue("$axis must offer the requested preference signal", choiceIndex >= 0)
                    selected[index] = choiceIndex
                }
            }
            return selected
        }

        val partial = OneStageScoring.analyze(
            OneStageTestId.NBTI, questions, answers(includeAllFourAxes = false)
        )
        assertFalse("Three sufficiently answered axes must not be described as a four-axis comparison",
            partial.generalText.contains("영역 간 비교"))
        assertFalse("Professional report must also withhold a partial four-axis comparison",
            partial.professionalText.contains("영역 간 비교"))

        val complete = OneStageScoring.analyze(
            OneStageTestId.NBTI, questions, answers(includeAllFourAxes = true)
        )
        assertTrue(complete.generalText.contains("영역 간 비교"))
        assertTrue(complete.professionalText.contains("영역 간 비교"))
        assertTrue(complete.generalText.contains("네 축을 함께 놓으면"))
    }

    @Test fun adhdAndPsychopathyLowEvidenceDomainsAreQualifiedInBothReports() {
        listOf(OneStageTestId.ADHD, OneStageTestId.PSYCHOPATHY).forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val sparse = MutableList(questions.size) { -1 }
            questions.map { it.domain }.distinct().forEach { domain ->
                questions.indices.filter { questions[it].domain == domain }.take(2)
                    .forEach { sparse[it] = 0 }
            }
            val result = OneStageScoring.analyze(test, questions, sparse)
            assertTrue("${test.name} general report must disclose two answers",
                result.generalText.contains("이 영역은 반복되는 선택 방향을 판단하기에 근거가 충분하지 않습니다."))
            assertTrue("${test.name} professional report must disclose two answers",
                result.professionalText.contains("이 영역은 반복되는 선택 방향을 판단하기에 근거가 충분하지 않습니다."))
            assertFalse("${test.name} must not infer a frequency from two answers",
                result.generalText.contains("드물게 나타났어요"))
            assertFalse("${test.name} must not infer a frequency from two answers",
                result.professionalText.contains("드물게 나타났어요"))
        }
    }

    @Test fun oneStageGeneralReportsAvoidRepeatingProfessionalVariationAnalysis() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val result = OneStageScoring.analyze(test, questions, questions.map { 0 })
            assertFalse(result.generalText.contains("문항별 응답 폭"))
            assertFalse(result.generalText.contains("구체적인 생활 장면과 함께 살펴보세요"))
            assertFalse(result.generalText.contains("선택한 답변은"))
        }
    }

    @Test fun oneStageProfessionalReportsSummarizeResponseVariationOnlyOnce() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val result = OneStageScoring.analyze(test, questions, questions.map { 0 })
            val summaries = result.professionalText.split("상황에 따라 달라지는 부분").size - 1
            assertTrue("Variation analysis should be a single consolidated paragraph for ${test.name}", summaries <= 1)
            assertFalse(result.professionalText.contains("응답 패턴 검토:"))
            assertFalse(result.professionalText.contains("선택한 응답은"))
            if (summaries == 1) {
                assertTrue(result.professionalText.contains("모든 주제에 같은 반응을 적용하지 않고"))
            }
            assertFalse("Repeated caveat text belongs in the single report notice, not the narrative", result.professionalText.contains("해석의 한계:"))
        }
    }

    @Test fun narrativeHighlightsAndCrossDomainSummariesDoNotRepeatDomainScores() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                when (DraftAssessmentEngine.ruleFor(test, question).mode) {
                    DraftAnswerMode.SINGLE_CHOICE -> DraftAssessmentEngine.optionsFor(test, question).lastIndex
                    DraftAnswerMode.MULTI_SELECT -> DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            assertFalse(result.generalText.contains("같은 기준으로 살펴본 다른 영역보다 뚜렷하게"))
            assertFalse(result.professionalText.contains("같은 측정 기준을 사용하는 다른 영역보다 뚜렷하게"))
            assertTrue(result.professionalText.split("상황에 따라 달라지는 부분").size - 1 <= 1)
        }

        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.mapIndexed { index, question -> index % question.choices.size }
            val result = OneStageScoring.analyze(test, questions, answers)
            assertTrue("General comparison summary should appear at most once for ${test.name}",
                result.generalText.split("영역 간 비교").size - 1 <= 1)
            assertTrue("Professional comparison summary should appear at most once for ${test.name}",
                result.professionalText.split("영역 간 비교").size - 1 <= 1)
            assertFalse(result.generalText.contains("전체 영역을 함께 비교하면"))
            assertFalse(result.professionalText.contains("전체 영역을 함께 비교하면"))
            assertFalse(result.generalText.contains("전체 답변을 함께 보면"))
            assertFalse(result.professionalText.contains("전체 답변을 함께 보면"))
            if (test != OneStageTestId.NBTI) {
                assertFalse(result.generalText.contains("영역 간 비교"))
                assertFalse(result.professionalText.contains("영역 간 비교"))
            }
        }
    }

    @Test fun reportDomainParagraphsUseVariedNarrativeOpenings() {
        fun paragraphLeads(report: String, includedHeadings: Set<String>? = null): List<String> {
            val headings = Regex("(?m)^(.+?)에서는\n").findAll(report).toList()
            return headings.mapIndexedNotNull { index, match ->
                val heading = match.groupValues[1]
                if (includedHeadings != null && heading !in includedHeadings) return@mapIndexedNotNull null
                val start = match.range.last + 1
                val end = headings.getOrNull(index + 1)?.range?.first ?: report.length
                report.substring(start, end).trim().lineSequence().firstOrNull()
                    ?.substringBefore(".")?.trim()?.takeIf { it.isNotBlank() }
            }
        }

        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                when (DraftAssessmentEngine.ruleFor(test, question).mode) {
                    DraftAnswerMode.SINGLE_CHOICE -> DraftAssessmentEngine.optionsFor(test, question).lastIndex
                    DraftAnswerMode.MULTI_SELECT -> DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val scoredDomains = result.domains.count { it.meanScore != null }
            if (scoredDomains >= 3) {
                val scoredHeadings = result.domains.filter { it.meanScore != null }.map { it.domain }.toSet()
                val generalLeads = paragraphLeads(result.generalText, scoredHeadings).distinct()
                val professionalLeads = paragraphLeads(result.professionalText, scoredHeadings).distinct()
                assertTrue(
                    "General report should vary paragraph openings for ${test.title}: $generalLeads",
                    generalLeads.size >= 3
                )
                assertTrue(
                    "Professional report should vary paragraph openings for ${test.title}: $professionalLeads",
                    professionalLeads.size >= 3
                )
            }
        }

        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val result = OneStageScoring.analyze(test, questions, questions.mapIndexed { index, q -> index % q.choices.size })
            val generalLeads = paragraphLeads(result.generalText).distinct()
            val professionalLeads = paragraphLeads(result.professionalText).distinct()
            assertTrue("General report should vary paragraph openings for ${test.name}: $generalLeads", generalLeads.size >= 3)
            assertTrue("Professional report should vary paragraph openings for ${test.name}: $professionalLeads", professionalLeads.size >= 3)
        }
    }

    @Test fun reportDisclaimersAreShortAndAssessmentSpecific() {
        val draft = DraftAssessmentBank.tests.associateBy { it.route }
        assertTrue(DraftAssessmentEngine.disclaimerFor(draft.getValue(118)).contains("우울증"))
        assertTrue(DraftAssessmentEngine.disclaimerFor(draft.getValue(129)).contains("공황장애"))
        assertNotEquals(
            DraftAssessmentEngine.disclaimerFor(draft.getValue(118)),
            DraftAssessmentEngine.disclaimerFor(draft.getValue(122))
        )
        assertTrue(OneStageScoring.disclaimerFor(OneStageTestId.ADHD).contains("ADHD"))
        assertTrue(OneStageScoring.disclaimerFor(OneStageTestId.PSYCHOPATHY).contains("사람의 가치"))
        assertNotEquals(
            OneStageScoring.disclaimerFor(OneStageTestId.NBTI),
            OneStageScoring.disclaimerFor(OneStageTestId.ADHD)
        )
    }

    @Test fun oneStageNBTIReportsDistinguishClearAndBalancedPreferences() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val strongAnswers = questions.map { question -> question.choices.indexOfFirst { it.signal == 2 } }
        val strong = OneStageScoring.analyze(OneStageTestId.NBTI, questions, strongAnswers)
        assertTrue(strong.generalText.contains("더 편안하게 선택하는 모습이 나타납니다."))
        assertFalse(strong.generalText.contains("모두 중간 선택을 했으며"))

        val balancedAnswers = questions.map { question -> question.choices.indexOfFirst { it.signal == 0 } }
        val balanced = OneStageScoring.analyze(OneStageTestId.NBTI, questions, balancedAnswers)
        assertTrue(balanced.generalText.contains("중간 선택이 일관되게 이어져 한쪽 선호가 뚜렷하지 않습니다."))
        assertFalse(balanced.generalText.contains("상황에 맞춰 선택의 무게를 조절합니다"))
        assertFalse(balanced.professionalText.contains("두 방식을 상황에 맞게 함께 활용하는 방식"))
    }

    @Test fun nbtiCenteredMeanDistinguishesNeutralOpposingAndSparseDirectionalChoices() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val axisSizes = questions.groupingBy { it.domain }.eachCount()
        fun resultFor(mode: Int): OneStageResult {
            val axisIndices = mutableMapOf<String, Int>()
            val answers = questions.map { question ->
                val index = axisIndices.getOrDefault(question.domain, 0)
                axisIndices[question.domain] = index + 1
                val signal = when (mode) {
                    0 -> 0
                    1 -> if (axisSizes.getValue(question.domain) % 2 == 1 &&
                        index == axisSizes.getValue(question.domain) - 1) 0
                        else if (index % 2 == 0) 2 else -2
                    else -> if (index == 0) 1 else 0
                }
                question.choices.indexOfFirst { it.signal == signal }.also {
                    assertTrue("${question.id}: signal $signal", it >= 0)
                }
            }
            return OneStageScoring.analyze(OneStageTestId.NBTI, questions, answers)
        }
        val neutral = resultFor(0)
        val opposing = resultFor(1)
        val sparse = resultFor(2)
        for (result in listOf(neutral, opposing, sparse)) {
            assertTrue(result.domains.all { kotlin.math.abs(it.meanSignal) <= 0.25 })
            assertTrue(result.generalText.contains("중간 선택"))
            assertTrue(result.professionalText.contains("선호 방향은 한쪽으로 정하지 않았으며"))
            assertFalse(result.generalText.contains("상황에 맞춰 선택의 무게를 조절합니다"))
            assertFalse(result.professionalText.contains("두 방식을 상황에 맞게 함께 활용하는 방식"))
        }
        assertTrue(neutral.domains.all { it.meanSignal == 0.0 })
        assertTrue(opposing.domains.all { it.meanSignal == 0.0 })
        assertTrue(neutral.generalText.contains("중간 선택이 일관되게 이어져 한쪽 선호가 뚜렷하지 않습니다."))
        assertFalse(opposing.generalText.contains("중간 선택이 일관되게 이어져 한쪽 선호가 뚜렷하지 않습니다."))
        assertTrue(opposing.generalText.contains("서로 다른 방향의 선택이 함께 나타나 평균 선호가 중앙에 가깝습니다"))
        assertTrue(sparse.generalText.contains("중간 선택이 중심이고 일부 세부 주제에서 한쪽 선호가 나타나지만, 전체 선호는 중앙에 가깝습니다."))
        assertFalse(sparse.generalText.contains("서로 다른 방향의 선택이 함께 나타나 평균 선호가 중앙에 가깝습니다"))
    }

    @Test fun behaviorReportsUseTheForwardZeroToFourSignalBands() {
        val adhdQuestions = OneStageQuestionBank.questions(OneStageTestId.ADHD)
        fun adhdAnswers(signal: Int) = adhdQuestions.map { question ->
            question.choices.indexOfFirst { it.signal == signal }
        }

        val adhdLow = OneStageScoring.analyze(OneStageTestId.ADHD, adhdQuestions, adhdAnswers(0)).generalText
        assertTrue(adhdLow.contains("부담으로 작용하는 정도는 낮은 편입니다."))
        assertFalse(adhdLow.contains("중간 범위에 있어 한쪽으로 뚜렷하게 기울지 않았습니다."))
        val adhdMiddle = OneStageScoring.analyze(OneStageTestId.ADHD, adhdQuestions, adhdAnswers(2)).generalText
        assertTrue(adhdMiddle.contains("중간 범위에 있어 한쪽으로 뚜렷하게 기울지 않았습니다."))
        assertFalse(adhdMiddle.contains("부담 신호가 뚜렷하게 나타났습니다."))
        val adhdHigh = OneStageScoring.analyze(OneStageTestId.ADHD, adhdQuestions, adhdAnswers(4)).generalText
        assertTrue(adhdHigh.contains("부담 신호가 뚜렷하게 나타났습니다."))

        val psychopathyQuestions = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)
        fun psychopathyAnswers(signal: Int) = psychopathyQuestions.map { question ->
            question.choices.indexOfFirst { it.signal == signal }
        }
        val psychopathyLow = OneStageScoring.analyze(
            OneStageTestId.PSYCHOPATHY, psychopathyQuestions, psychopathyAnswers(0)
        ).generalText
        assertTrue(psychopathyLow.contains("뚜렷하지 않았습니다."))
        assertFalse(psychopathyLow.contains("부담으로 작용하는 정도는 낮은 편입니다."))
        val psychopathyMiddle = OneStageScoring.analyze(
            OneStageTestId.PSYCHOPATHY, psychopathyQuestions, psychopathyAnswers(2)
        ).generalText
        assertTrue(psychopathyMiddle.contains("중간 범위로 나타났습니다."))
        val psychopathyHigh = OneStageScoring.analyze(
            OneStageTestId.PSYCHOPATHY, psychopathyQuestions, psychopathyAnswers(4)
        ).generalText
        assertTrue(psychopathyHigh.contains("비교적 뚜렷하게 나타났습니다."))
        assertFalse(psychopathyHigh.contains("부담 신호가 뚜렷하게 나타났습니다."))
    }

    @Test fun oneStageChoiceSignalDirectionsHaveReadableReportLabels() {
        val preferenceSignals = listOf(
            2 to "양의 방향 선호 신호",
            -2 to "음의 방향 선호 신호",
            0 to "균형·상황 의존 선호 신호"
        )
        preferenceSignals.forEach { (signal, expectedLabel) ->
            val choice = OneStageChoice("X", "선택", signal)
            val tags = AssessmentEvidenceTagger.forOneStageChoice(OneStageTestId.NBTI, choice)
            assertEquals(expectedLabel, AssessmentEvidenceTagger.signalDirectionLabel(tags.signalDirection))
        }

        val lowerBehavior = OneStageChoice("X", "선택", 0)
        val lowerTags = AssessmentEvidenceTagger.forOneStageChoice(OneStageTestId.ADHD, lowerBehavior)
        assertEquals("낮은 자기보고 행동 신호", AssessmentEvidenceTagger.signalDirectionLabel(lowerTags.signalDirection))

        val higherBehavior = OneStageChoice("X", "선택", 3)
        val higherTags = AssessmentEvidenceTagger.forOneStageChoice(OneStageTestId.PSYCHOPATHY, higherBehavior)
        assertEquals("높은 자기보고 행동 신호", AssessmentEvidenceTagger.signalDirectionLabel(higherTags.signalDirection))
        assertFalse(AssessmentEvidenceTagger.signalDirectionLabel(higherTags.signalDirection).contains("미분류"))
    }

    @Test fun allThreeLiveQuestionBanksReceiveQuestionAndResponseTags() {
        val taggedQuestions = OneStageTestId.values().flatMap { test ->
            OneStageQuestionBank.questions(test).map { test to it }
        }
        assertEquals(145, taggedQuestions.size)
        taggedQuestions.forEach { (test, question) ->
            val questionTags = AssessmentEvidenceTagger.forOneStage(test, question)
            assertEquals("assessment-${test.name.lowercase()}", questionTags.assessmentId)
            assertEquals(question.domain, questionTags.facetLabel)
            assertTrue(questionTags.contextTags.contains("self_report"))
            assertEquals(
                if (test == OneStageTestId.NBTI) EvidencePolarity.UNASSESSED else EvidencePolarity.POSITIVE,
                questionTags.polarity
            )
            assertTrue(questionTags.timeframe.isNotBlank())
            if (test == OneStageTestId.NBTI) {
                assertEquals(listOf(-2, -1, 0, 1, 2), question.choices.map { it.signal }.sorted())
            } else {
                assertEquals(listOf(0, 1, 2, 3, 4), question.choices.map { it.signal }.sorted())
            }

            question.choices.forEach { choice ->
                val answerTags = AssessmentEvidenceTagger.forOneStageChoice(test, choice)
                assertNotNull(answerTags.metric)
                assertEquals(choice.signal, answerTags.rawSignal)
                assertTrue(answerTags.interpretationNote.isNotBlank())
                if (test == OneStageTestId.NBTI) {
                    assertEquals(EvidenceMetric.DIRECTIONAL_PREFERENCE, answerTags.metric)
                } else {
                    assertEquals(EvidenceMetric.ENDORSED_BEHAVIOR, answerTags.metric)
                }
            }
        }
    }
    @Test fun assessmentReportHighlightsAreConditionalAndTestSpecific() {
        val expectedHeadings = mapOf(
            118 to "요즘 마음에서 눈여겨볼 부분",
            119 to "마음이 민감하게 반응하는 순간",
            120 to "생각과 행동에서 반복되는 지점",
            121 to "사람들 사이에서 긴장이 커지는 순간",
            122 to "관계에서 반복되기 쉬운 모습",
            123 to "자신을 바라보는 방식",
            124 to "부담이 쌓이는 지점",
            125 to "에너지가 소모되는 지점",
            126 to "휴식과 회복에서 드러나는 모습",
            127 to "음주와 생활에서 살펴볼 부분",
            128 to "식사와 몸의 신호에서 눈여겨볼 부분",
            129 to "갑작스러운 불안 반응에서 살펴볼 부분",
            130 to "기억과 긴장 반응에서 드러나는 모습",
            131 to "기분과 에너지 변화에서 눈여겨볼 부분",
            Theme2Routes.BPD_TEST to "관계와 감정에서 반복되는 모습",
            Theme2Routes.EMOTION_TEST to "감정을 알아차리고 표현하는 방식",
            Theme2Routes.EMPATHY_TEST to "당신의 공감이 드러나는 방식",
            Theme2Routes.AUTISM_TEST to "일상에서 편안함을 좌우하는 요소"
        )
        assertEquals(expectedHeadings.size, expectedHeadings.values.distinct().size)
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                val options = DraftAssessmentEngine.optionsFor(test, question)
                if (DraftAssessmentEngine.ruleFor(test, question).mode == DraftAnswerMode.MULTI_SELECT)
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                else options.size / 2
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val matchingHeadings = expectedHeadings.values.filter { result.generalText.contains("$it\n") }
            assertTrue("${test.title} should not receive multiple highlight headings", matchingHeadings.size <= 1)
            matchingHeadings.forEach { heading ->
                assertTrue("${test.title} should use the same meaningful highlight in both reports", result.professionalText.contains("$heading\n"))
            }
        }
    }

    @Test fun reportNarrativesAvoidRepeatedTestOnlyAndCaveatPhrases() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                val options = DraftAssessmentEngine.optionsFor(test, question)
                if (DraftAssessmentEngine.ruleFor(test, question).mode == DraftAnswerMode.MULTI_SELECT)
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                else options.lastIndex
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            listOf("테스트용", "참고용", "참고 자료", "반드시 그런 것은", "검사 해석의 한계", "답했어요", "보고됐어요", "보고된")
                .forEach { phrase ->
                    assertFalse("${test.title} general report contains repetitive phrase: $phrase", result.generalText.contains(phrase))
                    assertFalse("${test.title} professional report contains repetitive phrase: $phrase", result.professionalText.contains(phrase))
                }
        }
    }


    @Test fun oneStageBalancedProfileDoesNotReceiveForcedHighlight() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val balancedAnswers = questions.map { question ->
            question.choices.indices.minBy { index -> kotlin.math.abs(question.choices[index].signal) }
        }
        val result = OneStageScoring.analyze(OneStageTestId.NBTI, questions, balancedAnswers)
        assertFalse(result.generalText.contains("당신을 잘 보여주는 특징"))
        assertFalse(result.professionalText.contains("당신을 잘 보여주는 특징"))
    }


    @Test fun archivedProfessionalDetailsHideRawQuestionAndAnswerEvidence() {
        listOf(
            "ADHD-01 · 원래 질문 문장",
            "질문 태그: 집중",
            "선택 응답: 자주 그렇다",
            "근거 태그: self_report",
            "응답 태그: frequency",
            "해석 구분: 경험 빈도·불편 신호",
            "기준 기간 평소 한 달"
        ).forEach { line ->
            assertTrue("Raw evidence row should be hidden: $line", isRawAssessmentEvidenceLine(line))
        }
        listOf(
            "응답 5개를 빈도 기준으로 종합했습니다.",
            "해석 범위 · 자기보고 경험",
            "생활에 미치는 영향은 크다고 답했어요."
        ).forEach { line ->
            assertFalse("Synthesized summary should remain visible: $line", isRawAssessmentEvidenceLine(line))
        }
    }


    @Test fun sameOneStageAnswersAreNotCrossComparedAcrossDistinctDomains() {
        val test = OneStageTestId.ADHD
        val questions = OneStageQuestionBank.questions(test)
        val targetDomain = "주의 유지"

        fun answerNear(question: OneStageQuestion, signal: Int): Int {
            val choice = question.choices.minBy { kotlin.math.abs(it.signal - signal) }
            return question.choices.indexOf(choice)
        }

        val contrastedAnswers = questions.map { question ->
            answerNear(question, if (question.domain == targetDomain) 4 else 0)
        }
        val uniformAnswers = questions.map { question -> answerNear(question, 4) }
        val contrasted = OneStageScoring.analyze(test, questions, contrastedAnswers)
        val uniform = OneStageScoring.analyze(test, questions, uniformAnswers)

        val targetIndexes = questions.indices.filter { questions[it].domain == targetDomain }
        assertEquals(
            "The selected answers in the target domain must be identical",
            targetIndexes.map { contrastedAnswers[it] },
            targetIndexes.map { uniformAnswers[it] }
        )
        assertFalse(
            "Distinct ADHD constructs must not be presented as stronger or weaker domains",
            contrasted.generalText.contains("영역 간 비교") ||
                contrasted.professionalText.contains("영역 간 비교")
        )
        assertFalse(
            "A uniform profile should not invent a difference between domains",
            uniform.generalText.contains("영역 간 비교")
        )
    }




    @Test fun reportNarrativesUseEverydayScenesAndSelectedEvidence() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                when (DraftAssessmentEngine.ruleFor(test, question).mode) {
                    DraftAnswerMode.SINGLE_CHOICE -> DraftAssessmentEngine.optionsFor(test, question).lastIndex
                    DraftAnswerMode.MULTI_SELECT -> DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            val sceneCues = listOf("때는,", "순간에는,", "보면,", "과정에서는,", "상황에서는,", "날에는,")
            fun hasSceneOrNonScoredContext(report: String): Boolean =
                sceneCues.any(report::contains) ||
                    report.contains("상황을 이해하는 정보") ||
                    report.contains("맥락 정보") ||
                    report.contains("관련 생활 맥락") ||
                    report.contains("안전 확인 정보") ||
                    report.contains("점수화할 근거가 충분하지 않아") ||
                    report.contains("근거가 제한적") ||
                    report.contains("점수화된 ") ||
                    report.contains("현재 확보된 ")
            assertTrue("General report should use an everyday scene or explain non-scored context for ${test.title}",
                hasSceneOrNonScoredContext(result.generalText))
            assertTrue("Professional report should use an everyday scene or explain non-scored context for ${test.title}",
                hasSceneOrNonScoredContext(result.professionalText))
        }
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.mapIndexed { index, question -> index % question.choices.size }
            val result = OneStageScoring.analyze(test, questions, answers)
            val sceneCues = listOf("장면", "때는,", "순간에는,", "보면,", "과정에서는,")
            assertTrue(sceneCues.any(result.generalText::contains))
            assertTrue(sceneCues.any(result.professionalText::contains))
        }
    }

    @Test fun nbtiAnswersAddQuestionSpecificContextWithoutChangingSignalsOrTags() {
        val original = OneStageQuestionBank.all.filter { it.id.startsWith("NBTI-") }
        val contextual = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        assertEquals(80, original.size)
        assertEquals(original.map { it.id }, contextual.map { it.id })
        assertEquals(80, contextual.map { it.choices.first().text.substringAfter(" · ").substringBefore(":") }.distinct().size)

        original.zip(contextual).forEach { (before, after) ->
            assertEquals(before.choices.map { it.label }, after.choices.map { it.label })
            assertEquals(before.choices.map { it.signal }, after.choices.map { it.signal })
            before.choices.zip(after.choices).forEach { (oldChoice, newChoice) ->
                assertEquals(
                    AssessmentEvidenceTagger.forOneStageChoice(OneStageTestId.NBTI, oldChoice),
                    AssessmentEvidenceTagger.forOneStageChoice(OneStageTestId.NBTI, newChoice)
                )
            }
        }
    }

    @Test fun nbtiReportShowsHumanReadableTypeNameForISFJProfile() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val signals = mapOf("EI" to -2, "SN" to 2, "TF" to -2, "JP" to 2)
        val answers = questions.map { question ->
            question.choices.indexOfFirst { it.signal == signals.getValue(question.domain) }
        }
        val result = OneStageScoring.analyze(OneStageTestId.NBTI, questions, answers)
        assertTrue(result.generalText.contains("친절한 관찰자"))
        assertTrue(result.generalText.contains("ISFJ"))
        assertTrue(result.professionalText.contains("친절한 관찰자"))
    }

    @Test fun nbtiProfessionalReportExplainsDirectionAndStrengthForEveryAxis() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val signals = mapOf("EI" to 2, "SN" to 0, "TF" to -2, "JP" to 2)
        val answers = questions.map { question ->
            question.choices.indexOfFirst { it.signal == signals.getValue(question.domain) }
        }
        val result = OneStageScoring.analyze(OneStageTestId.NBTI, questions, answers)

        assertEquals(3, result.professionalText.split("선호 방향은").size - 1)
        assertTrue(result.professionalText.contains("에너지와 교류에서 더 편안한 쪽은"))
        assertEquals(4, result.professionalText.split("평균 선호 신호는").size - 1)
        assertTrue(result.professionalText.contains("사람들과 주고받으며 생각을 키우는 방식"))
        assertTrue(result.professionalText.contains("선호 방향은 한쪽으로 정하지 않았으며"))
        assertTrue(result.professionalText.contains("계획과 순서를 정해 차근차근 진행하는 방식"))
        assertTrue(result.professionalText.contains("평균 선호 신호는 0.00점"))
        assertTrue(result.professionalText.contains("-2~+2 척도"))
    }

    @Test fun oneStageReportsAvoidRepeatedMetaAnalysisPhrases() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.map { question -> question.choices.size / 2 }
            val result = OneStageScoring.analyze(test, questions, answers)
            listOf(result.generalText, result.professionalText).forEach { report ->
                assertFalse(test.name, report.contains("문항별 선택 내용을 종합하면"))
                assertFalse(test.name, report.contains("질문에 따라 응답 차이가 있어요"))
                assertFalse(test.name, report.contains("응답 차이는"))
            }
        }
    }

    @Test fun nbtiReportUsesSelectedAnswerContextWhenAxisMeanIsUnchanged() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val axisQuestions = questions.filter { it.domain == "EI" }
        assertEquals(20, axisQuestions.size)
        fun answersFor(signal: Int): List<Int> = questions.map { question ->
            question.choices.indexOfFirst { it.signal == if (question.domain == "EI") signal else 0 }
        }
        val outward = OneStageScoring.analyze(OneStageTestId.NBTI, questions, answersFor(2))
        val inward = OneStageScoring.analyze(OneStageTestId.NBTI, questions, answersFor(-2))
        val outwardAxis = outward.domains.first { it.domain == "EI" }
        val inwardAxis = inward.domains.first { it.domain == "EI" }
        assertEquals(outwardAxis.meanSignal, inwardAxis.meanSignal * -1, 0.0001)
        assertTrue(outward.generalText.contains("혼자 집중할 때와 여럿이 함께할 때의 에너지 흐름"))
        assertTrue(inward.generalText.contains("혼자 집중할 때와 여럿이 함께할 때의 에너지 흐름"))
        assertNotEquals(outward.generalText, inward.generalText)
    }

    @Test fun adhdAndPsychopathyAnswersAddQuestionContextWithoutChangingSignalsOrTags() {
        listOf(OneStageTestId.ADHD, OneStageTestId.PSYCHOPATHY).forEach { test ->
            val prefix = if (test == OneStageTestId.ADHD) "ADHD-" else "PSY-"
            val original = OneStageQuestionBank.all.filter { it.id.startsWith(prefix) }
            val contextual = OneStageQuestionBank.questions(test)
            assertEquals(original.map { it.id }, contextual.map { it.id })
            assertTrue(contextual.flatMap { it.choices }.all { it.text.contains(" · ") })
            assertTrue(contextual.flatMap { it.choices }.map { it.text }.distinct().size >
                original.flatMap { it.choices }.map { it.text }.distinct().size)

            original.zip(contextual).forEach { (before, after) ->
                assertEquals(before.choices.map { it.label }, after.choices.map { it.label })
                assertEquals(before.choices.map { it.signal }, after.choices.map { it.signal })
                before.choices.zip(after.choices).forEach { (oldChoice, newChoice) ->
                    assertEquals(
                        AssessmentEvidenceTagger.forOneStageChoice(test, oldChoice),
                        AssessmentEvidenceTagger.forOneStageChoice(test, newChoice)
                    )
                }
            }
        }
    }

    @Test fun oneStageNarrativeUsesSelectedChoiceContextEvenWhenDomainMeanIsUnchanged() {
        val test = OneStageTestId.ADHD
        val questions = OneStageQuestionBank.questions(test)
        val targetDomain = "주의 유지"
        val targetQuestions = questions.filter { it.domain == targetDomain }
        assertEquals(5, targetQuestions.size)

        fun answersFor(signals: List<Int>): List<Int> {
            var targetIndex = 0
            return questions.map { question ->
                val signal = if (question.domain == targetDomain) signals[targetIndex++] else 2
                question.choices.indexOfFirst { it.signal == signal }
            }
        }

        val first = OneStageScoring.analyze(test, questions, answersFor(listOf(0, 0, 2, 4, 4)))
        val second = OneStageScoring.analyze(test, questions, answersFor(listOf(2, 2, 2, 2, 2)))
        val firstDomain = first.domains.first { it.domain == targetDomain }
        val secondDomain = second.domains.first { it.domain == targetDomain }
        assertEquals(2.0, firstDomain.meanSignal, 0.0001)
        assertEquals(firstDomain.meanSignal, secondDomain.meanSignal, 0.0001)
        assertTrue((first.generalText.contains("실행이 수월한 때와 쉽지 않은 때가 함께 나타나며, 중간 수준은 드물어요.") || first.generalText.contains("실행이 수월한 때와 쉽지 않은 때가 함께 나타나며, 중간 수준은 드물어요.")))
        assertFalse(second.generalText.contains("행동 방식은 여러 장면에서 비교적 꾸준히 이어져요"))
        assertNotEquals(first.generalText, second.generalText)
        assertFalse(first.generalText.contains("반복해서 놓친 내용을 확인하거나 외부 요약·재설명에 의존한다."))
        assertFalse(second.generalText.contains("밑줄·메모·짧은 휴식으로 흐름을 다시 붙잡는다."))
    }

    @Test fun oneStageNarrativesDistinguishStableAndVariableAnswersWithTheSameFirstChoice() {
        val test = OneStageTestId.ADHD
        val questions = OneStageQuestionBank.questions(test)
        val targetDomain = "주의 유지"
        val targetQuestions = questions.filter { it.domain == targetDomain }
        assertTrue(targetQuestions.size >= 3)

        fun answerNear(question: OneStageQuestion, signal: Int): Int {
            val choice = question.choices.minBy { kotlin.math.abs(it.signal - signal) }
            return question.choices.indexOf(choice)
        }

        val stableAnswers = questions.map { question -> answerNear(question, 2) }
        var targetIndex = 0
        val variableAnswers = questions.map { question ->
            if (question.domain != targetDomain) answerNear(question, 2)
            else {
                val index = targetIndex++
                answerNear(question, when {
                    index == 0 -> 2
                    index % 2 == 1 -> 0
                    else -> 4
                })
            }
        }
        assertEquals(
            "The first target answer must remain the same",
            stableAnswers[questions.indexOfFirst { it.domain == targetDomain }],
            variableAnswers[questions.indexOfFirst { it.domain == targetDomain }]
        )

        val stable = OneStageScoring.analyze(test, questions, stableAnswers)
        val variable = OneStageScoring.analyze(test, questions, variableAnswers)
        assertFalse(stable.generalText.contains("선택 폭이 넓게"))
        assertTrue((variable.generalText.contains("실행이 수월한 때와 쉽지 않은 때가 함께 나타나며, 중간 수준은 드물어요.") || variable.generalText.contains("실행이 수월한 때와 쉽지 않은 때가 함께 나타나며, 중간 수준은 드물어요.")))
    }


    @Test fun profileStoryRequiresThreeEvidenceItemsPerExplicitlyComparableDomain() {
        fun item(domain: String, score: Double, group: String? = "reviewed-shared-construct", meaning: String = "BEHAVIOR") =
            AssessmentNarrativeEvidence(
                domain = domain,
                prompt = "일상에서 어떤 선택을 하나요?",
                selectedText = "선택을 살펴본다.",
                score = score,
                meaning = meaning,
                metric = EvidenceMetric.ENDORSED_BEHAVIOR,
                contextTags = setOf("daily_function"),
                comparisonGroup = group,
                comparisonValue = score
            )
        val oneEach = listOf(item("주의 유지", 1.0), item("정리·작업기억", 4.0))
        assertNull(AssessmentNarrativeEngine.profileStory(oneEach, professional = false))
        val twoEach = oneEach + listOf(item("주의 유지", 1.0), item("정리·작업기억", 4.0))
        assertNull(AssessmentNarrativeEngine.profileStory(twoEach, professional = false))
        val threeEach = twoEach + listOf(item("주의 유지", 1.0), item("정리·작업기억", 4.0))
        assertNotNull(AssessmentNarrativeEngine.profileStory(threeEach, professional = false))

        val unapprovedGroups = threeEach.mapIndexed { index, evidence ->
            evidence.copy(comparisonGroup = if (index % 2 == 0) "construct-a" else "construct-b")
        }
        assertNull(AssessmentNarrativeEngine.profileStory(unapprovedGroups, professional = false))
        val unapprovedMeaning = threeEach.mapIndexed { index, evidence ->
            evidence.copy(meaning = if (index % 2 == 0) "BEHAVIOR" else "SYMPTOM")
        }
        assertNull(AssessmentNarrativeEngine.profileStory(unapprovedMeaning, professional = false))
        assertNull(AssessmentNarrativeEngine.profileStory(
            threeEach.map { it.copy(comparisonGroup = null) }, professional = false
        ))
    }


    @Test fun narrativeEngineDoesNotInferRespondentSituationFromPromptDerivedTags() {
        val evidence = listOf(
            AssessmentNarrativeEvidence("관계", "사람들과 대화할 때", "대화로 해결한다", 4.0,
                "BEHAVIOR", EvidenceMetric.ENDORSED_BEHAVIOR, setOf("interpersonal"), null, null),
            AssessmentNarrativeEvidence("관계", "친구와 의견이 다를 때", "상대 반응을 살핀다", 4.0,
                "BEHAVIOR", EvidenceMetric.ENDORSED_BEHAVIOR, setOf("interpersonal"), null, null),
            AssessmentNarrativeEvidence("관계", "혼자 할 일을 정리할 때", "순서를 정한다", 0.0,
                "BEHAVIOR", EvidenceMetric.ENDORSED_BEHAVIOR, setOf("daily_function"), null, null),
            AssessmentNarrativeEvidence("관계", "일정을 챙길 때", "목록을 확인한다", 0.0,
                "BEHAVIOR", EvidenceMetric.ENDORSED_BEHAVIOR, setOf("daily_function"), null, null)
        )
        val general = AssessmentNarrativeEngine.domainStory(evidence, professional = false)
        val professional = AssessmentNarrativeEngine.domainStory(evidence, professional = true)
        assertNotNull(general)
        assertNotNull(professional)
        assertTrue(general!!.contains("익숙하게 해내는 때와 실행이 쉽지 않은 때의 차이가 커요"))
        assertFalse(general.contains("사람들과 주고받는 장면"))
        assertFalse(general.contains("해야 할 일을 이어 가는 일상의 장면"))
        assertFalse(professional!!.contains("상대적으로 높고"))
        assertFalse(professional.contains("사람들과 주고받는 장면"))
    }

    @Test fun narrativeEngineDistinguishesWideAndModerateAnswerPatternsAtTheSameMean() {
        fun evidence(scores: List<Double>) = scores.map { score ->
            AssessmentNarrativeEvidence(
                domain = "주의 유지",
                prompt = "하던 일에 집중할 때 어떤가요?",
                selectedText = "메모와 순서를 활용한다.",
                score = score,
                meaning = "BEHAVIOR",
                metric = EvidenceMetric.ENDORSED_BEHAVIOR,
                contextTags = setOf("daily_function", "situational_context"),
                comparisonGroup = "ADHD",
                comparisonValue = 2.0
            )
        }
        val wide = AssessmentNarrativeEngine.domainStory(evidence(listOf(0.0, 2.0, 4.0)), professional = false)
        val moderate = AssessmentNarrativeEngine.domainStory(evidence(listOf(1.0, 2.0, 3.0)), professional = false)
        assertNotNull(wide)
        assertNotNull(moderate)
        assertNotEquals(wide, moderate)
        assertTrue(wide!!.contains("익숙하게 해내는 때와 실행이 쉽지 않은 때의 차이가 커요"))
        assertTrue(moderate!!.contains("익숙한 행동 방식은 대체로 유지되지만"))
    }

    @Test fun sameMeanDifferentAnswerProfilesKeepTheirEvidenceAcrossEveryOneStageDomain() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            questions.map { it.domain }.distinct().forEach { targetDomain ->
                val targetQuestions = questions.filter { it.domain == targetDomain }
                if (targetQuestions.size < 3) return@forEach

                val commonSignals = targetQuestions
                    .map { question -> question.choices.map { it.signal }.toSet() }
                    .reduce { common, signals -> common intersect signals }
                    .sorted()
                assertTrue(
                    "${test.name}/$targetDomain needs at least three shared answer signals: $commonSignals",
                    commonSignals.size >= 3
                )

                val low = commonSignals.first()
                val middle = commonSignals[commonSignals.size / 2]
                val high = commonSignals.last()
                val innerLow = commonSignals[1]
                val innerHigh = commonSignals[commonSignals.lastIndex - 1]
                var targetIndex = 0

                fun answers(innerProfile: Boolean): List<Int> {
                    targetIndex = 0
                    return questions.map { question ->
                        val signal = if (question.domain != targetDomain) {
                            question.choices.map { it.signal }.sorted()[question.choices.size / 2]
                        } else {
                            val position = targetIndex++
                            when (position) {
                                0 -> if (innerProfile) innerLow else low
                                1 -> middle
                                2 -> if (innerProfile) innerHigh else high
                                else -> middle
                            }
                        }
                        question.choices.indexOfFirst { it.signal == signal }.also { choiceIndex ->
                            assertTrue(
                                "${test.name}/$targetDomain has no choice for signal $signal in ${question.id}",
                                choiceIndex >= 0
                            )
                        }
                    }
                }

                val outer = OneStageScoring.analyze(test, questions, answers(innerProfile = false))
                val inner = OneStageScoring.analyze(test, questions, answers(innerProfile = true))
                val outerDomain = outer.domains.first { it.domain == targetDomain }
                val innerDomain = inner.domains.first { it.domain == targetDomain }
                assertEquals(
                    "${test.name}/$targetDomain synthetic profiles must preserve the mean",
                    outerDomain.meanSignal,
                    innerDomain.meanSignal,
                    0.0001
                )
                assertNotEquals(
                    "${test.name}/$targetDomain must retain the distinct selected answers",
                    outerDomain.selectedTexts,
                    innerDomain.selectedTexts
                )
                assertNotEquals(
                    "${test.name}/$targetDomain must retain the distinct answer-signal distribution",
                    outerDomain.evidence.map { it.choiceTags.rawSignal },
                    innerDomain.evidence.map { it.choiceTags.rawSignal }
                )
                assertNotEquals(
                    "${test.name}/$targetDomain must tell different stories for different answer distributions with the same mean",
                    outer.generalText,
                    inner.generalText
                )
                assertNotEquals(
                    "${test.name}/$targetDomain professional report must preserve different answer distributions with the same mean",
                    outer.professionalText,
                    inner.professionalText
                )
            }
        }
    }


    @Test fun adhdAndPsychopathyChoicesUseOnlyQuestionAndDomainSpecificExplanations() {
        listOf(OneStageTestId.ADHD, OneStageTestId.PSYCHOPATHY).forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            assertTrue(questions.isNotEmpty())
            questions.forEach { question ->
                assertEquals("${test.name}/${question.id} must retain five distinct response levels",
                    setOf(0, 1, 2, 3, 4), question.choices.map { it.signal }.toSet())
                assertEquals("${test.name}/${question.id} must have five distinct descriptions",
                    5, question.choices.map { it.text }.distinct().size)
                question.choices.forEach { choice ->
                    assertTrue(choice.text.startsWith("선택 맥락 · "))
                    assertTrue(choice.text.substringAfter("선택 맥락 · ").contains(":"))
                    assertFalse(choice.text.contains("별도 장치 없이도 주의를 유지"))
                    assertFalse(choice.text.contains("내 목적과 상대의 입장을 함께 확인"))
                    assertFalse(choice.text.contains("메모·알림·짧은 휴식"))
                }
            }
        }
    }

    @Test fun eatingQuestionThreeHasNoDevelopmentNoteAndMeasuresDifficultyRecognizingHunger() {
        val eating = DraftAssessmentBank.byRoute(128)!!
        val question = eating.questions.single { it.id == "ATE-03" }
        assertTrue(question.prompt.contains("배고픔이 시작되는 신호를 알아차리기 어렵거나"))
        assertTrue(question.prompt.contains("얼마나 자주 있었나요"))
        listOf("인지면접", "예정", "개발", "TODO").forEach { marker ->
            assertFalse("ATE-03 must not expose internal note: $marker", question.prompt.contains(marker))
        }
        val rule = DraftAssessmentEngine.ruleFor(eating, question)
        assertEquals(DraftSignalMeaning.SYMPTOM_EXPERIENCE, rule.meaning)
        assertEquals(DraftScorePolarity.FORWARD, rule.polarity)
    }


    @Test fun draftReportsRenderEachMeasurementDomainUnderOneHeading() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                when (DraftAssessmentEngine.ruleFor(test, question).mode) {
                    DraftAnswerMode.SINGLE_CHOICE -> DraftAssessmentEngine.optionsFor(test, question).lastIndex
                    DraftAnswerMode.MULTI_SELECT -> DraftAssessmentEngine.encodeSelection(test, question, setOf(0))
                }
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            fun headings(report: String) = Regex("(?m)^(.+?)에서는$").findAll(report)
                .map { it.groupValues[1] }.toList()

            val professionalHeadings = headings(result.professionalText)
            assertEquals("${test.title}: professional report must not repeat a domain heading",
                professionalHeadings.size, professionalHeadings.distinct().size)

            val generalHeadings = headings(result.generalText)
            assertEquals("${test.title}: general report must not repeat a domain heading",
                generalHeadings.size, generalHeadings.distinct().size)
        }
    }

    @Test fun narrativeLanguageMatchesTheMeasuredMetricNotChoiceKeywords() {
        val evidence = (0..2).map { index ->
            AssessmentNarrativeEvidence(
                domain = "수면 경험",
                prompt = "수면 상태를 확인한다 $index",
                selectedText = "대화와 사람들의 반응을 확인한다 $index",
                score = listOf(0.0, 2.0, 4.0)[index],
                meaning = "SYMPTOM_EXPERIENCE",
                metric = EvidenceMetric.FREQUENCY,
                contextTags = emptySet(),
                comparisonGroup = null,
                comparisonValue = null
            )
        }

        val report = AssessmentNarrativeEngine.domainStory(evidence, professional = false)!!

        assertTrue(report.contains("경험이 거의 없는 때와 자주 나타나는 때가 함께 있어요."))
        assertFalse(report.contains("선택 기준"))
        assertFalse(report.contains("선택도 여러 답변"))
    }

    @Test fun stableGeneralNarrativeDoesNotRepeatTheAlreadyDescribedLevel() {
        val evidence = (0..2).map { index ->
            AssessmentNarrativeEvidence(
                domain = "경험 빈도",
                prompt = "경험 빈도를 확인한다 $index",
                selectedText = "일상에서 경험한다 $index",
                score = 1.0,
                meaning = "SYMPTOM_EXPERIENCE",
                metric = EvidenceMetric.FREQUENCY,
                contextTags = emptySet(),
                comparisonGroup = null,
                comparisonValue = null
            )
        }

        assertNull(AssessmentNarrativeEngine.domainStory(evidence, professional = false))
        val professional = AssessmentNarrativeEngine.domainStory(evidence, professional = true)
        assertNotNull(professional)
        assertTrue(professional!!.contains("1.00~1.00"))
    }

    @Test fun nbtiNarrativeKeepsPreferenceLanguage() {
        val evidence = (0..2).map { index ->
            AssessmentNarrativeEvidence(
                domain = "EI",
                prompt = "교류와 회복 방식 $index",
                selectedText = "혼자 생각을 정리한다 $index",
                score = listOf(-1.0, 0.0, 1.0)[index],
                meaning = "PREFERENCE",
                metric = EvidenceMetric.DIRECTIONAL_PREFERENCE,
                contextTags = emptySet(),
                comparisonGroup = null,
                comparisonValue = null
            )
        }

        val report = AssessmentNarrativeEngine.domainStory(evidence, professional = false)!!

        assertTrue(report.contains("선호의 큰 방향은 유지되지만"))
    }

    @Test fun allScoredDraftDomainTitlesResolveToSpecificNarrativeScenes() {
        DraftAssessmentBank.tests.forEach { test ->
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                rule.options.indices.maxByOrNull { index ->
                    val raw = rule.options[index].score ?: Int.MIN_VALUE
                    if (raw == Int.MIN_VALUE) raw
                    else if (rule.polarity == DraftScorePolarity.REVERSE) 4 - raw else raw
                } ?: -1
            }
            val result = DraftAssessmentEngine.analyze(test, answers)
            result.domains.filter { it.meanScore != null }.forEach { domain ->
                val marker = "${domain.domain}에서는\n"
                assertTrue("${test.title}: missing narrative heading ${domain.domain}", result.generalText.contains(marker))
                assertTrue("${test.title}: missing professional heading ${domain.domain}", result.professionalText.contains(marker))
                val generalLead = result.generalText.substringAfter(marker).lineSequence().firstOrNull().orEmpty()
                val professionalLead = result.professionalText.substringAfter(marker).lineSequence().firstOrNull().orEmpty()
                assertFalse("${test.title}/${domain.domain}: generic scene fallback in general report",
                    generalLead.startsWith("일상의 여러 장면을 이어서 살펴보면,"))
                assertFalse("${test.title}/${domain.domain}: generic scene fallback in professional report",
                    professionalLead.startsWith("일상의 여러 장면을 이어서 살펴보면,"))
            }
        }
    }

}
