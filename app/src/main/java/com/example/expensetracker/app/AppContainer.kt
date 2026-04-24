package com.example.expensetracker.app

import android.content.Context
import androidx.room.Room
import com.example.expensetracker.data.biometric.FaceEmbeddingComparator
import com.example.expensetracker.data.biometric.FaceImageStore
import com.example.expensetracker.data.local.db.ExpenseTrackerDatabase
import com.example.expensetracker.data.notification.OtpNotificationManager
import com.example.expensetracker.data.otp.OtpCodeGenerator
import com.example.expensetracker.data.repository.AllocationRepositoryImpl
import com.example.expensetracker.data.repository.AuthRepositoryImpl
import com.example.expensetracker.data.repository.BiometricSettingsRepositoryImpl
import com.example.expensetracker.data.repository.BudgetRepositoryImpl
import com.example.expensetracker.data.repository.OtpRepositoryImpl
import com.example.expensetracker.data.repository.SessionRepositoryImpl
import com.example.expensetracker.data.repository.TransactionRepositoryImpl
import com.example.expensetracker.data.repository.VerificationSessionRepositoryImpl
import com.example.expensetracker.data.security.PasswordHasher
import com.example.expensetracker.data.session.sessionDataStore
import com.example.expensetracker.domain.repository.AllocationRepository
import com.example.expensetracker.domain.repository.AuthRepository
import com.example.expensetracker.domain.repository.BiometricSettingsRepository
import com.example.expensetracker.domain.repository.BudgetRepository
import com.example.expensetracker.domain.repository.OtpRepository
import com.example.expensetracker.domain.repository.SessionRepository
import com.example.expensetracker.domain.repository.TransactionRepository
import com.example.expensetracker.domain.repository.VerificationSessionRepository

class AppContainer(context: Context) {
    val database: ExpenseTrackerDatabase = Room.databaseBuilder(
        context,
        ExpenseTrackerDatabase::class.java,
        ExpenseTrackerDatabase.NAME
    ).addMigrations(
        ExpenseTrackerDatabase.MIGRATION_1_2,
        ExpenseTrackerDatabase.MIGRATION_2_3,
        ExpenseTrackerDatabase.MIGRATION_3_4,
        ExpenseTrackerDatabase.MIGRATION_4_5
    ).build()

    val budgetRepository: BudgetRepository = BudgetRepositoryImpl(database.budgetDao())
    val allocationRepository: AllocationRepository = AllocationRepositoryImpl(
        database.allocationDao(),
        budgetRepository
    )
    val authRepository: AuthRepository = AuthRepositoryImpl(database.userDao())
    val otpRepository: OtpRepository = OtpRepositoryImpl(database.otpCodeDao())
    val transactionRepository: TransactionRepository = TransactionRepositoryImpl(
        database = database,
        transactionDao = database.transactionDao(),
        allocationDao = database.allocationDao()
    )
    val verificationSessionRepository: VerificationSessionRepository =
        VerificationSessionRepositoryImpl(database.verificationSessionDao())
    val sessionRepository: SessionRepository = SessionRepositoryImpl(context.sessionDataStore)
    val biometricSettingsRepository: BiometricSettingsRepository =
        BiometricSettingsRepositoryImpl(context.sessionDataStore)
    val passwordHasher = PasswordHasher()
    val otpCodeGenerator = OtpCodeGenerator()
    val otpNotificationManager = OtpNotificationManager(context)
    val faceEmbeddingComparator = FaceEmbeddingComparator(context)
    val faceImageStore = FaceImageStore(context)
}
