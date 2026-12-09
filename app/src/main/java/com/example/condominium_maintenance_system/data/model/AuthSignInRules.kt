package com.example.condominium_maintenance_system.data.model

object AuthSignInRules {
    fun validationMessage(email: String, password: String): String? = when {
        email.isBlank() -> "Email cannot be empty."
        password.isBlank() -> "Password cannot be empty."
        else -> null
    }
}
