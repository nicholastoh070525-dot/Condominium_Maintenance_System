package com.example.condominium_maintenance_system

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.example.condominium_maintenance_system.data.model.CardPaymentRules
import com.example.condominium_maintenance_system.ui.billing.order.CardNumberOffsetMapping
import com.example.condominium_maintenance_system.ui.billing.order.CardNumberVisualTransformation
import com.example.condominium_maintenance_system.ui.billing.order.ExpiryOffsetMapping
import com.example.condominium_maintenance_system.ui.billing.order.ExpiryVisualTransformation
import com.example.condominium_maintenance_system.ui.billing.order.expiryInput
import com.example.condominium_maintenance_system.ui.billing.order.limitedInput
import org.junit.Assert.assertEquals
import org.junit.Test

class CardPaymentInputTest {
    @Test
    fun editingInsideCardNumberPreservesCursorPosition() {
        val input = TextFieldValue(
            text = "531653",
            selection = TextRange(5)
        )

        val sanitized = input.limitedInput(16)

        assertEquals("531653", sanitized.text)
        assertEquals(TextRange(5), sanitized.selection)
        assertEquals(
            "5316 53",
            CardNumberVisualTransformation.filter(AnnotatedString(sanitized.text)).text.text
        )
    }

    @Test
    fun cardNumberMappingRoundTripsInsideEveryGroup() {
        listOf(0, 4, 5, 8, 9, 12, 13, 16).forEach { originalOffset ->
            val transformedOffset = CardNumberOffsetMapping.originalToTransformed(originalOffset)
            assertEquals(
                originalOffset,
                CardNumberOffsetMapping.transformedToOriginal(transformedOffset)
            )
        }
    }

    @Test
    fun editingInsideExpiryPreservesCursorAndShowsSlash() {
        val input = TextFieldValue(
            text = "1230",
            selection = TextRange(3)
        )

        val sanitized = input.limitedInput(4)

        assertEquals("1230", sanitized.text)
        assertEquals(TextRange(3), sanitized.selection)
        assertEquals(
            "12/30",
            ExpiryVisualTransformation.filter(AnnotatedString(sanitized.text)).text.text
        )
        assertEquals(4, ExpiryOffsetMapping.originalToTransformed(3))
        assertEquals(3, ExpiryOffsetMapping.transformedToOriginal(4))
    }

    @Test
    fun expiryAcceptsTheFourthDigitAfterTheDisplayedSlash() {
        val input = TextFieldValue(
            text = "12/31",
            selection = TextRange(5)
        )

        val sanitized = input.expiryInput(4)

        assertEquals("1231", sanitized.text)
        assertEquals(TextRange(4), sanitized.selection)
        assertEquals(
            "12/31",
            ExpiryVisualTransformation.filter(AnnotatedString(sanitized.text)).text.text
        )
    }

    @Test
    fun invalidCharactersStayVisibleInsteadOfBeingRemoved() {
        val cardNumber = TextFieldValue(
            text = "5316aZ",
            selection = TextRange(6)
        ).limitedInput(16)
        val expiry = TextFieldValue(
            text = "12ab",
            selection = TextRange(4)
        ).limitedInput(4)

        assertEquals("5316aZ", cardNumber.text)
        assertEquals(
            "5316aZ",
            CardNumberVisualTransformation.filter(AnnotatedString(cardNumber.text)).text.text
        )
        assertEquals("12ab", expiry.text)
        assertEquals(
            "12ab",
            ExpiryVisualTransformation.filter(AnnotatedString(expiry.text)).text.text
        )
    }

    @Test
    fun cardAndExpiryInputsEnforceMaximumLengths() {
        val cardNumber = TextFieldValue(
            text = "53165316531653167",
            selection = TextRange(17)
        ).limitedInput(16)
        val expiry = TextFieldValue(
            text = "12309",
            selection = TextRange(5)
        ).limitedInput(4)
        val cvv = "12345".take(CardPaymentRules.CVV_LENGTH)

        assertEquals("5316531653165316", cardNumber.text)
        assertEquals(TextRange(16), cardNumber.selection)
        assertEquals("1230", expiry.text)
        assertEquals(TextRange(4), expiry.selection)
        assertEquals("123", cvv)
    }
}
