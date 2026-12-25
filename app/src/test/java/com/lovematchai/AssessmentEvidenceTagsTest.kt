// App page: 검사 허브·21개 검사 질문·일반/전문 리포트
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentEvidenceTagsTest {
    @Test fun allDraftAssessmentQuestionsAndChoicesReceiveCautiousEvidenceTags() {
        val questions = DraftAssessmentBank.tests.flatMap { test ->
            test.questions.map { test to it }
        }
        assertEquals(256, questions.size)
        questions.forEach { (test, question) ->
            val tags = AssessmentEvidenceTagger.forDraft(test, question)
            assertEquals("assessment-route-${test.route}", tags.assessmentId)
            assertEquals(question.domain, tags.facetLabel)
            assertTrue(tags.facetId.isNotBlank())
            assertTrue(tags.contextTags.isNotEmpty())
            val expectedPolarity = when (DraftAssessmentEngine.ruleFor(test, question).polarity) {
                DraftScorePolarity.FORWARD -> EvidencePolarity.POSITIVE
                DraftScorePolarity.REVERSE -> EvidencePolarity.NEGATIVE
                DraftScorePolarity.NONE -> EvidencePolarity.MIXED
            }
            assertEquals(expectedPolarity, tags.polarity)
            assertEquals(test.instructions, tags.timeframe)
            assertEquals(question.domain, tags.reportSection)
            assertEquals(1.0, tags.evidenceWeight, 0.0)

            DraftAssessmentEngine.optionsFor(test, question).forEachIndexed { index, option ->
                val answerTags = AssessmentEvidenceTagger.forDraftChoice(test, question, index)
                assertEquals(index, answerTags.scalePosition)
                assertEquals(option.score.takeIf { DraftAssessmentEngine.ruleFor(test, question).polarity != DraftScorePolarity.NONE }, answerTags.rawSignal)
                assertEquals(DraftAssessmentEngine.ruleFor(test, question).metric, answerTags.metric)
                assertTrue(answerTags.interpretationNote.isNotBlank())
                if (option.score == null && DraftAssessmentEngine.ruleFor(test, question).meaning in setOf(DraftSignalMeaning.SYMPTOM_EXPERIENCE, DraftSignalMeaning.PERSONAL_RESOURCE, DraftSignalMeaning.PATTERN_ENDORSEMENT)) {
                    assertEquals("uncertain_response_not_scored", answerTags.signalDirection)
                }
            }
        }
    }

    @Test fun oneStageProfessionalReportsRetainSelectedQuestionAndChoiceEvidence() {
        OneStageTestId.values().forEach { test ->
            val questions = OneStageQuestionBank.questions(test)
            val answers = questions.map { 0 }
            val result = OneStageScoring.analyze(test, questions, answers)
            val firstQuestion = questions.first()
            val firstChoice = firstQuestion.choices.first()
            assertTrue(result.professionalText.contains(firstQuestion.id))
            assertTrue(result.professionalText.contains(firstQuestion.prompt))
            assertTrue(result.professionalText.contains(firstChoice.text))
            assertTrue(result.professionalText.contains("근거 태그:"))
            assertTrue(result.professionalText.contains("해석 안내:"))
        }
    }

    @Test fun allThreeLiveQuestionBanksReceiveQuestionAndResponseTags() {
        val taggedQuestions = OneStageTestId.values().flatMap { test ->
            OneStageQuestionBank.questions(test).map { test to it }
        }
        assertEquals(125, taggedQuestions.size)
        taggedQuestions.forEach { (test, question) ->
            val questionTags = AssessmentEvidenceTagger.forOneStage(test, question)
            assertEquals("assessment-${test.name.lowercase()}", questionTags.assessmentId)
            assertEquals(question.domain, questionTags.facetLabel)
            assertTrue(questionTags.contextTags.contains("self_report"))
            assertEquals(EvidencePolarity.UNASSESSED, questionTags.polarity)
            assertTrue(questionTags.timeframe.isNotBlank())

            question.choices.forEach { choice ->
                val answerTags = AssessmentEvidenceTagger.forOneStageChoice(test, choice)
                assertNotNull(answerTags.metric)
                assertEquals(choice.signal, answerTags.rawSignal)
                assertTrue(answerTags.interpretationNote.isNotBlank())
                if (test == OneStageTestId.NBTI) {
                    assertEquals(EvidenceMetric.DIRECTIONAL_PREFERENCE, answerTags.metric)
                } else {
                    assertEquals(EvidenceMetric.ENDORSED_BEHAVIOR, answerTags.metric)
                }
            }
        }
    }
}
