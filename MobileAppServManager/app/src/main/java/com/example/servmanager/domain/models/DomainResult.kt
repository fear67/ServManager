package com.example.servmanager.domain.models

sealed interface DomainResult<out T> {
    data class Success<T>(val data: T) : DomainResult<T>
    data class Error(val error: DomainError) : DomainResult<Nothing>
}

sealed interface DomainError {
    // Ошибки авторизации и безопасности
    data object InvalidCredentials : DomainError
    data object InvalidTotpCode : DomainError
    data object TotpAttemptsExceeded : DomainError
    data object BiometricNotVerified : DomainError
    data object Unauthorized : DomainError

    // Ошибки валидации ввода
    data class ValidationError(val message: String) : DomainError
    data object DangerousCommandDetected : DomainError

    // Сетевые и системные ошибки
    data object NetworkUnavailable : DomainError
    data object ServerNotFound : DomainError
    data class UnknownError(val cause: String? = null) : DomainError
}