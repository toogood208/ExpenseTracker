package com.example.expensetracker.feature.auth.signup.effect

sealed interface SignupEffect {
    data class NavigateToOtp(val email: String) : SignupEffect
}
