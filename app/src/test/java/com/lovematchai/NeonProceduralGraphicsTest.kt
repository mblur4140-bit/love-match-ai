// App page: 홈(0), 내 리포트(11), ACTIVE 검사 결과 표지
package com.lovematchai

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.hypot

class NeonProceduralGraphicsTest {
    @Test fun contoursAreDeterministicDistinctAndBounded() {
        val paths=reportContourPaths(0x12345678)
        assertEquals(paths,reportContourPaths(0x12345678))
        assertNotEquals(paths,reportContourPaths(0x12345679))
        assertEquals(12,paths.size)
        assertTrue(paths.all { it.size==120 })
        for(seed in listOf(0,1,-1,Int.MIN_VALUE,Int.MAX_VALUE,0x12345678)) {
            val shape=reportContourPaths(seed)
            assertTrue(shape.flatten().all { it.x.isFinite() && it.y.isFinite() && it.x in 0f..1f && it.y in 0f..1f })
            for(i in 0 until shape.lastIndex) for (j in shape[i].indices) {
                val p=shape[i][j]; val q=shape[i+1][j]
                assertTrue(hypot(p.x-.5f,p.y-.5f)<hypot(q.x-.5f,q.y-.5f))
            }
        }
    }

    @Test fun orbitUsesVisibleCategoryDenominatorsWithoutInventedScores() {
        val bands=categoryOrbitBands(listOf(
            AssessmentCategoryProgress("성격과 관계",2,3),
            AssessmentCategoryProgress("숨김",0,0),
            AssessmentCategoryProgress("마음 건강",0,4),
            AssessmentCategoryProgress("생활 습관",3,3)
        ))
        assertEquals(listOf("성격과 관계","마음 건강","생활 습관"),bands.map { it.title })
        assertEquals(2f/3f,bands[0].fraction,0.0001f)
        assertEquals(0f,bands[1].fraction,0f)
        assertEquals(1f,bands[2].fraction,0f)
        assertTrue(bands.zipWithNext().all { (a,b) -> a.radius>b.radius })
        assertTrue(categoryOrbitBands(emptyList()).isEmpty())
        assertEquals(0.31f,categoryOrbitBands(listOf(AssessmentCategoryProgress("생활 습관",1,1))).single().radius,0f)
    }
}
