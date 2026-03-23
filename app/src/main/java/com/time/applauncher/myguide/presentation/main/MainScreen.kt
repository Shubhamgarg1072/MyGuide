package com.time.applauncher.myguide.presentation.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.time.applauncher.myguide.presentation.camera.CameraScreen
import com.time.applauncher.myguide.presentation.components.BottomNavBar
import com.time.applauncher.myguide.presentation.screens.CommunityScreen
import com.time.applauncher.myguide.presentation.screens.HomeScreen
import com.time.applauncher.myguide.presentation.screens.RoadmapScreen
import com.time.applauncher.myguide.presentation.screens.WidgetScreen
import com.time.applauncher.myguide.presentation.settings.SettingsScreen

sealed class NavScreen(val route: String) {
    data object Home : NavScreen("home")
    data object Roadmap : NavScreen("roadmap")
    data object Community : NavScreen("community")
    data object Settings : NavScreen("settings")
    data object WidgetMock : NavScreen("widget")
    data object Camera : NavScreen("camera")
}

@Composable
fun MainScreen(modifier: Modifier = Modifier, onLogout: () -> Unit = {}) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavScreen.Home.route

    Scaffold(
        modifier = modifier,
        bottomBar = {
            // Only show bottom nav on main dashboard screens
            if (currentRoute in listOf(
                    NavScreen.Home.route,
                    NavScreen.Roadmap.route,
                    NavScreen.Community.route,
                    NavScreen.Settings.route
                )
            ) {
                BottomNavBar(
                    currentScreen = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            AppNavHost(navController = navController, onLogout = onLogout)
        }
    }
}

@Composable
fun AppNavHost(navController: NavHostController, onLogout: () -> Unit) {
    NavHost(
        navController = navController,
        startDestination = NavScreen.Home.route
    ) {
        composable(NavScreen.Home.route) {
            HomeScreen(onCaptureMilestone = { navController.navigate(NavScreen.Camera.route) })
        }
        composable(NavScreen.Camera.route) {
            CameraScreen(onBack = { navController.popBackStack() })
        }
        composable(NavScreen.Roadmap.route) {
            RoadmapScreen()
        }
        composable(NavScreen.Community.route) {
            CommunityScreen()
        }
        composable(NavScreen.Settings.route) {
            SettingsScreen(onLogout = onLogout)
        }
        composable(NavScreen.WidgetMock.route) {
            WidgetScreen()
        }
    }
}
