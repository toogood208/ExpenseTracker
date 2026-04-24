package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.ExpenseTransaction
import com.example.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeTransactions(userId: Long): Flow<List<ExpenseTransaction>>

    fun observeRecentTransactions(userId: Long, limit: Int = 4): Flow<List<ExpenseTransaction>>

    suspend fun createTransaction(
        userId: Long,
        allocationId: Long,
        title: String,
        notes: String,
        type: TransactionType,
        amount: Double,
        transactionDate: Long,
        createdAt: Long
    ): Long
}
