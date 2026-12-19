package com.task.trackapplying.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.trackapplying.data.model.JobApplication
import com.task.trackapplying.data.repository.TrackerRepository
import com.task.trackapplying.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.task.trackapplying.notifications.ReminderScheduling
/** Everything the Detail screen needs to draw itself. */
data class DetailUiState(
    val application: JobApplication? = null, // null after loading means "not found"
    val cvName: String? = null,              // name of the linked CV or null if none
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false          // true from the moment delete is confirmed
)

/** State and logic for the Detail screen..application id comes from the navigation route. */
class DetailViewModel(
    private val repository: TrackerRepository,
    private val reminderScheduler: ReminderScheduling,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val applicationId: Long = savedStateHandle.get<Long>(Routes.ARG_APPLICATION_ID) ?: Routes.NO_ID
    private val isDeleting = MutableStateFlow(false)

    val uiState: StateFlow<DetailUiState> =
        combine(
            repository.observeApplication(applicationId),
            repository.cvVersions,
            isDeleting
        ) { application, cvVersions, deleting ->
            DetailUiState(
                application = application,
                cvName = cvVersions.find { it.id == application?.cvVersionId }?.name,
                isLoading = false,
                isDeleting = deleting
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState()
        )

    /** Deletes the application, then calls [onDeleted] so the screen can close. */
    fun delete(onDeleted: () -> Unit) {
        val application = uiState.value.application ?: return
        if (isDeleting.value) return // ignore a double tap
        isDeleting.value = true
        viewModelScope.launch {
            repository.deleteApplication(application.id)
            reminderScheduler.cancel(application.id) // no reminder for something that no longer exists
            onDeleted()
        }
    }
}