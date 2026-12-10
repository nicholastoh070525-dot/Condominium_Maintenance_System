package com.example.condominium_maintenance_system.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.data.model.UserRole
import com.example.condominium_maintenance_system.ui.components.Glyph
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.theme.accentContainer
@Composable
internal fun CondoBottomBar(
    role: UserRole,
    current: AppDestination,
    onNavigate: (AppDestination) -> Unit
) {
    val items = when (role) {
        UserRole.RESIDENT -> listOf(
            NavItem(AppDestination.HOME, "Home") to GlyphType.HOME,
            NavItem(AppDestination.MAINTENANCE, "Requests") to GlyphType.LIST,
            NavItem(AppDestination.BOOKINGS, "Bookings") to GlyphType.CALENDAR,
            NavItem(AppDestination.LOST_FOUND, "Community") to GlyphType.PEOPLE,
            NavItem(AppDestination.ACCESS, "Account") to GlyphType.ACCOUNT
        )

        UserRole.MANAGEMENT -> listOf(
            NavItem(AppDestination.HOME, "Home") to GlyphType.HOME,
            NavItem(AppDestination.MAINTENANCE, "Work") to GlyphType.WORK,
            NavItem(AppDestination.BOOKINGS, "Booking") to GlyphType.CALENDAR,
            NavItem(AppDestination.BILLING, "Bills") to GlyphType.CARD,
            NavItem(AppDestination.ACCESS, "Profile") to GlyphType.ACCOUNT
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items.forEach { (item, glyph) ->
                val selected = current == item.destination
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(15.dp))
                        .clickable { onNavigate(item.destination) }
                        .background(
                            if (selected) accentContainer(MaterialTheme.colorScheme.primary)
                            else Color.Transparent
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Glyph(
                        glyph,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = if (selected) 2.4.dp else 1.8.dp
                    )
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}
