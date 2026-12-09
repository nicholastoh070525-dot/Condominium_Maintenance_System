package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.AuthSignInRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthSignInRulesTest {
    @Test
    fun blankEmailShowsEmailError() {
        assertEquals(
            "Email cannot be empty.",
            AuthSignInRules.validationMessage("", "password")
        )
    }

    @Test
    fun blankPasswordShowsPasswordError() {
        assertEquals(
            "Password cannot be empty.",
            AuthSignInRules.validationMessage("resident@example.com", "")
        )
    }

    @Test
    fun validCredentialsHaveNoValidationError() {
        assertNull(
            AuthSignInRules.validationMessage("resident@example.com", "Condo1234")
        )
    }
}
