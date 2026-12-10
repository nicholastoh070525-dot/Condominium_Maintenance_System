package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.BookingListCategory
import com.example.condominium_maintenance_system.data.model.FacilityBooking
import com.example.condominium_maintenance_system.data.model.LostFoundItem
import com.example.condominium_maintenance_system.data.model.listCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingAndLostFoundStatusRulesTest {
    private val today = 20261210

    @Test
    fun pendingBookingIsInPendingCategory() {
        assertEquals(BookingListCategory.PENDING, booking("Pending", today + 1).listCategory(today))
    }

    @Test
    fun futureApprovedBookingIsUpcoming() {
        assertEquals(BookingListCategory.UPCOMING, booking("Approved", today + 1).listCategory(today))
    }

    @Test
    fun pastApprovedBookingIsHistory() {
        assertEquals(BookingListCategory.HISTORY, booking("Approved", today - 1).listCategory(today))
    }

    @Test
    fun rejectedAndCancelledBookingsAreHistory() {
        assertEquals(BookingListCategory.HISTORY, booking("Rejected", today + 1).listCategory(today))
        assertEquals(BookingListCategory.HISTORY, booking("Cancelled", today + 1).listCategory(today))
    }

    @Test
    fun lostAndFoundUsesSharedClaimStatuses() {
        val newFound = lostFound(kind = "Found", status = "Unclaimed")
        val legacyReturned = lostFound(kind = "Found", status = "Returned")
        val activeLost = lostFound(kind = "Lost", status = "Lost")

        assertEquals("UNCLAIMED", newFound.statusLabel())
        assertFalse(newFound.isResolved())
        assertEquals("CLAIMED", legacyReturned.statusLabel())
        assertTrue(legacyReturned.isResolved())
        assertEquals("UNCLAIMED", activeLost.statusLabel())
        assertEquals("CLAIMED", activeLost.resolvedStatus())
    }

    private fun booking(status: String, date: Int) = FacilityBooking(
        facility = "Gym",
        unit = "A-10-1",
        date = date,
        slot = "10:00 AM – 11:00 AM",
        status = status
    )

    private fun lostFound(kind: String, status: String) = LostFoundItem(
        title = "Wallet",
        detail = "Near the lift",
        status = status,
        kind = kind
    )
}
