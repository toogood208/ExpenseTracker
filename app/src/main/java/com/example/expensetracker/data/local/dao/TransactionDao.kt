package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.local.entity.TransactionEntity
import com.example.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: TransactionEntity): Long

    @Query(
        """
        SELECT
            t.id AS id,
            t.userId AS userId,
            t.allocationId AS allocationId,
            t.title AS title,
            t.notes AS notes,
            t.type AS type,
            t.amount AS amount,
            t.transactionDate AS transactionDate,
            t.createdAt AS createdAt,
            t.updatedAt AS updatedAt,
            a.name AS allocationName,
            a.iconKey AS allocationIconKey
        FROM transactions t
        INNER JOIN allocations a ON a.id = t.allocationId
        WHERE t.userId = :userId
        ORDER BY t.transactionDate DESC, t.createdAt DESC
        """
    )
    fun observeByUserId(userId: Long): Flow<List<TransactionWithAllocation>>

    @Query(
        """
        SELECT
            t.id AS id,
            t.userId AS userId,
            t.allocationId AS allocationId,
            t.title AS title,
            t.notes AS notes,
            t.type AS type,
            t.amount AS amount,
            t.transactionDate AS transactionDate,
            t.createdAt AS createdAt,
            t.updatedAt AS updatedAt,
            a.name AS allocationName,
            a.iconKey AS allocationIconKey
        FROM transactions t
        INNER JOIN allocations a ON a.id = t.allocationId
        WHERE t.userId = :userId
        ORDER BY t.transactionDate DESC, t.createdAt DESC
        LIMIT :limit
        """
    )
    fun observeRecentByUserId(userId: Long, limit: Int): Flow<List<TransactionWithAllocation>>
}

data class TransactionWithAllocation(
    val id: Long,
    val userId: Long,
    val allocationId: Long,
    val title: String,
    val notes: String,
    val type: TransactionType,
    val amount: Double,
    val transactionDate: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val allocationName: String,
    val allocationIconKey: String
)
