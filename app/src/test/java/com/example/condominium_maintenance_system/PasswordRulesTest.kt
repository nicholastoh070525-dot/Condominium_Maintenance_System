package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.PasswordRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PasswordRulesTest {
    @Test
    fun validPasswordContainsLettersAndNumbersWithinLengthLimit() {
        assertNull(PasswordRules.validationMessage("Condo123"))
        assertNull(PasswordRules.validationMessage("Abcdefgh12345678"))
    }

    @Test
    fun passwordLongerThanSixteenCharactersIsRejected() {
        assertEquals(
            "Password must not exceed 16 characters.",
            PasswordRules.validationMessage("Condo1234567890123")
        )
    }

    @Test
    fun numericOnlyPasswordIsRejected() {
        assertEquals(
            "Password must include at least one letter and one number.",
            PasswordRules.validationMessage("12345678")
        )
    }

    @Test
    fun letterOnlyPasswordIsRejected() {
        assertEquals(
            "Password must include at least one letter and one number.",
            PasswordRules.validationMessage("CondoTrack")
        )
    }
}
