package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
    val levels = listOf(
        Triple("기본 성향", "일상에서 자연스럽게 드러나는\n나의 생각과 선택 방식", "16문항"),
        Triple("관계 패턴", "사람들과 함께할 때 나타나는\n감정과 관계의 흐름", "48문항"),
        Triple("심층 분석", "내면의 동기와 반복되는 반응을\n더 깊이 들여다보는 과정", "128문항")
    )
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 17.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Theme2CoreIntroArtwork()
        }
        itemsIndexed(levels) { level, entry ->
            val available = level <= completedDepth + 1
            val selected = selectedDepth == level
            val completed = level <= completedDepth
            Card(
                onClick = { onDepth(level) },
                enabled = available && !preparing,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(23.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) Theme2Design.palette.primarySoft else Theme2Design.cardSurface,
                    disabledContainerColor = Theme2Design.cardSurface
                ),
                border = BorderStroke(
                    if (selected) 1.8.dp else 1.dp,
                    if (selected) Theme2Design.palette.primary else Theme2Design.cardOutline
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Theme2CoreLevelArtwork(level, 82.dp, available)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("나를 이해하는 단계 ${level + 1}", color = Theme2Design.palette.primary,
                            fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                        Text(entry.first, color = Theme2Design.palette.ink,
                            fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text(entry.second, color = Theme2Design.palette.muted,
                            fontSize = 11.sp, lineHeight = 16.sp)
                        Text(entry.third, color = Theme2Design.palette.primary,
                            fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            when {
                                completed -> "완료"
                                !available -> "대기 중"
                                selected -> "선택됨"
                                else -> "선택"
                            },
                            color = when {
                                completed -> Theme2Design.palette.primary
                                !available -> Theme2Design.palette.muted
                                selected -> Theme2Design.palette.primary
                                else -> Theme2Design.palette.muted
                            },
                            fontSize = 10.sp, fontWeight = FontWeight.Bold
                        )
                        if (selected) {
                            Box(Modifier.size(7.dp).background(Theme2Design.palette.primary, CircleShape))
                        }
                    }
                }
            }
        }
        item {
            Theme2Panel {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("나를 발견할 준비가 되었나요?", color = Theme2Design.palette.ink,
                                fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                            Text("선택한 단계의 질문을 시작합니다.", color = Theme2Design.palette.muted,
                                fontSize = 12.sp)
                        }
                        Theme2CoreProgressMark(completedDepth)
                    }
                    Button(
                        onClick = { onStart(selectedDepth, false) },
                        modifier = Modifier.fillMaxWidth().height(53.dp),
                        enabled = !preparing && selectedDepth in 0..2 && selectedDepth <= completedDepth + 1,
                        shape = RoundedCornerShape(17.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Theme2Design.palette.primary,
                            contentColor = Color.White,
                            disabledContainerColor = Theme2Design.palette.primarySoft
                        )
                    ) {
                        Text(if (preparing) "질문을 준비하고 있어요…" else "검사 시작하기",
                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    if (preparing) LinearProgressIndicator(
                        Modifier.fillMaxWidth(), color = Theme2Design.palette.primary,
                        trackColor = Theme2Design.palette.primarySoft
                    )
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    Text("각 단계를 완료하면 다음 단계가 열립니다. 검사 중에는 광고를 표시하지 않으며, 기존 응답과 검사 기록을 유지합니다.",
                        color = Theme2Design.palette.muted, fontSize = 11.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}

@Composable
private fun Theme2CoreIntroArtwork() {
    Theme2Panel {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("✦ 나의 본질을 발견하는 여정 ✦", color = Color(0xFF765A99),
                fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .4.sp)
            Theme2CoreLevelArtwork(0, 132.dp, true, hero = true)
            Text("나의 본질", color = Theme2Design.palette.ink,
                fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("타고난 성향과 내면의 흐름을 따라\n나를 이루는 고유한 결을 발견하는 시간",
                color = Theme2Design.palette.muted, fontSize = 12.sp,
                lineHeight = 19.sp, textAlign = TextAlign.Center)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(20.dp).height(1.dp).background(Color(0xFFD9C3E8)))
                Text("나를 알아가는 시간", color = Color(0xFF765F91),
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .4.sp)
                Box(Modifier.width(20.dp).height(1.dp).background(Color(0xFFD9C3E8)))
            }
        }
    }
}

@Composable
private fun Theme2CoreLevelArtwork(
    level: Int,
    size: androidx.compose.ui.unit.Dp,
    available: Boolean,
    hero: Boolean = false
) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w * .5f, h * .5f)
        val k = w / 100f
        val purple = Color(0xFF9571C1)
        val deep = Color(0xFF7652A5)
        val pink = Color(0xFFD9A5C7)
        val gold = Color(0xFFD9BD8C)
        drawCircle(Color(0x24B99BE0), w * .47f, c)
        drawCircle(Color(0x55FFFFFF), w * .40f, c, style = Stroke(1.2f * k))
        drawCircle(gold.copy(alpha = .8f), w * .34f, c, style = Stroke(.8f * k))
        if (!available) {
            drawCircle(Color(0xFFB8AABD), w * .14f, c, style = Stroke(2.2f * k))
            drawLine(Color(0xFFB8AABD), Offset(c.x - w * .09f, c.y),
                Offset(c.x + w * .09f, c.y), 2f * k)
        } else when (level) {
            0 -> {
                val strandA = Path().apply {
                    moveTo(w * .36f, h * .16f)
                    cubicTo(w * .08f, h * .35f, w * .78f, h * .62f, w * .36f, h * .84f)
                }
                val strandB = Path().apply {
                    moveTo(w * .64f, h * .16f)
                    cubicTo(w * .92f, h * .35f, w * .22f, h * .62f, w * .64f, h * .84f)
                }
                drawPath(strandA, deep, style = Stroke(if (hero) 2.8f * k else 2.3f * k))
                drawPath(strandB, pink, style = Stroke(if (hero) 2.8f * k else 2.3f * k))
                for (i in 0..5) {
                    val y = h * (.22f + i * .112f)
                    val x = if (i % 2 == 0) w * .40f else w * .47f
                    drawLine(gold, Offset(x, y), Offset(w - x, y), 1.6f * k)
                }
                drawCircle(Color.White.copy(alpha = .8f), w * .025f, Offset(w * .76f, h * .23f))
            }
            1 -> {
                drawCircle(purple, w * .19f, c, style = Stroke(2.3f * k))
                drawCircle(pink, w * .12f, c, style = Stroke(2f * k))
                drawCircle(gold, w * .045f, c)
                drawArc(gold, 205f, 125f, false, Offset(w * .18f, h * .18f),
                    androidx.compose.ui.geometry.Size(w * .64f, h * .64f), style = Stroke(1.5f * k))
                drawCircle(pink, w * .035f, Offset(w * .78f, h * .31f))
            }
            else -> {
                for (i in 0..2) {
                    val inset = i * .10f
                    drawCircle(if (i == 1) pink else purple, w * (.27f - inset),
                        c, style = Stroke(2f * k))
                }
                drawLine(gold, Offset(w * .25f, h * .72f), Offset(w * .75f, h * .28f), 1.7f * k)
                drawCircle(Color.White, w * .035f, c)
            }
        }
    }
}

@Composable
private fun Theme2CoreProgressMark(completedDepth: Int) {
    Canvas(Modifier.size(43.dp)) {
        val radius = size.minDimension * .39f
        drawCircle(Color(0xFFE8DDF1), radius, style = Stroke(4.dp.toPx()))
        if (completedDepth >= 0) {
            drawArc(Color(0xFF9B78C1), -90f, 120f * (completedDepth + 1), false,
                Offset(size.width * .11f, size.height * .11f),
                androidx.compose.ui.geometry.Size(size.width * .78f, size.height * .78f),
                style = Stroke(4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        }
        drawCircle(Color(0xFF9B78C1), 2.5.dp.toPx(), Offset(size.width / 2f, size.height / 2f))
    }
}

/** One question per screen; long text/large accessibility fonts may scroll, actions remain visible. */
@Composable
internal fun Theme2QuestionPage(question: Theme2QuestionUi, artwork: Int, onAnswer: (Int) -> Unit,
    onPrevious: () -> Unit, onNext: () -> Unit, nextAllowed: Boolean, nextLabel: String,
    modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Theme2Panel {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("✦ 나의 성향을 알아가는 중 ✦", color = Color(0xFF9B7ABD),
                            fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .35.sp)
                        Text("나를 알아가는 중", color = Theme2Design.palette.ink,
                            fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }
                    Text("${question.number.toString().padStart(2, '0')}  /  ${question.total}",
                        color = Color(0xFF8060A7), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                Box(Modifier.fillMaxWidth().height(7.dp).background(Color(0xFFECE3F4), RoundedCornerShape(20.dp))) {
                    Box(Modifier.fillMaxWidth(
                        if (question.total > 0) (question.answered.toFloat() / question.total).coerceIn(0f, 1f) else 0f
                    ).fillMaxHeight().background(
                        Brush.horizontalGradient(listOf(Color(0xFF9C7BC6), Color(0xFFD6A9CB))), RoundedCornerShape(20.dp)
                    ))
                }
            }
        }
        key(question.number, question.prompt) {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Theme2Panel {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Theme2QuestionOrnament() }
                            Text("질문 ${question.number.toString().padStart(2, '0')}", 
                                Modifier.fillMaxWidth(), color = Color(0xFF9B7ABD), fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, textAlign = TextAlign.Center)
                            Text(appText(question.prompt), Modifier.fillMaxWidth(), color = Theme2Design.palette.ink,
                                fontSize = 20.sp, lineHeight = 29.sp, fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center)
                            if (question.context.isNotBlank()) {
                                Box(Modifier.fillMaxWidth().background(Color(0xFFF8F2FC), RoundedCornerShape(15.dp))
                                    .padding(horizontal = 14.dp, vertical = 11.dp)) {
                                    Text(appText(question.context), color = Theme2Design.palette.muted,
                                        fontSize = 12.sp, lineHeight = 19.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("나와 가장 가까운 답을 선택해 주세요", Modifier.fillMaxWidth().padding(start = 5.dp),
                            color = Color(0xFF8B759E), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Theme2AnswerScale(question.selected, question.left, question.right, onAnswer, question.answerOptions)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onPrevious, enabled = question.number > 1,
                modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFDCCCEB)),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFFFFBFF),
                    contentColor = Color(0xFF8060A7))) { Text("이전", fontWeight = FontWeight.Bold) }
            Theme2GoldButton(nextLabel, onNext, Modifier.weight(1.65f), enabled = nextAllowed)
        }
    }
}

@Composable
private fun Theme2QuestionOrnament() {
    Canvas(Modifier.size(76.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * .39f
        drawCircle(Color(0x22B89ADE), r * 1.28f, c)
        drawCircle(Color(0xFFDFCBEA), r, c, style = Stroke(1.2.dp.toPx()))
        drawCircle(Color(0xFFD7B98A), r * .78f, c, style = Stroke(.8.dp.toPx()))
        val heart = Path().apply {
            moveTo(c.x, c.y + r * .52f)
            cubicTo(c.x - r * 1.05f, c.y - r * .12f, c.x - r * .30f, c.y - r * .82f, c.x, c.y - r * .25f)
            cubicTo(c.x + r * .30f, c.y - r * .82f, c.x + r * 1.05f, c.y - r * .12f, c.x, c.y + r * .52f)
        }
        drawPath(heart, Color(0xFF9B78C1), style = Stroke(2.dp.toPx()))
        drawCircle(Color(0xFFD7B98A), 2.dp.toPx(), Offset(c.x + r * .94f, c.y - r * .65f))
    }
}


@Composable
private fun Theme2SpectrumBalance(percent: Int) {
    val value = (percent.coerceIn(0, 100) / 100f)
    Canvas(Modifier.fillMaxWidth().height(17.dp)) {
        val centerY = size.height / 2f
        val barHeight = 7.dp.toPx()
        val radius = barHeight / 2f
        drawRoundRect(Color(0xFFECE3F4), topLeft = Offset(0f, centerY - radius),
            size = androidx.compose.ui.geometry.Size(size.width, barHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius))
        drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFFB18ACD), Color(0xFFD6A9CB))),
            topLeft = Offset(0f, centerY - radius),
            size = androidx.compose.ui.geometry.Size(size.width * value, barHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius))
        val x = size.width * value
        drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(x, centerY))
        drawCircle(Color(0xFF9674BB), radius = 4.dp.toPx(), center = Offset(x, centerY),
            style = Stroke(1.5.dp.toPx()))
    }
}

@Composable
private fun Theme2InsightPanel(eyebrow: String, heading: String, body: String, index: Int) {
    Theme2Panel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(Modifier.size(30.dp).background(Color(0xFFF0E7F8), CircleShape),
                contentAlignment = Alignment.Center) {
                Text(index.toString().padStart(2, '0'), color = Color(0xFF8969AC),
                    fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(eyebrow, color = Color(0xFF8060A7), fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold)
                Text(heading, color = Theme2Design.palette.ink, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
        }
        Divider(color = Color(0xFFECE2F2))
        Text(appText(body), color = Theme2Design.palette.ink, fontSize = 13.sp, lineHeight = 21.sp)
    }
}

@Composable
private fun Theme2CoreReview(answered: Int, onReview: () -> Unit, onFinish: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Theme2Panel {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Theme2CompletionOrnament()
                    Text("✦ 나만의 마음 패턴 ✦", color = Color(0xFF9B7ABD), fontSize = 10.sp,
                        fontWeight = FontWeight.Bold)
                    Text("모든 답변을 마쳤어요", color = Theme2Design.palette.ink,
                        textAlign = TextAlign.Center, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text("한 문항 한 문항의 선택이 모여\n나만의 관계 패턴을 보여줄 준비가 되었어요.",
                        color = Theme2Design.palette.muted, textAlign = TextAlign.Center,
                        fontSize = 13.sp, lineHeight = 21.sp)
                    Row(Modifier.fillMaxWidth().background(Color(0xFFF7F0FB), RoundedCornerShape(18.dp))
                        .padding(vertical = 15.dp), horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(answered.toString(), color = Color(0xFF8060A7), fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(8.dp))
                        Text("개의 응답이 분석에 반영됩니다", color = Theme2Design.palette.muted,
                            fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            Theme2Panel {
                Text("결과에서 만나게 될 것", color = Theme2Design.palette.ink,
                    fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                listOf(
                    "나의 핵심 성향과 대표적인 관계 패턴",
                    "여러 성향 영역에서 나타나는 나만의 균형",
                    "일상과 관계에서 활용할 수 있는 자기이해의 단서"
                ).forEachIndexed { index, line ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(27.dp).background(Color(0xFFF0E7F8), CircleShape),
                            contentAlignment = Alignment.Center) {
                            Text("${index + 1}", color = Color(0xFF8969AC), fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold)
                        }
                        Text(line, color = Theme2Design.palette.ink, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
        item {
            Theme2GoldButton("나의 결과 확인하기", onFinish, Modifier.fillMaxWidth())
            OutlinedButton(onClick = onReview, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFFFFCFF),
                    contentColor = Theme2Design.palette.primary)) {
                Text("답변 다시 살펴보기", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Theme2CompletionOrnament() {
    Canvas(Modifier.size(142.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * .32f
        drawCircle(Color(0x22B89ADE), r * 1.55f, c)
        drawCircle(Color(0xFFD9C5E8), r * 1.22f, c, style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFFD5B98D), r, c, style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFFB18ACD), r * .68f, c, style = Stroke(1.4.dp.toPx()))
        val path = Path().apply {
            moveTo(c.x, c.y + r * .52f)
            cubicTo(c.x - r * 1.05f, c.y - r * .12f, c.x - r * .30f, c.y - r * .82f, c.x, c.y - r * .25f)
            cubicTo(c.x + r * .30f, c.y - r * .82f, c.x + r * 1.05f, c.y - r * .12f, c.x, c.y + r * .52f)
        }
        drawPath(path, Color(0xFF9674BB), style = Stroke(2.4.dp.toPx()))
        drawCircle(Color(0xFFD5B98D), 3.dp.toPx(), Offset(c.x + r * 1.08f, c.y - r * .76f))
        drawCircle(Color(0xFFB18ACD), 2.dp.toPx(), Offset(c.x - r * 1.15f, c.y + r * .55f))
    }
}

@Composable
private fun Theme2CoreDimensionGraph(
    title: String,
    subtitle: String,
    values: List<Triple<String, Int, Int>>
) {
    Theme2Panel {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, color = Theme2Design.palette.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = Theme2Design.palette.muted, fontSize = 11.sp, lineHeight = 17.sp)
            values.forEach { (label, percent, answered) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, modifier = Modifier.weight(1f), color = Theme2Design.palette.ink, fontSize = 11.sp)
                        Text("${percent}%", color = Color(0xFF8060A7), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(7.dp))
                        Text("${answered}문항", color = Theme2Design.palette.muted, fontSize = 9.sp)
                    }
                    LinearProgressIndicator(
                        progress = { percent.coerceIn(0, 100) / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = Color(0xFF9B7ABD),
                        trackColor = Color(0xFFF0E7F8)
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("왼쪽 성향", color = Theme2Design.palette.muted, fontSize = 9.sp)
                Text("50% · 균형", color = Theme2Design.palette.muted, fontSize = 9.sp)
                Text("오른쪽 성향", color = Theme2Design.palette.muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun Theme2CoreStageEvolutionGraph(stages: List<CoreDnaNbtiStageResult>) {
    if (stages.isEmpty()) return
    Theme2Panel {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("검사 단계별 성향 변화", color = Theme2Design.palette.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("각 단계에서 실제로 응답한 문항만 반영한 NBTI 네 축의 방향과 비율입니다.", color = Theme2Design.palette.muted, fontSize = 11.sp, lineHeight = 17.sp)
            listOf("EI", "SN", "TF", "JP").forEach { code ->
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(code, color = Color(0xFF8060A7), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    stages.sortedBy { it.stage }.forEach { stage ->
                        val axis = stage.axes.firstOrNull { it.axis == code }
                        if (axis != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${stage.stage}단계", modifier = Modifier.width(43.dp), color = Theme2Design.palette.muted, fontSize = 9.sp)
                                Box(Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF0E7F8))) {
                                    Box(Modifier.fillMaxWidth(axis.rightPercent.coerceIn(0, 100) / 100f)
                                        .fillMaxHeight().background(Color(0xFFB18ACD), RoundedCornerShape(10.dp)))
                                }
                                Text("${axis.preference} · ${axis.rightPercent}%", modifier = Modifier.width(68.dp),
                                    textAlign = TextAlign.End, color = Theme2Design.palette.ink, fontSize = 9.sp)
                            }
                        }
                    }
                }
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
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(11.dp)) {
                                Theme2CompletionOrnament()
                                Text("✦ 나의 고유한 성향 ✦", color = Color(0xFF9B7ABD), fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold)
                                Text("나의 CORE DNA", Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                                    color = Theme2Design.palette.ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                Text(standout?.tendency ?: "나를 이해하는 새로운 발견", Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center, color = Color(0xFF8060A7),
                                    fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
                                Row(Modifier.fillMaxWidth().background(Color(0xFFF7F0FB), RoundedCornerShape(17.dp))
                                    .padding(vertical = 13.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(report.answeredCount.toString(), color = Color(0xFF8060A7),
                                            fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                        Text("응답", color = Theme2Design.palette.muted, fontSize = 10.sp)
                                    }
                                    Box(Modifier.width(1.dp).height(34.dp).background(Color(0xFFE2D4ED)))
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(report.dimensions.size.toString(), color = Color(0xFF8060A7),
                                            fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                        Text("분석 영역", color = Theme2Design.palette.muted, fontSize = 10.sp)
                                    }
                                }
                            }
                            if (standout != null) {
                                Column(Modifier.fillMaxWidth().background(
                                    Brush.linearGradient(listOf(Color(0xFFF8F1FC), Color(0xFFFFF5F8))),
                                    RoundedCornerShape(17.dp)
                                ).padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text("✦ 오늘 발견한 나의 모습 ✦", color = Color(0xFF9B7ABD),
                                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("가장 두드러진 영역 · ${standout.dimension.title}",
                                        color = Theme2Design.palette.ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(appText(standout.insight), color = Theme2Design.palette.ink,
                                        fontSize = 13.sp, lineHeight = 20.sp)
                                }
                            }
                            Text("검사 결과는 자기이해를 위한 참고이며 심리 진단이나 고정된 성격 판정이 아니에요.",
                                color = Theme2Design.palette.muted, fontSize = 11.sp, lineHeight = 17.sp)
                        }
                    }
                    item { Theme2NbtiSection(report.nbtiResult, professional = false) }
                    item {
                        Theme2Panel {
                            Text("성향 분석", color = Theme2Design.palette.ink, fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold)
                            report.dimensions.sortedByDescending { kotlin.math.abs(it.rightPercent - 50) }.take(3).forEachIndexed { index, r ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("0${index + 1}", color = Color(0xFFB08CCB),
                                            fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(appText(r.dimension.title), color = Theme2Design.palette.ink,
                                            fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        Text("${r.rightPercent}%", color = Theme2Design.palette.primary,
                                            fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    LinearProgressIndicator(progress = { (r.rightPercent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(7.dp),
                                        color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
                                }
                            }
                            OutlinedButton(onClick = { page = "spectrum" }, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface,
                                    contentColor = Theme2Design.palette.primary)) { Text("전체 성향 분석") }
                            OutlinedButton(onClick = { page = "general" }, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface,
                                    contentColor = Theme2Design.palette.primary)) { Text("일반 리포트") }
                            Theme2GoldButton("전문 리포트 보기", { page = "professional" }, Modifier.fillMaxWidth())
                        }
                    }
                    item {
                        Theme2Panel {
                            OutlinedButton(onClick = onRetake, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface,
                                    contentColor = Theme2Design.palette.primary)) { Text("다시 검사하기") }
                        }
                    }
                }
                "spectrum" -> {
                    item {
                        Theme2Panel {
                            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("✦ 관계 속 나의 성향 흐름 ✦", color = Color(0xFF9B7ABD),
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("나의 관계 스펙트럼", color = Theme2Design.palette.ink,
                                    fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                Text("각 영역의 수치는 더 좋고 나쁨이 아닌, 서로 다른 두 성향 사이의 나만의 균형을 보여줘요.",
                                    color = Theme2Design.palette.muted, fontSize = 12.sp, lineHeight = 19.sp)
                                Row(Modifier.fillMaxWidth().background(Color(0xFFF7F0FB), RoundedCornerShape(14.dp))
                                    .padding(11.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Canvas(Modifier.size(26.dp)) {
                                        drawCircle(Color(0xFFB18ACD), style = Stroke(2.dp.toPx()))
                                        drawCircle(Color(0xFFD5B98D), radius = 3.dp.toPx())
                                    }
                                    Text("각 영역을 누르면 해당 성향의 특징과 실제 관계에서 활용할 방법을 볼 수 있어요.",
                                        color = Color(0xFF8060A7), fontSize = 11.sp, lineHeight = 17.sp)
                                }
                            }
                        }
                    }
                    itemsIndexed(report.dimensions) { index, result ->
                        Theme2Panel {
                            Column(Modifier.fillMaxWidth().clickable { axisIndex = index; page = "axis" },
                                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(31.dp).background(Color(0xFFF0E7F8), CircleShape),
                                        contentAlignment = Alignment.Center) {
                                        Text("${(index + 1).toString().padStart(2, '0')}",
                                            color = Color(0xFF8969AC), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Spacer(Modifier.width(9.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(appText(result.dimension.title), color = Theme2Design.palette.ink,
                                            fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(appText(result.tendency), color = Color(0xFF8060A7),
                                            fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text("자세히  ›", color = Color(0xFF9674BB), fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold)
                                }
                                Theme2SpectrumBalance(result.rightPercent)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(appText(result.dimension.leftPole), color = Theme2Design.palette.muted,
                                        fontSize = 10.sp, modifier = Modifier.weight(1f))
                                    Text("${result.rightPercent}%", color = Color(0xFF8060A7),
                                        fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(appText(result.dimension.rightPole), color = Theme2Design.palette.muted,
                                        fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                }
                            }
                        }
                    }
                }
                "axis" -> {
                    val result = report.dimensions.getOrNull(axisIndex)
                    if (result != null) {
                        item {
                            Theme2Panel {
                                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Text("성향 영역  ·  ${(axisIndex + 1).toString().padStart(2, '0')}", 
                                        color = Color(0xFF9B7ABD), fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                                    Text(appText(result.dimension.title), Modifier.fillMaxWidth(),
                                        fontSize = 23.sp, color = Theme2Design.palette.ink,
                                        fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                                    Text(appText(result.tendency), color = Color(0xFF8060A7),
                                        fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    Theme2SpectrumBalance(result.rightPercent)
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text(appText(result.dimension.leftPole), color = Theme2Design.palette.muted,
                                            fontSize = 10.sp, modifier = Modifier.weight(1f))
                                        Text("${result.rightPercent}%", color = Color(0xFF8060A7),
                                            fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(appText(result.dimension.rightPole), color = Theme2Design.palette.muted,
                                            fontSize = 10.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                    }
                                }
                            }
                        }
                        item {
                            Theme2InsightPanel("이 성향은", "성향의 의미", result.dimension.description, 1)
                        }
                        item {
                            Theme2InsightPanel("나를 발견하다", "나에게 나타날 수 있는 모습", result.insight, 2)
                        }
                        item {
                            Theme2InsightPanel("내 마음에 숨어 있을 수 있는 필요", "내면의 필요", result.possibleNeed, 3)
                        }
                        item {
                            Theme2InsightPanel("상대에게 이렇게 말해보세요", "관계에서 활용하기", result.conversationTip, 4)
                        }
                        item {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { axisIndex-- }, enabled = axisIndex > 0,
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFFFFCFF),
                                        contentColor = Theme2Design.palette.primary)) { Text("이전 영역") }
                                Theme2GoldButton("다음 영역", { axisIndex++ }, Modifier.weight(1f),
                                    enabled = axisIndex < report.dimensions.lastIndex)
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
                                Theme2ReportCover("CORE DNA  ·  GENERAL REPORT", "일반 리포트", "${report.answeredCount}개 응답으로 살펴본 나의 관계 성향과 일상 속 의미")
                                Theme2NbtiSection(report.nbtiResult, professional = false)
                                Theme2CoreDimensionGraph(
                                    "나의 16개 성향 영역",
                                    "현재까지 완료한 검사 단계의 응답을 통합한 성향 분포입니다. 50%는 양쪽 선호가 균형에 가까움을 뜻합니다.",
                                    report.dimensions.map { result ->
                                        Triple(result.dimension.title, result.rightPercent,
                                            report.responses.count { it.dimensionId == result.dimension.id })
                                    }
                                )
                                Theme2CoreStageEvolutionGraph(report.nbtiStageResults)
                                Theme2GeneralNarrative(report)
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
                                    Theme2ReportCover("CORE DNA  ·  GENERAL REPORT", "일반 리포트", "${report.answeredCount}개 응답으로 살펴본 전체 관계 성향")
                                    Theme2NbtiSection(report.nbtiResult, professional = false)
                                    Theme2GeneralNarrative(report)
                                }
                            }
                        }
                    }
                    item {
                        Theme2Panel {
                            SelectionContainer {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Theme2ReportCover("CORE DNA  ·  PROFESSIONAL", "전문 리포트", "단계별 변화와 심층 해석을 통해 관계 패턴을 더 깊이 살펴봅니다.")
                                    Theme2NbtiSection(report.nbtiResult, professional = true, stageResults = report.nbtiStageResults)
                                    report.nbtiStageResults.sortedBy { it.stage }.forEach { stage ->
                                        Theme2CoreDimensionGraph(
                                            "${stage.stage}단계 · ${stage.label}",
                                            "${stage.answeredCount}개 응답으로 산출한 16개 성향 영역입니다. 응답하지 않은 영역은 그래프에 포함하지 않습니다.",
                                            stage.dimensions.filter { it.answeredCount > 0 }.map { dimension ->
                                                Triple(dimension.title, dimension.rightPercent, dimension.answeredCount)
                                            }
                                        )
                                    }
                                    Theme2CoreStageEvolutionGraph(report.nbtiStageResults)
                                    Theme2ProfessionalSectionHeading("심층 해석", "응답에서 발견한 관계 패턴과 확장 분석")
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
private fun Theme2ReportCover(eyebrow: String, title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
        .background(Brush.linearGradient(listOf(Color(0xFFF4EAF9), Color(0xFFFFF5F7), Color(0xFFFFFBF5))))
        .padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Canvas(Modifier.size(22.dp)) {
                drawCircle(Color(0xFFB18ACD), style = Stroke(1.7.dp.toPx()))
                drawCircle(Color(0xFFD5B98D), radius = 3.dp.toPx())
            }
            Text(eyebrow, color = Color(0xFF9674BB), fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
        }
        Text(title, color = Theme2Design.palette.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Theme2Design.palette.muted, fontSize = 12.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun Theme2GeneralNarrative(report: LoveDnaReport) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("당신의 관계 성향", color = Theme2Design.palette.ink,
            fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            CoreDnaGeneralNarrativeBuilder.build(report),
            color = Theme2Design.palette.ink,
            fontSize = 13.sp,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun Theme2ProfessionalSectionHeading(eyebrow: String, title: String) {
    Column(Modifier.fillMaxWidth().padding(top = 5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(eyebrow, color = Color(0xFF9674BB), fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp)
        Text(title, color = Theme2Design.palette.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Divider(color = Color(0xFFE8DCEF))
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
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp))
        .background(Color(0xFFFFFCFF)).border(1.dp, Color(0xFFECE2F2), RoundedCornerShape(19.dp))
        .padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Canvas(Modifier.size(28.dp)) {
                drawCircle(Color(0xFFF0E7F8), radius = size.minDimension / 2f)
                drawCircle(Color(0xFFB18ACD), radius = size.minDimension * .29f, style = Stroke(1.5.dp.toPx()))
                drawCircle(Color(0xFFD5B98D), radius = 2.5.dp.toPx())
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("✦ 통합 성향 프로필 ✦", color = Color(0xFF9674BB), fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.25.sp)
                Text("나의 통합 성향", color = Theme2Design.palette.ink, fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
            Box(Modifier.background(Color(0xFFF2EAF8), RoundedCornerShape(10.dp)).padding(horizontal = 11.dp, vertical = 7.dp)) {
                Text(result.type, color = Color(0xFF7653A8), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Text("네 가지 선호 축", color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        result.axes.forEachIndexed { index, axis ->
            Column(Modifier.fillMaxWidth().background(Color(0xFFFAF6FC), RoundedCornerShape(13.dp))
                .padding(11.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(axis.axis, color = Theme2Design.palette.ink, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(axis.preference.toString(), color = Color(0xFF8060A7), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Theme2SpectrumBalance(axis.rightPercent)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(axis.leftCode.toString(), color = Theme2Design.palette.muted, fontSize = 10.sp,
                        modifier = Modifier.weight(1f))
                    Text("${axis.rightPercent}%", color = Color(0xFF8060A7), fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(axis.rightCode.toString(), color = Theme2Design.palette.muted, fontSize = 10.sp,
                        textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                }
            }
        }
        if (professional && stageResults.isNotEmpty()) {
            Theme2ProfessionalSectionHeading("STAGE EVOLUTION", "단계별 NBTI 변화")
            stageResults.forEach { stage ->
                Row(Modifier.fillMaxWidth().background(Color(0xFFFAF6FC), RoundedCornerShape(12.dp))
                    .padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${stage.stage}단계", color = Color(0xFF9674BB), fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(stage.label, color = Theme2Design.palette.ink, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(stage.type, color = Color(0xFF8060A7), fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text("${stage.answeredCount}개 응답", color = Theme2Design.palette.muted, fontSize = 9.sp)
                    }
                }
            }
        }
        Theme2ProfessionalSectionHeading("CLOSEST MATCHES", "가장 가까운 유형 TOP 3")
        topThree.forEachIndexed { index, match ->
            Column(Modifier.fillMaxWidth().background(
                if (index == 0) Color(0xFFF7F0FB) else Color(0xFFFCF9FD), RoundedCornerShape(13.dp)
            ).padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(23.dp).background(
                        if (index == 0) Color(0xFFE9DDF3) else Color(0xFFF1EBF5), CircleShape
                    ), contentAlignment = Alignment.Center) {
                        Text("${index + 1}", color = Color(0xFF8060A7), fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(match.type, color = Theme2Design.palette.ink, fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold)
                    Text(match.description, color = Theme2Design.palette.muted, fontSize = 10.sp,
                        modifier = Modifier.weight(1f))
                    Text("${match.similarityPercent}%", color = Color(0xFF8060A7),
                        fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Theme2SpectrumBalance(match.similarityPercent)
                if (professional) {
                    Text(CoreDnaNbtiIntegration.typeInsight(result, match.type),
                        color = Theme2Design.palette.ink, fontSize = 12.sp, lineHeight = 18.sp)
                }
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
