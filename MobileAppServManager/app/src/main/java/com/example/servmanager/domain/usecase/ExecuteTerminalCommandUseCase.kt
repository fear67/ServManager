package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.repository.CommandRepository
import jakarta.inject.Inject

class ExecuteTerminalCommandUseCase @Inject constructor(
    private val commandRepository: CommandRepository,
    private val validator: TerminalCommandValidator
) {
    suspend operator fun invoke(
        serverId: String,
        command: String,
        isBiometricVerified: Boolean
    ): DomainResult<CommandQueue> {
        if (!isBiometricVerified) {
            return DomainResult.Error(DomainError.BiometricNotVerified)
        }

        val cleanCommand = command.trim()
        if (cleanCommand.isEmpty()) {
            return DomainResult.Error(DomainError.ValidationError("Введите команду для отправки"))
        }

        if (!validator.isSafe(cleanCommand)) {
            return DomainResult.Error(DomainError.DangerousCommandDetected)
        }

        return commandRepository.sendCommand(serverId = serverId, command = cleanCommand).fold(
            onSuccess = { queuedCommand -> DomainResult.Success(queuedCommand) },
            onFailure = { DomainResult.Error(DomainError.UnknownError(it.message)) }
        )
    }
}