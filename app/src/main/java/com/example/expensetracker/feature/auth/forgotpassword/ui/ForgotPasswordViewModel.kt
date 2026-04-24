package com.example.expensetracker.feature.auth.forgotpassword.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.otp.OtpCodeGenerator
import com.example.expensetracker.feature.auth.forgotpassword.data.ForgotPasswordUiState
import com.example.expensetracker.feature.auth.forgotpassword.effect.ForgotPasswordEffect
import com.example.expensetracker.feature.auth.forgotpassword.event.ForgotPasswordEvent
import com.example.expensetracker.domain.model.OtpPurpose
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.model.VerificationType
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.OtpRepository
import com.example.expensetracker.domain.repository.VerificationSessionRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository,
    private val otpRepository: OtpRepository,
    private val verificationSessionRepository: VerificationSessionRepository,
    private val otpCodeGenerator: OtpCodeGenerator
) : ViewModel() {
    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState = _uiState.asStateFlow()
    private val _effect = MutableSharedFlow<ForgotPasswordEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: ForgotPasswordEvent) {
        when (event) {
            is ForgotPasswordEvent.EmailChanged -> {
                _uiState.update { it.copy(email = event.value.trim(), emailError = null) }
            }

            ForgotPasswordEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val state = uiState.value
        val emailError = if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            "Enter valid email address"
        } else {
            null
        }

        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    emailError = null
                )
            }

            val user = authRepository.findUserByEmail(state.email)
            if (user == null) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        emailError = "No account found for this email"
                    )
                }
                return@launch
            }

            val now = System.currentTimeMillis()
            otpRepository.invalidatePendingOtps(user.id, OtpPurpose.FORGOT_PASSWORD, now)
            otpRepository.createOtp(
                userId = user.id,
                code = otpCodeGenerator.generate(),
                purpose = OtpPurpose.FORGOT_PASSWORD,
                expiresAt = now + OTP_EXPIRATION_MILLIS,
                createdAt = now
            )
            verificationSessionRepository.createSession(
                userId = user.id,
                type = VerificationType.PASSWORD_RESET,
                provider = "local",
                providerSessionId = null,
                status = VerificationStatus.EMAIL_VERIFIED,
                createdAt = now
            )

            _uiState.update { it.copy(isSubmitting = false) }
            _effect.emit(ForgotPasswordEffect.ShowResetSent(state.email))
        }
    }

    companion object {
        private const val OTP_EXPIRATION_MILLIS = 5 * 60 * 1000L
    }
}
