package com.example.servmanager.usecasetests

import com.example.servmanager.data.remote.dto.EnrollTotpResponseDto
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.repository.AuthRepository
import com.example.servmanager.domain.usecase.AuthenticateUserUseCase
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AuthUseCasesTest {

    private class FakeAuthRepository(
        var loginResult: DomainResult<Profile> = DomainResult.Success(
            Profile(id = "1", enable_push = false, login = "admin")
        ),
        var totpResult: DomainResult<Unit> = DomainResult.Success(Unit)
    ) : AuthRepository {
        override suspend fun login(email: String, password: String): DomainResult<Profile> = loginResult
        override suspend fun verifyTotp(code: String): DomainResult<Unit> = totpResult
        override suspend fun loginWithQrToken(qrToken: String): DomainResult<Profile> = loginResult
        override suspend fun getCurrentUser(): DomainResult<Profile?> = DomainResult.Success(null)
        override suspend fun updatePushSettings(enabled: Boolean): DomainResult<Unit> = DomainResult.Success(Unit)
        override suspend fun logout(): DomainResult<Unit> = DomainResult.Success(Unit)
        override suspend fun register(email: String, password: String, login: String): DomainResult<String> =
            DomainResult.Success("1")
        override suspend fun generateQrSessionToken(): DomainResult<String> = DomainResult.Success("qr")
        override suspend fun startTotpEnrollment(): Result<EnrollTotpResponseDto> =
            Result.failure(NotImplementedError())
        override suspend fun confirmTotpEnrollment(factorId: String, code: String): Result<Unit> =
            Result.success(Unit)
        override suspend fun isTotpEnabled(): Result<Boolean> = Result.success(true)
        override suspend fun getVerifiedTotpFactorId(): Result<String?> = Result.success("factor-1")
        override suspend fun getCachedUser(): Profile? = null
        override fun getCachedTotpEnabled(): Boolean = false
        override fun markSessionComplete() {}
    }

    @Test
    fun `authenticate returns ValidationError when email or password is blank`() = runTest {
        val useCase = AuthenticateUserUseCase(FakeAuthRepository())

        val result = useCase(email = "   ", password = "123")

        assertTrue(result is DomainResult.Error)
        assertTrue((result as DomainResult.Error).error is DomainError.ValidationError)
    }

    @Test
    fun `authenticate returns Success on valid credentials`() = runTest {
        val expectedProfile = Profile(id = "usr-1", enable_push = true, login = "admin_belov")
        val repo = FakeAuthRepository(loginResult = DomainResult.Success(expectedProfile))
        val useCase = AuthenticateUserUseCase(repo)

        val result = useCase(email = "test@mail.ru", password = "SecretPassword123")

        assertEquals(DomainResult.Success(expectedProfile), result)
    }

    @Test
    fun `authenticate returns InvalidCredentials when repository fails`() = runTest {
        val repo = FakeAuthRepository(loginResult = DomainResult.Error(DomainError.InvalidCredentials))
        val useCase = AuthenticateUserUseCase(repo)

        val result = useCase(email = "test@mail.ru", password = "wrong")

        assertEquals(DomainResult.Error(DomainError.InvalidCredentials), result)
    }
}