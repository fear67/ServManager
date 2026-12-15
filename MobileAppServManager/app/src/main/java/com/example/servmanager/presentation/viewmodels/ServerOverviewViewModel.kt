package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerLog
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.repository.TelemetryRepository
import com.example.servmanager.domain.usecase.ExecuteTerminalCommandUseCase
import com.example.servmanager.domain.usecase.ObserveServerTelemetryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PendingPowerAction(val title: String) {
    REBOOT("Reboot server"),
    POWER_OFF("Power Off server");

    fun getCommandForOs(osType: String?): String {
        val isWin = osType.equals("Windows", ignoreCase = true)
        return when (this) {
            REBOOT -> if (isWin) "shutdown /r /t 0" else "sudo reboot"
            POWER_OFF -> if (isWin) "shutdown /s /t 0" else "sudo shutdown -h now"
        }
    }
}

data class ServerOverviewUiState(
    val serverId: String = "",
    val server: Server? = null,
    val latestLog: ServerLog? = null,
    val events: List<ServerEvent> = emptyList(),
    val pendingPowerAction: PendingPowerAction? = null,
    val isActionLoading: Boolean = false,
    val bannerMessage: String? = null,
    val isErrorBanner: Boolean = false
)

sealed interface ServerOverviewIntent {
    data object BackClicked : ServerOverviewIntent
    data object RebootClicked : ServerOverviewIntent
    data object PowerOffClicked : ServerOverviewIntent
    data object ConfirmBiometricAction : ServerOverviewIntent
    data object DismissBiometricDialog : ServerOverviewIntent
    data object OpenTerminalClicked : ServerOverviewIntent
    data object OpenSettingsClicked : ServerOverviewIntent
}

sealed interface ServerOverviewEffect {
    data object NavigateBack : ServerOverviewEffect
    data class NavigateToTerminal(val serverId: String) : ServerOverviewEffect
    data class NavigateToServerSettings(val serverId: String) : ServerOverviewEffect
}

@HiltViewModel
class ServerOverviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val serverRepository: ServerRepository,
    private val telemetryRepository: TelemetryRepository,
    private val observeServerTelemetryUseCase: ObserveServerTelemetryUseCase,
    private val executeTerminalCommandUseCase: ExecuteTerminalCommandUseCase
) : ViewModel() {

    private val serverId: String = checkNotNull(savedStateHandle["serverId"])

    private val _state = MutableStateFlow(ServerOverviewUiState(serverId = serverId))
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ServerOverviewEffect>()
    val effect = _effect.asSharedFlow()

    init {
        observeServer()
        observeTelemetry()
        loadEvents()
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
    private fun loadServer() {
        viewModelScope.launch {
            when (val res = serverRepository.getServerById(serverId)) {
                is DomainResult.Success -> _state.update { it.copy(server = res.data) }
                is DomainResult.Error -> _state.update {
                    it.copy(
                        bannerMessage = "Не удалось загрузить данные сервера",
                        isErrorBanner = true
                    )
                }
            }
        }
    }

    private fun observeTelemetry() {
        viewModelScope.launch {
            observeServerTelemetryUseCase(serverId)
                .catch { }
                .collect { log ->
                    _state.update { it.copy(latestLog = log) }
                    loadServer()
                }
        }
    }

    private fun loadEvents() {
        viewModelScope.launch {
            val cachedEvents = telemetryRepository.getCachedServerEvents(serverId)
            if (cachedEvents.isNotEmpty()) {
                _state.update { it.copy(events = cachedEvents) }
            }

            when (val res = telemetryRepository.getServerEvents(serverId)) {
                is DomainResult.Success -> _state.update { it.copy(events = res.data) }
                is DomainResult.Error -> Unit
            }
        }
    }

    fun onIntent(intent: ServerOverviewIntent) {
        when (intent) {
            ServerOverviewIntent.BackClicked -> {
                viewModelScope.launch { _effect.emit(ServerOverviewEffect.NavigateBack) }
            }

            ServerOverviewIntent.RebootClicked -> {
                _state.update {
                    it.copy(
                        pendingPowerAction = PendingPowerAction.REBOOT,
                        bannerMessage = null
                    )
                }
            }

            ServerOverviewIntent.PowerOffClicked -> {
                _state.update {
                    it.copy(
                        pendingPowerAction = PendingPowerAction.POWER_OFF,
                        bannerMessage = null
                    )
                }
            }

            ServerOverviewIntent.DismissBiometricDialog -> {
                _state.update { it.copy(pendingPowerAction = null) }
            }

            ServerOverviewIntent.ConfirmBiometricAction -> executePowerAction()
            ServerOverviewIntent.OpenTerminalClicked -> {
                viewModelScope.launch {
                    _effect.emit(
                        ServerOverviewEffect.NavigateToTerminal(
                            serverId
                        )
                    )
                }
            }

            ServerOverviewIntent.OpenSettingsClicked -> {
                viewModelScope.launch {
                    _effect.emit(
                        ServerOverviewEffect.NavigateToServerSettings(
                            serverId
                        )
                    )
                }
            }
        }
    }

    private fun executePowerAction() {
        val action = _state.value.pendingPowerAction ?: return
        viewModelScope.launch {
            _state.update {
                it.copy(
                    pendingPowerAction = null,
                    isActionLoading = true,
                    bannerMessage = null
                )
            }

            val commandText = action.getCommandForOs(_state.value.server?.OC_type)

            val result = executeTerminalCommandUseCase(
                serverId = serverId,
                command = commandText,
                isBiometricVerified = true
            )

            when (result) {
                is DomainResult.Success -> {
                    _state.update {
                        it.copy(
                            isActionLoading = false,
                            bannerMessage = "Команда «${action.title}» поставлена в очередь",
                            isErrorBanner = false
                        )
                    }
                }

                is DomainResult.Error -> {
                    val msg = when (val err = result.error) {
                        is DomainError.ValidationError -> err.message
                        DomainError.NetworkUnavailable -> "Нет подключения к сети"
                        else -> "Не удалось отправить команду"
                    }
                    _state.update {
                        it.copy(isActionLoading = false, bannerMessage = msg, isErrorBanner = true)
                    }
                }
            }
        }
    }



}