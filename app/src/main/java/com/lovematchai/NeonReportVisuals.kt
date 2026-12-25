// App page: 로그인·홈·검사 허브·21개 검사 진행 및 결과·내 리포트·설정·공지사항·고객센터
package com.lovematchai

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/** Pure canvas ornament: orbital highlights are decorative, never measures of a result. */
@Composable
internal fun NeonVectorMedallion(art: String, modifier: Modifier = Modifier, accent: Color = NeonAssessmentDesign.accent(art)) {
    if(SignatureArtworkCatalog.get(art)!=null) {
        NeonSignatureArtwork(art,modifier.aspectRatio(1f),accent,compact=true)
        return
    }
    val n = NeonAssessmentDesign
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val u = size.minDimension
            if (u <= 0f) return@Canvas
            val r = u * .43f
            drawCircle(Brush.radialGradient(listOf(accent.copy(alpha=.23f), n.surface.copy(alpha=.44f),
                Color.Transparent), center, u*.51f), u*.51f)
            drawCircle(Brush.linearGradient(listOf(n.surfaceSoft, n.background)), r, center)
            drawCircle(Brush.linearGradient(listOf(accent.copy(alpha=.9f), n.outline, n.violet.copy(alpha=.65f))),
                r, center, style=Stroke(1.1.dp.toPx()))
            drawCircle(accent.copy(alpha=.12f), r*.87f, center, style=Stroke(1.dp.toPx()))
            repeat(2) { i ->
                rotate(if(i==0) -26f else 24f, center) {
                    val top=Offset(center.x-u*.48f, center.y-u*.18f)
                    val orbit=Size(u*.96f,u*.36f)
                    drawOval(accent.copy(alpha=.10f), top, orbit, style=Stroke(3.dp.toPx()))
                    drawArc(Brush.horizontalGradient(listOf(accent, n.blue.copy(alpha=.13f), n.violet)),
                        if(i==0) 8f else 178f, 164f, false, top, orbit, style=Stroke(1.dp.toPx(),cap=StrokeCap.Round))
                }
            }
            val node=Offset(center.x+u*.35f,center.y-u*.27f)
            drawCircle(accent.copy(alpha=.24f),u*.046f,node)
            drawCircle(n.ink,u*.016f,node)
        }
        NeonSymbol(art,Modifier.fillMaxSize(.72f),tint=accent)
    }
}

/** The only source of cell coverage, including partial final cells and invalid inputs. */
internal fun neonSegmentFill(fraction:Float,cells:Int,index:Int):Float {
    val count=cells.coerceIn(1,60)
    if(index !in 0 until count || !fraction.isFinite()) return 0f
    return (fraction.coerceIn(0f,1f)*count-index).coerceIn(0f,1f)
}

/** Cached geometry/brushes; animation invalidates only drawing and never rebuilds paths. */
@Composable
internal fun NeonVectorMeter(fraction: Float, accent: Color, modifier: Modifier = Modifier, cells: Int = 12) {
    val n=NeonAssessmentDesign
    val actual=if(fraction.isFinite()) fraction.coerceIn(0f,1f) else 0f
    val animated=animateFloatAsState(actual,animationSpec=tween(260),label="neonMeter")
    Box(modifier.fillMaxWidth().height(11.dp).progressSemantics(actual).drawWithCache {
        val count=cells.coerceIn(1,60)
        val w=size.width
        val h=size.height
        val gap=(w/(count*5f)).coerceAtMost(3.dp.toPx())
        val cellWidth=((w-gap*(count-1))/count).coerceAtLeast(0f)
        if(cellWidth<=0f || h<=0f) return@drawWithCache onDrawBehind {}
        val radius=CornerRadius(h*.2f,h*.2f)
        val starts=FloatArray(count){it*(cellWidth+gap)}
        val track=Brush.verticalGradient(listOf(n.surfaceSoft,n.outline.copy(alpha=.55f),n.background))
        val fill=Brush.verticalGradient(listOf(n.ink.copy(alpha=.94f),accent,n.blue.copy(alpha=.8f)),
            startY=0f,endY=h)
        val px=.7.dp.toPx()
        onDrawBehind {
            val value=animated.value
            repeat(count) { i ->
                val x=starts[i]
                drawRoundRect(track,Offset(x,0f),Size(cellWidth,h),radius)
                val amount=neonSegmentFill(value,count,i)
                if(amount>0f) {
                    val fillWidth=cellWidth*amount
                    drawRoundRect(fill,Offset(x,0f),Size(fillWidth,h),radius)
                    if(fillWidth>2f*px) drawLine(Color.White.copy(alpha=.45f),
                        Offset(x+fillWidth*.12f,h*.16f),Offset(x+fillWidth*.88f,h*.16f),px,StrokeCap.Round)
                }
            }
        }
    })
}

internal data class ReportPreferenceAxis(val key: String, val title: String, val left: String, val right: String, val mean: Double) {
    // Positive means left according to the existing question engine; zero is the center.
    val position: Float get() = (.5 - mean/4.0).toFloat().coerceIn(0f,1f)
    val direction: String get() = when { mean > .25 -> left; mean < -.25 -> right; else -> "두 방식 함께" }
}

internal fun reportPreferenceAxes(record: ArchivedAssessmentReport): List<ReportPreferenceAxis> {
    if(record.route != Theme2Routes.NBTI_TEST || record.preview) return emptyList()
    val labels=listOf(
        listOf("EI","EI · 에너지·교류","E · 교류 중심","I · 혼자 정리"),
        listOf("SN","SN · 정보 수용","S · 구체적 사실","N · 가능성 연결"),
        listOf("TF","TF · 판단 기준","T · 논리 기준","F · 관계·맥락"),
        listOf("JP","JP · 일정·선택","J · 계획 중심","P · 유연 조정")
    )
    // Historical encrypted records already contain the exact same 2-decimal signal.
    return labels.mapNotNull { (key,title,left,right) ->
        val section=record.sections.firstOrNull { it.title==key && it.answered>0 } ?: return@mapNotNull null
        val prefix="자기보고 선택 방향 · "
        val mean=section.commonLines.firstOrNull { it.startsWith(prefix) }?.removePrefix(prefix)?.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it in -2.0..2.0 } ?: return@mapNotNull null
        ReportPreferenceAxis(key,title,left,right,mean)
    }
}

internal data class ReportResponseSignal(val title: String, val mean: Double)
internal fun reportResponseSignals(record: ArchivedAssessmentReport): List<ReportResponseSignal> =
    if (record.route != Theme2Routes.ADHD_TEST || record.preview) emptyList()
    else record.sections.mapNotNull { section ->
        section.signal?.takeIf { section.answered>0 && it.isFinite() && it in 0.0..4.0 }
            ?.let { ReportResponseSignal(section.title,it) }
    }

@Composable
private fun PreferenceSpectrum(axis: ReportPreferenceAxis) {
    val n=NeonAssessmentDesign
    val pos by animateFloatAsState(axis.position,animationSpec=tween(380),label="preference")
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(axis.title,color=n.ink,fontSize=14.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
            Text(axis.direction,color=n.cyan,fontSize=12.sp,textAlign=TextAlign.End)
        }
        Canvas(Modifier.fillMaxWidth().height(26.dp).semantics { contentDescription = axis.title+" · "+axis.direction }) {
            val inset=10.dp.toPx()
            val y=center.y
            val w=(size.width-2*inset).coerceAtLeast(0f)
            val h=7.dp.toPx()
            drawRoundRect(Brush.horizontalGradient(listOf(n.cyan,n.blue,n.violet)),
                Offset(inset,y-h/2),Size(w,h),CornerRadius(h/2,h/2))
            for(i in 0..4) {
                val x=inset+w*i/4f
                drawLine(n.ink.copy(alpha=if(i==2) .8f else .28f),Offset(x,y-h),Offset(x,y+h),1.dp.toPx())
            }
            val x=inset+w*pos
            val point=Offset(x,y)
            drawCircle(n.ink.copy(alpha=.16f),11.dp.toPx(),point)
            drawCircle(n.ink,5.8.dp.toPx(),point)
            drawCircle(n.background,2.4.dp.toPx(),point)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(axis.left,modifier=Modifier.weight(1f),color=n.muted,fontSize=11.sp)
            Text(axis.right,modifier=Modifier.weight(1f),textAlign=TextAlign.End,color=n.muted,fontSize=11.sp)
        }
    }
}

private val signalColors get() = listOf(NeonAssessmentDesign.cyan,NeonAssessmentDesign.blue,
    NeonAssessmentDesign.violet,NeonAssessmentDesign.pink,Color(0xFFFFD291),Color(0xFF90E9B7))

/** Six real ADHD response signals, not clinical cutoffs. The numerical table labels every axis. */
@Composable
private fun ResponseRadar(signals: List<ReportResponseSignal>) {
    val n=NeonAssessmentDesign
    if(signals.size<3) return
    val colors=signalColors
    Canvas(Modifier.fillMaxWidth().height(178.dp).semantics {
        contentDescription="영역별 자체 응답 신호 도표. 아래 목록에 각 영역의 실제 평균값 표시."
    }) {
        val u=size.minDimension
        val radius=u*.40f
        fun vertex(index:Int,fraction:Float): Offset {
            val a=-Math.PI/2+2*Math.PI*index/signals.size
            return center+Offset(cos(a).toFloat()*radius*fraction,sin(a).toFloat()*radius*fraction)
        }
        fun polygon(fraction:(Int)->Float)=Path().apply {
            signals.indices.forEach { i -> val p=vertex(i,fraction(i)); if(i==0) moveTo(p.x,p.y) else lineTo(p.x,p.y) };close()
        }
        drawCircle(Brush.radialGradient(listOf(n.blue.copy(alpha=.14f),Color.Transparent)),radius*1.18f)
        for(level in 1..4) drawPath(polygon { level/4f },n.outline,style=Stroke(1.dp.toPx()))
        signals.indices.forEach { i ->
            val color=colors[i%colors.size]
            drawLine(color.copy(alpha=.45f),center,vertex(i,1f),1.dp.toPx())
            drawCircle(color,3.dp.toPx(),vertex(i,1.08f))
        }
        val profile=polygon { (signals[it].mean/4.0).toFloat() }
        drawPath(profile,Brush.linearGradient(listOf(n.cyan.copy(alpha=.30f),n.violet.copy(alpha=.32f))))
        drawPath(profile,n.cyan.copy(alpha=.16f),style=Stroke(7.dp.toPx(),cap=StrokeCap.Round))
        drawPath(profile,Brush.linearGradient(listOf(n.cyan,n.violet)),style=Stroke(2.dp.toPx(),cap=StrokeCap.Round))
        signals.forEachIndexed { i,s ->
            val p=vertex(i,(s.mean/4.0).toFloat())
            drawCircle(colors[i%colors.size].copy(alpha=.24f),7.dp.toPx(),p)
            drawCircle(n.ink,3.dp.toPx(),p)
            val labelPoint=vertex(i,1.15f)
            drawCircle(colors[i%colors.size],8.dp.toPx(),labelPoint)
            val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color=android.graphics.Color.WHITE
                textSize=9.dp.toPx()
                textAlign=Paint.Align.CENTER
                typeface=Typeface.create(Typeface.DEFAULT,Typeface.BOLD)
            }
            drawContext.canvas.nativeCanvas.drawText((i+1).toString(),labelPoint.x,labelPoint.y+paint.textSize*.35f,paint)
        }
    }
}

/** No score is synthesized for draft assessments, psychopathy, or absent legacy data. */
@Composable
internal fun NeonReportDataVisual(record: ArchivedAssessmentReport, professional: Boolean) {
    val n=NeonAssessmentDesign
    val accent=n.accent(record.art)
    val axes=reportPreferenceAxes(record)
    val signals=reportResponseSignals(record)
    NeonPanel(accent=accent) {
        when {
            axes.isNotEmpty() -> {
                Text(if(axes.size==4) "네 가지 선호 스펙트럼" else "선호 스펙트럼 · ${axes.size}/4개 축",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
                Text("가운데는 두 방식을 함께 선택한 응답에 해당합니다. 우열이나 성격 확률이 아닙니다.",
                    color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                axes.forEachIndexed { i,axis ->
                    if(i>0) HorizontalDivider(color=n.outline.copy(alpha=.6f))
                    PreferenceSpectrum(axis)
                }
            }
            signals.isNotEmpty() -> {
                Text("영역별 자기보고 응답",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
                Text("자체 문항 선택값의 평균(0–4)이며 임상 점수나 진단 기준이 아닙니다.",color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                if(professional && signals.size>=3) {
                    ResponseRadar(signals)
                    Text("그래프 축 번호",color=n.muted,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
                }
                signals.forEachIndexed { i,s ->
                    val color=signalColors[i%signalColors.size]
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(19.dp).background(color,CircleShape),contentAlignment=Alignment.Center) {
                            Text((i+1).toString(),color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold)
                        }
                        Text(s.title,color=n.ink,fontWeight=FontWeight.SemiBold,fontSize=13.sp,modifier=Modifier.weight(1f))
                        Text(String.format(java.util.Locale.US,"%.2f / 4",s.mean),color=n.muted,fontSize=12.sp)
                    }
                    NeonVectorMeter((s.mean/4.0).toFloat(),color)
                }
            }
            else -> {
                Text("영역별 응답 기록",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
                Text("문항 응답의 범위만 표시하며 분석 점수나 위험 등급이 아닙니다.",color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                if(record.sections.isEmpty()) Text("표시할 영역 기록이 없습니다.",color=n.muted,fontSize=13.sp)
                record.sections.forEach { s ->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text(s.title,color=n.ink,fontSize=13.sp,modifier=Modifier.weight(1f))
                        Text("${s.answered} / ${s.total}",color=accent,fontSize=12.sp)
                    }
                    NeonVectorMeter(neonCompletionFraction(s.answered,s.total),accent,cells=s.total.coerceIn(1,30))
                }
            }
        }
    }
}

@Composable
internal fun NeonGateHeading(title: String, art: String, accent: Color) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        NeonVectorMedallion(art,Modifier.size(58.dp),accent)
        Text(title,color=NeonAssessmentDesign.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold,
            modifier=Modifier.weight(1f))
    }
}

/** Form presentation only; validation, keyboard and callbacks remain in the caller. */
@Composable
internal fun neonInputColors(): TextFieldColors {
    val n=NeonAssessmentDesign
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor=n.ink, unfocusedTextColor=n.ink,
        focusedContainerColor=n.background.copy(alpha=.65f), unfocusedContainerColor=n.background.copy(alpha=.48f),
        focusedBorderColor=n.cyan, unfocusedBorderColor=n.outline,
        focusedLabelColor=n.cyan, unfocusedLabelColor=n.muted, cursorColor=n.cyan
    )
}
