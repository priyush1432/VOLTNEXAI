package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.SupportTicket
import com.example.data.TicketCategory
import com.example.data.TicketStatus
import com.example.data.UserProfile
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
import com.example.ui.theme.VxSurfaceCard
import com.example.ui.theme.VxSurfaceElevated
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    fallbackName: String,
    fallbackEmail: String,
    fallbackPhoto: String,
    bookingsCount: Int,
    isAdmin: Boolean,
    pendingOtpCode: String?,
    isBusy: Boolean,
    onRequestOtp: (String) -> Unit,
    onSaveProfile: (String, String, String?, String, String?) -> Unit,
    onOpenSupport: () -> Unit,
    onOpenHowToUse: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
) {
    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: fallbackName) }
    var phone by remember(profile?.phoneNumber) { mutableStateOf(profile?.phoneNumber.orEmpty()) }
    var otpInput by remember { mutableStateOf("") }
    var city by remember(profile?.preferredCity) { mutableStateOf(profile?.preferredCity ?: "Mumbai") }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) pickedPhotoUri = uri.toString()
    }

    val shownPhoto = pickedPhotoUri ?: profile?.photoUri?.takeIf { it.isNotBlank() } ?: fallbackPhoto

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Profile & Account", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
                SimulationModeBadge("OTP DEMO")
            }
        }

        // User Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                border = BorderStroke(1.dp, VxBorderElectric.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(VxElectricBlueContainer)
                            .border(2.dp, VxElectricBlue, CircleShape)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (shownPhoto.isNotBlank()) {
                            AsyncImage(
                                model = shownPhoto,
                                contentDescription = "User profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(32.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(name.ifBlank { "VoltXnes Member" }, style = MaterialTheme.typography.titleLarge, color = VxWhite)
                        Text(profile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("$bookingsCount Bookings", style = MaterialTheme.typography.labelSmall, color = VxCyanPulse)
                            if (profile?.phoneVerified == true) {
                                Surface(color = VxAvailableGreenBg, shape = RoundedCornerShape(999.dp)) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = VxAvailableGreen, modifier = Modifier.size(11.dp))
                                        Text("MOBILE VERIFIED", style = MaterialTheme.typography.labelSmall, color = VxAvailableGreen)
                                    }
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Change avatar", tint = VxCyanPulse)
                    }
                }
            }
        }

        // Editable Profile & Simulated OTP
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                border = BorderStroke(1.dp, VxBorderSubtle),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Account Details & Mobile Verification", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        colors = fieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Preferred City") },
                        singleLine = true,
                        colors = fieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                            label = { Text("Mobile (+91)") },
                            leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = VxCyanPulse) },
                            singleLine = true,
                            colors = fieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("profile_phone_input"),
                        )
                        OutlinedButton(
                            onClick = { onRequestOtp(phone) },
                            border = BorderStroke(1.dp, VxBorderElectric),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(54.dp).testTag("profile_send_otp_button"),
                        ) {
                            Text("Send OTP", color = VxCyanPulse)
                        }
                    }
                    if (pendingOtpCode != null) {
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6) },
                            label = { Text("Enter 6-Digit Simulated OTP") },
                            supportingText = { Text("Demo OTP shown in alert banner (no real SMS sent)", color = VxTextSecondary) },
                            singleLine = true,
                            colors = fieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("profile_otp_input"),
                        )
                    }
                    Button(
                        onClick = {
                            onSaveProfile(name, phone, otpInput.ifBlank { null }, city, pickedPhotoUri)
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_save_button"),
                    ) {
                        Text("Save Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick Tools
        item {
            if (isAdmin) {
                Surface(
                    color = VxElectricBlueContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, VxElectricBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAdmin() }
                        .testTag("profile_open_admin_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(26.dp))
                            Column {
                                Text("Admin Console & Ad Network", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                                Text("Manage machines, slots, pricing, ads & tickets", style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                            }
                        }
                        Text("Open →", color = VxCyanPulse, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileMenuTile(Icons.Rounded.SupportAgent, "Support & Safety Center", "Locker rescue, refunds & fault reports", onOpenSupport, "profile_support_button")
                ProfileMenuTile(Icons.Rounded.HelpOutline, "How to Use VoltXnes", "6-step charging & PIN guide", onOpenHowToUse, "profile_howto_button")
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, VxOccupiedRed.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_logout_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = VxOccupiedRed)
                Spacer(Modifier.width(8.dp))
                Text("Log Out", color = VxOccupiedRed, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SupportCenterScreen(
    tickets: List<SupportTicket>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitTicket: (TicketCategory, String, String, String, String) -> Unit,
) {
    BackHandler { onBack() }
    var category by remember { mutableStateOf(TicketCategory.LOCKER_ISSUE) }
    var machineCode by remember { mutableStateOf("") }
    var bookingCode by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val faqs = listOf(
        "What if a locker fails to open?" to "Submit a 'Locker Not Opening' ticket below with your booking ID. Admin verifies identity and triggers a secure remote release command.",
        "Is my mobile number used as the locker PIN?" to "Never. Every booking generates a unique temporary 6-digit PIN stored as a SHA-256 hash that expires after retrieval.",
        "Are payments charged right now?" to "No. This build runs in Simulation Mode. Production deployments verify payments strictly through server-side Razorpay webhooks.",
    )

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
                Text("Support & Safety", style = MaterialTheme.typography.headlineMedium, color = VxWhite)
            }
        }
        item {
            Surface(
                color = VxOccupiedRedBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VxOccupiedRed.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Emergency Locker Rescue", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                    Text("24x7 Safety Desk (India): 1800-000-VOLT (Demo Placeholder). Submit a ticket below for verified unlock assistance.", style = MaterialTheme.typography.bodyMedium, color = VxWhite.copy(alpha = 0.9f))
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VxSurfaceCard),
                border = BorderStroke(1.dp, VxBorderSubtle),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Report an Issue or Refund Request", style = MaterialTheme.typography.titleMedium, color = VxWhite)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TicketCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VxElectricBlueContainer,
                                    selectedLabelColor = VxCyanPulse,
                                ),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = machineCode,
                            onValueChange = { machineCode = it.uppercase() },
                            label = { Text("Machine ID") },
                            placeholder = { Text("VX-001") },
                            singleLine = true,
                            colors = fieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = bookingCode,
                            onValueChange = { bookingCode = it.uppercase() },
                            label = { Text("Booking ID") },
                            placeholder = { Text("Optional") },
                            singleLine = true,
                            colors = fieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        colors = fieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("support_subject_input"),
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Describe the issue") },
                        minLines = 3,
                        colors = fieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("support_desc_input"),
                    )
                    Button(
                        onClick = {
                            onSubmitTicket(category, machineCode, bookingCode, subject, description)
                            subject = ""
                            description = ""
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VxElectricBlue, contentColor = VxVoidBlack),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("support_submit_button"),
                    ) {
                        Text("Submit Ticket", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (tickets.isNotEmpty()) {
            item { Text("Your Tickets (${tickets.size})", style = MaterialTheme.typography.titleLarge, color = VxWhite) }
            items(tickets, key = { it.id }) { t ->
                Surface(
                    color = VxSurfaceCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, VxBorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(t.categoryEnum.label, style = MaterialTheme.typography.labelSmall, color = VxCyanPulse)
                            Text(
                                t.statusEnum.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (t.statusEnum == TicketStatus.RESOLVED) VxAvailableGreen else VxElectricBlue,
                            )
                        }
                        Text(t.subject, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                        Text(t.description, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                        if (t.adminNote.isNotBlank()) {
                            Text("Support Note: ${t.adminNote}", style = MaterialTheme.typography.bodyMedium, color = VxAvailableGreen)
                        }
                    }
                }
            }
        }

        item { Text("Frequently Asked Questions", style = MaterialTheme.typography.titleLarge, color = VxWhite) }
        items(faqs) { (q, a) ->
            Surface(
                color = VxSurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(q, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                    Text(a, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        color = VxSurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, VxBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(VxSurfaceElevated),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = VxCyanPulse, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = VxWhite)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = VxTextSecondary)
                }
            }
            Text("›", color = VxTextSecondary, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
internal fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = VxElectricBlue,
    unfocusedBorderColor = VxBorderSubtle,
    focusedTextColor = VxWhite,
    unfocusedTextColor = VxWhite,
    focusedLabelColor = VxCyanPulse,
    unfocusedLabelColor = VxTextSecondary,
)
