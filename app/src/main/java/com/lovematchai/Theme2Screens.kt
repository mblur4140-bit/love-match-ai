package com.lovematchai

import kotlin.math.cos
import kotlin.math.sin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val titleShadow = Shadow(Color(0x22A78BCB), Offset(0f, 2f), 4f)
private val titleGold = Color(0xFF7653A8)
private val ink = Color(0xFF30284F)

@Composable
internal fun Theme2Backdrop(modifier: Modifier = Modifier, tab: Int) {
    val floral = tab == Theme2Routes.ROMANCE || tab == Theme2Routes.PAIR || tab == 14 ||
        tab == 2 || tab == Theme2Routes.SELF || tab == 0
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(
        listOf(Color(0xFFF0E2FF),Color(0xFFFFF3F9),Color(0xFFFFFAF5),Color(0xFFF4E6FF))
    ))) {
        Canvas(Modifier.fillMaxSize()) {
            val w=size.width; val h=size.height
            drawCircle(Brush.radialGradient(listOf(Color(0xAAFFFFFF),Color(0x55FFF5DD),Color.Transparent),Offset(w*.48f,h*.31f),w*.70f),w*.70f,Offset(w*.48f,h*.31f))
            drawCircle(Brush.radialGradient(listOf(Color(0x66C8A4FA),Color.Transparent),Offset(w*.94f,h*.49f),w*.83f),w*.83f,Offset(w*.94f,h*.49f))
            drawCircle(Brush.radialGradient(listOf(Color(0x88FFCFE8),Color.Transparent),Offset(w*.05f,h*.65f),w*.70f),w*.70f,Offset(w*.05f,h*.65f))
            val far=Path().apply {
                moveTo(0f,h*.87f);cubicTo(w*.17f,h*.79f,w*.27f,h*.83f,w*.46f,h*.89f)
                cubicTo(w*.68f,h*.95f,w*.81f,h*.81f,w,h*.78f);lineTo(w,h);lineTo(0f,h);close()
            }
            drawPath(far,Brush.verticalGradient(listOf(Color(0xFFDCC4FF),Color(0xFFBE9CF5)),h*.78f,h))
            val mid=Path().apply {
                moveTo(0f,h*.915f);cubicTo(w*.23f,h*.83f,w*.34f,h*.92f,w*.53f,h*.96f)
                cubicTo(w*.73f,h*.99f,w*.80f,h*.86f,w,h*.85f);lineTo(w,h);lineTo(0f,h);close()
            }
            drawPath(mid,Brush.verticalGradient(listOf(Color(0xFFCFACFA),Color(0xFFAF82EB)),h*.83f,h))
            val front=Path().apply {
                moveTo(0f,h*.96f);cubicTo(w*.21f,h*.93f,w*.31f,h*.97f,w*.52f,h*.965f)
                cubicTo(w*.70f,h*.95f,w*.82f,h*.92f,w,h*.96f);lineTo(w,h);lineTo(0f,h);close()
            }
            drawPath(front,Brush.horizontalGradient(listOf(Color(0xFFB48AF0),Color(0xFFCBA7FA),Color(0xFFD3B6FA))))
            drawPath(Path().apply {moveTo(w*.11f,h);cubicTo(w*.31f,h*.92f,w*.64f,h*.95f,w*.85f,h*.91f)},Color(0x88FFFFFF),style=Stroke(1.3.dp.toPx()))
            if (floral) {
                fun flower(cx:Float,cy:Float,scale:Float) {
                    val r=w*scale
                    drawLine(Color(0xFF9B82C3),Offset(cx,cy),Offset(cx-r*.4f,h),r*.095f,cap=StrokeCap.Round)
                    drawOval(Brush.linearGradient(listOf(Color(0xFFC69DF8),Color(0xFF9168D9))),Offset(cx-r*1.05f,cy+r*1.0f),androidx.compose.ui.geometry.Size(r*1.02f,r*.5f))
                    drawOval(Brush.linearGradient(listOf(Color(0xFFD4B1FA),Color(0xFF986CDB))),Offset(cx-r*.10f,cy+r*1.7f),androidx.compose.ui.geometry.Size(r*.95f,r*.50f))
                    repeat(5){ i ->
                        val a=-Math.PI/2+i*2*Math.PI/5
                        val p=Offset(cx+kotlin.math.cos(a).toFloat()*r*.48f,cy+kotlin.math.sin(a).toFloat()*r*.48f)
                        drawCircle(Brush.radialGradient(listOf(Color(0xFFE1BEFF),Color(0xFFA376DD)),p,r*.65f),r*.46f,p)
                    }
                    drawCircle(Color(0xFFFFD38E),r*.27f,Offset(cx,cy))
                }
                flower(w*.07f,h*.923f,.034f);flower(w*.94f,h*.905f,.043f)
            }
        }
    }
}

@Composable
internal fun Theme2Title(text: String, subtitle: String = "") {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (text.isNotBlank()) Text(text, color = Theme2Design.textPrimary, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center, style = TextStyle(shadow = titleShadow))
        if (subtitle.isNotBlank()) Text(subtitle, color = Theme2Design.textSecondary, textAlign = TextAlign.Center,
            fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun Theme2GoldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, textColor: Color = Color.White) {
    val shape=RoundedCornerShape(28.dp)
    val fill=if(enabled) Brush.verticalGradient(colorStops=arrayOf(
        0f to Color(0xFFB987FF),.26f to Color(0xFF965BF1),.60f to Color(0xFF793FDA),1f to Color(0xFF5F2CB9)))
        else Brush.verticalGradient(listOf(Color(0xFFE6D9F1),Color(0xFFD5C8E6)))
    Button(onClick=onClick,enabled=enabled,modifier=modifier.heightIn(min=50.dp).background(fill,shape)
        .border(1.dp,Color(0x55FFFFFF),shape),shape=shape,
        colors=ButtonDefaults.buttonColors(containerColor=Color.Transparent,contentColor=Color.White,
            disabledContainerColor=Color.Transparent,disabledContentColor=Color(0xFF5B486F)),
        elevation=ButtonDefaults.buttonElevation(defaultElevation=4.dp,pressedElevation=1.dp)) {
        Text(text,color=if(enabled)textColor else Color(0xFF5B486F),fontWeight=FontWeight.Bold,fontSize=15.sp,textAlign=TextAlign.Center)
    }
}

@Composable
internal fun Theme2Texture(resource: Int, modifier: Modifier = Modifier, alpha: Float = 1f) {
    Image(painterResource(resource), null, modifier = modifier, contentScale = ContentScale.FillBounds, alpha = alpha)
}

@Composable
internal fun Theme2Art(resource: Int, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val kind=when(resource) {
        R.drawable.theme2_love,R.drawable.theme2_scene_couple,R.drawable.theme2_nav_garden -> "heart"
        R.drawable.theme2_friend,R.drawable.theme2_scene_friends -> "friends"
        R.drawable.theme2_work -> "work"
        R.drawable.theme2_family,R.drawable.theme2_nav_home -> "home"
        R.drawable.theme2_scene_archive,R.drawable.theme2_nav_book,R.drawable.theme2_scene_diary,R.drawable.theme2_scene_story -> "book"
        R.drawable.theme2_core,R.drawable.theme2_inner,R.drawable.theme2_nav_dna -> "flower"
        R.drawable.theme2_scene_growth,R.drawable.theme2_nav_train -> "star"
        R.drawable.theme2_scene_chat,R.drawable.theme2_scene_talk -> "chat"
        R.drawable.theme2_nav_point -> "coin"
        R.drawable.theme2_nav_profile -> "person"
        else -> null
    }
    if(kind!=null) Theme2ShowcaseArt(kind,modifier)
    else Theme2ArtworkCanvas(resource,modifier,circular=false)
}

/** Theme 2 feature art is drawn from original Compose geometry, never raster illustration assets. */
@Composable
private fun Theme2ArtworkCanvas(resource: Int, modifier: Modifier = Modifier, circular: Boolean = false) {
    val isCore = resource == R.drawable.theme2_core || resource == R.drawable.theme2_inner ||
        resource == R.drawable.theme2_nav_dna
    val isHeart = resource == R.drawable.theme2_scene_couple || resource == R.drawable.theme2_love ||
        resource == R.drawable.theme2_nav_garden
    val isPeople = resource == R.drawable.theme2_scene_friends || resource == R.drawable.theme2_friend
    val isBook = resource == R.drawable.theme2_scene_archive || resource == R.drawable.theme2_nav_book
    val isStory = resource == R.drawable.theme2_scene_story
    val isDiary = resource == R.drawable.theme2_scene_diary
    val isGrowth = resource == R.drawable.theme2_scene_growth || resource == R.drawable.theme2_nav_train
    val isWork = resource == R.drawable.theme2_work
    val isPoint = resource == R.drawable.theme2_nav_point
    val isChat = resource == R.drawable.theme2_scene_chat || resource == R.drawable.theme2_scene_talk
    val isHome = resource == R.drawable.theme2_nav_home || resource == R.drawable.theme2_family
    val isProfile = resource == R.drawable.theme2_nav_profile
    val isSettings = resource == R.drawable.theme2_nav_settings
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w * .5f, h * .5f)
        val unit = minOf(w, h)
        val plum = Color(0xFF8968B3)
        val deep = Color(0xFF624783)
        val rose = Color(0xFFD99ABF)
        val gold = Color(0xFFD4B47D)
        val pale = Color(0xFFF4EAFB)
        drawCircle(Brush.radialGradient(
            listOf(Color.White, pale, Color(0xFFDCC8F5).copy(alpha = if (circular) .82f else .96f)),
            center = Offset(c.x - unit * .13f, c.y - unit * .16f), radius = unit * .65f
        ), unit * .48f, c)
        drawCircle(gold.copy(alpha = .60f), unit * .405f, c, style = Stroke(unit * .010f))
        drawCircle(rose.copy(alpha = .30f), unit * .34f, c, style = Stroke(unit * .008f))
        val sw = (unit * .035f).coerceAtLeast(1.2f)
        if (isCore) {
            drawCircle(plum, unit * .19f, c, style = Stroke(sw * 1.35f))
            drawCircle(rose, unit * .125f, c, style = Stroke(sw))
            drawCircle(gold, unit * .055f, c)
            for (i in 0..5) {
                val a = Math.PI * i / 3.0
                val p = Offset(c.x + kotlin.math.cos(a).toFloat() * unit * .29f, c.y + kotlin.math.sin(a).toFloat() * unit * .29f)
                drawCircle(plum, unit * .025f, p)
                drawLine(gold, c, p, sw * .55f)
            }
        } else if (isHeart) {
            val p = Path().apply {
                moveTo(c.x, c.y + unit * .23f)
                cubicTo(c.x - unit * .08f, c.y + unit * .16f, c.x - unit * .30f, c.y - unit * .015f, c.x - unit * .22f, c.y - unit * .16f)
                cubicTo(c.x - unit * .16f, c.y - unit * .27f, c.x - unit * .04f, c.y - unit * .23f, c.x, c.y - unit * .13f)
                cubicTo(c.x + unit * .10f, c.y - unit * .27f, c.x + unit * .25f, c.y - unit * .24f, c.x + unit * .25f, c.y - unit * .08f)
                cubicTo(c.x + unit * .25f, c.y + unit * .04f, c.x + unit * .09f, c.y + unit * .18f, c.x, c.y + unit * .23f)
                close()
            }
            drawPath(p, Brush.verticalGradient(
                colors = listOf(Color(0xFFE3C6FF), Color(0xFFB37BF0), Color(0xFF8F56CC), Color(0xFFE8A3C8), Color(0xFFFFD9B9)),
                startY = c.y - unit * .24f, endY = c.y + unit * .24f
            ))
            drawPath(p, Color(0xFFF6E0FF), style = Stroke(unit * .013f))
            drawOval(Color.White.copy(alpha = .45f), topLeft = Offset(c.x - unit * .175f, c.y - unit * .17f),
                size = androidx.compose.ui.geometry.Size(unit * .12f, unit * .055f))
            drawOval(Color(0x80F4D49A), topLeft = Offset(c.x - unit * .43f, c.y - unit * .115f),
                size = androidx.compose.ui.geometry.Size(unit * .86f, unit * .27f), style = Stroke(unit * .012f))
            drawCircle(gold, unit * .025f, Offset(c.x + unit * .25f, c.y - unit * .22f))
        } else if (isPeople) {
            drawCircle(rose, unit * .105f, Offset(c.x - unit * .105f, c.y - unit * .105f))
            drawCircle(plum, unit * .105f, Offset(c.x + unit * .105f, c.y - unit * .105f))
            drawArc(rose, 180f, 180f, false, Offset(c.x - unit * .31f, c.y + unit * .005f), androidx.compose.ui.geometry.Size(unit * .41f, unit * .34f), style = Stroke(sw * 1.5f))
            drawArc(plum, 180f, 180f, false, Offset(c.x - unit * .10f, c.y + unit * .005f), androidx.compose.ui.geometry.Size(unit * .41f, unit * .34f), style = Stroke(sw * 1.5f))
            drawCircle(gold, unit * .025f, Offset(c.x, c.y + unit * .27f))
        } else if (isBook) {
            drawRoundRect(plum.copy(alpha = .16f), Offset(c.x - unit * .25f, c.y - unit * .23f), androidx.compose.ui.geometry.Size(unit * .23f, unit * .46f), androidx.compose.ui.geometry.CornerRadius(unit * .035f))
            drawRoundRect(rose.copy(alpha = .28f), Offset(c.x + unit * .02f, c.y - unit * .23f), androidx.compose.ui.geometry.Size(unit * .23f, unit * .46f), androidx.compose.ui.geometry.CornerRadius(unit * .035f))
            drawLine(deep, Offset(c.x, c.y - unit * .20f), Offset(c.x, c.y + unit * .22f), sw)
            for (i in 0..2) {
                val y = c.y - unit * .10f + i * unit * .095f
                drawLine(plum, Offset(c.x - unit * .20f, y), Offset(c.x - unit * .07f, y), sw * .55f)
                drawLine(plum, Offset(c.x + unit * .07f, y), Offset(c.x + unit * .20f, y), sw * .55f)
            }
        } else if (isStory) {
            val cover = Path().apply {
                moveTo(c.x - unit * .18f, c.y - unit * .23f)
                lineTo(c.x + unit * .18f, c.y - unit * .23f)
                lineTo(c.x + unit * .18f, c.y + unit * .20f)
                cubicTo(c.x + unit * .04f, c.y + unit * .14f, c.x - unit * .04f, c.y + unit * .14f, c.x - unit * .18f, c.y + unit * .20f)
                close()
            }
            drawPath(cover, rose.copy(alpha = .24f))
            drawPath(cover, deep, style = Stroke(sw * 1.2f))
            drawLine(gold, Offset(c.x, c.y - unit * .19f), Offset(c.x, c.y + unit * .15f), sw * .7f)
            for (i in 0..2) drawLine(plum, Offset(c.x - unit * .12f, c.y - unit * .08f + i * unit * .075f),
                Offset(c.x - unit * .035f, c.y - unit * .08f + i * unit * .075f), sw * .55f)
            drawCircle(gold, unit * .035f, Offset(c.x + unit * .25f, c.y - unit * .23f))
        } else if (isDiary) {
            drawRoundRect(rose.copy(alpha = .24f), Offset(c.x - unit * .19f, c.y - unit * .24f),
                androidx.compose.ui.geometry.Size(unit * .38f, unit * .48f), androidx.compose.ui.geometry.CornerRadius(unit * .035f))
            drawRoundRect(deep, Offset(c.x - unit * .19f, c.y - unit * .24f),
                androidx.compose.ui.geometry.Size(unit * .38f, unit * .48f), androidx.compose.ui.geometry.CornerRadius(unit * .035f), style = Stroke(sw))
            drawLine(gold, Offset(c.x - unit * .11f, c.y - unit * .12f), Offset(c.x + unit * .11f, c.y - unit * .12f), sw * .65f)
            for (i in 0..2) drawLine(plum.copy(alpha = .75f), Offset(c.x - unit * .11f, c.y - unit * .025f + i * unit * .075f),
                Offset(c.x + unit * .11f, c.y - unit * .025f + i * unit * .075f), sw * .5f)
            drawCircle(gold, unit * .07f, Offset(c.x + unit * .20f, c.y + unit * .19f))
            drawCircle(rose, unit * .035f, Offset(c.x + unit * .20f, c.y + unit * .19f))
        } else if (isWork) {
            val briefcase = androidx.compose.ui.geometry.Size(unit * .51f, unit * .33f)
            val topLeft = Offset(c.x - unit * .255f, c.y - unit * .08f)
            val corner = androidx.compose.ui.geometry.CornerRadius(unit * .055f)
            drawRoundRect(plum, Offset(c.x - unit * .12f, c.y - unit * .19f),
                androidx.compose.ui.geometry.Size(unit * .24f, unit * .15f), corner, style = Stroke(sw))
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFC4A0F1), Color(0xFF8755C7))),
                topLeft, briefcase, corner)
            drawLine(Color(0xFFF6D9FF), Offset(topLeft.x, c.y + unit * .035f),
                Offset(topLeft.x + briefcase.width, c.y + unit * .035f), sw * .55f)
            drawRoundRect(Color(0xFFFFDF9D), Offset(c.x - unit * .04f, c.y + unit * .005f),
                androidx.compose.ui.geometry.Size(unit * .08f, unit * .08f), androidx.compose.ui.geometry.CornerRadius(unit * .013f))
        } else if (isPoint) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF1C2), Color(0xFFE7BE73), Color(0xFFC99550)),
                center = Offset(c.x - unit * .08f, c.y - unit * .08f), radius = unit * .31f), unit * .25f, c)
            drawCircle(Color(0xFFFFE2A2), unit * .19f, c, style = Stroke(sw * .6f))
            val sparkle = Path().apply {
                moveTo(c.x, c.y - unit * .13f)
                lineTo(c.x + unit * .055f, c.y - unit * .045f)
                lineTo(c.x + unit * .13f, c.y)
                lineTo(c.x + unit * .055f, c.y + unit * .045f)
                lineTo(c.x, c.y + unit * .13f)
                lineTo(c.x - unit * .055f, c.y + unit * .045f)
                lineTo(c.x - unit * .13f, c.y)
                lineTo(c.x - unit * .055f, c.y - unit * .045f)
                close()
            }
            drawPath(sparkle, Color(0xFFFFF6DB))
        } else if (isGrowth) {
            val path = Path().apply {
                moveTo(c.x - unit * .22f, c.y + unit * .19f)
                lineTo(c.x - unit * .06f, c.y + unit * .015f)
                lineTo(c.x + unit * .045f, c.y + unit * .10f)
                lineTo(c.x + unit * .23f, c.y - unit * .18f)
            }
            drawPath(path, deep, style = Stroke(sw * 1.7f, cap = StrokeCap.Round))
            drawLine(gold, Offset(c.x + unit * .08f, c.y - unit * .18f), Offset(c.x + unit * .23f, c.y - unit * .18f), sw)
            drawLine(gold, Offset(c.x + unit * .23f, c.y - unit * .18f), Offset(c.x + unit * .23f, c.y - unit * .03f), sw)
            drawCircle(rose, unit * .035f, Offset(c.x - unit * .22f, c.y + unit * .19f))
        } else if (isChat) {
            drawRoundRect(rose.copy(alpha = .32f), Offset(c.x - unit * .25f, c.y - unit * .18f), androidx.compose.ui.geometry.Size(unit * .50f, unit * .34f), androidx.compose.ui.geometry.CornerRadius(unit * .08f))
            val tail = Path().apply { moveTo(c.x - unit * .12f, c.y + unit * .16f); lineTo(c.x - unit * .20f, c.y + unit * .27f); lineTo(c.x + unit * .01f, c.y + unit * .16f); close() }
            drawPath(tail, rose.copy(alpha = .32f))
            drawRoundRect(deep, Offset(c.x - unit * .25f, c.y - unit * .18f), androidx.compose.ui.geometry.Size(unit * .50f, unit * .34f), androidx.compose.ui.geometry.CornerRadius(unit * .08f), style = Stroke(sw))
            for (i in 0..2) drawCircle(plum, unit * .025f, Offset(c.x - unit * .11f + i * unit * .11f, c.y - unit * .01f))
        } else if (isHome) {
            val roof = Path().apply { moveTo(c.x - unit * .27f, c.y - unit * .02f); lineTo(c.x, c.y - unit * .25f); lineTo(c.x + unit * .27f, c.y - unit * .02f) }
            drawPath(roof, deep, style = Stroke(sw * 1.5f, cap = StrokeCap.Round))
            drawRoundRect(rose.copy(alpha = .28f), Offset(c.x - unit * .19f, c.y - unit * .02f), androidx.compose.ui.geometry.Size(unit * .38f, unit * .27f), androidx.compose.ui.geometry.CornerRadius(unit * .025f))
            drawRoundRect(deep, Offset(c.x - unit * .19f, c.y - unit * .02f), androidx.compose.ui.geometry.Size(unit * .38f, unit * .27f), androidx.compose.ui.geometry.CornerRadius(unit * .025f), style = Stroke(sw))
            drawRoundRect(gold, Offset(c.x - unit * .045f, c.y + unit * .08f), androidx.compose.ui.geometry.Size(unit * .09f, unit * .17f), androidx.compose.ui.geometry.CornerRadius(unit * .02f))
        } else if (isProfile) {
            drawCircle(rose.copy(alpha = .35f), unit * .13f, Offset(c.x, c.y - unit * .13f))
            drawCircle(deep, unit * .105f, Offset(c.x, c.y - unit * .13f), style = Stroke(sw))
            drawArc(plum, 180f, 180f, false, Offset(c.x - unit * .24f, c.y + unit * .015f),
                androidx.compose.ui.geometry.Size(unit * .48f, unit * .34f), style = Stroke(sw * 1.7f))
            drawArc(gold, 180f, 180f, false, Offset(c.x - unit * .17f, c.y + unit * .075f),
                androidx.compose.ui.geometry.Size(unit * .34f, unit * .24f), style = Stroke(sw * .75f))
        } else if (isSettings) {
            drawCircle(plum, unit * .21f, c, style = Stroke(sw * 1.5f))
            drawCircle(rose, unit * .12f, c)
            drawCircle(pale, unit * .065f, c)
            for (i in 0..7) {
                val a = Math.PI * i / 4.0
                val inner = Offset(c.x + kotlin.math.cos(a).toFloat() * unit * .23f, c.y + kotlin.math.sin(a).toFloat() * unit * .23f)
                val outer = Offset(c.x + kotlin.math.cos(a).toFloat() * unit * .29f, c.y + kotlin.math.sin(a).toFloat() * unit * .29f)
                drawLine(plum, inner, outer, sw * 1.25f, cap = StrokeCap.Round)
            }
        } else {
            drawCircle(plum, unit * .18f, c, style = Stroke(sw * 1.4f))
            drawCircle(gold, unit * .07f, c)
            drawCircle(rose, unit * .025f, Offset(c.x + unit * .24f, c.y - unit * .22f))
        }
    }
}

@Composable
internal fun Theme2TopBar(tab: Int, sound: Boolean, isAdmin: Boolean, notificationCount: Int = 0,
    onBack: () -> Unit, onHome: () -> Unit, onSound: () -> Unit,
    onSettings: () -> Unit, onMore: () -> Unit, onAdmin: () -> Unit, onProfile: () -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            if (tab == 0) Theme2RoundAction("효과음", onSound)
            else Theme2RoundAction("뒤로", onBack)
            if (tab == 0) Spacer(Modifier.weight(1f))
            else Text(Theme2Routes.title(tab), modifier = Modifier.weight(1f),
                color = Theme2Design.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center, maxLines = 1)
            if (isAdmin) Theme2RoundAction("관리자", onAdmin)
            if (tab == 0) {
                Theme2RoundAction("프로필", onProfile, R.drawable.theme2_nav_profile)
                Theme2RoundAction("설정", onSettings, R.drawable.theme2_nav_settings)
                Theme2RoundAction("메뉴", onMore, badge = notificationCount)
            } else {
                Theme2RoundAction("홈", onHome, R.drawable.theme2_nav_home)
                if (notificationCount > 0) Theme2RoundAction("메뉴", onMore, badge = notificationCount)
            }
        }
    }
}

@Composable
private fun Theme2Chevron(modifier: Modifier = Modifier, color: Color = Theme2Design.palette.primary) {
    Canvas(modifier) {
        val c = center
        val u = size.minDimension
        val sw = (u * .13f).coerceAtLeast(1.5f)
        drawLine(color, Offset(c.x - u * .16f, c.y - u * .30f), Offset(c.x + u * .14f, c.y), sw, cap = StrokeCap.Round)
        drawLine(color, Offset(c.x + u * .14f, c.y), Offset(c.x - u * .16f, c.y + u * .30f), sw, cap = StrokeCap.Round)
    }
}

@Composable
private fun Theme2ForwardArrow(modifier: Modifier = Modifier, color: Color = Theme2Design.orbitGold) {
    Canvas(modifier) {
        val c = center
        val u = size.minDimension
        val sw = (u * .10f).coerceAtLeast(1.4f)
        drawLine(color, Offset(c.x - u * .34f, c.y), Offset(c.x + u * .29f, c.y), sw, cap = StrokeCap.Round)
        drawLine(color, Offset(c.x + u * .04f, c.y - u * .27f), Offset(c.x + u * .32f, c.y), sw, cap = StrokeCap.Round)
        drawLine(color, Offset(c.x + u * .32f, c.y), Offset(c.x + u * .04f, c.y + u * .27f), sw, cap = StrokeCap.Round)
    }
}

@Composable
private fun Theme2CheckMark(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier) {
        val c = center
        val u = size.minDimension
        val sw = (u * .13f).coerceAtLeast(1.3f)
        val path = Path().apply {
            moveTo(c.x - u * .34f, c.y + u * .01f)
            lineTo(c.x - u * .09f, c.y + u * .25f)
            lineTo(c.x + u * .36f, c.y - u * .27f)
        }
        drawPath(path, color, style = Stroke(sw, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
    }
}

@Composable
private fun Theme2ActionGlyph(label: String, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = center
        val u = size.minDimension
        val color = Theme2Design.textPrimary
        val stroke = (u * 0.095f).coerceAtLeast(1.5f)
        when (label) {
            "뒤로" -> {
                drawLine(color, Offset(c.x + u * .22f, c.y - u * .34f), Offset(c.x - u * .16f, c.y), stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(c.x - u * .16f, c.y), Offset(c.x + u * .22f, c.y + u * .34f), stroke, cap = StrokeCap.Round)
            }
            "효과음" -> {
                val speaker = Path().apply {
                    moveTo(c.x - u * .38f, c.y - u * .13f)
                    lineTo(c.x - u * .18f, c.y - u * .13f)
                    lineTo(c.x + u * .04f, c.y - u * .32f)
                    lineTo(c.x + u * .04f, c.y + u * .32f)
                    lineTo(c.x - u * .18f, c.y + u * .13f)
                    lineTo(c.x - u * .38f, c.y + u * .13f)
                    close()
                }
                drawPath(speaker, color)
                drawArc(color, -48f, 96f, false, Offset(c.x - u * .02f, c.y - u * .27f), androidx.compose.ui.geometry.Size(u * .52f, u * .54f), style = Stroke(stroke * .72f, cap = StrokeCap.Round))
            }
            "관리자" -> {
                val crown = Path().apply {
                    moveTo(c.x - u * .36f, c.y - u * .18f)
                    lineTo(c.x - u * .16f, c.y + u * .02f)
                    lineTo(c.x, c.y - u * .31f)
                    lineTo(c.x + u * .16f, c.y + u * .02f)
                    lineTo(c.x + u * .36f, c.y - u * .18f)
                    lineTo(c.x + u * .29f, c.y + u * .25f)
                    lineTo(c.x - u * .29f, c.y + u * .25f)
                    close()
                }
                drawPath(crown, color)
                drawLine(Color(0xFFD4B47D), Offset(c.x - u * .28f, c.y + u * .34f), Offset(c.x + u * .28f, c.y + u * .34f), stroke * .7f, cap = StrokeCap.Round)
            }
            "메뉴" -> for (i in -1..1) drawCircle(color, u * .075f, Offset(c.x + i * u * .25f, c.y))
            else -> drawCircle(color, u * .12f, c)
        }
    }
}

@Composable
private fun Theme2RoundAction(label: String, action: () -> Unit, artwork: Int? = null, badge: Int = 0) {
    Box(Modifier.size(46.dp).clip(RoundedCornerShape(12.dp))
        .clickable(role=Role.Button,onClick=action)
        .semantics { contentDescription=label },contentAlignment=Alignment.Center) {
        if(artwork!=null)Theme2Art(artwork,Modifier.size(24.dp))
        else Theme2ActionGlyph(label,Modifier.size(22.dp))
        if(badge>0)Text(if(badge>99)"99+" else badge.toString(),
            modifier=Modifier.align(Alignment.TopEnd).background(Color(0xFFCE478E),CircleShape).padding(horizontal=4.dp,vertical=1.dp),
            color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold)
    }
}

@Composable
internal fun Theme2BottomBar(selectedTab: Int, selectedRoot: Int = Theme2Routes.bottomSelected(selectedTab), onSelect: (Int) -> Unit) {
    val tabs=Theme2Routes.bottomDestinations.map { tab ->
        when(tab) {
            Theme2Routes.RECORDS -> Triple(tab,"book","기록")
            5 -> Triple(tab,"notice","공지")
            Theme2Routes.MORE -> Triple(tab,"person","더보기")
            else -> Triple(tab,"home","홈")
        }
    }
    val active=when {
        selectedTab==5 -> 5
        selectedTab==14 || selectedTab==Theme2Routes.MORE -> Theme2Routes.MORE
        selectedRoot==Theme2Routes.RECORDS -> Theme2Routes.RECORDS
        else -> 0
    }
    Surface(color=Color(0xFFFFFBFF),shape=RoundedCornerShape(topStart=21.dp,topEnd=21.dp),
        shadowElevation=5.dp) {
        Row(Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=5.dp),
            horizontalArrangement=Arrangement.SpaceEvenly) {
            tabs.forEach { (tab,art,label) ->
                val selected=active==tab
                Column(Modifier.weight(1f).heightIn(min=56.dp).clip(RoundedCornerShape(15.dp))
                    .selectable(selected=selected,role=Role.Tab,onClick={onSelect(tab)}).padding(vertical=4.dp),
                    horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                    Box(Modifier.size(31.dp).then(if(selected) Modifier.background(Color(0xFFEAD9FF),CircleShape) else Modifier),
                        contentAlignment=Alignment.Center) { Theme2ShowcaseArt(art,Modifier.size(24.dp)) }
                    Text(label,color=if(selected)Color(0xFF763AD3) else Theme2Design.textPrimary,fontSize=11.sp,
                        fontWeight=if(selected)FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
internal fun Theme2BrandLockup(modifier: Modifier = Modifier, compact: Boolean = false) {
    if (compact) {
        Row(modifier, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Image(painter = painterResource(R.drawable.ic_nbti_lovematch), contentDescription = null,
                modifier = Modifier.size(44.dp))
            Text(Theme2Design.BRAND_NAME, modifier = Modifier.weight(1f),
                color = Theme2Design.violetDeep, fontSize = 19.sp, lineHeight = 25.sp,
                fontWeight = FontWeight.ExtraBold)
        }
    } else {
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(painter = painterResource(R.drawable.ic_nbti_lovematch), contentDescription = null,
                modifier = Modifier.size(74.dp))
            Text(Theme2Design.BRAND_NAME, color = Theme2Design.violetDeep,
                fontSize = 26.sp, lineHeight = 33.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun Theme2HomeScreen(
    onSelf: () -> Unit, onRomance: () -> Unit, onRecords: () -> Unit,
    onTraining: () -> Unit, onSettings: () -> Unit
) {
    data class HomeEntry(val title: String, val subtitle: String, val art: Int, val action: () -> Unit)
    val entries = listOf(
        HomeEntry("나를 알기", "나의 성향과 마음을 발견해요", R.drawable.theme2_nav_dna, onSelf),
        HomeEntry("로맨스 가든", "소중한 관계를 이해해요", R.drawable.theme2_nav_garden, onRomance),
        HomeEntry("기억의 보물창고", "나의 기록을 모아봐요", R.drawable.theme2_nav_book, onRecords),
        HomeEntry("러브트레이닝", "관계의 대화를 연습해요", R.drawable.theme2_nav_train, onTraining)
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Theme2BrandLockup(modifier = Modifier.fillMaxWidth(), compact = true)
                Text("마음과 관계를 잇다", color = Theme2Design.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 53.dp))
            }
            IconButton(onClick = onSettings, modifier = Modifier.size(42.dp)
                .background(Theme2Design.cardSurface, CircleShape).border(1.dp, Theme2Design.cardOutline, CircleShape)) {
                Theme2Art(R.drawable.theme2_nav_settings, Modifier.size(22.dp))
            }
        }
        Column(Modifier.fillMaxWidth().padding(top = 3.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("지금, 나를 알아보세요", color = Theme2Design.textPrimary, fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text("더 깊은 나, 더 행복한 관계", color = Theme2Design.textSecondary, fontSize = 13.sp,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        }
        Theme2ShowcaseArt("heart",Modifier.fillMaxWidth().height(140.dp),orbit=true)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            entries.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    pair.forEach { entry ->
                        Card(onClick = entry.action, modifier = Modifier.weight(1f).height(132.dp),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Theme2Design.cardSurface),
                            border = BorderStroke(1.dp, Theme2Design.cardOutline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                            Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center) {
                                Theme2Art(entry.art, Modifier.size(50.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(entry.title, color = Theme2Design.textPrimary, fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
                                Text(entry.subtitle, color = Theme2Design.textSecondary, fontSize = 12.sp, lineHeight = 16.sp,
                                    textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(5.dp))
    }
}

private data class DiscoveryEntry(
    val title: String,
    val subtitle: String,
    val index: Int,
    val action: () -> Unit
)

@Composable
internal fun Theme2SelfScreen(onCore: () -> Unit, onRelation: (RelationshipContext) -> Unit, onInner: () -> Unit,
    initialRelationshipSelection: Boolean = false) {
    var relationshipSelection by rememberSaveable(initialRelationshipSelection) { mutableStateOf(initialRelationshipSelection) }
    Theme2InterceptBack(relationshipSelection && !initialRelationshipSelection) { relationshipSelection=false }
    if(relationshipSelection) {
        Theme2RelationshipSelection(onRelation)
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=16.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Theme2Title("나를 알아가기","내 본질과 관계 속 모습을 알아보세요.")
        Theme2ShowcaseArt("heart",Modifier.fillMaxWidth().height(134.dp),orbit=true)
        val items=listOf(
            Triple("나의 본질 · CORE DNA","타고난 성향과 나만의 중심",onCore),
            Triple("관계별 성향 분석","사랑 · 우정 · 직장 · 가족",{ relationshipSelection=true }),
            Triple("마음 깊은 곳","심층 분석",onInner)
        )
        items.forEachIndexed { i,entry ->
            Card(onClick=entry.third,modifier=Modifier.fillMaxWidth().heightIn(min=92.dp),
                shape=RoundedCornerShape(19.dp),colors=CardDefaults.cardColors(containerColor=Theme2Design.cardSurface),
                border=BorderStroke(1.dp,Theme2Design.cardOutline),elevation=CardDefaults.cardElevation(defaultElevation=3.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Theme2ShowcaseArt(listOf("star","friends","flower")[i],Modifier.size(52.dp))
                    Column(Modifier.weight(1f)) {
                        Text(entry.first,fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=Theme2Design.textPrimary)
                        Text(entry.second,fontSize=13.sp,color=Theme2Design.textSecondary)
                    }
                    Theme2Chevron(Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun Theme2RelationshipSelection(onRelation: (RelationshipContext) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=14.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(15.dp)) {
        Theme2Title("관계별 성향 분석","관계에 따라 달라지는\n나의 모습을 알아보세요.")
        Box(Modifier.fillMaxWidth().height(292.dp),contentAlignment=Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                val w=size.width;val h=size.height
                drawCircle(Brush.radialGradient(listOf(Color(0x77D2ABFF),Color.Transparent),center,w*.48f),w*.48f)
                drawOval(Color(0xBAFFD693),Offset(w*.03f,h*.27f),androidx.compose.ui.geometry.Size(w*.94f,h*.43f),style=Stroke(2.dp.toPx()))
                drawOval(Color(0x88FFFFFF),Offset(w*.10f,h*.33f),androidx.compose.ui.geometry.Size(w*.80f,h*.35f),style=Stroke(1.dp.toPx()))
            }
            Theme2ShowcaseArt("heart",Modifier.size(110.dp),orbit=true)
            val entries=listOf(
                Triple(RelationshipContext.ROMANTIC,"사랑","heart"),
                Triple(RelationshipContext.FRIENDSHIP,"우정","friends"),
                Triple(RelationshipContext.WORKPLACE,"직장","work"),
                Triple(RelationshipContext.FAMILY,"가족","home")
            )
            Column(Modifier.fillMaxSize().padding(horizontal=14.dp,vertical=9.dp),verticalArrangement=Arrangement.SpaceBetween) {
                entries.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        pair.forEach { entry ->
                            Card(onClick={onRelation(entry.first)},modifier=Modifier.size(105.dp),
                                shape=CircleShape,colors=CardDefaults.cardColors(containerColor=Color(0xFFFFFBFF)),
                                border=BorderStroke(1.dp,Color(0xBBFFFFFF)),elevation=CardDefaults.cardElevation(defaultElevation=5.dp)) {
                                Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,
                                    verticalArrangement=Arrangement.Center) {
                                    Theme2ShowcaseArt(entry.third,Modifier.size(43.dp))
                                    Text(entry.second,fontSize=16.sp,fontWeight=FontWeight.ExtraBold,color=Theme2Design.textPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
        Theme2Panel {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Theme2ShowcaseArt("star",Modifier.size(32.dp))
                Text("다양한 관계 속에서\n나의 성향을 분석해 보세요.",fontSize=14.sp,lineHeight=21.sp,color=Theme2Design.textPrimary)
            }
        }
    }
}

@Composable
private fun Theme2DiscoveryCard(entry: DiscoveryEntry, featured: Boolean, quiet: Boolean = false) {
    val shape = RoundedCornerShape(if (featured) 25.dp else 22.dp)
    Card(
        onClick = entry.action,
        modifier = Modifier.fillMaxWidth().then(if (featured) Modifier.heightIn(min = 142.dp) else Modifier.heightIn(min = 154.dp)),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Theme2Design.cardSurface),
        border = BorderStroke(1.dp, if (quiet) Color(0xFFEAD9E9) else Theme2Design.cardOutline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(Modifier.fillMaxWidth().background(
            Brush.linearGradient(
                if (quiet) listOf(Color(0xFFFFF8FC), Color(0xFFF1E9FF))
                else listOf(Color(0xFFFFFCFF), Color(0xFFF2EAFF), Color(0xFFFFF1F7))
            )
        )) {
            if (featured) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Theme2DiscoveryArtwork(entry.index, 104.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("0${entry.index + 1}", color = Color(0xFFB69ACF), fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
                        Text(entry.title, color = Theme2Design.textPrimary, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(entry.subtitle, color = Theme2Design.textSecondary, fontSize = 11.sp,
                            lineHeight = 16.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("자세히 알아보기", color = Color(0xFF8059B5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Theme2ForwardArrow(Modifier.size(11.dp), Color(0xFF8059B5))
                        }
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Theme2DiscoveryArtwork(entry.index, 88.dp)
                    Text(entry.title, color = Theme2Design.textPrimary, fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, maxLines = 2)
                    Text(entry.subtitle, color = Color(0xFF8B789D), fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 2)
                }
            }
            Box(Modifier.align(Alignment.TopEnd).padding(12.dp).size(5.dp)
                .background(Color(0xFFD8B9E8), CircleShape))
        }
    }
}

@Composable
private fun Theme2DiscoveryArtwork(index: Int, size: androidx.compose.ui.unit.Dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w / 2f, h / 2f)
        val unit = w / 100f
        val violet = Color(0xFF9670C5)
        val deep = Color(0xFF7652A9)
        val pink = Color(0xFFDFA8C7)
        val gold = Color(0xFFD9BC88)
        drawCircle(Color(0x24B99AE0), radius = w * .47f, center = c)
        drawCircle(Color(0x66FFFFFF), radius = w * .39f, center = c,
            style = Stroke(width = 1.2f * unit))
        drawCircle(gold.copy(alpha = .75f), radius = w * .34f, center = c,
            style = Stroke(width = .8f * unit))
        when (index) {
            0 -> {
                val left = Path().apply {
                    moveTo(w * .34f, h * .17f)
                    cubicTo(w * .08f, h * .34f, w * .66f, h * .64f, w * .34f, h * .83f)
                }
                val right = Path().apply {
                    moveTo(w * .66f, h * .17f)
                    cubicTo(w * .92f, h * .34f, w * .34f, h * .64f, w * .66f, h * .83f)
                }
                drawPath(left, deep, style = Stroke(2.5f * unit))
                drawPath(right, pink, style = Stroke(2.5f * unit))
                for (i in 0..4) {
                    val y = h * (.25f + i * .125f)
                    val x1 = if (i % 2 == 0) w * .39f else w * .47f
                    val x2 = w - x1
                    drawLine(gold, Offset(x1, y), Offset(x2, y), 1.5f * unit)
                }
            }
            1 -> {
                val heart = Path().apply {
                    moveTo(c.x, h * .76f)
                    cubicTo(w * .05f, h * .49f, w * .20f, h * .16f, c.x, h * .36f)
                    cubicTo(w * .80f, h * .16f, w * .95f, h * .49f, c.x, h * .76f)
                }
                drawPath(heart, deep, style = Stroke(3f * unit))
                drawPath(heart, pink.copy(alpha = .45f), style = Stroke(7f * unit))
                drawCircle(gold, radius = 2.4f * unit, center = Offset(w * .72f, h * .31f))
            }
            2 -> {
                drawLine(gold, Offset(w * .29f, h * .36f), Offset(w * .70f, h * .36f), 1.5f * unit)
                drawLine(gold, Offset(w * .29f, h * .36f), Offset(w * .50f, h * .70f), 1.5f * unit)
                drawLine(gold, Offset(w * .70f, h * .36f), Offset(w * .50f, h * .70f), 1.5f * unit)
                drawCircle(violet, w * .105f, Offset(w * .29f, h * .36f))
                drawCircle(pink, w * .105f, Offset(w * .70f, h * .36f))
                drawCircle(deep, w * .13f, Offset(w * .50f, h * .70f))
                drawCircle(Color.White, w * .035f, Offset(w * .29f, h * .36f))
                drawCircle(Color.White, w * .035f, Offset(w * .70f, h * .36f))
                drawCircle(Color.White, w * .04f, Offset(w * .50f, h * .70f))
            }
            3 -> {
                val diamond = Path().apply {
                    moveTo(c.x, h * .19f); lineTo(w * .79f, c.y)
                    lineTo(c.x, h * .81f); lineTo(w * .21f, c.y); close()
                }
                drawPath(diamond, violet, style = Stroke(2f * unit))
                for (i in 0..2) {
                    val x = w * (.38f + i * .12f)
                    val top = h * (.57f - i * .11f)
                    drawLine(pink, Offset(x, h * .65f), Offset(x, top), 3.2f * unit)
                }
                drawCircle(gold, 2.5f * unit, Offset(w * .73f, h * .28f))
            }
            4 -> {
                drawCircle(violet, w * .15f, Offset(w * .35f, h * .39f), style = Stroke(2.2f * unit))
                drawCircle(pink, w * .15f, Offset(w * .65f, h * .39f), style = Stroke(2.2f * unit))
                drawCircle(deep, w * .20f, Offset(w * .50f, h * .63f), style = Stroke(2.4f * unit))
                drawArc(gold, 205f, 130f, false, Offset(w * .24f, h * .35f),
                    androidx.compose.ui.geometry.Size(w * .52f, h * .46f), style = Stroke(1.5f * unit))
            }
            else -> {
                for (i in 0..2) {
                    drawArc(if (i == 1) pink else violet, 205f + i * 9f, 230f - i * 18f,
                        false, Offset(w * (.24f + i * .09f), h * (.24f + i * .09f)),
                        androidx.compose.ui.geometry.Size(w * (.52f - i * .18f), h * (.52f - i * .18f)),
                        style = Stroke(2.2f * unit))
                }
                drawCircle(gold, w * .045f, c)
                drawCircle(Color.White, w * .018f, c)
            }
        }
    }
}

@Composable
internal fun Theme2Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Theme2Design.cardSurface, contentColor = Theme2Design.textPrimary),
        border = BorderStroke(1.dp, Theme2Design.cardOutline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

private data class Theme2FeatureTile(val title: String, val description: String, val art: Int, val action: () -> Unit)

@Composable
private fun Theme2SectionGrid(subtitle: String, entries: List<Theme2FeatureTile>) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier.fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF493761), Color(0xFF80649D), Color(0xFFB88EAE))
                    ),
                    RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 19.dp, vertical = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Box(
                    Modifier.size(66.dp)
                        .background(Color.White.copy(alpha = 0.13f), CircleShape)
                        .border(1.dp, Color(0x66F7E7FF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(52.dp)) {
                        val c = center
                        val r = size.minDimension * .31f
                        drawCircle(Color(0xFFFFE6BD), r, c, style = Stroke(1.8.dp.toPx()))
                        drawCircle(Color(0xFFDCC7F2), r * .68f, c, style = Stroke(1.4.dp.toPx()))
                        drawLine(Color(0xFFFFE6BD), Offset(c.x-r*.55f,c.y), Offset(c.x+r*.55f,c.y), 1.5.dp.toPx(), cap=StrokeCap.Round)
                        drawLine(Color(0xFFFFE6BD), Offset(c.x,c.y-r*.55f), Offset(c.x,c.y+r*.55f), 1.5.dp.toPx(), cap=StrokeCap.Round)
                        drawCircle(Color.White, r*.13f, c)
                        drawCircle(Color(0xFFFFE6BD), r*.09f, Offset(c.x+r*1.18f,c.y-r*1.05f))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("✦ 나만의 이야기를 둘러봐요 ✦", color = Color(0xFFFFE7C4),
                        fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .35.sp)
                    Text(subtitle, color = Color.White, fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold, lineHeight = 25.sp)
                    Text("원하는 이야기를 선택해 천천히 둘러보세요.",
                        color = Color(0xFFF1E8F5), fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
            Box(Modifier.align(Alignment.TopEnd).padding(top = 1.dp).size(5.dp)
                .background(Color(0xFFFFE7C4), CircleShape))
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("둘러보기", color = Theme2Design.palette.secondaryInk,
                fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .4.sp)
            Spacer(Modifier.weight(1f))
            Text("${entries.size.toString().padStart(2, '0')}가지 이야기",
                color = Theme2Design.palette.muted, fontSize = 10.sp,
                fontWeight = FontWeight.Bold)
        }
        entries.forEachIndexed { index, entry ->
            Card(
                onClick = entry.action,
                modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp),
                shape = RoundedCornerShape(23.dp),
                colors = CardDefaults.cardColors(containerColor = Theme2Design.cardSurface),
                border = BorderStroke(1.dp, Theme2Design.cardOutline),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    Modifier.fillMaxWidth().background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFFCFF), Color(0xFFF5EEFB), Color(0xFFFFF5F9))
                        )
                    )
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        Box(
                            Modifier.size(82.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color.White, Color(0xFFEDE2F7), Color(0xFFF8E7F0))
                                    ),
                                    RoundedCornerShape(21.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Theme2VectorBadge(entry.art, 68.dp)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("0${index + 1}  ·  마음 탐색",
                                color = Color(0xFFA48ABF), fontSize = 10.sp,
                                fontWeight = FontWeight.Bold)
                            Text(entry.title, color = Theme2Design.textPrimary,
                                fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text(entry.description, color = Theme2Design.textSecondary,
                                fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        Box(
                            Modifier.size(27.dp)
                                .background(Color(0xFFEDE3F5), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Theme2Chevron(Modifier.size(18.dp))
                        }
                    }
                    Box(Modifier.align(Alignment.TopEnd).padding(10.dp).size(4.dp)
                        .background(Color(0xFFD9C3E9), CircleShape))
                }
            }
        }
        Text("나에게 맞는 메뉴에서 새로운 발견을 시작해 보세요.",
            Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 5.dp),
            color = Theme2Design.textSecondary, fontSize = 11.sp,
            textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun Theme2RomanceLanding(onPair: () -> Unit, onFriends: () -> Unit, onExplore: (() -> Unit)?,
    onGuess: () -> Unit, onRelation: () -> Unit) {
    val items=buildList<Triple<String,String,()->Unit>> {
        add(Triple("궁합의 별자리","star",onPair))
        add(Triple("친구","friends",onFriends))
        if(onExplore!=null)add(Triple("인연 탐색","heart",onExplore))
        add(Triple("상대 성향","search",onGuess))
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=16.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.height(6.dp))
        Text("로맨스 가든",fontSize=28.sp,fontWeight=FontWeight.ExtraBold,color=Theme2Design.violetDeep,textAlign=TextAlign.Center)
        Text("사랑이 더 특별해지는 공간\n다양한 콘텐츠를 만나보세요.",fontSize=15.sp,lineHeight=22.sp,color=Theme2Design.textPrimary,textAlign=TextAlign.Center)
        Spacer(Modifier.height(5.dp))
        items.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                pair.forEach { entry ->
                    Theme2ShowcaseTile(entry.first,entry.second,entry.third,Modifier.weight(1f))
                }
            }
        }
        Theme2ShowcaseTile("관계별 성향","flower",onRelation,Modifier.fillMaxWidth())
    }
}

@Composable
private fun Theme2ShowcaseTile(label:String,art:String,onClick:()->Unit,modifier:Modifier=Modifier) {
    Card(onClick=onClick,modifier=modifier.height(99.dp),shape=RoundedCornerShape(19.dp),
        colors=CardDefaults.cardColors(containerColor=Color(0xFFFFFBFF)),
        border=BorderStroke(1.dp,Color(0xBBFFFFFF)),elevation=CardDefaults.cardElevation(defaultElevation=4.dp)) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFFCFF),Color(0xFFFFF2F8)))).padding(8.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Theme2ShowcaseArt(art,Modifier.size(44.dp))
            Spacer(Modifier.height(5.dp))
            Text(label,color=Theme2Design.textPrimary,fontSize=15.sp,fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
        }
    }
}

@Composable
internal fun Theme2RecordsLanding(onReports: () -> Unit, onTitles: () -> Unit, onAppearance: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Theme2Title("기억의 보물창고", "나를 이해한 기록과 성장의 결실")
        Card(
            onClick = onReports,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCFF)),
            border = BorderStroke(1.dp, Color(0xFFDCC9EC)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFF0E6FA), Color(0xFFFFF8FC), Color(0xFFFFF0F5))
                    )
                )
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Box(
                        Modifier.size(112.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color.White, Color(0xFFE7D9F5), Color(0xFFF7E4EF))
                                ),
                                RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Theme2VectorBadge(R.drawable.theme2_scene_archive, 98.dp)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("검사와 발견", color = Theme2Design.palette.secondaryInk,
                            fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("나의 리포트", color = Theme2Design.textPrimary,
                            fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                        Text("저장된 검사 결과와\n나를 이해한 기록을 다시 살펴보세요.",
                            color = Theme2Design.textSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("기록 열어보기", color = Theme2Design.palette.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Theme2ForwardArrow(Modifier.size(11.dp), Theme2Design.palette.primary)
                        }
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                onClick = onTitles,
                modifier = Modifier.weight(1f).heightIn(min = 176.dp),
                shape = RoundedCornerShape(23.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFAFD)),
                border = BorderStroke(1.dp, Color(0xFFE8D5E8)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 13.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text("성장", color = Theme2Design.palette.secondaryInk,
                        fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = .7.sp)
                    Box(
                        Modifier.size(86.dp)
                            .background(
                                Brush.radialGradient(listOf(Color.White, Color(0xFFF1E2F5), Color(0xFFFFEAF1))),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Theme2VectorBadge(R.drawable.theme2_scene_growth, 76.dp)
                    }
                    Text("나의 칭호", color = Theme2Design.textPrimary,
                        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("성장으로 얻은\n나만의 이름", color = Theme2Design.textSecondary,
                        fontSize = 12.sp, lineHeight = 17.sp, textAlign = TextAlign.Center)
                }
            }
            Card(
                onClick = onAppearance,
                modifier = Modifier.weight(1f).heightIn(min = 176.dp),
                shape = RoundedCornerShape(23.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFAFD)),
                border = BorderStroke(1.dp, Color(0xFFE8D5E8)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 13.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text("꾸미기", color = Theme2Design.palette.secondaryInk,
                        fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = .45.sp)
                    Box(
                        Modifier.size(86.dp)
                            .background(
                                Brush.radialGradient(listOf(Color.White, Color(0xFFE9E2F6), Color(0xFFFFEAF1))),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Theme2VectorBadge(R.drawable.theme2_scene_diary, 76.dp)
                    }
                    Text("나의 꾸미기", color = Theme2Design.textPrimary,
                        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("보유한 장식으로\n공간을 표현하기", color = Theme2Design.textSecondary,
                        fontSize = 12.sp, lineHeight = 17.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun Theme2TrainingRealmArtwork(kind: Int, modifier: Modifier = Modifier) {
    val accent = when (kind) {
        0 -> Color(0xFF9B83D8)
        1 -> Color(0xFFD78DB5)
        2 -> Color(0xFFC0A06B)
        else -> Color(0xFF8E9BCB)
    }
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * 0.27f
        drawCircle(Color.White.copy(alpha = 0.68f), radius = r * 1.72f)
        drawCircle(accent.copy(alpha = 0.18f), radius = r * 1.38f, style = Stroke(1.4.dp.toPx()))
        when (kind) {
            0 -> {
                drawCircle(accent, radius = r * 0.48f, center = Offset(c.x-r*0.55f,c.y-r*0.12f), style = Stroke(2.5.dp.toPx()))
                drawCircle(Color(0xFFD9B6E9), radius = r * 0.48f, center = Offset(c.x+r*0.55f,c.y+r*0.12f), style = Stroke(2.5.dp.toPx()))
                drawLine(Color(0xFFFFD99C), Offset(c.x-r*0.25f,c.y), Offset(c.x+r*0.25f,c.y), 2.dp.toPx(), cap=StrokeCap.Round)
            }
            1 -> {
                val heart = Path().apply {
                    moveTo(c.x, c.y+r*0.82f)
                    cubicTo(c.x-r*1.35f,c.y+r*0.05f,c.x-r*0.9f,c.y-r*0.95f,c.x,c.y-r*0.25f)
                    cubicTo(c.x+r*0.9f,c.y-r*0.95f,c.x+r*1.35f,c.y+r*0.05f,c.x,c.y+r*0.82f)
                    close()
                }
                drawPath(heart, accent.copy(alpha=0.22f))
                drawPath(heart, accent, style=Stroke(2.dp.toPx()))
                drawCircle(Color(0xFFFFD99C), radius=r*0.12f, center=Offset(c.x,c.y+r*0.08f))
            }
            2 -> {
                val widths = listOf(0.55f,0.8f,1.05f)
                widths.forEachIndexed { i,w ->
                    val h=r*(0.7f+i*0.42f)
                    drawRoundRect(accent.copy(alpha=0.2f+i*0.12f),
                        Offset(c.x-r*1.05f+i*r*0.72f,c.y+h*0.45f),
                        androidx.compose.ui.geometry.Size(r*w,h), cornerRadius=androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()))
                }
                drawLine(Color(0xFFFFD99C),Offset(c.x-r*1.15f,c.y+r*0.95f),Offset(c.x+r*1.2f,c.y+r*0.95f),2.dp.toPx(),cap=StrokeCap.Round)
            }
            else -> {
                drawLine(accent,Offset(c.x,c.y-r*0.95f),Offset(c.x,c.y+r*0.9f),3.dp.toPx(),cap=StrokeCap.Round)
                drawLine(accent,Offset(c.x,c.y-r*0.12f),Offset(c.x-r*0.9f,c.y-r*0.72f),2.dp.toPx(),cap=StrokeCap.Round)
                drawLine(accent,Offset(c.x,c.y-r*0.12f),Offset(c.x+r*0.9f,c.y-r*0.72f),2.dp.toPx(),cap=StrokeCap.Round)
                listOf(Offset(c.x-r*0.9f,c.y-r*0.72f),Offset(c.x+r*0.9f,c.y-r*0.72f),Offset(c.x,c.y-r*1.02f))
                    .forEach { drawCircle(Color(0xFFE9DDF5),radius=r*0.42f,center=it); drawCircle(accent.copy(alpha=0.75f),radius=r*0.42f,center=it,style=Stroke(1.5.dp.toPx())) }
            }
        }
        drawCircle(Color(0xFFFFD99C),radius=r*0.075f,center=Offset(c.x+r*1.28f,c.y-r*1.1f))
    }
}

@Composable
internal fun Theme2TrainingLanding(onOpen: (Int) -> Unit) {
    val entries = listOf(
        Triple("우정 대화", "친구의 마음을 이해하는 연습", Theme2Routes.TALK),
        Triple("연인 대화", "감정을 따뜻하고 솔직하게 표현하기", Theme2Routes.QUESTION),
        Triple("직장 대화", "존중하며 함께 문제를 해결하기", Theme2Routes.STORY),
        Triple("가족 대화", "가족의 마음을 살피며 소통하기", Theme2Routes.GROWTH)
    )
    val artwork = listOf(R.drawable.theme2_friend, R.drawable.theme2_love, R.drawable.theme2_work, R.drawable.theme2_family)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Theme2Title("마음을 잇는 대화 연습", "연습할 관계를 선택해 보세요.")
        entries.forEachIndexed { index, entry ->
            Card(onClick = { onOpen(entry.third) }, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Theme2Design.cardSurface),
                border = BorderStroke(1.dp, Theme2Design.cardOutline),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    Theme2Art(artwork[index], Modifier.size(72.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(entry.first, color = Theme2Design.textPrimary, fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold)
                        Text(entry.second, color = Theme2Design.textSecondary, fontSize = 13.sp,
                            lineHeight = 19.sp)
                    }
                    Theme2Chevron(Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun Theme2PairLandingArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * 0.31f
        drawCircle(Color(0xFFFFFAFF).copy(alpha=0.92f), radius=r*1.65f)
        drawCircle(Color(0xFFDCC9F1).copy(alpha=0.8f),radius=r*1.42f,style=Stroke(1.dp.toPx()))
        drawCircle(Color(0xFFE9C9DF).copy(alpha=0.8f),radius=r*1.08f,style=Stroke(1.dp.toPx()))
        val left=Offset(c.x-r*0.82f,c.y-r*0.12f)
        val right=Offset(c.x+r*0.82f,c.y-r*0.12f)
        val link=Path().apply {
            moveTo(left.x,left.y)
            cubicTo(c.x-r*0.48f,c.y+r*1.02f,c.x+r*0.48f,c.y+r*1.02f,right.x,right.y)
        }
        drawPath(link,Color(0xFFD8B8E9),style=Stroke(2.2.dp.toPx(),cap=StrokeCap.Round))
        drawCircle(Color(0xFF9B83D8),radius=r*0.38f,center=left)
        drawCircle(Color(0xFFD98EBD),radius=r*0.38f,center=right)
        drawCircle(Color.White,radius=r*0.23f,center=left)
        drawCircle(Color.White,radius=r*0.23f,center=right)
        drawCircle(Color(0xFFFFD99C),radius=r*0.15f,center=Offset(c.x,c.y+r*0.55f))
        drawCircle(Color(0xFFFFD99C),radius=r*0.07f,center=Offset(c.x+r*1.3f,c.y-r*0.95f))
        drawCircle(Color(0xFFDCC9F1),radius=r*0.06f,center=Offset(c.x-r*1.25f,c.y+r*0.72f))
    }
}

@Composable
internal fun Theme2PairScreen(onPair: () -> Unit, onSelf: () -> Unit, onFriends: () -> Unit, onExplore: (() -> Unit)?, checking: Boolean = false) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=16.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Text("두 사람의 마음은\n어떻게 이어질까요?",color=Theme2Design.violetDeep,fontSize=24.sp,lineHeight=31.sp,
            fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
        Text("두 사람의 성향을 비교하여\n궁합을 분석해 드려요.",fontSize=15.sp,lineHeight=21.sp,color=Theme2Design.textPrimary,textAlign=TextAlign.Center)
        Row(Modifier.fillMaxWidth().padding(top=8.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            listOf("나" to false,"친구" to true).forEachIndexed { i,(label,pink) ->
                if(i==1) Theme2ShowcaseArt("heart",Modifier.size(34.dp),rose=true)
                Card(modifier=Modifier.weight(1f).height(140.dp),shape=RoundedCornerShape(20.dp),
                    colors=CardDefaults.cardColors(containerColor=Color(0xFFFFFBFF)),
                    border=BorderStroke(1.dp,Color(0xBBFFFFFF)),elevation=CardDefaults.cardElevation(defaultElevation=4.dp)) {
                    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                        Box(Modifier.size(84.dp).background(Brush.radialGradient(
                            if(pink)listOf(Color(0xFFFFE2F0),Color(0xFFF6AED3)) else listOf(Color(0xFFEDE0FF),Color(0xFFBE9BFA))),CircleShape),
                            contentAlignment=Alignment.Center) { Theme2ShowcaseArt("person",Modifier.size(69.dp),rose=pink) }
                        Text(label,fontSize=18.sp,fontWeight=FontWeight.ExtraBold,color=Theme2Design.textPrimary)
                    }
                }
            }
        }
        Theme2GoldButton(if(checking)"친구 확인 중…" else "친구와 궁합 분석  ›",onPair,Modifier.fillMaxWidth(),enabled=!checking)
        Theme2OutlineButton("친구 연결 및 요청 확인",onFriends,Modifier.fillMaxWidth())
        Theme2OutlineButton("나의 검사부터 시작하기",onSelf,Modifier.fillMaxWidth())
        if(onExplore!=null)TextButton(onClick=onExplore){Text("인연 탐색")}
    }
}

@Composable
private fun Theme2PointsEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c=center
        val r=size.minDimension*0.31f
        drawCircle(Color(0xFFFFF9FF),radius=r*1.55f)
        drawCircle(Color(0xFFDCC9F1),radius=r*1.3f,style=Stroke(1.5.dp.toPx()))
        drawCircle(Color(0xFFE8D3A9),radius=r*0.98f,style=Stroke(2.dp.toPx()))
        drawCircle(Color(0xFFFFE7B8),radius=r*0.72f)
        drawCircle(Color(0xFFD6B477),radius=r*0.72f,style=Stroke(1.dp.toPx()))
        drawCircle(Color(0xFF9B83D8),radius=r*0.34f)
        drawCircle(Color.White,radius=r*0.13f,center=Offset(c.x-r*0.08f,c.y-r*0.1f))
        drawCircle(Color(0xFFFFD99C),radius=r*0.075f,center=Offset(c.x+r*1.2f,c.y-r*1.05f))
    }
}

@Composable
internal fun Theme2PointsScreen(connection: SupabaseConnection, showPremium: Boolean, onAttendance: () -> Unit, onPremium: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal=16.dp,vertical=14.dp),
        verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Theme2Panel {
            Box(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFF1E8FA), Color(0xFFFFFAFC), Color(0xFFFFF0F5))
                        ),
                        RoundedCornerShape(22.dp)
                    )
                    .border(1.dp, Color(0x77DCC9EA), RoundedCornerShape(22.dp))
                    .padding(horizontal = 12.dp, vertical = 13.dp)
            ) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(13.dp)) {
                    Box(
                        Modifier.size(96.dp)
                            .background(
                                Brush.radialGradient(listOf(Color.White, Color(0xFFECE0F8), Color(0xFFFFEAF2))),
                                CircleShape
                            )
                            .border(1.dp, Color(0x88D8C5E9), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Theme2PointsEmblem(Modifier.size(88.dp)) }
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text("나의 포인트와 보상",color=Theme2Design.palette.secondaryInk,
                            fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.1.sp)
                        Text("나의 포인트",color=Theme2Design.textPrimary,
                            fontSize=22.sp,fontWeight=FontWeight.ExtraBold)
                        Text("활동으로 쌓은 포인트와 혜택을 확인해 보세요.",
                            color=Theme2Design.textSecondary,fontSize=11.sp,lineHeight=17.sp)
                    }
                    Box(Modifier.align(Alignment.Top).size(5.dp)
                        .background(Theme2Design.orbitGold, CircleShape))
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f).height(1.dp).background(
                    Brush.horizontalGradient(listOf(Color.Transparent,Theme2Design.orbitGold))))
                Text("모은 보상",color=Theme2Design.palette.secondaryInk,
                    fontSize=10.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=.7.sp)
                Box(Modifier.weight(1f).height(1.dp).background(
                    Brush.horizontalGradient(listOf(Theme2Design.orbitGold,Color.Transparent))))
            }
            Text("나의 포인트 보관함",color=Theme2Design.palette.secondaryInk,
                fontSize=10.sp,fontWeight=FontWeight.Black)
            PointWalletCard(connection)
        }
        Theme2Panel {
            Text("포인트 혜택",color=Theme2Design.textPrimary,fontSize=18.sp,
                fontWeight=FontWeight.ExtraBold)
            Text("매일의 참여와 활동을 포인트로 이어 보세요.",
                color=Theme2Design.textSecondary,fontSize=12.sp,lineHeight=18.sp)
            Theme2GoldButton("오늘 출석 보상",onAttendance,Modifier.fillMaxWidth())
            if(showPremium) OutlinedButton(onClick=onPremium,modifier=Modifier.fillMaxWidth(),
                colors=ButtonDefaults.outlinedButtonColors(containerColor=Theme2Design.palette.surface,
                    contentColor=Theme2Design.palette.primary),
                border=BorderStroke(1.dp,Theme2Design.cardOutline)) {
                Text("프리미엄 서비스")
            }
            Text("보유 포인트는 기존 앱의 포인트 지갑과 연동됩니다.",
                color=Theme2Design.textSecondary,fontSize=11.sp,lineHeight=17.sp)
        }
    }
}

@Composable
internal fun Theme2InnerScreen(connection: SupabaseConnection) {
    var relationship by remember { mutableStateOf(RelationshipContext.ROMANTIC) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Theme2Panel {
            Box(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFF0E7FA), Color(0xFFFFF9FC), Color(0xFFFCEEF4))
                        ),
                        RoundedCornerShape(21.dp)
                    )
                    .border(1.dp, Color(0x77D8C5E9), RoundedCornerShape(21.dp))
                    .padding(horizontal = 13.dp, vertical = 14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Box(
                        Modifier.size(96.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color.White, Color(0xFFE9DDF8), Color(0xFFF8E3EF))
                                ),
                                RoundedCornerShape(27.dp)
                            )
                            .border(1.dp, Color(0x99D8C5E9), RoundedCornerShape(27.dp)),
                        contentAlignment = Alignment.Center
                    ) { Theme2VectorBadge(R.drawable.theme2_inner, 84.dp) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("마음 깊이 살펴보기", color = Theme2Design.palette.secondaryInk,
                            fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("마음 깊은 곳의 나", color = Theme2Design.textPrimary,
                            fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 26.sp)
                        Text("관계 속 감정과 숨은 마음의 패턴을 살펴봐요.",
                            color = Theme2Design.textSecondary, fontSize = 11.sp, lineHeight = 17.sp)
                    }
                }
                Box(Modifier.align(Alignment.TopEnd).padding(3.dp).size(5.dp)
                    .background(Theme2Design.orbitGold, CircleShape))
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(Modifier.weight(1f).height(1.dp).background(
                    Brush.horizontalGradient(listOf(Color.Transparent, Theme2Design.orbitGold))))
                Text("내면을 이해하는 시간", color = Theme2Design.palette.secondaryInk,
                    fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                Box(Modifier.weight(1f).height(1.dp).background(
                    Brush.horizontalGradient(listOf(Theme2Design.orbitGold, Color.Transparent))))
            }
        }
        Theme2Panel {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("어떤 관계 속의 나를 살펴볼까요?", color = Theme2Design.palette.ink,
                    fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text("선택한 관계의 경험을 기준으로 내면 탐색 질문과 보조지표를 구성합니다.",
                    color = Theme2Design.palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
            RelationshipContext.values().toList().chunked(2).forEachIndexed { rowIndex, group ->
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    group.forEach { item ->
                        val selected = relationship == item
                        Card(
                            modifier = Modifier.weight(1f).clickable { relationship = item },
                            shape = RoundedCornerShape(19.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) Color(0xFFF0E6F8) else Color(0xFFFFFCFF)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                if (selected) 1.7.dp else 1.dp,
                                if (selected) Theme2Design.palette.primary else Color(0xFFE9DFEF)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 0.dp)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 11.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box {
                                    Theme2RelationshipSeal(item.ordinal, Modifier.size(44.dp))
                                    if (selected) {
                                        Box(
                                            Modifier.align(Alignment.BottomEnd).size(15.dp)
                                                .background(Theme2Design.palette.primary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Theme2CheckMark(Modifier.size(12.dp))
                                        }
                                    }
                                }
                                Text(item.label, color = Theme2Design.palette.ink,
                                    fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                Text(if (selected) "현재 탐색 중" else "관계 선택",
                                    color = if (selected) Theme2Design.palette.primary else Theme2Design.palette.muted,
                                    fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    if (group.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        key(relationship) {
            InnerMindPanel(connection = connection, accessToken = connection.accessToken, relationshipContext = relationship)
        }
    }
}

internal data class Theme2MenuItem(val symbol: String, val label: String, val description: String, val action: () -> Unit)

/** Consistent illustrated identity for utility/settings destinations. */
private fun theme2MenuArtwork(label: String, description: String = ""): Int {
    val key = "$label $description"
    return when {
        listOf("친구", "요청", "인연").any { key.contains(it) } -> R.drawable.theme2_scene_friends
        listOf("쪽지", "공지", "문의", "고객", "메시지").any { key.contains(it) } -> R.drawable.theme2_scene_chat
        listOf("포인트", "출석", "프리미엄", "보상", "성장").any { key.contains(it) } -> R.drawable.theme2_scene_growth
        listOf("리포트", "기록", "칭호", "꾸미기", "분석").any { key.contains(it) } -> R.drawable.theme2_scene_archive
        listOf("프로필", "계정").any { key.contains(it) } -> R.drawable.theme2_nav_profile
        listOf("설정", "효과음").any { key.contains(it) } -> R.drawable.theme2_nav_settings
        else -> R.drawable.theme2_inner
    }
}

@Composable
private fun Theme2MenuSeal(index: Int, modifier: Modifier = Modifier) {
    val palettes = listOf(
        listOf(Color(0xFFDCCCF6),Color(0xFFFFE4EF),Color(0xFFB99BD9)),
        listOf(Color(0xFFFFE8C8),Color(0xFFF5D5E7),Color(0xFFC69A70)),
        listOf(Color(0xFFD7E8F0),Color(0xFFE9DDF8),Color(0xFF8EAFC5)),
        listOf(Color(0xFFEADBF5),Color(0xFFFFE8D8),Color(0xFFB79ACD))
    )
    val colors=palettes[index%palettes.size]
    Canvas(modifier) {
        val c=center
        val r=size.minDimension*0.34f
        drawCircle(colors[0],radius=r*1.45f)
        drawCircle(colors[2],radius=r*1.13f,style=Stroke(1.5.dp.toPx()))
        drawCircle(colors[1],radius=r*0.82f)
        drawCircle(colors[2],radius=r*0.48f,style=Stroke(2.dp.toPx()))
        val angle=index*0.62f
        val p=Offset(c.x+cos(angle)*r*0.9f,c.y+sin(angle)*r*0.9f)
        drawCircle(Color.White,radius=r*0.16f,center=p)
        drawCircle(colors[2],radius=r*0.12f,center=Offset(c.x-r*0.72f,c.y-r*0.78f))
        drawCircle(Color.White,radius=r*0.08f,center=Offset(c.x+r*0.76f,c.y+r*0.65f))
    }
}

@Composable
internal fun Theme2MoreScreen(items: List<Theme2MenuItem>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal=16.dp,vertical=14.dp),
        verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Box(
            Modifier.fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(Color(0xFF49375F),Color(0xFF80649B),Color(0xFFB78DAE))),
                    RoundedCornerShape(26.dp)
                )
                .padding(horizontal=17.dp,vertical=17.dp)
        ) {
            Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(13.dp)) {
                    Box(Modifier.size(82.dp).background(Color.White.copy(alpha=.13f),RoundedCornerShape(24.dp)),
                        contentAlignment=Alignment.Center) {
                        Theme2MenuSeal(0,Modifier.size(74.dp))
                    }
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text("더 많은 기능",color=Theme2Design.palette.secondaryInk,
                            fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.4.sp)
                        Text("전체 메뉴",color=Color.White,fontSize=23.sp,
                            fontWeight=FontWeight.ExtraBold)
                        Text("필요한 기능을 찾아 나만의 공간을 관리해 보세요.",
                            color=Color(0xFFF3EAF7),fontSize=11.sp,lineHeight=17.sp)
                    }
                }
                Row(verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    repeat(3) { index ->
                        Box(Modifier.weight(1f).height(3.dp).clip(CircleShape)
                            .background(if(index==1) Color(0xFFE9C99B) else Color.White.copy(alpha=.38f)))
                    }
                }
                Text("${items.size}개의 메뉴를 한곳에서 살펴볼 수 있어요.",
                    color=Color(0xFFF5EAF6),fontSize=10.sp,fontWeight=FontWeight.Medium)
            }
        }
        Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    Text("전체 메뉴 살펴보기",color=Theme2Design.palette.secondaryInk,
                        fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.3.sp)
                    Text("기능 둘러보기",color=Theme2Design.textPrimary,
                        fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                }
                Text("✦ 전체 메뉴 둘러보기 ✦",color=Color(0xFFB29ACB),fontSize=11.sp,
                    fontWeight=FontWeight.Black,letterSpacing=1.2.sp)
            }
            items.forEachIndexed { index,item ->
                Card(
                    onClick = item.action,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCFF)),
                    border = BorderStroke(1.dp, Theme2Design.cardOutline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        Modifier.fillMaxWidth().background(
                            Brush.linearGradient(
                                if (index % 2 == 0)
                                    listOf(Color(0xFFFFFCFF), Color(0xFFF3ECFB), Color(0xFFFFF5F9))
                                else
                                    listOf(Color(0xFFFFFCFF), Color(0xFFFFF0F5), Color(0xFFF4EDFB))
                            )
                        )
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                Modifier.size(62.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color.White, Color(0xFFE9DDF8), Color(0xFFF8E3EF))
                                        ),
                                        RoundedCornerShape(19.dp)
                                    )
                                    .border(1.dp, Color(0x88D8C5E9), RoundedCornerShape(19.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Theme2MenuSeal(index + 1, Modifier.size(54.dp))
                            }
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    "0${index + 1}  ·  메뉴",
                                    color = Theme2Design.palette.secondaryInk,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Text(item.label, color = Theme2Design.textPrimary,
                                    fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Text(item.description, color = Theme2Design.textSecondary,
                                    fontSize = 11.sp, lineHeight = 16.sp)
                            }
                            Box(
                                Modifier.size(30.dp).clip(CircleShape)
                                    .background(Brush.linearGradient(
                                        listOf(Color(0xFFE9DDF8), Color(0xFFFFEAF2))
                                    ))
                                    .border(1.dp, Color(0x88D8C5E9), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Theme2Chevron(Modifier.size(18.dp))
                            }
                        }
                        Box(Modifier.align(Alignment.TopEnd).padding(11.dp).size(4.dp)
                            .background(Theme2Design.orbitGold, CircleShape))
                    }
                }
            }
        }
    }
}
@Composable
private fun Theme2SettingsOrnament(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c=center
        val r=size.minDimension*0.30f
        drawCircle(Color(0xFFEDE3FA),radius=r*1.55f)
        drawCircle(Color(0xFFC9B2E3),radius=r*1.25f,style=Stroke(1.5.dp.toPx()))
        drawCircle(Color(0xFFFFE7D0),radius=r*0.94f)
        drawCircle(Color(0xFFD7B98A),radius=r*0.94f,style=Stroke(1.5.dp.toPx()))
        drawCircle(Color(0xFF9B80C6),radius=r*0.53f,style=Stroke(3.dp.toPx()))
        drawCircle(Color(0xFFFFF9FF),radius=r*0.27f)
        for(i in 0..3) {
            val angle=i*Math.PI/2.0
            val p=Offset(c.x+cos(angle).toFloat()*r*1.25f,c.y+sin(angle).toFloat()*r*1.25f)
            drawCircle(Color(0xFFFFF9FF),radius=r*0.09f,center=p)
        }
    }
}

@Composable
internal fun Theme2SettingsScreen(sound: Boolean, onSound: (Boolean) -> Unit,
    onProfile: () -> Unit, onNotice: () -> Unit, onSupport: () -> Unit,
    onPremium: (() -> Unit)?, onSignOut: () -> Unit) {
    val rows = buildList {
        add(Theme2MenuItem("","내 프로필","계정과 공개 설정을 관리합니다.",onProfile))
        add(Theme2MenuItem("","공지사항","새로운 소식과 업데이트를 확인합니다.",onNotice))
        add(Theme2MenuItem("","고객센터","문의 및 개인정보 관련 안내를 확인합니다.",onSupport))
        if(onPremium!=null) add(Theme2MenuItem("","프리미엄","프리미엄 서비스와 이용 혜택을 확인합니다.",onPremium))
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal=16.dp,vertical=14.dp),
        verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Theme2Panel {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(82.dp)
                    .background(Brush.radialGradient(listOf(Color.White,Color(0xFFE9DDF8),Color(0xFFF8E3EF))),RoundedCornerShape(24.dp))
                    .border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(24.dp)),
                    contentAlignment=Alignment.Center) {
                    Theme2SettingsOrnament(Modifier.size(76.dp))
                }
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("나만의 공간 · 설정",color=Theme2Design.palette.secondaryInk,
                        fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.1.sp)
                    Text("환경 설정",color=Theme2Design.textPrimary,fontSize=22.sp,
                        fontWeight=FontWeight.ExtraBold)
                    Text("나에게 편안한 이용 환경을 만들어 보세요.",
                        color=Theme2Design.textSecondary,fontSize=11.sp,lineHeight=17.sp)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(
                Brush.horizontalGradient(listOf(Color.Transparent,Theme2Design.orbitGold,
                    Theme2Design.palette.outline,Color.Transparent))))
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    Text("효과음",color=Theme2Design.textPrimary,fontSize=14.sp,fontWeight=FontWeight.Bold)
                    Text("앱의 효과음 재생 여부를 설정합니다.",
                        color=Theme2Design.textSecondary,fontSize=11.sp)
                }
                Switch(checked=sound,onCheckedChange=onSound,
                    colors=SwitchDefaults.colors(
                        checkedThumbColor=Color.White,
                        checkedTrackColor=Color(0xFFB99AD8),
                        uncheckedThumbColor=Color(0xFFE9DFF0),
                        uncheckedTrackColor=Color(0xFFB9A9C8)
                    ))
            }
        }
        Theme2Panel {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    Text("계정 및 고객 지원",color=Theme2Design.palette.secondaryInk,
                        fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.2.sp)
                    Text("계정 및 안내",color=Theme2Design.textPrimary,fontSize=17.sp,
                        fontWeight=FontWeight.ExtraBold)
                }
                Theme2MenuSeal(2,Modifier.size(40.dp))
            }
            rows.forEachIndexed { index,item ->
                if(index>0) HorizontalDivider(color=Theme2Design.cardOutline)
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .clickable(onClick=item.action).padding(vertical=12.dp),
                    verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Theme2MenuSeal(index+2,Modifier.size(48.dp))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                        Text(item.label,color=Theme2Design.textPrimary,fontSize=14.sp,
                            fontWeight=FontWeight.Bold)
                        Text(item.description,color=Theme2Design.textSecondary,
                            fontSize=11.sp,lineHeight=15.sp)
                    }
                    Theme2Chevron(Modifier.size(20.dp))
                }
            }
        }
        Box(
            Modifier.fillMaxWidth()
                .background(Theme2Design.palette.surfaceSoft,RoundedCornerShape(22.dp))
                .border(1.dp,Theme2Design.cardOutline,RoundedCornerShape(22.dp))
                .padding(15.dp)
        ) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    Text("로그아웃",color=Theme2Design.palette.secondaryInk,fontSize=14.sp,
                        fontWeight=FontWeight.ExtraBold)
                    Text("현재 계정에서 안전하게 나갑니다.",
                        color=Theme2Design.textSecondary,fontSize=11.sp,lineHeight=15.sp)
                }
                OutlinedButton(
                    onClick=onSignOut,
                    shape=RoundedCornerShape(15.dp),
                    border=BorderStroke(1.dp,Theme2Design.cardOutline),
                    colors=ButtonDefaults.outlinedButtonColors(
                        containerColor=Color.White,
                        contentColor=Theme2Design.palette.secondaryInk
                    )
                ) {
                    Text("로그아웃",fontWeight=FontWeight.Bold,fontSize=12.sp)
                }
            }
        }
    }
}
@Composable
private fun Theme2ProfileHalo(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c=center
        val r=size.minDimension*0.39f
        drawCircle(Color(0xFFE9DDF8),radius=r*1.38f)
        drawCircle(Color(0xFFBDA4DC),radius=r*1.18f,style=Stroke(1.5.dp.toPx()))
        drawCircle(Color(0xFFFFE8D8),radius=r*0.98f,style=Stroke(2.dp.toPx()))
        drawCircle(Color(0xFFD8C4EC),radius=r*0.78f,style=Stroke(1.dp.toPx()))
        for(i in 0..7) {
            val angle=i*Math.PI/4.0
            val p=Offset(c.x+cos(angle).toFloat()*r*1.18f,
                c.y+sin(angle).toFloat()*r*1.18f)
            drawCircle(if(i%2==0) Color(0xFFFFF8E9) else Color(0xFFD4B77F),
                radius=if(i%2==0) r*0.055f else r*0.04f,center=p)
        }
    }
}

@Composable
internal fun Theme2ProfileHeader(nickname: String, title: String, selfKnowledge: Int?, completedQuestions: Int,
    avatar: @Composable () -> Unit) {
    Theme2Panel {
        Box(
            Modifier.fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(Color(0xFFFFF9FF), Color(0xFFF1E8FC), Color(0xFFFFF0F5))),
                    RoundedCornerShape(23.dp)
                )
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("나의 프로필", color = Theme2Design.palette.secondaryInk, fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp)
                Box(Modifier.fillMaxWidth().height(156.dp), contentAlignment = Alignment.Center) {
                    Theme2ProfileHalo(Modifier.size(154.dp))
                    Box(
                        Modifier.size(108.dp).background(Color.White, CircleShape)
                            .border(2.dp, Theme2Design.palette.outline, CircleShape)
                            .padding(4.dp).clip(CircleShape)
                    ) { avatar() }
                }
                Text(nickname, modifier = Modifier.fillMaxWidth(), color = Theme2Design.textPrimary,
                    fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                if (title.isNotBlank()) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(Theme2Design.palette.primarySoft)
                                .border(1.dp, Color(0xFFE0D0F0), RoundedCornerShape(50))
                                .padding(horizontal = 15.dp, vertical = 6.dp)
                        ) {
                            Text(title, color = Theme2Design.palette.primary, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
    Theme2Panel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("나의 발견 기록", color = Theme2Design.palette.secondaryInk, fontSize = 11.sp,
                    fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                Text("나를 알아가는 여정", color = Theme2Design.textPrimary, fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold)
            }
            Theme2MenuSeal(1, Modifier.size(42.dp))
        }
        if (selfKnowledge != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("나를 알아가는 과정", color = Theme2Design.textPrimary,
                    fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("$selfKnowledge", color = Theme2Design.palette.primary,
                    fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text(" / 18", color = Theme2Design.textSecondary, fontSize = 12.sp)
            }
            Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape)
                .background(Theme2Design.palette.primarySoft)) {
                Box(Modifier.fillMaxWidth((selfKnowledge / 18f).coerceIn(0f, 1f))
                    .fillMaxSize().clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(
                        Color(0xFFB69BD9), Color(0xFF8D70BD), Color(0xFFE2BD91)
                    ))))
            }
        } else {
            Text("검사 기록을 불러오지 못했어요. 연결 상태를 확인해 주세요.",
                color = Theme2Design.textSecondary, fontSize = 12.sp, lineHeight = 18.sp)
        }
        HorizontalDivider(color = Theme2Design.cardOutline)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("CORE DNA 응답", color = Theme2Design.textSecondary, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text("$completedQuestions 문항", color = Theme2Design.textPrimary,
                fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable
internal fun Theme2VectorBadge(art: Int, size: androidx.compose.ui.unit.Dp) {
    Theme2Art(art,Modifier.size(size))
}

@Composable
internal fun Theme2ResultHeader(title: String, subtitle: String, count: String) {
    Theme2Panel {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Theme2VectorBadge(R.drawable.theme2_inner, 112.dp) }
        Text(title, modifier = Modifier.fillMaxWidth(), color = Color(0xFF7653AA), fontWeight = FontWeight.ExtraBold,
            fontSize = 23.sp, textAlign = TextAlign.Center)
        Text(subtitle, modifier = Modifier.fillMaxWidth(), color = ink, textAlign = TextAlign.Center, lineHeight = 20.sp)
        Text(count, color = ink, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

/** A vertical five-choice control preserves the original scoring scale exactly. */
@Composable
internal fun Theme2AnswerScale(selected:Int,left:String,right:String,onSelect:(Int)->Unit,answerOptions:List<String> = emptyList()) {
    val choices=answerOptions.takeIf{it.size==5} ?: listOf(left,"왼쪽에 조금 더 가까워요","두 가지 모두 비슷해요","오른쪽에 조금 더 가까워요",right)
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        choices.forEachIndexed { i,answer ->
            val chosen=selected==i+1
            Card(onClick={onSelect(i+1)},modifier=Modifier.fillMaxWidth(),
                shape=RoundedCornerShape(28.dp),colors=CardDefaults.cardColors(containerColor=if(chosen)Color(0xFFF1E4FF) else Color(0xFFFFFBFF)),
                border=BorderStroke(if(chosen)1.8.dp else 1.dp,if(chosen)Color(0xFF9254EC) else Color(0xBBFFFFFF)),
                elevation=CardDefaults.cardElevation(defaultElevation=2.dp)) {
                Row(Modifier.fillMaxWidth().heightIn(min=49.dp).padding(horizontal=14.dp,vertical=9.dp),
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
                    Canvas(Modifier.size(22.dp)) {
                        drawCircle(Color(0xFFAD80F1),style=Stroke(2.dp.toPx()))
                        if(chosen)drawCircle(Brush.radialGradient(listOf(Color(0xFFBD90FF),Color(0xFF783DDB))),radius=size.minDimension*.30f)
                    }
                    Text(appText(answer),modifier=Modifier.weight(1f),fontSize=15.sp,lineHeight=20.sp,
                        color=Theme2Design.textPrimary,fontWeight=if(chosen)FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun Theme2RecordOrbitMark(modifier: Modifier = Modifier, compact: Boolean = false) {
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * if (compact) .29f else .31f
        val lavender = Color(0xFF9879BE)
        val rose = Color(0xFFD99AB8)
        val gold = Color(0xFFD6B879)
        drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFF0E6F8), Color(0xFFFFF0F5)), c, r*2.1f),
            radius = r*1.65f, center = c)
        drawCircle(lavender.copy(alpha=.55f), radius=r*1.28f, center=c, style=Stroke(1.1.dp.toPx()))
        drawCircle(rose.copy(alpha=.6f), radius=r*.86f, center=c, style=Stroke(1.dp.toPx()))
        val path=Path().apply {
            moveTo(c.x-r*.55f,c.y+r*.42f)
            cubicTo(c.x-r*.72f,c.y-r*.45f,c.x+r*.15f,c.y-r*.82f,c.x+r*.52f,c.y-r*.18f)
            cubicTo(c.x+r*.88f,c.y+r*.48f,c.x-r*.05f,c.y+r*.75f,c.x-r*.55f,c.y+r*.42f)
        }
        drawPath(path, lavender, style=Stroke(2.dp.toPx(), cap=StrokeCap.Round))
        drawCircle(gold, r*.17f, Offset(c.x+r*.55f,c.y-r*.55f))
        drawCircle(rose, r*.10f, Offset(c.x-r*.78f,c.y-r*.62f))
        drawCircle(Color.White, r*.09f, c)
    }
}

/** Only rendering is theme-specific; entries are supplied by the existing stores. */
internal data class Theme2RecordEntry(val title: String, val description: String, val state: String = "",
    val onOpen: (() -> Unit)? = null)

@Composable
internal fun Theme2RecordsDetail(title: String, subtitle: String, art: Int, entries: List<Theme2RecordEntry>,
    empty: String, loading: Boolean = false) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Theme2Panel {
                Box(
                    Modifier.fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF51406F), Color(0xFF80669D), Color(0xFFB68BAE))
                            ),
                            RoundedCornerShape(23.dp)
                        )
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            Modifier.size(94.dp)
                                .background(Color.White.copy(alpha = 0.13f), RoundedCornerShape(28.dp)),
                            contentAlignment = Alignment.Center
                        ) { Theme2VectorBadge(art, 76.dp) }
                        Text(
                            "나의 기록",
                            color = Color(0xFFFFE8C5),
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 1.4.sp
                        )
                        Text(title, Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                            color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
                        Text(subtitle, Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                            color = Color(0xFFF4EAF8), fontSize = 12.sp, lineHeight = 18.sp)
                        Box(
                            Modifier.padding(top = 2.dp)
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(30.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("${entries.size}개의 기록", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        if (loading) item {
            Theme2Panel {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Theme2Design.palette.primary,
                    trackColor = Theme2Design.palette.primarySoft)
                Text("기록을 불러오는 중이에요.", color = ink)
            }
        } else if (entries.isEmpty()) item {
            Theme2Panel {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Canvas(Modifier.size(94.dp)) {
                        val c = center
                        val r = size.minDimension * .34f
                        drawCircle(Color(0xFFF4ECF8), radius = r * 1.45f)
                        drawCircle(Color(0xFFD7C3E7), radius = r, style = Stroke(2.dp.toPx()))
                        drawRoundRect(
                            Color(0xFFB18BCB),
                            topLeft = Offset(c.x-r*.48f,c.y-r*.55f),
                            size = androidx.compose.ui.geometry.Size(r*.96f,r*1.1f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(7.dp.toPx())
                        )
                        drawLine(Color.White, Offset(c.x-r*.28f,c.y-r*.2f), Offset(c.x+r*.28f,c.y-r*.2f), 2.dp.toPx())
                        drawLine(Color.White, Offset(c.x-r*.28f,c.y+r*.08f), Offset(c.x+r*.28f,c.y+r*.08f), 2.dp.toPx())
                        drawCircle(Color(0xFFD5B16F), radius = r*.10f, center = Offset(c.x+r*.55f,c.y+r*.55f))
                    }
                    Text("아직 펼쳐볼 기록이 없어요", color = Theme2Design.palette.ink,
                        fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(empty, color = Theme2Design.palette.muted, fontSize = 13.sp, lineHeight = 20.sp,
                        textAlign = TextAlign.Center)
                }
            }
        } else {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✦ 소중히 간직한 순간 ✦", color = Theme2Design.palette.secondaryInk,
                        fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text("총 ${entries.size}건", color = Theme2Design.palette.muted, fontSize = 11.sp)
                }
            }
            items(entries) { entry ->
                Theme2Panel {
                    Row(
                        Modifier.fillMaxWidth().then(if (entry.onOpen != null)
                            Modifier.clickable(role = Role.Button, onClick = entry.onOpen) else Modifier)
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            Modifier.size(54.dp)
                                .background(Color(0xFFF2EAF7), RoundedCornerShape(17.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Theme2VectorBadge(
                                if (art == R.drawable.theme2_scene_archive) R.drawable.theme2_scene_archive
                                else R.drawable.theme2_scene_growth,
                                43.dp
                            )
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(entry.title, color = Theme2Design.palette.ink,
                                fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            if (entry.description.isNotBlank()) Text(entry.description,
                                color = Theme2Design.palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
                            if (entry.state.isNotBlank()) {
                                Text(entry.state, color = Color(0xFF7953AF),
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (entry.onOpen != null) {
                            Box(
                                Modifier.size(30.dp).background(Color(0xFFF3EDF8), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Theme2Chevron(Modifier.size(20.dp), Color(0xFF7953AF))
                            }
                        }
                    }
                }
            }
        }
        item {
            Theme2Panel {
                Text("기록과 획득한 보상은 기존 저장 정책에 따라 보관됩니다.",
                    color = Theme2Design.palette.muted, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
    }
}

/**
 * Theme-owned modal chrome. The host supplies the original callbacks, labels,
 * and content. Theme 1 is forwarded to Material3 without changing its arguments.
 * Android system dialogs and ad SDK screens are not intercepted.
 */
@Composable
internal fun ThemeScopedAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    containerColor: Color = AlertDialogDefaults.containerColor
) {
    if (!Theme2Design.active) {
        AlertDialog(onDismissRequest = onDismissRequest, confirmButton = confirmButton,
            dismissButton = dismissButton, title = title, text = text, containerColor = containerColor)
    } else {
        val dark = containerColor != Color.Unspecified && containerColor.luminance() < .32f
        Dialog(onDismissRequest = onDismissRequest) {
            Surface(shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Theme2Design.palette.outline),
                color = if (dark) Theme2Design.palette.primaryDark else Theme2Design.palette.surface) {
                Box(Modifier.fillMaxWidth()) {
                    Theme2Texture(if (dark) R.drawable.theme2_nav_bar else R.drawable.theme2_panel, Modifier.matchParentSize(), alpha = 0.30f)
                    CompositionLocalProvider(LocalContentColor provides if (dark) Color.White else Theme2Design.palette.ink) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(13.dp)) {
                            if (title != null) ProvideTextStyle(MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) { title() }
                            if (text != null) Box(Modifier.fillMaxWidth().heightIn(max = 350.dp).verticalScroll(rememberScrollState())) {
                                ProvideTextStyle(MaterialTheme.typography.bodyMedium) { text() }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically) {
                                if (dismissButton != null) dismissButton()
                                confirmButton()
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Visual mapping for feature-specific page headers, without any business logic. */
internal fun theme2HeaderArt(screen: String): Int = when (screen) {
    "support", "notes", "announcement", "announcements" -> R.drawable.theme2_scene_chat
    "friends", "discovery", "relationship_quest" -> R.drawable.theme2_scene_friends
    "points", "attendance", "premium", "admin" -> R.drawable.theme2_scene_growth
    "reports", "record_titles", "record_appearance" -> R.drawable.theme2_scene_archive
    "compatibility", "romance_garden", "romance_landing", "pair_landing" -> R.drawable.theme2_scene_couple
    "training", "training_landing", "training_talk" -> R.drawable.theme2_scene_talk
    "training_question" -> R.drawable.theme2_scene_talk
    "training_story" -> R.drawable.theme2_scene_story
    "training_growth" -> R.drawable.theme2_scene_growth
    "guess_other", "inner_mind" -> R.drawable.theme2_inner
    else -> R.drawable.theme2_core
}

@Composable
internal fun Theme2FeatureHeader(title: String, description: String? = null,
    artwork: Int = theme2HeaderArt(LocalThemeScreenKey.current), modifier: Modifier = Modifier) {
    Theme2Panel(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Theme2VectorBadge(artwork, 66.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, color = ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                if (!description.isNullOrBlank()) Text(description, color = Theme2Design.palette.muted,
                    fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun ColumnScope.Theme2CardBody(colors: CardColors, content: @Composable ColumnScope.() -> Unit) {
    // Only neutral surfaces get the artwork. Explicit selection/error/status colors
    // must stay visible, so they keep their original color and state semantics.
    if (colors.containerColor == Color.White || colors.containerColor == MaterialTheme.colorScheme.surface ||
        colors.containerColor == Theme2Design.palette.surfaceSoft) {
        Box(Modifier.fillMaxWidth()) {
            Theme2Texture(R.drawable.theme2_panel, Modifier.matchParentSize(), alpha = 0.30f)
            Column(Modifier.fillMaxWidth(), content = content)
        }
    } else content()
}

@Composable
internal fun ThemeScopedCard(
    modifier: Modifier = Modifier, shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(), elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null, content: @Composable ColumnScope.() -> Unit
) {
    if (!Theme2Design.active) Card(modifier = modifier, shape = shape, colors = colors,
        elevation = elevation, border = border, content = content)
    else Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = colors, elevation = elevation,
        border = border ?: BorderStroke(1.dp, Theme2Design.palette.outline)) { Theme2CardBody(colors, content) }
}

@Composable
internal fun ThemeScopedCard(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    shape: Shape = CardDefaults.shape, colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(), border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!Theme2Design.active) Card(onClick = onClick, modifier = modifier, enabled = enabled,
        shape = shape, colors = colors, elevation = elevation, border = border, content = content)
    else Card(onClick = onClick, modifier = modifier, enabled = enabled,
        shape = RoundedCornerShape(20.dp), colors = colors, elevation = elevation,
        border = border ?: BorderStroke(1.dp, Theme2Design.palette.outline)) { Theme2CardBody(colors, content) }
}

@Composable
private fun Theme2ProfileShortcutMark(index: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * .31f
        val violet = Color(0xFF9271BC)
        val rose = Color(0xFFD69AB8)
        val gold = Color(0xFFD2B16F)
        drawCircle(Color(0xFFFFFCFF), radius = r * 1.62f)
        drawCircle(Color(0xFFE8DDF2), radius = r * 1.62f, style = Stroke(1.dp.toPx()))
        when (index) {
            0 -> {
                drawCircle(violet, radius = r * .76f, center = c, style = Stroke(2.2.dp.toPx()))
                drawCircle(gold, radius = r * .43f, center = c)
                drawLine(Color.White, Offset(c.x-r*.25f,c.y), Offset(c.x+r*.25f,c.y), 1.5.dp.toPx())
                drawLine(Color.White, Offset(c.x,c.y-r*.25f), Offset(c.x,c.y+r*.25f), 1.5.dp.toPx())
            }
            1 -> {
                drawLine(violet, Offset(c.x,c.y-r*.25f), Offset(c.x-r*.65f,c.y+r*.48f), 2.dp.toPx())
                drawLine(violet, Offset(c.x,c.y-r*.25f), Offset(c.x+r*.65f,c.y+r*.48f), 2.dp.toPx())
                drawCircle(rose, r*.27f, Offset(c.x,c.y-r*.48f))
                drawCircle(violet, r*.25f, Offset(c.x-r*.65f,c.y+r*.48f))
                drawCircle(gold, r*.25f, Offset(c.x+r*.65f,c.y+r*.48f))
            }
            2 -> {
                val p = Path().apply {
                    moveTo(c.x-r*.85f,c.y-r*.48f)
                    lineTo(c.x+r*.85f,c.y-r*.48f)
                    lineTo(c.x+r*.85f,c.y+r*.52f)
                    lineTo(c.x-r*.85f,c.y+r*.52f)
                    close()
                }
                drawPath(p, Color(0xFFFAF4FC))
                drawPath(p, violet, style = Stroke(2.dp.toPx()))
                val fold = Path().apply {
                    moveTo(c.x-r*.82f,c.y-r*.4f)
                    lineTo(c.x,c.y+r*.17f)
                    lineTo(c.x+r*.82f,c.y-r*.4f)
                }
                drawPath(fold, rose, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
            else -> {
                drawCircle(violet, r*.72f, c, style = Stroke(2.2.dp.toPx()))
                drawCircle(gold, r*.27f, c)
                repeat(8) { i ->
                    val angle = Math.PI * i / 4.0
                    val inner = Offset(c.x + kotlin.math.cos(angle).toFloat()*r*.82f, c.y + kotlin.math.sin(angle).toFloat()*r*.82f)
                    val outer = Offset(c.x + kotlin.math.cos(angle).toFloat()*r*1.08f, c.y + kotlin.math.sin(angle).toFloat()*r*1.08f)
                    drawLine(rose, inner, outer, 2.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
        drawCircle(gold, r*.075f, Offset(c.x+r*1.18f,c.y-r*1.05f))
    }
}

@Composable
internal fun Theme2ProfileQuickLinks(onOpen: (Int) -> Unit) {
    Theme2Panel {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✦ 자주 찾는 메뉴 ✦", color = Theme2Design.palette.secondaryInk,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("자주 찾는 메뉴", color = Theme2Design.palette.muted, fontSize = 11.sp)
            }
            val links = listOf(
                Theme2Routes.POINTS to "포인트",
                14 to "친구",
                10 to "쪽지",
                16 to "설정"
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                links.forEachIndexed { index, (tab, label) ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(if (index % 2 == 0) Color(0xFFF8F2FC) else Color(0xFFFFF5F8))
                            .border(1.dp, Theme2Design.palette.outline, RoundedCornerShape(16.dp))
                            .clickable(role = Role.Button) { onOpen(tab) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Theme2ProfileShortcutMark(index, Modifier.size(42.dp))
                        Text(label, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun Theme2ProfileSections(page: String, onPage: (String) -> Unit) {
    if (page == "summary") {
        Theme2Panel {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("나의 공간", color = Theme2Design.palette.secondaryInk,
                        fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.25.sp)
                    Spacer(Modifier.weight(1f))
                    Text("나의 기록과 꾸미기", color = Theme2Design.palette.muted, fontSize = 11.sp)
                }
                val sections = listOf(
                    Triple("edit", "프로필 편집", "기본 정보와 공개 범위"),
                    Triple("growth", "성장 기록", "차곡차곡 쌓인 변화"),
                    Triple("appearance", "칭호·꾸미기", "나만의 공간을 표현"),
                    Triple("analysis", "나의 분석", "성향과 발견의 기록")
                )
                sections.forEachIndexed { index, (id, label, subtitle) ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                            .background(if (index % 2 == 0) Color(0xFFF9F4FC) else Color(0xFFFFF6F8))
                            .border(1.dp, Theme2Design.palette.outline, RoundedCornerShape(17.dp))
                            .clickable(role = Role.Button) { onPage(id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Theme2ProfileShortcutMark(index, Modifier.size(43.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(label, color = ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            Text(subtitle, color = Theme2Design.palette.muted, fontSize = 10.sp)
                        }
                        Theme2Chevron(Modifier.size(20.dp))
                    }
                }
            }
        }
    } else {
        Theme2FeatureHeader(when(page) {
            "edit" -> "프로필 편집"
            "growth" -> "성장 기록"
            "appearance" -> "칭호·꾸미기"
            else -> "나의 분석"
        }, artwork = when (page) {
            "edit" -> R.drawable.theme2_nav_profile
            "growth" -> R.drawable.theme2_scene_growth
            "appearance" -> R.drawable.theme2_scene_diary
            else -> R.drawable.theme2_scene_archive
        })
        OutlinedButton(onClick = { onPage("summary") }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("내 프로필로 돌아가기") }
    }
}


private data class Theme2PersonalityOption(
    val id: String,
    val text: String,
    val feedback: String
)

private data class Theme2PersonalityQuestion(
    val id: String,
    val mbtiType: String,
    val focus: String,
    val scenario: String,
    val question: String,
    val options: List<Theme2PersonalityOption>,
    val strength: String,
    val blindSpot: String,
    val betterPhrase: String,
    val practiceTip: String
)

private fun loadTheme2PersonalityQuestions(
    context: android.content.Context,
    menuId: String,
    mbtiType: String
): List<Theme2PersonalityQuestion> {
    val file = "question-bank/$menuId/$mbtiType.json"
    val root = org.json.JSONObject(context.assets.open(file).bufferedReader().use { it.readText() })
    val array = root.optJSONArray("questions") ?: return emptyList()
    return (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        val optionArray = item.optJSONArray("options") ?: return@mapNotNull null
        val options = (0 until optionArray.length()).mapNotNull { optionIndex ->
            val option = optionArray.optJSONObject(optionIndex) ?: return@mapNotNull null
            Theme2PersonalityOption(
                id = option.optString("id"),
                text = option.optString("text"),
                feedback = option.optString("feedback")
            )
        }
        val expert = item.optJSONObject("expertFeedback") ?: org.json.JSONObject()
        if (options.size != 3) return@mapNotNull null
        Theme2PersonalityQuestion(
            id = item.optString("id"),
            mbtiType = mbtiType,
            focus = item.optString("focus"),
            scenario = item.optString("scenario"),
            question = item.optString("question"),
            options = options,
            strength = expert.optString("strength"),
            blindSpot = expert.optString("blindSpot"),
            betterPhrase = expert.optString("betterPhrase"),
            practiceTip = expert.optString("practiceTip")
        )
    }
}

@Composable
private fun Theme2RelationshipSeal(index: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c=center; val radius=size.minDimension*.34f
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFFCFF),Color(0xFFE8D8F5),Color(0xFFC9B1E5)),c,radius*1.8f),radius*1.55f,c)
        drawCircle(Color(0x99FFFFFF),radius*1.25f,c,style=Stroke(1.5.dp.toPx()))
        drawCircle(Color(0x88B28BCB),radius,c,style=Stroke(1.dp.toPx()))
        val path=Path()
        when(index) {
            0 -> { path.moveTo(c.x,c.y-radius*.55f); path.cubicTo(c.x-radius*.95f,c.y-radius*.1f,c.x-radius*.7f,c.y+radius*.65f,c.x,c.y+radius*.82f); path.cubicTo(c.x+radius*.7f,c.y+radius*.65f,c.x+radius*.95f,c.y-radius*.1f,c.x,c.y-radius*.55f) }
            1 -> { path.moveTo(c.x-radius*.7f,c.y-radius*.45f); path.quadraticTo(c.x,c.y-radius*.9f,c.x+radius*.7f,c.y-radius*.45f); path.lineTo(c.x+radius*.55f,c.y+radius*.5f); path.quadraticTo(c.x,c.y+radius*.82f,c.x-radius*.55f,c.y+radius*.5f); path.close() }
            else -> { path.moveTo(c.x-radius*.65f,c.y+radius*.55f); path.cubicTo(c.x-radius*.7f,c.y-radius*.7f,c.x+radius*.1f,c.y-radius*.8f,c.x+radius*.65f,c.y-radius*.35f); path.cubicTo(c.x+radius*.9f,c.y+radius*.1f,c.x+radius*.1f,c.y+radius*.65f,c.x-radius*.65f,c.y+radius*.55f) }
        }
        drawPath(path,Color(0xFF9A78BC),style=Stroke(width=2.3.dp.toPx(),cap=StrokeCap.Round))
        drawCircle(Color(0xFFD9B977),radius*.09f,Offset(c.x,c.y-radius*1.05f))
    }
}

/**
 * Relationship-specific MBTI personality discovery.
 * Every level opens its own explanation. Only Level 1 currently has question content.
 */
@Composable
internal fun Theme2QuestionPracticeScreen(
    onBack: () -> Unit,
    screenTitle: String = "관계 성격 발견"
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val menuId = when {
        screenTitle.contains("우정") || screenTitle.contains("친구") -> "friendship"
        screenTitle.contains("사랑") || screenTitle.contains("연인") || screenTitle.contains("연애") -> "romance"
        screenTitle.contains("직장") -> "workplace"
        screenTitle.contains("가족") -> "family"
        else -> "friendship"
    }
    val levels = listOf(
        Triple(
            "주제 1 · 성격 발견",
            "이 관계에서 여러 MBTI 유형의 성향을 무작위 질문으로 살펴봅니다. 대표적인 성향과 강점, 강점이 지나치게 발휘되는 순간, 약점 또는 오해받기 쉬운 행동을 발견해 보세요.",
            "총 48문항 무작위 출제"
        ),
        Triple(
            "주제 2 · 관계 패턴 이해",
            "내 성향이 상대의 성향과 만날 때 반복되는 관계 패턴과 오해를 살펴봅니다. 같은 행동이 관계와 상황에 따라 어떻게 다르게 받아들여지는지 이해합니다.",
            "질문 콘텐츠 추후 제공"
        ),
        Triple(
            "주제 3 · 심층 성격 이해",
            "서로 충돌하는 욕구와 가치, 강점과 약점의 양면성, 관계마다 다르게 나타나는 내면의 패턴을 깊이 살펴봅니다.",
            "질문 콘텐츠 추후 제공"
        )
    )
    val mbtiTypes = listOf(
        "ISTJ", "ISFJ", "INFJ", "INTJ",
        "ISTP", "ISFP", "INFP", "INTP",
        "ESTP", "ESFP", "ENFP", "ENTP",
        "ESTJ", "ESFJ", "ENFJ", "ENTJ"
    )
    var selectedLevel by rememberSaveable(menuId) { mutableIntStateOf(-1) }
    // Each relationship menu keeps its own highest completed entry stage.
    // Stage 1 is available from the beginning; later stages unlock in order.
    var highestCompletedLevel by rememberSaveable(menuId) { mutableIntStateOf(0) }
    var started by rememberSaveable(menuId) { mutableStateOf(false) }
    var questionIndex by rememberSaveable(menuId) { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable(menuId) { mutableIntStateOf(-1) }
    var shuffleSeed by rememberSaveable(menuId) { mutableIntStateOf(0) }
    val questions = remember(menuId, shuffleSeed) {
        mbtiTypes.flatMap { type ->
            runCatching { loadTheme2PersonalityQuestions(context, menuId, type) }
                .getOrDefault(emptyList())
        }.shuffled()
    }
    val completed = started && questionIndex >= questions.size && questions.isNotEmpty()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(29.dp),color=Color.Transparent,border=BorderStroke(1.dp,Color(0x88D7C4E9)),shadowElevation=3.dp) {
            Row(Modifier.background(Brush.linearGradient(listOf(Color(0xFFF4EAFB),Color(0xFFFFFCFF),Color(0xFFFFEFF4)))).padding(horizontal=18.dp,vertical=21.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(15.dp)) {
                Theme2RelationshipSeal(when(menuId) { "romance" -> 1; "workplace" -> 2; "family" -> 0; else -> 1 },Modifier.size(86.dp))
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("관계 속 나의 성향",color=Theme2Design.palette.secondaryInk,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.35.sp)
                    Text(screenTitle,color=Color(0xFF493568),fontSize=20.sp,fontWeight=FontWeight.ExtraBold)
                    Text("관계 속에서 드러나는 나의 성향을 발견해요.",color=Color(0xFF766985),fontSize=11.sp,lineHeight=17.sp)
                }
            }
        }

        if (selectedLevel < 0) {
            Column(Modifier.fillMaxWidth().padding(horizontal=2.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                Text("나를 발견하는 세 가지 깊이",color=ink,fontSize=20.sp,fontWeight=FontWeight.ExtraBold)
                Text("한 단계씩 경험하며 관계 속 나의 모습을 넓혀가요.",color=Color(0xFF83748F),fontSize=12.sp)
            }
            levels.forEachIndexed { index, level ->
                val unlocked = index <= highestCompletedLevel
                Card(
                    onClick = {
                        if (unlocked) {
                            selectedLevel = index
                            started = false
                            questionIndex = 0
                            selectedOption = -1
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) Color.White else Color(0xFFF2EFF5)
                    ),
                    border = BorderStroke(1.dp, if (unlocked) Theme2Design.palette.outline else Color(0xFFE5E0E9)),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 2.dp else 0.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(Modifier.size(68.dp).background(Brush.linearGradient(listOf(Color(0xFFF5EAFB),Color(0xFFFFEEF3))),RoundedCornerShape(20.dp)),contentAlignment=Alignment.Center) {
                            Theme2RelationshipSeal(index,Modifier.size(60.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("주제 ${index+1}",color=Color(0xFFA184BC),fontWeight=FontWeight.ExtraBold,fontSize=9.sp,letterSpacing=1.sp)
                            Text(level.first,color=ink,fontWeight=FontWeight.ExtraBold,fontSize=16.sp)
                            Text(
                                if (unlocked) level.third else "이전 단계 완료 후 열립니다",
                                color = if (unlocked) Color(0xFF8A6AC1) else Color(0xFF77717E),
                                fontSize = 12.sp, fontWeight = FontWeight.Bold
                            )
                            Text(level.second, color = if (unlocked) ink else Color(0xFF77717E),
                                fontSize = 12.sp, lineHeight = 18.sp, maxLines = 4)
                        }
                        if (unlocked) Theme2Chevron(Modifier.size(20.dp)) else Text("이전 주제 완료 후 이용", color = Theme2Design.palette.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (!started) {
            val level = levels[selectedLevel]
            Surface(color=Color(0xFFFFFDFF),shape=RoundedCornerShape(27.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline),shadowElevation=2.dp) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(13.dp)) {
                        Theme2RelationshipSeal(selectedLevel,Modifier.size(76.dp))
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Text("선택한 주제 ${selectedLevel+1}",color=Color(0xFFA184BC),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=.35.sp)
                            Text(level.first,color=ink,fontSize=19.sp,fontWeight=FontWeight.ExtraBold)
                            Text(level.third,color=Color(0xFF8A6AC1),fontWeight=FontWeight.Bold,fontSize=12.sp)
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE9DDEF)))
                    Text(level.second,color=ink,fontSize=14.sp,lineHeight=22.sp)
                    if(selectedLevel==0) {
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Color(0xFFF8F2FB)).padding(13.dp),verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                            Text("i",color=Color(0xFF8A6AC1),fontWeight=FontWeight.ExtraBold,fontSize=16.sp)
                            Text("MBTI를 먼저 선택할 필요 없이, 이 관계의 16개 유형 전체 질문 중 무작위로 출제합니다.",color=Color(0xFF655875),fontSize=12.sp,lineHeight=18.sp)
                        }
                        Theme2GoldButton("무작위 질문 시작하기",{
                            questionIndex=0
                            selectedOption=-1
                            started=true
                        },Modifier.fillMaxWidth(),enabled=questions.isNotEmpty(),textColor=Color.White)
                    }
                }
            }
            OutlinedButton(onClick = { selectedLevel = -1 },
                modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("주제 목록으로 돌아가기") }
        } else if (completed) {
            Surface(color=Color(0xFFFFFDFF),shape=RoundedCornerShape(29.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline),shadowElevation=3.dp) {
                Column(Modifier.fillMaxWidth().padding(21.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(13.dp)) {
                    Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFFF1E8FB),Color(0xFFFFEEF3)))),contentAlignment=Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            val c=center
                            listOf(.34f,.49f,.65f).forEachIndexed { i, scale ->
                                drawCircle(Color(0x668F6CB2),size.minDimension*scale,c,style=Stroke(width=(1.2f-i*.2f).dp.toPx()))
                            }
                            drawCircle(Color(0xFFD7B978),5.dp.toPx(),Offset(c.x,c.y-size.minDimension*.31f))
                            drawCircle(Color(0xFFB99BDB),3.dp.toPx(),Offset(c.x-size.minDimension*.29f,c.y+size.minDimension*.13f))
                            drawCircle(Color(0xFFE5B5CE),3.dp.toPx(),Offset(c.x+size.minDimension*.29f,c.y+size.minDimension*.13f))
                        }
                        Theme2RelationshipSeal(0,Modifier.size(102.dp))
                    }
                    Text("질문 탐색 완료",color=Color(0xFFA184BC),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=.35.sp)
                    Text("성격 발견 완료",color=ink,fontSize=22.sp,fontWeight=FontWeight.ExtraBold)
                    Text("총 ${questions.size}개 질문을 모두 살펴봤어요.",color=Color(0xFF7653A8),fontSize=13.sp,fontWeight=FontWeight.Bold)
                    Text("질문에 표시된 유형은 성격을 확정하는 판정이 아니라, 관계에서 나타날 수 있는 성향을 이해하기 위한 참고입니다.",color=ink,fontSize=12.sp,lineHeight=19.sp,textAlign=TextAlign.Center)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE9DDEF)))
                    Theme2GoldButton("질문 순서 다시 섞기",{
                        shuffleSeed+=1
                        questionIndex=0
                        selectedOption=-1
                    },Modifier.fillMaxWidth())
                }
            }
        } else if (questions.isNotEmpty()) {
            val item = questions[questionIndex]
            Surface(
                modifier=Modifier.fillMaxWidth(),
                color=Color(0xFFFFFCFF),
                shape=RoundedCornerShape(20.dp),
                border=BorderStroke(1.dp,Theme2Design.cardOutline),
                shadowElevation=1.dp
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=13.dp),
                    verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
                        verticalAlignment=Alignment.CenterVertically) {
                        Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                            Text("진행 상황",color=Color(0xFFA184BC),
                                fontWeight=FontWeight.ExtraBold,fontSize=9.sp,letterSpacing=1.1.sp)
                            Text("질문 ${questionIndex+1} / ${questions.size}",color=titleGold,
                                fontWeight=FontWeight.ExtraBold,fontSize=14.sp)
                        }
                        Box(
                            Modifier.background(Theme2Design.palette.primarySoft,RoundedCornerShape(30.dp))
                                .border(1.dp,Theme2Design.palette.outline,RoundedCornerShape(30.dp))
                                .padding(horizontal=11.dp,vertical=6.dp)
                        ) {
                            Text("${((questionIndex+1)*100/questions.size)}%",
                                color=Theme2Design.palette.primary,fontSize=12.sp,fontWeight=FontWeight.ExtraBold)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (questionIndex + 1).toFloat() / questions.size },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(20.dp)),
                        color = Theme2Design.palette.primary,
                        trackColor = Theme2Design.palette.primarySoft
                    )
                }
            }
            Surface(color=Color(0xFFFFFDFF),shape=RoundedCornerShape(25.dp),
                border=BorderStroke(1.dp,Theme2Design.cardOutline),shadowElevation=2.dp) {
                Column(Modifier.fillMaxWidth().padding(19.dp),verticalArrangement=Arrangement.spacedBy(11.dp)) {
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.SpaceBetween) {
                        Text("살펴볼 성향",color=Color(0xFF8A6AC1),fontSize=9.sp,
                            fontWeight=FontWeight.ExtraBold,letterSpacing=1.05.sp)
                        Box(Modifier.background(Color(0xFFF3ECF8),RoundedCornerShape(30.dp))
                            .padding(horizontal=10.dp,vertical=5.dp)) {
                            Text(item.mbtiType,color=Theme2Design.palette.primary,fontSize=10.sp,
                                fontWeight=FontWeight.ExtraBold,letterSpacing=.7.sp)
                        }
                    }
                    Text(when (item.focus) {
                        "signature_strength" -> "대표 성향과 강점"
                        "overextended_strength" -> "강점의 과잉 발휘"
                        "misunderstood_weakness" -> "약점과 오해받기 쉬운 행동"
                        else -> "성격 발견"
                    }, color = Color(0xFF8A6AC1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(item.scenario, color = ink, fontSize = 13.sp, lineHeight = 20.sp)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(
                        Brush.horizontalGradient(listOf(Color.Transparent,Color(0xFFE3D5EF),Color(0xFFF0DCE6),Color.Transparent))
                    ))
                    Text(item.question,color=ink,fontSize=19.sp,fontWeight=FontWeight.ExtraBold,lineHeight=28.sp)
                }
            }
            item.options.forEachIndexed { index, option ->
                val chosen = selectedOption == index
                Card(
                    onClick = { selectedOption = index },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (chosen) Theme2Design.palette.primarySoft else Theme2Design.palette.surface
                    ),
                    border = BorderStroke(
                        if (chosen) 2.dp else 1.dp,
                        if (chosen) Theme2Design.palette.primary else Theme2Design.palette.outline
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (chosen) 3.dp else 0.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(28.dp).background(if(chosen) Color(0xFF8F6CB2) else Color(0xFFF1E9F7),CircleShape),contentAlignment=Alignment.Center) {
                            if (chosen) Theme2CheckMark(Modifier.size(13.dp)) else Text("${index+1}", color = Color(0xFF9674BB), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Text(option.text, color = Theme2Design.palette.ink, fontSize = 14.sp,
                            fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium,
                            lineHeight = 20.sp)
                    }
                }
            }
            if (selectedOption >= 0) {
                val chosen = item.options[selectedOption]
                Surface(color=Color(0xFFFFFAFD),shape=RoundedCornerShape(24.dp),border=BorderStroke(1.dp,Theme2Design.cardOutline),shadowElevation=2.dp) {
                    Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    Text("나의 선택 돌아보기",color=Color(0xFFA184BC),fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.2.sp)
                    Text("이 선택에서 드러날 수 있는 성향",color=Color(0xFF7653A8),fontWeight=FontWeight.ExtraBold,fontSize=16.sp)
                    Text(chosen.feedback, color = Theme2Design.palette.ink, fontSize = 13.sp, lineHeight = 20.sp)
                    Divider(color = Theme2Design.palette.outline)
                    Text("전문가 해설", color = ink, fontWeight = FontWeight.ExtraBold)
                    listOf(
                        "강점" to item.strength,
                        "살펴볼 점" to item.blindSpot,
                        "균형 있는 표현" to item.betterPhrase,
                        "성찰 팁" to item.practiceTip
                    ).forEachIndexed { detailIndex, (label, value) ->
                        if (value.isNotBlank()) {
                            if(detailIndex>0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE9DDEF)))
                            Text(label,color=Theme2Design.palette.secondaryInk,fontSize=11.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=.8.sp)
                            Text(value,color=ink,fontSize=12.sp,lineHeight=19.sp)
                        }
                    }
                    }
                }
            }
            Theme2GoldButton(
                if (questionIndex == questions.lastIndex) "성격 발견 마치기" else "다음 질문",
                {
                    if (selectedOption >= 0) {
                        if (questionIndex == questions.lastIndex && selectedLevel == 0) {
                            highestCompletedLevel = maxOf(highestCompletedLevel, 1)
                        }
                        questionIndex += 1
                        selectedOption = -1
                    }
                },
                Modifier.fillMaxWidth(),
                enabled = selectedOption >= 0
            )
            OutlinedButton(onClick = {
                started = false
                questionIndex = 0
                selectedOption = -1
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) { Text("주제 안내로 돌아가기") }
        } else {
            Theme2Panel {
                Text("질문 데이터를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.",
                    color = ink, fontSize = 14.sp)
            }
            Theme2GoldButton("다시 불러오기", {
                shuffleSeed += 1
                questionIndex = 0
                selectedOption = -1
            }, Modifier.fillMaxWidth())
        }

        OutlinedButton(onClick = {
            if (started) {
                started = false
                questionIndex = 0
                selectedOption = -1
            } else if (selectedLevel >= 0) {
                selectedLevel = -1
            } else {
                onBack()
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(containerColor = Theme2Design.palette.surface, contentColor = Theme2Design.palette.primary)) {
            Text(if (selectedLevel < 0) "관계 메뉴로 돌아가기" else "뒤로")
        }
    }
}
