package com.task.trackapplying.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.trackapplying.data.model.AppSettings
import com.task.trackapplying.data.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** State and logic for the Settings screen. */
class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settings

    // The repository keeps the value inside 1 to 14, so these never need to check the limits themselves.
    fun increaseReminderDays() {
        viewModelScope.launch { repository.setDefaultReminderDays(settings.value.defaultReminderDays + 1) }
    }

    fun decreaseReminderDays() {
        viewModelScope.launch { repository.setDefaultReminderDays(settings.value.defaultReminderDays - 1) }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(dark) }
    }
}