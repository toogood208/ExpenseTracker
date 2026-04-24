package com.example.expensetracker.feature.auth.facialverification.data

data class FacialVerificationUiState(
    val isVerificationActive: Boolean = false,
    val isSubmitting: Boolean = false,
    val currentStep: LivenessChallengeStep? = null,
    val completedSteps: List<LivenessChallengeStep> = emptyList(),
    val guidanceText: String = "Centre your face in the frame",
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val similarityScore: Float? = null
)
