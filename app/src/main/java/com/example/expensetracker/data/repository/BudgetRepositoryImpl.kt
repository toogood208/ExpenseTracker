package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.BudgetDao
import com.example.expensetracker.data.local.entity.BudgetEntity
import com.example.expensetracker.domain.model.Budget
import com.example.expensetracker.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetRepositoryImpl(
    private val budgetDao: BudgetDao
) : BudgetRepository {
    override fun observeMonthlyBudget(userId: Long, monthStart: Long): Flow<Budget?> {
        return budgetDao.observeMonthlyBudget(userId, monthStart).map { budget ->
            budget?.toDomain()
        }
    }

    override suspend fun syncMonthlyBudget(
        userId: Long,
        monthStart: Long,
        totalBudgetAmount: Double,
        updatedAt: Long
    ) {
        val rowsUpdated = budgetDao.updateMonthlyBudget(
            userId = userId,
            monthStart = monthStart,
            totalBudgetAmount = totalBudgetAmount,
            updatedAt = updatedAt
        )
        if (rowsUpdated == 0) {
            budgetDao.insert(
                BudgetEntity(
                    userId = userId,
                    monthStart = monthStart,
                    totalBudgetAmount = totalBudgetAmount,
                    createdAt = updatedAt,
                    updatedAt = updatedAt
                )
            )
        }
    }
}

private fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    userId = userId,
    monthStart = monthStart,
    totalBudgetAmount = totalBudgetAmount,
    createdAt = createdAt,
    updatedAt = updatedAt
)
