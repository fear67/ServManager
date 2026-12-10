package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.usecase.AuthenticateUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.servmanager.domain.repository.AuthRepository
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface LoginIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object TogglePasswordVisibility : LoginIntent
    data object SubmitLogin : LoginIntent
    data object ForgotPasswordClicked : LoginIntent
    data object RegisterClicked : LoginIntent
}

sealed interface LoginEffect {
    data object NavigateToTwoFactor : LoginEffect
    data object NavigateToServers : LoginEffect
    data object NavigateToForgotPassword : LoginEffect
    data object NavigateToRegister : LoginEffect
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authenticateUserUseCase: AuthenticateUserUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<LoginEffect>()
    val effect = _effect.asSharedFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> {
                _state.update { it.copy(email = intent.value, errorMessage = null) }
            }
            is LoginIntent.PasswordChanged -> {
                _state.update { it.copy(password = intent.value, errorMessage = null) }
            }
            LoginIntent.TogglePasswordVisibility -> {
                _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            LoginIntent.SubmitLogin -> login()
            LoginIntent.ForgotPasswordClicked -> {
                viewModelScope.launch { _effect.emit(LoginEffect.NavigateToForgotPassword) }
            }
            LoginIntent.RegisterClicked -> viewModelScope.launch { _effect.emit(LoginEffect.NavigateToRegister) }
        }
    }

    private fun login() {
        val current = _state.value
        if (current.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = authenticateUserUseCase(password = current.password, email = current.email)) {
                is DomainResult.Success -> {
                    authRepository.getVerifiedTotpFactorId()
                        .onSuccess { factorId ->
                            _state.update { it.copy(isLoading = false) }
                            if (factorId != null) {
                                _effect.emit(LoginEffect.NavigateToTwoFactor)
                            } else {
                                authRepository.markSessionComplete()
                                _effect.emit(LoginEffect.NavigateToServers)
                            }
                        }
                        .onFailure {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = "Ошибка проверки статуса 2FA"
                                )
                            }
                        }
                }
                is DomainResult.Error -> {
                    val message = when (val err = result.error) {
                        is DomainError.ValidationError -> err.message
                        DomainError.InvalidCredentials -> "Неверный email или пароль"
                        DomainError.NetworkUnavailable -> "Нет подключения к сети"
                        else -> "Ошибка авторизации"
                    }
                    _state.update { it.copy(isLoading = false, errorMessage = message) }
                }
            }
        }
    }
}
