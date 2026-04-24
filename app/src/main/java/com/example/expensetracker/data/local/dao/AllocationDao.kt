package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.local.entity.AllocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AllocationDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(allocation: AllocationEntity): Long

    @Query(
        """
        SELECT * FROM allocations
        WHERE userId = :userId
        ORDER BY createdAt DESC
        """
    )
    fun observeByUserId(userId: Long): Flow<List<AllocationEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(budgetAmount), 0)
        FROM allocations
        WHERE userId = :userId
        """
    )
    suspend fun getTotalBudgetForUser(userId: Long): Double

    @Query(
        """
        UPDATE allocations
        SET spentAmount = MAX(spentAmount + :delta, 0),
            updatedAt = :updatedAt
        WHERE id = :allocationId
        """
    )
    suspend fun adjustSpentAmount(allocationId: Long, delta: Double, updatedAt: Long)
}
