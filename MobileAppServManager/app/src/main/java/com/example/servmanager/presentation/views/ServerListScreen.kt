package com.example.servmanager.presentation.views

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.servmanager.R
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.presentation.viewmodels.ServerListEffect
import com.example.servmanager.presentation.viewmodels.ServerListIntent
import com.example.servmanager.presentation.viewmodels.ServerListUiState
import com.example.servmanager.presentation.viewmodels.ServerListViewModel
import com.example.servmanager.ui.theme.ServManagerTheme
import com.example.servmanager.ui.theme.components.BadgeVariant
import com.example.servmanager.ui.theme.components.ErrorBanner
import com.example.servmanager.ui.theme.components.MetricSummaryTile
import com.example.servmanager.ui.theme.components.ServerFleetCard

@Composable
fun ServerListRoute(
    onNavigateToServerOverview: (String) -> Unit,
    onNavigateToAddServer: () -> Unit,
    viewModel: ServerListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshGroups()
        viewModel.effect.collect { effect ->
            when (effect) {
                is ServerListEffect.NavigateToServerOverview -> onNavigateToServerOverview(effect.serverId)
                ServerListEffect.NavigateToAddServer -> onNavigateToAddServer()
            }
        }
    }

    ServerListScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun ServerListScreen(
    state: ServerListUiState,
    onIntent: (ServerListIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (state.errorMessage != null) {
            ErrorBanner(message = state.errorMessage)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.servers_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                onClick = { onIntent(ServerListIntent.AddServerClicked) },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.add_server_title),
                        tint = ServManagerTheme.colors.textBrand,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricSummaryTile(
                count = state.onlineCount.toString(),
                label = stringResource(R.string.status_online),
                variant = BadgeVariant.SUCCESS,
                modifier = Modifier.weight(1f)
            )
            MetricSummaryTile(
                count = state.criticalCount.toString(),
                label = stringResource(R.string.status_critical),
                variant = BadgeVariant.ERROR,
                modifier = Modifier.weight(1f)
            )
            MetricSummaryTile(
                count = state.offlineCount.toString(),
                label = stringResource(R.string.status_offline),
                variant = BadgeVariant.NEUTRAL,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = CircleShape,
            color = ServManagerTheme.colors.bgField,
            border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(46.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (state.searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.servers_search_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = { onIntent(ServerListIntent.SearchChanged(it)) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                GroupFilterChip(
                    title = stringResource(R.string.servers_filter_all),
                    selected = state.selectedGroupId == null,
                    onClick = { onIntent(ServerListIntent.GroupSelected(null)) }
                )
            }
            items(state.groups, key = { it.id }) { group ->
                GroupFilterChip(
                    title = group.name,
                    selected = state.selectedGroupId == group.id,
                    onClick = { onIntent(ServerListIntent.GroupSelected(group.id)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.section_your_fleet),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.servers_count_sync, state.visibleServers.size, state.syncStatusText),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val offlineLabel = stringResource(R.string.status_offline)
        val alertMetricLabel = stringResource(R.string.server_metric_above_threshold)
        val offlineMetricLabel = stringResource(R.string.server_metric_no_heartbeat)
        val onlineMetricLabel = stringResource(R.string.server_metric_active_monitoring)

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {items(state.visibleServers, key = { it.id }) { server ->
            val status = server.Status ?: offlineLabel
            val isOnline = status.equals("Online", ignoreCase = true)
            val isCritical = status.equals("Critical", ignoreCase = true)
            val isWarning = status.equals("Warning", ignoreCase = true) ||
                    status.equals("Alert", ignoreCase = true)
            val isOffline = status.equals("Offline", ignoreCase = true)
            val badgeVariant = when {
                isOnline -> BadgeVariant.SUCCESS
                isCritical -> BadgeVariant.ERROR
                isWarning -> BadgeVariant.WARNING
                else -> BadgeVariant.NEUTRAL
            }
            val isAlert = isCritical || isWarning
            val metricText = when {
                isAlert -> alertMetricLabel
                isOffline -> offlineMetricLabel
                else -> onlineMetricLabel
            }
            val osIconVector = if (server.OC_type.equals("Windows", ignoreCase = true)) {
                Icons.Outlined.Computer
            } else {
                Icons.Outlined.Terminal
            }
            ServerFleetCard(
                name = server.Name,
                ipAndOs = "${server.IP} · ${server.OC_type}",
                metricSummary = metricText,
                statusText = status,
                statusVariant = badgeVariant,
                osIcon = {
                    Icon(
                        imageVector = osIconVector,
                        contentDescription = server.OC_type,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                },
                isSelected = state.selectedServerId == server.id,
                isAlertMetric = isAlert,
                onClick = { onIntent(ServerListIntent.ServerClicked(server.id)) }
            )
        }
        }
    }
}
@Composable
private fun GroupFilterChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else ServManagerTheme.colors.bgField,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else ServManagerTheme.colors.borderCard
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = ServManagerTheme.colors.textBrand,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (selected) ServManagerTheme.colors.textBrand
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(
    name = "ServerList - Light",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
    showSystemUi = true
)
@Preview(
    name = "ServerList - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ServerListScreenPreview() {
    val sampleServers = listOf(
        Server(id = "1", created_at = "", Name = "atlas-prod-01", Owner = "u1", IP = "10.24.1.10", OC = "Ubuntu 24.04", OC_type = "Linux", Token = "t1", Status = "Online"),
        Server(id = "2", created_at = "", Name = "atlas-db-01", Owner = "u1", IP = "10.24.1.20", OC = "Ubuntu 24.04", OC_type = "Linux", Token = "t2", Status = "Critical"),
        Server(id = "3", created_at = "", Name = "orion-win-01", Owner = "u1", IP = "10.24.2.10", OC = "Windows Server 2022", OC_type = "Windows", Token = "t3", Status = "Online"),
        Server(id = "4", created_at = "", Name = "orion-backup-01", Owner = "u1", IP = "10.24.2.20", OC = "Windows Server 2022", OC_type = "Windows", Token = "t4", Status = "Offline"),
        Server(id = "5", created_at = "", Name = "atlas-edge-01", Owner = "u1", IP = "10.24.1.30", OC = "Debian 12", OC_type = "Linux", Token = "t5", Status = "Online")
    )
    val sampleGroups = listOf(
        ServerGroup(id = "g1", created_at = "", name = "My Server Group", User = "u1"),
        ServerGroup(id = "g2", created_at = "", name = "Work Server Group", User = "u1")
    )
    ServManagerTheme(darkTheme = isSystemInDarkTheme()) {
        ServerListScreen(
            state = ServerListUiState(
                allServers = sampleServers,
                visibleServers = sampleServers,
                groups = sampleGroups,
                selectedServerId = "1",
                isLoading = false
            ),
            onIntent = {}
        ) }
}
