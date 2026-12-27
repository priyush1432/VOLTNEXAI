package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.sp
import com.example.data.ChargingBooking
import com.example.data.VoltXnesUtils
import com.example.ui.components.SimulationModeBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VxAvailableGreen
import com.example.ui.theme.VxAvailableGreenBg
import com.example.ui.theme.VxBorderElectric
import com.example.ui.theme.VxBorderSubtle
import com.example.ui.theme.VxCyanPulse
import com.example.ui.theme.VxDeepNavy
import com.example.ui.theme.VxElectricBlue
import com.example.ui.theme.VxElectricBlueContainer
import com.example.ui.theme.VxOccupiedRed
import com.example.ui.theme.VxOccupiedRedBg
import com.example.ui.theme.VxSurfaceCard
import com.example.ui.theme.VxSurfaceElevated
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite

@Composable
fun LockerReadyScreen(
    booking: ChargingBooking,
    rawPin: String?,
    onStartTimer: () -> Unit,
    onBackHome: () -> Unit,
) {
    BackHandler { onBackHome() }
    var revealPin by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1D3D), VxVoidBlack))),
        contentPadding = PaddingValues(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(VxAvailableGreenBg)
                    .border(2.dp, VxAvailableGreen, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Locker Ready", tint = VxAvailableGreen, modifier = Modifier.size(40.dp))
            }
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SimulationModeBadge("SIMULATED LOCKER PIN")
                Spacer(Modifier.height(4.dp))
                Text("Your Locker Is Ready!", style = MaterialTheme.typography.headlineLarge, color = VxWhite, textAlign = TextAlign.Center)
                Text(
                    "Booking ${booking.bookingCode} • Paid ₹${booking.amountInr} via ${booking.paymentMethodEnum.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VxTextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                border = BorderStroke(1.5.dp, VxElectricBlue),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Machine ID", style = MaterialTheme.typography.labelSmall, color = VxTextSecondary)
                            Text(booking.machineCode, style = MaterialTheme.typography.titleLarge, color = VxCyanPulse)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Locker Number", style = MaterialTheme.typography.labelSmall, color = VxTextSecondary)
                            Text("%02d".format(booking.slotNumber), style = MaterialTheme.typography.titleLarge, color = VxAvailableGreen)
                        }
                    }
                    Surface(
                        color = VxElectricBlueContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("YOUR TEMPORARY LOCKER PIN", style = MaterialTheme.typography.labelSmall, color = VxCyanPulse)
                                Text(
                                    text = when {
                                        rawPin == null -> "HASHED (SESSION)"
                                        revealPin -> rawPin.chunked(3).joinToString(" ")
                                        else -> "••• •••"
                                    },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VxWhite,
                                    modifier = Modifier.testTag("locker_pin_display"),
                                )
                            }
                            if (rawPin != null) {
                                IconButton(onClick = { revealPin = !revealPin }) {
                                    Icon(
                                        if (revealPin) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle PIN visibility",
                                        tint = VxCyanPulse,
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "PIN is stored strictly as a SHA-256 hash on the server. It expires automatically when you retrieve your phone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxTextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceElevated),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Next Steps", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                    Text("1. Open Slot ${"%02d".format(booking.slotNumber)} on ${booking.machineCode}.", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                    Text("2. Plug your phone into the charging cable inside.", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                    Text("3. Close the door firmly until the blue LED locks.", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                    Text("4. Return before timer ends and enter your 6-digit PIN.", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                }
            }
        }
        item {
            Button(
                onClick = onStartTimer,
                colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("go_to_charging_timer_button"),
            ) {
                Text("Open Live Charging Timer", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ActiveSessionScreen(
    booking: ChargingBooking,
    rawPin: String?,
    nowMillis: Long,
    isBusy: Boolean,
    onBack: () -> Unit,
    onExtend: (Long, Long) -> Unit,
    onVerifyPinAndUnlock: (String) -> Unit,
    onOpenReceipt: () -> Unit,
) {
    BackHandler { onBack() }
    val totalMillis = (booking.durationMinutes * 60_000L).coerceAtLeast(1L)
    val remaining = (booking.endTimeMillis - nowMillis).coerceAtLeast(0L)
    val progress = (1f - (remaining.toFloat() / totalMillis.toFloat())).coerceIn(0f, 1f)
    var enteredPin by remember { mutableStateOf("") }
    var showPinDialog by remember { mutableStateOf(false) }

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = VxWhite)
                    }
                    Text("Your Charging Session", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
                }
                SimulationModeBadge("LIVE")
            }
        }

        // Countdown Hero Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxDeepNavy),
                border = BorderStroke(1.5.dp, if (remaining <= 300_000L) Color(0xFFF59E0B) else VxElectricBlue),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "${booking.machineCode}  •  LOCKER ${"%02d".format(booking.slotNumber)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = VxCyanPulse,
                    )
                    Text(
                        text = if (remaining > 0L) VoltXnesUtils.formatCountdown(remaining) else "00:00",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (remaining <= 0L) VxAvailableGreen else VxWhite,
                        modifier = Modifier.testTag("session_countdown_text"),
                    )
                    Text(
                        text = when {
                            remaining <= 0L -> "Session Complete — Retrieve Your Phone"
                            remaining <= 300_000L -> "Ending Soon — Under 5 Minutes Left"
                            else -> "Charging Securely • Locked"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (remaining <= 0L) VxAvailableGreen else if (remaining <= 300_000L) Color(0xFFFBBF24) else VxCyanPulse,
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = VxElectricBlue,
                        trackColor = VxSurfaceElevated,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Start: ${VoltXnesUtils.formatDateTime(booking.startTimeMillis)}", style = MaterialTheme.typography.labelSmall, color = VxTextSecondary)
                        Text("Duration: ${booking.durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = VxTextSecondary)
                    }
                }
            }
        }

        // Extension Options
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                border = BorderStroke(1.dp, VxBorderSubtle),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Extend Charging Time", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onExtend(10L, 10L) },
                            enabled = !isBusy,
                            border = BorderStroke(1.dp, VxBorderElectric),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("extend_10m_button"),
                        ) {
                            Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+10m (₹10)", color = VxWhite)
                        }
                        OutlinedButton(
                            onClick = { onExtend(20L, 20L) },
                            enabled = !isBusy,
                            border = BorderStroke(1.dp, VxBorderElectric),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("extend_20m_button"),
                        ) {
                            Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+20m (₹20)", color = VxWhite)
                        }
                    }
                }
            }
        }

        // PIN Unlock & Retrieve Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceElevated),
                border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = VxCyanPulse)
                            Text("Retrieve Phone", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                        }
                        Text("${booking.pinAttemptsLeft} tries left", style = MaterialTheme.typography.labelSmall, color = VxTextSecondary)
                    }
                    if (rawPin != null) {
                        Surface(
                            color = VxElectricBlueContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Current Device PIN: ${rawPin.chunked(3).joinToString(" ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = VxCyanPulse,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                    OutlinedTextField(
                        value = enteredPin,
                        onValueChange = { input -> enteredPin = input.filter { it.isDigit() }.take(6) },
                        label = { Text("Enter 6-Digit Locker PIN") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VxElectricBlue,
                            unfocusedBorderColor = VxBorderSubtle,
                            focusedTextColor = VxWhite,
                            unfocusedTextColor = VxWhite,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("retrieve_pin_input"),
                    )
                    Button(
                        onClick = { onVerifyPinAndUnlock(enteredPin) },
                        enabled = enteredPin.length == 6 && !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VxAvailableGreen, contentColor = VxVoidBlack),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("unlock_and_end_session_button"),
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Unlock Locker & End Session", fontWeight = FontWeight.Bold)
                    }
                    if (booking.pinAttemptsLeft <= 0L) {
                        Surface(
                            color = VxOccupiedRedBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                "PIN locked for security. Open Profile → Support → Locker Not Opening for verified recovery.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VxOccupiedRed,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenReceipt,
                border = BorderStroke(1.dp, VxBorderSubtle),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("View Digital Receipt", color = VxWhite)
            }
        }
    }
}

@Composable
fun ReceiptScreen(
    booking: ChargingBooking,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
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
                Text("Digital Payment Receipt", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("VoltXnes India", style = MaterialTheme.typography.titleLarge, color = VxWhite)
                            Text("Smart Public Mobile Charging", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                        }
                        SimulationModeBadge("SIM RECEIPT")
                    }
                    Surface(
                        color = VxAvailableGreenBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Total Paid", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                            Text("₹${booking.amountInr}.00", style = MaterialTheme.typography.headlineMedium, color = VxAvailableGreen)
                        }
                    }
                    ReceiptRow("Booking ID", booking.bookingCode)
                    ReceiptRow("Payment Ref", booking.paymentRef)
                    ReceiptRow("Method", booking.paymentMethodEnum.label)
                    ReceiptRow("Payment Status", booking.paymentStatusEnum.label)
                    ReceiptRow("Session Status", booking.sessionStatusEnum.label)
                    ReceiptRow("Station", "${booking.machineCode} — ${booking.machineName}")
                    ReceiptRow("City", booking.machineCity)
                    ReceiptRow("Locker Slot", "Slot %02d".format(booking.slotNumber))
                    ReceiptRow("Duration", "${booking.durationMinutes} Minutes")
                    ReceiptRow("Started", VoltXnesUtils.formatDateTime(booking.startTimeMillis))
                    Text(
                        text = "Note: Demo receipt generated in Simulation Mode. No real monetary transaction occurred.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxTextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = VxWhite, textAlign = TextAlign.End)
    }
}
