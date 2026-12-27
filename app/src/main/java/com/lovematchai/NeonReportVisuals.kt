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
import android.text.TextPaint
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt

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

internal fun reportTopPreferenceAxes(axes: List<ReportPreferenceAxis>): List<ReportPreferenceAxis> =
    axes.filter { kotlin.math.abs(it.mean) > 0.25 }
        .sortedByDescending { kotlin.math.abs(it.mean) }
        .take(2)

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
        val section=record.sections.firstOrNull { it.title==key && it.answered>=3 } ?: return@mapNotNull null
        val prefix="자기보고 선택 방향 · "
        val mean=section.commonLines.firstOrNull { it.startsWith(prefix) }?.removePrefix(prefix)?.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it in -2.0..2.0 } ?: return@mapNotNull null
        ReportPreferenceAxis(key,title,left,right,mean)
    }
}

internal data class ReportResponseSignal(val title: String, val mean: Double, val answered: Int = 1)
internal fun reportSectionSignal(record: ArchivedAssessmentReport, section: ArchivedReportSection): Double? {
    if (record.route in setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST)) return null
    return section.signal?.takeIf { it.isFinite() && it in 0.0..4.0 }
}

internal data class ReportOrdinalSignal(val title: String, val median: Int, val answered: Int)

internal fun reportOrdinalSectionSignal(
    record: ArchivedAssessmentReport,
    section: ArchivedReportSection
): Int? {
    if (record.route !in setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST)) return null
    return section.ordinalSignal?.takeIf { section.answered > 0 && it in 0..4 }
}

internal fun reportOrdinalSignals(record: ArchivedAssessmentReport): List<ReportOrdinalSignal> =
    if (record.preview || record.route !in setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST)) emptyList()
    else record.sections.mapNotNull { section ->
        reportOrdinalSectionSignal(record, section)?.let {
            ReportOrdinalSignal(section.title.substringBefore(" · "), it, section.answered)
        }
    }

/** The archived overview already owns the ordinal meter; keep it in detail only for previews. */
internal fun reportShouldShowOrdinalMeterInSection(
    record: ArchivedAssessmentReport,
    section: ArchivedReportSection
): Boolean = reportOrdinalSectionSignal(record, section) != null && reportOrdinalSignals(record).isEmpty()

/** Avoid repeating a section mean when the overview already renders that same signal as a tile. */
internal fun reportShouldShowSectionSignalMeter(
    record: ArchivedAssessmentReport,
    section: ArchivedReportSection,
    professional: Boolean
): Boolean {
    if (reportSectionSignal(record, section) == null) return false
    if (reportResponseSignals(record).any { it.title == section.title }) return false
    val sectionKey = section.title.substringBefore(" · ")
    val group = reportDraftIndexGroups(record).firstOrNull { candidate ->
        candidate.signals.any { it.title == sectionKey }
    } ?: return true
    // General overview always renders per-section tiles. Professional overview does so
    // only for radar groups; smaller groups retain their detail-card meter.
    return professional && group.signals.size < 3
}

internal fun reportOneStageDomainsAreIndependent(route: Int): Boolean =
    route == Theme2Routes.ADHD_TEST || route == Theme2Routes.PSYCHOPATHY_TEST

internal fun reportResponseSignals(record: ArchivedAssessmentReport): List<ReportResponseSignal> =
    if (record.route !in setOf(Theme2Routes.ADHD_TEST, Theme2Routes.PSYCHOPATHY_TEST) || record.preview) emptyList()
    else record.sections.mapNotNull { section ->
        section.signal?.takeIf { section.answered>0 && it.isFinite() && it in 0.0..4.0 }
            ?.let { ReportResponseSignal(section.title,it,section.answered) }
    }

/** Generic answer-count weighting; only combine values after confirming a shared measurement meaning and scale. */
internal fun reportResponseWeightedMean(signals: List<ReportResponseSignal>): Double? {
    val valid = signals.filter { it.answered > 0 && it.mean.isFinite() && it.mean in 0.0..4.0 }
    val totalAnswers = valid.sumOf { it.answered }
    if (totalAnswers == 0) return null
    return valid.sumOf { it.mean * it.answered } / totalAnswers
}


/** Suppress a graph caption when the same two domains already have a comparison in one narrative paragraph. */
internal fun reportNarrativeAlreadyExplainsSignalContrast(
    narrative: String,
    higherTitle: String,
    lowerTitle: String
): Boolean {
    val contrastTerms = listOf("대비", "차이", "보다", "높게", "낮게", "상대적")
    return narrative.split("\n\n").any { paragraph ->
        paragraph.contains(higherTitle) && paragraph.contains(lowerTitle) &&
            contrastTerms.any { term -> paragraph.contains(term) }
    }
}

internal data class ReportSignalContrast(
    val higherTitle: String, val higherMean: Double,
    val lowerTitle: String, val lowerMean: Double,
    val gap: Double
)

/** Only surface a descriptive contrast when each domain has enough evidence and the gap is clear. */
internal fun reportSignalContrast(signals: List<ReportResponseSignal>): ReportSignalContrast? {
    val valid = signals.filter { it.answered >= 3 && it.mean.isFinite() && it.mean in 0.0..4.0 }
    if (valid.size < 3) return null
    val highest = valid.maxOf { it.mean }
    val lowest = valid.minOf { it.mean }
    val highSignals = valid.filter { kotlin.math.abs(it.mean - highest) < 0.000001 }
    val lowSignals = valid.filter { kotlin.math.abs(it.mean - lowest) < 0.000001 }
    if (highSignals.size != 1 || lowSignals.size != 1 || highest - lowest < 1.0) return null
    return ReportSignalContrast(
        highSignals.single().title, highest,
        lowSignals.single().title, lowest,
        highest - lowest
    )
}

@Composable
private fun ReportSignalContrastNote(group: ReportDraftIndexGroup, narrative: String) {
    val contrast = reportSignalContrast(group.signals) ?: return
    if (reportNarrativeAlreadyExplainsSignalContrast(narrative, contrast.higherTitle, contrast.lowerTitle)) return
    Text(
        "같은 ${group.metric} 기준에서 ${contrast.higherTitle}의 평균 응답값은 ${String.format(java.util.Locale.US, "%.2f", contrast.higherMean)}점, ${contrast.lowerTitle}은 ${String.format(java.util.Locale.US, "%.2f", contrast.lowerMean)}점으로 ${String.format(java.util.Locale.US, "%.2f", contrast.gap)}점 차이가 납니다.",
        color = NeonAssessmentDesign.ink,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

internal data class ReportDraftIndexGroup(
    val title: String, val metric: String, val meaning: String,
    val mean: Double, val signals: List<ReportResponseSignal>
)

/** Aggregate only domains with the same metric and interpretation meaning. */
internal fun reportDraftIndexGroups(record: ArchivedAssessmentReport): List<ReportDraftIndexGroup> {
    // Routes 118/119 and 125–129 use ordinal frequency categories; routes 121/130 use
    // composite ordinal impact categories; routes 123/132 use ordinal agreement categories. Do not
    // render arithmetic means as radar/index values for these routes, including legacy snapshots.
    if (record.route !in Theme2Routes.draftRoutes ||
        record.route in setOf(118, 119, 120, 121, 123, 125, 126, 127, 128, 129, 130, Theme2Routes.BPD_TEST) ||
        record.preview
    ) return emptyList()
    val valid = record.sections.mapNotNull { section ->
        val mean = section.signal?.takeIf { section.answered > 0 && it.isFinite() && it in 0.0..4.0 }
            ?: return@mapNotNull null
        val descriptor = section.commonLines.firstOrNull()?.split(" · ", limit = 2)
            ?.takeIf { it.size == 2 } ?: return@mapNotNull null
        val count = section.generalLines.firstOrNull { it.startsWith("점수화 가능한 응답 ") }
            ?.substringAfter("점수화 가능한 응답 ")?.substringBefore("개")?.toIntOrNull()
            ?.takeIf { it > 0 } ?: section.answered
        Triple(section, descriptor, mean to count)
    }
    val metricCountsByMeaning = valid.groupBy { it.second[1] }
        .mapValues { (_, rows) -> rows.map { it.second[0] }.distinct().size }
    return valid.groupBy { row ->
        // Attachment anxiety and intimacy avoidance are independent axes.
        // Keep them separate even though their response metric and meaning match.
        val independentAxis = when {
            record.route == 122 -> row.first.title.substringBefore(" · ")
            record.route == Theme2Routes.AUTISM_TEST &&
                row.first.title.startsWith("발달 시기와 생활 영향") -> "발달 시기와 생활 영향"
            else -> ""
        }
        Triple(row.second[0], row.second[1], independentAxis)
    }.mapNotNull { (key, rows) ->
        val weight = rows.sumOf { it.third.second }
        if (weight <= 0) return@mapNotNull null
        val mean = rows.sumOf { it.third.first * it.third.second } / weight
        val meaning = key.second
        val label = when {
            record.route == 122 -> "${record.title} · ${key.third}"
            record.route == Theme2Routes.AUTISM_TEST && key.third.isNotBlank() ->
                "${record.title} · 발달 맥락"
            record.route == Theme2Routes.AUTISM_TEST && key.first == "불편·생활 영향" ->
                "${record.title} · 생활 기능 영향"
            (metricCountsByMeaning[meaning] ?: 0) > 1 -> "${record.title} · ${key.first}"
            meaning.contains("심리적 자원") -> "${record.title} 자원 지수"
            meaning.contains("패턴") -> "${record.title} 패턴 지수"
            else -> "${record.title} 지수"
        }
        ReportDraftIndexGroup(label, key.first, meaning, mean,
            rows.map { ReportResponseSignal(it.first.title.substringBefore(" · "), it.third.first, it.third.second) })
    }.sortedBy { it.title }
}

@Composable
private fun NeonIndexOrb(fraction: Float, accent: Color, valueLabel: String) {
    val n = NeonAssessmentDesign
    Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension * .39f
            val stroke = size.minDimension * .055f
            drawCircle(Brush.radialGradient(listOf(accent.copy(alpha=.20f), Color.Transparent)), r*1.35f)
            drawCircle(n.outline.copy(alpha=.75f), r, style=Stroke(stroke*.55f))
            drawCircle(n.blue.copy(alpha=.12f), r*.78f, style=Stroke(stroke*.5f))
            for (i in 0 until 48) {
                val angle = Math.toRadians(i*7.5)
                val inner = r*1.12f
                val outer = r*(if(i%4==0) 1.23f else 1.17f)
                val a = Offset(center.x+cos(angle).toFloat()*inner,center.y+sin(angle).toFloat()*inner)
                val b = Offset(center.x+cos(angle).toFloat()*outer,center.y+sin(angle).toFloat()*outer)
                drawLine(if(i%4==0) accent.copy(alpha=.85f) else n.outline, a,b, if(i%4==0) 1.3.dp.toPx() else .7.dp.toPx())
            }
            val sweep = 360f * fraction.coerceIn(0f,1f)
            drawArc(Brush.sweepGradient(listOf(n.cyan,n.blue,n.violet,n.cyan)),
                -90f,sweep,false,Offset(center.x-r,center.y-r),Size(r*2,r*2),
                style=Stroke(stroke,cap=StrokeCap.Round))
            val angle = Math.toRadians((-90f+sweep).toDouble())
            val node=Offset(center.x+cos(angle).toFloat()*r,center.y+sin(angle).toFloat()*r)
            drawCircle(accent.copy(alpha=.30f),stroke*1.25f,node)
            drawCircle(Color.White,stroke*.38f,node)
            drawOval(accent.copy(alpha=.20f),Offset(center.x-r*1.15f,center.y-r*.34f),
                Size(r*2.3f,r*.68f),style=Stroke(1.dp.toPx()))
        }
        Text(valueLabel,color=n.ink,fontSize=22.sp,fontWeight=FontWeight.ExtraBold)
    }
}

@Composable
private fun NeonReportIndexHero(
    title: String, fraction: Float, accent: Color, detail: String
) {
    val n=NeonAssessmentDesign
    Column(Modifier.fillMaxWidth().padding(vertical=6.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
        NeonIndexOrb(fraction,accent,"${(fraction.coerceIn(0f,1f)*100).roundToInt()}%")
        Text(title,color=n.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
        Text("$detail · $REPORT_INDEX_SCALE_NOTE",color=n.muted,fontSize=11.sp,lineHeight=16.sp,textAlign=TextAlign.Center)
    }
}

@Composable
internal fun PreferenceSpectrum(axis: ReportPreferenceAxis) {
    val n=NeonAssessmentDesign
    val pos by animateFloatAsState(axis.position,animationSpec=tween(380),label="preference")
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = reportUsesStackedLayout(maxWidth.value, androidx.compose.ui.platform.LocalDensity.current.fontScale)
            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(axis.title, color=n.ink, fontSize=15.sp, lineHeight=21.sp, fontWeight=FontWeight.Bold)
                    Text(axis.direction, color=n.cyan, fontSize=13.sp, lineHeight=19.sp)
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text(axis.title,color=n.ink,fontSize=15.sp,lineHeight=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                    Text(axis.direction,color=n.cyan,fontSize=13.sp,lineHeight=19.sp,
                        textAlign=TextAlign.End,modifier=Modifier.weight(1f))
                }
            }
        }
        Canvas(Modifier.fillMaxWidth().height(26.dp)) {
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

@Composable
internal fun NeonOrdinalCategoryMeter(value: Int, accent: Color) {
    val n = NeonAssessmentDesign
    if (value !in 0..4) return
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        (0..4).forEach { category ->
            val selected = category == value
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    Modifier.fillMaxWidth().height(11.dp)
                        .background(
                            if (selected) Brush.linearGradient(listOf(accent, n.violet, n.blue))
                            else Brush.verticalGradient(listOf(n.surfaceSoft, n.background)),
                            RoundedCornerShape(7.dp)
                        )
                        .border(
                            1.dp,
                            if (selected) accent.copy(alpha = .95f) else n.outline,
                            RoundedCornerShape(7.dp)
                        )
                )
                Text(
                    category.toString(),
                    color = if (selected) accent else n.muted,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal
                )
            }
        }
    }
}

/** Actual self-report domain signals; displayed as response-scale values, never clinical cutoffs. */
@Composable
private fun ResponseRadar(signals: List<ReportResponseSignal>) {
    val n=NeonAssessmentDesign
    if(signals.size<3) return
    val colors=signalColors
    Canvas(Modifier.fillMaxWidth().height(232.dp)) {
        val radius=minOf(size.width*.33f,size.height*.38f)
        val center=Offset(size.width/2f,size.height/2f)
        fun vertex(index:Int,fraction:Float): Offset {
            val a=-Math.PI/2+2*Math.PI*index/signals.size
            return center+Offset(cos(a).toFloat()*radius*fraction,sin(a).toFloat()*radius*fraction)
        }
        fun polygon(fraction:(Int)->Float)=Path().apply {
            signals.indices.forEach { i -> val p=vertex(i,fraction(i)); if(i==0) moveTo(p.x,p.y) else lineTo(p.x,p.y) };close()
        }
        drawCircle(Brush.radialGradient(listOf(n.blue.copy(alpha=.14f),Color.Transparent)),radius*1.18f,center)
        for(level in 1..4) drawPath(polygon { level/4f },n.outline,style=Stroke(1.dp.toPx()))
        signals.indices.forEach { i ->
            val color=colors[i%colors.size]
            drawLine(color.copy(alpha=.45f),center,vertex(i,1f),1.dp.toPx())
        }
        val profile=polygon { (signals[it].mean/4.0).toFloat() }
        drawPath(profile,Brush.linearGradient(listOf(n.cyan.copy(alpha=.30f),n.violet.copy(alpha=.32f))))
        drawPath(profile,n.cyan.copy(alpha=.16f),style=Stroke(7.dp.toPx(),cap=StrokeCap.Round))
        drawPath(profile,Brush.linearGradient(listOf(n.cyan,n.violet)),style=Stroke(2.dp.toPx(),cap=StrokeCap.Round))
        val indexPaint=TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color=android.graphics.Color.rgb(6,19,41)
            textSize=9.dp.toPx()
            textAlign=Paint.Align.CENTER
            typeface=Typeface.create(Typeface.DEFAULT,Typeface.BOLD)
        }
        signals.forEachIndexed { i, signal ->
            val valuePoint=vertex(i,(signal.mean/4.0).toFloat())
            val color=colors[i%colors.size]
            drawCircle(color.copy(alpha=.24f),7.dp.toPx(),valuePoint)
            drawCircle(n.ink,3.dp.toPx(),valuePoint)
            val axisMarker=vertex(i,1.04f)
            drawCircle(Color.White,7.dp.toPx(),axisMarker)
            drawCircle(color,7.dp.toPx(),axisMarker,style=Stroke(1.5.dp.toPx()))
            drawContext.canvas.nativeCanvas.drawText((i+1).toString(),
                axisMarker.x,axisMarker.y+indexPaint.textSize*.35f,indexPaint)
        }
    }
}

/** Radar/vector plot for measures that share one exact metric, meaning and timeframe. */
@Composable
internal fun NeonQuestionVectorGraph(
    measures: List<ProfessionalReportMeasure>,
    accent: Color,
    groupNumber: Int
) {
    val eligible = measures.filter { it.numericValue != null && it.numericValue in 0.0..4.0 }
    if (eligible.size < 3 || eligible.map { it.comparisonKey }.distinct().size != 1) return
    val n = NeonAssessmentDesign
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("벡터 비교 $groupNumber · 같은 측정 기준", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Canvas(Modifier.fillMaxWidth().height(220.dp)) {
            val count = eligible.size
            val radius = minOf(size.width * .31f, size.height * .34f)
            val center = Offset(size.width / 2f, size.height * .47f)
            fun vertex(index: Int, fraction: Float): Offset {
                val angle = -Math.PI / 2 + 2 * Math.PI * index / count
                return center + Offset(cos(angle).toFloat() * radius * fraction, sin(angle).toFloat() * radius * fraction)
            }
            fun polygon(fraction: (Int) -> Float) = Path().apply {
                eligible.indices.forEach { index ->
                    val point = vertex(index, fraction(index))
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
                close()
            }
            for (level in 1..4) drawPath(polygon { level / 4f }, n.outline, style = Stroke(1.dp.toPx()))
            eligible.indices.forEach { index ->
                drawLine(n.outline.copy(alpha = .8f), center, vertex(index, 1f), .8.dp.toPx())
            }
            val markerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 8.dp.toPx()
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val profile = polygon { (eligible[it].numericValue!! / 4.0).toFloat() }
            drawPath(profile, Brush.linearGradient(listOf(n.cyan.copy(alpha = .28f), n.violet.copy(alpha = .32f))))
            drawPath(profile, Brush.linearGradient(listOf(n.cyan, accent)), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            eligible.forEachIndexed { index, measure ->
                val point = vertex(index, (measure.numericValue!! / 4.0).toFloat())
                drawCircle(accent.copy(alpha = .25f), 7.dp.toPx(), point)
                drawCircle(n.ink, 3.dp.toPx(), point)
                val marker = vertex(index, 1.12f)
                drawCircle(n.surfaceSoft, 7.dp.toPx(), marker)
                drawCircle(accent, 7.dp.toPx(), marker, style = Stroke(1.2.dp.toPx()))
                drawContext.canvas.nativeCanvas.drawText((index + 1).toString(),
                    marker.x, marker.y + markerPaint.textSize * .35f, markerPaint)
            }
        }
        Text("그래프의 축 번호는 아래 측정 목록의 번호와 연결됩니다. 0–4 자체 척도이며 인구 백분위가 아닙니다.",
            color = n.muted, fontSize = 10.sp, lineHeight = 14.sp)
    }
}


private const val REPORT_INDEX_SCALE_NOTE = "0–100은 0–4 자기보고 평균의 단순 환산이며 백분위나 진단 점수가 아닙니다."

@Composable
private fun NeonReportIndexLabel(title: String, mean: Double, detail: String) {
    val n=NeonAssessmentDesign
    Column(Modifier.fillMaxWidth().padding(vertical=5.dp),
        horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Text("${(mean.coerceIn(0.0,4.0)/4.0*100).roundToInt()}%",
            color=n.ink,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
        Text(title,color=n.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
        Text("$detail · $REPORT_INDEX_SCALE_NOTE",color=n.muted,fontSize=11.sp,lineHeight=16.sp,textAlign=TextAlign.Center)
    }
}

/** Measured values keep their graph legend number only when a radar axis uses it. */
@Composable
private fun NeonReportMetricTile(
    index: Int? = null,
    title: String,
    value: String,
    detail: String,
    fraction: Float,
    accent: Color
) {
    val n = NeonAssessmentDesign
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF142D49), Color(0xFF0C1C34))), shape)
            .border(1.dp, accent.copy(alpha = .30f), shape)
            .padding(horizontal = 13.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = reportUsesStackedLayout(maxWidth.value,
                androidx.compose.ui.platform.LocalDensity.current.fontScale)
            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    NeonReportMetricLabel(index, title, accent)
                    Text(value, color = accent, fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.ExtraBold)
                }
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) { NeonReportMetricLabel(index, title, accent) }
                    Text(value, color = accent, fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        NeonVectorMeter(fraction.coerceIn(0f, 1f), accent)
        Text(detail, color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun NeonReportMetricLabel(index: Int?, title: String, accent: Color) {
    val n = NeonAssessmentDesign
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (index != null) {
            Box(Modifier.size(27.dp).background(accent.copy(alpha = .13f), CircleShape)
                .border(1.dp, accent.copy(alpha = .65f), CircleShape), contentAlignment = Alignment.Center) {
                Text((index + 1).toString().padStart(2, '0'), color = n.ink,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Box(Modifier.width(3.dp).height(18.dp).background(accent, RoundedCornerShape(2.dp)))
        }
        Text(title, color = n.ink, fontSize = 14.sp, lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun NeonPreferenceHighlight(axis: ReportPreferenceAxis, index: Int, modifier: Modifier) {
    val n = NeonAssessmentDesign
    Column(modifier.background(Brush.verticalGradient(listOf(Color(0xFF1A3654), Color(0xFF0F233D))),
        RoundedCornerShape(16.dp)).border(1.dp,n.cyan.copy(alpha=.27f),RoundedCornerShape(16.dp)).padding(13.dp),
        verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Text("${index+1}위 · ${axis.key}",color=n.cyan,fontSize=12.sp,fontWeight=FontWeight.Bold)
        Text(axis.direction,color=n.ink,fontSize=17.sp,lineHeight=24.sp,fontWeight=FontWeight.ExtraBold)
        Text(axis.title,color=n.muted,fontSize=12.sp,lineHeight=18.sp)
    }
}

/** No score is synthesized for draft assessments, psychopathy, or absent legacy data. */
@Composable
internal fun NeonReportDataVisual(record: ArchivedAssessmentReport, professional: Boolean) {
    val n=NeonAssessmentDesign
    val accent=n.accent(record.art)
    val axes=reportPreferenceAxes(record)
    val signals=reportResponseSignals(record)
    val draftGroups=reportDraftIndexGroups(record)
    val ordinalSignals=reportOrdinalSignals(record)
    val topPreferenceAxes = reportTopPreferenceAxes(axes)
    if (professional && topPreferenceAxes.isNotEmpty()) {
        NeonPanel(accent=accent) {
            Text("뚜렷한 선호 성향",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (reportUsesStackedLayout(maxWidth.value, androidx.compose.ui.platform.LocalDensity.current.fontScale)) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topPreferenceAxes.forEachIndexed { index, axis ->
                            NeonPreferenceHighlight(axis, index, Modifier.fillMaxWidth())
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        topPreferenceAxes.forEachIndexed { index, axis ->
                            NeonPreferenceHighlight(axis, index, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    } else if (professional && signals.isNotEmpty() && reportOneStageDomainsAreIndependent(record.route)) {
        NeonPanel(accent=accent) {
            Text("영역별 독립 측정값",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
            Text(
                if(record.route==Theme2Routes.ADHD_TEST)
                    "각 항목은 주의 유지, 정보 정리, 시작·마무리, 활동 조절, 반응 억제, 전환이라는 서로 다른 실행 과정을 나타냅니다. 하나의 총점이나 우열 순위로 합산하지 않습니다."
                else
                    "각 항목은 목표 우선순위, 보상 지향, 정서 신호, 충동적 선택이라는 서로 다른 행동 주제입니다. 하나의 성향 지수나 위험도·진단 점수로 합산하지 않습니다.",
                color=n.muted,fontSize=12.sp,lineHeight=18.sp
            )
            signals.forEachIndexed { index, signal ->
                NeonReportMetricTile(
                    title = signal.title,
                    value = String.format(java.util.Locale.US, "%.2f / 4", signal.mean),
                    detail = "점수화 항목 ${signal.answered}개 · 자기보고 평균",
                    fraction = (signal.mean / 4.0).toFloat(),
                    accent = signalColors[index % signalColors.size]
                )
            }
            Text("0–4 값은 자체 문항의 자기보고 평균이며 임상적 중증도나 사람의 가치를 뜻하지 않습니다.",
                color=n.muted,fontSize=11.sp,lineHeight=16.sp)
        }
        // The same independent values would otherwise be drawn again in the common panel.
        if (ordinalSignals.isEmpty() && axes.isEmpty()) return
    } else if (professional && draftGroups.isNotEmpty()) {
        NeonPanel(accent=accent) {
            Text("전체 측정 지수",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
            if (record.route == 122) {
                Text("관계 불안과 친밀감 회피는 서로 독립적인 두 축입니다. 각 축을 따로 읽으며 하나의 종합 점수로 합산하지 않습니다.",
                    color=n.muted,fontSize=12.sp,lineHeight=18.sp)
            }
            if (draftGroups.any { it.signals.size >= 3 }) {
                Text("각 축은 독립적인 영역 평균입니다. 다각형 연결은 높낮이를 비교하기 위한 시각적 윤곽이며, 축 사이의 상관이나 인과를 의미하지 않습니다.",
                    color=n.muted,fontSize=12.sp,lineHeight=18.sp)
            }
            draftGroups.forEachIndexed { index, group ->
                if(index>0) HorizontalDivider(color=n.outline.copy(alpha=.55f))
                if(group.signals.size>=3) {
                    val scoredResponses = group.signals.sumOf { it.answered }
                    NeonReportIndexLabel(group.title,group.mean,
                        "${group.metric} · ${String.format(java.util.Locale.US,"%.2f",group.mean)}/4 · 점수화 항목 ${scoredResponses}개")
                    // Domain means are independent measurements; do not draw synthetic links between them.
                    ResponseRadar(group.signals)
                    ReportSignalContrastNote(group, if (professional) record.professionalText else record.generalText)
                    Text(
                        "중심은 0, 바깥 테두리는 4입니다. 번호는 아래 영역 카드와 연결되며 다각형은 영역별 평균 응답값의 윤곽입니다.",
                        color = n.muted, fontSize = 11.sp, lineHeight = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)
                    )
                    group.signals.forEachIndexed { signalIndex, signal ->
                        NeonReportMetricTile(
                            index = signalIndex,
                            title = signal.title,
                            value = String.format(java.util.Locale.US, "%.2f / 4", signal.mean),
                            detail = "점수화 항목 ${signal.answered}개 · ${group.metric}",
                            fraction = (signal.mean / 4.0).toFloat(),
                            accent = signalColors[signalIndex % signalColors.size]
                        )
                    }
                } else NeonReportIndexHero(group.title,(group.mean/4.0).toFloat(),accent,
                    "${group.metric} · ${String.format(java.util.Locale.US,"%.2f",group.mean)}/4 · ${(group.mean/4.0*100).roundToInt()}%")
            }
            Text("서로 다른 측정 의미·척도는 하나의 점수로 합산하지 않았습니다.",color=n.muted,fontSize=11.sp,lineHeight=16.sp)
        }
    }
    NeonPanel(accent=accent) {
        when {
            ordinalSignals.isNotEmpty() -> {
                Text(if (professional) "영역별 중앙 응답 범주" else "영역별 응답 범주",
                    color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
                Text("각 영역의 중앙 응답 범주를 0~4 순서로 표시합니다. 범주 간 간격이 같거나 백분위·중증도 점수라는 뜻은 아닙니다.",
                    color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                ordinalSignals.forEachIndexed { index, signal ->
                    if (index > 0) HorizontalDivider(color=n.outline.copy(alpha=.6f))
                    Text(signal.title,color=n.ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
                    Text("중앙 범주 ${signal.median}/4 · 점수화 응답 ${signal.answered}개",
                        color=n.muted,fontSize=11.sp)
                    NeonOrdinalCategoryMeter(signal.median,signalColors[index % signalColors.size])
                }
            }
            axes.isNotEmpty() -> {
                Text(if(axes.size==4) "네 가지 선호 스펙트럼" else "선호 스펙트럼 · ${axes.size}/4개 축",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
                Text("가운데는 평균 선호가 중앙에 가까운 위치입니다. 중간 선택과 반대 방향이 섞인 경우 모두 가능하며, 우열이나 성격 확률이 아닙니다.",
                    color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                axes.forEachIndexed { i,axis ->
                    if(i>0) HorizontalDivider(color=n.outline.copy(alpha=.6f))
                    PreferenceSpectrum(axis)
                }
            }
            signals.isNotEmpty() -> {
                Text("영역별 측정값",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
                Text("자체 문항 선택값의 평균(0–4)이며 임상 점수나 진단 기준이 아닙니다.",color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                signals.forEachIndexed { i, signal ->
                    NeonReportMetricTile(
                        title = signal.title,
                        value = String.format(java.util.Locale.US, "%.2f / 4", signal.mean),
                        detail = "점수화 항목 ${signal.answered}개 · 자기보고 평균",
                        fraction = (signal.mean / 4.0).toFloat(),
                        accent = signalColors[i % signalColors.size]
                    )
                }
            }
            !professional && draftGroups.isNotEmpty() -> {
                Text("영역별 특성 분포",color=n.ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
                Text(if (record.route == 122)
                    "관계 불안과 친밀감 회피는 서로 독립적인 두 축입니다. 각 영역을 따로 표시하며 하나의 종합 점수로 합산하지 않습니다."
                else
                    "같은 측정 의미와 척도 안에서 각 영역의 상대적인 높낮이를 보여줍니다. 각 축은 독립적인 0–4 평균이며, 다각형 연결은 상관·인과가 아닌 시각적 윤곽입니다. 서로 다른 기준은 합산하지 않았습니다.",
                    color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                draftGroups.forEachIndexed { index, group ->
                    if(index>0) HorizontalDivider(color=n.outline.copy(alpha=.6f))
                    Text(group.title,color=n.ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
                    Text("${group.metric} · ${group.meaning}",color=n.muted,fontSize=11.sp)
                    if(group.signals.size>=3) {
                        ResponseRadar(group.signals)
                        ReportSignalContrastNote(group, if (professional) record.professionalText else record.generalText)
                        Text(
                            "중심은 0, 바깥 테두리는 4입니다. 번호는 아래 영역 카드와 연결되며 다각형은 영역별 평균 응답값의 윤곽입니다.",
                            color = n.muted, fontSize = 11.sp, lineHeight = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)
                        )
                        group.signals.forEachIndexed { signalIndex, signal ->
                            NeonReportMetricTile(
                                index = signalIndex,
                                title = signal.title,
                                value = String.format(java.util.Locale.US, "%.2f / 4", signal.mean),
                                detail = "점수화 항목 ${signal.answered}개 · ${group.metric}",
                                fraction = (signal.mean / 4.0).toFloat(),
                                accent = signalColors[signalIndex % signalColors.size]
                            )
                        }
                    } else {
                        group.signals.forEachIndexed { signalIndex, signal ->
                            NeonReportMetricTile(
                                title = signal.title,
                                value = String.format(java.util.Locale.US, "%.2f / 4", signal.mean),
                                detail = "점수화 항목 ${signal.answered}개 · ${group.metric}",
                                fraction = (signal.mean / 4.0).toFloat(),
                                accent = signalColors[signalIndex % signalColors.size]
                            )
                        }
                    }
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
