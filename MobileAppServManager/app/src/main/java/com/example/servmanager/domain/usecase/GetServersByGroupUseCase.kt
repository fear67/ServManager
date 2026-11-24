package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.repository.ServerRepository
import javax.inject.Inject

class GetServersByGroupUseCase @Inject constructor(
    private val serverRepository: ServerRepository
) {
    suspend operator fun invoke(groupId: String): DomainResult<List<Server>> {
        return serverRepository.getServersByGroup(groupId)
    }
}