package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.useraccess.SessionRestoreRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionRestoreRulesTest {
    private val cachedProfile = profile("resident-1")

    @Test
    fun matchingCachedProfileIsUsedWhenRemoteProfileCannotLoad() {
        val result = SessionRestoreRules.recover(
            userId = "resident-1",
            remoteProfile = null,
            cachedProfile = cachedProfile,
            networkFailed = true
        )

        assertEquals(cachedProfile, result.profile)
        assertEquals(SessionRestoreRules.NO_NETWORK_MESSAGE, result.error)
    }

    @Test
    fun cachedProfileForAnotherAccountIsNotUsed() {
        val result = SessionRestoreRules.recover(
            userId = "resident-2",
            remoteProfile = null,
            cachedProfile = cachedProfile,
            networkFailed = true
        )

        assertNull(result.profile)
    }

    @Test
    fun remoteProfileWinsWhenNetworkLoadSucceeds() {
        val remoteProfile = cachedProfile.copy(fullName = "Updated Name")

        val result = SessionRestoreRules.recover(
            userId = "resident-1",
            remoteProfile = remoteProfile,
            cachedProfile = cachedProfile,
            networkFailed = false
        )

        assertEquals(remoteProfile, result.profile)
        assertNull(result.error)
    }

    private fun profile(id: String) = UserProfile(
        id = id,
        fullName = "Test Resident",
        email = "resident@example.com",
        phone = "+60 12 345 6789",
        role = UserRole.RESIDENT,
        unitId = "B-12-18",
        unitCode = "B-12-18",
        avatarKey = "TR"
    )
}
