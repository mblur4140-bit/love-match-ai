// App page: 검사 허브·추가 검사 문항 검토
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class DraftAssessmentBankTest {
    @Test fun allExistingDraftQuestionsAreDistinctAndMapped() {
        assertEquals(14, DraftAssessmentBank.tests.size)
        assertEquals(204, DraftAssessmentBank.tests.sumOf { it.questions.size })
        assertEquals((118..131).toSet(), DraftAssessmentBank.tests.map { it.route }.toSet())
        val ids = DraftAssessmentBank.tests.flatMap { it.questions }.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        assertEquals(12, DraftAssessmentBank.byRoute(118)?.questions?.size)
        assertNull(DraftAssessmentBank.byRoute(Theme2Routes.BPD_TEST))
        assertTrue(DraftAssessmentBank.tests.all { it.questions.all { q -> q.prompt.isNotBlank() && q.domain.isNotBlank() } })
        assertEquals(setOf(127,128,129,131), DraftAssessmentBank.tests.filter { it.options.isEmpty() }.map { it.route }.toSet())
    }
}
