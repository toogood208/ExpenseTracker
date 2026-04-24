package com.example.expensetracker.feature.allocation.list.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.repository.AllocationRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.feature.allocation.list.data.AllocationListUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class AllocationListViewModel(
    sessionRepository: SessionRepository,
    allocationRepository: AllocationRepository
) : ViewModel() {
    val uiState = sessionRepository.observeSession()
        .map { it.currentUserId }
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf(AllocationListUiState())
            } else {
                allocationRepository.observeAllocations(userId).map { allocations ->
                    AllocationListUiState(allocations = allocations)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AllocationListUiState())
}
