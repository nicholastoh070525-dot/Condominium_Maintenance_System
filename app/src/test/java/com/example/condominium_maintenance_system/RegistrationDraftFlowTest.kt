package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.RegistrationDraft
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.useraccess.AuthUiState
import com.example.condominium_maintenance_system.ui.useraccess.clearRegistrationFlow
import com.example.condominium_maintenance_system.ui.useraccess.returnToRegistrationForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RegistrationDraftFlowTest {
    private val draft = RegistrationDraft(
        fullName = "Nicholas Toh Jia Shern",
        email = "nicholas@example.com",
        phone = "108661002",
        password = "Condo1234",
        role = UserRole.RESIDENT,
        block = "B",
        floor = 12,
        room = 14
    )

    @Test
    fun returningFromOtpPreservesRegistrationDraft() {
        val returned = AuthUiState(
            loading = false,
            pendingSignup = draft
        ).returnToRegistrationForm()

        assertNull(returned.pendingSignup)
        assertEquals(draft, returned.registrationDraft)
    }

    @Test
    fun returningToSignInClearsRegistrationDraft() {
        val cleared = AuthUiState(
            loading = false,
            registrationDraft = draft
        ).clearRegistrationFlow()

        assertNull(cleared.pendingSignup)
        assertNull(cleared.registrationDraft)
    }
}
