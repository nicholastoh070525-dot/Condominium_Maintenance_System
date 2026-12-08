package com.example.condominium_maintenance_system.navigation

import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.data.model.UserRole

enum class VisitorParkingTab(val label: String) {
    ACTIVE("Active"),
    HISTORY("History")
}

object NavigationDestinationRules {
    fun resolve(role: UserRole, requested: AppDestination): AppDestination = when (role) {
        UserRole.RESIDENT,
        UserRole.MANAGEMENT -> requested
    }
}

data class AppNavigationState(
    val current: AppDestination,
    val backStack: List<AppDestination> = emptyList(),
    val visitorParkingTab: VisitorParkingTab = VisitorParkingTab.ACTIVE
) {
    fun navigateTo(next: AppDestination): AppNavigationState =
        if (next == current) {
            this
        } else {
            copy(current = next, backStack = backStack + current)
        }

    fun selectTab(next: AppDestination): AppNavigationState =
        copy(current = next, backStack = emptyList())

    fun replace(next: AppDestination): AppNavigationState =
        copy(current = next)

    fun selectVisitorParkingTab(next: VisitorParkingTab): AppNavigationState =
        copy(visitorParkingTab = next)

    fun goBack(fallback: AppDestination): AppNavigationState {
        val next = backStack.lastOrNull() ?: fallback
        return copy(
            current = next,
            backStack = if (backStack.isEmpty()) emptyList() else backStack.dropLast(1)
        )
    }

    fun navigateToReceipt(): AppNavigationState {
        val parentStack = backStack.dropLastWhile {
            it == AppDestination.BILL_CHECKOUT ||
                it == AppDestination.BILL_CARD_PAYMENT ||
                it == AppDestination.BILL_PAYMENT_REVIEW
        }
        val receiptHistory = if (parentStack.lastOrNull() == AppDestination.BILLING) {
            parentStack
        } else {
            parentStack + AppDestination.BILLING
        }
        return copy(current = AppDestination.BILL_RECEIPT, backStack = receiptHistory)
    }
}
