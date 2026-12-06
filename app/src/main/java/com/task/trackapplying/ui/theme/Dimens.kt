package com.task.trackapplying.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Spacing steps on the 8 dp grid from the style guide.  */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
}

/** Corner shapes from the style guide: cards 16 dp, fields and buttons 14 dp, pills fully round. */
object AppShapes {
    val card = RoundedCornerShape(16.dp)
    val field = RoundedCornerShape(14.dp)
    val button = RoundedCornerShape(14.dp)
    val pill = RoundedCornerShape(50)
}