package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GuessOtherNbtiEngineTest {
    @Test
    fun everyRelationshipHasNinetySixAuthoredContextQuestionsBalancedAcrossAxes() {
        GuessRelationship.values().forEach { relationship ->
            val questions = GuessOtherNbtiEngine.questionsFor(relationship)
            assertEquals(96, questions.size)
            assertEquals(96, questions.map { it.id }.distinct().size)
            assertEquals(96, questions.map { it.prompt }.distinct().size)
            assertTrue((0..3).all { axis -> questions.count { it.axis == axis } == 24 })
            assertTrue(questions.all { it.options.size == 4 })
        }
    }

    @Test
    fun observerChoicesAreDerivedFromEachQuestionSpecificLeftAndRightLabels() {
        GuessRelationship.values().forEach { relationship ->
            val sourceContext = when (relationship) {
                GuessRelationship.CRUSH, GuessRelationship.ROMANTIC -> RelationshipContext.ROMANTIC
                GuessRelationship.FRIEND -> RelationshipContext.FRIENDSHIP
                GuessRelationship.WORKPLACE -> RelationshipContext.WORKPLACE
                GuessRelationship.FAMILY -> RelationshipContext.FAMILY
            }
            val sourceById = RelationshipNbtiQuestionBank.questionsFor(sourceContext).associateBy { it.id }
            GuessOtherNbtiEngine.questionsFor(relationship).forEach { question ->
                val sourcePrefix = "guess_${sourceContext.name.lowercase()}_"
                val sourceId = question.id.removePrefix(sourcePrefix)
                val source = sourceById.getValue(sourceId)
                assertTrue(question.options[0].contains(source.leftLabel))
                assertTrue(question.options[1].contains(source.leftLabel))
                assertTrue(question.options[2].contains(source.rightLabel))
                assertTrue(question.options[3].contains(source.rightLabel))
            }
        }
    }

    @Test
    fun observerPromptsDoNotCreateMixedFirstAndThirdPersonSubjects() {
        GuessRelationship.values().forEach { relationship ->
            GuessOtherNbtiEngine.questionsFor(relationship).forEach { question ->
                assertFalse(question.prompt.contains("그 사람은 내가"))
                assertFalse(question.prompt.contains("그 사람의 내"))
                assertFalse(question.prompt.contains("그 사람은 나의"))
                assertFalse(question.prompt.contains("내 이야기를"))
                assertFalse(question.prompt.contains("내게 미친"))
                assertFalse(question.prompt.contains("내 상황"))
                assertFalse(question.prompt.contains("내 사정"))
            }
        }
    }

    @Test
    fun threeLevelsContainSixteenThirtyTwoAndFortyEightQuestions() {
        assertEquals(16, GuessOtherNbtiEngine.questionsForLevel(0))
        assertEquals(32, GuessOtherNbtiEngine.questionsForLevel(1))
        assertEquals(48, GuessOtherNbtiEngine.questionsForLevel(2))
        listOf(0 to 4, 1 to 8, 2 to 12).forEach { (level, perAxis) ->
            GuessRelationship.values().forEach { relationship ->
                val selected = GuessOtherNbtiEngine.selectQuestions(relationship, level, emptySet(), Random(100 + level))
                assertEquals(GuessOtherNbtiEngine.questionsForLevel(level), selected.size)
                assertTrue((0..3).all { axis -> selected.count { it.axis == axis } == perAxis })
                assertEquals(selected.size, selected.map { it.id }.distinct().size)
            }
        }
    }

    @Test
    fun consecutiveLevelsUseFreshQuestionsUntilAllNinetySixAreUsed() {
        val context = GuessRelationship.FRIEND
        val first = GuessOtherNbtiEngine.selectQuestions(context, 0, emptySet(), Random(1))
        val second = GuessOtherNbtiEngine.selectQuestions(context, 1, first.map { it.id }.toSet(), Random(2))
        val seenAfterTwo = (first + second).map { it.id }.toSet()
        val third = GuessOtherNbtiEngine.selectQuestions(context, 2, seenAfterTwo, Random(3))

        assertEquals(16, first.size)
        assertEquals(32, second.size)
        assertEquals(48, third.size)
        assertTrue(first.map { it.id }.toSet().intersect(second.map { it.id }.toSet()).isEmpty())
        assertTrue(seenAfterTwo.intersect(third.map { it.id }.toSet()).isEmpty())
        assertEquals(96, (first + second + third).map { it.id }.distinct().size)
    }

    @Test
    fun previouslySeenQuestionsAreOnlyReusedAfterTheContextPoolIsExhausted() {
        val context = GuessRelationship.WORKPLACE
        val first = GuessOtherNbtiEngine.selectQuestions(context, 2, emptySet(), Random(4))
        val second = GuessOtherNbtiEngine.selectQuestions(context, 2, first.map { it.id }.toSet(), Random(5))
        assertTrue(first.map { it.id }.toSet().intersect(second.map { it.id }.toSet()).isEmpty())
        val exhausted = (first + second).map { it.id }.toSet()
        val refill = GuessOtherNbtiEngine.selectQuestions(context, 2, exhausted, Random(6))
        assertEquals(48, refill.size)
        assertEquals(48, refill.map { it.id }.distinct().size)
        assertTrue(refill.all { it.id in exhausted })
    }

    @Test(expected = IllegalArgumentException::class)
    fun inferenceRequiresAtLeastEightObservedAnswers() {
        val questions = GuessOtherNbtiEngine.selectQuestions(GuessRelationship.FRIEND, 0, emptySet(), Random(7))
            .take(7).associate { it.id to 2 }
        GuessOtherNbtiEngine.infer(questions, GuessRelationship.FRIEND)
    }

    @Test
    fun inferenceRequiresAtLeastTwoObservedAnswersOnEveryAxis() {
        val questions = GuessOtherNbtiEngine.selectQuestions(
            GuessRelationship.FRIEND, 1, emptySet(), Random(71)
        )
        val firstOnAxisZero = questions.first { it.axis == 0 }.id
        val answers = questions.associate { question ->
            question.id to if (question.axis == 0 && question.id != firstOnAxisZero) {
                GuessOtherNbtiEngine.UNKNOWN_ANSWER
            } else {
                2
            }
        }
        val result = runCatching {
            GuessOtherNbtiEngine.infer(answers, GuessRelationship.FRIEND)
        }
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("두 개 이상"))
    }

    @Test
    fun inferenceRejectsAnswersFromAnotherRelationshipQuestionPool() {
        val friendQuestions = GuessOtherNbtiEngine.selectQuestions(
            GuessRelationship.FRIEND, 0, emptySet(), Random(77)
        )
        val answers = friendQuestions.associate { it.id to 2 }
        val result = runCatching {
            GuessOtherNbtiEngine.infer(answers, GuessRelationship.FAMILY)
        }
        assertTrue(result.isFailure)
    }

    @Test
    fun eachRelationshipQuestionHasFourNonblankAxisSpecificChoices() {
        GuessRelationship.values().forEach { relationship ->
            GuessOtherNbtiEngine.questionsFor(relationship).forEach { question ->
                assertTrue(question.prompt.isNotBlank())
                assertEquals(4, question.options.size)
                assertTrue(question.options.all { it.isNotBlank() })
                assertEquals(4, question.options.distinct().size)
                assertTrue(question.axis in 0..3)
            }
        }
    }

    @Test
    fun unknownAnswersAreExcludedFromScoringAndCoverage() {
        val questions = GuessOtherNbtiEngine.selectQuestions(GuessRelationship.FRIEND, 0, emptySet(), Random(8))
        val observed = questions.associate { question ->
            question.id to when (question.axis) { 0 -> 0; 1 -> 1; 2 -> 2; else -> 3 }
        }
        val unknownIds = questions.groupBy { it.axis }.values.flatMap { it.take(2) }.map { it.id }.toSet()
        val withUnknowns = observed.toMutableMap().apply {
            unknownIds.forEach { put(it, GuessOtherNbtiEngine.UNKNOWN_ANSWER) }
        }

        val baseline = GuessOtherNbtiEngine.infer(observed, GuessRelationship.FRIEND)
        val result = GuessOtherNbtiEngine.infer(withUnknowns, GuessRelationship.FRIEND)

        assertEquals(8, result.answeredCount)
        assertEquals(baseline.axes.map { it.label }, result.axes.map { it.label })
        assertEquals(baseline.axes.map { it.rightPercent }, result.axes.map { it.rightPercent })
        assertEquals(8, result.axes.sumOf { it.observedCount })
        assertTrue(result.coverage.contains("초기 추측") || result.coverage.contains("관찰"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownAnswersDoNotCountTowardMinimumObservedAnswers() {
        val answers = GuessOtherNbtiEngine.selectQuestions(GuessRelationship.FAMILY, 0, emptySet(), Random(9))
            .associate { it.id to GuessOtherNbtiEngine.UNKNOWN_ANSWER }
        GuessOtherNbtiEngine.infer(answers, GuessRelationship.FAMILY)
    }

    @Test
    fun inferenceReturnsFourAxesAndExplicitlyNonDefinitiveInterpretation() {
        val questions = GuessOtherNbtiEngine.selectQuestions(GuessRelationship.ROMANTIC, 0, emptySet(), Random(10))
        val answers = questions.associate { question -> question.id to if (question.axis % 2 == 0) 3 else 0 }
        val result = GuessOtherNbtiEngine.infer(answers, GuessRelationship.ROMANTIC)
        assertEquals(16, result.answeredCount)
        assertEquals(4, result.axes.size)
        assertEquals("E S F J", result.likelyType.toCharArray().joinToString(" "))
        assertTrue(result.summary.contains("임시 가설"))
        assertTrue(result.coverage.contains("관찰"))
        assertEquals(3, result.conversationPrompts.size)
    }

    @Test
    fun balancedObservationsAreReportedAsAmbiguous() {
        val questions = GuessOtherNbtiEngine.selectQuestions(GuessRelationship.FAMILY, 0, emptySet(), Random(11))
        val answers = questions.groupBy { it.axis }.values.flatMap { axisQuestions ->
            axisQuestions.mapIndexed { index, question -> question.id to (index % 4) }
        }.toMap()
        val result = GuessOtherNbtiEngine.infer(answers, GuessRelationship.FAMILY)
        assertTrue(result.axes.all { it.rightPercent in 41..59 })
        assertEquals("????", result.likelyType)
        assertTrue(result.alternatives.isNotEmpty())
        assertTrue(result.alternatives.all { it.length == 4 && '?' !in it })
        assertTrue(result.summary.contains("여러 성향이 함께 보여요"))
    }

    @Test
    fun romanticGuessSubtypesShareQuestionHistoryButKeepTheirReportContext() {
        assertEquals(
            GuessOtherNbtiEngine.historyScope(GuessRelationship.CRUSH),
            GuessOtherNbtiEngine.historyScope(GuessRelationship.ROMANTIC)
        )
        assertEquals(96, GuessOtherNbtiEngine.questionsFor(GuessRelationship.CRUSH).size)
        assertEquals(96, GuessOtherNbtiEngine.questionsFor(GuessRelationship.ROMANTIC).size)
    }

    @Test
    fun observedGuessReportsKeepEachRelationshipContextAndUnlockScopeSeparate() {
        val cases = listOf(
            GuessRelationship.CRUSH to "romantic",
            GuessRelationship.ROMANTIC to "romantic",
            GuessRelationship.FRIEND to "friendship",
            GuessRelationship.WORKPLACE to "workplace",
            GuessRelationship.FAMILY to "family"
        )
        val reports = cases.map { (relationship, expectedScope) ->
            val questions = GuessOtherNbtiEngine.selectQuestions(relationship, 0, emptySet(), Random(12))
            val answers = questions.associate { question -> question.id to if (question.axis % 2 == 0) 3 else 0 }
            val result = GuessOtherNbtiEngine.infer(answers, relationship)
            val report = ProfessionalAssessmentReportEngine.createObservedGuess(result)
            assertEquals(expectedScope, report.unlockScope)
            assertEquals(4, report.sections.size)
            assertTrue(report.overview.contains("직접 응시한 검사가 아니"))
            assertTrue(report.limitations.contains("관찰"))
            assertEquals(3, report.conversationPlan.size)
            assertTrue(report.sections.all { it.evidence.contains("관찰자가 답한 문항") })
            report
        }
        assertEquals(reports.size, reports.map(::reportUnlockFingerprint).distinct().size)
        assertTrue(GuessOtherNbtiEngine.infer(
            GuessOtherNbtiEngine.selectQuestions(GuessRelationship.WORKPLACE, 0, emptySet(), Random(13))
                .associate { it.id to if (it.axis % 2 == 0) 3 else 0 },
            GuessRelationship.WORKPLACE
        ).conversationPrompts.first().contains("업무"))
        assertTrue(GuessOtherNbtiEngine.infer(
            GuessOtherNbtiEngine.selectQuestions(GuessRelationship.FAMILY, 0, emptySet(), Random(14))
                .associate { it.id to if (it.axis % 2 == 0) 3 else 0 },
            GuessRelationship.FAMILY
        ).conversationPrompts.first().contains("가족"))
    }
}
