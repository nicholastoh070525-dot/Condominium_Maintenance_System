package com.example.condominium_maintenance_system.data.model

object AccountDeletionRules {
    fun passwordError(password: String): String? =
        if (password.isBlank()) "Enter your login password." else null
}
