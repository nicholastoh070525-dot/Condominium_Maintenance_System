package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.navigation.NavigationDestinationRules
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationDestinationRulesTest {
    @Test
    fun managementHomeTabRemainsHomeInsteadOfBecomingWork() {
        assertEquals(
            AppDestination.HOME,
            NavigationDestinationRules.resolve(UserRole.MANAGEMENT, AppDestination.HOME)
        )
        assertEquals(
            AppDestination.MAINTENANCE,
            NavigationDestinationRules.resolve(UserRole.MANAGEMENT, AppDestination.MAINTENANCE)
        )
        assertEquals(
            AppDestination.HOME,
            NavigationDestinationRules.resolve(UserRole.RESIDENT, AppDestination.HOME)
        )
    }
}
