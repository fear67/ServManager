package com.example.servmanager.presentation.views

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.servmanager.R
import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.Server
import com.example.servmanager.presentation.utils.BiometricHelper
import com.example.servmanager.presentation.viewmodels.TerminalEffect
import com.example.servmanager.presentation.viewmodels.TerminalIntent
import com.example.servmanager.presentation.viewmodels.TerminalUiState
import com.example.servmanager.presentation.viewmodels.TerminalViewModel
import com.example.servmanager.ui.theme.ServManagerTheme
import com.example.servmanager.ui.theme.components.*

@Composable
fun TerminalRoute(
    onNavigateBack: () -> Unit,
    onNavigateToOverview: (String) -> Unit,
    onNavigateToServerSettings: (String) -> Unit,
    viewModel: TerminalViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                TerminalEffect.NavigateBack -> onNavigateBack()
                is TerminalEffect.NavigateToOverview -> onNavigateToOverview(effect.serverId)
                is TerminalEffect.NavigateToSettings -> onNavigateToServerSettings(effect.serverId)
            }
        }
    }

    TerminalScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun TerminalScreen(
    state: TerminalUiState,
    onIntent: (TerminalIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val server = state.server
    val context = LocalContext.current

    if (state.showBiometricDialog) {
        val cleanCmd = state.commandInput.trim()
        val serverName = server?.Name ?: stringResource(R.string.fallback_server_name)
        val promptTitle = stringResource(R.string.biometric_cmd_prompt_title)
        val promptSubtitle = stringResource(R.string.biometric_cmd_prompt_subtitle, cleanCmd)

        ServBiometricDialog(
            title = stringResource(R.string.biometric_cmd_dialog_title),
            message = stringResource(R.string.biometric_cmd_dialog_message, cleanCmd, serverName),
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
                        title = promptTitle,
                        subtitle = promptSubtitle,
                        onSuccess = { onIntent(TerminalIntent.ConfirmBiometric) },
                        onError = { onIntent(TerminalIntent.DismissBiometric) }
                    )
                } else {
                    onIntent(TerminalIntent.ConfirmBiometric)
                }
            },
            onDenyClick = { onIntent(TerminalIntent.DismissBiometric) }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                if (state.errorMessage != null) {
                    ErrorBanner(message = state.errorMessage)
                }
                DetailTopBar(
                    title = stringResource(R.string.terminal_title),
                    onBackClick = { onIntent(TerminalIntent.BackClicked) },
                    onMenuClick = { onIntent(TerminalIntent.SettingsTabClicked) }
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ServManagerTheme.colors.bgField)
                    .imePadding()
            ) {
                TerminalCommandBar(
                    command = state.commandInput,
                    onCommandChange = { onIntent(TerminalIntent.CommandChanged(it)) },
                    onQueueClick = { onIntent(TerminalIntent.QueueButtonClicked) },
                    enabled = !state.isSending
                )
                TerminalDetailBottomBar(
                    onOverviewClick = { onIntent(TerminalIntent.OverviewTabClicked) },
                    onSettingsClick = { onIntent(TerminalIntent.SettingsTabClicked) }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 20.dp,
                end = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                val statusText = server?.Status ?: stringResource(R.string.status_online)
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
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.terminal_history_title),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.label_utc),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.commands.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.terminal_queue_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(state.commands, key = { it.id ?: it.hashCode() }) { cmd ->
                    val statusVariant = when {
                        cmd.status.equals("Success", ignoreCase = true) ||
                                cmd.status.equals("Completed", ignoreCase = true) ||
                                cmd.status.equals("Executed", ignoreCase = true) -> BadgeVariant.SUCCESS
                        cmd.status.equals("Processing", ignoreCase = true) ||
                                cmd.status.equals("Running", ignoreCase = true) -> BadgeVariant.INFO
                        cmd.status.equals("Failed", ignoreCase = true) ||
                                cmd.status.equals("Error", ignoreCase = true) -> BadgeVariant.ERROR
                        else -> BadgeVariant.WARNING
                    }

                    val subNote = when {
                        cmd.status.equals("In_queue", ignoreCase = true) ||
                                cmd.status.equals("Queued", ignoreCase = true) ->
                            stringResource(R.string.terminal_waiting_agent)
                        else -> null
                    }
                    val formattedTime = formatUtcTime(cmd.datetime_receipt, stringResource(R.string.time_recently))
                    TerminalCommandCard(
                        timestampAndAuthor = stringResource(R.string.terminal_timestamp_operator, formattedTime),
                        command = cmd.command,
                        statusText = if (cmd.status == "In_queue") {
                            stringResource(R.string.status_queued)
                        } else {
                            cmd.status
                        },
                        statusVariant = statusVariant,
                        subStatusText = subNote,
                        consoleOutput = cmd.server_output?.takeIf { it.isNotBlank() }
                    )
                }
            }
        }
    }
}
@Composable
private fun TerminalDetailBottomBar(
    onOverviewClick: () -> Unit,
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
                TerminalTabItem(
                    title = stringResource(R.string.tab_overview),
                    icon = Icons.Outlined.ShowChart,
                    selected = false,
                    onClick = onOverviewClick,
                    modifier = Modifier.weight(1f)
                )
                TerminalTabItem(
                    title = stringResource(R.string.tab_terminal),
                    icon = Icons.Outlined.Terminal,
                    selected = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                TerminalTabItem(
                    title = stringResource(R.string.tab_server_settings),
                    icon = Icons.Outlined.Tune,
                    selected = false,
                    onClick = onSettingsClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
@Composable
private fun TerminalTabItem(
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
private fun formatUtcTime(isoString: String?, fallback: String): String {
    if (isoString.isNullOrBlank()) return fallback
    val timePart = isoString.substringAfter("T", missingDelimiterValue = "")
    if (timePart.length >= 8) {
        return "${timePart.substring(0, 8)} UTC"
    }
    return isoString
}

private fun formatUtcTime(isoString: String?): String {
    if (isoString.isNullOrBlank()) return "Recently"
    val timePart = isoString.substringAfter("T", missingDelimiterValue = "")
    if (timePart.length >= 8) {
        return "${timePart.substring(0, 8)} UTC"
    }
    return isoString
}

@Preview(
    name = "Terminal - Light",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
    showSystemUi = true
)
@Preview(
    name = "Terminal - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TerminalScreenPreview() {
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
    val sampleCommands = listOf(
        CommandQueue(1L, "u1", "1", "uptime", "Queued", "09:41:08 UTC", null),
        CommandQueue(2L, "u1", "1", "sudo systemctl reload nginx", "Running", "09:41:03 UTC", null),
        CommandQueue(3L, "u1", "1", "df -h /", "Completed", "09:40:56 UTC", "09:40:57 UTC")
    )
    ServManagerTheme(darkTheme = isSystemInDarkTheme()) {
        TerminalScreen(
            state = TerminalUiState(
                serverId = "1",
                server = sampleServer,
                commandInput = "sudo nginx -t",
                commands = sampleCommands
            ),
            onIntent = {}
        )
    }
}