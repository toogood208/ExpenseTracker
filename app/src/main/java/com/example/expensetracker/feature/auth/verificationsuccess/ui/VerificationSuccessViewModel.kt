package com.example.expensetracker.feature.auth.verificationsuccess.ui

import androidx.lifecycle.ViewModel
import com.example.expensetracker.feature.auth.verificationsuccess.data.VerificationSuccessUiState
import com.example.expensetracker.feature.auth.verificationsuccess.event.VerificationSuccessEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class VerificationSuccessViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(VerificationSuccessUiState())
    val uiState = _uiState.asStateFlow()

    fun onEvent(event: VerificationSuccessEvent) {
        when (event) {
            VerificationSuccessEvent.GoToDashboard -> Unit
        }
    }
}
