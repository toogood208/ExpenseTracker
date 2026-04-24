package com.example.expensetracker.feature.auth.signup.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.notification.OtpNotificationManager
import com.example.expensetracker.data.otp.OtpCodeGenerator
import com.example.expensetracker.data.security.PasswordHasher
import com.example.expensetracker.domain.model.OtpPurpose
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.model.VerificationType
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.OtpRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.domain.repository.VerificationSessionRepository
import com.example.expensetracker.feature.auth.signup.effect.SignupEffect
import com.example.expensetracker.feature.auth.signup.data.SignupUiState
import com.example.expensetracker.feature.auth.signup.event.SignupEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SignupViewModel(
    private val authRepository: AuthRepository,
    private val otpRepository: OtpRepository,
    private val verificationSessionRepository: VerificationSessionRepository,
    private val sessionRepository: SessionRepository,
    private val passwordHasher: PasswordHasher,
    private val otpCodeGenerator: OtpCodeGenerator,
    private val otpNotificationManager: OtpNotificationManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignupUiState())
    val uiState = _uiState.asStateFlow()
    private val _effect = MutableSharedFlow<SignupEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: SignupEvent) {
        when (event) {
            is SignupEvent.FullNameChanged -> {
                _uiState.update { it.copy(fullName = event.value, fullNameError = null) }
            }

            is SignupEvent.EmailChanged -> {
                _uiState.update { it.copy(email = event.value.trim(), emailError = null) }
            }

            is SignupEvent.PasswordChanged -> {
                _uiState.update { it.copy(password = event.value, passwordError = null) }
            }

            SignupEvent.TogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }

            SignupEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val state = uiState.value

        val fullNameError = validateFullName(state.fullName)
        val emailError = if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email)
                .matches()
        ) "Enter valid email address" else null

        val passwordError = if (state.password.length < 8) "Minimum of 8 characters" else null

        val isNotValid = fullNameError != null || emailError != null || passwordError != null
        if (isNotValid) {
            _uiState.update {
                it.copy(fullNameError = fullNameError, emailError = emailError, passwordError = passwordError)
            }

            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    fullNameError = null,
                    emailError = null,
                    passwordError = null
                )
            }

            val existingUser = authRepository.findUserByEmail(state.email)
            if (existingUser != null) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        emailError = "Email already exists"
                    )
                }
                return@launch
            }

            val now = System.currentTimeMillis()
            val userId = authRepository.createUser(
                fullName = state.fullName,
                email = state.email,
                passwordHash = passwordHasher.hash(state.password),
                createdAt = now
            )
            sessionRepository.setPendingVerificationUser(userId)

            otpRepository.invalidatePendingOtps(userId, OtpPurpose.SIGNUP, now)
            val otpCode = otpCodeGenerator.generate()
            otpRepository.createOtp(
                userId = userId,
                code = otpCode,
                purpose = OtpPurpose.SIGNUP,
                expiresAt = now + OTP_EXPIRATION_MILLIS,
                createdAt = now
            )
            otpNotificationManager.showSignupOtpNotification(
                email = state.email,
                code = otpCode
            )
            verificationSessionRepository.createSession(
                userId = userId,
                type = VerificationType.OTP,
                provider = "local",
                providerSessionId = null,
                status = VerificationStatus.PENDING_EMAIL,
                createdAt = now
            )

            _uiState.update { it.copy(isSubmitting = false) }
            _effect.emit(SignupEffect.NavigateToOtp(state.email))
        }
    }

    private fun validateFullName(fullName: String): String? {
        val nameParts = fullName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        return when {
            nameParts.isEmpty() -> "Full name is required"
            nameParts.size < 2 -> "Last name is required"
            else -> null
        }
    }

    companion object {
        private const val OTP_EXPIRATION_MILLIS = 5 * 60 * 1000L
    }
}
