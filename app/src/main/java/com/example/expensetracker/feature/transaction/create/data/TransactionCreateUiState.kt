package com.example.expensetracker.feature.transaction.create.data

import com.example.expensetracker.domain.model.Allocation
import com.example.expensetracker.domain.model.TransactionType

data class TransactionCreateUiState(
    val type: TransactionType = TransactionType.WITHDRAW,
    val title: String = "",
    val notes: String = "",
    val amount: String = "",
    val transactionDate: Long = System.currentTimeMillis(),
    val selectedAllocationId: Long? = null,
    val availableAllocations: List<Allocation> = emptyList(),
    val isSaving: Boolean = false,
    val titleError: String? = null,
    val amountError: String? = null,
    val allocationError: String? = null,
    val generalError: String? = null
) {
    val selectedAllocationName: String
        get() = availableAllocations.firstOrNull { it.id == selectedAllocationId }?.name.orEmpty()

    val screenTitle: String
        get() = if (type == TransactionType.DEPOSIT) "Add Money" else "Withdraw Funds"

    val actionLabel: String
        get() = if (type == TransactionType.DEPOSIT) "Deposit" else "Withdraw"
}
