// App page: 검사 기록 비교(136) — 내 리포트의 일반 기록 비교
package com.lovematchai

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class AssessmentComparisonGroup(val route:Int,val records:List<ArchivedAssessmentReport>)

/** Compare only two genuinely completed non-sample attempts of the same test.
 * Test-mode drafts remain test-mode and are not persisted by this screen.
 */
internal fun assessmentComparisonGroups(records:List<ArchivedAssessmentReport>,includeTests:Boolean):List<AssessmentComparisonGroup> =
    records.asSequence().filter { assessmentArchiveCanPersist(it) || (includeTests && assessmentArchiveTestCompletion(it)) }
        .distinctBy { it.id }.groupBy { it.route }.mapNotNull { (route,group) ->
            if(group.size<2) null else AssessmentComparisonGroup(route,group.sortedWith(
                compareByDescending<ArchivedAssessmentReport>{it.createdAt}.thenBy { it.id }))
        }.sortedByDescending { it.records.first().createdAt }

internal data class AssessmentRecordPair(val baseline:ArchivedAssessmentReport,val comparison:ArchivedAssessmentReport)
internal fun chooseComparisonPair(group:AssessmentComparisonGroup,baselineId:String?,comparisonId:String?):AssessmentRecordPair? {
    val records=group.records.filter { it.route==group.route }.distinctBy { it.id }
    if(records.size<2) return null
    val comparison=records.firstOrNull{it.id==comparisonId} ?: records.first()
    val baseline=records.firstOrNull{it.id==baselineId && it.id!=comparison.id}
        ?: records.first { it.id!=comparison.id }
    return AssessmentRecordPair(baseline,comparison)
}

internal data class ComparedPreference(val baseline:ReportPreferenceAxis,val comparison:ReportPreferenceAxis)
internal fun comparedPreferences(pair:AssessmentRecordPair):List<ComparedPreference> {
    if(pair.baseline.route!=pair.comparison.route) return emptyList()
    val second=reportPreferenceAxes(pair.comparison).associateBy { it.key }
    return reportPreferenceAxes(pair.baseline).mapNotNull{ a -> second[a.key]?.let{ ComparedPreference(a,it) } }
}
internal data class ComparedSignal(val baseline:ReportResponseSignal,val comparison:ReportResponseSignal)
internal fun comparedSignals(pair:AssessmentRecordPair):List<ComparedSignal> {
    if(pair.baseline.route!=pair.comparison.route) return emptyList()
    val second=reportResponseSignals(pair.comparison).associateBy { it.title }
    return reportResponseSignals(pair.baseline).mapNotNull{ a -> second[a.title]?.let{ ComparedSignal(a,it) } }
}

private fun compareDate(time:Long)=SimpleDateFormat("yyyy.MM.dd HH:mm:ss",Locale.getDefault()).format(Date(time))

@Composable
private fun ComparisonDropdown(label:String, selected:String, options:List<Pair<String,String>>, onSelect:(String)->Unit) {
    val n=NeonAssessmentDesign
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Text(label,color=n.muted,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(onClick={open=true},modifier=Modifier.fillMaxWidth().heightIn(min=50.dp),
                border=androidx.compose.foundation.BorderStroke(1.dp,n.outline)) {
                Text(selected,color=n.ink,modifier=Modifier.weight(1f),fontSize=13.sp,textAlign=TextAlign.Start)
                Text("⌄",color=n.cyan,fontSize=19.sp)
            }
            DropdownMenu(expanded=open,onDismissRequest={open=false},
                modifier=Modifier.heightIn(max=330.dp)) {
                options.forEach{(id,name)->DropdownMenuItem(text={Text(name)},onClick={open=false;onSelect(id)})}
            }
        }
    }
}

@Composable
private fun ComparisonLegend() {
    val n=NeonAssessmentDesign
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(10.dp).background(n.cyan,CircleShape));Text("기준 기록",color=n.muted,fontSize=12.sp)
        }
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(10.dp).background(n.violet,CircleShape));Text("비교 기록",color=n.muted,fontSize=12.sp)
        }
    }
}

/** Two lanes avoid covering one another when identical stored positions are selected. */
@Composable
private fun ComparisonSpectrum(axis:ComparedPreference) {
    val n=NeonAssessmentDesign
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Text(axis.baseline.title,color=n.ink,fontSize=15.sp,fontWeight=FontWeight.Bold)
        Canvas(Modifier.fillMaxWidth().height(48.dp).semantics {
            contentDescription=axis.baseline.title+" · 기준 "+axis.baseline.direction+" · 비교 "+axis.comparison.direction
        }) {
            val margin=9.dp.toPx()
            val length=(size.width-margin*2).coerceAtLeast(0f)
            val h=5.dp.toPx()
            fun track(pos:Float,y:Float,color:Color){
                drawRoundRect(Brush.horizontalGradient(listOf(n.cyan.copy(alpha=.42f),n.outline,n.violet.copy(alpha=.42f))),
                    Offset(margin,y-h/2),Size(length,h),CornerRadius(h/2,h/2))
                drawLine(n.muted,Offset(margin+length*.5f,y-6.dp.toPx()),Offset(margin+length*.5f,y+6.dp.toPx()),1.dp.toPx())
                val p=Offset(margin+length*pos,y)
                drawCircle(color.copy(alpha=.21f),10.dp.toPx(),p)
                drawCircle(color,5.5.dp.toPx(),p)
                drawCircle(n.ink,5.5.dp.toPx(),p,style=Stroke(1.dp.toPx()))
            }
            track(axis.baseline.position,size.height*.27f,n.cyan)
            track(axis.comparison.position,size.height*.73f,n.violet)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(axis.baseline.left,color=n.muted,fontSize=11.sp,modifier=Modifier.weight(1f))
            Text(axis.baseline.right,color=n.muted,fontSize=11.sp,textAlign=TextAlign.End,modifier=Modifier.weight(1f))
        }
        Text("기준: ${axis.baseline.direction}   ·   비교: ${axis.comparison.direction}",
            color=n.ink,fontSize=12.sp,lineHeight=18.sp)
    }
}

@Composable
private fun ComparisonMeter(label:String,caption:String,fraction:Float,color:Color) {
    val n=NeonAssessmentDesign
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(label,color=n.muted,fontSize=12.sp,modifier=Modifier.weight(1f))
        Text(caption,color=color,fontSize=12.sp,fontWeight=FontWeight.Bold)
    }
    NeonVectorMeter(fraction,color,cells=20)
}

@Composable
private fun ComparisonData(pair:AssessmentRecordPair) {
    val n=NeonAssessmentDesign
    val axes=comparedPreferences(pair)
    val signals=comparedSignals(pair)
    NeonPanel(accent=n.cyan) {
        ComparisonLegend()
        when {
            axes.isNotEmpty()-> {
                Text("선호 스펙트럼 비교",color=n.ink,fontSize=19.sp,fontWeight=FontWeight.ExtraBold)
                Text("두 응답의 선택 방향을 나란히 비교합니다. 우열이나 성장 점수가 아닙니다.",color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                axes.forEachIndexed{i,a->if(i>0) HorizontalDivider(color=n.outline);ComparisonSpectrum(a)}
            }
            signals.isNotEmpty()-> {
                Text("자기보고 응답 비교",color=n.ink,fontSize=19.sp,fontWeight=FontWeight.ExtraBold)
                Text("같은 문항 영역의 자체 응답 평균(0–4)이며 증상 악화·호전이나 진단을 뜻하지 않습니다.",color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                signals.forEachIndexed{i,s->
                    if(i>0) HorizontalDivider(color=n.outline)
                    Text(s.baseline.title,color=n.ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
                    ComparisonMeter("기준",String.format(Locale.US,"%.2f / 4",s.baseline.mean),(s.baseline.mean/4).toFloat(),n.cyan)
                    ComparisonMeter("비교",String.format(Locale.US,"%.2f / 4",s.comparison.mean),(s.comparison.mean/4).toFloat(),n.violet)
                }
            }
            else -> {
                Text("응답 기록 비교",color=n.ink,fontSize=19.sp,fontWeight=FontWeight.ExtraBold)
                Text("응답 문항 수만 비교합니다. 개인의 성향이나 건강 상태 변화로 해석하지 않습니다.",color=n.muted,fontSize=12.sp,lineHeight=18.sp)
                val other=pair.comparison.sections.associateBy{it.title}
                pair.baseline.sections.forEach { a->
                    other[a.title]?.let{ b->
                        Text(a.title,color=n.ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
                        ComparisonMeter("기준","${a.answered} / ${a.total}",neonCompletionFraction(a.answered,a.total),n.cyan)
                        ComparisonMeter("비교","${b.answered} / ${b.total}",neonCompletionFraction(b.answered,b.total),n.violet)
                    }
                }
            }
        }
    }
}

@Composable
internal fun AssessmentComparisonScreen(session:AssessmentArchiveSession,onBack:()->Unit) {
    val n=NeonAssessmentDesign
    val groups=remember(session.records){assessmentComparisonGroups(session.records,BuildConfig.DEBUG)}
    var wantedRoute by rememberSaveable { mutableIntStateOf(-1) }
    var baselineId by rememberSaveable { mutableStateOf<String?>(null) }
    var comparisonId by rememberSaveable { mutableStateOf<String?>(null) }
    val group=groups.firstOrNull { it.route==wantedRoute } ?: groups.firstOrNull()
    val pair=group?.let { chooseComparisonPair(it,baselineId,comparisonId) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement=Arrangement.spacedBy(12.dp)) {
        if(session.loading) {
            Box(Modifier.fillMaxWidth().height(120.dp),contentAlignment=Alignment.Center){CircularProgressIndicator(color=n.cyan)}
        } else if(group==null || pair==null) {
            NeonServiceIntro("report_pro","같은 검사를 두 번 완료하면 일반 리포트에 기록된 결과를 비교할 수 있습니다.")
        } else {
            NeonPanel(accent=n.violet) {
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    NeonVectorMedallion(pair.comparison.art,Modifier.size(74.dp),n.cyan)
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text(pair.comparison.title,color=n.ink,fontSize=23.sp,lineHeight=30.sp,fontWeight=FontWeight.ExtraBold)
                        Text("${group.records.size}건의 동일 검사 기록",color=n.muted,fontSize=13.sp)
                        if(pair.comparison.preview || pair.baseline.preview) Text("테스트 기록 비교",color=n.violet,fontSize=12.sp,fontWeight=FontWeight.Bold)
                    }
                }
                HorizontalDivider(color=n.outline.copy(alpha=.65f))
                ComparisonDropdown("검사 선택",pair.comparison.title,groups.map{it.route.toString() to "${it.records.first().title} · ${it.records.size}건"}){ value->
                    wantedRoute=value.toInt();baselineId=null;comparisonId=null
                }
                fun description(r:ArchivedAssessmentReport):String {
                    val index=group.records.indexOfFirst{it.id==r.id}
                    return "${compareDate(r.createdAt)} · ${group.records.size-index}회차"
                }
                ComparisonDropdown("기준 기록",description(pair.baseline),group.records.filter{it.id!=pair.comparison.id}.map{it.id to description(it)}){baselineId=it;comparisonId=pair.comparison.id}
                ComparisonDropdown("비교 기록",description(pair.comparison),group.records.filter{it.id!=pair.baseline.id}.map{it.id to description(it)}){comparisonId=it;baselineId=pair.baseline.id}
            }
            NeonPanel {
                Text("응답 범위",color=n.ink,fontSize=18.sp,lineHeight=25.sp,fontWeight=FontWeight.Bold)
                ComparisonMeter("기준","${pair.baseline.answered} / ${pair.baseline.total}",neonCompletionFraction(pair.baseline.answered,pair.baseline.total),n.cyan)
                ComparisonMeter("비교","${pair.comparison.answered} / ${pair.comparison.total}",neonCompletionFraction(pair.comparison.answered,pair.comparison.total),n.violet)
            }
            ComparisonData(pair)
            Text("일반 리포트에 기록된 값만 비교합니다. 검사 전문 리포트는 보관함의 기존 열람 정책을 적용합니다. 자체 문항은 표준화·임상 진단 도구가 아닙니다.",
                color=n.muted,fontSize=12.sp,lineHeight=19.sp)
        }
        if(session.warning) Text("일부 기록을 불러오지 못했을 수 있습니다.",color=n.muted,fontSize=12.sp)
        NeonAction("보관함으로 돌아가기",onBack,Modifier.fillMaxWidth())
    }
}
