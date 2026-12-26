// App page: 홈(0), 검사 허브(117), 내 리포트(11), 검사 기록 비교(136)
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class AssessmentJourneyTest {
    private fun record(id:String,route:Int,time:Long,preview:Boolean=false,sample:Boolean=false,answered:Int=3,
        sections:List<ArchivedReportSection> = emptyList())=ArchivedAssessmentReport(
        id,route,AssessmentMenuCatalog.entry(route).title,assessmentArt(route),time,answered,3,preview,sample,
        "요약","private-answer-sentinel","전문","private-professional",sections,"참고")

    @Test fun nextAssessmentUsesVisibleFeaturedOrderAndDoesNotRecommendUnavailableDraft() {
        val visibility=AssessmentVisibility(setOf(114,115,118,119),listOf(118,115,114,119))
        val completed=assessmentCompletedRoutes(visibility,listOf(
            record("a",115,1),record("b",115,2),record("hidden",116,3),
            record("sample",114,4,sample=true),record("draft",118,5,preview=true)),false)
        assertEquals(setOf(115),completed)
        assertEquals(114,nextVisibleAssessment(visibility,completed,false))
        assertEquals(118,nextVisibleAssessment(visibility,completed,true))
        assertNull(nextVisibleAssessment(visibility,setOf(114,115),false))
        val debug=assessmentCompletedRoutes(visibility,listOf(record("draft",118,5,preview=true,answered=0)),true)
        assertEquals(setOf(118),debug)
    }

    @Test fun catalogSearchAndCompletionFilterUseOnlyVisibleRoutes() {
        val visibility=AssessmentVisibility(setOf(114,115,118),listOf(114,118,115))
        val candidates=listOf(114,115,118,119,114,136)
        assertEquals(listOf(114),filteredAssessmentRoutes(candidates,visibility,setOf(114),"nbti",AssessmentDiscoveryFilter.ALL))
        assertEquals(listOf(115),filteredAssessmentRoutes(candidates,visibility,setOf(114),"주의력",AssessmentDiscoveryFilter.INCOMPLETE))
        assertEquals(listOf(118),filteredAssessmentRoutes(candidates,visibility,setOf(114),"마음 건강",AssessmentDiscoveryFilter.ALL))
        assertEquals(listOf(114),filteredAssessmentRoutes(candidates,visibility,setOf(114),"",AssessmentDiscoveryFilter.COMPLETE))
        assertTrue(filteredAssessmentRoutes(candidates,visibility,setOf(114),"걱정",AssessmentDiscoveryFilter.ALL).isEmpty())
    }

    @Test fun archiveFilteringPreservesKindAndNeverSearchesPrivateProse() {
        val first=record("first",114,1)
        val latest=record("latest",115,2)
        val records=listOf(first,latest)
        assertEquals(listOf("latest:GENERAL","latest:PROFESSIONAL","first:GENERAL","first:PROFESSIONAL"),filteredArchiveCards(records,"",ArchiveKindFilter.ALL).map{it.key})
        assertEquals(listOf("first:PROFESSIONAL"),filteredArchiveCards(records,"NBti",ArchiveKindFilter.PROFESSIONAL).map{it.key})
        assertEquals(listOf("latest:GENERAL"),filteredArchiveCards(records,"ADHD",ArchiveKindFilter.GENERAL).map{it.key})
        assertTrue(filteredArchiveCards(records,"private-answer-sentinel",ArchiveKindFilter.ALL).isEmpty())
    }

    @Test fun comparisonGroupsNeverMixTestsSamplesIncompleteOrDuplicateAttempts() {
        val a=record("a",114,1)
        val b=record("b",114,2)
        val sample=record("sample",114,5,sample=true)
        val incomplete=record("partial",114,6,answered=2)
        val other=record("x",115,4)
        val d1=record("d1",118,7,preview=true,answered=0)
        val d2=record("d2",118,8,preview=true)
        val all=listOf(a,a,b,sample,incomplete,other,d1,d2)
        val groups=assessmentComparisonGroups(all,false)
        assertEquals(listOf(114),groups.map{it.route})
        assertEquals(listOf("b","a"),groups.single().records.map{it.id})
        val pair=requireNotNull(chooseComparisonPair(groups.single(),null,null))
        assertEquals("a",pair.baseline.id)
        assertEquals("b",pair.comparison.id)
        val conflict=requireNotNull(chooseComparisonPair(groups.single(),"b","b"))
        assertNotEquals(conflict.baseline.id,conflict.comparison.id)
        assertEquals(setOf(114,118),assessmentComparisonGroups(all,true).map{it.route}.toSet())
        assertTrue(assessmentComparisonGroups(listOf(a,a),true).isEmpty())
    }

    @Test fun comparisonUsesOnlyCommonGeneralReportData() {
        fun axis(key:String,mean:String)=ArchivedReportSection(key,3,3,commonLines=listOf("자기보고 선택 방향 · "+mean))
        val a=record("a",114,1,sections=listOf(axis("EI","2"),axis("TF","1")))
        val b=record("b",114,2,sections=listOf(axis("EI","-2"),axis("JP","0")))
        val axes=comparedPreferences(AssessmentRecordPair(a,b))
        assertEquals(listOf("EI"),axes.map{it.baseline.key})
        assertEquals(0f,axes.single().baseline.position,.0001f)
        assertEquals(1f,axes.single().comparison.position,.0001f)
        val adhdA=record("aa",115,1,sections=listOf(ArchivedReportSection("주의",1,1,signal=1.0)))
        val adhdB=record("bb",115,2,sections=listOf(ArchivedReportSection("주의",1,1,signal=3.0)))
        val signals=comparedSignals(AssessmentRecordPair(adhdA,adhdB))
        assertEquals(1.0,signals.single().baseline.mean,.0001)
        assertEquals(3.0,signals.single().comparison.mean,.0001)
        assertTrue(comparedPreferences(AssessmentRecordPair(a,adhdB)).isEmpty())
        assertTrue(comparedSignals(AssessmentRecordPair(adhdA,b)).isEmpty())
    }
}


class AssessmentSnapshotAppendGuardTest {
    @Test fun firstSnapshotWriteStartsWithAnEmptyArchive() {
        val result = AssessmentSnapshotStore.recordsBeforeAppend(null) {
            fail("A missing archive must not be decoded")
            null
        }
        assertNotNull(result)
        assertTrue(result!!.isEmpty())
    }

    @Test fun unreadableExistingSnapshotArchiveBlocksAppend() {
        val result = AssessmentSnapshotStore.recordsBeforeAppend("unsupported-or-corrupt") { null }
        assertNull(result)
    }

    @Test fun readableExistingSnapshotArchiveIsRetainedForAppend() {
        var decodedRaw: String? = null
        val result = AssessmentSnapshotStore.recordsBeforeAppend("valid-existing-archive") { raw ->
            decodedRaw = raw
            emptyList()
        }
        assertEquals("valid-existing-archive", decodedRaw)
        assertNotNull(result)
        assertTrue(result!!.isEmpty())
    }
}
