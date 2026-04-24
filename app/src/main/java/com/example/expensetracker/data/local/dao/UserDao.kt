package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.local.entity.UserEntity
import com.example.expensetracker.domain.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun findById(userId: Long): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query(
        """
        UPDATE users
        SET verificationStatus = :status, updatedAt = :updatedAt
        WHERE id = :userId
        """
    )
    suspend fun updateVerificationStatus(userId: Long, status: VerificationStatus, updatedAt: Long)

    @Query(
        """
        UPDATE users
        SET passwordHash = :passwordHash, updatedAt = :updatedAt
        WHERE id = :userId
        """
    )
    suspend fun updatePasswordHash(userId: Long, passwordHash: String, updatedAt: Long)

    @Query(
        """
        UPDATE users
        SET livenessVendor = :livenessVendor,
            livenessReferenceId = :livenessReferenceId,
            facialImagePath = :facialImagePath,
            updatedAt = :updatedAt
        WHERE id = :userId
        """
    )
    suspend fun updateLivenessMetadata(
        userId: Long,
        livenessVendor: String?,
        livenessReferenceId: String?,
        facialImagePath: String?,
        updatedAt: Long
    )
}
