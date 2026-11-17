package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.repository.AuthRepository
import javax.inject.Inject

class AuthenticateUserUseCase @Inject constructor(
    private val rep: AuthRepository
){
    suspend operator fun invoke(password: String, email: String): DomainResult<Profile>
    {
        if(password.isBlank() || email.isBlank())
        {
            return DomainResult.Error(DomainError.ValidationError("Заполните все поля"))
        }
        return rep.login(email, password).fold(
            onSuccess = { DomainResult.Success(it)},
            onFailure = { DomainResult.Error(DomainError.InvalidCredentials)}
        )
    }
}