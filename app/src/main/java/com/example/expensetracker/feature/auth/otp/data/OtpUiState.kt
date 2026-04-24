package com.example.expensetracker.feature.auth.otp.data

data class OtpUiState(
    val email: String = "",
    val code: String = "",
    val isSubmitting: Boolean = false,
    val codeError: String? = null
)
