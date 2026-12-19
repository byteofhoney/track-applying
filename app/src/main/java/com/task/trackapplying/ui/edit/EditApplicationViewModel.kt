package com.task.trackapplying.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.trackapplying.data.model.ApplicationStatus
import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.JobApplication
import com.task.trackapplying.data.repository.TrackerRepository
import com.task.trackapplying.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.task.trackapplying.data.repository.SettingsRepository
import com.task.trackapplying.data.model.clampReminderDays
import com.task.trackapplying.notifications.ReminderScheduling
/** The choices in the "Remind me" dropdown. */
object ReminderOptions {
    val days = listOf(1, 2, 3, 5, 7)

    fun label(days: Int) = if (days == 1) "1 day before" else "$days days before"

    /** The dropdown choices, always including [current] even if it is not one of the usual values. */
    fun optionsFor(current: Int): List<Int> = (days + current).distinct().sorted()
}

/** Everything the Add/Edit form needs to draw itself. */
data class EditUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = true,
    val company: String = "",
    val role: String = "",
    val deadline: LocalDate? = null,
    val status: ApplicationStatus = ApplicationStatus.APPLIED,
    val cvVersionId: Long? = null,
    val remindDaysBefore: Int = 3,
    val notes: String = "",
    val errors: FormErrors = FormErrors(),
    val cvOptions: List<CvVersion> = emptyList()
)

/**
 * State and logic for the Add/Edit screen.
 * The "applicationId" route argument decides the mode: missing means add new, present means edit.
 */
class EditApplicationViewModel(
    private val repository: TrackerRepository,
    settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduling,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val applicationId: Long = savedStateHandle.get<Long>(Routes.ARG_APPLICATION_ID) ?: Routes.NO_ID
    private val isEditing = applicationId != Routes.NO_ID

    private var original: JobApplication? = null  // the saved version so we can keep its id and date applied
    private var showErrors = false                // errors only appear after the first Save tap
    private var isSaving = false                  // blocks a double tap from saving twice

    // A new application starts with the default reminder from Settings; an existing one loads its own value.
    private val _uiState = MutableStateFlow(
        EditUiState(
            isEditing = isEditing,
            isLoading = isEditing,
            remindDaysBefore = settingsRepository.settings.value.defaultReminderDays
        )
    )
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    init {
        // Keep the CV dropdown options live.
        viewModelScope.launch {
            repository.cvVersions.collect { cvs -> _uiState.update { it.copy(cvOptions = cvs) } }
        }
        // When editing, load the application once and fill the form.
        if (isEditing) {
            viewModelScope.launch {
                val app = repository.getApplication(applicationId)
                original = app
                _uiState.update { state ->
                    if (app == null) state.copy(isLoading = false)
                    else state.copy(
                        isLoading = false,
                        company = app.company,
                        role = app.role,
                        deadline = app.deadline,
                        status = app.status,
                        cvVersionId = app.cvVersionId,
                        remindDaysBefore = app.remindDaysBefore,
                        notes = app.notes
                    )
                }
            }
        }
    }

    /** Applies a change, then refreshes the error messages if they are already showing. */
    private fun change(block: (EditUiState) -> EditUiState) {
        _uiState.update { old ->
            val new = block(old)
            if (showErrors) new.copy(errors = validateApplicationForm(new.company, new.role, new.deadline, new.notes)) else new
        }
    }

    fun onCompanyChange(value: String) = change { it.copy(company = value) }
    fun onRoleChange(value: String) = change { it.copy(role = value) }
    fun onDeadlineChange(value: LocalDate) = change { it.copy(deadline = value) }
    fun onStatusChange(value: ApplicationStatus) = change { it.copy(status = value) }
    fun onCvChange(cvId: Long?) = change { it.copy(cvVersionId = cvId) }
    fun onReminderChange(days: Int) = change { it.copy(remindDaysBefore = days) }
    fun onNotesChange(value: String) = change { it.copy(notes = value.take(MAX_NOTES_LENGTH)) }

    /** Validates, then saves. [onSaved] runs only after a successful save. */
    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        val errors = validateApplicationForm(state.company, state.role, state.deadline, state.notes)
        val deadline = state.deadline
        if (errors.hasErrors || deadline == null) {
            showErrors = true
            _uiState.update { it.copy(errors = errors) }
            return
        }
        if (isSaving) return
        isSaving = true
        viewModelScope.launch {
            val toSave = JobApplication(
                id = original?.id ?: 0,                                // 0 means new
                company = state.company.trim(),
                role = state.role.trim(),
                deadline = deadline,
                dateApplied = original?.dateApplied ?: LocalDate.now(), // new ones count from today
                status = state.status,
                cvVersionId = state.cvVersionId,
                remindDaysBefore = clampReminderDays(state.remindDaysBefore),
                notes = state.notes.trim()
            )
            val savedId = repository.saveApplication(toSave)
            // Set, replace or remove the reminder. A new application only has its real id after saving.
            reminderScheduler.schedule(toSave.copy(id = savedId))
            onSaved()
        }
    }
}