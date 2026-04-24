package com.example.expensetracker.feature.auth.otp.event

sealed interface OtpEvent {
    data class CodeChanged(val value: String) : OtpEvent
    data object Submit : OtpEvent
    data object ResendCode : OtpEvent
}
