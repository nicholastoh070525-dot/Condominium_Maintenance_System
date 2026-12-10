package com.example.condominium_maintenance_system.ui.lostfound.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.example.condominium_maintenance_system.data.model.MaintenanceRules
import com.example.condominium_maintenance_system.ui.*
import com.example.condominium_maintenance_system.ui.components.*
import com.example.condominium_maintenance_system.ui.theme.*
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.data.model.LostFoundItem
import com.example.condominium_maintenance_system.data.model.UserProfile

private enum class BoardFilter(val label: String) {
    ALL("All"),
    LOST("Lost"),
    FOUND("Found"),
    MINE("Mine")
}

private fun LostFoundItem.fitsFilter(filter: BoardFilter, userId: String): Boolean = when (filter) {
    BoardFilter.ALL -> true
    BoardFilter.LOST -> kind == "Lost"
    BoardFilter.FOUND -> kind == "Found"
    BoardFilter.MINE -> authorId == userId
}

private fun LostFoundItem.fitsSearch(query: String): Boolean =
    query.isBlank() ||
            title.contains(query, ignoreCase = true) ||
            detail.contains(query, ignoreCase = true)

// "Just now", "5 min ago", "2 h ago", "3 d ago", or the date for older posts
private fun timeAgo(createdAt: String): String {
    val date = MaintenanceRules.parseTimestamp(createdAt) ?: return ""
    val minutes = (System.currentTimeMillis() - date.time) / 60_000
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 24 * 60 -> "${minutes / 60} h ago"
        minutes < 7 * 24 * 60 -> "${minutes / (24 * 60)} d ago"
        else -> MaintenanceRules.formatTimestamp(createdAt, "d MMM yyyy", "")
    }
}

@Composable
fun CommunityScreen(
    currentProfile: UserProfile,
    items: List<LostFoundItem>,
    loading: Boolean,
    onBack: () -> Unit,
    onAddPost: (kind: String, title: String, description: String, contact: String, onPosted: () -> Unit) -> Unit,
    onOpenPost: (LostFoundItem) -> Unit
) {
    val role = currentProfile.role
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(BoardFilter.ALL) }
    var showNewPost by remember { mutableStateOf(false) }

    val visibleItems = items.filter {
        it.fitsFilter(filter, currentProfile.id) && it.fitsSearch(search)
    }

    val listState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Lost & found",
            onBack = onBack,
            trailing = GlyphType.ADD,
            onTrailing = { showNewPost = true }
        )
        if (loading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().imePadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Lost or found something?", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Post it here. Neighbours can leave a comment to get in touch.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search keys, wallet, phone…") },
                    leadingIcon = {
                        Glyph(GlyphType.SEARCH, MaterialTheme.colorScheme.onSurfaceVariant, Modifier.size(18.dp))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BoardFilter.entries.forEach { option ->
                        val count = items.count { it.fitsFilter(option, currentProfile.id) }
                        FilterChip(
                            selected = filter == option,
                            onClick = { filter = option },
                            label = { Text("${option.label} ($count)") }
                        )
                    }
                }
            }
            item {
                ComposerCard(
                    isManagement = role == UserRole.MANAGEMENT,
                    onClick = { showNewPost = true }
                )
            }
            items(visibleItems, key = { it.id }) { item ->
                PostCard(
                    item = item,
                    profile = currentProfile,
                    onClick = { onOpenPost(item) }
                )
            }
            if (visibleItems.isEmpty() && !loading) {
                item {
                    if (items.isEmpty()) {
                        EmptyStateCard("No posts yet", "Be the first to post a lost or found item.")
                    } else {
                        EmptyStateCard("Nothing matches", "Try another search or filter.")
                    }
                }
            }
        }
    }

    if (showNewPost) {
        NewPostDialog(
            defaultKind = if (role == UserRole.MANAGEMENT) "Found" else "Lost",
            isManagement = role == UserRole.MANAGEMENT,
            onDismiss = { showNewPost = false },
            onSubmit = { kind, title, description, contact ->
                onAddPost(kind, title, description, contact) { showNewPost = false }
            }
        )
    }

}

@Composable
private fun ComposerCard(isManagement: Boolean, onClick: () -> Unit) {
    CondoCard(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Glyph(GlyphType.ADD, MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                if (isManagement) "Post a found item or a notice…" else "Lost or found something? Tap to post…",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PostCard(
    item: LostFoundItem,
    profile: UserProfile,
    onClick: () -> Unit
) {
    val resolved = item.isResolved()
    val mine = item.authorId == profile.id
    val commentCount = item.comments.size
    val meta = listOfNotNull(
        timeAgo(item.createdAt).takeIf { it.isNotBlank() },
        "Your post".takeIf { mine }
    ).joinToString(" · ")

    CondoCard(
        modifier = Modifier
            .alpha(if (resolved) 0.72f else 1f)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(item.kind, if (item.kind == "Found") PillTone.BLUE else PillTone.GOLD)
            StatusPill(
                item.statusLabel(),
                if (resolved) PillTone.GREEN else PillTone.CORAL
            )
            if (item.authorRole == UserRole.MANAGEMENT) {
                StatusPill("Management", PillTone.PURPLE)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(item.title, style = MaterialTheme.typography.titleMedium)
        if (item.detail.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(item.detail, style = MaterialTheme.typography.bodyMedium)
        }
        if (item.contact.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Contact",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(item.contact, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
            }
        }
        if (meta.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                meta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                when (commentCount) {
                    0 -> "No comments yet"
                    1 -> "1 comment"
                    else -> "$commentCount comments"
                },
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Open post",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Glyph(
                    type = GlyphType.BACK,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(180f)
                )
            }
        }
    }
}

@Composable
private fun KindOption(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NewPostDialog(
    defaultKind: String,
    isManagement: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (kind: String, title: String, description: String, contact: String) -> Unit
) {
    var kind by remember { mutableStateOf(defaultKind) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }

    FormDialog(title = "New post", onDismiss = onDismiss) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KindOption(
                    label = "I lost something",
                    selected = kind == "Lost",
                    modifier = Modifier.weight(1f)
                ) { kind = "Lost" }
                KindOption(
                    label = "I found something",
                    selected = kind == "Found",
                    modifier = Modifier.weight(1f)
                ) { kind = "Found" }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 60) title = it },
                label = { Text("What is it?") },
                placeholder = { Text("e.g. Black wallet") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(9.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 300) description = it },
                label = { Text("Where and when? Any details") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(9.dp))
            OutlinedTextField(
                value = contact,
                onValueChange = { if (it.length <= 60) contact = it },
                label = { Text("Contact (optional)") },
                placeholder = { Text("Phone or WhatsApp") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (isManagement) {
                    "Your post will show a Management label."
                } else {
                    "Your name and unit are not shown. Others can reach you through comments."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            PrimaryActionButton(
                text = "Post",
                enabled = title.isNotBlank() && description.isNotBlank()
            ) {
                onSubmit(kind, title, description, contact)
            }
        }
    }
}
