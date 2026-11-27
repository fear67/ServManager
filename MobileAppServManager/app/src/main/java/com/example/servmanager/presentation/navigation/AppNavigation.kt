package com.example.servmanager.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.servmanager.presentation.views.LoginRoute

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginRoute(
                onNavigateToTwoFactor = {
                    navController.navigate(Screen.TwoFactor.route)
                }
            )
        }

        composable(Screen.TwoFactor.route) {
            // TwoFactorRoute(onSuccess = { navController.navigate(Screen.Servers.route) { popUpTo(Screen.Login.route) { inclusive = true } } })
        }

        composable(Screen.Servers.route) {
            // ServerListRoute(...)
        }

        composable(Screen.Alerts.route) {
            // AlertsRoute(...)
        }

        composable(Screen.Settings.route) {
            // ProfileSettingsRoute(...)
        }

        composable(Screen.AddServer.route) {
            // AddServerRoute(onBack = { navController.navigateUp() })
        }

        composable(
            route = Screen.ServerOverview.route,
            arguments = listOf(navArgument("serverId") { type = NavType.StringType })
        ) {
            // ServerOverviewRoute(onBack = { navController.navigateUp() }, ...)
        }

        composable(
            route = Screen.Terminal.route,
            arguments = listOf(navArgument("serverId") { type = NavType.StringType })
        ) {
            // TerminalRoute(onBack = { navController.navigateUp() })
        }

        composable(
            route = Screen.ServerSettings.route,
            arguments = listOf(navArgument("serverId") { type = NavType.StringType })
        ) {
            // ServerSettingsRoute(onBack = { navController.navigateUp() })
        }
    }
}