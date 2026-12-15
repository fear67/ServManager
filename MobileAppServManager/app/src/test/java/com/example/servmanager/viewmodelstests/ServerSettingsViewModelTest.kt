package com.example.servmanager.viewmodelstests

import androidx.lifecycle.SavedStateHandle
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.usecase.ConfigureAlertThresholdsUseCase
import com.example.servmanager.presentation.viewmodels.ServerSettingsIntent
import com.example.servmanager.presentation.viewmodels.ServerSettingsViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ServerSettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `сохранение порогов с пустым полем выводит ошибку валидации в ServerSettingsViewModel`() = runTest {
        val savedState = SavedStateHandle(mapOf("serverId" to "srv-1"))
        val serverRepo = mockk<ServerRepository>(relaxed = true)
        val configureUseCase = mockk<ConfigureAlertThresholdsUseCase>()

        every { serverRepo.observeServerById("srv-1") } returns flowOf(null)
        coEvery { serverRepo.getCachedServerParameters("srv-1") } returns null
        coEvery { serverRepo.getServerById("srv-1") } returns DomainResult.Error(DomainError.UnknownError("offline"))
        coEvery { serverRepo.getServerParameters("srv-1") } returns DomainResult.Error(DomainError.UnknownError("offline"))
        coEvery { serverRepo.getGroups() } returns DomainResult.Success(emptyList())

        val viewModel = ServerSettingsViewModel(savedState, serverRepo, configureUseCase)
        advanceUntilIdle()

        viewModel.onIntent(ServerSettingsIntent.CpuChanged(""))
        viewModel.onIntent(ServerSettingsIntent.SaveClicked)

        assertEquals("Заполните все числовые поля", viewModel.state.value.errorMessage)
    }

    @Test
    fun `успешное сохранение порогов обновляет состояние isSavedSuccess`() = runTest {
        val savedState = SavedStateHandle(mapOf("serverId" to "srv-1"))
        val serverRepo = mockk<ServerRepository>(relaxed = true)
        val configureUseCase = mockk<ConfigureAlertThresholdsUseCase>()

        every { serverRepo.observeServerById("srv-1") } returns flowOf(null)
        coEvery { serverRepo.getCachedServerParameters("srv-1") } returns null
        coEvery { serverRepo.getServerById("srv-1") } returns DomainResult.Error(DomainError.UnknownError("offline"))
        coEvery { serverRepo.getServerParameters("srv-1") } returns DomainResult.Error(DomainError.UnknownError("offline"))
        coEvery { serverRepo.getGroups() } returns DomainResult.Success(emptyList())
        coEvery { configureUseCase(any()) } returns DomainResult.Success(Unit)

        val viewModel = ServerSettingsViewModel(savedState, serverRepo, configureUseCase)
        advanceUntilIdle()

        viewModel.onIntent(ServerSettingsIntent.CpuChanged("85"))
        viewModel.onIntent(ServerSettingsIntent.RamChanged("90"))
        viewModel.onIntent(ServerSettingsIntent.HeartbeatChanged("45"))
        viewModel.onIntent(ServerSettingsIntent.SaveClicked)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isSavedSuccess)
    }
}