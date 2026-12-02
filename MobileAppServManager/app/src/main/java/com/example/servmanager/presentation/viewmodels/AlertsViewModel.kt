package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.repository.TelemetryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AlertFilter(val title: String) {
    ALL("All"),
    ACTIVE("Active"),
    RESOLVED("Resolved")
}

data class AlertFeedItem(
    val event: ServerEvent,
    val serverName: String,
    val serverIp: String?,
    val isResolved: Boolean
)

data class AlertsUiState(
    val allItems: List<AlertFeedItem> = emptyList(),
    val visibleItems: List<AlertFeedItem> = emptyList(),
    val selectedFilter: AlertFilter = AlertFilter.ALL,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val activeCount: Int get() = allItems.count { !it.isResolved }
    val resolvedCount: Int get() = allItems.count { it.isResolved }
}

sealed interface AlertsIntent {
    data class FilterSelected(val filter: AlertFilter) : AlertsIntent
    data object Refresh : AlertsIntent
    data class AlertClicked(val serverId: String) : AlertsIntent
}

sealed interface AlertsEffect {
    data class NavigateToServerOverview(val serverId: String) : AlertsEffect
}

@HiltViewModel
class AlertsViewModel @Inject constructor(
    private val serverRepository: ServerRepository,
    private val telemetryRepository: TelemetryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AlertsUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AlertsEffect>()
    val effect = _effect.asSharedFlow()

    init {
        loadAlerts()
    }

    fun onIntent(intent: AlertsIntent) {
        when (intent) {
            is AlertsIntent.FilterSelected -> {
                _state.update { current ->
                    current.copy(
                        selectedFilter = intent.filter,
                        visibleItems = applyFilter(current.allItems, intent.filter)
                    )
                }
            }
            AlertsIntent.Refresh -> loadAlerts()
            is AlertsIntent.AlertClicked -> {
                viewModelScope.launch {
                    _effect.emit(AlertsEffect.NavigateToServerOverview(intent.serverId))
                }
            }
        }
    }

    private fun loadAlerts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            val servers: List<Server> = serverRepository.observeServers().firstOrNull().orEmpty()
            val collected = mutableListOf<AlertFeedItem>()

            for (server in servers) {
                when (val res = telemetryRepository.getServerEvents(server.id)) {
                    is DomainResult.Success -> {
                        res.data.forEach { event ->
                            val statusText = event.status ?: "Active"
                            val resolved = statusText.equals("Resolved", ignoreCase = true) ||
                                    statusText.equals("Completed", ignoreCase = true) ||
                                    !event.datetime_end.isNullOrBlank()

                            collected.add(
                                AlertFeedItem(
                                    event = event,
                                    serverName = server.Name,
                                    serverIp = server.IP,
                                    isResolved = resolved
                                )
                            )
                        }
                    }
                    is DomainResult.Error -> Unit
                }
            }

            val sorted = collected.sortedByDescending { it.event.datetime_start.orEmpty() }
            _state.update { current ->
                current.copy(
                    allItems = sorted,
                    visibleItems = applyFilter(sorted, current.selectedFilter),
                    isLoading = false
                )
            }
        }
    }

    private fun applyFilter(items: List<AlertFeedItem>, filter: AlertFilter): List<AlertFeedItem> {
        return when (filter) {
            AlertFilter.ALL -> items
            AlertFilter.ACTIVE -> items.filter { !it.isResolved }
            AlertFilter.RESOLVED -> items.filter { it.isResolved }
        }
    }
}
