package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.ui.home.drawerModuleItems
import com.example.condominium_maintenance_system.ui.home.homeModuleItems
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeDrawerRulesTest {
    @Test
    fun residentDrawerPlacesVisitorParkingAfterFacilityBooking() {
        val items = drawerModuleItems(UserRole.RESIDENT)
        val titles = items.map { it.title }
        val visitorIndex = titles.indexOf("Visitor parking")

        assertEquals(titles.indexOf("Facility booking") + 1, visitorIndex)
        assertEquals(
            AppDestination.VISITOR_PARKING,
            items[visitorIndex].destination
        )
    }

    @Test
    fun managementDrawerUsesVisitorApprovals() {
        val items = drawerModuleItems(UserRole.MANAGEMENT)
        val visitorEntry = items.first { it.title == "Visitor approvals" }

        assertEquals(AppDestination.PENDING_ACTIONS, visitorEntry.destination)
    }

    @Test
    fun residentHomeVisitorParkingShortcutOpensVisitorParking() {
        val visitorEntry = homeModuleItems(UserRole.RESIDENT)
            .first { it.title == "Visitor parking" }

        assertEquals(AppDestination.VISITOR_PARKING, visitorEntry.destination)
    }
}
