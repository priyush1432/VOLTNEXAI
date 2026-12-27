package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ChargingMachine
import com.example.data.MachineStatus
import com.example.data.MachineWithDistance
import com.example.data.VoltXnesUtils
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VxAvailableGreen
import com.example.ui.theme.VxAvailableGreenBg
import com.example.ui.theme.VxBorderElectric
import com.example.ui.theme.VxBorderSubtle
import com.example.ui.theme.VxCyanPulse
import com.example.ui.theme.VxDeepNavy
import com.example.ui.theme.VxElectricBlue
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
import kotlin.math.hypot

@Composable
fun LocalArtworkImage(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale,
    )
}

@Composable
fun VoltXnesTriangleLogo(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val triangle = Path().apply {
                moveTo(w * 0.5f, h * 0.06f)
                lineTo(w * 0.94f, h * 0.90f)
                lineTo(w * 0.06f, h * 0.90f)
                close()
            }
            drawPath(
                path = triangle,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF0E2347), VxVoidBlack),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
            drawPath(
                path = triangle,
                brush = Brush.linearGradient(listOf(VxCyanPulse, VxElectricBlue)),
                style = Stroke(width = w * 0.075f, join = StrokeJoin.Round, cap = StrokeCap.Round),
            )
        }
        Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = "VoltXnes Emblem",
            tint = VxWhite,
            modifier = Modifier
                .padding(top = size * 0.14f)
                .size(size * 0.52f),
        )
    }
}

@Composable
fun SimulationModeBadge(
    label: String = "SIMULATION MODE",
    modifier: Modifier = Modifier,
) {
    Surface(
        color = VxSimAmberBg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, VxSimAmber.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = VxSimAmber,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = VxSimAmber,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun MachineStatusPill(machine: ChargingMachine, modifier: Modifier = Modifier) {
    val (bg, fg, text) = when {
        machine.statusEnum != MachineStatus.ONLINE -> Triple(VxOfflineGreyBg, VxOfflineGrey, "OFFLINE")
        machine.liveAvailableCount > 0 -> Triple(VxAvailableGreenBg, VxAvailableGreen, "${machine.liveAvailableCount}/10 OPEN")
        else -> Triple(VxOccupiedRedBg, VxOccupiedRed, "FULL")
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun NearestStationCard(
    item: MachineWithDistance,
    onViewOnMap: () -> Unit,
    onBookNow: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val machine = item.machine
    val canBook = machine.statusEnum == MachineStatus.ONLINE && machine.liveAvailableCount > 0
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() }
            .testTag("station_card_${machine.code}"),
        colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
        border = BorderStroke(1.dp, VxBorderSubtle),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VxSurfaceElevated)
                            .border(1.dp, VxBorderElectric.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EvStation,
                            contentDescription = machine.categoryEnum.label,
                            tint = when {
                                machine.statusEnum != MachineStatus.ONLINE -> VxOfflineGrey
                                machine.liveAvailableCount > 0 -> VxElectricBlue
                                else -> VxOccupiedRed
                            },
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = machine.code,
                                style = MaterialTheme.typography.labelMedium,
                                color = VxCyanPulse,
                            )
                            Text(
                                text = "• ${machine.categoryEnum.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VxTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = machine.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = VxWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                MachineStatusPill(machine = machine)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = VxTextSecondary,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "${machine.city}, ${machine.state}  •  ${VoltXnesUtils.formatDistance(item.distanceKm)}  (${VoltXnesUtils.formatEta(item.etaMinutes)})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VxTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Compact 10-slot LED bar preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                machine.normalizedSlots.forEach { slot ->
                    val dotColor = when {
                        machine.statusEnum != MachineStatus.ONLINE -> VxOfflineGrey
                        slot.name == "AVAILABLE" -> VxAvailableGreen
                        slot.name == "FAULTY" -> VxOfflineGrey
                        else -> VxOccupiedRed
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(dotColor.copy(alpha = 0.85f)),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onViewOnMap,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("view_map_${machine.code}"),
                    border = BorderStroke(1.dp, VxBorderElectric),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = null,
                        tint = VxCyanPulse,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("View Map", color = VxWhite, maxLines = 1)
                }
                Button(
                    onClick = onBookNow,
                    enabled = canBook,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("book_now_${machine.code}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VxElectricBlue,
                        contentColor = VxVoidBlack,
                        disabledContainerColor = VxOfflineGreyBg,
                        disabledContentColor = VxOfflineGrey,
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = if (canBook) "Book Now" else if (machine.statusEnum != MachineStatus.ONLINE) "Offline" else "Full",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun QrCodeCanvas(
    payload: String,
    modifier: Modifier = Modifier,
) {
    val matrix = remember(payload) { VoltXnesUtils.buildDemoQrMatrix(payload, size = 25) }
    Surface(
        color = VxWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, VxElectricBlue),
        modifier = modifier,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
        ) {
            val n = matrix.size
            val cellW = size.width / n
            val cellH = size.height / n
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (matrix[r][c]) {
                        drawRoundRect(
                            color = Color(0xFF050A18),
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW * 1.02f, cellH * 1.02f),
                            cornerRadius = CornerRadius(cellW * 0.14f, cellH * 0.14f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive nationwide India map canvas supporting pan/zoom, state grid overlay,
 * user GPS dot, and tappable green/red/grey VoltXnes machine pins.
 */
@Composable
fun IndiaLiveMapCanvas(
    machines: List<MachineWithDistance>,
    selectedMachineId: String?,
    userLat: Double,
    userLng: Double,
    onSelectMachine: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // India outline polygon (lat, lon) simplified accurately for clean nationwide visualization
    val indiaOutline = remember {
        listOf(
            35.5 to 74.5, 34.4 to 77.2, 33.2 to 79.4, 31.8 to 79.2, 30.2 to 80.5,
            28.8 to 80.2, 27.9 to 82.0, 27.4 to 84.5, 26.8 to 87.8, 27.8 to 88.8,
            27.6 to 91.6, 28.4 to 94.8, 27.6 to 97.2, 25.8 to 95.3, 24.4 to 94.4,
            22.4 to 93.0, 24.6 to 92.0, 25.2 to 89.8, 22.8 to 89.0, 21.6 to 87.6,
            19.8 to 85.8, 17.6 to 83.3, 15.8 to 81.2, 13.1 to 80.3, 10.3 to 79.8,
            8.1 to 77.5, 9.6 to 76.2, 12.8 to 74.8, 15.4 to 73.8, 19.0 to 72.8,
            21.2 to 72.6, 20.8 to 70.9, 22.3 to 69.0, 23.8 to 68.4, 24.8 to 70.8,
            27.1 to 70.1, 29.8 to 73.9, 32.3 to 74.6, 34.0 to 73.8,
        )
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var lastCanvasSize by remember { mutableStateOf(Size.Zero) }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 3.8f)
        val maxPan = (scale - 1f) * 320f
        panX = (panX + panChange.x).coerceIn(-maxPan, maxPan)
        panY = (panY + panChange.y).coerceIn(-maxPan, maxPan)
    }

    fun project(lat: Double, lon: Double, w: Float, h: Float): Offset {
        val minLon = 66.8
        val maxLon = 98.4
        val minLat = 6.8
        val maxLat = 36.8
        val padX = w * 0.06f
        val padY = h * 0.06f
        val usableW = w - padX * 2f
        val usableH = h - padY * 2f
        val x = padX + ((lon - minLon) / (maxLon - minLon)).toFloat() * usableW
        val y = padY + (1f - ((lat - minLat) / (maxLat - minLat)).toFloat()) * usableH
        return Offset(x, y)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0C1D3E), VxDeepNavy, VxVoidBlack),
                )
            )
            .border(1.dp, VxBorderElectric.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .transformable(state = transformState)
            .pointerInput(machines, scale, panX, panY) {
                detectTapGestures { tap ->
                    if (lastCanvasSize == Size.Zero) return@detectTapGestures
                    val cx = lastCanvasSize.width / 2f
                    val cy = lastCanvasSize.height / 2f
                    var bestId: String? = null
                    var bestDist = 54f
                    machines.forEach { item ->
                        val base = project(item.machine.latitude, item.machine.longitude, lastCanvasSize.width, lastCanvasSize.height)
                        val sx = (base.x - cx) * scale + cx + panX
                        val sy = (base.y - cy) * scale + cy + panY
                        val dist = hypot(tap.x - sx, tap.y - sy)
                        if (dist < bestDist) {
                            bestDist = dist
                            bestId = item.machine.id
                        }
                    }
                    if (bestId != null) onSelectMachine(bestId!!)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            lastCanvasSize = size
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Subtle radar lat/lon grid
            val gridColor = Color(0xFF1A315A).copy(alpha = 0.45f)
            for (i in 1..7) {
                val gx = w * (i / 8f)
                val gy = h * (i / 8f)
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            }

            withTransform({
                translate(left = panX, top = panY)
                scale(scaleX = scale, scaleY = scale, pivot = Offset(cx, cy))
            }) {
                // India silhouette path
                val path = Path().apply {
                    indiaOutline.forEachIndexed { idx, (lat, lon) ->
                        val pt = project(lat, lon, w, h)
                        if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF132A54), Color(0xFF0B1A38)),
                    ),
                )
                drawPath(
                    path = path,
                    color = VxElectricBlue.copy(alpha = 0.65f),
                    style = Stroke(width = 2.6f / scale, join = StrokeJoin.Round),
                )

                // User GPS dot
                val userPt = project(userLat, userLng, w, h)
                drawCircle(VxCyanPulse.copy(alpha = 0.25f), radius = 16f / scale, center = userPt)
                drawCircle(VxCyanPulse, radius = 6.5f / scale, center = userPt)
                drawCircle(VxWhite, radius = 2.5f / scale, center = userPt)

                // Station pins
                machines.forEach { item ->
                    val m = item.machine
                    val pt = project(m.latitude, m.longitude, w, h)
                    val isSelected = m.id == selectedMachineId
                    val pinColor = when {
                        m.statusEnum != MachineStatus.ONLINE -> VxOfflineGrey
                        m.liveAvailableCount > 0 -> VxAvailableGreen
                        else -> VxOccupiedRed
                    }
                    val radius = (if (isSelected) 12.5f else 9f) / scale
                    if (isSelected) {
                        drawCircle(pinColor.copy(alpha = 0.30f), radius = 24f / scale, center = pt)
                        drawCircle(VxWhite, radius = radius + 3f / scale, center = pt, style = Stroke(width = 2f / scale))
                    }
                    drawCircle(pinColor.copy(alpha = 0.22f), radius = radius * 1.65f, center = pt)
                    drawCircle(pinColor, radius = radius, center = pt)
                    drawCircle(VxVoidBlack, radius = radius * 0.38f, center = pt)
                }
            }
        }

        // Top legend chips overlay
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MapLegendChip("Open", VxAvailableGreen)
            MapLegendChip("Full", VxOccupiedRed)
            MapLegendChip("Offline", VxOfflineGrey)
        }

        Surface(
            color = VxVoidBlack.copy(alpha = 0.72f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
        ) {
            Text(
                text = "PINCH TO ZOOM • INDIA LIVE GRID",
                style = MaterialTheme.typography.labelSmall,
                color = VxTextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        // Reset zoom button when zoomed
        if (scale > 1.05f || panX != 0f || panY != 0f) {
            Surface(
                color = VxSurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, VxBorderElectric),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clickable {
                        scale = 1f
                        panX = 0f
                        panY = 0f
                    },
            ) {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelSmall,
                    color = VxCyanPulse,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun MapLegendChip(label: String, color: Color) {
    Surface(
        color = VxVoidBlack.copy(alpha = 0.78f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(color))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = VxWhite,
                fontSize = 10.sp,
                fontFamily = JetBrainsMonoFontFamily,
            )
        }
    }
}
