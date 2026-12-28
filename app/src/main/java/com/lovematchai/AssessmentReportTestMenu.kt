/*
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
App page: 리포트 엔진 테스트 (137)
*/
package com.lovematchai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AssessmentReportTestMenuScreen(onAssessment: (Int) -> Unit) {
    val routes = remember { Theme2Routes.reportTestRoutes }
    val n = NeonAssessmentDesign
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        NeonPanel(accent = n.violet) {
            Text("21개 검사 리포트 엔진", color = n.ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "검사를 선택하면 질문 과정 없이 기존 검사별 분석 엔진으로 예시 응답을 처리해 일반·전문 리포트를 바로 출력합니다. 예시 결과는 실제 검사 기록에 저장되지 않습니다.",
                color = n.muted, fontSize = 13.sp, lineHeight = 19.sp
            )
        }
        Text("검사 목록 · ${routes.size}개", color = n.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        routes.forEach { route ->
            val entry = AssessmentMenuCatalog.entry(route)
            NeonMenuRow(entry.title, entry.description, entry.art, "리포트 보기 ›", { onAssessment(route) })
        }
    }
}
