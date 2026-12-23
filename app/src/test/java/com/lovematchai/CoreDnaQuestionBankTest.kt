package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreDnaQuestionBankTest {

    @Test
    fun universalQuestionPoolHasBalancedCoverage() {
        val questions = CoreDnaQuestionBank.allQuestions
        assertEquals(384, questions.size)
        assertEquals(384, questions.map { it.id }.distinct().size)
        LoveDnaEngine.dimensions.forEach { dimension ->
            val related = questions.filter { it.dimensionId == dimension.id }
            assertEquals(24, related.size)
            assertEquals((0..7).toSet(), related.map { it.facetIndex }.toSet())
            related.forEach { facet ->
                assertEquals(3, related.count { it.facetIndex == facet.facetIndex })
            }
        }
    }

    @Test
    fun eachDimensionIsSampledAcrossEverydayWorkAndSocialContexts() {
        CoreDnaQuestionBank.allQuestions.groupBy { it.dimensionId }.values.forEach { related ->
            assertEquals(3, related.map { it.context.substringBefore(" 자신이") }.distinct().size)
        }
    }

    @Test
    fun coreQuestionPoolAvoidsRomanceSpecificWording() {
        val romanceSpecificTerms = listOf("연인", "데이트", "기념일", "사랑받", "애정 표현", "커플")
        val matches = CoreDnaQuestionBank.allQuestions.filter { question ->
            romanceSpecificTerms.any { term -> question.prompt.contains(term) || question.context.contains(term) }
        }
        assertTrue("CORE DNA should use universal, non-romantic prompts.", matches.isEmpty())
    }


    @Test
    fun emotionQuestionsProvideFiveDistinctEvidenceTaggedChoices() {
        val emotionQuestions = CoreDnaQuestionBank.allQuestions.filter { it.dimensionId == "emotion" }
        assertEquals(24, emotionQuestions.size)
        emotionQuestions.forEach { question ->
            assertEquals(5, question.answerOptions.size)
            assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
            assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
            assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
        }
    }

    @Test
    fun conflictQuestionsProvideFiveDistinctEvidenceTaggedChoices() {
        val conflictQuestions = CoreDnaQuestionBank.allQuestions.filter { it.dimensionId == "conflict" }
        assertEquals(24, conflictQuestions.size)
        conflictQuestions.forEach { question ->
            assertEquals(5, question.answerOptions.size)
            assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
            assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
            assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
        }
    }

    @Test
    fun affectionAndIndependenceQuestionsProvideFiveEvidenceTaggedChoices() {
        listOf("affection", "independence").forEach { dimensionId ->
            val related = CoreDnaQuestionBank.allQuestions.filter { it.dimensionId == dimensionId }
            assertEquals(24, related.size)
            related.forEach { question ->
                assertEquals(5, question.answerOptions.size)
                assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
                assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
                assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
                assertTrue(question.answerOptions.all { it.scoreValue in 1..5 })
            }
        }
    }

    @Test
    fun communicationAndTrustQuestionsProvideFiveEvidenceTaggedChoices() {
        listOf("communication", "trust").forEach { dimensionId ->
            val related = CoreDnaQuestionBank.allQuestions.filter { it.dimensionId == dimensionId }
            assertEquals(24, related.size)
            related.forEach { question ->
                assertEquals(5, question.answerOptions.size)
                assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
                assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
                assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
                assertTrue(question.answerOptions.all { it.scoreValue in 1..5 })
            }
        }
    }

    @Test
    fun noveltyAndDecisionQuestionsProvideFiveEvidenceTaggedChoices() {
        listOf("romance", "decision").forEach { dimensionId ->
            val related = CoreDnaQuestionBank.allQuestions.filter { it.dimensionId == dimensionId }
            assertEquals(24, related.size)
            related.forEach { question ->
                assertEquals(5, question.answerOptions.size)
                assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
                assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
                assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
                assertTrue(question.answerOptions.all { it.scoreValue in 1..5 })
            }
        }
    }

    @Test
    fun futureAndSocialQuestionsProvideFiveEvidenceTaggedChoices() {
        listOf("future", "social").forEach { dimensionId ->
            val related = CoreDnaQuestionBank.allQuestions.filter { it.dimensionId == dimensionId }
            assertEquals(24, related.size)
            related.forEach { question ->
                assertEquals(5, question.answerOptions.size)
                assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
                assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
                assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
                assertTrue(question.answerOptions.all { it.scoreValue in 1..5 })
            }
        }
    }

    @Test
    fun careAndStressQuestionsProvideFiveEvidenceTaggedChoices() {
        listOf("care", "stress").forEach { dimensionId ->
            val related = CoreDnaQuestionBank.allQuestions.filter { it.dimensionId == dimensionId }
            assertEquals(24, related.size)
            related.forEach { question ->
                assertEquals(5, question.answerOptions.size)
                assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
                assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
                assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
                assertTrue(question.answerOptions.all { it.scoreValue in 1..5 })
            }
        }
    }

    @Test
    fun fiveChoiceCanCarryIndependentScoringValueWithoutChangingSelectedText() {
        val original = CoreDnaQuestionBank.allQuestions.first {
            it.dimensionId == "emotion" && it.facetIndex == 0
        }
        val remapped = original.copy(
            answerOptions = original.answerOptions.map { option ->
                if (option.value == 5) option.copy(scoreValue = 1) else option
            }
        )
        val report = LoveDnaEngine.buildReport(
            depth = 0,
            answers = listOf(LoveAnswer(remapped.id, 5)),
            selectedQuestions = listOf(remapped)
        )
        val emotion = report.dimensions.first { it.dimension.id == "emotion" }
        assertEquals(0, emotion.rightPercent)
        assertEquals(1, report.responses.single().scoredValue)
        assertTrue(report.responses.single().selectedChoice.contains("감정의 원인"))
    }

    @Test
    fun everyCoreDnaQuestionHasFiveDistinctEvidenceTaggedAnswers() {
        val questions = CoreDnaQuestionBank.allQuestions
        assertEquals(384, questions.size)
        questions.forEach { question ->
            assertEquals("Missing five choices for ${question.id}", 5, question.answerOptions.size)
            assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
            assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
            assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
            assertTrue(question.answerOptions.all { it.scoreValue in 1..5 })
        }
    }

    @Test
    fun contextProfilesKeepDailyWorkAndSocialResponsesSeparate() {
        val questions = CoreDnaQuestionBank.allQuestions.filter {
            it.dimensionId == "emotion" && it.facetIndex == 0
        }
        assertEquals(3, questions.map { it.contextKey }.distinct().size)
        val answers = questions.mapIndexed { index, question ->
            LoveAnswer(question.id, index * 2 + 1)
        }
        val report = LoveDnaEngine.buildReport(depth = 0, answers = answers, selectedQuestions = questions)

        assertEquals(3, report.contextProfiles.size)
        assertEquals(setOf(0, 50, 100), report.contextProfiles.map {
            it.dimensions.single { dimension -> dimension.dimensionId == "emotion" }.rightPercent
        }.toSet())
        assertEquals(50, report.dimensions.first { it.dimension.id == "emotion" }.rightPercent)
        assertEquals(3, report.contextProfiles.sumOf { it.answeredCount })
    }
    @Test
    fun integratedQuestionPoolHasBalancedNbtiAxisCoverage() {
        val questions = CoreDnaQuestionBank.allQuestions
        assertEquals(384, questions.size)
        CoreDnaNbtiIntegration.axisCodes.forEach { axis ->
            val related = questions.filter { it.nbtiAxis == axis }
            assertEquals(96, related.size)
            related.forEach { question ->
                assertTrue(question.answerOptions.all { it.nbtiScoreValue in 1..5 })
            }
        }
    }

    @Test
    fun coreAssessmentProducesFourAxisNbtiFromTheSameAnswers() {
        val selected = AssessmentQuestionRotation.select(0, emptySet())
        assertEquals(16, selected.size)
        assertEquals(setOf(4), selected.groupBy { it.nbtiAxis }.values.map { it.size }.toSet())

        val answers = selected.map { LoveAnswer(it.id, 5) }
        val report = LoveDnaEngine.buildReport(0, answers, selected)
        val nbti = report.nbtiResult ?: error("CORE DNA must include its integrated NBTI result")

        assertEquals(16, nbti.answeredCount)
        assertEquals(4, nbti.axes.size)
        assertEquals(setOf("EI", "SN", "TF", "JP"), nbti.responses.map { it.axis }.toSet())
        assertEquals(3, RomanticMbtiEngine.topThreeTypes(nbti).size)
    }

    @Test
    fun nbtiScoringMetadataDoesNotReplaceCoreDnaDimensionScores() {
        val original = CoreDnaQuestionBank.allQuestions.first { it.dimensionId == "social" }
        val altered = original.copy(
            answerOptions = original.answerOptions.map { it.copy(nbtiScoreValue = 6 - it.nbtiScoreValue) }
        )
        val answer = listOf(LoveAnswer(original.id, 5))
        val before = LoveDnaEngine.buildReport(0, answer, listOf(original))
        val after = LoveDnaEngine.buildReport(0, answer, listOf(altered))

        assertEquals(
            before.dimensions.first { it.dimension.id == "social" }.rightPercent,
            after.dimensions.first { it.dimension.id == "social" }.rightPercent
        )
        assertTrue(before.nbtiResult!!.axes.first { it.axis == "에너지 방향" }.rightPercent !=
            after.nbtiResult!!.axes.first { it.axis == "에너지 방향" }.rightPercent)
    }

    @Test
    fun eachAssessmentDepthCanSelectFreshBalancedQuestions() {
        val levelOne = AssessmentQuestionRotation.select(0, emptySet())
        val levelTwo = AssessmentQuestionRotation.select(1, levelOne.map { it.id }.toSet())
        val levelThree = AssessmentQuestionRotation.select(2, (levelOne + levelTwo).map { it.id }.toSet())

        assertEquals(16, levelOne.size)
        assertEquals(48, levelTwo.size)
        assertEquals(128, levelThree.size)
        assertEquals(192, (levelOne + levelTwo + levelThree).map { it.id }.distinct().size)
        assertFalse((levelOne + levelTwo).any { a -> levelThree.any { it.id == a.id } })
    }
}
