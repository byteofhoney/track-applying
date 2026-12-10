package com.task.trackapplying.ui.cv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.task.trackapplying.data.model.CvVersionWithUsage
import com.task.trackapplying.data.sample.SampleData
import com.task.trackapplying.ui.AppViewModelProvider
import com.task.trackapplying.ui.components.AddFab
import com.task.trackapplying.ui.components.ConfirmDialog
import com.task.trackapplying.ui.components.EmptyState
import com.task.trackapplying.ui.components.MenuTopBar
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.TrackApplyingTheme

/** Everything the user can do on this screen. All default to "do nothing" */
class CvActions(
    val onMenuClick: () -> Unit = {},
    val onAdd: () -> Unit = {},
    val onEdit: (Long) -> Unit = {},
    val onNameChange: (String) -> Unit = {},
    val onNoteChange: (String) -> Unit = {},
    val onSave: () -> Unit = {},
    val onDismissEditor: () -> Unit = {},
    val onDelete: (Long) -> Unit = {},
    val onDeleteCancel: () -> Unit = {},
    val onDeleteConfirm: () -> Unit = {}
)

/** CV versions screen: connects to the ViewModel and passes its state to [CvVersionsContent]. */
@Composable
fun CvVersionsScreen(
    onMenuClick: () -> Unit,
    viewModel: CvVersionsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CvVersionsContent(
        state = state,
        actions = CvActions(
            onMenuClick = onMenuClick,
            onAdd = viewModel::openAdd,
            onEdit = viewModel::openEdit,
            onNameChange = viewModel::onNameChange,
            onNoteChange = viewModel::onNoteChange,
            onSave = viewModel::save,
            onDismissEditor = viewModel::dismissEditor,
            onDelete = viewModel::requestDelete,
            onDeleteCancel = viewModel::cancelDelete,
            onDeleteConfirm = viewModel::confirmDelete
        )
    )
}

/** Draws the screen from a [CvUiState] */
@Composable
fun CvVersionsContent(state: CvUiState, actions: CvActions) {
    Scaffold(
        topBar = { MenuTopBar(title = "My CV versions", onMenuClick = actions.onMenuClick) },
        floatingActionButton = { AddFab(onClick = actions.onAdd, contentDescription = "Add CV version") },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when {
            state.isLoading -> Unit

            state.items.isEmpty() -> EmptyState(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                icon = Icons.Outlined.Description,
                title = "No CV versions yet",
                message = "Save the CV versions you send, then link one to each application.",
                actionLabel = "Add CV version",
                onAction = actions.onAdd
            )

            else -> LazyColumn(
                modifier = Modifier.padding(innerPadding),
                // Extra bottom space so the last card is not hidden behind the + button.
                contentPadding = PaddingValues(
                    start = Spacing.md, end = Spacing.md, top = Spacing.md, bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                items(items = state.items, key = { it.cv.id }) { item ->
                    CvVersionCard(
                        item = item,
                        onEdit = { actions.onEdit(item.cv.id) },
                        onDelete = { actions.onDelete(item.cv.id) }
                    )
                }
            }
        }
    }

    // The add/edit dialog
    state.editor?.let { editor ->
        CvEditorDialog(
            editor = editor,
            onNameChange = actions.onNameChange,
            onNoteChange = actions.onNoteChange,
            onSave = actions.onSave,
            onDismiss = actions.onDismissEditor
        )
    }

    // The delete confirmation, while it is open (reuses the shared dialog from the Detail screen).
    state.deleteTarget?.let { target ->
        ConfirmDialog(
            title = "Delete CV version?",
            message = deleteWarning(target.cv.name, target.usageCount),
            confirmLabel = "Delete",
            onConfirm = actions.onDeleteConfirm,
            onDismiss = actions.onDeleteCancel
        )
    }
}

// Previews

/** Sample CVs with usage counts */
private fun previewItems(): List<CvVersionWithUsage> {
    val applications = SampleData.applications()
    return SampleData.cvVersions().map { cv ->
        CvVersionWithUsage(cv, applications.count { it.cvVersionId == cv.id })
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CvLightPreview() {
    TrackApplyingTheme(darkTheme = false) {
        CvVersionsContent(CvUiState(items = previewItems(), isLoading = false), CvActions())
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CvDarkPreview() {
    TrackApplyingTheme(darkTheme = true) {
        CvVersionsContent(CvUiState(items = previewItems(), isLoading = false), CvActions())
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CvEmptyPreview() {
    TrackApplyingTheme(darkTheme = false) {
        CvVersionsContent(CvUiState(isLoading = false), CvActions())
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CvEditorErrorPreview() {
    TrackApplyingTheme(darkTheme = false) {
        CvVersionsContent(
            CvUiState(
                items = previewItems(),
                isLoading = false,
                editor = CvEditorState(nameError = "Please enter a name", showErrors = true)
            ),
            CvActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CvDeleteDialogPreview() {
    TrackApplyingTheme(darkTheme = false) {
        val items = previewItems()
        CvVersionsContent(
            CvUiState(items = items, isLoading = false, deleteTarget = items.first()),
            CvActions()
        )
    }
}