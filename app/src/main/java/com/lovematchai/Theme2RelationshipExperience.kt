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
    val accent = when (context) {
        RelationshipContext.ROMANTIC -> Color(0xFFD98EBD)
        RelationshipContext.FRIENDSHIP -> Color(0xFF9A83D8)
        RelationshipContext.WORKPLACE -> Color(0xFFB99A69)
        RelationshipContext.FAMILY -> Color(0xFF8C9CCB)
    }
    Canvas(Modifier.size(size)) {
        val c = this.center
        val radius = this.size.minDimension * 0.37f
        drawCircle(Color(0xFFFFF9FF), radius = radius * 1.28f)
        drawCircle(accent.copy(alpha = 0.22f), radius = radius, style = Stroke(width = 2.dp.toPx()))
        drawCircle(Color(0xFFD9C5ED), radius = radius * 0.72f, style = Stroke(width = 1.dp.toPx()))
        drawCircle(accent.copy(alpha = 0.18f), radius = radius * 0.42f)
        drawLine(accent, androidx.compose.ui.geometry.Offset(c.x - radius * 0.58f, c.y),
            androidx.compose.ui.geometry.Offset(c.x + radius * 0.58f, c.y), strokeWidth = 2.dp.toPx())
        drawLine(Color(0xFFD9C5ED), androidx.compose.ui.geometry.Offset(c.x, c.y - radius * 0.58f),
            androidx.compose.ui.geometry.Offset(c.x, c.y + radius * 0.58f), strokeWidth = 2.dp.toPx())
        drawCircle(accent, radius = radius * 0.12f)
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(27.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, Color(0xFFE5D5F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFFEDE3FA), Color(0xFFFFFBFF), Color(0xFFFCEAF2))),
                    RoundedCornerShape(26.dp)
                ).border(1.dp, Color(0xFFDCC9EB), RoundedCornerShape(26.dp))) {
                    Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(50), color = Color(0xFFE9DDF7),
                                border = BorderStroke(1.dp, Color(0xFFD8C5E9))) {
                                Text("RELATIONSHIP PROFILE", Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    color = Theme2Design.palette.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.weight(1f))
                            Text("01  /  DISCOVER", color = Theme2Design.palette.secondaryInk, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                            Box(Modifier.size(100.dp)
                                .background(Brush.radialGradient(listOf(Color.White, Color(0xFFE8DDF7), Color(0xFFF8E6F0))), RoundedCornerShape(25.dp))
                                .border(1.dp, Color(0xFFDCC9EB), RoundedCornerShape(25.dp)),
                                contentAlignment = Alignment.Center) {
                                Theme2RelationshipEmblem(context, 88.dp)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("${context.label} 속의 나", color = Theme2Design.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                Text("이 관계에서 드러나는 나의 모습과 관계 패턴을 발견해 보세요.",
                                    color = Theme2Design.textSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                        }
                        Text("THREE DEPTHS TO KNOW YOURSELF", color = Theme2Design.palette.secondaryInk, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.align(Alignment.TopEnd).padding(13.dp).size(5.dp)
                        .background(Theme2Design.orbitGold, RoundedCornerShape(50)))
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("나를 알아가는 세 단계", color = Theme2Design.palette.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("완료한 단계를 바탕으로 다음 깊이를 열 수 있어요.", color = Theme2Design.palette.muted, fontSize = 11.sp)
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
                                Text("0${index + 1}", color = Theme2Design.palette.primary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(title, color = Theme2Design.palette.ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${RelationshipNbtiQuestionBank.questionsForLevel(index)}문항 · ${listOf("나의 기본 모습", "반복되는 관계 방식", "더 깊은 내면 탐색")[index]}",
                                    color = Theme2Design.palette.muted, fontSize = 11.sp)
                            }
                            Text(
                                when { index < completed -> "완료"; !available -> "잠김"; selected -> "선택됨"; else -> "선택" },
                                color = if (selected) Theme2Design.palette.primary else Theme2Design.palette.muted,
                                fontSize = 10.sp, fontWeight = FontWeight.Bold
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
            Text("YOUR RELATIONSHIP GUIDE", color = Theme2Design.palette.secondaryInk,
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
                                Text("INSIGHT  0${index+1}",color=Theme2Design.palette.secondaryInk,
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
