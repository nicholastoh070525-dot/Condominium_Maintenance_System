package com.example.condominium_maintenance_system.ui.booking.home

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.condominium_maintenance_system.ui.*
import com.example.condominium_maintenance_system.ui.components.*
import com.example.condominium_maintenance_system.ui.theme.*
import java.util.Calendar
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.data.model.BookingBlockScope
import com.example.condominium_maintenance_system.data.model.BookingListCategory
import com.example.condominium_maintenance_system.data.model.FacilityBlock
import com.example.condominium_maintenance_system.data.model.FacilityBooking
import com.example.condominium_maintenance_system.data.model.Facility
import com.example.condominium_maintenance_system.data.model.formatMinutes
import com.example.condominium_maintenance_system.data.model.occupiesSlot
import com.example.condominium_maintenance_system.data.model.overlaps
import com.example.condominium_maintenance_system.data.model.listCategory
import com.example.condominium_maintenance_system.data.model.timeRangeLabel
import com.example.condominium_maintenance_system.ui.booking.addDays
import com.example.condominium_maintenance_system.ui.booking.addMonths
import com.example.condominium_maintenance_system.ui.booking.dateDay
import com.example.condominium_maintenance_system.ui.booking.dateMonth
import com.example.condominium_maintenance_system.ui.booking.dateToIso
import com.example.condominium_maintenance_system.ui.booking.dateYear
import com.example.condominium_maintenance_system.ui.booking.dayLabel
import com.example.condominium_maintenance_system.ui.booking.daysInMonth
import com.example.condominium_maintenance_system.ui.booking.firstDayOffset
import com.example.condominium_maintenance_system.ui.booking.makeDate
import com.example.condominium_maintenance_system.ui.booking.monthTitle
import com.example.condominium_maintenance_system.ui.booking.todayDate

// The calendar can go forward up to December of this year
private const val LAST_YEAR = 2100

// What the calendar card shows: the days of a month, the 12 months of a year, or a page of years
private enum class CalendarMode { DAYS, MONTHS, YEARS }

private enum class ResidentBookingTab(val label: String) {
    BOOK("Book"),
    MY_BOOKINGS("My bookings")
}

private enum class ManagementBookingTab(val label: String) {
    REQUESTS("Requests"),
    SCHEDULE("Schedule"),
    FACILITIES("Facilities")
}

private val monthButtons = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

// Facility opening hours and booking rules
private const val OPEN_MINUTE = 8 * 60            // 8:00 AM
private const val CLOSE_MINUTE = 22 * 60          // 10:00 PM
private const val STEP_MINUTES = 30               // times can be picked every 30 minutes
private const val MAX_BOOKING_MINUTES = 4 * 60    // one booking can be at most 4 hours

// Timetable sizes
private val CELL_WIDTH = 34.dp                    // width of one 30-minute cell
private val ROW_HEIGHT = 48.dp
private val HEADER_HEIGHT = 36.dp
private val NAME_COLUMN_WIDTH = 108.dp

private val facilityAccents = listOf(
    BluePrimary,
    Purple,
    Gold,
    Color(0xFF3E5FBF),
    Success,
    Coral
)

private val symbolOptions = listOf("≈", "✧", "♨", "⚑", "✦", "★")

// The same facility name always gets the same accent colour.
private fun accentFor(name: String): Color =
    facilityAccents[(name.hashCode() and Int.MAX_VALUE) % facilityAccents.size]

private fun nowMinutes(): Int {
    val now = Calendar.getInstance()
    return now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
}

private fun roundUpToStep(minutes: Int): Int =
    ((minutes + STEP_MINUTES - 1) / STEP_MINUTES) * STEP_MINUTES

private fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> "$rest min"
        rest == 0 -> "$hours h"
        else -> "$hours h $rest min"
    }
}

private fun formatHourLabel(hour24: Int): String {
    val suffix = if (hour24 < 12) "AM" else "PM"
    val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
    return "$hour12 $suffix"
}

// How many minutes of the opening hours are still free for one facility on one day
private fun freeMinutesFor(bookings: List<FacilityBooking>, facility: String, day: Int): Int {
    val bookedCells = (OPEN_MINUTE until CLOSE_MINUTE step STEP_MINUTES).count { cell ->
        bookings.any { it.overlaps(facility, day, cell, cell + STEP_MINUTES) }
    }
    return (CLOSE_MINUTE - OPEN_MINUTE) - bookedCells * STEP_MINUTES
}

private fun blockForFacility(
    blocks: List<FacilityBlock>,
    facility: Facility,
    day: Int
): FacilityBlock? = blocks.firstOrNull { block ->
    block.date == day && (
        block.scope == BookingBlockScope.ALL_FACILITIES ||
            (block.scope == BookingBlockScope.FACILITY &&
                facility.id.isNotBlank() &&
                block.facilityId == facility.id)
        )
}

// Block colour and text colour in the timetable, by booking status
private fun blockColors(status: String): Pair<Color, Color> = when (status) {
    "Pending" -> Gold to Color(0xFF5A3B0C)
    else -> BluePrimary to Color.White
}

private fun statusTone(status: String): PillTone = when (status) {
    "Approved" -> PillTone.BLUE
    "Rejected" -> PillTone.CORAL
    "Cancelled" -> PillTone.PURPLE
    else -> PillTone.GOLD
}

@Composable
fun BookingScreen(
    role: UserRole,
    residentUnit: String,
    bookings: List<FacilityBooking>,
    facilities: List<Facility>,
    facilityBlocks: List<FacilityBlock> = emptyList(),
    loading: Boolean = false,
    processingId: String? = null,
    onBack: () -> Unit,
    onRefresh: () -> Unit = {},
    onAddBooking: (FacilityBooking) -> Unit,
    onBookingAction: (FacilityBooking, String) -> Unit,
    onDeleteBooking: (FacilityBooking) -> Unit = {},
    onDismissBookingHistory: (FacilityBooking) -> Unit = {},
    onClearBookingHistory: (List<FacilityBooking>) -> Unit = {},
    onAddFacility: (String, String) -> Unit,
    onDeleteFacility: (Facility) -> Unit,
    onAction: (String) -> Unit
) {
    val today = todayDate()
    var selectedDate by remember { mutableIntStateOf(today) }
    var viewYear by remember { mutableIntStateOf(dateYear(today)) }
    var viewMonth by remember { mutableIntStateOf(dateMonth(today)) }
    var calendarMode by remember { mutableStateOf(CalendarMode.DAYS) }
    var pickerYear by remember { mutableIntStateOf(dateYear(today)) }
    var showBookingDialog by remember { mutableStateOf(false) }
    var bookingToCancel by remember { mutableStateOf<FacilityBooking?>(null) }
    var bookingToDelete by remember { mutableStateOf<FacilityBooking?>(null) }
    var dialogFacility by remember { mutableStateOf("") }
    var showAddFacility by remember { mutableStateOf(false) }
    var facilityToDelete by remember { mutableStateOf<Facility?>(null) }
    var showTimetable by remember { mutableStateOf(false) }
    var bookingDetails by remember { mutableStateOf<FacilityBooking?>(null) }
    var bookingDecision by remember { mutableStateOf<BookingDecision?>(null) }
    var residentBookingCategory by remember { mutableStateOf(BookingListCategory.PENDING) }
    var managementBookingCategory by remember { mutableStateOf(BookingListCategory.PENDING) }
    var revealedHistoryBookingId by remember { mutableStateOf<String?>(null) }
    var historyBookingToDelete by remember { mutableStateOf<FacilityBooking?>(null) }
    var showClearBookingHistory by remember { mutableStateOf(false) }
    var residentTab by remember { mutableStateOf(ResidentBookingTab.BOOK) }
    var managementTab by remember { mutableStateOf(ManagementBookingTab.REQUESTS) }
    var showDateCalendar by remember { mutableStateOf(false) }
    val myBookings = bookings
        .filter { it.unit == residentUnit }
        .sortedWith(compareBy({ it.date }, { it.startMinute }))
    val residentBookingsByCategory = myBookings.groupBy { it.listCategory(today) }
    val managementBookingsByCategory = bookings.groupBy { it.listCategory(today) }
    val selectedResidentBookings = residentBookingsByCategory[residentBookingCategory].orEmpty()
    val selectedManagementBookings = managementBookingsByCategory[managementBookingCategory].orEmpty()
    val activeHistoryBookings = if (role == UserRole.RESIDENT) {
        residentBookingsByCategory[BookingListCategory.HISTORY].orEmpty()
    } else {
        managementBookingsByCategory[BookingListCategory.HISTORY].orEmpty()
    }
    val availableFacilities = facilities.filter { facility ->
        blockForFacility(facilityBlocks, facility, selectedDate) == null
    }
    val blockedFacilities = facilities.filter { facility ->
        blockForFacility(facilityBlocks, facility, selectedDate) != null
    }
    val maxDate = makeDate(LAST_YEAR, 12, 31)

    // Jump to one date and show its month in the calendar
    fun selectDate(date: Int) {
        selectedDate = date
        viewYear = dateYear(date)
        viewMonth = dateMonth(date)
        calendarMode = CalendarMode.DAYS
    }

    // Show another month; the selected date moves to today (this month) or the 1st (other months)
    fun showMonth(year: Int, month: Int) {
        selectDate(if (year == dateYear(today) && month == dateMonth(today)) today else makeDate(year, month, 1))
    }

    fun openBooking(facilityName: String) {
        if (loading) {
            onAction("Facility availability is still loading. Please try again in a moment.")
        } else if (selectedDate < today) {
            onAction("That date has already passed. Please choose another date.")
        } else if (
            facilities.firstOrNull { it.name == facilityName }?.let { facility ->
                blockForFacility(facilityBlocks, facility, selectedDate)
            } != null
        ) {
            onAction("This facility is unavailable because maintenance is scheduled.")
        } else {
            dialogFacility = facilityName
            showBookingDialog = true
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Facility booking",
            onBack = onBack,
            trailing = GlyphType.CALENDAR,
            onTrailing = {
                if (role == UserRole.RESIDENT) {
                    residentTab = ResidentBookingTab.BOOK
                    showDateCalendar = !showDateCalendar
                } else {
                    managementTab = ManagementBookingTab.SCHEDULE
                }
            }
        )
        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
            if (role == UserRole.RESIDENT) {
                SlidingSegmentedControl(
                    labels = ResidentBookingTab.entries.map { it.label },
                    selectedIndex = residentTab.ordinal,
                    onSelected = { index ->
                        residentTab = ResidentBookingTab.entries[index]
                        showDateCalendar = false
                        revealedHistoryBookingId = null
                    }
                )
            } else {
                SlidingSegmentedControl(
                    labels = ManagementBookingTab.entries.map { it.label },
                    selectedIndex = managementTab.ordinal,
                    onSelected = { index ->
                        managementTab = ManagementBookingTab.entries[index]
                        revealedHistoryBookingId = null
                    }
                )
            }
        }
        PullRefreshContainer(
            refreshing = loading,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            if (role == UserRole.RESIDENT && residentTab == ResidentBookingTab.BOOK) {
                item {
                    BookingDateSummaryCard(
                        selectedDate = selectedDate,
                        today = today,
                        calendarOpen = showDateCalendar,
                        onToggleCalendar = { showDateCalendar = !showDateCalendar }
                    )
                }
                item {
                    BookingAvailabilitySummary(
                        facilityCount = facilities.size,
                        availableCount = availableFacilities.size,
                        blockedFacilities = blockedFacilities
                    )
                }
            }
            if (
                (role == UserRole.RESIDENT &&
                    residentTab == ResidentBookingTab.BOOK &&
                    showDateCalendar) ||
                (role == UserRole.MANAGEMENT &&
                    managementTab == ManagementBookingTab.SCHEDULE)
            ) {
                item {
                    SectionTitle("Choose a date")
                    Spacer(Modifier.height(10.dp))
                    CalendarPicker(
                        mode = calendarMode,
                        year = viewYear,
                        month = viewMonth,
                        pickerYear = pickerYear,
                        selectedDate = selectedDate,
                        today = today,
                        bookedCount = { date ->
                            bookings.count { it.date == date && it.occupiesSlot() } +
                                    facilityBlocks.count { it.date == date }
                        },
                        onSelectDate = {
                            selectedDate = it
                            if (role == UserRole.RESIDENT) showDateCalendar = false
                        },
                        onPreviousMonth = {
                            val previous = addMonths(viewYear, viewMonth, -1)
                            showMonth(previous.first, previous.second)
                        },
                        onNextMonth = {
                            val next = addMonths(viewYear, viewMonth, 1)
                            showMonth(next.first, next.second)
                        },
                        onOpenMonths = {
                            pickerYear = viewYear
                            calendarMode = CalendarMode.MONTHS
                        },
                        onOpenYears = { calendarMode = CalendarMode.YEARS },
                        onPickerYearChange = { pickerYear = it },
                        onYearChosen = {
                            pickerYear = it
                            calendarMode = CalendarMode.MONTHS
                        },
                        onMonthChosen = { chosenYear, chosenMonth ->
                            if (chosenYear == viewYear && chosenMonth == viewMonth) {
                                calendarMode = CalendarMode.DAYS
                            } else {
                                showMonth(chosenYear, chosenMonth)
                            }
                        },
                        onToday = {
                            selectDate(today)
                            if (role == UserRole.RESIDENT) showDateCalendar = false
                        }
                    )
                }
            }
            if (
                (role == UserRole.RESIDENT && residentTab == ResidentBookingTab.BOOK) ||
                (role == UserRole.MANAGEMENT && managementTab == ManagementBookingTab.SCHEDULE)
            ) {
                item {
                    TimetableEntryCard(onClick = { showTimetable = true })
                }
            }
            if (role == UserRole.RESIDENT) {
                if (residentTab == ResidentBookingTab.BOOK) {
                item {
                    SectionTitle("Facilities on ${dayLabel(selectedDate)}")
                }
                items(facilities) { info ->
                    val block = blockForFacility(facilityBlocks, info, selectedDate)
                    val freeMinutes = if (!loading && block == null) {
                        freeMinutesFor(bookings, info.name, selectedDate)
                    } else {
                        0
                    }
                    FacilityRow(
                        info = info,
                        freeMinutes = freeMinutes,
                        maintenanceReason = block?.title
                    ) { openBooking(info.name) }
                }
                if (facilities.isEmpty()) {
                    item { EmptyStateCard("No facilities yet", "Management has not added any facilities.") }
                }
                }
                if (residentTab == ResidentBookingTab.MY_BOOKINGS) {
                item {
                    SectionTitle(
                        title = "My bookings",
                        action = if (
                            residentBookingCategory == BookingListCategory.HISTORY &&
                            selectedResidentBookings.isNotEmpty()
                        ) {
                            "Clear history"
                        } else {
                            null
                        },
                        onAction = { showClearBookingHistory = true }
                    )
                }
                item {
                    BookingCategoryChips(
                        selected = residentBookingCategory,
                        grouped = residentBookingsByCategory,
                        onSelected = {
                            residentBookingCategory = it
                            revealedHistoryBookingId = null
                        }
                    )
                }
                items(selectedResidentBookings, key = { it.id }) { booking ->
                    val content: @Composable () -> Unit = {
                        ResidentBookingCard(
                            booking = booking,
                            onClick = {
                                if (revealedHistoryBookingId == booking.id) {
                                    revealedHistoryBookingId = null
                                } else {
                                    bookingDetails = booking
                                }
                            },
                            onDelete = { bookingToDelete = booking },
                            onCancel = { bookingToCancel = booking }
                        )
                    }
                    if (residentBookingCategory == BookingListCategory.HISTORY) {
                        SwipeableBookingHistoryRow(
                            bookingId = booking.id,
                            revealed = revealedHistoryBookingId == booking.id,
                            onReveal = { revealedHistoryBookingId = booking.id },
                            onClose = {
                                if (revealedHistoryBookingId == booking.id) {
                                    revealedHistoryBookingId = null
                                }
                            },
                            onDelete = { historyBookingToDelete = booking },
                            content = content
                        )
                    } else {
                        content()
                    }
                }
                if (selectedResidentBookings.isEmpty()) {
                    item {
                        EmptyStateCard(
                            "No ${residentBookingCategory.label.lowercase()} bookings",
                            bookingCategoryEmptyMessage(residentBookingCategory, isManagement = false)
                        )
                    }
                }
                }
            } else {
                if (managementTab == ManagementBookingTab.FACILITIES) {
                item {
                    SectionTitle("Manage facilities", action = "Add facility") { showAddFacility = true }
                }
                items(facilities) { facility ->
                    ManageFacilityRow(facility) { facilityToDelete = facility }
                }
                if (facilities.isEmpty()) {
                    item { EmptyStateCard("No facilities yet", "Tap Add facility to create the first one.") }
                }
                }
                if (managementTab == ManagementBookingTab.REQUESTS) {
                item {
                    SectionTitle(
                        title = "Booking requests",
                        action = if (
                            managementBookingCategory == BookingListCategory.HISTORY &&
                            selectedManagementBookings.isNotEmpty()
                        ) {
                            "Clear history"
                        } else {
                            null
                        },
                        onAction = { showClearBookingHistory = true }
                    )
                }
                item {
                    BookingCategoryChips(
                        selected = managementBookingCategory,
                        grouped = managementBookingsByCategory,
                        onSelected = {
                            managementBookingCategory = it
                            revealedHistoryBookingId = null
                        },
                        management = true
                    )
                }
                items(selectedManagementBookings, key = { it.id }) { booking ->
                    val content: @Composable () -> Unit = {
                        ManagementBookingCard(
                            booking = booking,
                            category = managementBookingCategory,
                            onClick = {
                                if (revealedHistoryBookingId == booking.id) {
                                    revealedHistoryBookingId = null
                                } else {
                                    bookingDetails = booking
                                }
                            },
                            onApprove = { bookingDecision = BookingDecision(booking, "Approved") },
                            onReject = { bookingDecision = BookingDecision(booking, "Rejected") }
                        )
                    }
                    if (managementBookingCategory == BookingListCategory.HISTORY) {
                        SwipeableBookingHistoryRow(
                            bookingId = booking.id,
                            revealed = revealedHistoryBookingId == booking.id,
                            onReveal = { revealedHistoryBookingId = booking.id },
                            onClose = {
                                if (revealedHistoryBookingId == booking.id) {
                                    revealedHistoryBookingId = null
                                }
                            },
                            onDelete = { historyBookingToDelete = booking },
                            content = content
                        )
                    } else {
                        content()
                    }
                }
                if (selectedManagementBookings.isEmpty()) {
                    item {
                        EmptyStateCard(
                            "No ${bookingCategoryLabel(managementBookingCategory, true).lowercase()} bookings",
                            bookingCategoryEmptyMessage(managementBookingCategory, isManagement = true)
                        )
                    }
                }
                }
            }
            }
        }
        if (role == UserRole.RESIDENT && residentTab == ResidentBookingTab.BOOK) {
            PrimaryActionButton(
                text = "Book a facility",
                enabled = !loading && availableFacilities.isNotEmpty(),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                openBooking(availableFacilities.firstOrNull()?.name ?: "")
            }
        }
    }

    if (showBookingDialog) {
        BookingDialog(
            date = selectedDate,
            bookings = bookings,
            initialFacility = dialogFacility,
            facilities = facilities.filter { facility ->
                blockForFacility(facilityBlocks, facility, selectedDate) == null
            },
            residentUnit = residentUnit,
            minStart = if (selectedDate == today) roundUpToStep(nowMinutes()) else 0,
            onDismiss = { showBookingDialog = false },
            onSubmit = {
                onAddBooking(it)
                showBookingDialog = false
            }
        )
    }
    if (showTimetable) {
        TimetableDialog(
            date = selectedDate,
            maxDate = maxDate,
            today = today,
            facilities = facilities,
            bookings = bookings,
            facilityBlocks = facilityBlocks,
            role = role,
            residentUnit = residentUnit,
            onDayChange = { selectDate(it) },
            bookingProcessingId = processingId,
            onBookingAction = onBookingAction,
            onDismiss = { showTimetable = false }
        )
    }
    bookingToCancel?.let { target ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            title = { Text("Cancel this booking?") },
            text = {
                Text("${target.facility}\n${target.time}\n\nThe time slot will be released for other residents.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBookingAction(target, "Cancelled")
                        bookingToCancel = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Yes, cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) { Text("Keep booking") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
    bookingToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { bookingToDelete = null },
            title = { Text("Delete booking request?") },
            text = { Text("${target.facility}\n${target.time}") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteBooking(target)
                        bookingToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToDelete = null }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
    historyBookingToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { historyBookingToDelete = null },
            title = { Text("Remove from history?") },
            text = {
                Text(
                    "${target.facility}\n${target.time}\n\n" +
                            "This only removes the record from your own booking history."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDismissBookingHistory(target)
                        revealedHistoryBookingId = null
                        historyBookingToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { historyBookingToDelete = null }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
    if (showClearBookingHistory) {
        AlertDialog(
            onDismissRequest = { showClearBookingHistory = false },
            title = { Text("Clear booking history?") },
            text = {
                Text("All completed, rejected and cancelled records will be hidden from your account only.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearBookingHistory(activeHistoryBookings)
                        revealedHistoryBookingId = null
                        showClearBookingHistory = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear history")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearBookingHistory = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
    bookingDetails?.let { booking ->
        BookingDetailsDialog(
            booking = booking,
            onDismiss = { bookingDetails = null }
        )
    }
    bookingDecision?.let { decision ->
        val approving = decision.status == "Approved"
        AlertDialog(
            onDismissRequest = { bookingDecision = null },
            title = {
                Text(if (approving) "Approve this booking?" else "Reject this booking?")
            },
            text = {
                Text(
                    "${decision.booking.facility}\n" +
                            "Unit ${decision.booking.unit}\n" +
                            "${decision.booking.time}"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBookingAction(decision.booking, decision.status)
                        bookingDecision = null
                    },
                    colors = if (approving) {
                        ButtonDefaults.textButtonColors()
                    } else {
                        ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    }
                ) {
                    Text(if (approving) "Confirm approval" else "Confirm rejection")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingDecision = null }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
    if (showAddFacility) {
        AddFacilityDialog(
            onDismiss = { showAddFacility = false },
            onSubmit = { name, symbol ->
                onAddFacility(name, symbol)
                showAddFacility = false
            }
        )
    }
    facilityToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { facilityToDelete = null },
            title = { Text("Delete this facility?") },
            text = {
                Text("${target.name} will be removed for all residents. A facility with pending or approved bookings cannot be deleted.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteFacility(target)
                        facilityToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Yes, delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { facilityToDelete = null }) { Text("Keep facility") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

private data class BookingDecision(
    val booking: FacilityBooking,
    val status: String
)

@Composable
private fun BookingDateSummaryCard(
    selectedDate: Int,
    today: Int,
    calendarOpen: Boolean,
    onToggleCalendar: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        ),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (selectedDate == today) "Today" else "Selected date",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    dayLabel(selectedDate),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = onToggleCalendar) {
                Text(if (calendarOpen) "Close calendar" else "Change date")
            }
        }
    }
}

@Composable
private fun BookingAvailabilitySummary(
    facilityCount: Int,
    availableCount: Int,
    blockedFacilities: List<Facility>
) {
    val primaryAccent = MaterialTheme.colorScheme.primary
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(accentContainer(primaryAccent), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Glyph(
                        GlyphType.CALENDAR,
                        accentContent(primaryAccent),
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (facilityCount == 0) {
                            "No facilities configured"
                        } else {
                            "$availableCount of $facilityCount ${if (facilityCount == 1) "facility" else "facilities"} available"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (blockedFacilities.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = accentContainer(Coral),
                    contentColor = accentContent(Coral),
                    border = BorderStroke(1.dp, accentBorder(Coral))
                ) {
                    val names = blockedFacilities
                        .take(2)
                        .joinToString { it.name }
                    Text(
                        "Maintenance notice: $names ${if (blockedFacilities.size == 1) "is" else "are"} unavailable.",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingCategoryChips(
    selected: BookingListCategory,
    grouped: Map<BookingListCategory, List<FacilityBooking>>,
    onSelected: (BookingListCategory) -> Unit,
    management: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BookingListCategory.entries.forEach { category ->
            FilterChip(
                selected = selected == category,
                onClick = { onSelected(category) },
                label = {
                    Text(
                        "${bookingCategoryLabel(category, management)} " +
                                "(${grouped[category].orEmpty().size})"
                    )
                }
            )
        }
    }
}

private fun bookingCategoryLabel(
    category: BookingListCategory,
    management: Boolean
): String = when {
    category == BookingListCategory.PENDING && management -> "Needs review"
    else -> category.label
}

private fun bookingCategoryEmptyMessage(
    category: BookingListCategory,
    isManagement: Boolean
): String = when (category) {
    BookingListCategory.PENDING -> if (isManagement) {
        "No resident booking requests are waiting for review."
    } else {
        "You have no booking requests waiting for approval."
    }
    BookingListCategory.UPCOMING -> "Approved future bookings will appear here."
    BookingListCategory.HISTORY -> "Completed, rejected and cancelled bookings will appear here."
}

@Composable
private fun ResidentBookingCard(
    booking: FacilityBooking,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    val today = todayDate()
    CondoCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(booking.facility, style = MaterialTheme.typography.titleMedium)
                Text(
                    booking.time,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(booking.status, statusTone(booking.status))
        }
        if (booking.status.equals("Pending", ignoreCase = true) && booking.id.isNotBlank()) {
            TextButton(
                onClick = onDelete,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete request")
            }
        } else if (
            booking.status.equals("Approved", ignoreCase = true) &&
            booking.date >= today
        ) {
            TextButton(
                onClick = onCancel,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Cancel booking")
            }
        }
    }
}

@Composable
private fun ManagementBookingCard(
    booking: FacilityBooking,
    category: BookingListCategory,
    onClick: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    CondoCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(booking.facility, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${booking.unit} · ${booking.time}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(booking.status, statusTone(booking.status))
        }
        if (category == BookingListCategory.PENDING) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onApprove) {
                    Text("Approve")
                }
                TextButton(
                    onClick = onReject,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Reject")
                }
            }
        }
    }
}

@Composable
private fun SwipeableBookingHistoryRow(
    bookingId: String,
    revealed: Boolean,
    onReveal: () -> Unit,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val thresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .pointerInput(bookingId, revealed, thresholdPx) {
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    },
                    onDragEnd = {
                        if (!revealed && totalDrag <= -thresholdPx) {
                            onReveal()
                        } else if (revealed && totalDrag >= thresholdPx * 0.45f) {
                            onClose()
                        }
                    },
                    onDragCancel = { totalDrag = 0f }
                )
            }
    ) {
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
        if (revealed) {
            Surface(
                modifier = Modifier
                    .width(88.dp)
                    .fillMaxHeight()
                    .clickable {
                        onClose()
                        onDelete()
                    },
                shape = RectangleShape,
                color = MaterialTheme.colorScheme.error
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Glyph(
                        GlyphType.DELETE,
                        MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.onError,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingDetailsDialog(
    booking: FacilityBooking,
    onDismiss: () -> Unit
) {
    val dateLabel = dayLabel(booking.date)
    val dayName = dateLabel.substringBefore(',').trim().ifBlank { "—" }
    val dateText = dateLabel.substringAfter(',', "").trim().ifBlank { dateToIso(booking.date) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(booking.facility, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BookingDetailRow("Unit", booking.unit)
                BookingDetailRow("Day", dayName)
                BookingDetailRow("Date", dateText)
                BookingDetailRow(
                    "Time",
                    timeRangeLabel(booking.startMinute, booking.endMinute)
                        .takeIf { booking.startMinute < booking.endMinute }
                        ?: booking.slot
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Status",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatusPill(booking.status, statusTone(booking.status))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun BookingDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            modifier = Modifier.weight(2f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun CalendarPicker(
    mode: CalendarMode,
    year: Int,
    month: Int,
    pickerYear: Int,
    selectedDate: Int,
    today: Int,
    bookedCount: (Int) -> Int,
    onSelectDate: (Int) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenMonths: () -> Unit,
    onOpenYears: () -> Unit,
    onPickerYearChange: (Int) -> Unit,
    onYearChosen: (Int) -> Unit,
    onMonthChosen: (Int, Int) -> Unit,
    onToday: () -> Unit
) {
    val todayYear = dateYear(today)
    val todayMonth = dateMonth(today)
    CondoCard {
        when (mode) {
            CalendarMode.DAYS -> {
                PickerHeader(
                    title = monthTitle(year, month) + " ▾",
                    onTitleClick = onOpenMonths,
                    canGoPrevious = year * 12 + month > todayYear * 12 + todayMonth,
                    canGoNext = year * 12 + month < LAST_YEAR * 12 + 12,
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth
                )
                Spacer(Modifier.height(10.dp))
                DayGrid(
                    year = year,
                    month = month,
                    selectedDate = selectedDate,
                    today = today,
                    bookedCount = bookedCount,
                    onSelect = onSelectDate
                )
            }

            CalendarMode.MONTHS -> {
                PickerHeader(
                    title = "$pickerYear ▾",
                    onTitleClick = onOpenYears,
                    canGoPrevious = pickerYear > todayYear,
                    canGoNext = pickerYear < LAST_YEAR,
                    onPrevious = { onPickerYearChange(pickerYear - 1) },
                    onNext = { onPickerYearChange(pickerYear + 1) }
                )
                Spacer(Modifier.height(10.dp))
                monthButtons.chunked(3).forEachIndexed { rowIndex, names ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        names.forEachIndexed { columnIndex, name ->
                            val monthNumber = rowIndex * 3 + columnIndex + 1
                            PickerCell(
                                label = name,
                                selected = pickerYear == year && monthNumber == month,
                                current = pickerYear == todayYear && monthNumber == todayMonth,
                                enabled = pickerYear * 12 + monthNumber >= todayYear * 12 + todayMonth,
                                modifier = Modifier.weight(1f),
                                onClick = { onMonthChosen(pickerYear, monthNumber) }
                            )
                        }
                    }
                }
            }

            CalendarMode.YEARS -> {
                YearGrid(
                    pickerYear = pickerYear,
                    viewYear = year,
                    todayYear = todayYear,
                    onYearChosen = onYearChosen
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (mode == CalendarMode.DAYS) {
                Box(Modifier.size(6.dp).background(Gold, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Has bookings · Today is outlined · Past dates are unavailable",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    if (mode == CalendarMode.MONTHS) "Choose a month" else "Choose a year",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onToday) { Text("Today") }
        }
    }
}

// The top row of the calendar card: previous button, title (tap to go one level up), next button
@Composable
private fun PickerHeader(
    title: String,
    onTitleClick: (() -> Unit)?,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        DayArrow("‹", enabled = canGoPrevious, onClick = onPrevious)
        Text(
            title,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .then(if (onTitleClick != null) Modifier.clickable(onClick = onTitleClick) else Modifier)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleMedium
        )
        DayArrow("›", enabled = canGoNext, onClick = onNext)
    }
}

@Composable
private fun DayGrid(
    year: Int,
    month: Int,
    selectedDate: Int,
    today: Int,
    bookedCount: (Int) -> Int,
    onSelect: (Int) -> Unit
) {
    val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val cells: List<Int?> =
        List<Int?>(firstDayOffset(year, month)) { null } + (1..daysInMonth(year, month)).toList()
    val weeks = cells.chunked(7)
    Row(modifier = Modifier.fillMaxWidth()) {
        weekdays.forEach { name ->
            Text(
                name,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Spacer(Modifier.height(4.dp))
    weeks.forEach { week ->
        Row(modifier = Modifier.fillMaxWidth()) {
            for (index in 0 until 7) {
                val day = week.getOrNull(index)
                if (day == null) {
                    Spacer(Modifier.weight(1f).aspectRatio(1f))
                } else {
                    val date = makeDate(year, month, day)
                    CalendarCell(
                        day = day,
                        selected = date == selectedDate,
                        past = date < today,
                        isToday = date == today,
                        hasBookings = bookedCount(date) > 0,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(date) }
                    )
                }
            }
        }
    }
}

// A page of 12 years (3 columns x 4 rows)
@Composable
private fun YearGrid(
    pickerYear: Int,
    viewYear: Int,
    todayYear: Int,
    onYearChosen: (Int) -> Unit
) {
    var pageStart by remember { mutableIntStateOf(todayYear + ((pickerYear - todayYear) / 12) * 12) }
    val pageEnd = minOf(pageStart + 11, LAST_YEAR)
    PickerHeader(
        title = "$pageStart – $pageEnd",
        onTitleClick = null,
        canGoPrevious = pageStart > todayYear,
        canGoNext = pageStart + 12 <= LAST_YEAR,
        onPrevious = { pageStart -= 12 },
        onNext = { pageStart += 12 }
    )
    Spacer(Modifier.height(10.dp))
    (pageStart..pageEnd).toList().chunked(3).forEach { years ->
        Row(modifier = Modifier.fillMaxWidth()) {
            years.forEach { year ->
                PickerCell(
                    label = year.toString(),
                    selected = year == viewYear,
                    current = year == todayYear,
                    enabled = year >= todayYear,
                    modifier = Modifier.weight(1f),
                    onClick = { onYearChosen(year) }
                )
            }
            repeat(3 - years.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

// One button of the month grid or the year grid
@Composable
private fun PickerCell(
    label: String,
    selected: Boolean,
    current: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .padding(4.dp)
            .height(44.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .then(
                if (current && !selected) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                selected -> MaterialTheme.colorScheme.onPrimary
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

@Composable
private fun CalendarCell(
    day: Int,
    selected: Boolean,
    past: Boolean,
    isToday: Boolean,
    hasBookings: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val textColor = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        past -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val dotColor = when {
        !hasBookings -> Color.Transparent
        selected -> MaterialTheme.colorScheme.onPrimary
        else -> Gold
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .then(
                if (isToday && !selected) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = !past, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(day.toString(), style = MaterialTheme.typography.labelLarge, color = textColor)
            Spacer(Modifier.height(2.dp))
            Box(Modifier.size(5.dp).background(dotColor, CircleShape))
        }
    }
}

@Composable
private fun FacilityRow(
    info: Facility,
    freeMinutes: Int,
    maintenanceReason: String?,
    onClick: () -> Unit
) {
    val total = CLOSE_MINUTE - OPEN_MINUTE
    val accent = accentFor(info.name)
    val background = accentContainer(accent)
    val foreground = accentContent(accent)
    val (label, tone) = when {
        maintenanceReason != null -> "Maintenance" to PillTone.CORAL
        freeMinutes <= 0 -> "Full" to PillTone.CORAL
        freeMinutes < total -> "Limited" to PillTone.GOLD
        else -> "Available" to PillTone.BLUE
    }
    CondoCard(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(enabled = freeMinutes > 0 && maintenanceReason == null, onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(background, RoundedCornerShape(17.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(info.symbol, color = foreground, style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(info.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    when {
                        maintenanceReason != null ->
                            "Unavailable: $maintenanceReason"
                        freeMinutes <= 0 -> "Fully booked on this day"
                        else -> "${formatDuration(freeMinutes)} free of ${formatDuration(total)}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(label, tone)
        }
    }
}

@Composable
private fun ManageFacilityRow(facility: Facility, onDelete: () -> Unit) {
    val accent = accentFor(facility.name)
    val background = accentContainer(accent)
    val foreground = accentContent(accent)
    CondoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(background, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(facility.symbol, color = foreground, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                facility.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(
                onClick = onDelete,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete")
            }
        }
    }
}

@Composable
private fun AddFacilityDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var symbol by remember { mutableStateOf(symbolOptions.first()) }
    FormDialog(title = "Add a facility", onDismiss = onDismiss) {
        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 30) name = it },
            label = { Text("Facility name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Icon", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            symbolOptions.forEach { option ->
                val selected = option == symbol
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(shape)
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .border(
                            1.5.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape
                        )
                        .clickable { symbol = option },
                    contentAlignment = Alignment.Center
                ) {
                    Text(option, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryActionButton(text = "Add facility", enabled = name.isNotBlank()) {
            onSubmit(name.trim(), symbol)
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    enabled: Boolean = true,
    note: String? = null,
    onClick: () -> Unit
) {
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
        if (note != null) {
            Text(
                note,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))
        }
        Box(
            modifier = Modifier
                .size(18.dp)
                .border(
                    2.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    CircleShape
                )
                .padding(4.dp)
        ) {
            if (selected) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primary, CircleShape))
            }
        }
    }
}

@Composable
private fun TimetableEntryCard(onClick: () -> Unit) {
    CondoCard(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Glyph(GlyphType.CALENDAR, MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Booking timetable", style = MaterialTheme.typography.titleMedium)
                Text(
                    "See which facilities are booked, and when, on the selected date.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text("›", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TimetableDialog(
    date: Int,
    maxDate: Int,
    today: Int,
    facilities: List<Facility>,
    bookings: List<FacilityBooking>,
    facilityBlocks: List<FacilityBlock>,
    role: UserRole,
    residentUnit: String,
    onDayChange: (Int) -> Unit,
    bookingProcessingId: String?,
    onBookingAction: (FacilityBooking, String) -> Unit,
    onDismiss: () -> Unit
) {
    val totalCells = (CLOSE_MINUTE - OPEN_MINUTE) / STEP_MINUTES
    val gridWidth = CELL_WIDTH * totalCells
    val hours = (OPEN_MINUTE / 60) until (CLOSE_MINUTE / 60)
    val horizontalState = rememberScrollState()
    val verticalState = rememberScrollState()
    val surface = MaterialTheme.colorScheme.surface
    val lineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val density = LocalDensity.current
    var selectedBooking by remember { mutableStateOf<FacilityBooking?>(null) }
    var decisionToConfirm by remember { mutableStateOf<BookingDecision?>(null) }

    LaunchedEffect(date, bookings, facilities) {
        val dayBookings = bookings.filter { it.date == date && it.occupiesSlot() }
        val firstBookedFacility = facilities.indexOfFirst { facility ->
            dayBookings.any { it.facility == facility.name }
        }
        if (firstBookedFacility > 0) {
            verticalState.scrollTo(
                with(density) { (ROW_HEIGHT * firstBookedFacility).roundToPx() }
            )
        } else {
            verticalState.scrollTo(0)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Booking timetable", style = MaterialTheme.typography.headlineMedium)
                    Surface(
                        modifier = Modifier
                            .size(42.dp)
                            .clickable(onClick = onDismiss),
                        shape = RoundedCornerShape(15.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Glyph(GlyphType.CLOSE, MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DayArrow("‹", enabled = date > today) { onDayChange(addDays(date, -1)) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(dayLabel(date), style = MaterialTheme.typography.titleMedium)
                        if (date == today) {
                            Text("Today", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    DayArrow("›", enabled = date < maxDate) { onDayChange(addDays(date, 1)) }
                }
                Text(
                    "${formatMinutes(OPEN_MINUTE)} — ${formatMinutes(CLOSE_MINUTE)}",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(9.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LegendItem(BluePrimary, "Approved")
                    LegendItem(Gold, "Pending")
                    LegendItem(Color.Transparent, "Free", outlined = true)
                }
                if (role == UserRole.RESIDENT) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your own bookings have a dark outline.",
                        modifier = Modifier.padding(horizontal = 20.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "Swipe sideways for later times. Tap a booking block for its full details.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                if (facilities.isEmpty()) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        EmptyStateCard("No facilities yet", "Facilities added by management will appear here.")
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .width(NAME_COLUMN_WIDTH)
                                        .height(HEADER_HEIGHT)
                                        .background(surface)
                                        .padding(start = 10.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        "Facility",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(HEADER_HEIGHT)
                                        .background(surface)
                                        .horizontalScroll(horizontalState)
                                ) {
                                    hours.forEach { hour ->
                                        Box(
                                            modifier = Modifier
                                                .width(CELL_WIDTH * 2)
                                                .fillMaxHeight()
                                                .drawBehind {
                                                    drawLine(
                                                        lineColor,
                                                        Offset(0f, 0f),
                                                        Offset(0f, size.height),
                                                        strokeWidth = 1f
                                                    )
                                                },
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                formatHourLabel(hour),
                                                modifier = Modifier.padding(start = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(verticalState)
                            ) {
                                Column(modifier = Modifier.width(NAME_COLUMN_WIDTH)) {
                                    facilities.forEachIndexed { index, facility ->
                                        val symbolColor = accentContent(accentFor(facility.name))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(ROW_HEIGHT)
                                                .background(
                                                    if (index % 2 == 0) surface
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.18f)
                                                )
                                                .drawBehind {
                                                    drawLine(
                                                        lineColor,
                                                        Offset(0f, size.height),
                                                        Offset(size.width, size.height),
                                                        strokeWidth = 1f
                                                    )
                                                }
                                                .padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                facility.symbol,
                                                color = symbolColor,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                facility.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(horizontalState)
                                ) {
                                    Box(modifier = Modifier.width(gridWidth)) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                    facilities.forEachIndexed { index, facility ->
                                        val maintenanceBlock = blockForFacility(
                                            facilityBlocks,
                                            facility,
                                            date
                                        )
                                        TimetableRow(
                                            bookings = bookings.filter {
                                                it.facility == facility.name &&
                                                        it.date == date &&
                                                        it.occupiesSlot()
                                            },
                                            role = role,
                                            residentUnit = residentUnit,
                                            cellWidth = CELL_WIDTH,
                                            totalCells = totalCells,
                                            maintenanceBlock = maintenanceBlock,
                                            selectedBookingId = selectedBooking?.id,
                                            alternateRow = index % 2 == 1,
                                            onBookingClick = { selectedBooking = it }
                                        )
                                    }
                                    }
                                    if (date == today && nowMinutes() in OPEN_MINUTE..CLOSE_MINUTE) {
                                        val nowX = CELL_WIDTH *
                                                ((nowMinutes() - OPEN_MINUTE) / STEP_MINUTES.toFloat())
                                        val currentTimeColor = MaterialTheme.colorScheme.primary
                                        Canvas(modifier = Modifier.matchParentSize()) {
                                            drawLine(
                                                color = currentTimeColor,
                                                start = Offset(nowX.toPx(), 0f),
                                                end = Offset(nowX.toPx(), size.height),
                                                strokeWidth = 2.dp.toPx()
                                            )
                                            drawCircle(
                                                color = currentTimeColor,
                                                radius = 3.dp.toPx(),
                                                center = Offset(nowX.toPx(), 3.dp.toPx())
                                            )
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }
                }
                }

                selectedBooking?.let { booking ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.34f))
                            .clickable { selectedBooking = null }
                    )
                    TimetableBookingPanel(
                        booking = booking,
                        role = role,
                        processing = bookingProcessingId == booking.id,
                        onClose = { selectedBooking = null },
                        onDecision = { status ->
                            decisionToConfirm = BookingDecision(booking, status)
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    )
                }
            }
        }
    }

    decisionToConfirm?.let { decision ->
        val approving = decision.status == "Approved"
        AlertDialog(
            onDismissRequest = { decisionToConfirm = null },
            title = {
                Text(if (approving) "Approve this booking?" else "Reject this booking?")
            },
            text = {
                Text(
                    "${decision.booking.facility}\n" +
                            "Unit ${decision.booking.unit}\n" +
                            "${decision.booking.time}"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBookingAction(decision.booking, decision.status)
                        decisionToConfirm = null
                    },
                    colors = if (approving) {
                        ButtonDefaults.textButtonColors()
                    } else {
                        ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    }
                ) {
                    Text(if (approving) "Confirm approval" else "Confirm rejection")
                }
            },
            dismissButton = {
                TextButton(onClick = { decisionToConfirm = null }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun FullDayTimetableAgenda(
    date: Int,
    facilities: List<Facility>,
    bookings: List<FacilityBooking>,
    facilityBlocks: List<FacilityBlock>,
    role: UserRole,
    residentUnit: String,
    onBookingClick: (FacilityBooking) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBookings = bookings.filter { it.date == date && it.occupiesSlot() }
    val maintenanceBlocks = facilityBlocks.filter { it.date == date }
    val hours = (OPEN_MINUTE / 60) until (CLOSE_MINUTE / 60)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (maintenanceBlocks.isNotEmpty()) {
            item(key = "maintenance") {
                MaintenanceAgendaNotice(
                    blocks = maintenanceBlocks,
                    facilities = facilities
                )
            }
        }
        items(hours.toList(), key = { it }) { hour ->
            val hourStart = hour * 60
            val hourEnd = hourStart + 60
            val currentBookings = activeBookings.filter { booking ->
                booking.startMinute < hourEnd && booking.endMinute > hourStart
            }
            FullDayHourRow(
                hour = hour,
                date = date,
                today = todayDate(),
                bookings = currentBookings,
                role = role,
                residentUnit = residentUnit,
                onBookingClick = onBookingClick
            )
        }
        item(key = "closing") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "22:00",
                    modifier = Modifier.width(58.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
                Text(
                    "Facility closes",
                    modifier = Modifier.padding(start = 10.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MaintenanceAgendaNotice(
    blocks: List<FacilityBlock>,
    facilities: List<Facility>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = accentContainer(Coral),
        contentColor = accentContent(Coral),
        border = BorderStroke(1.dp, accentBorder(Coral))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "Maintenance scheduled",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            blocks.forEach { block ->
                val target = when (block.scope) {
                    BookingBlockScope.ALL_FACILITIES -> "All facilities"
                    BookingBlockScope.FACILITY -> facilities
                        .firstOrNull { it.id == block.facilityId }
                        ?.name
                        ?: "One facility"
                    BookingBlockScope.NONE -> "Facility"
                }
                Text(
                    "$target · ${block.title}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun FullDayHourRow(
    hour: Int,
    date: Int,
    today: Int,
    bookings: List<FacilityBooking>,
    role: UserRole,
    residentUnit: String,
    onBookingClick: (FacilityBooking) -> Unit
) {
    val currentHour = if (date == today) nowMinutes() / 60 else -1
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                RoundedCornerShape(17.dp)
            )
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.width(48.dp)) {
            Text(
                hour.toString().padStart(2, '0') + ":00",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            if (hour == currentHour) {
                Spacer(Modifier.height(3.dp))
                Text(
                    "NOW",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (bookings.isEmpty()) {
                Text(
                    "All facilities free",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                bookings.sortedBy { it.startMinute }.forEach { booking ->
                    val accent = when (booking.status) {
                        "Pending" -> Gold
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val mine = role == UserRole.RESIDENT && booking.unit == residentUnit
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { onBookingClick(booking) },
                        shape = RoundedCornerShape(13.dp),
                        color = accentContainer(accent),
                        contentColor = accentContent(accent),
                        border = BorderStroke(
                            if (mine) 2.dp else 1.dp,
                            if (mine) accentContent(accent) else accentBorder(accent)
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    booking.facility,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatusPill(booking.status, statusTone(booking.status))
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                if (role == UserRole.MANAGEMENT) {
                                    "Unit ${booking.unit} · ${timeRangeLabel(booking.startMinute, booking.endMinute)}"
                                } else {
                                    timeRangeLabel(booking.startMinute, booking.endMinute)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimetableBookingPanel(
    booking: FacilityBooking,
    role: UserRole,
    processing: Boolean,
    onClose: () -> Unit,
    onDecision: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateLabel = dayLabel(booking.date)
    val dayName = dateLabel.substringBefore(',').trim().ifBlank { "—" }
    val dateText = dateLabel.substringAfter(',', "").trim().ifBlank { dateToIso(booking.date) }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 18.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        booking.facility,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Booking details",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(onClick = onClose),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Glyph(
                            GlyphType.CLOSE,
                            MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
            BookingDetailRow("Unit", booking.unit)
            BookingDetailRow("Day", dayName)
            BookingDetailRow("Date", dateText)
            BookingDetailRow(
                "Time",
                timeRangeLabel(booking.startMinute, booking.endMinute)
                    .takeIf { booking.startMinute < booking.endMinute }
                    ?: booking.slot
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Status",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusPill(booking.status, statusTone(booking.status))
            }
            if (role == UserRole.MANAGEMENT && booking.status == "Pending") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        enabled = !processing,
                        onClick = { onDecision("Rejected") },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(if (processing) "Updating…" else "Reject")
                    }
                    TextButton(
                        enabled = !processing,
                        onClick = { onDecision("Approved") }
                    ) {
                        Text("Approve")
                    }
                }
            }
        }
    }
}

@Composable
private fun TimetableRow(
    bookings: List<FacilityBooking>,
    role: UserRole,
    residentUnit: String,
    cellWidth: Dp,
    totalCells: Int,
    maintenanceBlock: FacilityBlock?,
    selectedBookingId: String?,
    alternateRow: Boolean,
    onBookingClick: (FacilityBooking) -> Unit
) {
    val lineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    val hourLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    Box(
        modifier = Modifier
            .width(cellWidth * totalCells.toFloat())
            .height(ROW_HEIGHT)
            .background(
                if (alternateRow) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.18f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .drawBehind {
                val cell = cellWidth.toPx()
                for (i in 0..totalCells) {
                    drawLine(
                        if (i % 2 == 0) hourLineColor else lineColor,
                        Offset(i * cell, 0f),
                        Offset(i * cell, size.height),
                        strokeWidth = 1f
                    )
                }
                drawLine(hourLineColor, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1f)
            }
    ) {
        maintenanceBlock?.let { block ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(accentContainer(Coral))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    "Maintenance · ${block.title}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentContent(Coral),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        bookings.forEach { booking ->
            val start = booking.startMinute.coerceAtLeast(OPEN_MINUTE)
            val end = booking.endMinute.coerceAtMost(CLOSE_MINUTE)
            if (end > start) {
                val (blockColor, textColor) = blockColors(booking.status)
                val mine = booking.unit == residentUnit
                val selected = booking.id == selectedBookingId
                val shape = RoundedCornerShape(8.dp)
                val segmentWidth =
                    cellWidth * ((end - start) / STEP_MINUTES.toFloat())
                Box(
                    modifier = Modifier
                        .offset(
                            x = cellWidth *
                                    ((start - OPEN_MINUTE) / STEP_MINUTES.toFloat())
                        )
                        .width(segmentWidth)
                        .fillMaxHeight()
                        .padding(2.dp)
                        .background(blockColor, shape)
                        .clickable { onBookingClick(booking) }
                        .then(
                            if (selected) {
                                Modifier.border(3.dp, MaterialTheme.colorScheme.primary, shape)
                            } else if (mine && role == UserRole.RESIDENT) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, shape)
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (segmentWidth >= 34.dp) {
                        Text(
                            booking.unit,
                            modifier = Modifier.padding(horizontal = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayArrow(symbol: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(40.dp)
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                symbol,
                style = MaterialTheme.typography.titleLarge,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                }
            )
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, outlined: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(color, RoundedCornerShape(4.dp))
                .then(
                    if (outlined) {
                        Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                    } else {
                        Modifier
                    }
                )
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TimeDropdown(
    label: String,
    selected: Int?,
    options: List<Int>,
    enabled: Boolean = true,
    isAvailable: (Int) -> Boolean,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = enabled) { expanded = true },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        selected?.let { formatMinutes(it) } ?: "Select",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (enabled) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        }
                    )
                }
                Text("▾", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                val available = isAvailable(option)
                DropdownMenuItem(
                    text = { Text(formatMinutes(option) + if (available) "" else "  ·  Booked") },
                    enabled = available,
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BookingDialog(
    date: Int,
    bookings: List<FacilityBooking>,
    facilities: List<Facility>,
    initialFacility: String,
    residentUnit: String,
    minStart: Int,
    onDismiss: () -> Unit,
    onSubmit: (FacilityBooking) -> Unit
) {
    var facility by remember { mutableStateOf(initialFacility) }
    var start by remember { mutableStateOf<Int?>(null) }
    var end by remember { mutableStateOf<Int?>(null) }

    fun isTaken(from: Int, to: Int): Boolean =
        bookings.any { it.overlaps(facility, date, from, to) }

    val startOptions = (OPEN_MINUTE until CLOSE_MINUTE step STEP_MINUTES).filter { it >= minStart }
    val endOptions = start?.let { s ->
        ((s + STEP_MINUTES)..minOf(s + MAX_BOOKING_MINUTES, CLOSE_MINUTE) step STEP_MINUTES).toList()
    } ?: emptyList()

    FormDialog(title = "Request a booking", onDismiss = onDismiss) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(
                "Booking for ${dayLabel(date)}. Management will review the request.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Text("Facility", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            facilities.forEach { info ->
                OptionRow(label = info.name, selected = facility == info.name) {
                    facility = info.name
                    start = null
                    end = null
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Time", style = MaterialTheme.typography.labelLarge)
            Text(
                "Open ${formatMinutes(OPEN_MINUTE)} – ${formatMinutes(CLOSE_MINUTE)}, up to ${MAX_BOOKING_MINUTES / 60} hours per booking.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            if (startOptions.isEmpty()) {
                Text(
                    "There is no time left on this date. Please choose another date.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                TimeDropdown(
                    label = "Start time",
                    selected = start,
                    options = startOptions,
                    isAvailable = { !isTaken(it, it + STEP_MINUTES) }
                ) { chosen ->
                    start = chosen
                    end = null
                }
                Spacer(Modifier.height(8.dp))
                TimeDropdown(
                    label = "End time",
                    selected = end,
                    options = endOptions,
                    enabled = start != null,
                    isAvailable = { option -> start?.let { s -> !isTaken(s, option) } ?: false }
                ) { chosen ->
                    end = chosen
                }
            }
            val startValue = start
            val endValue = end
            if (startValue != null && endValue != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "${timeRangeLabel(startValue, endValue)} · ${formatDuration(endValue - startValue)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(16.dp))
            PrimaryActionButton(
                text = "Send booking request",
                enabled = startValue != null && endValue != null
            ) {
                if (startValue != null && endValue != null) {
                    onSubmit(
                        FacilityBooking(
                            facility = facility,
                            unit = residentUnit,
                            date = date,
                            slot = timeRangeLabel(startValue, endValue),
                            status = "Pending",
                            startMinute = startValue,
                            endMinute = endValue
                        )
                    )
                }
            }
        }
    }
}
