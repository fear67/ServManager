package com.example.servmanager

import com.example.servmanager.data.local.entities.CommandQueueEntity
import com.example.servmanager.data.local.entities.GroupServerLinkEntity
import com.example.servmanager.data.local.entities.ProfileEntity
import com.example.servmanager.data.local.entities.ServerEventEntity
import com.example.servmanager.data.local.entities.ServerGroupEntity
import com.example.servmanager.data.local.entities.ServerParametersEntity
import com.example.servmanager.data.local.entities.UserServerEntity
import com.example.servmanager.data.local.mappers.toDomain
import com.example.servmanager.data.local.mappers.toEntity
import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalMappersTest {

    // --- 1. CommandQueueMapper ---
    @Test
    fun `маппер команд корректно преобразует Entity в доменную модель и обратно`() {
        val entity = CommandQueueEntity(
            id = 15L,
            sender = "user-1",
            server = "srv-1",
            command = "uptime",
            status = "Success",
            datetimeReceipt = "2026-12-15T10:00:00Z",
            datetimeExecution = "2026-12-15T10:00:01Z",
            serverOutput = "up 5 days"
        )

        val domain = entity.toDomain()
        assertEquals(15L, domain.id)
        assertEquals("uptime", domain.command)
        assertEquals("up 5 days", domain.server_output)

        val mappedBack = domain.toEntity()
        assertEquals(entity, mappedBack)
    }

    @Test
    fun `маппер команд подставляет 0 при преобразовании модели с пустым id в Entity`() {
        val domain = CommandQueue(
            id = null,
            sender = "user-1",
            server = "srv-1",
            command = "ls"
        )

        val entity = domain.toEntity()

        assertEquals(0L, entity.id)
        assertEquals("In_queue", entity.status)
    }

    // --- 2. GroupMapper ---
    @Test
    fun `маппер групп и связей корректно сохраняет все поля при двустороннем преобразовании`() {
        val groupEntity = ServerGroupEntity(
            id = "grp-1",
            createdAt = "2026-12-15T08:00:00Z",
            name = "Production",
            userId = "user-1"
        )
        val groupDomain = groupEntity.toDomain()
        assertEquals("Production", groupDomain.name)
        assertEquals("user-1", groupDomain.User)
        assertEquals(groupEntity, groupDomain.toEntity())

        val linkEntity = GroupServerLinkEntity(
            createdAt = "2026-12-15T08:05:00Z",
            server = "srv-1",
            group = "grp-1"
        )
        val linkDomain = linkEntity.toDomain()
        assertEquals("srv-1", linkDomain.server)
        assertEquals("grp-1", linkDomain.group)
        assertEquals(linkEntity, linkDomain.toEntity())
    }

    // --- 3. ServerMapper & ServerParametersMapper ---
    @Test
    fun `маппер сервера подставляет статус Offline если в доменной модели статус null`() {
        val domain = Server(
            id = "srv-1",
            Name = "WebNode",
            Owner = "user-1",
            IP = "192.168.1.10",
            OC = "Ubuntu 24.04",
            OC_type = "Linux",
            Token = "tok-1",
            Status = null
        )

        val entity = domain.toEntity()
        assertEquals("Offline", entity.status)

        val backToDomain = entity.toDomain()
        assertEquals("WebNode", backToDomain.Name)
        assertEquals("Offline", backToDomain.Status)
    }

    @Test
    fun `маппер параметров сервера корректно переносит пороги и режим обслуживания`() {
        val paramsEntity = ServerParametersEntity(
            id = "srv-1",
            createdAt = "2026-12-15T09:00:00Z",
            cpuThreshold = 85,
            ramThreshold = 90,
            diskThreshold = 95,
            heartbeatTimeout = 45,
            maintenanceMode = true
        )

        val domain = paramsEntity.toDomain()
        assertEquals(85, domain.CPU_threshold)
        assertEquals(90, domain.RAM_threshold)
        assertEquals(95, domain.disk_threshold)
        assertEquals(45, domain.heartbeat_timeout)
        assertTrue(domain.maintenance_mode)
        assertEquals(paramsEntity, domain.toEntity())
    }

    // --- 4. ProfileMapper & UserServerMapper ---
    @Test
    fun `маппер профиля и доступа к серверу сохраняет настройки push и идентификаторы`() {
        val profileEntity = ProfileEntity(
            id = "user-1",
            enablePush = true,
            login = "ops_admin"
        )
        val profileDomain = profileEntity.toDomain()
        assertEquals("ops_admin", profileDomain.login)
        assertTrue(profileDomain.enable_push)
        assertEquals(profileEntity, profileDomain.toEntity())

        val userServerEntity = UserServerEntity(
            createdAt = "2026-12-15T07:00:00Z",
            server = "srv-1",
            user = "user-1"
        )
        val userServerDomain = userServerEntity.toDomain()
        assertEquals("srv-1", userServerDomain.Server)
        assertEquals("user-1", userServerDomain.User)
        assertEquals(userServerEntity, userServerDomain.toEntity())
    }

    // --- 5. TelemetryMapper (ServerLog & ServerEvent) ---
    @Test
    fun `маппер логов телеметрии генерирует UUID если id в доменной модели отсутствует`() {
        val logDomain = ServerLog(
            id = null,
            datetime = "2026-12-15T11:00:00Z",
            Server = "srv-1",
            CPU_usage = 34,
            RAM_usage = 62,
            UPtime = 7200L,
            Disk_usage = 40,
            Disk_usage_percantage = 55
        )

        val entity = logDomain.toEntity()
        assertTrue(entity.id.isNotBlank())
        assertEquals(34, entity.cpuUsage)
        assertEquals(55, entity.diskUsagePercentage)

        val mappedBack = entity.toDomain()
        assertEquals(entity.id, mappedBack.id)
        assertEquals(62, mappedBack.RAM_usage)
    }

    @Test
    fun `маппер инцидентов корректно преобразует поля начала и завершения события`() {
        val eventEntity = ServerEventEntity(
            id = "evt-1",
            createdAt = "2026-12-15T11:10:00Z",
            datetimeStart = "2026-12-15T11:10:00Z",
            datetimeEnd = "2026-12-15T11:25:00Z",
            server = "srv-1",
            type = "critical",
            status = "resolved"
        )

        val domain = eventEntity.toDomain()
        assertEquals("critical", domain.type)
        assertEquals("resolved", domain.status)
        assertEquals("2026-12-15T11:25:00Z", domain.datetime_end)
        assertEquals(eventEntity, domain.toEntity())
    }
}