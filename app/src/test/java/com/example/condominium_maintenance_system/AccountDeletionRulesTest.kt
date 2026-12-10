package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.AccountDeletionRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountDeletionRulesTest {
    @Test
    fun deleteAccountRequiresTheLoginPassword() {
        assertEquals(
            "Enter your login password.",
            AccountDeletionRules.passwordError(" ")
        )
        assertNull(AccountDeletionRules.passwordError("Condo1234"))
    }
}
