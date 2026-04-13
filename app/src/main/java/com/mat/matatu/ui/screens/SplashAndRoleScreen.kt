package com.mat.matatu.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mat.matatu.ui.theme.*
import kotlinx.coroutines.delay
import androidx.compose.material.icons.filled.ChevronRight

// ─── Splash Screen ──────────────────────────────────────────────

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
        delay(2200)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + scaleIn()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Logo circle
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(MaTGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "MaT",
                        color = Color(0xFF003319),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    "Matatu Operations\nSupport System",
                    color = MaTTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Digitizing Kenya's Public Transport",
                    color = MaTGreen,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(48.dp))

                CircularProgressIndicator(
                    color = MaTGreen,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// ─── Role Select Screen ─────────────────────────────────────────

@Composable
fun RoleSelectScreen(
    onPassengerSelected: () -> Unit,
    onDriverSelected: () -> Unit,
    onConductorSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(64.dp))

        // Logo
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaTGreen),
            contentAlignment = Alignment.Center
        ) {
            Text("MaT", color = Color(0xFF003319), fontSize = 22.sp, fontWeight = FontWeight.Black)
        }

        Spacer(Modifier.height(24.dp))

        Text("Welcome", color = MaTTextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Select your role to continue", color = MaTTextSecondary, fontSize = 15.sp)

        Spacer(Modifier.height(48.dp))

        RoleCard(
            icon = Icons.Default.Person,
            title = "Passenger",
            subtitle = "Select drop-off • Set next-of-kin",
            color = MaTGreen,
            onClick = onPassengerSelected
        )

        Spacer(Modifier.height(16.dp))

        RoleCard(
            icon = Icons.Default.DirectionsBus,
            title = "Driver",
            subtitle = "View passenger drop-off points",
            color = MaTBlue,
            onClick = onDriverSelected
        )

        Spacer(Modifier.height(16.dp))

        RoleCard(
            icon = Icons.Default.Badge,
            title = "Conductor",
            subtitle = "Manage fares • Generate reports",
            color = MaTAmber,
            onClick = onConductorSelected
        )

        Spacer(Modifier.weight(1f))

        Text(
            "MaT v1.0 — Meru University of Science & Technology",
            color = MaTTextSecondary.copy(alpha = 0.5f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun RoleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaTSurface)
            .border(1.dp, MaTBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
        }

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Text(title, color = MaTTextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MaTTextSecondary, fontSize = 13.sp)
        }

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaTTextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}