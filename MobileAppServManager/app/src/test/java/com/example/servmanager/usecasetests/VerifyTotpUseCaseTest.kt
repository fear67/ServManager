package com.example.servmanager.usecasetests

import com.example.servmanager.data.remote.dto.EnrollTotpResponseDto
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.repository.AuthRepository
import com.example.servmanager.domain.usecase.VerifyTotpUseCase
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test

class VerifyTotpUseCaseTest {

    private class FakeAuthRepository(
        var confirmResult: Result<Unit> = Result.success(Unit),
        var factorIdResult: Result<String?> = Result.success("factor-1")
    ) : AuthRepository {
        override suspend fun login(email: String, password: String): DomainResult<Profile> =
            DomainResult.Success(Profile(id = "1", enable_push = false, login = "admin"))
        override suspend fun verifyTotp(code: String): DomainResult<Unit> = DomainResult.Success(Unit)
        override suspend fun loginWithQrToken(qrToken: String): DomainResult<Profile> =
            DomainResult.Success(Profile(id = "1", enable_push = false, login = "admin"))
        override suspend fun getCurrentUser(): DomainResult<Profile?> = DomainResult.Success(null)
        override suspend fun updatePushSettings(enabled: Boolean): DomainResult<Unit> = DomainResult.Success(Unit)
        override suspend fun logout(): DomainResult<Unit> = DomainResult.Success(Unit)
        override suspend fun register(email: String, password: String, login: String): DomainResult<String> =
            DomainResult.Success("1")
        override suspend fun generateQrSessionToken(): DomainResult<String> = DomainResult.Success("qr")
        override suspend fun startTotpEnrollment(): Result<EnrollTotpResponseDto> =
            Result.failure(NotImplementedError())
        override suspend fun confirmTotpEnrollment(factorId: String, code: String): Result<Unit> = confirmResult
        override suspend fun isTotpEnabled(): Result<Boolean> = Result.success(true)
        override suspend fun getVerifiedTotpFactorId(): Result<String?> = factorIdResult
        override suspend fun getCachedUser(): Profile? = null
        override fun getCachedTotpEnabled(): Boolean = false
        override fun markSessionComplete() {}
    }

    @Test
    fun `verifyTotp returns ValidationError when code is not 6 digits`() = runTest {
        val useCase = VerifyTotpUseCase(FakeAuthRepository())

        val resultShort = useCase("12345")
        val resultLetters = useCase("12345a")

        assertTrue((resultShort as DomainResult.Error).error is DomainError.ValidationError)
        assertTrue((resultLetters as DomainResult.Error).error is DomainError.ValidationError)
    }

    @Test
    fun `verifyTotp returns Success when code has 6 digits`() = runTest {
        val useCase = VerifyTotpUseCase(FakeAuthRepository())

        val result = useCase("524316")

        assertEquals(DomainResult.Success(Unit), result)
    }

    @Test
    fun `verifyTotp returns InvalidTotpCode when verification fails`() = runTest {
        val repo = FakeAuthRepository(confirmResult = Result.failure(Exception("Invalid code")))
        val useCase = VerifyTotpUseCase(repo)

        val result = useCase("000000")

        assertEquals(DomainResult.Error(DomainError.InvalidTotpCode), result)
    }
}