package com.example.servmanager

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.repository.AuthRepository
import com.example.servmanager.domain.usecase.AuthenticateUserUseCase
import com.example.servmanager.domain.usecase.VerifyTotpUseCase
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test

class VerifyTotpUseCaseTest {
    private class FakeAuthRepository(
        var loginResult: Result<Profile> = Result.success(Profile("1", false, "admin")),
        var totpResult: Result<Unit> = Result.success(Unit)
    ) : AuthRepository {
        override suspend fun login(email: String, password: String) = loginResult
        override suspend fun verifyTotp(code: String) = totpResult
        override suspend fun loginWithQrToken(qrToken: String) = loginResult
        override suspend fun getCurrentUser() = Result.success(null)
        override suspend fun updatePushSettings(enabled: Boolean) = Result.success(Unit)
        override suspend fun logout() = Result.success(Unit)
    }

    @Test
    fun `Если код состоит не из 6 чисел - ошибка`() = runTest {
        val useCase = VerifyTotpUseCase(FakeAuthRepository())

        val resultShort = useCase("12345")
        val resultLetters = useCase("12345a")

        assertTrue((resultShort as DomainResult.Error).error is DomainError.ValidationError)
        assertTrue((resultLetters as DomainResult.Error).error is DomainError.ValidationError)
    }

    @Test
    fun `Возврат Success если код из 6 чисел`() = runTest {
        val useCase = VerifyTotpUseCase(FakeAuthRepository())

        val result = useCase("524316")

        assertEquals(DomainResult.Success(Unit), result)
    }
}