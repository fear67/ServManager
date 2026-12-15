package com.example.servmanager.viewmodelstests

import app.cash.turbine.test
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.repository.AuthRepository
import com.example.servmanager.domain.repository.SessionStorage
import com.example.servmanager.presentation.viewmodels.SettingsEffect
import com.example.servmanager.presentation.viewmodels.SettingsIntent
import com.example.servmanager.presentation.viewmodels.SettingsViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `смена языка сохраняет код в SessionStorage и отправляет эффект пересоздания экрана`() = runTest {
        val authRepo = mockk<AuthRepository>(relaxed = true)
        val sessionStorage = mockk<SessionStorage>(relaxed = true)
        every { authRepo.getCachedTotpEnabled() } returns false
        every { sessionStorage.getAppLanguage() } returns "system"
        coEvery { authRepo.getCachedUser() } returns Profile("u1", false, "Admin")
        coEvery { authRepo.getCurrentUser() } returns DomainResult.Success(Profile("u1", false, "Admin"))
        coEvery { authRepo.isTotpEnabled() } returns Result.success(false)

        val viewModel = SettingsViewModel(authRepo, sessionStorage)
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.onIntent(SettingsIntent.LanguageSelected("ru"))
            assertEquals("ru", viewModel.state.value.selectedLanguage)
            assertEquals(SettingsEffect.RecreateActivity, awaitItem())
        }
        coVerify(exactly = 1) { sessionStorage.setAppLanguage("ru") }
    }

    @Test
    fun `выход из аккаунта очищает сессию и переводит на экран входа`() = runTest {
        val authRepo = mockk<AuthRepository>(relaxed = true)
        val sessionStorage = mockk<SessionStorage>(relaxed = true)
        every { authRepo.getCachedTotpEnabled() } returns false
        every { sessionStorage.getAppLanguage() } returns "en"
        coEvery { authRepo.getCachedUser() } returns null
        coEvery { authRepo.getCurrentUser() } returns DomainResult.Success(null)
        coEvery { authRepo.isTotpEnabled() } returns Result.success(false)
        coEvery { authRepo.logout() } returns DomainResult.Success(Unit)

        val viewModel = SettingsViewModel(authRepo, sessionStorage)
        advanceUntilIdle()

        viewModel.effect.test {
            viewModel.onIntent(SettingsIntent.LogoutClicked)
            advanceUntilIdle()
            assertEquals(SettingsEffect.NavigateToLogin, awaitItem())
        }
        coVerify(exactly = 1) { authRepo.logout() }
    }
}