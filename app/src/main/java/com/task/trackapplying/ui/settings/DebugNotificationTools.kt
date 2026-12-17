package com.task.trackapplying.ui.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.task.trackapplying.TrackApplyingApp
import com.task.trackapplying.notifications.NotificationHelper
import com.task.trackapplying.notifications.ReminderScheduler
import com.task.trackapplying.notifications.isOpenForReminder
import com.task.trackapplying.ui.components.PrimaryButton
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.Spacing
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Duration

/** TEMPORARY test tools for branch 4. Deleted in branch 5, when real scheduling is connected. */
@Composable
fun DebugNotificationTools() {
    val context = LocalContext.current
    val app = context.applicationContext as TrackApplyingApp
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(Spacing.md)) {
            Text("Temporary test tools", style = MaterialTheme.typography.titleMedium)
            Text(
                "Removed in the next branch.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PrimaryButton(
                text = "Show test notification now",
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.md),
                onClick = {
                    val shown = NotificationHelper.show(context, 1, "Test notification", "The channel and icon work.")
                    if (!shown) Toast.makeText(context, "Notifications are turned off for this app", Toast.LENGTH_LONG).show()
                }
            )

            PrimaryButton(
                text = "Test the reminder worker (10 s)",
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
                onClick = {
                    scope.launch {
                        // Uses the first application that is still open (Saved, Applied or Interview).
                        val target = app.repository.applications.first().firstOrNull { isOpenForReminder(it.status) }
                        if (target == null) {
                            Toast.makeText(context, "Add an application first", Toast.LENGTH_LONG).show()
                        } else {
                            ReminderScheduler(context).scheduleAfter(target.id, Duration.ofSeconds(10))
                            Toast.makeText(context, "Reminder for ${target.company} in about 10 seconds", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            )
        }
    }
}