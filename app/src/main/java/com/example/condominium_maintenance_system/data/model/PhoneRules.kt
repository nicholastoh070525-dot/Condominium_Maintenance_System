package com.example.condominium_maintenance_system.data.model

object PhoneRules {
    const val MAX_INPUT_LENGTH = 15
    const val MIN_VALID_DIGITS = 9
    const val MAX_VALID_DIGITS = 10

    private const val INVALID_PHONE_MESSAGE =
        "Enter 9 or 10 digits after +60, starting with 1."
    private const val INVALID_START_MESSAGE =
        "Phone number must start with 1."

    private val malaysianMobile = Regex("^1\\d{8,9}$")

    private fun nationalDigits(phone: String): String =
        phone.filter(Char::isDigit)
            .removePrefix("60")
            .removePrefix("0")

    fun inputDigits(phone: String): String = nationalDigits(phone).take(10)

    fun limitInput(value: String): String = value.take(MAX_INPUT_LENGTH)

    fun normalize(phone: String): String {
        val national = nationalDigits(phone)
        return when {
            national.length == 9 ->
                "+60 ${national.take(2)} ${national.drop(2).take(3)} ${national.drop(5)}"
            national.length == 10 ->
                "+60 ${national.take(2)} ${national.drop(2).take(4)} ${national.drop(6)}"
            else -> national
        }
    }

    fun validationMessage(phone: String): String? =
        if (isValidFieldPhone(phone)) {
            null
        } else {
            INVALID_PHONE_MESSAGE
        }

    fun typingValidationMessage(phone: String): String? = when {
        phone.isBlank() -> null
        !hasValidStart(phone) -> INVALID_START_MESSAGE
        !hasOnlyPhoneCharacters(phone) -> INVALID_PHONE_MESSAGE
        phone.length > MAX_VALID_DIGITS -> INVALID_PHONE_MESSAGE
        else -> null
    }

    private fun isValidFieldPhone(phone: String): Boolean {
        if (phone.length !in MIN_VALID_DIGITS..MAX_VALID_DIGITS ||
            !hasOnlyPhoneCharacters(phone)
        ) {
            return false
        }
        val national = phone.removePrefix("0")
        return malaysianMobile.matches(national)
    }

    private fun hasValidStart(phone: String): Boolean {
        val first = phone.firstOrNull() ?: return true
        if (first == '1') return true
        return first == '0' && (phone.length == 1 || phone.getOrNull(1) == '1')
    }

    private fun hasOnlyPhoneCharacters(phone: String): Boolean =
        phone.all(Char::isDigit)
}
