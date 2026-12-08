package com.example.condominium_maintenance_system.ui.useraccess

import com.example.condominium_maintenance_system.data.model.UserProfile

internal data class SessionRestoreResult(
    val profile: UserProfile?,
    val error: String?
)

internal object SessionRestoreRules {
    const val NO_NETWORK_MESSAGE =
        "No network connection. Check Wi-Fi or mobile data and try again."

    fun recover(
        userId: String?,
        remoteProfile: UserProfile?,
        cachedProfile: UserProfile?,
        networkFailed: Boolean
    ): SessionRestoreResult {
        if (remoteProfile != null) {
            return SessionRestoreResult(profile = remoteProfile, error = null)
        }

        val matchingCachedProfile = cachedProfile?.takeIf { profile ->
            userId != null && profile.id == userId
        }
        return when {
            networkFailed && matchingCachedProfile != null ->
                SessionRestoreResult(matchingCachedProfile, NO_NETWORK_MESSAGE)

            networkFailed ->
                SessionRestoreResult(profile = null, error = NO_NETWORK_MESSAGE)

            else ->
                SessionRestoreResult(profile = null, error = null)
        }
    }
}
