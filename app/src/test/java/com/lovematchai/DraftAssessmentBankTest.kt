// App page: 검사 허브·추가 18개 검사 질문·진행·리포트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class DraftAssessmentBankTest {
    @Test fun allEighteenDraftAssessmentsHaveItemSpecificResponseDefinitions() {
        assertEquals(18, DraftAssessmentBank.tests.size)
        assertEquals(256, DraftAssessmentBank.tests.sumOf { it.questions.size })
        assertEquals((118..135).toSet(), DraftAssessmentBank.tests.map { it.route }.toSet())
        val ids = DraftAssessmentBank.tests.flatMap { it.questions }.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        assertEquals(12, DraftAssessmentBank.byRoute(118)?.questions?.size)
        assertTrue(DraftAssessmentBank.tests.all { test ->
            test.questions.all { question ->
                question.prompt.isNotBlank() && question.domain.isNotBlank() &&
                    DraftAssessmentEngine.optionsFor(test, question).size >= 2
            }
        })
        assertTrue(DraftAssessmentBank.tests.none(DraftAssessmentBank::usesMockOptions))
        assertTrue(DraftAssessmentBank.placeholderRoutes.isEmpty())
        assertTrue(DraftAssessmentBank.tests.all { test ->
            test.questions.all { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                rule.options.all { it.text.isNotBlank() }
            }
        })
    }

    @Test fun all21MenuRoutesRemainUniqueAndEveryDraftQuestionCanBeAnswered() {
        val routes = Theme2Routes.testCategoryRoutes.flatMap { it.second }
        assertEquals(21, routes.size)
        assertEquals(21, routes.toSet().size)
        assertEquals(Theme2Routes.assessmentRoutes, routes.toSet())
        assertEquals(18, DraftAssessmentBank.tests.size)
        assertEquals(125, OneStageTestId.values().sumOf { OneStageQuestionBank.questions(it).size })
        for (test in DraftAssessmentBank.tests) {
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                if (rule.mode == DraftAnswerMode.MULTI_SELECT) {
                    DraftAssessmentEngine.encodeSelection(test, question, setOf(0, 1))
                } else 0
            }
            assertEquals(test.questions.indices.toList(), DraftAssessmentBank.answeredIndexes(test, answers))
            assertTrue(DraftAssessmentBank.answeredIndexes(test, List(test.questions.size) { -1 }).isEmpty())
            assertTrue(DraftAssessmentBank.answeredIndexes(test, emptyList()).isEmpty())
        }
    }

    @Test fun reverseScoringContextAndSafetyItemsAreExplicit() {
        val selfEsteem = DraftAssessmentBank.byRoute(123)!!
        val negative = selfEsteem.questions.first { it.id == "SE-04" }
        val positive = selfEsteem.questions.first { it.id == "SE-01" }
        assertEquals(DraftScorePolarity.REVERSE, DraftAssessmentEngine.ruleFor(selfEsteem, negative).polarity)
        assertEquals(DraftScorePolarity.FORWARD, DraftAssessmentEngine.ruleFor(selfEsteem, positive).polarity)

        val alcohol = DraftAssessmentBank.byRoute(127)!!
        val context = alcohol.questions.first { it.id == "ALC-04" }
        assertEquals(DraftAnswerMode.MULTI_SELECT, DraftAssessmentEngine.ruleFor(alcohol, context).mode)
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY, DraftAssessmentEngine.ruleFor(alcohol, context).meaning)
        val safety = alcohol.questions.first { it.id == "ALC-12" }
        assertEquals(DraftSignalMeaning.SAFETY_CHECK, DraftAssessmentEngine.ruleFor(alcohol, safety).meaning)

        val eating = DraftAssessmentBank.byRoute(128)!!
        assertEquals(DraftSignalMeaning.SAFETY_CHECK,
            DraftAssessmentEngine.ruleFor(eating, eating.questions.first { it.id == "ATE-16" }).meaning)

        val panic = DraftAssessmentBank.byRoute(129)!!
        assertEquals(DraftAnswerMode.MULTI_SELECT,
            DraftAssessmentEngine.ruleFor(panic, panic.questions.first { it.id == "PAN-16" }).mode)

        val bipolar = DraftAssessmentBank.byRoute(131)!!
        assertEquals(DraftSignalMeaning.CONTEXT_ONLY,
            DraftAssessmentEngine.ruleFor(bipolar, bipolar.questions.first { it.id == "BIP-16" }).meaning)
    }

    @Test fun draftAccessRemainsAdminOrDebugOnly() {
        assertTrue(DraftAssessmentBank.canPreview(false, true))
        assertTrue(DraftAssessmentBank.canPreview(true, false))
        assertFalse(DraftAssessmentBank.canPreview(false, false))
    }
}
