// App page: 21개 검사 벡터 작품·홈 진척 계기·내 리포트 분야별 원형 진척
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test

class NeonSignatureArtworkTest {
    /** Check every master in a pure JVM test before Android's PathParser draws it. */
    private fun assertPathSyntax(path:String) {
        val tokens=Regex("[A-Z]|-?\\d+(?:\\.\\d+)?").findAll(path).map{it.value}.toList()
        assertEquals(path.replace(Regex("\\s+"),""),tokens.joinToString(""))
        assertEquals("M",tokens.first())
        var i=0
        while(i<tokens.size) {
            val command=tokens[i++]
            val count=when(command) {
                "M","L","T" -> 2
                "Q" -> 4
                "C" -> 6
                "A" -> 7
                "Z" -> 0
                else -> throw AssertionError("Unknown command "+command)
            }
            assertTrue("Incomplete command "+command,i+count<=tokens.size)
            val values=(0 until count).map{tokens[i+it].toFloat()}
            assertTrue(values.all{it.isFinite() && it in -240f..240f})
            if(command=="A") {
                assertTrue(values[0]>0 && values[1]>0)
                assertTrue(values[3] in listOf(0f,1f) && values[4] in listOf(0f,1f))
            }
            i+=count
        }
    }

    @Test fun allTwentyOneAssessmentMastersAreOriginalMultiPassAndValid() {
        val all=SignatureArtworkCatalog.entries
        assertEquals(Theme2Routes.assessmentRoutes.map(::assessmentArt).toSet(),all.keys)
        assertEquals(21,all.size)
        assertEquals(21,all.values.map{it.bodies+it.facets+it.traces}.distinct().size)
        all.forEach{(art,spec)->
            assertEquals(art,spec.art)
            assertTrue(spec.bodies.isNotEmpty() && spec.facets.isNotEmpty() && spec.traces.isNotEmpty())
            assertTrue(spec.bodies.all{it.trim().endsWith("Z")})
            assertTrue(spec.nodes.isNotEmpty() && spec.nodes.all{it.first in 0..240 && it.second in 0..240})
            assertTrue(spec.orbitTilt in -45f..45f)
            (spec.bodies+spec.facets+spec.traces).forEach(::assertPathSyntax)
        }
        assertNull(SignatureArtworkCatalog.get("settings"))
    }

    @Test fun cachedSegmentModelPreservesPartialCellsAndBoundaries() {
        assertEquals(0f,neonSegmentFill(0f,4,0),0f)
        assertEquals(1f,neonSegmentFill(.375f,4,0),0f)
        assertEquals(.5f,neonSegmentFill(.375f,4,1),.0001f)
        assertEquals(0f,neonSegmentFill(.375f,4,2),0f)
        assertEquals(1f,neonSegmentFill(1f,21,20),0f)
        assertEquals(0f,neonSegmentFill(Float.NaN,21,0),0f)
        assertEquals(0f,neonSegmentFill(1f,21,21),0f)
        assertEquals(9.45f,(0 until 21).sumOf{neonSegmentFill(.45f,21,it).toDouble()}.toFloat(),.0001f)
    }

    @Test fun categoryDialCellsExactlyReflectVisibleTotalsAndActualCompletion() {
        val groups=listOf(
            AssessmentCategoryProgress("성격과 관계",2,3),
            AssessmentCategoryProgress("주의력과 행동",0,2),
            AssessmentCategoryProgress("마음 건강",4,4),
            AssessmentCategoryProgress("생활 습관",0,0)
        )
        val cells=archiveDialCells(groups)
        assertEquals(9,cells.size)
        assertEquals(6,cells.count{it.filled})
        assertEquals(listOf(3,2,4),cells.groupBy{it.category}.values.map{it.size})
        assertEquals(listOf(2,0,4),cells.groupBy{it.category}.values.map{group->group.count{it.filled}})
        assertTrue(cells.all{it.sweep>0f})
        assertTrue(cells.zipWithNext().all{(a,b)->a.start+a.sweep<b.start})
        assertTrue(cells.first().start>=-90f && cells.last().start+cells.last().sweep<=270f)
        assertTrue(archiveDialCells(emptyList()).isEmpty())
    }
}
