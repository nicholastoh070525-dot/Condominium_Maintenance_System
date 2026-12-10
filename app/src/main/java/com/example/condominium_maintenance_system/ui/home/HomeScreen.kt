package com.example.condominium_maintenance_system.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import com.example.condominium_maintenance_system.data.model.MaintenanceRules
import com.example.condominium_maintenance_system.navigation.AppDestination
import com.example.condominium_maintenance_system.data.model.CommunityAnnouncement
import com.example.condominium_maintenance_system.data.model.FacilityBooking
import com.example.condominium_maintenance_system.data.model.MaintenanceRequest
import com.example.condominium_maintenance_system.data.model.MaintenanceTask
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.data.model.occupiesSlot
import com.example.condominium_maintenance_system.ui.components.Avatar
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.announcements.home.AnnouncementCard
import com.example.condominium_maintenance_system.ui.announcements.home.AnnouncementDetailDialog
import com.example.condominium_maintenance_system.ui.components.BrandMark
import com.example.condominium_maintenance_system.ui.theme.BlueBright
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.theme.Coral
import com.example.condominium_maintenance_system.ui.theme.Gold
import com.example.condominium_maintenance_system.ui.theme.Purple
import com.example.condominium_maintenance_system.ui.theme.accentContainer
import com.example.condominium_maintenance_system.ui.theme.condoCardBorderColor
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    role: UserRole,
    profile: UserProfile,
    announcements: List<CommunityAnnouncement>,
    unreadCount: Int,
    loading: Boolean,
    maintenanceRequests: List<MaintenanceRequest> = emptyList(),
    maintenanceTasks: List<MaintenanceTask> = emptyList(),
    bookings: List<FacilityBooking> = emptyList(),
    pendingVisitorCount: Int = 0,
    unpaidBillCount: Int = 0,
    notificationsEnabled: Boolean = true,
    onNavigate: (AppDestination) -> Unit,
    onOpenNotifications: () -> Unit,
    onAnnouncementRead: (CommunityAnnouncement) -> Unit,
    onDeleteAnnouncement: (CommunityAnnouncement) -> Unit = {},
    onOpenMaintenanceRequest: ((String) -> Unit)? = null,
    onOpenMaintenanceTask: ((String, String) -> Unit)? = null,
    onDrawerOpenChanged: (Boolean) -> Unit = {}
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedAnnouncementId by rememberSaveable { mutableStateOf<String?>(null) }
    var announcementToDelete by remember { mutableStateOf<CommunityAnnouncement?>(null) }
    var selectedView by rememberSaveable(role) {
        mutableStateOf(
            if (role == UserRole.MANAGEMENT) HomeView.WORK_DESK else HomeView.UPDATES
        )
    }
    val selectedAnnouncement = announcements.firstOrNull { it.id == selectedAnnouncementId }
    val openRequestCount = maintenanceRequests.count { MaintenanceRules.isOpen(it.status) }
    val activeBookingCount = bookings.count {
        it.residentId == profile.id && it.occupiesSlot()
    }
    val pendingComplaintCount = maintenanceRequests.count {
        MaintenanceRules.normalizeRequestStatus(it.status) == "PENDING"
    }
    val tasksToStartCount = maintenanceTasks.count {
        it.assigneeId == profile.id &&
                MaintenanceRules.taskStatusLabel(it.status) == "Assigned"
    }
    val pendingApprovalCount = pendingVisitorCount +
            bookings.count { it.status.equals("Pending", ignoreCase = true) }
    val workQueue = remember(profile.id, maintenanceRequests, maintenanceTasks, bookings) {
        buildWorkQueue(profile.id, maintenanceRequests, maintenanceTasks, bookings)
    }
    val navigate: (AppDestination) -> Unit = { destination ->
        scope.launch { drawerState.close() }
        onDrawerOpenChanged(false)
        onNavigate(destination)
    }
    LaunchedEffect(drawerState.isOpen) {
        onDrawerOpenChanged(drawerState.isOpen)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            CondoTrackDrawer(
                role = role,
                profile = profile,
                unreadCount = unreadCount,
                onNavigate = navigate
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HomeHeader(
                    unreadCount = unreadCount,
                    notificationsEnabled = notificationsEnabled,
                    onMenu = { scope.launch { drawerState.open() } },
                    onOpenNotifications = onOpenNotifications
                )
            }
            item {
                HomeOverviewHero(
                    profile = profile,
                    openRequestCount = openRequestCount,
                    activeBookingCount = activeBookingCount,
                    unpaidBillCount = unpaidBillCount,
                    pendingComplaintCount = pendingComplaintCount,
                    tasksToStartCount = tasksToStartCount,
                    pendingApprovalCount = pendingApprovalCount,
                    onNavigate = navigate
                )
            }
            item {
                HomeViewSelector(
                    role = role,
                    selected = selectedView,
                    onSelected = { selectedView = it }
                )
            }
            when (selectedView) {
                HomeView.UPDATES -> {
                    item {
                        HomeSectionHeader(
                            title = "Community updates",
                            detail = "Notices shared by CondoTrack management",
                            action = "See all",
                            onAction = { navigate(AppDestination.ANNOUNCEMENTS) }
                        )
                    }
                    if (loading) {
                        item { LoadingCard("Loading the latest community updates…") }
                    } else if (announcements.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No announcements yet",
                                body = "Important notices from management will be shown here."
                            )
                        }
                    } else {
                        items(announcements.take(5), key = { it.id }) { announcement ->
                            AnnouncementCard(
                                announcement = announcement,
                                management = role == UserRole.MANAGEMENT,
                                showReadHint = false,
                                onClick = {
                                    selectedAnnouncementId = announcement.id
                                    if (!announcement.read) onAnnouncementRead(announcement)
                                }
                            )
                        }
                    }
                    if (role == UserRole.MANAGEMENT) {
                        item {
                            PrimaryActionButton("Post a community announcement") {
                                navigate(AppDestination.ANNOUNCEMENTS)
                            }
                        }
                    }
                }

                HomeView.WORK_DESK -> {
                    item {
                        HomeSectionHeader(
                            title = "Waiting for action",
                            detail = "Tasks, complaints and approvals that need attention",
                            action = "Open maintenance",
                            onAction = { navigate(AppDestination.MAINTENANCE) }
                        )
                    }
                    if (workQueue.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No action waiting",
                                body = "New assigned tasks, pending complaints and booking approvals will appear here."
                            )
                        }
                    } else {
                        items(workQueue, key = { it.id }) { item ->
                            HomeWorkQueueCard(
                                item = item,
                                onClick = {
                                    when (item.kind) {
                                        HomeWorkKind.REQUEST -> {
                                            onOpenMaintenanceRequest?.invoke(item.targetId)
                                                ?: navigate(item.destination)
                                        }

                                        HomeWorkKind.TASK -> {
                                            onOpenMaintenanceTask?.invoke(
                                                item.targetId,
                                                item.taskStatus
                                            ) ?: navigate(item.destination)
                                        }

                                        HomeWorkKind.BOOKING -> navigate(item.destination)
                                    }
                                }
                            )
                        }
                    }
                    item {
                        HomeSectionHeader(
                            title = "Work services",
                            detail = "Open the tools used for daily management work"
                        )
                    }
                    item {
                        HomeModuleGrid(
                            modules = homeModuleItems(role),
                            onNavigate = navigate
                        )
                    }
                }

                HomeView.SERVICES -> {
                    item {
                        HomeSectionHeader(
                            title = "All services",
                            detail = "Everything available inside CondoTrack",
                            action = "View updates",
                            onAction = { selectedView = HomeView.UPDATES }
                        )
                    }
                    item {
                        HomeModuleGrid(
                            modules = homeModuleItems(role),
                            onNavigate = navigate
                        )
                    }
                    item {
                        HomeSectionHeader(
                            title = "Latest announcement",
                            detail = "Community notices are still one tap away",
                            action = "Open",
                            onAction = { navigate(AppDestination.ANNOUNCEMENTS) }
                        )
                    }
                    when {
                        loading -> item { LoadingCard("Loading the latest community update…") }
                        announcements.isEmpty() -> item {
                            EmptyStateCard(
                                title = "No announcements yet",
                                body = "New management notices will appear here."
                            )
                        }
                        else -> item {
                            AnnouncementCard(
                                announcement = announcements.first(),
                                management = role == UserRole.MANAGEMENT,
                                showReadHint = false,
                                onClick = {
                                    selectedAnnouncementId = announcements.first().id
                                    if (!announcements.first().read) {
                                        onAnnouncementRead(announcements.first())
                                    }
                                }
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    selectedAnnouncement?.let { announcement ->
        AnnouncementDetailDialog(
            announcement = announcement,
            canDelete = role == UserRole.MANAGEMENT,
            onDelete = {
                selectedAnnouncementId = null
                announcementToDelete = announcement
            },
            onDismiss = { selectedAnnouncementId = null }
        )
    }

    announcementToDelete?.let { announcement ->
        AlertDialog(
            onDismissRequest = { announcementToDelete = null },
            title = { Text("Delete announcement?") },
            text = { Text("\"${announcement.title}\" will be removed for everyone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        announcementToDelete = null
                        onDeleteAnnouncement(announcement)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { announcementToDelete = null }) {
                    Text("Keep")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

private enum class HomeView {
    UPDATES,
    SERVICES,
    WORK_DESK
}

@Composable
private fun HomeViewSelector(
    role: UserRole,
    selected: HomeView,
    onSelected: (HomeView) -> Unit
) {
    val secondView = if (role == UserRole.MANAGEMENT) HomeView.WORK_DESK else HomeView.SERVICES
    val secondLabel = if (role == UserRole.MANAGEMENT) "Work desk" else "Services"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            condoCardBorderColor()
        )
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HomeViewOption(
                label = "Updates",
                symbol = "◖",
                selected = selected == HomeView.UPDATES,
                modifier = Modifier.weight(1f),
                onClick = { onSelected(HomeView.UPDATES) }
            )
            HomeViewOption(
                label = secondLabel,
                symbol = if (role == UserRole.MANAGEMENT) "✦" else "▦",
                selected = selected == secondView,
                modifier = Modifier.weight(1f),
                onClick = { onSelected(secondView) }
            )
        }
    }
}

@Composable
private fun HomeViewOption(
    label: String,
    symbol: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(43.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                symbol,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(7.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    detail: String,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (action != null && onAction != null) {
            Text(
                action,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
                    .padding(7.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HomeModuleGrid(
    modules: List<ModuleItem>,
    onNavigate: (AppDestination) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        modules.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                rowItems.forEach { module ->
                    HomeModuleCard(
                        module = module,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(module.destination) }
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HomeModuleCard(
    module: ModuleItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(118.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            condoCardBorderColor()
        )
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        accentContainer(module.symbolColor),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    module.symbol,
                    color = module.symbolColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Column {
                Text(
                    module.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    module.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeWorkQueueCard(
    item: HomeWorkItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            condoCardBorderColor()
        )
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(accentContainer(item.symbolColor), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    item.symbol,
                    color = item.symbolColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    item.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            HomeStatusPill(item.status, item.statusColor)
        }
    }
}

private fun buildWorkQueue(
    managerId: String,
    requests: List<MaintenanceRequest>,
    tasks: List<MaintenanceTask>,
    bookings: List<FacilityBooking>
): List<HomeWorkItem> {
    val taskItems = tasks
        .filter { task ->
            task.assigneeId == managerId &&
                    MaintenanceRules.taskStatusLabel(task.status).let {
                        it == "Assigned" || it == "In progress"
                    }
        }
        .sortedWith(
            compareBy<MaintenanceTask> {
                if (it.status.equals("ASSIGNED", ignoreCase = true)) 0 else 1
            }.thenBy { it.scheduledAt }
        )
        .map { task ->
            HomeWorkItem(
                id = "task:${task.id}",
                title = task.title,
                detail = "${task.unit} · ${MaintenanceRules.formatTimestamp(task.scheduledAt)}",
                status = MaintenanceRules.taskStatusLabel(task.status).uppercase(),
                statusColor = Gold,
                symbol = "✦",
                symbolColor = Color(0xFFA05D49),
                destination = AppDestination.MAINTENANCE,
                kind = HomeWorkKind.TASK,
                targetId = task.id,
                taskStatus = MaintenanceRules.normalizeTaskStatus(task.status)
            )
        }
    val requestItems = requests
        .filter { MaintenanceRules.normalizeRequestStatus(it.status) == "PENDING" }
        .map { request ->
            HomeWorkItem(
                id = "request:${request.id}",
                title = request.title,
                detail = "${request.unitCode} · ${request.category}",
                status = "PENDING",
                statusColor = BlueBright,
                symbol = "!",
                symbolColor = Purple,
                destination = AppDestination.MAINTENANCE,
                kind = HomeWorkKind.REQUEST,
                targetId = request.id,
                taskStatus = ""
            )
        }
    val bookingItems = bookings
        .filter { it.status.equals("Pending", ignoreCase = true) }
        .map { booking ->
            HomeWorkItem(
                id = "booking:${booking.id}:${booking.facility}:${booking.date}",
                title = booking.facility,
                detail = "${booking.residentName.ifBlank { booking.unit }} · ${booking.time}",
                status = "APPROVE",
                statusColor = BlueBright,
                symbol = "▣",
                symbolColor = Color(0xFF315CC7),
                destination = AppDestination.BOOKINGS,
                kind = HomeWorkKind.BOOKING,
                targetId = booking.id,
                taskStatus = ""
            )
        }
    return (taskItems.take(2) + requestItems.take(2) + bookingItems.take(2)).take(4)
}

private data class HomeWorkItem(
    val id: String,
    val title: String,
    val detail: String,
    val status: String,
    val statusColor: Color,
    val symbol: String,
    val symbolColor: Color,
    val destination: AppDestination,
    val kind: HomeWorkKind,
    val targetId: String,
    val taskStatus: String
)

private enum class HomeWorkKind {
    REQUEST,
    TASK,
    BOOKING
}

@Composable
private fun HomeStatusPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        contentColor = color
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun HomeHeader(
    unreadCount: Int,
    notificationsEnabled: Boolean,
    onMenu: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HeaderButton(glyph = GlyphType.MENU, onClick = onMenu)
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark()
                Spacer(Modifier.width(9.dp))
                Column {
                    Row {
                        Text("Condo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Track",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        "Skyline Residences",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (notificationsEnabled) {
            Box {
                HeaderButton(glyph = GlyphType.BELL, onClick = onOpenNotifications)
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .background(Coral, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (unreadCount > 9) "9+" else unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderButton(glyph: GlyphType, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(45.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            condoCardBorderColor(strong = true)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Glyph(glyph, MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun HomeOverviewHero(
    profile: UserProfile,
    openRequestCount: Int,
    activeBookingCount: Int,
    unpaidBillCount: Int,
    pendingComplaintCount: Int,
    tasksToStartCount: Int,
    pendingApprovalCount: Int,
    onNavigate: (AppDestination) -> Unit
) {
    val management = profile.role == UserRole.MANAGEMENT
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(listOf(BlueDeep, BlueBright)),
                    RoundedCornerShape(28.dp)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (management) "MANAGEMENT DESK" else "WELCOME HOME",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFC8D6FA)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (management) "Today's work" else profile.fullName.substringBefore(' '),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (management) {
                            "Review the work that needs your attention first."
                        } else {
                            "${profile.unitCode ?: "Your home"} · Updates and services together."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
                Avatar(
                    initials = profile.avatarKey,
                    avatarUrl = profile.avatarUrl,
                    modifier = Modifier.size(50.dp),
                    background = Color.White.copy(alpha = 0.15f),
                    foreground = Color.White
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                OverviewMetric(
                    label = if (management) "Pending complaints" else "Open requests",
                    value = (if (management) pendingComplaintCount else openRequestCount).toString(),
                    modifier = Modifier.weight(1f),
                    highlight = (if (management) pendingComplaintCount else openRequestCount) > 0,
                    onClick = { onNavigate(AppDestination.MAINTENANCE) }
                )
                OverviewMetric(
                    label = if (management) "Tasks to start" else "Bookings",
                    value = (if (management) tasksToStartCount else activeBookingCount).toString(),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onNavigate(
                            if (management) AppDestination.MAINTENANCE
                            else AppDestination.BOOKINGS
                        )
                    }
                )
                OverviewMetric(
                    label = if (management) "Approvals" else "Unpaid bills",
                    value = (if (management) pendingApprovalCount else unpaidBillCount).toString(),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onNavigate(
                            if (management) AppDestination.PENDING_ACTIONS
                            else AppDestination.BILLING
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun OverviewMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (highlight) Gold else Color.White.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (highlight) {
                BlueDeep.copy(alpha = 0.18f)
            } else {
                Color.White.copy(alpha = 0.14f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                color = if (highlight) BlueDeep else Color.White
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) BlueDeep.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.68f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CondoTrackDrawer(
    role: UserRole,
    profile: UserProfile,
    unreadCount: Int,
    onNavigate: (AppDestination) -> Unit
) {
    val modules = drawerModuleItems(role)
    ModalDrawerSheet(
        drawerContainerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.88f),
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark()
                Spacer(Modifier.width(10.dp))
                Column {
                    Row {
                        Text("Condo", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Track",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        role.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(listOf(BlueDeep, BlueBright)),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(
                        initials = profile.avatarKey,
                        avatarUrl = profile.avatarUrl,
                        background = Color.White.copy(alpha = 0.16f),
                        foreground = Color.White
                    )
                    Spacer(Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            profile.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            profile.unitCode ?: profile.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.74f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "ALL SERVICES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 2.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(modules, key = { it.destination }) { item ->
                    DrawerServiceRow(
                        item = item,
                        badgeCount = if (item.destination == AppDestination.NOTIFICATIONS) {
                            unreadCount
                        } else {
                            0
                        },
                        onClick = { onNavigate(item.destination) }
                    )
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Text(
                    "Skyline Residences · CondoTrack",
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
}

@Composable
private fun DrawerServiceRow(
    item: ModuleItem,
    badgeCount: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            condoCardBorderColor()
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(43.dp)
                    .background(accentContainer(item.symbolColor), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    item.symbol,
                    color = item.symbolColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    item.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(Coral, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (badgeCount > 9) "9+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            } else {
                Text(
                    "›",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

internal data class ModuleItem(
    val title: String,
    val detail: String,
    val symbol: String,
    val symbolColor: Color,
    val destination: AppDestination
)

internal fun homeModuleItems(role: UserRole): List<ModuleItem> =
    if (role == UserRole.MANAGEMENT) {
        listOf(
            ModuleItem("Complaint desk", "Review and update requests", "!", Purple, AppDestination.MAINTENANCE),
            ModuleItem("Task calendar", "Assigned work and schedules", "✦", Color(0xFFA05D49), AppDestination.MAINTENANCE),
            ModuleItem("Facility approvals", "Review booking requests", "▣", Color(0xFF315CC7), AppDestination.BOOKINGS),
            ModuleItem("Billing", "Bills and payment checks", "▤", Gold, AppDestination.BILLING),
            ModuleItem("Lost & found", "Found items and returns", "⌕", Color(0xFF8B6C32), AppDestination.LOST_FOUND),
            ModuleItem("Residents", "Accounts and unit details", "◎", BlueBright, AppDestination.ACCESS)
        )
    } else {
        listOf(
            ModuleItem("Maintenance", "Report and track issues", "✦", Color(0xFFA05D49), AppDestination.MAINTENANCE),
            ModuleItem("Facility booking", "Check dates and reserve", "▣", Color(0xFF315CC7), AppDestination.BOOKINGS),
            ModuleItem("Billing", "View bills and upload proof", "▤", Gold, AppDestination.BILLING),
            ModuleItem("Lost & found", "Lost, found and claimed", "⌕", Color(0xFF8B6C32), AppDestination.LOST_FOUND),
            ModuleItem("Visitor parking", "Requests and visitor passes", "◎", BlueBright, AppDestination.VISITOR_PARKING),
            ModuleItem("My profile", "Contact and residential unit", "◉", Purple, AppDestination.ACCESS)
        )
    }

internal fun drawerModuleItems(role: UserRole): List<ModuleItem> {
    val base = listOf(
        ModuleItem("User profile", "Account, visitors and roles", "◎", Purple, AppDestination.ACCESS),
        ModuleItem("Maintenance", "Requests · work · schedule", "✦", Color(0xFFA05D49), AppDestination.MAINTENANCE),
        ModuleItem("Facility booking", "Availability · approvals", "▣", MaterialThemeColor.blue, AppDestination.BOOKINGS)
    )
    val visitorEntry = if (role == UserRole.RESIDENT) {
        ModuleItem("Visitor parking", "Requests and visitor passes", "◎", BlueBright, AppDestination.VISITOR_PARKING)
    } else {
        ModuleItem("Visitor approvals", "Review visitor requests", "◎", BlueBright, AppDestination.PENDING_ACTIONS)
    }
    return base + listOf(
        visitorEntry,
        ModuleItem("Lost & found", "Lost · found · claimed", "⌕", Color(0xFF8B6C32), AppDestination.LOST_FOUND),
        ModuleItem("Announcements", "Community · notices", "◖", BlueDeep, AppDestination.ANNOUNCEMENTS),
        ModuleItem("Notifications", "Your complete activity", "◉", BlueBright, AppDestination.NOTIFICATIONS),
        ModuleItem("Setting", "Preferences and account", "⚙", Color(0xFF667085), AppDestination.SETTINGS)
    )
}

private object MaterialThemeColor {
    val blue = Color(0xFF315CC7)
}
