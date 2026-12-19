package com.task.trackapplying.notifications

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPermissionRulesTest {

    @Test
    fun asksOnAndroid13_whenOff_andNotAskedYet() {
        assertTrue(shouldAskForPermission(sdkInt = 33, notificationsEnabled = false, askedThisSession = false))
        assertTrue(shouldAskForPermission(sdkInt = 36, notificationsEnabled = false, askedThisSession = false))
    }

    @Test
    fun doesNotAskOnOlderAndroid_becauseNoRuntimePermissionExists() {
        assertFalse(shouldAskForPermission(sdkInt = 32, notificationsEnabled = false, askedThisSession = false))
        assertFalse(shouldAskForPermission(sdkInt = 24, notificationsEnabled = false, askedThisSession = false))
    }

    @Test
    fun doesNotAskWhenAlreadyOn_orAlreadyAskedThisSession() {
        assertFalse(shouldAskForPermission(sdkInt = 34, notificationsEnabled = true, askedThisSession = false))
        assertFalse(shouldAskForPermission(sdkInt = 34, notificationsEnabled = false, askedThisSession = true))
    }

    @Test
    fun banner_showsOnlyWhenOffAndThereAreApplications() {
        assertTrue(shouldShowNotificationsBanner(notificationsEnabled = false, applicationCount = 3))
        assertFalse(shouldShowNotificationsBanner(notificationsEnabled = false, applicationCount = 0))
        assertFalse(shouldShowNotificationsBanner(notificationsEnabled = true, applicationCount = 3))
    }
}