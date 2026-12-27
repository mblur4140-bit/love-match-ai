package com.lovematchai

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Temporary audit harness. Produces synthetic, representative general/professional report
 * text for all 21 ACTIVE assessments so the prose can be reviewed from CI failure output.
 * Remove after the output review; this is not a product test or production feature.
 */
class ReportTextAuditDumpTest {
    @Test
    fun dumpRepresentativeReportsForAllTwentyOneAssessments() {
        val audit = StringBuilder()
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.map { question ->
                val target = when (test to question.domain) {
                    OneStageTestId.NBTI to "EI" -> 2
                    OneStageTestId.NBTI to "SN" -> -2
                    OneStageTestId.NBTI to "TF" -> 2
                    OneStageTestId.NBTI to "JP" -> -2
                    OneStageTestId.ADHD to "주의 유지" -> 0
                    OneStageTestId.ADHD to "정리·작업기억" -> 4
                    OneStageTestId.ADHD to "시작·마무리" -> 2
                    OneStageTestId.ADHD to "활동 조절" -> 1
                    OneStageTestId.ADHD to "즉각 반응·충동 조절" -> 3
                    OneStageTestId.ADHD to "기다림·전환" -> 4
                    OneStageTestId.PSYCHOPATHY to "자기중심성" -> 0
                    OneStageTestId.PSYCHOPATHY to "물질·보상 지향" -> 4
                    OneStageTestId.PSYCHOPATHY to "냉담성" -> 0
                    else -> 4
                }
                question.choices.indexOfFirst { it.signal == target }.takeIf { it >= 0 } ?: 0
            }
            val result = OneStageScoring.analyze(test, questions, answers)
            assertTrue(result.generalText.isNotBlank())
            assertTrue(result.professionalText.isNotBlank())
            audit.append("\n===== AUDIT ${test.name} / GENERAL =====\n")
                .append(result.generalText).append('\n')
            audit.append("\n===== AUDIT ${test.name} / PROFESSIONAL =====\n")
                .append(result.professionalText).append('\n')
        }

        DraftAssessmentBank.tests.forEach { test ->
            val domains = test.questions.map { it.domain }.distinct()
            val answers = test.questions.map { question ->
                val rule = DraftAssessmentEngine.ruleFor(test, question)
                val options = DraftAssessmentEngine.optionsFor(test, question)
                when {
                    rule.meaning == DraftSignalMeaning.SAFETY_CHECK ->
                        DraftAssessmentEngine.SKIPPED_ANSWER
                    rule.mode == DraftAnswerMode.MULTI_SELECT ->
                        DraftAssessmentEngine.SKIPPED_ANSWER
                    rule.meaning == DraftSignalMeaning.CONTEXT_ONLY -> {
                        val wanted = if (question.id == "TR-00") "예" else null
                        options.indices.firstOrNull { wanted != null && options[it].text == wanted }
                            ?: options.indices.firstOrNull()
                            ?: DraftAssessmentEngine.SKIPPED_ANSWER
                    }
                    else -> {
                        val domainIndex = domains.indexOf(question.domain)
                        val target = when {
                            test.route == 123 && question.domain == "자기 수용과 기본 가치감" -> 4
                            test.route == 123 && question.domain == "비교와 외부 평가의 영향" -> 0
                            test.route == 124 && rule.meaning == DraftSignalMeaning.PERSONAL_RESOURCE -> 4
                            test.route == 133 && question.domain in setOf("감정 알아차림", "감정에 이름 붙이기") -> 4
                            test.route == 133 -> 0
                            test.route == 134 && rule.meaning == DraftSignalMeaning.PERSONAL_RESOURCE -> 4
                            domainIndex == 0 -> 4
                            domainIndex == domains.lastIndex -> 0
                            else -> 2
                        }
                        val rawTarget = if (rule.polarity == DraftScorePolarity.REVERSE) 4 - target else target
                        options.indices.firstOrNull { options[it].score == rawTarget }
                            ?: options.indices.firstOrNull()
                            ?: DraftAssessmentEngine.SKIPPED_ANSWER
                    }
                }
            }
            val context = test.contextOptions.firstOrNull()
            val result = DraftAssessmentEngine.analyze(test, answers, selectedContext = context)
            assertTrue("route=${test.route} general", result.generalText.isNotBlank())
            assertTrue("route=${test.route} professional", result.professionalText.isNotBlank())
            audit.append("\n===== AUDIT ROUTE ${test.route} ${test.title} / GENERAL =====\n")
                .append(result.generalText).append('\n')
            audit.append("\n===== AUDIT ROUTE ${test.route} ${test.title} / PROFESSIONAL =====\n")
                .append(result.professionalText).append('\n')
        }

        // Intentional one-run failure: Gradle hides passing-test stdout in CI by default.
        throw AssertionError("AUDIT_REPORTS_BEGIN\n${audit}\nAUDIT_REPORTS_END")
    }
}
