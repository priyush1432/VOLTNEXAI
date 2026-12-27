package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MachineCategory(val label: String) {
    RAILWAY("Railway Station"),
    AIRPORT("Airport"),
    METRO("Metro Station"),
    BUS_STOP("Bus Stand"),
    MALL("Shopping Mall"),
    COLLEGE("College"),
    HOSPITAL("Hospital"),
    PUBLIC("Public Place");

    companion object {
        fun safeParse(raw: String): MachineCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PUBLIC
    }
}

enum class MachineStatus(val label: String) {
    ONLINE("Online"),
    OFFLINE("Offline"),
    MAINTENANCE("Maintenance");

    companion object {
        fun safeParse(raw: String): MachineStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OFFLINE
    }
}

enum class SlotStatus(val label: String) {
    AVAILABLE("Available"),
    OCCUPIED("Occupied"),
    FAULTY("Faulty"),
    RESERVED("Reserved");

    companion object {
        fun safeParse(raw: String): SlotStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OCCUPIED
    }
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    UPI_QR("UPI QR", "Scan & pay via any UPI app"),
    GOOGLE_PAY("Google Pay", "Instant UPI intent"),
    PHONEPE("PhonePe", "Secure UPI transfer"),
    PAYTM("Paytm", "UPI & wallet"),
    OTHER_UPI("Other UPI", "BHIM, Amazon Pay, Cred");

    companion object {
        fun safeParse(raw: String): PaymentMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UPI_QR
    }
}

enum class PaymentStatus(val label: String) {
    PENDING("Pending"),
    VERIFIED("Verified"),
    FAILED("Failed"),
    REFUNDED("Refunded");

    companion object {
        fun safeParse(raw: String): PaymentStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class SessionStatus(val label: String) {
    PENDING_PAYMENT("Awaiting Payment"),
    ACTIVE("Charging Active"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun safeParse(raw: String): SessionStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING_PAYMENT
    }
}

enum class TicketCategory(val label: String) {
    LOCKER_ISSUE("Locker Not Opening"),
    PAYMENT_ISSUE("Payment Issue"),
    MACHINE_FAULT("Machine Problem"),
    REFUND_REQUEST("Refund Request"),
    GENERAL("General Help");

    companion object {
        fun safeParse(raw: String): TicketCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: GENERAL
    }
}

enum class TicketStatus(val label: String) {
    OPEN("Open"),
    IN_REVIEW("In Review"),
    RESOLVED("Resolved");

    companion object {
        fun safeParse(raw: String): TicketStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OPEN
    }
}

enum class AdStatus(val label: String) {
    ACTIVE("Active"),
    PAUSED("Paused"),
    SCHEDULED("Scheduled"),
    ENDED("Ended");

    companion object {
        fun safeParse(raw: String): AdStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val phoneVerified: Boolean = false,
    val photoUri: String = "",
    val preferredCity: String = "Mumbai",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChargingMachine(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val category: String = MachineCategory.PUBLIC.name,
    val state: String = "",
    val city: String = "",
    val address: String = "",
    val latitude: Double = 19.0760,
    val longitude: Double = 72.8777,
    val status: String = MachineStatus.ONLINE.name,
    val active: Boolean = true,
    val totalSlots: Long = 10L,
    val availableSlots: Long = 0L,
    val slotStates: List<String> = List(10) { SlotStatus.AVAILABLE.name },
    val powerWatts: Long = 30L,
    val simulated: Boolean = true,
    val activeAdId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: MachineCategory get() = MachineCategory.safeParse(category)
    val statusEnum: MachineStatus get() = MachineStatus.safeParse(status)
    val normalizedSlots: List<SlotStatus>
        get() = (0 until 10).map { idx ->
            SlotStatus.safeParse(slotStates.getOrElse(idx) { SlotStatus.AVAILABLE.name })
        }
    val occupiedCount: Int get() = normalizedSlots.count { it == SlotStatus.OCCUPIED || it == SlotStatus.RESERVED }
    val faultyCount: Int get() = normalizedSlots.count { it == SlotStatus.FAULTY }
    val liveAvailableCount: Int
        get() = if (statusEnum == MachineStatus.ONLINE) normalizedSlots.count { it == SlotStatus.AVAILABLE } else 0
}

@Keep
@IgnoreExtraProperties
data class ChargingBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingCode: String = "",
    val machineId: String = "",
    val machineCode: String = "",
    val machineName: String = "",
    val machineCity: String = "",
    val slotNumber: Long = 1L,
    val durationMinutes: Long = 20L,
    val amountInr: Long = 20L,
    val paymentMethod: String = PaymentMethod.UPI_QR.name,
    val paymentRef: String = "",
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val sessionStatus: String = SessionStatus.PENDING_PAYMENT.name,
    val lockerPinHash: String = "",
    val pinAttemptsLeft: Long = 5L,
    val startTimeMillis: Long = 0L,
    val endTimeMillis: Long = 0L,
    val simulated: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val paymentMethodEnum: PaymentMethod get() = PaymentMethod.safeParse(paymentMethod)
    val paymentStatusEnum: PaymentStatus get() = PaymentStatus.safeParse(paymentStatus)
    val sessionStatusEnum: SessionStatus get() = SessionStatus.safeParse(sessionStatus)
}

@Keep
@IgnoreExtraProperties
data class PricingPlan(
    @DocumentId val id: String = "",
    val durationMinutes: Long = 10L,
    val priceInr: Long = 10L,
    val label: String = "10 Minutes",
    val enabled: Boolean = true,
    val sortOrder: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdCampaign(
    @DocumentId val id: String = "",
    val title: String = "",
    val advertiserName: String = "",
    val headline: String = "",
    val subtext: String = "",
    val status: String = AdStatus.ACTIVE.name,
    val machineCodes: List<String> = emptyList(),
    val startDateMillis: Long = 0L,
    val endDateMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val statusEnum: AdStatus get() = AdStatus.safeParse(status)
}

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val category: String = TicketCategory.GENERAL.name,
    val machineCode: String = "",
    val bookingCode: String = "",
    val subject: String = "",
    val description: String = "",
    val status: String = TicketStatus.OPEN.name,
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: TicketCategory get() = TicketCategory.safeParse(category)
    val statusEnum: TicketStatus get() = TicketStatus.safeParse(status)
}

data class MachineWithDistance(
    val machine: ChargingMachine,
    val distanceKm: Double,
    val etaMinutes: Int,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
