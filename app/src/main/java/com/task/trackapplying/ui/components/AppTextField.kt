package com.task.trackapplying.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.Spacing

/**
 * A labelled text input, matching the design (small grey label above a rounded box).
 * Pass [errorMessage] to show the error state: a red outline plus the message underneath.
 * For a tall notes box use singleLine = false and minLines = 3.
 * Pass [helperText] for a hint such as a character counter; an error message replaces it.
 */
@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorMessage: String? = null,
    helperText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Spacing.xs))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            isError = errorMessage != null,
            placeholder = placeholder?.let { { Text(it) } },
            trailingIcon = trailingIcon,
            supportingText = (errorMessage ?: helperText)?.let { { Text(it) } },
            shape = AppShapes.field,
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = keyboardOptions
        )
    }
}