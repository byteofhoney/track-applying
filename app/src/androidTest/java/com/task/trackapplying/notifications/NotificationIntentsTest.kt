package com.task.trackapplying.notifications

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationIntentsTest {

    @Test
    fun applicationIdFrom_readsTheId() {
        val intent = Intent().putExtra(NotificationIntents.EXTRA_APPLICATION_ID, 7L)
        assertEquals(7L, NotificationIntents.applicationIdFrom(intent))
    }

    @Test
    fun applicationIdFrom_ignoresIntentsWithoutAnId() {
        assertNull(NotificationIntents.applicationIdFrom(null))
        assertNull(NotificationIntents.applicationIdFrom(Intent()))
    }

    @Test
    fun applicationIdFrom_ignoresIdsThatCannotBeReal() {
        assertNull(NotificationIntents.applicationIdFrom(Intent().putExtra(NotificationIntents.EXTRA_APPLICATION_ID, 0L)))
        assertNull(NotificationIntents.applicationIdFrom(Intent().putExtra(NotificationIntents.EXTRA_APPLICATION_ID, -5L)))
    }

    @Test
    fun eachApplication_getsItsOwnPendingIntent() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val first = NotificationIntents.openApplication(context, 1)
        val second = NotificationIntents.openApplication(context, 2)
        assertNotNull(first)
        assertNotEquals(first, second)
    }
}