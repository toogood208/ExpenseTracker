package com.example.expensetracker.feature.auth.signup.data

data class SignupUiState(
    val fullName: String = "",
    val email : String = "",
    val password : String = "",
    val isSubmitting : Boolean = false,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false
)