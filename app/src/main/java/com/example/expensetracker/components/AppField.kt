package com.example.expensetracker.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.expensetracker.ui.theme.AppDimens
import com.example.expensetracker.ui.theme.BrandBlue
import com.example.expensetracker.ui.theme.FieldBackground
import com.example.expensetracker.ui.theme.FieldBorder
import com.example.expensetracker.ui.theme.FieldLabelText
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.MutedText

@Composable
fun AppField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
    supportingText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = FieldLabelText
        )
        Spacer(modifier = Modifier.height(AppDimens.space10))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            leadingIcon = icon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = MutedText
                    )
                }
            },
            trailingIcon = trailingContent,
            placeholder = {
                Text(
                    text = placeholder,
                    color = MutedText.copy(alpha = 0.55f)
                )
            },
            keyboardOptions = keyboardOptions,
            isError = isError,
            visualTransformation = visualTransformation,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBackground,
                unfocusedContainerColor = FieldBackground,
                disabledContainerColor = FieldBackground,
                errorContainerColor = FieldBackground,
                focusedBorderColor = BrandBlue,
                unfocusedBorderColor = FieldBorder,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink,
                cursorColor = BrandBlue
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
        if (supportingText != null) {
            Spacer(modifier = Modifier.height(AppDimens.space6))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
