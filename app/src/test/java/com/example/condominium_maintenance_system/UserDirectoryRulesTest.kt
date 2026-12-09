package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.UserDirectoryRules
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Test

class UserDirectoryRulesTest {
    private val profiles = listOf(
        UserProfile(
            id = "1",
            fullName = "Nicholas Toh",
            email = "nicholas@example.com",
            phone = "123456789",
            role = UserRole.RESIDENT,
            unitCode = "B-12-18"
        ),
        UserProfile(
            id = "2",
            fullName = "Nadia Safiya",
            email = "nadia@example.com",
            phone = "123456780",
            role = UserRole.MANAGEMENT
        ),
        UserProfile(
            id = "3",
            fullName = "Aina Mahmud",
            email = "aina@example.com",
            phone = "123456781",
            role = UserRole.RESIDENT,
            unitCode = "A-15-12"
        )
    )

    @Test
    fun blankSearchReturnsAllProfiles() {
        assertEquals(profiles, UserDirectoryRules.filterByFullName(profiles, "   "))
    }

    @Test
    fun searchMatchesPartialNameIgnoringCaseAndOuterSpaces() {
        assertEquals(
            listOf("Nicholas Toh"),
            UserDirectoryRules.filterByFullName(profiles, "  nich  ")
                .map(UserProfile::fullName)
        )
    }

    @Test
    fun searchDoesNotMatchEmailOrUnit() {
        assertEquals(
            emptyList<UserProfile>(),
            UserDirectoryRules.filterByFullName(profiles, "nadia@example.com")
        )
        assertEquals(
            emptyList<UserProfile>(),
            UserDirectoryRules.filterByFullName(profiles, "B-12-18")
        )
    }

    @Test
    fun searchTreatsSpecialCharactersLiterally() {
        assertEquals(
            emptyList<UserProfile>(),
            UserDirectoryRules.filterByFullName(profiles, "[")
        )
    }
}
