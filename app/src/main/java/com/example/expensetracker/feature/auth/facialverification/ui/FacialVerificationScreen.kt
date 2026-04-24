package com.example.expensetracker.feature.auth.facialverification.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.expensetracker.feature.auth.facialverification.data.FacialVerificationUiState
import com.example.expensetracker.feature.auth.facialverification.data.LivenessChallengeStep
import com.example.expensetracker.feature.auth.facialverification.event.FacialVerificationEvent
import com.example.expensetracker.ui.theme.AccentBlue
import com.example.expensetracker.ui.theme.AppDimens
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.BrandBlueDark
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.ui.theme.FieldBorder
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.SupportingText
import com.example.expensetracker.ui.theme.White

@Composable
fun FacialVerificationScreen(
    uiState: FacialVerificationUiState,
    onEvent: (FacialVerificationEvent) -> Unit,
    modifier: Modifier = Modifier,
    onCancelClick: () -> Unit = {},
    onSkipClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var permissionMessage by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            permissionMessage = null
            onEvent(FacialVerificationEvent.StartVerification)
        } else {
            permissionMessage = "Camera permission is required for liveness verification"
        }
    }

    fun startVerification() {
        val permissionGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (permissionGranted) {
            permissionMessage = null
            onEvent(FacialVerificationEvent.StartVerification)
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = AppBackground
    ) {
        val message = uiState.errorMessage ?: permissionMessage
        val guidance = uiState.currentStep?.instruction ?: uiState.guidanceText
        val statusText = when {
            message != null -> message
            uiState.isSubmitting -> "Analyzing your face and finalizing verification"
            uiState.statusMessage != null -> uiState.statusMessage
            else -> "We need to perform a quick liveness check"
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = AppDimens.screenHorizontalPadding,
                    vertical = 32.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AccentBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = Ink,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Identity Verification",
                style = MaterialTheme.typography.headlineLarge,
                color = Ink,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(AppDimens.space8))

            Text(
                text = "We need to perform a quick liveness check",
                style = MaterialTheme.typography.bodyMedium,
                color = SupportingText
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = AccentBlue,
                tonalElevation = 2.dp,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = if (message != null) MaterialTheme.colorScheme.error else BrandBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = guidance,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (message != null) MaterialTheme.colorScheme.error else Ink
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .size(284.dp)
                    .clip(CircleShape)
                    .background(AccentBlue)
                    .border(
                        border = BorderStroke(5.dp, BrandBlue),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                FaceLivenessCamera(
                    isActive = uiState.isVerificationActive,
                    onFrameAnalyzed = { frame ->
                        onEvent(FacialVerificationEvent.FrameAnalyzed(frame))
                    },
                    onError = { messageText ->
                        onEvent(FacialVerificationEvent.CameraError(messageText))
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )

                if (!uiState.isVerificationActive) {
                    Icon(
                        imageVector = Icons.Outlined.Videocam,
                        contentDescription = null,
                        tint = Ink.copy(alpha = 0.18f),
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = White,
                border = BorderStroke(1.dp, FieldBorder)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = Ink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "End-to-end encrypted",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = if (message != null) MaterialTheme.colorScheme.error else MutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            uiState.similarityScore?.let { score ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Similarity score: ${"%.2f".format(score)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandBlueDark
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = ::startVerification,
                enabled = !uiState.isSubmitting && !uiState.isVerificationActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandBlue,
                    disabledContainerColor = BrandBlue.copy(alpha = 0.55f),
                    contentColor = White,
                    disabledContentColor = White
                )
            ) {
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            uiState.isSubmitting -> "Finalizing Verification"
                            uiState.isVerificationActive -> "Verification In Progress"
                            else -> "Start Verification"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (!uiState.isVerificationActive && !uiState.isSubmitting) {
                        Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Skip",
                style = MaterialTheme.typography.labelLarge,
                color = BrandBlue,
                modifier = Modifier
                    .clickable(onClick = onSkipClick)
                    .padding(vertical = AppDimens.space8)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Cancel",
                style = MaterialTheme.typography.labelLarge,
                color = BrandBlue,
                modifier = Modifier
                    .clickable(onClick = onCancelClick)
                    .padding(vertical = AppDimens.space8)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FacialVerificationScreenPreview() {
    ExpenseTrackerTheme {
        FacialVerificationScreen(
            uiState = FacialVerificationUiState(
                isVerificationActive = true,
                currentStep = LivenessChallengeStep.LOOK_RIGHT,
                completedSteps = listOf(
                    LivenessChallengeStep.LOOK_LEFT
                ),
                statusMessage = "1/4 checks completed."
            ),
            onEvent = {}
        )
    }
}
