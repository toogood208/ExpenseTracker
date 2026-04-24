package com.example.expensetracker.feature.transaction.create.effect

sealed interface TransactionCreateEffect {
    data object NavigateBack : TransactionCreateEffect
}
