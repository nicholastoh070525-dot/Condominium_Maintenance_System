package com.example.condominium_maintenance_system.ui.announcements.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.data.model.CondoNotification
import com.example.condominium_maintenance_system.data.model.NotificationCategory
import com.example.condominium_maintenance_system.data.model.NotificationScope
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.ScreenHeader
import com.example.condominium_maintenance_system.data.model.scope
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.theme.BluePrimary
import com.example.condominium_maintenance_system.ui.theme.Coral
import com.example.condominium_maintenance_system.ui.theme.Gold
import com.example.condominium_maintenance_system.ui.theme.Purple
import com.example.condominium_maintenance_system.ui.theme.Success
import com.example.condominium_maintenance_system.ui.theme.accentContainer
import com.example.condominium_maintenance_system.ui.theme.accentContent
import com.example.condominium_maintenance_system.ui.theme.condoCardBorderColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun NotificationHistoryScreen(
    notifications: List<CondoNotification>,
    loading: Boolean,
    onBack: () -> Unit,
    onMarkAllRead: (NotificationScope) -> Unit,
    onClearAll: (NotificationScope) -> Unit,
    onDelete: (CondoNotification) -> Unit,
    onOpen: (CondoNotification) -> Unit
) {
    var showClearConfirmation by remember { mutableStateOf(false) }
    var notificationToDelete by remember { mutableStateOf<CondoNotification?>(null) }
    var revealedNotificationId by remember { mutableStateOf<String?>(null) }
    var selectedScope by rememberSaveable { mutableStateOf(NotificationScope.PERSONAL) }
    val visibleNotifications = notifications.filter {
        it.category.scope == selectedScope
    }
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Notifications",
            onBack = onBack,
            trailing = GlyphType.CHECK,
            onTrailing = { onMarkAllRead(selectedScope) }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                NotificationIntro(
                    scope = selectedScope,
                    unread = visibleNotifications.count { !it.isRead },
                    hasNotifications = visibleNotifications.isNotEmpty(),
                    onMarkAllRead = { onMarkAllRead(selectedScope) },
                    onClearAll = { showClearConfirmation = true }
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    NotificationScope.entries.forEach { scope ->
                        val scopeCount = notifications.count { it.category.scope == scope }
                        FilterChip(
                            selected = selectedScope == scope,
                            onClick = {
                                selectedScope = scope
                                revealedNotificationId = null
                            },
                            label = {
                                Text("${scope.label} ($scopeCount)")
                            }
                        )
                    }
                }
            }
            if (loading) {
                item { LoadingCard("Loading your activity…") }
            } else if (visibleNotifications.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = if (selectedScope == NotificationScope.PERSONAL) {
                            "No personal updates"
                        } else {
                            "No community broadcasts"
                        },
                        body = if (selectedScope == NotificationScope.PERSONAL) {
                            "Login, maintenance, visitor, booking and payment updates appear here."
                        } else {
                            "Announcements and Lost & Found updates appear here."
                        }
                    )
                }
            } else {
                items(visibleNotifications, key = { it.id }) { notification ->
                    SwipeableNotificationRow(
                        notification = notification,
                        revealed = revealedNotificationId == notification.id,
                        onClick = { onOpen(notification) },
                        onReveal = { revealedNotificationId = notification.id },
                        onClose = {
                            if (revealedNotificationId == notification.id) {
                                revealedNotificationId = null
                            }
                        },
                        onRequestDelete = { notificationToDelete = notification }
                    )
                }
            }
        }
    }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text("Clear ${selectedScope.label.lowercase()} notifications?") },
            text = {
                Text(
                    if (selectedScope == NotificationScope.PERSONAL) {
                        "This clears only your personal updates. Community broadcasts and other module records will remain."
                    } else {
                        "This clears only announcements and Lost & Found broadcasts. Personal updates will remain."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirmation = false
                        revealedNotificationId = null
                        onClearAll(selectedScope)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear all")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    notificationToDelete?.let { notification ->
        AlertDialog(
            onDismissRequest = { notificationToDelete = null },
            title = { Text("Delete notification?") },
            text = {
                Text(
                    "Delete “${notification.title}” from your notification history?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        notificationToDelete = null
                        revealedNotificationId = null
                        onDelete(notification)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { notificationToDelete = null }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun NotificationIntro(
    scope: NotificationScope,
    unread: Int,
    hasNotifications: Boolean,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, condoCardBorderColor())
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            Brush.linearGradient(listOf(BlueDeep, BluePrimary)),
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("◎", color = Color.White, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (unread == 0) "All caught up" else "$unread new ${scope.label.lowercase()} update${if (unread == 1) "" else "s"}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        if (scope == NotificationScope.PERSONAL) {
                            "Only updates relevant to your account."
                        } else {
                            "Announcements and Lost & Found notices from the community."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onMarkAllRead,
                    enabled = hasNotifications && unread > 0
                ) {
                    Text("Mark all read")
                }
                TextButton(
                    onClick = onClearAll,
                    enabled = hasNotifications,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear all")
                }
            }
        }
    }
}

@Composable
private fun SwipeableNotificationRow(
    notification: CondoNotification,
    revealed: Boolean,
    onClick: () -> Unit,
    onReveal: () -> Unit,
    onClose: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val actionWidth = 88.dp
    val swipeThresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
    val outerShape = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(outerShape)
            .pointerInput(notification.id, revealed, swipeThresholdPx) {
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                    },
                    onDragEnd = {
                        if (!revealed && totalDrag <= -swipeThresholdPx) {
                            onReveal()
                        } else if (revealed && totalDrag >= swipeThresholdPx * 0.45f) {
                            onClose()
                        }
                    },
                    onDragCancel = { totalDrag = 0f }
                )
            }
    ) {
        NotificationRowContent(
            notification = notification,
            showMeta = !revealed,
            modifier = Modifier
                .weight(1f)
                .clickable {
                    if (revealed) {
                        onClose()
                    } else {
                        onClick()
                    }
                }
        )

        if (revealed) {
            Surface(
                modifier = Modifier
                    .width(actionWidth)
                    .fillMaxHeight()
                    .clickable {
                        onClose()
                        onRequestDelete()
                    },
                color = MaterialTheme.colorScheme.error,
                shape = RectangleShape
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Glyph(
                        type = GlyphType.DELETE,
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(23.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Delete",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onError,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationRowContent(
    notification: CondoNotification,
    showMeta: Boolean,
    modifier: Modifier
) {
    val palette = palette(notification.category)
    Surface(
        modifier = modifier,
        shape = RectangleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, condoCardBorderColor()),
        color = if (notification.isRead) {
            MaterialTheme.colorScheme.surface
        } else {
            palette.background
        }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(palette.background, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    notification.category.symbol,
                    color = palette.foreground,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notification.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (notification.isRead) FontWeight.SemiBold else FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (showMeta) {
                        Text(
                            relativeTime(notification.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    notification.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!notification.isRead && showMeta) {
                Spacer(Modifier.width(7.dp))
                Box(
                    Modifier
                        .padding(top = 5.dp)
                        .size(8.dp)
                        .background(palette.foreground, CircleShape)
                )
            }
        }
    }
}

private data class CategoryPalette(val foreground: Color, val background: Color)

@Composable
private fun palette(category: NotificationCategory): CategoryPalette {
    val accent = when (category) {
        NotificationCategory.MAINTENANCE -> Coral
        NotificationCategory.PAYMENT -> Success
        NotificationCategory.BOOKING, NotificationCategory.LOGIN -> BluePrimary
        NotificationCategory.LOST_FOUND -> Color(0xFF8B6C32)
        NotificationCategory.VISITOR -> Purple
        NotificationCategory.ANNOUNCEMENT -> BlueDeep
    }
    return CategoryPalette(
        foreground = accentContent(accent),
        background = accentContainer(accent)
    )
}

private fun relativeTime(raw: String): String {
    val date = runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(raw.take(19))
    }.getOrNull() ?: return "Now"
    val delta = System.currentTimeMillis() - date.time
    val minutes = delta / 60_000
    return when {
        minutes < 1 -> "Now"
        minutes < 60 -> "${minutes}m"
        minutes < 1_440 -> "${minutes / 60}h"
        minutes < 10_080 -> "${minutes / 1_440}d"
        else -> SimpleDateFormat("d MMM", Locale.US).format(Date(date.time))
    }
}
