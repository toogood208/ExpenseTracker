package com.example.expensetracker.feature.auth.signup.ui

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import com.example.expensetracker.components.AppButton
import com.example.expensetracker.components.AppField
import com.example.expensetracker.feature.auth.signup.data.SignupUiState
import com.example.expensetracker.feature.auth.signup.event.SignupEvent
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.AppDimens
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.SupportingText

@Composable
fun SignupScreen(
    uiState: SignupUiState,
    onEvent: (SignupEvent) -> Unit,
    modifier: Modifier = Modifier,
    onLoginClick: () -> Unit = {}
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
            SignupHeader()

            Spacer(modifier = Modifier.height(AppDimens.space40))

            AppField(
                label = "Full Name",
                value = uiState.fullName,
                onValueChange = { onEvent(SignupEvent.FullNameChanged(it)) },
                placeholder = "John Doe",
                icon = Icons.Outlined.Person,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                isError = uiState.fullNameError != null,
                supportingText = uiState.fullNameError
            )

            Spacer(modifier = Modifier.height(AppDimens.space18))

            AppField(
                label = "Email Address",
                value = uiState.email,
                onValueChange = { onEvent(SignupEvent.EmailChanged(it)) },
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
                onValueChange = { onEvent(SignupEvent.PasswordChanged(it)) },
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
                            onEvent(SignupEvent.TogglePasswordVisibility)
                        }
                    )
                }
            )

            Spacer(modifier = Modifier.height(AppDimens.space34))

            AppButton(
                text = if (uiState.isSubmitting) "Signing Up" else "Sign Up",
                onClick = { onEvent(SignupEvent.Submit) },
                enabled = !uiState.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth(),
                showTrailingArrow = true
            )

            Spacer(modifier = Modifier.height(AppDimens.space28))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )
                Text(
                    text = "Log In",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandBlue,
                    modifier = Modifier.clickable(onClick = onLoginClick)
                )
            }
        }
    }
}

@Composable
private fun SignupHeader() {
    Column(
        modifier = Modifier.padding(horizontal = AppDimens.headerHorizontalInset)
    ) {
        Text(
            text = "Create an Account",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(modifier = Modifier.height(AppDimens.space8))
        Text(
            text = "Secure your financial data today.",
            style = MaterialTheme.typography.bodyMedium,
            color = SupportingText
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFEFD)
@Composable
private fun SignupScreenPreview() {
    ExpenseTrackerTheme {
        SignupScreen(
            uiState = SignupUiState(),
            onEvent = {}
        )
    }
}
