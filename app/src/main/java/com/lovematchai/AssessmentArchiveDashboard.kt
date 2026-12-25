// App page: 내 리포트 보관함(11) — 종합 검사 진척도 대시보드
package com.lovematchai

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class AssessmentCategoryProgress(val title: String, val completed: Int, val total: Int) {
    val fraction: Float get() = neonCompletionFraction(completed, total)
}
internal data class AssessmentArchiveProgress(
    val categories: List<AssessmentCategoryProgress>,
    val completed: Int, val total: Int, val draftCount: Int,
    val answers: Long, val retakes: Int,
    val testMode: Boolean, val testCompleted: Int
) {
    val fraction: Float get() = neonCompletionFraction(completed, total)
    val remaining: Int get() = (total - completed).coerceAtLeast(0)
}

/** A manually finished draft flow is a test completion, not a clinically validated result.
 * Draft screen creates non-sample preview records only after reaching the result page.
 * Skipped items are permitted; the answered count is not the number of screens completed.
 */
internal fun assessmentArchiveTestCompletion(record: ArchivedAssessmentReport): Boolean =
    record.route in Theme2Routes.draftRoutes && record.preview && !record.sample &&
        record.total > 0 && record.answered in 0..record.total

/** The visible catalog is authoritative. Test completions are included only in a debug APK. */
internal fun assessmentArchiveProgress(
    visibility: AssessmentVisibility, records: List<ArchivedAssessmentReport>,
    includeTestCompletions: Boolean = false
): AssessmentArchiveProgress {
    val categories = visibility.categories()
    val routes = categories.flatMap { it.second }.toSet()
    val completedRecords = records.asSequence()
        .filter { it.route in routes && (assessmentArchiveCanPersist(it) ||
            (includeTestCompletions && assessmentArchiveTestCompletion(it))) }
        .distinctBy { it.id }.toList()
    val completedRoutes = completedRecords.map { it.route }.toSet()
    return AssessmentArchiveProgress(
        categories = categories.map { (name, group) ->
            AssessmentCategoryProgress(name, group.count { it in completedRoutes }, group.size)
        },
        completed = completedRoutes.size,
        total = routes.size,
        draftCount = routes.count { it in Theme2Routes.draftRoutes },
        answers = completedRecords.sumOf { it.answered.toLong() },
        retakes = (completedRecords.size - completedRoutes.size).coerceAtLeast(0),
        testMode = includeTestCompletions,
        testCompleted = completedRecords.filter { it.route in Theme2Routes.draftRoutes }.map { it.route }.distinct().size
    )
}

internal data class CategoryVector(val art: String, val accent: Color, val highlight: Color)
internal fun categoryVector(name: String): CategoryVector {
    val n = NeonAssessmentDesign
    return when (name) {
        "성격과 관계" -> CategoryVector("nbti", n.cyan, Color(0xFF9BFFF3))
        "주의력과 행동" -> CategoryVector("adhd", n.violet, Color(0xFFE1D2FF))
        "마음 건강" -> CategoryVector("mood", n.blue, Color(0xFFC1ECFF))
        "심리 특성과 대처" -> CategoryVector("stress", n.pink, Color(0xFFFFCBEF))
        "생활 습관" -> CategoryVector("sleep", Color(0xFFFFD291), Color(0xFFFFF0C8))
        else -> CategoryVector("nav_test", n.cyan, Color.White)
    }
}

/** One cell per currently exposed test, grouped by the existing category and actual counts. */
internal data class ArchiveDialCell(val category:String,val start:Float,val sweep:Float,val filled:Boolean)
internal fun archiveDialCells(categories:List<AssessmentCategoryProgress>):List<ArchiveDialCell> {
    val usable=categories.filter{it.total>0}
    val total=usable.sumOf{it.total}
    if(total<=0) return emptyList()
    val step=360f/total
    val gap=minOf(4.5f,step*.22f)
    var index=0
    return usable.flatMap{category->
        List(category.total){local->
            val cell=ArchiveDialCell(category.title,-90f+index*step+gap*.5f,step-gap,
                local<category.completed.coerceIn(0,category.total))
            index++
            cell
        }
    }
}

/** Cached three-layer dial. Outer arc = total completion; inner cell colors = category counts. */
@Composable
private fun ArchiveProgressDial(progress:AssessmentArchiveProgress,modifier:Modifier=Modifier) {
    val n=NeonAssessmentDesign
    val animated=animateFloatAsState(progress.fraction,animationSpec=tween(650),label="archiveProgress")
    val dialScale=LocalDensity.current.fontScale.coerceAtLeast(1f)
    val cells=archiveDialCells(progress.categories)
    Box(modifier.aspectRatio(1f).progressSemantics(progress.fraction),contentAlignment=Alignment.Center) {
        Box(Modifier.matchParentSize().drawWithCache {
            val u=size.minDimension
            if(u<=0f) return@drawWithCache onDrawBehind {}
            val c=Offset(size.width*.5f,size.height*.5f)
            fun polar(r:Float,degrees:Float):Offset {
                val angle=Math.toRadians(degrees.toDouble())
                return c+Offset((cos(angle)*r).toFloat(),(sin(angle)*r).toFloat())
            }
            val outer=u*.465f
            val radius=u*.374f
            val thickness=u*.072f
            val origin=c-Offset(radius,radius)
            val bounds=Size(radius*2,radius*2)
            val ambient=Brush.radialGradient(listOf(n.blue.copy(alpha=.12f),n.violet.copy(alpha=.07f),Color.Transparent),c,outer)
            val interior=Brush.radialGradient(listOf(Color(0xFF142F4C),Color(0xFF0B1A35)),c,radius)
            val sweepBrush=Brush.sweepGradient(listOf(n.blue,n.violet,n.cyan,n.blue),c)
            val ticks=(0 until 60).map{i->
                val angle=-90f+i*6f
                polar(u*(if(i%5==0) .427f else .443f),angle) to polar(u*.455f,angle)
            }
            val cellRadius=u*.292f
            val cellOrigin=c-Offset(cellRadius,cellRadius)
            val cellBounds=Size(cellRadius*2,cellRadius*2)
            val cellColors=cells.map{categoryVector(it.category).accent}
            val cellStroke=Stroke(u*.022f,cap=StrokeCap.Butt)
            val cellHalo=Stroke(u*.038f,cap=StrokeCap.Butt)
            val majorArc=Stroke(thickness,cap=StrokeCap.Round)
            val arcHalo=Stroke(thickness*1.75f,cap=StrokeCap.Round)
            val arcMidHalo=Stroke(thickness*1.26f,cap=StrokeCap.Round)
            val highlightR=radius+thickness*.22f
            val highlightOrigin=c-Offset(highlightR,highlightR)
            val highlightBounds=Size(highlightR*2,highlightR*2)
            val highlight=Stroke(u*.007f,cap=StrokeCap.Round)
            onDrawBehind {
                val fraction=animated.value.coerceIn(0f,1f)
                drawCircle(ambient,outer,c)
                drawCircle(n.blue.copy(alpha=.16f),outer,c,style=Stroke(u*.007f))
                drawCircle(n.outline.copy(alpha=.65f),u*.419f,c,style=Stroke(u*.004f))
                ticks.forEachIndexed{i,(a,b)->
                    val major=i%5==0
                    drawLine(if(major)n.blue.copy(alpha=.58f) else n.outline.copy(alpha=.75f),a,b,
                        strokeWidth=u*(if(major) .011f else .005f),cap=StrokeCap.Round)
                }
                drawCircle(interior,radius-thickness*.57f,c)
                drawArc(n.outline.copy(alpha=.65f),-90f,360f,false,origin,bounds,style=majorArc)
                if(fraction>0f) {
                    val sweep=360f*fraction
                    drawArc(n.cyan.copy(alpha=.14f),-90f,sweep,false,origin,bounds,style=arcHalo)
                    drawArc(n.blue.copy(alpha=.24f),-90f,sweep,false,origin,bounds,style=arcMidHalo)
                    drawArc(sweepBrush,-90f,sweep,false,origin,bounds,style=majorArc)
                    drawArc(Color.White.copy(alpha=.38f),-90f,sweep,false,highlightOrigin,highlightBounds,style=highlight)
                    val endpoint=polar(radius,-90f+sweep)
                    drawCircle(n.cyan.copy(alpha=.27f),thickness*.78f,endpoint)
                    drawCircle(Color(0xFFE0FFFC),thickness*.30f,endpoint)
                }
                cells.forEachIndexed{i,cell->
                    val color=cellColors[i]
                    if(cell.filled) drawArc(color.copy(alpha=.14f),cell.start,cell.sweep,false,cellOrigin,cellBounds,style=cellHalo)
                    drawArc(if(cell.filled)color else color.copy(alpha=.25f),cell.start,cell.sweep,false,cellOrigin,cellBounds,style=cellStroke)
                }
            }
        })
        Column(Modifier.padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(1.dp)) {
            Text(if(progress.total==0) "—" else "${(progress.fraction*100).roundToInt()}%",
                color=n.ink,fontSize=(28f/dialScale).sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
            Text("검사 완료율",color=n.muted,fontSize=(10f/dialScale).sp,textAlign=TextAlign.Center)
        }
    }
}

/** Cached beveled cells; each category is still based on the exact visible-test denominator. */
@Composable
private fun ArchiveCategoryBar(category:AssessmentCategoryProgress,vector:CategoryVector) {
    val n=NeonAssessmentDesign
    val animation=animateFloatAsState(category.fraction,animationSpec=tween(500),label=category.title)
    Box(Modifier.fillMaxWidth().height(13.dp).progressSemantics(category.fraction).drawWithCache {
        if(category.total<=0 || size.width<=0f) return@drawWithCache onDrawBehind {}
        val gap=minOf(4.dp.toPx(),size.width/(category.total*3f))
        val cellW=(size.width-gap*(category.total-1))/category.total
        val y=size.height*.19f
        val h=size.height*.62f
        val corner=CornerRadius(minOf(h*.27f,cellW*.22f))
        val starts=FloatArray(category.total){it*(cellW+gap)}
        val brush=Brush.verticalGradient(listOf(vector.highlight,vector.accent,vector.accent.copy(alpha=.58f)),startY=y,endY=y+h)
        val stroke=Stroke(1.dp.toPx())
        val halo=size.height*.12f
        onDrawBehind {
            val fraction=animation.value
            starts.forEachIndexed{i,x->
                val top=Offset(x,y)
                drawRoundRect(Color(0xFF0B203B),top,Size(cellW,h),corner)
                drawRoundRect(n.outline.copy(alpha=.8f),top,Size(cellW,h),corner,style=stroke)
                val w=cellW*neonSegmentFill(fraction,category.total,i)
                if(w>0f) {
                    val liveCorner=CornerRadius(minOf(corner.x,w*.24f))
                    drawRoundRect(vector.accent.copy(alpha=.13f),Offset(x,y-halo),Size(w,h+2*halo),liveCorner)
                    drawRoundRect(brush,top,Size(w,h),liveCorner)
                    if(w>2.dp.toPx()) drawLine(Color.White.copy(alpha=.52f),Offset(x+w*.12f,y+h*.22f),
                        Offset(x+w*.88f,y+h*.22f),strokeWidth=1.dp.toPx(),cap=StrokeCap.Round)
                }
            }
        }
    })
}

@Composable
private fun ArchiveCategoryRow(category: AssessmentCategoryProgress) {
    val n = NeonAssessmentDesign
    val vector = categoryVector(category.title)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NeonVectorMedallion(vector.art,Modifier.size(36.dp),vector.accent)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(category.title, color = n.ink, fontSize = 13.sp, lineHeight = 17.sp,
                    modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text("${category.completed}/${category.total}", color = vector.accent, fontSize = 13.sp,
                    fontWeight = FontWeight.Bold)
            }
            ArchiveCategoryBar(category, vector)
        }
    }
}

@Composable
private fun ArchiveProgressSummary(progress: AssessmentArchiveProgress, modifier: Modifier = Modifier) {
    val n = NeonAssessmentDesign
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("현재 노출 검사", color = n.muted, fontSize = 12.sp)
        Text("${progress.completed} / ${progress.total}", color = n.ink, fontSize = 26.sp,
            lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold)
        Text("완료 ${progress.completed}개 · 미완료 ${progress.remaining}개", color = n.cyan,
            fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
internal fun AssessmentArchiveDashboard(progress: AssessmentArchiveProgress, loading: Boolean) {
    val n = NeonAssessmentDesign
    val shape = RoundedCornerShape(22.dp)
    Box(Modifier.fillMaxWidth().clip(shape)
        .background(Brush.linearGradient(listOf(Color(0xFF112C49), Color(0xFF0B1C36), Color(0xFF1A1F45))))
        .border(1.dp, Brush.linearGradient(listOf(n.cyan.copy(alpha=.65f), n.outline,
            n.violet.copy(alpha=.65f))), shape)) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width; val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val radius = w*.52f
            drawCircle(Brush.radialGradient(listOf(n.blue.copy(alpha=.10f),Color.Transparent),
                Offset(w*.16f,h*.15f),radius),radius,Offset(w*.16f,h*.15f))
            drawCircle(Brush.radialGradient(listOf(n.violet.copy(alpha=.10f),Color.Transparent),
                Offset(w*.95f,h*.72f),radius),radius,Offset(w*.95f,h*.72f))
            // Fine circuit traces stay at the rim, away from text and data.
            for (i in 0..2) {
                val x = w*(.91f+i*.031f)
                val y = h*(.04f+i*.029f)
                drawLine(n.blue.copy(alpha=.12f), Offset(x,y), Offset(x,y+h*.07f), 1.dp.toPx())
                drawCircle(n.cyan.copy(alpha=.19f), 1.5.dp.toPx(), Offset(x,y))
            }
        }
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("나의 심리분석 현황", color = n.ink, fontSize = 19.sp, lineHeight = 25.sp,
                fontWeight = FontWeight.ExtraBold)
            if (loading) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = n.cyan, strokeWidth = 2.dp)
                    Text("검사 이력을 불러오는 중…", color = n.muted, fontSize = 13.sp)
                }
            } else {
                val largeText = LocalDensity.current.fontScale > 1.25f
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth < 260.dp || largeText) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ArchiveProgressDial(progress, Modifier.widthIn(max = 184.dp).fillMaxWidth())
                            ArchiveProgressSummary(progress, Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ArchiveProgressDial(progress, Modifier.size(142.dp))
                            ArchiveProgressSummary(progress, Modifier.weight(1f))
                        }
                    }
                }
                if (progress.total == 0) {
                    Text("현재 노출된 검사가 없습니다.", color = n.muted, fontSize = 12.sp)
                } else {
                    // The stats follow the same visible-test scope as the dial.
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        if (maxWidth < 260.dp || largeText) {
                            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ArchiveMetric("누적 응답", "${progress.answers}개", "nav_test", n.cyan, Modifier.fillMaxWidth())
                                ArchiveMetric("재검사", "${progress.retakes}회", "loop", n.violet, Modifier.fillMaxWidth())
                            }
                        } else {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ArchiveMetric("누적 응답", "${progress.answers}개", "nav_test", n.cyan, Modifier.weight(1f))
                                ArchiveMetric("재검사", "${progress.retakes}회", "loop", n.violet, Modifier.weight(1f))
                            }
                        }
                    }
                    Text("분야별 검사 진척도",color=n.ink,fontSize=15.sp,fontWeight=FontWeight.Bold)
                    Text("안쪽 원의 색상은 아래 분야와 연결되며 밝은 칸이 완료 수입니다.",color=n.muted,fontSize=11.sp,lineHeight=16.sp)
                    progress.categories.forEach { ArchiveCategoryRow(it) }
                    if (progress.testMode) Text("테스트 APK · 검증 전 검사 완료 ${progress.testCompleted}개 포함 · 자동 샘플 제외",
                        color = n.muted, fontSize = 11.sp, lineHeight = 16.sp)
                    else if (progress.draftCount > 0) Text("노출된 준비 중 검사 ${progress.draftCount}개 포함 · 실제 완료만 집계",
                        color = n.muted, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun ArchiveMetric(label: String, value: String, art: String, color: Color, modifier: Modifier) {
    val n = NeonAssessmentDesign
    val shape = RoundedCornerShape(12.dp)
    Row(modifier.clip(shape).background(Color(0xFF0B213D)).border(1.dp,n.outline,shape).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        NeonSymbol(art, Modifier.size(26.dp), tint = color)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = n.muted, fontSize = 11.sp, lineHeight = 15.sp)
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 19.sp)
        }
    }
}
