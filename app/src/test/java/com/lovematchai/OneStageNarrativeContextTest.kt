// App page: 검사 허브·NBTI·ADHD·사이코패스 단일검사 리포트 회귀 테스트
package com.lovematchai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OneStageNarrativeContextTest {
    private fun questions(domain: String, prefix: String) = (1..3).map { index ->
        OneStageQuestion(
            id = "$prefix-$index",
            domain = domain,
            prompt = "일상에서 이 영역과 관련해 어떤 경험을 하나요?",
            choices = listOf(
                OneStageChoice("A", "이 과정을 비교적 수월하게 해낸다.", 0),
                OneStageChoice("B", "상황에 따라 이 과정이 다소 버겁다.", 2),
                OneStageChoice("C", "이 과정에서 자주 부담을 느낀다.", 4)
            )
        )
    }

    @Test
    fun oneStageReportsConnectRepeatedDifferencesToTheNarrativeLayer() {
        val questions = questions("주의 유지", "ADHD-PATTERN")
        val result = OneStageScoring.analyze(
            OneStageTestId.ADHD, questions, listOf(0, 2, 0)
        )

        assertTrue(result.generalText.contains("세부 경험의 차이"))
        assertTrue(result.generalText.contains("실행 부담은 낮은 편이에요."))
        assertFalse(result.generalText.contains("다만 1개 문항에서는 실행 부담이 크다고 답했어요."))
        assertFalse(result.professionalText.contains("양끝 집중형"))
        assertEquals(1, Regex("주의 유지:").findAll(result.generalText).count())
        assertTrue(result.professionalText.contains("영역 내 분포와 편차"))
        assertTrue(result.professionalText.contains("주의 유지: 같은 기준으로 산출한 3개 지표는 0.00~4.00 범위"))
        assertTrue(result.professionalText.contains("주의 유지 영역의 평균은 1.33/4입니다. 산출에는 점수화된 자기보고 항목 3개가 포함됐습니다."))
        assertFalse(result.professionalText.contains("실행 부담은 낮은 편이에요."))
        assertFalse(result.professionalText.contains("관심을 둔 일을 이어 가고 다시 집중하는 과정이 비교적 수월하게 나타납니다."))
        assertEquals(1, Regex("주의 유지: 같은 기준으로 산출한").findAll(result.professionalText).count())
        assertFalse(result.professionalText.contains("주의 유지: 3개 응답은"))
        assertFalse(result.professionalText.contains("\${domain.domain}"))
    }

    @Test
    fun nbtiProfessionalDomainsUseMeasurementEvidenceInsteadOfRepeatingGeneralContext() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val result = OneStageScoring.analyze(
            OneStageTestId.NBTI, questions, questions.map { 0 }
        )

        assertTrue(result.generalText.contains("혼자 집중할 때와 여럿이 함께할 때의 에너지 흐름을 살펴보면,"))
        assertFalse(result.professionalText.contains("사람들과 에너지를 주고받는 장면을 따라가 보면,"))
        assertTrue(result.professionalText.contains("에너지와 교류 방식의 선호 방향은"))
        assertTrue(Regex("\\d+개 항목").findAll(result.professionalText).count() >= 4)
    }

    @Test
    fun oneStageProfessionalEvidenceLinesAreCompleteAndAxisPhrasingIsDirect() {
        val nbtiQuestions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val nbtiAnswers = nbtiQuestions.map { question ->
            question.choices.indices.maxByOrNull { index -> question.choices[index].signal } ?: -1
        }
        val nbtiResult = OneStageScoring.analyze(OneStageTestId.NBTI, nbtiQuestions, nbtiAnswers)
        assertTrue(nbtiResult.professionalText.contains("정보를 받아들이는 관점에서는"))
        assertTrue(nbtiResult.professionalText.contains("더 편안하게 선택합니다."))
        assertFalse(nbtiResult.professionalText.contains("방식 쪽입니다."))

        val adhdQuestions = OneStageQuestionBank.questions(OneStageTestId.ADHD)
        val adhdAnswers = adhdQuestions.map { question ->
            question.choices.indices.maxByOrNull { index -> question.choices[index].signal } ?: -1
        }
        val adhdResult = OneStageScoring.analyze(OneStageTestId.ADHD, adhdQuestions, adhdAnswers)
        assertTrue(Regex("활동 조절 영역의 평균은 \\d+\\.\\d+/4입니다\\. \\d+개 자기보고 항목을 기준으로 산출했습니다\\.")
            .containsMatchIn(adhdResult.professionalText))
        assertFalse(adhdResult.professionalText.contains("활동 조절: 평균"))
    }

    @Test
    fun multiDomainProfessionalDistributionDoesNotRepeatZeroWidthRangesAndSharedLimits() {
        val labels = mapOf(
            OneStageTestId.NBTI to "개 선호 지표가 모두 ",
            OneStageTestId.ADHD to "개 자기보고 지표가 모두 ",
            OneStageTestId.PSYCHOPATHY to "개 행동 선택 지표가 모두 "
        )
        labels.forEach { (test, label) ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.map { question ->
                question.choices.indices.maxByOrNull { question.choices[it].signal } ?: -1
            }
            val uniform = OneStageScoring.analyze(test, questions, answers)
            assertTrue(test.name, uniform.domains.size > 1)
            val distribution = uniform.professionalText.substringAfter("영역 내 분포와 편차\n")
            assertEquals(test.name, uniform.domains.size,
                distribution.lineSequence().count { it.contains(label) })
            assertEquals(test.name, 1, Regex("분포 해석 범위:").findAll(distribution).count())
            assertFalse(test.name, distribution.contains("범위에 분포하며, 평균은"))
            uniform.domains.forEach { domain ->
                val value = String.format(java.util.Locale.US, "%.2f", domain.meanSignal)
                assertTrue(test.name, distribution.contains("${domain.evidence.size}$label$value"))
            }
            assertFalse(test.name, uniform.generalText.contains("분포 해석 범위:"))

            // A nonuniform domain must keep its actual range and spread, rather
            // than being summarized as though its responses were identical.
            val varied = answers.toMutableList()
            val first = questions.indices.first()
            varied[first] = questions[first].choices.indices.minByOrNull {
                questions[first].choices[it].signal
            } ?: -1
            val mixed = OneStageScoring.analyze(test, questions, varied)
            val mixedDistribution = mixed.professionalText.substringAfter("영역 내 분포와 편차\n")
            assertTrue(test.name, mixedDistribution.contains("범위에 분포하며, 평균은"))
            assertEquals(test.name, 1, Regex("분포 해석 범위:").findAll(mixedDistribution).count())
        }
    }

    @Test
    fun lowAdhdSignalsDescribeExistingResourcesInsteadOfPrescribingAccommodations() {
        val result = OneStageScoring.analyze(
            OneStageTestId.ADHD, questions("주의 유지", "ADHD-LOW"), listOf(0, 0, 0)
        )

        assertTrue(result.generalText.contains("부담으로 작용하는 정도는 낮은 편입니다."))
        assertTrue(result.generalText.contains("관심을 둔 일을 이어 가고 다시 집중하는 과정이 비교적 수월하게 나타납니다."))
        assertTrue(result.generalText.contains("안정된 흐름은 여러 일을 이어 갈 때 여유를 만드는 바탕"))
        assertFalse(result.generalText.contains("주변 자극을 줄이거나 과제를 짧게 나누는 방법"))
        assertFalse(result.professionalText.contains("주변 자극을 줄이거나 과제를 짧게 나누는 방법"))
        assertFalse(result.professionalText.contains("안정된 흐름은 여러 일을 이어 갈 때 여유를 만드는 바탕"))
        assertTrue(result.professionalText.contains("범위에 분포하며, 평균은"))
    }

    @Test
    fun highAdhdSignalsRetainRelevantPracticalSupport() {
        val result = OneStageScoring.analyze(
            OneStageTestId.ADHD, questions("주의 유지", "ADHD-HIGH"), listOf(2, 2, 2)
        )

        assertTrue(result.generalText.contains("부담 신호가 뚜렷하게 나타났습니다."))
        assertTrue(result.generalText.contains("주변 자극을 줄이거나 과제를 짧게 나누는 방법"))
    }

    @Test
    fun lowerMiddleScoresKeepObservationAndContextInTheSameBand() {
        val result = OneStageScoring.analyze(
            OneStageTestId.ADHD, questions("주의 유지", "ADHD-LOW-MID"), listOf(0, 1, 1)
        )

        assertTrue(result.generalText.contains("부담으로 작용하는 정도는 낮은 편입니다."))
        assertTrue(result.generalText.contains("관심을 둔 일을 이어 가고 다시 집중하는 과정이 비교적 수월하게 나타납니다."))
        assertFalse(result.generalText.contains("중간 범위"))
    }

    @Test
    fun middleAdhdSignalsDoNotAssumeEitherSmoothOrDifficultExperience() {
        val result = OneStageScoring.analyze(
            OneStageTestId.ADHD, questions("주의 유지", "ADHD-MID"), listOf(1, 1, 1)
        )

        assertTrue(result.generalText.contains("중간 범위"))
        assertTrue(result.generalText.contains("과제의 흥미도와 주변 환경에 따라 집중의 흐름이 달라질 수 있습니다."))
        assertFalse(result.generalText.contains("부담 신호가 뚜렷하게 나타났습니다."))
    }

    @Test
    fun lowPsychopathySignalsDescribeConsiderationWithoutAssigningAStableTrait() {
        val result = OneStageScoring.analyze(
            OneStageTestId.PSYCHOPATHY, questions("냉담성", "PSY-LOW"), listOf(0, 0, 0)
        )

        assertTrue(result.generalText.contains("타인의 감정 신호에 거리를 두는 반응 경향은 뚜렷하지 않았습니다."))
        assertTrue(result.generalText.contains("상대의 감정 신호를 알아차리고 반응하는 과정이 비교적 자연스럽게 나타납니다."))
        assertTrue(result.generalText.contains("대화의 오해를 줄이는 데 보탬"))
        assertFalse(result.generalText.contains("잠시 확인하고 묻는 행동이 관계를 이해하는 데 도움이 될 수 있습니다."))
        assertTrue(result.professionalText.contains("냉담성 영역의 평균 신호는 0.00/4입니다(3개 점수화 선택 항목)."))
        assertFalse(result.professionalText.contains("타인의 감정 신호에 거리를 두는 반응 경향은 뚜렷하지 않았습니다."))
    }

    @Test
    fun psychopathyDistributionDistinguishesWideAndModerateSpreadAtTheSameMean() {
        val test = OneStageTestId.PSYCHOPATHY
        val questions = OneStageQuestionBank.questions(test)
        val targetDomain = "자기중심성"
        val targetQuestions = questions.filter { it.domain == targetDomain }
        assertTrue(targetQuestions.size >= 3)
        val commonSignals = targetQuestions.map { q -> q.choices.map { it.signal }.toSet() }
            .reduce { common, choices -> common intersect choices }
            .sorted()
        assertTrue(commonSignals.size >= 5)

        fun answers(inner: Boolean): List<Int> {
            var targetIndex = 0
            return questions.map { question ->
                val signal = if (question.domain != targetDomain) {
                    question.choices.map { it.signal }.sorted()[question.choices.size / 2]
                } else {
                    when (targetIndex++) {
                        0 -> if (inner) commonSignals[1] else commonSignals.first()
                        1 -> commonSignals[commonSignals.size / 2]
                        2 -> if (inner) commonSignals[commonSignals.lastIndex - 1] else commonSignals.last()
                        else -> commonSignals[commonSignals.size / 2]
                    }
                }
                question.choices.indexOfFirst { it.signal == signal }
            }
        }

        val wide = OneStageScoring.analyze(test, questions, answers(inner = false))
        val moderate = OneStageScoring.analyze(test, questions, answers(inner = true))
        assertEquals(
            wide.domains.first { it.domain == targetDomain }.meanSignal,
            moderate.domains.first { it.domain == targetDomain }.meanSignal,
            0.0001
        )
        assertNotEquals(wide.generalText, moderate.generalText)
    }

    @Test
    fun psychopathyOneSidedClustersAreNotDescribedAsPolarized() {
        val questions = questions("자기중심성", "PSY-SIDED")
        val low = OneStageScoring.analyze(OneStageTestId.PSYCHOPATHY, questions, listOf(0, 0, 1))
        val middle = OneStageScoring.analyze(OneStageTestId.PSYCHOPATHY, questions, listOf(1, 1, 1))

        assertTrue(low.generalText.contains("뚜렷하지 않았습니다."))
        assertFalse(low.generalText.contains("낮게 보고한 응답"))
        assertFalse(low.generalText.contains("낮은 쪽과 높은 쪽 응답"))
        assertTrue(middle.generalText.contains("중간 범위로 나타났습니다."))
        assertFalse(middle.generalText.contains("높게 보고한 응답"))
        assertFalse(middle.generalText.contains("낮은 쪽과 높은 쪽 응답"))
    }

    @Test
    fun psychopathyDistributionUsesChoiceLanguageInsteadOfAdhdExecutionLanguage() {
        val test = OneStageTestId.PSYCHOPATHY
        val questions = OneStageQuestionBank.questions(test)
        val targetDomain = "자기중심성"
        val targetQuestions = questions.filter { it.domain == targetDomain }
        assertTrue(targetQuestions.size >= 3)

        var targetIndex = 0
        val answers = questions.map { question ->
            val signal = if (question.domain == targetDomain) {
                if (targetIndex++ % 2 == 0) 0 else 4
            } else 2
            question.choices.indexOfFirst { it.signal == signal }.also {
                assertTrue("A matching choice must exist for signal=$signal", it >= 0)
            }
        }
        val result = OneStageScoring.analyze(test, questions, answers)

        assertTrue(result.generalText.contains("낮은 선택 경향과 높은 선택 경향이 뚜렷하게 나뉘며, 중간 수준은 드물어요."))
        assertFalse(result.generalText.contains("실행이 수월한 응답"))
        assertFalse(result.generalText.contains("실행이 쉽지 않은 응답"))
    }

    @Test
    fun psychopathyHighSignalsDescribeAChangeableDecisionProcessNotAnIdentity() {
        val result = OneStageScoring.analyze(
            OneStageTestId.PSYCHOPATHY, questions("냉담성", "PSY-HIGH"), listOf(2, 2, 2)
        )

        assertTrue(result.generalText.contains("타인의 감정 신호에 거리를 두는 반응 경향은 비교적 뚜렷하게 나타났습니다."))
        assertTrue(result.generalText.contains("상대의 감정을 알아차리는 일과 그 감정에 반응하는 일은 별개의 과정입니다."))
        assertFalse(result.generalText.contains("냉담한 사람입니다"))
    }
    @Test
    fun psychopathyDomainsDescribeMeasuredChoiceTendenciesWithoutAdhdBurdenLanguage() {
        val meanings = listOf(
            "자기중심성" to "자신의 목적을 상대의 필요보다 앞세우는 선택 경향",
            "물질·보상 지향" to "즉각적인 보상이나 물질적 이익을 우선하는 선택 경향",
            "냉담성" to "타인의 감정 신호에 거리를 두는 반응 경향",
            "충동성" to "결과를 충분히 살피기 전에 행동으로 옮기는 충동적 선택 경향"
        )
        val bank = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)

        meanings.forEach { (domain, meaning) ->
            val questions = bank.filter { it.domain == domain }.take(3)
            assertEquals(3, questions.size)
            val lowAnswers = questions.map { question ->
                question.choices.indexOfFirst { it.signal == 0 }
            }
            val middleAnswers = questions.map { question ->
                question.choices.indexOfFirst { it.signal == 2 }
            }
            val highAnswers = questions.map { question ->
                question.choices.indexOfFirst { it.signal == 4 }
            }
            val low = OneStageScoring.analyze(OneStageTestId.PSYCHOPATHY, questions, lowAnswers)
            val middle = OneStageScoring.analyze(OneStageTestId.PSYCHOPATHY, questions, middleAnswers)
            val high = OneStageScoring.analyze(OneStageTestId.PSYCHOPATHY, questions, highAnswers)

            assertTrue(low.generalText.contains("뚜렷하지 않았습니다."))
            assertTrue(middle.generalText.contains("중간 범위로 나타났습니다."))
            assertFalse(middle.generalText.contains("달라질 수 있습니다"))
            assertFalse(middle.generalText.contains("상황에 따라 다르게 나타날 수 있습니다"))
            assertTrue(high.generalText.contains("비교적 뚜렷하게 나타났습니다."))
            assertFalse(low.generalText.contains("부담 신호"))
            assertFalse(middle.generalText.contains("부담 신호"))
            assertFalse(high.generalText.contains("부담 신호"))
            assertFalse(middle.generalText.contains("상황에 따라 달라지는 모습"))
        }
    }

    @Test
    fun oneStageReportVoicesFollowPersonalityExecutionAndRelationshipThemes() {
        val expected = mapOf(
            OneStageTestId.NBTI to ("에너지와 교류 방식은 저마다 달라요." to "선호의 강도를 능력의 높고 낮음으로 읽지 않습니다."),
            OneStageTestId.ADHD to ("집중 하나로 설명할 수 없는 흐름이에요." to "각 영역 안에서 분포와 근거를 해석합니다."),
            OneStageTestId.PSYCHOPATHY to ("어느 한 측면도 사람 전체의 가치를 말해 주지는 않습니다." to "도덕성이나 범죄 위험을 판정하는 값은 아닙니다.")
        )
        expected.forEach { (test, phrases) ->
            val questions = OneStageQuestionBank.questions(test)
            val result = OneStageScoring.analyze(test, questions, questions.map { 0 })
            assertTrue(test.name, result.generalText.contains(phrases.first))
            assertTrue(test.name, result.professionalText.contains(phrases.second))
            assertFalse(test.name, result.professionalText.contains(phrases.first))
            assertFalse(test.name, result.generalText.contains(phrases.second))
            if (test == OneStageTestId.NBTI) {
                assertTrue("Type or axis combination remains first",
                    result.generalText.startsWith("나의 NBTI"))
            }
        }
    }

    @Test
    fun professionalWideRangeDoesNotInventSpecificContextDifferences() {
        val cases = listOf(
            Triple(OneStageTestId.ADHD, "정리·작업기억", "여러 단계를 한꺼번에 챙길 때와 순서대로 처리할 때 부담이 다르게 나타납니다."),
            Triple(OneStageTestId.PSYCHOPATHY, "물질·보상 지향", "눈앞의 보상과 이후의 결과를 따져 보는 정도가 상황에 따라 달라집니다.")
        )
        cases.forEach { (test, facet, unsupported) ->
            // The choices vary, but these fixture prompts contain no differing contexts.
            val questions = questions(facet, "VOICE-NO-CONTEXT")
            val result = OneStageScoring.analyze(test, questions, listOf(0, 2, 0))
            assertEquals(1, result.domains.size)
            assertTrue(test.name, result.professionalText.contains("영역 내 분포와 편차"))
            assertTrue(test.name, result.professionalText.contains("0.00~4.00"))
            assertFalse(test.name, result.professionalText.contains(unsupported))
        }
    }

    @Test
    fun everyOneStageAssessmentBuildsDistinctReportsFromItsActualQuestionBank() {
        OneStageTestId.values().forEach { test ->
            val actualQuestions = OneStageQuestionBank.questions(test)
            assertTrue(actualQuestions.isNotEmpty())

            val answers = actualQuestions.mapIndexed { index, question ->
                index % question.choices.size
            }
            val result = OneStageScoring.analyze(test, actualQuestions, answers)

            assertTrue(result.domains.isNotEmpty())
            assertTrue(result.generalText.isNotBlank())
            assertTrue(result.professionalText.isNotBlank())
            assertFalse(result.generalText == result.professionalText)
            assertFalse("${test.name}: general report contains an unresolved template", result.generalText.contains("\${"))
            assertFalse("${test.name}: professional report contains an unresolved template", result.professionalText.contains("\${"))
            result.domains.flatMap { it.selectedTexts }.filter { it.length >= 16 }.forEach { selected ->
                assertFalse("${test.name}: general report must not copy a selected answer", result.generalText.contains(selected))
                assertFalse("${test.name}: professional report must not copy a selected answer", result.professionalText.contains(selected))
            }
            val profile = AssessmentEvidenceProfileBuilder.fromOneStage(test, actualQuestions, result)
            val expectedDistributions = profile.facets.count { it.scoredResponses >= 3 }
            val actualDistributions = Regex("같은 기준으로 산출한 \\d+개 지표는")
                .findAll(result.professionalText).count()
            assertEquals("${test.name}: professional report should describe each sufficiently answered facet once",
                expectedDistributions, actualDistributions)
            assertFalse("${test.name}: professional report must not end a domain paragraph with an unfinished scene",
                result.professionalText.contains(",\n\n"))
            assertFalse(result.generalText.contains("응답 신호"))
            assertFalse(result.professionalText.contains("응답 신호"))

            val forbidden = listOf(
                "이번 응답", "이번 검사", "이번 문항", "응답을 살펴보면",
                "질문을 살펴보면", "답변을 살펴보면", "응답을 바탕으로",
                "답변을 바탕으로", "질문에서 드러난", "답변에서 드러난",
                "응답에서 나타난", "응답에서 확인된", "검토한 결과",
                "분석해 보면", "문항 사이에서 드러난 차이", "문항 간 응답 구조", "문항별", "문항 간", "이번 응답에서", "이번 응답은",
            )
            forbidden.forEach { phrase ->
                assertFalse("\${test.name}: report must not narrate the completed test process: $phrase",
                    result.generalText.contains(phrase) || result.professionalText.contains(phrase))
            }

            if (test == OneStageTestId.NBTI) {
                listOf("EI", "SN", "TF", "JP").forEach { axis ->
                    assertFalse(result.generalText.contains(axis + ": "))
                    assertFalse(result.professionalText.contains(axis + ": "))
                }
                assertTrue(result.professionalText.contains("에너지와 교류 방식:"))
                assertTrue(result.professionalText.contains("정보를 받아들이는 방식:"))
                assertTrue(result.professionalText.contains("판단할 때 중요하게 보는 기준:"))
                assertTrue(result.professionalText.contains("일정과 선택을 다루는 방식:"))
            }
        }
    }

    @Test
    fun nbtiReportsExplainTheFourAxisCombinationWithoutAddingACompositeScore() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val answers = questions.map { question ->
            val signal = when (question.domain) {
                "EI" -> 2
                "SN" -> -2
                "TF" -> 2
                else -> -2
            }
            question.choices.indexOfFirst { it.signal == signal }.also {
                assertTrue("NBTI choice must exist for ${question.id}", it >= 0)
            }
        }
        val result = OneStageScoring.analyze(OneStageTestId.NBTI, questions, answers)

        assertTrue(result.generalText.contains("네 축이 만드는 나만의 조합"))
        assertTrue(result.generalText.contains("사람들과 생각을 주고받으며 발전시키는 방식"))
        assertTrue(result.generalText.contains("정보 사이의 관계와 가능성을 먼저 연결하는 시선"))
        assertTrue(result.professionalText.contains("네 축 조합과 해석 범위"))
        assertTrue(result.professionalText.contains("독립적인 선호 차원"))
        assertTrue(result.generalText.contains("방식이 조금 더 편안한 쪽입니다."))
        assertTrue(result.generalText.contains("시선이 두드러집니다."))
        assertTrue(result.generalText.contains("상황에 맞춰 조정하는 쪽을 더 선호합니다."))
        assertTrue(result.professionalText.contains("교류·정보·판단·계획 축의 선택 방향은 각각 일치합니다."))
        assertFalse(result.generalText.contains("시선가"))
        assertFalse(result.generalText.contains("방식가"))
        assertFalse(result.professionalText.contains("하나의 합산 점수"))
    }

    @Test
    fun nbtiSynthesisDistinguishesNeutralFromOppositeDirectionsAtTheSameMean() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val counts = mutableMapOf<String, Int>()
        fun analyze(mixed: Boolean): OneStageResult {
            counts.clear()
            val answers = questions.map { q ->
                val count = counts.getOrDefault(q.domain, 0)
                counts[q.domain] = count + 1
                val signal = when {
                    q.domain != "EI" -> 2
                    !mixed -> 0
                    count % 2 == 0 -> 2
                    else -> -2
                }
                q.choices.indexOfFirst { it.signal == signal }.also { assertTrue(it >= 0) }
            }
            return OneStageScoring.analyze(OneStageTestId.NBTI, questions, answers)
        }
        val neutral = analyze(false)
        val opposed = analyze(true)
        assertEquals(0.0, neutral.domains.single { it.domain == "EI" }.meanSignal, 0.0)
        assertEquals(0.0, opposed.domains.single { it.domain == "EI" }.meanSignal, 0.0)
        assertTrue(neutral.professionalText.contains("교류 축은 중간 선택으로만 이루어졌습니다."))
        assertFalse(neutral.professionalText.contains("교류 축은 서로 반대되는 선호 방향이 공존합니다."))
        assertTrue(opposed.professionalText.contains("교류 축은 서로 반대되는 선호 방향이 공존합니다."))
        assertTrue(neutral.generalText.contains("교류와 혼자 정리 중 어느 한쪽을 더 편안해한다고 정할 수는 없습니다."))
        assertTrue(opposed.generalText.contains("교류와 혼자 정리 중 어느 한쪽을 더 편안해한다고 정할 수는 없습니다."))
    }

    @Test
    fun psychopathySynthesisSeparatesOppositeLensesWithoutInferredMotives() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)
        fun report(reversed: Boolean): OneStageResult {
            val answers = questions.map { q ->
                val high = q.domain == "자기중심성" || q.domain == "물질·보상 지향"
                val signal = if (high != reversed) 4 else 0
                q.choices.indexOfFirst { it.signal == signal }.also { assertTrue(it >= 0) }
            }
            return OneStageScoring.analyze(OneStageTestId.PSYCHOPATHY, questions, answers)
        }
        val first = report(false)
        val second = report(true)
        assertTrue(first.professionalText.contains("자신의 목적을 앞세우는 선택은 두드러지지만 상대의 감정에 거리를 두는 반응은 낮습니다."))
        assertTrue(first.professionalText.contains("보상 중심 선택은 두드러지지만 충동적 선택은 낮습니다."))
        assertTrue(second.professionalText.contains("자신의 목적을 앞세우는 선택은 낮지만 상대의 감정에 거리를 두는 반응은 두드러집니다."))
        assertTrue(second.professionalText.contains("보상 중심 선택은 낮지만 충동적 선택은 두드러집니다."))
        listOf(first, second).forEach {
            assertTrue(it.professionalText.contains("진단·범죄성·위험도를 예측하지 않습니다."))
        }
    }

    @Test
    fun adhdReportsConnectExecutionStagesWithoutRankingDifferentDomains() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.ADHD)
        val answers = questions.map { question ->
            val signal = when (question.domain) {
                "주의 유지" -> 0
                "정리·작업기억" -> 4
                "시작·마무리" -> 2
                "활동 조절" -> 1
                "즉각 반응·충동 조절" -> 3
                else -> 4
            }
            question.choices.indexOfFirst { it.signal == signal }.also {
                assertTrue("ADHD choice must exist for ${question.id}", it >= 0)
            }
        }
        val result = OneStageScoring.analyze(OneStageTestId.ADHD, questions, answers)

        assertTrue(result.generalText.contains("집중에서 전환까지 이어지는 실행 흐름"))
        assertTrue(result.generalText.contains("주의 유지와 정보 정리는 서로 다른 단계"))
        assertTrue(result.professionalText.contains("실행 단계별 연결과 측정 경계"))
        assertTrue(result.professionalText.contains("하나의 총점이나 우열 순위로 합산하지 않습니다."))
        assertTrue(result.generalText.contains("범위입니다."))
        assertTrue(result.professionalText.contains("범위입니다."))
        assertFalse(result.generalText.contains("범위 입니다"))
        assertFalse(result.professionalText.contains("범위 입니다"))
        assertFalse(result.generalText.contains("범위, 반응 전 멈춤"))
        assertFalse(result.professionalText.contains("범위, 반응 전 멈춤"))
        assertTrue(result.generalText.contains("몸의 움직임을 상황에 맞추는 부담은 낮게 나타납니다."))
        assertFalse(result.generalText.contains("속도와 전환에서는 활동 조절은"))
        assertTrue(result.professionalText.contains("몸의 움직임을 상황에 맞추는 부담은 낮게 나타납니다."))
        assertFalse(result.professionalText.contains("속도와 전환에서는 활동 조절은"))
        listOf(result.generalText, result.professionalText).forEach { report ->
            assertTrue(report.contains("주의 유지 부담은 낮은 범위, 정보 정리 부담은 높은 범위입니다."))
            assertTrue(report.contains("일의 시작과 마무리에서 느끼는 어려움은 중간 범위입니다."))
            assertTrue(report.contains("즉각 반응을 늦추고 선택을 다시 살피는 어려움은 높은 편입니다."))
            assertTrue(report.contains("기다림·전환 영역은 높은 범위입니다."))
            assertFalse(report.contains("반응 전 멈춤은"))
        }
        assertFalse(result.generalText.contains("영역 간 비교"))
    }

    @Test
    fun psychopathyReportsSeparateRelationshipRewardEmotionAndImpulseLenses() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.PSYCHOPATHY)
        val answers = questions.map { question ->
            val signal = when (question.domain) {
                "자기중심성" -> 0
                "물질·보상 지향" -> 4
                "냉담성" -> 0
                else -> 4
            }
            question.choices.indexOfFirst { it.signal == signal }.also {
                assertTrue("Psychopathy choice must exist for ${question.id}", it >= 0)
            }
        }
        val result = OneStageScoring.analyze(OneStageTestId.PSYCHOPATHY, questions, answers)

        assertTrue(result.generalText.contains("관계와 선택을 보는 네 가지 렌즈"))
        assertTrue(result.generalText.contains("목표의 우선순위와 정서 신호를 다루는 방식은 별개의 과정"))
        assertTrue(result.professionalText.contains("보상에 대한 판단과 행동 전 멈춤도 서로 다른 측정 주제"))
        assertTrue(result.professionalText.contains("진단·범죄성·위험도를 예측하지 않습니다."))
        assertTrue(OneStageScoring.disclaimerFor(OneStageTestId.PSYCHOPATHY).contains("범죄성·위험도"))
        assertFalse(result.generalText.contains("선호가 낮은 쪽과 높은 쪽"))
    }


    @Test
    fun nbtiRetestSensitivityUsesActualAlternativeChoicesAndCompleteAxisEvidence() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.NBTI)
        val ei = questions.filter { it.domain == "EI" }
        assertEquals(20, ei.size)
        fun report(sign: Int, missing: Boolean = false, strong: Boolean = false): OneStageResult {
            val nearIds = ei.take(7).map { it.id }.toSet()
            val answers = questions.map { question ->
                if (missing && question.id == ei.first().id) -1
                else {
                    val value = when {
                        question.domain != "EI" -> 2
                        strong -> 2 * sign
                        question.id in nearIds -> sign
                        else -> 0
                    }
                    question.choices.indexOfFirst { it.signal == value }.also { assertTrue(question.id, it >= 0) }
                }
            }
            return OneStageScoring.analyze(OneStageTestId.NBTI, questions, answers)
        }
        for (sign in listOf(1, -1)) {
            val result = report(sign)
            assertTrue(result.generalText.contains("다시 검사할 때 달라질 수 있는 축"))
            assertTrue(result.generalText.contains("EI 축은 한 가지 선택만 달라져도"))
            assertTrue(result.professionalText.contains("유형 표시의 경계 민감도"))
            assertTrue(result.professionalText.contains("EI 평균 " + if (sign == 1) "0.35" else "-0.35"))
            assertTrue(result.professionalText.contains("20/20개 항목"))
            assertTrue(result.professionalText.contains("가정 계산"))
            assertFalse(result.generalText.contains("SN 축은 한 가지 선택만 달라져도"))
            assertFalse(report(sign, missing = true).generalText.contains("다시 검사할 때 달라질 수 있는 축"))
            assertFalse(report(sign, strong = true).professionalText.contains("유형 표시의 경계 민감도"))
        }
    }

    @Test
    fun adhdStartAndAttentionContrastRequiresAllDirectEvidenceWithoutDiagnosingMotivation() {
        val questions = OneStageQuestionBank.questions(OneStageTestId.ADHD)
        val startIds = setOf("ADHD-07", "ADHD-09", "ADHD-23")
        fun report(override: Map<String, Int> = emptyMap()): OneStageResult {
            val answers = questions.map { question ->
                val value = override[question.id] ?: when {
                    question.id in startIds -> 4
                    question.domain == "주의 유지" -> 0
                    else -> 2
                }
                if (value == -1) -1
                else question.choices.indexOfFirst { it.signal == value }.also { assertTrue(question.id, it >= 0) }
            }
            return OneStageScoring.analyze(OneStageTestId.ADHD, questions, answers)
        }
        val result = report()
        assertTrue(result.generalText.contains("집중을 이어 가는 힘과 일을 시작하는 힘"))
        assertTrue(result.generalText.contains("의지나 성실함의 평가가 아니라"))
        assertTrue(result.professionalText.contains("착수와 주의 유지의 독립된 양상"))
        assertTrue(result.professionalText.contains("주의 유지 5/5개 지표"))
        assertTrue(result.professionalText.contains("착수에 직접 해당하는 3개 지표"))
        assertTrue(result.professionalText.contains("진단으로 해석하지 않습니다"))
        for (override in listOf(mapOf("ADHD-07" to -1), mapOf("ADHD-09" to 0),
                mapOf("ADHD-01" to -1), mapOf("ADHD-02" to 4))) {
            val excluded = report(override)
            assertFalse(excluded.generalText.contains("집중을 이어 가는 힘과 일을 시작하는 힘"))
            assertFalse(excluded.professionalText.contains("착수와 주의 유지의 독립된 양상"))
        }
    }

    @Test fun everyOneStageReportHeadingMatchesItsAssessmentSpecificScene() {
        val expected = mapOf(
            OneStageTestId.NBTI to mapOf(
                "EI" to ("에너지와 교류 방식" to "혼자 집중할 때와 여럿이 함께할 때의 에너지 흐름을 살펴보면,"),
                "SN" to ("정보를 받아들이는 방식" to "새로운 정보 앞에서 무엇을 먼저 살피는지 보면,"),
                "TF" to ("판단할 때 중요하게 보는 기준" to "의견이 부딪히고 결정을 내려야 하는 순간에는,"),
                "JP" to ("일정과 선택을 다루는 방식" to "하루의 일정과 예상 밖의 변화를 마주할 때는,")
            ),
            OneStageTestId.ADHD to mapOf(
                "주의 유지" to ("주의 유지" to "읽던 흐름이나 하던 일에 집중해야 하는 순간에는,"),
                "정리·작업기억" to ("정리·작업기억" to "여러 할 일과 준비물을 한꺼번에 챙겨야 할 때는,"),
                "시작·마무리" to ("시작·마무리" to "첫 단추를 끼우고 마지막 매듭을 지어야 할 때는,"),
                "활동 조절" to ("활동 조절" to "몸의 속도와 주변의 리듬을 맞춰야 할 때는,"),
                "즉각 반응·충동 조절" to ("즉각 반응·충동 조절" to "말이나 행동이 먼저 튀어나오려는 순간에는,"),
                "기다림·전환" to ("기다림·전환" to "하던 일을 멈추고 다음 장면으로 넘어가야 할 때는,")
            ),
            OneStageTestId.PSYCHOPATHY to mapOf(
                "자기중심성" to ("자기중심성" to "내 계획과 상대의 사정이 마주치는 순간에는,"),
                "물질·보상 지향" to ("물질·보상 지향" to "눈앞의 보상과 나중에 감당할 몫을 저울질할 때는,"),
                "냉담성" to ("냉담성" to "상대의 표정과 말투에서 마음의 변화를 알아차려야 할 때는,"),
                "충동성" to ("충동성" to "바로 행동하고 싶은 마음과 결과를 생각하는 마음이 맞설 때는,")
            )
        )

        expected.forEach { (test, domains) ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.map { question ->
                question.choices.indices.maxByOrNull { question.choices[it].signal } ?: -1
            }
            val result = OneStageScoring.analyze(test, questions, answers)
            val professionalOpenings = mutableListOf<String>()
            domains.forEach { (domain, expectedPair) ->
                val (heading, scene) = expectedPair
                val section = "${heading}에서는\n$scene"
                assertTrue("${test.name}/$domain: general title and scene mismatch",
                    result.generalText.contains(section))
                assertTrue("${test.name}/$domain: professional section heading missing",
                    result.professionalText.contains("${heading}에서는\n"))
                val professionalSection = result.professionalText
                    .substringAfter("${heading}에서는\n")
                    .substringBefore("\n\n")
                val professionalOpening = professionalSection.substringBefore(". ")
                assertTrue("${test.name}/$domain: professional evidence opening missing",
                    professionalOpening.isNotBlank())
                assertFalse("${test.name}/$domain: repeated generic evidence template",
                    professionalOpening.startsWith("${domain}의 점수화된 자기보고 항목") ||
                        professionalOpening.startsWith("${domain}의 점수화된 선택 항목"))
                professionalOpenings += professionalOpening
                if (test == OneStageTestId.NBTI && domain == "EI") {
                    assertFalse("NBTI/EI: professional opening must not repeat the same preference direction",
                        professionalOpening.contains("더 편안한 쪽은") &&
                            professionalOpening.contains("선호 방향은"))
                }
                assertFalse("${test.name}/$domain: professional report repeats the general scene",
                    result.professionalText.contains(section))
            }
            assertEquals("${test.name}: professional evidence openings should vary by domain",
                domains.size, professionalOpenings.distinct().size)
            val openingLengths = professionalOpenings.map { it.length }
            assertTrue("${test.name}: professional sentence rhythm should include different lengths",
                openingLengths.maxOrNull()!! - openingLengths.minOrNull()!! >= 8)
        }
    }

}
