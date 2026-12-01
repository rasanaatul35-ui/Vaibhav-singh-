package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AlertSeverity
import com.example.data.model.AlertSourceType
import com.example.data.model.DisasterAlert
import com.example.data.model.DisasterType
import com.example.ui.components.SeverityPill
import com.example.ui.components.VerificationBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalShieldPalette
import com.example.ui.viewmodel.AlertFilter
import com.example.ui.viewmodel.MainUiState
import java.util.Locale

@Composable
fun AlertsScreen(
    uiState: MainUiState,
    onSelectFilter: (AlertFilter) -> Unit,
    onRefresh: () -> Unit,
    onSubmitCommunityReport: (String, String, DisasterType, AlertSeverity, String) -> Unit,
    onLocateAlertOnMap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    var showReportDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.navyDeep,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showReportDialog = true },
                containerColor = palette.alertOrange,
                contentColor = palette.navyDeep,
                modifier = Modifier.testTag("report_incident_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.AddAlert, contentDescription = "Report local incident")
                    Text("Report Incident", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Live Disaster Alerts",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textWhite
                        )
                        Text(
                            text = "Official feeds vs unverified community reports",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("alerts_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh alerts",
                            tint = palette.skyBlueAccent
                        )
                    }
                }
            }

            // Verification Source Legend Banner
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.cardSkySurface),
                    border = BorderStroke(1.dp, palette.cardSkyBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = palette.safeGreenBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Verified Official Alerts",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.safeGreenBright
                            )
                            Text(
                                text = "• USGS & WMO Weather Telemetry",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSlate
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReportProblem,
                                contentDescription = null,
                                tint = palette.alertOrangeBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Community Reports",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.alertOrangeBright
                            )
                            Text(
                                text = "• Unverified local user submissions",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSlate
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AlertFilter.entries) { filter ->
                        val selected = uiState.alertFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = palette.navySurface,
                                labelColor = palette.textSlate,
                                selectedContainerColor = palette.skyBlueAccent,
                                selectedLabelColor = palette.navyDeep
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = palette.navyBorder,
                                selectedBorderColor = palette.skyBlueAccent
                            )
                        )
                    }
                }
            }

            if (uiState.filteredAlerts.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.navySurface),
                        border = BorderStroke(1.dp, palette.navyBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No matching alerts found",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textWhite
                            )
                            Text(
                                text = "Try switching filters, refreshing when online, or tap 'Report Incident' to log a local road flood, landslide, or hazard.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted
                            )
                        }
                    }
                }
            } else {
                items(uiState.filteredAlerts, key = { it.id }) { alert ->
                    AlertDetailCard(
                        alert = alert,
                        onLocateOnMap = { onLocateAlertOnMap(alert.id) }
                    )
                }
            }
        }
    }

    if (showReportDialog) {
        ReportIncidentDialog(
            defaultLocation = uiState.userPrefs.locationLabel,
            onDismiss = { showReportDialog = false },
            onSubmit = { title, desc, type, severity, loc ->
                onSubmitCommunityReport(title, desc, type, severity, loc)
                showReportDialog = false
            }
        )
    }
}

@Composable
private fun AlertDetailCard(
    alert: DisasterAlert,
    onLocateOnMap: () -> Unit
) {
    val palette = LocalShieldPalette.current
    val isOfficial = alert.sourceType == AlertSourceType.VERIFIED_OFFICIAL
    val borderColor = if (isOfficial) palette.safeGreen.copy(alpha = 0.55f) else palette.alertOrange.copy(alpha = 0.7f)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.navySurface),
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                VerificationBadge(sourceType = alert.sourceType)
                SeverityPill(severity = alert.severity)
            }

            Text(
                text = alert.title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textWhite
            )

            Text(
                text = alert.description,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSlate
            )

            Surface(
                color = palette.navyDeep,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, palette.navyBorder)
            ) {
                Text(
                    text = "Action Tip: ${alert.actionTip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.skyBlueSoft,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = palette.alertOrangeBright,
                            modifier = Modifier.size(14.dp)
                        )
                        val distText = alert.distanceKm?.let {
                            if (it < 1.0) " • Nearby" else " • ${it.toInt()} km away"
                        } ?: ""
                        Text(
                            text = "${alert.locationName}$distText",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSlate
                        )
                    }
                    Text(
                        text = "${alert.sourceAgency} • ${formatRelativeTime(alert.timestampMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted
                    )
                }

                OutlinedButton(
                    onClick = onLocateOnMap,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.skyBlueAccent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.skyBlueSoft)
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Map", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ReportIncidentDialog(
    defaultLocation: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, DisasterType, AlertSeverity, String) -> Unit
) {
    val palette = LocalShieldPalette.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var locationName by remember { mutableStateOf(defaultLocation) }
    var selectedType by remember { mutableStateOf(DisasterType.FLOOD) }
    var selectedSeverity by remember { mutableStateOf(AlertSeverity.MODERATE) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.navySurface,
            border = BorderStroke(1.5.dp, palette.alertOrange)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Report Local Incident",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textWhite
                )
                Text(
                    text = "Community reports are tagged UNVERIFIED so other users can distinguish them from official agency warnings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.alertOrangeBright
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Incident Headline (e.g., Road Waterlogged)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.alertOrange,
                        unfocusedBorderColor = palette.navyBorder,
                        focusedTextColor = palette.textWhite,
                        unfocusedTextColor = palette.textWhite
                    )
                )

                OutlinedTextField(
                    value = locationName,
                    onValueChange = { locationName = it },
                    label = { Text("Area / Landmark") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.alertOrange,
                        unfocusedBorderColor = palette.navyBorder,
                        focusedTextColor = palette.textWhite,
                        unfocusedTextColor = palette.textWhite
                    )
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Details (water level, blockage, injuries)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.alertOrange,
                        unfocusedBorderColor = palette.navyBorder,
                        focusedTextColor = palette.textWhite,
                        unfocusedTextColor = palette.textWhite
                    )
                )

                Text(
                    text = "Hazard Type",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSlate
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DisasterType.entries) { type ->
                        val sel = selectedType == type
                        FilterChip(
                            selected = sel,
                            onClick = { selectedType = type },
                            label = { Text(type.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.alertOrange,
                                selectedLabelColor = palette.navyDeep
                            )
                        )
                    }
                }

                Text(
                    text = "Severity",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSlate
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(AlertSeverity.ADVISORY, AlertSeverity.MODERATE, AlertSeverity.HIGH).forEach { sev ->
                        val sel = selectedSeverity == sev
                        FilterChip(
                            selected = sel,
                            onClick = { selectedSeverity = sev },
                            label = { Text(sev.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.sosRed,
                                selectedLabelColor = palette.textWhite
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = palette.textSlate)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSubmit(
                                title.ifBlank { "${selectedType.label} Hazard Reported" },
                                description.ifBlank { "Reported locally via Disaster Shield community feed." },
                                selectedType,
                                selectedSeverity,
                                locationName
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.alertOrange,
                            contentColor = palette.navyDeep
                        )
                    ) {
                        Text("Publish Report", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
