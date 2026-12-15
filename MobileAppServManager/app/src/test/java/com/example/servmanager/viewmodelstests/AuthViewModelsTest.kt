package com.example.servmanager.viewmodelstests

import app.cash.turbine.test
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.repository.AuthRepository
import com.example.servmanager.domain.usecase.AuthenticateUserUseCase
import com.example.servmanager.presentation.viewmodels.LoginEffect
import com.example.servmanager.presentation.viewmodels.LoginIntent
import com.example.servmanager.presentation.viewmodels.LoginViewModel
import com.example.servmanager.presentation.viewmodels.RegisterIntent
import com.example.servmanager.presentation.viewmodels.RegisterViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // --- 1. LoginViewModel ---
    @Test
    fun `успешный вход без 2FA завершает сессию и переводит на список серверов`() = runTest {
        val useCase = mockk<AuthenticateUserUseCase>()
        val repo = mockk<AuthRepository>(relaxed = true)
        val profile = Profile(id = "u1", enable_push = true, login = "Admin")

        coEvery { useCase(password = "pass1234", email = "ops@company.com") } returns DomainResult.Success(profile)
        coEvery { repo.getVerifiedTotpFactorId() } returns Result.success(null)

        val viewModel = LoginViewModel(useCase, repo)
        viewModel.onIntent(LoginIntent.EmailChanged("ops@company.com"))
        viewModel.onIntent(LoginIntent.PasswordChanged("pass1234"))

        viewModel.effect.test {
            viewModel.onIntent(LoginIntent.SubmitLogin)
            advanceUntilIdle()
            assertEquals(LoginEffect.NavigateToServers, awaitItem())
        }
        coVerify(exactly = 1) { repo.markSessionComplete() }
    }

    @Test
    fun `ошибка авторизации записывает сообщение об ошибке в состояние LoginViewModel`() = runTest {
        val useCase = mockk<AuthenticateUserUseCase>()
        val repo = mockk<AuthRepository>()

        coEvery { useCase(password = "wrong", email = "ops@company.com") } returns DomainResult.Error(DomainError.InvalidCredentials)

        val viewModel = LoginViewModel(useCase, repo)
        viewModel.onIntent(LoginIntent.EmailChanged("ops@company.com"))
        viewModel.onIntent(LoginIntent.PasswordChanged("wrong"))
        viewModel.onIntent(LoginIntent.SubmitLogin)
        advanceUntilIdle()

        assertEquals("Неверный email или пароль", viewModel.state.value.errorMessage)
    }

    // --- 2. RegisterViewModel ---
    @Test
    fun `регистрация отклоняет несовпадающие пароли без вызова репозитория`() = runTest {
        val repo = mockk<AuthRepository>()
        val viewModel = RegisterViewModel(repo)

        viewModel.onIntent(RegisterIntent.LoginChanged("admin"))
        viewModel.onIntent(RegisterIntent.EmailChanged("admin@mail.ru"))
        viewModel.onIntent(RegisterIntent.PasswordChanged("12345678"))
        viewModel.onIntent(RegisterIntent.ConfirmPasswordChanged("87654321"))
        viewModel.onIntent(RegisterIntent.SubmitRegister)

        assertEquals("Пароли не совпадают", viewModel.state.value.errorMessage)
        coVerify(exactly = 0) { repo.register(any(), any(), any()) }
    }

    @Test
    fun `успешная регистрация с 2FA сохраняет секретный URI для отображения диалога`() = runTest {
        val repo = mockk<AuthRepository>(relaxed = true)
        coEvery { repo.register("admin@mail.ru", "12345678", "admin") } returns
                DomainResult.Success("otpauth://totp/ServManager?secret=JBSWY3DPEHPK3PXP")

        val viewModel = RegisterViewModel(repo)
        viewModel.onIntent(RegisterIntent.LoginChanged("admin"))
        viewModel.onIntent(RegisterIntent.EmailChanged("admin@mail.ru"))
        viewModel.onIntent(RegisterIntent.PasswordChanged("12345678"))
        viewModel.onIntent(RegisterIntent.ConfirmPasswordChanged("12345678"))
        viewModel.onIntent(RegisterIntent.SubmitRegister)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.totpSecretUri?.contains("JBSWY3DPEHPK3PXP") == true)
    }
}