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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.servmanager.R
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.presentation.viewmodels.AlertFeedItem
import com.example.servmanager.presentation.viewmodels.AlertFilter
import com.example.servmanager.presentation.viewmodels.AlertsEffect
import com.example.servmanager.presentation.viewmodels.AlertsIntent
import com.example.servmanager.presentation.viewmodels.AlertsUiState
import com.example.servmanager.presentation.viewmodels.AlertsViewModel
import com.example.servmanager.ui.theme.ServManagerTheme
import com.example.servmanager.ui.theme.components.BadgeVariant
import com.example.servmanager.ui.theme.components.ErrorBanner
import com.example.servmanager.ui.theme.components.IncidentHistoryRow
import com.example.servmanager.ui.theme.components.MetricSummaryTile

@Composable
fun AlertsRoute(
    onNavigateToServerOverview: (String) -> Unit,
    viewModel: AlertsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AlertsEffect.NavigateToServerOverview -> onNavigateToServerOverview(effect.serverId)
            }
        }
    }

    AlertsScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun AlertsScreen(
    state: AlertsUiState,
    onIntent: (AlertsIntent) -> Unit,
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
                text = stringResource(R.string.alerts_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                onClick = { onIntent(AlertsIntent.Refresh) },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh_alerts),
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
                count = state.activeCount.toString(),
                label = stringResource(R.string.status_active),
                variant = BadgeVariant.ERROR,
                modifier = Modifier.weight(1f)
            )
            MetricSummaryTile(
                count = state.resolvedCount.toString(),
                label = stringResource(R.string.status_resolved),
                variant = BadgeVariant.SUCCESS,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AlertFilter.entries) { filter ->
                val selected = state.selectedFilter == filter
                val filterTitle = when (filter) {
                    AlertFilter.ALL -> stringResource(R.string.filter_all)
                    AlertFilter.ACTIVE -> stringResource(R.string.status_active)
                    AlertFilter.RESOLVED -> stringResource(R.string.status_resolved)
                }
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
                        .clickable { onIntent(AlertsIntent.FilterSelected(filter)) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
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
                            text = filterTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (selected) ServManagerTheme.colors.textBrand
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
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
                text = stringResource(R.string.section_incident_feed),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.alerts_events_count_utc, state.visibleItems.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (state.visibleItems.isEmpty() && !state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.alerts_empty_category),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val recentlyLabel = stringResource(R.string.time_recently)
            val activeLabel = stringResource(R.string.status_active)
            val resolvedLabel = stringResource(R.string.status_resolved)

            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.visibleItems, key = { it.event.id!! }) { item ->
                    val (variant, iconVector) = mapAlertVisuals(item)
                    val timeText = formatAlertTimestamp(item.event.datetime_start, recentlyLabel)
                    val statusLabel = item.event.status ?: if (item.isResolved) resolvedLabel else activeLabel
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ServManagerTheme.colors.bgField,
                        border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onIntent(AlertsIntent.AlertClicked(item.event.server)) }
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
                            IncidentHistoryRow(
                                title = "${item.serverName} · ${item.event.type}",
                                timestampAndDuration = "${item.serverIp} · $timeText",
                                resolutionText = if (!item.event.datetime_end.isNullOrBlank()) {
                                    stringResource(
                                        R.string.incident_status_ended,
                                        statusLabel,
                                        formatAlertTimestamp(item.event.datetime_end, recentlyLabel)
                                    )
                                } else {
                                    statusLabel
                                },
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
                        }
                    }
                }
            }
        }
    }
}
private fun mapAlertVisuals(item: AlertFeedItem): Pair<BadgeVariant, ImageVector> {
    if (item.isResolved) {
        return BadgeVariant.SUCCESS to Icons.Default.Check
    }
    val typeLower = item.event.type.lowercase()
    return if (typeLower.contains("heartbeat") || typeLower.contains("offline")) {
        BadgeVariant.ERROR to Icons.Outlined.MonitorHeart
    } else {
        BadgeVariant.WARNING to Icons.Outlined.WarningAmber
    }
}
private fun formatAlertTimestamp(isoString: String?, fallback: String): String {
    if (isoString.isNullOrBlank()) return fallback
    val datePart = isoString.substringBefore("T", missingDelimiterValue = "")
    val timePart = isoString.substringAfter("T", missingDelimiterValue = "")
    return if (datePart.isNotEmpty() && timePart.length >= 5) {
        "$datePart ${timePart.substring(0, 5)} UTC"
    } else {
        isoString
    }
}

@Preview(
    name = "Alerts - Light",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
    showSystemUi = true
)
@Preview(
    name = "Alerts - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun AlertsScreenPreview() {
    val sampleItems = listOf(
        AlertFeedItem(
            event = ServerEvent(
                "1",
                "",
                "2026-12-02T14:10:00+00:00",
                null,
                "s2",
                "CPU threshold exceeded (96%)",
                "Active"
            ),
            serverName = "atlas-db-01",
            serverIp = "10.24.1.20",
            isResolved = false
        ),
        AlertFeedItem(
            event = ServerEvent("2", "", "2026-12-02T11:42:00+00:00", null, "s4", "Heartbeat interrupted", "Active"),
            serverName = "orion-backup-01",
            serverIp = "10.24.2.20",
            isResolved = false
        ),
        AlertFeedItem(
            event = ServerEvent("3", "", "2026-12-01T08:12:00+00:00", "2026-12-01T08:15:00+00:00", "s1", "RAM threshold exceeded", "Resolved"),
            serverName = "atlas-prod-01",
            serverIp = "10.24.1.10",
            isResolved = true
        )
    )
    ServManagerTheme(darkTheme = isSystemInDarkTheme()) {
        AlertsScreen(
            state = AlertsUiState(
                allItems = sampleItems,
                visibleItems = sampleItems,
                isLoading = false
            ),
            onIntent = {}
        )
    }
}