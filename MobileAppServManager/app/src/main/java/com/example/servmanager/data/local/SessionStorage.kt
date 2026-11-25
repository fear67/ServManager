package com.example.servmanager.data.local

interface SessionStorage {
    fun saveSession(accessToken: String, refreshToken: String, userId: String)
    fun getAccessToken(): String?
    fun getUserId(): String?
    fun clearSession()
}