package com.example.servmanager.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.repository.AuthRepository
import com.example.servmanager.domain.repository.SessionStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val profile: Profile? = null,
    val pushEnabled: Boolean = false,
    val qrToken: String? = null,
    val qrSecondsLeft: Int = 0,
    val isLoading: Boolean = true,
    val isUpdatingPush: Boolean = false,
    val errorMessage: String? = null,
    val isTotpEnabled: Boolean = false,
    val showTotpDialog: Boolean = false,
    val totpFactorId: String = "",
    val totpSecret: String = "",
    val totpUri: String = "",
    val totpCodeInput: String = "",
    val isTotpLoading: Boolean = false,
    val totpError: String? = null,
    val selectedLanguage: String = "system",
)

sealed interface SettingsIntent {
    data class PushToggled(val enabled: Boolean) : SettingsIntent
    data object GenerateQrClicked : SettingsIntent
    data object DismissQrDialog : SettingsIntent
    data object LogoutClicked : SettingsIntent
    data object StartTotpSetup : SettingsIntent
    data class TotpCodeChanged(val code: String) : SettingsIntent
    data object ConfirmTotpSetup : SettingsIntent
    data object DismissTotpDialog : SettingsIntent
    data class LanguageSelected(val langCode: String) : SettingsIntent
}

sealed interface SettingsEffect {
    data object NavigateToLogin : SettingsEffect
    data object RecreateActivity : SettingsEffect
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionStorage: SessionStorage
) : ViewModel() {
    private val _effect = MutableSharedFlow<SettingsEffect>()
    val effect = _effect.asSharedFlow()

    private var qrTimerJob: Job? = null

    private val _state = MutableStateFlow(
        SettingsUiState(
            isTotpEnabled = authRepository.getCachedTotpEnabled(),
            selectedLanguage = sessionStorage.getAppLanguage()
        )
    )
    val state = _state.asStateFlow()

    init {
        loadCachedFirstThenRemote()
    }

    private fun loadCachedFirstThenRemote() {
        viewModelScope.launch {
            // 1. Мгновенно подставляем профиль из Room без ожидания сети
            val cachedUser = authRepository.getCachedUser()
            if (cachedUser != null) {
                _state.update {
                    it.copy(
                        profile = cachedUser,
                        pushEnabled = cachedUser.enable_push,
                        isLoading = false
                    )
                }
            }

            // 2. Обновляем профиль из Supabase в фоне
            when (val res = authRepository.getCurrentUser()) {
                is DomainResult.Success -> {
                    val user = res.data
                    _state.update {
                        it.copy(
                            profile = user,
                            pushEnabled = user?.enable_push ?: false,
                            isLoading = false
                        )
                    }
                }
                is DomainResult.Error -> {
                    _state.update { it.copy(isLoading = false) }
                }
            }
        }

        // 3. Обновляем статус 2FA из сети (бейдж уже показывает актуальное состояние из кэша)
        viewModelScope.launch {
            authRepository.isTotpEnabled().onSuccess { enabled ->
                _state.update { it.copy(isTotpEnabled = enabled) }
            }
        }
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.PushToggled -> togglePush(intent.enabled)
            SettingsIntent.GenerateQrClicked -> generateQrToken()
            SettingsIntent.DismissQrDialog -> {
                qrTimerJob?.cancel()
                _state.update { it.copy(qrToken = null, qrSecondsLeft = 0) }
            }
            SettingsIntent.LogoutClicked -> logout()
            SettingsIntent.StartTotpSetup -> onStartTotpSetup()
            is SettingsIntent.TotpCodeChanged -> onTotpCodeChange(intent.code)
            SettingsIntent.ConfirmTotpSetup -> onConfirmTotpSetup()
            SettingsIntent.DismissTotpDialog -> onDismissTotpDialog()
            is SettingsIntent.LanguageSelected -> {
                if (_state.value.selectedLanguage != intent.langCode) {
                    sessionStorage.setAppLanguage(intent.langCode)
                    _state.update { it.copy(selectedLanguage = intent.langCode) }
                    viewModelScope.launch { _effect.emit(SettingsEffect.RecreateActivity) }
                }
            }
        }
    }

    private fun togglePush(enabled: Boolean) {
        if (_state.value.isUpdatingPush) return
        val previous = _state.value.pushEnabled

        viewModelScope.launch {
            _state.update { it.copy(pushEnabled = enabled, isUpdatingPush = true, errorMessage = null) }
            when (val res = authRepository.updatePushSettings(enabled)) {
                is DomainResult.Success -> {
                    _state.update { it.copy(isUpdatingPush = false) }
                }
                is DomainResult.Error -> {
                    val msg = if (res.error is DomainError.NetworkUnavailable) {
                        "Нет подключения к сети"
                    } else {
                        "Не удалось обновить настройки уведомлений"
                    }
                    _state.update {
                        it.copy(pushEnabled = previous, isUpdatingPush = false, errorMessage = msg)
                    }
                }
            }
        }
    }

    private fun generateQrToken() {
        viewModelScope.launch {
            when (val res = authRepository.generateQrSessionToken()) {
                is DomainResult.Success -> {
                    qrTimerJob?.cancel()
                    _state.update { it.copy(qrToken = res.data, qrSecondsLeft = 30, errorMessage = null) }
                    qrTimerJob = viewModelScope.launch {
                        for (sec in 29 downTo 0) {
                            delay(1000L)
                            _state.update { it.copy(qrSecondsLeft = sec) }
                        }
                        _state.update { it.copy(qrToken = null, qrSecondsLeft = 0) }
                    }
                }
                is DomainResult.Error -> {
                    _state.update { it.copy(errorMessage = "Не удалось сгенерировать токен сессии") }
                }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            qrTimerJob?.cancel()
            authRepository.logout()
            _effect.emit(SettingsEffect.NavigateToLogin)
        }
    }

    private fun checkTotpStatus() {
        viewModelScope.launch {
            authRepository.isTotpEnabled().onSuccess { enabled ->
                _state.update { it.copy(isTotpEnabled = enabled) }
            }
        }
    }

    fun onStartTotpSetup() {
        viewModelScope.launch {
            _state.update { it.copy(isTotpLoading = true, totpError = null) }
            authRepository.startTotpEnrollment()
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            isTotpLoading = false,
                            showTotpDialog = true,
                            totpFactorId = response.id,
                            totpSecret = response.totp.secret,
                            totpUri = response.totp.uri,
                            totpCodeInput = ""
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isTotpLoading = false,
                            errorMessage = e.message ?: "Ошибка создания 2FA"
                        )
                    }
                }
        }
    }

    fun onTotpCodeChange(code: String) {
        if (code.length <= 6 && code.all { it.isDigit() }) {
            _state.update { it.copy(totpCodeInput = code, totpError = null) }
        }
    }

    fun onConfirmTotpSetup() {
        val currentState = _state.value
        if (currentState.totpCodeInput.length != 6) {
            _state.update { it.copy(totpError = "Введите 6-значный код") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isTotpLoading = true, totpError = null) }
            authRepository.confirmTotpEnrollment(currentState.totpFactorId, currentState.totpCodeInput)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isTotpLoading = false,
                            showTotpDialog = false,
                            isTotpEnabled = true,
                            totpCodeInput = ""
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            isTotpLoading = false,
                            totpError = "Неверный код. Попробуйте ещё раз"
                        )
                    }
                }
        }
    }

    fun onDismissTotpDialog() {
        _state.update { it.copy(showTotpDialog = false, totpError = null) }
    }
}