package com.example.condominium_maintenance_system.navigation

enum class AppDestination {
    HOME,
    ACCESS,
    MAINTENANCE,
    BOOKINGS,
    LOST_FOUND,
    LOST_FOUND_DETAIL,
    ANNOUNCEMENTS,
    BILLING,
    BILL_CHECKOUT,
    BILL_CARD_PAYMENT,
    BILL_PAYMENT_REVIEW,
    BILL_RECEIPT,
    USER_DIRECTORY,
    PENDING_ACTIONS,
    APPROVED_OUTCOMES,
    CREATE_BILLS,
    NEW_REQUEST,
    VISITOR_PARKING,
    ADD_VISITOR,
    VISITOR_DETAIL,
    SETTINGS,
    EDIT_PROFILE,
    NOTIFICATIONS
}

data class NavItem(
    val destination: AppDestination,
    val label: String
)
