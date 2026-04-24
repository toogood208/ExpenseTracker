package com.example.expensetracker.feature.auth.facialverification.effect

sealed interface FacialVerificationEffect {
    data object NavigateToSuccess : FacialVerificationEffect
}
