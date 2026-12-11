package com.example.condominium_maintenance_system.data.model

import android.net.Uri
import com.example.condominium_maintenance_system.data.model.UnitRules
import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.ui.booking.dayLabel

enum class UserRole(val displayName: String, val initials: String) {
    RESIDENT("Resident", "AM"),
    MANAGEMENT("Management", "NS");

    companion object {
        fun fromDatabase(value: String): UserRole =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) }
                ?: error("Unsupported CondoTrack role: $value")
    }
}


data class VisitorRequest(
    val name: String,
    val plate: String,
    val visitTime: String,
    val bay: String,
    val status: String,
    val id: String = "",
    val residentId: String = "",
    val vehicleColor: String = "Silver",
    val note: String = "",
    val unitCode: String = "",
    val residentName: String = "",
    val approvedAt: String? = null,
    val completedAt: String? = null,
    val updatedAt: String? = null,
    val passReference: String? = null,
    val reviewedById: String? = null,
    val reviewedByName: String? = null,
    val reviewedAt: String? = null
)

data class MaintenanceRequest(
    val id: String = "",
    val residentId: String = "",
    val residentName: String = "",
    val unitCode: String = "",
    val title: String,
    val category: String,
    val description: String,
    val urgency: String,
    val status: String,
    val photoUrls: List<String> = emptyList(),
    val technicianName: String? = null,
    val scheduledAt: String? = null,
    val report: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val completedById: String? = null,
    val completedByName: String? = null,
    val completedAt: String? = null
) {
    val reference: String
        get() = if (id.isBlank()) "MNT-NEW" else "MNT-${id.take(8).uppercase()}"

    val detail: String
        get() = "$category · $urgency"
}

data class MaintenanceRequestDraft(
    val title: String,
    val category: String,
    val description: String,
    val urgency: String,
    val photoUris: List<Uri> = emptyList()
)

data class MaintenanceRequestUpdate(
    val status: String,
    val technicianName: String?,
    val scheduledAt: String?,
    val report: String?,
    val photoUris: List<Uri> = emptyList()
)

data class MaintenanceTask(
    val id: String = "",
    val title: String,
    val requestId: String? = null,
    val unit: String,
    val assigneeId: String,
    val assigneeName: String,
    val priority: String,
    val scheduledAt: String,
    val status: String,
    val notes: String? = null,
    val report: String? = null,
    val vendorName: String? = null,
    val photoUrls: List<String> = emptyList(),
    val bookingBlockScope: BookingBlockScope = BookingBlockScope.NONE,
    val facilityId: String? = null,
    val createdAt: String? = null
)

data class MaintenanceTaskDraft(
    val title: String,
    val unit: String,
    val priority: String,
    val scheduledAt: String,
    val notes: String? = null,
    val assigneeId: String? = null,
    val assigneeName: String? = null,
    val vendorName: String? = null,
    val bookingBlockScope: BookingBlockScope = BookingBlockScope.NONE,
    val facilityId: String? = null
)

data class MaintenanceTaskAssignment(
    val assigneeId: String,
    val assigneeName: String,
    val scheduledAt: String,
    val vendorName: String? = null
)

enum class BookingBlockScope {
    NONE,
    FACILITY,
    ALL_FACILITIES;

    companion object {
        fun fromDatabase(value: String): BookingBlockScope =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) }
                ?: NONE
    }
}

data class FacilityBlock(
    val taskId: String,
    val title: String,
    val scope: BookingBlockScope,
    val facilityId: String?,
    val date: Int
)

data class FacilityBooking(
    val facility: String,
    val unit: String,
    val date: Int,
    val slot: String,
    val status: String,
    val id: String = "",
    val residentId: String = "",
    val residentName: String = "",
    val startMinute: Int = 0,
    val endMinute: Int = 0,
    val reviewedById: String? = null,
    val reviewedByName: String? = null,
    val reviewedAt: String? = null
) {
    val time: String
        get() = "${dayLabel(date)} · $slot"
}

enum class BookingListCategory(val label: String) {
    PENDING("Pending"),
    UPCOMING("Upcoming"),
    HISTORY("History")
}

fun FacilityBooking.listCategory(today: Int): BookingListCategory = when {
    status.equals("Pending", ignoreCase = true) -> BookingListCategory.PENDING
    status.equals("Approved", ignoreCase = true) && date >= today -> BookingListCategory.UPCOMING
    else -> BookingListCategory.HISTORY
}

data class Facility(
    val name: String,
    val symbol: String,
    val id: String = ""
)

fun FacilityBooking.occupiesSlot(): Boolean =
    status == "Pending" || status == "Approved"

fun formatMinutes(minutes: Int): String {
    val hour24 = minutes / 60
    val minute = minutes % 60
    val suffix = if (hour24 < 12) "AM" else "PM"
    val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    return "$hour12:${minute.toString().padStart(2, '0')} $suffix"
}

fun timeRangeLabel(startMinute: Int, endMinute: Int): String =
    "${formatMinutes(startMinute)} – ${formatMinutes(endMinute)}"

fun FacilityBooking.overlaps(facility: String, date: Int, startMinute: Int, endMinute: Int): Boolean =
    this.facility == facility && this.date == date && occupiesSlot() &&
            this.startMinute < endMinute && startMinute < this.endMinute

data class LostFoundItem(
    val title: String,
    val detail: String,
    val status: String,
    val kind: String,
    val id: String = "",
    val contact: String = "",
    val authorId: String = "",
    val authorRole: UserRole = UserRole.RESIDENT,
    val createdAt: String = "",
    val comments: List<LostFoundComment> = emptyList()
) {
    fun normalizedStatus(): String = when {
        status.equals("Claimed", ignoreCase = true) ||
            status.equals("Returned", ignoreCase = true) -> "CLAIMED"
        else -> "UNCLAIMED"
    }

    fun isResolved(): Boolean = normalizedStatus() == "CLAIMED"

    fun statusLabel(): String = normalizedStatus()

    fun canDelete(profile: UserProfile): Boolean =
        authorId == profile.id || profile.role == UserRole.MANAGEMENT

    fun canToggleClaimStatus(profile: UserProfile): Boolean =
        authorId == profile.id

    fun toggledClaimStatus(): String =
        if (isResolved()) "UNCLAIMED" else "CLAIMED"

    fun claimActionLabel(): String =
        if (isResolved()) "Mark as unclaimed" else "Mark as claimed"
}

data class LostFoundComment(
    val id: String,
    val itemId: String,
    val body: String,
    val authorId: String,
    val authorRole: UserRole,
    val createdAt: String
) {
    fun canDelete(profile: UserProfile): Boolean =
        authorId == profile.id || profile.role == UserRole.MANAGEMENT
}

data class CommunityNotice(
    val title: String,
    val body: String,
    val time: String,
    val pinned: Boolean = false,
    val read: Boolean = false
)

data class CommunityAnnouncement(
    val id: String,
    val authorId: String,
    val authorName: String,
    val title: String,
    val body: String,
    val pinned: Boolean = false,
    val createdAt: String,
    val read: Boolean = false,
    val readCount: Int = 0
)

enum class NotificationCategory(val label: String, val symbol: String) {
    LOGIN("Account", "✓"),
    MAINTENANCE("Maintenance", "✦"),
    PAYMENT("Payment", "▤"),
    BOOKING("Booking", "▣"),
    ANNOUNCEMENT("Announcement", "◖"),
    LOST_FOUND("Lost & found", "⌕"),
    VISITOR("Visitor", "◎");

    companion object {
        fun fromDatabase(value: String): NotificationCategory =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) }
                ?: ANNOUNCEMENT
    }
}

enum class NotificationScope(val label: String) {
    PERSONAL("Personal"),
    BROADCAST("Community")
}

val NotificationCategory.scope: NotificationScope
    get() = when (this) {
        NotificationCategory.ANNOUNCEMENT,
        NotificationCategory.LOST_FOUND -> NotificationScope.BROADCAST

        NotificationCategory.LOGIN,
        NotificationCategory.MAINTENANCE,
        NotificationCategory.PAYMENT,
        NotificationCategory.BOOKING,
        NotificationCategory.VISITOR -> NotificationScope.PERSONAL
    }

data class CondoNotification(
    val id: String,
    val recipientId: String,
    val category: NotificationCategory,
    val title: String,
    val body: String,
    val route: AppDestination,
    val isRead: Boolean,
    val createdAt: String,
    val dedupKey: String? = null
)

data class MaintenanceFee(
    val id: String = "",
    val month: String,
    val amount: String,
    val dueDate: String,
    val paidDate: String? = null,
    val status: String = if (paidDate == null) "UNPAID" else "PAID"
)

enum class BillingScopeMode {
    ALL,
    BLOCK,
    FLOOR_RANGE
}

data class BillingScope(
    val mode: BillingScopeMode,
    val block: String? = null,
    val startFloor: Int? = null,
    val endFloor: Int? = null
)

data class BillableUnit(
    val id: String,
    val block: String,
    val floor: Int,
    val room: Int,
    val unitCode: String,
    val residentName: String = "",
    val residentId: String = id
)

data class ManagementBill(
    val id: String,
    val unitId: String,
    val unitCode: String,
    val residentName: String,
    val billingMonth: String,
    val amount: Double,
    val dueDate: String,
    val status: String,
    val paidAt: String? = null,
    val residentId: String = ""
) {
    val reference: String
        get() = "BILL-${id.take(8).uppercase()}"
}

data class BillIssueResult(
    val issued: Int,
    val skipped: Int,
    val totalAmount: Double
)

data class ManagementBillingSnapshot(
    val bills: List<ManagementBill>,
    val units: List<BillableUnit>,
    val paidBills: List<ManagementBill>
)

enum class AccountStatus {
    ACTIVE,
    DEACTIVATED;

    companion object {
        fun fromDatabase(value: String?): AccountStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
                ?: DEACTIVATED
    }
}

data class UserProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val unitId: String? = null,
    val unitCode: String? = null,
    val avatarKey: String = "AM",
    val avatarUrl: String? = null,
    val accountStatus: AccountStatus = AccountStatus.ACTIVE
)

data class PaymentRecord(
    val id: String,
    val amount: String,
    val method: String,
    val paidAt: String,
    val receiptNumber: String,
    val billId: String,
    val unitId: String? = null
)

data class RegistrationDraft(
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: UserRole,
    val block: String? = null,
    val floor: Int? = null,
    val room: Int? = null
) {
    val unitCode: String?
        get() = if (block != null && floor != null && room != null) {
            if (UnitRules.isValid(block, floor, room)) UnitRules.code(block, floor, room) else null
        } else {
            null
        }
}

data class ProfileUpdateDraft(
    val fullName: String,
    val phone: String,
    val email: String,
    val avatarKey: String,
    val avatarUrl: String?,
    val block: String? = null,
    val floor: Int? = null,
    val room: Int? = null
)

data class UnitAvailability(
    val id: String,
    val block: String,
    val floor: Int,
    val room: Int,
    val unitCode: String
)
