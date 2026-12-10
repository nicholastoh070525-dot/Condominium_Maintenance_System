package com.example.condominium_maintenance_system.ui.announcements.home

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.condominium_maintenance_system.data.model.ContentLimits
import com.example.condominium_maintenance_system.data.model.CommunityAnnouncement
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.components.Avatar
import com.example.condominium_maintenance_system.ui.components.CondoTextField
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.PillTone
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.components.StatusPill
import com.example.condominium_maintenance_system.ui.components.ScreenHeader
import com.example.condominium_maintenance_system.ui.theme.BlueBright
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.theme.Gold
import com.example.condominium_maintenance_system.ui.theme.accentContainer
import com.example.condominium_maintenance_system.ui.theme.accentContent
import com.example.condominium_maintenance_system.ui.theme.condoCardBorderColor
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
    onDelete: (CommunityAnnouncement) -> Unit,
    onAction: (String) -> Unit
) {
    var showPostDialog by remember { mutableStateOf(false) }
    var selectedAnnouncementId by rememberSaveable { mutableStateOf<String?>(null) }
    var announcementToDelete by remember { mutableStateOf<CommunityAnnouncement?>(null) }
    val selectedAnnouncement = announcements.firstOrNull { it.id == selectedAnnouncementId }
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
                        onClick = {
                            selectedAnnouncementId = announcement.id
                            if (!announcement.read) onMarkRead(announcement)
                        }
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
                        onDelete(announcement)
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
    showReadHint: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pinned = announcement.pinned
    val cardColor = if (pinned) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f)
    }
    val primaryText = if (pinned) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val secondaryText = if (pinned) {
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val accent = if (pinned) MaterialTheme.colorScheme.primary else Gold
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = cardColor,
        border = BorderStroke(
            1.dp,
            if (pinned) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            } else {
                condoCardBorderColor()
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(
                    initials = initials(announcement.authorName),
                    modifier = Modifier.size(42.dp),
                    background = if (pinned) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        accentContainer(Gold)
                    },
                    foreground = if (pinned) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        accentContent(Gold)
                    }
                )
                Spacer(Modifier.size(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        announcement.authorName,
                        style = MaterialTheme.typography.labelLarge,
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${formatAnnouncementTime(announcement.createdAt)} · ${if (announcement.read) "Read" else "New"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondaryText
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
                color = primaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            Text(
                announcement.body,
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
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
                        color = secondaryText,
                    )
                    Text(
                        if (announcement.pinned) "Featured" else "Standard",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
            if (showReadHint) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tap to read details",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Text(
                        "  ›",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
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
    val valid = title.isNotBlank() &&
        body.isNotBlank() &&
        title.length <= ContentLimits.ANNOUNCEMENT_TITLE &&
        body.length <= ContentLimits.ANNOUNCEMENT_BODY

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 620.dp)
                .heightIn(max = 720.dp)
                .imePadding(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "New announcement",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Residents and management receive an individual copy.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clickable(onClick = onDismiss),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Glyph(
                                GlyphType.CLOSE,
                                MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    CondoTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Announcement title",
                        placeholder = "Example: Water interruption on Friday",
                        singleLine = true,
                        maxLength = ContentLimits.ANNOUNCEMENT_TITLE
                    )
                    CondoTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = "Message",
                        placeholder = "Write the important details residents need to know.",
                        minLines = 8,
                        maxLines = 12,
                        maxLength = ContentLimits.ANNOUNCEMENT_BODY
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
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
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, enabled = !posting) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.size(8.dp))
                    Button(
                        onClick = { onSubmit(title.trim(), body.trim(), pinned) },
                        enabled = valid && !posting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(if (posting) "Publishing…" else "Publish")
                    }
                }
            }
        }
    }
}

@Composable
fun AnnouncementDetailDialog(
    announcement: CommunityAnnouncement,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 620.dp)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(
                        initials = initials(announcement.authorName),
                        background = if (announcement.pinned) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            accentContainer(Gold)
                        },
                        foreground = if (announcement.pinned) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            accentContent(Gold)
                        }
                    )
                    Spacer(Modifier.size(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            announcement.authorName,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            formatAnnouncementTime(announcement.createdAt),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(
                        if (announcement.pinned) "PINNED" else "ANNOUNCEMENT",
                        if (announcement.pinned) PillTone.GOLD else PillTone.BLUE
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 20.dp)
                ) {
                    Text(
                        announcement.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    SelectionContainer {
                        Text(
                            announcement.body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (canDelete) {
                        TextButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Delete announcement")
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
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
