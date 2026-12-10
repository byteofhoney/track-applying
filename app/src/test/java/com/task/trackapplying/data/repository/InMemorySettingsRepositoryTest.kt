package com.task.trackapplying.data.repository

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemorySettingsRepositoryTest {

    private val repo = InMemorySettingsRepository()

    @Test
    fun startsWithDefaults() {
        assertEquals(3, repo.settings.value.defaultReminderDays)
        assertNull(repo.settings.value.darkTheme)
    }

    @Test
    fun reminderDays_areKeptInsideTheRange() = runBlocking {
        repo.setDefaultReminderDays(10)
        assertEquals(10, repo.settings.value.defaultReminderDays)
        repo.setDefaultReminderDays(99)
        assertEquals(14, repo.settings.value.defaultReminderDays)
        repo.setDefaultReminderDays(0)
        assertEquals(1, repo.settings.value.defaultReminderDays)
    }

    @Test
    fun darkTheme_canBeSwitchedBothWays_withoutTouchingReminderDays() = runBlocking {
        repo.setDefaultReminderDays(5)
        repo.setDarkTheme(true)
        assertEquals(true, repo.settings.value.darkTheme)
        repo.setDarkTheme(false)
        assertEquals(false, repo.settings.value.darkTheme)
        assertEquals(5, repo.settings.value.defaultReminderDays)
    }
}