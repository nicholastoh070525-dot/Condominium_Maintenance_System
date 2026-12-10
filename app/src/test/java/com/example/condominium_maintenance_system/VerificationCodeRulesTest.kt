package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.VerificationCodeRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VerificationCodeRulesTest {
    @Test
    fun verificationInputKeepsCharactersButLimitsLengthToSix() {
        assertEquals("12a!45", VerificationCodeRules.limitInput("12a!456"))
    }

    @Test
    fun lettersAndSymbolsShowInlineError() {
        assertEquals(
            "Verification code must contain only digits.",
            VerificationCodeRules.validationMessage("12a!45")
        )
        assertNull(VerificationCodeRules.validationMessage("123456"))
    }

    @Test
    fun onlySixDigitsCanBeVerified() {
        assertTrue(VerificationCodeRules.isComplete("123456"))
        assertFalse(VerificationCodeRules.isComplete("12345"))
        assertFalse(VerificationCodeRules.isComplete("12345a"))
    }

    @Test
    fun submittingBlankCodeShowsRequiredError() {
        assertEquals(
            "Verification code cannot be empty.",
            VerificationCodeRules.submissionValidationMessage("")
        )
    }

    @Test
    fun submittingShortCodeShowsCompletionError() {
        assertEquals(
            "Enter the complete 6-digit verification code.",
            VerificationCodeRules.submissionValidationMessage("12345")
        )
    }

    @Test
    fun submittingCodeWithCharactersShowsDigitError() {
        assertEquals(
            "Verification code must contain only digits.",
            VerificationCodeRules.submissionValidationMessage("12a!45")
        )
    }

    @Test
    fun completeNumericCodePassesSubmissionValidation() {
        assertNull(VerificationCodeRules.submissionValidationMessage("123456"))
    }
}
