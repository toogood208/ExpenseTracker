package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.Allocation
import kotlinx.coroutines.flow.Flow

interface AllocationRepository {
    fun observeAllocations(userId: Long): Flow<List<Allocation>>

    suspend fun getTotalBudgetForUser(userId: Long): Double

    suspend fun createAllocation(
        userId: Long,
        name: String,
        notes: String,
        budgetAmount: Double,
        createdAt: Long
    ): Long
}
