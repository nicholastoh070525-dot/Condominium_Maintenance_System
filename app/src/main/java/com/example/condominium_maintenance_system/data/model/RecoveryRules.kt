package com.example.condominium_maintenance_system.data.model

object RecoveryRules {
    fun emailValidationMessage(email: String): String? =
        if (email.isBlank()) {
            "Email cannot be empty."
        } else {
            EmailRules.validationMessage(email)
        }

    fun verificationErrorMessage(
        error: String?,
        description: String?,
        codeResent: Boolean
    ): String? = RegistrationRules.verificationErrorMessage(
        error = error,
        description = description,
        codeResent = codeResent
    )
}
