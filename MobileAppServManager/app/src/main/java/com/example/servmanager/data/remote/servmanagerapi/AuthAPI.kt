package com.example.servmanager.data.remote.servmanagerapi

import com.example.servmanager.data.remote.dto.AuthResponseDto
import com.example.servmanager.data.remote.dto.EnrollTotpResponseDto
import com.example.servmanager.data.remote.dto.LoginRequestDto
import com.example.servmanager.data.remote.dto.ProfileDto
import com.example.servmanager.data.remote.dto.RegisterRequestDto
import com.example.servmanager.data.remote.dto.TotpChallengeResponseDto
import com.example.servmanager.data.remote.dto.UserFactorsResponseDto
import com.example.servmanager.data.remote.dto.VerifyTotpRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthApi {

    @POST("auth/v1/signup")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): AuthResponseDto


    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String = "password",
        @Body request: LoginRequestDto
    ): AuthResponseDto

    @POST("auth/v1/factors")
    suspend fun enrollTotpFactor(
        @Body body: Map<String, String> = mapOf("factor_type" to "totp")
    ): EnrollTotpResponseDto

    @GET("auth/v1/user")
    suspend fun getCurrentUser(): UserFactorsResponseDto

    @POST("auth/v1/factors/{factorId}/challenge")
    suspend fun challengeTotpFactor(
        @Path("factorId") factorId: String
    ): TotpChallengeResponseDto

    @POST("auth/v1/factors/{factorId}/verify")
    suspend fun verifyTotpFactor(
        @Path("factorId") factorId: String,
        @Body request: VerifyTotpRequestDto
    ): AuthResponseDto

    @GET("rest/v1/Profile")
    suspend fun getProfile(
        @Query("id") idFilter: String
    ): List<ProfileDto>

    @PATCH("rest/v1/Profile")
    suspend fun updatePushSettings(
        @Query("id") idFilter: String,
        @Body body: Map<String, Boolean>
    ): Response<Unit>

    @POST("rest/v1/Profile")
    suspend fun createProfile(
        @Body body: ProfileDto
    ): Response<Unit>

    @DELETE("auth/v1/factors/{factorId}")
    suspend fun deleteTotpFactor(
        @Path("factorId") factorId: String
    ): Response<Unit>
}