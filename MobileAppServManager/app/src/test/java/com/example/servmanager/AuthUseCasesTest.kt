package com.example.servmanager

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

    //фейковый репозиторий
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
    fun `Если пароль или почта пустая результат аутентификации ValidationError`() = runTest {
        val useCase = AuthenticateUserUseCase(FakeAuthRepository())

        val result = useCase(email = "   ", password = "123")

        assertTrue(result is DomainResult.Error)
        assertTrue((result as DomainResult.Error).error is DomainError.ValidationError)
    }

    @Test
    fun `При корректных данных возврат Success`() = runTest {
        val expectedProfile = Profile("usr-1", true, "admin_belov")
        val repo = FakeAuthRepository(loginResult = Result.success(expectedProfile))
        val useCase = AuthenticateUserUseCase(repo)

        val result = useCase(email = "test@mail.ru", password = "SecretPassword123")

        assertEquals(DomainResult.Success(expectedProfile), result)
    }

    @Test
    fun `authenticate returns InvalidCredentials when repository fails`() = runTest {
        val repo = FakeAuthRepository(loginResult = Result.failure(Exception("401")))
        val useCase = AuthenticateUserUseCase(repo)

        val result = useCase(email = "test@mail.ru", password = "wrong")

        assertEquals(DomainResult.Error(DomainError.InvalidCredentials), result)
    }
}
