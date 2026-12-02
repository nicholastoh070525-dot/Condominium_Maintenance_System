package com.example.condominium_maintenance_system.ui.navigation

import com.example.condominium_maintenance_system.ui.AppDestination

data class AppNavigationState(
    val current: AppDestination,
    val backStack: List<AppDestination> = emptyList()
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

    fun goBack(fallback: AppDestination): AppNavigationState {
        val next = backStack.lastOrNull() ?: fallback
        return copy(
            current = next,
            backStack = if (backStack.isEmpty()) emptyList() else backStack.dropLast(1)
        )
    }

    fun navigateToReceipt(): AppNavigationState {
        val parentStack = backStack.dropLastWhile {
            it == AppDestination.BILL_CHECKOUT || it == AppDestination.BILL_PAYMENT_REVIEW
        }
        val receiptHistory = if (parentStack.lastOrNull() == AppDestination.BILLING) {
            parentStack
        } else {
            parentStack + AppDestination.BILLING
        }
        return copy(current = AppDestination.BILL_RECEIPT, backStack = receiptHistory)
    }
}
