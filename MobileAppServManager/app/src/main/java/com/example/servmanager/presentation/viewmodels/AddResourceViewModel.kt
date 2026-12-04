package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.usecase.RegisterNewServerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AddResourceTab(val title: String) {
    SERVER("New server"),
    GROUP("New group")
}

data class AddResourceUiState(
    val selectedTab: AddResourceTab = AddResourceTab.SERVER,
    // Поля сервера
    val serverName: String = "",
    val serverIp: String = "",
    val serverOs: String = "",
    val selectedOsType: String = "Linux",
    val availableGroups: List<ServerGroup> = emptyList(),
    val selectedGroupId: String? = null,
    // Поля группы
    val groupName: String = "",
    // Общее состояние
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val createdServer: com.example.servmanager.domain.models.Server? = null,
)

sealed interface AddResourceIntent {
    data class TabSelected(val tab: AddResourceTab) : AddResourceIntent
    data class ServerNameChanged(val value: String) : AddResourceIntent
    data class ServerIpChanged(val value: String) : AddResourceIntent
    data class ServerOsChanged(val value: String) : AddResourceIntent
    data class OsTypeSelected(val osType: String) : AddResourceIntent
    data class GroupSelected(val groupId: String?) : AddResourceIntent
    data class GroupNameChanged(val value: String) : AddResourceIntent
    data object SubmitClicked : AddResourceIntent
    data object BackClicked : AddResourceIntent
    data object PairingDialogDoneClicked : AddResourceIntent
}

sealed interface AddResourceEffect {
    data object NavigateBack : AddResourceEffect
}

@HiltViewModel
class AddResourceViewModel @Inject constructor(
    private val registerNewServerUseCase: RegisterNewServerUseCase,
    private val serverRepository: ServerRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AddResourceUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AddResourceEffect>()
    val effect = _effect.asSharedFlow()

    init {
        loadGroups()
    }

    private fun loadGroups() {
        viewModelScope.launch {
            when (val res = serverRepository.getGroups()) {
                is DomainResult.Success -> {
                    _state.update { it.copy(availableGroups = res.data) }
                }
                is DomainResult.Error -> Unit
            }
        }
    }

    fun onIntent(intent: AddResourceIntent) {
        when (intent) {
            is AddResourceIntent.TabSelected -> {
                _state.update { it.copy(selectedTab = intent.tab, errorMessage = null) }
            }
            is AddResourceIntent.ServerNameChanged -> {
                _state.update { it.copy(serverName = intent.value, errorMessage = null) }
            }
            is AddResourceIntent.ServerIpChanged -> {
                _state.update { it.copy(serverIp = intent.value, errorMessage = null) }
            }
            is AddResourceIntent.ServerOsChanged -> {
                _state.update { it.copy(serverOs = intent.value, errorMessage = null) }
            }
            is AddResourceIntent.OsTypeSelected -> {
                _state.update { it.copy(selectedOsType = intent.osType, errorMessage = null) }
            }
            is AddResourceIntent.GroupSelected -> {
                _state.update { it.copy(selectedGroupId = intent.groupId) }
            }
            is AddResourceIntent.GroupNameChanged -> {
                _state.update { it.copy(groupName = intent.value, errorMessage = null) }
            }
            AddResourceIntent.SubmitClicked -> {
                if (_state.value.selectedTab == AddResourceTab.SERVER) {
                    submitServer()
                } else {
                    submitGroup()
                }
            }
            AddResourceIntent.BackClicked -> {
                viewModelScope.launch { _effect.emit(AddResourceEffect.NavigateBack) }
            }
            AddResourceIntent.PairingDialogDoneClicked -> {
                _state.update { it.copy(createdServer = null) }
                viewModelScope.launch { _effect.emit(AddResourceEffect.NavigateBack) }
            }
        }
    }

    private fun submitServer() {
        val current = _state.value
        if (current.isSubmitting) return

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, errorMessage = null) }

            val result = registerNewServerUseCase(
                name = current.serverName,
                ip = current.serverIp,
                os = current.serverOs.ifBlank { current.selectedOsType },
                osType = current.selectedOsType
            )

            when (result) {
                is DomainResult.Success -> {
                    val createdServer = result.data
                    val targetGroupId = current.selectedGroupId
                    if (!targetGroupId.isNullOrBlank()) {
                        serverRepository.assignServerToGroup(createdServer.id, targetGroupId)
                    }
                    _state.update { it.copy(isSubmitting = false, createdServer = createdServer) }
                    _effect.emit(AddResourceEffect.NavigateBack)
                }
                is DomainResult.Error -> {
                    val msg = when (val err = result.error) {
                        is DomainError.ValidationError -> err.message
                        DomainError.NetworkUnavailable -> "Нет подключения к сети"
                        else -> "Не удалось добавить сервер"
                    }
                    _state.update { it.copy(isSubmitting = false, errorMessage = msg) }
                }
            }
        }
    }

    private fun submitGroup() {
        val current = _state.value
        if (current.isSubmitting) return

        val cleanName = current.groupName.trim()
        if (cleanName.isEmpty()) {
            _state.update { it.copy(errorMessage = "Укажите название группы") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, errorMessage = null) }

            when (val result = serverRepository.createGroup(cleanName)) {
                is DomainResult.Success -> {
                    val createdServer = result.data
                    val targetGroupId = current.selectedGroupId
                    if (!targetGroupId.isNullOrBlank()) {
                        val linkRes = serverRepository.assignServerToGroup(createdServer.id, targetGroupId)
                        if (linkRes is DomainResult.Error) {
                            _state.update {
                                it.copy(
                                    isSubmitting = false,
                                    errorMessage = "Сервер создан, но не удалось добавить в группу"
                                )
                            }
                            return@launch
                        }
                    }
                    _state.update { it.copy(isSubmitting = false) }
                    _effect.emit(AddResourceEffect.NavigateBack)
                }
                is DomainResult.Error -> {
                    val msg = if (result.error is DomainError.NetworkUnavailable) {
                        "Нет подключения к сети"
                    } else {
                        "Не удалось создать группу"
                    }
                    _state.update { it.copy(isSubmitting = false, errorMessage = msg) }
                }
            }
        }
    }
}