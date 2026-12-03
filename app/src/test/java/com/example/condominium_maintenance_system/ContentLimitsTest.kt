package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.ContentLimits
import org.junit.Assert.assertEquals
import org.junit.Test

class ContentLimitsTest {
    @Test
    fun announcementLimitsAreSuitableForMobileCards() {
        assertEquals(80, ContentLimits.ANNOUNCEMENT_TITLE)
        assertEquals(2_000, ContentLimits.ANNOUNCEMENT_BODY)
    }

    @Test
    fun maintenanceLimitsStayWithinDatabaseFriendlySizes() {
        assertEquals(80, ContentLimits.MAINTENANCE_TITLE)
        assertEquals(800, ContentLimits.MAINTENANCE_DESCRIPTION)
        assertEquals(80, ContentLimits.MAINTENANCE_TECHNICIAN)
        assertEquals(1_500, ContentLimits.MAINTENANCE_REPORT)
        assertEquals(100, ContentLimits.MAINTENANCE_TASK_TITLE)
        assertEquals(60, ContentLimits.MAINTENANCE_LOCATION)
        assertEquals(800, ContentLimits.MAINTENANCE_TASK_NOTES)
    }
}
