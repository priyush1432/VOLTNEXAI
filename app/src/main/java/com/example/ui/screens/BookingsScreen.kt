package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChargingBooking
import com.example.data.SessionStatus
import com.example.data.VoltXnesUtils
import com.example.ui.components.SimulationModeBadge
import com.example.ui.theme.VxAvailableGreen
import com.example.ui.theme.VxAvailableGreenBg
import com.example.ui.theme.VxBorderElectric
import com.example.ui.theme.VxBorderSubtle
import com.example.ui.theme.VxCyanPulse
import com.example.ui.theme.VxElectricBlue
import com.example.ui.theme.VxElectricBlueContainer
import com.example.ui.theme.VxOfflineGrey
import com.example.ui.theme.VxOfflineGreyBg
import com.example.ui.theme.VxSurfaceCard
import com.example.ui.theme.VxSurfaceElevated
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite

@Composable
fun BookingsScreen(
    bookings: List<ChargingBooking>,
    nowMillis: Long,
    onOpenActiveSession: (String) -> Unit,
    onOpenReceipt: (String) -> Unit,
    onExploreStations: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = Active, 1 = History
    val activeList = remember(bookings) { bookings.filter { it.sessionStatusEnum == SessionStatus.ACTIVE } }
    val historyList = remember(bookings) { bookings.filter { it.sessionStatusEnum != SessionStatus.ACTIVE } }
    val shown = if (tab == 0) activeList else historyList

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("My Bookings", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
                    Text("Sessions, live timers & digital receipts", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                }
                SimulationModeBadge("SYNCED")
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text("Active (${activeList.size})") },
                    leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VxElectricBlueContainer,
                        selectedLabelColor = VxCyanPulse,
                    ),
                    modifier = Modifier.testTag("bookings_tab_active"),
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text("Previous (${historyList.size})") },
                    leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VxElectricBlueContainer,
                        selectedLabelColor = VxCyanPulse,
                    ),
                    modifier = Modifier.testTag("bookings_tab_history"),
                )
            }
        }

        if (shown.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                    border = BorderStroke(1.dp, VxBorderSubtle),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(VxSurfaceElevated),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(30.dp))
                        }
                        Text(
                            text = if (tab == 0) "No Active Charging Sessions" else "No Previous Bookings Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = VxWhite,
                        )
                        Text(
                            text = "Book a locker slot at any online VoltXnes station to see live timers and receipts here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VxTextSecondary,
                        )
                        Button(
                            onClick = onExploreStations,
                            colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Find a Station", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(shown, key = { it.id }) { b ->
                val isActive = b.sessionStatusEnum == SessionStatus.ACTIVE
                val remaining = (b.endTimeMillis - nowMillis).coerceAtLeast(0L)
                Card(
                    colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                    border = BorderStroke(1.dp, if (isActive) VxElectricBlue else VxBorderSubtle),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { if (isActive) onOpenActiveSession(b.id) else onOpenReceipt(b.id) },
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(b.bookingCode, style = MaterialTheme.typography.labelMedium, color = VxCyanPulse)
                                Text(b.machineName, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                            }
                            Surface(
                                color = if (isActive) VxAvailableGreenBg else VxOfflineGreyBg,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = if (isActive) VoltXnesUtils.formatCountdown(remaining) else b.sessionStatusEnum.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isActive) VxAvailableGreen else VxOfflineGrey,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = "${b.machineCode} • Slot %02d • ${b.durationMinutes} min • ₹${b.amountInr}".format(b.slotNumber),
                            style = MaterialTheme.typography.bodyMedium,
                            color = VxTextSecondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = VoltXnesUtils.formatDateTime(b.startTimeMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = VxTextSecondary,
                            )
                            Surface(
                                color = VxSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.4f)),
                                modifier = Modifier.clickable { onOpenReceipt(b.id) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(14.dp))
                                    Text("Receipt", style = MaterialTheme.typography.labelSmall, color = VxWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
