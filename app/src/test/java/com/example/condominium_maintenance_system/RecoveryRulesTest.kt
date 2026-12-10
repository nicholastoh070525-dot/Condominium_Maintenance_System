package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.RecoveryRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecoveryRulesTest {
    @Test
    fun blankRecoveryEmailShowsEmptyFieldError() {
        assertEquals(
            "Email cannot be empty.",
            RecoveryRules.emailValidationMessage("   ")
        )
    }

    @Test
    fun invalidRecoveryEmailShowsFormatError() {
        assertEquals(
            "Enter a valid email address, e.g. name@gmail.com.",
            RecoveryRules.emailValidationMessage("resident")
        )
    }

    @Test
    fun wrongRecoveryCodeShowsWrongCodeMessage() {
        assertEquals(
            "Wrong verification code.",
            RecoveryRules.verificationErrorMessage(
                error = "invalid_otp",
                description = "Invalid OTP",
                codeResent = false
            )
        )
    }

    @Test
    fun oldCodeAfterResendRequestsTheNewCode() {
        assertEquals(
            "Please fill in the new verification code.",
            RecoveryRules.verificationErrorMessage(
                error = "otp_expired",
                description = "Token has expired",
                codeResent = true
            )
        )
    }

    @Test
    fun unrelatedRecoveryFailureIsNotReportedAsWrongCode() {
        assertNull(
            RecoveryRules.verificationErrorMessage(
                error = "network_error",
                description = "Unable to connect",
                codeResent = false
            )
        )
    }
}
