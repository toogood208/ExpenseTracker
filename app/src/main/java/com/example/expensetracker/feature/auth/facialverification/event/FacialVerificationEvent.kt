package com.example.expensetracker.feature.auth.facialverification.event

sealed interface FacialVerificationEvent {
    data object StartVerification : FacialVerificationEvent
    data class FrameAnalyzed(
        val frame: com.example.expensetracker.feature.auth.facialverification.data.LivenessFrameResult
    ) : FacialVerificationEvent
    data class CameraError(val message: String) : FacialVerificationEvent
    data object ClearError : FacialVerificationEvent
}
