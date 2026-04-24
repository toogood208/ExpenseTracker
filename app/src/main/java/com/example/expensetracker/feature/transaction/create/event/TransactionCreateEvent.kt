package com.example.expensetracker.feature.transaction.create.event

sealed interface TransactionCreateEvent {
    data class TitleChanged(val value: String) : TransactionCreateEvent
    data class NotesChanged(val value: String) : TransactionCreateEvent
    data class AmountChanged(val value: String) : TransactionCreateEvent
    data class AllocationSelected(val allocationId: Long) : TransactionCreateEvent
    data class TransactionDateChanged(val value: Long) : TransactionCreateEvent
    data object Save : TransactionCreateEvent
}
