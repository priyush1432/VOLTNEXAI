package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.SimulationModeBadge
import com.example.ui.components.VoltXnesTriangleLogo
import com.example.ui.theme.VxBorderElectric
import com.example.ui.theme.VxCyanPulse
import com.example.ui.theme.VxDeepNavy
import com.example.ui.theme.VxElectricBlue
import com.example.ui.theme.VxOccupiedRed
import com.example.ui.theme.VxOccupiedRedBg
import com.example.ui.theme.VxSurfaceCard
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1736), VxDeepNavy, VxVoidBlack),
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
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
                            text = "VoltXnes",
                            style = MaterialTheme.typography.titleLarge,
                            color = VxWhite,
                        )
                        Text(
                            text = "INDIA NETWORK",
                            style = MaterialTheme.typography.labelSmall,
                            color = VxCyanPulse,
                        )
                    }
                }
                SimulationModeBadge()
            }

            // Original triangular 3-sided kiosk product hero
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .aspectRatio(3f / 3.6f)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, VxBorderElectric.copy(alpha = 0.65f), RoundedCornerShape(26.dp)),
            ) {
                LocalArtworkImage(
                    drawableRes = R.drawable.img_voltxnes_kiosk,
                    contentDescription = "VoltXnes triangular three-sided charging kiosk with dual screens and 10 lockers",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.55f to Color.Transparent,
                                1f to VxVoidBlack.copy(alpha = 0.88f),
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                ) {
                    Text(
                        text = "3-Sided Smart Charging Tower",
                        style = MaterialTheme.typography.labelMedium,
                        color = VxCyanPulse,
                    )
                    Text(
                        text = "10 Secure Lockers • Dual Ad Screens",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxWhite.copy(alpha = 0.9f),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Powering Phones.\nPowering Brands.",
                    style = MaterialTheme.typography.headlineLarge,
                    color = VxWhite,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Find India's nearest VoltXnes tower, reserve a locked charging slot, pay via UPI QR, and unlock with a temporary 6-digit PIN.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = VxTextSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuthHighlightPill(Icons.Rounded.Map, "All India\nMap", Modifier.weight(1f))
                AuthHighlightPill(Icons.Rounded.QrCodeScanner, "UPI QR\nInstant", Modifier.weight(1f))
                AuthHighlightPill(Icons.Rounded.Lock, "Hashed\n6-Digit PIN", Modifier.weight(1f))
            }

            if (errorMessage != null) {
                Surface(
                    color = VxOccupiedRedBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, VxOccupiedRed.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VxOccupiedRed,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isLoading = false },
                    )
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VxElectricBlue,
                    contentColor = VxVoidBlack,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = VxVoidBlack,
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Connecting to Google…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Sign in with Google",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Text(
                text = "Simulated stations, locker locks & UPI webhooks run in Demo Mode until hardware IoT controllers are paired. Verify mobile OTP inside Profile after sign-in.",
                style = MaterialTheme.typography.bodyMedium,
                color = VxTextSecondary.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun AuthHighlightPill(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Surface(
        color = VxSurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = VxCyanPulse,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = VxWhite,
                textAlign = TextAlign.Center,
            )
        }
    }
}
