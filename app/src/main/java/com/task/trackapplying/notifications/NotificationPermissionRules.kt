package com.task.trackapplying.notifications

/** From this Android version (13, API 33) an app must ask the user before it can show notifications. */
const val RUNTIME_PERMISSION_SDK = 33

/**
 * Should the app show the system permission dialog right after a save?
 * Only on Android 13+, only if notifications are still off and only once per app session,
 * so the user is never nagged.
 */
fun shouldAskForPermission(sdkInt: Int, notificationsEnabled: Boolean, askedThisSession: Boolean): Boolean =
    sdkInt >= RUNTIME_PERMISSION_SDK && !notificationsEnabled && !askedThisSession

/** Show the "Reminders are off" banner only when it matters: notifications are off and there are applications. */
fun shouldShowNotificationsBanner(notificationsEnabled: Boolean, applicationCount: Int): Boolean =
    !notificationsEnabled && applicationCount > 0