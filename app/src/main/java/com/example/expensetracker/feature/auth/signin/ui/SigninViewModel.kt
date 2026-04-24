package com.example.expensetracker.feature.auth.signin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.security.PasswordHasher
import com.example.expensetracker.app.AppRoute
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.feature.auth.signin.data.SigninUiState
import com.example.expensetracker.feature.auth.signin.effect.SigninEffect
import com.example.expensetracker.feature.auth.signin.event.SigninEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SigninViewModel(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
    private val passwordHasher: PasswordHasher
) : ViewModel() {
    private val _uiState = MutableStateFlow(SigninUiState())
    val uiState = _uiState.asStateFlow()
    private val _effect = MutableSharedFlow<SigninEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: SigninEvent) {
        when (event) {
            is SigninEvent.EmailChanged -> {
                _uiState.update { it.copy(email = event.value.trim(), emailError = null) }
            }

            is SigninEvent.PasswordChanged -> {
                _uiState.update { it.copy(password = event.value, passwordError = null) }
            }

            SigninEvent.TogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }

            SigninEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val state = uiState.value

        val emailError = if (!android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches()) {
            "Enter valid email address"
        } else {
            null
        }

        val passwordError = if (state.password.isBlank()) {
            "Password is required"
        } else {
            null
        }

        val isNotValid = emailError != null || passwordError != null
        if (isNotValid) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    emailError = null,
                    passwordError = null
                )
            }

            val user = authRepository.findUserByEmail(state.email)

            when {
                user == null -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            passwordError = "Invalid credentials"
                        )
                    }
                }

                !passwordHasher.matches(state.password, user.passwordHash) -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            passwordError = "Invalid credentials"
                        )
                    }
                }

                user.verificationStatus != VerificationStatus.VERIFIED -> {
                    sessionRepository.setPendingVerificationUser(user.id)
                    _uiState.update { it.copy(isSubmitting = false) }
                    val resumeRoute = when (user.verificationStatus) {
                        VerificationStatus.PENDING_EMAIL -> AppRoute.Otp.createRoute(user.email)
                        VerificationStatus.EMAIL_VERIFIED,
                        VerificationStatus.LIVENESS_PENDING,
                        VerificationStatus.FAILED -> AppRoute.FacialVerification.createRoute(user.email)
                        VerificationStatus.VERIFIED -> AppRoute.Dashboard.route
                    }
                    _effect.emit(SigninEffect.ResumeVerification(resumeRoute))
                }

                else -> {
                    sessionRepository.setLoggedInUser(user.id)
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effect.emit(SigninEffect.NavigateToDashboard)
                }
            }
        }
    }
}
