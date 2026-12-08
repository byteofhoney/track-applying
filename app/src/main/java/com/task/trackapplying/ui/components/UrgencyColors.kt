package com.task.trackapplying.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.task.trackapplying.data.model.DeadlineUrgency
import com.task.trackapplying.ui.theme.StatusAmberOnDark
import com.task.trackapplying.ui.theme.StatusAmberText
import com.task.trackapplying.ui.theme.StatusGreenOnDark
import com.task.trackapplying.ui.theme.StatusGreenText
import com.task.trackapplying.ui.theme.StatusRed
import com.task.trackapplying.ui.theme.StatusRedOnDark

/** Text colour for an urgency level  */
@Composable
fun DeadlineUrgency.textColorForTheme(): Color {
    // A dark background means..in dark theme
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return when (this) {
        DeadlineUrgency.URGENT -> if (isDark) StatusRedOnDark else StatusRed
        DeadlineUrgency.SOON -> if (isDark) StatusAmberOnDark else StatusAmberText
        DeadlineUrgency.COMFORTABLE -> if (isDark) StatusGreenOnDark else StatusGreenText
    }
}