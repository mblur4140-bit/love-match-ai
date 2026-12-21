package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionDataQualityAuditorTest {
    @Test
    fun detectsStructuralProblemsAndWordingWarnings() {
        val report = QuestionDataQualityAuditor.audit(
            listOf(
                QuestionQualityRecord(
                    id = "same",
                    axisCode = "EI",
                    prompt = "평소 자주 대화하고 그리고 감정을 표현하나요?",
                    context = "romance",
                    choiceA = "대화해요",
                    choiceB = "대화해요"
                ),
                QuestionQualityRecord(
                    id = "same",
                    axisCode = "EI",
                    prompt = "평소 자주 대화하고 그리고 감정을 표현하나요?",
                    context = "romance"
                )
            )
        )

        assertFalse(report.isStructurallyValid)
        assertTrue(report.findings.any { it.issue == QuestionQualityIssue.DUPLICATE_ID })
        assertTrue(report.findings.any { it.issue == QuestionQualityIssue.DUPLICATE_PROMPT })
        assertTrue(report.findings.any { it.issue == QuestionQualityIssue.VAGUE_FREQUENCY_WORDING })
        assertTrue(report.findings.any { it.issue == QuestionQualityIssue.POSSIBLE_DOUBLE_BARREL })
        assertTrue(report.findings.any { it.issue == QuestionQualityIssue.EMPTY_OR_DUPLICATE_CHOICES })
    }

    @Test
    fun existingQuestionBanksHaveUniqueIdsAndContextScopedPrompts() {
        val core = CoreDnaQuestionBank.qualityReport()
        val relationship = RelationshipNbtiQuestionBank.qualityReport()

        assertEquals(384, core.totalQuestions)
        assertEquals(768, relationship.totalQuestions)
        assertTrue("CORE DNA structural issues: ${core.findings}", core.isStructurallyValid)
        assertTrue("NBTI structural issues: ${relationship.findings}", relationship.isStructurallyValid)
    }

    @Test
    fun wordingWarningsDoNotBecomeScoringOrStructuralFailures() {
        val report = QuestionDataQualityAuditor.audit(
            listOf(QuestionQualityRecord(
                id = "warn_only",
                axisCode = "TF",
                prompt = "평소 자주 상대의 감정을 살피나요?",
                context = "friendship"
            ))
        )

        assertTrue(report.isStructurallyValid)
        assertEquals(1, report.warningCount)
    }
}
