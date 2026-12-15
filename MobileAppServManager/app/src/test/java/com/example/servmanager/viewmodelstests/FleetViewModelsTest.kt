package com.example.servmanager.viewmodelstests

import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.repository.TelemetryRepository
import com.example.servmanager.domain.usecase.GetServersByGroupUseCase
import com.example.servmanager.domain.usecase.ObserveServersUseCase
import com.example.servmanager.domain.usecase.RegisterNewServerUseCase
import com.example.servmanager.presentation.viewmodels.AddResourceIntent
import com.example.servmanager.presentation.viewmodels.AddResourceTab
import com.example.servmanager.presentation.viewmodels.AddResourceViewModel
import com.example.servmanager.presentation.viewmodels.AlertFilter
import com.example.servmanager.presentation.viewmodels.AlertsIntent
import com.example.servmanager.presentation.viewmodels.AlertsViewModel
import com.example.servmanager.presentation.viewmodels.ServerListIntent
import com.example.servmanager.presentation.viewmodels.ServerListViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FleetViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // --- 3. ServerListViewModel ---
    @Test
    fun `поиск в списке серверов фильтрует элементы по имени и IP`() = runTest {
        val servers = listOf(
            Server(id = "1", Name = "Prod-Web", Owner = "u1", IP = "10.0.0.1", OC_type = "Linux", Status = "Online", Token = "t1"),
            Server(id = "2", Name = "Backup-DB", Owner = "u1", IP = "192.168.1.50", OC_type = "Linux", Status = "Alert", Token = "t2")
        )
        val observeServers = mockk<ObserveServersUseCase>()
        val getByGroup = mockk<GetServersByGroupUseCase>()
        val repo = mockk<ServerRepository>()

        every { observeServers() } returns flowOf(servers)
        coEvery { repo.getGroups() } returns DomainResult.Success(emptyList())

        val viewModel = ServerListViewModel(observeServers, getByGroup, repo)
        advanceUntilIdle()

        assertEquals(2, viewModel.state.value.visibleServers.size)
        assertEquals(1, viewModel.state.value.onlineCount)
        assertEquals(1, viewModel.state.value.criticalCount)

        viewModel.onIntent(ServerListIntent.SearchChanged("192.168"))
        assertEquals(1, viewModel.state.value.visibleServers.size)
        assertEquals("Backup-DB", viewModel.state.value.visibleServers.first().Name)
    }

    // --- 4. AddResourceViewModel ---
    @Test
    fun `создание группы с пустым названием устанавливает ошибку валидации`() = runTest {
        val registerUseCase = mockk<RegisterNewServerUseCase>()
        val repo = mockk<ServerRepository>()
        coEvery { repo.getGroups() } returns DomainResult.Success(emptyList())

        val viewModel = AddResourceViewModel(registerUseCase, repo)
        viewModel.onIntent(AddResourceIntent.TabSelected(AddResourceTab.GROUP))
        viewModel.onIntent(AddResourceIntent.GroupNameChanged("   "))
        viewModel.onIntent(AddResourceIntent.SubmitClicked)

        assertEquals("Укажите название группы", viewModel.state.value.errorMessage)
    }

    @Test
    fun `успешная регистрация сервера с выбранной группой привязывает его и открывает диалог`() = runTest {
        val registerUseCase = mockk<RegisterNewServerUseCase>()
        val repo = mockk<ServerRepository>()
        val created = Server(id = "srv-9", Name = "Node-9", Owner = "u1", IP = "Auto", OC_type = "Linux", Token = "tok-9")

        coEvery { repo.getGroups() } returns DomainResult.Success(listOf(ServerGroup(id = "g1", name = "Prod")))
        coEvery { registerUseCase("Node-9", "", "Linux", "Linux") } returns DomainResult.Success(created)
        coEvery { repo.assignServerToGroup("srv-9", "g1") } returns DomainResult.Success(Unit)

        val viewModel = AddResourceViewModel(registerUseCase, repo)
        viewModel.onIntent(AddResourceIntent.ServerNameChanged("Node-9"))
        viewModel.onIntent(AddResourceIntent.GroupSelected("g1"))
        viewModel.onIntent(AddResourceIntent.SubmitClicked)
        advanceUntilIdle()

        assertEquals(created, viewModel.state.value.createdServer)
        coVerify(exactly = 1) { repo.assignServerToGroup("srv-9", "g1") }
    }

    // --- 5. AlertsViewModel ---
    @Test
    fun `фильтрация уведомлений корректно разделяет активные и решенные инциденты`() = runTest {
        val server = Server(id = "srv-1", Name = "Core-1", Owner = "u1", IP = "10.0.0.1", OC_type = "Linux", Token = "t1")
        val events = listOf(
            ServerEvent(id = "e1", datetime_start = "2026-12-15T10:00:00Z", server = "srv-1", type = "critical", status = "active"),
            ServerEvent(id = "e2", datetime_start = "2026-12-15T09:00:00Z", datetime_end = "2026-12-15T09:10:00Z", server = "srv-1", type = "critical", status = "resolved")
        )
        val serverRepo = mockk<ServerRepository>()
        val telemetryRepo = mockk<TelemetryRepository>()

        every { serverRepo.observeServers() } returns flowOf(listOf(server))
        coEvery { telemetryRepo.getServerEvents("srv-1") } returns DomainResult.Success(events)

        val viewModel = AlertsViewModel(serverRepo, telemetryRepo)
        advanceUntilIdle()

        assertEquals(2, viewModel.state.value.visibleItems.size)
        assertEquals(1, viewModel.state.value.activeCount)
        assertEquals(1, viewModel.state.value.resolvedCount)

        viewModel.onIntent(AlertsIntent.FilterSelected(AlertFilter.ACTIVE))
        assertEquals(1, viewModel.state.value.visibleItems.size)
        assertEquals("e1", viewModel.state.value.visibleItems.first().event.id)
    }
}