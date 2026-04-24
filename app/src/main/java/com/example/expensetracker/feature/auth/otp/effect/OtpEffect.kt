package com.example.expensetracker.feature.auth.otp.effect

sealed interface OtpEffect {
    data class NavigateToFacialVerification(val email: String) : OtpEffect
}
