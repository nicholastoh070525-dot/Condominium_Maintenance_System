package com.example.condominium_maintenance_system.data.model

object AccountStatusRules {
    const val DEACTIVATED_LOGIN_MESSAGE =
        "This email has been deactivated. Contact management to reactivate your account."

    fun canSignIn(status: AccountStatus): Boolean = status == AccountStatus.ACTIVE
}
