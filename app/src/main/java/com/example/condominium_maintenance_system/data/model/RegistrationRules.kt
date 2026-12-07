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

    fun verificationErrorMessage(
        error: String?,
        description: String?,
        codeResent: Boolean
    ): String? {
        val message = listOfNotNull(error, description)
            .joinToString(" ")
            .lowercase(Locale.US)
        val invalidCode = "otp_expired" in message ||
            "token has expired" in message ||
            "invalid token" in message ||
            "invalid otp" in message ||
            ("verification code" in message && "invalid" in message)
        return when {
            !invalidCode -> null
            codeResent -> "Please fill in the new verification code."
            else -> "Wrong verification code."
        }
    }
}
