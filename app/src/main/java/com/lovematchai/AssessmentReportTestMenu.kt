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
internal fun AssessmentReportTestMenuScreen(
    connection: SupabaseConnection,
    archive: AssessmentArchiveSession,
    onStartPsychopathy: () -> Unit
) {
    val n = NeonAssessmentDesign
    var selectedAreaRoute by rememberSaveable { mutableIntStateOf(-1) }
    val area = CuriosityReportCatalog.area(selectedAreaRoute)
    Theme2InterceptBack(selectedAreaRoute >= 0) { selectedAreaRoute = -1 }
    if (area != null) {
        CuriosityReportAreaPage(connection, archive, area, onStartPsychopathy)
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
    area: CuriosityReportArea,
    onStartPsychopathy: () -> Unit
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
        if (area.route == 116) {
            NeonPanel(accent = n.violet) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("실제 검사로 나만의 리포트 확인하기", color = n.ink,
                        fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("검사를 완료하면 이 화면으로 돌아와 저장된 일반·전문 리포트를 확인할 수 있습니다.",
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    NeonAction("실제 검사하기", onStartPsychopathy, Modifier.fillMaxWidth())
                }
            }
        }
        if (report != null) {
            NeonReportOverview(report.title, report.art, report.answered, report.total, sample = false,
                signatureSeed = assessmentReportSignatureSeed(report))
            val professional = AssessmentReportTabs(connection = connection, resultId = report.id,
                preview = false, accent = accent)
            AssessmentReportContent(report, professional, area.questions.map { it.title }, showTrialQuestionReferences = true)
            if (professional) {
                if (area.route == 114) NbtiActualProfessionalReport(report, area)
                if (area.route == 115) AdhdActualProfessionalReport(report, area)
                if (area.route == 118) MoodActualProfessionalReport(report, area)
                if (area.route in DraftTrialNarratives.routes) DraftTrialNarrativePage(report, area)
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
            Text("일반 리포트 참고 샘플", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "아래는 NBTI 일반 리포트의 문체와 구성 참고 예시입니다. 비율은 가상 수치이며 실제 검사 결과가 아닙니다.",
                color = n.muted, fontSize = 12.sp, lineHeight = 18.sp
            )
            Text(CuriosityReportSamplePolicy.advisoryNotice, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
            CuriosityReportCatalog.nbtiSampleGoals.forEachIndexed { index, goal ->
                val question = CuriosityReportCatalog.question(goal.questionId)
                NeonPanel(accent = n.violet) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(question?.title ?: "주제 ${index + 1}", color = n.ink,
                            fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                        Text(CuriosityReportSamplePolicy.sampleLabel(goal.body, CuriosityReportSamplePolicy.generalGuide),
                            color = n.cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
            Text("전문 리포트 참고 샘플", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("임시 비교용 가상 예시 · 실제 나의 검사 결과가 아닙니다.", color = n.cyan,
                fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            Text("아래 유형·지표·비율은 문체와 구성의 참고 예시를 보여 주는 가상의 값입니다. 진단이나 인구 평균, 실제 전문가 검토 결과가 아니며 저장·채점에 사용하지 않습니다.",
                color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
            Text(CuriosityReportSamplePolicy.advisoryNotice, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
            goals.forEachIndexed { index, goal ->
                val title = goal.questionId?.let { CuriosityReportCatalog.question(it)?.title }
                    ?: "전문가 소견 (자동 생성 해석 예시)"
                NeonPanel(accent = n.violet) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("${index + 1}. $title", color = n.ink,
                            fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                        Text(CuriosityReportSamplePolicy.sampleLabel(goal.body, CuriosityReportSamplePolicy.professionalGuide(index)),
                            color = n.cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
private fun AdhdActualProfessionalReport(report: ArchivedAssessmentReport, area: CuriosityReportArea) {
    val n = NeonAssessmentDesign
    val baseline = remember(report) { AdhdCuriosityProfessionalReport.generate(report) }
    val questionCount = AdhdLifeContextBank.questions.size
    // Trial only; optional answers never enter the original report archive.
    var lifeAnswers by remember(report.id) { mutableStateOf<Map<String, Int?>>(emptyMap()) }
    var appliedAnswers by remember(report.id) { mutableStateOf<Map<String, Int?>>(emptyMap()) }
    var lifeStep by remember(report.id) { mutableIntStateOf(-1) }
    val actual = remember(report, appliedAnswers) {
        if (appliedAnswers.isNotEmpty() && baseline != null)
            AdhdCuriosityProfessionalReport.generate(report, appliedAnswers)
        else baseline
    }
    NeonPanel(accent = n.cyan) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ADHD 실제 전문 분석", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("시험 출력 · 30개 생활 응답을 근거로 한 자기이해 리포트", color = n.cyan,
                fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            if (actual == null) {
                Text("이 저장 결과에서 현재 질문은행과 일치하는 원래 응답 전체를 확인할 수 없습니다. 기존 리포트는 유지되며, 현재 ADHD 검사를 완료하면 개인화 시험 분석을 확인할 수 있습니다.",
                    color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
            } else {
                Text("기존 비율은 0~4 응답의 척도 내 위치입니다. ADHD 진단 확률이나 일반 인구 백분위가 아닙니다.",
                    color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                AdhdLifeContextSurvey(
                    step = lifeStep,
                    answers = lifeAnswers,
                    appliedAnswers = appliedAnswers,
                    appliedHasChanges = actual != baseline,
                    onStartBlock = { block ->
                        lifeStep = (block.start until block.endExclusive).firstOrNull {
                            !lifeAnswers.containsKey(AdhdLifeContextBank.questions[it].id)
                        } ?: block.start
                    },
                    onAnswer = { answer ->
                        val question = AdhdLifeContextBank.questions.getOrNull(lifeStep)
                        val block = AdhdLifeContextBank.blockFor(lifeStep)
                        if (question != null && block != null) {
                            lifeAnswers = lifeAnswers + (question.id to answer)
                            if (lifeStep + 1 >= block.endExclusive) {
                                appliedAnswers = lifeAnswers
                                lifeStep = questionCount
                            } else lifeStep += 1
                        }
                    },
                    onPrevious = {
                        val block = AdhdLifeContextBank.blockFor(lifeStep)
                        if (block != null && lifeStep > block.start) lifeStep -= 1
                    },
                    onChooseBlock = { lifeStep = -1 },
                    onApply = { appliedAnswers = lifeAnswers; lifeStep = questionCount },
                    onCancel = { lifeAnswers = emptyMap(); appliedAnswers = emptyMap(); lifeStep = -1 }
                )
                if (appliedAnswers.isNotEmpty()) {
                    Text("추가 생활지표는 최근 3개월의 0~3 빈도 응답을 최대점 대비 비율로 나타냅니다. 각 지표에 유효 응답 3개가 필요하며 모름·해당 없음은 제외합니다. 높은 비율이 항상 어려움을 뜻하지 않습니다.",
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
                val goals = CuriosityProfessionalReportGoals.forRoute(area.route)
                actual.forEachIndexed { index, item ->
                    val title = item.questionId?.let { CuriosityReportCatalog.question(it)?.title }
                        ?: "전문가 소견 (자동 생성 종합 해석)"
                    val length = item.paragraphs.sumOf { it.length }
                    val sampleLength = goals.getOrNull(index)?.body?.let(CuriosityReportSamplePolicy::bodyLength)
                    NeonPanel(accent = n.cyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("${index + 1}. $title", color = n.ink, fontSize = 14.sp,
                                lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                            Text(CuriosityReportSamplePolicy.actualLabel(length, sampleLength, CuriosityReportSamplePolicy.professionalGuide(index)),
                                color = n.cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            item.paragraphs.forEachIndexed { paragraphIndex, paragraph ->
                                Text(paragraph, color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
                                if (paragraphIndex == 0) { TrialQuestionReferences(item.references) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PsychopathyActualProfessionalReport(report: ArchivedAssessmentReport, area: CuriosityReportArea,
    showQuestionReferences: Boolean = false) {
    val n = NeonAssessmentDesign
    val baseline = remember(report) { PsychopathyCuriosityProfessionalReport.generate(report) }
    val questionCount = PsychopathyLifeContextBank.questions.size
    // Trial only; optional answers never enter the original report archive.
    var lifeAnswers by remember(report.id) { mutableStateOf<Map<String, Int?>>(emptyMap()) }
    var appliedAnswers by remember(report.id) { mutableStateOf<Map<String, Int?>>(emptyMap()) }
    var lifeStep by remember(report.id) { mutableIntStateOf(-1) }
    val actual = remember(report, appliedAnswers) {
        if (appliedAnswers.isNotEmpty() && baseline != null)
            PsychopathyCuriosityProfessionalReport.generate(report, appliedAnswers)
        else baseline
    }
    NeonPanel(accent = n.cyan) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("사이코패스 성향 실제 전문 분석", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("시험 출력 · 35개 생활 응답을 근거로 한 자기이해 리포트", color = n.cyan,
                fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            if (actual == null) {
                Text("이 저장 결과에서 현재 질문은행과 일치하는 원래 응답 전체를 확인할 수 없습니다. 기존 리포트는 유지되며, 현재 사이코패스 성향 검사를 완료하면 개인화 시험 분석을 확인할 수 있습니다.",
                    color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
            } else {
                Text("기존 비율은 0~4 응답의 척도 내 위치입니다. 임상 진단 확률이나 일반 인구 백분위·위험도 수치가 아닙니다.",
                    color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                PsychopathyLifeContextSurvey(
                    step = lifeStep,
                    answers = lifeAnswers,
                    appliedAnswers = appliedAnswers,
                    appliedHasChanges = actual != baseline,
                    onStartBlock = { block ->
                        lifeStep = (block.start until block.endExclusive).firstOrNull {
                            !lifeAnswers.containsKey(PsychopathyLifeContextBank.questions[it].id)
                        } ?: block.start
                    },
                    onAnswer = { answer ->
                        val question = PsychopathyLifeContextBank.questions.getOrNull(lifeStep)
                        val block = PsychopathyLifeContextBank.blockFor(lifeStep)
                        if (question != null && block != null) {
                            lifeAnswers = lifeAnswers + (question.id to answer)
                            if (lifeStep + 1 >= block.endExclusive) {
                                appliedAnswers = lifeAnswers
                                lifeStep = questionCount
                            } else lifeStep += 1
                        }
                    },
                    onPrevious = {
                        val block = PsychopathyLifeContextBank.blockFor(lifeStep)
                        if (block != null && lifeStep > block.start) lifeStep -= 1
                    },
                    onChooseBlock = { lifeStep = -1 },
                    onApply = { appliedAnswers = lifeAnswers; lifeStep = questionCount },
                    onCancel = { lifeAnswers = emptyMap(); appliedAnswers = emptyMap(); lifeStep = -1 }
                )
                if (appliedAnswers.isNotEmpty()) {
                    Text("추가 생활지표는 최근 3개월의 0~3 빈도 응답을 최대점 대비 비율로 나타냅니다. 각 지표에 유효 응답 3개가 필요하며 모름·해당 없음은 제외합니다. 높은 비율이 항상 어려움을 뜻하지 않습니다.",
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
                val goals = CuriosityProfessionalReportGoals.forRoute(area.route)
                actual.forEachIndexed { index, item ->
                    val title = item.questionId?.let { CuriosityReportCatalog.question(it)?.title }
                        ?: "전문가 소견 (자동 생성 종합 해석)"
                    val length = item.paragraphs.sumOf { it.length }
                    val sampleLength = goals.getOrNull(index)?.body?.let(CuriosityReportSamplePolicy::bodyLength)
                    NeonPanel(accent = n.cyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("${index + 1}. $title", color = n.ink, fontSize = 14.sp,
                                lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                            Text(CuriosityReportSamplePolicy.actualLabel(length, sampleLength, CuriosityReportSamplePolicy.professionalGuide(index)),
                                color = n.cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            item.paragraphs.forEachIndexed { paragraphIndex, paragraph ->
                                Text(paragraph, color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
                                if (paragraphIndex == 0) { if (showQuestionReferences) TrialQuestionReferences(item.references) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NbtiActualProfessionalReport(report: ArchivedAssessmentReport, area: CuriosityReportArea) {
    val n = NeonAssessmentDesign
    val baseline = remember(report) { NbtiCuriosityProfessionalReport.generate(report) }
    val questionCount = NbtiLifeContextBank.questions.size
    // Deliberately memory-only: the supplement belongs to the active trial view, not the archive.
    var lifeAnswers by remember(report.id) { mutableStateOf<Map<String, Int?>>(emptyMap()) }
    var appliedAnswers by remember(report.id) { mutableStateOf<Map<String, Int?>>(emptyMap()) }
    var lifeStep by remember(report.id) { mutableIntStateOf(-1) }
    val actual = remember(report, appliedAnswers) {
        if (appliedAnswers.isNotEmpty() && baseline != null)
            NbtiCuriosityProfessionalReport.generate(report, appliedAnswers)
        else baseline
    }
    NeonPanel(accent = n.cyan) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("NBTI 실제 전문 분석", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("시험 출력 · 현재 보관 기록의 응답을 분석한 결과입니다. 아래 가상 참고 샘플과 항목별로 비교하세요.",
                color = n.cyan, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            if (actual == null) {
                Text("이 저장 결과에서 현재 질문은행과 일치하는 원래 응답 전체를 확인할 수 없습니다. 기존 리포트는 유지되며, 현재 NBTI 검사를 완료하면 개인화 시험 분석을 확인할 수 있습니다.",
                    color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
            } else {
                Text("비율은 -2~2의 실제 선호 평균을 0~100의 상대적 축 위치로 환산한 값이며 인구 백분위나 유형 확률이 아닙니다.",
                    color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                NbtiLifeContextSurvey(
                    step = lifeStep,
                    answers = lifeAnswers,
                    appliedAnswers = appliedAnswers,
                    appliedHasChanges = actual != baseline,
                    onStartBlock = { block ->
                        lifeStep = (block.start until block.endExclusive).firstOrNull {
                            !lifeAnswers.containsKey(NbtiLifeContextBank.questions[it].id)
                        } ?: block.start
                    },
                    onAnswer = { answer ->
                        val question = NbtiLifeContextBank.questions.getOrNull(lifeStep)
                        val block = NbtiLifeContextBank.blockFor(lifeStep)
                        if (question != null && block != null) {
                            lifeAnswers = lifeAnswers + (question.id to answer)
                            if (lifeStep + 1 >= block.endExclusive) {
                                appliedAnswers = lifeAnswers
                                lifeStep = questionCount
                            } else lifeStep += 1
                        }
                    },
                    onPrevious = {
                        val block = NbtiLifeContextBank.blockFor(lifeStep)
                        if (block != null && lifeStep > block.start) lifeStep -= 1
                    },
                    onChooseBlock = { lifeStep = -1 },
                    onApply = { appliedAnswers = lifeAnswers; lifeStep = questionCount },
                    onCancel = { lifeAnswers = emptyMap(); appliedAnswers = emptyMap(); lifeStep = -1 }
                )
                if (appliedAnswers.isNotEmpty()) {
                    Text("생활 지표 비율은 ${questionCount}개 선택 보강 문항의 0~3 빈도 척도 위치입니다. 각 지표는 3개 유효 답이 있을 때만 계산하며, 타인이 평가한 점수나 진단 기준은 아닙니다.",
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
                val goals = CuriosityProfessionalReportGoals.forRoute(area.route)
                actual.forEachIndexed { index, item ->
                    val title = item.questionId?.let { CuriosityReportCatalog.question(it)?.title }
                        ?: "전문가 소견 (자동 생성 종합 해석)"
                    val length = item.paragraphs.sumOf { it.length }
                    val sampleLength = goals.getOrNull(index)?.body?.let(CuriosityReportSamplePolicy::bodyLength)
                    NeonPanel(accent = n.cyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("${index + 1}. $title", color = n.ink, fontSize = 14.sp,
                                lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                            Text(CuriosityReportSamplePolicy.actualLabel(length, sampleLength, CuriosityReportSamplePolicy.professionalGuide(index)),
                                color = n.cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            item.paragraphs.forEachIndexed { paragraphIndex, paragraph ->
                                Text(paragraph, color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
                                if (paragraphIndex == 0) { TrialQuestionReferences(item.references) }
                            }
                        }
                    }
                }
            }
        }
    }
}


/** Optional experimental supplement. It does not create a saved assessment or change access. */
@Composable
private fun NbtiLifeContextSurvey(
    step: Int,
    answers: Map<String, Int?>,
    appliedAnswers: Map<String, Int?>,
    appliedHasChanges: Boolean,
    onStartBlock: (NbtiLifeContextBank.Block) -> Unit,
    onAnswer: (Int?) -> Unit,
    onPrevious: () -> Unit,
    onChooseBlock: () -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    val n = NeonAssessmentDesign
    val questions = NbtiLifeContextBank.questions
    val totalFacets = NbtiLifeContextBank.Facet.values().size
    val findings = remember(answers) { NbtiLifeContextBank.analyze(answers).orEmpty() }
    val appliedFindings = remember(appliedAnswers) { NbtiLifeContextBank.analyze(appliedAnswers).orEmpty() }
    NeonPanel(accent = n.violet) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("생활 모습 심층 분석", color = n.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("${totalFacets}개 세부 지표 · ${questions.size}개 생활 장면. 원하는 영역만 골라 응답하세요.",
                color = n.muted, fontSize = 12.sp, lineHeight = 19.sp)
            if (appliedAnswers.isNotEmpty()) {
                Text("유효 근거 확보 ${appliedFindings.size}/${totalFacets}개",
                    color = n.cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            when {
                step < 0 -> {
                    Text("선택 사항입니다. 보강 응답은 이 시험 화면에서만 사용하며 나가면 사라집니다. 기존 검사 기록에는 저장하지 않습니다.",
                        color = n.muted, fontSize = 12.sp, lineHeight = 19.sp)
                    NbtiLifeContextBank.blocks.forEach { block ->
                        val answered = (block.start until block.endExclusive).count { answers.containsKey(questions[it].id) }
                        TextButton(onClick = { onStartBlock(block) }, modifier = Modifier.fillMaxWidth()) {
                            Text("${block.title} · ${answered}/${block.endExclusive - block.start} 문항",
                                color = n.cyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (answers.isNotEmpty()) {
                        TextButton(onClick = onApply) { Text("현재 응답 분석에 적용 · 근거 ${findings.size}개", color = n.cyan) }
                        TextButton(onClick = onCancel) { Text("보강 응답 지우기", color = n.muted) }
                    }
                }
                step >= questions.size -> {
                    Text(when {
                        appliedHasChanges -> "근거가 충족된 해석을 실제 전문 분석에 적용했습니다."
                        appliedFindings.isNotEmpty() -> "응답한 지표는 확인했지만 조합에 필요한 다른 지표가 부족해 기존 분석을 유지합니다."
                        else -> "유효 응답 3개를 확보한 지표가 없어 기존 분석을 유지합니다."
                    },
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    TextButton(onClick = onChooseBlock) { Text("다른 영역 추가 / 답 수정", color = n.cyan) }
                    TextButton(onClick = onCancel) { Text("보강 응답 지우기", color = n.muted) }
                }
                else -> {
                    val question = questions[step]
                    val block = requireNotNull(NbtiLifeContextBank.blockFor(step))
                    Text("${block.title} · ${step - block.start + 1}/${block.endExclusive - block.start} · ${question.context}",
                        color = n.cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("최근 3개월에 해당 상황이 있었을 때 얼마나 자주 그랬나요?",
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    Text(question.prompt, color = n.ink, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 23.sp)
                    NbtiLifeContextBank.choices.forEach { choice ->
                        val selected = answers.containsKey(question.id) && answers[question.id] == choice.score
                        TextButton(onClick = { onAnswer(choice.score) }, modifier = Modifier.fillMaxWidth()) {
                            Text((if (selected) "✓ " else "") + choice.label,
                                color = if (selected) n.cyan else n.ink, fontSize = 14.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onPrevious, enabled = step > block.start) { Text("이전 질문", color = n.violet) }
                        TextButton(onClick = onChooseBlock) { Text("영역 선택", color = n.muted) }
                    }
                    TextButton(onClick = onApply, enabled = answers.isNotEmpty()) {
                        Text("현재까지 적용 · 근거 ${findings.size}개", color = n.cyan)
                    }
                }
            }
        }
    }
}

/** Optional experimental supplement. It does not create a saved assessment or change access. */
@Composable
private fun AdhdLifeContextSurvey(
    step: Int,
    answers: Map<String, Int?>,
    appliedAnswers: Map<String, Int?>,
    appliedHasChanges: Boolean,
    onStartBlock: (AdhdLifeContextBank.Block) -> Unit,
    onAnswer: (Int?) -> Unit,
    onPrevious: () -> Unit,
    onChooseBlock: () -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    val n = NeonAssessmentDesign
    val questions = AdhdLifeContextBank.questions
    val totalFacets = AdhdLifeContextBank.Facet.values().size
    val findings = remember(answers) { AdhdLifeContextBank.analyze(answers).orEmpty() }
    val appliedFindings = remember(appliedAnswers) { AdhdLifeContextBank.analyze(appliedAnswers).orEmpty() }
    NeonPanel(accent = n.violet) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("ADHD 생활 모습 심층 분석", color = n.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("${totalFacets}개 세부 지표 · ${questions.size}개 생활 장면. 원하는 영역만 골라 응답하세요.",
                color = n.muted, fontSize = 12.sp, lineHeight = 19.sp)
            if (appliedAnswers.isNotEmpty()) {
                Text("유효 생활지표 ${appliedFindings.size}/${totalFacets}개",
                    color = n.cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            when {
                step < 0 -> {
                    Text("선택 사항입니다. 최근 3개월의 생활 상황을 떠올려 답하세요. 보강 응답은 이 시험 화면에서만 사용하며 나가면 사라집니다. 기존 검사 기록에는 저장하지 않습니다.",
                        color = n.muted, fontSize = 12.sp, lineHeight = 19.sp)
                    AdhdLifeContextBank.blocks.forEach { block ->
                        val answered = (block.start until block.endExclusive).count { answers.containsKey(questions[it].id) }
                        TextButton(onClick = { onStartBlock(block) }, modifier = Modifier.fillMaxWidth()) {
                            Text("${block.title} · ${answered}/${block.endExclusive - block.start} 문항",
                                color = n.cyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (answers.isNotEmpty()) {
                        TextButton(onClick = onApply) { Text("현재 응답 분석에 적용 · 근거 ${findings.size}개", color = n.cyan) }
                        TextButton(onClick = onCancel) { Text("보강 응답 지우기", color = n.muted) }
                    }
                }
                step >= questions.size -> {
                    Text(when {
                        appliedHasChanges -> "근거가 충족된 해석을 실제 전문 분석에 적용했습니다."
                        appliedFindings.isNotEmpty() -> "확인한 지표를 비교했지만 추가 해석할 내용은 아직 없습니다."
                        else -> "유효 응답 3개를 확보한 지표가 없어 기존 분석을 유지합니다."
                    },
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    TextButton(onClick = onChooseBlock) { Text("다른 영역 추가 / 답 수정", color = n.cyan) }
                    TextButton(onClick = onCancel) { Text("보강 응답 지우기", color = n.muted) }
                }
                else -> {
                    val question = questions[step]
                    val block = requireNotNull(AdhdLifeContextBank.blockFor(step))
                    Text("${block.title} · ${step - block.start + 1}/${block.endExclusive - block.start} · ${question.context}",
                        color = n.cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("최근 3개월에 해당 상황이 있었을 때 얼마나 자주 그랬나요?",
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    Text(question.prompt, color = n.ink, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 23.sp)
                    AdhdLifeContextBank.choices.forEach { choice ->
                        val selected = answers.containsKey(question.id) && answers[question.id] == choice.score
                        TextButton(onClick = { onAnswer(choice.score) }, modifier = Modifier.fillMaxWidth()) {
                            Text((if (selected) "✓ " else "") + choice.label,
                                color = if (selected) n.cyan else n.ink, fontSize = 14.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onPrevious, enabled = step > block.start) { Text("이전 질문", color = n.violet) }
                        TextButton(onClick = onChooseBlock) { Text("영역 선택", color = n.muted) }
                    }
                    TextButton(onClick = onApply, enabled = answers.isNotEmpty()) {
                        Text("현재까지 적용 · 근거 ${findings.size}개", color = n.cyan)
                    }
                }
            }
        }
    }
}

/** Optional experimental supplement. It does not create a saved assessment or change access. */
@Composable
private fun PsychopathyLifeContextSurvey(
    step: Int,
    answers: Map<String, Int?>,
    appliedAnswers: Map<String, Int?>,
    appliedHasChanges: Boolean,
    onStartBlock: (PsychopathyLifeContextBank.Block) -> Unit,
    onAnswer: (Int?) -> Unit,
    onPrevious: () -> Unit,
    onChooseBlock: () -> Unit,
    onApply: () -> Unit,
    onCancel: () -> Unit
) {
    val n = NeonAssessmentDesign
    val questions = PsychopathyLifeContextBank.questions
    val totalFacets = PsychopathyLifeContextBank.Facet.values().size
    val findings = remember(answers) { PsychopathyLifeContextBank.analyze(answers).orEmpty() }
    val appliedFindings = remember(appliedAnswers) { PsychopathyLifeContextBank.analyze(appliedAnswers).orEmpty() }
    NeonPanel(accent = n.violet) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("사이코패스 성향 생활 모습 심층 분석", color = n.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("${totalFacets}개 세부 지표 · ${questions.size}개 생활 장면. 원하는 영역만 골라 응답하세요.",
                color = n.muted, fontSize = 12.sp, lineHeight = 19.sp)
            if (appliedAnswers.isNotEmpty()) {
                Text("유효 생활지표 ${appliedFindings.size}/${totalFacets}개",
                    color = n.cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            when {
                step < 0 -> {
                    Text("선택 사항입니다. 최근 3개월의 생활 상황을 떠올려 답하세요. 보강 응답은 이 시험 화면에서만 사용하며 나가면 사라집니다. 기존 검사 기록에는 저장하지 않습니다.",
                        color = n.muted, fontSize = 12.sp, lineHeight = 19.sp)
                    PsychopathyLifeContextBank.blocks.forEach { block ->
                        val answered = (block.start until block.endExclusive).count { answers.containsKey(questions[it].id) }
                        TextButton(onClick = { onStartBlock(block) }, modifier = Modifier.fillMaxWidth()) {
                            Text("${block.title} · ${answered}/${block.endExclusive - block.start} 문항",
                                color = n.cyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (answers.isNotEmpty()) {
                        TextButton(onClick = onApply) { Text("현재 응답 분석에 적용 · 근거 ${findings.size}개", color = n.cyan) }
                        TextButton(onClick = onCancel) { Text("보강 응답 지우기", color = n.muted) }
                    }
                }
                step >= questions.size -> {
                    Text(when {
                        appliedHasChanges -> "근거가 충족된 해석을 실제 전문 분석에 적용했습니다."
                        appliedFindings.isNotEmpty() -> "확인한 지표를 비교했지만 추가 해석할 내용은 아직 없습니다."
                        else -> "유효 응답 3개를 확보한 지표가 없어 기존 분석을 유지합니다."
                    },
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    TextButton(onClick = onChooseBlock) { Text("다른 영역 추가 / 답 수정", color = n.cyan) }
                    TextButton(onClick = onCancel) { Text("보강 응답 지우기", color = n.muted) }
                }
                else -> {
                    val question = questions[step]
                    val block = requireNotNull(PsychopathyLifeContextBank.blockFor(step))
                    Text("${block.title} · ${step - block.start + 1}/${block.endExclusive - block.start} · ${question.context}",
                        color = n.cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("최근 3개월에 해당 상황이 있었을 때 얼마나 자주 그랬나요?",
                        color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                    Text(question.prompt, color = n.ink, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 23.sp)
                    PsychopathyLifeContextBank.choices.forEach { choice ->
                        val selected = answers.containsKey(question.id) && answers[question.id] == choice.score
                        TextButton(onClick = { onAnswer(choice.score) }, modifier = Modifier.fillMaxWidth()) {
                            Text((if (selected) "✓ " else "") + choice.label,
                                color = if (selected) n.cyan else n.ink, fontSize = 14.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = onPrevious, enabled = step > block.start) { Text("이전 질문", color = n.violet) }
                        TextButton(onClick = onChooseBlock) { Text("영역 선택", color = n.muted) }
                    }
                    TextButton(onClick = onApply, enabled = answers.isNotEmpty()) {
                        Text("현재까지 적용 · 근거 ${findings.size}개", color = n.cyan)
                    }
                }
            }
        }
    }
}
