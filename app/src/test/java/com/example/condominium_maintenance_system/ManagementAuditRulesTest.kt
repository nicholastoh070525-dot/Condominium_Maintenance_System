package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.ManagementAuditRules
import org.junit.Assert.assertEquals
import org.junit.Test

class ManagementAuditRulesTest {
    @Test
    fun reviewedByTextShowsManagementName() {
        assertEquals(
            "Reviewed by: Nicholas Toh",
            ManagementAuditRules.reviewedByText("Nicholas Toh")
        )
    }

    @Test
    fun completedByTextShowsManagementName() {
        assertEquals(
            "Completed by: Aina Lim",
            ManagementAuditRules.completedByText("Aina Lim")
        )
    }

    @Test
    fun missingHistoricalActorShowsNotRecorded() {
        assertEquals(
            "Reviewed by: Not recorded",
            ManagementAuditRules.reviewedByText(null)
        )
        assertEquals(
            "Completed by: Not recorded",
            ManagementAuditRules.completedByText(" ")
        )
    }
}
