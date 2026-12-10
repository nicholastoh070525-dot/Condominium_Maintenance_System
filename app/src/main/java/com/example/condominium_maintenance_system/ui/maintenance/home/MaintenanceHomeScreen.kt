@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.condominium_maintenance_system.ui.maintenance.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.condominium_maintenance_system.data.model.ContentLimits
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.example.condominium_maintenance_system.data.model.MaintenanceRules
import com.example.condominium_maintenance_system.data.model.BookingBlockScope
import com.example.condominium_maintenance_system.data.model.Facility
import com.example.condominium_maintenance_system.data.model.MaintenanceRequest
import com.example.condominium_maintenance_system.data.model.MaintenanceRequestUpdate
import com.example.condominium_maintenance_system.data.model.MaintenanceTask
import com.example.condominium_maintenance_system.data.model.MaintenanceTaskAssignment
import com.example.condominium_maintenance_system.data.model.MaintenanceTaskDraft
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.components.CondoCard
import com.example.condominium_maintenance_system.ui.components.CondoTextField
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.InfoBanner
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.PillTone
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.components.PullRefreshContainer
import com.example.condominium_maintenance_system.ui.components.SectionTitle
import com.example.condominium_maintenance_system.ui.components.StatusPill
import com.example.condominium_maintenance_system.ui.components.ScreenHeader
import com.example.condominium_maintenance_system.ui.theme.Coral
import com.example.condominium_maintenance_system.ui.theme.Gold
import com.example.condominium_maintenance_system.ui.theme.Purple
import com.example.condominium_maintenance_system.ui.theme.Success
import com.example.condominium_maintenance_system.ui.theme.accentBorder
import com.example.condominium_maintenance_system.ui.theme.accentContainer
import com.example.condominium_maintenance_system.ui.theme.accentContent
import java.text.SimpleDateFormat
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private data class TimeOption(
    val label: String,
    val hour: Int,
    val minute: Int
)

private val maintenanceTimes = listOf(
    TimeOption("9:00 AM", 9, 0),
    TimeOption("10:30 AM", 10, 30),
    TimeOption("12:00 PM", 12, 0),
    TimeOption("2:00 PM", 14, 0),
    TimeOption("3:30 PM", 15, 30),
    TimeOption("5:00 PM", 17, 0)
)

private const val MAX_COMPLETION_PHOTOS = 4

@Composable
fun RequestsScreen(
    role: UserRole,
    profile: UserProfile,
    requests: List<MaintenanceRequest>,
    tasks: List<MaintenanceTask>,
    facilities: List<Facility> = emptyList(),
    managementProfiles: List<UserProfile> = emptyList(),
    loading: Boolean,
    saving: Boolean,
    processingId: String?,
    initialRequestId: String? = null,
    autoManageInitialRequest: Boolean = false,
    initialTaskId: String? = null,
    onBack: () -> Unit,
    onNewRequest: () -> Unit,
    onRefresh: () -> Unit,
    onUpdateRequest: (MaintenanceRequest, MaintenanceRequestUpdate) -> Unit,
    onDeleteRequest: (MaintenanceRequest) -> Unit,
    onCreateTask: (MaintenanceTaskDraft) -> Unit,
    onStartTask: (MaintenanceTask, MaintenanceTaskAssignment) -> Unit = { _, _ -> },
    onUpdateTask: (MaintenanceTask, String, String?, List<Uri>) -> Unit,
    onDeleteTask: (MaintenanceTask) -> Unit = {},
    onInitialRequestHandled: () -> Unit = {},
    onInitialTaskHandled: () -> Unit = {}
) {
    var managementTab by remember { mutableIntStateOf(0) }
    var requestFilter by remember { mutableStateOf("Open") }
    var detailRequest by remember { mutableStateOf<MaintenanceRequest?>(null) }
    var manageRequest by remember { mutableStateOf<MaintenanceRequest?>(null) }
    var deleteRequest by remember { mutableStateOf<MaintenanceRequest?>(null) }
    var viewerPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var viewerInitialIndex by remember { mutableIntStateOf(0) }
    var showCreateTask by remember { mutableStateOf(false) }
    var completeTask by remember { mutableStateOf<MaintenanceTask?>(null) }
    var taskToStart by remember { mutableStateOf<MaintenanceTask?>(null) }
    var taskDetails by remember { mutableStateOf<MaintenanceTask?>(null) }
    var taskToDelete by remember { mutableStateOf<MaintenanceTask?>(null) }
    LaunchedEffect(initialRequestId, requests) {
        val target = initialRequestId?.let { id -> requests.firstOrNull { it.id == id } }
        if (target != null) {
            if (autoManageInitialRequest &&
                MaintenanceRules.normalizeRequestStatus(target.status) == "PENDING"
            ) {
                manageRequest = target
            } else {
                detailRequest = target
            }
            onInitialRequestHandled()
        }
    }
    LaunchedEffect(initialTaskId, tasks) {
        val target = initialTaskId?.let { id -> tasks.firstOrNull { it.id == id } }
        if (target != null) {
            when (MaintenanceRules.normalizeTaskStatus(target.status)) {
                "ASSIGNED" -> taskToStart = target
                "IN_PROGRESS" -> completeTask = target
            }
            onInitialTaskHandled()
        } else if (!initialTaskId.isNullOrBlank() && tasks.isNotEmpty()) {
            onInitialTaskHandled()
        }
    }
    val today = remember { Calendar.getInstance() }
    var calendarMonthOffset by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableIntStateOf(today.get(Calendar.DAY_OF_MONTH)) }
    val calendarMonth = remember(calendarMonthOffset) {
        (today.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, calendarMonthOffset)
        }
    }

    val filteredRequests = when (requestFilter) {
        "Open" -> requests.filter { MaintenanceRules.isOpen(it.status) }
        "Completed" -> requests.filter { it.status == "COMPLETED" }
        else -> requests
    }
    val openRequests = requests.filter { MaintenanceRules.isOpen(it.status) }
    val pendingRequests = requests.filter {
        MaintenanceRules.normalizeRequestStatus(it.status) == "PENDING"
    }
    val inProgressRequests = requests.filter {
        MaintenanceRules.normalizeRequestStatus(it.status) == "IN_PROGRESS"
    }
    val completedRequests = requests.filter {
        MaintenanceRules.normalizeRequestStatus(it.status) == "COMPLETED"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Maintenance",
            onBack = onBack,
            trailing = if (role == UserRole.RESIDENT) GlyphType.WORK else GlyphType.CALENDAR,
            onTrailing = {
                if (role == UserRole.RESIDENT) {
                    onNewRequest()
                } else {
                    managementTab = 2
                }
            }
        )
        PullRefreshContainer(
            refreshing = loading,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            item {
                MaintenancePageIntro(
                    title = if (role == UserRole.RESIDENT) "Your maintenance"
                    else "Maintenance operations",
                    subtitle = if (role == UserRole.RESIDENT) {
                        "Report an issue, add photos and follow every update until the repair is complete."
                    } else {
                        "Review complaints, assign schedules, record reports and complete your tasks."
                    }
                )
            }

            if (loading && requests.isEmpty() && tasks.isEmpty()) {
                item {
                    LoadingCard("Loading maintenance data…")
                }
            }

            if (role == UserRole.RESIDENT) {
                item {
                    ResidentComplaintSummary(
                        pending = pendingRequests.size,
                        inProgress = inProgressRequests.size,
                        totalActive = openRequests.size
                    )
                }
                val active = openRequests.firstOrNull()
                item {
                    SectionTitle("Current request")
                }
                if (active == null) {
                    item {
                        EmptyStateCard(
                            "No active request",
                            if (requests.isEmpty()) "Report an issue when something needs attention."
                            else "All your maintenance requests are complete."
                        )
                    }
                } else {
                    item {
                        ActiveMaintenanceCard(active) { detailRequest = active }
                    }
                }
                val otherOpenRequests = openRequests.drop(1)
                if (otherOpenRequests.isNotEmpty()) {
                    item {
                        SectionTitle("Other open complaints")
                    }
                    items(otherOpenRequests, key = { "open-${it.id}" }) { request ->
                        RequestListCard(request, role) { detailRequest = request }
                    }
                }
                item {
                    SectionTitle(
                        "Request history",
                        action = "Refresh",
                        onAction = onRefresh
                    )
                }
                if (completedRequests.isEmpty()) {
                    item {
                        EmptyStateCard(
                            if (requests.isEmpty()) "Start with your first report"
                            else "No completed requests yet",
                            if (requests.isEmpty()) {
                                "Add a description and optional photos so management can respond faster."
                            } else {
                                "Completed complaints will be kept here for reference."
                            }
                        )
                    }
                } else {
                    items(completedRequests, key = { "history-${it.id}" }) { request ->
                        RequestListCard(request, role) { detailRequest = request }
                    }
                }
                if (tasks.isNotEmpty()) {
                    item {
                        SectionTitle("Scheduled work for your unit")
                    }
                    items(tasks.take(3), key = { "resident-task-${it.id}" }) { task ->
                        CompactTaskCard(task)
                    }
                }
                item {
                    PrimaryActionButton("Report a new issue", onClick = onNewRequest)
                }
            } else {
                item {
                    ManagementComplaintSummary(
                        open = openRequests.size,
                        urgent = openRequests.count { it.urgency == "Urgent" },
                        myTasks = tasks.count {
                            it.assigneeId == profile.id && it.status != "COMPLETED"
                        }
                    )
                }
                item {
                    SegmentedControl(
                        labels = listOf("Requests", "My tasks", "Calendar"),
                        selectedIndex = managementTab,
                        onSelected = { managementTab = it }
                    )
                }

                when (managementTab) {
                    0 -> {
                        item {
                            val filters = listOf("Open", "Completed", "All")
                            SegmentedControl(
                                labels = filters,
                                selectedIndex = filters.indexOf(requestFilter).coerceAtLeast(0),
                                onSelected = { requestFilter = filters[it] },
                                compact = true
                            )
                        }
                        item {
                            SectionTitle(
                                "Complaint queue",
                                action = "Refresh",
                                onAction = onRefresh
                            )
                        }
                        if (filteredRequests.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    "No requests in this view",
                                    "New resident complaints will appear here when they are submitted."
                                )
                            }
                        } else {
                            items(filteredRequests, key = { "request-${it.id}" }) { request ->
                                ManagementRequestCard(
                                    request = request,
                                    processing = processingId == request.id
                                ) {
                                    detailRequest = request
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            SectionTitle(
                                "Assigned tasks",
                                action = "Add schedule",
                                onAction = { showCreateTask = true }
                            )
                        }
                        item {
                            InfoBanner(
                                title = "Ownership matters",
                                body = "Tasks are assigned to the manager who creates them. Only that manager can move their task to in progress or completed.",
                                glyph = GlyphType.WORK,
                                badge = "${tasks.count { it.assigneeId == profile.id }} mine"
                            )
                        }
                        if (tasks.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    "No maintenance tasks",
                                    "Schedule preventive work or a repair visit to populate the maintenance calendar."
                                )
                            }
                        } else {
                            items(tasks, key = { "task-${it.id}" }) { task ->
                                ManagementTaskCard(
                                    task = task,
                                    profile = profile,
                                    processing = processingId == task.id,
                                    onOpen = { taskDetails = task },
                                    onStart = { taskToStart = task },
                                    onComplete = { completeTask = task }
                                )
                            }
                        }
                        item {
                            PrimaryActionButton("Schedule a maintenance task") {
                                showCreateTask = true
                            }
                        }
                    }

                    else -> {
                        item {
                            MaintenanceCalendar(
                                month = calendarMonth,
                                selectedDay = selectedDay,
                                tasks = tasks,
                                requests = requests,
                                onPreviousMonth = {
                                    calendarMonthOffset -= 1
                                    selectedDay = 1
                                },
                                onNextMonth = {
                                    calendarMonthOffset += 1
                                    selectedDay = 1
                                },
                                onMonthYearSelected = { year, monthIndex ->
                                    val todayCalendar = Calendar.getInstance()
                                    calendarMonthOffset =
                                        (year - todayCalendar.get(Calendar.YEAR)) * 12 +
                                                (monthIndex - todayCalendar.get(Calendar.MONTH))
                                    selectedDay = 1
                                },
                                onSelectDay = { selectedDay = it }
                            )
                        }
                        item {
                            SectionTitle(
                                "Agenda",
                                action = "Add task",
                                onAction = { showCreateTask = true }
                            )
                        }
                        item {
                            CalendarAgenda(
                                month = calendarMonth,
                                day = selectedDay,
                                tasks = tasks,
                                requests = requests,
                                onTaskClick = { taskDetails = it },
                                onRequestClick = { detailRequest = it }
                            )
                        }
                    }
                }
            }
            }
        }
    }

    detailRequest?.let { request ->
        val latest = requests.firstOrNull { it.id == request.id } ?: request
        val manageLabel = when (MaintenanceRules.normalizeRequestStatus(latest.status)) {
            "PENDING" -> "Assign and start"
            "IN_PROGRESS" -> "Complete job"
            else -> null
        }
        RequestDetailDialog(
            request = latest,
            role = role,
            onDismiss = { detailRequest = null },
            onPhotoClick = { photos, initialIndex ->
                viewerPhotos = photos
                viewerInitialIndex = initialIndex
            },
            onDelete = if (
                role == UserRole.RESIDENT &&
                MaintenanceRules.canDeleteRequest(
                    residentId = latest.residentId,
                    ownerId = profile.id,
                    status = latest.status
                )
            ) {
                {
                    detailRequest = null
                    deleteRequest = latest
                }
            } else {
                null
            },
            manageLabel = manageLabel,
            onManage = if (role == UserRole.MANAGEMENT && manageLabel != null) {
                {
                    detailRequest = null
                    manageRequest = latest
                }
            } else {
                null
            }
        )
    }

    deleteRequest?.let { request ->
        ConfirmDeleteComplaintDialog(
            deleting = processingId == request.id,
            onDismiss = { deleteRequest = null },
            onConfirm = {
                onDeleteRequest(request)
                deleteRequest = null
            }
        )
    }

    if (viewerPhotos.isNotEmpty()) {
        PhotoViewerDialog(
            photoUrls = viewerPhotos,
            initialIndex = viewerInitialIndex,
            onDismiss = { viewerPhotos = emptyList() }
        )
    }

    manageRequest?.let { request ->
        when (MaintenanceRules.normalizeRequestStatus(request.status)) {
            "PENDING" -> AssignRequestDialog(
                request = request,
                saving = processingId == request.id,
                onDismiss = { manageRequest = null },
                onSubmit = { technician, scheduledAt ->
                    onUpdateRequest(
                        request,
                        MaintenanceRequestUpdate(
                            status = "IN_PROGRESS",
                            technicianName = technician,
                            scheduledAt = scheduledAt,
                            report = null
                        )
                    )
                    manageRequest = null
                }
            )

            "IN_PROGRESS" -> CompleteRequestDialog(
                request = request,
                saving = processingId == request.id,
                onDismiss = { manageRequest = null },
                onSubmit = { report, photoUris ->
                    onUpdateRequest(
                        request,
                        MaintenanceRequestUpdate(
                            status = "COMPLETED",
                            technicianName = request.technicianName,
                            scheduledAt = request.scheduledAt,
                            report = report,
                            photoUris = photoUris
                        )
                    )
                    manageRequest = null
                }
            )
        }
    }

    if (showCreateTask) {
        CreateTaskDialog(
            profile = profile,
            facilities = facilities,
            managementProfiles = managementProfiles,
            saving = saving,
            onDismiss = { showCreateTask = false },
            onSubmit = {
                onCreateTask(it)
                showCreateTask = false
            }
        )
    }

    completeTask?.let { task ->
        CompleteTaskDialog(
            task = task,
            saving = processingId == task.id,
            onDismiss = { completeTask = null },
            onSubmit = { report, photos ->
                onUpdateTask(task, "COMPLETED", report, photos)
                completeTask = null
            }
        )
    }

    taskToStart?.let { task ->
        StartTaskDialog(
            task = task,
            managementProfiles = managementProfiles,
            currentManagerId = profile.id,
            saving = processingId == task.id,
            onDismiss = { taskToStart = null },
            onSubmit = { assignment ->
                onStartTask(task, assignment)
                taskToStart = null
            }
        )
    }

    taskDetails?.let { task ->
        TaskDetailsDialog(
            task = task,
            profile = profile,
            processing = processingId == task.id,
            onDismiss = { taskDetails = null },
            onStart = {
                taskDetails = null
                taskToStart = task
            },
            onComplete = {
                taskDetails = null
                completeTask = task
            },
            onDelete = {
                taskDetails = null
                taskToDelete = task
            }
        )
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Delete maintenance task?") },
            text = {
                Text(
                    "${task.title}\n" +
                            "${task.unit} · ${MaintenanceRules.dateTimeSummary(task.scheduledAt)}"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTask(task)
                        taskToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun MaintenancePageIntro(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            title,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
        )
        Spacer(Modifier.height(6.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ManagementComplaintSummary(
    open: Int,
    urgent: Int,
    myTasks: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryCountCard(
            label = "OPEN WORK",
            value = open,
            background = MaterialTheme.colorScheme.primary,
            foreground = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.weight(1f)
        )
        SummaryCountCard(
            label = "URGENT",
            value = urgent,
            background = accentContainer(Gold),
            foreground = accentContent(Gold),
            modifier = Modifier.weight(1f)
        )
        SummaryCountCard(
            label = "MY TASKS",
            value = myTasks,
            background = MaterialTheme.colorScheme.surface,
            foreground = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    compact: Boolean = false
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 14.dp else 17.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            labels.forEachIndexed { index, label ->
                val selected = selectedIndex == index
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compact) 36.dp else 42.dp)
                        .clip(RoundedCornerShape(if (compact) 11.dp else 13.dp))
                        .clickable { onSelected(index) },
                    shape = RoundedCornerShape(if (compact) 11.dp else 13.dp),
                    color = when {
                        compact && selected -> MaterialTheme.colorScheme.primary
                        selected -> MaterialTheme.colorScheme.surface
                        else -> Color.Transparent
                    },
                    shadowElevation = if (selected && !compact) 1.dp else 0.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                compact && selected -> MaterialTheme.colorScheme.onPrimary
                                selected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResidentComplaintSummary(
    pending: Int,
    inProgress: Int,
    totalActive: Int
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryCountCard(
                label = "PENDING",
                value = pending,
                background = accentContainer(Gold),
                foreground = accentContent(Gold),
                modifier = Modifier.weight(1f)
            )
            SummaryCountCard(
                label = "IN PROGRESS",
                value = inProgress,
                background = accentContainer(MaterialTheme.colorScheme.primary),
                foreground = accentContent(MaterialTheme.colorScheme.primary),
                modifier = Modifier.weight(1f)
            )
            SummaryCountCard(
                label = "TOTAL ACTIVE",
                value = totalActive,
                background = MaterialTheme.colorScheme.primary,
                foreground = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            "Total active includes pending and in-progress complaints.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SummaryCountCard(
    label: String,
    value: Int,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(92.dp),
        shape = RoundedCornerShape(20.dp),
        color = background,
        border = if (background == MaterialTheme.colorScheme.primary) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = foreground.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Text(
                value.toString().padStart(2, '0'),
                style = MaterialTheme.typography.headlineMedium,
                color = foreground,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ActiveMaintenanceCard(
    request: MaintenanceRequest,
    onClick: () -> Unit
) {
    val requestStatus = MaintenanceRules.normalizeRequestStatus(request.status)
    CondoCard(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(accentContainer(Coral), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Glyph(
                    GlyphType.WARNING,
                    accentContent(Coral),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(request.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${request.unitCode} · ${request.detail}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                MaintenanceRules.requestStatusLabel(request.status),
                requestStatusTone(request.status)
            )
        }
        Spacer(Modifier.height(17.dp))
        TimelineStep(true, "Report submitted")
        TimelineStep(
            done = requestStatus != "PENDING",
            text = if (requestStatus == "PENDING") {
                "Waiting for management to assign a technician"
            } else {
                buildString {
                    append("In progress")
                    request.technicianName?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
                    request.scheduledAt?.let { append(" · ${MaintenanceRules.dateTimeSummary(it)}") }
                }
            },
            active = requestStatus == "PENDING"
        )
        TimelineStep(
            done = requestStatus == "COMPLETED",
            text = if (requestStatus == "COMPLETED") "Completed and report available"
            else "Awaiting maintenance completion report",
            active = requestStatus == "IN_PROGRESS",
            last = true
        )
    }
}

@Composable
private fun TimelineStep(
    done: Boolean,
    text: String,
    active: Boolean = false,
    last: Boolean = false
) {
    Row(modifier = Modifier.height(if (last) 28.dp else 38.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .background(
                        when {
                            active -> Gold
                            done -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outline
                        },
                        CircleShape
                    )
                    .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
            if (!last) {
                Box(
                    Modifier
                        .width(1.dp)
                        .height(25.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (active) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RequestListCard(
    request: MaintenanceRequest,
    role: UserRole,
    onClick: () -> Unit
) {
    CondoCard(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(request.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${request.unitCode} · ${MaintenanceRules.formatTimestamp(request.createdAt, "d MMM · h:mm a", "Just now")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (role == UserRole.MANAGEMENT) {
                    Text(
                        "${request.residentName} · ${request.unitCode}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            StatusPill(
                MaintenanceRules.requestStatusLabel(request.status),
                requestStatusTone(request.status)
            )
        }
        if (request.photoUrls.isNotEmpty() || request.report != null) {
            Spacer(Modifier.height(9.dp))
            Text(
                listOfNotNull(
                    request.photoUrls.size.takeIf { it > 0 }?.let { "$it photo${if (it == 1) "" else "s"}" },
                    request.report?.takeIf { it.isNotBlank() }?.let { "Management report available" }
                ).joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ManagementRequestCard(
    request: MaintenanceRequest,
    processing: Boolean,
    onClick: () -> Unit
) {
    val requestStatus = MaintenanceRules.normalizeRequestStatus(request.status)
    CondoCard(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(enabled = !processing, onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (request.urgency == "Urgent") {
                            accentContainer(Coral)
                        } else {
                            accentContainer(MaterialTheme.colorScheme.primary)
                        },
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Glyph(
                    GlyphType.WORK,
                    if (request.urgency == "Urgent") {
                        accentContent(Coral)
                    } else {
                        accentContent(MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(request.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(3.dp))
                Text(
                    "${request.unitCode} · ${request.residentName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${request.category} · ${request.urgency}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                MaintenanceRules.requestStatusLabel(request.status),
                requestStatusTone(request.status)
            )
        }
        if (request.scheduledAt != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Scheduled ${MaintenanceRules.dateTimeSummary(request.scheduledAt)}" +
                        request.technicianName?.let { " · $it" }.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            when {
                processing -> "Saving changes…"
                requestStatus == "PENDING" -> "Assign technician and start ›"
                requestStatus == "IN_PROGRESS" -> "Complete job and add report ›"
                else -> "View completed report ›"
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RequestDetailDialog(
    request: MaintenanceRequest,
    role: UserRole,
    onDismiss: () -> Unit,
    onPhotoClick: (List<String>, Int) -> Unit,
    onDelete: (() -> Unit)?,
    manageLabel: String?,
    onManage: (() -> Unit)?
) {
    val requestStatus = MaintenanceRules.normalizeRequestStatus(request.status)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(request.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(3.dp))
                Text(
                    "Unit ${request.unitCode}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    StatusPill(
                        MaintenanceRules.requestStatusLabel(requestStatus),
                        requestStatusTone(requestStatus)
                    )
                    StatusPill(request.urgency, requestUrgencyTone(request.urgency))
                }
                Spacer(Modifier.height(16.dp))
                DetailBlock {
                    DetailBlockTitle(
                        title = "Complaint description",
                        glyph = GlyphType.WARNING,
                        color = Coral
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        request.description,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    )
                    Spacer(Modifier.height(12.dp))
                    DetailInfoRow(
                        label = "Reported by",
                        value = request.residentName.ifBlank { "Resident" }
                    )
                    Spacer(Modifier.height(8.dp))
                    DetailInfoRow(
                        label = "Reported on",
                        value = MaintenanceRules.formatTimestamp(
                            request.createdAt,
                            "d MMM yyyy · h:mm a",
                            "Recently"
                        )
                    )
                    if (request.photoUrls.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Photos · ${request.photoUrls.size}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            "Tap a photo to view it full screen.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            request.photoUrls.forEachIndexed { index, url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Maintenance issue photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(142.dp)
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .clickable { onPhotoClick(request.photoUrls, index) }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                MaintenanceResponseBlock(request, requestStatus)
                if (role == UserRole.RESIDENT) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "The management office updates this complaint as work progresses.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            if (onManage != null) {
                TextButton(onClick = onManage) {
                    Text(manageLabel ?: "Update", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDismiss) { Text("Back") }
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Delete")
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun ConfirmDeleteComplaintDialog(
    deleting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm delete?", style = MaterialTheme.typography.titleLarge) },
        confirmButton = {
            Button(
                enabled = !deleting,
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Text(if (deleting) "Deleting…" else "Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun PhotoViewerDialog(
    photoUrls: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, photoUrls.lastIndex)
    ) { photoUrls.size }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                ZoomableComplaintPhoto(photoUrls[page])
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Photo ${pagerState.currentPage + 1} of ${photoUrls.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        if (photoUrls.size > 1) {
                            "Swipe for more photos · Pinch to zoom"
                        } else {
                            "Pinch to zoom"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(onClick = onDismiss),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Glyph(
                            GlyphType.CLOSE,
                            Color.White,
                            modifier = Modifier.size(19.dp),
                            strokeWidth = 2.2.dp
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(photoUrls.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        Modifier
                            .width(if (selected) 20.dp else 7.dp)
                            .height(7.dp)
                            .background(
                                if (selected) Color.White else Color.White.copy(alpha = 0.38f),
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomableComplaintPhoto(photoUrl: String) {
    var scale by remember(photoUrl) { mutableFloatStateOf(1f) }
    var offsetX by remember(photoUrl) { mutableFloatStateOf(0f) }
    var offsetY by remember(photoUrl) { mutableFloatStateOf(0f) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val newScale = (scale * zoomChange).coerceIn(1f, 5f)
        scale = newScale
        if (newScale > 1f) {
            offsetX += panChange.x
            offsetY += panChange.y
        } else {
            offsetX = 0f
            offsetY = 0f
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = photoUrl,
            contentDescription = "Complaint photo enlarged",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 72.dp)
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY
                )
                .transformable(transformState)
        )
        if (scale > 1f) {
            Text(
                "Reset zoom",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 50.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable {
                        scale = 1f
                        offsetX = 0f
                        offsetY = 0f
                    }
                    .padding(horizontal = 17.dp, vertical = 9.dp),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
        }
    }
}

@Composable
private fun DetailBlock(
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = color,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            content = content
        )
    }
}

@Composable
private fun DetailBlockTitle(
    title: String,
    glyph: GlyphType,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Glyph(glyph, color, modifier = Modifier.size(16.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String
) {
    Column {
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun MaintenanceResponseBlock(
    request: MaintenanceRequest,
    requestStatus: String
) {
    val accentColor = when (requestStatus) {
        "COMPLETED" -> Success
        "IN_PROGRESS" -> MaterialTheme.colorScheme.primary
        else -> Gold
    }
    val heading = when (requestStatus) {
        "COMPLETED" -> "Work completed"
        "IN_PROGRESS" -> "Work is in progress"
        else -> "Waiting for management"
    }
    val summary = when (requestStatus) {
        "COMPLETED" -> "The repair is complete. The work report is available below."
        "IN_PROGRESS" -> "A technician has been assigned and the visit has been scheduled."
        else -> "Management has not assigned a technician yet."
    }
    val nextStep = when (requestStatus) {
        "COMPLETED" -> "No further action is required. Management will contact you if follow-up work is needed."
        "IN_PROGRESS" -> "After the repair, management will add a completion report and update the status."
        else -> "Management will assign a technician, choose a visit time and begin the work."
    }

    DetailBlock(color = MaterialTheme.colorScheme.surfaceVariant) {
        DetailBlockTitle(
            title = "Maintenance response",
            glyph = if (requestStatus == "COMPLETED") GlyphType.CHECK else GlyphType.WORK,
            color = accentColor
        )
        Spacer(Modifier.height(10.dp))
        StatusPill(
            MaintenanceRules.requestStatusLabel(requestStatus),
            requestStatusTone(requestStatus)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            heading,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(13.dp))
        Text(
            "WORK DETAILS",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        ResponseDetailRow(
            label = "Technician",
            value = request.technicianName?.takeIf { it.isNotBlank() } ?: "Not assigned",
            glyph = GlyphType.ACCOUNT,
            accent = accentColor
        )
        Spacer(Modifier.height(8.dp))
        ResponseDetailRow(
            label = "Scheduled visit",
            value = if (request.scheduledAt.isNullOrBlank()) {
                "Not scheduled"
            } else {
                MaintenanceRules.dateTimeSummary(request.scheduledAt)
            },
            glyph = GlyphType.CALENDAR,
            accent = accentColor
        )
        Spacer(Modifier.height(12.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    "WHAT HAPPENS NEXT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    nextStep,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        if (!request.report.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(Modifier.padding(13.dp)) {
                    Text(
                        "COMPLETION REPORT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Success,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        request.report,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ResponseDetailRow(
    label: String,
    value: String,
    glyph: GlyphType,
    accent: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(accent.copy(alpha = 0.13f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Glyph(glyph, accent, modifier = Modifier.size(16.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AssignRequestDialog(
    request: MaintenanceRequest,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var technician by remember { mutableStateOf(request.technicianName.orEmpty()) }
    var scheduledAt by remember { mutableStateOf(request.scheduledAt) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Assign and start", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Unit ${request.unitCode}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 590.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Column(Modifier.padding(15.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surface,
                                        RoundedCornerShape(11.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Glyph(
                                    GlyphType.WORK,
                                    MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                "Schedule this repair",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(Modifier.height(9.dp))
                        Text(
                            "Enter who will handle the complaint and when the visit is planned. Saving starts the maintenance workflow.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(11.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            StatusPill("PENDING", PillTone.GOLD)
                            Text("→", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            StatusPill("IN_PROGRESS", PillTone.BLUE)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                CondoTextField(
                    value = technician,
                    onValueChange = { technician = it },
                    label = "Assigned technician / vendor",
                    placeholder = "Example: Rafiq A. · Plumbing",
                    maxLength = ContentLimits.MAINTENANCE_TECHNICIAN,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                ScheduleField(
                    value = scheduledAt,
                    onValueChange = { scheduledAt = it }
                )
                if (technician.isBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Enter the technician or vendor handling this job.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (scheduledAt == null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Choose the maintenance date and time.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving &&
                        technician.isNotBlank() &&
                        scheduledAt != null,
                onClick = { onSubmit(technician.trim(), requireNotNull(scheduledAt)) }
            ) {
                Text(if (saving) "Starting…" else "Start maintenance")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun CompleteRequestDialog(
    request: MaintenanceRequest,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, List<Uri>) -> Unit
) {
    val context = LocalContext.current
    var report by remember { mutableStateOf("") }
    var photos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var cameraMessage by remember { mutableStateOf<String?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { selected ->
        if (selected != null) {
            photos = (photos + selected).distinct().take(MAX_COMPLETION_PHOTOS)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedUri = pendingCameraUri
        if (success && capturedUri != null) {
            photos = (photos + capturedUri).distinct().take(MAX_COMPLETION_PHOTOS)
            cameraMessage = null
        } else if (!success) {
            cameraMessage = "No photo was captured. You can try again or choose from Gallery."
        }
        pendingCameraUri = null
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val cameraUri = runCatching { createCompletionPhotoUri(context) }.getOrElse {
                cameraMessage = "Unable to create a camera photo."
                null
            }
            if (cameraUri != null) {
                pendingCameraUri = cameraUri
                cameraLauncher.launch(cameraUri)
            }
        } else {
            cameraMessage = "Camera permission is required to take a photo. You can still choose from Gallery."
        }
    }

    fun openCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            val cameraUri = runCatching { createCompletionPhotoUri(context) }.getOrElse {
                cameraMessage = "Unable to create a camera photo."
                null
            }
            if (cameraUri != null) {
                pendingCameraUri = cameraUri
                cameraLauncher.launch(cameraUri)
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Complete maintenance", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Unit ${request.unitCode}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                DetailBlock(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    DetailBlockTitle(
                        title = "Work details",
                        glyph = GlyphType.WORK,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(11.dp))
                    DetailInfoRow(
                        label = "Technician",
                        value = request.technicianName?.takeIf { it.isNotBlank() } ?: "Not recorded"
                    )
                    Spacer(Modifier.height(9.dp))
                    DetailInfoRow(
                        label = "Scheduled visit",
                        value = MaintenanceRules.dateTimeSummary(request.scheduledAt)
                    )
                }
                Spacer(Modifier.height(14.dp))
                CondoTextField(
                    value = report,
                    onValueChange = { report = it },
                    label = "Maintenance report (required)",
                    placeholder = "Record the diagnosis, work completed, parts replaced and any follow-up advice.",
                    minLines = 5,
                    maxLines = 10,
                    maxLength = ContentLimits.MAINTENANCE_REPORT,
                    fixedHeight = 210.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                if (report.isBlank()) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "A report is required before the request can be marked Completed.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(14.dp))
                CompletionPhotoPicker(
                    photos = photos,
                    onAddFromGallery = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onTakePhoto = ::openCamera,
                    onRemove = { uri -> photos = photos - uri },
                    message = cameraMessage
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving && report.isNotBlank(),
                onClick = { onSubmit(report.trim(), photos) }
            ) {
                Text(if (saving) "Completing…" else "Mark completed")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun CompactTaskCard(task: MaintenanceTask) {
    CondoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${MaintenanceRules.dateTimeSummary(task.scheduledAt)} · ${task.assigneeName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                MaintenanceRules.taskStatusLabel(task.status),
                taskStatusTone(task.status)
            )
        }
    }
}

@Composable
private fun TaskDetailsDialog(
    task: MaintenanceTask,
    profile: UserProfile,
    processing: Boolean,
    onDismiss: () -> Unit,
    onStart: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val mine = task.assigneeId == profile.id
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(task.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    task.unit,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 610.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        MaintenanceRules.taskStatusLabel(task.status),
                        taskStatusTone(task.status)
                    )
                    Text(
                        task.priority,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (task.priority == "Urgent") Coral else MaterialTheme.colorScheme.primary
                    )
                }
                DetailInfoRow("Day", MaintenanceRules.dateSummary(task.scheduledAt))
                DetailInfoRow("Time", MaintenanceRules.timeSummary(task.scheduledAt))
                DetailInfoRow("Assigned to", task.assigneeName)
                if (!task.vendorName.isNullOrBlank()) {
                    DetailInfoRow("Technician / vendor", task.vendorName)
                }
                if (task.bookingBlockScope != BookingBlockScope.NONE) {
                    DetailInfoRow(
                        "Booking impact",
                        if (task.bookingBlockScope == BookingBlockScope.ALL_FACILITIES) {
                            "All facilities blocked for this day"
                        } else {
                            "Affected facility blocked for this day"
                        }
                    )
                }
                if (!task.notes.isNullOrBlank()) {
                    DetailInfoRow("Instructions", task.notes)
                }
                if (!task.report.isNullOrBlank()) {
                    DetailInfoRow("Completion report", task.report)
                }
                if (task.photoUrls.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        task.photoUrls.forEach { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = "Task completion photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (mine && MaintenanceRules.normalizeTaskStatus(task.status) == "ASSIGNED") {
                    TextButton(enabled = !processing, onClick = onStart) {
                        Text("Start task")
                    }
                }
                if (mine && MaintenanceRules.normalizeTaskStatus(task.status) == "IN_PROGRESS") {
                    TextButton(enabled = !processing, onClick = onComplete) {
                        Text("Add report")
                    }
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    enabled = !processing,
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun ManagementTaskCard(
    task: MaintenanceTask,
    profile: UserProfile,
    processing: Boolean,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onComplete: () -> Unit
) {
    val mine = task.assigneeId == profile.id
    CondoCard(modifier = Modifier.clickable(onClick = onOpen)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(41.dp)
                    .background(
                        if (task.priority == "Urgent") accentContainer(Coral)
                        else accentContainer(Purple),
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Glyph(
                    GlyphType.WORK,
                    if (task.priority == "Urgent") accentContent(Coral)
                    else accentContent(Purple),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${task.unit} · ${MaintenanceRules.dateTimeSummary(task.scheduledAt)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (mine) "Assigned to you" else "Assigned to ${task.assigneeName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (mine) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!task.vendorName.isNullOrBlank()) {
                    Text(
                        "Technician: ${task.vendorName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!mine) {
                    Text(
                        "Only the assigned manager can start or complete this task.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }
            StatusPill(
                MaintenanceRules.taskStatusLabel(task.status),
                taskStatusTone(task.status)
            )
        }
        if (!task.notes.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                task.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (task.bookingBlockScope != BookingBlockScope.NONE) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = accentContainer(Coral),
                contentColor = accentContent(Coral),
                border = BorderStroke(1.dp, accentBorder(Coral))
            ) {
                Text(
                    if (task.bookingBlockScope == BookingBlockScope.ALL_FACILITIES) {
                        "All facilities blocked on task day"
                    } else {
                        "Affected facility blocked on task day"
                    },
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (!task.report.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            CondoCard(
                color = accentContainer(Success),
                contentColor = accentContent(Success)
            ) {
                Text(
                    "Completion report",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentContent(Success)
                )
                Spacer(Modifier.height(3.dp))
                Text(task.report, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (task.photoUrls.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                task.photoUrls.forEach { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = "Task completion photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }
        }
        if (mine && task.status == "ASSIGNED") {
            Spacer(Modifier.height(4.dp))
            TextButton(enabled = !processing, onClick = onStart) {
                Text(if (processing) "Updating…" else "Start task")
            }
        } else if (mine && task.status == "IN_PROGRESS") {
            Spacer(Modifier.height(4.dp))
            TextButton(enabled = !processing, onClick = onComplete) {
                Text("Add report and complete")
            }
        }
    }
}

@Composable
private fun StartTaskDialog(
    task: MaintenanceTask,
    managementProfiles: List<UserProfile>,
    currentManagerId: String,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (MaintenanceTaskAssignment) -> Unit
) {
    val assigneeOptions = managementProfiles
        .filter { it.role == UserRole.MANAGEMENT }
        .map { it.id to it.fullName }
        .toMutableList()
        .apply {
            if (none { it.first == task.assigneeId }) {
                add(task.assigneeId to task.assigneeName)
            }
        }
    var assigneeId by remember { mutableStateOf(task.assigneeId) }
    var assigneeName by remember { mutableStateOf(task.assigneeName) }
    var scheduledAt by remember { mutableStateOf<String?>(task.scheduledAt) }
    var vendorName by remember { mutableStateOf(task.vendorName.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Assign and start task", style = MaterialTheme.typography.headlineSmall)
                Text(
                    task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 610.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                DetailBlock(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                    DetailBlockTitle(
                        title = task.unit,
                        glyph = GlyphType.WORK,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Choose the responsible manager, confirm the schedule and record an external technician if needed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text("Assigned manager", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    assigneeOptions.distinctBy { it.first }.forEach { (managerId, managerName) ->
                        FilterChip(
                            selected = assigneeId == managerId,
                            onClick = {
                                assigneeId = managerId
                                assigneeName = managerName
                            },
                            label = {
                                Text(
                                    if (managerId == currentManagerId) {
                                        "$managerName (you)"
                                    } else {
                                        managerName
                                    }
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                ScheduleField(
                    value = scheduledAt,
                    onValueChange = { scheduledAt = it }
                )
                Spacer(Modifier.height(12.dp))
                CondoTextField(
                    value = vendorName,
                    onValueChange = { vendorName = it },
                    label = "External technician / vendor (optional)",
                    placeholder = "Example: Rafiq A. · Plumbing",
                    singleLine = true,
                    maxLength = ContentLimits.MAINTENANCE_TECHNICIAN,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving &&
                        assigneeId.isNotBlank() &&
                        scheduledAt?.isNotBlank() == true,
                onClick = {
                    onSubmit(
                        MaintenanceTaskAssignment(
                            assigneeId = assigneeId,
                            assigneeName = assigneeName,
                            scheduledAt = requireNotNull(scheduledAt),
                            vendorName = vendorName.takeIf { it.isNotBlank() }
                        )
                    )
                }
            ) {
                Text(if (saving) "Starting…" else "Start task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun CreateTaskDialog(
    profile: UserProfile,
    facilities: List<Facility>,
    managementProfiles: List<UserProfile>,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (MaintenanceTaskDraft) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Normal") }
    var scheduledAt by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }
    var bookingBlockScope by remember { mutableStateOf(BookingBlockScope.NONE) }
    var selectedFacilityId by remember { mutableStateOf<String?>(null) }
    val assigneeOptions = managementProfiles
        .filter { it.role == UserRole.MANAGEMENT }
        .ifEmpty { listOf(profile) }
    var assigneeId by remember { mutableStateOf(profile.id) }
    var assigneeName by remember { mutableStateOf(profile.fullName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule maintenance", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 590.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    "Choose the manager responsible for this task.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Text("Assign to", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    assigneeOptions.forEach { manager ->
                        FilterChip(
                            selected = assigneeId == manager.id,
                            onClick = {
                                assigneeId = manager.id
                                assigneeName = manager.fullName
                            },
                            label = {
                                Text(
                                    if (manager.id == profile.id) {
                                        "${manager.fullName} (you)"
                                    } else {
                                        manager.fullName
                                    }
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(11.dp))
                CondoTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Task title",
                    placeholder = "Example: Inspect Tower B water pump",
                    maxLength = ContentLimits.MAINTENANCE_TASK_TITLE,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(11.dp))
                CondoTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = "Unit or location",
                    placeholder = "Example: Level 5 pump room",
                    maxLength = ContentLimits.MAINTENANCE_LOCATION,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(11.dp))
                Text("Booking impact", style = MaterialTheme.typography.labelLarge)
                Text(
                    "Choose whether this work should prevent residents from booking facilities.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(7.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    FilterChip(
                        selected = bookingBlockScope == BookingBlockScope.NONE,
                        onClick = {
                            bookingBlockScope = BookingBlockScope.NONE
                            selectedFacilityId = null
                        },
                        label = { Text("No block") }
                    )
                    FilterChip(
                        selected = bookingBlockScope == BookingBlockScope.FACILITY,
                        onClick = { bookingBlockScope = BookingBlockScope.FACILITY },
                        label = { Text("One facility") }
                    )
                    FilterChip(
                        selected = bookingBlockScope == BookingBlockScope.ALL_FACILITIES,
                        onClick = {
                            bookingBlockScope = BookingBlockScope.ALL_FACILITIES
                            selectedFacilityId = null
                        },
                        label = { Text("All facilities") }
                    )
                }
                if (bookingBlockScope == BookingBlockScope.FACILITY) {
                    Spacer(Modifier.height(7.dp))
                    if (facilities.isEmpty()) {
                        Text(
                            "No facilities are available. Add a facility before using this option.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            facilities.forEach { facility ->
                                FilterChip(
                                    selected = selectedFacilityId == facility.id,
                                    onClick = {
                                        selectedFacilityId = facility.id
                                        unit = facility.name
                                    },
                                    label = { Text(facility.name) }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(11.dp))
                Text("Priority", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Low", "Normal", "Urgent").forEach { option ->
                        FilterChip(
                            selected = priority == option,
                            onClick = { priority = option },
                            label = { Text(option) }
                        )
                    }
                }
                Spacer(Modifier.height(11.dp))
                ScheduleField(
                    value = scheduledAt,
                    onValueChange = { scheduledAt = it }
                )
                Spacer(Modifier.height(11.dp))
                CondoTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Instructions",
                    placeholder = "Add access instructions or work notes.",
                    minLines = 3,
                    maxLines = 8,
                    maxLength = ContentLimits.MAINTENANCE_TASK_NOTES,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving &&
                        title.isNotBlank() &&
                        scheduledAt != null &&
                        (bookingBlockScope != BookingBlockScope.FACILITY ||
                                selectedFacilityId != null),
                onClick = {
                    onSubmit(
                        MaintenanceTaskDraft(
                            title = title,
                            unit = unit,
                            priority = priority,
                            scheduledAt = requireNotNull(scheduledAt),
                            notes = notes,
                            assigneeId = assigneeId,
                            assigneeName = assigneeName,
                            bookingBlockScope = bookingBlockScope,
                            facilityId = selectedFacilityId.takeIf {
                                bookingBlockScope == BookingBlockScope.FACILITY
                            }
                        )
                    )
                }
            ) {
                Text(if (saving) "Scheduling…" else "Schedule task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun CompletionPhotoPicker(
    photos: List<Uri>,
    onAddFromGallery: () -> Unit,
    onTakePhoto: () -> Unit,
    onRemove: (Uri) -> Unit,
    message: String?
) {
    var showPhotoSource by remember { mutableStateOf(false) }
    Column {
        Text(
            "Completion photos (optional)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(9.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            photos.forEach { uri ->
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(15.dp))
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Completion photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(23.dp)
                            .background(Color.Black.copy(alpha = 0.62f), CircleShape)
                            .clickable { onRemove(uri) },
                        contentAlignment = Alignment.Center
                    ) {
                        Glyph(
                            GlyphType.CLOSE,
                            Color.White,
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
            if (photos.size < MAX_COMPLETION_PHOTOS) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                        .clickable { showPhotoSource = true },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Glyph(
                            GlyphType.ADD,
                            MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Add photo",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        if (!message.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                message,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
    if (showPhotoSource) {
        AlertDialog(
            onDismissRequest = { showPhotoSource = false },
            title = { Text("Add a photo", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    CompletionPhotoSourceOption(
                        title = "Choose from gallery",
                        detail = "Select an existing photo from this phone.",
                        glyph = GlyphType.UPLOAD
                    ) {
                        showPhotoSource = false
                        onAddFromGallery()
                    }
                    CompletionPhotoSourceOption(
                        title = "Take a photo",
                        detail = "Open the camera and capture the completed work.",
                        glyph = GlyphType.CAMERA
                    ) {
                        showPhotoSource = false
                        onTakePhoto()
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSource = false }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun CompletionPhotoSourceOption(
    title: String,
    detail: String,
    glyph: GlyphType,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f))
            .clickable(onClick = onClick)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Glyph(glyph, MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompleteTaskDialog(
    task: MaintenanceTask,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, List<Uri>) -> Unit
) {
    val context = LocalContext.current
    var report by remember { mutableStateOf("") }
    var photos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var cameraMessage by remember { mutableStateOf<String?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { selected ->
        if (selected != null) {
            photos = (photos + selected).distinct().take(MAX_COMPLETION_PHOTOS)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedUri = pendingCameraUri
        if (success && capturedUri != null) {
            photos = (photos + capturedUri).distinct().take(MAX_COMPLETION_PHOTOS)
            cameraMessage = null
        } else if (!success) {
            cameraMessage = "No photo was captured. You can try again or choose from Gallery."
        }
        pendingCameraUri = null
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val cameraUri = runCatching { createCompletionPhotoUri(context) }.getOrElse {
                cameraMessage = "Unable to create a camera photo."
                null
            }
            if (cameraUri != null) {
                pendingCameraUri = cameraUri
                cameraLauncher.launch(cameraUri)
            }
        } else {
            cameraMessage = "Camera permission is required. You can still choose from Gallery."
        }
    }

    fun openCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            val cameraUri = runCatching { createCompletionPhotoUri(context) }.getOrElse {
                cameraMessage = "Unable to create a camera photo."
                null
            }
            if (cameraUri != null) {
                pendingCameraUri = cameraUri
                cameraLauncher.launch(cameraUri)
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Complete maintenance", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Finish the task with a report and optional photos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                DetailBlock(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                    DetailBlockTitle(
                        title = task.title,
                        glyph = GlyphType.WORK,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    DetailInfoRow("Unit", task.unit)
                    Spacer(Modifier.height(7.dp))
                    DetailInfoRow(
                        "Scheduled",
                        MaintenanceRules.dateTimeSummary(task.scheduledAt)
                    )
                    Spacer(Modifier.height(7.dp))
                    DetailInfoRow("Assigned to", task.assigneeName)
                }
                Spacer(Modifier.height(14.dp))
                CondoTextField(
                    value = report,
                    onValueChange = { report = it },
                    label = "Completion report",
                    placeholder = "What was inspected, repaired or replaced?",
                    minLines = 5,
                    maxLines = 8,
                    maxLength = ContentLimits.MAINTENANCE_REPORT,
                    fixedHeight = 210.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                CompletionPhotoPicker(
                    photos = photos,
                    onAddFromGallery = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onTakePhoto = ::openCamera,
                    onRemove = { uri -> photos = photos - uri },
                    message = cameraMessage
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving && report.isNotBlank(),
                onClick = { onSubmit(report.trim(), photos) }
            ) {
                Text(if (saving) "Saving…" else "Complete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun ScheduleField(
    value: String?,
    onValueChange: (String?) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var customTime by remember { mutableStateOf("") }
    var scheduleError by remember { mutableStateOf<String?>(null) }
    val parsedDate = remember(value) { MaintenanceRules.parseTimestamp(value.orEmpty()) }
    val customTimeOption = remember(customTime) { parseCustomTime(customTime) }
    val closestExistingTime = remember(value) {
        parsedDate?.let { date ->
            val calendar = Calendar.getInstance().apply { time = date }
            findClosestTime(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
        }
    }
    val selectedTime = customTimeOption ?: closestExistingTime
    val todayMillis = remember { datePickerMillis(null) }
    val selectableDates = remember {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis >= todayMillis

            override fun isSelectableYear(year: Int): Boolean =
                year >= Calendar.getInstance().get(Calendar.YEAR)
        }
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = datePickerMillis(parsedDate)
            .takeIf { it >= todayMillis }
            ?: todayMillis,
        selectableDates = selectableDates
    )

    fun commitSchedule(dateMillis: Long, time: TimeOption) {
        val scheduled = scheduleFromMillis(dateMillis, time)
        if (MaintenanceRules.isScheduleInPast(scheduled)) {
            scheduleError = "Choose a future date and time."
        } else {
            onValueChange(scheduled)
            scheduleError = null
        }
    }

    Text("Visit schedule", style = MaterialTheme.typography.labelLarge)
    Spacer(Modifier.height(7.dp))
    SurfaceField(
        label = if (value == null) "Choose a date" else MaintenanceRules.dateSummary(value),
        onClick = { showDatePicker = true }
    )
    Spacer(Modifier.height(7.dp))
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        maintenanceTimes.forEach { time ->
            FilterChip(
                selected = selectedTime == time,
                onClick = {
                    customTime = ""
                    commitSchedule(datePickerState.selectedDateMillis ?: todayMillis, time)
                },
                label = { Text(time.label) }
            )
        }
    }
    Spacer(Modifier.height(9.dp))
    CondoTextField(
        value = customTime,
        onValueChange = { updated ->
            customTime = updated
            scheduleError = null
            val parsed = parseCustomTime(updated)
            if (parsed != null && (value != null || datePickerState.selectedDateMillis != null)) {
                commitSchedule(
                    datePickerState.selectedDateMillis ?: datePickerMillis(parsedDate),
                    parsed
                )
            }
        },
        label = "Custom time",
        placeholder = "Example: 2:45 PM",
        singleLine = true,
        maxLength = 8,
        supportingText = if (customTime.isNotBlank() && customTimeOption == null) {
            "Use a time like 2:45 PM or 14:45."
        } else {
            "Type any time instead of using the quick options."
        },
        isError = customTime.isNotBlank() && customTimeOption == null,
        modifier = Modifier.fillMaxWidth()
    )
    scheduleError?.takeIf { it.isNotBlank() }?.let { message ->
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error
        )
    }
    if (value != null) {
        TextButton(onClick = {
            customTime = ""
            scheduleError = null
            onValueChange(null)
        }) {
            Text(
                "Clear schedule",
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis ?: todayMillis
                        val time = customTimeOption ?: selectedTime ?: maintenanceTimes[0]
                        val scheduled = scheduleFromMillis(millis, time)
                        if (MaintenanceRules.isScheduleInPast(scheduled)) {
                            scheduleError = "Choose a future date and time."
                        } else {
                            onValueChange(scheduled)
                            scheduleError = null
                            showDatePicker = false
                        }
                    }
                ) {
                    Text("Use date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        "Select maintenance date",
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                showModeToggle = false
            )
        }
    }
}

@Composable
private fun SurfaceField(
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline,
                RoundedCornerShape(15.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glyph(
            GlyphType.CALENDAR,
            MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text("Choose", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
    }
}

private fun createCompletionPhotoUri(context: Context): Uri {
    val directory = File(context.cacheDir, "camera").apply { mkdirs() }
    val photo = File.createTempFile("condotrack_completion_", ".jpg", directory)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photo
    )
}

private enum class MaintenanceCalendarMode { DAYS, MONTHS, YEARS }

@Composable
private fun MaintenanceCalendar(
    month: Calendar,
    selectedDay: Int,
    tasks: List<MaintenanceTask>,
    requests: List<MaintenanceRequest>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onMonthYearSelected: (Int, Int) -> Unit,
    onSelectDay: (Int) -> Unit
) {
    val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val monthNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    val daysInMonth = month.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOffset = (month.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val cells: List<Int?> = List<Int?>(firstDayOffset) { null } + (1..daysInMonth).toList()
    val weeks = cells.chunked(7)
    val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.US).format(month.time)
    var mode by remember { mutableStateOf(MaintenanceCalendarMode.DAYS) }
    var pickerYear by remember(month.get(Calendar.YEAR)) {
        mutableIntStateOf(month.get(Calendar.YEAR))
    }
    val yearStart = pickerYear - 3
    val years = (yearStart until yearStart + 12).toList()

    CondoCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Maintenance calendar", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Tasks and scheduled complaint visits",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                text = "${tasks.size + requests.size} scheduled",
                tone = PillTone.BLUE
            )
        }
        Spacer(Modifier.height(15.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalendarNavigationButton("‹") {
                when (mode) {
                    MaintenanceCalendarMode.DAYS -> onPreviousMonth()
                    MaintenanceCalendarMode.MONTHS -> pickerYear -= 1
                    MaintenanceCalendarMode.YEARS -> pickerYear -= 12
                }
            }
            Text(
                when (mode) {
                    MaintenanceCalendarMode.DAYS -> "$monthTitle ▾"
                    MaintenanceCalendarMode.MONTHS -> "$pickerYear ▾"
                    MaintenanceCalendarMode.YEARS -> "$yearStart – ${yearStart + 11}"
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        mode = when (mode) {
                            MaintenanceCalendarMode.DAYS -> MaintenanceCalendarMode.MONTHS
                            MaintenanceCalendarMode.MONTHS -> MaintenanceCalendarMode.YEARS
                            MaintenanceCalendarMode.YEARS -> MaintenanceCalendarMode.YEARS
                        }
                    }
                    .padding(6.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            CalendarNavigationButton("›") {
                when (mode) {
                    MaintenanceCalendarMode.DAYS -> onNextMonth()
                    MaintenanceCalendarMode.MONTHS -> pickerYear += 1
                    MaintenanceCalendarMode.YEARS -> pickerYear += 12
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 9.dp)) {
                when (mode) {
                    MaintenanceCalendarMode.DAYS -> {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdays.forEach { name ->
                                Text(
                                    name.take(1),
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(7.dp))
                        weeks.forEach { week ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (index in 0 until 7) {
                                    val day = week.getOrNull(index)
                                    if (day == null) {
                                        Spacer(Modifier.weight(1f).height(46.dp))
                                    } else {
                                        val hasTask = tasks.any {
                                            isSameDay(it.scheduledAt, month, day)
                                        }
                                        val hasRequest = requests.any {
                                            isSameDay(it.scheduledAt, month, day)
                                        }
                                        CalendarDayCell(
                                            day = day,
                                            selected = day == selectedDay,
                                            today = isCurrentMonth(month) &&
                                                day == Calendar.getInstance()
                                                    .get(Calendar.DAY_OF_MONTH),
                                            hasTasks = hasTask,
                                            hasComplaintVisit = hasRequest,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onSelectDay(day) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MaintenanceCalendarMode.MONTHS -> {
                        monthNames.indices.chunked(3).forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                row.forEach { monthIndex ->
                                    CalendarSelectionCell(
                                        label = monthNames[monthIndex],
                                        selected = pickerYear == month.get(Calendar.YEAR) &&
                                                monthIndex == month.get(Calendar.MONTH),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        onMonthYearSelected(pickerYear, monthIndex)
                                        mode = MaintenanceCalendarMode.DAYS
                                    }
                                }
                            }
                        }
                    }

                    MaintenanceCalendarMode.YEARS -> {
                        years.chunked(3).forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                row.forEach { year ->
                                    CalendarSelectionCell(
                                        label = year.toString(),
                                        selected = year == month.get(Calendar.YEAR),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        pickerYear = year
                                        mode = MaintenanceCalendarMode.MONTHS
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalendarLegendItem("Task", Gold)
            CalendarLegendItem("Complaint visit", MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun CalendarSelectionCell(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .padding(4.dp)
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CalendarNavigationButton(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(38.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CalendarLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
        Spacer(Modifier.width(5.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    selected: Boolean,
    today: Boolean,
    hasTasks: Boolean,
    hasComplaintVisit: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = modifier
            .height(46.dp)
            .padding(2.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .then(
                if (today && !selected) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                day.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected || today) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(3.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (hasTasks) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(
                                if (selected) MaterialTheme.colorScheme.onPrimary else Gold,
                                CircleShape
                            )
                    )
                }
                if (hasComplaintVisit) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(
                                if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.primary,
                                CircleShape
                            )
                    )
                }
                if (!hasTasks && !hasComplaintVisit) {
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun CalendarAgenda(
    month: Calendar,
    day: Int,
    tasks: List<MaintenanceTask>,
    requests: List<MaintenanceRequest>,
    onTaskClick: (MaintenanceTask) -> Unit,
    onRequestClick: (MaintenanceRequest) -> Unit
) {
    val dailyTasks = tasks.filter { isSameDay(it.scheduledAt, month, day) }
    val dailyRequests = requests.filter { isSameDay(it.scheduledAt, month, day) }
    val title = SimpleDateFormat("EEEE, d MMMM", Locale.US).format(
        (month.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }.time
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Selected day's agenda",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    "${dailyTasks.size + dailyRequests.size}",
                    PillTone.BLUE
                )
            }
            Spacer(Modifier.height(12.dp))
        if (dailyTasks.isEmpty() && dailyRequests.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glyph(
                            GlyphType.CALENDAR,
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(9.dp))
            Text(
                "No maintenance work is scheduled for this date.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
                    }
                }
        }
        dailyTasks.forEach { task ->
            AgendaRow(
                title = task.title,
                detail = "${MaintenanceRules.timeSummary(task.scheduledAt)} · ${task.assigneeName}",
                badge = MaintenanceRules.taskStatusLabel(task.status),
                type = AgendaType.TASK,
                onClick = { onTaskClick(task) }
            )
        }
        dailyRequests.forEach { request ->
            AgendaRow(
                title = request.title,
                detail = "${MaintenanceRules.timeSummary(request.scheduledAt)} · ${request.unitCode}",
                badge = MaintenanceRules.requestStatusLabel(request.status),
                type = AgendaType.COMPLAINT_VISIT,
                onClick = { onRequestClick(request) }
            )
        }
        }
    }
}

private enum class AgendaType { TASK, COMPLAINT_VISIT }

@Composable
private fun AgendaRow(
    title: String,
    detail: String,
    badge: String,
    type: AgendaType,
    onClick: () -> Unit
) {
    val accent = if (type == AgendaType.TASK) Gold else MaterialTheme.colorScheme.primary
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
        Box(
            Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.18f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Glyph(
                if (type == AgendaType.TASK) GlyphType.WORK else GlyphType.LIST,
                accent,
                modifier = Modifier.size(16.dp)
            )
        }
            Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            Text(
                detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
            Spacer(Modifier.width(8.dp))
            StatusPill(
                badge,
                if (type == AgendaType.TASK) PillTone.GOLD else PillTone.BLUE
            )
        }
    }
}

private fun requestStatusTone(status: String): PillTone = when (status) {
    "COMPLETED" -> PillTone.GREEN
    "IN_PROGRESS" -> PillTone.BLUE
    else -> PillTone.GOLD
}

private fun requestUrgencyTone(urgency: String): PillTone = when (urgency) {
    "Urgent" -> PillTone.CORAL
    "Low" -> PillTone.BLUE
    else -> PillTone.GOLD
}

private fun taskStatusTone(status: String): PillTone = when (status) {
    "COMPLETED" -> PillTone.GREEN
    "IN_PROGRESS" -> PillTone.BLUE
    "CANCELLED" -> PillTone.CORAL
    else -> PillTone.GOLD
}

private fun datePickerMillis(date: java.util.Date?): Long {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    calendar.timeInMillis = 0
    if (date != null) {
        val local = Calendar.getInstance().apply { time = date }
        calendar.set(Calendar.YEAR, local.get(Calendar.YEAR))
        calendar.set(Calendar.MONTH, local.get(Calendar.MONTH))
        calendar.set(Calendar.DAY_OF_MONTH, local.get(Calendar.DAY_OF_MONTH))
    } else {
        val local = Calendar.getInstance()
        calendar.set(Calendar.YEAR, local.get(Calendar.YEAR))
        calendar.set(Calendar.MONTH, local.get(Calendar.MONTH))
        calendar.set(Calendar.DAY_OF_MONTH, local.get(Calendar.DAY_OF_MONTH))
    }
    return calendar.timeInMillis
}

private fun scheduleFromMillis(dateMillis: Long, time: TimeOption): String {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = dateMillis
    }
    return MaintenanceRules.scheduleTimestamp(
        year = utc.get(Calendar.YEAR),
        month = utc.get(Calendar.MONTH),
        day = utc.get(Calendar.DAY_OF_MONTH),
        hour = time.hour,
        minute = time.minute
    )
}

private fun findClosestTime(hour: Int, minute: Int): TimeOption =
    maintenanceTimes.minByOrNull {
        kotlin.math.abs(it.hour * 60 + it.minute - (hour * 60 + minute))
    } ?: maintenanceTimes[0]

private fun parseCustomTime(value: String): TimeOption? {
    val cleaned = value.trim()
    if (cleaned.isBlank()) return null
    val patterns = listOf("h:mm a", "h:mma", "HH:mm")
    val parsed = patterns.firstNotNullOfOrNull { pattern ->
        runCatching {
            val date = SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
            }.parse(cleaned)
            date?.let {
                val calendar = Calendar.getInstance().apply { time = it }
                TimeOption(
                    label = SimpleDateFormat("h:mm a", Locale.US).format(it),
                    hour = calendar.get(Calendar.HOUR_OF_DAY),
                    minute = calendar.get(Calendar.MINUTE)
                )
            }
        }.getOrNull()
    }
    return parsed
}

private fun isCurrentMonth(month: Calendar): Boolean {
    val today = Calendar.getInstance()
    return month.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            month.get(Calendar.MONTH) == today.get(Calendar.MONTH)
}

private fun isSameDay(value: String?, month: Calendar, day: Int): Boolean {
    val parsed = MaintenanceRules.parseTimestamp(value.orEmpty()) ?: return false
    val calendar = Calendar.getInstance().apply { time = parsed }
    return calendar.get(Calendar.YEAR) == month.get(Calendar.YEAR) &&
            calendar.get(Calendar.MONTH) == month.get(Calendar.MONTH) &&
            calendar.get(Calendar.DAY_OF_MONTH) == day
}
