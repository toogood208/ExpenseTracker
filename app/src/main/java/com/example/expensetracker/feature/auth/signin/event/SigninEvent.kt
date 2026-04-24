package com.example.expensetracker.feature.auth.signin.event

sealed interface SigninEvent {
    data class EmailChanged(val value: String) : SigninEvent
    data class PasswordChanged(val value: String) : SigninEvent
    data object TogglePasswordVisibility : SigninEvent
    data object Submit : SigninEvent
}
