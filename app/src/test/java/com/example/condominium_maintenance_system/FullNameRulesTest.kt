package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.FullNameRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FullNameRulesTest {
    @Test
    fun fullNameAllowsOneSpaceBetweenEveryWord() {
        assertNull(FullNameRules.validationMessage("Aina Mahmud"))
        assertNull(FullNameRules.validationMessage("Aina Nur Mahmud"))
        assertNull(FullNameRules.validationMessage("Nicholas Toh Jia Shern"))
    }

    @Test
    fun fullNameRejectsConsecutiveSpaces() {
        assertEquals(
            "Use only one space between each word.",
            FullNameRules.validationMessage("Nicholas  Toh Jia Shern")
        )
    }

    @Test
    fun keyboardDoubleSpacePeriodIsRestoredAsSpaces() {
        assertEquals(
            "nicholas  ",
            FullNameRules.updateTypedInput("nicholas ", "nicholas. ")
        )
        assertEquals(
            "nicholas.",
            FullNameRules.updateTypedInput("nicholas", "nicholas.")
        )
    }

    @Test
    fun fullNameRejectsDigitsAndSymbols() {
        assertEquals(
            "Full name can only contain letters and spaces.",
            FullNameRules.validationMessage("Nicholas Toh 2")
        )
        assertEquals(
            "Full name can only contain letters and spaces.",
            FullNameRules.validationMessage("Nicholas Toh!")
        )
        assertEquals(
            "Full name can only contain letters and spaces.",
            FullNameRules.validationMessage("Nicholas. Toh")
        )
    }

    @Test
    fun blankFullNameStillShowsRequiredMessage() {
        assertEquals(
            "Enter your full name.",
            FullNameRules.validationMessage("   ")
        )
    }
}
