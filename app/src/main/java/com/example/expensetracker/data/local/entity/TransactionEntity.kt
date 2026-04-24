package com.example.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.expensetracker.domain.model.TransactionType

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["allocationId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val allocationId: Long,
    val title: String,
    val notes: String,
    val type: TransactionType,
    val amount: Double,
    val transactionDate: Long,
    val createdAt: Long,
    val updatedAt: Long
)
