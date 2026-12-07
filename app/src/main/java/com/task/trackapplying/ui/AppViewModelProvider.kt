package com.task.trackapplying.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.task.trackapplying.TrackApplyingApp
import com.task.trackapplying.ui.home.HomeViewModel

/** Builds every ViewModel in the app, giving each one the shared repository. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(trackApplyingApp().repository) }

    }
}

/** Finds the TrackApplyingApp object so the factory can reach its repository. */
fun CreationExtras.trackApplyingApp(): TrackApplyingApp =
    this[APPLICATION_KEY] as TrackApplyingApp