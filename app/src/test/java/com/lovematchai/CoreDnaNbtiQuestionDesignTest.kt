package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreDnaNbtiQuestionDesignTest {

    @Test
    fun draftBankContainsTheFixed192QuestionStructure() {
        val bank = CoreDnaNbtiQuestionDesign
        assertEquals(192, bank.allDrafts.size)
        assertEquals(16, bank.baseDrafts.size)
        assertEquals(48, bank.relationshipDrafts.size)
        assertEquals(128, bank.deepDrafts.size)
        assertEquals(192, bank.allDrafts.map { it.id }.distinct().size)
    }

    @Test
    fun everyDeepDimensionHasEightQuestions() {
        val expected = setOf(
            "emotion", "conflict", "affection", "independence",
            "communication", "trust", "romance", "decision",
            "future", "social", "care", "stress",
            "intimacy", "values", "repair", "play"
        ).associateWith { 8 }

        assertEquals(expected, CoreDnaNbtiQuestionDesign.deepDrafts
            .groupingBy { it.dimensionId }
            .eachCount())
    }

    @Test
    fun everyStageHasBalancedPrimaryNbtiAxisCounts() {
        val bank = CoreDnaNbtiQuestionDesign
        assertEquals(
            mapOf("EI" to 4, "SN" to 4, "TF" to 4, "JP" to 4),
            bank.baseDrafts.groupingBy { it.primaryAxis }.eachCount()
        )
        assertEquals(
            mapOf("EI" to 12, "SN" to 12, "TF" to 12, "JP" to 12),
            bank.relationshipDrafts.groupingBy { it.primaryAxis }.eachCount()
        )
        assertEquals(
            mapOf("EI" to 32, "SN" to 32, "TF" to 32, "JP" to 32),
            bank.deepDrafts.groupingBy { it.primaryAxis }.eachCount()
        )
    }

    @Test
    fun allOptionsPreserveFiveAnswersAndNormalizedNbtiSignals() {
        CoreDnaNbtiQuestionDesign.allDrafts.forEach { question ->
            assertEquals(setOf(1, 2, 3, 4, 5), question.options.map { it.value }.toSet())
            assertTrue(question.options.all { it.nbtiSignal in -2..2 })
            assertTrue(question.options.all { question.nbtiScoreValue(it) in 1..5 })
            assertTrue(question.options.all { it.evidenceTags.isNotEmpty() })
            assertTrue(question.reportRationale.isNotBlank())
        }
    }

    @Test
    fun draftSignalsRespectTheExistingAxisLeftAndRightPoles() {
        val bank = CoreDnaNbtiQuestionDesign.allDrafts.associateBy { it.id }

        // EI: the first pole E is the scorer's right pole.
        val ei = bank.getValue("core_base_001")
        assertTrue(ei.nbtiScoreValue(ei.options.first()) > ei.nbtiScoreValue(ei.options[3]))

        // SN, TF and JP: first poles S/T/J are the scorer's left poles.
        val sn = bank.getValue("core_base_007")
        assertTrue(sn.nbtiScoreValue(sn.options.first()) < sn.nbtiScoreValue(sn.options[3]))
        val tf = bank.getValue("core_base_002")
        assertTrue(tf.nbtiScoreValue(tf.options.first()) < tf.nbtiScoreValue(tf.options[3]))
        val jp = bank.getValue("core_base_004")
        assertTrue(jp.nbtiScoreValue(jp.options.first()) < jp.nbtiScoreValue(jp.options[3]))
    }

    @Test
    fun integratedChoicesDoNotForceAnExtremeNbtiPole() {
        val integratedTag = Regex("integrated|balanced|dual|combined|mixed|both", RegexOption.IGNORE_CASE)
        val integratedOptions = CoreDnaNbtiQuestionDesign.allDrafts
            .flatMap { it.options }
            .filter { option -> option.evidenceTags.any(integratedTag::containsMatchIn) }

        assertTrue(integratedOptions.isNotEmpty())
        assertTrue(integratedOptions.all { it.nbtiSignal == 0 })
    }

}
