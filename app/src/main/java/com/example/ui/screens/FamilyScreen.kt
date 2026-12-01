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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.EmergencyNumber
import com.example.data.model.FamilyCheckIn
import com.example.data.model.TrustedContact
import com.example.ui.components.SectionHeader
import com.example.ui.components.dialNumber
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.sendSms
import com.example.ui.components.shareText
import com.example.ui.theme.LocalShieldPalette
import com.example.ui.viewmodel.MainUiState

@Composable
fun FamilyScreen(
    uiState: MainUiState,
    safeCheckInMessage: String,
    sosShareMessage: String,
    onLogCheckIn: (String, String) -> Unit,
    onSaveContact: (TrustedContact) -> Unit,
    onDeleteContact: (Long) -> Unit,
    onOpenSos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    val context = LocalContext.current
    var editingContact by remember { mutableStateOf<TrustedContact?>(null) }
    var showContactDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.navyDeep),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Contacts & Family Safety",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textWhite
                )
                Text(
                    text = "Instant 112 calling & trusted family check-ins",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
            }
        }

        // 1. Family Safety Check-In Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.cardSkySurface),
                border = BorderStroke(1.2.dp, palette.safeGreen.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FamilyRestroom,
                            contentDescription = "Family Safety",
                            tint = palette.safeGreenBright,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Family Safety Check-In",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textWhite
                            )
                            Text(
                                text = "Let loved ones know your status and live location (${uiState.userPrefs.locationLabel}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSlate
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onLogCheckIn("SAFE", safeCheckInMessage)
                                val phones = uiState.trustedContacts.joinToString(",") { it.phone }
                                if (phones.isNotBlank()) {
                                    sendSms(context, phones, safeCheckInMessage)
                                } else {
                                    shareText(context, safeCheckInMessage)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("family_im_safe_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.safeGreen,
                                contentColor = palette.navyDeep
                            )
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("I Am Safe", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onOpenSos,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("family_sos_dispatch_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, palette.sosRedBright),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.sosRedBright)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SOS Dispatch", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. Trusted Family Contacts CRUD
        item {
            SectionHeader(
                title = "Trusted Family Contacts",
                subtitle = "Receive 1-tap SOS SMS & Safe check-ins",
                actionText = "+ Add Contact",
                onActionClick = {
                    editingContact = null
                    showContactDialog = true
                }
            )
        }

        if (uiState.trustedContacts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.navySurface),
                    border = BorderStroke(1.dp, palette.navyBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No trusted contacts saved yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textWhite
                            )
                            Text(
                                text = "Add family members so SOS broadcasts pre-fill their numbers automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                editingContact = null
                                showContactDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.skyBlueAccent,
                                contentColor = palette.navyDeep
                            ),
                            modifier = Modifier.testTag("add_first_contact_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(uiState.trustedContacts, key = { it.id }) { contact ->
                TrustedContactCard(
                    contact = contact,
                    onCall = { dialNumber(context, contact.phone) },
                    onSms = { sendSms(context, contact.phone, sosShareMessage) },
                    onEdit = {
                        editingContact = contact
                        showContactDialog = true
                    },
                    onDelete = { onDeleteContact(contact.id) }
                )
            }
        }

        // 3. Official Emergency Numbers (112 & Helplines)
        item {
            SectionHeader(
                title = "Official Emergency Numbers",
                subtitle = "Verified national & disaster helplines (1-tap dial)"
            )
        }

        items(uiState.emergencyNumbers, key = { it.id }) { number ->
            EmergencyNumberCard(
                item = number,
                onCall = { dialNumber(context, number.number) }
            )
        }

        // 4. Recent Family Check-Ins Log
        if (uiState.familyCheckIns.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Safety Check-Ins",
                    subtitle = "Saved locally for emergency reference"
                )
            }
            items(uiState.familyCheckIns.take(5), key = { it.id }) { checkIn ->
                CheckInHistoryCard(checkIn = checkIn)
            }
        }
    }

    if (showContactDialog) {
        TrustedContactDialog(
            initial = editingContact,
            onDismiss = { showContactDialog = false },
            onSave = { contact ->
                onSaveContact(contact)
                showContactDialog = false
            }
        )
    }
}

@Composable
private fun TrustedContactCard(
    contact: TrustedContact,
    onCall: () -> Unit,
    onSms: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalShieldPalette.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.navySurface),
        border = BorderStroke(1.dp, if (contact.isPrimarySos) palette.alertOrange.copy(alpha = 0.6f) else palette.navyBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textWhite
                    )
                    if (contact.isPrimarySos) {
                        Surface(
                            color = palette.alertContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "SOS PRIMARY",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.alertOrangeBright,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${contact.relationship} • ${contact.phone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.skyBlueSoft
                )
            }

            IconButton(onClick = onCall) {
                Icon(Icons.Filled.Call, contentDescription = "Call ${contact.name}", tint = palette.safeGreenBright)
            }
            IconButton(onClick = onSms) {
                Icon(Icons.Filled.Sms, contentDescription = "SMS ${contact.name}", tint = palette.alertOrangeBright)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit ${contact.name}", tint = palette.skyBlueAccent)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete ${contact.name}", tint = palette.textMuted)
            }
        }
    }
}

@Composable
private fun EmergencyNumberCard(
    item: EmergencyNumber,
    onCall: () -> Unit
) {
    val palette = LocalShieldPalette.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isPrimary) palette.sosContainer.copy(alpha = 0.7f) else palette.cardSkySurface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isPrimary) palette.sosRed.copy(alpha = 0.75f) else palette.cardSkyBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (item.isPrimary) palette.sosRed else palette.navyDeep,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = item.number,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = item.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.isPrimary) palette.sosRedBright else palette.skyBlueSoft
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textWhite
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSlate
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onCall,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (item.isPrimary) palette.sosRed else palette.safeGreen,
                    contentColor = if (item.isPrimary) palette.textWhite else palette.navyDeep
                ),
                modifier = Modifier.testTag("dial_${item.number}_button")
            ) {
                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Call", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CheckInHistoryCard(checkIn: FamilyCheckIn) {
    val palette = LocalShieldPalette.current
    val isSafe = checkIn.status == "SAFE"
    Surface(
        color = palette.navySurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, palette.navyBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSafe) "SAFE CHECK-IN SENT" else "SOS DISPATCH LOGGED",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSafe) palette.safeGreenBright else palette.sosRedBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = checkIn.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSlate,
                    maxLines = 2
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatRelativeTime(checkIn.timestampMs),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted
            )
        }
    }
}

@Composable
private fun TrustedContactDialog(
    initial: TrustedContact?,
    onDismiss: () -> Unit,
    onSave: (TrustedContact) -> Unit
) {
    val palette = LocalShieldPalette.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var relationship by remember { mutableStateOf(initial?.relationship ?: "Family") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var isPrimarySos by remember { mutableStateOf(initial?.isPrimarySos ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.navySurface,
            border = BorderStroke(1.5.dp, palette.skyBlueAccent)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initial == null) "Add Trusted Contact" else "Edit Trusted Contact",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textWhite
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.skyBlueAccent,
                        unfocusedBorderColor = palette.navyBorder,
                        focusedTextColor = palette.textWhite,
                        unfocusedTextColor = palette.textWhite
                    )
                )

                OutlinedTextField(
                    value = relationship,
                    onValueChange = { relationship = it },
                    label = { Text("Relationship (e.g., Mother, Spouse)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.skyBlueAccent,
                        unfocusedBorderColor = palette.navyBorder,
                        focusedTextColor = palette.textWhite,
                        unfocusedTextColor = palette.textWhite
                    )
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.skyBlueAccent,
                        unfocusedBorderColor = palette.navyBorder,
                        focusedTextColor = palette.textWhite,
                        unfocusedTextColor = palette.textWhite
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Include in Primary SOS Broadcast",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textWhite
                    )
                    Switch(
                        checked = isPrimarySos,
                        onCheckedChange = { isPrimarySos = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.navyDeep,
                            checkedTrackColor = palette.safeGreenBright
                        )
                    )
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
                        enabled = name.isNotBlank() && phone.isNotBlank(),
                        onClick = {
                            onSave(
                                TrustedContact(
                                    id = initial?.id ?: 0L,
                                    name = name,
                                    relationship = relationship.ifBlank { "Family" },
                                    phone = phone,
                                    isPrimarySos = isPrimarySos
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.safeGreen,
                            contentColor = palette.navyDeep
                        )
                    ) {
                        Text("Save Contact", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
