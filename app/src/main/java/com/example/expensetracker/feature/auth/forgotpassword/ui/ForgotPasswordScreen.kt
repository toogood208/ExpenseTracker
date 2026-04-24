package com.example.expensetracker.feature.auth.forgotpassword.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensetracker.components.AppButton
import com.example.expensetracker.components.AppField
import com.example.expensetracker.feature.auth.forgotpassword.data.ForgotPasswordUiState
import com.example.expensetracker.feature.auth.forgotpassword.event.ForgotPasswordEvent
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.AppDimens
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.SupportingText

@Composable
fun ForgotPasswordScreen(
    uiState: ForgotPasswordUiState,
    onEvent: (ForgotPasswordEvent) -> Unit,
    modifier: Modifier = Modifier,
    onBackToLoginClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = AppBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    horizontal = AppDimens.screenHorizontalPadding,
                    vertical = AppDimens.screenVerticalPadding
                ),
            verticalArrangement = Arrangement.Center
        ) {
            ForgotPasswordHeader()

            Spacer(modifier = Modifier.height(AppDimens.space40))

            AppField(
                label = "Email Address",
                value = uiState.email,
                onValueChange = { onEvent(ForgotPasswordEvent.EmailChanged(it)) },
                placeholder = "john@company.com",
                icon = Icons.Outlined.Email,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                isError = uiState.emailError != null,
                supportingText = uiState.emailError
            )

            Spacer(modifier = Modifier.height(AppDimens.space34))

            AppButton(
                text = if (uiState.isSubmitting) "Sending Reset Link" else "Send Reset Link",
                onClick = { onEvent(ForgotPasswordEvent.Submit) },
                enabled = !uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
                showTrailingArrow = true
            )

            Spacer(modifier = Modifier.height(AppDimens.space24))

            Text(
                text = "Back to Login",
                style = MaterialTheme.typography.labelLarge,
                color = BrandBlue,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(onClick = onBackToLoginClick)
                    .padding(AppDimens.space8)
            )
        }
    }
}

@Composable
private fun ForgotPasswordHeader() {
    Column(
        modifier = Modifier.padding(horizontal = AppDimens.headerHorizontalInset)
    ) {
        Text(
            text = "Forgot Password",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(modifier = Modifier.height(AppDimens.space8))
        Text(
            text = "Enter your email and we'll send you a reset link.",
            style = MaterialTheme.typography.bodyMedium,
            color = SupportingText
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFEFD)
@Composable
private fun ForgotPasswordScreenPreview() {
    ExpenseTrackerTheme {
        ForgotPasswordScreen(
            uiState = ForgotPasswordUiState(),
            onEvent = {}
        )
    }
}
