package com.example.expensetracker.feature.auth.verificationsuccess.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.expensetracker.components.AppButton
import com.example.expensetracker.feature.auth.verificationsuccess.data.VerificationSuccessUiState
import com.example.expensetracker.feature.auth.verificationsuccess.event.VerificationSuccessEvent
import com.example.expensetracker.ui.theme.AccentBlue
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.AppDimens
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.SupportingText
import com.example.expensetracker.ui.theme.White

@Composable
fun VerificationSuccessScreen(
    uiState: VerificationSuccessUiState,
    onEvent: (VerificationSuccessEvent) -> Unit,
    modifier: Modifier = Modifier,
    onGoToDashboardClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = AppBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = AppDimens.screenHorizontalPadding,
                    vertical = 44.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                color = BrandBlue,
                                shape = RoundedCornerShape(999.dp)
                            )
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .background(
                                color = AccentBlue,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Ink),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = "Verification\nSuccessful",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(AppDimens.space8))

                    Text(
                        text = "Connecting to your account\nsecurely...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SupportingText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(AccentBlue)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (uiState.isConnecting) 0.74f else 1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(BrandBlue)
                        )
                    }

                    Spacer(modifier = Modifier.height(34.dp))

                    AppButton(
                        text = "Go to Dashboard",
                        onClick = {
                            onEvent(VerificationSuccessEvent.GoToDashboard)
                            onGoToDashboardClick()
                        },
                        showTrailingArrow = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            RowWithLockText()
        }
    }
}

@Composable
private fun RowWithLockText() {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = MutedText,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.size(AppDimens.space8))
        Text(
            text = "Secured by Enterprise Grade Encryption",
            style = MaterialTheme.typography.labelMedium,
            color = MutedText
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF4F7FF)
@Composable
private fun VerificationSuccessScreenPreview() {
    ExpenseTrackerTheme {
        VerificationSuccessScreen(
            uiState = VerificationSuccessUiState(),
            onEvent = {}
        )
    }
}
