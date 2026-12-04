package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TwoFactorUiState(
    val code: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isEnrollmentMode: Boolean = false,
    val totpSecret: String = "",
    val totpUri: String = ""
)

sealed interface TwoFactorIntent {
    data class CodeChanged(val value: String) : TwoFactorIntent
    data object SubmitCode : TwoFactorIntent
}

sealed interface TwoFactorEffect {
    data object NavigateToServers : TwoFactorEffect
    data object NavigateBackToLogin : TwoFactorEffect
}

@HiltViewModel
class TwoFactorViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TwoFactorUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<TwoFactorEffect>()
    val effect = _effect.asSharedFlow()

    private var currentFactorId: String? = null

    init {
        prepareTotp()
    }

    private fun prepareTotp() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val existingFactorId = authRepository.getVerifiedTotpFactorId().getOrNull()
            if (existingFactorId != null) {
                currentFactorId = existingFactorId
                _state.update { it.copy(isLoading = false, isEnrollmentMode = false) }
            } else {
                authRepository.startTotpEnrollment()
                    .onSuccess { response ->
                        currentFactorId = response.id
                        _state.update {
                            it.copy(
                                isLoading = false,
                                isEnrollmentMode = true,
                                totpSecret = response.totp.secret,
                                totpUri = response.totp.uri
                            )
                        }
                    }
                    .onFailure { e ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Ошибка инициализации 2FA: ${e.message}"
                            )
                        }
                    }
            }
        }
    }

    fun onIntent(intent: TwoFactorIntent) {
        when (intent) {
            is TwoFactorIntent.CodeChanged -> {
                _state.update { it.copy(code = intent.value, errorMessage = null) }
            }
            TwoFactorIntent.SubmitCode -> verify()
        }
    }

    private fun verify() {
        val current = _state.value
        val factorId = currentFactorId
        if (factorId == null) {
            _state.update { it.copy(errorMessage = "Фактор 2FA не инициализирован") }
            return
        }
        if (current.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.confirmTotpEnrollment(factorId, current.code)
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                    _effect.emit(TwoFactorEffect.NavigateToServers)
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            code = "",
                            errorMessage = "Неверный 6-значный код"
                        )
                    }
                }
        }
    }
}