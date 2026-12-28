/*
LOVE MATCH AI — MANDATORY AI CHANGE LOG POLICY
Policy ID: MANDATORY_AI_CHANGE_LOG_POLICY
App page: 테스트검사 (137)
*/
package com.lovematchai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

@Composable
internal fun AssessmentReportTestMenuScreen(connection: SupabaseConnection, archive: AssessmentArchiveSession) {
    val n = NeonAssessmentDesign
    var selectedAreaRoute by rememberSaveable { mutableIntStateOf(-1) }
    val area = CuriosityReportCatalog.area(selectedAreaRoute)
    Theme2InterceptBack(selectedAreaRoute >= 0) { selectedAreaRoute = -1 }
    if (area != null) {
        CuriosityReportAreaPage(connection, archive, area)
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        NeonPanel(accent = n.violet) {
            Text("나는 어떤 사람일까?", color = n.ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("나도 몰랐던 내 마음의 작동 방식", color = n.muted, fontSize = 13.sp, lineHeight = 19.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("21개 심리 영역", color = n.cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("·", color = n.muted)
                Text("126개 호기심 질문", color = n.violet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("궁금한 주제를 선택해 주세요", color = n.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        CuriosityReportCatalog.areas.forEach { item ->
            val entry = AssessmentMenuCatalog.entry(item.route)
            NeonMenuRow(item.title, "질문 6개가 하나의 일반·전문 리포트에 포함됩니다",
                entry.art, "리포트 보기 ›", onClick = { selectedAreaRoute = item.route })
        }
    }
}

@Composable
private fun CuriosityReportAreaPage(
    connection: SupabaseConnection,
    archive: AssessmentArchiveSession,
    area: CuriosityReportArea
) {
    val n = NeonAssessmentDesign
    val accent = n.accent(AssessmentMenuCatalog.entry(area.route).art)
    val report = archive.records.asSequence()
        .filter { it.route == area.route && !it.preview && !it.sample }
        .maxByOrNull { it.createdAt }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NeonVectorMedallion(AssessmentMenuCatalog.entry(area.route).art, Modifier.padding(end = 2.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(area.title, color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text(area.subtitle, color = n.muted, fontSize = 12.sp)
            }
            Text("6개 질문 통합", color = n.cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        if (report != null) {
            NeonReportOverview(report.title, report.art, report.answered, report.total, sample = false,
                signatureSeed = assessmentReportSignatureSeed(report))
            val professional = AssessmentReportTabs(connection = connection, resultId = report.id,
                preview = false, accent = accent)
            AssessmentReportContent(report, professional, area.questions.map { it.title })
            if (professional) {
                if (area.route == 114) NbtiActualProfessionalReport(report, area)
                ProfessionalSampleReportGoal(area)
            } else if (area.route == 114) {
                NbtiSampleReportGoal()
            }
        } else {
            NeonPanel(accent = n.cyan) {
                Text("아직 저장된 검사 결과가 없습니다.", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("해당 검사를 완료하면 6개 질문이 함께 포함된 일반·전문 리포트를 확인할 수 있습니다.",
                    color = n.muted, fontSize = 13.sp, lineHeight = 20.sp)
            }
            NeonPanel(accent = accent) {
                Text("하나의 리포트에서 다루는 질문", color = n.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                area.questions.forEachIndexed { index, item ->
                    Text("${index + 1}. ${item.title}", color = n.muted, fontSize = 13.sp, lineHeight = 19.sp)
                }
            }
        }
    }
}


@Composable
private fun NbtiSampleReportGoal() {
    val n = NeonAssessmentDesign
    NeonPanel(accent = n.violet) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("샘플 리포트 목표", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "아래는 NBTI 일반 리포트가 지향할 문체와 구성의 예시입니다. 비율은 형식 설명을 위한 가상 수치이며 실제 검사 결과가 아닙니다.",
                color = n.muted, fontSize = 12.sp, lineHeight = 18.sp
            )
            CuriosityReportCatalog.nbtiSampleGoals.forEachIndexed { index, goal ->
                val question = CuriosityReportCatalog.question(goal.questionId)
                NeonPanel(accent = n.violet) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(question?.title ?: "주제 ${index + 1}", color = n.ink,
                            fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                        goal.exampleType?.let { type ->
                            Text("대표 유형 예시 · $type", color = n.violet, fontSize = 12.sp,
                                lineHeight = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            goal.metrics.joinToString("  ·  ") { "${it.label} ${it.percent}%" },
                            color = n.cyan, fontSize = 11.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold
                        )
                        Text(goal.body, color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
                    }
                }
            }
        }
    }
}

/** Temporary reference, shown only under the saved report's professional tab in route 137. */
@Composable
private fun ProfessionalSampleReportGoal(area: CuriosityReportArea) {
    val n = NeonAssessmentDesign
    val goals = CuriosityProfessionalReportGoals.forRoute(area.route)
    if (goals.isEmpty()) return
    NeonPanel(accent = n.violet) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("완성 리포트 목표", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("임시 비교용 가상 예시 · 실제 나의 검사 결과가 아닙니다.", color = n.cyan,
                fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            Text("아래 유형·지표·비율은 문체와 구성 목표를 보여 주는 가상의 값입니다. 진단이나 인구 평균, 실제 전문가 검토 결과가 아니며 저장·채점에 사용하지 않습니다.",
                color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
            goals.forEachIndexed { index, goal ->
                val title = goal.questionId?.let { CuriosityReportCatalog.question(it)?.title }
                    ?: "전문가 소견 (자동 생성 해석 예시)"
                NeonPanel(accent = n.violet) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("${index + 1}. $title", color = n.ink,
                            fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                        goal.body.split("\n\n").forEach { paragraph ->
                            Text(paragraph, color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
                        }
                    }
                }
            }
        }
    }
}

/** Trial result from the current user's verified saved NBTI answers; never persisted. */
@Composable
private fun NbtiActualProfessionalReport(report: ArchivedAssessmentReport, area: CuriosityReportArea) {
    val n = NeonAssessmentDesign
    val actual = remember(report) { NbtiCuriosityProfessionalReport.generate(report) }
    NeonPanel(accent = n.cyan) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("NBTI 실제 전문 분석", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("시험 출력 · 현재 보관 기록의 응답을 분석한 결과입니다. 아래 완성 리포트 목표와 항목별로 비교하세요.",
                color = n.cyan, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            if (actual == null) {
                Text("이 저장 결과에서 현재 질문은행과 일치하는 원래 응답 전체를 확인할 수 없습니다. 기존 리포트는 유지되며, 현재 NBTI 검사를 완료하면 개인화 시험 분석을 확인할 수 있습니다.",
                    color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
            } else {
                Text("비율은 -2~2의 실제 선호 평균을 0~100의 상대적 축 위치로 환산한 값이며 인구 백분위나 유형 확률이 아닙니다.",
                    color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                val goals = CuriosityProfessionalReportGoals.forRoute(area.route)
                actual.forEachIndexed { index, item ->
                    val title = item.questionId?.let { CuriosityReportCatalog.question(it)?.title }
                        ?: "전문가 소견 (자동 생성 종합 해석)"
                    val length = item.paragraphs.sumOf { it.length }
                    val goalLength = goals.getOrNull(index)?.body?.replace("\n", "")?.length
                    NeonPanel(accent = n.cyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("${index + 1}. $title", color = n.ink, fontSize = 14.sp,
                                lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                            Text("실제 ${length}자" + (goalLength?.let { " · 목표 ${it}자" } ?: ""),
                                color = n.cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            item.paragraphs.forEach { paragraph ->
                                Text(paragraph, color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
