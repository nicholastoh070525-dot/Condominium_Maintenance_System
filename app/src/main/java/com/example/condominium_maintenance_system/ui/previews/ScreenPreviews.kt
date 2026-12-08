package com.example.condominium_maintenance_system.ui.previews

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.data.model.CommunityAnnouncement
import com.example.condominium_maintenance_system.data.model.MaintenanceFee
import com.example.condominium_maintenance_system.data.model.PaymentRecord
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.home.HomeScreen
import com.example.condominium_maintenance_system.ui.useraccess.home.AccountScreen
import com.example.condominium_maintenance_system.ui.useraccess.activity.AuthScreen
import com.example.condominium_maintenance_system.ui.screens.billing.BillingScreen
import com.example.condominium_maintenance_system.ui.theme.Condominium_Maintenance_SystemTheme
import com.example.condominium_maintenance_system.ui.useraccess.AuthUiState
@Preview(name = "Authentication", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun AuthPreview() {
    Condominium_Maintenance_SystemTheme(darkTheme = false) {
        AuthScreen(
            state = AuthUiState(loading = false),
            onSignIn = { _, _ -> },
            onRegister = {},
            onVerifyRegistration = {},
            onResendRegistration = {},
            onReturnToRegistration = {},
            onRequestPasswordReset = {},
            onVerifyRecovery = {},
            onResendRecovery = {},
            onResetPassword = {},
            onLogin = {},
            onCancelFlow = {},
            onClearFeedback = {}
        )
    }
}

@Preview(name = "Resident dashboard", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ResidentDashboardPreview() {
    Condominium_Maintenance_SystemTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            HomeScreen(
                role = UserRole.RESIDENT,
                profile = previewResident(),
                announcements = previewAnnouncements(),
                unreadCount = 3,
                loading = false,
                notificationsEnabled = true,
                onNavigate = {},
                onOpenNotifications = {},
                onAnnouncementRead = {}
            )
        }
    }
}

@Preview(name = "Management dashboard", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ManagementDashboardPreview() {
    Condominium_Maintenance_SystemTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            HomeScreen(
                role = UserRole.MANAGEMENT,
                profile = previewManagement(),
                announcements = previewAnnouncements(),
                unreadCount = 2,
                loading = false,
                notificationsEnabled = true,
                onNavigate = {},
                onOpenNotifications = {},
                onAnnouncementRead = {}
            )
        }
    }
}

@Preview(name = "Maintenance fee payment", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun BillingPreview() {
    Condominium_Maintenance_SystemTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BillingScreen(
                bills = listOf(
                    MaintenanceFee(
                        id = "preview",
                        month = "2026-11-01",
                        amount = "RM 285.00",
                        dueDate = "2026-11-15",
                        status = "UNPAID"
                    )
                ),
                payments = listOf(
                    PaymentRecord(
                        id = "preview-payment",
                        amount = "RM 285.00",
                        method = "DuitNow",
                        paidAt = "2026-10-12T10:30:00",
                        receiptNumber = "CT-20261012-001",
                        billId = "preview-bill"
                    )
                ),
                loading = false,
                paying = false,
                selectedBillId = "preview",
                onBillSelected = {},
                onContinuePayment = {},
                onOpenReceipt = {},
                onBack = {}
            )
        }
    }
}

@Preview(name = "Resident profile", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ResidentProfilePreview() {
    Condominium_Maintenance_SystemTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AccountScreen(
                role = UserRole.RESIDENT,
                profile = previewResident(),
                profiles = emptyList(),
                loading = false,
                onBack = {},
                onOpenVisitorForm = {},
                onSignOut = {}
            )
        }
    }
}

@Preview(name = "Management access", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ManagementAccessPreview() {
    Condominium_Maintenance_SystemTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AccountScreen(
                role = UserRole.MANAGEMENT,
                profile = UserProfile(
                    id = "manager",
                    fullName = "Nadia Safiya",
                    email = "management@condotrack.my",
                    phone = "+60 12 777 0198",
                    role = UserRole.MANAGEMENT,
                    avatarKey = "NS"
                ),
                profiles = listOf(previewResident()),
                loading = false,
                onBack = {},
                onOpenVisitorForm = {},
                onSignOut = {}
            )
        }
    }
}

private fun previewResident() = UserProfile(
    id = "resident",
    fullName = "Aina Mahmud",
    email = "aina.mahmud@gmail.com",
    phone = "+60 12 555 0182",
    role = UserRole.RESIDENT,
    unitId = "unit-a1512",
    unitCode = "A-15-12",
    avatarKey = "AM"
)

private fun previewManagement() = UserProfile(
    id = "manager",
    fullName = "Nadia Safiya",
    email = "management@condotrack.my",
    phone = "+60 12 777 0198",
    role = UserRole.MANAGEMENT,
    avatarKey = "NS"
)

private fun previewAnnouncements() = listOf(
    CommunityAnnouncement(
        id = "preview-1",
        authorId = "manager",
        authorName = "Nadia Safiya · Management",
        title = "Water supply interruption on 8 November",
        body = "Water will be unavailable from 10:00 AM to 2:00 PM while the booster pump is serviced.",
        pinned = true,
        createdAt = "2026-11-14T10:00:00Z"
    ),
    CommunityAnnouncement(
        id = "preview-2",
        authorId = "manager",
        authorName = "Nadia Safiya · Management",
        title = "Fire alarm inspection this Friday",
        body = "Access to each unit is required for approximately 15 minutes.",
        createdAt = "2026-11-13T09:00:00Z"
    )
)
