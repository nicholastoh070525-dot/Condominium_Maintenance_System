package com.example.condominium_maintenance_system.ui.screens.announcements

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.ui.CommunityAnnouncement
import com.example.condominium_maintenance_system.ui.UserRole
import com.example.condominium_maintenance_system.ui.components.Avatar
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.PillTone
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.components.StatusPill
import com.example.condominium_maintenance_system.ui.screens.common.ScreenHeader
import com.example.condominium_maintenance_system.ui.theme.BlueBright
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.theme.BluePale
import com.example.condominium_maintenance_system.ui.theme.Gold
import com.example.condominium_maintenance_system.ui.theme.GoldPale
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun AnnouncementsScreen(
    role: UserRole,
    announcements: List<CommunityAnnouncement>,
    loading: Boolean,
    onBack: () -> Unit,
    onPost: (title: String, body: String, pinned: Boolean) -> Unit,
    onMarkRead: (CommunityAnnouncement) -> Unit,
    onAction: (String) -> Unit
) {
    var showPostDialog by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Announcements",
            onBack = onBack,
            trailing = if (role == UserRole.MANAGEMENT) GlyphType.ADD else GlyphType.BELL,
            onTrailing = {
                if (role == UserRole.MANAGEMENT) showPostDialog = true
                else onAction("New announcements will appear with an unread marker.")
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { AnnouncementIntro(role) }
            if (loading) {
                item { LoadingCard("Loading community announcements…") }
            } else if (announcements.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No announcements yet",
                        body = "Management updates will appear here as soon as they are published."
                    )
                }
            } else {
                items(announcements, key = { it.id }) { announcement ->
                    AnnouncementCard(
                        announcement = announcement,
                        management = role == UserRole.MANAGEMENT,
                        onClick = { onMarkRead(announcement) }
                    )
                }
            }
            if (role == UserRole.MANAGEMENT) {
                item {
                    PrimaryActionButton("Publish an announcement") {
                        showPostDialog = true
                    }
                }
            }
        }
    }

    if (showPostDialog) {
        AnnouncementComposer(
            posting = loading,
            onDismiss = { showPostDialog = false },
            onSubmit = { title, body, pinned ->
                onPost(title, body, pinned)
                showPostDialog = false
            }
        )
    }
}

@Composable
fun AnnouncementIntro(role: UserRole) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(25.dp),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(listOf(BlueDeep, BlueBright)),
                    RoundedCornerShape(25.dp)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Glyph(GlyphType.BELL, Color.White, modifier = Modifier.size(23.dp))
                }
                StatusPill(
                    text = if (role == UserRole.MANAGEMENT) "MANAGEMENT" else "COMMUNITY",
                    tone = PillTone.BLUE
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Your community,\none place.",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(Modifier.height(7.dp))
            Text(
                if (role == UserRole.MANAGEMENT) {
                    "Publish clear updates so every resident receives the same message."
                } else {
                    "Important notices from management appear here and on your home screen."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.74f)
            )
        }
    }
}

@Composable
fun AnnouncementCard(
    announcement: CommunityAnnouncement,
    management: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pinned = announcement.pinned
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = if (pinned) BlueDeep else MaterialTheme.colorScheme.surface,
        border = if (pinned) null else BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(
                    initials = initials(announcement.authorName),
                    modifier = Modifier.size(42.dp),
                    background = if (pinned) BlueBright else GoldPale,
                    foreground = if (pinned) Color.White else Color(0xFF6A4B39)
                )
                Spacer(Modifier.size(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        announcement.authorName,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (pinned) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${formatAnnouncementTime(announcement.createdAt)} · ${if (announcement.read) "Read" else "New"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (pinned) Color.White.copy(alpha = 0.66f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (announcement.pinned) {
                    StatusPill("PINNED", PillTone.GOLD)
                } else if (!announcement.read) {
                    Box(Modifier.size(9.dp).background(Gold, CircleShape))
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                announcement.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (pinned) Color.White else MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(5.dp))
            Text(
                announcement.body,
                style = MaterialTheme.typography.bodyMedium,
                color = if (pinned) Color.White.copy(alpha = 0.76f)
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (management) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Published by management",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pinned) Color.White.copy(alpha = 0.58f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (announcement.pinned) "Featured" else "Standard",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pinned) Color(0xFFC8D6FA) else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnouncementComposer(
    posting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var pinned by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column {
                Text("New announcement", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Residents and management will receive a notification.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Announcement title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp)
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Message") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp)
                )
                Surface(color = BluePale, shape = RoundedCornerShape(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pin on home", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "Keep this notice at the top of the feed.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = pinned, onCheckedChange = { pinned = it })
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, body, pinned) },
                enabled = title.isNotBlank() && body.isNotBlank() && !posting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(if (posting) "Publishing…" else "Publish")
            }
        }
    )
}

fun formatAnnouncementTime(raw: String): String {
    val input = runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(raw.take(19))
    }.getOrNull() ?: return "Recently"
    return SimpleDateFormat("d MMM · h:mm a", Locale.US).format(input)
}

private fun initials(name: String): String =
    name.trim()
        .split(Regex("\\s+"))
        .filter(String::isNotBlank)
        .take(2)
        .joinToString("") { it.take(1).uppercase() }
        .ifBlank { "CT" }
