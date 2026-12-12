package com.example.condominium_maintenance_system.ui.useraccess.home

import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.example.condominium_maintenance_system.data.model.AvatarPresetRules
import com.example.condominium_maintenance_system.data.model.FullNameRules
import com.example.condominium_maintenance_system.data.model.PhoneRules
import com.example.condominium_maintenance_system.data.model.UnitRules
import com.example.condominium_maintenance_system.data.model.UnitSelection
import com.example.condominium_maintenance_system.data.model.ProfileUpdateDraft
import com.example.condominium_maintenance_system.data.model.UserProfile
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.data.model.VisitorDateTimeRules
import com.example.condominium_maintenance_system.data.model.VisitorRequest
import com.example.condominium_maintenance_system.ui.components.Avatar
import com.example.condominium_maintenance_system.ui.components.AvatarPresetOptions
import com.example.condominium_maintenance_system.ui.components.CondoCard
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.InfoBanner
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.MetricCard
import com.example.condominium_maintenance_system.ui.components.PillTone
import com.example.condominium_maintenance_system.ui.components.SectionTitle
import com.example.condominium_maintenance_system.ui.components.StatusPill
import com.example.condominium_maintenance_system.ui.components.avatarPhotoFromStorage
import com.example.condominium_maintenance_system.ui.components.avatarPresetFromStorage
import com.example.condominium_maintenance_system.ui.components.ScreenHeader
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.theme.BluePrimary
import com.example.condominium_maintenance_system.ui.theme.accentContainer
import com.example.condominium_maintenance_system.ui.theme.accentContent
import com.example.condominium_maintenance_system.ui.theme.Coral
import com.example.condominium_maintenance_system.ui.theme.Success
import com.example.condominium_maintenance_system.data.model.Facility
import androidx.compose.ui.unit.dp

private val ApproveGreen = Color(0xFF218B55)
private val RejectRed = Color(0xFFD63F32)

private val avatarAccents = mapOf(
    "AM" to Color(0xFFB9824E),
    "⌂" to BluePrimary,
    "✦" to Color(0xFF8069D6),
    "☀" to Color(0xFFE8B44A),
    "≈" to Color(0xFF278DAE),
    "◇" to Success
)

@Composable
fun AccountScreen(
    role: UserRole,
    profile: UserProfile?,
    profiles: List<UserProfile>,
    loading: Boolean,
    unpaidBillCount: Int = 0,
    pendingActionCount: Int = 0,
    approvedOutcomeCount: Int = 0,
    onBack: () -> Unit,
    onOpenBilling: () -> Unit = {},
    onOpenAnnouncements: () -> Unit = {},
    onOpenFacilityBooking: () -> Unit = {},
    onOpenMaintenance: () -> Unit = {},
    onOpenLostFound: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenUserDirectory: () -> Unit = {},
    onOpenPendingActions: () -> Unit = {},
    onOpenApprovedOutcomes: () -> Unit = {},
    onOpenVisitorForm: () -> Unit,
    onSignOut: () -> Unit
) {
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Profile",
            onBack = onBack,
            trailing = GlyphType.SETTINGS,
            onTrailing = onOpenSettings
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    if (role == UserRole.RESIDENT) "People and access" else "Management profile",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    if (role == UserRole.RESIDENT) {
                        "Manage your profile and the people visiting your unit."
                    } else {
                        "Review users, manage pending actions and inspect completed outcomes."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                ProfileHero(profile = profile)
            }

            if (loading && profile == null) {
                item {
                    LoadingCard("Loading account details…")
                }
            }

            if (role == UserRole.RESIDENT) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileActionCard(
                            title = "Visitor Parking",
                            caption = "Add a visitor and view requests",
                            glyph = GlyphType.CARD,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = onOpenVisitorForm
                        )
                        ProfileActionCard(
                            title = "Billing",
                            caption = if (unpaidBillCount > 0) "Pending payment" else "All bills settled",
                            value = unpaidBillCount.toString(),
                            glyph = GlyphType.CARD,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            valueColor = if (unpaidBillCount > 0) RejectRed else ApproveGreen,
                            onClick = onOpenBilling
                        )
                    }
                }
                item {
                    CondoCard {
                        ProfileMenuRow(
                            title = "Announcement",
                            subtitle = "Notices and condominium updates",
                            glyph = GlyphType.BELL,
                            onClick = onOpenAnnouncements
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                        ProfileMenuRow(
                            title = "Facility Booking",
                            subtitle = "Check availability and reserve",
                            glyph = GlyphType.CALENDAR,
                            onClick = onOpenFacilityBooking
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                        ProfileMenuRow(
                            title = "Maintenance",
                            subtitle = "Report and track maintenance",
                            glyph = GlyphType.WORK,
                            onClick = onOpenMaintenance
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                        ProfileMenuRow(
                            title = "Lost & Found",
                            subtitle = "Browse community reports",
                            glyph = GlyphType.SEARCH,
                            onClick = onOpenLostFound
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
                        ProfileMenuRow(
                            title = "Logout",
                            subtitle = "Sign out of your account",
                            glyph = GlyphType.CLOSE,
                            tint = RejectRed,
                            onClick = { showLogoutConfirmation = true }
                        )
                    }
                }
            } else {
                item {
                    SectionTitle("User directory")
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricCard(
                            "Users",
                            profiles.size.toString(),
                            Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenUserDirectory),
                            highlighted = true
                        )
                        MetricCard(
                            "Pending",
                            pendingActionCount.toString(),
                            Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenPendingActions)
                        )
                        MetricCard(
                            "Approved",
                            approvedOutcomeCount.toString(),
                            Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenApprovedOutcomes)
                        )
                    }
                }
            }

            if (role == UserRole.MANAGEMENT) {
                item {
                    SectionTitle("Account")
                }
                item {
                    CondoCard {
                        ProfileMenuRow(
                            title = "Logout",
                            subtitle = "End this management session",
                            glyph = GlyphType.CLOSE,
                            tint = RejectRed,
                            onClick = { showLogoutConfirmation = true }
                        )
                    }
                }
            }
        }
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            title = { Text("Log out of CondoTrack?") },
            text = {
                Text(
                    if (role == UserRole.MANAGEMENT) {
                        "You will need to sign in again to access the management account."
                    } else {
                        "You will need to sign in again to access your resident account."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmation = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RejectRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Yes, log out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmation = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

}

@Composable
private fun ProfileUnitSelector(
    label: String,
    value: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            )
        ) {
            Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(value, style = MaterialTheme.typography.labelLarge)
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun ProfileActionCard(
    title: String,
    caption: String,
    glyph: GlyphType,
    modifier: Modifier = Modifier,
    value: String? = null,
    valueColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    CondoCard(modifier = modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Glyph(glyph, MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.weight(1f))
            Text("›", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(13.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(3.dp))
        Text(
            caption,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        value?.let {
            Spacer(Modifier.height(7.dp))
            Text(
                it,
                style = MaterialTheme.typography.headlineMedium,
                color = valueColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    subtitle: String,
    glyph: GlyphType,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(tint.copy(alpha = 0.11f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Glyph(glyph, tint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text("›", style = MaterialTheme.typography.titleLarge, color = tint)
    }
}

@Composable
private fun ProfileHero(profile: UserProfile?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.linearGradient(listOf(BlueDeep, MaterialTheme.colorScheme.primary)),
                    RoundedCornerShape(26.dp)
                )
                .padding(17.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            ProfileAvatar(profile = profile, size = 72.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    profile?.fullName ?: "Loading profile…",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    listOfNotNull(
                        profile?.unitCode,
                        profile?.phone,
                        profile?.email
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD6E1F9),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(7.dp))
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
                    Text(
                        "${profile?.role?.displayName ?: "User"} · Active",
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
internal fun ResidentVisitorCard(
    visitor: VisitorRequest,
    processing: Boolean,
    onOpenPass: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val approved = visitor.status.equals("APPROVED", true)
    val complete = visitor.status.equals("COMPLETE", true)
    val tappable = (approved || complete) && !processing
    CondoCard(
        modifier = Modifier.clickable(
            enabled = tappable,
            onClick = { if (approved) onOpenPass() else onOpenDetail() }
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(43.dp)
                    .background(accentContainer(BluePrimary), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Glyph(GlyphType.CARD, MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${visitor.name} · ${visitor.plate}",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${visitor.vehicleColor} · ${displayVisitTime(visitor.visitTime)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                when {
                    approved -> Text(
                        "Tap to open vehicle pass",
                        style = MaterialTheme.typography.labelSmall,
                        color = ApproveGreen
                    )
                    complete -> Text(
                        "Tap to view details",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            VisitorStatusPill(visitor.status)
        }
    }
}

@Composable
private fun PendingVisitorCard(
    visitor: VisitorRequest,
    processing: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    CondoCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(visitor.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${visitor.unitCode.ifBlank { "Unit" }} · ${visitor.residentName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "${visitor.vehicleColor} · ${visitor.plate}",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    displayVisitTime(visitor.visitTime),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (processing) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DecisionIconButton(
                        background = accentContainer(ApproveGreen),
                        foreground = accentContent(ApproveGreen),
                        glyph = GlyphType.CHECK,
                        label = "Approve visitor",
                        onClick = onApprove
                    )
                    DecisionIconButton(
                        background = accentContainer(RejectRed),
                        foreground = accentContent(RejectRed),
                        glyph = GlyphType.CLOSE,
                        label = "Reject visitor",
                        onClick = onReject
                    )
                }
            }
        }
    }
}

@Composable
private fun DecisionIconButton(
    background: Color,
    foreground: Color,
    glyph: GlyphType,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(44.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = background
    ) {
        Box(contentAlignment = Alignment.Center) {
            Glyph(glyph, foreground, modifier = Modifier.size(21.dp), strokeWidth = 2.5.dp)
        }
    }
}

@Composable
private fun ManagementVisitorRow(visitor: VisitorRequest) {
    CondoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${visitor.name} · ${visitor.plate}",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    "${visitor.unitCode} · ${displayVisitTime(visitor.visitTime)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            VisitorStatusPill(visitor.status)
        }
    }
}

@Composable
private fun DirectoryUserCard(user: UserProfile) {
    CondoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar(profile = user, size = 44.dp)
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.fullName, style = MaterialTheme.typography.labelLarge)
                Text(
                    listOfNotNull(user.role.displayName, user.unitCode, user.email).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill("Active", PillTone.GREEN)
        }
    }
}

@Composable
internal fun VisitorStatusPill(status: String) {
    val normalized = status.uppercase()
    when (normalized) {
        "APPROVED" -> StatusPill("Approved", PillTone.GREEN)
        "REJECTED" -> StatusPill("Rejected", PillTone.CORAL)
        "COMPLETE" -> StatusPill("Complete", PillTone.BLUE)
        else -> StatusPill("Pending", PillTone.GOLD)
    }
}

@Composable
fun EditProfileScreen(
    profile: UserProfile,
    saving: Boolean,
    onBack: () -> Unit,
    onUploadAvatar: (Uri, ContentResolver) -> Unit,
    onSave: (ProfileUpdateDraft) -> Unit
) {
    val context = LocalContext.current
    var name by remember(profile) { mutableStateOf(profile.fullName) }
    var phone by remember(profile) {
        mutableStateOf(PhoneRules.inputDigits(profile.phone))
    }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var avatarKey by remember(profile) { mutableStateOf(profile.avatarKey) }
    var avatarUrl by remember(profile) { mutableStateOf(profile.avatarUrl) }
    val existingUnit = remember(profile.unitCode) { UnitRules.parse(profile.unitCode) }
    var block by remember(profile.unitCode) { mutableStateOf(existingUnit?.block ?: "A") }
    var floor by remember(profile.unitCode) { mutableStateOf(existingUnit?.floor ?: 11) }
    var room by remember(profile.unitCode) { mutableStateOf(existingUnit?.room ?: 1) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var unitError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onUploadAvatar(uri, context.contentResolver)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Edit Profile",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Profile details", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(5.dp))
                Text(
                    if (profile.role == UserRole.RESIDENT) {
                        "Update your contact information, avatar and residential unit."
                    } else {
                        "Update your management contact information and avatar."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                CondoCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ProfileAvatar(
                        profile = profile.copy(avatarKey = avatarKey, avatarUrl = avatarUrl),
                        size = 68.dp
                    )
                    Spacer(Modifier.height(9.dp))
                    Text("Profile avatar", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "Choose a preset or upload a photo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    TextButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Text("Upload photo")
                    }
                }
                }
            }
            item {
                CondoCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Choose an avatar", style = MaterialTheme.typography.labelLarge)
                        AvatarPresetOptions.chunked(3).forEach { presetRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                presetRow.forEach { preset ->
                                    val selected = AvatarPresetRules.keyFromStorage(avatarUrl) ==
                                        preset.key
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clickable {
                                                avatarUrl = AvatarPresetRules.storageValue(preset.key)
                                            },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(
                                            alpha = 0.24f
                                        ),
                                        border = if (selected) {
                                            androidx.compose.foundation.BorderStroke(
                                                2.dp,
                                                MaterialTheme.colorScheme.primary
                                            )
                                        } else null
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = androidx.compose.ui.res.painterResource(
                                                    preset.resourceId
                                                ),
                                                contentDescription = "${preset.label} avatar",
                                                contentScale = ContentScale.Crop,
                                                alignment = Alignment.Center,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                                repeat(3 - presetRow.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        TextButton(
                            onClick = { avatarUrl = null },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Use name initials")
                        }
                    }
                }
            }
            item {
                CondoCard {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = FullNameRules.updateTypedInput(name, it)
                        formError = null
                    },
                    label = { Text("Full name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        autoCorrectEnabled = false
                    ),
                    trailingIcon = if (name.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = {
                                    name = ""
                                    formError = null
                                },
                                modifier = Modifier.semantics {
                                    contentDescription = "Clear full name"
                                }
                            ) {
                                Glyph(
                                    type = GlyphType.CLOSE,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = PhoneRules.inputDigits(it)
                        phoneError = null
                        formError = null
                    },
                    label = { Text("Phone number") },
                    prefix = { Text("+60 ") },
                    isError = phoneError != null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                phoneError?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        if (profile.role == UserRole.MANAGEMENT) email = it
                        formError = null
                    },
                    label = { Text("Email address") },
                    singleLine = true,
                    readOnly = profile.role == UserRole.RESIDENT,
                    enabled = profile.role == UserRole.MANAGEMENT,
                    trailingIcon = if (
                        profile.role == UserRole.MANAGEMENT && email.isNotEmpty()
                    ) {
                        {
                            IconButton(
                                onClick = {
                                    email = ""
                                    formError = null
                                },
                                modifier = Modifier.semantics {
                                    contentDescription = "Clear email address"
                                }
                            ) {
                                Glyph(
                                    type = GlyphType.CLOSE,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                if (profile.role == UserRole.RESIDENT) {
                    Spacer(Modifier.height(14.dp))
                    Column {
                        Text("Residential unit", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(7.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProfileUnitSelector(
                                label = "Block",
                                value = block,
                                options = UnitRules.blocks,
                                modifier = Modifier.weight(1f)
                            ) {
                                block = it
                                unitError = null
                            }
                            ProfileUnitSelector(
                                label = "Floor",
                                value = floor.toString(),
                                options = UnitRules.residentialFloors.map(Int::toString),
                                modifier = Modifier.weight(1f)
                            ) {
                                floor = it.toInt()
                                unitError = null
                            }
                            ProfileUnitSelector(
                                label = "Room",
                                value = room.toString().padStart(2, '0'),
                                options = UnitRules.roomNumbers.map { it.toString().padStart(2, '0') },
                                modifier = Modifier.weight(1f)
                            ) {
                                room = it.toInt()
                                unitError = null
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${UnitRules.code(block, floor, room)} · Skyline Residences",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        unitError?.let {
                            Text(
                                it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                }
            }
            formError?.let { message ->
                item {
                    Text(
                        message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            item {
                Button(
                    onClick = {
                        val validation = when {
                            name.isBlank() -> "Enter your full name."
                            phone.isBlank() -> "Enter your phone number."
                            PhoneRules.validationMessage(phone) != null -> PhoneRules.validationMessage(phone)
                            email.isBlank() -> "Enter your email address."
                            profile.role == UserRole.RESIDENT ->
                                UnitRules.validationMessage(block, floor, room)
                            else -> null
                        }
                        phoneError = PhoneRules.validationMessage(phone)
                        unitError = if (profile.role == UserRole.RESIDENT) {
                            UnitRules.validationMessage(block, floor, room)
                        } else {
                            null
                        }
                        formError = validation
                        if (validation == null && !saving) {
                        onSave(
                            ProfileUpdateDraft(
                                fullName = name,
                                phone = phone,
                                email = email,
                                avatarKey = avatarKey,
                                avatarUrl = avatarUrl,
                                block = block.takeIf { profile.role == UserRole.RESIDENT },
                                floor = floor.takeIf { profile.role == UserRole.RESIDENT },
                                room = room.takeIf { profile.role == UserRole.RESIDENT }
                            )
                        )
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Save changes")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(profile: UserProfile?, size: Dp) {
    val accent = avatarAccents[profile?.avatarKey] ?: Color(0xFFB9824E)
    val background = accentContainer(accent)
    val foreground = accentContent(accent)
    val preset = avatarPresetFromStorage(profile?.avatarUrl)
    val photoUrl = avatarPhotoFromStorage(profile?.avatarUrl)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .border(
                2.dp,
                MaterialTheme.colorScheme.surface,
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            preset != null -> Image(
                painter = androidx.compose.ui.res.painterResource(preset.resourceId),
                contentDescription = preset.label,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            !photoUrl.isNullOrBlank() -> AsyncImage(
                model = photoUrl,
                contentDescription = "Profile avatar",
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            else -> Text(
                profile?.avatarKey ?: "CT",
                color = foreground,
                style = if (size >= 60.dp) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.labelLarge
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun VisitorDecisionDialog(
    visitor: VisitorRequest,
    status: String,
    processing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val approve = status == "APPROVED"
    val accentBase = if (approve) ApproveGreen else RejectRed
    val accent = accentContent(accentBase)
    val pale = accentContainer(accentBase)

    Dialog(
        onDismissRequest = { if (!processing) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 20.dp
        ) {
            Column {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                ) {
                    Text(
                        "Visitor Approval",
                        modifier = Modifier.padding(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                }
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(pale, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Glyph(
                            if (approve) GlyphType.CHECK else GlyphType.CLOSE,
                            accent,
                            modifier = Modifier.size(36.dp),
                            strokeWidth = 3.dp
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        if (approve) "Approve this visitor pass?" else "Reject this visitor request?",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "Verify the visitor information before confirming this action.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        DetailRow("Type", "Visitor request")
                        DetailRow("Visitor", visitor.name)
                        DetailRow("Requested by", "${visitor.residentName} · ${visitor.unitCode}")
                        DetailRow("Vehicle", "${visitor.vehicleColor} · ${visitor.plate}")
                        DetailRow("Visit time", displayVisitTime(visitor.visitTime))
                    }
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onConfirm,
                        enabled = !processing,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (processing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(if (approve) "Yes, approve" else "Yes, reject")
                        }
                    }
                    TextButton(onClick = onDismiss, enabled = !processing, modifier = Modifier.fillMaxWidth()) {
                        Text("No, go back")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Composable
internal fun VehiclePassDialog(pass: VisitorRequest, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .background(accentContainer(ApproveGreen), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Glyph(
                        GlyphType.CHECK,
                        accentContent(ApproveGreen),
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 3.dp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Vehicle pass", style = MaterialTheme.typography.headlineMedium)
                Text(
                    pass.passReference ?: "CONDOTRACK",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailRow("Visitor", pass.name)
                DetailRow("Unit", pass.unitCode)
                DetailRow("Vehicle color", pass.vehicleColor)
                DetailRow("Number plate", pass.plate)
                DetailRow("Visit time", displayVisitTime(pass.visitTime))
                DetailRow("Approved at", displayVisitTime(pass.approvedAt.orEmpty()))
                DetailRow("Status", if (pass.status == "COMPLETE") "Complete" else "Approved")
                InfoBanner(
                    title = "Show this pass at the guardhouse",
                    body = "Opening the approved pass has completed this visit record.",
                    glyph = GlyphType.CHECK,
                    badge = "Complete"
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Close pass")
            }
        },
        shape = RoundedCornerShape(26.dp)
    )
}

internal fun displayVisitTime(value: String): String =
    VisitorDateTimeRules.formatStoredTimestamp(value)
