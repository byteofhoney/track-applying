package com.task.trackapplying

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.task.trackapplying.ui.navigation.AppRoot
import com.task.trackapplying.ui.theme.TrackApplyingTheme

/** The app's single activity. Every screen is a Compose screen shown inside it. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind the status bar and keep its icons white
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        val settingsRepository = (application as TrackApplyingApp).settingsRepository
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()
            // null means "follow the phone" until the user flips the switch in Settings.
            TrackApplyingTheme(darkTheme = settings.darkTheme ?: isSystemInDarkTheme()) {
                AppRoot()
            }
        }
    }
}