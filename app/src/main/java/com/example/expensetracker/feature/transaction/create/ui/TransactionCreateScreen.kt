package com.example.expensetracker.feature.transaction.create.ui

import android.app.DatePickerDialog
import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Notes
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.components.AppButton
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.feature.transaction.create.data.TransactionCreateUiState
import com.example.expensetracker.feature.transaction.create.event.TransactionCreateEvent
import com.example.expensetracker.ui.theme.AccentBlue
import com.example.expensetracker.ui.theme.AppBackground
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.FieldBackground
import com.example.expensetracker.ui.theme.FieldBorder
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.ManropeFontFamily
import com.example.expensetracker.ui.theme.MutedText
import com.example.expensetracker.ui.theme.White
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TransactionCreateScreen(
    uiState: TransactionCreateUiState,
    onEvent: (TransactionCreateEvent) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var isAllocationMenuExpanded by remember { mutableStateOf(false) }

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
            TransactionTopBar(
                title = uiState.screenTitle,
                onBackClick = onBackClick
            )
            TransactionTabs(isDeposit = uiState.type == TransactionType.DEPOSIT)

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TransactionFieldLabel(if (uiState.type == TransactionType.DEPOSIT) "SOURCE" else "WITHDRAW TO")
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = { onEvent(TransactionCreateEvent.TitleChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = MutedText)
                        },
                        placeholder = {
                            Text(
                                if (uiState.type == TransactionType.DEPOSIT) {
                                    "Salary top-up"
                                } else {
                                    "ATM withdrawal"
                                },
                                color = MutedText.copy(alpha = 0.65f)
                            )
                        },
                        isError = uiState.titleError != null,
                        colors = transactionFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    TransactionFieldLabel("DATE")
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = formatTransactionDate(uiState.transactionDate),
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = MutedText)
                            },
                            readOnly = true,
                            enabled = false,
                            colors = transactionFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable {
                                    context.showDatePicker(uiState.transactionDate) {
                                        onEvent(TransactionCreateEvent.TransactionDateChanged(it))
                                    }
                                }
                        )
                    }

                    TransactionFieldLabel(if (uiState.type == TransactionType.DEPOSIT) "ADD TO CATEGORY" else "WITHDRAW FROM CATEGORY")
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = uiState.selectedAllocationName.ifBlank { "Select category" },
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = MutedText)
                            },
                            colors = transactionFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            isError = uiState.allocationError != null
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { isAllocationMenuExpanded = !isAllocationMenuExpanded }
                        )
                    }

                    if (isAllocationMenuExpanded && uiState.availableAllocations.isNotEmpty()) {
                        AllocationPickerList(
                            allocations = uiState.availableAllocations.map { it.id to it.name },
                            selectedAllocationId = uiState.selectedAllocationId,
                            onAllocationClick = { allocationId ->
                                isAllocationMenuExpanded = false
                                onEvent(TransactionCreateEvent.AllocationSelected(allocationId))
                            }
                        )
                    }

                    if (uiState.titleError != null) TransactionError(uiState.titleError)
                    if (uiState.allocationError != null) TransactionError(uiState.allocationError)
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
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .background(
                                BrandBlue,
                                RoundedCornerShape(topEnd = 16.dp, bottomStart = 16.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "USD",
                            style = MaterialTheme.typography.labelMedium,
                            color = White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TransactionFieldLabel("AMOUNT")

                    OutlinedTextField(
                        value = uiState.amount,
                        onValueChange = { onEvent(TransactionCreateEvent.AmountChanged(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 94.dp),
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
                            fontSize = 42.sp,
                            lineHeight = 46.sp,
                            color = BrandBlue
                        ),
                        placeholder = {
                            Text(
                                text = "0.00",
                                style = TextStyle(
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 42.sp,
                                    lineHeight = 46.sp
                                ),
                                color = BrandBlue.copy(alpha = 0.45f)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        isError = uiState.amountError != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )

                    if (uiState.amountError != null) TransactionError(uiState.amountError)
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Notes,
                            contentDescription = null,
                            tint = MutedText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "NOTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                    }

                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = { onEvent(TransactionCreateEvent.NotesChanged(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        placeholder = { Text("What was this for?", color = MutedText.copy(alpha = 0.65f)) },
                        colors = transactionFieldColors(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            if (uiState.generalError != null) {
                TransactionError(uiState.generalError)
            }

            Spacer(modifier = Modifier.height(8.dp))

            AppButton(
                text = if (uiState.isSaving) "${uiState.actionLabel}..." else uiState.actionLabel,
                onClick = { onEvent(TransactionCreateEvent.Save) },
                enabled = !uiState.isSaving
            )
        }
    }
}

@Composable
private fun TransactionTopBar(title: String, onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(White, RoundedCornerShape(18.dp))
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = BrandBlue,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = title,
            style = TextStyle(
                fontFamily = ManropeFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            ),
            color = BrandBlue
        )
    }
}

@Composable
private fun TransactionTabs(isDeposit: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TransactionTab(if (isDeposit) "Deposit" else "Withdraw", selected = true, modifier = Modifier.weight(1f))
        TransactionTab("Capture", selected = false, modifier = Modifier.weight(1f))
        TransactionTab("Upload Data", selected = false, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TransactionTab(label: String, selected: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                color = if (selected) AccentBlue else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) BrandBlue else MutedText,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TransactionFieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MutedText,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun TransactionError(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.error
    )
}

@Composable
private fun AllocationPickerList(
    allocations: List<Pair<Long, String>>,
    selectedAllocationId: Long?,
    onAllocationClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(24.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        allocations.forEach { (allocationId, allocationName) ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (allocationId == selectedAllocationId) AccentBlue else FieldBackground,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable { onAllocationClick(allocationId) }
                    .padding(horizontal = 22.dp, vertical = 24.dp)
            ) {
                Text(
                    text = allocationName,
                    style = TextStyle(
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp
                    ),
                    color = if (allocationId == selectedAllocationId) BrandBlue else MutedText
                )
            }
        }
    }
}

@Composable
private fun transactionFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = FieldBackground,
    unfocusedContainerColor = FieldBackground,
    disabledContainerColor = FieldBackground,
    focusedBorderColor = FieldBorder,
    unfocusedBorderColor = FieldBorder,
    disabledBorderColor = FieldBorder,
    disabledTextColor = Ink,
    disabledLeadingIconColor = MutedText,
    disabledTrailingIconColor = MutedText
)

private fun formatTransactionDate(value: Long): String =
    SimpleDateFormat("MM/dd/yyyy", Locale.US).format(Date(value))

private fun Context.showDatePicker(
    currentValue: Long,
    onDateSelected: (Long) -> Unit
) {
    val calendar = Calendar.getInstance().apply { timeInMillis = currentValue }
    DatePickerDialog(
        this,
        { _, year, month, dayOfMonth ->
            val selectedCalendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, calendar.get(Calendar.MINUTE))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            onDateSelected(selectedCalendar.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}
