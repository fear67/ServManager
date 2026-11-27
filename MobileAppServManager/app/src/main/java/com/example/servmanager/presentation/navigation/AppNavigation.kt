package com.example.servmanager.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.servmanager.presentation.views.LoginRoute
import com.example.servmanager.presentation.views.ServerListRoute
import com.example.servmanager.presentation.views.TerminalRoute
import com.example.servmanager.presentation.views.TwoFactorRoute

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
            TwoFactorRoute(
                onNavigateToServers = {
                    navController.navigate(Screen.Servers.route)
                },
                onNavigateBackToLogin =  {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        composable(Screen.Servers.route) {
            ServerListRoute(
                onNavigateToServerOverview = { serverId ->
                    navController.navigate(Screen.ServerOverview.createRoute(serverId))
                },
                onNavigateToAddServer = {
                    navController.navigate(Screen.AddServer.route)
                }
            )
        }

        composable(
            route = Screen.Terminal.route,
            arguments = listOf(navArgument("serverId") { type = NavType.StringType })
        ) {
            TerminalRoute(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToOverview = { serverId ->
                    navController.navigate(Screen.ServerOverview.createRoute(serverId)) {
                        popUpTo(Screen.ServerOverview.route) { inclusive = true }
                    }
                },
                onNavigateToServerSettings = { serverId ->
                    navController.navigate(Screen.ServerSettings.createRoute(serverId))
                }
            )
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