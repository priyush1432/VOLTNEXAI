package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AdCampaign
import com.example.data.AdStatus
import com.example.data.ChargingBooking
import com.example.data.ChargingMachine
import com.example.data.MachineCategory
import com.example.data.MachineStatus
import com.example.data.PricingPlan
import com.example.data.SlotStatus
import com.example.data.SupportTicket
import com.example.data.TicketStatus
import com.example.ui.components.MachineStatusPill
import com.example.ui.components.SimulationModeBadge
import com.example.ui.theme.VxAvailableGreen
import com.example.ui.theme.VxAvailableGreenBg
import com.example.ui.theme.VxBorderElectric
import com.example.ui.theme.VxBorderSubtle
import com.example.ui.theme.VxCyanPulse
import com.example.ui.theme.VxElectricBlue
import com.example.ui.theme.VxElectricBlueContainer
import com.example.ui.theme.VxOccupiedRed
import com.example.ui.theme.VxOccupiedRedBg
import com.example.ui.theme.VxOfflineGrey
import com.example.ui.theme.VxOfflineGreyBg
import com.example.ui.theme.VxSurfaceCard
import com.example.ui.theme.VxSurfaceElevated
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite

@Composable
fun AdminDashboardScreen(
    machines: List<ChargingMachine>,
    bookings: List<ChargingBooking>,
    pricingPlans: List<PricingPlan>,
    adCampaigns: List<AdCampaign>,
    tickets: List<SupportTicket>,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onToggleMachineStatus: (ChargingMachine) -> Unit,
    onCycleSlot: (ChargingMachine, Int) -> Unit,
    onSaveMachine: (ChargingMachine, Boolean) -> Unit,
    onDeleteMachine: (String) -> Unit,
    onUpdatePricing: (PricingPlan, Long, Boolean) -> Unit,
    onSaveAd: (AdCampaign, Boolean) -> Unit,
    onResolveTicket: (String, TicketStatus, String) -> Unit,
) {
    BackHandler { onBack() }
    var section by remember { mutableIntStateOf(0) }
    val sections = listOf("Analytics", "Machines", "Pricing", "Ads", "Tickets")
    var showAddMachine by remember { mutableStateOf(false) }
    var showAddAd by remember { mutableStateOf(false) }

    val onlineMachines = machines.count { it.statusEnum == MachineStatus.ONLINE }
    val totalSlots = machines.size * 10
    val occupiedSlots = machines.sumOf { it.occupiedCount }
    val revenue = bookings.sumOf { it.amountInr }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VxVoidBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VxWhite)
                    }
                    Text("Admin Console", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
                }
                SimulationModeBadge("IOT ADMIN")
            }
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sections.forEachIndexed { idx, title ->
                    FilterChip(
                        selected = section == idx,
                        onClick = { section = idx },
                        label = { Text(title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VxElectricBlueContainer,
                            selectedLabelColor = VxCyanPulse,
                        ),
                        modifier = Modifier.testTag("admin_tab_${title.lowercase()}"),
                    )
                }
            }
        }

        when (section) {
            0 -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminKpi("Total Towers", "${machines.size}", VxElectricBlue, Modifier.weight(1f))
                        AdminKpi("Online", "$onlineMachines", VxAvailableGreen, Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminKpi("Utilization", "${if (totalSlots > 0) (occupiedSlots * 100 / totalSlots) else 0}%", VxCyanPulse, Modifier.weight(1f))
                        AdminKpi("Demo Revenue", "₹$revenue", VxAvailableGreen, Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminKpi("Bookings", "${bookings.size}", VxWhite, Modifier.weight(1f))
                        AdminKpi("Open Tickets", "${tickets.count { it.statusEnum != TicketStatus.RESOLVED }}", VxOccupiedRed, Modifier.weight(1f))
                    }
                }
                item {
                    Button(
                        onClick = onSeedCatalog,
                        colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_seed_button"),
                    ) {
                        Text("Seed Simulated India Catalog (if empty)", fontWeight = FontWeight.Bold)
                    }
                }
            }

            1 -> {
                item {
                    Button(
                        onClick = { showAddMachine = true },
                        colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_machine_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add New VoltXnes Tower", fontWeight = FontWeight.Bold)
                    }
                }
                items(machines, key = { it.id }) { m ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                        border = BorderStroke(1.dp, VxBorderSubtle),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${m.code} • ${m.city}, ${m.state}", style = MaterialTheme.typography.labelMedium, color = VxCyanPulse)
                                    Text(m.name, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                                }
                                MachineStatusPill(m)
                            }
                            Text("Tap any slot (01–10) to toggle Available → Occupied → Faulty:", style = MaterialTheme.typography.labelSmall, color = VxTextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                (1..10).forEach { slotNum ->
                                    val s = m.normalizedSlots[slotNum - 1]
                                    val bg = when (s) {
                                        SlotStatus.AVAILABLE -> VxAvailableGreenBg
                                        SlotStatus.FAULTY -> VxOfflineGreyBg
                                        else -> VxOccupiedRedBg
                                    }
                                    val fg = when (s) {
                                        SlotStatus.AVAILABLE -> VxAvailableGreen
                                        SlotStatus.FAULTY -> VxOfflineGrey
                                        else -> VxOccupiedRed
                                    }
                                    Surface(
                                        color = bg,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, fg.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .clickable { onCycleSlot(m, slotNum) },
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Text("%02d".format(slotNum), style = MaterialTheme.typography.labelSmall, color = fg)
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onToggleMachineStatus(m) },
                                    border = BorderStroke(1.dp, VxBorderElectric),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(44.dp),
                                ) {
                                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = VxCyanPulse)
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (m.statusEnum == MachineStatus.ONLINE) "Set Offline" else "Set Online", color = VxWhite)
                                }
                                IconButton(onClick = { onDeleteMachine(m.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete machine", tint = VxOccupiedRed)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                items(pricingPlans, key = { it.id }) { p ->
                    var priceText by remember(p.priceInr) { mutableStateOf(p.priceInr.toString()) }
                    var enabled by remember(p.enabled) { mutableStateOf(p.enabled) }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                        border = BorderStroke(1.dp, VxBorderSubtle),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.label, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                                Text("${p.durationMinutes} min tier", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                            }
                            OutlinedTextField(
                                value = priceText,
                                onValueChange = { priceText = it.filter { c -> c.isDigit() }.take(4) },
                                prefix = { Text("₹", color = VxCyanPulse) },
                                singleLine = true,
                                colors = fieldColors(),
                                modifier = Modifier.width(92.dp),
                            )
                            Switch(checked = enabled, onCheckedChange = { enabled = it })
                            Button(
                                onClick = {
                                    val v = priceText.toLongOrNull() ?: p.priceInr
                                    onUpdatePricing(p, v, enabled)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text("Save", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            3 -> {
                item {
                    Button(
                        onClick = { showAddAd = true },
                        colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Create Ad Campaign", fontWeight = FontWeight.Bold)
                    }
                }
                items(adCampaigns, key = { it.id }) { ad ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                        border = BorderStroke(1.dp, VxBorderSubtle),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(ad.advertiserName, style = MaterialTheme.typography.labelMedium, color = VxCyanPulse)
                                Text(ad.statusEnum.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (ad.statusEnum == AdStatus.ACTIVE) VxAvailableGreen else VxOfflineGrey)
                            }
                            Text(ad.title, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                            Text(ad.headline, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                            Text("Towers: ${ad.machineCodes.joinToString(", ").ifBlank { "All" }}", style = MaterialTheme.typography.labelSmall, color = VxTextSecondary)
                            OutlinedButton(
                                onClick = {
                                    val next = if (ad.statusEnum == AdStatus.ACTIVE) AdStatus.PAUSED else AdStatus.ACTIVE
                                    onSaveAd(ad.copy(status = next.name), false)
                                },
                                border = BorderStroke(1.dp, VxBorderElectric),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(if (ad.statusEnum == AdStatus.ACTIVE) "Pause Campaign" else "Activate Campaign", color = VxWhite)
                            }
                        }
                    }
                }
            }

            4 -> {
                if (tickets.isEmpty()) {
                    item {
                        Text("No support tickets yet.", style = MaterialTheme.typography.bodyLarge, color = VxTextSecondary)
                    }
                }
                items(tickets, key = { it.id }) { t ->
                    var note by remember(t.adminNote) { mutableStateOf(t.adminNote) }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                        border = BorderStroke(1.dp, VxBorderSubtle),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${t.categoryEnum.label} • ${t.machineCode}", style = MaterialTheme.typography.labelSmall, color = VxCyanPulse)
                                Text(t.statusEnum.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (t.statusEnum == TicketStatus.RESOLVED) VxAvailableGreen else VxElectricBlue)
                            }
                            Text(t.subject, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                            Text(t.description, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text("Admin Resolution Note") },
                                singleLine = true,
                                colors = fieldColors(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = { onResolveTicket(t.id, TicketStatus.RESOLVED, note.ifBlank { "Verified & resolved by admin." }) },
                                colors = ButtonDefaults.buttonColors(containerColor = VxAvailableGreen, contentColor = VxVoidBlack),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text("Mark Resolved", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMachine) {
        AddMachineDialog(
            onDismiss = { showAddMachine = false },
            onAdd = { machine ->
                onSaveMachine(machine, true)
                showAddMachine = false
            },
        )
    }

    if (showAddAd) {
        AddAdCampaignDialog(
            onDismiss = { showAddAd = false },
            onAdd = { ad ->
                onSaveAd(ad, true)
                showAddAd = false
            },
        )
    }
}

@Composable
private fun AdminKpi(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = VxSurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, VxBorderSubtle),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
        }
    }
}

@Composable
private fun AddMachineDialog(onDismiss: () -> Unit, onAdd: (ChargingMachine) -> Unit) {
    var code by remember { mutableStateOf("VX-013") }
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Nagpur") }
    var state by remember { mutableStateOf("Maharashtra") }
    var address by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("21.1458") }
    var lng by remember { mutableStateOf("79.0882") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VxSurfaceCard,
        title = { Text("Add VoltXnes Machine", color = VxWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(code, { code = it.uppercase() }, label = { Text("Machine ID") }, singleLine = true, colors = fieldColors())
                OutlinedTextField(name, { name = it }, label = { Text("Station Name") }, singleLine = true, colors = fieldColors())
                OutlinedTextField(city, { city = it }, label = { Text("City") }, singleLine = true, colors = fieldColors())
                OutlinedTextField(state, { state = it }, label = { Text("State") }, singleLine = true, colors = fieldColors())
                OutlinedTextField(address, { address = it }, label = { Text("Address") }, singleLine = true, colors = fieldColors())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(lat, { lat = it }, label = { Text("Lat") }, singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(lng, { lng = it }, label = { Text("Lng") }, singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = ChargingMachine(
                        id = code.lowercase().replace(Regex("[^a-z0-9_\\-]"), "_"),
                        code = code.trim(),
                        name = name.ifBlank { "$city Hub" },
                        category = MachineCategory.PUBLIC.name,
                        state = state.ifBlank { "Maharashtra" },
                        city = city.ifBlank { "Nagpur" },
                        address = address.ifBlank { "$city Central Station" },
                        latitude = lat.toDoubleOrNull() ?: 21.1458,
                        longitude = lng.toDoubleOrNull() ?: 79.0882,
                        status = MachineStatus.ONLINE.name,
                        active = true,
                        totalSlots = 10,
                        availableSlots = 10,
                        slotStates = List(10) { SlotStatus.AVAILABLE.name },
                        powerWatts = 33,
                        simulated = true,
                    )
                    onAdd(m)
                },
                colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = VxTextSecondary) } },
    )
}

@Composable
private fun AddAdCampaignDialog(onDismiss: () -> Unit, onAdd: (AdCampaign) -> Unit) {
    var title by remember { mutableStateOf("") }
    var advertiser by remember { mutableStateOf("") }
    var headline by remember { mutableStateOf("") }
    var codes by remember { mutableStateOf("VX-001, VX-002") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VxSurfaceCard,
        title = { Text("New Ad Campaign", color = VxWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Campaign Title") }, singleLine = true, colors = fieldColors())
                OutlinedTextField(advertiser, { advertiser = it }, label = { Text("Advertiser Name") }, singleLine = true, colors = fieldColors())
                OutlinedTextField(headline, { headline = it }, label = { Text("Display Headline") }, singleLine = true, colors = fieldColors())
                OutlinedTextField(codes, { codes = it.uppercase() }, label = { Text("Machine IDs (comma-sep)") }, singleLine = true, colors = fieldColors())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val now = System.currentTimeMillis()
                    onAdd(
                        AdCampaign(
                            id = "ad_$now",
                            title = title.ifBlank { "Transit Campaign" },
                            advertiserName = advertiser.ifBlank { "Brand Partner" },
                            headline = headline.ifBlank { "Charge Fast With VoltXnes" },
                            subtext = "Scheduled for VoltXnes dual vertical screens.",
                            status = AdStatus.ACTIVE.name,
                            machineCodes = codes.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            startDateMillis = now,
                            endDateMillis = now + 86400000L * 30,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
            ) { Text("Launch") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = VxTextSecondary) } },
    )
}
