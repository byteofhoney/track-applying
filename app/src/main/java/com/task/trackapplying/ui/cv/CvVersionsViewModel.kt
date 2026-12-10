package com.task.trackapplying.ui.cv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.CvVersionWithUsage
import com.task.trackapplying.data.repository.TrackerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** The add/edit dialog while it is open. [editingId] is null when adding a new CV. */
data class CvEditorState(
    val editingId: Long? = null,
    val name: String = "",
    val note: String = "",
    val nameError: String? = null,
    val showErrors: Boolean = false // errors only appear after the first Save tap
) {
    val isEditing: Boolean get() = editingId != null
}

/** Everything the CV versions screen needs to draw itself. */
data class CvUiState(
    val items: List<CvVersionWithUsage> = emptyList(),
    val isLoading: Boolean = true,
    val editor: CvEditorState? = null,             // non-null while the add/edit dialog is open
    val deleteTarget: CvVersionWithUsage? = null   // non-null while the delete dialog is open
)

/** State and logic for the CV versions screen. */
class CvVersionsViewModel(private val repository: TrackerRepository) : ViewModel() {

    private val editor = MutableStateFlow<CvEditorState?>(null)
    private val deleteTargetId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<CvUiState> =
        combine(repository.cvVersionsWithUsage, editor, deleteTargetId) { items, editorState, deleteId ->
            CvUiState(
                items = items,
                isLoading = false,
                editor = editorState,
                // Looked up from the live list, so the dialog always shows the current usage count.
                deleteTarget = items.find { it.cv.id == deleteId }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CvUiState()
        )

    /** Names of every CV except the one being edited, used to reject duplicates. */
    private fun otherNames(editingId: Long?): List<String> =
        uiState.value.items.filter { it.cv.id != editingId }.map { it.cv.name }

    /** Re-checks the name, but only once the user has already tried to save. */
    private fun CvEditorState.revalidated(): CvEditorState =
        if (showErrors) copy(nameError = validateCvName(name, otherNames(editingId))) else this

    //  add and edit

    fun openAdd() {
        editor.value = CvEditorState()
    }

    fun openEdit(id: Long) {
        viewModelScope.launch {
            val cv = repository.getCvVersion(id) ?: return@launch
            editor.value = CvEditorState(editingId = cv.id, name = cv.name, note = cv.note)
        }
    }

    fun onNameChange(value: String) = editor.update { it?.copy(name = value)?.revalidated() }

    fun onNoteChange(value: String) = editor.update { it?.copy(note = value.take(MAX_CV_NOTE_LENGTH)) }

    fun dismissEditor() {
        editor.value = null
    }

    /** Validates, then saves. The dialog closes at once, so a double tap cannot save twice. */
    fun save() {
        val current = editor.value ?: return
        val error = validateCvName(current.name, otherNames(current.editingId))
        if (error != null) {
            editor.value = current.copy(showErrors = true, nameError = error)
            return
        }
        editor.value = null
        viewModelScope.launch {
            repository.saveCvVersion(
                CvVersion(
                    id = current.editingId ?: 0, // 0 means new; the repository assigns the id
                    name = current.name.trim(),
                    note = current.note.trim(),
                    updatedAt = LocalDate.now()
                )
            )
        }
    }

    // delete

    fun requestDelete(id: Long) {
        deleteTargetId.value = id
    }

    fun cancelDelete() {
        deleteTargetId.value = null
    }

    fun confirmDelete() {
        val id = deleteTargetId.value ?: return
        deleteTargetId.value = null
        viewModelScope.launch { repository.deleteCvVersion(id) }
    }
}