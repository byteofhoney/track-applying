package com.task.trackapplying.ui.cv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.task.trackapplying.ui.components.AppTextField
import com.task.trackapplying.ui.theme.Spacing

/** Popup for adding a new CV version or editing an existing one. */
@Composable
fun CvEditorDialog(
    editor: CvEditorState,
    onNameChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editor.isEditing) "Edit CV version" else "Add CV version",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            // Scrolls
            Column(
                modifier = Modifier_verticalScroll(),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                AppTextField(
                    label = "Name",
                    value = editor.name,
                    onValueChange = onNameChange,
                    placeholder = "e.g. CV Software v3",
                    errorMessage = editor.nameError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )
                AppTextField(
                    label = "Note (optional)",
                    value = editor.note,
                    onValueChange = onNoteChange,
                    placeholder = "What is this version for?",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun Modifier_verticalScroll() =
    androidx.compose.ui.Modifier.verticalScroll(rememberScrollState())