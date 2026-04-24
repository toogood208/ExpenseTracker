package com.example.expensetracker.feature.allocation.create.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.repository.AllocationRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.feature.allocation.create.data.AllocationCreateUiState
import com.example.expensetracker.feature.allocation.create.effect.AllocationCreateEffect
import com.example.expensetracker.feature.allocation.create.event.AllocationCreateEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AllocationCreateViewModel(
    private val sessionRepository: SessionRepository,
    private val allocationRepository: AllocationRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AllocationCreateUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<AllocationCreateEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: AllocationCreateEvent) {
        when (event) {
            is AllocationCreateEvent.NameChanged -> {
                _uiState.update { it.copy(name = event.value, nameError = null, generalError = null) }
            }
            is AllocationCreateEvent.NotesChanged -> {
                _uiState.update { it.copy(notes = event.value, generalError = null) }
            }
            is AllocationCreateEvent.BudgetChanged -> {
                val formatted = formatBudgetInput(event.value)
                _uiState.update { it.copy(budget = formatted, budgetError = null, generalError = null) }
            }
            AllocationCreateEvent.Save -> save()
        }
    }

    private fun save() {
        val state = uiState.value
        val nameError = if (state.name.trim().isBlank()) "Enter a category name" else null
        val rawBudget = state.budget.replace(",", "")
        val budgetValue = rawBudget.toDoubleOrNull()
        val budgetError = when {
            rawBudget.isBlank() -> "Enter a budget amount"
            budgetValue == null -> "Enter a valid amount"
            budgetValue <= 0.0 -> "Budget must be greater than zero"
            else -> null
        }

        if (nameError != null || budgetError != null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    budgetError = budgetError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null) }
            val session = sessionRepository.observeSession().first()
            val userId = session.currentUserId

            if (userId == null) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        generalError = "You need to be signed in to create a category"
                    )
                }
                return@launch
            }

            allocationRepository.createAllocation(
                userId = userId,
                name = state.name,
                notes = state.notes,
                budgetAmount = budgetValue ?: 0.0,
                createdAt = System.currentTimeMillis()
            )

            _uiState.update { it.copy(isSaving = false) }
            _effect.emit(AllocationCreateEffect.NavigateBack)
        }
    }

    private fun formatBudgetInput(input: String): String {
        val sanitized = input.filter { it.isDigit() || it == '.' }
        if (sanitized.isBlank()) return ""

        val parts = sanitized.split('.', limit = 2)
        val integerDigits = parts.firstOrNull().orEmpty()
            .trimStart('0')
            .ifEmpty { if (sanitized.startsWith("0")) "0" else "" }

        val formattedInteger = integerDigits
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()

        if (parts.size == 1) {
            return formattedInteger
        }

        val decimalPart = parts[1].filter(Char::isDigit)
        return buildString {
            append(formattedInteger.ifEmpty { "0" })
            append('.')
            append(decimalPart)
        }
    }
}
