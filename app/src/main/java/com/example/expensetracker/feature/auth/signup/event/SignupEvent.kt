package com.example.expensetracker.feature.auth.signup.event

sealed interface SignupEvent {
    data class FullNameChanged(val value: String) : SignupEvent
    data class EmailChanged(val value: String) : SignupEvent
    data class PasswordChanged(val value: String) : SignupEvent
    data object TogglePasswordVisibility : SignupEvent
    data object Submit : SignupEvent
}