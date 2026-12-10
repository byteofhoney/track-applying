package com.task.trackapplying.ui.stats

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.task.trackapplying.data.model.ApplicationStatus
import com.task.trackapplying.data.model.StatusCount
import com.task.trackapplying.data.model.barFraction
import com.task.trackapplying.data.model.nextDeadline
import com.task.trackapplying.data.model.nextDeadlineLabel
import com.task.trackapplying.data.model.statusCounts
import com.task.trackapplying.data.sample.SampleData
import com.task.trackapplying.ui.AppViewModelProvider
import com.task.trackapplying.ui.components.EmptyState
import com.task.trackapplying.ui.components.MenuTopBar
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.BlushPink
import com.task.trackapplying.ui.theme.Navy
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.StatusAmber
import com.task.trackapplying.ui.theme.StatusGreen
import com.task.trackapplying.ui.theme.StatusRed
import com.task.trackapplying.ui.theme.StatusSavedGrey
import com.task.trackapplying.ui.theme.TrackApplyingTheme
import com.task.trackapplying.ui.theme.White
import java.time.LocalDate

/** Statistics screen: connects to the ViewModel and passes its state to [StatisticsContent]. */
@Composable
fun StatisticsScreen(
    onMenuClick: () -> Unit,
    viewModel: StatisticsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StatisticsContent(state = state, onMenuClick = onMenuClick)
}

/** Draws the Statistics screen from a [StatsUiState]*/
@Composable
fun StatisticsContent(state: StatsUiState, onMenuClick: () -> Unit) {
    Scaffold(
        topBar = { MenuTopBar(title = "Statistics", onMenuClick = onMenuClick) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when {
            state.isLoading -> Unit

            state.total == 0 -> EmptyState(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                icon = Icons.Outlined.BarChart,
                title = "No statistics yet",
                message = "Add an application on the Home screen and your numbers will show up here."
            )

            else -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()) // scrolls on small screens or with large text
                    .padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                TotalCard(total = state.total)
                StatusBarsCard(counts = state.counts, maxCount = state.maxCount)
                NextDeadlineCard(label = state.nextDeadline)
            }
        }
    }
}

/** Navy card with the big total number. Stays navy in both themes, like the top bar. */
@Composable
private fun TotalCard(total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.card,
        colors = CardDefaults.cardColors(containerColor = Navy)
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Text(
                text = "$total",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 44.sp,
                    lineHeight = 52.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = White
            )
            Text(
                text = if (total == 1) "application tracked" else "applications tracked",
                style = MaterialTheme.typography.bodyLarge,
                color = White.copy(alpha = 0.75f)
            )
        }
    }
}

/** White card with one bar row per status. */
@Composable
private fun StatusBarsCard(counts: List<StatusCount>, maxCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            counts.forEach { item -> StatusBarRow(item = item, maxCount = maxCount) }
        }
    }
}

/** Bar colour for each status. Applied uses the theme's primary colour, so it stays visible in dark theme. */
@Composable
private fun ApplicationStatus.barColor(): Color = when (this) {
    ApplicationStatus.SAVED -> StatusSavedGrey
    ApplicationStatus.APPLIED -> MaterialTheme.colorScheme.primary
    ApplicationStatus.INTERVIEW -> StatusAmber
    ApplicationStatus.OFFER -> StatusGreen
    ApplicationStatus.REJECTED -> StatusRed
}

/** One line: status name, a bar and the count. The bar grows smoothly when the screen opens. */
@Composable
private fun StatusBarRow(item: StatusCount, maxCount: Int) {
    val fraction by animateFloatAsState(
        targetValue = barFraction(item.count, maxCount),
        label = "barFraction"
    )

    Row(
        // Read out as one phrase by screen readers i.e. "Applied: 5".
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "${item.status.label}: ${item.count}" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.status.label,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(88.dp)
        )
        // The grey track, with the coloured bar filling part of it.
        Box(
            modifier = Modifier
                .weight(1f)
                .height(16.dp)
                .clip(AppShapes.pill)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .clip(AppShapes.pill)
                    .background(item.status.barColor())
            )
        }
        Text(
            text = "${item.count}",
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.width(32.dp)
        )
    }
}

/** Pink card with a clock icon and the next upcoming deadline. */
@Composable
private fun NextDeadlineCard(label: String?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.card,
        colors = CardDefaults.cardColors(containerColor = BlushPink)
    ) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Navy)
            Column {
                Text(
                    text = "Next deadline",
                    style = MaterialTheme.typography.bodySmall,
                    color = Navy.copy(alpha = 0.75f)
                )
                Text(
                    text = label ?: "No upcoming deadlines",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Navy
                )
            }
        }
    }
}

// Previews

/** A state built from the sample data with the same functions ViewModel uses. */
private fun previewState(): StatsUiState {
    val applications = SampleData.applications()
    val today = LocalDate.now()
    return StatsUiState(
        total = applications.size,
        counts = statusCounts(applications),
        nextDeadline = nextDeadline(applications, today)?.let { nextDeadlineLabel(it, today) },
        isLoading = false
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun StatisticsLightPreview() {
    TrackApplyingTheme(darkTheme = false) { StatisticsContent(previewState(), onMenuClick = {}) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun StatisticsDarkPreview() {
    TrackApplyingTheme(darkTheme = true) { StatisticsContent(previewState(), onMenuClick = {}) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun StatisticsEmptyPreview() {
    TrackApplyingTheme(darkTheme = false) {
        StatisticsContent(StatsUiState(isLoading = false), onMenuClick = {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun StatisticsNoUpcomingPreview() {
    TrackApplyingTheme(darkTheme = false) {
        StatisticsContent(previewState().copy(nextDeadline = null), onMenuClick = {})
    }
}