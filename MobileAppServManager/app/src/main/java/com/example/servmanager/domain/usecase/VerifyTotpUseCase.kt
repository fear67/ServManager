package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyTotpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(code: String): DomainResult<Unit> {
        val cleanCode = code.trim()

        if (cleanCode.length != 6 || !cleanCode.all { it.isDigit() }) {
            return DomainResult.Error(DomainError.ValidationError("Код должен состоять из 6 цифр"))
        }

        return authRepository.verifyTotp(cleanCode).fold(
            onSuccess = { DomainResult.Success(Unit) },
            onFailure = { DomainResult.Error(DomainError.InvalidTotpCode) }
        )
    }
}