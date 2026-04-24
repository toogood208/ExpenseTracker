package com.example.expensetracker.feature.allocation.create.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.components.AppButton
import com.example.expensetracker.components.AppField
import com.example.expensetracker.feature.allocation.create.data.AllocationCreateUiState
import com.example.expensetracker.feature.allocation.create.event.AllocationCreateEvent
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.FieldBackground
import com.example.expensetracker.ui.theme.FieldBorder
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.ManropeFontFamily
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.White

@Composable
fun AllocationCreateScreen(
    uiState: AllocationCreateUiState,
    onEvent: (AllocationCreateEvent) -> Unit,
    onBackClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CategoryTopBar(onBackClick = onBackClick)

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AppField(
                        label = "CATEGORY NAME",
                        value = uiState.name,
                        onValueChange = { onEvent(AllocationCreateEvent.NameChanged(it)) },
                        placeholder = "John Doe",
                        icon = Icons.Outlined.PersonOutline,
                        isError = uiState.nameError != null,
                        supportingText = uiState.nameError
                    )

                    Column {
                        Text(
                            text = "NOTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = uiState.notes,
                            onValueChange = { onEvent(AllocationCreateEvent.NotesChanged(it)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(128.dp),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = MutedText
                                )
                            },
                            placeholder = {
                                Text(
                                    text = "What was this for?",
                                    color = MutedText.copy(alpha = 0.6f)
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = FieldBackground,
                                unfocusedContainerColor = FieldBackground,
                                focusedBorderColor = BrandBlue,
                                unfocusedBorderColor = FieldBorder
                            ),
                            shape = RoundedCornerShape(18.dp)
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "CATEGORY BUDGET",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = FieldBackground,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (uiState.budgetError != null) {
                                MaterialTheme.colorScheme.error
                            } else {
                                FieldBorder
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .background(BrandBlue, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "USD",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedTextField(
                                value = uiState.budget,
                                onValueChange = { onEvent(AllocationCreateEvent.BudgetChanged(it)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 88.dp),
                                prefix = {
                                    Text(
                                        text = "$",
                                        style = TextStyle(
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 28.sp
                                        ),
                                        color = MutedText
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 40.sp,
                                    lineHeight = 44.sp,
                                    color = BrandBlue
                                ),
                                placeholder = {
                                    Text(
                                        text = "0.00",
                                        style = TextStyle(
                                            fontFamily = ManropeFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 40.sp,
                                            lineHeight = 44.sp
                                        ),
                                        color = BrandBlue.copy(alpha = 0.45f)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                isError = uiState.budgetError != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    errorContainerColor = Color.Transparent,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    disabledBorderColor = Color.Transparent,
                                    errorBorderColor = Color.Transparent
                                )
                            )
                        }
                    }

                    if (uiState.budgetError != null) {
                        Text(
                            text = uiState.budgetError,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (uiState.generalError != null) {
                Text(
                    text = uiState.generalError,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            AppButton(
                text = if (uiState.isSaving) "Saving..." else "Save Up!",
                onClick = { onEvent(AllocationCreateEvent.Save) },
                enabled = !uiState.isSaving
            )
        }
    }
}

@Composable
private fun CategoryTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(White, RoundedCornerShape(24.dp))
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = BrandBlue,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.size(20.dp))

        Text(
            text = "New Category",
            style = TextStyle(
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 30.sp
            ),
            color = BrandBlue
        )
    }
}
