package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.ChargingMachine
import com.example.ui.components.MachineStatusPill
import com.example.ui.components.SimulationModeBadge
import com.example.ui.theme.VxBorderElectric
import com.example.ui.theme.VxBorderSubtle
import com.example.ui.theme.VxCyanPulse
import com.example.ui.theme.VxElectricBlue
import com.example.ui.theme.VxSurfaceCard
import com.example.ui.theme.VxSurfaceElevated
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite

@Composable
fun ScanQrScreen(
    machines: List<ChargingMachine>,
    onCodeSubmitted: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }
    var manualCode by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Scan Station QR",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VxWhite,
                    )
                    Text(
                        text = "Point at the QR panel on any VoltXnes tower",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxTextSecondary,
                    )
                }
                SimulationModeBadge("CAMERA + CODE")
            }
        }

        // CameraX Preview Reticle
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3.4f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(VxSurfaceCard)
                    .border(1.5.dp, VxBorderElectric, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (hasCameraPermission) {
                    val previewView = remember { PreviewView(context) }
                    DisposableEffect(lifecycleOwner) {
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        val executor = ContextCompat.getMainExecutor(context)
                        cameraProviderFuture.addListener({
                            runCatching {
                                val provider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                )
                            }
                        }, executor)
                        onDispose {
                            runCatching { cameraProviderFuture.get().unbindAll() }
                        }
                    }
                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(VxSurfaceElevated),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Camera permission needed",
                                tint = VxCyanPulse,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Text(
                            text = "Enable Camera Preview",
                            style = MaterialTheme.typography.titleMedium,
                            color = VxWhite,
                        )
                        Text(
                            text = "Grant camera access to scan VoltXnes kiosk QR codes, or enter a station ID below.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VxTextSecondary,
                        )
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VxElectricBlue,
                                contentColor = VxVoidBlack,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("scan_enable_camera_button"),
                        ) {
                            Text("Allow Camera", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Target Reticle Overlay
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .border(2.dp, VxCyanPulse.copy(alpha = 0.85f), RoundedCornerShape(20.dp)),
                )
            }
        }

        // Manual Machine ID Entry
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                border = BorderStroke(1.dp, VxBorderSubtle),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Enter Machine ID Manually",
                        style = MaterialTheme.typography.titleMedium,
                        color = VxWhite,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = manualCode,
                            onValueChange = { manualCode = it.uppercase() },
                            placeholder = { Text("e.g. VX-001", color = VxTextSecondary) },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = VxCyanPulse) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VxElectricBlue,
                                unfocusedBorderColor = VxBorderSubtle,
                                focusedTextColor = VxWhite,
                                unfocusedTextColor = VxWhite,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scan_manual_code_input"),
                        )
                        Button(
                            onClick = { onCodeSubmitted(manualCode) },
                            enabled = manualCode.trim().isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VxElectricBlue,
                                contentColor = VxVoidBlack,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("scan_submit_code_button"),
                        ) {
                            Text("Open", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Tap Simulated QR Codes
        item {
            Text(
                text = "Simulate Station QR Scan",
                style = MaterialTheme.typography.titleMedium,
                color = VxWhite,
            )
            Text(
                text = "Tap any station below to simulate scanning its kiosk QR plaque.",
                style = MaterialTheme.typography.bodyMedium,
                color = VxTextSecondary,
            )
        }

        items(machines.take(6), key = { it.id }) { m ->
            Surface(
                color = VxSurfaceCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VxBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCodeSubmitted(m.code) }
                    .testTag("sim_qr_${m.code}"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = VxElectricBlue,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(m.code, style = MaterialTheme.typography.labelMedium, color = VxCyanPulse)
                            Text(m.name, style = MaterialTheme.typography.bodyLarge, color = VxWhite)
                        }
                    }
                    MachineStatusPill(m)
                }
            }
        }
    }
}
