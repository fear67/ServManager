package com.example.servmanager.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.servmanager.data.local.entities.GroupServerLinkEntity
import com.example.servmanager.data.local.entities.ServerEntity
import com.example.servmanager.data.local.entities.ServerGroupEntity

@Dao
interface GroupDao {

    @Query("SELECT * FROM server_groups ORDER BY name ASC")
    suspend fun getGroups(): List<ServerGroupEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<ServerGroupEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: ServerGroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupLinks(links: List<GroupServerLinkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupLink(link: GroupServerLinkEntity)

    @Query("""
        SELECT servers.* FROM servers
        INNER JOIN group_server_links ON servers.id = group_server_links.server
        WHERE group_server_links.`group` = :groupId
        ORDER BY servers.name ASC
    """)
    suspend fun getServersByGroup(groupId: String): List<ServerEntity>
}