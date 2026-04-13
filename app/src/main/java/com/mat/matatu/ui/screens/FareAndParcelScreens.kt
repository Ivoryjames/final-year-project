@file:OptIn(ExperimentalMaterial3Api::class)

package com.mat.matatu.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mat.matatu.data.FirestoreRepository
import com.mat.matatu.data.Parcel
import com.mat.matatu.data.SessionStore
import com.mat.matatu.ui.theme.*

// ══════════════════════════════════════════════════════════════
//  FARE CONFIRMATION SCREEN
//  Conductor confirms or disputes each passenger's fare
// ══════════════════════════════════════════════════════════════

@Composable
fun FareConfirmationScreen(navController: NavController) {
    val passengers = SessionStore.passengerList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(
            title = "Fare Confirmation",
            subtitle = "Confirm each passenger's fare",
            onBack = { navController.popBackStack() }
        )

        if (passengers.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Default.ReceiptLong,
                    message = "No passengers registered yet.\nPassengers must register first."
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                // Summary bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaTSurface)
                        .border(1.dp, MaTBorder, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    FareSummaryItem(
                        label = "Total Passengers",
                        value = passengers.size.toString(),
                        color = MaTTextPrimary
                    )
                    FareSummaryItem(
                        label = "Confirmed",
                        value = passengers.count { it.fareConfirmed }.toString(),
                        color = MaTGreen
                    )
                    FareSummaryItem(
                        label = "Disputed",
                        value = passengers.count { it.fareDisputed }.toString(),
                        color = MaTRed
                    )
                    FareSummaryItem(
                        label = "Total KES",
                        value = passengers
                            .filter { it.fareConfirmed }
                            .sumOf { it.fare }
                            .toInt()
                            .toString(),
                        color = MaTAmber
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "Tap Confirm or Dispute for each passenger",
                    color = MaTTextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Spacer(Modifier.height(10.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(passengers) { passenger ->
                        FareConfirmCard(
                            seatNum   = passenger.seatNumber,
                            name      = passenger.name,
                            dropOff   = passenger.dropOff,
                            fare      = passenger.fare,
                            confirmed = passenger.fareConfirmed,
                            disputed  = passenger.fareDisputed,
                            onConfirm = {
                                SessionStore.confirmFare(passenger.id)
                                FirestoreRepository.updateFareStatus(
                                    passenger.id, confirmed = true
                                )
                            },
                            onDispute = {
                                SessionStore.disputeFare(passenger.id)
                                FirestoreRepository.updateFareStatus(
                                    passenger.id, confirmed = false
                                )
                            }
                        )
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
fun FareConfirmCard(
    seatNum: Int,
    name: String,
    dropOff: String,
    fare: Double,
    confirmed: Boolean,
    disputed: Boolean,
    onConfirm: () -> Unit,
    onDispute: () -> Unit
) {
    val statusColor = when {
        confirmed -> MaTGreen
        disputed  -> MaTRed
        else      -> MaTBorder
    }
    val statusLabel = when {
        confirmed -> "Confirmed"
        disputed  -> "Disputed"
        else      -> "Pending"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaTSurface)
            .border(1.dp, statusColor.copy(alpha = if (confirmed || disputed) 0.5f else 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Top row — name + status badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaTSurface2),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "#$seatNum",
                        color = MaTTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(name, color = MaTTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = MaTGreen, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(dropOff, color = MaTTextSecondary, fontSize = 12.sp)
                    }
                }
            }

            // Status badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(statusLabel, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(12.dp))
        Divider(color = MaTBorder, thickness = 0.5.dp)
        Spacer(Modifier.height(12.dp))

        // Fare amount
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Passenger declared fare", color = MaTTextSecondary, fontSize = 11.sp)
                Text(
                    "KES ${fare.toInt()}",
                    color = MaTAmber,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Action buttons — only show if not yet actioned
            if (!confirmed && !disputed) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Dispute button
                    OutlinedButton(
                        onClick = onDispute,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaTRed),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaTRed),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Close, null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Dispute", fontSize = 13.sp)
                    }

                    // Confirm button
                    Button(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaTGreen),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Check, null, tint = Color(0xFF003319), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Confirm", fontSize = 13.sp, color = Color(0xFF003319))
                    }
                }
            } else {
                // Already actioned — show icon
                Icon(
                    if (confirmed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    null,
                    tint = if (confirmed) MaTGreen else MaTRed,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Disputed message
        AnimatedVisibility(visible = disputed) {
            Column {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaTRed.copy(alpha = 0.08f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, null, tint = MaTRed, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Fare disputed — resolve verbally with passenger.",
                        color = MaTRed,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun FareSummaryItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(label, color = MaTTextSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
    }
}


// ══════════════════════════════════════════════════════════════
//  PARCEL REGISTRATION SCREEN
//  Conductor registers a parcel on the matatu
// ══════════════════════════════════════════════════════════════

@Composable
fun ParcelRegistrationScreen(navController: NavController) {
    var senderName     by remember { mutableStateOf("") }
    var senderPhone    by remember { mutableStateOf("") }
    var recipientName  by remember { mutableStateOf("") }
    var recipientPhone by remember { mutableStateOf("") }
    var destination    by remember { mutableStateOf("") }
    var nokName        by remember { mutableStateOf("") }
    var nokPhone       by remember { mutableStateOf("") }
    var description    by remember { mutableStateOf("") }
    var stageExpanded  by remember { mutableStateOf(false) }

    val route = SessionStore.currentRoute.value
    val stages = route?.stages ?: listOf("No active route — start trip first")

    // Validation errors
    var senderError    by remember { mutableStateOf(false) }
    var recipientError by remember { mutableStateOf(false) }
    var destError      by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(
            title = "Parcel Registration",
            subtitle = "Register a parcel on this trip",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Info banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaTAmber.copy(alpha = 0.1f))
                    .border(1.dp, MaTAmber.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Inventory2, null, tint = MaTAmber, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "Register parcels being transported. The recipient's next-of-kin will be notified upon safe delivery.",
                    color = MaTTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel("SENDER DETAILS")

            MaTTextField(
                value = senderName,
                onValueChange = { senderName = it; senderError = false },
                label = "Sender Full Name",
                icon = Icons.Default.Person,
                isError = senderError,
                errorMsg = "Sender name is required"
            )
            Spacer(Modifier.height(12.dp))
            MaTTextField(
                value = senderPhone,
                onValueChange = { senderPhone = it },
                label = "Sender Phone Number",
                icon = Icons.Default.Phone
            )

            Spacer(Modifier.height(24.dp))
            SectionLabel("RECIPIENT DETAILS")

            MaTTextField(
                value = recipientName,
                onValueChange = { recipientName = it; recipientError = false },
                label = "Recipient Full Name",
                icon = Icons.Default.PersonPin,
                isError = recipientError,
                errorMsg = "Recipient name is required"
            )
            Spacer(Modifier.height(12.dp))
            MaTTextField(
                value = recipientPhone,
                onValueChange = { recipientPhone = it },
                label = "Recipient Phone Number",
                icon = Icons.Default.Phone
            )

            Spacer(Modifier.height(24.dp))
            SectionLabel("DELIVERY DETAILS")

            // Destination stage dropdown
            Text("Drop-Off Stage", color = MaTTextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))

            ExposedDropdownMenuBox(
                expanded = stageExpanded,
                onExpandedChange = { stageExpanded = it }
            ) {
                OutlinedTextField(
                    value = if (destination.isBlank()) "Select destination stage" else destination,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    leadingIcon = {
                        Icon(Icons.Default.LocationOn, null, tint = if (destError) MaTRed else MaTAmber)
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(stageExpanded) },
                    colors = matTextFieldColors(),
                    isError = destError,
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = stageExpanded,
                    onDismissRequest = { stageExpanded = false }
                ) {
                    stages.forEach { stage ->
                        DropdownMenuItem(
                            text = { Text(stage, color = MaTTextPrimary) },
                            onClick = {
                                destination = stage
                                stageExpanded = false
                                destError = false
                            },
                            modifier = Modifier.background(MaTSurface)
                        )
                    }
                }
            }
            if (destError) {
                Text("Please select a destination", color = MaTRed, fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp))
            }

            Spacer(Modifier.height(12.dp))
            MaTTextField(
                value = description,
                onValueChange = { description = it },
                label = "Parcel Description (optional)",
                icon = Icons.Default.Inventory2
            )

            Spacer(Modifier.height(24.dp))
            SectionLabel("NEXT-OF-KIN NOTIFICATION")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaTBlue.copy(alpha = 0.08f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, null, tint = MaTBlue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "NOK will be notified when parcel is marked as delivered.",
                    color = MaTTextSecondary,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(12.dp))
            MaTTextField(
                value = nokName,
                onValueChange = { nokName = it },
                label = "Next-of-Kin Name (optional)",
                icon = Icons.Default.FamilyRestroom
            )
            Spacer(Modifier.height(12.dp))
            MaTTextField(
                value = nokPhone,
                onValueChange = { nokPhone = it },
                label = "Next-of-Kin Phone (optional)",
                icon = Icons.Default.Phone
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    senderError    = senderName.isBlank()
                    recipientError = recipientName.isBlank()
                    destError      = destination.isBlank()

                    if (!senderError && !recipientError && !destError) {
                        val parcel = SessionStore.addParcel(
                            senderName     = senderName,
                            senderPhone    = senderPhone,
                            recipientName  = recipientName,
                            recipientPhone = recipientPhone,
                            destination    = destination,
                            description    = description,
                            nokName        = nokName,
                            nokPhone       = nokPhone
                        )
                        FirestoreRepository.saveParcel(parcel)
                        navController.navigate("parcel_confirmation")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaTAmber)
            ) {
                Icon(Icons.Default.Inventory2, null, tint = Color(0xFF1A1A00))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Register Parcel",
                    color = Color(0xFF1A1A00),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ══════════════════════════════════════════════════════════════
//  PARCEL CONFIRMATION SCREEN
// ══════════════════════════════════════════════════════════════

@Composable
fun ParcelConfirmationScreen(navController: NavController) {
    val parcel = SessionStore.parcelList.lastOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaTAmber.copy(alpha = 0.15f))
                .border(2.dp, MaTAmber, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Inventory2, null, tint = MaTAmber, modifier = Modifier.size(48.dp))
        }

        Spacer(Modifier.height(24.dp))
        Text("Parcel Registered!", color = MaTTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "The parcel has been logged.\nNOK will be notified on delivery.",
            color = MaTTextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaTSurface)
                .border(1.dp, MaTBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Text("Parcel #${parcel?.id ?: "—"}", color = MaTAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            ConfirmRow("Sender",       parcel?.senderName    ?: "—")
            ConfirmRow("Recipient",    parcel?.recipientName ?: "—")
            ConfirmRow("Destination",  parcel?.destination   ?: "—")
            ConfirmRow("Description",  parcel?.description?.ifBlank { "Not specified" } ?: "—")
            if ((parcel?.nokName ?: "").isNotBlank()) {
                ConfirmRow("NOK Contact", parcel?.nokName ?: "—")
                ConfirmRow("NOK Alert",   "Will be sent on delivery ✓")
            }
        }

        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = {
                navController.navigate("conductor_home") {
                    popUpTo("conductor_home") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaTAmber),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaTAmber)
        ) {
            Text("Back to Dashboard", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ══════════════════════════════════════════════════════════════
//  PARCEL LIST SCREEN (conductor sees all parcels this trip)
// ══════════════════════════════════════════════════════════════

@Composable
fun ParcelListScreen(navController: NavController) {
    val parcels = SessionStore.parcelList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(
            title = "Parcels",
            subtitle = "${parcels.size} registered this trip",
            onBack = { navController.popBackStack() }
        )

        if (parcels.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Default.Inventory2,
                    message = "No parcels registered yet.\nUse the Register Parcel button."
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(parcels) { parcel ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaTSurface)
                            .border(
                                1.dp,
                                if (parcel.isDelivered) MaTGreen.copy(alpha = 0.4f) else MaTBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Inventory2,
                                    null,
                                    tint = MaTAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Parcel #${parcel.id}",
                                    color = MaTAmber,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                if (parcel.isDelivered) "Delivered" else "In Transit",
                                color = if (parcel.isDelivered) MaTGreen else MaTBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        (if (parcel.isDelivered) MaTGreen else MaTBlue).copy(alpha = 0.15f)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Divider(color = MaTBorder, thickness = 0.5.dp)
                        Spacer(Modifier.height(10.dp))

                        ConfirmRow("From",        parcel.senderName)
                        ConfirmRow("To",          parcel.recipientName)
                        ConfirmRow("Destination", parcel.destination)
                        if (parcel.description.isNotBlank()) {
                            ConfirmRow("Item", parcel.description)
                        }

                        if (!parcel.isDelivered) {
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    SessionStore.markParcelDelivered(parcel.id)
                                    FirestoreRepository.markParcelDelivered(parcel.id)
                                },
                                modifier = Modifier.fillMaxWidth().height(40.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaTGreen)
                            ) {
                                Text(
                                    "Mark as Delivered",
                                    color = Color(0xFF003319),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else if (parcel.nokName.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaTBlue.copy(alpha = 0.08f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    null,
                                    tint = MaTBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "NOK notified: ${parcel.nokName}",
                                    color = MaTTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}