package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.navigation.AppNavigationState
import com.example.condominium_maintenance_system.navigation.VisitorParkingTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigationStateTest {
    @Test
    fun billsBackReturnsToTheScreenThatOpenedIt() {
        val state = AppNavigationState(AppDestination.HOME)
            .navigateTo(AppDestination.ACCESS)
            .navigateTo(AppDestination.BILLING)

        assertEquals(AppDestination.ACCESS, state.goBack(AppDestination.HOME).current)
    }

    @Test
    fun receiptBackReturnsToBillingAfterCheckoutFlow() {
        val state = AppNavigationState(AppDestination.HOME)
            .navigateTo(AppDestination.ACCESS)
            .navigateTo(AppDestination.BILLING)
            .navigateTo(AppDestination.BILL_CHECKOUT)
            .navigateTo(AppDestination.BILL_PAYMENT_REVIEW)
            .navigateToReceipt()

        val bills = state.goBack(AppDestination.HOME)
        assertEquals(AppDestination.BILLING, bills.current)
        assertEquals(AppDestination.ACCESS, bills.goBack(AppDestination.HOME).current)
    }

    @Test
    fun receiptBackReturnsToBillingAfterCardPaymentFlow() {
        val state = AppNavigationState(AppDestination.HOME)
            .navigateTo(AppDestination.ACCESS)
            .navigateTo(AppDestination.BILLING)
            .navigateTo(AppDestination.BILL_CHECKOUT)
            .navigateTo(AppDestination.BILL_CARD_PAYMENT)
            .navigateToReceipt()

        val bills = state.goBack(AppDestination.HOME)
        assertEquals(AppDestination.BILLING, bills.current)
        assertEquals(AppDestination.ACCESS, bills.goBack(AppDestination.HOME).current)
    }

    @Test
    fun selectingBottomTabClearsPreviousScreenHistory() {
        val state = AppNavigationState(AppDestination.HOME)
            .navigateTo(AppDestination.ACCESS)
            .navigateTo(AppDestination.BILLING)
            .selectTab(AppDestination.BOOKINGS)

        assertTrue(state.backStack.isEmpty())
        assertEquals(AppDestination.HOME, state.goBack(AppDestination.HOME).current)
    }

    @Test
    fun visitorHistoryIsRestoredAfterClosingAVisitorRecord() {
        val state = AppNavigationState(AppDestination.HOME)
            .navigateTo(AppDestination.ACCESS)
            .navigateTo(AppDestination.VISITOR_PARKING)
            .selectVisitorParkingTab(VisitorParkingTab.HISTORY)
            .navigateTo(AppDestination.VISITOR_DETAIL)

        val returned = state.goBack(AppDestination.HOME)

        assertEquals(AppDestination.VISITOR_PARKING, returned.current)
        assertEquals(VisitorParkingTab.HISTORY, returned.visitorParkingTab)
    }
}
