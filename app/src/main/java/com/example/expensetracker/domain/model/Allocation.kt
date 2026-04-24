package com.example.expensetracker.domain.model

data class Allocation(
    val id: Long,
    val userId: Long,
    val name: String,
    val notes: String,
    val budgetAmount: Double,
    val spentAmount: Double,
    val iconKey: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    val remainingAmount: Double
        get() = (budgetAmount - spentAmount).coerceAtLeast(0.0)
}
