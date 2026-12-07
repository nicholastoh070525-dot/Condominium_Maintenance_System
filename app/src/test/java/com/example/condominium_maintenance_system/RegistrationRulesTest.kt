package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.RegistrationRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationRulesTest {
    @Test
    fun plainTextAlreadyRegisteredErrorCanResumeVerification() {
        assertTrue(
            RegistrationRules.isExistingAuthAccount(
                error = "User already registered",
                description = null
            )
        )
        assertTrue(
            RegistrationRules.isExistingAuthAccount(
                error = "Bad Request",
                description = "User already registered"
            )
        )
    }

    @Test
    fun structuredExistingAccountCodesCanResumeVerification() {
        assertTrue(
            RegistrationRules.isExistingAuthAccount(
                error = "user_already_exists",
                description = null
            )
        )
        assertTrue(
            RegistrationRules.isExistingAuthAccount(
                error = "email_exists",
                description = null
            )
        )
    }

    @Test
    fun unrelatedRegistrationErrorsAreNotTreatedAsPending() {
        assertFalse(
            RegistrationRules.isExistingAuthAccount(
                error = "Rate limit exceeded",
                description = "Please wait before requesting another code."
            )
        )
    }

    @Test
    fun invalidOtpShowsWrongCodeMessageBeforeAnyResend() {
        assertEquals(
            "Wrong verification code.",
            RegistrationRules.verificationErrorMessage(
                error = "otp_expired",
                description = "Token has expired or is invalid",
                codeResent = false
            )
        )
    }

    @Test
    fun invalidOtpAfterResendRequestsTheNewCode() {
        assertEquals(
            "Please fill in the new verification code.",
            RegistrationRules.verificationErrorMessage(
                error = "otp_expired",
                description = "Token has expired or is invalid",
                codeResent = true
            )
        )
    }

    @Test
    fun unrelatedOtpErrorIsNotReportedAsWrongCode() {
        assertNull(
            RegistrationRules.verificationErrorMessage(
                error = "over_email_send_rate_limit",
                description = "Too many requests",
                codeResent = false
            )
        )
    }
}
