package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.UiState
import com.example.data.VoltXnesRepository
import com.example.data.VoltXnesUtils
import com.example.ui.AppOverlay
import com.example.ui.AppTab
import com.example.ui.VoltXnesViewModel
import com.example.ui.screens.ActiveSessionScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingConfirmScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.ExploreMapScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToUseScreen
import com.example.ui.screens.LockerReadyScreen
import com.example.ui.screens.PaymentCheckoutScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReceiptScreen
import com.example.ui.screens.ScanQrScreen
import com.example.ui.screens.StationDetailScreen
import com.example.ui.screens.SupportCenterScreen
import com.example.ui.theme.VoltXnesTheme
import com.example.ui.theme.VxCyanPulse
import com.example.ui.theme.VxDeepNavy
import com.example.ui.theme.VxElectricBlue
import com.example.ui.theme.VxElectricBlueContainer
import com.example.ui.theme.VxOccupiedRedBg
import com.example.ui.theme.VxSurfaceElevated
import com.example.ui.theme.VxTextSecondary
import com.example.ui.theme.VxVoidBlack
import com.example.ui.theme.VxWhite
import com.google.android.gms.location.LocationServices
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoltXnesTheme {
                VoltXnesRoot()
            }
        }
    }
}

@Composable
private fun VoltXnesRoot() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            VoltXnesAuthenticatedApp(user = user)
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun VoltXnesAuthenticatedApp(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: VoltXnesViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                VoltXnesViewModel(
                    repository = VoltXnesRepository(db),
                    currentUserId = user.uid,
                    currentUserEmail = user.email.orEmpty(),
                    currentUserName = user.displayName.orEmpty(),
                    currentUserPhoto = user.photoUrl?.toString().orEmpty(),
                    isEmailVerified = user.isEmailVerified,
                )
            }
        },
    )

    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val overlay by vm.currentOverlay.collectAsStateWithLifecycle()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val machinesState by vm.machinesState.collectAsStateWithLifecycle()
    val machinesWithDistance by vm.machinesWithDistance.collectAsStateWithLifecycle()
    val pricingPlansState by vm.pricingPlansState.collectAsStateWithLifecycle()
    val adCampaignsState by vm.adCampaignsState.collectAsStateWithLifecycle()
    val bookingsState by vm.bookingsState.collectAsStateWithLifecycle()
    val supportTicketsState by vm.supportTicketsState.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val focusedMapMachineId by vm.focusedMapMachineId.collectAsStateWithLifecycle()
    val userLat by vm.userLat.collectAsStateWithLifecycle()
    val userLng by vm.userLng.collectAsStateWithLifecycle()
    val hasLocationFix by vm.hasLocationFix.collectAsStateWithLifecycle()
    val nowMillis by vm.nowMillis.collectAsStateWithLifecycle()
    val rawPins by vm.sessionRawPins.collectAsStateWithLifecycle()
    val pendingOtp by vm.pendingOtpCode.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val banner by vm.banner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(banner) {
        banner?.let {
            snackbarHostState.showSnackbar(it.text)
            vm.clearBanner()
        }
    }

    val fetchLocation: () -> Unit = {
        runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    vm.updateLocation(loc.latitude, loc.longitude)
                    vm.postBanner("GPS location updated")
                } else {
                    vm.postBanner("GPS fix unavailable on device; using India hub reference.")
                }
            }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchLocation()
        else vm.postBanner("Location denied — showing stations from Mumbai hub.")
    }

    val requestLocationWithPermission: () -> Unit = {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) fetchLocation()
        else locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    // Attempt auto-location fetch once if permission already granted
    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) fetchLocation()
    }

    val profile = (profileState as? UiState.Success)?.data
    val machines = (machinesState as? UiState.Success)?.data ?: VoltXnesUtils.simulatedSeedMachines
    val plans = (pricingPlansState as? UiState.Success)?.data ?: VoltXnesUtils.defaultPricingPlans
    val ads = (adCampaignsState as? UiState.Success)?.data ?: VoltXnesUtils.defaultAdCampaigns
    val bookings = (bookingsState as? UiState.Success)?.data ?: emptyList()
    val tickets = (supportTicketsState as? UiState.Success)?.data ?: emptyList()

    val showBottomChrome = overlay is AppOverlay.None

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VxVoidBlack),
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = VxVoidBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (banner?.isError == true) VxOccupiedRedBg else VxSurfaceElevated,
                        contentColor = VxWhite,
                    )
                }
            },
            bottomBar = {
                if (showBottomChrome && !useRail) {
                    NavigationBar(containerColor = VxDeepNavy, tonalElevation = 0.dp) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = VxCyanPulse,
                                    selectedTextColor = VxCyanPulse,
                                    unselectedIconColor = VxTextSecondary,
                                    unselectedTextColor = VxTextSecondary,
                                    indicatorColor = VxElectricBlueContainer,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showBottomChrome && useRail) {
                    NavigationRail(containerColor = VxDeepNavy) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VxCyanPulse,
                                    selectedTextColor = VxCyanPulse,
                                    unselectedIconColor = VxTextSecondary,
                                    unselectedTextColor = VxTextSecondary,
                                    indicatorColor = VxElectricBlueContainer,
                                ),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp)) {
                        when (val ov = overlay) {
                            AppOverlay.None -> {
                                when (selectedTab) {
                                    AppTab.HOME -> HomeScreen(
                                        userName = profile?.displayName ?: user.displayName.orEmpty(),
                                        hasLocationFix = hasLocationFix,
                                        machinesWithDistance = machinesWithDistance,
                                        activeBookings = bookings,
                                        adCampaigns = ads,
                                        nowMillis = nowMillis,
                                        onRequestLocation = requestLocationWithPermission,
                                        onOpenMap = { vm.selectTab(AppTab.MAP) },
                                        onOpenScan = { vm.selectTab(AppTab.SCAN) },
                                        onOpenHowToUse = { vm.openOverlay(AppOverlay.HowToUse(null)) },
                                        onOpenSupport = { vm.openOverlay(AppOverlay.SupportCenter) },
                                        onOpenStationDetail = { vm.openOverlay(AppOverlay.StationDetail(it)) },
                                        onViewOnMap = { vm.viewStationOnMap(it) },
                                        onOpenActiveSession = { vm.openOverlay(AppOverlay.ActiveSession(it)) },
                                    )

                                    AppTab.MAP -> ExploreMapScreen(
                                        machinesWithDistance = machinesWithDistance,
                                        searchQuery = searchQuery,
                                        selectedCategory = selectedCategory,
                                        focusedMachineId = focusedMapMachineId,
                                        userLat = userLat,
                                        userLng = userLng,
                                        onSearchChange = vm::setSearchQuery,
                                        onCategorySelect = vm::setCategoryFilter,
                                        onRequestLocation = requestLocationWithPermission,
                                        onOpenStationDetail = { vm.openOverlay(AppOverlay.StationDetail(it)) },
                                    )

                                    AppTab.SCAN -> ScanQrScreen(
                                        machines = machines,
                                        onCodeSubmitted = vm::handleScannedCode,
                                    )

                                    AppTab.BOOKINGS -> BookingsScreen(
                                        bookings = bookings,
                                        nowMillis = nowMillis,
                                        onOpenActiveSession = { vm.openOverlay(AppOverlay.ActiveSession(it)) },
                                        onOpenReceipt = { vm.openOverlay(AppOverlay.Receipt(it)) },
                                        onExploreStations = { vm.selectTab(AppTab.MAP) },
                                    )

                                    AppTab.PROFILE -> ProfileScreen(
                                        profile = profile,
                                        fallbackName = user.displayName.orEmpty(),
                                        fallbackEmail = user.email.orEmpty(),
                                        fallbackPhoto = user.photoUrl?.toString().orEmpty(),
                                        bookingsCount = bookings.size,
                                        isAdmin = vm.isAdmin,
                                        pendingOtpCode = pendingOtp,
                                        isBusy = isBusy,
                                        onRequestOtp = vm::requestSimulatedOtp,
                                        onSaveProfile = vm::saveProfile,
                                        onOpenSupport = { vm.openOverlay(AppOverlay.SupportCenter) },
                                        onOpenHowToUse = { vm.openOverlay(AppOverlay.HowToUse(null)) },
                                        onOpenAdmin = { vm.openOverlay(AppOverlay.AdminDashboard) },
                                        onSignOut = { signOutUser(credentialManager, scope) },
                                    )
                                }
                            }

                            is AppOverlay.StationDetail -> {
                                val machine = vm.findMachineById(ov.machineId) ?: machines.first()
                                val dist = VoltXnesUtils.distanceKm(userLat, userLng, machine.latitude, machine.longitude)
                                StationDetailScreen(
                                    machine = machine,
                                    distanceKm = dist,
                                    onBack = vm::popOverlay,
                                    onOpenHowToUse = { vm.openOverlay(AppOverlay.HowToUse(machine.id)) },
                                    onProceedWithSlot = { slot -> vm.openOverlay(AppOverlay.BookingConfirm(machine.id, slot)) },
                                )
                            }

                            is AppOverlay.HowToUse -> HowToUseScreen(onBack = vm::popOverlay)

                            is AppOverlay.BookingConfirm -> {
                                val machine = vm.findMachineById(ov.machineId) ?: machines.first()
                                BookingConfirmScreen(
                                    machine = machine,
                                    slotNumber = ov.slotNumber,
                                    plans = plans,
                                    onBack = vm::popOverlay,
                                    onProceedToPayment = { plan ->
                                        vm.openOverlay(AppOverlay.PaymentCheckout(machine.id, ov.slotNumber, plan))
                                    },
                                )
                            }

                            is AppOverlay.PaymentCheckout -> {
                                val machine = vm.findMachineById(ov.machineId) ?: machines.first()
                                PaymentCheckoutScreen(
                                    machine = machine,
                                    slotNumber = ov.slotNumber,
                                    plan = ov.plan,
                                    isBusy = isBusy,
                                    onBack = vm::popOverlay,
                                    onConfirmSimulatedPayment = { method ->
                                        vm.confirmSimulatedPayment(machine, ov.slotNumber, ov.plan, method)
                                    },
                                )
                            }

                            is AppOverlay.LockerReady -> {
                                val booking = vm.findBookingById(ov.bookingId)
                                if (booking != null) {
                                    LockerReadyScreen(
                                        booking = booking,
                                        rawPin = rawPins[booking.id],
                                        onStartTimer = {
                                            vm.popOverlay()
                                            vm.openOverlay(AppOverlay.ActiveSession(booking.id))
                                        },
                                        onBackHome = {
                                            vm.popToRoot()
                                            vm.selectTab(AppTab.BOOKINGS)
                                        },
                                    )
                                } else {
                                    vm.popToRoot()
                                }
                            }

                            is AppOverlay.ActiveSession -> {
                                val booking = vm.findBookingById(ov.bookingId)
                                if (booking != null) {
                                    ActiveSessionScreen(
                                        booking = booking,
                                        rawPin = rawPins[booking.id],
                                        nowMillis = nowMillis,
                                        isBusy = isBusy,
                                        onBack = vm::popOverlay,
                                        onExtend = { mins, inr -> vm.extendSession(booking, mins, inr) },
                                        onVerifyPinAndUnlock = { pin ->
                                            vm.verifyPinAndRetrieve(booking, pin) {
                                                vm.popToRoot()
                                                vm.selectTab(AppTab.BOOKINGS)
                                            }
                                        },
                                        onOpenReceipt = { vm.openOverlay(AppOverlay.Receipt(booking.id)) },
                                    )
                                } else {
                                    vm.popOverlay()
                                }
                            }

                            is AppOverlay.Receipt -> {
                                val booking = vm.findBookingById(ov.bookingId)
                                if (booking != null) {
                                    ReceiptScreen(booking = booking, onBack = vm::popOverlay)
                                } else {
                                    vm.popOverlay()
                                }
                            }

                            AppOverlay.SupportCenter -> SupportCenterScreen(
                                tickets = tickets,
                                isBusy = isBusy,
                                onBack = vm::popOverlay,
                                onSubmitTicket = vm::submitSupportTicket,
                            )

                            AppOverlay.AdminDashboard -> AdminDashboardScreen(
                                machines = machines,
                                bookings = bookings,
                                pricingPlans = plans,
                                adCampaigns = ads,
                                tickets = tickets,
                                onBack = vm::popOverlay,
                                onSeedCatalog = vm::adminSeedDemoCatalog,
                                onToggleMachineStatus = vm::adminToggleMachineStatus,
                                onCycleSlot = vm::adminCycleSlotStatus,
                                onSaveMachine = vm::adminSaveMachine,
                                onDeleteMachine = vm::adminDeleteMachine,
                                onUpdatePricing = vm::adminUpdatePricingPlan,
                                onSaveAd = vm::adminSaveAdCampaign,
                                onResolveTicket = vm::adminResolveTicket,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.MAP -> if (selected) Icons.Rounded.Map else Icons.Outlined.Map
    AppTab.SCAN -> if (selected) Icons.Rounded.QrCodeScanner else Icons.Outlined.QrCodeScanner
    AppTab.BOOKINGS -> if (selected) Icons.Rounded.ConfirmationNumber else Icons.Outlined.ConfirmationNumber
    AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}
