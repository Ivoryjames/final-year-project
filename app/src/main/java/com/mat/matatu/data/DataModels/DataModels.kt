package com.mat.matatu.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf

// ══════════════════════════════════════════════════════════════
//  DATA MODELS
//  Replace your entire 03_DataModels.kt with this file
// ══════════════════════════════════════════════════════════════

// ── Passenger (added fareConfirmed + fareDisputed fields) ──────
data class Passenger(
    val id: Int,
    val name: String,
    val phone: String,
    val dropOff: String,
    val fare: Double,
    val nokName: String = "",
    val nokPhone: String = "",
    var hasArrived: Boolean = false,
    val seatNumber: Int = id,
    val fareConfirmed: Boolean = false,   // ← NEW
    val fareDisputed: Boolean = false     // ← NEW
)

// ── Parcel (brand new model) ───────────────────────────────────
data class Parcel(
    val id: Int,
    val senderName: String,
    val senderPhone: String,
    val recipientName: String,
    val recipientPhone: String,
    val destination: String,
    val description: String = "",
    val nokName: String = "",
    val nokPhone: String = "",
    val isDelivered: Boolean = false,
    val routeName: String = ""
)

// ── Route ──────────────────────────────────────────────────────
data class Route(
    val id: Int,
    val name: String,
    val stages: List<String>
)

// ── Trip Report ────────────────────────────────────────────────
data class TripReport(
    val date: String,
    val route: String,
    val totalPassengers: Int,
    val totalFare: Double,
    val completedDropOffs: Int,
    val notificationsSet: Int,
    val totalParcels: Int = 0,          // ← NEW
    val confirmedFares: Int = 0         // ← NEW
)

// ══════════════════════════════════════════════════════════════
//  ROUTE REPOSITORY
// ══════════════════════════════════════════════════════════════

object RouteRepository {
    val routes = listOf(
        Route(1, "Nairobi CBD → Westlands", listOf(
            "Nairobi CBD (GPO)", "University Way", "Museum Hill",
            "Westlands Roundabout", "ABC Place", "Westgate Mall", "Sarit Centre"
        )),
        Route(2, "Nairobi → Thika Road", listOf(
            "Nairobi CBD", "Pangani", "Muthaiga", "Roysambu",
            "Garden City", "Kahawa West", "Githurai 44", "Thika Town"
        )),
        Route(3, "Nairobi → Rongai", listOf(
            "Nairobi CBD", "South B", "South C", "Langata",
            "Karen", "Rongai Stage 1", "Rongai Stage 2"
        )),
        Route(4, "Nairobi → Eastleigh", listOf(
            "Nairobi CBD", "Ngara", "Eastleigh 1st Ave",
            "Eastleigh 5th Ave", "Pumwani", "Mathare"
        )),
        Route(5, "Nairobi → Kiambu", listOf(
            "Nairobi CBD", "Ruiru", "Kiambu Town",
            "Ndumberi", "Limuru Road", "Kiambu Stage"
        ))
    )

    fun getById(id: Int) = routes.find { it.id == id }
}

// ══════════════════════════════════════════════════════════════
//  SESSION STORE
//  In-memory state — acts as session database
// ══════════════════════════════════════════════════════════════

object SessionStore {

    var currentRoute        = mutableStateOf<Route?>(null)
    var currentVehicleReg   = mutableStateOf("KCA 001X")
    var conductorName       = mutableStateOf("James Mwangi")
    var driverName          = mutableStateOf("Peter Kamau")
    var tripStarted         = mutableStateOf(false)
    var currentStageIndex   = mutableStateOf(0)

    val passengerList       = mutableStateListOf<Passenger>()
    val parcelList          = mutableStateListOf<Parcel>()       // ← NEW
    val notifications       = mutableStateListOf<String>()

    val tripReports = mutableStateListOf(
        TripReport("2025-12-01", "CBD → Westlands", 14, 700.0,  14, 6, 2, 12),
        TripReport("2025-12-02", "CBD → Thika",     18, 1080.0, 17, 8, 1, 16),
        TripReport("2025-12-03", "CBD → Rongai",    12, 840.0,  12, 4, 3, 10),
        TripReport("2025-12-04", "CBD → Kiambu",    9,  540.0,  9,  3, 0,  9),
    )

    private var nextPassengerId = 1
    private var nextParcelId    = 1                              // ← NEW

    // ── Add passenger ──────────────────────────────────────────
    fun addPassenger(
        name: String,
        phone: String,
        dropOff: String,
        fare: Double,
        nokName: String,
        nokPhone: String
    ): Passenger {
        val p = Passenger(
            id         = nextPassengerId++,
            name       = name,
            phone      = phone,
            dropOff    = dropOff,
            fare       = fare,
            nokName    = nokName,
            nokPhone   = nokPhone,
            seatNumber = passengerList.size + 1
        )
        passengerList.add(p)
        return p
    }

    // ── Mark passenger arrived ─────────────────────────────────
    fun markArrived(passengerId: Int) {
        val idx = passengerList.indexOfFirst { it.id == passengerId }
        if (idx >= 0) {
            val p = passengerList[idx]
            passengerList[idx] = p.copy(hasArrived = true)
            if (p.nokPhone.isNotBlank()) {
                notifications.add("NOK notified: ${p.nokName} — ${p.name} arrived at ${p.dropOff}")
            }
        }
    }

    // ── Confirm fare ───────────────────────────────────────────
    fun confirmFare(passengerId: Int) {                          // ← NEW
        val idx = passengerList.indexOfFirst { it.id == passengerId }
        if (idx >= 0) {
            passengerList[idx] = passengerList[idx].copy(
                fareConfirmed = true,
                fareDisputed  = false
            )
        }
    }

    // ── Dispute fare ───────────────────────────────────────────
    fun disputeFare(passengerId: Int) {                          // ← NEW
        val idx = passengerList.indexOfFirst { it.id == passengerId }
        if (idx >= 0) {
            passengerList[idx] = passengerList[idx].copy(
                fareDisputed  = true,
                fareConfirmed = false
            )
        }
    }

    // ── Add parcel ─────────────────────────────────────────────
    fun addParcel(                                               // ← NEW
        senderName: String,
        senderPhone: String,
        recipientName: String,
        recipientPhone: String,
        destination: String,
        description: String,
        nokName: String,
        nokPhone: String
    ): Parcel {
        val parcel = Parcel(
            id             = nextParcelId++,
            senderName     = senderName,
            senderPhone    = senderPhone,
            recipientName  = recipientName,
            recipientPhone = recipientPhone,
            destination    = destination,
            description    = description,
            nokName        = nokName,
            nokPhone       = nokPhone,
            routeName      = currentRoute.value?.name ?: ""
        )
        parcelList.add(parcel)
        return parcel
    }

    // ── Mark parcel delivered ──────────────────────────────────
    fun markParcelDelivered(parcelId: Int) {                     // ← NEW
        val idx = parcelList.indexOfFirst { it.id == parcelId }
        if (idx >= 0) {
            val parcel = parcelList[idx]
            parcelList[idx] = parcel.copy(isDelivered = true)
            if (parcel.nokPhone.isNotBlank()) {
                notifications.add(
                    "NOK notified: ${parcel.nokName} — parcel for ${parcel.recipientName} delivered at ${parcel.destination}"
                )
            }
        }
    }

    // ── Helpers ────────────────────────────────────────────────
    fun totalFare()     = passengerList.filter { it.fareConfirmed }.sumOf { it.fare }
    fun arrivedCount()  = passengerList.count { it.hasArrived }
    fun confirmedFares()= passengerList.count { it.fareConfirmed }

    // ── End trip ───────────────────────────────────────────────
    fun endTrip() {
        val route = currentRoute.value
        if (route != null && passengerList.isNotEmpty()) {
            tripReports.add(0, TripReport(
                date              = java.text.SimpleDateFormat(
                    "yyyy-MM-dd", java.util.Locale.getDefault()
                ).format(java.util.Date()),
                route             = route.name,
                totalPassengers   = passengerList.size,
                totalFare         = totalFare(),
                completedDropOffs = arrivedCount(),
                notificationsSet  = notifications.size,
                totalParcels      = parcelList.size,         // ← NEW
                confirmedFares    = confirmedFares()         // ← NEW
            ))
        }
        passengerList.clear()
        parcelList.clear()                                   // ← NEW
        notifications.clear()
        tripStarted.value      = false
        currentStageIndex.value = 0
    }

    // ── Form state (shared between passenger screens) ──────────
    var formName    = mutableStateOf("")
    var formPhone   = mutableStateOf("")
    var formDropOff = mutableStateOf("")
    var formFare    = mutableStateOf("")
    var formNokName = mutableStateOf("")
    var formNokPhone= mutableStateOf("")
}