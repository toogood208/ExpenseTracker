package com.example.expensetracker.feature.auth.otp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.AppButton
import com.example.expensetracker.feature.auth.otp.data.OtpUiState
import com.example.expensetracker.feature.auth.otp.event.OtpEvent
import com.example.expensetracker.ui.theme.AccentBlue
import com.example.expensetracker.ui.theme.AppDimens
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.ui.theme.FieldBorder
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.SupportingText
import com.example.expensetracker.ui.theme.White

@Composable
fun OtpScreen(
    uiState: OtpUiState,
    onEvent: (OtpEvent) -> Unit,
    modifier: Modifier = Modifier,
    onBackToLoginClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = AccentBlue.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = AppDimens.screenHorizontalPadding,
                    vertical = AppDimens.space32
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BrandHeader()

            Spacer(modifier = Modifier.height(AppDimens.space24))

            VerificationCard(
                uiState = uiState,
                onEvent = onEvent
            )

            Spacer(modifier = Modifier.height(AppDimens.space24))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onBackToLoginClick)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = null,
                    tint = MutedText
                )
                Spacer(modifier = Modifier.width(AppDimens.space2))
                Text(
                    text = "Return to login",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.AccountBalance,
            contentDescription = null,
            tint = Ink
        )
        Spacer(modifier = Modifier.width(AppDimens.space8))
        Text(
            text = "Surveying Expenses",
            style = MaterialTheme.typography.titleMedium,
            color = Ink
        )
    }
}

@Composable
private fun VerificationCard(
    uiState: OtpUiState,
    onEvent: (OtpEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = White,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(
                horizontal = AppDimens.space24,
                vertical = AppDimens.space32
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = AccentBlue,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.MailOutline,
                contentDescription = null,
                tint = BrandBlue
            )
        }

        Spacer(modifier = Modifier.height(AppDimens.space24))

        Text(
            text = "Verify your identity",
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(AppDimens.space8))

        Text(
            text = "We've sent a 6-digit security code\nto",
            style = MaterialTheme.typography.bodyMedium,
            color = SupportingText
        )

        Spacer(modifier = Modifier.height(AppDimens.space8))

        Text(
            text = uiState.email.ifBlank { "professional@example.com" },
            style = MaterialTheme.typography.bodyMedium,
            color = Ink
        )

        Spacer(modifier = Modifier.height(AppDimens.space24))

        OtpCodeField(
            code = uiState.code,
            onCodeChanged = { onEvent(OtpEvent.CodeChanged(it)) }
        )

        if (uiState.codeError != null) {
            Spacer(modifier = Modifier.height(AppDimens.space8))
            Text(
                text = uiState.codeError,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(AppDimens.space24))

        AppButton(
            text = if (uiState.isSubmitting) "Verifying Code" else "Verify Code",
            onClick = { onEvent(OtpEvent.Submit) },
            enabled = !uiState.isSubmitting,
            showTrailingArrow = true
        )

        Spacer(modifier = Modifier.height(AppDimens.space24))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Didn't receive the code? ",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText
            )
            Text(
                text = "Resend code",
                style = MaterialTheme.typography.labelLarge,
                color = BrandBlue,
                modifier = Modifier.clickable { onEvent(OtpEvent.ResendCode) }
            )
        }
    }
}

@Composable
private fun OtpCodeField(
    code: String,
    onCodeChanged: (String) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    BasicTextField(
        value = code,
        onValueChange = onCodeChanged,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        singleLine = true,
        cursorBrush = SolidColor(BrandBlue),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppDimens.space8)
            ) {
                repeat(6) { index ->
                    val char = code.getOrNull(index)?.toString() ?: ""
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(
                                width = 1.dp,
                                color = FieldBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .background(
                                color = White,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (char.isBlank()) "\u2022" else char,
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                    }
                }
            }
        }
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF4F7FF)
@Composable
private fun OtpScreenPreview() {
    ExpenseTrackerTheme {
        OtpScreen(
            uiState = OtpUiState(email = "professional@example.com"),
            onEvent = {}
        )
    }
}
