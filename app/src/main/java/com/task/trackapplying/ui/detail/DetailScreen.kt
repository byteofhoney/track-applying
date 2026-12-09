package com.task.trackapplying.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.task.trackapplying.data.model.JobApplication
import com.task.trackapplying.data.model.daysUntil
import com.task.trackapplying.data.model.timeLeftLabel
import com.task.trackapplying.data.model.urgencyFor
import com.task.trackapplying.data.sample.SampleData
import com.task.trackapplying.ui.AppViewModelProvider
import com.task.trackapplying.ui.components.BackTopBar
import com.task.trackapplying.ui.components.ConfirmDialog
import com.task.trackapplying.ui.components.DangerOutlinedButton
import com.task.trackapplying.ui.components.EmptyState
import com.task.trackapplying.ui.components.PrimaryButton
import com.task.trackapplying.ui.components.StatusChip
import com.task.trackapplying.ui.components.textColorForTheme
import com.task.trackapplying.ui.edit.ReminderOptions
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.TrackApplyingTheme
import com.task.trackapplying.ui.util.toDisplay

/** Detail screen: connects to the ViewModel and passes its state to [DetailContent]. */
@Composable
fun DetailScreen(
    onBackClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleted: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // rememberSaveable keeps the dialog open if the phone is rotated.
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    DetailContent(
        state = state,
        showDeleteDialog = showDeleteDialog,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
        onDeleteClick = { showDeleteDialog = true },
        onDeleteConfirm = {
            showDeleteDialog = false
            viewModel.delete(onDeleted)
        },
        onDeleteDismiss = { showDeleteDialog = false }
    )
}

/** Draws the Detail screen from a [DetailUiState]. No logic here, so it is easy to preview. */
@Composable
fun DetailContent(
    state: DetailUiState,
    showDeleteDialog: Boolean,
    onBackClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit
) {
    val application = state.application

    Scaffold(
        topBar = { BackTopBar(title = "Application", onBackClick = onBackClick) },
        // Edit and Delete stay pinned at the bottom
        bottomBar = {
            if (application != null && !state.isDeleting) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Row(
                        modifier = Modifier.navigationBarsPadding().padding(Spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        PrimaryButton(
                            text = "Edit",
                            icon = Icons.Outlined.Edit,
                            onClick = { onEditClick(application.id) },
                            modifier = Modifier.weight(1f)
                        )
                        DangerOutlinedButton(
                            text = "Delete",
                            icon = Icons.Outlined.Delete,
                            onClick = onDeleteClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when {
            // Loading or just deleted and the screen is about to close: draw nothing.
            state.isLoading || state.isDeleting -> Box(Modifier.fillMaxSize().padding(innerPadding))

            application == null -> EmptyState(
                modifier = Modifier.padding(innerPadding),
                icon = Icons.Outlined.ErrorOutline,
                title = "Application not found",
                message = "It may have been deleted.",
                actionLabel = "Go back",
                onAction = onBackClick
            )

            else -> DetailBody(
                application = application,
                cvName = state.cvName,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showDeleteDialog && application != null) {
        ConfirmDialog(
            title = "Delete application?",
            message = "${application.company} will be removed. This cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = onDeleteConfirm,
            onDismiss = onDeleteDismiss
        )
    }
}

/** The scrolling content: the main card and the notes card. */
@Composable
private fun DetailBody(application: JobApplication, cvName: String?, modifier: Modifier = Modifier) {
    val daysLeft = daysUntil(application.deadline)
    val urgencyColor = urgencyFor(daysLeft).textColorForTheme()

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(Spacing.lg)) {
                Text(application.company, style = MaterialTheme.typography.headlineSmall)
                Text(
                    application.role,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(Modifier.padding(top = Spacing.sm, bottom = Spacing.sm)) {
                    StatusChip(application.status)
                }
                DetailRow("Deadline", application.deadline.toDisplay(), urgencyColor, bold = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                DetailRow("Time left", timeLeftLabel(daysLeft), urgencyColor, bold = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                DetailRow("Reminder", ReminderOptions.label(application.remindDaysBefore), bold = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                DetailRow("CV sent", cvName ?: "No CV linked", bold = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                DetailRow("Date applied", application.dateApplied.toDisplay(), bold = true)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = AppShapes.card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(Spacing.lg)) {
                Text(
                    "Notes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = application.notes.ifBlank { "No notes added" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (application.notes.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/** One "label ... value" line. The value wraps onto more lines if it is long, so nothing overflows. */
@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.md - 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = Spacing.md)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

//  Previews

private fun previewState() = DetailUiState(
    application = SampleData.applications().first(), // Acme Corp, due in 2 days
    cvName = "CV Software v2",
    isLoading = false
)

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DetailLightPreview() {
    TrackApplyingTheme(darkTheme = false) {
        DetailContent(previewState(), false, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DetailDarkPreview() {
    TrackApplyingTheme(darkTheme = true) {
        DetailContent(previewState(), false, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DetailDeleteDialogPreview() {
    TrackApplyingTheme(darkTheme = false) {
        DetailContent(previewState(), true, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DetailNotFoundPreview() {
    TrackApplyingTheme(darkTheme = false) {
        DetailContent(DetailUiState(isLoading = false), false, {}, {}, {}, {}, {})
    }
}