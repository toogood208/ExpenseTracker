package com.example.expensetracker.feature.transaction.create.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.AllocationRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import com.example.expensetracker.feature.transaction.create.data.TransactionCreateUiState
import com.example.expensetracker.feature.transaction.create.effect.TransactionCreateEffect
import com.example.expensetracker.feature.transaction.create.event.TransactionCreateEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TransactionCreateViewModel(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    private val allocationRepository: AllocationRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    private val transactionType = savedStateHandle.get<String>("type")
        ?.uppercase()
        ?.let { value -> runCatching { TransactionType.valueOf(value) }.getOrNull() }
        ?: TransactionType.WITHDRAW

    private val _uiState = MutableStateFlow(TransactionCreateUiState(type = transactionType))
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<TransactionCreateEffect>()
    val effect = _effect.asSharedFlow()

    init {
        viewModelScope.launch {
            val session = sessionRepository.observeSession().first()
            val userId = session.currentUserId
            if (userId != null) {
                allocationRepository.observeAllocations(userId).collect { allocations ->
                    _uiState.update {
                        it.copy(
                            availableAllocations = allocations,
                            selectedAllocationId = it.selectedAllocationId ?: allocations.firstOrNull()?.id
                        )
                    }
                }
            }
        }
    }

    fun onEvent(event: TransactionCreateEvent) {
        when (event) {
            is TransactionCreateEvent.TitleChanged -> {
                _uiState.update { it.copy(title = event.value, titleError = null, generalError = null) }
            }
            is TransactionCreateEvent.NotesChanged -> {
                _uiState.update { it.copy(notes = event.value, generalError = null) }
            }
            is TransactionCreateEvent.AmountChanged -> {
                _uiState.update {
                    it.copy(amount = formatAmountInput(event.value), amountError = null, generalError = null)
                }
            }
            is TransactionCreateEvent.AllocationSelected -> {
                _uiState.update {
                    it.copy(selectedAllocationId = event.allocationId, allocationError = null, generalError = null)
                }
            }
            is TransactionCreateEvent.TransactionDateChanged -> {
                _uiState.update { it.copy(transactionDate = event.value, generalError = null) }
            }
            TransactionCreateEvent.Save -> save()
        }
    }

    private fun save() {
        val state = uiState.value
        val rawAmount = state.amount.replace(",", "")
        val titleError = if (state.title.trim().isBlank()) "Enter a transaction name" else null
        val amountValue = rawAmount.toDoubleOrNull()
        val amountError = when {
            rawAmount.isBlank() -> "Enter an amount"
            amountValue == null -> "Enter a valid amount"
            amountValue <= 0.0 -> "Amount must be greater than zero"
            else -> null
        }
        val allocationError = if (state.selectedAllocationId == null) "Select a category" else null

        if (titleError != null || amountError != null || allocationError != null) {
            _uiState.update {
                it.copy(
                    titleError = titleError,
                    amountError = amountError,
                    allocationError = allocationError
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
                        generalError = "You need to be signed in to add a transaction"
                    )
                }
                return@launch
            }

            transactionRepository.createTransaction(
                userId = userId,
                allocationId = state.selectedAllocationId!!,
                title = state.title,
                notes = state.notes,
                type = state.type,
                amount = amountValue!!,
                transactionDate = state.transactionDate,
                createdAt = System.currentTimeMillis()
            )

            _uiState.update { it.copy(isSaving = false) }
            _effect.emit(TransactionCreateEffect.NavigateBack)
        }
    }

    private fun formatAmountInput(input: String): String {
        val sanitized = input.filter { it.isDigit() || it == '.' }
        if (sanitized.isBlank()) return ""

        val parts = sanitized.split('.', limit = 2)
        val integerDigits = parts.firstOrNull().orEmpty().trimStart('0').ifEmpty {
            if (sanitized.startsWith("0")) "0" else ""
        }
        val formattedInteger = integerDigits
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()

        if (parts.size == 1) return formattedInteger

        val decimalPart = parts[1].filter(Char::isDigit).take(2)
        return buildString {
            append(formattedInteger.ifEmpty { "0" })
            append('.')
            append(decimalPart)
        }
    }
}
