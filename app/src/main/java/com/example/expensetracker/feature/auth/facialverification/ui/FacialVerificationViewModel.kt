package com.example.expensetracker.feature.auth.facialverification.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.biometric.FaceComparisonResult
import com.example.expensetracker.data.biometric.FaceEmbeddingComparator
import com.example.expensetracker.data.biometric.FaceImageStore
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.domain.repository.VerificationSessionRepository
import com.example.expensetracker.feature.auth.facialverification.data.FacialVerificationUiState
import com.example.expensetracker.feature.auth.facialverification.data.LivenessChallengeStep
import com.example.expensetracker.feature.auth.facialverification.data.LivenessFrameResult
import com.example.expensetracker.feature.auth.facialverification.effect.FacialVerificationEffect
import com.example.expensetracker.feature.auth.facialverification.event.FacialVerificationEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FacialVerificationViewModel(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val verificationSessionRepository: VerificationSessionRepository,
    private val sessionRepository: SessionRepository,
    private val faceEmbeddingComparator: FaceEmbeddingComparator,
    private val faceImageStore: FaceImageStore
) : ViewModel() {
    private val _uiState = MutableStateFlow(FacialVerificationUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<FacialVerificationEffect>()
    val effect = _effect.asSharedFlow()

    private val email: String = Uri.decode(savedStateHandle["email"] ?: "")
    private var referenceFaceBitmap: Bitmap? = null
    private var isFaceMatchRequired = false
    private var blinkPhase = BlinkPhase.IDLE
    private var pendingStepMatches = 0

    fun onEvent(event: FacialVerificationEvent) {
        when (event) {
            FacialVerificationEvent.StartVerification -> startVerification()
            is FacialVerificationEvent.FrameAnalyzed -> handleFrame(event.frame)
            is FacialVerificationEvent.CameraError -> {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = event.message
                    )
                }
            }
            FacialVerificationEvent.ClearError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun startVerification() {
        referenceFaceBitmap = null
        isFaceMatchRequired = faceEmbeddingComparator.isAvailable()
        blinkPhase = BlinkPhase.IDLE
        pendingStepMatches = 0

        _uiState.update {
            it.copy(
                isVerificationActive = true,
                isSubmitting = false,
                currentStep = STEP_SEQUENCE.first(),
                completedSteps = emptyList(),
                guidanceText = STEP_SEQUENCE.first().instruction,
                errorMessage = null,
                statusMessage = if (isFaceMatchRequired) {
                    "Camera is live. Complete each liveness prompt in order."
                } else {
                    "Camera is live. Complete each liveness prompt in order. Face match model not found, so signup will use liveness-only verification."
                },
                similarityScore = null
            )
        }
    }

    private fun handleFrame(frame: LivenessFrameResult) {
        val state = uiState.value
        if (!state.isVerificationActive || state.isSubmitting) return

        when {
            frame.faceCount == 0 -> {
                resetPendingProgress("No face detected. Move into the frame.")
                return
            }

            frame.faceCount > 1 -> {
                resetPendingProgress("Only one face should be visible.")
                return
            }

            !frame.isFaceCentered -> {
                resetPendingProgress("Center your face inside the guide.")
                return
            }

            !frame.isFaceLargeEnough -> {
                resetPendingProgress("Move a little closer to the camera.")
                return
            }
        }

        val faceBitmap = frame.faceBitmap ?: run {
            resetPendingProgress("Hold still while the camera captures your face.")
            return
        }

        if (isFaceMatchRequired && referenceFaceBitmap == null) {
            referenceFaceBitmap = faceBitmap.copy(faceBitmap.config ?: Bitmap.Config.ARGB_8888, false)
            _uiState.update {
                it.copy(statusMessage = "Reference face captured. Continue with the prompts.")
            }
        }

        val currentStep = state.currentStep ?: return
        if (!isCurrentStepSatisfied(currentStep, frame)) {
            pendingStepMatches = 0
            _uiState.update { it.copy(guidanceText = currentStep.instruction) }
            return
        }

        pendingStepMatches += 1
        if (pendingStepMatches < REQUIRED_CONFIRMATION_FRAMES) {
            _uiState.update { it.copy(guidanceText = "Hold it...") }
            return
        }

        pendingStepMatches = 0

        val updatedCompletedSteps = state.completedSteps + currentStep
        val nextStep = STEP_SEQUENCE.firstOrNull { it !in updatedCompletedSteps }

        if (nextStep == null) {
            finalizeVerification(faceBitmap)
            return
        }

        _uiState.update {
            it.copy(
                completedSteps = updatedCompletedSteps,
                currentStep = nextStep,
                guidanceText = nextStep.instruction,
                statusMessage = "${updatedCompletedSteps.size}/${STEP_SEQUENCE.size} checks completed."
            )
        }
    }

    private fun isCurrentStepSatisfied(
        currentStep: LivenessChallengeStep,
        frame: LivenessFrameResult
    ): Boolean {
        return when (currentStep) {
            LivenessChallengeStep.LOOK_RIGHT -> frame.yaw > LOOK_RIGHT_THRESHOLD
            LivenessChallengeStep.LOOK_LEFT -> frame.yaw < LOOK_LEFT_THRESHOLD
            LivenessChallengeStep.BLINK_ONCE -> isBlinkSatisfied(frame)
            LivenessChallengeStep.SMILE -> (frame.smileProbability ?: 0f) >= SMILE_THRESHOLD
        }
    }

    private fun isBlinkSatisfied(frame: LivenessFrameResult): Boolean {
        val leftEye = frame.leftEyeOpenProbability ?: return false
        val rightEye = frame.rightEyeOpenProbability ?: return false
        val bothEyesOpen = leftEye >= EYES_OPEN_THRESHOLD && rightEye >= EYES_OPEN_THRESHOLD
        val bothEyesClosed = leftEye <= EYES_CLOSED_THRESHOLD && rightEye <= EYES_CLOSED_THRESHOLD

        return when (blinkPhase) {
            BlinkPhase.IDLE -> {
                if (bothEyesOpen) {
                    blinkPhase = BlinkPhase.STARTED_OPEN
                }
                false
            }

            BlinkPhase.STARTED_OPEN -> {
                if (bothEyesClosed) {
                    blinkPhase = BlinkPhase.CLOSED
                }
                false
            }

            BlinkPhase.CLOSED -> {
                if (bothEyesOpen) {
                    blinkPhase = BlinkPhase.COMPLETED
                    true
                } else {
                    false
                }
            }

            BlinkPhase.COMPLETED -> true
        }
    }

    private fun finalizeVerification(faceBitmap: Bitmap) {
        if (!isFaceMatchRequired) {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isSubmitting = true,
                        guidanceText = "Finalizing verification..."
                    )
                }
                completeVerification(faceBitmap, null)
            }
            return
        }

        val referenceBitmap = referenceFaceBitmap ?: return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    guidanceText = "Finalizing verification..."
                )
            }

            when (val comparison = faceEmbeddingComparator.compare(referenceBitmap, faceBitmap)) {
                is FaceComparisonResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = comparison.message
                        )
                    }
                }

                is FaceComparisonResult.Success -> {
                    val averageScore = comparison.value.averageScore
                    if (averageScore < FACE_MATCH_THRESHOLD) {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                similarityScore = averageScore,
                                errorMessage = "Face match score is too low. Try again in better lighting."
                            )
                        }
                        return@launch
                    }

                    completeVerification(faceBitmap, averageScore)
                }
            }
        }
    }

    private suspend fun completeVerification(faceBitmap: Bitmap, similarityScore: Float?) {
        val user = authRepository.findUserByEmail(email)
        if (user == null) {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    errorMessage = "User not found for verification"
                )
            }
            return
        }

        val now = System.currentTimeMillis()
        val storedFacePath = faceImageStore.saveVerifiedFace(user.id, faceBitmap)

        authRepository.saveLivenessMetadata(
            userId = user.id,
            livenessVendor = if (isFaceMatchRequired) "mlkit+tflite" else "mlkit",
            livenessReferenceId = "liveness-${user.id}-$now",
            facialImagePath = storedFacePath,
            updatedAt = now
        )
        authRepository.updateVerificationStatus(user.id, VerificationStatus.VERIFIED, now)

        val pendingSession = verificationSessionRepository
            .observeSessionsForUser(user.id)
            .first()
            .firstOrNull { it.status == VerificationStatus.LIVENESS_PENDING }

        if (pendingSession != null) {
            verificationSessionRepository.completeSession(
                sessionId = pendingSession.id,
                status = VerificationStatus.VERIFIED,
                completedAt = now
            )
        }

        sessionRepository.setPendingVerificationUser(null)
        sessionRepository.setLoggedInUser(user.id)

        _uiState.update {
            it.copy(
                isVerificationActive = false,
                isSubmitting = false,
                completedSteps = STEP_SEQUENCE,
                currentStep = null,
                guidanceText = "Verification complete",
                statusMessage = if (similarityScore != null) {
                    "Liveness passed. Similarity score: ${"%.2f".format(similarityScore)}"
                } else {
                    "Liveness verification passed."
                },
                similarityScore = similarityScore,
                errorMessage = null
            )
        }
        _effect.emit(FacialVerificationEffect.NavigateToSuccess)
    }

    private fun resetPendingProgress(guidanceText: String) {
        pendingStepMatches = 0
        _uiState.update {
            it.copy(
                guidanceText = guidanceText,
                statusMessage = null
            )
        }
    }

    private enum class BlinkPhase {
        IDLE,
        STARTED_OPEN,
        CLOSED,
        COMPLETED
    }

    private companion object {
        private val STEP_SEQUENCE = LivenessChallengeStep.entries
        private const val REQUIRED_CONFIRMATION_FRAMES = 2
        private const val LOOK_RIGHT_THRESHOLD = 14f
        private const val LOOK_LEFT_THRESHOLD = -14f
        private const val SMILE_THRESHOLD = 0.72f
        private const val EYES_OPEN_THRESHOLD = 0.70f
        private const val EYES_CLOSED_THRESHOLD = 0.30f
        private const val FACE_MATCH_THRESHOLD = 0.30f
    }
}
