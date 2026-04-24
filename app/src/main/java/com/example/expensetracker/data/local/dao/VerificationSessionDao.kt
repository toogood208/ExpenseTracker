package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.local.entity.VerificationSessionEntity
import com.example.expensetracker.domain.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface VerificationSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: VerificationSessionEntity): Long

    @Query(
        """
        UPDATE verification_sessions
        SET status = :status, completedAt = :completedAt
        WHERE id = :sessionId
        """
    )
    suspend fun completeSession(sessionId: Long, status: VerificationStatus, completedAt: Long)

    @Query("SELECT * FROM verification_sessions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeSessionsForUser(userId: Long): Flow<List<VerificationSessionEntity>>
}
