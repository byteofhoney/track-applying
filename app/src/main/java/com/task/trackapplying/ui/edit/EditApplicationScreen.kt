package com.task.trackapplying.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.task.trackapplying.data.model.ApplicationStatus
import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.sample.SampleData
import com.task.trackapplying.ui.AppViewModelProvider
import com.task.trackapplying.ui.components.AppDropdownField
import com.task.trackapplying.ui.components.AppTextField
import com.task.trackapplying.ui.components.BackTopBar
import com.task.trackapplying.ui.components.DatePickerField
import com.task.trackapplying.ui.components.PrimaryButton
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.TrackApplyingTheme
import java.time.LocalDate
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.task.trackapplying.notifications.NotificationPermission
import com.task.trackapplying.notifications.shouldAskForPermission

/** Everything the user can do on this screen. All default to "do nothing" so previews stay short. */
class EditActions(
    val onBack: () -> Unit = {},
    val onCompanyChange: (String) -> Unit = {},
    val onRoleChange: (String) -> Unit = {},
    val onDeadlineChange: (LocalDate) -> Unit = {},
    val onStatusChange: (ApplicationStatus) -> Unit = {},
    val onCvChange: (Long?) -> Unit = {},
    val onReminderChange: (Int) -> Unit = {},
    val onNotesChange: (String) -> Unit = {},
    val onSave: () -> Unit = {}
)

/** Add/Edit screen: connects to the ViewModel and passes its state to [EditApplicationContent]. */
@Composable
fun EditApplicationScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EditApplicationViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Whatever the user answers, the form closes. A denied permission never blocks saving.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onSaved()
    }

    EditApplicationContent(
        state = state,
        actions = EditActions(
            onBack = onBackClick,
            onCompanyChange = viewModel::onCompanyChange,
            onRoleChange = viewModel::onRoleChange,
            onDeadlineChange = viewModel::onDeadlineChange,
            onStatusChange = viewModel::onStatusChange,
            onCvChange = viewModel::onCvChange,
            onReminderChange = viewModel::onReminderChange,
            onNotesChange = viewModel::onNotesChange,
            onSave = {
                viewModel.save {
                    // Runs only after a successful save: ask for permission once, if it is needed.
                    val ask = shouldAskForPermission(
                        sdkInt = Build.VERSION.SDK_INT,
                        notificationsEnabled = NotificationPermission.areEnabled(context),
                        askedThisSession = NotificationPermission.askedThisSession
                    )
                    if (ask) {
                        NotificationPermission.askedThisSession = true
                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onSaved()
                    }
                }
            }
        )
    )
}

/** Draws the form from an [EditUiState]. No logic here, so it is easy to preview. */
@Composable
fun EditApplicationContent(state: EditUiState, actions: EditActions) {
    Scaffold(
        topBar = {
            BackTopBar(
                title = if (state.isEditing) "Edit application" else "Add application",
                onBackClick = actions.onBack
            )
        },
        // Save stays pinned at the bottom (thumb reach) and rides above the keyboard.
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(Spacing.md)
                ) {
                    PrimaryButton(text = "Save", onClick = actions.onSave, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding)) // brief moment while an application loads
            return@Scaffold
        }

        // form scrolls no overflows on small screens or when keyboard open
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            AppTextField(
                label = "Company",
                value = state.company,
                onValueChange = actions.onCompanyChange,
                placeholder = "e.g. Acme Corp",
                errorMessage = state.errors.company,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )
            AppTextField(
                label = "Role",
                value = state.role,
                onValueChange = actions.onRoleChange,
                placeholder = "e.g. Software Intern",
                errorMessage = state.errors.role,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )
            DatePickerField(
                label = "Deadline",
                date = state.deadline,
                onDateSelected = actions.onDeadlineChange,
                errorMessage = state.errors.deadline
            )
            AppDropdownField(
                label = "Status",
                options = ApplicationStatus.entries.toList(),
                selected = state.status,
                optionLabel = { it.label },
                onSelected = actions.onStatusChange
            )
            // The CV list has one extra choice at the top: no CV (null).
            AppDropdownField<CvVersion?>(
                label = "CV version used",
                options = listOf(null) + state.cvOptions,
                selected = state.cvOptions.find { it.id == state.cvVersionId },
                optionLabel = { it?.name ?: "No CV linked" },
                onSelected = { actions.onCvChange(it?.id) }
            )
            AppDropdownField(
                label = "Remind me",
                options = ReminderOptions.optionsFor(state.remindDaysBefore),
                selected = state.remindDaysBefore,
                optionLabel = ReminderOptions::label,
                onSelected = actions.onReminderChange
            )
            AppTextField(
                label = "Notes",
                value = state.notes,
                onValueChange = actions.onNotesChange,
                placeholder = "Anything worth remembering",
                errorMessage = state.errors.notes,
                helperText = "${state.notes.length}/$MAX_NOTES_LENGTH",
                singleLine = false,
                minLines = 3
            )
        }
    }
}

// Previews

private fun filledState() = EditUiState(
    isLoading = false,
    company = "Acme Corp",
    role = "Software Intern",
    deadline = LocalDate.now().plusDays(2),
    cvVersionId = 1,
    notes = "Referred by career office",
    cvOptions = SampleData.cvVersions()
)

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EditFilledLightPreview() {
    TrackApplyingTheme(darkTheme = false) { EditApplicationContent(filledState().copy(isEditing = true), EditActions()) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EditErrorPreview() {
    TrackApplyingTheme(darkTheme = false) {
        EditApplicationContent(
            EditUiState(
                isLoading = false,
                cvOptions = SampleData.cvVersions(),
                errors = validateApplicationForm("", "", null)
            ),
            EditActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EditDarkPreview() {
    TrackApplyingTheme(darkTheme = true) { EditApplicationContent(filledState(), EditActions()) }
}