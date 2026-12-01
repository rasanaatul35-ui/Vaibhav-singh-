package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightShelter
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DisasterAlert
import com.example.data.model.WeatherInfo
import com.example.ui.components.ConnectivityStatusPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityPill
import com.example.ui.components.SosEmergencyHeroButton
import com.example.ui.components.VerificationBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalShieldPalette
import com.example.ui.viewmodel.MainUiState
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: MainUiState,
    isWideScreen: Boolean,
    onOpenSos: () -> Unit,
    onToggleOffline: () -> Unit,
    onRefresh: () -> Unit,
    onRequestLocation: () -> Unit,
    onNavigateAlerts: () -> Unit,
    onNavigateMapShelters: () -> Unit,
    onNavigateLiveMap: () -> Unit,
    onNavigateSafetyGuides: () -> Unit,
    onNavigateFirstAid: () -> Unit,
    onNavigateEmergencyContacts: () -> Unit,
    onNavigateFamilySafety: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.navyDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome Hero Header
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = palette.navySurface),
                border = BorderStroke(1.dp, palette.cardSkyBorder)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_shield_hero),
                        contentDescription = "Disaster Shield command banner",
                        contentScale = ContentScale.Crop,
                        alpha = 0.36f,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(24.dp))
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        palette.navyDeep.copy(alpha = 0.5f),
                                        palette.navySurface.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Disaster Shield emblem",
                                    tint = palette.alertOrange,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "DISASTER SHIELD",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.skyBlueSoft
                                )
                            }
                            ConnectivityStatusPill(
                                isOfflineMode = uiState.userPrefs.offlineModeEnabled,
                                isNetworkConnected = uiState.isNetworkConnected,
                                onToggleOffline = onToggleOffline
                            )
                        }

                        Text(
                            text = stringResource(R.string.welcome_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textWhite
                        )
                        Text(
                            text = stringResource(R.string.tagline),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.alertOrangeBright
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onRequestLocation)
                                    .testTag("home_location_chip"),
                                color = palette.navyDeep.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.navyBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.GpsFixed,
                                        contentDescription = "Location status",
                                        tint = if (uiState.userPrefs.hasLiveGps) palette.safeGreenBright else palette.skyBlueAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (uiState.userPrefs.hasLiveGps) {
                                            uiState.userPrefs.locationLabel
                                        } else {
                                            "${uiState.userPrefs.locationLabel} • Tap for GPS"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.cardSkySurface)
                                    .testTag("home_refresh_button")
                            ) {
                                if (uiState.isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = palette.skyBlueAccent
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Refresh live telemetry",
                                        tint = palette.skyBlueSoft
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Large Bright Red SOS Emergency Button
        item {
            SosEmergencyHeroButton(onClick = onOpenSos)
        }

        // 3. Current Weather & Severe Warnings Card
        item {
            WeatherSummaryCard(
                weather = uiState.weather,
                isEffectiveOffline = uiState.isEffectiveOffline,
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh
            )
        }

        // 4. Quick Action Grid
        item {
            SectionHeader(
                title = "Emergency Command Tools",
                subtitle = "Instant access — core guides & contacts work 100% offline"
            )
        }

        item {
            val quickItems = listOf(
                QuickTileData(
                    title = "Disaster Safety Guide",
                    subtitle = "Earthquake, Flood, Cyclone",
                    icon = Icons.Filled.MenuBook,
                    accentColor = palette.safeGreenBright,
                    tag = "tile_safety_guide",
                    onClick = onNavigateSafetyGuides
                ),
                QuickTileData(
                    title = "Find Nearby Shelters",
                    subtitle = "${uiState.facilities.size} safe hubs mapped",
                    icon = Icons.Filled.NightShelter,
                    accentColor = palette.safeGreen,
                    tag = "tile_find_shelters",
                    onClick = onNavigateMapShelters
                ),
                QuickTileData(
                    title = "Emergency Contacts",
                    subtitle = "112, Ambulance, NDMA",
                    icon = Icons.Filled.Call,
                    accentColor = palette.sosRedBright,
                    tag = "tile_emergency_contacts",
                    onClick = onNavigateEmergencyContacts
                ),
                QuickTileData(
                    title = "Live Disaster Map",
                    subtitle = "Hospitals & hazard zones",
                    icon = Icons.Filled.Map,
                    accentColor = palette.skyBlueAccent,
                    tag = "tile_live_map",
                    onClick = onNavigateLiveMap
                ),
                QuickTileData(
                    title = "First Aid Guide",
                    subtitle = "CPR, bleeding, burns",
                    icon = Icons.Filled.LocalHospital,
                    accentColor = palette.safeGreenBright,
                    tag = "tile_first_aid",
                    onClick = onNavigateFirstAid
                ),
                QuickTileData(
                    title = "Family Safety",
                    subtitle = "Share status & contacts",
                    icon = Icons.Filled.FamilyRestroom,
                    accentColor = palette.alertOrangeBright,
                    tag = "tile_family_safety",
                    onClick = onNavigateFamilySafety
                )
            )
            val cols = if (isWideScreen) 3 else 2
            val rows = quickItems.chunked(cols)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { tile ->
                            QuickActionTile(
                                data = tile,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size < cols) {
                            repeat(cols - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 5. Latest Live Alerts Preview
        item {
            SectionHeader(
                title = "Active Alerts & Warnings",
                subtitle = "${uiState.officialAlertCount} Official • ${uiState.communityReportCount} Community",
                actionText = "View All",
                onActionClick = onNavigateAlerts
            )
        }

        if (uiState.alerts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.cardSkySurface),
                    border = BorderStroke(1.dp, palette.cardSkyBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No Active Alerts Cached",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textWhite
                        )
                        Text(
                            text = "Connect to the internet to pull live USGS seismic feeds and severe weather warnings, or report a local incident in Alerts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSlate,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(uiState.alerts.take(3), key = { it.id }) { alert ->
                CompactAlertPreviewCard(
                    alert = alert,
                    onClick = onNavigateAlerts
                )
            }
        }

        // 6. Closing Motto Footer
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = palette.navySurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, palette.navyBorder)
            ) {
                Text(
                    text = stringResource(R.string.closing_motto),
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = palette.skyBlueSoft,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun WeatherSummaryCard(
    weather: WeatherInfo?,
    isEffectiveOffline: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    val palette = LocalShieldPalette.current
    val hasWarning = weather?.severeWarningTitle != null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_weather_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardSkySurface),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (hasWarning) palette.alertOrange else palette.cardSkyBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CURRENT WEATHER & WARNINGS",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.skyBlueSoft
                    )
                    Text(
                        text = weather?.locationLabel ?: "Weather Telemetry",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (weather != null) {
                    Text(
                        text = if (isEffectiveOffline) "Cached ${formatRelativeTime(weather.updatedAtMs)}" else "Live ${formatRelativeTime(weather.updatedAtMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isEffectiveOffline) palette.alertOrangeBright else palette.safeGreenBright
                    )
                }
            }

            if (weather == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isRefreshing) "Fetching Open-Meteo weather telemetry..." else "Weather cache empty while offline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSlate,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isEffectiveOffline) {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Retry weather", tint = palette.skyBlueAccent)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                weather.weatherCode >= 80 -> Icons.Filled.Thunderstorm
                                weather.weatherCode >= 51 -> Icons.Filled.WaterDrop
                                else -> Icons.Filled.WbSunny
                            },
                            contentDescription = weather.conditionLabel,
                            tint = if (hasWarning) palette.alertOrangeBright else palette.skyBlueAccent,
                            modifier = Modifier.size(38.dp)
                        )
                        Column {
                            Text(
                                text = "${weather.temperatureC.toInt()}°C",
                                style = MaterialTheme.typography.displaySmall,
                                color = palette.textWhite
                            )
                            Text(
                                text = "${weather.conditionLabel} • Feels ${weather.apparentTempC.toInt()}°C",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSlate
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Air, contentDescription = "Wind", tint = palette.skyBlueSoft, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Wind ${weather.windSpeedKmh.toInt()} km/h",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textWhite
                            )
                        }
                        Text(
                            text = "Gusts ${weather.windGustsKmh.toInt()} km/h • RH ${weather.humidityPct}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted
                        )
                    }
                }

                if (weather.severeWarningTitle != null && weather.severeWarningDetail != null) {
                    Surface(
                        color = palette.alertContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.alertOrange)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "SEVERE WEATHER WARNING: ${weather.severeWarningTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.alertOrangeBright,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = weather.severeWarningDetail,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textWhite
                            )
                        }
                    }
                }

                if (weather.forecastDays.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(weather.forecastDays) { day ->
                            Surface(
                                color = palette.navyDeep.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.navyBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = day.dateLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textMuted
                                    )
                                    Text(
                                        text = "${day.tempMaxC.toInt()}° / ${day.tempMinC.toInt()}°",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textWhite
                                    )
                                    if (day.precipMm > 0.5) {
                                        Text(
                                            text = "${String.format(Locale.US, "%.1f", day.precipMm)}mm",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.skyBlueAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class QuickTileData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun QuickActionTile(
    data: QuickTileData,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    Card(
        modifier = modifier
            .height(106.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = data.onClick)
            .testTag(data.tag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardSkySurface),
        border = BorderStroke(1.dp, palette.cardSkyBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = data.accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = data.icon,
                    contentDescription = data.title,
                    tint = data.accentColor,
                    modifier = Modifier
                        .padding(7.dp)
                        .size(20.dp)
                )
            }
            Column {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompactAlertPreviewCard(
    alert: DisasterAlert,
    onClick: () -> Unit
) {
    val palette = LocalShieldPalette.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.navySurface),
        border = BorderStroke(1.dp, palette.alertOrange.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerificationBadge(sourceType = alert.sourceType)
                SeverityPill(severity = alert.severity)
            }
            Text(
                text = alert.title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = alert.sourceAgency,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.skyBlueSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatRelativeTime(alert.timestampMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted
                )
            }
        }
    }
}
