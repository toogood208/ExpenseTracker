package com.example.expensetracker.feature.auth.forgotpassword.effect

sealed interface ForgotPasswordEffect {
    data class ShowResetSent(val email: String) : ForgotPasswordEffect
}
