package com.example.condominium_maintenance_system.data.model

import java.util.Calendar

data class CardPaymentFields(
    val cardNumber: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val cardholderName: String = ""
)

data class CardPaymentValidation(
    val cardNumberError: String? = null,
    val expiryError: String? = null,
    val cvvError: String? = null,
    val cardholderNameError: String? = null
) {
    val canPay: Boolean
        get() = cardNumberError == null &&
            expiryError == null &&
            cvvError == null &&
            cardholderNameError == null
}

object CardPaymentRules {
    const val CARD_NUMBER_LENGTH = 16
    const val CVV_LENGTH = 3
    const val MAX_EXPIRY_YEARS_AHEAD = 5

    fun formatCardNumber(value: String): String =
        value.filter(Char::isDigit)
            .take(CARD_NUMBER_LENGTH)
            .chunked(4)
            .joinToString(" ")

    fun formatExpiry(value: String): String {
        val digits = value.filter(Char::isDigit).take(4)
        return if (digits.length <= 2) digits else "${digits.take(2)}/${digits.drop(2)}"
    }

    fun hasInvalidExpiryMonth(value: String): Boolean {
        val digits = value.filter(Char::isDigit)
        if (digits.length < 2) return false
        val month = digits.take(2).toIntOrNull() ?: return true
        return month !in 1..12
    }

    fun expiryErrorMessage(
        value: String,
        referenceDate: Calendar = Calendar.getInstance()
    ): String? {
        val digits = value.filter(Char::isDigit)
        if (value.any { !it.isDigit() && it != '/' }) {
            return "Only digits are allowed."
        }
        if (digits.length >= 2) {
            val month = digits.take(2).toIntOrNull()
            if (month != null && month > 12) {
                return "Month cannot be greater than 12."
            }
            if (month != null && month < 1) {
                return "Month must be between 01 and 12."
            }
        }
        return if (isValidExpiry(value, referenceDate)) {
            null
        } else {
            "Enter an expiry within the next 5 years in MM/YY."
        }
    }

    fun hasInvalidCardNumberCharacters(value: String): Boolean =
        value.any { !it.isDigit() }

    fun isValidCardNumber(value: String): Boolean =
        value.length == CARD_NUMBER_LENGTH && !hasInvalidCardNumberCharacters(value)

    fun cardNumberErrorMessage(value: String): String? = when {
        hasInvalidCardNumberCharacters(value) -> "Only digits are allowed."
        isValidCardNumber(value) -> null
        else -> "Enter a valid 16-digit card number."
    }

    fun isValidExpiry(value: String, referenceDate: Calendar = Calendar.getInstance()): Boolean {
        val normalized = value.trim()
        val digits = if (Regex("^\\d{4}$").matches(normalized)) {
            normalized
        } else {
            val match = Regex("^(0[1-9]|1[0-2])/(\\d{2})$").matchEntire(normalized)
                ?: return false
            match.groupValues[1] + match.groupValues[2]
        }
        val month = digits.take(2).toInt()
        val year = 2000 + digits.drop(2).toInt()
        if (month !in 1..12) return false
        val referenceYear = referenceDate.get(Calendar.YEAR)
        val referenceMonth = referenceDate.get(Calendar.MONTH) + 1
        val referenceMonthIndex = referenceYear * 12 + referenceMonth
        val expiryMonthIndex = year * 12 + month
        val maximumMonthIndex = referenceMonthIndex + MAX_EXPIRY_YEARS_AHEAD * 12
        return expiryMonthIndex in referenceMonthIndex..maximumMonthIndex
    }

    fun isValidCvv(value: String): Boolean =
        value.length == CVV_LENGTH && value.all(Char::isDigit)

    fun cvvErrorMessage(value: String): String? = when {
        value.any { !it.isDigit() } -> "Only digits are allowed."
        value.length == CVV_LENGTH -> null
        else -> "Enter the 3-digit CVV."
    }

    fun cardholderNameValidationMessage(value: String): String? =
        if (value.trim().length < 2) "Enter the name shown on the card." else null

    fun validate(
        fields: CardPaymentFields,
        referenceDate: Calendar = Calendar.getInstance()
    ): CardPaymentValidation = CardPaymentValidation(
        cardNumberError = cardNumberErrorMessage(fields.cardNumber),
        expiryError = expiryErrorMessage(fields.expiry, referenceDate),
        cvvError = cvvErrorMessage(fields.cvv),
        cardholderNameError = cardholderNameValidationMessage(fields.cardholderName)
    )
}
