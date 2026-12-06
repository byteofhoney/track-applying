package com.task.trackapplying.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.task.trackapplying.ui.components.PrimaryButton
import com.task.trackapplying.ui.theme.Spacing

/**
 * Temporary stand in for a real screen
 * [navigationButtons] pairs a button label with the navigation it triggers.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    topBar: @Composable () -> Unit,
    navigationButtons: List<Pair<String, () -> Unit>> = emptyList()
) {
    Scaffold(
        topBar = topBar,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.md),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Spacing.md)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(
                "Placeholder screen. The real screen replaces this in a later branch.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            navigationButtons.forEach { (label, onClick) ->
                PrimaryButton(text = label, onClick = onClick, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}