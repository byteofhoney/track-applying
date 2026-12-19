package com.task.trackapplying.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.task.trackapplying.data.model.StatusFilter
import com.task.trackapplying.data.sample.SampleData
import com.task.trackapplying.ui.AppViewModelProvider
import com.task.trackapplying.ui.components.AddFab
import com.task.trackapplying.ui.components.ApplicationCard
import com.task.trackapplying.ui.components.EmptyState
import com.task.trackapplying.ui.components.FilterChipsRow
import com.task.trackapplying.ui.components.MenuTopBar
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.TrackApplyingTheme
import com.task.trackapplying.notifications.shouldShowNotificationsBanner
import com.task.trackapplying.ui.components.NotificationsOffBanner
import com.task.trackapplying.ui.components.rememberEnableNotificationsAction
import com.task.trackapplying.ui.components.rememberNotificationsEnabled
/** Home screen: connects to the ViewModel and passes its state to [HomeContent]. */
@Composable
fun HomeScreen(
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    onApplicationClick: (Long) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val notificationsEnabled by rememberNotificationsEnabled()
    val enableNotifications = rememberEnableNotificationsAction()

    HomeContent(
        state = state,
        onFilterSelected = viewModel::onFilterSelected,
        onMenuClick = onMenuClick,
        onSearchClick = onSearchClick,
        onAddClick = onAddClick,
        onApplicationClick = onApplicationClick,
        showNotificationsBanner = shouldShowNotificationsBanner(notificationsEnabled, state.totalCount),
        onEnableNotifications = enableNotifications
    )
}

/** Draws the Home screen from a [HomeUiState]. */
@Composable
fun HomeContent(
    state: HomeUiState,
    onFilterSelected: (StatusFilter) -> Unit,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAddClick: () -> Unit,
    onApplicationClick: (Long) -> Unit,
    showNotificationsBanner: Boolean = false,
    onEnableNotifications: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            MenuTopBar(title = "TrackApplying", onMenuClick = onMenuClick, actions = {
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Outlined.Search, contentDescription = "Search applications")
                }
            })
        },
        floatingActionButton = { AddFab(onClick = onAddClick, contentDescription = "Add application") },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            FilterChipsRow(
                labels = StatusFilter.entries.map { it.label },
                selectedIndex = state.filter.ordinal,
                onSelected = { index -> onFilterSelected(StatusFilter.entries[index]) },
                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
            )
            if (showNotificationsBanner) {
                NotificationsOffBanner(
                    onTurnOn = onEnableNotifications,
                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                )
            }

            when {
                // Brief moment before the first data arrives: show nothing
                state.isLoading -> Unit

                // No applications exist at all.
                state.totalCount == 0 -> EmptyState(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Add,
                    title = "No applications yet",
                    message = "Add your first application to start tracking deadlines.",
                    actionLabel = "Add application",
                    onAction = onAddClick
                )

                // Applications exist, but none match the selected chip.
                state.visible.isEmpty() -> EmptyState(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.FilterList,
                    title = "Nothing in ${state.filter.label}",
                    message = "No applications have this status right now.",
                    actionLabel = "Show all",
                    onAction = { onFilterSelected(StatusFilter.ALL) }
                )

                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    // Extra bottom space so the last card is not hidden behind the + button.
                    contentPadding = PaddingValues(start = Spacing.md, end = Spacing.md, top = Spacing.xs, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    items(items = state.visible, key = { it.id }) { application ->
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

// Previews: see the screen without running the app

private fun previewState(filter: StatusFilter = StatusFilter.ALL) = HomeUiState(
    visible = SampleData.applications().filter { filter.matches(it) }.sortedBy { it.deadline },
    filter = filter,
    totalCount = 12,
    isLoading = false
)

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HomeLightPreview() {
    TrackApplyingTheme(darkTheme = false) {
        HomeContent(previewState(), {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HomeDarkPreview() {
    TrackApplyingTheme(darkTheme = true) {
        HomeContent(previewState(), {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HomeEmptyPreview() {
    TrackApplyingTheme(darkTheme = false) {
        HomeContent(HomeUiState(isLoading = false), {}, {}, {}, {}, {})
    }
}