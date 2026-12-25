package com.lovematchai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(horizontal=19.dp,vertical=12.dp),
        verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item {
            Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
                if(context==RelationshipContext.ROMANTIC)Theme2ShowcaseArt("heart",Modifier.fillMaxWidth().height(132.dp),orbit=true)
                else Theme2RelationshipEmblem(context,112.dp)
                Theme2Title("${context.label} 속의 나를 알아보세요","이 관계에서 드러나는 나의 성향을 분석합니다.")
            }
        }
        item {
            val stages=listOf("기본 성향","관계 패턴","심층 분석")
            val copy=listOf("간단한 분석으로 확인해요","관계 속 나의 패턴을 살펴봐요","더 깊은 나의 성향을 알아봐요")
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                stages.forEachIndexed { index,title ->
                    val available=index==0||index<=completed
                    val selected=index==level
                    Card(onClick={onSelect(index)},enabled=available&&!loading,modifier=Modifier.fillMaxWidth(),
                        shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(
                            containerColor=if(selected)NeonAssessmentDesign.surfaceSoft else NeonAssessmentDesign.surface,
                            disabledContainerColor=Color(0xFFF8F2FA)),
                        border=BorderStroke(if(selected)2.dp else 1.dp,if(selected)Color(0xFF9454EB) else Color(0xBFFFFFFF)),
                        elevation=CardDefaults.cardElevation(defaultElevation=3.dp)) {
                        Row(Modifier.fillMaxWidth().heightIn(min=77.dp).padding(horizontal=12.dp,vertical=9.dp),
                            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
                            Theme2RelationshipDepthIcon(index,Modifier.size(45.dp))
                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                                Text(title,fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=Theme2Design.textPrimary)
                                Text(copy[index],fontSize=12.sp,color=Theme2Design.textSecondary)
                                Text("(${RelationshipNbtiQuestionBank.questionsForLevel(index)}문항)",fontSize=12.sp,color=Theme2Design.textPrimary)
                            }
                            if(selected) Box(Modifier.size(24.dp).background(NeonAssessmentDesign.violet,CircleShape),contentAlignment=Alignment.Center) {
                                Text("✓",color=Color.White,fontWeight=FontWeight.Bold,fontSize=15.sp)
                            } else if(!available)Text("잠김",fontSize=11.sp,color=Theme2Design.textSecondary)
                            else if(index<completed)Text("완료",fontSize=11.sp,color=Theme2Design.violet)
                            else Box(Modifier.size(21.dp).border(1.5.dp,Color(0xFFC0A8E3),CircleShape))
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                if(loading)LinearProgressIndicator(Modifier.fillMaxWidth(),color=Theme2Design.violet,trackColor=Theme2Design.violetSoft)
                if(error.isNotBlank()) {
                    Text(error,color=MaterialTheme.colorScheme.error,fontSize=12.sp)
                    Theme2OutlineButton("다시 불러오기",onRetry,Modifier.fillMaxWidth(),enabled=!loading)
                }
                Theme2GoldButton(if(answered>0)"검사 이어서 하기  ›" else "검사 시작하기  ›",onStart,Modifier.fillMaxWidth(),enabled=ready&&!loading)
                Text("결과는 자기이해를 위한 참고입니다.",fontSize=11.sp,color=Theme2Design.textSecondary)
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
                    0 -> NeonAssessmentDesign.surfaceSoft
                    1 -> NeonAssessmentDesign.surface
                    2 -> NeonAssessmentDesign.surfaceSoft
                    3 -> NeonAssessmentDesign.surfaceSoft
                    else -> NeonAssessmentDesign.surfaceSoft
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
                                Brush.linearGradient(listOf(tint,NeonAssessmentDesign.surface)),RoundedCornerShape(17.dp)),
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
