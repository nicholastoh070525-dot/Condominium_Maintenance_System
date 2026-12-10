package com.example.condominium_maintenance_system.data.model

object ManagementAuditRules {
    fun reviewedByText(name: String?): String =
        "Reviewed by: ${name?.trim().takeUnless { it.isNullOrBlank() } ?: "Not recorded"}"

    fun completedByText(name: String?): String =
        "Completed by: ${name?.trim().takeUnless { it.isNullOrBlank() } ?: "Not recorded"}"
}
