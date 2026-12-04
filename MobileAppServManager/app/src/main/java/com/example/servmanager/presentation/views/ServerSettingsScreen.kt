package com.example.servmanager.presentation.views

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.servmanager.domain.models.Server
import com.example.servmanager.presentation.viewmodels.ServerSettingsEffect
import com.example.servmanager.presentation.viewmodels.ServerSettingsIntent
import com.example.servmanager.presentation.viewmodels.ServerSettingsUiState
import com.example.servmanager.presentation.viewmodels.ServerSettingsViewModel
import com.example.servmanager.ui.theme.ServManagerTheme
import com.example.servmanager.ui.theme.components.BadgeVariant
import com.example.servmanager.ui.theme.components.DetailTopBar
import com.example.servmanager.ui.theme.components.ErrorBanner
import com.example.servmanager.ui.theme.components.PrimaryPillButton
import com.example.servmanager.ui.theme.components.ServInputBox
import com.example.servmanager.ui.theme.components.ServerIdentityHeader

@Composable
fun ServerSettingsRoute(
    onNavigateBack: () -> Unit,
    onNavigateToOverview: (String) -> Unit,
    onNavigateToTerminal: (String) -> Unit,
    viewModel: ServerSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ServerSettingsEffect.NavigateBack -> onNavigateBack()
                is ServerSettingsEffect.NavigateToOverview -> onNavigateToOverview(effect.serverId)
                is ServerSettingsEffect.NavigateToTerminal -> onNavigateToTerminal(effect.serverId)
            }
        }
    }

    ServerSettingsScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun ServerSettingsScreen(
    state: ServerSettingsUiState,
    onIntent: (ServerSettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val server = state.server

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                if (state.errorMessage != null) {
                    ErrorBanner(message = state.errorMessage)
                }
                DetailTopBar(
                    title = "Server settings",
                    onBackClick = { onIntent(ServerSettingsIntent.BackClicked) },
                    onMenuClick = {}
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    PrimaryPillButton(
                        text = when {
                            state.isSaving -> "Saving..."
                            state.isSavedSuccess -> "Saved"
                            else -> "Save changes"
                        },
                        leadingIcon = Icons.Default.Check,
                        enabled = !state.isSaving && !state.isLoading,
                        onClick = { onIntent(ServerSettingsIntent.SaveClicked) }
                    )
                }
                SettingsDetailBottomBar(
                    onOverviewClick = { onIntent(ServerSettingsIntent.OverviewTabClicked) },
                    onTerminalClick = { onIntent(ServerSettingsIntent.TerminalTabClicked) }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Шапка сервера
            val statusText = server?.Status ?: "Online"
            val badgeVariant = when {
                statusText.equals("Online", ignoreCase = true) -> BadgeVariant.SUCCESS
                statusText.equals("Critical", ignoreCase = true) -> BadgeVariant.ERROR
                statusText.equals("Warning", ignoreCase = true) -> BadgeVariant.WARNING
                else -> BadgeVariant.NEUTRAL
            }

            ServerIdentityHeader(
                serverName = server?.Name ?: "Loading...",
                subtitle = if (server != null) "${server.IP} · ${server.OC_type}" else "",
                statusText = statusText,
                statusVariant = badgeVariant,
                serverIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Dns,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            )
            if (state.groups.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Assign to group",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.groups.size) { index ->
                            val group = state.groups[index]
                            val isSelected = state.assignedGroupId == group.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.surface else ServManagerTheme.colors.bgField,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else ServManagerTheme.colors.borderCard
                                ),
                                modifier = Modifier.clickable {
                                    onIntent(ServerSettingsIntent.GroupAssigned(group.id))
                                }
                            ) {
                                Text(
                                    text = group.name,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isSelected) ServManagerTheme.colors.textBrand
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
            // 2. Заголовок секции порогов
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Monitoring thresholds",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Create an incident when a limit is exceeded.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 3. Поля ввода порогов
            ServInputBox(
                label = "CPU threshold",
                value = state.cpuThreshold,
                onValueChange = { onIntent(ServerSettingsIntent.CpuChanged(it)) },
                trailingText = "% utilization",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            ServInputBox(
                label = "RAM threshold",
                value = state.ramThreshold,
                onValueChange = { onIntent(ServerSettingsIntent.RamChanged(it)) },
                trailingText = "% utilization",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            ServInputBox(
                label = "Heartbeat timeout",
                value = state.heartbeatTimeout,
                onValueChange = { onIntent(ServerSettingsIntent.HeartbeatChanged(it)) },
                trailingText = "seconds",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Text(
                text = "CPU & RAM: 1–100% · Heartbeat: 15–300 seconds",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 4. Карточка Maintenance mode
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ServManagerTheme.colors.bgField,
                border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Build,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Maintenance mode",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Switch(
                            checked = state.maintenanceMode,
                            onCheckedChange = { onIntent(ServerSettingsIntent.MaintenanceToggled(it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Text(
                        text = if (state.maintenanceMode) {
                            "On · Alerts are paused during planned work. Monitoring continues."
                        } else {
                            "Off · Alerts are active. Enable to pause alerts during planned work. Monitoring continues."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
@Composable
private fun SettingsDetailBottomBar(
    onOverviewClick: () -> Unit,
    onTerminalClick: () -> Unit
) {
    Surface(
        color = ServManagerTheme.colors.bgField,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = ServManagerTheme.colors.borderCard)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsTabItem(
                    title = "Overview",
                    icon = Icons.Outlined.ShowChart,
                    selected = false,
                    onClick = onOverviewClick,
                    modifier = Modifier.weight(1f)
                )
                SettingsTabItem(
                    title = "Terminal",
                    icon = Icons.Outlined.Terminal,
                    selected = false,
                    onClick = onTerminalClick,
                    modifier = Modifier.weight(1f)
                )
                SettingsTabItem(
                    title = "Server settings",
                    icon = Icons.Outlined.Tune,
                    selected = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
@Composable
private fun SettingsTabItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (selected) ServManagerTheme.colors.textBrand else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = color
        )
    }
}
@Preview(
    name = "ServerSettings - Light",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
    showSystemUi = true
)
@Preview(
    name = "ServerSettings - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ServerSettingsScreenPreview() {
    val sampleServer = Server(
        id = "1",
        created_at = "",
        Name = "atlas-prod-01",
        Owner = "u1",
        IP = "10.24.1.10",
        OC = "Ubuntu 24.04",
        OC_type = "Linux",
        Token = "tok",
        Status = "Online"
    )
    ServManagerTheme(darkTheme = isSystemInDarkTheme()) {
        ServerSettingsScreen(
            state = ServerSettingsUiState(
                serverId = "1",
                server = sampleServer,
                cpuThreshold = "85",
                ramThreshold = "90",
                heartbeatTimeout = "60",
                maintenanceMode = false,
                isLoading = false
            ),
            onIntent = {}
        )
    }
}