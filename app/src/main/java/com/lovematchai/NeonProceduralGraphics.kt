// App page: 홈(0), 내 리포트(11), ACTIVE 검사 결과 일반·전문 표지
package com.lovematchai

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Normalized decorative geometry, never a measurement or biometric identifier. */
internal data class ContourPoint(val x: Float, val y: Float)

/** A fixed tessellation budget; stable for the same existing report seed, including old records.
 * A shared positive radial modulation keeps the nested contour paths from crossing.
 */
internal fun reportContourPaths(seed: Int): List<List<ContourPoint>> {
    val phase = (seed and 0xffff) / 65536.0 * 2.0 * PI
    val phase2 = (seed ushr 16) / 65536.0 * 2.0 * PI
    val lobes = 3 + ((seed ushr 8) and 3)
    return List(12) { ring ->
        val base = .15 + ring * .024
        List(120) { index ->
            val angle = 2.0 * PI * index / 120.0
            val radius = base * (1.0 + .13 * sin(lobes * angle + phase) +
                .055 * cos(7.0 * angle + phase2))
            ContourPoint((.5 + radius * cos(angle)).toFloat(), (.5 + radius * sin(angle)).toFloat())
        }
    }
}

/** Draw complex paths once per size/seed instead of regenerating thousands of vertices every frame. */
@Composable
internal fun NeonResultContour(
    art: String, signatureSeed: Int, accent: Color, modifier: Modifier = Modifier
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.matchParentSize().drawWithCache {
            val unit = size.minDimension
            if (unit <= 0f) return@drawWithCache onDrawBehind {}
            val offset = Offset((size.width-unit)*.5f,(size.height-unit)*.5f)
            val center = Offset(size.width*.5f,size.height*.5f)
            val paths = reportContourPaths(signatureSeed).map { points ->
                Path().apply {
                    points.forEachIndexed { index, point ->
                        val p = offset + Offset(point.x * unit, point.y * unit)
                        if (index==0) moveTo(p.x,p.y) else lineTo(p.x,p.y)
                    }
                    close()
                }
            }
            val glow = Brush.radialGradient(listOf(accent.copy(alpha=.17f),Color.Transparent),center,unit*.5f)
            val lines = Brush.linearGradient(listOf(NeonAssessmentDesign.cyan,accent,NeonAssessmentDesign.violet),
                start=offset,end=offset+Offset(unit,unit))
            val minor = Stroke(.65.dp.toPx(),cap=StrokeCap.Round)
            val major = Stroke(1.25.dp.toPx(),cap=StrokeCap.Round)
            onDrawBehind {
                drawCircle(glow,unit*.5f,center)
                paths.forEachIndexed { index,path ->
                    drawPath(path,lines,alpha=if(index%3==0) .62f else .26f,
                        style=if(index%3==0) major else minor)
                }
            }
        })
        NeonSignatureArtwork(art,Modifier.size(106.dp),accent=accent,compact=false)
    }
}

internal data class CategoryOrbitBand(val title: String, val fraction: Float, val radius: Float)

/** Outer-to-inner follows the visible category list. No exposed categories means no inner bands. */
internal fun categoryOrbitBands(categories: List<AssessmentCategoryProgress>): List<CategoryOrbitBand> {
    val visible = categories.filter { it.total > 0 }
    return visible.mapIndexed { index, category ->
        val radius = if (visible.size==1) .31f else .36f - .23f*index/(visible.size-1)
        CategoryOrbitBand(category.title,category.fraction,radius)
    }
}

/** Real completion only. The full outer arc is the visible-test completion fraction.
 * Each inner arc uses its own denominator; selection changes emphasis, never the data.
 */
@Composable
internal fun NeonCategoryOrbit(
    progress: AssessmentArchiveProgress,
    modifier: Modifier = Modifier,
    selectedCategory: String? = null
) {
    val n=NeonAssessmentDesign
    val animatedTotal=animateFloatAsState(progress.fraction,animationSpec=tween(500),label="categoryOrbitTotal")
    Box(modifier.progressSemantics(progress.fraction),contentAlignment=Alignment.Center) {
        Box(Modifier.matchParentSize().drawWithCache {
            val u=size.minDimension
            if(u<=0f) return@drawWithCache onDrawBehind {}
            val c=Offset(size.width*.5f,size.height*.5f)
            val bands=categoryOrbitBands(progress.categories)
            val colors=bands.map { categoryVector(it.title).accent }
            val outer=u*.451f
            val outerOrigin=c-Offset(outer,outer)
            val outerBounds=Size(outer*2,outer*2)
            val totalStroke=Stroke(u*.047f,cap=StrokeCap.Round)
            val totalBrush=Brush.sweepGradient(listOf(n.cyan,n.blue,n.violet,n.cyan),c)
            val halo=Brush.radialGradient(listOf(n.blue.copy(alpha=.12f),Color.Transparent),c,u*.5f)
            val orbitStroke=Stroke(u*minOf(.027f,.15f/bands.size.coerceAtLeast(1)),cap=StrokeCap.Butt)
            val majorStroke=Stroke(orbitStroke.width*1.35f,cap=StrokeCap.Butt)
            val cells=archiveDialCells(progress.categories)
            val cellColors=cells.map { categoryVector(it.category).accent }
            val cellRadius=u*.488f
            val cellOrigin=c-Offset(cellRadius,cellRadius)
            val cellBounds=Size(cellRadius*2,cellRadius*2)
            val cellStroke=Stroke(u*.012f,cap=StrokeCap.Butt)
            onDrawBehind {
                drawCircle(halo,u*.5f,c)
                cells.forEachIndexed { index,cell ->
                    drawArc(cellColors[index].copy(alpha=if(cell.filled) .95f else .25f),
                        cell.start,cell.sweep,false,cellOrigin,cellBounds,style=cellStroke)
                }
                drawArc(n.outline,-90f,360f,false,outerOrigin,outerBounds,style=totalStroke)
                if(animatedTotal.value>0f) drawArc(totalBrush,-90f,360f*animatedTotal.value,false,
                    outerOrigin,outerBounds,style=totalStroke)
                bands.forEachIndexed { index,band ->
                    val radius=u*band.radius
                    val origin=c-Offset(radius,radius)
                    val bounds=Size(radius*2,radius*2)
                    val focused=selectedCategory==null || selectedCategory==band.title
                    val color=colors[index]
                    val stroke=if(selectedCategory==band.title) majorStroke else orbitStroke
                    drawArc(color.copy(alpha=if(focused) .25f else .11f),-90f,360f,false,origin,bounds,style=stroke)
                    if(band.fraction>0f) {
                        drawArc(color.copy(alpha=if(focused) 1f else .38f),-90f,360f*band.fraction,false,origin,bounds,style=stroke)
                        val angle=(-90f+360f*band.fraction)*PI/180.0
                        val endpoint=c+Offset(cos(angle).toFloat()*radius,sin(angle).toFloat()*radius)
                        if(focused) drawCircle(n.ink,stroke.width*.40f,endpoint)
                    }
                }
                drawCircle(n.outline.copy(alpha=.65f),u*.072f,c,style=Stroke(u*.008f))
                drawCircle(n.cyan.copy(alpha=.7f),u*.021f,c)
            }
        })
    }
}
