package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.usecase.VerifyTotpUseCase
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
    val errorMessage: String? = null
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
    private val verifyTotpUseCase: VerifyTotpUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TwoFactorUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<TwoFactorEffect>()
    val effect = _effect.asSharedFlow()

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
        if (current.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = verifyTotpUseCase(current.code)) {
                is DomainResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _effect.emit(TwoFactorEffect.NavigateToServers)
                }
                is DomainResult.Error -> {
                    when (val err = result.error) {
                        DomainError.TotpAttemptsExceeded -> {
                            _state.update { it.copy(isLoading = false) }
                            _effect.emit(TwoFactorEffect.NavigateBackToLogin)
                        }
                        DomainError.InvalidTotpCode -> {
                            _state.update {
                                it.copy(isLoading = false, code = "", errorMessage = "Неверный 6-значный код")
                            }
                        }
                        is DomainError.ValidationError -> {
                            _state.update { it.copy(isLoading = false, errorMessage = err.message) }
                        }
                        else -> {
                            _state.update { it.copy(isLoading = false, errorMessage = "Ошибка проверки кода") }
                        }
                    }
                }
            }
        }
    }
}