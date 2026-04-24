package com.example.expensetracker.app

import android.net.Uri
import com.example.expensetracker.domain.model.TransactionType

sealed class AppRoute(val route: String) {

    data object AllocationCreate : AppRoute("allocations/new")
    data object AllocationList : AppRoute("allocations")
    data object Dashboard : AppRoute("dashboard")
    data object FacialVerification : AppRoute("facialVerification/{email}") {
        fun createRoute(email: String): String = "facialVerification/${Uri.encode(email)}"
    }
    data object ForgotPassword : AppRoute("forgotPassword")
    data object TransactionCreate : AppRoute("transactions/new/{type}") {
        fun createRoute(type: TransactionType): String = "transactions/new/${type.name.lowercase()}"
    }
    data object TransactionList : AppRoute("transactions")
    data object SignIn : AppRoute("signIn")
    data object SignUp : AppRoute("signUp")
    data object VerificationSuccess : AppRoute("verificationSuccess")
    data object Otp : AppRoute("otp/{email}") {
        fun createRoute(email: String): String = "otp/${Uri.encode(email)}"
    }
}
