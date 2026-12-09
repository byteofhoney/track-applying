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
import com.task.trackapplying.data.model.ApplicationStatus
import com.task.trackapplying.ui.theme.AppShapes
import com.task.trackapplying.ui.theme.GreyLight
import com.task.trackapplying.ui.theme.Spacing
import com.task.trackapplying.ui.theme.StatusAmber
import com.task.trackapplying.ui.theme.StatusAmberText
import com.task.trackapplying.ui.theme.StatusAmberTint
import com.task.trackapplying.ui.theme.StatusGreen
import com.task.trackapplying.ui.theme.StatusGreenText
import com.task.trackapplying.ui.theme.StatusGreenTint
import com.task.trackapplying.ui.theme.StatusGreyText
import com.task.trackapplying.ui.theme.StatusRed
import com.task.trackapplying.ui.theme.StatusRedTint
import com.task.trackapplying.ui.theme.TextMuted

/** The three colours a chip needs: pale background, dot colour and text colour. */
private data class ChipColors(val tint: Color, val dot: Color, val text: Color)

/** Colour for each status, chosen to match the Home and Detail designs. */
private fun ApplicationStatus.chipColors() = when (this) {
    ApplicationStatus.SAVED -> ChipColors(GreyLight, TextMuted, StatusGreyText)
    ApplicationStatus.APPLIED -> ChipColors(StatusAmberTint, StatusAmber, StatusAmberText)
    ApplicationStatus.INTERVIEW -> ChipColors(StatusGreenTint, StatusGreen, StatusGreenText)
    ApplicationStatus.OFFER -> ChipColors(StatusGreenTint, StatusGreen, StatusGreenText)
    ApplicationStatus.REJECTED -> ChipColors(StatusRedTint, StatusRed, StatusRed)
}

/** pill showing an application's status.eg.Applied". */
@Composable
fun StatusChip(status: ApplicationStatus, modifier: Modifier = Modifier) {
    val colors = status.chipColors()
    Row(
        modifier = modifier
            .clip(AppShapes.pill)
            .background(colors.tint)
            .padding(horizontal = Spacing.md - 4.dp, vertical = Spacing.sm - 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colors.dot))
        Spacer(Modifier.width(Spacing.sm))
        Text(text = status.label, style = MaterialTheme.typography.labelSmall, color = colors.text)
    }
}