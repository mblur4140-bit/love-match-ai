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
