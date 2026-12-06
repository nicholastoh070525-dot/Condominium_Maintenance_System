package com.example.condominium_maintenance_system.data.model

import java.util.Locale

object RegistrationRules {
    fun isExistingAuthAccount(error: String?, description: String?): Boolean {
        val message = listOfNotNull(error, description)
            .joinToString(" ")
            .lowercase(Locale.US)
        return "user_already_exists" in message ||
            "email_exists" in message ||
            "user already registered" in message ||
            ("already registered" in message && "email" in message)
    }
}
