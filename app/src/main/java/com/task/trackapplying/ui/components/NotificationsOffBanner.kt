package com.task.trackapplying.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.TrackApplyingTheme

/**
 * A banner telling the user that deadline reminders will not arrive because notifications are off.
 * The "Turn on" button asks for permission or opens the phone's settings if Android no longer lets us ask.
 */
@Composable
fun NotificationsOffBanner(onTurnOn: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(start = Spacing.md, top = Spacing.sm, bottom = Spacing.sm, end = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Reminders are off",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Turn on notifications to get deadline alerts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            // heightIn(min = 48.dp) keeps the touch target at the required size.
            TextButton(onClick = onTurnOn, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(
                    text = "Turn on",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun NotificationsOffBannerLightPreview() {
    TrackApplyingTheme(darkTheme = false) { NotificationsOffBanner(onTurnOn = {}, modifier = Modifier.padding(16.dp)) }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun NotificationsOffBannerDarkPreview() {
    TrackApplyingTheme(darkTheme = true) { NotificationsOffBanner(onTurnOn = {}, modifier = Modifier.padding(16.dp)) }
}