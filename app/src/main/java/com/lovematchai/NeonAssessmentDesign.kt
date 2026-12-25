// App page: 로그인·홈·검사 허브·단일검사·결과 리포트·설정
package com.lovematchai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
    fun accent(art: String) = when (art) {
        "adhd" -> violet
        "mood" -> blue
        "bpd" -> pink
        else -> cyan
    }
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
internal fun NeonSymbol(art: String, modifier: Modifier = Modifier) {
    val accent = NeonAssessmentDesign.accent(art)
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
            when(art) {
                "home" -> drawPath(path {m(-.34f,-.03f);l(0f,-.34f);l(.34f,-.03f);l(.27f,-.03f);l(.27f,.3f);l(.08f,.3f);l(.08f,.08f);l(-.08f,.08f);l(-.08f,.3f);l(-.27f,.3f);l(-.27f,-.03f);close()},accent,style=Stroke(sw*2,cap=StrokeCap.Round))
                "book" -> {drawRoundRect(accent, p(-.25f,-.35f),Size(u*.50f,u*.70f),style=Stroke(sw*2));for(i in -1..1)drawLine(accent,p(-.13f,i*.13f),p(.13f,i*.13f),sw*1.5f)}
                "settings" -> {drawCircle(accent,u*.25f,style=Stroke(sw*2));drawCircle(accent,u*.09f,style=Stroke(sw*2));repeat(8){i->val a=i*Math.PI/4;val x=cos(a).toFloat();val y=sin(a).toFloat();drawLine(accent,p(x*.25f,y*.25f),p(x*.36f,y*.36f),sw*2,cap=StrokeCap.Round)}}
                else -> {drawCircle(accent,u*.31f,style=Stroke(sw*2));drawPath(path{m(-.17f,0f);l(-.04f,.13f);l(.20f,-.17f)},accent,style=Stroke(sw*2,cap=StrokeCap.Round))}
            }
        }
    }
}

@Composable
internal fun NeonAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val n=NeonAssessmentDesign
    val shape=RoundedCornerShape(26.dp)
    Button(onClick=onClick, enabled=enabled, modifier=modifier.heightIn(min=52.dp).background(if(enabled)n.action else Brush.horizontalGradient(listOf(n.surfaceSoft,n.surface)),shape),
        shape=shape, colors=ButtonDefaults.buttonColors(containerColor=Color.Transparent,contentColor=n.background,disabledContainerColor=Color.Transparent,disabledContentColor=n.muted)) {
        Text(text, fontWeight=FontWeight.ExtraBold, fontSize=15.sp, textAlign=TextAlign.Center)
    }
}

@Composable
internal fun NeonPanel(modifier: Modifier = Modifier, accent: Color = NeonAssessmentDesign.outline, content: @Composable ColumnScope.()->Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Brush.verticalGradient(listOf(NeonAssessmentDesign.surfaceSoft,NeonAssessmentDesign.surface)))
        .border(1.dp,accent.copy(alpha=.85f),RoundedCornerShape(18.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
}

@Composable
internal fun NeonBrand(modifier: Modifier = Modifier, compact: Boolean = false) {
    if(compact) Row(modifier,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
        NeonSymbol("nbti",Modifier.size(58.dp))
        Column { Text("NBTI",color=NeonAssessmentDesign.ink,fontSize=30.sp,fontWeight=FontWeight.Black);Text("종합심리검사",color=NeonAssessmentDesign.ink,fontSize=17.sp,fontWeight=FontWeight.Bold) }
    } else Column(modifier,horizontalAlignment=Alignment.CenterHorizontally){
        NeonSymbol("nbti",Modifier.size(116.dp));Text("NBTI",color=NeonAssessmentDesign.ink,fontSize=38.sp,fontWeight=FontWeight.Black);Text("종합심리검사",color=NeonAssessmentDesign.ink,fontSize=22.sp,fontWeight=FontWeight.Bold)
    }
}

@Composable
internal fun NeonFeaturedCard(title:String,subtitle:String,art:String,onClick:()->Unit,modifier:Modifier=Modifier,status:String?=null) {
    val a=NeonAssessmentDesign.accent(art);val shape=RoundedCornerShape(17.dp)
    Column(modifier.heightIn(min=154.dp).clip(shape).background(Brush.linearGradient(listOf(a.copy(alpha=.20f),NeonAssessmentDesign.surface,NeonAssessmentDesign.background)))
        .border(1.5.dp,a.copy(alpha=.85f),shape).clickable(onClick=onClick).padding(10.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
        NeonSymbol(art,Modifier.size(66.dp))
        Text(title,color=NeonAssessmentDesign.ink,fontWeight=FontWeight.ExtraBold,fontSize=15.sp,textAlign=TextAlign.Center,lineHeight=19.sp)
        Text(subtitle,color=NeonAssessmentDesign.muted,fontSize=11.sp,textAlign=TextAlign.Center,lineHeight=15.sp)
        if(status!=null)Text(status,color=a,fontSize=10.sp,fontWeight=FontWeight.SemiBold)
    }
}

@Composable
internal fun NeonMenuRow(title:String,subtitle:String,art:String,status:String,onClick:()->Unit,enabled:Boolean=true) {
    val a=NeonAssessmentDesign.accent(art);val shape=RoundedCornerShape(15.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(NeonAssessmentDesign.surface).border(1.dp,if(enabled)a.copy(alpha=.55f) else NeonAssessmentDesign.outline,shape)
        .clickable(enabled=enabled,onClick=onClick).padding(10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
        NeonSymbol(art,Modifier.size(46.dp))
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
            Text(title,color=NeonAssessmentDesign.ink,fontWeight=FontWeight.Bold,fontSize=14.sp)
            Text(subtitle,color=NeonAssessmentDesign.muted,fontSize=11.sp,lineHeight=15.sp)
        }
        Text(status,color=if(enabled)a else NeonAssessmentDesign.muted,fontSize=11.sp,fontWeight=FontWeight.Bold)
    }
}

@Composable
internal fun NeonCompletionRing(completed:Int,total:Int,modifier:Modifier=Modifier) {
    val ratio=if(total>0)(completed.toFloat()/total).coerceIn(0f,1f) else 0f
    Box(modifier.size(100.dp),contentAlignment=Alignment.Center){
        Canvas(Modifier.fillMaxSize()){
            val inset=9.dp.toPx();val diam=size.minDimension-2*inset
            drawArc(NeonAssessmentDesign.outline,-90f,360f,false,Offset(inset,inset),Size(diam,diam),style=Stroke(8.dp.toPx(),cap=StrokeCap.Round))
            drawArc(NeonAssessmentDesign.cyan,-90f,360f*ratio,false,Offset(inset,inset),Size(diam,diam),style=Stroke(8.dp.toPx(),cap=StrokeCap.Round))
        }
        Column(horizontalAlignment=Alignment.CenterHorizontally){Text("${(ratio*100).toInt()}%",color=NeonAssessmentDesign.ink,fontSize=22.sp,fontWeight=FontWeight.ExtraBold);Text("응답 완료",color=NeonAssessmentDesign.muted,fontSize=10.sp)}
    }
}
