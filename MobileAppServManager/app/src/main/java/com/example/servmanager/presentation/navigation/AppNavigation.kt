package com.example.servmanager.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.servmanager.presentation.views.AddServerRoute
import com.example.servmanager.presentation.views.AlertsRoute
import com.example.servmanager.presentation.views.BiometricUnlockScreen
import com.example.servmanager.presentation.views.LoginRoute
import com.example.servmanager.presentation.views.RegisterRoute
import com.example.servmanager.presentation.views.ServerListRoute
import com.example.servmanager.presentation.views.ServerOverviewRoute
import com.example.servmanager.presentation.views.ServerSettingsRoute
import com.example.servmanager.presentation.views.SettingsRoute
import com.example.servmanager.presentation.views.TerminalRoute
import com.example.servmanager.presentation.views.TwoFactorRoute

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(400)) },
        exitTransition = { fadeOut(animationSpec = tween(400)) },
        popEnterTransition = { fadeIn(animationSpec = tween(400)) },
        popExitTransition = { fadeOut(animationSpec = tween(400)) }
    ) {

        composable(Screen.Login.route) {
            LoginRoute(
                onNavigateToTwoFactor = {
                    navController.navigate(Screen.TwoFactor.route)
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToServers = {
                    navController.navigate(Screen.Servers.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterRoute(
                onNavigateToServers = {
                    navController.navigate(Screen.Servers.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.TwoFactor.route) {
            TwoFactorRoute(
                onNavigateToServers = {
                    navController.navigate(Screen.Servers.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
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
            route = Screen.ServerOverview.route,
            arguments = listOf(navArgument("serverId") { type = NavType.StringType })
        ) {
            ServerOverviewRoute(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToTerminal = { serverId ->
                    navController.navigate(Screen.Terminal.createRoute(serverId))
                },
                onNavigateToServerSettings = { serverId ->
                    navController.navigate(Screen.ServerSettings.createRoute(serverId))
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
            AlertsRoute(
                onNavigateToServerOverview = { serverId ->
                    navController.navigate(Screen.ServerOverview.createRoute(serverId))
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsRoute(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AddServer.route) {
            AddServerRoute(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(
            route = Screen.ServerSettings.route,
            arguments = listOf(navArgument("serverId") { type = NavType.StringType })
        ) {
            ServerSettingsRoute(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToOverview = { serverId ->
                    navController.navigate(Screen.ServerOverview.createRoute(serverId)) {
                        popUpTo(Screen.ServerOverview.route) { inclusive = true }
                    }
                },
                onNavigateToTerminal = { serverId ->
                    navController.navigate(Screen.Terminal.createRoute(serverId)) {
                        popUpTo(Screen.ServerOverview.route)
                    }
                },
                onNavigateAfterDelete = {
                    navController.navigate(Screen.Servers.route) {
                        popUpTo(Screen.Servers.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.BiometricUnlock.route) {
            BiometricUnlockScreen(
                onUnlocked = {
                    navController.navigate(Screen.Servers.route) {
                        popUpTo(Screen.BiometricUnlock.route) { inclusive = true }
                    }
                },
                onUsePasswordClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.BiometricUnlock.route) { inclusive = true }
                    }
                }
            )
        }
    }
}