package com.mat.matatu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong

// ─── Conductor Home ─────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConductorHomeScreen(navController: NavController) {
    var routeExpanded by remember { mutableStateOf(false) }
    var selectedRoute by remember { mutableStateOf(RouteRepository.routes.first()) }
    val tripStarted by SessionStore.tripStarted

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(
            title = "Conductor Dashboard",
            subtitle = SessionStore.conductorName.value,
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Conductor info card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaTAmber.copy(alpha = 0.1f))
                    .border(1.dp, MaTAmber.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Badge, null, tint = MaTAmber, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(SessionStore.conductorName.value, color = MaTTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Vehicle: ${SessionStore.currentVehicleReg.value}", color = MaTTextSecondary, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Stats
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Passengers", SessionStore.passengerList.size.toString(), MaTGreen, Modifier.weight(1f))
                StatCard("Arrived", SessionStore.arrivedCount().toString(), MaTGreen, Modifier.weight(1f))
                StatCard("Fares ✓", SessionStore.confirmedFares().toString(), MaTAmber, Modifier.weight(1f))
                StatCard("Parcels", SessionStore.parcelList.size.toString(), MaTBlue, Modifier.weight(1f))
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel("Trip Management")

            if (!tripStarted) {
                // Route selector
                Text("Select Route", color = MaTTextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                ExposedDropdownMenuBox(expanded = routeExpanded, onExpandedChange = { routeExpanded = it }) {
                    OutlinedTextField(
                        value = selectedRoute.name,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        leadingIcon = { Icon(Icons.Default.Route, null, tint = MaTGreen) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(routeExpanded) },
                        colors = matTextFieldColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = routeExpanded, onDismissRequest = { routeExpanded = false }) {
                        RouteRepository.routes.forEach { route ->
                            DropdownMenuItem(
                                text = { Text(route.name, color = MaTTextPrimary) },
                                onClick = { selectedRoute = route; routeExpanded = false },
                                modifier = Modifier.background(MaTSurface)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        SessionStore.currentRoute.value = selectedRoute
                        SessionStore.tripStarted.value = true
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaTGreen)
                ) {
                    Icon(Icons.Default.PlayArrow, null, tint = Color(0xFF003319))
                    Spacer(Modifier.width(8.dp))
                    Text("Start Trip", color = Color(0xFF003319), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            } else {
                // Active trip card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaTGreen.copy(alpha = 0.1f))
                        .border(1.dp, MaTGreen.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RadioButtonChecked, null, tint = MaTGreen, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("TRIP ACTIVE", color = MaTGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(SessionStore.currentRoute.value?.name ?: "", color = MaTTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("${SessionStore.passengerList.size} passengers registered", color = MaTTextSecondary, fontSize = 13.sp)
                }

                Spacer(Modifier.height(16.dp))

                // Stage tracker
                SectionLabel("Stage Progress")
                StageTracker()

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { SessionStore.endTrip()

                        val lastReport = SessionStore.tripReports.firstOrNull()
                        if (lastReport != null) {
                            FirestoreRepository.saveTripReport(lastReport)
                        } },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaTRed)
                ) {
                    Icon(Icons.Default.Stop, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("End Trip & Generate Report", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel("Quick Actions")

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionBtn(Icons.Default.PeopleAlt, "Passengers", MaTGreen, Modifier.weight(1f)) {
                    navController.navigate("conductor_passengers")
                }
                QuickActionBtn(Icons.Default.BarChart, "Reports", MaTAmber, Modifier.weight(1f)) {
                    navController.navigate("conductor_reports")
                }
            }

            Spacer(Modifier.height(12.dp))


            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionBtn(Icons.Default.ReceiptLong, "Fares", MaTBlue, Modifier.weight(1f)) {
                    navController.navigate("fare_confirmation")
                }
                QuickActionBtn(Icons.Default.Inventory2, "Parcels", MaTAmber, Modifier.weight(1f)) {
                    navController.navigate("parcel_register")
                }
            }

            Spacer(Modifier.height(8.dp))

            // View parcels list button
            OutlinedButton(
                onClick = { navController.navigate("parcel_list") },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaTAmber),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaTAmber.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Inventory2, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("View Registered Parcels (${SessionStore.parcelList.size})", fontSize = 13.sp)
            }

            Spacer(Modifier.height(24.dp))

            // NOK Notifications log
            if (SessionStore.notifications.isNotEmpty()) {
                SectionLabel("NOK Notifications Sent")
                SessionStore.notifications.forEach { msg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaTBlue.copy(alpha = 0.08f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.NotificationsActive, null, tint = MaTBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(msg, color = MaTTextSecondary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun StageTracker() {
    val route = SessionStore.currentRoute.value ?: return
    var currentIdx by remember { mutableStateOf(SessionStore.currentStageIndex.value) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaTSurface)
            .border(1.dp, MaTBorder, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        route.stages.forEachIndexed { index, stage ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Dot indicator
                Box(
                    modifier = Modifier
                        .size(if (index == currentIdx) 14.dp else 10.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(
                            when {
                                index < currentIdx -> MaTGreen.copy(alpha = 0.5f)
                                index == currentIdx -> MaTGreen
                                else -> MaTBorder
                            }
                        )
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    stage,
                    color = if (index == currentIdx) MaTGreen else if (index < currentIdx) MaTTextSecondary else MaTTextSecondary.copy(alpha = 0.5f),
                    fontSize = if (index == currentIdx) 14.sp else 13.sp,
                    fontWeight = if (index == currentIdx) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )
                if (index == currentIdx) {
                    val passengersHere = SessionStore.passengerList.count { it.dropOff == stage }
                    if (passengersHere > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaTRed.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("$passengersHere alighting", color = MaTRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (index < route.stages.size - 1) {
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .width(2.dp)
                        .height(14.dp)
                        .background(if (index < currentIdx) MaTGreen.copy(alpha = 0.4f) else MaTBorder)
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        Divider(color = MaTBorder, thickness = 0.5.dp)
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { if (currentIdx > 0) { currentIdx--; SessionStore.currentStageIndex.value = currentIdx } },
                enabled = currentIdx > 0,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaTTextSecondary),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaTBorder),
                modifier = Modifier.weight(1f).height(38.dp)
            ) { Text("← Prev", fontSize = 13.sp) }

            Button(
                onClick = {
                    if (currentIdx < route.stages.size - 1) {
                        currentIdx++
                        SessionStore.currentStageIndex.value = currentIdx
                    }
                },
                enabled = currentIdx < route.stages.size - 1,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaTGreen),
                modifier = Modifier.weight(1f).height(38.dp)
            ) { Text("Next →", fontSize = 13.sp, color = Color(0xFF003319)) }
        }
    }
}

@Composable
fun QuickActionBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.15f)),
        contentPadding = PaddingValues(8.dp)
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = color, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

// ─── Passenger List Screen ───────────────────────────────────────

@Composable
fun PassengerListScreen(navController: NavController) {
    val passengers = SessionStore.passengerList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(
            title = "Passenger List",
            subtitle = "${passengers.size} registered",
            onBack = { navController.popBackStack() }
        )

        if (passengers.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Default.PeopleAlt, "No passengers registered for this trip.")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(passengers) { p ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaTSurface)
                            .border(1.dp, MaTBorder, RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("#${p.seatNumber} — ${p.name}", color = MaTTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(p.phone, color = MaTTextSecondary, fontSize = 13.sp)
                            }
                            Text(
                                if (p.hasArrived) "Arrived" else "On board",
                                color = if (p.hasArrived) MaTGreen else MaTAmber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background((if (p.hasArrived) MaTGreen else MaTAmber).copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = MaTGreen, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(p.dropOff, color = MaTTextSecondary, fontSize = 13.sp)
                            }
                            Text("KES ${p.fare.toInt()}", color = MaTAmber, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }

                        if (p.nokName.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Divider(color = MaTBorder, thickness = 0.5.dp)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FamilyRestroom, null, tint = MaTBlue, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("NOK: ${p.nokName} (${p.nokPhone})", color = MaTTextSecondary, fontSize = 12.sp)
                            }
                        }

                        if (!p.hasArrived) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    SessionStore.markArrived(p.id)
                                    FirestoreRepository.markPassengerArrived(p.id)  // ← ADD THIS
                                },
                                modifier = Modifier.fillMaxWidth().height(38.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaTGreen),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaTGreen)
                            ) {
                                Text("Mark as Arrived", fontSize = 13.sp)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

// ─── Reports Screen ─────────────────────────────────────────────

@Composable
fun ReportsScreen(navController: NavController) {
    val reports = SessionStore.tripReports

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(
            title = "Operational Reports",
            subtitle = "SACCO Analytics",
            onBack = { navController.popBackStack() }
        )

        if (reports.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Default.BarChart, "No trips completed yet.\nComplete a trip to see the report.")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary totals
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Total Trips", reports.size.toString(), MaTGreen, Modifier.weight(1f))
                        StatCard(
                            "Total Fare", "KES ${SessionStore.totalFare().toInt()}", MaTAmber, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(
                            "Passengers",
                            reports.sumOf { it.totalPassengers }.toString(),
                            MaTBlue,
                            Modifier.weight(1f)
                        )
                        StatCard(
                            "NOK Alerts",
                            reports.sumOf { it.notificationsSet }.toString(),
                            MaTTextSecondary,
                            Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Trip History", color = MaTTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                items(reports) { report ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaTSurface)
                            .border(1.dp, MaTBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(report.date, color = MaTTextSecondary, fontSize = 12.sp)
                            Text(
                                "KES ${report.totalFare.toInt()}",
                                color = MaTAmber,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(report.route, color = MaTTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ReportStat("Pax", report.totalPassengers.toString())
                            ReportStat("Arrived", report.completedDropOffs.toString())
                            ReportStat("Parcels", report.totalParcels.toString())
                            ReportStat("Fares ✓", report.confirmedFares.toString())
                            ReportStat("NOK", report.notificationsSet.toString())
                        }
                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
fun ReportStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = MaTGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(label, color = MaTTextSecondary, fontSize = 11.sp)
    }
}