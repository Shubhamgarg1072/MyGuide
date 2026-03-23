package com.time.applauncher.myguide.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.time.applauncher.myguide.presentation.main.MainScreen
import com.time.applauncher.myguide.presentation.screens.LoginScreen

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object MainApp : Screen("main_app")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.MainApp.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.MainApp.route) {
            MainScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.MainApp.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
