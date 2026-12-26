package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelationshipEngineTest {
    @Test
    fun assessmentDepthsProvideExpectedQuestionCounts() {
        assertEquals(16, LoveDnaEngine.questionsForDepth(0).size)
        assertEquals(48, LoveDnaEngine.questionsForDepth(1).size)
        assertEquals(128, LoveDnaEngine.questionsForDepth(2).size)
    }

    @Test
    fun expandedQuestionBankHas384UniquePromptsBalancedAcrossDimensions() {
        val bank = AssessmentQuestionRotation.allQuestions
        assertEquals(384, bank.size)
        assertEquals(bank.size, bank.map { it.id }.distinct().size)
        // Prompts intentionally repeat across three life contexts; the full scenario is unique.
        assertEquals(bank.size, bank.map { it.prompt.trim() to it.context.trim() }.distinct().size)
        LoveDnaEngine.dimensions.forEach { dimension ->
            val dimensionQuestions = bank.filter { it.dimensionId == dimension.id }
            assertEquals(8, dimensionQuestions.map { it.prompt.trim() }.distinct().size)
            dimensionQuestions.groupBy { it.prompt.trim() }.values.forEach { variants ->
                assertEquals(3, variants.map { it.context.trim() }.distinct().size)
            }
        }
        LoveDnaEngine.dimensions.forEach { dimension ->
            assertEquals(24, bank.count { it.dimensionId == dimension.id })
            (0 until 8).forEach { facet ->
                assertEquals(3, bank.count { it.dimensionId == dimension.id && it.facetIndex == facet })
            }
        }
    }

    @Test
    fun repeatedDeepAssessmentsNeverReusePreviouslyIssuedQuestions() {
        val first = AssessmentQuestionRotation.select(2, emptySet(), kotlin.random.Random(41))
        val second = AssessmentQuestionRotation.select(2, first.map { it.id }.toSet(), kotlin.random.Random(42))

        assertEquals(128, first.size)
        assertEquals(128, second.size)
        assertTrue(first.map { it.id }.toSet().intersect(second.map { it.id }.toSet()).isEmpty())
        LoveDnaEngine.dimensions.forEach { dimension ->
            assertEquals(8, first.count { it.dimensionId == dimension.id })
            assertEquals(8, second.count { it.dimensionId == dimension.id })
            assertEquals((0 until 8).toSet(), first.filter { it.dimensionId == dimension.id }.map { it.facetIndex }.toSet())
            assertEquals((0 until 8).toSet(), second.filter { it.dimensionId == dimension.id }.map { it.facetIndex }.toSet())
        }
    }

    @Test
    fun assessmentLevelsSelectBalancedFreshQuestionsAndScoreSelectedSet() {
        val levelOne = AssessmentQuestionRotation.select(0, emptySet(), kotlin.random.Random(1))
        val levelTwo = AssessmentQuestionRotation.select(1, levelOne.map { it.id }.toSet(), kotlin.random.Random(2))
        val levelThree = AssessmentQuestionRotation.select(
            2, (levelOne + levelTwo).map { it.id }.toSet(), kotlin.random.Random(3)
        )
        val allIssued = (levelOne + levelTwo + levelThree).map { it.id }

        assertEquals(16, levelOne.size)
        assertEquals(48, levelTwo.size)
        assertEquals(128, levelThree.size)
        assertEquals(allIssued.size, allIssued.distinct().size)
        val report = LoveDnaEngine.buildReport(
            2, levelThree.map { LoveAnswer(it.id, 4) }, levelThree
        )
        assertEquals(128, report.answeredCount)
        assertEquals(128, report.totalCount)
    }

    @Test
    fun questionPoolExhaustionDoesNotSilentlyRepeatOldQuestions() {
        val issued = AssessmentQuestionRotation.allQuestions.map { it.id }.toSet()
        val result = runCatching {
            AssessmentQuestionRotation.select(0, issued, kotlin.random.Random(9))
        }
        assertTrue(result.isFailure)
    }

    @Test
    fun completedReportsCompareAll128Facets() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })
        val comparison = LoveDnaEngine.compareReports(first, second)

        assertEquals(128, comparison.facets.size)
        assertEquals(8, comparison.strongestHarmony.size)
        assertEquals(8, comparison.biggestDifferences.size)
        assertTrue(comparison.facets.all { it.similarityPercent in 0..100 })
    }

    @Test
    fun relationshipCoachUsesBothReportsAndCreatesWeeklyPractices() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })
        val plan = RelationshipCoachEngine.create(first, second)

        assertFalse(plan.focusTitle.isBlank())
        assertFalse(plan.sharedUnderstanding.isBlank())
        assertEquals(3, plan.weeklyPractice.size)
        assertTrue(plan.firstLetter.contains("당신"))
        assertTrue(plan.secondLetter.contains("당신"))
        assertTrue(plan.sharedUnderstanding.contains("직접 비교 가능한"))
        assertTrue(plan.nextConversation.contains("직접 응답 차이가 확인됐어"))
        assertFalse(plan.sharedUnderstanding.contains("$" + "{"))
        assertFalse(plan.nextConversation.contains("$" + "{"))
        assertTrue(plan.firstLetter.contains("차분히 정리하는 편"))
        assertTrue(plan.secondLetter.contains("감정을 적극 표현하는 편"))
    }

    @Test
    fun relationshipCoachDoesNotPromoteTwoAnswersPerDimensionToPersonalizedComparison() {
        val selectedQuestions = LoveDnaEngine.questionsForDepth(2)
            .groupBy { it.dimensionId }
            .flatMap { (dimensionId, questions) ->
                questions.take(if (dimensionId == "emotion" || dimensionId == "conflict") 2 else 3)
            }
        val firstAnswers = selectedQuestions.map { question ->
            LoveAnswer(question.id, if (question.dimensionId == "emotion" || question.dimensionId == "conflict") 1 else 3)
        }
        val secondAnswers = selectedQuestions.map { question ->
            LoveAnswer(question.id, if (question.dimensionId == "emotion" || question.dimensionId == "conflict") 5 else 3)
        }
        val first = LoveDnaEngine.buildReport(2, firstAnswers, selectedQuestions)
        val second = LoveDnaEngine.buildReport(2, secondAnswers, selectedQuestions)
        val plan = RelationshipCoachEngine.create(first, second)
        val sparseTitles = setOf(
            first.dimensions.first { it.dimension.id == "emotion" }.dimension.title,
            first.dimensions.first { it.dimension.id == "conflict" }.dimension.title
        )

        assertEquals(2, first.responses.count { it.dimensionId == "emotion" })
        assertEquals(2, second.responses.count { it.dimensionId == "conflict" })
        assertFalse(sparseTitles.contains(plan.focusTitle))
        assertFalse(sparseTitles.any { plan.firstLetter.contains(it) })
        assertFalse(sparseTitles.any { plan.secondLetter.contains(it) })
        assertTrue(plan.sharedUnderstanding.contains("비슷하게 나타났어요"))
    }

    @Test
    fun relationshipCoachDoesNotInferDifferencesFromSparseEstimatedFacets() {
        val sparseQuestions = LoveDnaEngine.questionsForDepth(2)
            .groupBy { it.dimensionId }
            .values.mapNotNull { it.firstOrNull() }
        val first = LoveDnaEngine.buildReport(
            2, sparseQuestions.map { LoveAnswer(it.id, 2) }, sparseQuestions
        )
        val second = LoveDnaEngine.buildReport(
            2, sparseQuestions.map { LoveAnswer(it.id, 4) }, sparseQuestions
        )

        val plan = RelationshipCoachEngine.create(first, second)

        assertEquals("서로의 표현 방식", plan.focusTitle)
        assertTrue(plan.sharedUnderstanding.contains("답변을 더 모으면"))
        assertFalse(plan.sharedUnderstanding.contains("차이가 상대적으로 크게"))
        assertTrue(plan.nextConversation.contains("관계 방식이 무엇인지"))
        assertFalse(plan.nextConversation.contains("직접 응답 차이가 확인됐어"))
        assertTrue(plan.firstRequest.contains("내가 편안하게 느끼는 방식"))
        assertTrue(plan.secondRequest.contains("네가 편안하게 느끼는 방식"))
    }

    @Test
    fun relationshipCoachDescribesSimilarResponsesWithoutInventingDifferences() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val same = LoveDnaEngine.buildReport(
            2, questions.map { LoveAnswer(it.id, 3) }, questions
        )

        val plan = RelationshipCoachEngine.create(same, same)

        assertTrue(plan.sharedUnderstanding.contains("비슷하게 나타났어요"))
        assertFalse(plan.sharedUnderstanding.contains("차이가 비교적 크게 나타났어요"))
        assertTrue(plan.nextConversation.contains("비슷하게 나타났어"))
        assertFalse(plan.nextConversation.contains("직접 응답 차이가 확인됐어"))
        assertTrue(plan.firstLetter.contains("두 방향을 상황에 따라 조절하는 선택"))
        assertTrue(plan.secondLetter.contains("두 방향을 상황에 따라 조절하는 선택"))
    }

    @Test
    fun relationshipAnswerTextsAreTailoredToEachRelationshipContext() {
        val contexts = listOf(
            RelationshipContext.ROMANTIC,
            RelationshipContext.FRIENDSHIP,
            RelationshipContext.WORKPLACE,
            RelationshipContext.FAMILY
        )
        listOf("EI", "SN", "TF", "JP").forEach { axis ->
            val choicesByContext = contexts.map { context ->
                RelationshipNbtiQuestionBank.questionsFor(context)
                    .first { it.axis == axis }.answerOptions
            }
            choicesByContext.forEach { choices ->
                assertEquals(5, choices.size)
                assertEquals((1..5).toSet(), choices.map { it.value }.toSet())
                assertTrue(choices.all { it.evidenceTags.isNotEmpty() })
            }
            assertEquals(
                4,
                choicesByContext.map { choices -> choices.joinToString("|") { it.text } }.distinct().size
            )
            assertEquals(
                (1..5).toList(),
                choicesByContext.first().map { it.scoreValue }
            )
        }
    }

    @Test
    fun relationshipNbtiAnswersPreserveSelectedTextAndEvidenceTags() {
        val original = RelationshipNbtiQuestionBank.questionsFor(RelationshipContext.FRIENDSHIP)
            .first { it.axis == "EI" }
        val remapped = original.copy(
            answerOptions = original.answerOptions.map { option ->
                if (option.value == 5) option.copy(scoreValue = 1) else option
            }
        )
        val result = RomanticMbtiEngine.score(mapOf(remapped.id to 5), listOf(remapped))
        val response = result.responses.single()
        assertEquals(remapped.answerOptions.first { it.value == 5 }.text, response.selectedChoice)
        assertEquals(1, response.scoredValue)
        assertTrue(response.evidenceTags.isNotEmpty())
        assertEquals(0, result.axes.first { it.axis == "에너지 방향" }.rightPercent)
    }

    @Test
    fun romanticMbtiQuestionnaireAndScoringAreStable() {
        assertEquals(20, RomanticMbtiEngine.questions.size)
        val answers = RomanticMbtiEngine.questions.associate { it.id to 5 }
        val result = RomanticMbtiEngine.score(answers)
        assertEquals("ENFP", result.type)
        assertEquals(20, result.answeredCount)
    }

    @Test
    fun everyRelationshipNbtiHas192UniqueBalancedQuestionsForThreeLevels() {
        val all = RelationshipNbtiQuestionBank.allQuestions.values.flatten()
        assertEquals(768, all.size)
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertEquals(all.size, all.map { it.prompt.trim() }.distinct().size)
        all.forEach { question ->
            assertEquals(5, question.answerOptions.size)
            assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
            assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
        }
        RelationshipContext.values().forEach { context ->
            val questions = RelationshipNbtiQuestionBank.questionsFor(context)
            assertEquals(192, questions.size)
            listOf("EI", "SN", "TF", "JP").forEach { axis ->
                val axisQuestions = questions.filter { it.axis == axis }
                assertEquals(48, axisQuestions.size)
                val scenarioItems = axisQuestions.filter { "_scenario_" in it.id }
                assertEquals(28, scenarioItems.size)
                assertEquals(28, scenarioItems.map { it.prompt.substringBefore(" — ") }.distinct().size)
                assertTrue(scenarioItems.all { it.prompt.contains(" — ") })
            }
            assertEquals(16, RelationshipNbtiQuestionBank.selectFresh(context, 0, emptySet()).size)
            assertEquals(48, RelationshipNbtiQuestionBank.selectFresh(context, 1, emptySet()).size)
            assertEquals(128, RelationshipNbtiQuestionBank.selectFresh(context, 2, emptySet()).size)
        }
    }

    @Test
    fun relationshipNbtiLevelsNeverRepeatQuestionsAcrossStages() {
        RelationshipContext.values().forEach { context ->
            var seen = emptySet<String>()
            val levels = (0..2).map { level ->
                val selected = RelationshipNbtiQuestionBank.selectFresh(context, level, seen, kotlin.random.Random(200 + level))
                assertEquals(RelationshipNbtiQuestionBank.questionsForLevel(level), selected.size)
                listOf("EI", "SN", "TF", "JP").forEach { axis ->
                    assertEquals(selected.size / 4, selected.count { it.axis == axis })
                }
                assertTrue(seen.intersect(selected.map { it.id }.toSet()).isEmpty())
                seen = seen + selected.map { it.id }
                selected
            }
            assertEquals(192, seen.size)
            val deep = levels.last()
            val answers = deep.associate { it.id to 5 }
            val result = RomanticMbtiEngine.score(answers, deep)
            assertEquals(128, result.answeredCount)
            val nuance = MbtiNuanceEngine.analyze(answers, deep)
            assertTrue(nuance.axes.all { it.answeredCount == 32 })
        }
    }

    @Test
    fun relationshipNbtiInsightsAreTailoredToAllFourContexts() {
        val contextReports = RelationshipContext.values().map { context ->
            val selected = RelationshipNbtiQuestionBank.selectFresh(
                context, 0, emptySet(), kotlin.random.Random(101)
            )
            val answers = selected.associate { it.id to 4 }
            val nuance = MbtiNuanceEngine.analyze(answers, selected)
            val report = RelationshipContextInsightEngine.analyze(context, nuance)
            assertEquals(context.label, report.contextTitle)
            assertEquals(4, report.axisInsights.size)
            assertEquals(3, report.weeklyPractice.size)
            assertTrue(report.axisInsights.all { it.tendency.isNotBlank() && it.watchPoint.isNotBlank() })
            assertTrue(report.conversationExamples.isNotEmpty())
            assertFalse(report.overview.contains("관찰된 축"))
            assertFalse(report.overview.contains("반응이 관찰됐습니다."))
            assertTrue(report.overview.contains("선택 방향이 확인된 축"))
            assertTrue(report.overview.contains("선택 패턴은"))
            assertTrue(nuance.knowledgeCards.isNotEmpty())
            assertTrue(nuance.knowledgeCards.all { it.relevance.contains("응답에서 확인된 선호") })
            assertFalse(nuance.knowledgeCards.any { it.relevance.contains("관찰된 선호") })
            report
        }
        assertEquals(4, contextReports.map { it.weeklyPractice.first() }.distinct().size)
        assertEquals(4, contextReports.map { it.conversationExamples.first() }.distinct().size)
    }

    @Test
    fun relationshipNbtiQuestionPoolsNeverRepeatAfterExhaustion() {
        RelationshipContext.values().forEach { context ->
            val allIds = RelationshipNbtiQuestionBank.questionsFor(context).map { it.id }.toSet()
            assertTrue(runCatching {
                RelationshipNbtiQuestionBank.selectFresh(context, 0, allIds, kotlin.random.Random(9))
            }.isFailure)
        }
    }

    @Test
    fun mbtiResultRanksThreeClosestTypesFromObservedAxisScores() {
        val answers = RomanticMbtiEngine.questions.associate { it.id to 5 }
        val result = RomanticMbtiEngine.score(answers)
        val topThree = RomanticMbtiEngine.topThreeTypes(result)
        assertEquals(3, topThree.size)
        assertEquals("ENFP", topThree.first().type)
        assertTrue(topThree.zipWithNext().all { (a, b) -> a.similarityPercent >= b.similarityPercent })
        assertTrue(topThree.all { it.similarityPercent in 0..100 })
    }

    @Test
    fun relationshipReportIncludesAnswerSpecificFacetClues() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val answers = questions.mapIndexed { index, question -> LoveAnswer(question.id, if (index % 3 == 0) 5 else 4) }
        val report = LoveDnaEngine.buildReport(2, answers)
        assertTrue(report.dimensions.any { it.insight.contains("이번 답변에서 특히") })
        assertTrue(report.dimensions.all { it.facets.count { facet -> !facet.isEstimated } == 8 })
    }

    @Test
    fun compatibilityRejectsInvalidMbtiCodes() {
        val result = runCatching { RomanticMbtiEngine.analyzeCompatibility("XXXX", "ENFP") }
        assertTrue(result.isFailure)
    }

    @Test
    fun mbtiNuanceExplainsMixedAnswersWithoutFixingIdentity() {
        val answers = RomanticMbtiEngine.questions.associate { it.id to 4 }.toMutableMap()
        answers["ei1"] = 5
        answers["ei2"] = 5
        answers["ei3"] = 1
        answers["ei4"] = 1
        answers["ei5"] = 4

        val report = MbtiNuanceEngine.analyze(answers)
        val energyAxis = report.axes.first()

        assertEquals("상황에 따라 달라짐", energyAxis.pattern)
        assertTrue(energyAxis.explanation.contains("상황"))
        assertTrue(report.typeHeading.contains("이번 응답"))
        assertTrue(report.overallExplanation.contains("유연함") || report.overallExplanation.contains("출발점"))
    }

    @Test
    fun mbtiNuanceSeparatesConsistentPreferenceFromIdentity() {
        val answers = RomanticMbtiEngine.questions.associate { it.id to 4 }
        val report = MbtiNuanceEngine.analyze(answers)

        assertTrue(report.axes.all { it.pattern == "비교적 일관된 경향" })
        assertTrue(report.axes.all { it.directionalConsistencyPercent == 100 })
        assertTrue(report.reflectionPrompt.contains("실제 나"))
    }

    @Test
    fun mbtiNuanceMarksInsufficientAnswersAsProvisional() {
        val report = MbtiNuanceEngine.analyze(mapOf("ei1" to 5))
        assertEquals("응답 더 필요", report.axes.first().pattern)
        assertTrue(report.overallExplanation.contains("임시 참고값"))
    }

    @Test
    fun offlineKnowledgeCardsIncludeReferencesAndAreDeterministic() {
        val answers = RomanticMbtiEngine.questions.associate { it.id to 4 }
        val report = MbtiNuanceEngine.analyze(answers)
        val cards = report.knowledgeCards

        assertTrue(cards.isNotEmpty())
        assertTrue(cards.size <= 8)
        assertTrue(cards.all { it.title.isNotBlank() && it.explanation.isNotBlank() && it.practice.isNotBlank() })
        assertTrue(cards.all { it.sourceNotes.isNotEmpty() })
        assertEquals(cards.map { it.title }, RelationshipKnowledgeLibrary.select(report.axes).map { it.title })
    }

    @Test
    fun contextCompatibilityUsesAllDimensionsAndExplainsItsMeaning() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })

        val romantic = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.ROMANTIC)
        val workplace = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.WORKPLACE)

        assertEquals(16, romantic.dimensions.size)
        assertEquals(0, romantic.alignmentIndex)
        assertEquals(100, romantic.observedCoveragePercent)
        assertTrue(romantic.confidenceLabel.contains("넓은 응답 범위"))
        assertTrue(romantic.confidenceLabel.contains("직접 비교 가능한 영역"))
        assertTrue(romantic.areasToDiscuss.isNotEmpty())
        assertTrue(romantic.interpretationNote.contains("관계 성공 가능성"))
        assertTrue(workplace.context == RelationshipContext.WORKPLACE)
    }

    @Test
    fun contextCompatibilityExcludesDimensionsWithOnlyTwoDirectAnswersWhenCoverageIsBroad() {
        val selectedQuestions = LoveDnaEngine.questionsForDepth(2)
            .groupBy { it.dimensionId }
            .flatMap { (dimensionId, questions) ->
                questions.take(if (dimensionId == "emotion" || dimensionId == "conflict") 2 else 3)
            }
        val first = LoveDnaEngine.buildReport(
            2,
            selectedQuestions.map { question ->
                LoveAnswer(question.id, if (question.dimensionId == "emotion" || question.dimensionId == "conflict") 1 else 3)
            },
            selectedQuestions
        )
        val second = LoveDnaEngine.buildReport(
            2,
            selectedQuestions.map { question ->
                LoveAnswer(question.id, if (question.dimensionId == "emotion" || question.dimensionId == "conflict") 5 else 3)
            },
            selectedQuestions
        )
        val report = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.ROMANTIC)
        val sparseTitles = setOf(
            first.dimensions.first { it.dimension.id == "emotion" }.dimension.title,
            first.dimensions.first { it.dimension.id == "conflict" }.dimension.title
        )

        assertTrue(report.observedCoveragePercent >= 35)
        assertFalse(sparseTitles.any { title -> report.strongestAlignment.any { it.title == title } })
        assertFalse(sparseTitles.any { title -> report.areasToDiscuss.any { it.title == title } })
        assertEquals(100, report.alignmentIndex)
    }

    @Test
    fun contextCompatibilityMarksPartialResultsAsProvisional() {
        val first = LoveDnaEngine.buildReport(0, LoveDnaEngine.questionsForDepth(0).map { LoveAnswer(it.id, 2) })
        val second = LoveDnaEngine.buildReport(0, LoveDnaEngine.questionsForDepth(0).map { LoveAnswer(it.id, 4) })

        val report = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.FRIENDSHIP)

        assertTrue(report.observedCoveragePercent < 35)
        assertTrue(report.confidenceLabel.contains("종합 지수 미산출"))
        assertTrue(report.alignmentIndex in 0..100)
    }

    @Test
    fun loveDnaPoolSupportsThreeCompleteDeepRunsWithoutAnyReuse() {
        var seen = emptySet<String>()
        repeat(3) { runIndex ->
            val selected = AssessmentQuestionRotation.select(
                2, seen, kotlin.random.Random(700 + runIndex)
            )
            assertEquals(128, selected.size)
            assertTrue(seen.intersect(selected.map { it.id }.toSet()).isEmpty())
            LoveDnaEngine.dimensions.forEach { dimension ->
                assertEquals(8, selected.count { it.dimensionId == dimension.id })
                assertEquals((0 until 8).toSet(), selected.filter {
                    it.dimensionId == dimension.id
                }.map { it.facetIndex }.toSet())
            }
            seen = seen + selected.map { it.id }
        }
        assertEquals(384, seen.size)
        assertTrue(runCatching {
            AssessmentQuestionRotation.select(0, seen, kotlin.random.Random(704))
        }.isFailure)
    }

    @Test
    fun relationshipNbtiQuestionPoolsSupportThreeFullLevelProgressionsPerContext() {
        RelationshipContext.values().forEach { context ->
            val pool = RelationshipNbtiQuestionBank.questionsFor(context)
            var seen = emptySet<String>()
            repeat(4) { runIndex ->
                val selected = RelationshipNbtiQuestionBank.selectFresh(
                    context, 1, seen, kotlin.random.Random(800 + runIndex)
                )
                assertEquals(48, selected.size)
                assertTrue(seen.intersect(selected.map { it.id }.toSet()).isEmpty())
                listOf("EI", "SN", "TF", "JP").forEach { axis ->
                    assertEquals(12, selected.count { it.axis == axis })
                }
                seen = seen + selected.map { it.id }
            }
            assertEquals(192, seen.size)
            assertEquals(192, pool.size)
            assertTrue(runCatching {
                RelationshipNbtiQuestionBank.selectFresh(context, 1, seen, kotlin.random.Random(804))
            }.isFailure)
        }
    }

}
