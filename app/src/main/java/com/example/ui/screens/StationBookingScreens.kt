package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChargingMachine
import com.example.data.MachineStatus
import com.example.data.PaymentMethod
import com.example.data.PricingPlan
import com.example.data.SlotStatus
import com.example.data.VoltXnesUtils
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.MachineStatusPill
import com.example.ui.components.QrCodeCanvas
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
import com.example.ui.theme.VxSimAmber
import com.example.ui.theme.VxSimAmberBg
import com.example.ui.theme.VxSurfaceCard
import com.example.ui.theme.VxSurfaceElevated
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite

@Composable
fun StationDetailScreen(
    machine: ChargingMachine,
    distanceKm: Double,
    onBack: () -> Unit,
    onOpenHowToUse: () -> Unit,
    onProceedWithSlot: (Int) -> Unit,
) {
    BackHandler { onBack() }
    val slots = machine.normalizedSlots
    var selectedSlot by remember(machine.id) {
        mutableStateOf(
            if (machine.statusEnum == MachineStatus.ONLINE) {
                slots.indexOfFirst { it == SlotStatus.AVAILABLE }.takeIf { it >= 0 }?.plus(1)
            } else null
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VxVoidBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("station_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VxWhite)
                    }
                    Column {
                        Text(machine.code, style = MaterialTheme.typography.labelMedium, color = VxCyanPulse)
                        Text(machine.name, style = MaterialTheme.typography.titleLarge, color = VxWhite)
                    }
                }
                MachineStatusPill(machine)
            }
        }

        // Original VoltXnes triangular kiosk photo + key specs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LocalArtworkImage(
                    drawableRes = R.drawable.img_voltxnes_kiosk,
                    contentDescription = "VoltXnes triangular three-sided charging machine",
                    modifier = Modifier
                        .width(126.dp)
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, VxBorderElectric.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SimulationModeBadge("SIMULATED IOT")
                    Text(
                        text = machine.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxTextSecondary,
                    )
                    Text(
                        text = "${machine.city}, ${machine.state}",
                        style = MaterialTheme.typography.labelMedium,
                        color = VxWhite,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatChip("Distance", VoltXnesUtils.formatDistance(distanceKm), VxCyanPulse, Modifier.weight(1f))
                        MiniStatChip("Output", "${machine.powerWatts}W", VxElectricBlue, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatChip("Available", "${machine.liveAvailableCount}", VxAvailableGreen, Modifier.weight(1f))
                        MiniStatChip("Occupied", "${machine.occupiedCount}", VxOccupiedRed, Modifier.weight(1f))
                    }
                }
            }
        }

        // Offline Warning
        if (machine.statusEnum != MachineStatus.ONLINE) {
            item {
                Surface(
                    color = VxOccupiedRedBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, VxOccupiedRed.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = VxOccupiedRed)
                        Text(
                            text = "This machine is currently ${machine.statusEnum.label.lowercase()}. New bookings are disabled until it reconnects.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VxWhite,
                        )
                    }
                }
            }
        }

        // How to Use Banner
        item {
            Surface(
                color = VxSurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenHowToUse() }
                    .testTag("station_how_to_use_button"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = VxCyanPulse)
                        Column {
                            Text("How to Use VoltXnes", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                            Text("6 quick steps to lock, charge & retrieve", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                        }
                    }
                    Text("Guide →", style = MaterialTheme.typography.labelLarge, color = VxCyanPulse)
                }
            }
        }

        // 10 Numbered Secure Locker Slots Grid (2 columns x 5 rows matching kiosk geometry!)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Select Locker Slot (01–10)", style = MaterialTheme.typography.titleLarge, color = VxWhite)
                Text("Est. wait: ${if (machine.liveAvailableCount > 0) "Now" else "~12 min"}", style = MaterialTheme.typography.labelMedium, color = VxTextSecondary)
            }
        }

        val rows = (1..10).chunked(2)
        items(rows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { slotNum ->
                    val status = slots[slotNum - 1]
                    val isSelectable = machine.statusEnum == MachineStatus.ONLINE && status == SlotStatus.AVAILABLE
                    val isSelected = selectedSlot == slotNum
                    val (bg, borderColor, labelColor, statusLabel) = when {
                        machine.statusEnum != MachineStatus.ONLINE ->
                            Quad(VxOfflineGreyBg, VxOfflineGrey.copy(alpha = 0.4f), VxOfflineGrey, "Offline")
                        status == SlotStatus.AVAILABLE ->
                            Quad(
                                if (isSelected) VxElectricBlueContainer else VxAvailableGreenBg,
                                if (isSelected) VxElectricBlue else VxAvailableGreen,
                                if (isSelected) VxCyanPulse else VxAvailableGreen,
                                if (isSelected) "Selected" else "Available",
                            )
                        status == SlotStatus.FAULTY ->
                            Quad(VxOfflineGreyBg, VxOfflineGrey.copy(alpha = 0.5f), VxOfflineGrey, "Faulty")
                        else ->
                            Quad(VxOccupiedRedBg, VxOccupiedRed.copy(alpha = 0.5f), VxOccupiedRed, "Occupied")
                    }
                    Surface(
                        color = bg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .clickable(enabled = isSelectable) { selectedSlot = slotNum }
                            .testTag("slot_tile_%02d".format(slotNum)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = "Slot %02d".format(slotNum),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VxWhite,
                                )
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = labelColor,
                                )
                            }
                            Icon(
                                imageVector = when {
                                    isSelected -> Icons.Rounded.CheckCircle
                                    isSelectable -> Icons.Rounded.LockOpen
                                    else -> Icons.Rounded.Lock
                                },
                                contentDescription = "Slot $slotNum $statusLabel",
                                tint = labelColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        // Continue CTA
        item {
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { selectedSlot?.let(onProceedWithSlot) },
                enabled = selectedSlot != null && machine.statusEnum == MachineStatus.ONLINE,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VxElectricBlue,
                    contentColor = VxVoidBlack,
                    disabledContainerColor = VxOfflineGreyBg,
                    disabledContentColor = VxOfflineGrey,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("continue_to_duration_button"),
            ) {
                Text(
                    text = if (selectedSlot != null) {
                        "Continue with Slot %02d".format(selectedSlot)
                    } else "Select an Available Slot",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun HowToUseScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val stepIcons = listOf(
        Icons.Rounded.TouchApp,
        Icons.Rounded.Timer,
        Icons.Rounded.Payment,
        Icons.Rounded.Security,
        Icons.Rounded.Smartphone,
        Icons.Rounded.LockOpen,
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VxVoidBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VxWhite)
                }
                Text("How to Use VoltXnes", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
            }
        }
        item {
            LocalArtworkImage(
                drawableRes = R.drawable.img_howto_locker,
                contentDescription = "Illustration of phone charging inside secure VoltXnes locker",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, VxBorderElectric.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
            )
        }
        items(VoltXnesUtils.howToSteps.indices.toList()) { idx ->
            val (num, title, desc) = VoltXnesUtils.howToSteps[idx]
            Surface(
                color = VxSurfaceCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, VxBorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(VxElectricBlueContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(stepIcons[idx], contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("STEP $num", style = MaterialTheme.typography.labelSmall, color = VxCyanPulse)
                        Text(title, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                        Text(desc, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                    }
                }
            }
        }
        item {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BookingConfirmScreen(
    machine: ChargingMachine,
    slotNumber: Int,
    plans: List<PricingPlan>,
    onBack: () -> Unit,
    onProceedToPayment: (PricingPlan) -> Unit,
) {
    BackHandler { onBack() }
    val enabledPlans = remember(plans) { plans.filter { it.enabled }.sortedBy { it.sortOrder } }
    var selectedPlan by remember(enabledPlans) {
        mutableStateOf(enabledPlans.getOrNull(1) ?: enabledPlans.firstOrNull())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VxVoidBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VxWhite)
                }
                Column {
                    Text("Choose Charging Duration", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
                    Text("${machine.code} • Slot %02d".format(slotNumber), style = MaterialTheme.typography.labelMedium, color = VxCyanPulse)
                }
            }
        }

        // Booking summary card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceElevated),
                border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Station", color = VxTextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Text(machine.name, color = VxWhite, style = MaterialTheme.typography.labelLarge)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Locker Slot", color = VxTextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Text("Slot %02d (${machine.powerWatts}W Fast)".format(slotNumber), color = VxAvailableGreen, style = MaterialTheme.typography.labelMedium)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Pricing Source", color = VxTextSecondary, style = MaterialTheme.typography.bodyMedium)
                        Text("Admin Configurable", color = VxCyanPulse, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            Text("Select Duration & Price", style = MaterialTheme.typography.titleLarge, color = VxWhite)
        }

        items(enabledPlans.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { plan ->
                    val isSelected = selectedPlan?.id == plan.id
                    Surface(
                        color = if (isSelected) VxElectricBlueContainer else VxSurfaceCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) VxElectricBlue else VxBorderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .height(82.dp)
                            .clickable { selectedPlan = plan }
                            .testTag("plan_${plan.durationMinutes}"),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = plan.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) VxCyanPulse else VxWhite,
                            )
                            Text(
                                text = "₹${plan.priceInr}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = VxWhite,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (selectedPlan != null) {
            item {
                val p = selectedPlan!!
                Surface(
                    color = VxSurfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Total Payable", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                            Text("${p.durationMinutes} Minutes • Slot %02d".format(slotNumber), style = MaterialTheme.typography.labelMedium, color = VxCyanPulse)
                        }
                        Text("₹${p.priceInr}", style = MaterialTheme.typography.headlineLarge, color = VxWhite)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onBack,
                    border = BorderStroke(1.dp, VxBorderSubtle),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.9f).height(54.dp),
                ) {
                    Text("Cancel", color = VxWhite)
                }
                Button(
                    onClick = { selectedPlan?.let(onProceedToPayment) },
                    enabled = selectedPlan != null,
                    colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(54.dp)
                        .testTag("confirm_proceed_payment_button"),
                ) {
                    Text("Proceed to Pay", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PaymentCheckoutScreen(
    machine: ChargingMachine,
    slotNumber: Int,
    plan: PricingPlan,
    isBusy: Boolean,
    onBack: () -> Unit,
    onConfirmSimulatedPayment: (PaymentMethod) -> Unit,
) {
    BackHandler(enabled = !isBusy) { onBack() }
    var method by remember { mutableStateOf(PaymentMethod.UPI_QR) }
    val upiPayload = remember(machine.code, slotNumber, plan.priceInr, method) {
        "upi://pay?pa=voltxnes.demo@upi&pn=VoltXnes+India&am=${plan.priceInr}&cu=INR&tn=${machine.code}-S${"%02d".format(slotNumber)}-${plan.durationMinutes}m-${method.name}"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VxVoidBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, enabled = !isBusy) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VxWhite)
                    }
                    Text("UPI Checkout", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
                }
                SimulationModeBadge("SIM RAZORPAY")
            }
        }

        // Simulation safety disclosure banner
        item {
            Surface(
                color = VxSimAmberBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VxSimAmber.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Simulated Razorpay Webhook Mode: No real money is charged. In production, locker PINs activate strictly after server-side Razorpay webhook verification.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VxWhite,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // Dynamic QR Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "${machine.code} • Slot %02d • ${plan.label}".format(slotNumber),
                        style = MaterialTheme.typography.labelMedium,
                        color = VxCyanPulse,
                    )
                    Text(
                        text = "₹${plan.priceInr}.00",
                        style = MaterialTheme.typography.displayLarge,
                        color = VxWhite,
                    )
                    QrCodeCanvas(
                        payload = upiPayload,
                        modifier = Modifier
                            .size(210.dp)
                            .testTag("payment_dynamic_qr"),
                    )
                    Text(
                        text = "Dynamic Booking QR (Demo — Razorpay UPI Spec)",
                        style = MaterialTheme.typography.labelSmall,
                        color = VxTextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        item {
            Text("Choose UPI Method", style = MaterialTheme.typography.titleMedium, color = VxWhite)
        }

        items(PaymentMethod.entries) { item ->
            val selected = method == item
            Surface(
                color = if (selected) VxElectricBlueContainer else VxSurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (selected) VxElectricBlue else VxBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { method = item },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(item.label, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                        Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                    }
                    RadioButton(
                        selected = selected,
                        onClick = { method = item },
                        colors = RadioButtonDefaults.colors(selectedColor = VxElectricBlue),
                    )
                }
            }
        }

        item {
            Button(
                onClick = { onConfirmSimulatedPayment(method) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VxAvailableGreen, contentColor = VxVoidBlack),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("verify_simulated_payment_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VxVoidBlack, strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Verifying webhook…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Rounded.Bolt, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Verify Payment & Unlock Slot (Sim)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MiniStatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = VxSurfaceCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, VxBorderSubtle),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = VxTextSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
