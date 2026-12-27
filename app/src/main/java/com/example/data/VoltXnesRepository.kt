package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VoltXnesRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(VoltXnesUtils.ADMIN_EMAIL, ignoreCase = true)
    }

    // --- USER PROFILE ---
    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.GET, path, userId); throw error }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String,
        photoUri: String,
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to displayName.ifBlank { "VoltXnes User" }.take(80),
                    "email" to email.take(120),
                    "phoneNumber" to "",
                    "phoneVerified" to false,
                    "photoUri" to photoUri.take(500),
                    "preferredCity" to "Mumbai",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        phoneNumber: String,
        phoneVerified: Boolean,
        preferredCity: String,
        photoUri: String? = null,
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val updates = mutableMapOf<String, Any?>(
                "displayName" to displayName.trim().ifBlank { "VoltXnes User" }.take(80),
                "phoneNumber" to phoneNumber.trim().take(20),
                "phoneVerified" to phoneVerified,
                "preferredCity" to preferredCity.trim().ifBlank { "Mumbai" }.take(60),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (photoUri != null) {
                updates["photoUri"] = photoUri.take(500)
            }
            ref.update(updates.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- CHARGING MACHINES ---
    fun observeMachines(includeInactiveForAdmin: Boolean = false): Flow<List<ChargingMachine>> = flow {
        val uid = requireUserId()
        val query = if (includeInactiveForAdmin && isCurrentUserAdmin()) {
            db.collection("machines")
        } else {
            db.collection("machines").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ChargingMachine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.code }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, "machines", uid); throw error }
        )
    }

    suspend fun upsertMachine(machine: ChargingMachine, isNew: Boolean): Result<Unit> {
        val docId = machine.id.ifBlank { machine.code.lowercase().replace(Regex("[^a-z0-9_\\-]"), "_") }
        val docPath = "machines/$docId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Admin access required to manage machines." }
            val slots = (0 until 10).map { machine.slotStates.getOrElse(it) { SlotStatus.AVAILABLE.name } }
            val availableCount = if (machine.status == MachineStatus.ONLINE.name) {
                slots.count { it == SlotStatus.AVAILABLE.name }.toLong()
            } else 0L
            val ref = db.collection("machines").document(docId)
            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "code" to machine.code.trim().uppercase().take(32),
                    "name" to machine.name.trim().take(120),
                    "category" to machine.category,
                    "state" to machine.state.trim().take(60),
                    "city" to machine.city.trim().take(60),
                    "address" to machine.address.trim().take(200),
                    "latitude" to machine.latitude.coerceIn(5.0, 39.0),
                    "longitude" to machine.longitude.coerceIn(67.0, 99.0),
                    "status" to machine.status,
                    "active" to machine.active,
                    "totalSlots" to 10L,
                    "availableSlots" to availableCount,
                    "slotStates" to slots,
                    "powerWatts" to machine.powerWatts.coerceIn(10L, 120L),
                    "simulated" to machine.simulated,
                    "activeAdId" to machine.activeAdId.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val updates = mapOf<String, Any?>(
                    "code" to machine.code.trim().uppercase().take(32),
                    "name" to machine.name.trim().take(120),
                    "category" to machine.category,
                    "state" to machine.state.trim().take(60),
                    "city" to machine.city.trim().take(60),
                    "address" to machine.address.trim().take(200),
                    "latitude" to machine.latitude.coerceIn(5.0, 39.0),
                    "longitude" to machine.longitude.coerceIn(67.0, 99.0),
                    "status" to machine.status,
                    "active" to machine.active,
                    "availableSlots" to availableCount,
                    "slotStates" to slots,
                    "powerWatts" to machine.powerWatts.coerceIn(10L, 120L),
                    "simulated" to machine.simulated,
                    "activeAdId" to machine.activeAdId.take(80),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMachine(machineId: String): Result<Unit> {
        val docPath = "machines/$machineId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Admin access required." }
            db.collection("machines").document(machineId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateMachineSlotState(
        machine: ChargingMachine,
        slotNumber: Int,
        newStatus: SlotStatus,
    ): Result<Unit> {
        val docPath = "machines/${machine.id}"
        return try {
            requireUserId()
            require(slotNumber in 1..10) { "Slot number must be 1..10" }
            val updatedSlots = machine.normalizedSlots.map { it.name }.toMutableList()
            updatedSlots[slotNumber - 1] = newStatus.name
            val availableCount = if (machine.statusEnum == MachineStatus.ONLINE) {
                updatedSlots.count { it == SlotStatus.AVAILABLE.name }.toLong()
            } else 0L
            db.collection("machines").document(machine.id).update(
                mapOf(
                    "slotStates" to updatedSlots,
                    "availableSlots" to availableCount,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- BOOKINGS ---
    fun observeBookings(userId: String): Flow<List<ChargingBooking>> = flow {
        val path = "users/$userId/bookings"
        emitAll(
            db.collection("users").document(userId).collection("bookings")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChargingBooking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.startTimeMillis }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
        )
    }

    suspend fun createVerifiedBooking(
        machine: ChargingMachine,
        slotNumber: Int,
        plan: PricingPlan,
        paymentMethod: PaymentMethod,
        rawPin: String,
    ): Result<ChargingBooking> {
        var docPath = "users/unknown/bookings"
        return try {
            val uid = requireUserId()
            val bookingRef = db.collection("users").document(uid).collection("bookings").document()
            docPath = bookingRef.path
            val now = System.currentTimeMillis()
            val endMillis = now + plan.durationMinutes * 60_000L
            val bookingCode = VoltXnesUtils.generateBookingCode()
            val paymentRef = VoltXnesUtils.generatePaymentRef(paymentMethod)
            val pinHash = VoltXnesUtils.sha256(rawPin)

            // Reserve slot on machine doc first if live in Firestore
            val slotResult = updateMachineSlotState(machine, slotNumber, SlotStatus.OCCUPIED)
            if (slotResult.isFailure) return Result.failure(slotResult.exceptionOrNull()!!)

            val payload = mapOf(
                "userId" to uid,
                "bookingCode" to bookingCode,
                "machineId" to machine.id,
                "machineCode" to machine.code,
                "machineName" to machine.name,
                "machineCity" to machine.city,
                "slotNumber" to slotNumber.toLong(),
                "durationMinutes" to plan.durationMinutes,
                "amountInr" to plan.priceInr,
                "paymentMethod" to paymentMethod.name,
                "paymentRef" to paymentRef,
                "paymentStatus" to PaymentStatus.VERIFIED.name,
                "sessionStatus" to SessionStatus.ACTIVE.name,
                "lockerPinHash" to pinHash,
                "pinAttemptsLeft" to 5L,
                "startTimeMillis" to now,
                "endTimeMillis" to endMillis,
                "simulated" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            bookingRef.set(payload).await()
            val created = ChargingBooking(
                id = bookingRef.id,
                userId = uid,
                bookingCode = bookingCode,
                machineId = machine.id,
                machineCode = machine.code,
                machineName = machine.name,
                machineCity = machine.city,
                slotNumber = slotNumber.toLong(),
                durationMinutes = plan.durationMinutes,
                amountInr = plan.priceInr,
                paymentMethod = paymentMethod.name,
                paymentRef = paymentRef,
                paymentStatus = PaymentStatus.VERIFIED.name,
                sessionStatus = SessionStatus.ACTIVE.name,
                lockerPinHash = pinHash,
                pinAttemptsLeft = 5L,
                startTimeMillis = now,
                endTimeMillis = endMillis,
                simulated = true,
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun extendBooking(
        booking: ChargingBooking,
        extraMinutes: Long,
        extraAmountInr: Long,
    ): Result<Unit> {
        var docPath = "users/unknown/bookings/${booking.id}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookings").document(booking.id)
            docPath = ref.path
            val baseEnd = maxOf(booking.endTimeMillis, System.currentTimeMillis())
            ref.update(
                mapOf(
                    "durationMinutes" to (booking.durationMinutes + extraMinutes),
                    "amountInr" to (booking.amountInr + extraAmountInr),
                    "endTimeMillis" to (baseEnd + extraMinutes * 60_000L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordFailedPinAttempt(booking: ChargingBooking): Result<Long> {
        var docPath = "users/unknown/bookings/${booking.id}"
        return try {
            val uid = requireUserId()
            val newAttempts = (booking.pinAttemptsLeft - 1L).coerceAtLeast(0L)
            val ref = db.collection("users").document(uid).collection("bookings").document(booking.id)
            docPath = ref.path
            ref.update(
                mapOf(
                    "pinAttemptsLeft" to newAttempts,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(newAttempts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun completeBookingAndReleaseSlot(
        booking: ChargingBooking,
        machine: ChargingMachine?,
    ): Result<Unit> {
        var docPath = "users/unknown/bookings/${booking.id}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookings").document(booking.id)
            docPath = ref.path
            ref.update(
                mapOf(
                    "sessionStatus" to SessionStatus.COMPLETED.name,
                    "lockerPinHash" to "",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            if (machine != null && machine.statusEnum == MachineStatus.ONLINE) {
                updateMachineSlotState(machine, booking.slotNumber.toInt(), SlotStatus.AVAILABLE)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- PRICING PLANS ---
    fun observePricingPlans(includeDisabledForAdmin: Boolean = false): Flow<List<PricingPlan>> = flow {
        val uid = requireUserId()
        val query = if (includeDisabledForAdmin && isCurrentUserAdmin()) {
            db.collection("pricing_plans")
        } else {
            db.collection("pricing_plans").whereEqualTo("enabled", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(PricingPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, "pricing_plans", uid); throw error }
        )
    }

    suspend fun upsertPricingPlan(plan: PricingPlan, isNew: Boolean): Result<Unit> {
        val docId = plan.id.ifBlank { "plan_${plan.durationMinutes}" }
        val docPath = "pricing_plans/$docId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Admin access required." }
            val ref = db.collection("pricing_plans").document(docId)
            if (isNew) {
                ref.set(
                    mapOf(
                        "durationMinutes" to plan.durationMinutes.coerceIn(5L, 240L),
                        "priceInr" to plan.priceInr.coerceIn(1L, 5000L),
                        "label" to plan.label.trim().take(40),
                        "enabled" to plan.enabled,
                        "sortOrder" to plan.sortOrder.coerceIn(0L, 100L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "durationMinutes" to plan.durationMinutes.coerceIn(5L, 240L),
                        "priceInr" to plan.priceInr.coerceIn(1L, 5000L),
                        "label" to plan.label.trim().take(40),
                        "enabled" to plan.enabled,
                        "sortOrder" to plan.sortOrder.coerceIn(0L, 100L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- AD CAMPAIGNS ---
    fun observeAdCampaigns(includeAllForAdmin: Boolean = false): Flow<List<AdCampaign>> = flow {
        val uid = requireUserId()
        val query = if (includeAllForAdmin && isCurrentUserAdmin()) {
            db.collection("ad_campaigns")
        } else {
            db.collection("ad_campaigns").whereEqualTo("status", AdStatus.ACTIVE.name)
        }
        emitAll(
            query.snapshots()
                .map { snap -> snap.toObjects(AdCampaign::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.LIST, "ad_campaigns", uid); throw error }
        )
    }

    suspend fun upsertAdCampaign(ad: AdCampaign, isNew: Boolean): Result<Unit> {
        val docId = ad.id.ifBlank { "ad_${System.currentTimeMillis()}" }
        val docPath = "ad_campaigns/$docId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Admin access required." }
            val ref = db.collection("ad_campaigns").document(docId)
            val safeEnd = maxOf(ad.endDateMillis, ad.startDateMillis)
            if (isNew) {
                ref.set(
                    mapOf(
                        "title" to ad.title.trim().take(100),
                        "advertiserName" to ad.advertiserName.trim().take(80),
                        "headline" to ad.headline.trim().take(120),
                        "subtext" to ad.subtext.trim().take(200),
                        "status" to ad.status,
                        "machineCodes" to ad.machineCodes.take(50),
                        "startDateMillis" to ad.startDateMillis,
                        "endDateMillis" to safeEnd,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to ad.title.trim().take(100),
                        "advertiserName" to ad.advertiserName.trim().take(80),
                        "headline" to ad.headline.trim().take(120),
                        "subtext" to ad.subtext.trim().take(200),
                        "status" to ad.status,
                        "machineCodes" to ad.machineCodes.take(50),
                        "startDateMillis" to ad.startDateMillis,
                        "endDateMillis" to safeEnd,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- SUPPORT TICKETS ---
    fun observeSupportTickets(includeAllForAdmin: Boolean = false): Flow<List<SupportTicket>> = flow {
        val uid = requireUserId()
        val query = if (includeAllForAdmin && isCurrentUserAdmin()) {
            db.collection("support_tickets")
        } else {
            db.collection("support_tickets").whereEqualTo("userId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, "support_tickets", uid); throw error }
        )
    }

    suspend fun createSupportTicket(
        category: TicketCategory,
        machineCode: String,
        bookingCode: String,
        subject: String,
        description: String,
    ): Result<Unit> {
        var docPath = "support_tickets"
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email.orEmpty()
            val ref = db.collection("support_tickets").document()
            docPath = ref.path
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "userEmail" to email.take(120),
                "category" to category.name,
                "machineCode" to machineCode.trim().take(32),
                "bookingCode" to bookingCode.trim().take(40),
                "subject" to subject.trim().take(120),
                "description" to description.trim().take(1000),
                "status" to TicketStatus.OPEN.name,
                "adminNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resolveSupportTicket(
        ticketId: String,
        status: TicketStatus,
        adminNote: String,
    ): Result<Unit> {
        val docPath = "support_tickets/$ticketId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Admin access required." }
            db.collection("support_tickets").document(ticketId).update(
                mapOf(
                    "status" to status.name,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN SEEDING ---
    suspend fun seedSimulatedDemoCatalogIfEmpty(): Result<Int> {
        return try {
            requireUserId()
            if (!isCurrentUserAdmin()) return Result.success(0)
            var count = 0
            val existingMachines = db.collection("machines").limit(1).get().await()
            if (existingMachines.isEmpty) {
                VoltXnesUtils.simulatedSeedMachines.forEach { m ->
                    upsertMachine(m, isNew = true)
                    count++
                }
            }
            val existingPlans = db.collection("pricing_plans").limit(1).get().await()
            if (existingPlans.isEmpty) {
                VoltXnesUtils.defaultPricingPlans.forEach { p ->
                    upsertPricingPlan(p, isNew = true)
                    count++
                }
            }
            val existingAds = db.collection("ad_campaigns").limit(1).get().await()
            if (existingAds.isEmpty) {
                VoltXnesUtils.defaultAdCampaigns.forEach { a ->
                    upsertAdCampaign(a, isNew = true)
                    count++
                }
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_demo_catalog")
            Result.failure(e)
        }
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
