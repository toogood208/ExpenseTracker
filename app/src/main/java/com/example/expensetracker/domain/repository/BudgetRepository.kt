package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    fun observeMonthlyBudget(userId: Long, monthStart: Long): Flow<Budget?>

    suspend fun syncMonthlyBudget(
        userId: Long,
        monthStart: Long,
        totalBudgetAmount: Double,
        updatedAt: Long
    )
}
