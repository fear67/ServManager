package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.repository.ServerRepository
import javax.inject.Inject

class RegisterNewServerUseCase @Inject constructor(
    private val serverRepository: ServerRepository
) {
    private val ipv4Regex = Regex(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    )

    suspend operator fun invoke(
        name: String,
        ip: String,
        os: String,
        osType: String
    ): DomainResult<Server> {
        val cleanName = name.trim()
        val cleanIp = ip.trim()
        val cleanOs = os.trim()
        val cleanOsType = osType.trim()

        if (cleanName.isEmpty()) {
            return DomainResult.Error(DomainError.ValidationError("Укажите название сервера"))
        }
        if (cleanIp.isNotEmpty() && !ipv4Regex.matches(cleanIp)) {
            return DomainResult.Error(DomainError.ValidationError("Некорректный IPv4-адрес"))
        }
        if (cleanOsType.isEmpty()) {
            return DomainResult.Error(DomainError.ValidationError("Выберите тип ОС (Linux/Windows)"))
        }

        return serverRepository.registerServer(
            name = cleanName,
            ip = cleanIp.ifEmpty { "Auto" },
            os = cleanOs,
            osType = cleanOsType
        )
    }
}