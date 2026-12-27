// App page: 검사 허브·21개 검사 전문 리포트 회귀 테스트
package com.lovematchai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfessionalReportInsightsTest {
    private fun record(
        route: Int,
        sections: List<ArchivedReportSection>,
        preview: Boolean = false,
        sample: Boolean = false
    ) = ArchivedAssessmentReport(
        id = "00000000-0000-0000-0000-000000000001",
        route = route,
        title = "검사 결과",
        art = "report",
        createdAt = 1L,
        answered = sections.sumOf { it.answered },
        total = sections.sumOf { it.total },
        preview = preview,
        sample = sample,
        generalHeading = "일반 리포트",
        generalText = "일반 리포트 본문",
        professionalHeading = "전문 리포트",
        professionalText = "전문 리포트 본문",
        sections = sections,
        disclaimer = "자기이해 참고 자료"
    )

    @Test
    fun catalogContainsExactlyThreeUniqueQuestionsForEachOfTwentyOneTests() {
        assertEquals(21, ProfessionalReportQuestionCatalog.byRoute.size)
        assertEquals(63, ProfessionalReportQuestionCatalog.byRoute.values.sumOf { it.size })
        assertTrue(ProfessionalReportQuestionCatalog.byRoute.values.all { it.size == 3 })
        assertEquals(
            63,
            ProfessionalReportQuestionCatalog.byRoute.values.flatten().map { it.question }.distinct().size
        )
    }

    @Test
    fun psychopathyShowsFourIndependentScalePercentagesWithoutPopulationPercentiles() {
        val domains = listOf("자기 목표", "보상 지향", "냉담성", "충동성")
        val sections = domains.mapIndexed { index, title ->
            ArchivedReportSection(title, 5, 5, signal = listOf(3.2, 2.4, 1.6, 2.8)[index])
        }
        val insights = ProfessionalReportInsightBuilder.build(record(116, sections))

        assertEquals(3, insights.size)
        assertEquals(4, insights.first().measures.size)
        assertTrue(insights.first().measures.all { it.value.contains("%") })
        assertTrue(insights.first().measures.all { it.detail.contains("인구 백분위 아님") })
        assertTrue(insights[1].comparison.contains("서로 다른 행동 주제"))
        assertFalse(insights[0].personalAnswer.contains("위험도"))
        assertTrue(insights[0].expertNote.contains("진단"))
    }

    @Test
    fun ordinalComparisonUsesOnlySectionsWithTheSameMetricAndMeaning() {
        val sections = listOf(
            ArchivedReportSection("오염", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 4),
            ArchivedReportSection("확인", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 2),
            ArchivedReportSection("하루 소요 시간", 1, 1, commonLines = listOf("시간 · 하루 범주"), ordinalSignal = 3)
        )
        val insight = ProfessionalReportInsightBuilder.build(record(120, sections))[1]

        assertTrue(insight.comparison.contains("같은 '영향 · 생활 부담 범주' 기준"))
        assertTrue(insight.comparison.contains("오염"))
        assertTrue(insight.comparison.contains("확인"))
        assertFalse(insight.comparison.contains("하루 소요 시간"))
        assertEquals(2, insight.measures.size)
        assertTrue(insight.measures.all { it.kind == ProfessionalMeasureKind.ORDINAL })
    }

    @Test
    fun nbtiDoesNotInventWithinAxisStabilityOrRankDifferentAxes() {
        val axes = listOf("EI", "SN", "TF", "JP").mapIndexed { index, key ->
            ArchivedReportSection(
                title = key,
                answered = 20,
                total = 20,
                commonLines = listOf("자기보고 선택 방향 · ${listOf(1.2, -0.8, 0.4, -1.1)[index]}")
            )
        }
        val insights = ProfessionalReportInsightBuilder.build(record(114, axes))

        assertEquals(4, insights.first().measures.size)
        assertTrue(insights[1].comparison.contains("서로 다른 선호 차원"))
        assertTrue(insights[1].comparison.contains("문항별 선택 분포가 없어"))
        assertTrue(insights[2].personalAnswer.contains("협력"))
    }


    @Test
    fun draftComparisonsRequireThreeResponsesPerFacetAndNeverMixDifferentMetrics() {
        val lowEvidence = listOf(
            ArchivedReportSection("오염", 2, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 4),
            ArchivedReportSection("확인", 2, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 1)
        )
        val lowInsight = ProfessionalReportInsightBuilder.build(record(120, lowEvidence))[1]
        assertTrue(lowInsight.comparison.contains("같은 metric과 해석 의미를 공유하는 비교 집단"))
        assertTrue(lowInsight.measures.isEmpty())

        val mixedMetrics = listOf(
            ArchivedReportSection("생활 부담", 4, 4, commonLines = listOf("영향 · 생활 부담 범주"), ordinalSignal = 4),
            ArchivedReportSection("하루 시간", 4, 4, commonLines = listOf("시간 · 하루 범주"), ordinalSignal = 1)
        )
        val mixedInsight = ProfessionalReportInsightBuilder.build(record(120, mixedMetrics))[1]
        assertTrue(mixedInsight.comparison.contains("같은 metric과 해석 의미를 공유하는 비교 집단"))
        assertTrue(mixedInsight.measures.isEmpty())
    }

    @Test
    fun sampleAndPreviewReportsDoNotExposeThePublicQuestionCards() {
        val section = ArchivedReportSection("영역", 4, 4, signal = 2.0)
        assertTrue(ProfessionalReportInsightBuilder.build(record(116, listOf(section), preview = true)).isEmpty())
        assertTrue(ProfessionalReportInsightBuilder.build(record(116, listOf(section), sample = true)).isEmpty())
    }
}
