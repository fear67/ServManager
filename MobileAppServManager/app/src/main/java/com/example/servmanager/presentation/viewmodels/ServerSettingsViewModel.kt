package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerParameters
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.usecase.ConfigureAlertThresholdsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServerSettingsUiState(
    val serverId: String = "",
    val server: Server? = null,
    val baseParameters: ServerParameters? = null,
    val cpuThreshold: String = "90",
    val ramThreshold: String = "90",
    val heartbeatTimeout: String = "60",
    val maintenanceMode: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSavedSuccess: Boolean = false,
    val groups: List<com.example.servmanager.domain.models.ServerGroup> = emptyList(),
    val assignedGroupId: String? = null,
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
)

sealed interface ServerSettingsIntent {
    data class CpuChanged(val value: String) : ServerSettingsIntent
    data class RamChanged(val value: String) : ServerSettingsIntent
    data class HeartbeatChanged(val value: String) : ServerSettingsIntent
    data class MaintenanceToggled(val enabled: Boolean) : ServerSettingsIntent
    data object SaveClicked : ServerSettingsIntent
    data object BackClicked : ServerSettingsIntent
    data object OverviewTabClicked : ServerSettingsIntent
    data object TerminalTabClicked : ServerSettingsIntent
    data class GroupAssigned(val groupId: String) : ServerSettingsIntent
    data object DeleteClicked : ServerSettingsIntent
    data object ConfirmDelete : ServerSettingsIntent
    data object DismissDeleteDialog : ServerSettingsIntent
}

sealed interface ServerSettingsEffect {
    data object NavigateBack : ServerSettingsEffect
    data class NavigateToOverview(val serverId: String) : ServerSettingsEffect
    data class NavigateToTerminal(val serverId: String) : ServerSettingsEffect
    data object NavigateAfterDelete : ServerSettingsEffect
}

@HiltViewModel
class ServerSettingsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val serverRepository: ServerRepository,
    private val configureAlertThresholdsUseCase: ConfigureAlertThresholdsUseCase
) : ViewModel() {

    private val serverId: String = checkNotNull(savedStateHandle["serverId"])

    private val _state = MutableStateFlow(ServerSettingsUiState(serverId = serverId))
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ServerSettingsEffect>()
    val effect = _effect.asSharedFlow()

    init {
        observeServer()
        loadData()
    }

    private fun observeServer() {
        // 1. Мгновенно берем сервер из локальной БД Room (0 мс)
        viewModelScope.launch {
            serverRepository.observeServerById(serverId)
                .catch { }
                .collect { cachedServer ->
                    if (cachedServer != null) {
                        _state.update { it.copy(server = cachedServer) }
                    }
                }
        }
        // 2. В фоне запрашиваем свежие данные из сети (они обновят Room и триггернут collect выше)
        viewModelScope.launch {
            serverRepository.getServerById(serverId)
        }
    }
    private fun loadData() {
        viewModelScope.launch {
            // 1. Мгновенно подставляем значения из локального кэша Room, если есть
            val cachedParams = serverRepository.getCachedServerParameters(serverId)
            if (cachedParams != null) {
                _state.update {
                    it.copy(
                        baseParameters = cachedParams,
                        cpuThreshold = cachedParams.CPU_threshold.toString(),
                        ramThreshold = cachedParams.RAM_threshold.toString(),
                        heartbeatTimeout = cachedParams.heartbeat_timeout.toString(),
                        maintenanceMode = cachedParams.maintenance_mode,
                        isLoading = false
                    )
                }
            }

            val serverRes = serverRepository.getServerById(serverId)
            val paramsRes = serverRepository.getServerParameters(serverId)
            val groupsRes = serverRepository.getGroups()

            val server = (serverRes as? DomainResult.Success)?.data
            val params = (paramsRes as? DomainResult.Success)?.data ?: cachedParams
            val groups = (groupsRes as? DomainResult.Success)?.data.orEmpty()

            _state.update {
                it.copy(
                    server = server,
                    baseParameters = params,
                    cpuThreshold = (params?.CPU_threshold ?: 90).toString(),
                    ramThreshold = (params?.RAM_threshold ?: 90).toString(),
                    heartbeatTimeout = (params?.heartbeat_timeout ?: 60).toString(),
                    maintenanceMode = params?.maintenance_mode ?: false,
                    groups = groups,
                    isLoading = false
                )
            }
        }
    }

    fun onIntent(intent: ServerSettingsIntent) {
        when (intent) {
            is ServerSettingsIntent.CpuChanged -> {
                val digits = intent.value.filter { it.isDigit() }.take(3)
                _state.update { it.copy(cpuThreshold = digits, errorMessage = null, isSavedSuccess = false) }
            }
            is ServerSettingsIntent.RamChanged -> {
                val digits = intent.value.filter { it.isDigit() }.take(3)
                _state.update { it.copy(ramThreshold = digits, errorMessage = null, isSavedSuccess = false) }
            }
            is ServerSettingsIntent.HeartbeatChanged -> {
                val digits = intent.value.filter { it.isDigit() }.take(4)
                _state.update { it.copy(heartbeatTimeout = digits, errorMessage = null, isSavedSuccess = false) }
            }
            is ServerSettingsIntent.MaintenanceToggled -> {
                _state.update { it.copy(maintenanceMode = intent.enabled, errorMessage = null, isSavedSuccess = false) }
            }
            ServerSettingsIntent.SaveClicked -> saveSettings()
            ServerSettingsIntent.BackClicked -> {
                viewModelScope.launch { _effect.emit(ServerSettingsEffect.NavigateBack) }
            }
            ServerSettingsIntent.OverviewTabClicked -> {
                viewModelScope.launch { _effect.emit(ServerSettingsEffect.NavigateToOverview(serverId)) }
            }
            ServerSettingsIntent.TerminalTabClicked -> {
                viewModelScope.launch { _effect.emit(ServerSettingsEffect.NavigateToTerminal(serverId)) }
            }
            is ServerSettingsIntent.GroupAssigned -> {
                viewModelScope.launch {
                    when (val res = serverRepository.assignServerToGroup(serverId, intent.groupId)) {
                        is DomainResult.Success -> {
                            _state.update {
                                it.copy(assignedGroupId = intent.groupId, isSavedSuccess = true, errorMessage = null)
                            }
                        }
                        is DomainResult.Error -> {
                            val msg = (res.error as? DomainError.UnknownError)?.cause
                                ?: "Не удалось добавить сервер в группу"
                            _state.update { it.copy(errorMessage = msg) }
                        }
                    }
                }
            }
            ServerSettingsIntent.DeleteClicked -> {
                _state.update { it.copy(showDeleteDialog = true, errorMessage = null) }
            }
            ServerSettingsIntent.DismissDeleteDialog -> {
                _state.update { it.copy(showDeleteDialog = false) }
            }
            ServerSettingsIntent.ConfirmDelete -> deleteServer()
        }
    }

    private fun saveSettings() {
        val current = _state.value
        if (current.isSaving) return

        val cpu = current.cpuThreshold.toIntOrNull()
        val ram = current.ramThreshold.toIntOrNull()
        val heartbeat = current.heartbeatTimeout.toIntOrNull()

        if (cpu == null || ram == null || heartbeat == null) {
            _state.update { it.copy(errorMessage = "Заполните все числовые поля") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, errorMessage = null, isSavedSuccess = false) }

            val updatedParams = (current.baseParameters ?: ServerParameters(id = serverId)).copy(
                CPU_threshold = cpu,
                RAM_threshold = ram,
                heartbeat_timeout = heartbeat,
                maintenance_mode = current.maintenanceMode
            )

            when (val result = configureAlertThresholdsUseCase(updatedParams)) {
                is DomainResult.Success -> {
                    _state.update {
                        it.copy(
                            isSaving = false,
                            baseParameters = updatedParams,
                            isSavedSuccess = true
                        )
                    }
                }
                is DomainResult.Error -> {
                    val message = when (val err = result.error) {
                        is DomainError.ValidationError -> err.message
                        DomainError.NetworkUnavailable -> "Нет подключения к сети"
                        else -> "Не удалось сохранить настройки"
                    }
                    _state.update { it.copy(isSaving = false, errorMessage = message) }
                }
            }
        }
    }

    private fun deleteServer() {
        if (_state.value.isDeleting) return

        viewModelScope.launch {
            _state.update { it.copy(showDeleteDialog = false, isDeleting = true, errorMessage = null) }

            when (val res = serverRepository.deleteServer(serverId)) {
                is DomainResult.Success -> {
                    _state.update { it.copy(isDeleting = false) }
                    _effect.emit(ServerSettingsEffect.NavigateAfterDelete)
                }
                is DomainResult.Error -> {
                    val msg = if (res.error is DomainError.NetworkUnavailable) {
                        "Нет подключения к сети"
                    } else {
                        "Не удалось удалить сервер"
                    }
                    _state.update { it.copy(isDeleting = false, errorMessage = msg) }
                }
            }
        }
    }
}
