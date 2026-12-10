package com.example.condominium_maintenance_system.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.BookingRepository
import com.example.condominium_maintenance_system.data.model.Facility
import com.example.condominium_maintenance_system.data.model.FacilityBooking
import com.example.condominium_maintenance_system.data.model.FacilityBlock
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.occupiesSlot
import com.example.condominium_maintenance_system.data.model.overlaps
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.condominium_maintenance_system.ui.components.userMessage

data class BookingUiState(
    val bookings: List<FacilityBooking> = emptyList(),
    val facilities: List<Facility> = emptyList(),
    val facilityBlocks: List<FacilityBlock> = emptyList(),
    val loading: Boolean = false,
    val processingId: String? = null,
    val error: String? = null,
    val message: String? = null
)

class BookingViewModel(
    private val repository: BookingRepository = BookingRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(BookingUiState())
    val state: StateFlow<BookingUiState> = _state.asStateFlow()
    private var currentUserId: String? = null

    fun load(userId: String? = currentUserId) {
        if (!SupabaseProvider.isConfigured) return
        if (!userId.isNullOrBlank()) {
            currentUserId = userId
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                val dismissedIds = currentUserId
                    ?.let { userId ->
                        runCatching {
                            repository.getDismissedBookingHistoryIds(userId)
                        }.getOrDefault(emptySet())
                    }
                    .orEmpty()
                Triple(
                    repository.getAll().filterNot { it.id in dismissedIds },
                    repository.getFacilities(),
                    repository.getFacilityBlocks()
                )
            }
                .onSuccess { (bookings, facilities, facilityBlocks) ->
                    _state.update {
                        it.copy(
                            bookings = bookings,
                            facilities = facilities,
                            facilityBlocks = facilityBlocks,
                            loading = false
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(loading = false, error = error.userMessage("Unable to load facility bookings."))
                    }
                }
        }
    }

    fun add(
        profile: UserProfile,
        booking: FacilityBooking,
        onSubmitted: () -> Unit = {}
    ) {
        val taken = _state.value.bookings.any {
            it.overlaps(booking.facility, booking.date, booking.startMinute, booking.endMinute)
        }
        if (taken) {
            _state.update { it.copy(error = "That time is already booked. Please choose another time.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repository.create(profile, booking)
                repository.getAll()
            }
                .onSuccess { list ->
                    _state.update {
                        it.copy(
                            bookings = list,
                            loading = false,
                            message = "Facility booking request submitted."
                        )
                    }
                    onSubmitted()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = error.userMessage("Unable to submit booking. The time slot may have just been taken.")
                        )
                    }
                }
        }
    }

    fun updateStatus(
        booking: FacilityBooking,
        status: String,
        reviewerId: String? = null,
        reviewerName: String? = null,
        onUpdated: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(error = null, processingId = booking.id) }
            runCatching {
                repository.updateStatus(
                    bookingId = booking.id,
                    status = status,
                    reviewerId = reviewerId,
                    reviewerName = reviewerName
                )
                repository.getAll()
            }
                .onSuccess { list ->
                    _state.update {
                        it.copy(
                            bookings = list,
                            processingId = null,
                            message = "Booking $status."
                        )
                    }
                    onUpdated()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to update booking.")
                        )
                    }
                }
        }
    }

    fun deleteBooking(
        booking: FacilityBooking,
        residentId: String,
        onDeleted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _state.update { it.copy(processingId = booking.id, error = null) }
            runCatching {
                repository.deletePendingBooking(booking.id, residentId)
                repository.getAll()
            }
                .onSuccess { list ->
                    _state.update {
                        it.copy(
                            bookings = list,
                            processingId = null,
                            message = "Booking request deleted."
                        )
                    }
                    onDeleted()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            processingId = null,
                            error = error.userMessage("Unable to delete booking request.")
                        )
                    }
                }
        }
    }

    fun dismissBookingHistory(
        booking: FacilityBooking,
        userId: String,
        onDismissed: () -> Unit = {}
    ) {
        val previous = _state.value.bookings
        _state.update {
            it.copy(
                bookings = it.bookings.filterNot { bookingItem -> bookingItem.id == booking.id },
                error = null,
                message = null
            )
        }
        viewModelScope.launch {
            runCatching {
                repository.dismissBookingHistory(booking.id, userId)
            }.onSuccess {
                _state.update { it.copy(message = "Booking removed from your history.") }
                onDismissed()
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        bookings = previous,
                        error = error.userMessage("Unable to remove booking history.")
                    )
                }
            }
        }
    }

    fun clearBookingHistory(
        bookings: List<FacilityBooking>,
        userId: String
    ) {
        if (bookings.isEmpty()) return
        val previous = _state.value.bookings
        val bookingIds = bookings.mapTo(mutableSetOf()) { it.id }
        _state.update {
            it.copy(
                bookings = it.bookings.filterNot { booking -> booking.id in bookingIds },
                error = null,
                message = null
            )
        }
        viewModelScope.launch {
            runCatching {
                bookings.forEach { booking ->
                    repository.dismissBookingHistory(booking.id, userId)
                }
            }.onSuccess {
                _state.update { it.copy(message = "Booking history cleared.") }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        bookings = previous,
                        error = error.userMessage("Unable to clear booking history.")
                    )
                }
            }
        }
    }

    fun addFacility(name: String, symbol: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _state.update { it.copy(error = "Facility name is required.") }
            return
        }
        if (_state.value.facilities.any { it.name.equals(trimmed, ignoreCase = true) }) {
            _state.update { it.copy(error = "That facility already exists.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repository.addFacility(trimmed, symbol)
                repository.getFacilities()
            }
                .onSuccess { list ->
                    _state.update {
                        it.copy(facilities = list, loading = false, message = "Facility added.")
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(loading = false, error = error.userMessage("Unable to add facility."))
                    }
                }
        }
    }

    fun deleteFacility(facility: Facility) {
        val inUse = _state.value.bookings.any {
            it.facility == facility.name && it.occupiesSlot()
        }
        if (inUse) {
            _state.update {
                it.copy(error = "This facility still has pending or approved bookings. Please handle them first.")
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repository.deleteFacility(facility)
                repository.getFacilities()
            }
                .onSuccess { list ->
                    _state.update {
                        it.copy(facilities = list, loading = false, message = "Facility deleted.")
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(loading = false, error = error.userMessage("Unable to delete facility."))
                    }
                }
        }
    }

    fun clearFeedback() {
        _state.update { it.copy(error = null, message = null) }
    }
}
