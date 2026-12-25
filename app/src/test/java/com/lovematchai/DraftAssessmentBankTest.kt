// App page: 검사 허브·추가 검사 문항 검토
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class DraftAssessmentBankTest {
    @Test fun allExistingDraftQuestionsAndPlaceholderQuestionsAreDistinctAndMapped() {
        assertEquals(18, DraftAssessmentBank.tests.size)
        assertEquals(256, DraftAssessmentBank.tests.sumOf { it.questions.size })
        assertEquals((118..135).toSet(), DraftAssessmentBank.tests.map { it.route }.toSet())
        val ids = DraftAssessmentBank.tests.flatMap { it.questions }.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        assertEquals(12, DraftAssessmentBank.byRoute(118)?.questions?.size)
        assertTrue(DraftAssessmentBank.tests.all { it.questions.all { q -> q.prompt.isNotBlank() && q.domain.isNotBlank() } })
        DraftAssessmentBank.placeholderRoutes.forEach { route ->
            val test=DraftAssessmentBank.byRoute(route)!!
            assertEquals(1,test.questions.size)
            assertTrue(test.questions.single().id.startsWith("QA-"))
            assertTrue(DraftAssessmentBank.usesMockOptions(test))
        }
        assertEquals(setOf(127,128,129,131)+DraftAssessmentBank.placeholderRoutes,
            DraftAssessmentBank.tests.filter { DraftAssessmentBank.usesMockOptions(it) }.map { it.route }.toSet())
    }

    @Test fun all21MenuRoutesAreUniqueAndCanReachQuestionsAndPreviewReports() {
        val routes=Theme2Routes.testCategoryRoutes.flatMap { it.second }
        assertEquals(21,routes.size)
        assertEquals(21,routes.toSet().size)
        assertEquals(Theme2Routes.assessmentRoutes,routes.toSet())
        assertEquals(18,DraftAssessmentBank.tests.size)
        assertEquals(125,OneStageTestId.values().sumOf { OneStageQuestionBank.questions(it).size })
        for (test in DraftAssessmentBank.tests) {
            assertTrue(test.questions.isNotEmpty())
            assertTrue(DraftAssessmentBank.previewOptions(test).isNotEmpty())
            val answers=test.questions.indices.map { it % DraftAssessmentBank.previewOptions(test).size }
            assertEquals(test.questions.indices.toList(),DraftAssessmentBank.answeredIndexes(test,answers))
            assertTrue(DraftAssessmentBank.answeredIndexes(test,List(test.questions.size){DraftAssessmentBank.previewOptions(test).size}).isEmpty())
            assertTrue(DraftAssessmentBank.answeredIndexes(test,emptyList()).isEmpty())
        }
    }

    @Test fun previewAccessIsDebugOrAdminOnly() {
        assertTrue(DraftAssessmentBank.canPreview(false,true))
        assertTrue(DraftAssessmentBank.canPreview(true,false))
        assertFalse(DraftAssessmentBank.canPreview(false,false))
    }
}
