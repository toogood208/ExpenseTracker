package com.example.expensetracker.feature.auth.forgotpassword.data

data class ForgotPasswordUiState(
    val email: String = "",
    val isSubmitting: Boolean = false,
    val emailError: String? = null
)
