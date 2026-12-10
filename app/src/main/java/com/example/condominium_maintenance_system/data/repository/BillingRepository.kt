package com.example.condominium_maintenance_system.data.repository

import com.example.condominium_maintenance_system.data.model.BillRow
import com.example.condominium_maintenance_system.data.model.BillingRules
import com.example.condominium_maintenance_system.data.model.NewBillPayload
import com.example.condominium_maintenance_system.data.model.NewPaymentPayload
import com.example.condominium_maintenance_system.data.model.PaymentRow
import com.example.condominium_maintenance_system.data.model.ProfileRow
import com.example.condominium_maintenance_system.data.model.UnitRow
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.model.BillIssueResult
import com.example.condominium_maintenance_system.data.model.BillableUnit
import com.example.condominium_maintenance_system.data.model.BillingScope
import com.example.condominium_maintenance_system.data.model.MaintenanceFee
import com.example.condominium_maintenance_system.data.model.ManagementBill
import com.example.condominium_maintenance_system.data.model.ManagementBillingSnapshot
import com.example.condominium_maintenance_system.data.model.PaymentRecord
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class BillingRepository {
    private val client
        get() = SupabaseProvider.client

    suspend fun getBills(residentId: String, unitId: String): List<MaintenanceFee> =
        client.from("condotrack_bills")
            .select {
                filter { eq("unit_id", unitId) }
            }
            .decodeList<BillRow>()
            .filter { it.residentId == null || it.residentId == residentId }
            .map { it.toDomain() }
            .sortedByDescending { it.month }

    suspend fun getPayments(residentId: String, unitId: String): List<PaymentRecord> =
        client.from("condotrack_payments")
            .select {
                filter { eq("unit_id", unitId) }
            }
            .decodeList<PaymentRow>()
            .filter { it.residentId == null || it.residentId == residentId }
            .map {
                PaymentRecord(
                    id = it.id,
                    amount = money(it.amount),
                    method = it.method,
                    paidAt = it.paidAt,
                    receiptNumber = it.receiptNumber,
                    billId = it.billId,
                    unitId = unitId
                )
            }

    suspend fun getManagementSnapshot(month: String): ManagementBillingSnapshot {
        val units = getBillableUnits()
        val allBills = getAllBillRows()
        val registeredResidentIds = units.mapTo(mutableSetOf()) { it.residentId }
        val mappedBills = toManagementBills(
            allBills.filter { it.residentId in registeredResidentIds },
            units.associateBy { it.residentId }
        )
        return ManagementBillingSnapshot(
            bills = mappedBills.filter { it.billingMonth == month },
            units = units,
            paidBills = mappedBills.filter { it.status.equals("PAID", true) }
        )
    }

    private fun toManagementBills(
        bills: List<BillRow>,
        units: Map<String, BillableUnit>
    ): List<ManagementBill> =
        bills
            .mapNotNull { bill ->
                val residentId = bill.residentId ?: return@mapNotNull null
                val unit = units[residentId] ?: return@mapNotNull null
                ManagementBill(
                    id = bill.id,
                    residentId = residentId,
                    unitId = bill.unitId,
                    unitCode = unit.unitCode,
                    residentName = unit.residentName,
                    billingMonth = bill.billingMonth,
                    amount = bill.amount,
                    dueDate = bill.dueDate,
                    status = bill.status,
                    paidAt = bill.paidAt
                )
            }
            .sortedWith(compareByDescending<ManagementBill> { it.billingMonth }.thenBy { it.unitCode })

    suspend fun getBillableUnits(): List<BillableUnit> {
        val profiles = getAllProfileRows()
            .filter { it.role.equals("RESIDENT", true) && it.unitId != null }
        val unitsById = getAllUnitRows().associateBy { it.id }
        return profiles
            .mapNotNull { profile ->
                val unit = profile.unitId?.let(unitsById::get)
                    ?: return@mapNotNull null
                BillableUnit(
                    id = unit.id,
                    block = unit.block,
                    floor = unit.floorNumber,
                    room = unit.roomNumber,
                    unitCode = unit.unitCode,
                    residentName = profile.fullName,
                    residentId = profile.userId
                )
            }
            .sortedWith(compareBy({ it.block }, { it.floor }, { it.room }, { it.residentName }))
    }

    suspend fun issueBills(
        month: String,
        amount: Double,
        dueDate: String,
        scope: BillingScope
    ): BillIssueResult {
        require(month.matches(Regex("\\d{4}-\\d{2}-01"))) { "Choose a valid billing month." }
        require(dueDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) { "Choose a valid due date." }
        val amountError = BillingRules.billAmountError(amount.toString())
        require(amountError == null) { amountError ?: "Enter a valid amount." }

        val eligibleUnits = BillingRules.unitsForScope(getBillableUnits(), scope)
        val existingResidentIds = getAllBillRows(month)
            .mapNotNullTo(mutableSetOf()) { it.residentId }
        val missingUnits = BillingRules.missingBillRecipients(
            eligibleUnits,
            existingResidentIds
        )

        if (missingUnits.isNotEmpty()) {
            client.from("condotrack_bills").insert(
                missingUnits.map { unit ->
                    NewBillPayload(
                        residentId = unit.residentId,
                        unitId = unit.id,
                        billingMonth = month,
                        amount = amount,
                        dueDate = dueDate,
                        status = "UNPAID"
                    )
                }
            )
        }

        return BillIssueResult(
            issued = missingUnits.size,
            skipped = eligibleUnits.size - missingUnits.size,
            totalAmount = missingUnits.size * amount
        )
    }

    suspend fun deleteUnpaidBillsForMonth(month: String): Int {
        require(month.matches(Regex("\\d{4}-\\d{2}-01"))) { "Choose a valid billing month." }
        val unpaidBefore = getAllBillRows(month).count {
            it.status.equals("UNPAID", ignoreCase = true)
        }
        if (unpaidBefore == 0) return 0

        client.from("condotrack_bills").delete {
            filter {
                eq("billing_month", month)
                eq("status", "UNPAID")
            }
        }

        val unpaidAfter = getAllBillRows(month).count {
            it.status.equals("UNPAID", ignoreCase = true)
        }
        check(unpaidAfter == 0) {
            "The unpaid bills could not be deleted. Check management delete permissions."
        }
        return unpaidBefore
    }

    suspend fun payBill(bill: MaintenanceFee, method: String): PaymentRecord {
        require(BillingRules.isSupportedPaymentMethod(method))
        val storedBill = client.from("condotrack_bills")
            .select { filter { eq("id", bill.id) } }
            .decodeList<BillRow>()
            .firstOrNull()
            ?: error("Maintenance bill not found.")
        check(storedBill.status.equals("UNPAID", true)) { "This maintenance fee is already paid." }

        val receiptNumber = createReceiptNumber()
        val payload = NewPaymentPayload(
            billId = storedBill.id,
            residentId = storedBill.residentId
                ?: error("Bill owner could not be loaded."),
            unitId = storedBill.unitId,
            amount = storedBill.amount,
            method = method,
            receiptNumber = receiptNumber
        )

        client.from("condotrack_payments").insert(payload)
        try {
            client.from("condotrack_bills").update(
                {
                    set("status", "PAID")
                    set("paid_at", isoTimestamp())
                }
            ) {
                filter {
                    eq("id", storedBill.id)
                    eq("status", "UNPAID")
                }
            }
            val updated = client.from("condotrack_bills")
                .select { filter { eq("id", storedBill.id) } }
                .decodeList<BillRow>()
                .firstOrNull()
                ?: error("Updated bill could not be loaded.")
            check(updated.status.equals("PAID", true)) { "Bill status could not be updated." }
        } catch (error: Throwable) {
            runCatching {
                client.from("condotrack_payments").delete {
                    filter { eq("receipt_number", receiptNumber) }
                }
            }
            throw error
        }

        val payment = client.from("condotrack_payments")
            .select { filter { eq("receipt_number", receiptNumber) } }
            .decodeList<PaymentRow>()
            .firstOrNull()
            ?: error("Payment receipt could not be loaded.")

        return PaymentRecord(
            id = payment.id,
            amount = money(payment.amount),
            method = payment.method,
            paidAt = payment.paidAt,
            receiptNumber = payment.receiptNumber,
            billId = payment.billId,
            unitId = storedBill.unitId
        )
    }

    private fun BillRow.toDomain() = MaintenanceFee(
        id = id,
        month = billingMonth,
        amount = money(amount),
        dueDate = dueDate,
        paidDate = paidAt,
        status = status
    )

    private fun money(amount: Double): String =
        "RM " + NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(amount)

    private fun isoTimestamp(): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())

    private fun createReceiptNumber(): String {
        val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val suffix = UUID.randomUUID().toString().replace("-", "").take(6).uppercase(Locale.US)
        return "CT-$date-$suffix"
    }

    private suspend fun getAllUnitRows(): List<UnitRow> {
        val result = mutableListOf<UnitRow>()
        var offset = 0L
        while (true) {
            val page = client.from("condotrack_units")
                .select {
                    order("id", Order.ASCENDING)
                    range(offset, offset + PAGE_SIZE - 1)
                }
                .decodeList<UnitRow>()
            result += page
            if (page.size < PAGE_SIZE) break
            offset += PAGE_SIZE
        }
        return result
    }

    private suspend fun getAllProfileRows(): List<ProfileRow> {
        val result = mutableListOf<ProfileRow>()
        var offset = 0L
        while (true) {
            val page = client.from("condotrack_profiles")
                .select {
                    order("id", Order.ASCENDING)
                    range(offset, offset + PAGE_SIZE - 1)
                }
                .decodeList<ProfileRow>()
            result += page
            if (page.size < PAGE_SIZE) break
            offset += PAGE_SIZE
        }
        return result
    }

    private suspend fun getAllBillRows(month: String? = null): List<BillRow> {
        val result = mutableListOf<BillRow>()
        var offset = 0L
        while (true) {
            val page = client.from("condotrack_bills")
                .select {
                    if (month != null) {
                        filter { eq("billing_month", month) }
                    }
                    order("id", Order.ASCENDING)
                    range(offset, offset + PAGE_SIZE - 1)
                }
                .decodeList<BillRow>()
            result += page
            if (page.size < PAGE_SIZE) break
            offset += PAGE_SIZE
        }
        return result
    }
}

private const val PAGE_SIZE = 1_000L
