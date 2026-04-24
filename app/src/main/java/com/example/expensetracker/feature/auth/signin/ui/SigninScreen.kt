package com.example.expensetracker.feature.auth.signin.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensetracker.components.AppButton
import com.example.expensetracker.components.AppField
import com.example.expensetracker.feature.auth.signin.data.SigninUiState
import com.example.expensetracker.feature.auth.signin.event.SigninEvent
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.AppDimens
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.SupportingText

@Composable
fun SigninScreen(
    uiState: SigninUiState,
    onEvent: (SigninEvent) -> Unit,
    modifier: Modifier = Modifier,
    onForgotPasswordClick: () -> Unit = {},
    onSignupClick: () -> Unit = {}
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
            SigninHeader()

            Spacer(modifier = Modifier.height(AppDimens.space40))

            AppField(
                label = "Email Address",
                value = uiState.email,
                onValueChange = { onEvent(SigninEvent.EmailChanged(it)) },
                placeholder = "john@company.com",
                icon = Icons.Outlined.Email,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                isError = uiState.emailError != null,
                supportingText = uiState.emailError
            )

            Spacer(modifier = Modifier.height(AppDimens.space18))

            AppField(
                label = "Password",
                value = uiState.password,
                onValueChange = { onEvent(SigninEvent.PasswordChanged(it)) },
                placeholder = "........",
                icon = Icons.Outlined.Lock,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                visualTransformation = if (uiState.isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                isError = uiState.passwordError != null,
                supportingText = uiState.passwordError,
                trailingContent = {
                    Icon(
                        imageVector = if (uiState.isPasswordVisible) {
                            Icons.Outlined.VisibilityOff
                        } else {
                            Icons.Outlined.Visibility
                        },
                        contentDescription = if (uiState.isPasswordVisible) {
                            "Hide password"
                        } else {
                            "Show password"
                        },
                        tint = MutedText,
                        modifier = Modifier.clickable {
                            onEvent(SigninEvent.TogglePasswordVisibility)
                        }
                    )
                }
            )

            Spacer(modifier = Modifier.height(AppDimens.space8))

            Text(
                text = "Forgot Password?",
                style = MaterialTheme.typography.labelLarge,
                color = BrandBlue,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(onClick = onForgotPasswordClick)
            )

            Spacer(modifier = Modifier.height(AppDimens.space34))

            AppButton(
                text = if (uiState.isSubmitting) "Signing In" else "Sign In",
                onClick = { onEvent(SigninEvent.Submit) },
                enabled = !uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
                showTrailingArrow = true
            )

            Spacer(modifier = Modifier.height(AppDimens.space28))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don't have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandBlue,
                    modifier = Modifier.clickable(onClick = onSignupClick)
                )
            }
        }
    }
}

@Composable
private fun SigninHeader() {
    Column(
        modifier = Modifier.padding(horizontal = AppDimens.headerHorizontalInset)
    ) {
        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(modifier = Modifier.height(AppDimens.space8))
        Text(
            text = "Sign in to manage your expenses securely.",
            style = MaterialTheme.typography.bodyMedium,
            color = SupportingText
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFEFD)
@Composable
private fun SigninScreenPreview() {
    ExpenseTrackerTheme {
        SigninScreen(
            uiState = SigninUiState(),
            onEvent = {}
        )
    }
}
