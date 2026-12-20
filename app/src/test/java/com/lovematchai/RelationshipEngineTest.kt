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
    fun coreDnaQuestionChoicesMatchTheirDeclaredPoles() {
        assertEquals(
            "내 감정이 복잡하거나 속상할 때, 나는 보통 어떻게 표현하나요?",
            LoveDnaEngine.coreQuestions[0].prompt
        )
        assertEquals(
            "함께 보내는 시간이 많을수록 좋아요.",
            LoveDnaEngine.coreQuestions[3].leftChoice
        )
        assertEquals(
            "각자의 시간도 충분히 존중하고 싶어요.",
            LoveDnaEngine.coreQuestions[3].rightChoice
        )
    }

    @Test
    fun expandedQuestionBankHas384UniquePromptsBalancedAcrossDimensions() {
        val bank = AssessmentQuestionRotation.allQuestions
        assertEquals(384, bank.size)
        assertEquals(bank.size, bank.map { it.id }.distinct().size)
        assertEquals(bank.size, bank.map { it.prompt.trim() }.distinct().size)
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
    fun coreDnaRetakeRefillsFromPreviouslySeenQuestionsAfterFreshPoolExhaustion() {
        val issued = AssessmentQuestionRotation.allQuestions.map { it.id }.toSet()
        val retake = AssessmentQuestionRotation.select(0, issued, kotlin.random.Random(9))
        assertEquals(16, retake.size)
        assertEquals(16, retake.map { it.id }.distinct().size)
        assertTrue(retake.all { it.id in issued })
        LoveDnaEngine.dimensions.forEach { dimension ->
            assertEquals(1, retake.count { it.dimensionId == dimension.id })
        }
    }

    @Test
    fun unansweredLoveDnaDimensionsAreNotPresentedAsBalancedPreferences() {
        val report = LoveDnaEngine.buildReport(0, emptyList())

        assertTrue(report.dimensions.all { it.tendency == "답변 더 필요 · 임시 참고" })
        assertTrue(report.dimensions.all { it.insight.contains("유효한 답변이 아직 충분하지 않아 성향을 판단하기 어려워요") })
        assertTrue(report.dimensions.all { it.possibleNeed.contains("아직 직접 답변이 충분하지 않아") })
        assertTrue(report.dimensions.all { it.conversationTip.contains("질문에 조금 더 답한 뒤") })
        assertTrue(report.dimensions.all { it.facets.all { facet -> facet.isEstimated } })
    }

    @Test
    fun loveDnaComparisonDoesNotInventSimilarityForUnansweredDimensions() {
        val empty = LoveDnaEngine.buildReport(0, emptyList())
        val completeQuestions = LoveDnaEngine.questionsForDepth(2)
        val complete = LoveDnaEngine.buildReport(
            2, completeQuestions.map { LoveAnswer(it.id, 4) }
        )

        val comparison = LoveDnaEngine.compareReports(empty, complete)
        assertTrue(comparison.facets.isEmpty())
        assertEquals(0, comparison.averageSimilarity)
        assertTrue(comparison.summary.contains("아직 비교할 수 없어요"))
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
    }

    @Test
    fun fiveAssessmentsRejectInsufficientOrInvalidEvidenceInsteadOfInventingTypes() {
        val emptyRomantic = RomanticMbtiEngine.score(emptyMap())
        assertEquals("????", emptyRomantic.type)
        assertEquals(0, emptyRomantic.answeredCount)
        assertTrue(RomanticMbtiEngine.topThreeTypes(emptyRomantic).isEmpty())

        val partial = RomanticMbtiEngine.score(mapOf("ei1" to 5, "ei2" to 5, "sn1" to 99))
        assertEquals('?', partial.type[0])
        assertEquals('?', partial.type[1])
        assertEquals(2, partial.answeredCount)
        assertTrue(RomanticMbtiEngine.topThreeTypes(partial).isEmpty())
        val invalidNuance = MbtiNuanceEngine.analyze(mapOf("ei1" to 99))
        assertEquals(0, invalidNuance.axes.first().answeredCount)
        assertEquals("응답 더 필요", invalidNuance.axes.first().pattern)

        val coreQuestions = LoveDnaEngine.questionsForDepth(2)
        val oneCoreAnswer = LoveDnaEngine.buildReport(
            2, listOf(LoveAnswer(coreQuestions.first().id, 5))
        )
        assertEquals("답변 더 필요 · 임시 참고", oneCoreAnswer.dimensions.first().tendency)
        assertTrue(oneCoreAnswer.dimensions.first().insight.contains("충분하지"))
        assertEquals(1, oneCoreAnswer.answeredCount)

        val levelOneQuestions = LoveDnaEngine.questionsForDepth(0)
        val invalidCore = LoveDnaEngine.buildReport(
            0, levelOneQuestions.map { LoveAnswer(it.id, 99) }
        )
        assertEquals(0, invalidCore.answeredCount)
        assertTrue(invalidCore.dimensions.all { it.tendency == "답변 더 필요 · 임시 참고" })

        val validLevelOne = LoveDnaEngine.buildReport(
            0, levelOneQuestions.map { LoveAnswer(it.id, 4) }
        )
        assertTrue(validLevelOne.dimensions.all { it.tendency != "답변 더 필요 · 임시 참고" })
    }

    @Test
    fun allFourRelationshipAssessmentsUseTheSameEvidenceThresholdsAndBalancedAxisCoverage() {
        RelationshipContext.values().forEach { context ->
            val levelOne = RelationshipNbtiQuestionBank.selectFresh(
                context, 0, emptySet(), kotlin.random.Random(100 + context.ordinal)
            )
            assertEquals(16, levelOne.size)
            listOf("EI", "SN", "TF", "JP").forEach { axis ->
                assertEquals(4, levelOne.count { it.axis == axis })
            }
            val converted = levelOne.map {
                MbtiQuestion(it.id, it.axis, it.prompt, "왼쪽", "오른쪽")
            }
            val incomplete = RomanticMbtiEngine.score(mapOf(levelOne.first().id to 5), converted)
            assertEquals("????", incomplete.type)
            assertTrue(RomanticMbtiEngine.topThreeTypes(incomplete).isEmpty())

            val complete = RomanticMbtiEngine.score(levelOne.associate { it.id to 5 }, converted)
            assertEquals(4, complete.axes.size)
            assertTrue(complete.axes.all { it.answeredCount == 4 })
            assertTrue(complete.type.none { it == '?' })
            assertEquals(3, RomanticMbtiEngine.topThreeTypes(complete).size)

            val nuance = MbtiNuanceEngine.analyze(levelOne.associate { it.id to 5 }, converted)
            val report = RelationshipContextInsightEngine.analyze(context, nuance)
            assertEquals(context.label, report.contextTitle)
            assertEquals(4, report.axisInsights.size)
            assertEquals(3, report.weeklyPractice.size)
        }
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
    fun relationshipNbtiRetakeUsesUnseenQuestionsFirstAndThenRefillsWithoutDuplicates() {
        RelationshipContext.values().forEach { context ->
            var seen = emptySet<String>()
            (0..2).forEach { level ->
                val selected = RelationshipNbtiQuestionBank.selectFresh(
                    context, level, seen, kotlin.random.Random(500 + level)
                )
                seen = seen + selected.map { it.id }
            }
            assertEquals(192, seen.size)

            val retake = RelationshipNbtiQuestionBank.selectFresh(
                context, 2, seen, kotlin.random.Random(900)
            )
            assertEquals(128, retake.size)
            assertEquals(128, retake.map { it.id }.distinct().size)
            assertTrue(retake.all { it.id in seen })
            listOf("EI", "SN", "TF", "JP").forEach { axis ->
                assertEquals(32, retake.count { it.axis == axis })
            }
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
            report
        }
        assertEquals(4, contextReports.map { it.weeklyPractice.first() }.distinct().size)
        assertEquals(4, contextReports.map { it.conversationExamples.first() }.distinct().size)
    }

    @Test
    fun relationshipNbtiQuestionPoolsRefillFromPreviouslySeenQuestionsAfterExhaustion() {
        RelationshipContext.values().forEach { context ->
            val allIds = RelationshipNbtiQuestionBank.questionsFor(context).map { it.id }.toSet()
            val retake = RelationshipNbtiQuestionBank.selectFresh(context, 0, allIds, kotlin.random.Random(9))
            assertEquals(16, retake.size)
            assertEquals(16, retake.map { it.id }.distinct().size)
            assertTrue(retake.all { it.id in allIds })
            listOf("EI", "SN", "TF", "JP").forEach { axis ->
                assertEquals(4, retake.count { it.axis == axis })
            }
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
    fun balancedAxisScoresDoNotProduceArbitraryTopThreeTypesInAllFourRelationshipAssessments() {
        RelationshipContext.values().forEach { context ->
            val questions = RelationshipNbtiQuestionBank.questionsFor(context)
                .take(16)
            val balancedAnswers = questions.associate { it.id to 3 }
            val result = RomanticMbtiEngine.score(balancedAnswers, questions)
            assertTrue(result.axes.all { it.answeredCount == 4 && it.rightPercent == 50 })
            assertTrue(RomanticMbtiEngine.topThreeTypes(result).isEmpty())

            val nuance = MbtiNuanceEngine.analyze(balancedAnswers, questions)
            assertTrue(nuance.suggestedType.all { it == '?' })
        }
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
        assertEquals('?', report.suggestedType[0])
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
        assertTrue(report.suggestedType.none { it == '?' })
        assertTrue(report.reflectionPrompt.contains("실제 나"))
    }

    @Test
    fun mbtiNuanceMarksInsufficientAnswersAsProvisional() {
        val report = MbtiNuanceEngine.analyze(mapOf("ei1" to 5))
        assertEquals("응답 더 필요", report.axes.first().pattern)
        assertEquals("????", report.suggestedType)
        assertTrue(report.typeHeading.contains("응답 더 필요"))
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
        assertEquals("응답 범위가 충분한 편", romantic.confidenceLabel)
        assertTrue(romantic.areasToDiscuss.isNotEmpty())
        assertTrue(romantic.interpretationNote.contains("관계 성공 가능성"))
        assertTrue(workplace.context == RelationshipContext.WORKPLACE)
    }

    @Test
    fun contextCompatibilityMarksPartialResultsAsProvisional() {
        val first = LoveDnaEngine.buildReport(0, LoveDnaEngine.questionsForDepth(0).map { LoveAnswer(it.id, 2) })
        val second = LoveDnaEngine.buildReport(0, LoveDnaEngine.questionsForDepth(0).map { LoveAnswer(it.id, 4) })

        val report = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.FRIENDSHIP)

        assertTrue(report.observedCoveragePercent < 35)
        assertTrue(report.confidenceLabel.contains("초기 참고"))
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
        val retake = AssessmentQuestionRotation.select(2, seen, kotlin.random.Random(704))
        assertEquals(128, retake.size)
        assertEquals(128, retake.map { it.id }.distinct().size)
        assertTrue(retake.all { it.id in seen })
        LoveDnaEngine.dimensions.forEach { dimension ->
            assertEquals(8, retake.count { it.dimensionId == dimension.id })
            assertEquals((0 until 8).toSet(), retake.filter {
                it.dimensionId == dimension.id
            }.map { it.facetIndex }.toSet())
        }
    }

    @Test
    fun relationshipNbtiQuestionPoolsSupportRepeatedLevelRunsAfterFreshPoolExhaustion() {
        RelationshipContext.values().forEach { context ->
            val pool = RelationshipNbtiQuestionBank.questionsFor(context)
            var seen = emptySet<String>()
            repeat(4) { runIndex ->
                val selected = RelationshipNbtiQuestionBank.selectFresh(
                    context, 1, seen, kotlin.random.Random(800 + runIndex)
                )
                assertEquals(48, selected.size)
                assertEquals(48, selected.map { it.id }.distinct().size)
                if (runIndex < 4) {
                    assertTrue(seen.intersect(selected.map { it.id }.toSet()).isEmpty())
                }
                listOf("EI", "SN", "TF", "JP").forEach { axis ->
                    assertEquals(12, selected.count { it.axis == axis })
                }
                seen = seen + selected.map { it.id }
            }
            assertEquals(192, seen.size)
            assertEquals(192, pool.size)
            val retake = RelationshipNbtiQuestionBank.selectFresh(context, 1, seen, kotlin.random.Random(804))
            assertEquals(48, retake.size)
            assertEquals(48, retake.map { it.id }.distinct().size)
            assertTrue(retake.all { it.id in seen })
        }
    }

}
