package com.task.trackapplying.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.task.trackapplying.data.model.DeadlineUrgency
import com.task.trackapplying.data.model.deadlineLabel
import com.task.trackapplying.data.model.urgencyFor
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.StatusAmber
import com.task.trackapplying.ui.theme.StatusAmberText
import com.task.trackapplying.ui.theme.StatusAmberTint
import com.task.trackapplying.ui.theme.StatusGreen
import com.task.trackapplying.ui.theme.StatusGreenText
import com.task.trackapplying.ui.theme.StatusGreenTint
import com.task.trackapplying.ui.theme.StatusRed
import com.task.trackapplying.ui.theme.StatusRedTint

/** Bright colour for the dot and the card's side strip. */
internal fun DeadlineUrgency.accentColor(): Color = when (this) {
    DeadlineUrgency.URGENT -> StatusRed
    DeadlineUrgency.SOON -> StatusAmber
    DeadlineUrgency.COMFORTABLE -> StatusGreen
}

/** Pale background of the pill. */
private fun DeadlineUrgency.tintColor(): Color = when (this) {
    DeadlineUrgency.URGENT -> StatusRedTint
    DeadlineUrgency.SOON -> StatusAmberTint
    DeadlineUrgency.COMFORTABLE -> StatusGreenTint
}

/** Darker text colour, it passes the 4.5:1 contrast rule on the pale background. */
private fun DeadlineUrgency.textColor(): Color = when (this) {
    DeadlineUrgency.URGENT -> StatusRed
    DeadlineUrgency.SOON -> StatusAmberText
    DeadlineUrgency.COMFORTABLE -> StatusGreenText
}

/**
 * Pill showing how long is left, for example "Due in 2 days".
 * Red, amber or green comes from [urgencyFor]; the words carry the meaning too, not colour alone.
 */
@Composable
fun DeadlineBadge(daysLeft: Long, modifier: Modifier = Modifier) {
    val urgency = urgencyFor(daysLeft)
    Row(
        modifier = modifier
            .clip(AppShapes.pill)
            .background(urgency.tintColor())
            .padding(horizontal = Spacing.md - 4.dp, vertical = Spacing.sm - 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(urgency.accentColor()))
        Spacer(Modifier.width(Spacing.sm))
        Text(
            text = deadlineLabel(daysLeft),
            style = MaterialTheme.typography.labelSmall,
            color = urgency.textColor()
        )
    }
}