package com.example.condominium_maintenance_system.ui.screens.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.data.model.VisitorHistoryRules
import com.example.condominium_maintenance_system.ui.VisitorRequest
import com.example.condominium_maintenance_system.ui.components.EmptyStateCard
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.LoadingCard
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.components.SlidingSegmentedControl
import com.example.condominium_maintenance_system.ui.screens.common.ScreenHeader

private enum class VisitorParkingTab(val label: String) {
    ACTIVE("Active"),
    HISTORY("History")
}

@Composable
fun VisitorParkingScreen(
    visitors: List<VisitorRequest>,
    loading: Boolean,
    processingId: String?,
    activePass: VisitorRequest?,
    onBack: () -> Unit,
    onAddVisitor: () -> Unit,
    onOpenPass: (VisitorRequest) -> Unit,
    onOpenDetail: (VisitorRequest) -> Unit,
    onClosePass: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(VisitorParkingTab.ACTIVE) }
    val activeVisitors = VisitorHistoryRules.active(visitors)
    val historyVisitors = VisitorHistoryRules.history(visitors)
    val visibleVisitors = if (selectedTab == VisitorParkingTab.ACTIVE) {
        activeVisitors
    } else {
        historyVisitors
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Visitor parking",
            onBack = onBack,
            trailing = GlyphType.CALENDAR
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Visitor parking", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Add a visitor pass or review completed visits.",
                    modifier = Modifier.padding(top = 5.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                SlidingSegmentedControl(
                    labels = VisitorParkingTab.entries.map { it.label },
                    selectedIndex = VisitorParkingTab.entries.indexOf(selectedTab),
                    onSelected = { selectedTab = VisitorParkingTab.entries[it] }
                )
            }
            item {
                PrimaryActionButton(
                    text = "Add visitor",
                    onClick = onAddVisitor
                )
            }
            if (loading && visitors.isEmpty()) {
                item {
                    LoadingCard("Loading visitor requests…")
                }
            } else if (visibleVisitors.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = if (selectedTab == VisitorParkingTab.ACTIVE) {
                            "No active visitor requests"
                        } else {
                            "No visitor history"
                        },
                        body = if (selectedTab == VisitorParkingTab.ACTIVE) {
                            "Add a visitor to create a request for management review."
                        } else {
                            "Completed and rejected visitor requests will appear here."
                        }
                    )
                }
            } else {
                items(
                    visibleVisitors,
                    key = { it.id.ifBlank { "${it.name}-${it.plate}" } }
                ) { visitor ->
                    ResidentVisitorCard(
                        visitor = visitor,
                        processing = processingId == visitor.id,
                        onOpenPass = { onOpenPass(visitor) },
                        onOpenDetail = { onOpenDetail(visitor) }
                    )
                }
            }
        }
    }

    activePass?.let {
        VehiclePassDialog(pass = it, onDismiss = onClosePass)
    }
}

