package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MachineCategory
import com.example.data.MachineStatus
import com.example.data.MachineWithDistance
import com.example.data.VoltXnesUtils
import com.example.ui.components.IndiaLiveMapCanvas
import com.example.ui.components.MachineStatusPill
import com.example.ui.components.NearestStationCard
import com.example.ui.components.SimulationModeBadge
import com.example.ui.theme.VxBorderElectric
import com.example.ui.theme.VxBorderSubtle
import com.example.ui.theme.VxCyanPulse
import com.example.ui.theme.VxElectricBlue
import com.example.ui.theme.VxElectricBlueContainer
import com.example.ui.theme.VxSurfaceCard
import com.example.ui.theme.VxSurfaceElevated
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite

@Composable
fun ExploreMapScreen(
    machinesWithDistance: List<MachineWithDistance>,
    searchQuery: String,
    selectedCategory: MachineCategory?,
    focusedMachineId: String?,
    userLat: Double,
    userLng: Double,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (MachineCategory?) -> Unit,
    onRequestLocation: () -> Unit,
    onOpenStationDetail: (String) -> Unit,
) {
    val context = LocalContext.current
    val filtered = remember(machinesWithDistance, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        machinesWithDistance.filter { item ->
            val m = item.machine
            val matchesCat = selectedCategory == null || m.categoryEnum == selectedCategory
            val matchesQuery = q.isEmpty() ||
                m.code.lowercase().contains(q) ||
                m.name.lowercase().contains(q) ||
                m.city.lowercase().contains(q) ||
                m.state.lowercase().contains(q) ||
                m.address.lowercase().contains(q) ||
                m.categoryEnum.label.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    var selectedPinId by remember(focusedMachineId, filtered) {
        mutableStateOf(focusedMachineId ?: filtered.firstOrNull()?.machine?.id)
    }

    LaunchedEffect(focusedMachineId) {
        if (focusedMachineId != null) selectedPinId = focusedMachineId
    }

    val selectedItem = filtered.firstOrNull { it.machine.id == selectedPinId } ?: filtered.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "India Live Station Map",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VxWhite,
                    )
                    Text(
                        text = "${filtered.size} registered demo node(s) across India",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxTextSecondary,
                    )
                }
                SimulationModeBadge("SIM MAP")
            }
        }

        // Search input
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            "City, railway, airport, metro or VX-001",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = VxTextSecondary,
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VxCyanPulse) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search", tint = VxTextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VxElectricBlue,
                        unfocusedBorderColor = VxBorderSubtle,
                        focusedContainerColor = VxSurfaceCard,
                        unfocusedContainerColor = VxSurfaceCard,
                        focusedTextColor = VxWhite,
                        unfocusedTextColor = VxWhite,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("map_search_input"),
                )
                Surface(
                    color = VxSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .size(54.dp)
                        .clickable { onRequestLocation() }
                        .testTag("map_locate_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Use my GPS location",
                        tint = VxCyanPulse,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelect(null) },
                    label = { Text("All Hubs") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VxElectricBlueContainer,
                        selectedLabelColor = VxCyanPulse,
                    ),
                )
                MachineCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategorySelect(if (selectedCategory == cat) null else cat) },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VxElectricBlueContainer,
                            selectedLabelColor = VxCyanPulse,
                        ),
                    )
                }
            }
        }

        // Interactive India Canvas Map
        item {
            IndiaLiveMapCanvas(
                machines = filtered,
                selectedMachineId = selectedItem?.machine?.id,
                userLat = userLat,
                userLng = userLng,
                onSelectMachine = { id -> selectedPinId = id },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
                    .testTag("india_live_map_canvas"),
            )
        }

        // Selected Pin Quick Detail Card with Directions
        if (selectedItem != null) {
            item {
                val m = selectedItem.machine
                Card(
                    colors = CardDefaults.cardColors(containerColor = VxSurfaceElevated),
                    border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${m.code} • ${m.state}", style = MaterialTheme.typography.labelMedium, color = VxCyanPulse)
                                Text(
                                    m.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VxWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            MachineStatusPill(m)
                        }
                        Text(
                            text = m.address,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VxTextSecondary,
                        )
                        Text(
                            text = "Distance: ${VoltXnesUtils.formatDistance(selectedItem.distanceKm)}  •  ETA: ${VoltXnesUtils.formatEta(selectedItem.etaMinutes)}  •  ${m.powerWatts}W Fast Charge",
                            style = MaterialTheme.typography.labelMedium,
                            color = VxWhite.copy(alpha = 0.9f),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val uri = Uri.parse(
                                        "https://www.google.com/maps/dir/?api=1&destination=${m.latitude},${m.longitude}"
                                    )
                                    val intent = Intent(Intent.ACTION_VIEW, uri)
                                    runCatching { context.startActivity(intent) }
                                },
                                border = BorderStroke(1.dp, VxBorderElectric),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("map_get_directions"),
                            ) {
                                Icon(Icons.Rounded.Directions, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Directions", color = VxWhite, maxLines = 1)
                            }
                            Button(
                                onClick = { onOpenStationDetail(m.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VxElectricBlue,
                                    contentColor = VxVoidBlack,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("map_open_station_detail"),
                            ) {
                                Text(
                                    text = if (m.statusEnum == MachineStatus.ONLINE) "Open Slots" else "Inspect",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Directory (${filtered.size})",
                style = MaterialTheme.typography.titleLarge,
                color = VxWhite,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    color = VxSurfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "No VoltXnes stations match your filter. Try another city or machine ID.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = VxTextSecondary,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(filtered, key = { it.machine.id }) { item ->
                NearestStationCard(
                    item = item,
                    onViewOnMap = { selectedPinId = item.machine.id },
                    onBookNow = { onOpenStationDetail(item.machine.id) },
                    onOpenDetail = { onOpenStationDetail(item.machine.id) },
                )
            }
        }
    }
}
