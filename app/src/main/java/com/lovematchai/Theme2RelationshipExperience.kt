package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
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
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        item {
            Theme2Panel {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Theme2RelationshipEmblem(context, 99.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("${context.label} 속의 나", color = Theme2Design.palette.ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        Text("이 관계에서 평소 어떤 모습인지 알아보세요.", color = Theme2Design.palette.muted,
                            fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
                Text("LEVEL 선택", color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold)
                val stages = listOf("기본 성향", "관계 패턴", "심층 분석")
                stages.forEachIndexed { index, title ->
                    val available = index == 0 || index <= completed
                    OutlinedCard(onClick = { onSelect(index) }, enabled = available && !loading,
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp),
                        border = BorderStroke(if (index == level) 2.dp else 1.dp,
                            if (index == level) Theme2Design.palette.primary else Theme2Design.cardOutline),
                        colors = CardDefaults.outlinedCardColors(containerColor = if (index == level)
                            Color(0xFFF0E6FF) else Theme2Design.cardSurface)) {
                        Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(horizontal = 11.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Lv. ${index + 1}", fontWeight = FontWeight.ExtraBold, color = Theme2Design.palette.primary)
                            Column(Modifier.weight(1f)) {
                                Text(title, color = Theme2Design.palette.ink, fontWeight = FontWeight.Bold)
                                Text("${RelationshipNbtiQuestionBank.questionsForLevel(index)}문항", color = Theme2Design.palette.muted, fontSize = 12.sp)
                            }
                            Text(when { index < completed -> "완료"; !available -> "잠김"; index == level -> "선택됨"; else -> "선택" },
                                color = Theme2Design.palette.muted, fontSize = 11.sp)
                        }
                    }
                }
                if (loading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = Theme2Design.palette.primary, trackColor = Theme2Design.palette.primarySoft)
                    Text("이전 답변과 새 질문을 확인하고 있어요.", color = Theme2Design.palette.muted, fontSize = 12.sp)
                }
                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    OutlinedButton(onClick = onRetry, enabled = !loading, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("다시 불러오기") }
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
            listOf("evidence" to "상세 성향", "deep" to "심층 보조분석",
                "professional" to "전문 리포트", "network" to "관계와 공유",
                "manual" to "상대와 직접 비교").chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { (id, label) ->
                        OutlinedButton(onClick = { onSection(id) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(6.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text(label, fontSize = 13.sp) }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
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
