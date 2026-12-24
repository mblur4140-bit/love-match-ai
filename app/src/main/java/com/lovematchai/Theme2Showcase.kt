// App page: Theme 2 공통; 관계별 분석, 단계 선택, 완료, 로맨스 가든, 궁합, 친구
package com.lovematchai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Original scalable artwork for the approved glossy pastel visual language. */
@Composable
internal fun Theme2ShowcaseArt(kind: String, modifier: Modifier = Modifier, orbit: Boolean = false, rose: Boolean = false) {
    Canvas(modifier) {
        val u = size.minDimension
        val x = (size.width - u) / 2f
        val y = (size.height - u) / 2f
        fun pt(a: Float, b: Float) = Offset(x + a*u, y + b*u)
        fun sz(a: Float, b: Float) = Size(a*u, b*u)
        val light = if (rose) Color(0xFFFFA6CD) else Color(0xFFCDA5FF)
        val mid = if (rose) Color(0xFFF064AE) else Color(0xFF9560F2)
        val dark = if (rose) Color(0xFFD63380) else Color(0xFF6838C7)
        val gloss = Brush.verticalGradient(listOf(light, mid, dark), y+u*.12f, y+u*.90f)
        fun sparkle(a: Float, b: Float, r: Float, color: Color) {
            val p = Path().apply {
                moveTo(pt(a,b-r).x,pt(a,b-r).y)
                quadraticBezierTo(pt(a+r*.12f,b-r*.12f).x,pt(a+r*.12f,b-r*.12f).y,pt(a+r,b).x,pt(a+r,b).y)
                quadraticBezierTo(pt(a+r*.12f,b+r*.12f).x,pt(a+r*.12f,b+r*.12f).y,pt(a,b+r).x,pt(a,b+r).y)
                quadraticBezierTo(pt(a-r*.12f,b+r*.12f).x,pt(a-r*.12f,b+r*.12f).y,pt(a-r,b).x,pt(a-r,b).y)
                quadraticBezierTo(pt(a-r*.12f,b-r*.12f).x,pt(a-r*.12f,b-r*.12f).y,pt(a,b-r).x,pt(a,b-r).y)
                close()
            }
            drawPath(p,color)
        }
        fun heart(cx: Float, cy: Float, r: Float, shiny: Boolean = true) {
            val c = pt(cx,cy)
            val v = u*r
            val p = Path().apply {
                moveTo(c.x,c.y+v*.90f)
                cubicTo(c.x-v*.20f,c.y+v*.70f,c.x-v*1.04f,c.y+v*.06f,c.x-v*.87f,c.y-v*.39f)
                cubicTo(c.x-v*.73f,c.y-v*.94f,c.x-v*.21f,c.y-v*.93f,c.x,c.y-v*.52f)
                cubicTo(c.x+v*.21f,c.y-v*.93f,c.x+v*.73f,c.y-v*.94f,c.x+v*.87f,c.y-v*.39f)
                cubicTo(c.x+v*1.04f,c.y+v*.06f,c.x+v*.20f,c.y+v*.70f,c.x,c.y+v*.90f)
                close()
            }
            drawPath(p, Brush.verticalGradient(listOf(light,mid,dark, if (rose) Color(0xFFFF95B5) else Color(0xFFEBA8E6),Color(0xFFFFDEB2)),c.y-v*.88f,c.y+v*.9f))
            drawPath(p,Color(0xBFFFFFFF),style=Stroke(v*.045f))
            if (shiny) {
                drawOval(Brush.radialGradient(listOf(Color(0xDFFFFFFF),Color.Transparent),pt(cx-r*.47f,cy-r*.40f),v*.38f),pt(cx-r*.81f,cy-r*.73f),Size(v*.70f,v*.61f))
                drawArc(Color(0xAAFFFFFF),210f,75f,false,pt(cx-r*.79f,cy-r*.73f),Size(v*.80f,v*.67f),style=Stroke(v*.040f,cap=StrokeCap.Round))
            }
        }
        fun person(cx:Float, cy:Float, r:Float) {
            val c=pt(cx,cy); val v=u*r
            drawCircle(Brush.radialGradient(listOf(light,mid,dark),pt(cx-r*.24f,cy-r*.43f),v*1.22f),v*.37f,Offset(c.x,c.y-v*.42f))
            val body=Path().apply {
                moveTo(c.x-v*.83f,c.y+v*.87f)
                cubicTo(c.x-v*.83f,c.y-v*.07f,c.x-v*.39f,c.y-v*.04f,c.x,c.y-v*.04f)
                cubicTo(c.x+v*.39f,c.y-v*.04f,c.x+v*.83f,c.y-v*.07f,c.x+v*.83f,c.y+v*.87f)
                close()
            }
            drawPath(body,Brush.verticalGradient(listOf(light,mid,dark),c.y-v*.10f,c.y+v*.87f))
            drawPath(body,Color(0x50FFFFFF),style=Stroke(v*.025f))
        }
        fun star(cx:Float,cy:Float,r:Float, gold:Boolean=false) {
            val c=pt(cx,cy); val v=r*u
            val p=Path().apply {
                repeat(10){ i ->
                    val a=-Math.PI/2+i*Math.PI/5
                    val rad=if(i%2==0)v else v*.46f
                    val xx=c.x+kotlin.math.cos(a).toFloat()*rad
                    val yy=c.y+kotlin.math.sin(a).toFloat()*rad
                    if(i==0)moveTo(xx,yy) else lineTo(xx,yy)
                };close()
            }
            drawPath(p,if(gold) Brush.verticalGradient(listOf(Color(0xFFFFE892),Color(0xFFFFB442),Color(0xFFE58A1E)),c.y-v,c.y+v) else gloss)
            drawPath(p,Color(0x66FFFFFF), style=Stroke(v*.035f,join=androidx.compose.ui.graphics.StrokeJoin.Round))
        }
        when(kind) {
            "heart", "search" -> {
                if(orbit) {
                    drawCircle(Brush.radialGradient(listOf(Color(0x66C99CFF),Color(0x22E8B6FF),Color.Transparent),pt(.50f,.51f),u*.52f),u*.52f,pt(.50f,.51f))
                    drawOval(Color(0x55FFC96F),pt(.02f,.35f),sz(.96f,.32f),style=Stroke(u*.030f))
                    drawOval(Color(0xFFFFE3A0),pt(.02f,.35f),sz(.96f,.32f),style=Stroke(u*.009f))
                }
                heart(.50f,if(orbit).48f else .49f,if(orbit).34f else .43f)
                if(orbit) {
                    drawArc(Color(0xFFFFDA8D),0f,180f,false,pt(.02f,.35f),sz(.96f,.32f),style=Stroke(u*.015f,cap=StrokeCap.Round))
                    drawArc(Color(0xBBFFFFFF),12f,148f,false,pt(.02f,.35f),sz(.96f,.32f),style=Stroke(u*.005f))
                    sparkle(.87f,.19f,.055f,Color(0xFFFFD28C))
                    sparkle(.12f,.20f,.036f,Color(0xFFC49CFF))
                    sparkle(.87f,.76f,.029f,Color.White)
                }
                if(kind=="search")drawLine(dark,pt(.69f,.70f),pt(.91f,.91f),u*.12f,cap=StrokeCap.Round)
            }
            "friends" -> {
                if(orbit) {
                    drawCircle(Brush.radialGradient(listOf(Color(0xFFE7D6FF),Color(0x00E7D6FF)),pt(.50f,.50f),u*.49f),u*.49f,pt(.50f,.50f))
                    heart(.50f,.14f,.10f)
                    sparkle(.08f,.52f,.040f,light);sparkle(.92f,.33f,.035f,Color(0xFFFFD48F))
                }
                person(.30f,.50f,.225f);person(.70f,.50f,.225f)
            }
            "person" -> person(.50f,.50f,.39f)
            "star" -> star(.50f,.50f,.42f)
            "flower" -> {
                repeat(5){ i ->
                    val a=-Math.PI/2+i*2*Math.PI/5
                    val c=pt(.5f+kotlin.math.cos(a).toFloat()*.24f,.5f+kotlin.math.sin(a).toFloat()*.24f)
                    drawCircle(Brush.radialGradient(listOf(light,mid,dark),c-Offset(u*.05f,u*.06f),u*.25f),u*.19f,c)
                }
                drawCircle(Color(0xFFFFD971),u*.12f,pt(.5f,.5f))
                drawCircle(Color(0xFFFFF3CE),u*.035f,pt(.47f,.47f))
            }
            "work" -> {
                drawRoundRect(gloss,pt(.10f,.30f),sz(.80f,.55f),CornerRadius(u*.11f))
                drawRoundRect(dark,pt(.34f,.14f),sz(.32f,.20f),CornerRadius(u*.055f),style=Stroke(u*.055f))
                drawLine(Color(0x88FFFFFF),pt(.13f,.52f),pt(.87f,.52f),u*.025f)
                drawRoundRect(Color(0xFFFFE7A9),pt(.43f,.47f),sz(.14f,.12f),CornerRadius(u*.025f))
            }
            "home" -> {
                val p=Path().apply { moveTo(pt(.05f,.47f).x,pt(.05f,.47f).y);lineTo(pt(.50f,.09f).x,pt(.50f,.09f).y);lineTo(pt(.95f,.47f).x,pt(.95f,.47f).y);lineTo(pt(.83f,.47f).x,pt(.83f,.47f).y);lineTo(pt(.83f,.87f).x,pt(.83f,.87f).y);lineTo(pt(.17f,.87f).x,pt(.17f,.87f).y);lineTo(pt(.17f,.47f).x,pt(.17f,.47f).y);close() }
                drawPath(p,gloss);drawRoundRect(Color(0xFFF7E9FF),pt(.43f,.60f),sz(.14f,.27f),CornerRadius(u*.025f))
                drawPath(p,Color(0x66FFFFFF),style=Stroke(u*.022f,join=androidx.compose.ui.graphics.StrokeJoin.Round))
            }
            "book" -> {
                drawRoundRect(gloss,pt(.18f,.12f),sz(.65f,.76f),CornerRadius(u*.10f))
                drawRoundRect(Color(0xFFFFF1FF),pt(.29f,.22f),sz(.45f,.55f),CornerRadius(u*.05f))
                repeat(3){i->drawLine(mid,pt(.35f,.37f+i*.13f),pt(.67f,.37f+i*.13f),u*.035f,cap=StrokeCap.Round)}
            }
            "chat" -> {
                drawRoundRect(gloss,pt(.10f,.18f),sz(.80f,.58f),CornerRadius(u*.16f))
                drawPath(Path().apply{moveTo(pt(.26f,.63f).x,pt(.26f,.63f).y);lineTo(pt(.24f,.91f).x,pt(.24f,.91f).y);lineTo(pt(.52f,.68f).x,pt(.52f,.68f).y);close()},dark)
                repeat(3){i->drawCircle(Color(0xFFFDF0FF),u*.048f,pt(.30f+i*.20f,.46f))}
            }
            "coin" -> {
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF4C3),Color(0xFFFFD36E),Color(0xFFE8A343)),pt(.37f,.31f),u*.65f),u*.42f,pt(.5f,.5f))
                drawCircle(Color(0x99FFFFFF),u*.32f,pt(.5f,.5f),style=Stroke(u*.025f))
                star(.5f,.5f,.20f,true)
            }
            "notice" -> {
                val p=Path().apply { moveTo(pt(.18f,.71f).x,pt(.18f,.71f).y);cubicTo(pt(.28f,.55f).x,pt(.28f,.55f).y,pt(.18f,.20f).x,pt(.18f,.20f).y,pt(.5f,.17f).x,pt(.5f,.17f).y);cubicTo(pt(.82f,.2f).x,pt(.82f,.2f).y,pt(.72f,.55f).x,pt(.72f,.55f).y,pt(.82f,.71f).x,pt(.82f,.71f).y);close() }
                drawPath(p,gloss);drawCircle(dark,u*.09f,pt(.5f,.79f))
            }
            else -> { drawCircle(gloss,u*.39f,pt(.5f,.5f)); repeat(3){i->drawCircle(Color.White,u*.057f,pt(.30f+i*.20f,.5f))} }
        }
    }
}

@Composable
internal fun Theme2OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(onClick=onClick, enabled=enabled, modifier=modifier.heightIn(min=48.dp),
        shape=RoundedCornerShape(28.dp), border=BorderStroke(1.4.dp,Color(0xFFCBB1EC)),
        colors=ButtonDefaults.outlinedButtonColors(containerColor=Color(0xBFFFFFFF),contentColor=Theme2Design.textPrimary)) {
        Text(text,fontWeight=FontWeight.Bold,fontSize=15.sp,textAlign=TextAlign.Center)
    }
}

@Composable
internal fun Theme2CompletionPage(answered: Int, onReview: () -> Unit, onFinish: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=24.dp,vertical=20.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(12.dp))
        Theme2ShowcaseArt("heart",Modifier.fillMaxWidth().height(202.dp),orbit=true)
        Text("모든 답변을 마쳤어요",color=Theme2Design.violetDeep,fontWeight=FontWeight.ExtraBold,
            fontSize=26.sp,textAlign=TextAlign.Center)
        Text("지금까지의 ${answered}개 답변을 바탕으로\n당신의 성향을 분석할 준비가 되었어요.",
            color=Theme2Design.textPrimary,fontSize=15.sp,lineHeight=23.sp,textAlign=TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Theme2OutlineButton("답변 다시 살펴보기",onReview,Modifier.fillMaxWidth())
        Theme2GoldButton("나의 결과 보기  ›",onFinish,Modifier.fillMaxWidth())
    }
}

/** Compact axis chart using actual answer tendencies, never the showcase's example scores. */
@Composable
internal fun Theme2RelationshipSummary(nuance: MbtiNuanceReport, insight: RelationshipContextInsightReport, detailsVisible: Boolean, onDetails: () -> Unit) {
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(12.dp),
        horizontalAlignment=Alignment.CenterHorizontally) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            Theme2ShowcaseArt("heart",Modifier.size(28.dp),rose=true)
            Text("관계별 성향 결과",fontWeight=FontWeight.ExtraBold,fontSize=23.sp,color=Theme2Design.violetDeep)
        }
        Text("${insight.contextTitle} 관계에서 나타나는 나의 성향을 확인해 보세요.",fontSize=14.sp,lineHeight=20.sp,
            color=Theme2Design.textPrimary,textAlign=TextAlign.Center)
        Theme2Panel {
            val accents=listOf(Color(0xFFE9599F),Color(0xFF9076F1),Color(0xFF54B9B6),Color(0xFF79BA76))
            val icons=listOf("heart","friends","flower","star")
            val labels=listOf("대화·활력","정보 이해","갈등·판단","일정 조율")
            nuance.axes.forEachIndexed { i, axis ->
                val accent=accents[i%accents.size]
                val value=axis.rightPercent.coerceIn(0,100)
                val available=axis.answeredCount>=4
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    Theme2ShowcaseArt(icons[i%icons.size],Modifier.size(22.dp),rose=i==0)
                    Column(Modifier.weight(1.0f)) {
                        Text(labels[i%labels.size],fontSize=12.sp,fontWeight=FontWeight.Bold,color=Theme2Design.textPrimary)
                        Text(axis.axisLabel,fontSize=10.sp,color=Theme2Design.textSecondary)
                    }
                    Box(Modifier.weight(.9f).height(9.dp).background(Color(0xFFEDE5F1),CircleShape)) {
                        if(available)Box(Modifier.fillMaxWidth(value/100f).fillMaxHeight().background(
                            Brush.horizontalGradient(listOf(accent.copy(alpha=.65f),accent)),CircleShape))
                    }
                    Text(if(available) "${value}%" else "—",fontWeight=FontWeight.Bold,color=Theme2Design.textPrimary,fontSize=13.sp,
                        modifier=Modifier.width(42.dp),textAlign=TextAlign.End)
                }
            }
            Text("각 축의 오른쪽 방향 응답 비율 · — 응답 근거 부족",fontSize=11.sp,color=Theme2Design.textSecondary)
        }
        Theme2Panel {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                Theme2ShowcaseArt("star",Modifier.size(24.dp))
                Text("종합 분석",fontWeight=FontWeight.ExtraBold,fontSize=17.sp,color=Theme2Design.textPrimary)
            }
            Text(insight.overview,fontSize=14.sp,lineHeight=21.sp,color=Theme2Design.textPrimary)
        }
        Theme2GoldButton(if(detailsVisible)"상세 리포트 접기" else "상세 리포트 보기  ›",onDetails,Modifier.fillMaxWidth())
    }
}
