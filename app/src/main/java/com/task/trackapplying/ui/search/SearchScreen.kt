package com.task.trackapplying.ui.search

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.task.trackapplying.data.model.SearchSort
import com.task.trackapplying.data.model.StatusFilter
import com.task.trackapplying.data.model.searchApplications
import com.task.trackapplying.data.sample.SampleData
import com.task.trackapplying.ui.AppViewModelProvider
import com.task.trackapplying.ui.components.ApplicationCard
import com.task.trackapplying.ui.components.EmptyState
import com.task.trackapplying.ui.components.FilterChipsRow
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.TrackApplyingTheme

/** Search screen: connects to the ViewModel and passes its state to [SearchContent]. */
@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onApplicationClick: (Long) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // Open the keyboard when starting a new search, but not when returning from Detail with a search in place.
    LaunchedEffect(Unit) {
        if (viewModel.uiState.value.query.isBlank()) focusRequester.requestFocus()
    }

    SearchContent(
        state = state,
        focusRequester = focusRequester,
        onQueryChange = viewModel::onQueryChange,
        onFilterSelected = viewModel::onFilterSelected,
        onSortSelected = viewModel::onSortSelected,
        onClearSearch = viewModel::clearSearch,
        onBackClick = onBackClick,
        onApplicationClick = { id ->
            focusManager.clearFocus() // close the keyboard before leaving
            onApplicationClick(id)
        }
    )
}

/** Draws the Search screen from a [SearchUiState]. No logic here, so it is easy to preview. */
@Composable
fun SearchContent(
    state: SearchUiState,
    focusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onFilterSelected: (StatusFilter) -> Unit,
    onSortSelected: (SearchSort) -> Unit,
    onClearSearch: () -> Unit,
    onBackClick: () -> Unit,
    onApplicationClick: (Long) -> Unit
) {
    Scaffold(
        topBar = {
            SearchTopBar(
                query = state.query,
                onQueryChange = onQueryChange,
                onBackClick = onBackClick,
                focusRequester = focusRequester
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            FilterChipsRow(
                labels = StatusFilter.entries.map { it.label },
                selectedIndex = state.filter.ordinal,
                onSelected = { index -> onFilterSelected(StatusFilter.entries[index]) },
                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
            )

            // Sort menu on the left, result count on the right, as in the design.
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SortMenu(selected = state.sort, onSelected = onSortSelected)
                Text(
                    text = resultsLabel(state.results.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            when {
                state.isLoading -> Unit

                state.totalCount == 0 -> EmptyState(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Inbox,
                    title = "No applications yet",
                    message = "Add an application from the Home screen, then search it here."
                )

                state.results.isEmpty() -> EmptyState(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.SearchOff,
                    title = "No results found",
                    message = "Try a different word or filter.",
                    actionLabel = if (state.hasActiveSearch) "Clear search" else null,
                    onAction = if (state.hasActiveSearch) onClearSearch else null
                )

                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = Spacing.md, end = Spacing.md, top = Spacing.sm, bottom = Spacing.lg
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    items(items = state.results, key = { it.id }) { application ->
                        ApplicationCard(
                            application = application,
                            onClick = { onApplicationClick(application.id) }
                        )
                    }
                }
            }
        }
    }
}

/** "1 result" or "N results". */
private fun resultsLabel(count: Int) = if (count == 1) "1 result" else "$count results"

/** The "Sort: Deadline" button with its dropdown menu. */
@Composable
private fun SortMenu(selected: SearchSort, onSelected: (SearchSort) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        // heightIn(min = 48.dp) keeps the touch target at the required size.
        TextButton(onClick = { expanded = true }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(
                text = "Sort: ${selected.label}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Icon(
                imageVector = Icons.Outlined.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SearchSort.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

// ---------------- Previews ----------------

private fun previewState(query: String = "", filter: StatusFilter = StatusFilter.ALL) = SearchUiState(
    query = query,
    filter = filter,
    results = searchApplications(SampleData.applications(), query, filter, SearchSort.DEADLINE),
    totalCount = 12,
    isLoading = false
)

@SuppressLint("RememberInComposition")
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SearchResultsPreview() {
    TrackApplyingTheme(darkTheme = false) {
        SearchContent(previewState("data"), FocusRequester(), {}, {}, {}, {}, {}, {})
    }
}

@SuppressLint("RememberInComposition")
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SearchDarkPreview() {
    TrackApplyingTheme(darkTheme = true) {
        SearchContent(previewState(), FocusRequester(), {}, {}, {}, {}, {}, {})
    }
}

@SuppressLint("RememberInComposition")
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SearchNoResultsPreview() {
    TrackApplyingTheme(darkTheme = false) {
        SearchContent(previewState("xyz"), FocusRequester(), {}, {}, {}, {}, {}, {})
    }
}