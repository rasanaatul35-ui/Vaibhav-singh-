package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.UserPrefs
import com.example.data.model.AlertSeverity
import com.example.data.model.AlertSourceType
import com.example.data.model.TrustedContact
import com.example.ui.theme.LocalShieldPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConnectivityStatusPill(
    isOfflineMode: Boolean,
    isNetworkConnected: Boolean,
    onToggleOffline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    val effectiveOffline = isOfflineMode || !isNetworkConnected
    val bgColor = if (effectiveOffline) palette.alertContainer else palette.safeContainer
    val borderColor = if (effectiveOffline) palette.alertOrange else palette.safeGreen
    val fgColor = if (effectiveOffline) palette.alertOrangeBright else palette.safeGreenBright
    val label = when {
        isOfflineMode -> "OFFLINE MODE"
        !isNetworkConnected -> "NO NETWORK • CACHED"
        else -> "ONLINE • LIVE"
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onToggleOffline)
            .testTag("offline_mode_pill"),
        color = bgColor,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (effectiveOffline) Icons.Filled.CloudOff else Icons.Filled.Public,
                contentDescription = if (effectiveOffline) "Offline status" else "Online status",
                tint = fgColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun VerificationBadge(
    sourceType: AlertSourceType,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    val isOfficial = sourceType == AlertSourceType.VERIFIED_OFFICIAL
    val bg = if (isOfficial) palette.safeContainer else palette.alertContainer
    val border = if (isOfficial) palette.safeGreen else palette.alertOrange
    val fg = if (isOfficial) palette.safeGreenBright else palette.alertOrangeBright

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, border.copy(alpha = 0.75f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isOfficial) Icons.Filled.VerifiedUser else Icons.Filled.ReportProblem,
                contentDescription = sourceType.badgeLabel,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = sourceType.badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SeverityPill(
    severity: AlertSeverity,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    val (bg, fg) = when (severity) {
        AlertSeverity.CRITICAL -> palette.sosContainer to palette.sosRedBright
        AlertSeverity.HIGH -> palette.alertContainer to palette.alertOrangeBright
        AlertSeverity.MODERATE -> palette.cardSkySurface to palette.skyBlueAccent
        AlertSeverity.ADVISORY -> palette.navyElevated to palette.textSlate
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = severity.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SosEmergencyHeroButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "sos_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sos_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_sos_button"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = palette.sosContainer),
        border = BorderStroke(1.5.dp, palette.sosRed.copy(alpha = 0.85f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            palette.sosRed.copy(alpha = 0.96f),
                            palette.sosRedDark.copy(alpha = 0.96f)
                        )
                    )
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "INSTANT RESCUE",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "112 • GPS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "SOS EMERGENCY",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.textWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tap to dial 112, sound beacon, or share live GPS with trusted family contacts",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SOS",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.sosRed,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SosEmergencyDialog(
    userPrefs: UserPrefs,
    trustedContacts: List<TrustedContact>,
    sosShareMessage: String,
    isBeaconActive: Boolean,
    onToggleBeacon: () -> Unit,
    onLogSosTriggered: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalShieldPalette.current
    val context = LocalContext.current

    val infiniteTransition = rememberInfiniteTransition(label = "strobe")
    val strobeColor by infiniteTransition.animateColor(
        initialValue = palette.sosContainer,
        targetValue = palette.sosRed,
        animationSpec = infiniteRepeatable(
            animation = tween(420),
            repeatMode = RepeatMode.Reverse
        ),
        label = "strobe_color"
    )

    LaunchedEffect(isBeaconActive) {
        if (isBeaconActive) {
            while (true) {
                triggerSosVibration(context)
                delay(1200)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(26.dp),
            color = if (isBeaconActive) strobeColor else palette.navySurface,
            border = BorderStroke(2.dp, palette.sosRed)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CrisisAlert,
                            contentDescription = "Emergency SOS Alert",
                            tint = palette.sosRedBright,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Emergency SOS Center",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textWhite
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_sos_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close SOS dialog",
                            tint = palette.textWhite
                        )
                    }
                }

                // GPS Coordinates Card
                Surface(
                    color = palette.navyDeep.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardSkyBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GpsFixed,
                            contentDescription = "GPS Coordinates",
                            tint = palette.skyBlueAccent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userPrefs.locationLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textWhite
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "LAT %.5f • LON %.5f",
                                    userPrefs.latitude,
                                    userPrefs.longitude
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.skyBlueSoft
                            )
                        }
                    }
                }

                // Call 112 Primary Action
                Button(
                    onClick = {
                        onLogSosTriggered()
                        dialNumber(context, "112")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("sos_call_112_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.sosRed,
                        contentColor = palette.textWhite
                    )
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CALL 112 NATIONAL EMERGENCY",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // SMS Trusted Contacts
                val primaryPhones = trustedContacts
                    .filter { it.isPrimarySos }
                    .ifEmpty { trustedContacts }
                    .joinToString(",") { it.phone }

                Button(
                    onClick = {
                        onLogSosTriggered()
                        if (primaryPhones.isNotBlank()) {
                            sendSms(context, primaryPhones, sosShareMessage)
                        } else {
                            shareText(context, sosShareMessage)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sos_send_sms_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.alertOrange,
                        contentColor = palette.navyDeep
                    )
                ) {
                    Icon(
                        imageVector = if (primaryPhones.isNotBlank()) Icons.Filled.Sms else Icons.Filled.Share,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (primaryPhones.isNotBlank()) {
                            "SEND SOS SMS TO TRUSTED CONTACTS (${trustedContacts.count { it.isPrimarySos }.coerceAtLeast(trustedContacts.size)})"
                        } else {
                            "SHARE SOS LOCATION MESSAGE"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onLogSosTriggered()
                            shareText(context, sosShareMessage)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sos_share_sheet_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.skyBlueAccent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.skyBlueSoft)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Apps", style = MaterialTheme.typography.labelMedium)
                    }

                    OutlinedButton(
                        onClick = onToggleBeacon,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sos_beacon_toggle_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isBeaconActive) Color.White else palette.sosRedBright
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isBeaconActive) Color.White.copy(alpha = 0.2f) else Color.Transparent,
                            contentColor = palette.textWhite
                        )
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBeaconActive) "Stop Beacon" else "Visual Beacon",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                if (trustedContacts.isEmpty()) {
                    Text(
                        text = "Tip: Add family members in the Family tab for 1-tap SOS SMS dispatch.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSlate,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textWhite
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
            }
        }
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = palette.skyBlueAccent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

fun dialNumber(context: Context, number: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

fun sendSms(context: Context, phoneNumbers: String, body: String) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phoneNumbers")).apply {
        putExtra("sms_body", body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
        .onFailure { shareText(context, body) }
}

fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Disaster Shield Emergency Update")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(intent, "Share via")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(chooser) }
}

fun openExternalMaps(context: Context, lat: Double, lon: Double, label: String) {
    val encodedLabel = Uri.encode(label)
    val geoUri = Uri.parse("geo:$lat,$lon?q=$lat,$lon($encodedLabel)")
    val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

fun formatRelativeTime(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Not synced yet"
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        else -> SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(timestampMs))
    }
}

private fun triggerSosVibration(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(250)
            }
        }
    }
}
