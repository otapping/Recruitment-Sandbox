package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecruitmentDao {
    // --- Users ---
    @Query("SELECT * FROM users ORDER BY username ASC")
    suspend fun getAllUsers(): List<UserEntity>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUserById(id: Int)

    // --- Job Roles (Scoped by User) ---
    @Query("SELECT * FROM job_roles WHERE userId = :userId ORDER BY createdAt DESC")
    fun getJobRolesForUser(userId: Int): Flow<List<JobRoleEntity>>

    @Query("SELECT * FROM job_roles WHERE id = :id LIMIT 1")
    suspend fun getJobRoleById(id: Int): JobRoleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobRole(jobRole: JobRoleEntity): Long

    @Query("DELETE FROM job_roles WHERE id = :id")
    suspend fun deleteJobRoleById(id: Int)

    @Query("DELETE FROM job_roles WHERE userId = :userId")
    suspend fun clearAllJobRolesForUser(userId: Int)

    // --- Chat Messages (Scoped by User) ---
    @Query("SELECT * FROM chat_messages WHERE userId = :userId ORDER BY timestamp ASC")
    fun getChatMessagesForUser(userId: Int): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE userId = :userId")
    suspend fun clearChatHistoryForUser(userId: Int)
}
