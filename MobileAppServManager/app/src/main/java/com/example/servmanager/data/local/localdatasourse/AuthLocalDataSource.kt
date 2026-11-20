package com.example.servmanager.data.local.localdatasourse

import com.example.servmanager.data.local.dao.ProfileDao
import com.example.servmanager.data.local.entities.ProfileEntity
import com.example.servmanager.data.local.entities.UserServerEntity
import javax.inject.Inject

class AuthLocalDataSource @Inject constructor(
    private val profileDao: ProfileDao
) {
    suspend fun getCurrentProfile(): ProfileEntity? = profileDao.getCurrentProfile()

    suspend fun saveProfile(profile: ProfileEntity) = profileDao.insertProfile(profile)

    suspend fun updatePushSettings(userId: String, enabled: Boolean) {
        profileDao.updatePushSettings(userId, enabled)
    }

    suspend fun clearSessionData() = profileDao.clearProfiles()

    suspend fun saveUserServers(links: List<UserServerEntity>) {
        profileDao.insertUserServers(links)
    }
}