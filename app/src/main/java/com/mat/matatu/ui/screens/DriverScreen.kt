package com.mat.matatu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mat.matatu.data.SessionStore
import com.mat.matatu.ui.theme.*
import com.mat.matatu.data.FirestoreRepository

// ─── Driver Home Screen ─────────────────────────────────────────

@Composable
fun DriverHomeScreen(navController: NavController) {
    val passengers = SessionStore.passengerList
    val route = SessionStore.currentRoute.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        TopAppBarMaT(
            title = "Driver Dashboard",
            subtitle = SessionStore.currentVehicleReg.value,
            onBack = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Route info card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaTBlue.copy(alpha = 0.12f))
                    .border(1.dp, MaTBlue.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Route, null, tint = MaTBlue, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        route?.name ?: "No active route — ask conductor to start trip",
                        color = MaTTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (route != null) {
                        Text(
                            "Driver: ${SessionStore.driverName.value}",
                            color = MaTTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Stats row
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Passengers", passengers.size.toString(), MaTGreen, Modifier.weight(1f))
                StatCard("Arrived", SessionStore.arrivedCount().toString(), MaTAmber, Modifier.weight(1f))
                StatCard("Pending", (passengers.size - SessionStore.arrivedCount()).toString(), MaTRed, Modifier.weight(1f))
            }

            Spacer(Modifier.height(20.dp))

            Text("Drop-Off Points", color = MaTTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Tap a passenger to mark as arrived", color = MaTTextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))

            if (passengers.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.PeopleAlt,
                    message = "No passengers registered yet.\nWait for passengers to book their drop-off."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(passengers) { passenger ->
                        DriverPassengerCard(
                            seatNum = passenger.seatNumber,
                            name = passenger.name,
                            dropOff = passenger.dropOff,
                            fare = passenger.fare,
                            hasArrived = passenger.hasArrived,
                            onMarkArrived = { SessionStore.markArrived(passenger.id) }
                        )
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                }
            }
        }
    }
}

@Composable
fun DriverPassengerCard(
    seatNum: Int,
    name: String,
    dropOff: String,
    fare: Double,
    hasArrived: Boolean,
    onMarkArrived: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (hasArrived) MaTGreen.copy(alpha = 0.08f) else MaTSurface)
            .border(
                1.dp,
                if (hasArrived) MaTGreen.copy(alpha = 0.4f) else MaTBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Seat number badge
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (hasArrived) MaTGreen.copy(alpha = 0.2f) else MaTSurface2),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "#$seatNum",
                color = if (hasArrived) MaTGreen else MaTTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(name, color = MaTTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = MaTGreen, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text(dropOff, color = MaTTextSecondary, fontSize = 13.sp)
            }
            Text("KES ${fare.toInt()}", color = MaTAmber, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        if (hasArrived) {
            Icon(Icons.Default.CheckCircle, null, tint = MaTGreen, modifier = Modifier.size(26.dp))
        } else {
            Button(
                onClick = onMarkArrived,
                colors = ButtonDefaults.buttonColors(containerColor = MaTGreen),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text("Arrived", color = Color(0xFF003319), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaTSurface)
            .border(1.dp, MaTBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text(label, color = MaTTextSecondary, fontSize = 11.sp)
    }
}

@Composable
fun EmptyState(icon: androidx.compose.ui.graphics.vector.ImageVector, message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = MaTTextSecondary.copy(alpha = 0.4f), modifier = Modifier.size(60.dp))
        Spacer(Modifier.height(16.dp))
        Text(message, color = MaTTextSecondary, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}