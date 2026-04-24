package com.example.expensetracker.data.repository

import androidx.room.withTransaction
import com.example.expensetracker.data.local.dao.AllocationDao
import com.example.expensetracker.data.local.dao.TransactionDao
import com.example.expensetracker.data.local.dao.TransactionWithAllocation
import com.example.expensetracker.data.local.db.ExpenseTrackerDatabase
import com.example.expensetracker.data.local.entity.TransactionEntity
import com.example.expensetracker.domain.model.ExpenseTransaction
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl(
    private val database: ExpenseTrackerDatabase,
    private val transactionDao: TransactionDao,
    private val allocationDao: AllocationDao
) : TransactionRepository {
    override fun observeTransactions(userId: Long): Flow<List<ExpenseTransaction>> {
        return transactionDao.observeByUserId(userId).map { transactions ->
            transactions.map(TransactionWithAllocation::toDomain)
        }
    }

    override fun observeRecentTransactions(userId: Long, limit: Int): Flow<List<ExpenseTransaction>> {
        return transactionDao.observeRecentByUserId(userId, limit).map { transactions ->
            transactions.map(TransactionWithAllocation::toDomain)
        }
    }

    override suspend fun createTransaction(
        userId: Long,
        allocationId: Long,
        title: String,
        notes: String,
        type: TransactionType,
        amount: Double,
        transactionDate: Long,
        createdAt: Long
    ): Long = database.withTransaction {
        val transactionId = transactionDao.insert(
            TransactionEntity(
                userId = userId,
                allocationId = allocationId,
                title = title.trim(),
                notes = notes.trim(),
                type = type,
                amount = amount,
                transactionDate = transactionDate,
                createdAt = createdAt,
                updatedAt = createdAt
            )
        )
        allocationDao.adjustSpentAmount(
            allocationId = allocationId,
            delta = if (type == TransactionType.WITHDRAW) amount else -amount,
            updatedAt = createdAt
        )
        transactionId
    }
}

private fun TransactionWithAllocation.toDomain(): ExpenseTransaction = ExpenseTransaction(
    id = id,
    userId = userId,
    allocationId = allocationId,
    title = title,
    notes = notes,
    type = type,
    amount = amount,
    transactionDate = transactionDate,
    createdAt = createdAt,
    updatedAt = updatedAt,
    allocationName = allocationName,
    allocationIconKey = allocationIconKey
)
