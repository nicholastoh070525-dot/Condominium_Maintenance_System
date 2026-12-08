package com.example.condominium_maintenance_system.ui.screens.community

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
import com.example.condominium_maintenance_system.ui.components.*
import com.example.condominium_maintenance_system.ui.theme.*
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.data.model.LostFoundItem
import com.example.condominium_maintenance_system.data.model.LostFoundComment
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
    onMarkResolved: (LostFoundItem) -> Unit,
    onDeletePost: (LostFoundItem) -> Unit,
    onAddComment: (LostFoundItem, String) -> Unit,
    onDeleteComment: (LostFoundComment) -> Unit
) {
    val role = currentProfile.role
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(BoardFilter.ALL) }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var showNewPost by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<LostFoundItem?>(null) }
    var itemToResolve by remember { mutableStateOf<LostFoundItem?>(null) }
    var commentToDelete by remember { mutableStateOf<LostFoundComment?>(null) }

    val visibleItems = items.filter {
        it.fitsFilter(filter, currentProfile.id) && it.fitsSearch(search)
    }

    val listState = rememberLazyListState()

    LaunchedEffect(expandedId) {
        val id = expandedId ?: return@LaunchedEffect
        val index = visibleItems.indexOfFirst { it.id == id }
        if (index >= 0) listState.animateScrollToItem(4 + index)
    }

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
                    expanded = expandedId == item.id,
                    onToggleComments = {
                        expandedId = if (expandedId == item.id) null else item.id
                    },
                    onMarkResolved = { itemToResolve = item },
                    onDelete = { itemToDelete = item },
                    onAddComment = { text -> onAddComment(item, text) },
                    onDeleteComment = { commentToDelete = it }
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

    itemToResolve?.let { target ->
        val returned = target.kind == "Found"
        AlertDialog(
            onDismissRequest = { itemToResolve = null },
            title = { Text(if (returned) "Mark as returned?" else "Mark as claimed?") },
            text = {
                Text(
                    if (returned) {
                        "Confirm that \"${target.title}\" has been returned to its owner. This cannot be undone."
                    } else {
                        "Confirm that you have got \"${target.title}\" back. This cannot be undone."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onMarkResolved(target)
                        itemToResolve = null
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToResolve = null }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    itemToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Delete this post?") },
            text = { Text("\"${target.title}\" and its comments will be removed for everyone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePost(target)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) { Text("Keep post") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    commentToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { commentToDelete = null },
            title = { Text("Delete this comment?") },
            text = { Text("The comment will be removed for everyone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteComment(target)
                        commentToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { commentToDelete = null }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(24.dp)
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
    expanded: Boolean,
    onToggleComments: () -> Unit,
    onMarkResolved: () -> Unit,
    onDelete: () -> Unit,
    onAddComment: (String) -> Unit,
    onDeleteComment: (LostFoundComment) -> Unit
) {
    val resolved = item.isResolved()
    val mine = item.authorId == profile.id
    val commentCount = item.comments.size
    val meta = listOfNotNull(
        timeAgo(item.createdAt).takeIf { it.isNotBlank() },
        "Your post".takeIf { mine }
    ).joinToString(" · ")

    CondoCard(modifier = Modifier.alpha(if (resolved) 0.7f else 1f)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(item.kind, if (item.kind == "Found") PillTone.BLUE else PillTone.GOLD)
            if (item.authorRole == UserRole.MANAGEMENT) {
                StatusPill("Management", PillTone.PURPLE)
            }
            if (resolved) {
                StatusPill(item.status, PillTone.GREEN)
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
            TextButton(onClick = onToggleComments) {
                Text(
                    when {
                        expanded -> "Hide comments"
                        commentCount == 0 -> "Add a comment"
                        commentCount == 1 -> "1 comment"
                        else -> "$commentCount comments"
                    }
                )
            }
            Spacer(Modifier.weight(1f))
            if (item.canDelete(profile)) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            }
        }
        if (item.canMarkResolved(profile)) {
            PrimaryActionButton(
                text = if (item.kind == "Found") "Mark as returned" else "Mark as claimed",
                modifier = Modifier.padding(top = 2.dp)
            ) { onMarkResolved() }
        }
        if (expanded) {
            Spacer(Modifier.height(12.dp))
            CommentsSection(
                item = item,
                profile = profile,
                mine = mine,
                onAddComment = onAddComment,
                onDeleteComment = onDeleteComment
            )
        }
    }
}

@Composable
private fun CommentsSection(
    item: LostFoundItem,
    profile: UserProfile,
    mine: Boolean,
    onAddComment: (String) -> Unit,
    onDeleteComment: (LostFoundComment) -> Unit
) {
    var draft by remember(item.id) { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (item.comments.isEmpty()) {
            Text(
                "No comments yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item.comments.forEach { comment ->
            CommentRow(
                comment = comment,
                mine = comment.authorId == profile.id,
                canDelete = comment.canDelete(profile),
                onDelete = { onDeleteComment(comment) }
            )
        }
        if (!mine) {
            Text(
                "Want to get in touch? Leave a comment with your contact.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 200) draft = it },
                placeholder = { Text("Write a comment…") },
                maxLines = 3,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            )
            Button(
                onClick = {
                    val text = draft.trim()
                    draft = ""
                    onAddComment(text)
                },
                enabled = draft.isNotBlank(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Send")
            }
        }
    }
}

@Composable
private fun CommentRow(
    comment: LostFoundComment,
    mine: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (mine) 0.5f else 0.25f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (comment.authorRole == UserRole.MANAGEMENT) {
                    StatusPill("Management", PillTone.PURPLE)
                } else {
                    Text(
                        if (mine) "You" else "Resident",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    timeAgo(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                if (canDelete) {
                    Text(
                        "Delete",
                        modifier = Modifier
                            .clickable(onClick = onDelete)
                            .padding(4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(comment.body, style = MaterialTheme.typography.bodyMedium)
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
