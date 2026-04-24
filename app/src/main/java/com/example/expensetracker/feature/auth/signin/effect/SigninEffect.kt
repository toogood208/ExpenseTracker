package com.example.expensetracker.feature.auth.signin.effect

sealed interface SigninEffect {
    data object NavigateToDashboard : SigninEffect
    data class ResumeVerification(val route: String) : SigninEffect
}
