package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.VisitorHistoryRules
import com.example.condominium_maintenance_system.data.model.VisitorRequest
import org.junit.Assert.assertEquals
import org.junit.Test

class VisitorHistoryRulesTest {
    private val visitors = listOf(
        visitor("pending", "PENDING", "2026-12-02T08:00:00Z"),
        visitor("approved", "APPROVED", "2026-12-02T09:00:00Z"),
        visitor("completed", "COMPLETE", "2026-12-02T10:00:00Z"),
        visitor("rejected", "REJECTED", "2026-12-02T11:00:00Z")
    )

    @Test
    fun activeContainsOnlyPendingAndApprovedRequests() {
        assertEquals(
            listOf("approved", "pending"),
            VisitorHistoryRules.active(visitors).map(VisitorRequest::id)
        )
    }

    @Test
    fun historyContainsTerminalRequestsNewestFirst() {
        assertEquals(
            listOf("rejected", "completed"),
            VisitorHistoryRules.history(visitors).map(VisitorRequest::id)
        )
    }

    private fun visitor(
        id: String,
        status: String,
        updatedAt: String
    ) = VisitorRequest(
        id = id,
        name = "Visitor $id",
        plate = "ABC 123",
        visitTime = "2026-12-05T09:00:00Z",
        bay = "",
        status = status,
        updatedAt = updatedAt
    )
}
