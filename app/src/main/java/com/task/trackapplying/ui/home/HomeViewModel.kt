package com.task.trackapplying.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.trackapplying.data.model.JobApplication
import com.task.trackapplying.data.model.StatusFilter
import com.task.trackapplying.data.repository.TrackerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Everything the Home screen needs to draw itself. */
data class HomeUiState(
    val visible: List<JobApplication> = emptyList(), // applications that pass the selected filter
    val filter: StatusFilter = StatusFilter.ALL,
    val totalCount: Int = 0,                         // all applications, ignoring the filter
    val isLoading: Boolean = true                    // true until the first data arrives
)

/**
 * Holds the Home screen's state so it survives screen rotation.
 * It combines the live application list with the selected chip into one [uiState].
 */
class HomeViewModel(repository: TrackerRepository) : ViewModel() {

    private val selectedFilter = MutableStateFlow(StatusFilter.ALL)

    val uiState: StateFlow<HomeUiState> =
        combine(repository.applications, selectedFilter) { applications, filter ->
            HomeUiState(
                visible = applications.filter { filter.matches(it) },
                filter = filter,
                totalCount = applications.size,
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000), // stop work 5 s after the screen leaves
            initialValue = HomeUiState()
        )

    /** Called when the user taps a chip. */
    fun onFilterSelected(filter: StatusFilter) {
        selectedFilter.value = filter
    }
}