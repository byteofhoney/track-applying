package com.task.trackapplying.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.task.trackapplying.TrackApplyingApp
import com.task.trackapplying.ui.cv.CvVersionsViewModel
import com.task.trackapplying.ui.detail.DetailViewModel
import com.task.trackapplying.ui.edit.EditApplicationViewModel
import com.task.trackapplying.ui.home.HomeViewModel
import com.task.trackapplying.ui.search.SearchViewModel
import com.task.trackapplying.ui.stats.StatisticsViewModel
import com.task.trackapplying.ui.settings.SettingsViewModel

/** Builds every ViewModel in the app, giving each one the shared repository. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(trackApplyingApp().repository) }
        initializer {
            EditApplicationViewModel(
                trackApplyingApp().repository,
                trackApplyingApp().settingsRepository,
                trackApplyingApp().reminderScheduler,
                createSavedStateHandle()
            )
        }
        initializer {
            DetailViewModel(
                trackApplyingApp().repository,
                trackApplyingApp().reminderScheduler,
                createSavedStateHandle()
            )
        }
        initializer { SearchViewModel(trackApplyingApp().repository) }
        initializer { CvVersionsViewModel(trackApplyingApp().repository) }
        initializer { StatisticsViewModel(trackApplyingApp().repository) }
        initializer { SettingsViewModel(trackApplyingApp().settingsRepository) }

    }
}

/** Finds the TrackApplyingApp object so the factory can reach its repository. */
fun CreationExtras.trackApplyingApp(): TrackApplyingApp =
    this[APPLICATION_KEY] as TrackApplyingApp