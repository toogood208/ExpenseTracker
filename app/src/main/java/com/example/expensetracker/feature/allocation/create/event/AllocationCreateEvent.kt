package com.example.expensetracker.feature.allocation.create.event

sealed interface AllocationCreateEvent {
    data class NameChanged(val value: String) : AllocationCreateEvent
    data class NotesChanged(val value: String) : AllocationCreateEvent
    data class BudgetChanged(val value: String) : AllocationCreateEvent
    data object Save : AllocationCreateEvent
}
