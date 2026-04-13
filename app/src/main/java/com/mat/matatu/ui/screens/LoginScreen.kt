package com.mat.matatu.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mat.matatu.data.AuthRepository
import com.mat.matatu.ui.theme.*

// ─── Shared Login Screen (used by all 3 roles) ──────────────────

@Composable
fun LoginScreen(
    navController: NavController,
    role: String                        // "passenger" | "driver" | "conductor"
) {
    val config = loginConfig(role)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaTDarkBg)
    ) {
        // Back arrow
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(Icons.Default.ArrowBack, null, tint = MaTTextSecondary)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))

            // Role icon circle
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(config.color.copy(alpha = 0.15f))
                    .border(2.dp, config.color.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(config.icon, null, tint = config.color, modifier = Modifier.size(40.dp))
            }

            Spacer(Modifier.height(16.dp))

            Text(
                if (isRegisterMode) "Create Account" else "Welcome Back",
                color = MaTTextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                config.subtitle,
                color = config.color,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(32.dp))

            // ── Register extra fields ──
            AnimatedVisibility(visible = isRegisterMode) {
                Column {
                    LoginTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Full Name",
                        icon = Icons.Default.Person
                    )
                    Spacer(Modifier.height(12.dp))
                    LoginTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Phone Number",
                        icon = Icons.Default.Phone,
                        keyboardType = KeyboardType.Phone
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }

            // ── Email ──
            LoginTextField(
                value = email,
                onValueChange = { email = it; errorMsg = "" },
                label = "Email Address",
                icon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )

            Spacer(Modifier.height(12.dp))

            // ── Password ──
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMsg = "" },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = config.color) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            null,
                            tint = MaTTextSecondary
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = loginTextFieldColors(config.color)
            )

            // ── Error message ──
            AnimatedVisibility(visible = errorMsg.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaTRed.copy(alpha = 0.1f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ErrorOutline, null, tint = MaTRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(errorMsg, color = MaTRed, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── Main Button ──
            Button(
                onClick = {
                    isLoading = true
                    errorMsg = ""
                    if (isRegisterMode) {
                        AuthRepository.register(
                            email = email,
                            password = password,
                            name = name,
                            phone = phone,
                            role = role,
                            onSuccess = {
                                isLoading = false
                                navController.navigate("${role}_home") {
                                    popUpTo("role_select") { inclusive = false }
                                }
                            },
                            onError = { err ->
                                isLoading = false
                                errorMsg = err
                            }
                        )
                    } else {
                        AuthRepository.login(
                            email = email,
                            password = password,
                            role = role,
                            onSuccess = {
                                isLoading = false
                                navController.navigate("${role}_home") {
                                    popUpTo("role_select") { inclusive = false }
                                }
                            },
                            onError = { err ->
                                isLoading = false
                                errorMsg = err
                            }
                        )
                    }
                },
                enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = config.color)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        if (isRegisterMode) "Create Account" else "Sign In",
                        color = if (config.color == MaTGreen) Color(0xFF003319) else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Toggle Register/Login ──
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isRegisterMode) "Already have an account? " else "New here? ",
                    color = MaTTextSecondary,
                    fontSize = 14.sp
                )
                Text(
                    if (isRegisterMode) "Sign In" else "Create Account",
                    color = config.color,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { isRegisterMode = !isRegisterMode; errorMsg = "" }
                )
            }

            // ── Demo credentials hint (remove before final submission) ──
            Spacer(Modifier.height(24.dp))
            DemoHintCard(role = role, color = config.color)

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─── Demo hint card (helps during viva demo) ────────────────────

@Composable
fun DemoHintCard(role: String, color: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.07f))
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("Demo credentials", color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        val (email, pass) = when (role) {
            "driver"    -> "driver@mat.com" to "driver123"
            "conductor" -> "conductor@mat.com" to "conductor123"
            else        -> "passenger@mat.com" to "pass123"
        }
        Text("Email: $email", color = MaTTextSecondary, fontSize = 11.sp)
        Text("Password: $pass", color = MaTTextSecondary, fontSize = 11.sp)
    }
}

// ─── Per-role config ─────────────────────────────────────────────

data class LoginConfig(val icon: ImageVector, val color: Color, val subtitle: String)

fun loginConfig(role: String) = when (role) {
    "driver"    -> LoginConfig(Icons.Default.DirectionsBus, MaTBlue,  "Driver Portal — MaT System")
    "conductor" -> LoginConfig(Icons.Default.Badge,         MaTAmber, "Conductor Portal — MaT System")
    else        -> LoginConfig(Icons.Default.Person,        MaTGreen, "Passenger Portal — MaT System")
}

// ─── Reusable login text field ───────────────────────────────────

@Composable
fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, tint = MaTGreen) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = loginTextFieldColors(MaTGreen)
    )
}

@Composable
fun loginTextFieldColors(accentColor: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = accentColor,
    unfocusedBorderColor = MaTBorder,
    focusedLabelColor    = accentColor,
    unfocusedLabelColor  = MaTTextSecondary,
    focusedTextColor     = MaTTextPrimary,
    unfocusedTextColor   = MaTTextPrimary,
    cursorColor          = accentColor
)