package com.example.servmanager.presentation.navigation

sealed class ScreenType {
    data object WithoutBottomNav : ScreenType()
    data object WithBottomNav : ScreenType()
}

sealed class Screen(val route: String, val screenType: ScreenType) {
    data object Login : Screen("login", ScreenType.WithoutBottomNav)
    data object TwoFactor : Screen("two_factor", ScreenType.WithoutBottomNav)

    data object Servers : Screen("servers", ScreenType.WithBottomNav)
    data object Alerts : Screen("alerts", ScreenType.WithBottomNav)
    data object Settings : Screen("settings", ScreenType.WithBottomNav)

    data object AddServer : Screen("add_server", ScreenType.WithoutBottomNav)

    data object ServerOverview : Screen("server_overview/{serverId}", ScreenType.WithoutBottomNav) {
        fun createRoute(serverId: String) = "server_overview/$serverId"
    }

    data object Terminal : Screen("terminal/{serverId}", ScreenType.WithoutBottomNav) {
        fun createRoute(serverId: String) = "terminal/$serverId"
    }

    data object ServerSettings : Screen("server_settings/{serverId}", ScreenType.WithoutBottomNav) {
        fun createRoute(serverId: String) = "server_settings/$serverId"
    }

    data object BiometricUnlock : Screen("biometric_unlock", ScreenType.WithoutBottomNav)

    data object Register : Screen("register", ScreenType.WithoutBottomNav)
}

sealed class NavItem(val title: String, val route: String) {
    data object Servers : NavItem("Servers", Screen.Servers.route)
    data object Alerts : NavItem("Alerts", Screen.Alerts.route)
    data object Settings : NavItem("Settings", Screen.Settings.route)
}