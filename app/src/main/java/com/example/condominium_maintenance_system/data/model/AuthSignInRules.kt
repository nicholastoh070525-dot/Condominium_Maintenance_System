package com.example.condominium_maintenance_system.data.model

import java.util.Locale

object AuthSignInRules {
    fun validationMessage(email: String, password: String): String? = when {
        email.isBlank() -> "Email cannot be empty."
        password.isBlank() -> "Password cannot be empty."
        else -> null
    }

    fun signInFailureMessage(
        error: String?,
        description: String?,
        emailRegistered: Boolean?
    ): String? {
        val message = listOfNotNull(error, description)
            .joinToString(" ")
            .lowercase(Locale.US)
        val invalidCredentials =
            "invalid login credentials" in message ||
                "invalid_credentials" in message
        return when {
            invalidCredentials && emailRegistered == false ->
                "This email is not yet registered. Please create an account first."
            else -> null
        }
    }
}
