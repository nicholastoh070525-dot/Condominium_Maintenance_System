package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.ui.components.SegmentedTabMetrics
import org.junit.Assert.assertEquals
import org.junit.Test

class SegmentedTabMetricsTest {
    @Test
    fun selectedTabMovesIndicatorAcrossEqualSegments() {
        assertEquals(0f, SegmentedTabMetrics.indicatorOffset(0, 2, 100f, 4f))
        assertEquals(104f, SegmentedTabMetrics.indicatorOffset(1, 2, 100f, 4f))
    }
}
