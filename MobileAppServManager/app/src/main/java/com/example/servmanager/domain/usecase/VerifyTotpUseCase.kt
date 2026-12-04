package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyTotpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(code: String): DomainResult<Unit> {
        if (code.length != 6 || !code.all { it.isDigit() }) {
            return DomainResult.Error(DomainError.ValidationError("Введите 6-значный код"))
        }

        val factorId = authRepository.getVerifiedTotpFactorId().getOrNull()
            ?: return DomainResult.Error(DomainError.UnknownError("2FA фактор не найден"))

        return authRepository.confirmTotpEnrollment(factorId, code).fold(
            onSuccess = { DomainResult.Success(Unit) },
            onFailure = { DomainResult.Error(DomainError.InvalidTotpCode) }
        )
    }
}