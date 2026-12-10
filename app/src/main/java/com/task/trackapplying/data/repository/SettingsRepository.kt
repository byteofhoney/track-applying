package com.task.trackapplying.data.repository

import com.task.trackapplying.data.model.AppSettings
import com.task.trackapplying.data.model.clampReminderDays
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Everything screens can read or change about the app's settings. */
interface SettingsRepository {

    /** The current settings. Screens update by themselves when this changes. */
    val settings: StateFlow<AppSettings>

    /** Sets how many days before a deadline new applications remind you. Kept between 1 and 14. */
    suspend fun setDefaultReminderDays(days: Int)

    /** Chooses dark (true) or light (false) theme. */
    suspend fun setDarkTheme(dark: Boolean)
}

/**
 * Keeps settings in memory only, so they reset when the app closes.
 */
class InMemorySettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {

    private val state = MutableStateFlow(initial)

    override val settings: StateFlow<AppSettings> = state.asStateFlow()

    override suspend fun setDefaultReminderDays(days: Int) {
        state.update { it.copy(defaultReminderDays = clampReminderDays(days)) }
    }

    override suspend fun setDarkTheme(dark: Boolean) {
        state.update { it.copy(darkTheme = dark) }
    }
}