package com.develotter.calendarview.kmpsample

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SampleLayoutTest {
    @Test
    fun gridKeepsFullRowsAndAShorterLastRow() {
        assertEquals(listOf(0..2, 3..4), sampleGridRows(itemCount = 5, columns = 3))
        assertEquals(listOf(0..2, 3..5), sampleGridRows(itemCount = 6, columns = 3))
    }

    @Test
    fun gridClampsColumnsAndHandlesEmptyInput() {
        assertEquals(listOf(0..0, 1..1), sampleGridRows(itemCount = 2, columns = 0))
        assertEquals(listOf(0..1), sampleGridRows(itemCount = 2, columns = 5))
        assertTrue(sampleGridRows(itemCount = 0, columns = 3).isEmpty())
        assertTrue(sampleGridRows(itemCount = -1, columns = 3).isEmpty())
    }

    @Test
    fun gridRowsCoverEveryIndexExactlyOnce() {
        val indices = sampleGridRows(itemCount = 11, columns = 4).flatMap { it.toList() }
        assertEquals((0 until 11).toList(), indices)
    }
}
