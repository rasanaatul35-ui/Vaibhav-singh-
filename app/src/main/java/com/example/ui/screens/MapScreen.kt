package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.NightShelter
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FacilityType
import com.example.data.model.SafeFacility
import com.example.ui.components.TacticalMapCanvas
import com.example.ui.components.VerificationBadge
import com.example.ui.components.dialNumber
import com.example.ui.components.openExternalMaps
import com.example.ui.theme.LocalShieldPalette
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MapFilter
import java.util.Locale

@Composable
fun MapScreen(
    uiState: MainUiState,
    isWideScreen: Boolean,
    onSelectFilter: (MapFilter) -> Unit,
    onSelectFacility: (String?) -> Unit,
    onSelectAlert: (String?) -> Unit,
    onRefresh: () -> Unit,
    onRequestLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.navyDeep)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + GPS + Refresh
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Live Map & Shelter Finder",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textWhite
                )
                Text(
                    text = "${uiState.userPrefs.locationLabel} • ${uiState.filteredFacilities.size} safe facilities",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onRequestLocation,
                    modifier = Modifier.testTag("map_gps_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.GpsFixed,
                        contentDescription = "Update GPS location",
                        tint = palette.safeGreenBright
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("map_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh nearby facilities",
                        tint = palette.skyBlueAccent
                    )
                }
            }
        }

        // Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MapFilter.entries) { filter ->
                val selected = uiState.mapFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = palette.navySurface,
                        labelColor = palette.textSlate,
                        selectedContainerColor = palette.safeGreen,
                        selectedLabelColor = palette.navyDeep
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = palette.navyBorder,
                        selectedBorderColor = palette.safeGreen
                    )
                )
            }
        }

        if (isWideScreen) {
            // Canonical Tablet Two-Pane Map + Facility List
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TacticalMapCanvas(
                        userLat = uiState.userPrefs.latitude,
                        userLon = uiState.userPrefs.longitude,
                        facilities = uiState.facilities,
                        alerts = uiState.alerts,
                        mapFilter = uiState.mapFilter,
                        selectedFacilityId = uiState.selectedFacilityId,
                        selectedAlertId = uiState.selectedAlertIdOnMap,
                        onSelectFacility = onSelectFacility,
                        onSelectAlert = onSelectAlert,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                    SelectedMapItemBanner(
                        uiState = uiState,
                        onOpenMaps = { lat, lon, name -> openExternalMaps(context, lat, lon, name) },
                        onDial = { phone -> dialNumber(context, phone) }
                    )
                }

                FacilityListColumn(
                    facilities = uiState.filteredFacilities,
                    selectedFacilityId = uiState.selectedFacilityId,
                    onSelectFacility = onSelectFacility,
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                )
            }
        } else {
            // Mobile Vertical Layout
            TacticalMapCanvas(
                userLat = uiState.userPrefs.latitude,
                userLon = uiState.userPrefs.longitude,
                facilities = uiState.facilities,
                alerts = uiState.alerts,
                mapFilter = uiState.mapFilter,
                selectedFacilityId = uiState.selectedFacilityId,
                selectedAlertId = uiState.selectedAlertIdOnMap,
                onSelectFacility = onSelectFacility,
                onSelectAlert = onSelectAlert,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )

            SelectedMapItemBanner(
                uiState = uiState,
                onOpenMaps = { lat, lon, name -> openExternalMaps(context, lat, lon, name) },
                onDial = { phone -> dialNumber(context, phone) }
            )

            FacilityListColumn(
                facilities = uiState.filteredFacilities,
                selectedFacilityId = uiState.selectedFacilityId,
                onSelectFacility = onSelectFacility,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SelectedMapItemBanner(
    uiState: MainUiState,
    onOpenMaps: (Double, Double, String) -> Unit,
    onDial: (String) -> Unit
) {
    val palette = LocalShieldPalette.current
    val selectedAlert = uiState.alerts.firstOrNull { it.id == uiState.selectedAlertIdOnMap }
    val selectedFacility = uiState.selectedFacility

    if (selectedAlert != null) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = palette.alertContainer),
            border = BorderStroke(1.dp, palette.alertOrange)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VerificationBadge(sourceType = selectedAlert.sourceType)
                Text(
                    text = selectedAlert.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textWhite
                )
                Text(
                    text = selectedAlert.actionTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSlate
                )
            }
        }
    } else if (selectedFacility != null) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = palette.cardSkySurface),
            border = BorderStroke(1.dp, palette.skyBlueAccent.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedFacility.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${selectedFacility.type.label} • ${String.format(Locale.US, "%.1f km", selectedFacility.distanceKm)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.safeGreenBright
                    )
                    Text(
                        text = selectedFacility.address,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!selectedFacility.phone.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onDial(selectedFacility.phone) },
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            border = BorderStroke(1.dp, palette.safeGreenBright),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = "Call facility", tint = palette.safeGreenBright, modifier = Modifier.size(16.dp))
                        }
                    }
                    Button(
                        onClick = { onOpenMaps(selectedFacility.latitude, selectedFacility.longitude, selectedFacility.name) },
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.safeGreen,
                            contentColor = palette.navyDeep
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Go", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FacilityListColumn(
    facilities: List<SafeFacility>,
    selectedFacilityId: String?,
    onSelectFacility: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        if (facilities.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.navySurface),
                    border = BorderStroke(1.dp, palette.navyBorder)
                ) {
                    Text(
                        text = "Showing hazard overlay on the map above. Switch filter to All or Shelters to inspect safe hubs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSlate,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(facilities, key = { it.id }) { facility ->
                val isSelected = facility.id == selectedFacilityId
                val (icon, accent) = when (facility.type) {
                    FacilityType.SHELTER -> Icons.Filled.NightShelter to palette.safeGreenBright
                    FacilityType.SAFE_ZONE -> Icons.Filled.Shield to palette.safeGreen
                    FacilityType.HOSPITAL -> Icons.Filled.LocalHospital to palette.sosRedBright
                    FacilityType.POLICE -> Icons.Filled.LocalPolice to palette.skyBlueAccent
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectFacility(facility.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) palette.cardSkySurface else palette.navySurface
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) accent else palette.navyBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = facility.type.label,
                                tint = accent,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = facility.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${facility.type.label} • ${facility.capacityNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f km away • %s", facility.distanceKm, if (facility.isOpen24x7) "24x7 Open" else "Verify hours"),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        IconButton(
                            onClick = { openExternalMaps(context, facility.latitude, facility.longitude, facility.name) }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Directions,
                                contentDescription = "Navigate to ${facility.name}",
                                tint = palette.skyBlueAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
