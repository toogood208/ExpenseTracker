package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(budget: BudgetEntity): Long

    @Query(
        """
        UPDATE budgets
        SET totalBudgetAmount = :totalBudgetAmount,
            updatedAt = :updatedAt
        WHERE userId = :userId AND monthStart = :monthStart
        """
    )
    suspend fun updateMonthlyBudget(
        userId: Long,
        monthStart: Long,
        totalBudgetAmount: Double,
        updatedAt: Long
    ): Int

    @Query(
        """
        SELECT * FROM budgets
        WHERE userId = :userId AND monthStart = :monthStart
        LIMIT 1
        """
    )
    fun observeMonthlyBudget(userId: Long, monthStart: Long): Flow<BudgetEntity?>
}
