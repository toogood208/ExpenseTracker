package com.example.expensetracker.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.expensetracker.ExpenseTrackerApplication
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.feature.allocation.create.effect.AllocationCreateEffect
import com.example.expensetracker.feature.allocation.create.ui.AllocationCreateScreen
import com.example.expensetracker.feature.allocation.create.ui.AllocationCreateViewModel
import com.example.expensetracker.feature.allocation.list.ui.AllocationListScreen
import com.example.expensetracker.feature.allocation.list.ui.AllocationListViewModel
import com.example.expensetracker.feature.auth.forgotpassword.effect.ForgotPasswordEffect
import com.example.expensetracker.feature.auth.forgotpassword.ui.ForgotPasswordScreen
import com.example.expensetracker.feature.auth.forgotpassword.ui.ForgotPasswordViewModel
import com.example.expensetracker.feature.auth.facialverification.effect.FacialVerificationEffect
import com.example.expensetracker.feature.auth.facialverification.ui.FacialVerificationScreen
import com.example.expensetracker.feature.auth.facialverification.ui.FacialVerificationViewModel
import com.example.expensetracker.feature.auth.otp.ui.OtpScreen
import com.example.expensetracker.feature.auth.otp.ui.OtpViewModel
import com.example.expensetracker.feature.auth.otp.effect.OtpEffect
import com.example.expensetracker.feature.auth.signin.ui.SigninScreen
import com.example.expensetracker.feature.auth.signin.ui.SigninViewModel
import com.example.expensetracker.feature.auth.signin.effect.SigninEffect
import com.example.expensetracker.feature.auth.signup.effect.SignupEffect
import com.example.expensetracker.feature.auth.signup.ui.SignupScreen
import com.example.expensetracker.feature.auth.signup.ui.SignupViewModel
import com.example.expensetracker.feature.auth.verificationsuccess.ui.VerificationSuccessScreen
import com.example.expensetracker.feature.auth.verificationsuccess.ui.VerificationSuccessViewModel
import com.example.expensetracker.feature.dashboard.ui.DashboardScreen
import com.example.expensetracker.feature.dashboard.ui.DashboardViewModel
import com.example.expensetracker.feature.transaction.create.effect.TransactionCreateEffect
import com.example.expensetracker.feature.transaction.create.ui.TransactionCreateScreen
import com.example.expensetracker.feature.transaction.create.ui.TransactionCreateViewModel
import com.example.expensetracker.feature.transaction.list.ui.TransactionListScreen
import com.example.expensetracker.feature.transaction.list.ui.TransactionListViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun ExpenseTrackerApp() {
    RequestNotificationPermission()
    val application = LocalContext.current.applicationContext as ExpenseTrackerApplication
    val startDestination by produceState<String?>(initialValue = null, application) {
        val session = application.appContainer.sessionRepository.observeSession().first()
        val route = when {
            session.isLoggedIn && session.currentUserId != null -> AppRoute.Dashboard.route
            session.pendingVerificationUserId != null -> {
                val pendingUser = application.appContainer.authRepository.getUserById(
                    session.pendingVerificationUserId
                )
                when (pendingUser?.verificationStatus) {
                    VerificationStatus.PENDING_EMAIL -> {
                        AppRoute.Otp.createRoute(pendingUser.email)
                    }
                    VerificationStatus.EMAIL_VERIFIED,
                    VerificationStatus.LIVENESS_PENDING -> {
                        AppRoute.FacialVerification.createRoute(pendingUser.email)
                    }
                    VerificationStatus.FAILED -> {
                        AppRoute.FacialVerification.createRoute(pendingUser.email)
                    }
                    VerificationStatus.VERIFIED -> {
                        application.appContainer.sessionRepository.setPendingVerificationUser(null)
                        AppRoute.SignIn.route
                    }
                    null -> {
                        application.appContainer.sessionRepository.setPendingVerificationUser(null)
                        AppRoute.SignUp.route
                    }
                }
            }
            else -> AppRoute.SignUp.route
        }
        value = route
    }
    val navController = rememberNavController()
    val appViewModelFactory = AppViewModelProvider.Factory

    if (startDestination == null) {
        Surface(modifier = Modifier.fillMaxSize()) {}
        return
    }

    Surface(modifier = Modifier.fillMaxSize()) {

        NavHost(
            navController = navController,
            startDestination = startDestination!!
        ) {
            composable(route = AppRoute.AllocationCreate.route) {
                val allocationCreateViewModel = viewModel<AllocationCreateViewModel>(
                    factory = appViewModelFactory
                )
                val uiState by allocationCreateViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(allocationCreateViewModel) {
                    allocationCreateViewModel.effect.collect { effect ->
                        when (effect) {
                            AllocationCreateEffect.NavigateBack -> navController.popBackStack()
                        }
                    }
                }

                AllocationCreateScreen(
                    uiState = uiState,
                    onEvent = allocationCreateViewModel::onEvent,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(route = AppRoute.AllocationList.route) {
                val allocationListViewModel = viewModel<AllocationListViewModel>(
                    factory = appViewModelFactory
                )
                val uiState by allocationListViewModel.uiState.collectAsStateWithLifecycle()

                AllocationListScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onAddAllocationClick = {
                        navController.navigate(AppRoute.AllocationCreate.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(route = AppRoute.Dashboard.route) {
                val dashboardViewModel = viewModel<DashboardViewModel>(factory = appViewModelFactory)
                val uiState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
                val scope = rememberCoroutineScope()

                DashboardScreen(
                    uiState = uiState,
                    onViewAllAllocations = {
                        navController.navigate(AppRoute.AllocationList.route) {
                            launchSingleTop = true
                        }
                    },
                    onAddAllocation = {
                        navController.navigate(AppRoute.AllocationCreate.route) {
                            launchSingleTop = true
                        }
                    },
                    onAddTransaction = {
                        navController.navigate(AppRoute.TransactionCreate.createRoute(TransactionType.WITHDRAW)) {
                            launchSingleTop = true
                        }
                    },
                    onViewAllTransactions = {
                        navController.navigate(AppRoute.TransactionList.route) {
                            launchSingleTop = true
                        }
                    },
                    onBiometricSettingChange = { enabled ->
                        scope.launch {
                            application.appContainer.biometricSettingsRepository.setBiometricEnabled(enabled)
                        }
                    },
                    onSignOut = {
                        scope.launch {
                            application.appContainer.sessionRepository.clearSession()
                            navController.navigate(AppRoute.SignIn.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    },
                    onDeposit = {
                        navController.navigate(AppRoute.TransactionCreate.createRoute(TransactionType.DEPOSIT)) {
                            launchSingleTop = true
                        }
                    },
                    onWithdraw = {
                        navController.navigate(AppRoute.TransactionCreate.createRoute(TransactionType.WITHDRAW)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(route = AppRoute.ForgotPassword.route) {
                val forgotPasswordViewModel = viewModel<ForgotPasswordViewModel>(
                    factory = appViewModelFactory
                )
                val uiState by forgotPasswordViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(forgotPasswordViewModel) {
                    forgotPasswordViewModel.effect.collect { effect ->
                        when (effect) {
                            is ForgotPasswordEffect.ShowResetSent -> {
                                navController.navigate(AppRoute.SignIn.route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }

                ForgotPasswordScreen(
                    uiState = uiState,
                    onEvent = forgotPasswordViewModel::onEvent,
                    onBackToLoginClick = {
                        navController.navigate(AppRoute.SignIn.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = AppRoute.FacialVerification.route,
                arguments = listOf(
                    navArgument("email") { type = NavType.StringType }
                )
            ) {
                val facialVerificationViewModel = viewModel<FacialVerificationViewModel>(
                    factory = appViewModelFactory
                )
                val uiState by facialVerificationViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(facialVerificationViewModel) {
                    facialVerificationViewModel.effect.collect { effect ->
                        when (effect) {
                            FacialVerificationEffect.NavigateToSuccess -> {
                                navController.navigate(AppRoute.VerificationSuccess.route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }

                FacialVerificationScreen(
                    uiState = uiState,
                    onEvent = facialVerificationViewModel::onEvent,
                    onSkipClick = {
                        navController.navigate(AppRoute.Dashboard.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onCancelClick = {
                        navController.navigate(AppRoute.SignIn.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = AppRoute.Otp.route,
                arguments = listOf(
                    navArgument("email") { type = NavType.StringType }
                )
            ) {
                val otpViewModel = viewModel<OtpViewModel>(factory = appViewModelFactory)
                val uiState by otpViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(otpViewModel) {
                    otpViewModel.effect.collect { effect ->
                        when (effect) {
                            is OtpEffect.NavigateToFacialVerification -> {
                                navController.navigate(
                                    AppRoute.FacialVerification.createRoute(effect.email)
                                ) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }

                OtpScreen(
                    uiState = uiState,
                    onEvent = otpViewModel::onEvent,
                    onBackToLoginClick = {
                        navController.navigate(AppRoute.SignIn.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(route = AppRoute.VerificationSuccess.route) {
                val verificationSuccessViewModel = viewModel<VerificationSuccessViewModel>(
                    factory = appViewModelFactory
                )
                val uiState by verificationSuccessViewModel.uiState.collectAsStateWithLifecycle()

                VerificationSuccessScreen(
                    uiState = uiState,
                    onEvent = verificationSuccessViewModel::onEvent,
                    onGoToDashboardClick = {
                        navController.navigate(AppRoute.Dashboard.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = AppRoute.TransactionCreate.route,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType }
                )
            ) {
                val transactionCreateViewModel = viewModel<TransactionCreateViewModel>(
                    factory = appViewModelFactory
                )
                val uiState by transactionCreateViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(transactionCreateViewModel) {
                    transactionCreateViewModel.effect.collect { effect ->
                        when (effect) {
                            TransactionCreateEffect.NavigateBack -> navController.popBackStack()
                        }
                    }
                }

                TransactionCreateScreen(
                    uiState = uiState,
                    onEvent = transactionCreateViewModel::onEvent,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(route = AppRoute.TransactionList.route) {
                val transactionListViewModel = viewModel<TransactionListViewModel>(
                    factory = appViewModelFactory
                )
                val uiState by transactionListViewModel.uiState.collectAsStateWithLifecycle()

                TransactionListScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onQuickAddClick = {
                        navController.navigate(AppRoute.TransactionCreate.createRoute(TransactionType.WITHDRAW)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(route = AppRoute.SignIn.route) {
                val signinViewModel = viewModel<SigninViewModel>(factory = appViewModelFactory)
                val uiState by signinViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(signinViewModel) {
                    signinViewModel.effect.collect { effect ->
                        when (effect) {
                            SigninEffect.NavigateToDashboard -> {
                                navController.navigate(AppRoute.Dashboard.route) {
                                    launchSingleTop = true
                                }
                            }
                            is SigninEffect.ResumeVerification -> {
                                navController.navigate(effect.route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }

                SigninScreen(
                    uiState = uiState,
                    onEvent = signinViewModel::onEvent,
                    onForgotPasswordClick = {
                        navController.navigate(AppRoute.ForgotPassword.route) {
                            launchSingleTop = true
                        }
                    },
                    onSignupClick = {
                        navController.navigate(AppRoute.SignUp.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(route = AppRoute.SignUp.route) {
                val signupViewModel = viewModel<SignupViewModel>(factory = appViewModelFactory)
                val uiState by signupViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(signupViewModel) {
                    signupViewModel.effect.collect { effect ->
                        when (effect) {
                            is SignupEffect.NavigateToOtp -> {
                                navController.navigate(
                                    AppRoute.Otp.createRoute(effect.email)
                                ) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }

                SignupScreen(
                    uiState = uiState,
                    onEvent = signupViewModel::onEvent,
                    onLoginClick = {
                        navController.navigate(AppRoute.SignIn.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        val alreadyGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!alreadyGranted) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
