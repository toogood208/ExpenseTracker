package com.example.expensetracker.feature.allocation.create.effect

sealed interface AllocationCreateEffect {
    data object NavigateBack : AllocationCreateEffect
}
