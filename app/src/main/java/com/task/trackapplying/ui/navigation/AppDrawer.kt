package com.task.trackapplying.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.task.trackapplying.ui.theme.BlushPink
import com.task.trackapplying.ui.theme.Navy
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.White

/** The four entries in the drawer menu. */
enum class DrawerEntry(val route: String, val label: String, val icon: ImageVector) {
    HOME(Routes.HOME, "Home", Icons.Outlined.Home),
    CV_VERSIONS(Routes.CV_VERSIONS, "Documents (CVs)", Icons.Outlined.Description),
    STATISTICS(Routes.STATISTICS, "Statistics", Icons.Outlined.BarChart),
    SETTINGS(Routes.SETTINGS, "Settings", Icons.Outlined.Settings)
}

/**
 * The hamburger menu panel: navy header, four items, version at the bottom.
 * [selectedRoute] is the screen currently shown, which gets the pink highlight.
 */
@Composable
fun AppDrawerContent(
    selectedRoute: String?,
    onItemClick: (String) -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
        DrawerHeader()
        Spacer(Modifier.height(Spacing.sm))

        DrawerEntry.entries.forEach { entry ->
            NavigationDrawerItem(
                label = { Text(entry.label, style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(entry.icon, contentDescription = null) },
                selected = entry.route == selectedRoute,
                onClick = { onItemClick(entry.route) },
                shape = RoundedCornerShape(16.dp),
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 2.dp)
            )
        }

        Spacer(Modifier.weight(1f)) // pushes the version text to the bottom
        Text(
            text = "Version 1.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.navigationBarsPadding().padding(Spacing.lg)
        )
    }
}

/** Navy block at the top of the drawer with the logo square, app name and tagline. */
@Composable
private fun DrawerHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Navy)
            .statusBarsPadding()
            .padding(Spacing.lg)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BlushPink),
            contentAlignment = Alignment.Center
        ) {
            Text("T", style = MaterialTheme.typography.titleLarge, color = Navy)
        }
        Spacer(Modifier.height(Spacing.md))
        Text("TrackApplying", style = MaterialTheme.typography.titleLarge, color = White)
        Text(
            "Internship tracker",
            style = MaterialTheme.typography.bodyMedium,
            color = White.copy(alpha = 0.7f)
        )
    }
}