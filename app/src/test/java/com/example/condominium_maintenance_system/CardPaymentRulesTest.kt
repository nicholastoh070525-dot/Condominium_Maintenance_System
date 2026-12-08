package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.CardPaymentFields
import com.example.condominium_maintenance_system.data.model.CardPaymentRules
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CardPaymentRulesTest {
    private val referenceDate = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, 15, 12, 0, 0)
    }

    @Test
    fun validCardDetailsCanPay() {
        val fields = CardPaymentFields(
            cardNumber = "4242 4242 4242 4242",
            expiry = "12/27",
            cvv = "123",
            cardholderName = "NICHOLAS TOH"
        )

        val validation = CardPaymentRules.validate(fields, referenceDate)

        assertTrue(validation.canPay)
        assertNull(validation.cardNumberError)
        assertNull(validation.expiryError)
        assertNull(validation.cvvError)
        assertNull(validation.cardholderNameError)
    }

    @Test
    fun cardNumberMustContainExactlySixteenDigits() {
        assertFalse(CardPaymentRules.isValidCardNumber("4242 4242"))
        assertTrue(CardPaymentRules.isValidCardNumber("4242424242424242"))
        assertTrue(CardPaymentRules.isValidCardNumber("4242 4242 4242 4242"))
        assertTrue(CardPaymentRules.isValidCardNumber("4242 4242 4242 4241"))
        assertTrue(CardPaymentRules.isValidCardNumber("1234 5678 9123 4567"))
        assertTrue(CardPaymentRules.isValidCardNumber("0000000000000000"))
        assertFalse(CardPaymentRules.isValidCardNumber("4242-abcd-4242-4242"))
    }

    @Test
    fun expiryMustBeValidAndNotExpired() {
        assertTrue(CardPaymentRules.isValidExpiry("12/26", referenceDate))
        assertTrue(CardPaymentRules.isValidExpiry("01/27", referenceDate))
        assertFalse(CardPaymentRules.isValidExpiry("11/26", referenceDate))
        assertFalse(CardPaymentRules.isValidExpiry("13/27", referenceDate))
        assertTrue(CardPaymentRules.isValidExpiry("1227", referenceDate))
        assertFalse(CardPaymentRules.isValidExpiry("12ab", referenceDate))
    }

    @Test
    fun cvvMustBeThreeDigitsAndNameIsRequired() {
        assertTrue(CardPaymentRules.isValidCvv("123"))
        assertFalse(CardPaymentRules.isValidCvv("12"))
        assertFalse(CardPaymentRules.isValidCvv("12a"))
        assertFalse(CardPaymentRules.isValidCvv("1@3"))
        assertNull(CardPaymentRules.cardholderNameValidationMessage("NICHOLAS TOH"))
        assertEquals(
            "Enter the name shown on the card.",
            CardPaymentRules.cardholderNameValidationMessage(" ")
        )
    }

    @Test
    fun formattingGroupsCardNumberAndAddsExpirySlash() {
        assertEquals(
            "4242 4242 4242 4242",
            CardPaymentRules.formatCardNumber("424242424242424299")
        )
        assertEquals("12/27", CardPaymentRules.formatExpiry("1227"))
    }
}
