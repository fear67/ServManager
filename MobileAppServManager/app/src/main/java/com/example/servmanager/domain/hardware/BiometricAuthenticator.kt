package com.example.servmanager.domain.hardware

/**
 * Контракт взаимодействия с аппаратным биометрическим датчиком устройства.
 * Изолирует слой бизнес-логики и представления от Android Biometric API.
 */
interface BiometricAuthenticator {

    /**
     * Проверяет, доступна ли биометрическая аутентификация или PIN/пароль устройства.
     *
     * @param hostContext Контекст текущей активности.
     */
    fun canAuthenticate(hostContext: Any): Boolean

    /**
     * Запускает системный диалог биометрической проверки.
     *
     * @param hostContext Контекст текущей активности.
     * @param title Заголовок диалога.
     * @param subtitle Подзаголовок с описанием операции.
     * @param onSuccess Колбэк успешного подтверждения личности.
     * @param onError Колбэк при отмене или ошибке датчика.
     */
    fun authenticate(
        hostContext: Any,
        title: String = "Быстрый вход в ServManager",
        subtitle: String = "Подтвердите личность с помощью отпечатка пальца",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    )
}