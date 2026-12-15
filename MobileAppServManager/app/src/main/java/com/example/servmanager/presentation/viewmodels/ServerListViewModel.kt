package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.usecase.GetServersByGroupUseCase
import com.example.servmanager.domain.usecase.ObserveServersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServerListUiState(
    val allServers: List<Server> = emptyList(),
    val visibleServers: List<Server> = emptyList(),
    val groups: List<ServerGroup> = emptyList(),
    val selectedGroupId: String? = null, // null = "All servers"
    val searchQuery: String = "",
    val selectedServerId: String? = null,
    val syncStatusText: String = "Synced just now",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val onlineCount: Int
        get() = visibleServers.count { it.Status.equals("Online", ignoreCase = true) }

    val criticalCount: Int
        get() = visibleServers.count {
            it.Status.equals("Critical", ignoreCase = true) ||
                    it.Status.equals("Warning", ignoreCase = true) ||
                    it.Status.equals("Alert", ignoreCase = true)
        }

    val offlineCount: Int
        get() = visibleServers.count {
            it.Status.isNullOrBlank() || it.Status.equals("Offline", ignoreCase = true)
        }
}

sealed interface ServerListIntent {
    data class SearchChanged(val query: String) : ServerListIntent
    data class GroupSelected(val groupId: String?) : ServerListIntent
    data class ServerClicked(val serverId: String) : ServerListIntent
    data object AddServerClicked : ServerListIntent
}

sealed interface ServerListEffect {
    data class NavigateToServerOverview(val serverId: String) : ServerListEffect
    data object NavigateToAddServer : ServerListEffect
}

@HiltViewModel
class ServerListViewModel @Inject constructor(
    private val observeServersUseCase: ObserveServersUseCase,
    private val getServersByGroupUseCase: GetServersByGroupUseCase,
    private val serverRepository: ServerRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ServerListUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ServerListEffect>()
    val effect = _effect.asSharedFlow()

    private var groupFilteredServers: List<Server>? = null

    init {
        observeServers()
        loadGroups()
    }

    private fun observeServers() {
        viewModelScope.launch {
            observeServersUseCase()
                .catch { e ->
                    _state.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "Ошибка загрузки серверов")
                    }
                }
                .collect { servers ->
                    _state.update { current ->
                        val baseList = if (current.selectedGroupId == null) servers else (groupFilteredServers ?: servers)
                        current.copy(
                            allServers = servers,
                            visibleServers = applySearch(baseList, current.searchQuery),
                            isLoading = false,
                            syncStatusText = "Synced just now"
                        )
                    }
                }
        }
    }

    private fun loadGroups() {
        viewModelScope.launch {
            when (val result = serverRepository.getGroups()) {
                is DomainResult.Success -> {
                    _state.update { it.copy(groups = result.data) }
                }
                is DomainResult.Error -> Unit
            }
        }
    }

    fun refreshGroups() {
        loadGroups()
    }
    fun onIntent(intent: ServerListIntent) {
        when (intent) {
            is ServerListIntent.SearchChanged -> {
                _state.update { current ->
                    val base = if (current.selectedGroupId == null) current.allServers else (groupFilteredServers ?: emptyList())
                    current.copy(
                        searchQuery = intent.query,
                        visibleServers = applySearch(base, intent.query)
                    )
                }
            }
            is ServerListIntent.GroupSelected -> selectGroup(intent.groupId)
            is ServerListIntent.ServerClicked -> {
                _state.update { it.copy(selectedServerId = intent.serverId) }
                viewModelScope.launch {
                    _effect.emit(ServerListEffect.NavigateToServerOverview(intent.serverId))
                }
            }
            ServerListIntent.AddServerClicked -> {
                viewModelScope.launch { _effect.emit(ServerListEffect.NavigateToAddServer) }
            }
        }
    }

    private fun selectGroup(groupId: String?) {
        if (groupId == null) {
            groupFilteredServers = null
            _state.update { current ->
                current.copy(
                    selectedGroupId = null,
                    visibleServers = applySearch(current.allServers, current.searchQuery)
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(selectedGroupId = groupId) }
            when (val result = getServersByGroupUseCase(groupId)) {
                is DomainResult.Success -> {
                    groupFilteredServers = result.data
                    _state.update { current ->
                        current.copy(
                            visibleServers = applySearch(result.data, current.searchQuery)
                        )
                    }
                }
                is DomainResult.Error -> {
                    _state.update { it.copy(errorMessage = "Не удалось загрузить серверы группы") }
                }
            }
        }
    }

    private fun applySearch(list: List<Server>, query: String): List<Server> {
        val clean = query.trim()
        if (clean.isEmpty()) return list
        return list.filter { server ->
            server.Name.contains(clean, ignoreCase = true) ||
                    server.IP?.contains(clean, ignoreCase = true) == true
        }
    }


}
