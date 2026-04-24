package com.example.expensetracker.feature.allocation.create.data

data class AllocationCreateUiState(
    val name: String = "",
    val notes: String = "",
    val budget: String = "",
    val isSaving: Boolean = false,
    val nameError: String? = null,
    val budgetError: String? = null,
    val generalError: String? = null
)
