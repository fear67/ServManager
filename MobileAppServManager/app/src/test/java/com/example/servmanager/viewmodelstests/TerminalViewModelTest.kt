package com.example.servmanager.viewmodelstests

import androidx.lifecycle.SavedStateHandle
import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.repository.CommandRepository
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.usecase.ExecuteTerminalCommandUseCase
import com.example.servmanager.presentation.viewmodels.TerminalIntent
import com.example.servmanager.presentation.viewmodels.TerminalViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TerminalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `нажатие Queue с пустой командой показывает ошибку без открытия диалога биометрии`() = runTest {
        val savedState = SavedStateHandle(mapOf("serverId" to "srv-1"))
        val serverRepo = mockk<ServerRepository>(relaxed = true)
        val commandRepo = mockk<CommandRepository>(relaxed = true)
        val executeUseCase = mockk<ExecuteTerminalCommandUseCase>()

        every { serverRepo.observeServerById("srv-1") } returns flowOf(null)
        every { commandRepo.observeCommandsQueue("srv-1") } returns flowOf(emptyList())

        val viewModel = TerminalViewModel(savedState, serverRepo, commandRepo, executeUseCase)
        viewModel.onIntent(TerminalIntent.CommandChanged("   "))
        viewModel.onIntent(TerminalIntent.QueueButtonClicked)

        assertFalse(viewModel.state.value.showBiometricDialog)
        assertEquals("Введите команду перед отправкой", viewModel.state.value.errorMessage)
    }

    @Test
    fun `подтверждение биометрии отправляет команду и очищает поле ввода в TerminalViewModel`() = runTest {
        val savedState = SavedStateHandle(mapOf("serverId" to "srv-1"))
        val serverRepo = mockk<ServerRepository>(relaxed = true)
        val commandRepo = mockk<CommandRepository>(relaxed = true)
        val executeUseCase = mockk<ExecuteTerminalCommandUseCase>()

        every { serverRepo.observeServerById("srv-1") } returns flowOf(null)
        every { commandRepo.observeCommandsQueue("srv-1") } returns flowOf(emptyList())
        coEvery { executeUseCase("srv-1", "df -h", true) } returns
                DomainResult.Success(CommandQueue(id = 1L, sender = "u1", server = "srv-1", command = "df -h"))

        val viewModel = TerminalViewModel(savedState, serverRepo, commandRepo, executeUseCase)
        viewModel.onIntent(TerminalIntent.CommandChanged("df -h"))
        viewModel.onIntent(TerminalIntent.QueueButtonClicked)
        assertTrue(viewModel.state.value.showBiometricDialog)

        viewModel.onIntent(TerminalIntent.ConfirmBiometric)
        advanceUntilIdle()

        assertEquals("", viewModel.state.value.commandInput)
        assertFalse(viewModel.state.value.showBiometricDialog)
    }
}