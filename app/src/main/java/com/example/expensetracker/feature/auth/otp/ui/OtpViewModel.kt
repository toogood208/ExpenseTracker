package com.example.expensetracker.feature.auth.otp.ui

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.feature.auth.otp.data.OtpUiState
import com.example.expensetracker.feature.auth.otp.effect.OtpEffect
import com.example.expensetracker.feature.auth.otp.event.OtpEvent
import com.example.expensetracker.domain.model.OtpPurpose
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.model.VerificationType
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.OtpRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.domain.repository.VerificationSessionRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OtpViewModel(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val otpRepository: OtpRepository,
    private val sessionRepository: SessionRepository,
    private val verificationSessionRepository: VerificationSessionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        OtpUiState(
            email = Uri.decode(savedStateHandle["email"] ?: "")
        )
    )
    val uiState = _uiState.asStateFlow()
    private val _effect = MutableSharedFlow<OtpEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: OtpEvent) {
        when (event) {
            is OtpEvent.CodeChanged -> {
                val digitsOnly = event.value.filter(Char::isDigit).take(6)
                _uiState.update { it.copy(code = digitsOnly, codeError = null) }
            }

            OtpEvent.Submit -> submit()
            OtpEvent.ResendCode -> {
                _uiState.update { it.copy(codeError = null) }
                // TODO handle resend
            }
        }
    }

    private fun submit() {
        val state = uiState.value
        val codeError = if (state.code.length != 6) "Enter the 6-digit code" else null

        if (codeError != null) {
            _uiState.update { it.copy(codeError = codeError) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    codeError = null
                )
            }

            val user = authRepository.findUserByEmail(state.email)
            if (user == null) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        codeError = "User not found for verification"
                    )
                }
                return@launch
            }

            val now = System.currentTimeMillis()
            val otpId = otpRepository.findActiveOtp(
                userId = user.id,
                code = state.code,
                purpose = OtpPurpose.SIGNUP,
                now = now
            )

            if (otpId == null) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        codeError = "Invalid or expired code"
                    )
                }
                return@launch
            }

            otpRepository.consumeOtp(otpId, now)
            authRepository.updateVerificationStatus(user.id, VerificationStatus.EMAIL_VERIFIED, now)
            sessionRepository.setPendingVerificationUser(user.id)
            verificationSessionRepository.createSession(
                userId = user.id,
                type = VerificationType.LIVENESS,
                provider = "local",
                providerSessionId = null,
                status = VerificationStatus.LIVENESS_PENDING,
                createdAt = now
            )

            _uiState.update { it.copy(isSubmitting = false) }
            _effect.emit(OtpEffect.NavigateToFacialVerification(state.email))
        }
    }
}
