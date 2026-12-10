package com.example.condominium_maintenance_system.data.model

object FullNameRules {
    private val repeatedWhitespace = Regex("\\s{2,}")

    fun updateTypedInput(previous: String, proposed: String): String =
        if (previous.endsWith(" ") && proposed == "${previous.trimEnd()}. ") {
            previous + " "
        } else {
            proposed
        }

    fun validationMessage(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isBlank() -> "Enter your full name."
            trimmed.any { character -> !character.isLetter() && character != ' ' } ->
                "Full name can only contain letters and spaces."
            repeatedWhitespace.containsMatchIn(trimmed) ->
                "Use only one space between each word."
            else -> null
        }
    }
}
