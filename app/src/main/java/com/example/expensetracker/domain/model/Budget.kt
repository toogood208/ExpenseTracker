package com.example.expensetracker.domain.model

data class Budget(
    val id: Long,
    val userId: Long,
    val monthStart: Long,
    val totalBudgetAmount: Double,
    val createdAt: Long,
    val updatedAt: Long
)
