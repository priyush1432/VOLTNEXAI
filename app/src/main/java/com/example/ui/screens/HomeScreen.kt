package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdCampaign
import com.example.data.ChargingBooking
import com.example.data.MachineStatus
import com.example.data.MachineWithDistance
import com.example.data.SessionStatus
import com.example.data.VoltXnesUtils
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.NearestStationCard
import com.example.ui.components.SimulationModeBadge
import com.example.ui.components.VoltXnesTriangleLogo
import com.example.ui.theme.VxAvailableGreen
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
fun HomeScreen(
    userName: String,
    hasLocationFix: Boolean,
    machinesWithDistance: List<MachineWithDistance>,
    activeBookings: List<ChargingBooking>,
    adCampaigns: List<AdCampaign>,
    nowMillis: Long,
    onRequestLocation: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenScan: () -> Unit,
    onOpenHowToUse: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenStationDetail: (String) -> Unit,
    onViewOnMap: (String) -> Unit,
    onOpenActiveSession: (String) -> Unit,
) {
    val nearestFive = machinesWithDistance.take(5)
    val onlineCount = machinesWithDistance.count { it.machine.statusEnum == MachineStatus.ONLINE }
    val openSlots = machinesWithDistance.sumOf { it.machine.liveAvailableCount }
    val activeSession = activeBookings.firstOrNull { it.sessionStatusEnum == SessionStatus.ACTIVE }
    val featuredAd = adCampaigns.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    VoltXnesTriangleLogo(size = 38.dp)
                    Column {
                        Text(
                            text = "VoltXnes India",
                            style = MaterialTheme.typography.titleLarge,
                            color = VxWhite,
                        )
                        Text(
                            text = "Hi, ${userName.substringBefore(" ").ifBlank { "Traveler" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VxTextSecondary,
                        )
                    }
                }
                SimulationModeBadge()
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, VxBorderElectric.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
            ) {
                LocalArtworkImage(
                    drawableRes = R.drawable.img_hero_station,
                    contentDescription = "VoltXnes charging station in modern Indian transit hub",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to VxVoidBlack.copy(alpha = 0.90f),
                                0.55f to VxVoidBlack.copy(alpha = 0.60f),
                                1f to Color.Transparent,
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                        .fillMaxWidth(0.72f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = VxElectricBlueContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "POWERING PHONES • BRANDS",
                            style = MaterialTheme.typography.labelSmall,
                            color = VxCyanPulse,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = "Secure Fast Charging\nAcross India",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VxWhite,
                    )
                    Text(
                        text = "10 locked compartments per tower. Starting at ₹10 / 10 min.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxWhite.copy(alpha = 0.85f),
                    )
                }
            }
        }

        // Active Charging Session Live Banner
        if (activeSession != null) {
            item {
                val remaining = (activeSession.endTimeMillis - nowMillis).coerceAtLeast(0L)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenActiveSession(activeSession.id) }
                        .testTag("home_active_session_banner"),
                    colors = CardDefaults.cardColors(containerColor = VxElectricBlueContainer),
                    border = BorderStroke(1.dp, VxElectricBlue),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VxElectricBlue.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "Active session",
                                    tint = VxCyanPulse,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "LIVE CHARGING • SLOT ${"%02d".format(activeSession.slotNumber)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VxCyanPulse,
                                )
                                Text(
                                    text = activeSession.machineName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VxWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Text(
                            text = VoltXnesUtils.formatCountdown(remaining),
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (remaining <= 300_000L) Color(0xFFFBBF24) else VxAvailableGreen,
                        )
                    }
                }
            }
        }

        // Glance Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricTile("Online Towers", "$onlineCount", VxAvailableGreen, Modifier.weight(1f))
                MetricTile("Open Lockers", "$openSlots", VxElectricBlue, Modifier.weight(1f))
                MetricTile("Base Rate", "₹1/min", VxCyanPulse, Modifier.weight(1f))
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionButton(Icons.Rounded.Map, "India Map", onOpenMap, Modifier.weight(1f), "home_quick_map")
                QuickActionButton(Icons.Rounded.QrCodeScanner, "Scan QR", onOpenScan, Modifier.weight(1f), "home_quick_scan")
                QuickActionButton(Icons.Rounded.HelpOutline, "How to Use", onOpenHowToUse, Modifier.weight(1f), "home_quick_howto")
                QuickActionButton(Icons.Rounded.SupportAgent, "Support", onOpenSupport, Modifier.weight(1f), "home_quick_support")
            }
        }

        // Nearest VoltXnes Stations Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nearest VoltXnes Stations",
                        style = MaterialTheme.typography.titleLarge,
                        color = VxWhite,
                    )
                    Text(
                        text = if (hasLocationFix) "Sorted by live GPS distance" else "Sorted from Mumbai hub (tap GPS to locate)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxTextSecondary,
                    )
                }
                Surface(
                    color = VxSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onRequestLocation() }
                        .testTag("home_gps_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Detect GPS location",
                            tint = VxCyanPulse,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("GPS", style = MaterialTheme.typography.labelLarge, color = VxWhite)
                    }
                }
            }
        }

        // Nearest 5 Station Cards
        items(nearestFive, key = { it.machine.id }) { item ->
            NearestStationCard(
                item = item,
                onViewOnMap = { onViewOnMap(item.machine.id) },
                onBookNow = { onOpenStationDetail(item.machine.id) },
                onOpenDetail = { onOpenStationDetail(item.machine.id) },
            )
        }

        // Digital Screen Ad Showcase
        if (featuredAd != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                    border = BorderStroke(1.dp, VxBorderSubtle),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f),
                        ) {
                            LocalArtworkImage(
                                drawableRes = R.drawable.img_ad_campaign,
                                contentDescription = "VoltXnes dual ad screen network",
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                color = VxVoidBlack.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp),
                            ) {
                                Text(
                                    text = "KIOSK AD NETWORK • ${featuredAd.advertiserName.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VxCyanPulse,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = featuredAd.headline,
                                style = MaterialTheme.typography.titleMedium,
                                color = VxWhite,
                            )
                            Text(
                                text = featuredAd.subtext,
                                style = MaterialTheme.typography.bodyMedium,
                                color = VxTextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = VxSurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, VxBorderSubtle),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = VxTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String,
) {
    Surface(
        color = VxSurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.35f)),
        modifier = modifier
            .clickable { onClick() }
            .testTag(tag),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VxSurfaceElevated),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = VxCyanPulse, modifier = Modifier.size(19.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = VxWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
