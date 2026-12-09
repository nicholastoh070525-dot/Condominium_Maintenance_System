package com.example.condominium_maintenance_system.navigation

import com.example.condominium_maintenance_system.data.model.UserRole

enum class DataRefreshTarget {
    PROFILE,
    VISITORS,
    BOOKINGS,
    MAINTENANCE,
    LOST_FOUND,
    NOTIFICATIONS,
    RESIDENT_BILLING,
    MANAGEMENT_BILLING
}

fun dataRefreshTargets(role: UserRole, unitId: String?): List<DataRefreshTarget> = buildList {
    add(DataRefreshTarget.PROFILE)
    add(DataRefreshTarget.VISITORS)
    add(DataRefreshTarget.BOOKINGS)
    add(DataRefreshTarget.MAINTENANCE)
    add(DataRefreshTarget.LOST_FOUND)
    add(DataRefreshTarget.NOTIFICATIONS)
    when (role) {
        UserRole.RESIDENT -> {
            if (!unitId.isNullOrBlank()) add(DataRefreshTarget.RESIDENT_BILLING)
        }
        UserRole.MANAGEMENT -> add(DataRefreshTarget.MANAGEMENT_BILLING)
    }
}
