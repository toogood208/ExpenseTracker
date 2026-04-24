package com.example.expensetracker.feature.auth.verificationsuccess.event

sealed interface VerificationSuccessEvent {
    data object GoToDashboard : VerificationSuccessEvent
}
