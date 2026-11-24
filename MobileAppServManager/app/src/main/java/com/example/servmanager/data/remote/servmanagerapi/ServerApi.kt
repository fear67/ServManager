package com.example.servmanager.data.remote.servmanagerapi

import com.example.servmanager.data.remote.dto.CreateGroupRequestDto
import com.example.servmanager.data.remote.dto.CreateServerRequestDto
import com.example.servmanager.data.remote.dto.GroupServerLinkDto
import com.example.servmanager.data.remote.dto.ServerDto
import com.example.servmanager.data.remote.dto.ServerGroupDto
import com.example.servmanager.data.remote.dto.ServerParametersDto
import retrofit2.Response
import retrofit2.http.*

interface ServerApi {

    @GET("rest/v1/Server_list")
    suspend fun getServers(): List<ServerDto>

    @GET("rest/v1/Server_list")
    suspend fun getServerById(
        @Query("id") idFilter: String
    ): List<ServerDto>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/Server_list")
    suspend fun registerServer(
        @Body request: CreateServerRequestDto
    ): List<ServerDto>

    @DELETE("rest/v1/Server_list")
    suspend fun deleteServer(
        @Query("id") idFilter: String
    ): Response<Unit>

    @GET("rest/v1/Parameters")
    suspend fun getServerParameters(
        @Query("id") idFilter: String
    ): List<ServerParametersDto>

    @PATCH("rest/v1/Parameters")
    suspend fun updateServerParameters(
        @Query("id") idFilter: String,
        @Body parameters: ServerParametersDto
    ): Response<Unit>

    @GET("rest/v1/Server_groups")
    suspend fun getGroups(): List<ServerGroupDto>

    @Headers("Prefer: return=representation")
    @POST("rest/v1/Server_groups")
    suspend fun createGroup(
        @Body request: CreateGroupRequestDto
    ): List<ServerGroupDto>

    @POST("rest/v1/Group_server_list")
    suspend fun assignServerToGroup(
        @Body link: GroupServerLinkDto
    ): Response<Unit>

    @GET("rest/v1/Group_server_list")
    suspend fun getGroupLinks(
        @Query("group") groupFilter: String
    ): List<GroupServerLinkDto>
}