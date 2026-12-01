package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlertSourceType
import com.example.data.model.DisasterAlert
import com.example.data.model.FacilityType
import com.example.data.model.SafeFacility
import com.example.ui.theme.LocalShieldPalette
import com.example.ui.viewmodel.MapFilter
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun TacticalMapCanvas(
    userLat: Double,
    userLon: Double,
    facilities: List<SafeFacility>,
    alerts: List<DisasterAlert>,
    mapFilter: MapFilter,
    selectedFacilityId: String?,
    selectedAlertId: String?,
    onSelectFacility: (String) -> Unit,
    onSelectAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    val textMeasurer = rememberTextMeasurer()

    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val radarPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_phase"
    )

    val maxRangeKm = 10.0

    val visibleFacilities = facilities.filter { f ->
        when (mapFilter) {
            MapFilter.ALL -> true
            MapFilter.SHELTERS -> f.type == FacilityType.SHELTER || f.type == FacilityType.SAFE_ZONE
            MapFilter.HOSPITALS -> f.type == FacilityType.HOSPITAL
            MapFilter.POLICE -> f.type == FacilityType.POLICE
            MapFilter.HAZARDS -> false
        }
    }

    val visibleAlerts = if (mapFilter == MapFilter.ALL || mapFilter == MapFilter.HAZARDS) {
        alerts.filter { (it.distanceKm ?: 9999.0) <= 500.0 || it.sourceType == AlertSourceType.COMMUNITY_REPORTED }
            .take(8)
    } else {
        emptyList()
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(palette.navyDeep)
            .border(1.5.dp, palette.cardSkyBorder, RoundedCornerShape(20.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(visibleFacilities, visibleAlerts, userLat, userLon) {
                    detectTapGestures { tapOffset ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val center = Offset(w / 2f, h / 2f)
                        val maxRadius = minOf(w, h) * 0.43f

                        var bestFacility: String? = null
                        var bestAlert: String? = null
                        var bestDist = 48f

                        visibleFacilities.forEach { f ->
                            val pt = projectGeoPoint(
                                center = center,
                                maxRadius = maxRadius,
                                maxRangeKm = maxRangeKm,
                                userLat = userLat,
                                userLon = userLon,
                                targetLat = f.latitude,
                                targetLon = f.longitude
                            )
                            val d = hypot(tapOffset.x - pt.x, tapOffset.y - pt.y)
                            if (d < bestDist) {
                                bestDist = d
                                bestFacility = f.id
                                bestAlert = null
                            }
                        }

                        visibleAlerts.forEach { a ->
                            val pt = projectGeoPoint(
                                center = center,
                                maxRadius = maxRadius,
                                maxRangeKm = maxRangeKm,
                                userLat = userLat,
                                userLon = userLon,
                                targetLat = a.latitude,
                                targetLon = a.longitude
                            )
                            val d = hypot(tapOffset.x - pt.x, tapOffset.y - pt.y)
                            if (d < bestDist) {
                                bestDist = d
                                bestAlert = a.id
                                bestFacility = null
                            }
                        }

                        if (bestFacility != null) {
                            onSelectFacility(bestFacility!!)
                        } else if (bestAlert != null) {
                            onSelectAlert(bestAlert!!)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val maxRadius = minOf(w, h) * 0.43f

            // Subtle tactical grid
            val gridStep = 48f
            var x = 0f
            while (x < w) {
                drawLine(
                    color = palette.navyElevated.copy(alpha = 0.55f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
                x += gridStep
            }
            var y = 0f
            while (y < h) {
                drawLine(
                    color = palette.navyElevated.copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
                y += gridStep
            }

            // Concentric range rings (2.5 km, 5 km, 10 km)
            val ringFractions = listOf(0.25f, 0.5f, 1.0f)
            val ringLabels = listOf("2.5km", "5km", "10km")
            ringFractions.forEachIndexed { idx, frac ->
                val r = maxRadius * frac
                drawCircle(
                    color = palette.skyBlueAccent.copy(alpha = 0.25f),
                    radius = r,
                    center = center,
                    style = Stroke(
                        width = 1.5f,
                        pathEffect = if (idx < 2) PathEffect.dashPathEffect(floatArrayOf(8f, 8f)) else null
                    )
                )
                drawRingLabel(textMeasurer, ringLabels[idx], Offset(center.x + 4f, center.y - r + 4f), palette.textMuted)
            }

            // Crosshair N/S/E/W axes
            drawLine(
                color = palette.skyBlueAccent.copy(alpha = 0.18f),
                start = Offset(center.x - maxRadius, center.y),
                end = Offset(center.x + maxRadius, center.y),
                strokeWidth = 1f
            )
            drawLine(
                color = palette.skyBlueAccent.copy(alpha = 0.18f),
                start = Offset(center.x, center.y - maxRadius),
                end = Offset(center.x, center.y + maxRadius),
                strokeWidth = 1f
            )

            // Animated radar pulse wave
            drawCircle(
                color = palette.skyBlueAccent.copy(alpha = (1f - radarPhase) * 0.35f),
                radius = maxRadius * radarPhase,
                center = center,
                style = Stroke(width = 2.5f)
            )

            // Draw hazard alerts (Official = solid orange hazard zone; Community = dashed amber ring)
            visibleAlerts.forEach { alert ->
                val pt = projectGeoPoint(
                    center = center,
                    maxRadius = maxRadius,
                    maxRangeKm = maxRangeKm,
                    userLat = userLat,
                    userLon = userLon,
                    targetLat = alert.latitude,
                    targetLon = alert.longitude
                )
                val isSelected = alert.id == selectedAlertId
                val isOfficial = alert.sourceType == AlertSourceType.VERIFIED_OFFICIAL
                val zoneColor = if (isOfficial) palette.alertOrange else Color(0xFFFACC15)

                drawCircle(
                    color = zoneColor.copy(alpha = if (isSelected) 0.35f else 0.18f),
                    radius = if (isSelected) 34f else 26f,
                    center = pt
                )
                drawCircle(
                    color = zoneColor,
                    radius = if (isSelected) 34f else 26f,
                    center = pt,
                    style = Stroke(
                        width = if (isSelected) 3f else 2f,
                        pathEffect = if (isOfficial) null else PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                )
                drawCircle(
                    color = zoneColor,
                    radius = if (isSelected) 9f else 7f,
                    center = pt
                )
            }

            // Draw safe facilities
            visibleFacilities.forEach { facility ->
                val pt = projectGeoPoint(
                    center = center,
                    maxRadius = maxRadius,
                    maxRangeKm = maxRangeKm,
                    userLat = userLat,
                    userLon = userLon,
                    targetLat = facility.latitude,
                    targetLon = facility.longitude
                )
                val isSelected = facility.id == selectedFacilityId
                val pinColor = when (facility.type) {
                    FacilityType.SHELTER, FacilityType.SAFE_ZONE -> palette.safeGreenBright
                    FacilityType.HOSPITAL -> palette.sosRedBright
                    FacilityType.POLICE -> palette.skyBlueAccent
                }

                if (isSelected) {
                    drawCircle(
                        color = pinColor.copy(alpha = 0.28f),
                        radius = 24f,
                        center = pt
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 14f,
                        center = pt,
                        style = Stroke(width = 2.5f)
                    )
                }
                drawCircle(
                    color = palette.navyDeep,
                    radius = if (isSelected) 11f else 9f,
                    center = pt
                )
                drawCircle(
                    color = pinColor,
                    radius = if (isSelected) 8.5f else 7f,
                    center = pt
                )
            }

            // User center GPS beacon
            drawCircle(
                color = palette.skyBlueAccent.copy(alpha = 0.25f),
                radius = 18f,
                center = center
            )
            drawCircle(
                color = Color.White,
                radius = 8f,
                center = center
            )
            drawCircle(
                color = palette.skyBlueAccent,
                radius = 5.5f,
                center = center
            )
        }

        // Map Legend Overlay
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            color = palette.navySurface.copy(alpha = 0.9f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot("Shelter", palette.safeGreenBright)
                LegendDot("Hospital", palette.sosRedBright)
                LegendDot("Police", palette.skyBlueAccent)
                LegendDot("Hazard", palette.alertOrange)
            }
        }

        // Compass N badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            color = palette.navySurface.copy(alpha = 0.9f),
            shape = CircleShape
        ) {
            Text(
                text = "N",
                style = MaterialTheme.typography.labelSmall,
                color = palette.skyBlueAccent,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    val palette = LocalShieldPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSlate,
            fontSize = 10.sp
        )
    }
}

private fun projectGeoPoint(
    center: Offset,
    maxRadius: Float,
    maxRangeKm: Double,
    userLat: Double,
    userLon: Double,
    targetLat: Double,
    targetLon: Double
): Offset {
    val kmPerDegLat = 111.0
    val kmPerDegLon = 111.0 * cos(Math.toRadians(userLat)).coerceAtLeast(0.2)
    val dyKm = (targetLat - userLat) * kmPerDegLat
    val dxKm = (targetLon - userLon) * kmPerDegLon
    val distKm = hypot(dxKm, dyKm)
    val clampedRatio = (distKm / maxRangeKm).toFloat().coerceIn(0.06f, 0.96f)
    val angle = kotlin.math.atan2(dyKm, dxKm)
    val r = clampedRatio * maxRadius
    return Offset(
        x = center.x + (r * cos(angle)).toFloat(),
        y = center.y - (r * sin(angle)).toFloat()
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRingLabel(
    measurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    color: Color
) {
    drawText(
        textMeasurer = measurer,
        text = text,
        topLeft = topLeft,
        style = TextStyle(color = color, fontSize = 10.sp)
    )
}
