package com.example.condominium_maintenance_system.data.model

import java.util.Locale

object UserDirectoryRules {
    fun filterByFullName(
        profiles: List<UserProfile>,
        query: String
    ): List<UserProfile> {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        if (normalizedQuery.isEmpty()) return profiles
        return profiles.filter { profile ->
            profile.fullName.lowercase(Locale.ROOT).contains(normalizedQuery)
        }
    }
}
