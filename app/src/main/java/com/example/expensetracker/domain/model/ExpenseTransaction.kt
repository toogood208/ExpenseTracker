package com.example.expensetracker.domain.model

data class ExpenseTransaction(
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
