package com.icontech.repscores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.icontech.repscores.screens.*
import com.icontech.repscores.ui.theme.RepscoresTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RepscoresTheme {
                val navController = rememberNavController()
                val auth = Firebase.auth
                val startDestination = if (auth.currentUser != null) "home" else "login"

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(onLoginSuccess = {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            })
                        }
                        composable("home") {
                            HomeScreen(
                                onStartWorkout = { navController.navigate("workout") },
                                onViewProgress = { navController.navigate("progress") },
                                onCalculateMacros = { navController.navigate("macros") },
                                onGenerateWorkoutPlan = { navController.navigate("workoutPlan") },
                                onLogout = {
                                    auth.signOut()
                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("workout") {
                            WorkoutScreen(
                                onBack = { navController.popBackStack() },
                                onWorkoutSaved = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("progress") {
                            ProgressScreen(onBack = { navController.popBackStack() })
                        }
                        composable("macros") {
                            MacrosScreen(onBack = { navController.popBackStack() })
                        }
                        composable("workoutPlan") {
                            WorkoutPlanScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
