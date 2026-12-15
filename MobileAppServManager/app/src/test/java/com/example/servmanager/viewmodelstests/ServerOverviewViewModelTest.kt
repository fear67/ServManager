package com.example.servmanager.viewmodelstests

import androidx.lifecycle.SavedStateHandle
import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.repository.TelemetryRepository
import com.example.servmanager.domain.usecase.ExecuteTerminalCommandUseCase
import com.example.servmanager.domain.usecase.ObserveServerTelemetryUseCase
import com.example.servmanager.presentation.viewmodels.PendingPowerAction
import com.example.servmanager.presentation.viewmodels.ServerOverviewIntent
import com.example.servmanager.presentation.viewmodels.ServerOverviewViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ServerOverviewViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `подтверждение перезагрузки отправляет команду с учетом ОС сервера`() = runTest {
        val savedState = SavedStateHandle(mapOf("serverId" to "srv-1"))
        val server = Server(id = "srv-1", Name = "WinNode", Owner = "u1", OC_type = "Windows", Token = "t1")
        val serverRepo = mockk<ServerRepository>(relaxed = true)
        val telemetryRepo = mockk<TelemetryRepository>(relaxed = true)
        val observeTelemetry = mockk<ObserveServerTelemetryUseCase>()
        val executeCmd = mockk<ExecuteTerminalCommandUseCase>()

        every { serverRepo.observeServerById("srv-1") } returns flowOf(server)
        coEvery { serverRepo.getServerById("srv-1") } returns DomainResult.Success(server)
        coEvery { telemetryRepo.getCachedServerEvents("srv-1") } returns emptyList()
        coEvery { telemetryRepo.getServerEvents("srv-1") } returns DomainResult.Success(emptyList())
        every { observeTelemetry("srv-1") } returns flowOf(null)
        coEvery {
            executeCmd(serverId = "srv-1", command = "shutdown /r /t 0", isBiometricVerified = true)
        } returns DomainResult.Success(CommandQueue(id = 1L, sender = "u1", server = "srv-1", command = "shutdown /r /t 0"))

        val viewModel = ServerOverviewViewModel(
            savedState,
            serverRepo,
            telemetryRepo,
            observeTelemetry,
            executeCmd
        )
        advanceUntilIdle()

        viewModel.onIntent(ServerOverviewIntent.RebootClicked)
        assertEquals(PendingPowerAction.REBOOT, viewModel.state.value.pendingPowerAction)

        viewModel.onIntent(ServerOverviewIntent.ConfirmBiometricAction)
        advanceUntilIdle()

        assertNull(viewModel.state.value.pendingPowerAction)
        assertFalse(viewModel.state.value.isErrorBanner)
        coVerify(exactly = 1) { executeCmd("srv-1", "shutdown /r /t 0", true) }
    }
}