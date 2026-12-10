package com.task.trackapplying.ui.settings

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.BlushPink
import com.task.trackapplying.ui.theme.Navy
import com.task.trackapplying.ui.theme.White

/**
 * The sun / moon switch. A pink circle slides under the active icon.
 * [isDark] true means the moon is active. The whole pill is one 48 dp
 */
@Composable
fun ThemeToggle(
    isDark: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val knobOffset by animateDpAsState(targetValue = if (isDark) 48.dp else 0.dp, label = "themeKnob")
    // In dark theme the track is a lighter surface, so the pill does not disappear into the card.
    val trackColor = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Navy

    Box(
        modifier = modifier
            .width(96.dp)
            .height(48.dp)
            .clip(AppShapes.pill)
            .background(trackColor)
            .toggleable(value = isDark, role = Role.Switch, onValueChange = onToggle)
            .semantics { contentDescription = "Dark theme" }
    ) {
        // The pink circle that slides
        Box(
            modifier = Modifier
                .offset(x = knobOffset)
                .size(48.dp)
                .padding(5.dp)
                .clip(CircleShape)
                .background(BlushPink)
        )
        Row {
            ToggleIcon(icon = Icons.Outlined.LightMode, active = !isDark)
            ToggleIcon(icon = Icons.Outlined.DarkMode, active = isDark)
        }
    }
}

/** One icon slot. The active icon is navy (on the pink circle), the other is a soft white. */
@Composable
private fun ToggleIcon(icon: ImageVector, active: Boolean) {
    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) Navy else White.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}