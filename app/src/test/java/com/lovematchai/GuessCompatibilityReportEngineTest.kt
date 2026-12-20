package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessCompatibilityReportEngineTest {
    private fun observed(type: String = "INFP") = GuessNbtiResult(
        likelyType = type,
        alternatives = listOf(type),
        axes = emptyList(),
        answeredCount = 12,
        coverage = "관찰 응답 기반 추정",
        summary = "관찰을 바탕으로 한 임시 가설",
        conversationPrompts = emptyList()
    )

    @Test
    fun createsDistinctReportsForAllFourRelationshipContexts() {
        val contexts = listOf(
            RelationshipContext.FRIENDSHIP,
            RelationshipContext.ROMANTIC,
            RelationshipContext.WORKPLACE,
            RelationshipContext.FAMILY
        )
        val reports = contexts.map { GuessCompatibilityReportEngine.create(it, "ISTJ", observed()) }
        assertEquals(4, reports.map { it.generalTitle }.distinct().size)
        assertTrue(reports.all { it.strengths.isNotEmpty() && it.watchPoints.isNotEmpty() && it.actions.isNotEmpty() })
        assertTrue(reports[0].actions.first().contains("연락"))
        assertTrue(reports[1].actions.first().contains("애정"))
        assertTrue(reports[2].actions.first().contains("업무"))
        assertTrue(reports[3].actions.first().contains("가족"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidOwnType() {
        GuessCompatibilityReportEngine.create(RelationshipContext.FRIENDSHIP, "ABCD", observed())
    }
}
