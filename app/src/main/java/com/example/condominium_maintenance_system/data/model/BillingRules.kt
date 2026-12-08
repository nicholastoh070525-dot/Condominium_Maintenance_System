package com.example.condominium_maintenance_system.data.model

import com.example.condominium_maintenance_system.data.model.BillableUnit
import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.data.model.BillingScope
import com.example.condominium_maintenance_system.data.model.BillingScopeMode
import com.example.condominium_maintenance_system.data.model.ManagementBill
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object BillingRules {
    data class PaymentMethod(
        val name: String,
        val description: String
    )

    val paymentMethods = listOf(
        PaymentMethod(
            name = "DuitNow",
            description = "Instant bank transfer using your DuitNow ID."
        ),
        PaymentMethod(
            name = "Maybank",
            description = "Pay using Maybank online banking."
        ),
        PaymentMethod(
            name = "RHB Bank",
            description = "Pay using RHB online banking."
        ),
        PaymentMethod(
            name = "Hong Leong Bank",
            description = "Pay using Hong Leong Connect."
        ),
        PaymentMethod(
            name = "FPX online banking",
            description = "Pay through your bank's FPX portal."
        )
    )

    fun isSupportedPaymentMethod(method: String): Boolean =
        paymentMethods.any { it.name == method }

    fun requiresCardDetails(method: String): Boolean =
        method in setOf("Maybank", "RHB Bank", "Hong Leong Bank", "FPX online banking")

    fun paymentDestination(method: String): AppDestination =
        if (requiresCardDetails(method)) {
            AppDestination.BILL_CARD_PAYMENT
        } else {
            AppDestination.BILL_PAYMENT_REVIEW
        }

    fun deletableBillsForMonth(
        bills: List<ManagementBill>,
        month: String
    ): List<ManagementBill> = bills.filter { bill ->
        bill.billingMonth == month && bill.status.equals("UNPAID", ignoreCase = true)
    }

    fun unitsForScope(units: List<BillableUnit>, scope: BillingScope): List<BillableUnit> =
        when (scope.mode) {
            BillingScopeMode.ALL -> units
            BillingScopeMode.BLOCK -> units.filter {
                it.block.equals(scope.block.orEmpty(), ignoreCase = true)
            }
            BillingScopeMode.FLOOR_RANGE -> {
                val start = scope.startFloor
                val end = scope.endFloor
                if (start == null || end == null) emptyList()
                else units.filter {
                    val blockMatches = scope.block.isNullOrBlank() ||
                        it.block.equals(scope.block, ignoreCase = true)
                    blockMatches && it.floor in minOf(start, end)..maxOf(start, end)
                }
            }
        }

    fun registeredUnits(
        units: List<BillableUnit>,
        registeredUnitIds: Set<String>
    ): List<BillableUnit> = units.filter { it.id in registeredUnitIds }

    fun effectiveStatus(bill: ManagementBill, today: String): String {
        if (bill.status.equals("PAID", ignoreCase = true)) return "PAID"
        return if (bill.dueDate.isNotBlank() && bill.dueDate < today) "OVERDUE" else "DUE"
    }

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

    fun parseDueDate(input: String): String? {
        val date = runCatching {
            SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
                isLenient = false
            }.parse(input.trim())
        }.getOrNull() ?: return null
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
    }

    fun formatDueDateInput(input: String): String {
        val digits = input.filter(Char::isDigit).take(8)
        return buildString {
            digits.forEachIndexed { index, char ->
                if (index == 2 || index == 4) append('/')
                append(char)
            }
        }
    }

    fun monthDate(year: Int, month: Int): String =
        String.format(Locale.US, "%04d-%02d-01", year, month + 1)

    fun monthLabel(value: String): String {
        val calendar = Calendar.getInstance().apply {
            val parts = value.split("-")
            clear()
            set(
                parts.getOrNull(0)?.toIntOrNull() ?: 2000,
                (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1,
                1
            )
        }
        return SimpleDateFormat("MMMM yyyy", Locale.US).format(calendar.time)
    }

    fun formatPaymentTimestamp(
        value: String?,
        timeZone: TimeZone = TimeZone.getDefault(),
        locale: Locale = Locale.US
    ): String {
        val date = MaintenanceRules.parseTimestamp(value.orEmpty()) ?: return "—"
        return SimpleDateFormat("d MMM yyyy, h:mm a", locale).apply {
            this.timeZone = timeZone
        }.format(date)
    }
}
