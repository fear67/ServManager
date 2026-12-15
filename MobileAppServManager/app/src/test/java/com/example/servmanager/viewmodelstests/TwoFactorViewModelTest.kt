package com.example.servmanager.viewmodelstests

import app.cash.turbine.test
import com.example.servmanager.domain.repository.AuthRepository
import com.example.servmanager.presentation.viewmodels.TwoFactorEffect
import com.example.servmanager.presentation.viewmodels.TwoFactorIntent
import com.example.servmanager.presentation.viewmodels.TwoFactorViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TwoFactorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `подтверждение валидного 6-значного кода 2FA переводит на список серверов`() = runTest {
        val authRepo = mockk<AuthRepository>()
        coEvery { authRepo.getVerifiedTotpFactorId() } returns Result.success("factor-1")
        coEvery { authRepo.confirmTotpEnrollment("factor-1", "123456") } returns Result.success(Unit)

        val viewModel = TwoFactorViewModel(authRepo)
        advanceUntilIdle()

        viewModel.onIntent(TwoFactorIntent.CodeChanged("123456"))

        viewModel.effect.test {
            viewModel.onIntent(TwoFactorIntent.SubmitCode)
            advanceUntilIdle()
            assertEquals(TwoFactorEffect.NavigateToServers, awaitItem())
        }
    }

    @Test
    fun `ошибка проверки кода 2FA очищает поле и устанавливает сообщение об ошибке`() = runTest {
        val authRepo = mockk<AuthRepository>()
        coEvery { authRepo.getVerifiedTotpFactorId() } returns Result.success("factor-1")
        coEvery { authRepo.confirmTotpEnrollment("factor-1", "000000") } returns Result.failure(Exception("Invalid"))

        val viewModel = TwoFactorViewModel(authRepo)
        advanceUntilIdle()

        viewModel.onIntent(TwoFactorIntent.CodeChanged("000000"))
        viewModel.onIntent(TwoFactorIntent.SubmitCode)
        advanceUntilIdle()

        assertEquals("", viewModel.state.value.code)
        assertEquals("Неверный 6-значный код", viewModel.state.value.errorMessage)
    }
}