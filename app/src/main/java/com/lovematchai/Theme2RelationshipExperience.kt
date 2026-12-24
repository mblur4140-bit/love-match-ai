package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun Theme2RelationshipEmblem(context: RelationshipContext, size: androidx.compose.ui.unit.Dp) {
    Theme2Art(when (context) {
        RelationshipContext.ROMANTIC -> R.drawable.theme2_love
        RelationshipContext.FRIENDSHIP -> R.drawable.theme2_friend
        RelationshipContext.WORKPLACE -> R.drawable.theme2_work
        RelationshipContext.FAMILY -> R.drawable.theme2_family
    }, Modifier.size(size))
}

@Composable
private fun Theme2RelationshipDepthIcon(index: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val shape = androidx.compose.ui.graphics.Path().apply {
            when (index) {
                0 -> {
                    moveTo(w * .50f, h * .88f)
                    lineTo(w * .08f, h * .39f)
                    lineTo(w * .28f, h * .15f)
                    lineTo(w * .72f, h * .15f)
                    lineTo(w * .92f, h * .39f)
                }
                1 -> {
                    repeat(10) { i ->
                        val angle = -Math.PI / 2 + i * Math.PI / 5
                        val r = if (i % 2 == 0) .45f else .22f
                        val x = w * .5f + w * r * kotlin.math.cos(angle).toFloat()
                        val y = h * .5f + h * r * kotlin.math.sin(angle).toFloat()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                else -> {
                    moveTo(w * .16f, h * .77f)
                    lineTo(w * .07f, h * .24f)
                    lineTo(w * .32f, h * .45f)
                    lineTo(w * .50f, h * .12f)
                    lineTo(w * .68f, h * .45f)
                    lineTo(w * .93f, h * .24f)
                    lineTo(w * .84f, h * .77f)
                }
            }
            close()
        }
        val colors = if (index == 0) listOf(Color(0xFFC8A2F7), Color(0xFF8250C8))
            else listOf(Color(0xFFFFE5A1), Color(0xFFE5A94B))
        drawPath(shape, Brush.verticalGradient(colors))
        drawPath(shape, Color.White.copy(alpha = .6f), style = Stroke(1.dp.toPx()))
        if (index == 0) {
            val p = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * .08f, h * .39f); lineTo(w * .92f, h * .39f)
                moveTo(w * .28f, h * .15f); lineTo(w * .50f, h * .88f); lineTo(w * .72f, h * .15f)
            }
            drawPath(p, Color.White.copy(alpha = .40f), style = Stroke(1.dp.toPx()))
        }
    }
}

@Composable
internal fun Theme2RelationshipLevels(context: RelationshipContext, level: Int, completed: Int,
    answered: Int, loading: Boolean, error: String, ready: Boolean,
    onSelect: (Int) -> Unit, onStart: () -> Unit, onRetry: () -> Unit,
    modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 15.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Theme2RelationshipEmblem(context, 118.dp)
                Theme2Title("${context.label} 속의 나", "이 관계에서 드러나는 나의 성향을 발견해 보세요.")
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("나를 알아가는 세 단계", color = Theme2Design.palette.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("검사를 완료하면 다음 단계가 열려요.", color = Theme2Design.palette.muted, fontSize = 13.sp)
                    }
                    Text("${completed.coerceIn(0, 3)} / 3", color = Theme2Design.palette.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                val stages = listOf("기본 성향", "관계 패턴", "심층 분석")
                stages.forEachIndexed { index, title ->
                    val available = index == 0 || index <= completed
                    val selected = index == level
                    Card(
                        onClick = { onSelect(index) },
                        enabled = available && !loading,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(19.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) Color(0xFFF1E8FA) else Color(0xFFFFFCFF),
                            disabledContainerColor = Color(0xFFF7F3F8)
                        ),
                        border = BorderStroke(
                            if (selected) 1.8.dp else 1.dp,
                            if (selected) Theme2Design.palette.primary else Theme2Design.cardOutline
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 2.dp else 0.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                Modifier.size(43.dp).background(
                                    if (index < completed) Color(0xFFE8DDF1) else if (selected) Color(0xFFE4D5F0) else Color(0xFFF4EEF6),
                                    RoundedCornerShape(14.dp)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Theme2RelationshipDepthIcon(index, Modifier.size(34.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(title, color = Theme2Design.palette.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${RelationshipNbtiQuestionBank.questionsForLevel(index)}문항 · ${listOf("나의 기본 모습", "반복되는 관계 방식", "더 깊은 내면 탐색")[index]}",
                                    color = Theme2Design.palette.muted, fontSize = 13.sp)
                            }
                            Text(
                                when { index < completed -> "완료"; !available -> "잠김"; selected -> "선택됨"; else -> "선택" },
                                color = if (selected) Theme2Design.palette.primary else Theme2Design.palette.muted,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        item {
            Theme2Panel {
                if (loading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
                    Text("이전 답변과 새 질문을 확인하고 있어요.", color = Theme2Design.palette.muted, fontSize = 12.sp)
                }
                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    OutlinedButton(onClick = onRetry, enabled = !loading, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
                        Text("다시 불러오기")
                    }
                }
                Theme2GoldButton(if (answered > 0) "검사 이어서 하기" else "검사 시작하기",
                    onStart, Modifier.fillMaxWidth(), enabled = ready && !loading)
                Text("결과는 나를 이해하기 위한 참고이며 공식 성격 판정이 아니에요.",
                    color = Theme2Design.palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun Theme2RelationshipSectionMark(index: Int, size: androidx.compose.ui.unit.Dp) {
    val accents = listOf(Color(0xFF9D7AB5), Color(0xFFD39AB9), Color(0xFFC6A56D), Color(0xFF8F9BCB), Color(0xFF9B9ACB))
    val accent = accents[index.coerceIn(0, accents.lastIndex)]
    Canvas(Modifier.size(size)) {
        val c = center
        val r = this.size.minDimension * .34f
        drawCircle(Color(0xFFF7F0FA), r * 1.55f, c)
        drawCircle(accent.copy(alpha = .24f), r * 1.2f, c, style = Stroke(2.dp.toPx()))
        drawCircle(accent.copy(alpha = .12f), r * .82f, c)
        drawCircle(Color(0xFFD8C39A), r * .62f, c, style = Stroke(1.dp.toPx()))
        when (index) {
            0 -> { drawLine(accent, androidx.compose.ui.geometry.Offset(c.x-r*.35f,c.y), androidx.compose.ui.geometry.Offset(c.x+r*.35f,c.y),2.dp.toPx()); drawCircle(accent,r*.13f,c) }
            1 -> { drawCircle(accent,r*.2f,androidx.compose.ui.geometry.Offset(c.x-r*.19f,c.y)); drawCircle(accent,r*.2f,androidx.compose.ui.geometry.Offset(c.x+r*.19f,c.y)) }
            2 -> { drawLine(accent,androidx.compose.ui.geometry.Offset(c.x-r*.28f,c.y+r*.2f),androidx.compose.ui.geometry.Offset(c.x,c.y-r*.28f),2.dp.toPx()); drawLine(accent,androidx.compose.ui.geometry.Offset(c.x,c.y-r*.28f),androidx.compose.ui.geometry.Offset(c.x+r*.28f,c.y+r*.2f),2.dp.toPx()) }
            3 -> { drawCircle(accent,r*.24f,c,style=Stroke(2.dp.toPx())); drawLine(accent,androidx.compose.ui.geometry.Offset(c.x-r*.36f,c.y),androidx.compose.ui.geometry.Offset(c.x+r*.36f,c.y),1.5.dp.toPx()) }
            else -> { drawLine(accent,androidx.compose.ui.geometry.Offset(c.x-r*.3f,c.y-r*.25f),androidx.compose.ui.geometry.Offset(c.x+r*.3f,c.y+r*.25f),2.dp.toPx()); drawLine(accent,androidx.compose.ui.geometry.Offset(c.x+r*.3f,c.y-r*.25f),androidx.compose.ui.geometry.Offset(c.x-r*.3f,c.y+r*.25f),2.dp.toPx()) }
        }
    }
}

@Composable
internal fun Theme2RelationshipResultMenu(context: RelationshipContext, type: String, answered: Int,
    section: String, onSection: (String) -> Unit) {
    if (section == "overview") {
        Theme2Panel {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Theme2RelationshipEmblem(context, 120.dp)
            }
            Text("${context.label} 속의 나", Modifier.fillMaxWidth(), color = Theme2Design.palette.primary,
                fontSize = 19.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(type, Modifier.fillMaxWidth(), color = Theme2Design.palette.ink,
                fontSize = 35.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text("${answered}개 응답을 바탕으로 추정한 자기이해 유형", Modifier.fillMaxWidth(),
                color = Theme2Design.palette.muted, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(9.dp))
        Theme2Panel {
            Text("관계 이해 안내", color = Theme2Design.palette.secondaryInk,
                fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            Text("더 깊이 살펴보기", color = Theme2Design.palette.ink,
                fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            val sections = listOf(
                Triple("evidence", "상세 성향", "응답에서 드러난 관계 성향과 행동 단서"),
                Triple("deep", "심층 보조분석", "여러 분석 근거를 연결한 추가 해설"),
                Triple("professional", "전문 리포트", "관계 유형을 더 깊고 체계적으로 읽기"),
                Triple("network", "관계와 공유", "나의 결과를 관계 속에서 살펴보기"),
                Triple("manual", "상대와 직접 비교", "두 사람의 응답과 관점을 나란히 보기")
            )
            sections.forEachIndexed { index, entry ->
                val tint = when (index) {
                    0 -> Color(0xFFF1EAF9)
                    1 -> Color(0xFFFFEEF3)
                    2 -> Color(0xFFF8F0E8)
                    3 -> Color(0xFFEEF2FA)
                    else -> Color(0xFFF2EDF7)
                }
                Surface(
                    onClick = { onSection(entry.first) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(21.dp),
                    color = Theme2Design.cardSurface,
                    border = BorderStroke(1.dp, Theme2Design.cardOutline),
                    shadowElevation = 1.dp
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(4.dp).height(88.dp)
                            .background(Brush.verticalGradient(listOf(tint,Theme2Design.palette.primarySoft))))
                        Row(Modifier.weight(1f).padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(54.dp).background(
                                Brush.linearGradient(listOf(tint,Color.White)),RoundedCornerShape(17.dp)),
                                contentAlignment = Alignment.Center) {
                                Theme2RelationshipSectionMark(index, 48.dp)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("살펴보기  0${index+1}",color=Theme2Design.palette.secondaryInk,
                                    fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp)
                                Text(entry.second, color = Theme2Design.palette.ink,
                                    fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Text(entry.third, color = Theme2Design.palette.muted,
                                    fontSize = 11.sp, lineHeight = 15.sp)
                            }
                            Box(Modifier.size(29.dp).background(tint,RoundedCornerShape(50)),
                                contentAlignment=Alignment.Center) {
                                Text("›", color = Theme2Design.palette.primary,
                                    fontSize = 22.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    } else {
        val title = when (section) {
            "evidence" -> "상세 성향 분석"
            "deep" -> "심층 보조분석과 통합 해설"
            "professional" -> "전문 리포트"
            "network" -> "관계와 공유"
            else -> "관계별 결과"
        }
        Theme2Panel {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Theme2RelationshipEmblem(context, 76.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(context.label.uppercase(), color = Theme2Design.palette.secondaryInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(title, color = Theme2Design.palette.ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                    Text("나의 응답에서 발견한 관계의 특징", color = Theme2Design.palette.muted, fontSize = 12.sp)
                }
            }
        }
        OutlinedButton(onClick = { onSection("overview") }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
            Text("결과 요약으로")
        }
    }
}
