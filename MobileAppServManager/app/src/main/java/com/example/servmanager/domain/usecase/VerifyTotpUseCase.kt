package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyTotpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    private var failedAttempts = 0
    private val maxAttempts = 3

    suspend operator fun invoke(code: String): DomainResult<Unit> {
        val cleanCode = code.trim()

        if (cleanCode.length != 6 || !cleanCode.all { it.isDigit() }) {
            return DomainResult.Error(DomainError.ValidationError("Код должен состоять из 6 цифр"))
        }

        val result = authRepository.verifyTotp(cleanCode)
        return when (result) {
            is DomainResult.Success -> {
                failedAttempts = 0
                DomainResult.Success(Unit)
            }
            is DomainResult.Error -> {
                if (result.error is DomainError.InvalidTotpCode) {
                    failedAttempts++
                    if (failedAttempts >= maxAttempts) {
                        failedAttempts = 0
                        authRepository.logout()
                        return DomainResult.Error(DomainError.TotpAttemptsExceeded)
                    }
                }
                result
            }
        }
    }

    fun resetAttempts() {
        failedAttempts = 0
    }
}