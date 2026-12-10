package com.example.condominium_maintenance_system.data.repository

import com.example.condominium_maintenance_system.data.model.FacilityBookingRow
import com.example.condominium_maintenance_system.data.model.BookingHistoryDismissalRow
import com.example.condominium_maintenance_system.data.model.FacilityBlockRow
import com.example.condominium_maintenance_system.data.model.FacilityRow
import com.example.condominium_maintenance_system.data.model.MaintenanceRules
import com.example.condominium_maintenance_system.data.model.NewFacilityBookingPayload
import com.example.condominium_maintenance_system.data.model.NewFacilityPayload
import com.example.condominium_maintenance_system.data.model.NewBookingHistoryDismissalPayload
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.model.BookingBlockScope
import com.example.condominium_maintenance_system.data.model.FacilityBlock
import com.example.condominium_maintenance_system.data.model.Facility
import com.example.condominium_maintenance_system.data.model.FacilityBooking
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.ui.booking.makeDate
import com.example.condominium_maintenance_system.data.model.overlaps
import com.example.condominium_maintenance_system.ui.booking.dateToIso
import com.example.condominium_maintenance_system.ui.booking.isoToDate
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import java.util.Calendar

private const val TABLE = "condotrack_facility_bookings"
private const val FACILITY_TABLE = "condotrack_facilities"
private const val HISTORY_DISMISSAL_TABLE = "condotrack_booking_history_dismissals"

class BookingRepository {
    private val client
        get() = SupabaseProvider.client

    suspend fun getAll(): List<FacilityBooking> =
        client.from(TABLE)
            .select()
            .decodeList<FacilityBookingRow>()
            .map { it.toDomain() }
            .sortedWith(compareBy({ it.date }, { it.slot }))

    suspend fun getDismissedBookingHistoryIds(userId: String): Set<String> =
        client.from(HISTORY_DISMISSAL_TABLE)
            .select { filter { eq("user_id", userId) } }
            .decodeList<BookingHistoryDismissalRow>()
            .mapTo(mutableSetOf()) { it.bookingId }

    suspend fun dismissBookingHistory(bookingId: String, userId: String) {
        val alreadyDismissed = client.from(HISTORY_DISMISSAL_TABLE)
            .select {
                filter {
                    eq("booking_id", bookingId)
                    eq("user_id", userId)
                }
                limit(1)
            }
            .decodeList<BookingHistoryDismissalRow>()
            .isNotEmpty()
        if (!alreadyDismissed) {
            client.from(HISTORY_DISMISSAL_TABLE).insert(
                NewBookingHistoryDismissalPayload(
                    bookingId = bookingId,
                    userId = userId
                )
            )
        }
    }

    suspend fun create(profile: UserProfile, booking: FacilityBooking) {
        val unitCode = profile.unitCode
        require(unitCode != null) { "Resident unit is required." }

        // 用数据库里最新的数据检查,不只看手机上的副本
        val clash = client.from(TABLE)
            .select { filter { eq("facility", booking.facility) } }
            .decodeList<FacilityBookingRow>()
            .map { it.toDomain() }
            .any { it.overlaps(booking.facility, booking.date, booking.startMinute, booking.endMinute) }
        check(!clash) { "That time is already booked. Please choose another time." }

        client.from(TABLE).insert(
            NewFacilityBookingPayload(
                residentId = profile.id,
                residentName = profile.fullName,
                unitCode = unitCode,
                facility = booking.facility,
                bookingDate = dateToIso(booking.date),
                slot = booking.slot,
                startMinute = booking.startMinute,
                endMinute = booking.endMinute
            )
        )
    }

    suspend fun updateStatus(
        bookingId: String,
        status: String,
        reviewerId: String? = null,
        reviewerName: String? = null
    ) {
        client.from(TABLE).update(
            {
                set("status", status)
                if (reviewerId != null && !reviewerName.isNullOrBlank()) {
                    set("reviewed_by_id", reviewerId)
                    set("reviewed_by_name", reviewerName.trim())
                    set("reviewed_at", isoTimestamp())
                }
            }
        ) {
            filter { eq("id", bookingId) }
        }

        val updated = client.from(TABLE)
            .select { filter { eq("id", bookingId) } }
            .decodeList<FacilityBookingRow>()
            .firstOrNull()
            ?: error("Booking not found.")
        check(updated.status == status) { "Booking could not be updated." }
    }

    private fun isoTimestamp(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(java.util.Date())

    suspend fun deletePendingBooking(bookingId: String, residentId: String) {
        client.from(TABLE).delete {
            filter {
                eq("id", bookingId)
                eq("resident_id", residentId)
                eq("status", "Pending")
            }
        }
        val remaining = client.from(TABLE)
            .select { filter { eq("id", bookingId) } }
            .decodeList<FacilityBookingRow>()
        check(remaining.isEmpty()) {
            "Only your own pending booking request can be deleted."
        }
    }

    // ---------- Facilities ----------

    suspend fun getFacilities(): List<Facility> =
        client.from(FACILITY_TABLE)
            .select()
            .decodeList<FacilityRow>()
            .map { Facility(name = it.name, symbol = it.symbol, id = it.id) }
            .sortedBy { it.name.lowercase() }

    suspend fun getFacilityBlocks(): List<FacilityBlock> =
        client.postgrest.rpc("get_active_facility_blocks")
            .decodeList<FacilityBlockRow>()
            .mapNotNull { row ->
                val scope = BookingBlockScope.fromDatabase(row.bookingBlockScope)
                if (scope == BookingBlockScope.NONE) {
                    return@mapNotNull null
                }
                val scheduled = MaintenanceRules.parseTimestamp(row.scheduledAt)
                    ?: return@mapNotNull null
                val calendar = Calendar.getInstance().apply { time = scheduled }
                FacilityBlock(
                    taskId = row.taskId,
                    title = row.title,
                    scope = scope,
                    facilityId = row.facilityId,
                    date = makeDate(
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH) + 1,
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                )
            }

    suspend fun addFacility(name: String, symbol: String) {
        client.from(FACILITY_TABLE).insert(
            NewFacilityPayload(name = name, symbol = symbol)
        )
    }

    suspend fun deleteFacility(facility: Facility) {
        // 还有 Pending 或 Approved 的预订时,不允许删除
        val active = client.from(TABLE)
            .select { filter { eq("facility", facility.name) } }
            .decodeList<FacilityBookingRow>()
            .filter { it.status == "Pending" || it.status == "Approved" }
        check(active.isEmpty()) {
            "This facility still has pending or approved bookings. Please handle them first."
        }

        client.from(FACILITY_TABLE).delete {
            filter { eq("id", facility.id) }
        }

        // 删除后再查一次,确认真的删掉了
        val remaining = client.from(FACILITY_TABLE)
            .select { filter { eq("id", facility.id) } }
            .decodeList<FacilityRow>()
        check(remaining.isEmpty()) { "Facility could not be deleted." }
    }

    private fun FacilityBookingRow.toDomain() = FacilityBooking(
        facility = facility,
        unit = unitCode,
        date = isoToDate(bookingDate),
        slot = slot,
        status = status,
        id = id,
        residentId = residentId,
        residentName = residentName,
        startMinute = startMinute,
        endMinute = endMinute,
        reviewedById = reviewedById,
        reviewedByName = reviewedByName,
        reviewedAt = reviewedAt
    )
}
