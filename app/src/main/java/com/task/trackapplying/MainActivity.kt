package com.task.trackapplying

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.task.trackapplying.notifications.NotificationIntents
import com.task.trackapplying.ui.navigation.AppRoot
import com.task.trackapplying.ui.theme.TrackApplyingTheme
import kotlinx.coroutines.flow.MutableStateFlow

/** The app's single activity. Every screen is a Compose screen shown inside it. */
class MainActivity : ComponentActivity() {

    /** The application a tapped reminder wants to open, until the navigation graph has handled it. */
    private val pendingApplicationId = MutableStateFlow<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind the status bar and keep its icons white, because the top bar is always navy.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        // Only read the launch intent on a fresh start. After a rotation the same intent is still
        // attached, and reading it again would open the Detail screen a second time.
        if (savedInstanceState == null) {
            pendingApplicationId.value = NotificationIntents.applicationIdFrom(intent)
        }

        val settingsRepository = (application as TrackApplyingApp).settingsRepository
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()
            val openApplicationId by pendingApplicationId.collectAsStateWithLifecycle()
            // null means "follow the phone" until the user flips the switch in Settings.
            TrackApplyingTheme(darkTheme = settings.darkTheme ?: isSystemInDarkTheme()) {
                AppRoot(
                    openApplicationId = openApplicationId,
                    onOpenApplicationHandled = { pendingApplicationId.value = null }
                )
            }
        }
    }

    /** Called when a reminder is tapped while the app is already running (open or in the background). */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        NotificationIntents.applicationIdFrom(intent)?.let { pendingApplicationId.value = it }
    }
}