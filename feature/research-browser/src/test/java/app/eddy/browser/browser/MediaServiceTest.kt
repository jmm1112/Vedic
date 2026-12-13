package app.eddy.browser.browser

import android.app.Notification
import android.app.NotificationManager
import android.content.Intent
import android.media.session.MediaSession
import android.os.Looper
import androidx.core.os.BundleCompat
import app.eddy.browser.R
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MediaServiceTest {
    @Test
    fun pausedNotificationSurvivesIdleGracePeriodAndOffersPlayAndBothSeekActions() {
        val serviceController = Robolectric.buildService(MediaService::class.java).create()
        val service = serviceController.get()
        val commands = mutableListOf<BrowserMediaCommand>()
        MediaService.onCommand = { commands.add(it) }

        try {
            service.onStartCommand(Intent(service, MediaService::class.java), 0, 1)
            val shadowService = shadowOf(service)
            val notification = requireNotNull(shadowService.lastForegroundNotification)
            assertEquals(Notification.MediaStyle::class.java.name, notification.extras.getString(Notification.EXTRA_TEMPLATE))
            assertNotNull(
                BundleCompat.getParcelable(notification.extras, Notification.EXTRA_MEDIA_SESSION, MediaSession.Token::class.java),
            )
            assertTrue(requireNotNull(notification.contentIntent).isActivity)
            assertEquals(
                listOf(R.string.media_rewind, R.string.media_pause, R.string.media_forward).map(service::getString),
                notification.actions.map { it.title.toString() },
            )
            service.onStartCommand(shadowOf(notification.actions[1].actionIntent).savedIntent, 0, 2)
            assertFalse(shadowService.isStoppedBySelf)

            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(20))
            assertFalse(shadowService.isStoppedBySelf)
            val paused = service.getSystemService(NotificationManager::class.java).activeNotifications.single().notification
            assertEquals(service.getString(R.string.media_play), paused.actions[1].title)
            for ((index, action) in paused.actions.withIndex()) {
                service.onStartCommand(shadowOf(action.actionIntent).savedIntent, 0, 3 + index)
            }
            assertEquals(
                listOf(BrowserMediaCommand.PAUSE, BrowserMediaCommand.REWIND, BrowserMediaCommand.PLAY, BrowserMediaCommand.FORWARD),
                commands,
            )
        } finally {
            serviceController.destroy()
            MediaService.onCommand = null
        }
    }

    @Test
    fun pausedServiceIsReleasedAfterTenMinutesWithoutInteraction() {
        val serviceController = Robolectric.buildService(MediaService::class.java).create()
        val service = serviceController.get()
        MediaService.onCommand = {}
        try {
            service.onStartCommand(Intent(service, MediaService::class.java), 0, 1)
            val shadowService = shadowOf(service)
            val pause = requireNotNull(shadowService.lastForegroundNotification).actions[1]
            service.onStartCommand(shadowOf(pause.actionIntent).savedIntent, 0, 2)

            val looper = shadowOf(Looper.getMainLooper())
            looper.idleFor(Duration.ofMinutes(9))
            assertFalse(shadowService.isStoppedBySelf)
            looper.idleFor(Duration.ofMinutes(1))
            assertTrue(shadowService.isStoppedBySelf)
        } finally {
            serviceController.destroy()
            MediaService.onCommand = null
        }
    }

    @Test
    fun idleServiceStopsAndRemovesItsForegroundNotification() {
        val serviceController = Robolectric.buildService(MediaService::class.java).create()
        val service = serviceController.get()
        service.onStartCommand(Intent(service, MediaService::class.java), 0, 1)
        val shadowService = shadowOf(service)
        assertFalse(shadowService.isStoppedBySelf)

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(15))
        assertTrue(shadowService.isStoppedBySelf)

        serviceController.destroy()
        assertTrue(shadowService.notificationShouldRemoved)
    }
}
