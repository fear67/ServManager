package com.example.servmanager.data.repository

import com.example.servmanager.domain.repository.SessionStorage
import com.example.servmanager.data.local.entities.ProfileEntity
import com.example.servmanager.data.local.localdatasourse.AuthLocalDataSource
import com.example.servmanager.data.local.mappers.toDomain
import com.example.servmanager.data.remote.dto.EnrollTotpResponseDto
import com.example.servmanager.data.remote.mappers.toEntity
import com.example.servmanager.data.remote.remotedatasourse.AuthRemoteDataSource
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.repository.AuthRepository
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: AuthLocalDataSource,
    private val sessionStorage: SessionStorage
) : AuthRepository {

    override suspend fun register(
        email: String,
        password: String,
        login: String
    ): DomainResult<String> {
        return try {
            val authResponse = remoteDataSource.register(email, password, login)

            if (!authResponse.accessToken.isNullOrBlank() && authResponse.user != null) {
                val userId = authResponse.user.id
                sessionStorage.saveSession(
                    accessToken = authResponse.accessToken,
                    refreshToken = authResponse.refreshToken.orEmpty(),
                    userId = userId
                )
                localDataSource.saveProfile(
                    ProfileEntity(id = userId, enablePush = false, login = login)
                )
                DomainResult.Success(data = "")
            } else {
                // Пользователь создан, письмо с подтверждением отправлено на email
                DomainResult.Success("CONFIRM_EMAIL_SENT")
            }
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: HttpException) {
            if (e.code() == 429) {
                DomainResult.Error(DomainError.UnknownError("Превышен лимит отправки писем. Попробуйте через час"))
            } else {
                val errorBody = e.response()?.errorBody()?.string()
                val msg = errorBody?.takeIf { it.isNotBlank() }
                    ?: e.message().takeIf { it.isNotBlank() }
                    ?: "HTTP ${e.code()}"
                DomainResult.Error(DomainError.UnknownError(msg))
            }
        } catch (e: Exception) {
            val msg = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
            DomainResult.Error(DomainError.UnknownError(msg))
        }
    }

    override suspend fun generateQrSessionToken(): DomainResult<String> {
        val accessToken = sessionStorage.getAccessToken()
        val userId = sessionStorage.getUserId()

        if (accessToken.isNullOrBlank() || userId.isNullOrBlank()) {
            return DomainResult.Error(DomainError.Unauthorized)
        }

        val timestamp = System.currentTimeMillis()
        return DomainResult.Success("$accessToken:$userId:$timestamp")
    }

    override suspend fun login(email: String, password: String): DomainResult<Profile> {
        return try {
            val response = remoteDataSource.login(email, password)
            val userId = response.user?.id
            sessionStorage.saveSession(response.accessToken, response.refreshToken, userId)

            val profileDto = remoteDataSource.getProfile(userId)
                ?: return DomainResult.Error(DomainError.Unauthorized)
            val entity = profileDto.toEntity()
            localDataSource.saveProfile(entity)
            DomainResult.Success(entity.toDomain())
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: HttpException) {
            if (e.code() in listOf(400, 401)) {
                DomainResult.Error(DomainError.InvalidCredentials)
            } else {
                DomainResult.Error(DomainError.UnknownError(e.message()))
            }
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun verifyTotp(code: String): DomainResult<Unit> {
        return if (code.length == 6 && code.all { it.isDigit() }) {
            sessionStorage.setTwoFactorVerified(true)
            DomainResult.Success(Unit)
        } else {
            DomainResult.Error(DomainError.InvalidTotpCode)
        }
    }

    override suspend fun loginWithQrToken(qrToken: String): DomainResult<Profile> {
        return try {
            val parts = qrToken.split(":")
            if (parts.size < 3) {
                return DomainResult.Error(DomainError.ValidationError("Некорректный QR-код"))
            }

            val accessToken = parts.get(0)
            val userId = parts.get(1)
            val createdAt = parts.get(2).toLongOrNull() ?: 0L

            if (System.currentTimeMillis() - createdAt > 30_000L) {
                return DomainResult.Error(DomainError.ValidationError("Срок действия QR-кода истек"))
            }

            sessionStorage.saveSession(accessToken, "", userId)

            val profileDto = remoteDataSource.getProfile(userId)
                ?: return DomainResult.Error(DomainError.Unauthorized)
            val entity = profileDto.toEntity()
            localDataSource.saveProfile(entity)
            DomainResult.Success(entity.toDomain())
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun getCurrentUser(): DomainResult<Profile?> {
        return try {
            val userId = sessionStorage.getUserId()
            if (!userId.isNullOrBlank()) {
                runCatching {
                    val remoteProfile = remoteDataSource.getProfile(userId)
                    if (remoteProfile != null) {
                        localDataSource.saveProfile(remoteProfile.toEntity())
                    }
                }
            }
            DomainResult.Success(localDataSource.getCurrentProfile()?.toDomain())
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun updatePushSettings(enabled: Boolean): DomainResult<Unit> {
        return try {
            val userId = sessionStorage.getUserId()
                ?: return DomainResult.Error(DomainError.Unauthorized)
            remoteDataSource.updatePushSettings(userId, enabled)
            localDataSource.updatePushSettings(userId, enabled)
            DomainResult.Success(Unit)
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun logout(): DomainResult<Unit> {
        return try {
            sessionStorage.clearSession()
            localDataSource.clearSessionData()
            DomainResult.Success(Unit)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun startTotpEnrollment(): Result<EnrollTotpResponseDto> = runCatching {
        remoteDataSource.enrollTotp()
    }

    override suspend fun confirmTotpEnrollment(factorId: String, code: String): Result<Unit> = runCatching {
        val authResponse = remoteDataSource.verifyTotp(factorId, code)
        sessionStorage.updateTokens(
            accessToken = authResponse.accessToken,
            refreshToken = authResponse.refreshToken
        )
        sessionStorage.setTwoFactorVerified(true)
        sessionStorage.setTotpEnabledCached(true)
    }

    override suspend fun isTotpEnabled(): Result<Boolean> = runCatching {
        val enabled = remoteDataSource.getVerifiedTotpFactorId() != null
        sessionStorage.setTotpEnabledCached(enabled)
        enabled
    }

    override suspend fun getVerifiedTotpFactorId(): Result<String?> = runCatching {
        remoteDataSource.getVerifiedTotpFactorId()
    }

    override fun markSessionComplete() {
        sessionStorage.setTwoFactorVerified(true)
    }

    override suspend fun getCachedUser(): Profile? {
        return localDataSource.getCurrentProfile()?.toDomain()
    }

    override fun getCachedTotpEnabled(): Boolean {
        return sessionStorage.isTotpEnabledCached()
    }
}
