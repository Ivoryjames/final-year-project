package com.mat.matatu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.mat.matatu.data.RouteRepository
import com.mat.matatu.data.SessionStore
import com.mat.matatu.ui.theme.*
import com.mat.matatu.data.FirestoreRepository

// ─── Passenger Home ─────────────────────────────────────────────

@Composable
fun PassengerHomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        // Top Bar
        TopAppBarMaT(
            title = "Passenger",
            subtitle = "Matatu Transport System",
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Greeting card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaTGreen.copy(alpha = 0.12f))
                    .border(1.dp, MaTGreen.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text("Where are you going?", color = MaTTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Register your drop-off point and\nset your next-of-kin contact.", color = MaTTextSecondary, fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(32.dp))

            // Action cards
            ActionCard(
                icon = Icons.Default.LocationOn,
                title = "Register Drop-Off Point",
                subtitle = "Select your stage and confirm fare",
                color = MaTGreen,
                onClick = { navController.navigate("passenger_dropoff") }
            )

            Spacer(Modifier.height(16.dp))

            ActionCard(
                icon = Icons.Default.FamilyRestroom,
                title = "Set Next-of-Kin",
                subtitle = "Notify family when you arrive safely",
                color = MaTBlue,
                onClick = { navController.navigate("passenger_nok") }
            )

            Spacer(Modifier.height(32.dp))

            // Info strip
            InfoStrip()
        }
    }
}

// ─── Drop-Off Registration Screen ───────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerDropOffScreen(navController: NavController) {
    var name by remember { mutableStateOf(SessionStore.formName.value) }
    var phone by remember { mutableStateOf(SessionStore.formPhone.value) }
    var selectedRoute by remember { mutableStateOf(RouteRepository.routes.first()) }
    var selectedStage by remember { mutableStateOf(selectedRoute.stages.last()) }
    var fareText by remember { mutableStateOf("50") }
    var routeExpanded by remember { mutableStateOf(false) }
    var stageExpanded by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(title = "Drop-Off Registration", subtitle = "Step 1 of 2", onBack = { navController.popBackStack() })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            SectionLabel("Your Details")

            MaTTextField(
                value = name,
                onValueChange = { name = it; nameError = false },
                label = "Full Name",
                icon = Icons.Default.Person,
                isError = nameError,
                errorMsg = "Name is required"
            )

            Spacer(Modifier.height(12.dp))

            MaTTextField(
                value = phone,
                onValueChange = { phone = it; phoneError = false },
                label = "Phone Number (e.g. 0712345678)",
                icon = Icons.Default.Phone,
                isError = phoneError,
                errorMsg = "Valid phone number required"
            )

            Spacer(Modifier.height(24.dp))
            SectionLabel("Trip Details")

            // Route Dropdown
            Text("Select Route", color = MaTTextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            ExposedDropdownMenuBox(expanded = routeExpanded, onExpandedChange = { routeExpanded = it }) {
                OutlinedTextField(
                    value = selectedRoute.name,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(routeExpanded) },
                    colors = matTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = routeExpanded, onDismissRequest = { routeExpanded = false }) {
                    RouteRepository.routes.forEach { route ->
                        DropdownMenuItem(
                            text = { Text(route.name, color = MaTTextPrimary) },
                            onClick = {
                                selectedRoute = route
                                selectedStage = route.stages.last()
                                routeExpanded = false
                            },
                            modifier = Modifier.background(MaTSurface)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Stage Dropdown
            Text("Drop-Off Stage", color = MaTTextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            ExposedDropdownMenuBox(expanded = stageExpanded, onExpandedChange = { stageExpanded = it }) {
                OutlinedTextField(
                    value = selectedStage,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = MaTGreen) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(stageExpanded) },
                    colors = matTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = stageExpanded, onDismissRequest = { stageExpanded = false }) {
                    selectedRoute.stages.forEach { stage ->
                        DropdownMenuItem(
                            text = { Text(stage, color = MaTTextPrimary) },
                            onClick = { selectedStage = stage; stageExpanded = false },
                            modifier = Modifier.background(MaTSurface)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            MaTTextField(
                value = fareText,
                onValueChange = { fareText = it },
                label = "Agreed Fare (KES)",
                icon = Icons.Default.Payments
            )

            Spacer(Modifier.height(32.dp))

            // Fare summary card
            FareSummaryCard(route = selectedRoute.name, stage = selectedStage, fare = fareText.toDoubleOrNull() ?: 0.0)

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    nameError = name.isBlank()
                    phoneError = phone.length < 10
                    if (!nameError && !phoneError) {
                        SessionStore.formName.value = name
                        SessionStore.formPhone.value = phone
                        SessionStore.formDropOff.value = selectedStage
                        SessionStore.formFare.value = fareText
                        SessionStore.currentRoute.value = selectedRoute
                        navController.navigate("passenger_nok")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaTGreen)
            ) {
                Text("Continue to Next-of-Kin →", color = Color(0xFF003319), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─── Next-of-Kin Screen ─────────────────────────────────────────

@Composable
fun NextOfKinScreen(navController: NavController) {
    var nokName by remember { mutableStateOf(SessionStore.formNokName.value) }
    var nokPhone by remember { mutableStateOf(SessionStore.formNokPhone.value) }
    var skipNok by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(title = "Next-of-Kin", subtitle = "Step 2 of 2", onBack = { navController.popBackStack() })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Info banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaTBlue.copy(alpha = 0.12f))
                    .border(1.dp, MaTBlue.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Info, null, tint = MaTBlue, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    "Your next-of-kin will receive a notification when you arrive safely at your drop-off point.",
                    color = MaTTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            Spacer(Modifier.height(28.dp))
            SectionLabel("Emergency Contact Details")

            MaTTextField(
                value = nokName,
                onValueChange = { nokName = it },
                label = "Next-of-Kin Full Name",
                icon = Icons.Default.PersonAdd,
                enabled = !skipNok
            )

            Spacer(Modifier.height(12.dp))

            MaTTextField(
                value = nokPhone,
                onValueChange = { nokPhone = it },
                label = "Next-of-Kin Phone Number",
                icon = Icons.Default.Phone,
                enabled = !skipNok
            )

            Spacer(Modifier.height(16.dp))

            // Skip option
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { skipNok = !skipNok }
            ) {
                Checkbox(
                    checked = skipNok,
                    onCheckedChange = { skipNok = it },
                    colors = CheckboxDefaults.colors(checkedColor = MaTGreen)
                )
                Spacer(Modifier.width(8.dp))
                Text("Skip next-of-kin for this trip", color = MaTTextSecondary, fontSize = 14.sp)
            }

            Spacer(Modifier.height(32.dp))

            // Trip summary
            TripSummaryCard()

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    SessionStore.formNokName.value = if (skipNok) "" else nokName
                    SessionStore.formNokPhone.value = if (skipNok) "" else nokPhone
                    // Register passenger in session store
                    val newPassenger = SessionStore.addPassenger(
                        name = SessionStore.formName.value,
                        phone = SessionStore.formPhone.value,
                        dropOff = SessionStore.formDropOff.value,
                        fare = SessionStore.formFare.value.toDoubleOrNull() ?: 0.0,
                        nokName = if (skipNok) "" else nokName,
                        nokPhone = if (skipNok) "" else nokPhone
                    )
                    FirestoreRepository.savePassenger(newPassenger)
                    navController.navigate("passenger_confirmation")
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaTGreen)
            ) {
                Text("Confirm Booking", color = Color(0xFF003319), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─── Booking Confirmation Screen ─────────────────────────────────

@Composable
fun BookingConfirmationScreen(navController: NavController) {
    val passenger = SessionStore.passengerList.lastOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        // Success icon
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(MaTGreen.copy(alpha = 0.15f))
                .border(2.dp, MaTGreen, androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = MaTGreen, modifier = Modifier.size(52.dp))
        }

        Spacer(Modifier.height(24.dp))
        Text("Booking Confirmed!", color = MaTTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Your drop-off point has been registered\nwith the conductor.", color = MaTTextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)

        Spacer(Modifier.height(32.dp))

        // Booking detail card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaTSurface)
                .border(1.dp, MaTBorder, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            ConfirmRow("Passenger", passenger?.name ?: "—")
            ConfirmRow("Drop-Off Stage", passenger?.dropOff ?: "—")
            ConfirmRow("Fare (KES)", "KES ${passenger?.fare?.toInt() ?: 0}")
            ConfirmRow("Seat Number", "#${passenger?.seatNumber ?: "—"}")
            if ((passenger?.nokName ?: "").isNotBlank()) {
                ConfirmRow("NOK Contact", passenger?.nokName ?: "—")
                ConfirmRow("NOK notified on arrival", "Yes ✓")
            } else {
                ConfirmRow("NOK Notification", "Not set")
            }
        }

        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = {
                navController.navigate("passenger_home") {
                    popUpTo("passenger_home") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaTGreen),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaTGreen)
        ) {
            Text("Done", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ─── Shared Composables ──────────────────────────────────────────

@Composable
fun ConfirmRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaTTextSecondary, fontSize = 14.sp)
        Text(value, color = MaTTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
    Divider(color = MaTBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
}

@Composable
fun FareSummaryCard(route: String, stage: String, fare: Double) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaTSurface2)
            .border(1.dp, MaTBorder, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text("Booking Summary", color = MaTTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Route", color = MaTTextSecondary, fontSize = 13.sp)
            Text(route, color = MaTTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Drop-Off", color = MaTTextSecondary, fontSize = 13.sp)
            Text(stage, color = MaTGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Fare", color = MaTTextSecondary, fontSize = 13.sp)
            Text("KES ${fare.toInt()}", color = MaTTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TripSummaryCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaTSurface2)
            .border(1.dp, MaTBorder, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text("Trip Summary", color = MaTTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(10.dp))
        Text("Name: ${SessionStore.formName.value}", color = MaTTextPrimary, fontSize = 13.sp)
        Text("Drop-Off: ${SessionStore.formDropOff.value}", color = MaTGreen, fontSize = 13.sp)
        Text("Fare: KES ${SessionStore.formFare.value}", color = MaTTextPrimary, fontSize = 13.sp)
    }
}

@Composable
fun InfoStrip() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaTSurface)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Shield, null, tint = MaTGreen, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text("Your trip data is secured and shared only with your conductor.", color = MaTTextSecondary, fontSize = 12.sp)
    }
}