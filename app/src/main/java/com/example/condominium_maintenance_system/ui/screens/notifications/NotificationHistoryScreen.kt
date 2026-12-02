package com.example.condominium_maintenance_system.ui.screens.notifications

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.ui.CondoNotification
import com.example.condominium_maintenance_system.ui.NotificationCategory
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.screens.common.ScreenHeader
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.theme.BluePale
import com.example.condominium_maintenance_system.ui.theme.BluePrimary
import com.example.condominium_maintenance_system.ui.theme.Coral
import com.example.condominium_maintenance_system.ui.theme.CoralPale
import com.example.condominium_maintenance_system.ui.theme.Gold
import com.example.condominium_maintenance_system.ui.theme.GoldPale
import com.example.condominium_maintenance_system.ui.theme.Purple
import com.example.condominium_maintenance_system.ui.theme.PurplePale
import com.example.condominium_maintenance_system.ui.theme.Success
import com.example.condominium_maintenance_system.ui.theme.SuccessPale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun NotificationHistoryScreen(
    notifications: List<CondoNotification>,
    loading: Boolean,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpen: (CondoNotification) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Notifications",
            onBack = onBack,
            trailing = GlyphType.CHECK,
            onTrailing = onMarkAllRead
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                NotificationIntro(unread = notifications.count { !it.isRead })
            }
            if (loading) {
                item { LoadingCard("Loading your activity…") }
            } else if (notifications.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "You’re all caught up",
                        body = "Maintenance, visitor, payment, booking and announcement updates will appear here."
                    )
                }
            } else {
                items(notifications, key = { it.id }) { notification ->
                    NotificationRow(
                        notification = notification,
                        onClick = { onOpen(notification) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationIntro(unread: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                    if (unread == 0) "All caught up" else "$unread new update${if (unread == 1) "" else "s"}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Tap an update to open the related module.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NotificationRow(
    notification: CondoNotification,
    onClick: () -> Unit
) {
    val palette = palette(notification.category)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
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
                    Text(
                        relativeTime(notification.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
            if (!notification.isRead) {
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

private fun palette(category: NotificationCategory): CategoryPalette = when (category) {
    NotificationCategory.MAINTENANCE -> CategoryPalette(Coral, CoralPale)
    NotificationCategory.PAYMENT -> CategoryPalette(Success, SuccessPale)
    NotificationCategory.BOOKING, NotificationCategory.LOGIN ->
        CategoryPalette(BluePrimary, BluePale)
    NotificationCategory.LOST_FOUND -> CategoryPalette(Color(0xFF8B6C32), GoldPale)
    NotificationCategory.VISITOR -> CategoryPalette(Purple, PurplePale)
    NotificationCategory.ANNOUNCEMENT -> CategoryPalette(BlueDeep, BluePale)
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
