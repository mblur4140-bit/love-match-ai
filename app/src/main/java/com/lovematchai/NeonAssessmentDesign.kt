// App page: 로그인·홈·검사 허브·단일검사·결과 리포트·설정·공지사항·고객센터
package com.lovematchai

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

internal object NeonAssessmentDesign {
    val background = Color(0xFF061329)
    val surface = Color(0xFF102746)
    val surfaceSoft = Color(0xFF152F50)
    val ink = Color(0xFFF0F6FF)
    val muted = Color(0xFFB6C7DE)
    val cyan = Color(0xFF53F1E8)
    val blue = Color(0xFF79C8FF)
    val violet = Color(0xFFBD9BFF)
    val pink = Color(0xFFF5A3E8)
    val outline = Color(0xFF375779)
    val action = Brush.horizontalGradient(listOf(cyan, Color(0xFF8CDFFF), violet))
    val cardShape = RoundedCornerShape(20.dp)
    val panelShape = RoundedCornerShape(22.dp)
    fun accent(art: String) = when (art) {
        "adhd", "loop", "sleep", "trauma", "sensory" -> violet
        "mood", "anxiety", "burnout", "panic", "social" -> blue
        "bpd", "attachment", "esteem", "expression", "empathy", "bipolar" -> pink
        "stress", "drink", "food", "psych" -> Color(0xFFFFD291)
        else -> cyan
    }
}

/** Stable, distinct artwork per assessment (independent of visibility and scoring). */
internal fun assessmentArt(route: Int): String = when(route) {
    114 -> "nbti"; 115 -> "adhd"; 116 -> "psych"
    118 -> "mood"; 119 -> "anxiety"; 120 -> "loop"; 121 -> "social"
    122 -> "attachment"; 123 -> "esteem"; 124 -> "stress"; 125 -> "burnout"
    126 -> "sleep"; 127 -> "drink"; 128 -> "food"; 129 -> "panic"
    130 -> "trauma"; 131 -> "bipolar"; 132 -> "bpd"; 133 -> "expression"
    134 -> "empathy"; 135 -> "sensory"
    else -> "test"
}

@Composable
internal fun NeonBackdrop(modifier: Modifier = Modifier) {
    val n = NeonAssessmentDesign
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF061226), n.background, Color(0xFF101C42))))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            drawCircle(Brush.radialGradient(listOf(n.blue.copy(alpha=.20f), Color.Transparent), Offset(w*.95f,h*.12f), w*.65f), w*.65f, Offset(w*.95f,h*.12f))
            drawCircle(Brush.radialGradient(listOf(n.violet.copy(alpha=.13f), Color.Transparent), Offset(w*.05f,h*.75f), w*.7f), w*.7f, Offset(w*.05f,h*.75f))
            repeat(6) { i ->
                val p = Path().apply {
                    moveTo(0f,h*(.68f+i*.015f))
                    cubicTo(w*.24f,h*(.58f+i*.018f),w*.68f,h*(.92f+i*.012f),w,h*(.72f+i*.017f))
                }
                drawPath(p,n.blue.copy(alpha=.045f),style=Stroke(1.dp.toPx()))
            }
        }
    }
}

@Composable
internal fun NeonSymbol(art: String, modifier: Modifier = Modifier, tint: Color? = null) {
    val accent = tint ?: NeonAssessmentDesign.accent(art)
    Canvas(modifier) {
        val u=size.minDimension; val cx=center.x; val cy=center.y
        fun p(x:Float,y:Float)=Offset(cx+x*u,cy+y*u)
        val sw=(u*.025f).coerceAtLeast(1f)
        val glow = Brush.radialGradient(listOf(accent.copy(alpha=.32f),accent.copy(alpha=.08f),Color.Transparent),center,u*.52f)
        drawCircle(glow,u*.52f)
        fun path(block: Path.()->Unit) = Path().apply(block)
        fun Path.m(x:Float,y:Float) { moveTo(p(x,y).x,p(x,y).y) }
        fun Path.l(x:Float,y:Float) { lineTo(p(x,y).x,p(x,y).y) }
        fun Path.c(a:Float,b:Float,d:Float,e:Float,f:Float,g:Float) { cubicTo(p(a,b).x,p(a,b).y,p(d,e).x,p(d,e).y,p(f,g).x,p(f,g).y) }
        fun outline(shape:Path) {
            drawPath(shape, Brush.linearGradient(listOf(Color(0xFF16385F),accent.copy(alpha=.37f),Color(0xFF081B38)),p(-.4f,-.4f),p(.4f,.4f)))
            drawPath(shape,accent.copy(alpha=.22f),style=Stroke(sw*4,cap=StrokeCap.Round))
            drawPath(shape,accent,style=Stroke(sw,cap=StrokeCap.Round))
        }
        if (art in listOf("nbti","adhd","mood","bpd")) {
            drawOval(accent.copy(alpha=.22f),p(-.47f,-.16f),Size(u*.94f,u*.36f),style=Stroke(sw*.55f))
            when(art) {
                "nbti" -> {
                    outline(path { m(-.17f,.38f);l(-.17f,.17f);c(-.33f,.13f,-.31f,.06f,-.39f,.03f);l(-.29f,-.10f);c(-.29f,-.39f,.15f,-.46f,.33f,-.18f);c(.45f,.06f,.23f,.17f,.20f,.26f);l(.22f,.38f);close() })
                    val nodes=listOf(p(-.19f,-.16f),p(-.03f,-.29f),p(.18f,-.21f),p(.25f,-.04f),p(.02f,.04f),p(-.11f,-.04f),p(.12f,.19f))
                    listOf(0 to 1,0 to 5,1 to 2,1 to 5,2 to 3,2 to 4,3 to 4,3 to 6,4 to 5,4 to 6).forEach{(a,b)->drawLine(accent.copy(alpha=.8f),nodes[a],nodes[b],sw*.55f)}
                    nodes.forEach{drawCircle(Color.White,u*.023f,it);drawCircle(accent.copy(alpha=.4f),u*.042f,it,style=Stroke(sw*.6f))}
                }
                "adhd" -> {
                    outline(path { m(-.34f,.13f);c(-.54f,-.13f,-.28f,-.32f,-.17f,-.24f);c(-.09f,-.44f,.13f,-.38f,.18f,-.25f);c(.34f,-.33f,.48f,-.14f,.37f,-.01f);c(.48f,.18f,.25f,.30f,.11f,.22f);c(-.01f,.35f,-.17f,.26f,-.22f,.18f);c(-.28f,.23f,-.36f,.20f,-.34f,.13f);close() })
                    for(i in -1..1) drawPath(path {m(i*.15f,-.22f);c(i*.15f-.12f,-.07f,i*.15f+.13f,.01f,i*.15f,.19f)},accent.copy(alpha=.7f),style=Stroke(sw*.7f))
                    val bolt=path{m(.08f,-.34f);l(-.16f,.02f);l(-.015f,.02f);l(-.08f,.34f);l(.22f,-.08f);l(.055f,-.08f);close()}
                    drawPath(bolt,Brush.linearGradient(listOf(Color.White,Color(0xFFFFC76C),accent),p(-.1f,-.3f),p(.1f,.3f)))
                    drawPath(bolt,Color.White,style=Stroke(sw*.65f))
                }
                "mood" -> {
                    outline(path {m(-.28f,.07f);c(-.52f,.07f,-.48f,-.23f,-.23f,-.23f);c(-.17f,-.46f,.13f,-.44f,.19f,-.23f);c(.44f,-.29f,.53f,.07f,.25f,.07f);close()})
                    for(i in -1..1) {
                        val x=i*.20f
                        drawPath(path{m(x,.14f);c(x-.045f,.23f,x-.07f,.28f,x,.32f);c(x+.07f,.28f,x+.045f,.23f,x,.14f);close()},Brush.verticalGradient(listOf(Color.White,accent)))
                    }
                }
                else -> {
                    outline(path {m(0f,-.39f);c(.12f,-.30f,.24f,-.26f,.36f,-.24f);l(.32f,.08f);c(.29f,.23f,.14f,.34f,0f,.40f);c(-.14f,.34f,-.29f,.23f,-.32f,.08f);l(-.36f,-.24f);c(-.24f,-.26f,-.12f,-.30f,0f,-.39f);close()})
                    drawCircle(accent,u*.09f,p(0f,-.09f))
                    drawOval(accent.copy(alpha=.85f),p(-.145f,.025f),Size(u*.29f,u*.23f))
                }
            }
        } else {
            fun line(x:Float,y:Float,a:Float,b:Float) = drawLine(accent,p(x,y),p(a,b),sw*1.6f,cap=StrokeCap.Round)
            fun ring(x:Float,y:Float,r:Float) = drawCircle(accent,u*r,p(x,y),style=Stroke(sw*1.5f))
            fun trace(block:Path.()->Unit) = drawPath(path(block),accent,style=Stroke(sw*1.7f,cap=StrokeCap.Round))
            fun heart(x:Float,y:Float,r:Float) = trace { m(x,y+r*.8f);c(x-r*1.5f,y-r*.1f,x-r*.8f,y-r*1.3f,x,y-r*.6f);c(x+r*.8f,y-r*1.3f,x+r*1.5f,y-r*.1f,x,y+r*.8f) }
            when(art) {
                "psych" -> { outline(path {m(-.34f,-.25f);l(.34f,-.25f);c(.32f,.25f,.19f,.34f,0f,.37f);c(-.19f,.34f,-.32f,.25f,-.34f,-.25f);close()});line(-.20f,-.05f,-.06f,.015f);line(.06f,.015f,.20f,-.05f);line(-.09f,.19f,.09f,.19f) }
                "anxiety" -> {ring(0f,0f,.32f);trace{m(-.31f,.03f);l(-.18f,.03f);l(-.10f,-.17f);l(.01f,.21f);l(.12f,-.11f);l(.20f,.03f);l(.31f,.03f)}}
                "loop" -> {drawArc(accent,-35f,280f,false,p(-.35f,-.35f),Size(u*.70f,u*.70f),style=Stroke(sw*1.9f,cap=StrokeCap.Round));trace{m(.13f,-.34f);l(.31f,-.21f);l(.33f,-.40f)}}
                "social" -> {ring(-.15f,-.17f,.12f);ring(.19f,-.12f,.10f);trace{m(-.38f,.27f);c(-.38f,-.02f,.05f,-.02f,.07f,.27f)};trace{m(.09f,.27f);c(.09f,.02f,.39f,.02f,.39f,.27f)}}
                "attachment" -> {ring(-.15f,0f,.22f);ring(.15f,0f,.22f);drawCircle(accent,u*.045f,center)}
                "esteem" -> {ring(0f,0f,.34f);trace{m(0f,-.27f);l(.07f,-.07f);l(.28f,-.07f);l(.12f,.06f);l(.17f,.27f);l(0f,.15f);l(-.17f,.27f);l(-.12f,.06f);l(-.28f,-.07f);l(-.07f,-.07f);close()}}
                "stress" -> {trace{m(-.35f,.25f);l(-.11f,-.25f);l(.05f,-.02f);l(.20f,-.35f);l(.36f,.25f);close()};line(-.24f,.12f,.25f,.12f)}
                "burnout" -> {trace{m(-.27f,-.20f);l(.27f,-.20f);l(.27f,.20f);l(-.27f,.20f);close()};line(.31f,-.07f,.31f,.07f);drawRoundRect(accent,p(-.21f,-.13f),Size(u*.09f,u*.26f))}
                "sleep" -> outline(path{m(.13f,-.36f);c(-.34f,-.40f,-.46f,.17f,-.16f,.32f);c(.03f,.45f,.25f,.32f,.35f,.15f);c(-.01f,.28f,-.16f,-.10f,.13f,-.36f);close()})
                "drink" -> {trace{m(-.30f,-.30f);l(.30f,-.30f);l(.19f,.05f);c(.16f,.15f,-.16f,.15f,-.19f,.05f);close()};line(0f,.13f,0f,.34f);line(-.20f,.34f,.20f,.34f);line(-.24f,-.13f,.24f,-.13f)}
                "food" -> {ring(.10f,.04f,.26f);ring(.10f,.04f,.16f);line(-.32f,-.31f,-.32f,.34f);line(-.39f,-.30f,-.39f,-.08f);line(-.25f,-.30f,-.25f,-.08f);line(-.39f,-.08f,-.25f,-.08f)}
                "panic" -> {trace{m(0f,-.36f);l(.37f,.29f);l(-.37f,.29f);close()};line(0f,-.12f,0f,.08f);drawCircle(accent,u*.035f,p(0f,.19f))}
                "trauma" -> {trace{m(-.31f,-.27f);l(.31f,-.27f);l(.26f,.06f);l(0f,.36f);l(-.26f,.06f);close()};trace{m(.03f,-.26f);l(-.08f,-.03f);l(.08f,.06f);l(-.04f,.30f)}}
                "bipolar" -> {ring(0f,0f,.35f);drawCircle(accent.copy(alpha=.30f),u*.35f);drawArc(accent,90f,180f,true,p(-.35f,-.35f),Size(u*.70f,u*.70f),style=Stroke(sw*1.3f));drawCircle(accent,u*.055f,p(-.15f,-.10f));drawCircle(accent,u*.055f,p(.15f,.10f))}
                "expression" -> {trace{m(-.34f,-.28f);l(.34f,-.28f);l(.34f,.15f);l(-.02f,.15f);l(-.24f,.32f);l(-.24f,.15f);l(-.34f,.15f);close()};for(i in -1..1)drawCircle(accent,u*.04f,p(i*.16f,-.05f))}
                "empathy" -> {heart(-.12f,-.03f,.28f);heart(.17f,.08f,.20f)}
                "sensory" -> {repeat(3){i->drawArc(accent,-62f,124f,false,p(-.31f,-.12f-i*.10f),Size(u*(.24f+i*.20f),u*(.24f+i*.20f)),style=Stroke(sw*1.7f,cap=StrokeCap.Round))};drawCircle(accent,u*.048f,p(-.30f,0f))}
                "notice" -> {trace{m(-.32f,.18f);c(-.20f,.10f,-.24f,-.23f,0f,-.28f);c(.24f,-.23f,.20f,.10f,.32f,.18f);l(-.32f,.18f);close()};ring(0f,-.32f,.035f);drawArc(accent,0f,180f,false,p(-.08f,.19f),Size(u*.16f,u*.13f),style=Stroke(sw*1.5f))}
                "support" -> {trace{m(-.35f,.03f);c(-.35f,-.43f,.35f,-.43f,.35f,.03f)};trace{m(-.35f,-.02f);l(-.22f,-.02f);l(-.22f,.22f);l(-.35f,.22f);close()};trace{m(.35f,-.02f);l(.22f,-.02f);l(.22f,.22f);l(.35f,.22f);close()};trace{m(.28f,.22f);c(.28f,.34f,.15f,.34f,0f,.34f)}}
                "mail" -> {trace{m(-.35f,-.23f);l(.35f,-.23f);l(.35f,.23f);l(-.35f,.23f);close()};trace{m(-.35f,-.23f);l(0f,.04f);l(.35f,-.23f)}}
                "sound" -> {trace{m(-.32f,-.10f);l(-.17f,-.10f);l(.02f,-.28f);l(.02f,.28f);l(-.17f,.10f);l(-.32f,.10f);close()};drawArc(accent,-55f,110f,false,p(-.12f,-.20f),Size(u*.38f,u*.40f),style=Stroke(sw*1.5f,cap=StrokeCap.Round));drawArc(accent,-55f,110f,false,p(-.20f,-.31f),Size(u*.61f,u*.62f),style=Stroke(sw*1.5f,cap=StrokeCap.Round))}
                "account" -> {ring(0f,-.14f,.14f);trace{m(-.30f,.30f);c(-.30f,-.04f,.30f,-.04f,.30f,.30f)}}
                "home" -> drawPath(path {m(-.34f,-.03f);l(0f,-.34f);l(.34f,-.03f);l(.27f,-.03f);l(.27f,.3f);l(.08f,.3f);l(.08f,.08f);l(-.08f,.08f);l(-.08f,.3f);l(-.27f,.3f);l(-.27f,-.03f);close()},accent,style=Stroke(sw*2,cap=StrokeCap.Round))
                "back" -> trace { m(.15f,-.31f);l(-.16f,0f);l(.15f,.31f) }
                "nav_test" -> {
                    trace {m(-.28f,-.35f);l(.28f,-.35f);l(.28f,.35f);l(-.28f,.35f);close()}
                    for (i in -1..1) {
                        val y = i * .18f
                        trace {m(-.19f,y);l(-.14f,y+.045f);l(-.06f,y-.045f)}
                        line(.02f,y,.19f,y)
                    }
                }
                "search" -> {ring(-.09f,-.09f,.22f);line(.08f,.08f,.32f,.32f)}
                "lock" -> {trace{m(-.20f,-.06f);l(-.20f,-.19f);c(-.20f,-.43f,.20f,-.43f,.20f,-.19f);l(.20f,-.06f)};outline(path{m(-.30f,-.06f);l(.30f,-.06f);l(.30f,.30f);l(-.30f,.30f);close()});drawCircle(accent,u*.043f,p(0f,.08f));line(0f,.10f,0f,.21f)}
                "report_pro" -> {outline(path{m(-.27f,-.34f);l(.16f,-.34f);l(.30f,-.20f);l(.30f,.34f);l(-.27f,.34f);close()});trace{m(.16f,-.34f);l(.16f,-.20f);l(.30f,-.20f)};line(-.15f,.19f,-.15f,.04f);line(0f,.19f,0f,-.09f);line(.15f,.19f,.15f,-.01f)}
                "book" -> {drawRoundRect(accent, p(-.25f,-.35f),Size(u*.50f,u*.70f),style=Stroke(sw*2));for(i in -1..1)drawLine(accent,p(-.13f,i*.13f),p(.13f,i*.13f),sw*1.5f)}
                "settings" -> {drawCircle(accent,u*.25f,style=Stroke(sw*2));drawCircle(accent,u*.09f,style=Stroke(sw*2));repeat(8){i->val a=i*Math.PI/4;val x=cos(a).toFloat();val y=sin(a).toFloat();drawLine(accent,p(x*.25f,y*.25f),p(x*.36f,y*.36f),sw*2,cap=StrokeCap.Round)}}
                else -> {drawCircle(accent,u*.31f,style=Stroke(sw*2));drawPath(path{m(-.17f,0f);l(-.04f,.13f);l(.20f,-.17f)},accent,style=Stroke(sw*2,cap=StrokeCap.Round))}
            }
        }
    }
}

/** Presentation-only column count; preserve card order and all available items. */
internal fun neonCardColumns(widthDp: Float, fontScale: Float): Int =
    if (widthDp < 320f || fontScale > 1.2f) 1 else 2

@Composable
internal fun NeonAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val n=NeonAssessmentDesign
    val shape=RoundedCornerShape(18.dp)
    Button(onClick=onClick, enabled=enabled, modifier=modifier.heightIn(min=54.dp).clip(shape).border(1.dp, if(enabled) n.cyan.copy(alpha=.45f) else n.outline, shape).background(if(enabled)n.action else Brush.horizontalGradient(listOf(n.surfaceSoft,n.surface)),shape),
        shape=shape, colors=ButtonDefaults.buttonColors(containerColor=Color.Transparent,contentColor=n.background,disabledContainerColor=Color.Transparent,disabledContentColor=n.muted)) {
        Text(text, fontWeight=FontWeight.ExtraBold, fontSize=15.sp, lineHeight=21.sp, textAlign=TextAlign.Center)
    }
}

@Composable
internal fun NeonPanel(modifier: Modifier = Modifier, accent: Color = NeonAssessmentDesign.outline, content: @Composable ColumnScope.()->Unit) {
    val n = NeonAssessmentDesign
    val shape = n.panelShape
    Column(modifier.fillMaxWidth().clip(shape)
        .background(Brush.verticalGradient(listOf(n.surfaceSoft,n.surface)))
        .border(1.dp,Brush.verticalGradient(listOf(accent.copy(alpha=.78f),n.outline.copy(alpha=.60f))),shape)
        .padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)
}

/** Compact service introduction; the route title is already in the top bar. */
@Composable
internal fun NeonServiceIntro(art: String, description: String, modifier: Modifier = Modifier) {
    val n = NeonAssessmentDesign
    NeonPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NeonVectorMedallion(art, Modifier.size(57.dp))
            Text(description, color = n.ink, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f))
        }
    }
}

@Composable
internal fun NeonBrand(modifier: Modifier = Modifier, compact: Boolean = false) {
    if(compact) Row(modifier,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
        NeonVectorMedallion("nbti",Modifier.size(60.dp))
        Column(Modifier.weight(1f)) {
            Text("NBTI",color=NeonAssessmentDesign.ink,fontSize=28.sp,lineHeight=33.sp,fontWeight=FontWeight.Black)
            Text("종합심리검사",color=NeonAssessmentDesign.ink,fontSize=15.sp,lineHeight=20.sp,fontWeight=FontWeight.Bold)
        }
    } else Column(modifier,horizontalAlignment=Alignment.CenterHorizontally){
        NeonVectorMedallion("nbti",Modifier.size(128.dp));Text("NBTI",color=NeonAssessmentDesign.ink,fontSize=38.sp,fontWeight=FontWeight.Black);Text("종합심리검사",color=NeonAssessmentDesign.ink,fontSize=22.sp,fontWeight=FontWeight.Bold)
    }
}

@Composable
internal fun NeonFeaturedCard(title:String,subtitle:String,art:String,onClick:()->Unit,modifier:Modifier=Modifier,status:String?=null) {
    val n=NeonAssessmentDesign
    val a=n.accent(art);val shape=n.cardShape
    Column(modifier.heightIn(min=180.dp).clip(shape)
        .background(Brush.verticalGradient(listOf(a.copy(alpha=.19f),n.surface,n.background)))
        .border(1.dp,Brush.verticalGradient(listOf(a.copy(alpha=.82f),n.outline.copy(alpha=.70f))),shape)
        .clickable(role=Role.Button,onClick=onClick).padding(horizontal=13.dp,vertical=15.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)){
        Box(Modifier.size(82.dp),contentAlignment=Alignment.Center) {
            NeonVectorMedallion(art,Modifier.size(80.dp),a)
        }
        Text(title,color=n.ink,fontWeight=FontWeight.ExtraBold,fontSize=16.sp,textAlign=TextAlign.Center,lineHeight=22.sp)
        Text(subtitle,color=n.muted,fontSize=13.sp,textAlign=TextAlign.Center,lineHeight=19.sp)
        if(status!=null)Text(status,modifier=Modifier.background(a.copy(alpha=.12f),RoundedCornerShape(8.dp)).padding(horizontal=7.dp,vertical=3.dp),
            color=a,fontSize=11.sp,lineHeight=15.sp,fontWeight=FontWeight.SemiBold)
    }
}

@Composable
internal fun NeonMenuRow(title:String,subtitle:String,art:String,status:String,onClick:()->Unit,enabled:Boolean=true) {
    val n=NeonAssessmentDesign
    val a=n.accent(art);val shape=n.cardShape
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = neonCardColumns(maxWidth.value, LocalDensity.current.fontScale) == 1
        Row(Modifier.fillMaxWidth().heightIn(min=76.dp).clip(shape)
            .background(Brush.horizontalGradient(listOf(a.copy(alpha=.11f),n.surface)))
            .border(1.dp,Brush.horizontalGradient(listOf(if(enabled)a.copy(alpha=.55f) else n.outline,n.outline)),shape)
            .clickable(enabled=enabled,role=Role.Button,onClick=onClick).padding(12.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
            NeonVectorMedallion(art,Modifier.size(49.dp),a)
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                Text(title,color=n.ink,fontWeight=FontWeight.Bold,fontSize=16.sp,lineHeight=22.sp)
                Text(subtitle,color=n.muted,fontSize=13.sp,lineHeight=19.sp)
                if(stacked) Text(status,color=if(enabled)a else n.muted,fontSize=12.sp,lineHeight=17.sp,fontWeight=FontWeight.Bold)
            }
            if(!stacked) Text(status,color=if(enabled)a else n.muted,fontSize=12.sp,lineHeight=17.sp,
                textAlign=TextAlign.End,fontWeight=FontWeight.Bold)
        }
    }
}

/** UI-only display fraction; never an assessment or clinical score. */
internal fun neonCompletionFraction(completed: Int, total: Int): Float =
    if (total > 0) completed.toFloat().div(total).coerceIn(0f, 1f) else 0f

@Composable
internal fun NeonCompletionRing(completed:Int,total:Int,modifier:Modifier=Modifier,
    accent:Color=NeonAssessmentDesign.cyan,caption:String="응답 완료") {
    val n=NeonAssessmentDesign
    val ratio=neonCompletionFraction(completed,total)
    val animated=animateFloatAsState(ratio,animationSpec=tween(500),label="completionRing")
    BoxWithConstraints(modifier.size(100.dp).progressSemantics(ratio),contentAlignment=Alignment.Center) {
        val available=minOf(maxWidth,maxHeight).value
        val fontScale=LocalDensity.current.fontScale.coerceAtLeast(1f)
        val valueSp=(available*.21f/fontScale).coerceIn(12f,30f)
        val captionSp=(available*.09f/fontScale).coerceIn(8f,12f)
        Box(Modifier.matchParentSize().drawWithCache {
            val u=size.minDimension
            if(u<=0f) return@drawWithCache onDrawBehind {}
            val c=Offset(size.width*.5f,size.height*.5f)
            val radius=u*.36f
            val origin=c-Offset(radius,radius)
            val bounds=Size(radius*2,radius*2)
            val ambient=Brush.radialGradient(listOf(accent.copy(alpha=.14f),n.background.copy(alpha=.3f),Color.Transparent),c,u*.5f)
            val sweepBrush=Brush.sweepGradient(listOf(n.cyan,accent,n.violet,n.cyan),c)
            val major=1.4.dp.toPx()
            val minor=.8.dp.toPx()
            val innerRing=Stroke(1.dp.toPx())
            val mainStroke=Stroke(u*.09f,cap=StrokeCap.Round)
            val haloStroke=Stroke(u*.16f,cap=StrokeCap.Round)
            val tickPairs=(0 until 48).map{i->
                val angle=(i*7.5-90)*Math.PI/180
                val dir=Offset(cos(angle).toFloat(),sin(angle).toFloat())
                c+dir*(u*(if(i%4==0) .425f else .445f)) to c+dir*(u*.47f)
            }
            onDrawBehind {
                val progress=animated.value
                drawCircle(ambient,u*.5f,c)
                tickPairs.forEachIndexed{i,(a,b)->
                    drawLine(if(i/48f<progress) accent.copy(alpha=.8f) else n.outline,a,b,
                        if(i%4==0) major else minor,cap=StrokeCap.Round)
                }
                drawCircle(n.outline.copy(alpha=.45f),radius*.76f,c,style=innerRing)
                drawArc(n.surfaceSoft,-90f,360f,false,origin,bounds,style=mainStroke)
                if(progress>0f) {
                    val sweep=360f*progress
                    drawArc(accent.copy(alpha=.15f),-90f,sweep,false,origin,bounds,style=haloStroke)
                    drawArc(sweepBrush,-90f,sweep,false,origin,bounds,style=mainStroke)
                    val angle=(sweep-90)*Math.PI/180
                    val point=c+Offset(cos(angle).toFloat()*radius,sin(angle).toFloat()*radius)
                    drawCircle(n.ink,u*.025f,point)
                }
            }
        })
        Column(Modifier.widthIn(max=maxWidth*.55f),horizontalAlignment=Alignment.CenterHorizontally) {
            Text(if(total<=0) "—" else "${(ratio*100).toInt()}%",color=n.ink,fontSize=valueSp.sp,
                lineHeight=(valueSp*1.12f).sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center,maxLines=1)
            Text(caption,color=n.muted,fontSize=captionSp.sp,lineHeight=(captionSp*1.12f).sp,textAlign=TextAlign.Center)
        }
    }
}

@Composable
internal fun NeonAssessmentIntro(title: String, description: String, art: String) {
    val n = NeonAssessmentDesign
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val accent = n.accent(art)
        NeonVectorMedallion(art, Modifier.size(126.dp), accent)
        Text(title, color = n.ink, fontSize = 25.sp, lineHeight = 33.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        if (description.isNotBlank()) Text(description, color = n.muted, fontSize = 14.sp,
            lineHeight = 23.sp, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun NeonQuestionChoice(label: String, text: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    val n = NeonAssessmentDesign
    val shape = n.cardShape
    val fill by animateColorAsState(if(selected) n.surfaceSoft else n.surface,animationSpec=tween(190),label="choiceFill")
    val stroke by animateColorAsState(if(selected) accent else n.outline,animationSpec=tween(190),label="choiceStroke")
    Card(modifier = Modifier.fillMaxWidth().clip(shape)
        .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = shape, colors = CardDefaults.cardColors(containerColor = fill),
        border = BorderStroke(if (selected) 2.dp else 1.dp, Brush.linearGradient(listOf(stroke,if(selected) n.violet else stroke)))) {
        Row(Modifier.fillMaxWidth().heightIn(min = 62.dp).padding(horizontal=14.dp, vertical=15.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(30.dp).background(if (selected) accent else n.background, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center) {
                Text(label, color = if (selected) n.background else accent, fontWeight = FontWeight.Bold)
            }
            Text(text, color = n.ink, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.weight(1f))
            if (selected) Canvas(Modifier.size(21.dp)) {
                val path=Path().apply { moveTo(size.width*.15f,size.height*.52f);lineTo(size.width*.41f,size.height*.77f);lineTo(size.width*.86f,size.height*.22f) }
                drawPath(path,accent.copy(alpha=.21f),style=Stroke(6.dp.toPx(),cap=StrokeCap.Round))
                drawPath(path,accent,style=Stroke(2.dp.toPx(),cap=StrokeCap.Round))
            }
        }
    }
}

@Composable
internal fun NeonQuestionProgress(domain: String, index: Int, answered: Int, total: Int, accent: Color, onProgress: () -> Unit) {
    val n = NeonAssessmentDesign
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(domain, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("문항 ${index + 1} / $total", color = n.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onProgress) {
                Text("진행 현황 ›", color = accent, fontSize = 12.sp, textAlign = TextAlign.End)
            }
        }
        NeonVectorMeter(neonCompletionFraction(answered,total),accent,cells=total.coerceIn(1,24))
        Text("선택 완료 $answered / $total", color = n.muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.End))
    }
}

@Composable
internal fun NeonQuestionPrompt(prompt: String, accent: Color) {
    NeonPanel(accent = accent) {
        Text(prompt, color = NeonAssessmentDesign.ink, fontSize = 20.sp, lineHeight = 31.sp,
            fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun NeonQuestionNav(previousAllowed: Boolean, nextAllowed: Boolean, nextLabel: String,
    onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = onPrevious, enabled = previousAllowed, modifier = Modifier.weight(.9f).heightIn(min = 52.dp),
            border = BorderStroke(1.dp, NeonAssessmentDesign.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonAssessmentDesign.ink)) {
            Text("‹ 이전", textAlign = TextAlign.Center)
        }
        NeonAction(nextLabel, onNext, Modifier.weight(1.6f), nextAllowed)
    }
}

@Composable
internal fun NeonProgressPage(title: String, art: String, answered: Int, total: Int,
    includesSkipped: Boolean = false, onResume: () -> Unit) {
    val n = NeonAssessmentDesign
    val accent = n.accent(art)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        NeonVectorMedallion(art, Modifier.size(96.dp),accent)
        Text(title, color = n.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Text("검사 진행 현황", color = n.muted, fontSize = 14.sp)
        NeonCompletionRing(answered, total, Modifier.size(194.dp), accent, "선택 완료")
        NeonPanel(accent = accent) {
            Text("선택 완료 · $answered / $total", color = n.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("남은 문항 · ${(total - answered).coerceAtLeast(0)}개", color = n.muted)
            if (includesSkipped) Text("판단하기 어렵다고 선택한 문항도 진행률에 포함되며, 리포트의 실제 응답 수에서는 제외됩니다.",
                color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
            Text("진행률이며 검사 결과나 증상 점수가 아닙니다.", color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
        NeonAction("질문으로 돌아가기", onResume, Modifier.fillMaxWidth())
    }
}

/** Responsive report layouts keep full labels and safety text visible at larger font sizes. */
internal fun reportUsesStackedLayout(availableWidthDp: Float, fontScale: Float): Boolean =
    availableWidthDp < 300f || fontScale >= 1.30f

/** The overview counts records only. Preview responses never become diagnostic results. */
@Composable
internal fun NeonReportOverview(title: String, art: String, completed: Int, total: Int,
    sample: Boolean, previewOnly: Boolean = false, reportKind: String? = null, signatureSeed: Int = 0) {
    val n = NeonAssessmentDesign
    val accent = n.accent(art)
    val shape = RoundedCornerShape(28.dp)
    val fontScale = LocalDensity.current.fontScale
    Box(
        Modifier.fillMaxWidth().clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF142847), Color(0xFF09152D), Color(0xFF17183D))))
            .border(1.dp, Brush.linearGradient(listOf(accent.copy(alpha=.88f), n.blue.copy(alpha=.30f),
                n.violet.copy(alpha=.58f), n.outline)), shape)
    ) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val glowCenter = Offset(w * .79f, h * .31f)
            drawCircle(Brush.radialGradient(listOf(accent.copy(alpha=.26f), n.blue.copy(alpha=.10f),
                Color.Transparent), glowCenter, w * .62f), w * .62f, glowCenter)
            drawCircle(Brush.radialGradient(listOf(n.violet.copy(alpha=.17f), Color.Transparent),
                Offset(w * .12f, h * .91f), w * .54f), w * .54f, Offset(w * .12f, h * .91f))
            repeat(5) { index ->
                val phase = ((signatureSeed ushr (index * 4)) and 0xF) / 15f
                val path = Path().apply {
                    moveTo(w * -.08f, h * (.48f + phase * .13f + index * .035f))
                    cubicTo(w * (.18f + phase * .12f), h * (.30f + index * .035f),
                        w * (.57f + phase * .10f), h * (.76f - phase * .08f + index * .025f),
                        w * 1.08f, h * (.39f + phase * .16f + index * .05f))
                }
                drawPath(path, Brush.horizontalGradient(listOf(accent.copy(alpha=.02f),
                    n.blue.copy(alpha=.24f), n.violet.copy(alpha=.12f))),
                    style = Stroke((if(index==0) 1.7f else 1f).dp.toPx()))
            }
            repeat(22) { index ->
                val seedBits = (signatureSeed ushr ((index * 3) % 24)) and 0xFF
                val x = w * (((index * 37 + seedBits) % 97) / 100f)
                val y = h * (((index * 61 + seedBits * 3) % 91) / 100f)
                val radius = if(index % 5 == 0) 2.2.dp.toPx() else 1.1.dp.toPx()
                drawCircle(if(index % 3 == 0) n.cyan.copy(alpha=.58f) else Color.White.copy(alpha=.30f),
                    radius, Offset(x,y))
            }
        }
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stacked = reportUsesStackedLayout(maxWidth.value, fontScale)
                val kind = listOfNotNull(reportKind ?: "분석 리포트", if (sample || previewOnly) "테스트" else null)
                    .joinToString(" · ")
                if (stacked) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        NeonResultContour(art, signatureSeed, accent, Modifier.align(Alignment.CenterHorizontally).size(142.dp))
                        Text(kind, color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(title, color = n.ink, fontSize = 23.sp, lineHeight = 31.sp,
                            fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(6.dp).background(accent, CircleShape))
                                Text(kind, color = accent, fontSize = 12.sp, lineHeight = 17.sp,
                                    fontWeight = FontWeight.SemiBold)
                            }
                            Text(title, color = n.ink, fontSize = 23.sp, lineHeight = 31.sp,
                                fontWeight = FontWeight.ExtraBold)
                        }
                        NeonResultContour(art, signatureSeed, accent, Modifier.size(136.dp))
                    }
                }
            }
            Text("결과 문양 · 시각적 표현이며 측정 지표가 아닙니다.", color=n.muted, fontSize=11.sp, lineHeight=16.sp)
            Column(
                Modifier.fillMaxWidth().background(n.background.copy(alpha = .76f), RoundedCornerShape(20.dp))
                    .border(1.dp, accent.copy(alpha = .24f), RoundedCornerShape(20.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val stacked = maxWidth.value < 230f || fontScale >= 1.30f
                    if (stacked) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeonCompletionRing(completed, total, Modifier.size(104.dp), accent, "응답 기록")
                            ReportOverviewCount(completed, total, previewOnly, accent, TextAlign.Center)
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NeonCompletionRing(completed, total, Modifier.size(104.dp), accent, "응답 기록")
                            Column(Modifier.weight(1f)) {
                                ReportOverviewCount(completed, total, previewOnly, accent, TextAlign.Start)
                            }
                        }
                    }
                }
                HorizontalDivider(color = n.outline.copy(alpha = .48f))
                Text(if(previewOnly) "완료율과 선택 내역만 표시합니다. 점수·위험 등급·진단은 산출하지 않습니다."
                    else "완료율은 검사 진행도이며 성향 점수나 진단 결과가 아닙니다.",
                    color = n.muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
            if (sample) Text("가상의 샘플 응답으로 만든 화면 테스트입니다. 실제 검사 결과가 아닙니다.",
                color = accent, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ReportOverviewCount(completed: Int, total: Int, previewOnly: Boolean, accent: Color, align: TextAlign) {
    val n = NeonAssessmentDesign
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$completed / $total 문항 응답", color = n.ink, fontSize = 18.sp, lineHeight = 24.sp,
            fontWeight = FontWeight.Bold, textAlign = align, modifier = Modifier.fillMaxWidth())
        Text(if(previewOnly) "미응답·판단 어려움 ${(total-completed).coerceAtLeast(0)}개"
            else "검사 응답 완료율", color = accent, fontSize = 12.sp, lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold, textAlign = align, modifier = Modifier.fillMaxWidth())
    }
}

/** A consistent, clearly labeled response-count meter for each report domain. */
@Composable
internal fun NeonResponseMeter(domain: String, completed: Int, total: Int, accent: Color) {
    val n = NeonAssessmentDesign
    Text(domain, color = n.ink, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold)
    Text("$completed / $total 문항 응답", color = n.muted, fontSize = 13.sp)
    NeonVectorMeter(neonCompletionFraction(completed,total),accent,cells=total.coerceIn(1,30))
}

@Composable
internal fun NeonReportTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit,
    accent: Color = NeonAssessmentDesign.cyan) {
    val n = NeonAssessmentDesign
    Row(Modifier.fillMaxWidth().background(n.surface, RoundedCornerShape(14.dp)).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        labels.forEachIndexed { i, label ->
            val chosen = selected == i
            val shape = RoundedCornerShape(10.dp)
            Box(Modifier.weight(1f).heightIn(min = 48.dp).clip(shape)
                .background(if(chosen) Brush.horizontalGradient(listOf(NeonAssessmentDesign.cyan,NeonAssessmentDesign.blue,accent))
                    else Brush.horizontalGradient(listOf(n.surface,n.surface)))
                .border(1.dp, if(chosen) n.ink.copy(alpha=.58f) else Color.Transparent, shape)
                .selectable(selected = chosen, role = Role.Tab, onClick = { onSelect(i) })
                .padding(vertical = 10.dp, horizontal = 4.dp), contentAlignment = Alignment.Center) {
                Text(label, color = if (chosen) n.background else n.muted, textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}
