package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.repository.CommandRepository
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.usecase.ExecuteTerminalCommandUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TerminalUiState(
    val serverId: String = "",
    val server: Server? = null,
    val commandInput: String = "",
    val commands: List<CommandQueue> = emptyList(),
    val showBiometricDialog: Boolean = false,
    val isSending: Boolean = false,
    val errorMessage: String? = null
)

sealed interface TerminalIntent {
    data class CommandChanged(val value: String) : TerminalIntent
    data object QueueButtonClicked : TerminalIntent
    data object ConfirmBiometric : TerminalIntent
    data object DismissBiometric : TerminalIntent
    data object BackClicked : TerminalIntent
    data object OverviewTabClicked : TerminalIntent
    data object SettingsTabClicked : TerminalIntent
}

sealed interface TerminalEffect {
    data object NavigateBack : TerminalEffect
    data class NavigateToOverview(val serverId: String) : TerminalEffect
    data class NavigateToSettings(val serverId: String) : TerminalEffect
}

@HiltViewModel
class TerminalViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val serverRepository: ServerRepository,
    private val commandRepository: CommandRepository,
    private val executeTerminalCommandUseCase: ExecuteTerminalCommandUseCase
) : ViewModel() {

    private val serverId: String = checkNotNull(savedStateHandle["serverId"])

    private val _state = MutableStateFlow(TerminalUiState(serverId = serverId))
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<TerminalEffect>()
    val effect = _effect.asSharedFlow()

    init {
        observeServer()
        loadServer()
        observeQueue()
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
                is DomainResult.Error -> Unit
            }
        }
    }

    private fun observeQueue() {
        viewModelScope.launch {
            commandRepository.observeCommandsQueue(serverId)
                .catch { e ->
                    _state.update { it.copy(errorMessage = e.message ?: "Ошибка загрузки очереди") }
                }
                .collect { list ->
                    _state.update { it.copy(commands = list) }
                }
        }
    }

    fun onIntent(intent: TerminalIntent) {
        when (intent) {
            is TerminalIntent.CommandChanged -> {
                _state.update { it.copy(commandInput = intent.value, errorMessage = null) }
            }
            TerminalIntent.QueueButtonClicked -> {
                if (_state.value.commandInput.isBlank()) {
                    _state.update { it.copy(errorMessage = "Введите команду перед отправкой") }
                } else {
                    _state.update { it.copy(showBiometricDialog = true, errorMessage = null) }
                }
            }
            TerminalIntent.DismissBiometric -> {
                _state.update { it.copy(showBiometricDialog = false) }
            }
            TerminalIntent.ConfirmBiometric -> sendCommand()
            TerminalIntent.BackClicked -> {
                viewModelScope.launch { _effect.emit(TerminalEffect.NavigateBack) }
            }
            TerminalIntent.OverviewTabClicked -> {
                viewModelScope.launch { _effect.emit(TerminalEffect.NavigateToOverview(serverId)) }
            }
            TerminalIntent.SettingsTabClicked -> {
                viewModelScope.launch { _effect.emit(TerminalEffect.NavigateToSettings(serverId)) }
            }
        }
    }

    private fun sendCommand() {
        val cmd = _state.value.commandInput
        viewModelScope.launch {
            _state.update { it.copy(showBiometricDialog = false, isSending = true, errorMessage = null) }

            val result = executeTerminalCommandUseCase(
                serverId = serverId,
                command = cmd,
                isBiometricVerified = true
            )

            when (result) {
                is DomainResult.Success -> {
                    _state.update { it.copy(isSending = false, commandInput = "") }
                }
                is DomainResult.Error -> {
                    val message = when (val err = result.error) {
                        DomainError.DangerousCommandDetected -> "Команда заблокирована фильтром безопасности"
                        is DomainError.ValidationError -> err.message
                        DomainError.NetworkUnavailable -> "Нет подключения к сети"
                        else -> "Не удалось поставить команду в очередь"
                    }
                    _state.update { it.copy(isSending = false, errorMessage = message) }
                }
            }
        }
    }
}