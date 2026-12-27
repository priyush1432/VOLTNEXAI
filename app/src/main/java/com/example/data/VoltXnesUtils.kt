package com.example.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object VoltXnesUtils {

    const val ADMIN_EMAIL = "priyushmahale143@gmail.com"
    const val DEFAULT_LAT = 19.0760 // Mumbai fallback before GPS fix
    const val DEFAULT_LNG = 72.8777

    private val secureRandom = SecureRandom()

    fun generateLockerPin(): String {
        val code = 100000 + secureRandom.nextInt(900000)
        return code.toString()
    }

    fun generateBookingCode(): String {
        val year = SimpleDateFormat("yyyy", Locale.US).format(Date())
        val suffix = 1000 + secureRandom.nextInt(9000)
        return "VX-B$year-$suffix"
    }

    fun generatePaymentRef(method: PaymentMethod): String {
        val token = (100000 + secureRandom.nextInt(900000)).toString()
        val prefix = when (method) {
            PaymentMethod.UPI_QR -> "SIMUPI"
            PaymentMethod.GOOGLE_PAY -> "SIMGPAY"
            PaymentMethod.PHONEPE -> "SIMPHPE"
            PaymentMethod.PAYTM -> "SIMPTM"
            PaymentMethod.OTHER_UPI -> "SIMOTH"
        }
        return "$prefix-RZ-$token"
    }

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun formatDistance(km: Double): String = when {
        km < 1.0 -> "${(km * 1000).roundToInt()} m"
        km < 10.0 -> String.format(Locale.US, "%.1f km", km)
        else -> "${km.roundToInt()} km"
    }

    fun estimateEtaMinutes(km: Double): Int = when {
        km < 0.8 -> (km * 12).roundToInt().coerceAtLeast(2)
        km < 5.0 -> (km * 4).roundToInt().coerceAtLeast(5)
        km < 40.0 -> (km * 2.2).roundToInt().coerceAtLeast(15)
        else -> (km / 50.0 * 60.0).roundToInt()
    }

    fun formatEta(minutes: Int): String = when {
        minutes < 60 -> "$minutes min"
        minutes < 24 * 60 -> "${minutes / 60}h ${minutes % 60}m"
        else -> "${minutes / (24 * 60)}d ${(minutes % (24 * 60)) / 60}h"
    }

    fun formatCountdown(remainingMillis: Long): String {
        val totalSec = (remainingMillis / 1000L).coerceAtLeast(0L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    fun formatDateTime(millis: Long): String {
        if (millis <= 0L) return "Pending"
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(millis))
    }

    fun formatShortDate(millis: Long): String {
        if (millis <= 0L) return "—"
        return SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(millis))
    }

    /**
     * Generates a clean deterministic 25x25 QR-style matrix with genuine finder, timing,
     * and alignment patterns plus SHA-256 encoded payload bits for the dynamic UPI demo QR.
     */
    fun buildDemoQrMatrix(payload: String, size: Int = 25): Array<BooleanArray> {
        val grid = Array(size) { BooleanArray(size) }
        val reserved = Array(size) { BooleanArray(size) }

        fun drawFinder(row: Int, col: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = row + r
                    val cc = col + c
                    if (rr in 0 until size && cc in 0 until size) {
                        reserved[rr][cc] = true
                        val inOuter = r in 0..6 && c in 0..6
                        val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                        val isCore = r in 2..4 && c in 2..4
                        grid[rr][cc] = inOuter && (isBorder || isCore)
                    }
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // Timing patterns
        for (i in 8 until size - 8) {
            grid[6][i] = i % 2 == 0
            reserved[6][i] = true
            grid[i][6] = i % 2 == 0
            reserved[i][6] = true
        }

        // Alignment pattern near bottom right
        val aRow = size - 9
        val aCol = size - 9
        for (r in 0..4) {
            for (c in 0..4) {
                reserved[aRow + r][aCol + c] = true
                grid[aRow + r][aCol + c] =
                    r == 0 || r == 4 || c == 0 || c == 4 || (r == 2 && c == 2)
            }
        }

        val hashBytes = MessageDigest.getInstance("SHA-256")
            .digest(payload.toByteArray(Charsets.UTF_8)) +
            MessageDigest.getInstance("SHA-256")
                .digest((payload + ":VX").toByteArray(Charsets.UTF_8))

        var bitIndex = 0
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (!reserved[r][c]) {
                    val byteVal = hashBytes[(bitIndex / 8) % hashBytes.size].toInt() and 0xFF
                    val bit = (byteVal shr (bitIndex % 8)) and 1
                    grid[r][c] = bit == 1
                    bitIndex++
                }
            }
        }
        return grid
    }

    /**
     * Simulated nationwide hub catalog clearly tagged with simulated=true.
     * Admin can seed these into Firestore or manage/deactivate them anytime.
     */
    val simulatedSeedMachines: List<ChargingMachine> = listOf(
        ChargingMachine(
            id = "vx_001",
            code = "VX-001",
            name = "Mumbai CSMT Main Concourse",
            category = MachineCategory.RAILWAY.name,
            state = "Maharashtra",
            city = "Mumbai",
            address = "Platform 1 Heritage Hall, CSMT, Fort, Mumbai 400001",
            latitude = 18.9398,
            longitude = 72.8355,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 7,
            slotStates = listOf(
                "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE", "OCCUPIED",
                "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE"
            ),
            powerWatts = 33,
            simulated = true,
            activeAdId = "ad_demo_1",
        ),
        ChargingMachine(
            id = "vx_002",
            code = "VX-002",
            name = "Mumbai Airport Terminal 2",
            category = MachineCategory.AIRPORT.name,
            state = "Maharashtra",
            city = "Mumbai",
            address = "Departures Gate 42 Lounge, Chhatrapati Shivaji Intl Airport",
            latitude = 19.0896,
            longitude = 72.8656,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 4,
            slotStates = listOf(
                "OCCUPIED", "AVAILABLE", "OCCUPIED", "OCCUPIED", "AVAILABLE",
                "OCCUPIED", "AVAILABLE", "OCCUPIED", "AVAILABLE", "OCCUPIED"
            ),
            powerWatts = 45,
            simulated = true,
            activeAdId = "ad_demo_2",
        ),
        ChargingMachine(
            id = "vx_003",
            code = "VX-003",
            name = "Dadar Metro Interchange",
            category = MachineCategory.METRO.name,
            state = "Maharashtra",
            city = "Mumbai",
            address = "Concourse Level Gate B, Dadar West, Mumbai 400028",
            latitude = 19.0178,
            longitude = 72.8478,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 0,
            slotStates = List(10) { "OCCUPIED" },
            powerWatts = 30,
            simulated = true,
            activeAdId = "ad_demo_1",
        ),
        ChargingMachine(
            id = "vx_004",
            code = "VX-004",
            name = "Pune Shivajinagar Bus Stand",
            category = MachineCategory.BUS_STOP.name,
            state = "Maharashtra",
            city = "Pune",
            address = "Bay 3 Waiting Lounge, Shivajinagar MSRTC Stand, Pune 411005",
            latitude = 18.5308,
            longitude = 73.8475,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 6,
            slotStates = listOf(
                "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE",
                "OCCUPIED", "AVAILABLE", "FAULTY", "OCCUPIED", "AVAILABLE"
            ),
            powerWatts = 25,
            simulated = true,
            activeAdId = "ad_demo_1",
        ),
        ChargingMachine(
            id = "vx_005",
            code = "VX-005",
            name = "Rajiv Chowk Metro Hub",
            category = MachineCategory.METRO.name,
            state = "Delhi",
            city = "New Delhi",
            address = "Yellow/Blue Line Transfer Hall, Gate 6, Connaught Place",
            latitude = 28.6328,
            longitude = 77.2197,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 5,
            slotStates = listOf(
                "OCCUPIED", "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE",
                "OCCUPIED", "AVAILABLE", "OCCUPIED", "AVAILABLE", "OCCUPIED"
            ),
            powerWatts = 33,
            simulated = true,
            activeAdId = "ad_demo_2",
        ),
        ChargingMachine(
            id = "vx_006",
            code = "VX-006",
            name = "Bengaluru Kempegowda T1",
            category = MachineCategory.AIRPORT.name,
            state = "Karnataka",
            city = "Bengaluru",
            address = "Domestic Arrivals Food Court, Devanahalli, Bengaluru 560300",
            latitude = 13.1986,
            longitude = 77.7066,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 8,
            slotStates = listOf(
                "AVAILABLE", "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE",
                "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE"
            ),
            powerWatts = 65,
            simulated = true,
            activeAdId = "ad_demo_1",
        ),
        ChargingMachine(
            id = "vx_007",
            code = "VX-007",
            name = "Hyderabad HITEC City Mall",
            category = MachineCategory.MALL.name,
            state = "Telangana",
            city = "Hyderabad",
            address = "Ground Atrium near Metro Skywalk, Madhapur, Hyderabad 500081",
            latitude = 17.4435,
            longitude = 78.3772,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 6,
            slotStates = listOf(
                "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE", "OCCUPIED",
                "OCCUPIED", "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE"
            ),
            powerWatts = 33,
            simulated = true,
            activeAdId = "ad_demo_2",
        ),
        ChargingMachine(
            id = "vx_008",
            code = "VX-008",
            name = "Chennai Central Railway",
            category = MachineCategory.RAILWAY.name,
            state = "Tamil Nadu",
            city = "Chennai",
            address = "MGR Central Concourse East Wing, Park Town, Chennai 600003",
            latitude = 13.0827,
            longitude = 80.2707,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 5,
            slotStates = listOf(
                "AVAILABLE", "OCCUPIED", "AVAILABLE", "OCCUPIED", "AVAILABLE",
                "AVAILABLE", "OCCUPIED", "OCCUPIED", "AVAILABLE", "OCCUPIED"
            ),
            powerWatts = 30,
            simulated = true,
            activeAdId = "ad_demo_1",
        ),
        ChargingMachine(
            id = "vx_009",
            code = "VX-009",
            name = "Ahmedabad SG Highway Hospital",
            category = MachineCategory.HOSPITAL.name,
            state = "Gujarat",
            city = "Ahmedabad",
            address = "OPD Reception Lobby, SG Highway, Bodakdev, Ahmedabad 380054",
            latitude = 23.0338,
            longitude = 72.5174,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 9,
            slotStates = listOf(
                "AVAILABLE", "AVAILABLE", "AVAILABLE", "AVAILABLE", "OCCUPIED",
                "AVAILABLE", "AVAILABLE", "AVAILABLE", "AVAILABLE", "AVAILABLE"
            ),
            powerWatts = 25,
            simulated = true,
            activeAdId = "ad_demo_1",
        ),
        ChargingMachine(
            id = "vx_010",
            code = "VX-010",
            name = "Howrah Junction Complex",
            category = MachineCategory.RAILWAY.name,
            state = "West Bengal",
            city = "Kolkata",
            address = "New Complex Waiting Area, Howrah 711101",
            latitude = 22.5839,
            longitude = 88.3426,
            status = MachineStatus.OFFLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 0,
            slotStates = List(10) { "FAULTY" },
            powerWatts = 30,
            simulated = true,
            activeAdId = "ad_demo_2",
        ),
        ChargingMachine(
            id = "vx_011",
            code = "VX-011",
            name = "IIT Guwahati Campus Hub",
            category = MachineCategory.COLLEGE.name,
            state = "Assam",
            city = "Guwahati",
            address = "Student Activity Centre Ground Floor, North Guwahati 781039",
            latitude = 26.1879,
            longitude = 91.6915,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 7,
            slotStates = listOf(
                "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE", "AVAILABLE",
                "OCCUPIED", "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE"
            ),
            powerWatts = 33,
            simulated = true,
            activeAdId = "ad_demo_1",
        ),
        ChargingMachine(
            id = "vx_012",
            code = "VX-012",
            name = "Jaipur Pink City Plaza",
            category = MachineCategory.PUBLIC.name,
            state = "Rajasthan",
            city = "Jaipur",
            address = "MI Road Central Atrium, Jaipur 302001",
            latitude = 26.9124,
            longitude = 75.7873,
            status = MachineStatus.ONLINE.name,
            active = true,
            totalSlots = 10,
            availableSlots = 6,
            slotStates = listOf(
                "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE", "OCCUPIED",
                "AVAILABLE", "AVAILABLE", "OCCUPIED", "OCCUPIED", "AVAILABLE"
            ),
            powerWatts = 30,
            simulated = true,
            activeAdId = "ad_demo_2",
        ),
    )

    val defaultPricingPlans: List<PricingPlan> = listOf(
        PricingPlan(id = "plan_10", durationMinutes = 10, priceInr = 10, label = "10 Minutes", enabled = true, sortOrder = 1),
        PricingPlan(id = "plan_20", durationMinutes = 20, priceInr = 20, label = "20 Minutes", enabled = true, sortOrder = 2),
        PricingPlan(id = "plan_30", durationMinutes = 30, priceInr = 30, label = "30 Minutes", enabled = true, sortOrder = 3),
        PricingPlan(id = "plan_40", durationMinutes = 40, priceInr = 40, label = "40 Minutes", enabled = true, sortOrder = 4),
        PricingPlan(id = "plan_50", durationMinutes = 50, priceInr = 50, label = "50 Minutes", enabled = true, sortOrder = 5),
        PricingPlan(id = "plan_60", durationMinutes = 60, priceInr = 60, label = "60 Minutes", enabled = true, sortOrder = 6),
    )

    val defaultAdCampaigns: List<AdCampaign> = listOf(
        AdCampaign(
            id = "ad_demo_1",
            title = "Smart Mobility India",
            advertiserName = "VoltXnes Network",
            headline = "Powering Phones. Powering Brands.",
            subtext = "Dual HD vertical ad screens on every triangular VoltXnes kiosk across transit hubs.",
            status = AdStatus.ACTIVE.name,
            machineCodes = listOf("VX-001", "VX-003", "VX-004", "VX-006", "VX-008", "VX-009", "VX-011"),
            startDateMillis = System.currentTimeMillis() - 86400000L * 7,
            endDateMillis = System.currentTimeMillis() + 86400000L * 60,
        ),
        AdCampaign(
            id = "ad_demo_2",
            title = "Zero-Latency UPI Transit",
            advertiserName = "MetroPay Demo",
            headline = "Scan. Lock. Fast Charge.",
            subtext = "10 secure steel lockers with surge-protected USB-C & Lightning fast power.",
            status = AdStatus.ACTIVE.name,
            machineCodes = listOf("VX-002", "VX-005", "VX-007", "VX-010", "VX-012"),
            startDateMillis = System.currentTimeMillis() - 86400000L * 3,
            endDateMillis = System.currentTimeMillis() + 86400000L * 45,
        ),
    )

    val howToSteps: List<Triple<String, String, String>> = listOf(
        Triple("01", "Select Locker Slot", "Pick any green available compartment from slots 01 to 10."),
        Triple("02", "Choose Duration", "Select 10 to 60 minutes (₹1/min configurable demo pricing)."),
        Triple("03", "Complete Payment", "Pay securely via dynamic UPI QR, GPay, PhonePe, or Paytm."),
        Triple("04", "Get 6-Digit PIN", "Receive your unique temporary one-time locker PIN."),
        Triple("05", "Plug In & Lock", "Connect your phone inside the locker and close the door firmly."),
        Triple("06", "Unlock & Retrieve", "Enter your temporary PIN when charging completes or anytime."),
    )
}
