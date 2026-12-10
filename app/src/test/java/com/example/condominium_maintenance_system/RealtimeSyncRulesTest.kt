package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.remote.RealtimeSyncRules
import org.junit.Assert.assertEquals
import org.junit.Test

class RealtimeSyncRulesTest {
    @Test
    fun realtimePlanIncludesEverySharedManagementAndResidentDataArea() {
        assertEquals(
            setOf(
                "condotrack_visitor_requests",
                "condotrack_facility_bookings",
                "condotrack_facilities",
                "condotrack_maintenance_requests",
                "condotrack_maintenance_tasks",
                "condotrack_bills",
                "condotrack_payments",
                "condotrack_profiles",
                "condotrack_announcements",
                "condotrack_lost_found_items",
                "condotrack_lost_found_comments",
                "condotrack_notifications"
            ),
            RealtimeSyncRules.tables.toSet()
        )
    }
}
