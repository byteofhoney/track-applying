package com.task.trackapplying.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.trackapplying.data.model.StatusCount
import com.task.trackapplying.data.model.nextDeadline
import com.task.trackapplying.data.model.nextDeadlineLabel
import com.task.trackapplying.data.model.statusCounts
import com.task.trackapplying.data.repository.TrackerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

/** Everything the Statistics screen needs to draw itself. */
data class StatsUiState(
    val total: Int = 0,                      // all applications
    val counts: List<StatusCount> = emptyList(),
    val nextDeadline: String? = null,        // for example "Acme Corp, in 2 days", or null if none
    val isLoading: Boolean = true
) {
    /** The biggest count, used to size the bars. */
    val maxCount: Int get() = counts.maxOfOrNull { it.count } ?: 0
}

/** State and logic for the Statistics screen. Read-only: it never changes any data. */
class StatisticsViewModel(repository: TrackerRepository) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = repository.applications
        .map { applications ->
            val today = LocalDate.now()
            StatsUiState(
                total = applications.size,
                counts = statusCounts(applications),
                nextDeadline = nextDeadline(applications, today)?.let { nextDeadlineLabel(it, today) },
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState()
        )
}