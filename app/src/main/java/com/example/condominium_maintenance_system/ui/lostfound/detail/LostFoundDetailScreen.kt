package com.example.condominium_maintenance_system.ui.lostfound.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.data.model.LostFoundComment
import com.example.condominium_maintenance_system.data.model.LostFoundItem
import com.example.condominium_maintenance_system.data.model.MaintenanceRules
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.PillTone
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.components.ScreenHeader
import com.example.condominium_maintenance_system.ui.components.StatusPill

@Composable
fun LostFoundDetailScreen(
    item: LostFoundItem?,
    profile: UserProfile,
    loading: Boolean,
    onBack: () -> Unit,
    onToggleClaimStatus: (LostFoundItem) -> Unit,
    onDeletePost: (LostFoundItem) -> Unit,
    onAddComment: (LostFoundItem, String) -> Unit,
    onDeleteComment: (LostFoundComment) -> Unit
) {
    val post = item
    var commentDraft by remember(item?.id) { mutableStateOf("") }
    var showDeletePost by remember { mutableStateOf(false) }
    var showResolvePost by remember { mutableStateOf(false) }
    var commentToDelete by remember { mutableStateOf<LostFoundComment?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        ScreenHeader(title = "Post details", onBack = onBack)
        if (loading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }

        if (post == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                if (loading) {
                    LoadingCard("Loading post…")
                } else {
                    EmptyStateCard(
                        title = "Post unavailable",
                        body = "This post may have been removed. Return to Lost & Found to see the latest posts."
                    )
                }
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "post") {
                PostDetailCard(
                    item = post,
                    profile = profile,
                    onToggleClaimStatus = { showResolvePost = true },
                    onDelete = { showDeletePost = true }
                )
            }
            item(key = "comments-title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Comments",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        post.comments.size.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (post.comments.isEmpty()) {
                item(key = "empty-comments") {
                    EmptyStateCard(
                        title = "No comments yet",
                        body = "Leave a comment if you can help or need more information."
                    )
                }
            } else {
                items(post.comments, key = { it.id }) { comment ->
                    CommentCard(
                        comment = comment,
                        mine = comment.authorId == profile.id,
                        canDelete = comment.canDelete(profile),
                        onDelete = { commentToDelete = comment }
                    )
                }
            }
        }

        CommentComposer(
            value = commentDraft,
            onValueChange = { commentDraft = it.take(200) },
            onSend = {
                val text = commentDraft.trim()
                if (text.isNotEmpty()) {
                    onAddComment(post, text)
                    commentDraft = ""
                }
            }
        )
    }

    if (post != null && showResolvePost && post.canToggleClaimStatus(profile)) {
        val changingToClaimed = !post.isResolved()
        val result = when {
            !changingToClaimed -> "unclaimed"
            post.kind == "Found" -> "claimed and returned to its owner"
            else -> "claimed and recovered"
        }
        AlertDialog(
            onDismissRequest = { showResolvePost = false },
            title = {
                Text(if (changingToClaimed) "Mark as claimed?" else "Mark as unclaimed?")
            },
            text = { Text("Confirm that \"${post.title}\" is now $result.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResolvePost = false
                        onToggleClaimStatus(post)
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResolvePost = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (post != null && showDeletePost && post.canDelete(profile)) {
        AlertDialog(
            onDismissRequest = { showDeletePost = false },
            title = { Text("Delete this post?") },
            text = { Text("\"${post.title}\" and all its comments will be removed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeletePost = false
                        onDeletePost(post)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePost = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    commentToDelete?.let { comment ->
        AlertDialog(
            onDismissRequest = { commentToDelete = null },
            title = { Text("Delete this comment?") },
            text = { Text("The comment will be removed for everyone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        commentToDelete = null
                        onDeleteComment(comment)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { commentToDelete = null }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun PostDetailCard(
    item: LostFoundItem,
    profile: UserProfile,
    onToggleClaimStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val mine = item.authorId == profile.id
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Glyph(
                        type = GlyphType.PEOPLE,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        when {
                            mine -> "You"
                            item.authorRole == UserRole.MANAGEMENT -> "Management"
                            else -> "Resident"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        timeAgo(item.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(item.kind, if (item.kind == "Found") PillTone.BLUE else PillTone.GOLD)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                item.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                item.detail,
                style = MaterialTheme.typography.bodyLarge
            )
            if (item.contact.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "Contact",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(item.contact, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (item.authorRole == UserRole.MANAGEMENT) {
                    StatusPill("Management", PillTone.PURPLE)
                }
                StatusPill(
                    item.statusLabel(),
                    if (item.isResolved()) PillTone.GREEN else PillTone.CORAL
                )
                if (mine) {
                    StatusPill("Your post", PillTone.BLUE)
                }
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${item.comments.size} ${if (item.comments.size == 1) "comment" else "comments"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                if (item.canDelete(profile)) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Delete post")
                    }
                }
            }
            if (item.canToggleClaimStatus(profile)) {
                PrimaryActionButton(
                    text = item.claimActionLabel(),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    onToggleClaimStatus()
                }
            }
        }
    }
}

@Composable
private fun CommentCard(
    comment: LostFoundComment,
    mine: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        if (comment.authorRole == UserRole.MANAGEMENT) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (comment.authorRole == UserRole.MANAGEMENT) "M" else "R",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        when {
                            mine -> "You"
                            comment.authorRole == UserRole.MANAGEMENT -> "Management"
                            else -> "Resident"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        timeAgo(comment.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    if (canDelete) {
                        TextButton(onClick = onDelete) {
                            Text(
                                "Delete",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                Text(comment.body, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun CommentComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Write a comment…") },
                minLines = 1,
                maxLines = 4,
                shape = RoundedCornerShape(18.dp),
                supportingText = {
                    Text(
                        "${value.length}/200",
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
            Button(
                onClick = onSend,
                enabled = value.isNotBlank(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Send")
            }
        }
    }
}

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
