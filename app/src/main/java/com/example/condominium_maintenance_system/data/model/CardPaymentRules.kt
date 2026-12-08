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

    fun formatCardNumber(value: String): String =
        value.filter(Char::isDigit)
            .take(CARD_NUMBER_LENGTH)
            .chunked(4)
            .joinToString(" ")

    fun formatExpiry(value: String): String {
        val digits = value.filter(Char::isDigit).take(4)
        return if (digits.length <= 2) digits else "${digits.take(2)}/${digits.drop(2)}"
    }

    fun isValidCardNumber(value: String): Boolean {
        val digits = value.filterNot { it == ' ' || it == '-' }
        return digits.length == CARD_NUMBER_LENGTH && digits.all(Char::isDigit)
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
        val referenceYear = referenceDate.get(Calendar.YEAR)
        val referenceMonth = referenceDate.get(Calendar.MONTH) + 1
        return year > referenceYear || (year == referenceYear && month >= referenceMonth)
    }

    fun isValidCvv(value: String): Boolean =
        value.length == CVV_LENGTH && value.all(Char::isDigit)

    fun cardholderNameValidationMessage(value: String): String? =
        if (value.trim().length < 2) "Enter the name shown on the card." else null

    fun validate(
        fields: CardPaymentFields,
        referenceDate: Calendar = Calendar.getInstance()
    ): CardPaymentValidation = CardPaymentValidation(
        cardNumberError = if (isValidCardNumber(fields.cardNumber)) {
            null
        } else {
            "Enter a valid 16-digit card number."
        },
        expiryError = if (isValidExpiry(fields.expiry, referenceDate)) {
            null
        } else {
            "Enter a valid future expiry date in MM/YY."
        },
        cvvError = if (isValidCvv(fields.cvv)) null else "Enter the 3-digit CVV.",
        cardholderNameError = cardholderNameValidationMessage(fields.cardholderName)
    )
}
