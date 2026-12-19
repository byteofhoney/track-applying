package com.task.trackapplying.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.task.trackapplying.notifications.NotificationPermission

/**
 * Whether notifications are on right now. It re checks every time the user returns to the app,
 * so turning notifications on in the phone's settings updates the screen straight away.
 */
@Composable
fun rememberNotificationsEnabled(): State<Boolean> {
    val context = LocalContext.current
    val enabled = remember { mutableStateOf(NotificationPermission.areEnabled(context)) }
    LifecycleResumeEffect(Unit) {
        enabled.value = NotificationPermission.areEnabled(context)
        onPauseOrDispose { }
    }
    return enabled
}

/**
 * Returns the action for a "Turn on" button.
 * Android 13+: shows the system permission dialog. If Android no longer allows asking
 * (the user said no twice), it explains and opens the phone's notification settings instead.
 * Older Android: opens the phone's notification settings directly.
 */
@Composable
fun rememberEnableNotificationsAction(): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) {
            val activity = context.findActivity()
            // Not granted AND no rationale means Android will not show the dialog again.
            val blocked = activity != null &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
            if (blocked) {
                Toast.makeText(context, "Turn on notifications in the app settings", Toast.LENGTH_LONG).show()
                NotificationPermission.openSettings(context)
            }
        }
    }
    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            NotificationPermission.openSettings(context)
        }
    }
}

/** Finds the Activity behind a Compose context, which is needed to check the permission rationale. */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}