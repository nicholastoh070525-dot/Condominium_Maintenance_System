package com.example.condominium_maintenance_system.data.model

object AvatarPresetRules {
    const val STORAGE_PREFIX = "preset:"

    val keys = listOf("fox", "wolf", "raccoon", "otter", "cat", "beaver")

    fun storageValue(key: String): String = STORAGE_PREFIX + key

    fun keyFromStorage(value: String?): String? {
        val candidate = value
            ?.trim()
            ?.takeIf { it.startsWith(STORAGE_PREFIX) }
            ?.removePrefix(STORAGE_PREFIX)
        return candidate?.takeIf(keys::contains)
    }
}
