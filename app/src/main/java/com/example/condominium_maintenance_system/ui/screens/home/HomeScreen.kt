package com.example.condominium_maintenance_system.ui.screens.home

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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.ui.AppDestination
import com.example.condominium_maintenance_system.ui.CommunityAnnouncement
import com.example.condominium_maintenance_system.ui.UserProfile
import com.example.condominium_maintenance_system.ui.UserRole
import com.example.condominium_maintenance_system.ui.components.Avatar
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.components.StatusPill
import com.example.condominium_maintenance_system.ui.screens.announcements.AnnouncementCard
import com.example.condominium_maintenance_system.ui.screens.common.BrandMark
import com.example.condominium_maintenance_system.ui.theme.BlueBright
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import com.example.condominium_maintenance_system.ui.theme.BluePale
import com.example.condominium_maintenance_system.ui.theme.Coral
import com.example.condominium_maintenance_system.ui.theme.CoralPale
import com.example.condominium_maintenance_system.ui.theme.Gold
import com.example.condominium_maintenance_system.ui.theme.GoldPale
import com.example.condominium_maintenance_system.ui.theme.Purple
import com.example.condominium_maintenance_system.ui.theme.PurplePale
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    role: UserRole,
    profile: UserProfile,
    announcements: List<CommunityAnnouncement>,
    unreadCount: Int,
    loading: Boolean,
    notificationsEnabled: Boolean = true,
    onNavigate: (AppDestination) -> Unit,
    onOpenNotifications: () -> Unit,
    onAnnouncementRead: (CommunityAnnouncement) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navigate: (AppDestination) -> Unit = { destination ->
        scope.launch { drawerState.close() }
        onNavigate(destination)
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
                CommunityHero(
                    profile = profile,
                    announcementCount = announcements.size,
                    unreadCount = unreadCount,
                    onOpenNotifications = onOpenNotifications
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Community board",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Updates shared by CondoTrack management",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "See all",
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { navigate(AppDestination.ANNOUNCEMENTS) }
                            .padding(6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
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
                        onClick = { onAnnouncementRead(announcement) }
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
            item { Spacer(Modifier.height(8.dp)) }
        }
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
            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Glyph(glyph, MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun CommunityHero(
    profile: UserProfile,
    announcementCount: Int,
    unreadCount: Int,
    onOpenNotifications: () -> Unit
) {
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
                        if (profile.role == UserRole.MANAGEMENT) "GOOD DAY, MANAGEMENT" else "WELCOME HOME",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFC8D6FA)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        profile.fullName.substringBefore(' '),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (profile.role == UserRole.MANAGEMENT) {
                            "Keep every resident informed."
                        } else {
                            profile.unitCode ?: "Resident dashboard"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
                Avatar(
                    initials = profile.avatarKey,
                    modifier = Modifier.size(50.dp),
                    background = Color.White.copy(alpha = 0.15f),
                    foreground = Color.White
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                HeroMetric(
                    label = "Community posts",
                    value = announcementCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                HeroMetric(
                    label = "Unread",
                    value = unreadCount.toString(),
                    modifier = Modifier.weight(1f),
                    highlight = unreadCount > 0,
                    onClick = onOpenNotifications
                )
            }
        }
    }
}

@Composable
private fun HeroMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
        shape = RoundedCornerShape(18.dp),
        color = if (highlight) Gold else Color.White.copy(alpha = 0.12f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                color = if (highlight) BlueDeep else Color.White
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) BlueDeep.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.68f)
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
    val modules = moduleItems(role)
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(0.84f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(17.dp)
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
                color = BluePale,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(profile.avatarKey)
                    Spacer(Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            profile.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            profile.unitCode ?: profile.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            modules.forEach { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable { onNavigate(item.destination) },
                    shape = RoundedCornerShape(17.dp),
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(39.dp)
                                .background(item.symbolBackground, RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item.symbol, color = item.symbolColor)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.labelLarge)
                            Text(
                                item.detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (item.destination == AppDestination.NOTIFICATIONS && unreadCount > 0) {
                            StatusPill(unreadCount.toString())
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(AppDestination.SETTINGS) },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Glyph(GlyphType.SETTINGS, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(11.dp))
                    Text("Settings & account", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private data class ModuleItem(
    val title: String,
    val detail: String,
    val symbol: String,
    val symbolColor: Color,
    val symbolBackground: Color,
    val destination: AppDestination
)

private fun moduleItems(role: UserRole): List<ModuleItem> {
    val items = listOf(
        ModuleItem("Notifications", "Your complete activity", "◉", BlueBright, BluePale, AppDestination.NOTIFICATIONS),
        ModuleItem("Users & access", "Profile · visitors · roles", "◎", Purple, PurplePale, AppDestination.ACCESS),
        ModuleItem("Maintenance", "Requests · work · schedule", "✦", Color(0xFFA05D49), CoralPale, AppDestination.MAINTENANCE),
        ModuleItem("Facility booking", "Availability · approvals", "▣", MaterialThemeColor.blue, BluePale, AppDestination.BOOKINGS),
        ModuleItem("Lost & found", "Lost · found · claimed", "⌕", Color(0xFF8B6C32), GoldPale, AppDestination.LOST_FOUND),
        ModuleItem("Announcements", "Community · notices", "◖", BlueDeep, BluePale, AppDestination.ANNOUNCEMENTS),
        ModuleItem("Billing", "Maintenance fee · payments", "▤", Color(0xFF3E5FBF), BluePale, AppDestination.BILLING)
    )
    return items
}

private object MaterialThemeColor {
    val blue = Color(0xFF315CC7)
}
