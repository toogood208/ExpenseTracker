package com.example.expensetracker.feature.transaction.list.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.ExpenseTransaction
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import com.example.expensetracker.feature.transaction.list.data.TransactionListItemUiState
import com.example.expensetracker.feature.transaction.list.data.TransactionListUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionListViewModel(
    sessionRepository: SessionRepository,
    transactionRepository: TransactionRepository
) : ViewModel() {
    val uiState = sessionRepository.observeSession()
        .map { it.currentUserId }
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf(TransactionListUiState())
            } else {
                transactionRepository.observeTransactions(userId).map { transactions ->
                    TransactionListUiState(
                        items = transactions.map { it.toUiState() }
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TransactionListUiState())
}

private fun ExpenseTransaction.toUiState(): TransactionListItemUiState {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    val positive = type == TransactionType.DEPOSIT
    val prefix = if (positive) "+" else "-"
    val category = if (positive) "DEPOSIT" else allocationName.uppercase(Locale.getDefault())
    return TransactionListItemUiState(
        title = title,
        subtitle = "$category • ${transactionDate.toLedgerTime()}",
        amountLabel = "$prefix${formatter.format(amount)}",
        amountPositive = positive,
        dateLabel = transactionDate.toLedgerDate(),
        iconKey = allocationIconKey
    )
}

private fun Long.toLedgerDate(): String =
    SimpleDateFormat("MMM dd", Locale.US).format(Date(this)).uppercase(Locale.US)

private fun Long.toLedgerTime(): String =
    SimpleDateFormat("h:mm a", Locale.US).format(Date(this))
