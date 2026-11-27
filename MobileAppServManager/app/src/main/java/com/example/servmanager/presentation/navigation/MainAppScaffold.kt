package com.example.servmanager.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

@Composable
fun MainAppScaffold(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Login.route
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val screensWithBottomNav = remember {
        listOf(Screen.Servers, Screen.Alerts, Screen.Settings)
    }

    val shouldShowBottomNav = screensWithBottomNav.any { currentRoute == it.route }

    var selectedItem by remember { mutableStateOf<NavItem>(NavItem.Servers) }

    LaunchedEffect(currentRoute) {
        selectedItem = when (currentRoute) {
            Screen.Servers.route -> NavItem.Servers
            Screen.Alerts.route -> NavItem.Alerts
            Screen.Settings.route -> NavItem.Settings
            else -> selectedItem
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (shouldShowBottomNav) {
                BottomNavigationPanel(
                    items = NavItems.all,
                    selectedItem = selectedItem,
                    onItemSelected = { item ->
                        selectedItem = item
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            AppNavigation(
                navController = navController,
                startDestination = startDestination
            )
        }
    }
}