package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.BillingRules
import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.data.model.BillableUnit
import com.example.condominium_maintenance_system.data.model.BillingScope
import com.example.condominium_maintenance_system.data.model.BillingScopeMode
import com.example.condominium_maintenance_system.data.model.ManagementBill
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BillingRulesTest {
    private val units = listOf(
        BillableUnit("a11", "A", 11, 1, "A-11-01", "Aina"),
        BillableUnit("a15", "A", 15, 1, "A-15-01", "Daniel"),
        BillableUnit("b20", "B", 20, 1, "B-20-01", "Mei")
    )

    @Test
    fun supportedPaymentMethodsIncludeRequestedBanks() {
        assertEquals(
            listOf(
                "DuitNow",
                "Maybank",
                "RHB Bank",
                "Hong Leong Bank",
                "FPX online banking"
            ),
            BillingRules.paymentMethods.map { it.name }
        )
        assertTrue(BillingRules.isSupportedPaymentMethod("Maybank"))
        assertTrue(BillingRules.isSupportedPaymentMethod("RHB Bank"))
        assertTrue(BillingRules.isSupportedPaymentMethod("Hong Leong Bank"))
    }

    @Test
    fun bankMethodsRequireCardDetailsButDuitNowDoesNot() {
        assertFalse(BillingRules.requiresCardDetails("DuitNow"))
        assertTrue(BillingRules.requiresCardDetails("Maybank"))
        assertTrue(BillingRules.requiresCardDetails("RHB Bank"))
        assertTrue(BillingRules.requiresCardDetails("Hong Leong Bank"))
        assertTrue(BillingRules.requiresCardDetails("FPX online banking"))
        assertFalse(BillingRules.requiresCardDetails("Unknown"))
    }

    @Test
    fun confirmPaymentRoutesBankMethodsToCardEntryOnly() {
        assertEquals(
            AppDestination.BILL_CARD_PAYMENT,
            BillingRules.paymentDestination("Maybank")
        )
        assertEquals(
            AppDestination.BILL_CARD_PAYMENT,
            BillingRules.paymentDestination("FPX online banking")
        )
        assertEquals(
            AppDestination.BILL_PAYMENT_REVIEW,
            BillingRules.paymentDestination("DuitNow")
        )
    }

    @Test
    fun floorRangeIncludesOnlyMatchingFloors() {
        val selected = BillingRules.unitsForScope(
            units,
            BillingScope(
                mode = BillingScopeMode.FLOOR_RANGE,
                block = "A",
                startFloor = 15,
                endFloor = 20
            )
        )

        assertEquals(listOf("A-15-01"), selected.map { it.unitCode })

        val blockB = BillingRules.unitsForScope(
            units,
            BillingScope(
                mode = BillingScopeMode.FLOOR_RANGE,
                block = "B",
                startFloor = 15,
                endFloor = 20
            )
        )
        assertEquals(listOf("B-20-01"), blockB.map { it.unitCode })
    }

    @Test
    fun incompleteFloorRangeSelectsNothing() {
        val selected = BillingRules.unitsForScope(
            units,
            BillingScope(mode = BillingScopeMode.FLOOR_RANGE, startFloor = 11)
        )

        assertTrue(selected.isEmpty())
    }

    @Test
    fun paymentTimestampUsesDeviceTimeZoneWithAmPm() {
        val timeZone = TimeZone.getTimeZone("Asia/Kuala_Lumpur")

        assertEquals(
            "2 Dec 2026, 10:05 PM",
            BillingRules.formatPaymentTimestamp(
                "2026-12-02T14:05:00Z",
                timeZone,
                Locale.US
            )
        )
        assertEquals(
            "2 Dec 2026, 9:05 AM",
            BillingRules.formatPaymentTimestamp(
                "2026-12-02T01:05:00Z",
                timeZone,
                Locale.US
            )
        )
    }

    @Test
    fun registeredUnitsIncludeBothBlocksAndExcludeUnregisteredUnits() {
        val allUnits = units + BillableUnit(
            "b21",
            "B",
            21,
            1,
            "B-21-01",
            "Unregistered"
        )

        val registered = BillingRules.registeredUnits(
            allUnits,
            setOf("a11", "b20")
        )

        assertEquals(
            listOf("A-11-01", "B-20-01"),
            registered.map { it.unitCode }
        )
    }

    @Test
    fun unpaidPastDueBillIsOverdueWhilePaidBillStaysPaid() {
        val unpaid = ManagementBill(
            id = "1",
            unitId = "a11",
            unitCode = "A-11-01",
            residentName = "Aina",
            billingMonth = "2026-11-01",
            amount = 285.0,
            dueDate = "2026-11-15",
            status = "UNPAID"
        )
        val paid = unpaid.copy(id = "2", dueDate = "2020-01-01", status = "PAID")

        assertEquals("OVERDUE", BillingRules.effectiveStatus(unpaid, "2026-11-18"))
        assertEquals("PAID", BillingRules.effectiveStatus(paid, "2026-11-18"))
    }

    @Test
    fun dueDateInputFormatsDigitsAsTyped() {
        assertEquals("15/11", BillingRules.formatDueDateInput("1511"))
        assertEquals("15/11/2026", BillingRules.formatDueDateInput("15112026"))
        assertEquals("15/11/2026", BillingRules.formatDueDateInput("15/11/202699"))
    }

    @Test
    fun billingMonthIsStoredAsFirstDayOfSelectedMonth() {
        assertEquals("2027-02-01", BillingRules.monthDate(2027, 1))
        assertEquals("February 2027", BillingRules.monthLabel("2027-02-01"))
    }

    @Test
    fun monthDeletionIncludesOnlyUnpaidBillsFromSelectedMonth() {
        val novemberUnpaid = ManagementBill(
            id = "1",
            unitId = "a11",
            unitCode = "A-11-01",
            residentName = "Aina",
            billingMonth = "2026-11-01",
            amount = 285.0,
            dueDate = "2026-11-15",
            status = "UNPAID"
        )
        val bills = listOf(
            novemberUnpaid,
            novemberUnpaid.copy(id = "2", unitId = "a12", status = "PAID"),
            novemberUnpaid.copy(id = "3", unitId = "b11", billingMonth = "2026-12-01")
        )

        val deletable = BillingRules.deletableBillsForMonth(bills, "2026-11-01")

        assertEquals(listOf("1"), deletable.map { it.id })
    }
}
