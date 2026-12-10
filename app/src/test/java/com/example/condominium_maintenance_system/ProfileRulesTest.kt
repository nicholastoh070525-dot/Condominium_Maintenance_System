package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.UnitRules
import com.example.condominium_maintenance_system.data.model.PhoneRules
import com.example.condominium_maintenance_system.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileRulesTest {
    @Test
    fun residentUnitCanBeParsedAndRebuilt() {
        val unit = UnitRules.parse("B-12-13")

        assertEquals("B", unit?.block)
        assertEquals(12, unit?.floor)
        assertEquals(13, unit?.room)
        assertEquals("B-12-13", unit?.code)
    }

    @Test
    fun invalidResidentUnitCannotBeParsed() {
        assertNull(UnitRules.parse("B-10-13"))
        assertNull(UnitRules.parse("C-12-13"))
        assertNull(UnitRules.parse("B-12-29"))
    }

    @Test
    fun databaseRoleIsCaseInsensitive() {
        assertEquals(UserRole.MANAGEMENT, UserRole.fromDatabase("MANAGEMENT"))
        assertEquals(UserRole.MANAGEMENT, UserRole.fromDatabase("management"))
        assertEquals(UserRole.RESIDENT, UserRole.fromDatabase("resident"))
    }

    @Test(expected = IllegalStateException::class)
    fun invalidDatabaseRoleIsRejected() {
        UserRole.fromDatabase("ADMIN")
    }

    @Test
    fun malaysianPhoneNumberIsAccepted() {
        assertNull(PhoneRules.validationMessage("108661002"))
        assertNull(PhoneRules.validationMessage("1123456789"))
        assertEquals("+60 10 866 1002", PhoneRules.normalize("010-866 1002"))
        assertEquals("+60 11 2345 6789", PhoneRules.normalize("1123456789"))
    }

    @Test
    fun phoneNumberCannotStartWithZero() {
        assertEquals(
            "Phone number must start with 1.",
            PhoneRules.validationMessage("0123456789")
        )
        assertEquals(
            "Phone number must start with 1.",
            PhoneRules.validationMessage("0")
        )
        assertEquals(
            "Phone number must start with 1.",
            PhoneRules.validationMessage("234567890")
        )
        assertEquals(
            "Phone number must start with 1.",
            PhoneRules.validationMessage("+60108661002")
        )
    }

    @Test
    fun malformedPhoneNumbersAreRejected() {
        listOf(
            "12345678",
            "11234567890",
            "10a8661002",
            "10-8661002"
        ).forEach { phone ->
            assertEquals(
                "Enter 9 or 10 digits after +60, starting with 1.",
                PhoneRules.validationMessage(phone)
            )
        }
    }

    @Test
    fun phonePrefixValidationShowsImmediateStartErrorOnlyWhenInvalid() {
        assertNull(PhoneRules.typingValidationMessage(""))
        assertNull(PhoneRules.typingValidationMessage("1"))
        assertNull(PhoneRules.typingValidationMessage("10866"))
        assertEquals(
            "Phone number must start with 1.",
            PhoneRules.typingValidationMessage("2")
        )
        assertEquals(
            "Phone number must start with 1.",
            PhoneRules.typingValidationMessage("0")
        )
        assertEquals(
            "Phone number must start with 1.",
            PhoneRules.typingValidationMessage("01")
        )
        assertEquals(
            "Phone number must start with 1.",
            PhoneRules.typingValidationMessage("a")
        )
        assertEquals(
            "Enter 9 or 10 digits after +60, starting with 1.",
            PhoneRules.typingValidationMessage("10a")
        )
    }

    @Test
    fun phoneLengthValidationWaitsForFullValidation() {
        assertEquals(
            "Enter 9 or 10 digits after +60, starting with 1.",
            PhoneRules.validationMessage("1")
        )
    }

    @Test
    fun phoneInputCannotContainMoreThanFifteenCharacters() {
        assertEquals("123456789012345", PhoneRules.limitInput("1234567890123456"))
        assertEquals(
            "12a345678901234",
            PhoneRules.limitInput("12a3456789012345")
        )
    }

    @Test
    fun phoneLengthErrorShowsImmediatelyAfterTenDigits() {
        assertNull(PhoneRules.typingValidationMessage("123456789"))
        assertNull(PhoneRules.typingValidationMessage("1234567890"))
        assertEquals(
            "Enter 9 or 10 digits after +60, starting with 1.",
            PhoneRules.typingValidationMessage("12345678901")
        )
    }
}
