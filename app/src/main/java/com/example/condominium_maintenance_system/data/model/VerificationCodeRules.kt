package com.example.condominium_maintenance_system.data.model

object VerificationCodeRules {
    const val MAX_LENGTH = 6

    fun limitInput(value: String): String = value.take(MAX_LENGTH)

    fun validationMessage(value: String): String? =
        if (value.isNotEmpty() && value.any { character -> !character.isDigit() }) {
            "Verification code must contain only digits."
        } else {
            null
        }

    fun submissionValidationMessage(value: String): String? = when {
        value.isBlank() -> "Verification code cannot be empty."
        value.any { character -> !character.isDigit() } ->
            "Verification code must contain only digits."
        value.length != MAX_LENGTH -> "Enter the complete 6-digit verification code."
        else -> null
    }

    fun isComplete(value: String): Boolean =
        value.length == MAX_LENGTH && value.all(Char::isDigit)
}
