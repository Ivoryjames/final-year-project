package com.mat.matatu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mat.matatu.ui.screens.*
import com.mat.matatu.ui.theme.MaTabuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaTabuTheme {
                MaTApp()
            }
        }
    }
}

@Composable
fun MaTApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {

        // ── Splash & Role Select ──────────────────────────────
        composable("splash") {
            SplashScreen(onFinished = {
                navController.navigate("role_select") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }

        composable("role_select") {
            RoleSelectScreen(
                onPassengerSelected = { navController.navigate("login/passenger") },
                onDriverSelected    = { navController.navigate("login/driver") },
                onConductorSelected = { navController.navigate("login/conductor") }
            )
        }

        // ── Login screens (one route handles all 3 roles) ─────
        composable("login/{role}") { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "passenger"
            LoginScreen(navController = navController, role = role)
        }

        // ── Passenger screens ─────────────────────────────────
        composable("passenger_home") {
            PassengerHomeScreen(navController = navController)
        }
        composable("passenger_dropoff") {
            PassengerDropOffScreen(navController = navController)
        }
        composable("passenger_nok") {
            NextOfKinScreen(navController = navController)
        }
        composable("passenger_confirmation") {
            BookingConfirmationScreen(navController = navController)
        }

        // ── Driver screens ────────────────────────────────────
        composable("driver_home") {
            DriverHomeScreen(navController = navController)
        }

        // ── Conductor screens ─────────────────────────────────
        composable("conductor_home") {
            ConductorHomeScreen(navController = navController)
        }
        composable("conductor_reports") {
            ReportsScreen(navController = navController)
        }
        composable("conductor_passengers") {
            PassengerListScreen(navController = navController)
        }
        composable("fare_confirmation") {
            FareConfirmationScreen(navController = navController)
        }
        composable("parcel_register") {
            ParcelRegistrationScreen(navController = navController)
        }
        composable("parcel_confirmation") {
            ParcelConfirmationScreen(navController = navController)
        }
        composable("parcel_list") {
            ParcelListScreen(navController = navController)
        }
    }
}