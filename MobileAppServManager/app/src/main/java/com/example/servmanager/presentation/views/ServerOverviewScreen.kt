package com.example.servmanager.presentation.views

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.servmanager.R
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerLog
import com.example.servmanager.presentation.utils.BiometricHelper
import com.example.servmanager.presentation.viewmodels.ServerOverviewEffect
import com.example.servmanager.presentation.viewmodels.ServerOverviewIntent
import com.example.servmanager.presentation.viewmodels.ServerOverviewUiState
import com.example.servmanager.presentation.viewmodels.ServerOverviewViewModel
import com.example.servmanager.ui.theme.ServManagerTheme
import com.example.servmanager.ui.theme.components.*

@Composable
fun ServerOverviewRoute(
    onNavigateBack: () -> Unit,
    onNavigateToTerminal: (String) -> Unit,
    onNavigateToServerSettings: (String) -> Unit,
    viewModel: ServerOverviewViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ServerOverviewEffect.NavigateBack -> onNavigateBack()
                is ServerOverviewEffect.NavigateToTerminal -> onNavigateToTerminal(effect.serverId)
                is ServerOverviewEffect.NavigateToServerSettings -> onNavigateToServerSettings(effect.serverId)
            }
        }
    }

    ServerOverviewScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun ServerOverviewScreen(
    state: ServerOverviewUiState,
    onIntent: (ServerOverviewIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val server = state.server
    val log = state.latestLog
    val context = LocalContext.current

    if (state.pendingPowerAction != null) {
        val powerTitle = state.pendingPowerAction.title
        val powerCommand = state.pendingPowerAction.getCommandForOs(server?.OC_type)
        val serverName = server?.Name ?: stringResource(R.string.fallback_server_name)
        val biometricPromptSubtitle = stringResource(R.string.biometric_power_prompt_subtitle)

        ServBiometricDialog(
            title = stringResource(R.string.biometric_power_dialog_title, powerTitle),
            message = stringResource(R.string.biometric_power_dialog_message, powerCommand, serverName),
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Fingerprint,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            onAllowClick = {
                if (BiometricHelper.canAuthenticate(context)) {
                    BiometricHelper.showPrompt(
                        context = context,
                        title = powerTitle,
                        subtitle = biometricPromptSubtitle,
                        onSuccess = { onIntent(ServerOverviewIntent.ConfirmBiometricAction) },
                        onError = { onIntent(ServerOverviewIntent.DismissBiometricDialog) }
                    )
                } else {
                    onIntent(ServerOverviewIntent.ConfirmBiometricAction)
                }
            },
            onDenyClick = { onIntent(ServerOverviewIntent.DismissBiometricDialog) }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                if (state.bannerMessage != null && state.isErrorBanner) {
                    ErrorBanner(message = state.bannerMessage)
                }
                DetailTopBar(
                    title = stringResource(R.string.overview_title),
                    onBackClick = { onIntent(ServerOverviewIntent.BackClicked) },
                    onMenuClick = { onIntent(ServerOverviewIntent.OpenSettingsClicked) }
                )
            }
        },
        bottomBar = {
            ServerDetailBottomBar(
                selectedTab = 0,
                onOverviewClick = {},
                onTerminalClick = { onIntent(ServerOverviewIntent.OpenTerminalClicked) },
                onSettingsClick = { onIntent(ServerOverviewIntent.OpenSettingsClicked) }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val statusText = server?.Status ?: stringResource(R.string.status_offline)
            val badgeVariant = when {
                statusText.equals("Online", ignoreCase = true) -> BadgeVariant.SUCCESS
                statusText.equals("Critical", ignoreCase = true) -> BadgeVariant.ERROR
                statusText.equals("Warning", ignoreCase = true) ||
                        statusText.equals("Alert", ignoreCase = true) -> BadgeVariant.WARNING
                else -> BadgeVariant.NEUTRAL
            }

            ServerIdentityHeader(
                serverName = server?.Name ?: stringResource(R.string.status_loading),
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

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.overview_uptime_label),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatUptime(log?.UPtime),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        val isWin = server?.OC_type.equals("Windows", ignoreCase = true)
                        Icon(
                            imageVector = if (isWin) Icons.Outlined.Computer else Icons.Outlined.Terminal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = server?.OC?.ifBlank { server.OC_type } ?: stringResource(R.string.os_linux),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val cpuPercent = (log?.CPU_usage ?: 0).toInt().coerceIn(0, 100)
            val ramPercent = (log?.RAM_usage ?: 0).toInt().coerceIn(0, 100)
            val diskPercent = (log?.Disk_usage_percantage ?: 0).toInt().coerceIn(0, 100)
            val diskUsedText = if (log?.Disk_usage != null) {
                stringResource(R.string.overview_disk_used_gb, log.Disk_usage)
            } else {
                stringResource(R.string.overview_disk_storage)
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ServManagerTheme.colors.bgField,
                border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.overview_live_utilization),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(ServManagerTheme.colors.textSuccess)
                            )
                            Text(
                                text = stringResource(R.string.overview_live_interval),
                                style = MaterialTheme.typography.labelSmall,
                                color = ServManagerTheme.colors.textSuccess
                            )
                        }
                    }
                    ResourceProgressRow(
                        label = stringResource(R.string.metric_cpu),
                        percentageText = "$cpuPercent%",
                        detailText = stringResource(R.string.metric_cpu_detail),
                        progress = cpuPercent / 100f
                    )
                    ResourceProgressRow(
                        label = stringResource(R.string.metric_ram),
                        percentageText = "$ramPercent%",
                        detailText = stringResource(R.string.metric_ram_detail),
                        progress = ramPercent / 100f
                    )
                    ResourceProgressRow(
                        label = stringResource(R.string.metric_disk),
                        percentageText = "$diskPercent%",
                        detailText = diskUsedText,
                        progress = diskPercent / 100f
                    )
                }
            }
            ServerPowerActions(
                enabled = !state.isActionLoading,
                onRebootClick = { onIntent(ServerOverviewIntent.RebootClicked) },
                onPowerOffClick = { onIntent(ServerOverviewIntent.PowerOffClicked) },
                rebootIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        tint = ServManagerTheme.colors.textBrand,
                        modifier = Modifier.size(18.dp)
                    )
                },
                powerOffIcon = {
                    Icon(
                        imageVector = Icons.Outlined.PowerSettingsNew,
                        contentDescription = null,
                        tint = ServManagerTheme.colors.textError,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.overview_incident_history),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.overview_all_times_utc),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ServManagerTheme.colors.bgField,
                border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.events.isEmpty()) {
                    Text(
                        text = stringResource(R.string.overview_no_incidents),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    val recentlyLabel = stringResource(R.string.time_recently)
                    val activeLabel = stringResource(R.string.status_active)
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        state.events.forEachIndexed { index, event ->
                            val (variant, iconVector) = mapEventVisuals(event)
                            val statusTextEvent = event.status ?: activeLabel
                            val resolution = if (!event.datetime_end.isNullOrBlank()) {
                                stringResource(R.string.incident_status_ended, statusTextEvent, event.datetime_end)
                            } else {
                                statusTextEvent
                            }
                            IncidentHistoryRow(
                                title = event.type,
                                timestampAndDuration = event.datetime_start ?: recentlyLabel,
                                resolutionText = resolution,
                                variant = variant,
                                icon = { tint ->
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                            if (index < state.events.lastIndex) {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = ServManagerTheme.colors.borderCard
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
@Composable
private fun ServerDetailBottomBar(
    selectedTab: Int,
    onOverviewClick: () -> Unit,
    onTerminalClick: () -> Unit,
    onSettingsClick: () -> Unit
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
                DetailTabItem(
                    title = stringResource(R.string.tab_overview),
                    icon = Icons.Outlined.ShowChart,
                    selected = selectedTab == 0,
                    onClick = onOverviewClick,
                    modifier = Modifier.weight(1f)
                )
                DetailTabItem(
                    title = stringResource(R.string.tab_terminal),
                    icon = Icons.Outlined.Terminal,
                    selected = selectedTab == 1,
                    onClick = onTerminalClick,
                    modifier = Modifier.weight(1f)
                )
                DetailTabItem(
                    title = stringResource(R.string.tab_server_settings),
                    icon = Icons.Outlined.Tune,
                    selected = selectedTab == 2,
                    onClick = onSettingsClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
@Composable
private fun DetailTabItem(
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
private fun formatUptime(uptimeSeconds: Long?): String {
    if (uptimeSeconds == null || uptimeSeconds <= 0L) return "—"
    val days = uptimeSeconds / 86_400
    val hours = (uptimeSeconds % 86_400) / 3_600
    val minutes = (uptimeSeconds % 3_600) / 60
    return "${days}d ${hours}h ${minutes}m"
}
private fun mapEventVisuals(event: ServerEvent): Pair<BadgeVariant, ImageVector> {
    val isResolved = event.status.equals("resolved", ignoreCase = true) ||
            event.status.equals("completed", ignoreCase = true)
    if (isResolved) {
        return BadgeVariant.SUCCESS to Icons.Outlined.CheckCircleOutline
    }
    val typeLower = event.type.lowercase()
    return when {
        typeLower.contains("heartbeat") || typeLower.contains("offline") ->
            BadgeVariant.ERROR to Icons.Outlined.MonitorHeart
        typeLower.contains("critical") || typeLower.contains("threshold") ||
                typeLower.contains("cpu") || typeLower.contains("ram") || typeLower.contains("disk") ->
            BadgeVariant.WARNING to Icons.Outlined.WarningAmber
        else ->
            BadgeVariant.INFO to Icons.Outlined.Info
    }
}

@Preview(
    name = "ServerOverview - Light",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
    showSystemUi = true
)
@Preview(
    name = "ServerOverview - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ServerOverviewScreenPreview() {
    val sampleServer = Server(
        id = "1",
        created_at = "",
        Name = "atlas-prod-01",
        Owner = "u1",
        IP = "10.24.1.10",
        OC = "Ubuntu 24.04 LTS",
        OC_type = "Linux",
        Token = "tok",
        Status = "Online"
    )
    val sampleLog = ServerLog(
        id = "l1",
        created_at = "",
        datetime = "",
        Server = "1",
        CPU_usage = 42,
        RAM_usage = 61,
        UPtime = 32 * 86400L + 14 * 3600L + 18 * 60L,
        Disk_usage = 120,
        Disk_usage_percantage = 50
    )
    val sampleEvents = listOf(
        ServerEvent("e1", "", "27 Oct, 08:12 UTC · 3 min", "08:15 UTC", "1", "CPU threshold exceeded", "Resolved"),
        ServerEvent(
            "e2",
            "",
            "26 Oct, 22:46 UTC · 42 sec",
            "22:47 UTC",
            "1",
            "Heartbeat interrupted",
            "Resolved"
        ),
        ServerEvent("e3", "", "25 Sep, 19:23 UTC · 1 min", "19:24 UTC", "1", "Scheduled reboot completed", "Completed")
    )
    ServManagerTheme(darkTheme = isSystemInDarkTheme()) {
        ServerOverviewScreen(
            state = ServerOverviewUiState(
                serverId = "1",
                server = sampleServer,
                latestLog = sampleLog,
                events = sampleEvents
            ),
            onIntent = {}
        )
    }
}