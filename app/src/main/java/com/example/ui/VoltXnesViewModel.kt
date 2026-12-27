package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdCampaign
import com.example.data.ChargingBooking
import com.example.data.ChargingMachine
import com.example.data.MachineCategory
import com.example.data.MachineStatus
import com.example.data.MachineWithDistance
import com.example.data.PaymentMethod
import com.example.data.PricingPlan
import com.example.data.SessionStatus
import com.example.data.SlotStatus
import com.example.data.SupportTicket
import com.example.data.TicketCategory
import com.example.data.TicketStatus
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VoltXnesRepository
import com.example.data.VoltXnesUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    HOME("Home"),
    MAP("Explore Map"),
    SCAN("Scan QR"),
    BOOKINGS("My Bookings"),
    PROFILE("Profile"),
}

sealed interface AppOverlay {
    data object None : AppOverlay
    data class StationDetail(val machineId: String) : AppOverlay
    data class HowToUse(val machineId: String?) : AppOverlay
    data class BookingConfirm(val machineId: String, val slotNumber: Int) : AppOverlay
    data class PaymentCheckout(val machineId: String, val slotNumber: Int, val plan: PricingPlan) : AppOverlay
    data class LockerReady(val bookingId: String) : AppOverlay
    data class ActiveSession(val bookingId: String) : AppOverlay
    data class Receipt(val bookingId: String) : AppOverlay
    data object SupportCenter : AppOverlay
    data object AdminDashboard : AppOverlay
}

data class BannerMessage(
    val text: String,
    val isError: Boolean = false,
)

class VoltXnesViewModel(
    private val repository: VoltXnesRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserName: String,
    val currentUserPhoto: String,
    val isEmailVerified: Boolean,
) : ViewModel() {

    val isAdmin: Boolean =
        isEmailVerified && currentUserEmail.equals(VoltXnesUtils.ADMIN_EMAIL, ignoreCase = true)

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _overlayStack = MutableStateFlow<List<AppOverlay>>(emptyList())
    val currentOverlay: StateFlow<AppOverlay> = _overlayStack
        .map { it.lastOrNull() ?: AppOverlay.None }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppOverlay.None)

    private val _userLat = MutableStateFlow(VoltXnesUtils.DEFAULT_LAT)
    val userLat: StateFlow<Double> = _userLat.asStateFlow()

    private val _userLng = MutableStateFlow(VoltXnesUtils.DEFAULT_LNG)
    val userLng: StateFlow<Double> = _userLng.asStateFlow()

    private val _hasLocationFix = MutableStateFlow(false)
    val hasLocationFix: StateFlow<Boolean> = _hasLocationFix.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<MachineCategory?>(null)
    val selectedCategory: StateFlow<MachineCategory?> = _selectedCategory.asStateFlow()

    private val _focusedMapMachineId = MutableStateFlow<String?>(null)
    val focusedMapMachineId: StateFlow<String?> = _focusedMapMachineId.asStateFlow()

    private val _banner = MutableStateFlow<BannerMessage?>(null)
    val banner: StateFlow<BannerMessage?> = _banner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    // In-memory raw temporary locker PINs keyed by bookingId (never stored plaintext in Firestore!)
    private val _sessionRawPins = MutableStateFlow<Map<String, String>>(emptyMap())
    val sessionRawPins: StateFlow<Map<String, String>> = _sessionRawPins.asStateFlow()

    // Track alert milestones already shown for each active booking
    private val shownFiveMinAlerts = mutableSetOf<String>()
    private val shownCompleteAlerts = mutableSetOf<String>()

    // Simulated OTP state for optional mobile number verification
    private val _pendingOtpCode = MutableStateFlow<String?>(null)
    val pendingOtpCode: StateFlow<String?> = _pendingOtpCode.asStateFlow()

    private var tickerJob: Job? = null

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> unwrapFlowError(error, "profile")?.let { emit(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val machinesState: StateFlow<UiState<List<ChargingMachine>>> =
        repository.observeMachines(includeInactiveForAdmin = isAdmin)
            .map<List<ChargingMachine>, UiState<List<ChargingMachine>>> { list ->
                if (list.isEmpty()) UiState.Success(VoltXnesUtils.simulatedSeedMachines) else UiState.Success(list)
            }
            .catch { error -> unwrapFlowError(error, "machines")?.let { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val machinesWithDistance: StateFlow<List<MachineWithDistance>> = combine(
        machinesState,
        _userLat,
        _userLng,
    ) { state, lat, lng ->
        val items = (state as? UiState.Success)?.data ?: VoltXnesUtils.simulatedSeedMachines
        items.filter { it.active || isAdmin }
            .map { m ->
                val d = VoltXnesUtils.distanceKm(lat, lng, m.latitude, m.longitude)
                MachineWithDistance(m, d, VoltXnesUtils.estimateEtaMinutes(d))
            }
            .sortedBy { it.distanceKm }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeMachinesCount: StateFlow<Int> = machinesState
        .map { state -> ((state as? UiState.Success)?.data ?: emptyList()).count { it.statusEnum == MachineStatus.ONLINE } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val pricingPlansState: StateFlow<UiState<List<PricingPlan>>> =
        repository.observePricingPlans(includeDisabledForAdmin = isAdmin)
            .map<List<PricingPlan>, UiState<List<PricingPlan>>> { list ->
                if (list.isEmpty()) UiState.Success(VoltXnesUtils.defaultPricingPlans) else UiState.Success(list)
            }
            .catch { error -> unwrapFlowError(error, "pricing_plans")?.let { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val adCampaignsState: StateFlow<UiState<List<AdCampaign>>> =
        repository.observeAdCampaigns(includeAllForAdmin = isAdmin)
            .map<List<AdCampaign>, UiState<List<AdCampaign>>> { list ->
                if (list.isEmpty()) UiState.Success(VoltXnesUtils.defaultAdCampaigns) else UiState.Success(list)
            }
            .catch { error -> unwrapFlowError(error, "ad_campaigns")?.let { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bookingsState: StateFlow<UiState<List<ChargingBooking>>> =
        repository.observeBookings(currentUserId)
            .map<List<ChargingBooking>, UiState<List<ChargingBooking>>> { UiState.Success(it) }
            .catch { error -> unwrapFlowError(error, "bookings")?.let { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val supportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeSupportTickets(includeAllForAdmin = isAdmin)
            .map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
            .catch { error -> unwrapFlowError(error, "support_tickets")?.let { emit(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserName, currentUserEmail, currentUserPhoto)
            if (isAdmin) {
                repository.seedSimulatedDemoCatalogIfEmpty()
            }
        }
        startTicker()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                val bookings = (bookingsState.value as? UiState.Success)?.data ?: emptyList()
                bookings.filter { it.sessionStatusEnum == SessionStatus.ACTIVE }.forEach { b ->
                    val remaining = b.endTimeMillis - now
                    if (remaining in 1L..(5 * 60_000L) && shownFiveMinAlerts.add(b.id)) {
                        postBanner("5 minutes remaining for ${b.machineCode} Slot ${"%02d".format(b.slotNumber)}")
                    } else if (remaining <= 0L && shownCompleteAlerts.add(b.id)) {
                        postBanner("Session completed for ${b.machineCode} Slot ${"%02d".format(b.slotNumber)}. Retrieve your phone!")
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
    }

    private fun unwrapFlowError(error: Throwable, tag: String): UiState.Error? {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $tag", rootError)
        return UiState.Error(rootError.localizedMessage ?: "Failed to load $tag")
    }

    // --- NAVIGATION ---
    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openOverlay(overlay: AppOverlay) {
        _overlayStack.update { it + overlay }
    }

    fun popOverlay() {
        _overlayStack.update { if (it.isNotEmpty()) it.dropLast(1) else it }
    }

    fun popToRoot() {
        _overlayStack.value = emptyList()
    }

    fun viewStationOnMap(machineId: String) {
        _focusedMapMachineId.value = machineId
        _overlayStack.value = emptyList()
        _selectedTab.value = AppTab.MAP
    }

    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setCategoryFilter(cat: MachineCategory?) { _selectedCategory.value = cat }
    fun updateLocation(lat: Double, lng: Double) {
        _userLat.value = lat
        _userLng.value = lng
        _hasLocationFix.value = true
    }

    fun postBanner(message: String, isError: Boolean = false) {
        _banner.value = BannerMessage(message, isError)
    }

    fun clearBanner() { _banner.value = null }

    fun findMachineById(machineId: String): ChargingMachine? =
        ((machinesState.value as? UiState.Success)?.data ?: VoltXnesUtils.simulatedSeedMachines)
            .firstOrNull { it.id == machineId || it.code.equals(machineId, ignoreCase = true) }

    fun findBookingById(bookingId: String): ChargingBooking? =
        ((bookingsState.value as? UiState.Success)?.data ?: emptyList())
            .firstOrNull { it.id == bookingId }

    // --- QR SCAN ---
    fun handleScannedCode(rawCode: String) {
        val cleaned = rawCode.trim().uppercase()
        val match = ((machinesState.value as? UiState.Success)?.data ?: VoltXnesUtils.simulatedSeedMachines)
            .firstOrNull {
                it.code.equals(cleaned, ignoreCase = true) ||
                    cleaned.contains(it.code, ignoreCase = true) ||
                    it.id.equals(cleaned, ignoreCase = true)
            }
        if (match != null) {
            openOverlay(AppOverlay.StationDetail(match.id))
            postBanner("Station ${match.code} loaded")
        } else {
            postBanner("No registered VoltXnes machine matches \"$rawCode\"", isError = true)
        }
    }

    // --- PROFILE & SIMULATED OTP ---
    fun requestSimulatedOtp(phone: String) {
        val digits = phone.filter { it.isDigit() }
        if (digits.length != 10) {
            postBanner("Enter a valid 10-digit Indian mobile number", isError = true)
            return
        }
        val otp = VoltXnesUtils.generateLockerPin()
        _pendingOtpCode.value = otp
        postBanner("SIMULATED SMS OTP: $otp (demo only, no real SMS sent)")
    }

    fun saveProfile(
        displayName: String,
        phoneNumber: String,
        otpInput: String?,
        preferredCity: String,
        photoUri: String?,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val currentProfile = (profileState.value as? UiState.Success)?.data
            val expectedOtp = _pendingOtpCode.value
            val isVerified = when {
                !otpInput.isNullOrBlank() && expectedOtp != null && otpInput.trim() == expectedOtp -> {
                    _pendingOtpCode.value = null
                    true
                }
                !otpInput.isNullOrBlank() && expectedOtp != null && otpInput.trim() != expectedOtp -> {
                    _isBusy.value = false
                    postBanner("Incorrect simulated OTP. Check the banner code and retry.", isError = true)
                    return@launch
                }
                else -> currentProfile?.phoneVerified == true && currentProfile.phoneNumber == phoneNumber.trim()
            }
            val result = repository.updateUserProfile(
                displayName = displayName,
                phoneNumber = phoneNumber,
                phoneVerified = isVerified,
                preferredCity = preferredCity,
                photoUri = photoUri,
            )
            _isBusy.value = false
            result.onSuccess {
                postBanner(if (isVerified && !otpInput.isNullOrBlank()) "Profile saved & mobile verified (simulated)" else "Profile updated")
            }.onFailure { e ->
                postBanner(e.localizedMessage ?: "Failed to update profile", isError = true)
            }
        }
    }

    // --- BOOKING & PAYMENT ---
    fun confirmSimulatedPayment(
        machine: ChargingMachine,
        slotNumber: Int,
        plan: PricingPlan,
        method: PaymentMethod,
    ) {
        viewModelScope.launch {
            if (machine.statusEnum != MachineStatus.ONLINE) {
                postBanner("This station is offline and cannot accept bookings.", isError = true)
                return@launch
            }
            val slot = machine.normalizedSlots.getOrNull(slotNumber - 1)
            if (slot != SlotStatus.AVAILABLE) {
                postBanner("Slot %02d is no longer available. Pick another slot.".format(slotNumber), isError = true)
                return@launch
            }
            _isBusy.value = true
            // Simulate gateway webhook verification latency cleanly
            delay(900L)
            val rawPin = VoltXnesUtils.generateLockerPin()
            val result = repository.createVerifiedBooking(machine, slotNumber, plan, method, rawPin)
            _isBusy.value = false
            result.onSuccess { booking ->
                _sessionRawPins.update { it + (booking.id to rawPin) }
                // Replace checkout overlay with LockerReady
                _overlayStack.update { stack ->
                    stack.dropLastWhile {
                        it is AppOverlay.PaymentCheckout || it is AppOverlay.BookingConfirm
                    } + AppOverlay.LockerReady(booking.id)
                }
                postBanner("Simulated UPI payment verified! Locker %02d unlocked.".format(slotNumber))
            }.onFailure { e ->
                postBanner(e.localizedMessage ?: "Booking failed. Please try again.", isError = true)
            }
        }
    }

    fun extendSession(booking: ChargingBooking, extraMinutes: Long, extraAmountInr: Long) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.extendBooking(booking, extraMinutes, extraAmountInr)
            _isBusy.value = false
            result.onSuccess {
                postBanner("Session extended by $extraMinutes min (+₹$extraAmountInr simulated)")
            }.onFailure { e ->
                postBanner(e.localizedMessage ?: "Unable to extend session", isError = true)
            }
        }
    }

    fun verifyPinAndRetrieve(
        booking: ChargingBooking,
        enteredPin: String,
        onUnlocked: () -> Unit,
    ) {
        viewModelScope.launch {
            val cleaned = enteredPin.trim()
            if (booking.pinAttemptsLeft <= 0L) {
                postBanner("PIN locked after max failed attempts. Contact support.", isError = true)
                return@launch
            }
            if (VoltXnesUtils.sha256(cleaned) != booking.lockerPinHash) {
                val res = repository.recordFailedPinAttempt(booking)
                val left = res.getOrNull() ?: (booking.pinAttemptsLeft - 1L).coerceAtLeast(0L)
                postBanner("Incorrect PIN. $left attempt(s) remaining.", isError = true)
                return@launch
            }
            _isBusy.value = true
            val machine = findMachineById(booking.machineId)
            val result = repository.completeBookingAndReleaseSlot(booking, machine)
            _isBusy.value = false
            result.onSuccess {
                _sessionRawPins.update { it - booking.id }
                postBanner("Locker ${"%02d".format(booking.slotNumber)} unlocked! Please retrieve your phone.")
                onUnlocked()
            }.onFailure { e ->
                postBanner(e.localizedMessage ?: "Failed to complete retrieval", isError = true)
            }
        }
    }

    // --- SUPPORT ---
    fun submitSupportTicket(
        category: TicketCategory,
        machineCode: String,
        bookingCode: String,
        subject: String,
        description: String,
    ) {
        if (subject.trim().length < 3 || description.trim().length < 5) {
            postBanner("Please add a brief subject and description.", isError = true)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createSupportTicket(category, machineCode, bookingCode, subject, description)
            _isBusy.value = false
            result.onSuccess {
                postBanner("Support request submitted. Our team will review shortly.")
            }.onFailure { e ->
                postBanner(e.localizedMessage ?: "Failed to submit support request", isError = true)
            }
        }
    }

    // --- ADMIN ACTIONS ---
    fun adminSeedDemoCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.seedSimulatedDemoCatalogIfEmpty()
            _isBusy.value = false
            res.onSuccess { count ->
                postBanner(if (count > 0) "Seeded $count simulated catalog items" else "Catalog already populated")
            }.onFailure { e ->
                postBanner(e.localizedMessage ?: "Failed to seed catalog", isError = true)
            }
        }
    }

    fun adminToggleMachineStatus(machine: ChargingMachine) {
        viewModelScope.launch {
            val next = if (machine.statusEnum == MachineStatus.ONLINE) MachineStatus.OFFLINE else MachineStatus.ONLINE
            repository.upsertMachine(machine.copy(status = next.name), isNew = false)
                .onSuccess { postBanner("${machine.code} set to ${next.label}") }
                .onFailure { e -> postBanner(e.localizedMessage ?: "Update failed", isError = true) }
        }
    }

    fun adminCycleSlotStatus(machine: ChargingMachine, slotNumber: Int) {
        viewModelScope.launch {
            val cur = machine.normalizedSlots[slotNumber - 1]
            val next = when (cur) {
                SlotStatus.AVAILABLE -> SlotStatus.OCCUPIED
                SlotStatus.OCCUPIED -> SlotStatus.FAULTY
                SlotStatus.FAULTY -> SlotStatus.AVAILABLE
                SlotStatus.RESERVED -> SlotStatus.AVAILABLE
            }
            repository.updateMachineSlotState(machine, slotNumber, next)
                .onSuccess { postBanner("${machine.code} Slot %02d → ${next.label}".format(slotNumber)) }
                .onFailure { e -> postBanner(e.localizedMessage ?: "Slot update failed", isError = true) }
        }
    }

    fun adminSaveMachine(machine: ChargingMachine, isNew: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.upsertMachine(machine, isNew)
            _isBusy.value = false
            res.onSuccess { postBanner(if (isNew) "Added ${machine.code}" else "Updated ${machine.code}") }
                .onFailure { e -> postBanner(e.localizedMessage ?: "Save failed", isError = true) }
        }
    }

    fun adminDeleteMachine(machineId: String) {
        viewModelScope.launch {
            repository.deleteMachine(machineId)
                .onSuccess { postBanner("Station removed") }
                .onFailure { e -> postBanner(e.localizedMessage ?: "Delete failed", isError = true) }
        }
    }

    fun adminUpdatePricingPlan(plan: PricingPlan, newPrice: Long, enabled: Boolean) {
        viewModelScope.launch {
            repository.upsertPricingPlan(plan.copy(priceInr = newPrice.coerceIn(1L, 5000L), enabled = enabled), isNew = false)
                .onSuccess { postBanner("Updated ${plan.label} → ₹$newPrice") }
                .onFailure { e -> postBanner(e.localizedMessage ?: "Pricing update failed", isError = true) }
        }
    }

    fun adminSaveAdCampaign(ad: AdCampaign, isNew: Boolean) {
        viewModelScope.launch {
            repository.upsertAdCampaign(ad, isNew)
                .onSuccess { postBanner(if (isNew) "Ad campaign created" else "Ad campaign updated") }
                .onFailure { e -> postBanner(e.localizedMessage ?: "Ad save failed", isError = true) }
        }
    }

    fun adminResolveTicket(ticketId: String, status: TicketStatus, note: String) {
        viewModelScope.launch {
            repository.resolveSupportTicket(ticketId, status, note)
                .onSuccess { postBanner("Ticket marked ${status.label}") }
                .onFailure { e -> postBanner(e.localizedMessage ?: "Ticket update failed", isError = true) }
        }
    }

    companion object {
        private const val TAG = "VoltXnesVM"
    }
}
