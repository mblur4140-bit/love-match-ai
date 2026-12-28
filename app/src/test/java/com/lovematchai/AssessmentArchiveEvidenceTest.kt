// App page: 검사 허브·내 리포트 보관 스냅샷 회귀 테스트
package com.lovematchai

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssessmentArchiveEvidenceTest {
    private fun report() = ArchivedAssessmentReport(
        id = "00000000-0000-0000-0000-000000000002",
        route = 116,
        title = "사이코패시 성향",
        art = "psych",
        createdAt = 10L,
        answered = 2,
        total = 2,
        preview = false,
        sample = false,
        generalHeading = "일반 리포트",
        generalText = "일반 본문",
        professionalHeading = "전문 리포트",
        professionalText = "전문 본문",
        sections = listOf(
            ArchivedReportSection(
                title = "냉담성",
                answered = 2,
                total = 2,
                signal = 2.5,
                evidenceIds = listOf("PSY-15", "PSY-16")
            )
        ),
        disclaimer = "참고용",
        answerEvidence = listOf(
            ArchivedAnswerEvidence(
                questionId = "PSY-15", domain = "냉담성", prompt = "상대의 감정을 고려하나요?",
                selectedTexts = listOf("상황에 따라 다르다."), selectedScores = listOf(2.0),
                interpretedScore = 2.0, metric = "AGREEMENT", meaning = "SELF_REPORT",
                timeframe = "평소 대인관계", facetId = "coldness", facetLabel = "냉담성",
                contextTags = listOf("interpersonal"), semanticTags = listOf("emotional-cue"),
                polarity = "POSITIVE", evidenceWeight = 1.0, safetyConcern = false
            )
        ),
        selectedContext = "가상의 상황"
    )

    @Test
    fun archiveJsonRoundTripPreservesQuestionEvidenceIds() {
        val restored = report().toJson().toArchivedReport()
        assertEquals(listOf("PSY-15", "PSY-16"), restored.sections.single().evidenceIds)
        assertEquals(listOf("상황에 따라 다르다."), restored.answerEvidence.single().selectedTexts)
        assertEquals(2.0, restored.answerEvidence.single().interpretedScore!!, 0.0)
        assertEquals(listOf("emotional-cue"), restored.answerEvidence.single().semanticTags)
        assertEquals("가상의 상황", restored.selectedContext)
    }

    @Test
    fun legacyVersionOneSnapshotWithoutEvidenceIdsRemainsReadable() {
        val json = report().toJson()
        json.getJSONArray("sections").getJSONObject(0).remove("evidenceIds")
        json.remove("answerEvidence")
        json.remove("selectedContext")

        val restored = json.toArchivedReport()
        assertTrue(restored.sections.single().evidenceIds.isEmpty())
        assertTrue(restored.answerEvidence.isEmpty())
        assertEquals(null, restored.selectedContext)
        assertEquals("냉담성", restored.sections.single().title)
    }

    @Test
    fun sectionsWithoutEvidenceIdsDefaultToAnEmptyList() {
        val section = ArchivedReportSection("영역", 1, 1)
        assertTrue(section.evidenceIds.isEmpty())
    }
    @Test
    fun reportCopyContainsOnlyTheSelectedReportTextAndExcludesVisuals() {
        val record = report().copy(
            generalHeading = "일반 리포트",
            generalText = "일반에서만 보이는 본문",
            professionalHeading = "전문 리포트",
            professionalText = "전문에서만 보이는 본문",
            sections = listOf(
                ArchivedReportSection(
                    title = "냉담성",
                    answered = 2,
                    total = 2,
                    generalLines = listOf("일반 영역 설명"),
                    professionalLines = listOf("전문 영역 설명"),
                    commonLines = listOf("공통 설명")
                )
            )
        )

        val general = assessmentReportPlainText(record, professional = false)
        val professional = assessmentReportPlainText(record, professional = true)

        assertTrue(general.contains("일반에서만 보이는 본문"))
        assertTrue(general.contains("일반 영역 설명"))
        assertTrue(general.contains("공통 설명"))
        assertTrue(general.contains("참고용"))
        assertTrue(general.contains("\n\n"))
        assertTrue(!general.contains("\\n\\n"))
        assertTrue(!general.contains("전문에서만 보이는 본문"))
        assertTrue(!general.contains("전문 영역 설명"))

        assertTrue(professional.contains("전문에서만 보이는 본문"))
        assertTrue(professional.contains("전문 영역 설명"))
        assertTrue(professional.contains("공통 설명"))
        assertTrue(professional.contains("참고용"))
        assertTrue(!professional.contains("일반에서만 보이는 본문"))
        assertTrue(!professional.contains("일반 영역 설명"))
    }

}
