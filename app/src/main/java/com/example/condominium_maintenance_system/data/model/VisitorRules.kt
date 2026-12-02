package com.example.condominium_maintenance_system.data.model

object VisitorRules {
    const val MAX_VEHICLE_TYPE_LENGTH = 40

    fun vehicleTypeValidationMessage(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isBlank() -> "Enter the visitor car type."
            trimmed.length > MAX_VEHICLE_TYPE_LENGTH ->
                "Car type must not exceed $MAX_VEHICLE_TYPE_LENGTH characters."
            else -> null
        }
    }
}
