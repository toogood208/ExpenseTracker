package com.example.expensetracker.feature.transaction.list.data

data class TransactionListUiState(
    val items: List<TransactionListItemUiState> = emptyList()
)

data class TransactionListItemUiState(
    val title: String,
    val subtitle: String,
    val amountLabel: String,
    val amountPositive: Boolean,
    val dateLabel: String,
    val iconKey: String
)
