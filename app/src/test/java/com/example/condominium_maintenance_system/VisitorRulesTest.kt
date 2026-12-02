package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.VisitorRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VisitorRulesTest {
    @Test
    fun carTypeIsRequired() {
        assertEquals(
            "Enter the visitor car type.",
            VisitorRules.vehicleTypeValidationMessage("   ")
        )
    }

    @Test
    fun carTypeUsesFreeTextWithinLimit() {
        assertNull(VisitorRules.vehicleTypeValidationMessage("Toyota Hilux pickup"))
        assertEquals(
            "Car type must not exceed 40 characters.",
            VisitorRules.vehicleTypeValidationMessage("A".repeat(41))
        )
    }
}
