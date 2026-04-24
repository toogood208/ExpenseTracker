package com.example.expensetracker.feature.allocation.list.data

import com.example.expensetracker.domain.model.Allocation

data class AllocationListUiState(
    val allocations: List<Allocation> = emptyList()
)
