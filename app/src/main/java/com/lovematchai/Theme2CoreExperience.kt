package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pure presentation state. No question generation, persistence, scoring or ad work here. */
internal enum class Theme2CorePhase {
    LOADING, LEVELS, QUESTION, REVIEW, RESULT;
    companion object {
        fun resolve(restored: Boolean, started: Boolean, showReport: Boolean,
            questionCount: Int, answeredCount: Int, editing: Boolean = false): Theme2CorePhase = when {
            !restored -> LOADING
            showReport && questionCount > 0 && answeredCount >= questionCount -> RESULT
            !started || questionCount <= 0 -> LEVELS
            answeredCount < questionCount || editing -> QUESTION
            else -> REVIEW
        }
    }
}

internal data class Theme2QuestionUi(
    val number: Int,
    val total: Int,
    val answered: Int,
    val prompt: String,
    val context: String,
    val left: String,
    val right: String,
    val selected: Int,
    val answerOptions: List<String> = emptyList()
)

/** These composables accept only the data and actions their presentation needs. */
@Composable
internal fun Theme2CoreExperience(
    modifier: Modifier = Modifier,
    phase: Theme2CorePhase,
    completedDepth: Int,
    selectedDepth: Int,
    preparing: Boolean,
    error: String,
    question: Theme2QuestionUi?,
    report: LoveDnaReport,
    onDepth: (Int) -> Unit,
    onStart: (Int, Boolean) -> Unit,
    onAnswer: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    nextAllowed: Boolean,
    nextLabel: String,
    onReview: () -> Unit,
    onFinish: () -> Unit,
    onRetake: () -> Unit,
    onShareGeneral: () -> Unit,
    onShareProfessional: () -> Unit,
    shareBusy: Boolean,
    shareStatus: String,
    professionalContent: @Composable () -> Unit
) {
    Box(modifier.fillMaxSize()) {
        // The host renders Theme 2's scene behind this independent screen.
        when (phase) {
            Theme2CorePhase.LOADING -> Box(Modifier.fillMaxSize().padding(18.dp), contentAlignment = Alignment.Center) {
                Theme2Panel {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 3.dp, color = Theme2Design.palette.primary)
                        Text("이전 검사 기록을 확인하고 있어요.", color = Theme2Design.palette.ink)
                    }
                }
            }
            Theme2CorePhase.LEVELS -> Theme2CoreLevels(completedDepth, selectedDepth, preparing, error, onDepth, onStart)
            Theme2CorePhase.QUESTION -> if (question != null) Theme2QuestionPage(
                question, R.drawable.theme2_core, onAnswer, onPrevious, onNext, nextAllowed, nextLabel
            )
            Theme2CorePhase.REVIEW -> Theme2CoreReview(report.answeredCount, onReview, onFinish)
            Theme2CorePhase.RESULT -> Theme2CoreResults(report, onRetake, onShareGeneral, onShareProfessional, shareBusy, shareStatus, professionalContent)
        }
    }
}

@Composable
private fun Theme2CoreLevels(completedDepth: Int, selectedDepth: Int, preparing: Boolean,
    error: String, onDepth: (Int) -> Unit, onStart: (Int, Boolean) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Theme2Panel {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Theme2VectorBadge(R.drawable.theme2_core, 96.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("나의 본질", color = Theme2Design.palette.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("일상과 관계 속 나의 기본 성향을 발견해요.", color = Theme2Design.palette.muted, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
        }
        item {
            Theme2Panel {
                val labels = listOf("기본 성향" to "16문항", "관계 패턴" to "48문항", "심층 분석" to "128문항")
                labels.forEachIndexed { level, entry ->
                    val available = level <= completedDepth + 1
                    val selected = selectedDepth == level
                    OutlinedCard(onClick = { onDepth(level) }, enabled = available && !preparing,
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp,
                            if (selected) Theme2Design.palette.primary else Theme2Design.cardOutline),
                        colors = CardDefaults.outlinedCardColors(containerColor = if (selected)
                            Color(0xFFF0E6FF) else Theme2Design.cardSurface)) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Lv. ${level + 1}", color = Theme2Design.palette.primary, fontWeight = FontWeight.ExtraBold)
                            Column(Modifier.weight(1f)) {
                                Text(entry.first, color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold)
                                Text(entry.second, color = Theme2Design.palette.muted, fontSize = 12.sp)
                            }
                            Text(when { level <= completedDepth -> "완료"; !available -> "잠김"; selected -> "선택됨"; else -> "선택" },
                                color = Theme2Design.palette.muted, fontSize = 11.sp)
                        }
                    }
                }
                OutlinedButton(
                    onClick = { onStart(selectedDepth, false) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !preparing && selectedDepth in 0..2 && selectedDepth <= completedDepth + 1,
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)
                ) {
                    Text(if (preparing) "질문 준비 중…" else "검사 시작하기")
                }
                if (preparing) LinearProgressIndicator(Modifier.fillMaxWidth(),
                    color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                Text("완료한 단계에 따라 다음 단계가 열려요. 이전에 받은 문항을 고려해 새 질문을 배정하고 검사 중에는 광고를 표시하지 않아요.",
                    color = Theme2Design.palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

/** One question per screen; long text/large accessibility fonts may scroll, actions remain visible. */
@Composable
internal fun Theme2QuestionPage(question: Theme2QuestionUi, artwork: Int, onAnswer: (Int) -> Unit,
    onPrevious: () -> Unit, onNext: () -> Unit, nextAllowed: Boolean, nextLabel: String,
    modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Theme2Panel {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("나를 알아가는 중", color = Theme2Design.palette.primary,
                        fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    LinearProgressIndicator(progress = { if (question.total > 0) question.answered.toFloat() / question.total else 0f },
                        modifier = Modifier.fillMaxWidth().height(8.dp), color = Theme2Design.palette.primary,
                        trackColor = Theme2Design.palette.primarySoft)
                }
                Text("${question.number} / ${question.total}", color = Theme2Design.palette.ink,
                    fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
        key(question.number, question.prompt) {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                item {
                    Theme2Panel {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Theme2VectorBadge(artwork, 72.dp)
                            Text(appText(question.prompt), Modifier.weight(1f), color = Theme2Design.palette.ink,
                                fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        if (question.context.isNotBlank()) Text(appText(question.context), color = Theme2Design.palette.muted,
                            fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
                item { Theme2AnswerScale(question.selected, question.left, question.right, onAnswer, question.answerOptions) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPrevious, enabled = question.number > 1,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("이전") }
            Theme2GoldButton(nextLabel, onNext, Modifier.weight(1.5f), enabled = nextAllowed)
        }
    }
}

@Composable
private fun Theme2CoreReview(answered: Int, onReview: () -> Unit, onFinish: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Theme2Panel {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Theme2VectorBadge(R.drawable.theme2_inner, 148.dp) }
                Text("모든 답변을 마쳤어요", Modifier.fillMaxWidth(), color = Theme2Design.palette.ink,
                    textAlign = TextAlign.Center, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text("${answered}개 응답을 바탕으로 나의 성향을 살펴볼 시간이에요.", color = Theme2Design.palette.muted,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, lineHeight = 22.sp)
                Theme2GoldButton("나의 결과 보기", onFinish, Modifier.fillMaxWidth())
                OutlinedButton(onClick = onReview, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("답변 다시 살펴보기") }
            }
        }
    }
}

@Composable
private fun Theme2CoreResults(report: LoveDnaReport, onRetake: () -> Unit,
    onShareGeneral: () -> Unit, onShareProfessional: () -> Unit, shareBusy: Boolean, shareStatus: String, professionalContent: @Composable () -> Unit) {
    // summary -> spectrum -> axis detail, or summary -> professional report.
    var page by rememberSaveable { mutableStateOf("summary") }
    var axisIndex by rememberSaveable { mutableIntStateOf(0) }
    fun back() { page = if (page == "axis") "spectrum" else "summary" }
    Theme2InterceptBack(page != "summary") { back() }
    val standout = report.dimensions.maxByOrNull { kotlin.math.abs(it.rightPercent - 50) }
    key(page, axisIndex) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (page) {
                "summary" -> {
                    item {
                        Theme2Panel {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Theme2VectorBadge(R.drawable.theme2_inner, 144.dp) }
                            Text("나의 CORE DNA", Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                                color = Theme2Design.palette.primary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            Text(standout?.tendency ?: "나를 이해하는 새로운 발견", Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center, color = Theme2Design.palette.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("${report.answeredCount}개 응답 · ${report.dimensions.size}개 영역",
                                Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Theme2Design.palette.muted, fontSize = 12.sp)
                            if (standout != null) {
                                Text("오늘의 핵심 발견 · ${standout.dimension.title}", color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold)
                                Text(appText(standout.insight), color = Theme2Design.palette.ink, fontSize = 13.sp, lineHeight = 20.sp)
                            }
                            Text("검사 결과는 자기이해를 위한 참고이며 심리 진단이나 고정된 성격 판정이 아니에요.",
                                color = Theme2Design.palette.muted, fontSize = 11.sp, lineHeight = 17.sp)
                        }
                    }
                    item {
                        Theme2NbtiSection(report.nbtiResult, professional = false)
                    }
                    item {
                        Theme2Panel {
                            Text("성향 분석", color = Theme2Design.palette.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            report.dimensions.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }.take(3).forEach { r ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(appText(r.dimension.title), color = Theme2Design.palette.ink, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    Text("${r.rightPercent}%", color = Theme2Design.palette.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                LinearProgressIndicator(progress = { (r.rightPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(7.dp), color = Theme2Design.palette.primary,
                                    trackColor = Theme2Design.palette.primarySoft)
                            }
                            OutlinedButton(onClick = { page = "spectrum" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("전체 성향 분석") }
                            OutlinedButton(onClick = { page = "general" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("일반 리포트") }
                            OutlinedButton(onClick = { page = "professional" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("전문 리포트") }
                        }
                    }
                    item {
                        Theme2Panel {
                            OutlinedButton(onClick = onRetake, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("다시 검사하기") }
                        }
                    }
                }
                "spectrum" -> {
                    item { Theme2FeatureHeader("나의 관계 스펙트럼", "수치는 우열이 아닌 양쪽 관계 선호를 나타내요.", R.drawable.theme2_scene_archive) }
                    itemsIndexed(report.dimensions) { index, result ->
                        Theme2Panel {
                            Row(Modifier.fillMaxWidth().clickable { axisIndex = index; page = "axis" },
                                verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(appText(result.dimension.title), color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold)
                                    Text(appText(result.tendency), color = Theme2Design.palette.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("상세 보기 ›", color = Theme2Design.palette.primary, fontSize = 12.sp)
                            }
                            LinearProgressIndicator(progress = { (result.rightPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp),
                                color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
                            Row {
                                Text(appText(result.dimension.leftPole), color = Theme2Design.palette.muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Text("${result.rightPercent}%", color = Theme2Design.palette.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(appText(result.dimension.rightPole), color = Theme2Design.palette.muted, fontSize = 11.sp,
                                    modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                            }
                        }
                    }
                }
                "axis" -> {
                    val result = report.dimensions.getOrNull(axisIndex)
                    if (result != null) item {
                        Theme2Panel {
                            Text(appText(result.dimension.title), fontSize = 23.sp, color = Theme2Design.palette.ink, fontWeight = FontWeight.ExtraBold)
                            Text(appText(result.tendency), color = Theme2Design.palette.primary, fontWeight = FontWeight.Bold)
                            LinearProgressIndicator(progress = { (result.rightPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
                            Text("${result.dimension.leftPole} · ${result.rightPercent}% · ${result.dimension.rightPole}",
                                color = Theme2Design.palette.muted, fontSize = 12.sp)
                            Theme2CoreParagraph("이 성향은", result.dimension.description)
                            Theme2CoreParagraph("나를 발견하다", result.insight)
                            Theme2CoreParagraph("내 마음에 숨어 있을 수 있는 필요", result.possibleNeed)
                            Theme2CoreParagraph("상대에게 이렇게 말해보세요", result.conversationTip)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { axisIndex-- }, enabled = axisIndex > 0, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("이전 영역") }
                                OutlinedButton(onClick = { axisIndex++ }, enabled = axisIndex < report.dimensions.lastIndex,
                                    modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("다음 영역") }
                            }
                        }
                    }
                }
                "general" -> {
                    item {
                        Theme2Panel {
                            SelectionContainer {
                                Column(
                                    Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(13.dp)
                                ) {
                                Text("일반 리포트 · 전체 분석", color = Theme2Design.palette.ink,
                                    fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${report.answeredCount}개 응답을 바탕으로 각 성향 영역의 특징과 실제 생활에서의 의미를 정리했어요.",
                                    color = Theme2Design.palette.muted, fontSize = 13.sp, lineHeight = 20.sp)
                                Theme2NbtiSection(report.nbtiResult, professional = false)
                                report.dimensions.forEach { result ->
                                    Divider(color = Theme2Design.cardOutline)
                                    Text(appText(result.dimension.title), color = Theme2Design.palette.primary,
                                        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(appText(result.tendency), color = Theme2Design.palette.ink,
                                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Theme2CoreParagraph("이 성향은", result.dimension.description)
                                    Theme2CoreParagraph("나를 발견하다", result.insight)
                                    Theme2CoreParagraph("내 마음에 숨어 있을 수 있는 필요", result.possibleNeed)
                                    Theme2CoreParagraph("상대에게 이렇게 말해보세요", result.conversationTip)
                                }
                                }
                            }
                        }
                    }
                    item {
                        Theme2Panel {
                            OutlinedButton(onClick = onShareGeneral, enabled = !shareBusy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
                                Text(if (shareBusy) "카드 준비 중…" else "일반 리포트 카드 공유하기")
                            }
                            if (shareStatus.isNotBlank()) Text(shareStatus, color = Theme2Design.palette.muted, fontSize = 12.sp)
                        }
                    }
                }
                "professional" -> {
                    // The professional view intentionally includes the complete general report first.
                    item {
                        Theme2Panel {
                            SelectionContainer {
                                Column(
                                    Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(13.dp)
                                ) {
                                    Text("일반 리포트 · 전체 분석", color = Theme2Design.palette.ink,
                                        fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("${report.answeredCount}개 응답을 바탕으로 정리한 전체 성향 분석이에요.",
                                        color = Theme2Design.palette.muted, fontSize = 13.sp, lineHeight = 20.sp)
                                    Theme2NbtiSection(report.nbtiResult, professional = false)
                                    report.dimensions.forEach { result ->
                                        Divider(color = Theme2Design.cardOutline)
                                        Text(appText(result.dimension.title), color = Theme2Design.palette.primary,
                                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(appText(result.tendency), color = Theme2Design.palette.ink,
                                            fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Theme2CoreParagraph("이 성향은", result.dimension.description)
                                        Theme2CoreParagraph("나를 발견하다", result.insight)
                                        Theme2CoreParagraph("내 마음에 숨어 있을 수 있는 필요", result.possibleNeed)
                                        Theme2CoreParagraph("상대에게 이렇게 말해보세요", result.conversationTip)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Theme2Panel {
                            SelectionContainer {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("전문 리포트 · 심층 분석", color = Theme2Design.palette.ink,
                                        fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                                    Theme2NbtiSection(report.nbtiResult, professional = true, stageResults = report.nbtiStageResults)
                                    professionalContent()
                                }
                            }
                        }
                    }
                    item {
                        Theme2Panel {
                            OutlinedButton(onClick = onShareGeneral, enabled = !shareBusy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
                                Text(if (shareBusy) "카드 준비 중…" else "일반 리포트 카드 공유하기")
                            }
                            OutlinedButton(onClick = onShareProfessional, enabled = !shareBusy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
                                Text(if (shareBusy) "카드 준비 중…" else "전문 리포트 카드 공유하기")
                            }
                            if (shareStatus.isNotBlank()) Text(shareStatus, color = Theme2Design.palette.muted, fontSize = 12.sp)
                        }
                    }
                }
            }
            if (page != "summary") item {
                OutlinedButton(onClick = { back() }, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
                    Text(if (page == "axis") "전체 성향 분석" else "결과 요약으로")
                }
            }
        }
    }
}

@Composable
private fun Theme2NbtiSection(
    result: MbtiResult?,
    professional: Boolean,
    stageResults: List<CoreDnaNbtiStageResult> = emptyList()
) {
    if (result == null) return
    val topThree = RomanticMbtiEngine.topThreeTypes(result)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Divider(color = Theme2Design.cardOutline)
        Text("NBTI 통합 성향", color = Theme2Design.palette.primary,
            fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(result.type, color = Theme2Design.palette.ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
            Text("대표 유형", color = Theme2Design.palette.muted, fontSize = 12.sp)
        }
        Text("네 가지 선호 축", color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        result.axes.forEach { axis ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(axis.axis, color = Theme2Design.palette.ink, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text("${axis.leftCode}  ${axis.rightCode}  ·  ${axis.preference}",
                    color = Theme2Design.palette.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress = { (axis.rightPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = Theme2Design.palette.primary,
                trackColor = Theme2Design.palette.primarySoft
            )
        }
        if (professional && stageResults.isNotEmpty()) {
            Text("단계별 NBTI 변화", color = Theme2Design.palette.ink,
                fontSize = 13.sp, fontWeight = FontWeight.Bold)
            stageResults.forEach { stage ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${stage.stage}단계 · ${stage.label}", color = Theme2Design.palette.muted,
                        fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("${stage.type} · ${stage.answeredCount}개 응답",
                        color = Theme2Design.palette.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("가장 가까운 유형 TOP 3", color = Theme2Design.palette.ink,
            fontSize = 13.sp, fontWeight = FontWeight.Bold)
        topThree.forEach { match ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${match.type} · ${match.description}", color = Theme2Design.palette.ink,
                    fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text("${match.similarityPercent}%", color = Theme2Design.palette.primary,
                    fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            LinearProgressIndicator(
                progress = { (match.similarityPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                color = Theme2Design.palette.primary,
                trackColor = Theme2Design.palette.primarySoft
            )
            if (professional) {
                Text(CoreDnaNbtiIntegration.typeInsight(result, match.type),
                    color = Theme2Design.palette.ink, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        Text("유사도는 네 축의 응답 방향을 바탕으로 계산한 참고 지표이며, 공식 MBTI 검사나 고정된 성격 판정이 아닙니다.",
            color = Theme2Design.palette.muted, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun Theme2CoreParagraph(title: String, body: String) {
    Text(title, color = Theme2Design.palette.primary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    Text(appText(body), color = Theme2Design.palette.ink, fontSize = 14.sp, lineHeight = 21.sp)
}
