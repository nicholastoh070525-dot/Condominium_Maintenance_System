package com.example.condominium_maintenance_system.data.model

import com.example.condominium_maintenance_system.data.model.VisitorRequest

object VisitorHistoryRules {
    fun active(visitors: List<VisitorRequest>): List<VisitorRequest> =
        visitors
            .filterNot(::isHistory)
            .sortedByDescending(::historyTimestamp)

    fun history(visitors: List<VisitorRequest>): List<VisitorRequest> =
        visitors
            .filter(::isHistory)
            .sortedByDescending(::historyTimestamp)

    fun isHistory(visitor: VisitorRequest): Boolean =
        visitor.status.equals("COMPLETE", ignoreCase = true) ||
            visitor.status.equals("REJECTED", ignoreCase = true)

    private fun historyTimestamp(visitor: VisitorRequest): Long =
        MaintenanceRules.parseTimestamp(visitor.updatedAt.orEmpty())?.time
            ?: MaintenanceRules.parseTimestamp(visitor.completedAt.orEmpty())?.time
            ?: MaintenanceRules.parseTimestamp(visitor.visitTime)?.time
            ?: Long.MIN_VALUE
}
