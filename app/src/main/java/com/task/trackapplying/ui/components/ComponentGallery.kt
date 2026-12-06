package com.task.trackapplying.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.task.trackapplying.data.sample.SampleData
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.TrackApplyingTheme

/** Preview-only page showing every shared component. Not part of the real app. */
@Composable
private fun ComponentGallery() {
    var selectedChip by remember { mutableIntStateOf(0) }
    var company by remember { mutableStateOf("Acme Corp") }
    val apps = SampleData.applications().take(3)

    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            MenuTopBar(title = "TrackApplying", onMenuClick = {}, actions = {
                IconButton(onClick = {}) { Icon(Icons.Outlined.Search, contentDescription = "Search") }
            })
            Column(
                modifier = Modifier.padding(horizontal = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                BackTopBar(title = "Add application", onBackClick = {})
                FilterChipsRow(
                    labels = listOf("All", "Applied", "Interview", "Offer"),
                    selectedIndex = selectedChip,
                    onSelected = { selectedChip = it }
                )
                apps.forEach { ApplicationCard(application = it, onClick = {}) }
                AppTextField(label = "Company", value = company, onValueChange = { company = it })
                AppTextField(
                    label = "Role", value = "", onValueChange = {},
                    errorMessage = "Please enter a role"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    PrimaryButton(text = "Save", onClick = {})
                    DangerOutlinedButton(text = "Delete", onClick = {}, icon = Icons.Outlined.Delete)
                }
                AddFab(onClick = {}, contentDescription = "Add application")
                EmptyState(
                    icon = Icons.Outlined.Search,
                    title = "No applications found",
                    message = "Try a different search or filter.",
                    actionLabel = "Clear filters",
                    onAction = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 1500)
@Composable
private fun ComponentGalleryLightPreview() {
    TrackApplyingTheme(darkTheme = false) { ComponentGallery() }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 1500)
@Composable
private fun ComponentGalleryDarkPreview() {
    TrackApplyingTheme(darkTheme = true) { ComponentGallery() }
}