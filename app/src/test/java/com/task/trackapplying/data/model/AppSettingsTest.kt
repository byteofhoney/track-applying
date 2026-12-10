package com.task.trackapplying.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSettingsTest {

    @Test
    fun clamp_keepsValuesInsideTheRange() {
        assertEquals(1, clampReminderDays(0))
        assertEquals(1, clampReminderDays(-5))
        assertEquals(1, clampReminderDays(1))
        assertEquals(7, clampReminderDays(7))
        assertEquals(14, clampReminderDays(14))
        assertEquals(14, clampReminderDays(15))
    }

    @Test
    fun defaults_matchTheDesign() {
        val settings = AppSettings()
        assertEquals(3, settings.defaultReminderDays)
        assertEquals(null, settings.darkTheme) // follows the phone until changed
    }
}