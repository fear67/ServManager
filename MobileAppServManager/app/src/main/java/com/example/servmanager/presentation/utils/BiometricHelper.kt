package com.example.servmanager.presentation.utils


import android.content.Context
import com.example.servmanager.domain.hardware.BiometricAuthenticator
import com.example.servmanager.domain.hardware.BiometricAuthenticatorImpl

/**
 * UI-адаптер поверх интерфейса [BiometricAuthenticator] для Compose-экранов.
 */
object BiometricHelper {

    private val authenticator: BiometricAuthenticator = BiometricAuthenticatorImpl()

    fun canAuthenticate(context: Context): Boolean {
        return authenticator.canAuthenticate(context)
    }

    fun showPrompt(
        context: Context,
        title: String = "Быстрый вход в ServManager",
        subtitle: String = "Подтвердите личность с помощью отпечатка пальца",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        authenticator.authenticate(
            hostContext = context,
            title = title,
            subtitle = subtitle,
            onSuccess = onSuccess,
            onError = onError
        )
    }
}