package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import java.security.MessageDigest
import org.junit.Test

class ProfessionalRelationshipReportEngineTest {
    private fun fixture(context: RelationshipContext): ProfessionalRelationshipReport {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val firstDna = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 2) })
        val secondDna = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 4) })
        val compatibility = RelationshipCompatibilityEngine.analyze(firstDna, secondDna, context)
        fun insight(seed: Int): RelationshipContextInsightReport {
            val selected = RelationshipNbtiQuestionBank.selectFresh(
                context, 2, emptySet(), kotlin.random.Random(seed)
            )
            val answers = selected.associate { it.id to if (seed % 2 == 0) 2 else 5 }
            return RelationshipContextInsightEngine.analyze(context, MbtiNuanceEngine.analyze(answers, selected))
        }
        return ProfessionalRelationshipReportEngine.create(compatibility, insight(22), insight(23))
    }

    @Test
    fun generatesDistinctProfessionalReportsForAllFourContexts() {
        val reports = RelationshipContext.values().map { fixture(it) }
        assertEquals(4, reports.map { it.headline }.distinct().size)
        assertTrue(reports.all { it.sections.size == 4 })
        assertTrue(reports.all { it.sharedStrengths.isNotEmpty() })
        assertTrue(reports.all { it.adjustmentPoints.isNotEmpty() })
        assertTrue(reports.all { it.weeklyPractice.isNotEmpty() })
        assertTrue(reports.all { it.isPairReport })
    }

    @Test
    fun reportExplainsEvidenceAndAvoidsClaimsAboutHiddenMotives() {
        val report = fixture(RelationshipContext.ROMANTIC)
        assertTrue(report.sections.all { it.evidence.contains("첫 번째 응답") })
        assertTrue(report.limitations.contains("숨은 의도"))
        assertFalse(report.overview.contains("성공 확률"))
    }

    @Test
    fun rejectsProfilesFromDifferentRelationshipContexts() {
        val questions = LoveDnaEngine.questionsForDepth(0)
        val a = LoveDnaEngine.buildReport(0, questions.map { LoveAnswer(it.id, 3) })
        val compatibility = RelationshipCompatibilityEngine.analyze(a, a, RelationshipContext.FRIENDSHIP)
        val selected = RelationshipNbtiQuestionBank.selectFresh(
            RelationshipContext.ROMANTIC, 0, emptySet(), kotlin.random.Random(7)
        )
        val nuance = MbtiNuanceEngine.analyze(selected.associate { it.id to 3 }, selected)
        val wrongContext = RelationshipContextInsightEngine.analyze(RelationshipContext.ROMANTIC, nuance)
        assertTrue(runCatching {
            ProfessionalRelationshipReportEngine.create(compatibility, wrongContext, wrongContext)
        }.isFailure)
    }
    @Test
    fun createsPairedLoveDnaReportForEachRelationshipContext() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 2) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 4) })
        RelationshipContext.values().forEach { context ->
            val compatibility = RelationshipCompatibilityEngine.analyze(first, second, context)
            val coach = RelationshipCoachEngine.create(first, second)
            val report = ProfessionalRelationshipReportEngine.create(compatibility, first, second, coach)
            assertEquals(context, report.context)
            assertTrue(report.sections.isNotEmpty())
            assertTrue(report.sections.all { it.evidence.contains("첫 번째 응답 경향") })
            assertTrue(report.weeklyPractice.isNotEmpty())
            assertTrue(report.limitations.contains("숨은 의도"))
        }
    }

    @Test
    fun coreProfessionalReportUsesMeasuredEvidenceAndSeparateUnlockScope() {
        val questions = LoveDnaEngine.questionsForDepth(1)
        val answers = questions.map { LoveAnswer(it.id, 4) }
        val report = LoveDnaEngine.buildReport(1, answers, questions)
        val professional = ProfessionalAssessmentReportEngine.createCore(report)
        assertEquals("core", professional.unlockScope)
        assertFalse(professional.isPairReport)
        assertTrue(professional.sections.size >= 13)
        assertEquals("영역 간 패턴과 해석", professional.sections[0].title)
        assertEquals("이번 달 자기이해 우선순위", professional.sections[1].title)
        assertTrue(professional.sections.any { it.evidence.contains("직접 측정된 세부 항목") })
        assertTrue(professional.weeklyPractice.any { it.contains("이번 주 실제 상황") })
        assertTrue(professional.limitations.contains("자기보고"))
    }

    @Test
    fun contextProfessionalReportsRemainSpecificAndEvidenceBounded() {
        RelationshipContext.values().forEach { context ->
            val questions = RelationshipNbtiQuestionBank.selectFresh(
                context, 0, emptySet(), kotlin.random.Random(41)
            )
            val answers = questions.associate { it.id to 4 }
            val nuance = MbtiNuanceEngine.analyze(answers, questions)
            val insight = RelationshipContextInsightEngine.analyze(context, nuance)
            val professional = ProfessionalAssessmentReportEngine.createContext(insight, nuance)
            assertEquals(context.name.lowercase(), professional.unlockScope)
            assertFalse(professional.isPairReport)
            assertTrue(professional.sections.isNotEmpty())
            assertTrue(professional.sections.all { it.evidence.isNotBlank() })
            assertTrue(professional.confidence.contains("응답"))
            assertTrue(professional.limitations.contains("자기보고"))
        }
    }

    @Test
    fun reportUnlockFingerprintIsStableAndTracksConfidence() {
        val report = fixture(RelationshipContext.ROMANTIC)
        val first = reportUnlockFingerprint(report)
        assertEquals(first, reportUnlockFingerprint(report))
        val legacyCanonical = buildString {
            append(report.context.name).append('|').append(report.headline).append('|').append(report.overview).append('|').append(report.confidence)
            report.sections.forEach { append('|').append(it.title).append('|').append(it.finding).append('|').append(it.evidence).append('|').append(it.practicalGuidance) }
            report.sharedStrengths.forEach { append('|').append(it) }
            report.adjustmentPoints.forEach { append('|').append(it) }
            report.conversationPlan.forEach { append('|').append(it) }
            report.weeklyPractice.forEach { append('|').append(it) }
            append('|').append(report.limitations)
        }
        val legacyFingerprint = MessageDigest.getInstance("SHA-256")
            .digest(legacyCanonical.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        assertEquals("기존에 영구 해제한 궁합 리포트 키는 유지되어야 합니다.", legacyFingerprint, first)
        assertEquals(64, first.length)
        assertTrue(first.matches(Regex("[0-9a-f]{64}")))
        assertFalse(first == reportUnlockFingerprint(report.copy(confidence = report.confidence + " 변경")))
    }

    @Test
    fun pairedProfessionalReportShowsBothStrongestAndLowestAlignmentAreas() {
        val questions = LoveDnaEngine.questionsForDepth(2)
        val first = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 1) })
        val second = LoveDnaEngine.buildReport(2, questions.map { LoveAnswer(it.id, 5) })
        val base = RelationshipCompatibilityEngine.analyze(first, second, RelationshipContext.ROMANTIC)
        val deliberatelyRanked = base.dimensions.mapIndexed { index, fit ->
            fit.copy(alignmentPercent = 100 - index * 6)
        }
        val compatibility = base.copy(
            dimensions = deliberatelyRanked,
            strongestAlignment = deliberatelyRanked.sortedByDescending { it.alignmentPercent }.take(3),
            areasToDiscuss = deliberatelyRanked.sortedBy { it.alignmentPercent }.take(3)
        )
        val report = ProfessionalRelationshipReportEngine.create(
            compatibility, first, second, RelationshipCoachEngine.create(first, second)
        )
        val expectedTitles = listOf(
            deliberatelyRanked[0].title,
            deliberatelyRanked[1].title,
            deliberatelyRanked.last().title,
            deliberatelyRanked[deliberatelyRanked.lastIndex - 1].title
        )
        assertEquals(expectedTitles, report.sections.map { it.title })
    }


    @Test
    fun observedGuessReportsUseIndependentRelationshipUnlockScopes() {
        val axes = listOf(
            GuessAxisResult("에너지 충전", "E", "I", 70, "I 경향", 3),
            GuessAxisResult("정보 이해", "S", "N", 45, "혼합", 2),
            GuessAxisResult("판단 기준", "T", "F", 60, "F 경향", 4),
            GuessAxisResult("생활 리듬", "J", "P", 35, "J 경향", 2)
        )
        val expected = mapOf(
            GuessRelationship.CRUSH to "romantic",
            GuessRelationship.ROMANTIC to "romantic",
            GuessRelationship.FRIEND to "friendship",
            GuessRelationship.WORKPLACE to "workplace",
            GuessRelationship.FAMILY to "family"
        )
        val reports = expected.map { (relationship, unlockScope) ->
            val guessed = GuessNbtiResult(
                relationship = relationship,
                likelyType = "ISFJ",
                alternatives = emptyList(),
                axes = axes,
                answeredCount = 11,
                coverage = "관찰 범위 충분",
                summary = "관찰 기반 임시 가설",
                conversationPrompts = listOf("직접 확인하기")
            )
            val report = ProfessionalAssessmentReportEngine.createObservedGuess(guessed)
            assertEquals(unlockScope, report.unlockScope)
            assertFalse(report.isPairReport)
            assertTrue(report.limitations.contains("상대방이 직접 응시한 결과가 아니며"))
            report
        }
        assertEquals(4, reports.map { reportUnlockFingerprint(it) }.distinct().size)
    }

}
