package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.AccountStatus
import com.example.condominium_maintenance_system.data.model.AccountStatusRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountStatusRulesTest {
    @Test
    fun onlyActiveAccountsCanSignIn() {
        assertTrue(AccountStatusRules.canSignIn(AccountStatus.ACTIVE))
        assertFalse(AccountStatusRules.canSignIn(AccountStatus.DEACTIVATED))
    }

    @Test
    fun deactivatedAccountHasSpecificLoginMessage() {
        assertEquals(
            "This email has been deactivated. Contact management to reactivate your account.",
            AccountStatusRules.DEACTIVATED_LOGIN_MESSAGE
        )
    }

    @Test
    fun unknownStoredStatusFailsClosed() {
        assertEquals(AccountStatus.DEACTIVATED, AccountStatus.fromDatabase("UNKNOWN"))
    }
}
