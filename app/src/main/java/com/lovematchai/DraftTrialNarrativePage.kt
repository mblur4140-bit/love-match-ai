// App page: 테스트검사 (137)
package com.lovematchai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal object DraftTrialNarratives {
    val routes = setOf(119, 120, 121, 122, 123, 124, 125, 126)
    fun generate(report: ArchivedAssessmentReport): List<DraftTrialSection>? {
        val e = DraftTrialEvidence.read(report) ?: return null
        return when (report.route) {
            119 -> TrialNarrative119.generate(e)
            120 -> TrialNarrative120.generate(e)
            121 -> TrialNarrative121.generate(e)
            122 -> TrialNarrative122.generate(e)
            123 -> TrialNarrative123.generate(e)
            124 -> TrialNarrative124.generate(e)
            125 -> TrialNarrative125.generate(e)
            126 -> TrialNarrative126.generate(e)
            else -> null
        }
    }
}

@Composable
internal fun DraftTrialNarrativePage(report: ArchivedAssessmentReport, area: CuriosityReportArea) {
    val n = NeonAssessmentDesign
    val sections = remember(report) { DraftTrialNarratives.generate(report) }
    NeonPanel(accent = n.violet) {
        Text("${area.title} 실제 전문 분석", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        if (sections == null) {
            Text("현재 질문은행과 일치하는 원래 응답 전체가 확인되지 않았습니다. 기존 리포트는 유지됩니다.",
                color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
        } else {
            report.selectedContext?.let { Text("선택한 관계·역할: $it", color = n.muted, fontSize = 12.sp) }
            sections.forEachIndexed { index, section ->
                NeonPanel(accent = n.cyan) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(area.questions.getOrNull(index)?.title ?: "종합 소견",
                            color = n.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        section.paragraphs.forEach { paragraph ->
                            Text(paragraph, color = n.ink, fontSize = 13.sp, lineHeight = 21.sp)
                        }
                        Text("참조 응답: " + section.evidenceLabels.joinToString(" / "),
                            color = n.muted, fontSize = 11.sp, lineHeight = 17.sp)
                    }
                }
            }
        }
    }
}
