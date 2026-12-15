package com.example.servmanager

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerLog
import com.example.servmanager.presentation.viewmodels.AddResourceUiState
import com.example.servmanager.presentation.viewmodels.AlertFeedItem
import com.example.servmanager.presentation.viewmodels.AlertsUiState
import com.example.servmanager.presentation.viewmodels.ServerListUiState
import com.example.servmanager.presentation.viewmodels.ServerOverviewIntent
import com.example.servmanager.presentation.viewmodels.ServerOverviewUiState
import com.example.servmanager.presentation.viewmodels.SettingsUiState
import com.example.servmanager.presentation.viewmodels.TerminalUiState
import com.example.servmanager.presentation.views.AddServerScreen
import com.example.servmanager.presentation.views.AlertsScreen
import com.example.servmanager.presentation.views.ServerListScreen
import com.example.servmanager.presentation.views.ServerOverviewScreen
import com.example.servmanager.presentation.views.SettingsScreen
import com.example.servmanager.presentation.views.TerminalScreen
import com.example.servmanager.ui.theme.ServManagerTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainScreensUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun serverListScreen_displaysServerCardsAndStatus() {
        val sampleServers = listOf(
            Server(id = "s1", Name = "Prod-Nginx", Owner = "u1", IP = "10.0.0.10", OC_type = "Linux", Status = "Online", Token = "t1")
        )

        composeTestRule.setContent {
            ServManagerTheme {
                ServerListScreen(
                    state = ServerListUiState(
                        allServers = sampleServers,
                        visibleServers = sampleServers,
                        isLoading = false
                    ),
                    onIntent = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Servers").assertIsDisplayed()
        composeTestRule.onNodeWithText("Prod-Nginx").assertIsDisplayed()
    }

    @Test
    fun addServerScreen_displaysRegistrationForm() {
        composeTestRule.setContent {
            ServManagerTheme {
                AddServerScreen(
                    state = AddResourceUiState(serverName = "Node-EU"),
                    onIntent = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Add server").assertIsDisplayed()
        composeTestRule.onNodeWithText("Register server").assertIsDisplayed()
    }

    @Test
    fun serverOverviewScreen_displaysMetricsAndHandlesRebootClick() {
        var rebootClicked = false
        val server = Server(id = "s1", Name = "Core-API", Owner = "u1", IP = "10.0.0.1", OC_type = "Linux", Status = "Online", Token = "t1")
        val log = ServerLog(datetime = "2026-12-15T12:00:00Z", Server = "s1", CPU_usage = 35, RAM_usage = 50, UPtime = 3600L, Disk_usage = 20, Disk_usage_percantage = 40)

        composeTestRule.setContent {
            ServManagerTheme {
                ServerOverviewScreen(
                    state = ServerOverviewUiState(serverId = "s1", server = server, latestLog = log),
                    onIntent = { if (it is ServerOverviewIntent.RebootClicked) rebootClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Core-API").assertIsDisplayed()
        composeTestRule.onNodeWithText("Disk").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reboot").performClick()
        assertTrue(rebootClicked)
    }

    @Test
    fun terminalScreen_displaysQueueHistoryAndCommand() {
        val cmd = CommandQueue(id = 1L, sender = "u1", server = "s1", command = "uname -a", status = "Success", server_output = "Linux 6.8")

        composeTestRule.setContent {
            ServManagerTheme {
                TerminalScreen(
                    state = TerminalUiState(serverId = "s1", commands = listOf(cmd)),
                    onIntent = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Terminal queue").assertIsDisplayed()
        composeTestRule.onNodeWithText("uname -a", substring = true).assertIsDisplayed()
    }

    @Test
    fun alertsScreen_displaysIncidentFeed() {
        val item = AlertFeedItem(
            event = ServerEvent(id = "e1", datetime_start = "2026-12-15T10:00:00Z", server = "s1", type = "critical", status = "active"),
            serverName = "DB-01",
            serverIp = "10.0.0.2",
            isResolved = false
        )

        composeTestRule.setContent {
            ServManagerTheme {
                AlertsScreen(
                    state = AlertsUiState(allItems = listOf(item), visibleItems = listOf(item), isLoading = false),
                    onIntent = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Alerts").assertIsDisplayed()
        composeTestRule.onNodeWithText("DB-01 · critical").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysProfileLogin() {
        composeTestRule.setContent {
            ServManagerTheme {
                SettingsScreen(
                    state = SettingsUiState(
                        profile = Profile(id = "u1", enable_push = true, login = "admin_ops"),
                        isLoading = false
                    ),
                    onIntent = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("admin_ops").assertIsDisplayed()
    }
}