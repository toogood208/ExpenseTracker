package com.example.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "allocations",
    indices = [Index(value = ["userId"])]
)
data class AllocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val name: String,
    val notes: String,
    val budgetAmount: Double,
    val spentAmount: Double,
    val iconKey: String,
    val createdAt: Long,
    val updatedAt: Long
)
