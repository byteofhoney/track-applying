package com.task.trackapplying.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.task.trackapplying.data.model.MAX_REMINDER_DAYS
import com.task.trackapplying.data.model.MIN_REMINDER_DAYS
import com.task.trackapplying.ui.AppViewModelProvider
import com.task.trackapplying.ui.components.MenuTopBar
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.TrackApplyingTheme
import androidx.compose.foundation.layout.height

/** Settings screen: connects to the ViewModel and passes its state to [SettingsContent]. */
@Composable
fun SettingsScreen(
    onMenuClick: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // null means "follow the phone", so the switch shows whatever theme the phone is using right now.
    val isDark = settings.darkTheme ?: isSystemInDarkTheme()

    SettingsContent(
        reminderDays = settings.defaultReminderDays,
        isDark = isDark,
        onMenuClick = onMenuClick,
        onDecrease = viewModel::decreaseReminderDays,
        onIncrease = viewModel::increaseReminderDays,
        onDarkThemeChange = viewModel::setDarkTheme,
        extraContent = { DebugNotificationTools() }
    )
}

/** Draws the Settings screen. */
@Composable
fun SettingsContent(
    reminderDays: Int,
    isDark: Boolean,
    onMenuClick: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    extraContent: @Composable () -> Unit = {}
) {
    Scaffold(
        topBar = { MenuTopBar(title = "Settings", onMenuClick = onMenuClick) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()) // scrolls with very large text sizes
                .padding(Spacing.md)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.card,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)) {

                    SettingRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Default reminder",
                        subtitle = "Days before a deadline"
                    ) {
                        DaysStepper(days = reminderDays, onDecrease = onDecrease, onIncrease = onIncrease)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    SettingRow(
                        icon = if (isDark) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                        title = "Theme",
                        subtitle = "Light or dark"
                    ) {
                        ThemeToggle(isDark = isDark, onToggle = onDarkThemeChange)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // About row: no icon, just a label and the app version.
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "About",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "TrackApplying v1.0",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(Spacing.md))
            extraContent()
        }
    }
}

/** One settings line: pink icon square, title and subtitle on the left, a control on the right. */
@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    control: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(AppShapes.field)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.width(Spacing.md - 4.dp))
        // weight(1f) lets the text wrap onto more lines on narrow screens instead of overflowing.
        Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        control()
    }
}

/** The "- 3 +" control. A button greys out when the value reaches its limit (1 or 14). */
@Composable
private fun DaysStepper(days: Int, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    Row(
        modifier = Modifier.semantics(mergeDescendants = false) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        StepperButton(
            icon = Icons.Outlined.Remove,
            description = "Decrease reminder days",
            enabled = days > MIN_REMINDER_DAYS,
            filled = false,
            onClick = onDecrease
        )
        Text(
            text = "$days",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .width(28.dp)
                .semantics { contentDescription = if (days == 1) "1 day" else "$days days" }
        )
        StepperButton(
            icon = Icons.Outlined.Add,
            description = "Increase reminder days",
            enabled = days < MAX_REMINDER_DAYS,
            filled = true,
            onClick = onIncrease
        )
    }
}

/** One stepper button, 48 x 48 dp. The plus button is filled (navy, or pink in dark theme)  */
@Composable
private fun StepperButton(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    filled: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp),
        shape = AppShapes.field,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = if (filled) colors.primary else colors.surfaceVariant,
            contentColor = if (filled) colors.onPrimary else colors.onSurface,
            disabledContainerColor = colors.surfaceVariant.copy(alpha = 0.5f),
            disabledContentColor = colors.onSurfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Icon(icon, contentDescription = description)
    }
}

//  Previews

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SettingsLightPreview() {
    TrackApplyingTheme(darkTheme = false) {
        SettingsContent(3, false, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SettingsDarkPreview() {
    TrackApplyingTheme(darkTheme = true) {
        SettingsContent(3, true, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SettingsAtMaximumPreview() {
    TrackApplyingTheme(darkTheme = false) {
        SettingsContent(14, false, {}, {}, {}, {}) // the plus button is greyed out
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun SettingsSmallScreenPreview() {
    TrackApplyingTheme(darkTheme = false) {
        SettingsContent(3, false, {}, {}, {}, {})
    }
}