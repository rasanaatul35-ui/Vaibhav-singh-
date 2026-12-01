package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flood
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storm
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.DisasterGuide
import com.example.data.model.DisasterType
import com.example.data.model.FirstAidTopic
import com.example.data.model.PreparednessItem
import com.example.ui.theme.LocalShieldPalette
import com.example.ui.viewmodel.MainUiState

@Composable
fun GuidesScreen(
    uiState: MainUiState,
    requestedTabIndex: Int,
    onSearchChange: (String) -> Unit,
    onToggleChecklistItem: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShieldPalette.current
    var selectedTab by remember { mutableIntStateOf(requestedTabIndex) }
    var activeGuide by remember { mutableStateOf<DisasterGuide?>(null) }
    var expandedAidId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(requestedTabIndex) {
        selectedTab = requestedTabIndex
    }

    val query = uiState.guideSearchQuery.trim().lowercase()
    val filteredGuides = uiState.disasterGuides.filter { g ->
        query.isBlank() ||
            g.type.label.lowercase().contains(query) ||
            g.headline.lowercase().contains(query) ||
            g.riskSummary.lowercase().contains(query)
    }
    val filteredAid = uiState.firstAidTopics.filter { t ->
        query.isBlank() ||
            t.title.lowercase().contains(query) ||
            t.summary.lowercase().contains(query)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.navyDeep)
    ) {
        // Header + Offline Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Safety & First Aid Hub",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textWhite
            )

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = palette.safeContainer),
                border = BorderStroke(1.dp, palette.safeGreen.copy(alpha = 0.7f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_offline_vault),
                        contentDescription = "Offline survival kit art",
                        contentScale = ContentScale.Crop,
                        alpha = 0.25f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        palette.safeContainer.copy(alpha = 0.92f),
                                        palette.navySurface.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OfflinePin,
                            contentDescription = "Offline ready",
                            tint = palette.safeGreenBright,
                            modifier = Modifier.size(30.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "100% Offline Ready Vault",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.safeGreenBright
                            )
                            Text(
                                text = "All disaster protocols, first-aid steps, and go-bag checklists remain stored locally even with zero signal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textWhite
                            )
                        }
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = palette.navySurface,
                contentColor = palette.skyBlueAccent,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = palette.safeGreenBright
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                listOf("Disaster Guides", "First Aid", "Kit Checklist").forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selectedTab == index) palette.safeGreenBright else palette.textSlate
                            )
                        }
                    )
                }
            }

            if (selectedTab != 2) {
                OutlinedTextField(
                    value = uiState.guideSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search earthquakes, CPR, burns, floods...") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search guides", tint = palette.skyBlueAccent)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guides_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.skyBlueAccent,
                        unfocusedBorderColor = palette.navyBorder,
                        focusedContainerColor = palette.navySurface,
                        unfocusedContainerColor = palette.navySurface,
                        focusedTextColor = palette.textWhite,
                        unfocusedTextColor = palette.textWhite
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    items(filteredGuides, key = { it.type.name }) { guide ->
                        DisasterGuideCard(
                            guide = guide,
                            onClick = { activeGuide = guide }
                        )
                    }
                }

                1 -> {
                    items(filteredAid, key = { it.id }) { topic ->
                        val expanded = expandedAidId == topic.id
                        FirstAidTopicCard(
                            topic = topic,
                            expanded = expanded,
                            onToggle = { expandedAidId = if (expanded) null else topic.id }
                        )
                    }
                }

                2 -> {
                    item {
                        ChecklistProgressCard(items = uiState.preparednessItems)
                    }
                    items(uiState.preparednessItems, key = { it.id }) { item ->
                        PreparednessChecklistRow(
                            item = item,
                            onCheckedChange = { checked -> onToggleChecklistItem(item.id, checked) }
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    activeGuide?.let { guide ->
        DisasterGuideDetailDialog(
            guide = guide,
            onDismiss = { activeGuide = null }
        )
    }
}

@Composable
private fun DisasterGuideCard(
    guide: DisasterGuide,
    onClick: () -> Unit
) {
    val palette = LocalShieldPalette.current
    val (icon, accent) = when (guide.type) {
        DisasterType.EARTHQUAKE -> Icons.Filled.Vibration to palette.alertOrangeBright
        DisasterType.FLOOD -> Icons.Filled.Flood to palette.skyBlueAccent
        DisasterType.CYCLONE -> Icons.Filled.Storm to palette.alertOrange
        DisasterType.LANDSLIDE -> Icons.Filled.Landscape to palette.alertOrangeBright
        DisasterType.FOREST_FIRE -> Icons.Filled.LocalFireDepartment to palette.sosRedBright
        DisasterType.HEAVY_RAIN -> Icons.Filled.Thunderstorm to palette.skyBlueAccent
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardSkySurface),
        border = BorderStroke(1.dp, palette.cardSkyBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = guide.type.label,
                    tint = accent,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = guide.type.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textWhite
                    )
                    Surface(
                        color = palette.safeContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "OFFLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.safeGreenBright,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = guide.headline,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Text(
                    text = guide.riskSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSlate,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun DisasterGuideDetailDialog(
    guide: DisasterGuide,
    onDismiss: () -> Unit
) {
    val palette = LocalShieldPalette.current
    var phaseIndex by remember { mutableIntStateOf(1) } // Default to "During" for fast crisis access

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = palette.navySurface,
            border = BorderStroke(1.5.dp, palette.safeGreen)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${guide.type.label} Safety Protocol",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textWhite
                        )
                        Text(
                            text = guide.headline,
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.safeGreenBright
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close guide", tint = palette.textWhite)
                    }
                }

                TabRow(
                    selectedTabIndex = phaseIndex,
                    containerColor = palette.navyDeep,
                    contentColor = palette.safeGreenBright,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    listOf("Before", "During", "After").forEachIndexed { idx, label ->
                        Tab(
                            selected = phaseIndex == idx,
                            onClick = { phaseIndex = idx },
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (phaseIndex == idx) palette.safeGreenBright else palette.textSlate
                                )
                            }
                        )
                    }
                }

                val steps = when (phaseIndex) {
                    0 -> guide.beforeSteps
                    1 -> guide.duringSteps
                    else -> guide.afterSteps
                }
                steps.forEachIndexed { idx, step ->
                    Surface(
                        color = palette.cardSkySurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.cardSkyBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.safeGreenBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textWhite
                            )
                        }
                    }
                }

                Surface(
                    color = palette.sosContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.sosRed)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Dangerous, contentDescription = null, tint = palette.sosRedBright, modifier = Modifier.size(18.dp))
                            Text(
                                text = "CRITICAL AVOID LIST",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.sosRedBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        guide.avoidList.forEach { warn ->
                            Text(
                                text = "• $warn",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstAidTopicCard(
    topic: FirstAidTopic,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val palette = LocalShieldPalette.current
    val urgencyColor = if (topic.urgency == "LIFE-THREATENING") palette.sosRedBright else palette.alertOrangeBright

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.navySurface),
        border = BorderStroke(1.dp, if (expanded) palette.safeGreen else palette.navyBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = palette.safeContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalHospital,
                            contentDescription = null,
                            tint = palette.safeGreenBright,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textWhite
                        )
                        Text(
                            text = topic.urgency,
                            style = MaterialTheme.typography.labelSmall,
                            color = urgencyColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = palette.skyBlueAccent
                )
            }

            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSlate
            )

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    topic.steps.forEach { step ->
                        Surface(
                            color = palette.cardSkySurface,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textWhite,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                    }

                    Surface(
                        color = palette.sosContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, palette.sosRed.copy(alpha = 0.7f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "DO NOT DO:",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.sosRedBright,
                                fontWeight = FontWeight.Bold
                            )
                            topic.doNotDo.forEach { d ->
                                Text(
                                    text = "• $d",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistProgressCard(items: List<PreparednessItem>) {
    val palette = LocalShieldPalette.current
    val total = items.size.coerceAtLeast(1)
    val done = items.count { it.isChecked }
    val pct = done.toFloat() / total.toFloat()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardSkySurface),
        border = BorderStroke(1.dp, palette.cardSkyBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "72-Hour Emergency Go-Bag",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textWhite
                )
                Text(
                    text = "$done / ${items.size} Ready",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.safeGreenBright
                )
            }
            LinearProgressIndicator(
                progress = { pct },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = palette.safeGreenBright,
                trackColor = palette.navyDeep
            )
        }
    }
}

@Composable
private fun PreparednessChecklistRow(
    item: PreparednessItem,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalShieldPalette.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!item.isChecked) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isChecked) palette.safeContainer.copy(alpha = 0.7f) else palette.navySurface
        ),
        border = BorderStroke(
            1.dp,
            if (item.isChecked) palette.safeGreen else palette.navyBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = palette.safeGreenBright,
                    uncheckedColor = palette.skyBlueAccent,
                    checkmarkColor = palette.navyDeep
                )
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.skyBlueSoft
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textWhite
                )
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSlate
                )
            }
            if (item.isChecked) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Packed",
                    tint = palette.safeGreenBright
                )
            }
        }
    }
}
