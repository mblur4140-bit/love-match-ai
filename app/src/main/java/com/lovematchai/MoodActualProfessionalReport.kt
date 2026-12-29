// App page: 테스트검사 (137) — 118 우울감·기분 변화 전문 시험
package com.lovematchai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun MoodActualProfessionalReport(report: ArchivedAssessmentReport, area: CuriosityReportArea) {
    val n = NeonAssessmentDesign
    val baseline = remember(report) { MoodCuriosityProfessionalReport.generate(report) }
    var answers by remember(report.id) { mutableStateOf<Map<String, Int?>>(emptyMap()) }
    var applied by remember(report.id) { mutableStateOf<Map<String, Int?>>(emptyMap()) }
    var step by remember(report.id) { mutableIntStateOf(-1) }
    val actual = remember(report, applied) { if (baseline != null && applied.isNotEmpty())
        MoodCuriosityProfessionalReport.generate(report, applied) else baseline }
    val recordedDate = remember(report.createdAt) { SimpleDateFormat("yyyy.MM.dd", Locale.KOREA).format(Date(report.createdAt)) }
    val questions = MoodLifeContextBank.questions
    val findings = remember(answers) { MoodLifeContextBank.analyze(answers).orEmpty() }
    val appliedFindings = remember(applied) { MoodLifeContextBank.analyze(applied).orEmpty() }

    NeonPanel(accent = n.cyan) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("우울감·기분 변화 실제 전문 분석", color = n.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("시험 출력 · 기존 검사일 $recordedDate · 당시 최근 2주 자기보고", color = n.cyan,
                fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            if (actual == null) {
                Text("현재 19문항과 일치하는 전체 원래 응답을 확인할 수 없습니다. 기존 리포트는 유지되며, 현재 검사를 완료하면 이 전문 분석을 볼 수 있습니다.",
                    color = n.muted, fontSize = 13.sp, lineHeight = 20.sp)
            } else {
                if (actual.safety != MoodCuriosityProfessionalReport.Safety.NO) {
                    NeonPanel(accent = n.violet) {
                        Text("안전 확인이 먼저입니다", color = n.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("기존 리포트의 안전 안내를 먼저 확인하세요. 지금 스스로 안전을 지키기 어렵다면 혼자 있지 말고 믿을 만한 사람에게 바로 알리고 즉시 응급 도움을 요청하세요.",
                            color = n.ink, fontSize = 13.sp, lineHeight = 20.sp)
                    }
                }
                Text("기본 18개 빈도 문항과 별도의 안전 질문을 사용합니다. 빈도는 실제 선택 날짜 범주이며 안전 응답은 그래프·점수에 포함하지 않습니다.",
                    color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                NeonPanel(accent = n.violet) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("생활 모습 심층 분석", color = n.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("8개 지표 · 24개 선택 문항. 지금부터 최근 2주를 기준으로 답합니다. 기존 검사 당시와 기간이 다를 수 있어 두 자료를 합산하거나 시간 변화로 해석하지 않습니다. 응답은 이 화면에서만 사용하고 보관함에 저장하지 않습니다.",
                            color = n.muted, fontSize = 12.sp, lineHeight = 19.sp)
                        if (applied.isNotEmpty()) Text("적용된 지표 ${appliedFindings.size}/8개", color = n.cyan, fontSize = 12.sp)
                        when {
                            step < 0 -> {
                                MoodLifeContextBank.blocks.forEach { block ->
                                    val answered = (block.start until block.endExclusive).count { answers.containsKey(questions[it].id) }
                                    TextButton(onClick = {
                                        step = (block.start until block.endExclusive).firstOrNull {
                                            !answers.containsKey(questions[it].id)
                                        } ?: block.start
                                    }, modifier = Modifier.fillMaxWidth()) {
                                        Text("${block.title} · $answered/6 문항", color = n.cyan, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (answers.isNotEmpty()) {
                                    TextButton(onClick = { applied = answers; step = questions.size }) {
                                        Text("현재 응답 적용 · ${findings.size}개 지표", color = n.cyan)
                                    }
                                    TextButton(onClick = { answers = emptyMap(); applied = emptyMap(); step = -1 }) {
                                        Text("보강 응답 지우기", color = n.muted)
                                    }
                                }
                            }
                            step >= questions.size -> {
                                Text(if (appliedFindings.isEmpty()) "유효 응답 세 개가 모두 확보된 지표가 없습니다. 기존 분석을 유지합니다."
                                    else "완료된 지표의 중앙 날짜 범주를 적용했습니다.", color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
                                TextButton(onClick = { step = -1 }) { Text("다른 영역 추가 / 답 수정", color = n.cyan) }
                                TextButton(onClick = { answers = emptyMap(); applied = emptyMap(); step = -1 }) { Text("보강 응답 지우기", color = n.muted) }
                            }
                            else -> {
                                val question = questions[step]
                                val block = requireNotNull(MoodLifeContextBank.blockFor(step))
                                Text("${block.title} · ${step-block.start+1}/6", color = n.cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(question.prompt, color = n.ink, fontSize = 15.sp, lineHeight = 23.sp, fontWeight = FontWeight.Bold)
                                val choices = MoodLifeContextBank.categoryLabels.mapIndexed { i, label -> i to label } +
                                    listOf(null to "해당 상황 없음 / 잘 모르겠어요")
                                choices.forEach { (value, title) ->
                                    val selected = answers.containsKey(question.id) && answers[question.id] == value
                                    TextButton(onClick = {
                                        answers = answers + (question.id to value)
                                        if (step + 1 >= block.endExclusive) { applied = answers; step = questions.size }
                                        else step += 1
                                    }, modifier = Modifier.fillMaxWidth()) {
                                        Text((if (selected) "✓ " else "") + title, color = if (selected) n.cyan else n.ink, fontSize = 14.sp)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(onClick = { step -= 1 }, enabled = step > block.start) { Text("이전 질문", color = n.violet) }
                                    TextButton(onClick = { step = -1 }) { Text("영역 선택", color = n.muted) }
                                }
                                TextButton(onClick = { applied = answers; step = questions.size }, enabled = answers.isNotEmpty()) {
                                    Text("현재까지 적용 · ${findings.size}개 지표", color = n.cyan)
                                }
                            }
                        }
                    }
                }
                val goals = CuriosityProfessionalReportGoals.forRoute(area.route)
                actual.items.forEachIndexed { index, item ->
                    val title = item.questionId?.let { CuriosityReportCatalog.question(it)?.title }
                        ?: "전문가 소견 (자동 생성 종합 해석)"
                    val length = item.paragraphs.sumOf { it.length }
                    val sampleLength = goals.getOrNull(index)?.body?.let(CuriosityReportSamplePolicy::bodyLength)
                    NeonPanel(accent = n.cyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("${index+1}. $title", color = n.ink, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                            Text(CuriosityReportSamplePolicy.actualLabel(length, sampleLength, CuriosityReportSamplePolicy.professionalGuide(index)),
                                color = n.cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            item.paragraphs.forEachIndexed { paragraphIndex, paragraph ->
                                Text(paragraph, color = n.muted, fontSize = 13.sp, lineHeight = 21.sp)
                                if (paragraphIndex == 0) TrialQuestionReferences(item.references)
                            }
                        }
                    }
                }
            }
        }
    }
}
