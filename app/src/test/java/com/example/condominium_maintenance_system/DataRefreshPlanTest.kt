package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.navigation.DataRefreshTarget
import com.example.condominium_maintenance_system.navigation.dataRefreshTargets
import org.junit.Assert.assertEquals
import org.junit.Test

class DataRefreshPlanTest {
    @Test
    fun residentRefreshReloadsEveryResidentDataArea() {
        assertEquals(
            listOf(
                DataRefreshTarget.PROFILE,
                DataRefreshTarget.VISITORS,
                DataRefreshTarget.BOOKINGS,
                DataRefreshTarget.MAINTENANCE,
                DataRefreshTarget.LOST_FOUND,
                DataRefreshTarget.NOTIFICATIONS,
                DataRefreshTarget.RESIDENT_BILLING
            ),
            dataRefreshTargets(UserRole.RESIDENT, "B-12-14")
        )
    }

    @Test
    fun residentWithoutAUnitSkipsUnitBilling() {
        assertEquals(
            listOf(
                DataRefreshTarget.PROFILE,
                DataRefreshTarget.VISITORS,
                DataRefreshTarget.BOOKINGS,
                DataRefreshTarget.MAINTENANCE,
                DataRefreshTarget.LOST_FOUND,
                DataRefreshTarget.NOTIFICATIONS
            ),
            dataRefreshTargets(UserRole.RESIDENT, null)
        )
    }

    @Test
    fun managementRefreshUsesManagementBilling() {
        assertEquals(
            listOf(
                DataRefreshTarget.PROFILE,
                DataRefreshTarget.VISITORS,
                DataRefreshTarget.BOOKINGS,
                DataRefreshTarget.MAINTENANCE,
                DataRefreshTarget.LOST_FOUND,
                DataRefreshTarget.NOTIFICATIONS,
                DataRefreshTarget.MANAGEMENT_BILLING
            ),
            dataRefreshTargets(UserRole.MANAGEMENT, null)
        )
    }
}
