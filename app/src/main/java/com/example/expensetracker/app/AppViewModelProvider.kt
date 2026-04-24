package com.example.expensetracker.app

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetracker.ExpenseTrackerApplication
import com.example.expensetracker.feature.allocation.create.ui.AllocationCreateViewModel
import com.example.expensetracker.feature.allocation.list.ui.AllocationListViewModel
import com.example.expensetracker.feature.auth.facialverification.ui.FacialVerificationViewModel
import com.example.expensetracker.feature.auth.forgotpassword.ui.ForgotPasswordViewModel
import com.example.expensetracker.feature.auth.otp.ui.OtpViewModel
import com.example.expensetracker.feature.auth.signin.ui.SigninViewModel
import com.example.expensetracker.feature.auth.signup.ui.SignupViewModel
import com.example.expensetracker.feature.auth.verificationsuccess.ui.VerificationSuccessViewModel
import com.example.expensetracker.feature.dashboard.ui.DashboardViewModel
import com.example.expensetracker.feature.transaction.create.ui.TransactionCreateViewModel
import com.example.expensetracker.feature.transaction.list.ui.TransactionListViewModel

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val container = expenseTrackerApplication().appContainer
            DashboardViewModel(
                sessionRepository = container.sessionRepository,
                authRepository = container.authRepository,
                biometricSettingsRepository = container.biometricSettingsRepository,
                allocationRepository = container.allocationRepository,
                transactionRepository = container.transactionRepository
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            AllocationListViewModel(
                sessionRepository = container.sessionRepository,
                allocationRepository = container.allocationRepository
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            AllocationCreateViewModel(
                sessionRepository = container.sessionRepository,
                allocationRepository = container.allocationRepository
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            SignupViewModel(
                authRepository = container.authRepository,
                otpRepository = container.otpRepository,
                verificationSessionRepository = container.verificationSessionRepository,
                sessionRepository = container.sessionRepository,
                passwordHasher = container.passwordHasher,
                otpCodeGenerator = container.otpCodeGenerator,
                otpNotificationManager = container.otpNotificationManager
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            SigninViewModel(
                authRepository = container.authRepository,
                sessionRepository = container.sessionRepository,
                passwordHasher = container.passwordHasher
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            ForgotPasswordViewModel(
                authRepository = container.authRepository,
                otpRepository = container.otpRepository,
                verificationSessionRepository = container.verificationSessionRepository,
                otpCodeGenerator = container.otpCodeGenerator
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            OtpViewModel(
                savedStateHandle = createSavedStateHandle(),
                authRepository = container.authRepository,
                otpRepository = container.otpRepository,
                sessionRepository = container.sessionRepository,
                verificationSessionRepository = container.verificationSessionRepository
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            FacialVerificationViewModel(
                savedStateHandle = createSavedStateHandle(),
                authRepository = container.authRepository,
                verificationSessionRepository = container.verificationSessionRepository,
                sessionRepository = container.sessionRepository,
                faceEmbeddingComparator = container.faceEmbeddingComparator,
                faceImageStore = container.faceImageStore
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            TransactionCreateViewModel(
                savedStateHandle = createSavedStateHandle(),
                sessionRepository = container.sessionRepository,
                allocationRepository = container.allocationRepository,
                transactionRepository = container.transactionRepository
            )
        }

        initializer {
            val container = expenseTrackerApplication().appContainer
            TransactionListViewModel(
                sessionRepository = container.sessionRepository,
                transactionRepository = container.transactionRepository
            )
        }

        initializer {
            VerificationSuccessViewModel()
        }
    }
}

private fun CreationExtras.expenseTrackerApplication(): ExpenseTrackerApplication {
    return this[APPLICATION_KEY] as ExpenseTrackerApplication
}
