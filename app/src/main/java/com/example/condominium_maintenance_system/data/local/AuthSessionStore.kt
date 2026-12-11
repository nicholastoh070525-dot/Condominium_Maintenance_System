package com.example.condominium_maintenance_system.data.local

import android.content.Context
import com.example.condominium_maintenance_system.data.model.AccountStatus
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole

class AuthSessionStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "condotrack_auth_session",
        Context.MODE_PRIVATE
    )

    fun save(profile: UserProfile) {
        val editor = preferences.edit()
            .putString(KEY_USER_ID, profile.id)
            .putString(KEY_FULL_NAME, profile.fullName)
            .putString(KEY_EMAIL, profile.email)
            .putString(KEY_PHONE, profile.phone)
            .putString(KEY_ROLE, profile.role.name)
            .putString(KEY_AVATAR_KEY, profile.avatarKey)
            .putString(KEY_ACCOUNT_STATUS, profile.accountStatus.name)
        profile.unitId?.let { editor.putString(KEY_UNIT_ID, it) }
            ?: editor.remove(KEY_UNIT_ID)
        profile.unitCode?.let { editor.putString(KEY_UNIT_CODE, it) }
            ?: editor.remove(KEY_UNIT_CODE)
        profile.avatarUrl?.let { editor.putString(KEY_AVATAR_URL, it) }
            ?: editor.remove(KEY_AVATAR_URL)
        editor.apply()
    }

    fun load(): UserProfile? {
        val userId = preferences.getString(KEY_USER_ID, null)?.takeIf(String::isNotBlank)
            ?: return null
        val role = preferences.getString(KEY_ROLE, null)
            ?.let { stored -> UserRole.entries.firstOrNull { it.name == stored } }
            ?: return null
        val accountStatus = AccountStatus.fromDatabase(
            preferences.getString(KEY_ACCOUNT_STATUS, AccountStatus.ACTIVE.name)
        )

        return UserProfile(
            id = userId,
            fullName = preferences.getString(KEY_FULL_NAME, "").orEmpty(),
            email = preferences.getString(KEY_EMAIL, "").orEmpty(),
            phone = preferences.getString(KEY_PHONE, "").orEmpty(),
            role = role,
            unitId = preferences.getString(KEY_UNIT_ID, null),
            unitCode = preferences.getString(KEY_UNIT_CODE, null),
            avatarKey = preferences.getString(KEY_AVATAR_KEY, role.initials)
                ?.takeIf(String::isNotBlank)
                ?: role.initials,
            avatarUrl = preferences.getString(KEY_AVATAR_URL, null),
            accountStatus = accountStatus
        )
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    private companion object {
        const val KEY_USER_ID = "user_id"
        const val KEY_FULL_NAME = "full_name"
        const val KEY_EMAIL = "email"
        const val KEY_PHONE = "phone"
        const val KEY_ROLE = "role"
        const val KEY_UNIT_ID = "unit_id"
        const val KEY_UNIT_CODE = "unit_code"
        const val KEY_AVATAR_KEY = "avatar_key"
        const val KEY_AVATAR_URL = "avatar_url"
        const val KEY_ACCOUNT_STATUS = "account_status"
    }
}
