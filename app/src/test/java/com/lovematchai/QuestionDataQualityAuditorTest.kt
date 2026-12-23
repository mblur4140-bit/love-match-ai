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
        assertEquals(0, core.findings.count { it.issue == QuestionQualityIssue.MISSING_ANSWER_OPTIONS })
        assertEquals(384, core.totalQuestions - core.findings.count { it.issue == QuestionQualityIssue.MISSING_ANSWER_OPTIONS })
        assertFalse(core.findings.any { it.issue == QuestionQualityIssue.ANSWER_OPTION_COUNT })
        assertFalse(core.findings.any { it.issue == QuestionQualityIssue.DUPLICATE_ANSWER_OPTION })
        assertFalse(core.findings.any { it.issue == QuestionQualityIssue.LOW_INFORMATION_ANSWER_OPTIONS })
        assertEquals(0, relationship.findings.count { it.issue == QuestionQualityIssue.MISSING_ANSWER_OPTIONS })
    }


    @Test
    fun everyRelationshipQuestionHasFiveDistinctEvidenceTaggedAnswers() {
        val questions = RelationshipNbtiQuestionBank.allQuestions.values.flatten()
        assertEquals(768, questions.size)
        questions.forEach { question ->
            assertEquals("Missing five choices for ${question.id}", 5, question.answerOptions.size)
            assertEquals((1..5).toSet(), question.answerOptions.map { it.value }.toSet())
            assertEquals(5, question.answerOptions.map { it.text }.distinct().size)
            assertTrue(question.answerOptions.all { it.evidenceTags.isNotEmpty() })
            assertTrue(question.answerOptions.all { it.scoreValue in 1..5 })
        }
    }

    @Test
    fun fiveChoiceAuditFlagsMissingOrRepeatedInformation() {
        val report = QuestionDataQualityAuditor.audit(
            listOf(
                QuestionQualityRecord(
                    id = "five_options",
                    axisCode = "EI",
                    prompt = "새로운 모임에서 나는 어떻게 행동하나요?",
                    context = "friendship",
                    answerOptions = listOf(
                        "먼저 주변을 살피며 편안한 사람을 찾는다",
                        "아는 사람과 대화를 시작하며 천천히 참여한다",
                        "상황을 보며 대화와 관찰을 오간다",
                        "관심 있는 사람에게 먼저 다가가 말을 건다",
                        "여러 사람에게 먼저 인사하며 대화를 이끈다"
                    )
                ),
                QuestionQualityRecord(
                    id = "bad_options",
                    axisCode = "EI",
                    prompt = "새로운 모임에서 나는 어떻게 행동하나요?",
                    context = "work",
                    answerOptions = listOf("관찰한다", "관찰한다", "참여한다")
                ),
                QuestionQualityRecord(
                    id = "short_options",
                    axisCode = "EI",
                    prompt = "새로운 모임에서 나는 어떻게 행동하나요?",
                    context = "work_short",
                    answerOptions = listOf("관찰한다", "기다린다", "참여한다", "대화한다", "듣는다")
                )
            )
        )

        assertTrue(report.findings.any { it.questionId == "bad_options" && it.issue == QuestionQualityIssue.ANSWER_OPTION_COUNT })
        assertTrue(report.findings.any { it.questionId == "bad_options" && it.issue == QuestionQualityIssue.DUPLICATE_ANSWER_OPTION })
        assertFalse(report.findings.any { it.questionId == "bad_options" && it.issue == QuestionQualityIssue.LOW_INFORMATION_ANSWER_OPTIONS })
        assertTrue(report.findings.any { it.questionId == "short_options" && it.issue == QuestionQualityIssue.LOW_INFORMATION_ANSWER_OPTIONS })
        assertFalse(report.findings.any { it.questionId == "five_options" && it.issue == QuestionQualityIssue.ANSWER_OPTION_COUNT })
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
        assertEquals(2, report.warningCount)
        assertTrue(report.findings.any { it.issue == QuestionQualityIssue.MISSING_ANSWER_OPTIONS })
    }
}
