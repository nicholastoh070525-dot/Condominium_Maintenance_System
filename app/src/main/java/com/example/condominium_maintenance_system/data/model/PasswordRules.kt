package com.example.condominium_maintenance_system.data.model

object PasswordRules {
    const val MIN_LENGTH = 8
    const val MAX_LENGTH = 16

    fun validationMessage(password: String): String? = when {
        password.length < MIN_LENGTH ->
            "Password must contain at least $MIN_LENGTH characters."

        password.length > MAX_LENGTH ->
            "Password must not exceed $MAX_LENGTH characters."

        password.none(Char::isLetter) || password.none(Char::isDigit) ->
            "Password must include at least one letter and one number."

        else -> null
    }
}
