package com.task.trackapplying.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.trackapplying.data.model.JobApplication
import com.task.trackapplying.data.model.SearchSort
import com.task.trackapplying.data.model.StatusFilter
import com.task.trackapplying.data.model.searchApplications
import com.task.trackapplying.data.repository.TrackerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Everything the Search screen needs to draw itself. */
data class SearchUiState(
    val query: String = "",
    val filter: StatusFilter = StatusFilter.ALL,
    val sort: SearchSort = SearchSort.DEADLINE,
    val results: List<JobApplication> = emptyList(),
    val totalCount: Int = 0,        // all applications, ignoring query and filter
    val isLoading: Boolean = true
) {
    /** True when the user has narrowed the list*/
    val hasActiveSearch: Boolean get() = query.isNotBlank() || filter != StatusFilter.ALL
}

/** State and logic for the Search screen. */
class SearchViewModel(repository: TrackerRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(StatusFilter.ALL)
    private val sort = MutableStateFlow(SearchSort.DEADLINE)

    val uiState: StateFlow<SearchUiState> =
        combine(repository.applications, query, filter, sort) { applications, q, f, s ->
            SearchUiState(
                query = q,
                filter = f,
                sort = s,
                results = searchApplications(applications, q, f, s),
                totalCount = applications.size,
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchUiState()
        )

    fun onQueryChange(value: String) { query.value = value }
    fun onFilterSelected(value: StatusFilter) { filter.value = value }
    fun onSortSelected(value: SearchSort) { sort.value = value }

    /** Resets the text and the chip but keeps the chosen sort order. */
    fun clearSearch() {
        query.value = ""
        filter.value = StatusFilter.ALL
    }
}