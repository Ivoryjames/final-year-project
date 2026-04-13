package com.mat.matatu.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

// ══════════════════════════════════════════════════════════════
//  Replace your entire 10_FirebaseRepository.kt with this file
// ══════════════════════════════════════════════════════════════

object AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    fun register(
        email: String,
        password: String,
        name: String,
        phone: String,
        role: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (email.isBlank() || password.length < 6) {
            onError("Password must be at least 6 characters"); return
        }
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                val userDoc = mapOf(
                    "uid" to uid, "name" to name, "email" to email.trim(),
                    "phone" to phone, "role" to role,
                    "createdAt" to System.currentTimeMillis()
                )
                db.collection("users").document(uid).set(userDoc)
                    .addOnSuccessListener {
                        when (role) {
                            "driver"    -> SessionStore.driverName.value    = name
                            "conductor" -> SessionStore.conductorName.value = name
                        }
                        onSuccess()
                    }
                    .addOnFailureListener { e -> onError(e.message ?: "Failed to save profile") }
            }
            .addOnFailureListener { e ->
                val msg = when {
                    e.message?.contains("already") == true -> "This email is already registered."
                    e.message?.contains("badly formatted") == true -> "Invalid email format."
                    else -> e.message ?: "Registration failed"
                }
                onError(msg)
            }
    }

    fun login(
        email: String,
        password: String,
        role: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                db.collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        if (!doc.exists()) { onError("User profile not found."); return@addOnSuccessListener }
                        val storedRole = doc.getString("role") ?: ""
                        if (storedRole != role) {
                            auth.signOut()
                            onError("Wrong portal. You are registered as a $storedRole.")
                            return@addOnSuccessListener
                        }
                        val name = doc.getString("name") ?: ""
                        when (role) {
                            "driver"    -> SessionStore.driverName.value    = name
                            "conductor" -> SessionStore.conductorName.value = name
                        }
                        onSuccess()
                    }
                    .addOnFailureListener { e -> onError(e.message ?: "Failed to load profile") }
            }
            .addOnFailureListener { e ->
                val msg = when {
                    e.message?.contains("password is invalid") == true ||
                            e.message?.contains("no user record") == true -> "Incorrect email or password."
                    e.message?.contains("blocked") == true -> "Too many attempts. Try again later."
                    else -> e.message ?: "Login failed"
                }
                onError(msg)
            }
    }

    fun logout() { auth.signOut(); SessionStore.endTrip() }
    fun currentUserId() = auth.currentUser?.uid
    fun isLoggedIn()    = auth.currentUser != null
}

// ══════════════════════════════════════════════════════════════
//  FIRESTORE REPOSITORY
// ══════════════════════════════════════════════════════════════

object FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()

    // ── Save passenger ─────────────────────────────────────────
    fun savePassenger(passenger: Passenger, onDone: () -> Unit = {}) {
        val uid  = AuthRepository.currentUserId() ?: return
        val data = mapOf(
            "passengerId"   to passenger.id,
            "name"          to passenger.name,
            "phone"         to passenger.phone,
            "dropOff"       to passenger.dropOff,
            "fare"          to passenger.fare,
            "nokName"       to passenger.nokName,
            "nokPhone"      to passenger.nokPhone,
            "hasArrived"    to passenger.hasArrived,
            "fareConfirmed" to passenger.fareConfirmed,
            "fareDisputed"  to passenger.fareDisputed,
            "seatNumber"    to passenger.seatNumber,
            "routeName"     to (SessionStore.currentRoute.value?.name ?: ""),
            "registeredBy"  to uid,
            "timestamp"     to System.currentTimeMillis()
        )
        db.collection("trips").document(currentTripId())
            .collection("passengers").document(passenger.id.toString())
            .set(data).addOnSuccessListener { onDone() }
    }

    // ── Mark passenger arrived ─────────────────────────────────
    fun markPassengerArrived(passengerId: Int) {
        db.collection("trips").document(currentTripId())
            .collection("passengers").document(passengerId.toString())
            .update("hasArrived", true, "arrivedAt", System.currentTimeMillis())
    }

    // ── Update fare status (confirm or dispute) ────────────────
    fun updateFareStatus(passengerId: Int, confirmed: Boolean) {  // ← NEW
        db.collection("trips").document(currentTripId())
            .collection("passengers").document(passengerId.toString())
            .update(
                "fareConfirmed", confirmed,
                "fareDisputed",  !confirmed,
                "fareUpdatedAt", System.currentTimeMillis()
            )
    }

    // ── Save parcel ────────────────────────────────────────────
    fun saveParcel(parcel: Parcel, onDone: () -> Unit = {}) {     // ← NEW
        val uid  = AuthRepository.currentUserId() ?: return
        val data = mapOf(
            "parcelId"       to parcel.id,
            "senderName"     to parcel.senderName,
            "senderPhone"    to parcel.senderPhone,
            "recipientName"  to parcel.recipientName,
            "recipientPhone" to parcel.recipientPhone,
            "destination"    to parcel.destination,
            "description"    to parcel.description,
            "nokName"        to parcel.nokName,
            "nokPhone"       to parcel.nokPhone,
            "isDelivered"    to false,
            "routeName"      to parcel.routeName,
            "registeredBy"   to uid,
            "timestamp"      to System.currentTimeMillis()
        )
        db.collection("trips").document(currentTripId())
            .collection("parcels").document(parcel.id.toString())
            .set(data).addOnSuccessListener { onDone() }
    }

    // ── Mark parcel delivered ──────────────────────────────────
    fun markParcelDelivered(parcelId: Int) {                      // ← NEW
        db.collection("trips").document(currentTripId())
            .collection("parcels").document(parcelId.toString())
            .update(
                "isDelivered",  true,
                "deliveredAt",  System.currentTimeMillis()
            )
    }

    // ── Save trip report ───────────────────────────────────────
    fun saveTripReport(report: TripReport) {
        val conductorUid = AuthRepository.currentUserId() ?: return
        val data = mapOf(
            "date"              to report.date,
            "route"             to report.route,
            "totalPassengers"   to report.totalPassengers,
            "totalFare"         to report.totalFare,
            "completedDropOffs" to report.completedDropOffs,
            "notificationsSet"  to report.notificationsSet,
            "totalParcels"      to report.totalParcels,
            "confirmedFares"    to report.confirmedFares,
            "conductorUid"      to conductorUid,
            "vehicleReg"        to SessionStore.currentVehicleReg.value,
            "timestamp"         to System.currentTimeMillis()
        )
        db.collection("reports").add(data)
    }

    // ── Load reports ───────────────────────────────────────────
    fun loadReports(onLoaded: (List<TripReport>) -> Unit) {
        val uid = AuthRepository.currentUserId() ?: return
        db.collection("reports")
            .whereEqualTo("conductorUid", uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(20).get()
            .addOnSuccessListener { snapshot ->
                val reports = snapshot.documents.mapNotNull { doc ->
                    TripReport(
                        date              = doc.getString("date")  ?: "",
                        route             = doc.getString("route") ?: "",
                        totalPassengers   = (doc.getLong("totalPassengers")   ?: 0).toInt(),
                        totalFare         = doc.getDouble("totalFare")        ?: 0.0,
                        completedDropOffs = (doc.getLong("completedDropOffs") ?: 0).toInt(),
                        notificationsSet  = (doc.getLong("notificationsSet")  ?: 0).toInt(),
                        totalParcels      = (doc.getLong("totalParcels")      ?: 0).toInt(),
                        confirmedFares    = (doc.getLong("confirmedFares")    ?: 0).toInt()
                    )
                }
                onLoaded(reports)
            }
    }

    private fun currentTripId(): String {
        val uid  = AuthRepository.currentUserId() ?: "unknown"
        val date = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        return "${uid}_${date}"
    }
}