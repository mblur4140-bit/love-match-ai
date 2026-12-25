// App page: 21개 검사 시작 화면(114–116,118–135)
package com.lovematchai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal data class AssessmentIntroFeature(val label: String, val art: String)
internal data class AssessmentIntroSpec(
    val headline: String, val name: String, val description: String, val features: List<AssessmentIntroFeature>
)

private fun feature(label: String, art: String) = AssessmentIntroFeature(label, art)
private fun spec(headline: String, name: String, description: String, vararg features: AssessmentIntroFeature) =
    AssessmentIntroSpec(headline, name, description, features.toList())

/** Topic cards describe actual question themes or available report steps, not clinical outcomes. */
internal object AssessmentIntroCatalog {
    val entries = mapOf(
        114 to spec("나는 어떤 사람일까?", "NBTI",
            "성격과 사고방식, 관계와 일상 속 선택을 네 가지 선호 축으로 돌아봅니다.",
            feature("에너지 방향", "account"), feature("정보 인식", "nbti"),
            feature("판단 방식", "esteem"), feature("생활 방식", "nav_test")),
        115 to spec("나의 집중 습관은?", "ADHD",
            "주의력과 실행 습관, 활동 및 반응 조절이 일상에서 어떻게 나타나는지 살펴봅니다.",
            feature("주의 유지", "adhd"), feature("정리·기억", "book"),
            feature("시작·마무리", "nav_test"), feature("행동 조절", "loop")),
        116 to spec("나는 관계에서 어떻게 반응할까?", "대인관계 성향",
            "자기중심적 사고, 보상 선택과 감정 반응 등 대인관계 속 행동 경향을 돌아봅니다.",
            feature("자기 관점", "account"), feature("보상 선택", "esteem"),
            feature("감정 반응", "empathy"), feature("충동 조절", "loop")),
        118 to spec("요즘 내 마음은 어떤가요?", "기분 변화",
            "최근의 기분과 흥미, 생활 리듬과 일상에서 느끼는 변화를 돌아보는 문항입니다.",
            feature("기분·흥미", "mood"), feature("생활 리듬", "sleep"),
            feature("자기평가", "esteem"), feature("관계·일상", "social")),
        119 to spec("걱정이 많아질 때 나는?", "불안·걱정",
            "걱정이 이어지는 상황과 긴장, 감정 변화가 일상에 미치는 영향을 살펴봅니다.",
            feature("걱정", "loop"), feature("긴장", "anxiety"),
            feature("감정 반응", "expression"), feature("회피", "social")),
        120 to spec("반복되는 생각과 행동은?", "강박적 반응",
            "반복되는 확인, 불편한 생각, 정돈과 청결에 대한 개인의 경험을 돌아봅니다.",
            feature("청결 부담", "home"), feature("확인 행동", "nav_test"),
            feature("반복 생각", "loop"), feature("정돈 습관", "book")),
        121 to spec("사람들 앞에서 어떤 기분일까?", "사회적 긴장",
            "대화와 발표, 타인의 시선에 대한 긴장과 회피 경험을 살펴봅니다.",
            feature("타인의 시선", "account"), feature("대화 긴장", "social"),
            feature("발표 부담", "expression"), feature("회피 반응", "anxiety")),
        122 to spec("가까운 관계가 편안한가요?", "애착 패턴",
            "가까운 사람과의 관계에서 느끼는 친밀감, 거리감과 불안에 대한 경험을 돌아봅니다.",
            feature("친밀감", "attachment"), feature("관계 불안", "anxiety"),
            feature("거리감", "social"), feature("관계 맥락", "account")),
        123 to spec("나는 나를 어떻게 바라볼까?", "자존감",
            "자신을 대하는 태도, 자기 신뢰와 실수나 외부 평가에 반응하는 방식을 살펴봅니다.",
            feature("자기 수용", "account"), feature("자기 신뢰", "esteem"),
            feature("실수 대응", "loop"), feature("외부 평가", "social")),
        124 to spec("스트레스에 어떻게 대처할까?", "스트레스",
            "일상의 부담, 통제감, 회복을 돕는 자원과 긴장의 영향을 돌아봅니다.",
            feature("부담감", "stress"), feature("통제감", "settings"),
            feature("회복 여지", "sleep"), feature("일상 영향", "home")),
        125 to spec("내 에너지는 충분한가요?", "번아웃",
            "지속적인 역할에서 느끼는 소진과 참여, 집중 및 감정 조절 경험을 살펴봅니다.",
            feature("소진감", "burnout"), feature("참여 변화", "social"),
            feature("집중", "adhd"), feature("감정 조절", "expression")),
        126 to spec("나의 수면 패턴은?", "수면",
            "잠들기와 수면 유지, 수면 환경 및 낮 동안의 회복감을 돌아봅니다.",
            feature("수면 유지", "sleep"), feature("생활 리듬", "loop"),
            feature("회복감", "mood"), feature("낮 활동", "adhd")),
        127 to spec("음주가 일상에 어떤 영향을 줄까?", "음주 습관",
            "음주의 상황과 빈도, 조절 경험 및 이후 생활의 변화를 살펴보는 문항입니다.",
            feature("빈도", "drink"), feature("음주 상황", "social"),
            feature("조절 경험", "loop"), feature("생활 영향", "home")),
        128 to spec("나의 식사 습관은 어떤가요?", "식습관",
            "식사 리듬, 몸의 신호와 감정·생활 환경의 관련 경험을 돌아봅니다.",
            feature("식사 리듬", "food"), feature("감정", "mood"),
            feature("생활 환경", "home"), feature("조절 경험", "loop")),
        129 to spec("갑작스러운 불안에 어떻게 반응할까?", "공황 반응",
            "갑작스러운 불안과 신체감각, 걱정 및 일상 속 대처 경험을 살펴봅니다.",
            feature("신체 반응", "panic"), feature("걱정", "anxiety"),
            feature("회피 경험", "social"), feature("회복", "sleep")),
        130 to spec("힘든 경험 후 마음은 어떻게 변할까?", "외상 후 반응",
            "힘든 경험 이후 기억, 감정과 관계 및 일상에서 느낀 반응을 살펴봅니다.",
            feature("기억 반응", "trauma"), feature("거리두기", "social"),
            feature("감정 변화", "expression"), feature("긴장 영향", "stress")),
        131 to spec("기분과 에너지는 어떻게 달라질까?", "기분·에너지 변화",
            "기분과 활동, 수면 욕구 및 선택이 변화하는 시기의 경험을 돌아봅니다.",
            feature("기분 변화", "bipolar"), feature("활동 속도", "adhd"),
            feature("선택 변화", "loop"), feature("지속·영향", "nav_test")),
        132 to spec("감정과 관계에서 나는?", "경계선 성격 특성",
            "가까운 관계에서 감정을 정리하는 방식에 관한 임시 문항으로 화면을 확인합니다.",
            feature("감정·관계", "bpd"), feature("문항 응답", "nav_test"),
            feature("응답 요약", "book"), feature("리포트", "account")),
        133 to spec("나는 감정을 어떻게 표현할까?", "감정 표현",
            "기쁨과 속상함을 말로 전하는 방식에 관한 임시 문항으로 화면을 확인합니다.",
            feature("감정 표현", "expression"), feature("문항 응답", "nav_test"),
            feature("응답 요약", "book"), feature("리포트", "account")),
        134 to spec("다른 사람의 마음을 어떻게 이해할까?", "공감 능력",
            "다른 사람의 감정에 귀 기울이는 방식에 관한 임시 문항으로 화면을 확인합니다.",
            feature("마음 이해", "empathy"), feature("문항 응답", "nav_test"),
            feature("응답 요약", "book"), feature("리포트", "account")),
        135 to spec("변화에 어떻게 적응하는 편일까?", "자폐 스펙트럼 특성",
            "일정과 환경 변화에 대한 선호에 관한 임시 문항으로 화면을 확인합니다.",
            feature("환경 선호", "sensory"), feature("문항 응답", "nav_test"),
            feature("응답 요약", "book"), feature("리포트", "account"))
    )
    fun entry(route: Int): AssessmentIntroSpec = entries.getValue(route)
}

@Composable
private fun AssessmentHeroVector(art: String, accent: Color) {
    val n = NeonAssessmentDesign
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val heroHeight = when {
            maxWidth < 275.dp -> 142.dp
            maxWidth < 340.dp -> 174.dp
            else -> 208.dp
        }
        Box(Modifier.fillMaxWidth().height(heroHeight), contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width; val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas
                val c = center
                val ambient = h*.62f
                drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = .21f),
                    n.blue.copy(alpha = .08f), Color.Transparent), c, ambient), ambient, c)
                fun orbit(angle: Float, offset: Float, color: Color) {
                    rotate(angle, c) {
                        val width = w*.91f
                        val height = h*.43f
                        val top = Offset(c.x-width/2, c.y-height/2+offset)
                        val size = Size(width,height)
                        drawOval(color.copy(alpha=.07f), top, size, style=Stroke(11.dp.toPx()))
                        drawOval(color.copy(alpha=.14f), top, size, style=Stroke(4.dp.toPx()))
                        drawOval(Brush.horizontalGradient(listOf(color.copy(alpha=.88f),
                            n.blue.copy(alpha=.18f), n.violet.copy(alpha=.30f), color.copy(alpha=.76f)),
                            startX=top.x,endX=top.x+width), top, size, style=Stroke(1.4.dp.toPx()))
                        drawArc(Brush.horizontalGradient(listOf(color, n.blue.copy(alpha=.25f),
                            Color.Transparent), startX=top.x, endX=top.x+width),
                            15f, 148f, false, top,size,style=Stroke(2.dp.toPx(),cap=StrokeCap.Round))
                    }
                }
                orbit(-17f,h*.04f,accent)
                orbit(17f,h*.08f,n.blue.copy(alpha=.55f))
                // Small highlights mark the orbit, never a numerical/status signal.
                val nodes = listOf(Offset(w*.13f,h*.63f), Offset(w*.84f,h*.28f),
                    Offset(w*.78f,h*.77f), Offset(w*.25f,h*.19f))
                nodes.forEachIndexed { i, point ->
                    val r = if (i%2==0) 2.7.dp.toPx() else 1.7.dp.toPx()
                    drawCircle(Brush.radialGradient(listOf(accent.copy(alpha=.38f),Color.Transparent),
                        point,r*4),r*4,point)
                    drawCircle(if(i%2==0) n.ink else accent,r,point)
                }
            }
            // Reuse each of the 21 unique native vector shapes, with an enlarged luminous hero treatment.
            NeonSymbol(art, Modifier.size(heroHeight * .96f), tint = accent)
        }
    }
}

@Composable
private fun IntroFeatureCard(feature: AssessmentIntroFeature, accent: Color, modifier: Modifier) {
    val n = NeonAssessmentDesign
    val shape = RoundedCornerShape(11.dp)
    Column(modifier.heightIn(min = 72.dp).clip(shape)
        .background(Brush.verticalGradient(listOf(n.surfaceSoft.copy(alpha=.86f),n.background.copy(alpha=.82f))))
        .border(1.dp, Brush.verticalGradient(listOf(accent.copy(alpha=.68f),n.outline)),shape)
        .padding(horizontal=3.dp,vertical=8.dp),
        horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.Center) {
        NeonSymbol(feature.art, Modifier.size(30.dp), tint=n.ink)
        Spacer(Modifier.height(3.dp))
        Text(feature.label, color=n.ink, fontWeight=FontWeight.SemiBold,
            fontSize=11.sp,lineHeight=15.sp,textAlign=TextAlign.Center)
    }
}

/** Compact B-reference composition: hero, short question, name, description and four actual topic cards. */
@Composable
internal fun AssessmentIntroShowcase(route: Int) {
    val n = NeonAssessmentDesign
    val spec = AssessmentIntroCatalog.entry(route)
    val art=assessmentArt(route)
    val accent=n.accent(art)
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(7.dp)) {
        AssessmentHeroVector(art,accent)
        Text(spec.headline,color=n.ink,fontSize=20.sp,lineHeight=26.sp,
            fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
        Text(spec.name,color=n.ink,fontSize=26.sp,lineHeight=33.sp,
            fontWeight=FontWeight.ExtraBold,textAlign=TextAlign.Center)
        Text(spec.description,modifier=Modifier.padding(horizontal=5.dp),
            color=n.muted,fontSize=13.sp,lineHeight=19.sp,textAlign=TextAlign.Center)
        Spacer(Modifier.height(2.dp))
        val largeText=LocalDensity.current.fontScale>1.2f
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (maxWidth<300.dp || largeText) 2 else 4
            Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                spec.features.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        row.forEach { feature -> IntroFeatureCard(feature,accent,Modifier.weight(1f).fillMaxHeight()) }
                    }
                }
            }
        }
    }
}

/** Compact required information remains before the start button. */
@Composable
internal fun AssessmentIntroDetails(questionLabel: String, guidance: String, notice: String, accent: Color) {
    val n=NeonAssessmentDesign
    Column(Modifier.fillMaxWidth().padding(horizontal=3.dp),
        verticalArrangement=Arrangement.spacedBy(4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        Text(questionLabel,color=accent,fontSize=13.sp,lineHeight=17.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
        if (guidance.isNotBlank()) Text(guidance,color=n.ink,fontSize=12.sp,lineHeight=17.sp,textAlign=TextAlign.Center)
        if (notice.isNotBlank()) Text(notice,color=n.muted,fontSize=11.sp,lineHeight=16.sp,textAlign=TextAlign.Center)
    }
}

/** Only the start-page primary button uses this larger pill; its original action is passed unchanged. */
@Composable
internal fun AssessmentIntroStartButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val n=NeonAssessmentDesign
    val shape=RoundedCornerShape(32.dp)
    val brush=if(enabled) Brush.horizontalGradient(listOf(n.cyan,Color(0xFF78DBFF),n.violet))
        else Brush.horizontalGradient(listOf(n.surfaceSoft,n.surface))
    Button(onClick=onClick,enabled=enabled,modifier=Modifier.fillMaxWidth().heightIn(min=60.dp)
        .clip(shape).background(brush).border(1.dp,if(enabled)Color.White.copy(alpha=.55f) else n.outline,shape),
        shape=shape, contentPadding=PaddingValues(horizontal=17.dp,vertical=12.dp),
        colors=ButtonDefaults.buttonColors(containerColor=Color.Transparent,contentColor=n.background,
            disabledContainerColor=Color.Transparent,disabledContentColor=n.muted)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Spacer(Modifier.width(18.dp))
            Text(label,modifier=Modifier.weight(1f),textAlign=TextAlign.Center,
                fontSize=17.sp,lineHeight=22.sp,fontWeight=FontWeight.ExtraBold)
            Canvas(Modifier.size(18.dp)) {
                val color=if(enabled)n.background else n.muted
                val sw=2.3.dp.toPx()
                drawLine(color,Offset(size.width*.34f,size.height*.22f),Offset(size.width*.65f,size.height*.5f),sw,cap=StrokeCap.Round)
                drawLine(color,Offset(size.width*.65f,size.height*.5f),Offset(size.width*.34f,size.height*.78f),sw,cap=StrokeCap.Round)
            }
        }
    }
}
