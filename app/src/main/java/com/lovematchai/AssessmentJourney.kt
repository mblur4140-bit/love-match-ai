// App page: 홈(0), 검사 허브(117), 내 리포트(11), 검사 기록 비교(136)
package com.lovematchai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class AssessmentDiscoveryFilter(val label: String) {
    ALL("전체"), INCOMPLETE("미완료"), COMPLETE("완료")
}

internal fun assessmentCompletedRoutes(
    visibility: AssessmentVisibility, records: List<ArchivedAssessmentReport>, includeTests: Boolean
): Set<Int> = records.asSequence().filter {
    it.route in visibility.visible && (assessmentArchiveCanPersist(it) ||
        (includeTests && assessmentArchiveTestCompletion(it)))
}.map { it.route }.toSet()

/** Follow the operating user's featured order and then catalog order, never infer a medical need. */
internal fun nextVisibleAssessment(
    visibility: AssessmentVisibility, completed: Set<Int>, canPreview: Boolean
): Int? = (visibility.featured + visibility.categories().flatMap { it.second }).distinct().firstOrNull {
    it in visibility.visible && it in Theme2Routes.assessmentRoutes &&
        it !in completed && (it !in Theme2Routes.draftRoutes || canPreview)
}

private fun matchesCatalogQuery(route: Int, query: String): Boolean {
    if(query.isBlank()) return true
    val e=AssessmentMenuCatalog.entry(route)
    val category=Theme2Routes.testCategoryRoutes.firstOrNull { route in it.second }?.first.orEmpty()
    val haystack=listOf(e.title,e.featuredTitle,e.description,category).joinToString(" ")
    return query.trim().split(Regex("\\s+")).all { token -> haystack.contains(token,ignoreCase=true) }
}

internal fun filteredAssessmentRoutes(
    routes: List<Int>, visibility: AssessmentVisibility, completed: Set<Int>,
    query: String, filter: AssessmentDiscoveryFilter
): List<Int> = routes.distinct().filter { route ->
    route in visibility.visible && route in Theme2Routes.assessmentRoutes &&
        (when(filter) {
            AssessmentDiscoveryFilter.ALL -> true
            AssessmentDiscoveryFilter.INCOMPLETE -> route !in completed
            AssessmentDiscoveryFilter.COMPLETE -> route in completed
        }) && matchesCatalogQuery(route,query)
}

internal enum class ArchiveKindFilter(val label: String) { ALL("전체"), GENERAL("일반"), PROFESSIONAL("전문") }
internal fun filteredArchiveCards(records: List<ArchivedAssessmentReport>, query: String, filter: ArchiveKindFilter): List<AssessmentArchiveCard> =
    assessmentArchiveCards(records).filter { card ->
        val typeMatches=when(filter) {
            ArchiveKindFilter.ALL -> true
            ArchiveKindFilter.GENERAL -> card.kind==ArchiveReportKind.GENERAL
            ArchiveKindFilter.PROFESSIONAL -> card.kind==ArchiveReportKind.PROFESSIONAL
        }
        typeMatches && (query.isBlank() || query.trim().split(Regex("\\s+")).all { token ->
            card.report.title.contains(token,ignoreCase=true) ||
                (card.report.route in Theme2Routes.assessmentRoutes && matchesCatalogQuery(card.report.route,token))
        })
    }

/** Search for menu names, not report prose or private responses. */
@Composable
internal fun NeonCatalogSearch(value: String, onValueChange: (String)->Unit, label: String) {
    val n=NeonAssessmentDesign
    OutlinedTextField(value=value,onValueChange={ onValueChange(it.take(80)) },
        modifier=Modifier.fillMaxWidth(),singleLine=true,shape=RoundedCornerShape(15.dp),colors=neonInputColors(),
        label={Text(label)},leadingIcon={ NeonSymbol("search",Modifier.size(23.dp),tint=n.muted) },
        trailingIcon={
            if(value.isNotEmpty()) IconButton(onClick={onValueChange("")},
                modifier=Modifier.semantics { contentDescription="검색어 지우기" }) { Text("×",color=n.ink,fontSize=22.sp) }
        })
}

/** Compact home journey above the featured cards; no synthetic result or resume claim. */
@Composable
internal fun AssessmentHomeJourney(
    progress: AssessmentArchiveProgress, loading: Boolean, nextRoute: Int?,
    onAssessment:(Int)->Unit,onReports:()->Unit
) {
    val n=NeonAssessmentDesign
    if(progress.total<=0) return
    NeonPanel(accent=n.cyan) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            if(loading) Box(Modifier.size(84.dp),contentAlignment=Alignment.Center) {
                CircularProgressIndicator(Modifier.size(44.dp),color=n.cyan,strokeWidth=3.dp)
            } else NeonCategoryOrbit(progress,Modifier.size(92.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                Text("나의 검사 여정",color=n.ink,fontSize=17.sp,fontWeight=FontWeight.ExtraBold)
                if(loading) Text("검사 기록 확인 중",color=n.muted,fontSize=12.sp)
                else {
                    Text("${progress.completed} / ${progress.total}개 완료",color=n.cyan,fontSize=14.sp,fontWeight=FontWeight.Bold)
                    Text("궤도별 분야 진척도 · 내 기록에서 확인",color=n.muted,fontSize=11.sp,lineHeight=15.sp)
                    if(progress.testCompleted>0) Text("테스트 완료 ${progress.testCompleted}개 포함",color=n.muted,fontSize=11.sp)
                    if(nextRoute!=null) Text("다음 검사 · ${AssessmentMenuCatalog.entry(nextRoute).featuredTitle}",color=n.muted,fontSize=12.sp,lineHeight=17.sp)
                    else Text(if(progress.completed==progress.total) "공개 검사 완료" else "현재 진행 가능한 미완료 검사 없음",color=n.muted,fontSize=12.sp)
                }
            }
        }
        if(!loading) {
            NeonVectorMeter(progress.fraction,n.cyan,cells=progress.total)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically) {
                if(nextRoute!=null) {
                    NeonAction("다음 검사",{onAssessment(nextRoute)},Modifier.weight(1.2f))
                    OutlinedButton(onClick=onReports,modifier=Modifier.weight(1f).heightIn(min=52.dp)) {
                        Text("내 기록",color=n.ink)
                    }
                } else NeonAction("내 리포트 보기",onReports,Modifier.fillMaxWidth())
            }
        }
    }
}
