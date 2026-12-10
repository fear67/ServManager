package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val login: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val totpSecretUri: String? = null,
    val showEmailConfirmationDialog: Boolean = false
)

sealed interface RegisterIntent {
    data class LoginChanged(val value: String) : RegisterIntent
    data class EmailChanged(val value: String) : RegisterIntent
    data class PasswordChanged(val value: String) : RegisterIntent
    data class ConfirmPasswordChanged(val value: String) : RegisterIntent
    data object TogglePasswordVisibility : RegisterIntent
    data object SubmitRegister : RegisterIntent
    data object ProceedToTwoFactor : RegisterIntent
    data object BackToLoginClicked : RegisterIntent
    data object ConfirmEmailDialogOkClicked : RegisterIntent
}

sealed interface RegisterEffect {
    data object NavigateToServers : RegisterEffect
    data object NavigateBackToLogin : RegisterEffect
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<RegisterEffect>()
    val effect = _effect.asSharedFlow()

    fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.LoginChanged -> _state.update { it.copy(login = intent.value, errorMessage = null) }
            is RegisterIntent.EmailChanged -> _state.update { it.copy(email = intent.value, errorMessage = null) }
            is RegisterIntent.PasswordChanged -> _state.update { it.copy(password = intent.value, errorMessage = null) }
            is RegisterIntent.ConfirmPasswordChanged -> _state.update { it.copy(confirmPassword = intent.value, errorMessage = null) }
            RegisterIntent.TogglePasswordVisibility -> _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            RegisterIntent.SubmitRegister -> register()
            RegisterIntent.ProceedToTwoFactor -> {
                _state.update { it.copy(totpSecretUri = null) }
                authRepository.markSessionComplete()
                viewModelScope.launch { _effect.emit(RegisterEffect.NavigateToServers) }
            }
            RegisterIntent.BackToLoginClicked -> {
                viewModelScope.launch { _effect.emit(RegisterEffect.NavigateBackToLogin) }
            }
            RegisterIntent.ConfirmEmailDialogOkClicked -> {
                _state.update { it.copy(showEmailConfirmationDialog = false) }
                viewModelScope.launch { _effect.emit(RegisterEffect.NavigateBackToLogin) }
            }
        }
    }

    private fun register() {
        val current = _state.value
        if (current.isLoading) return

        val cleanLogin = current.login.trim()
        val cleanEmail = current.email.trim()

        if (cleanLogin.isEmpty()) {
            _state.update { it.copy(errorMessage = "Укажите имя пользователя") }
            return
        }
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            _state.update { it.copy(errorMessage = "Укажите корректный email") }
            return
        }
        if (current.password.length < 8) {
            _state.update { it.copy(errorMessage = "Пароль должен содержать минимум 8 символов") }
            return
        }
        if (current.password != current.confirmPassword) {
            _state.update { it.copy(errorMessage = "Пароли не совпадают") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            when (val res = authRepository.register(cleanEmail, current.password, cleanLogin)) {
                is DomainResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    when {
                        res.data == "CONFIRM_EMAIL_SENT" -> {
                            _state.update { it.copy(showEmailConfirmationDialog = true) }
                        }
                        res.data.isNotBlank() -> {
                            _state.update { it.copy(totpSecretUri = res.data) }
                        }
                        else -> {
                            authRepository.markSessionComplete()
                            _effect.emit(RegisterEffect.NavigateToServers)
                        }
                    }
                }
                is DomainResult.Error -> {
                    val msg = when (val err = res.error) {
                        DomainError.NetworkUnavailable -> "Нет подключения к сети"
                        is DomainError.UnknownError -> err.cause ?: "Ошибка регистрации"
                        else -> "Не удалось создать аккаунт"
                    }
                    _state.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            }
        }
    }
}
