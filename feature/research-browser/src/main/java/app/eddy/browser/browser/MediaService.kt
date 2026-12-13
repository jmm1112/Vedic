package app.eddy.browser.browser

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import app.eddy.browser.R
import com.vedic.app.feature.researchbrowser.integration.EddyRuntimeHost

/**
 * Keeps page audio and video playing with system media controls after the browser leaves the screen.
 * Without it the cached-app freezer stops the process a few seconds after the app is backgrounded.
 */
class MediaService : Service() {
    private val audio by lazy { getSystemService(AudioManager::class.java) }
    private val notifications by lazy { getSystemService(NotificationManager::class.java) }
    private val handler = Handler(Looper.getMainLooper())
    private val stopRunnable = Runnable { stopSelf() }
    private lateinit var session: MediaSession
    private var paused = false
    private val openBrowser by lazy {
        PendingIntent.getActivity(this, 0, EddyRuntimeHost.hostLaunchIntent(this), PendingIntent.FLAG_IMMUTABLE)
    }

    // Only this app's playback is reported. The grace period covers the gap between tracks or before an ad.
    private val callback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>) = scheduleStopIfIdle()
    }

    private fun scheduleStopIfIdle() {
        if (paused) return
        handler.removeCallbacks(stopRunnable)
        if (!isPlaying(this)) handler.postDelayed(stopRunnable, IDLE_STOP_MS)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.channel_media), NotificationManager.IMPORTANCE_LOW),
        )
        session = MediaSession(this, "VedicBrowser").apply {
            setSessionActivity(openBrowser)
            setMetadata(
                MediaMetadata.Builder()
                    .putString(MediaMetadata.METADATA_KEY_TITLE, getString(R.string.vedic_browser_name))
                    .putString(MediaMetadata.METADATA_KEY_ARTIST, applicationInfo.loadLabel(packageManager).toString())
                    .build(),
            )
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = handle(BrowserMediaCommand.PLAY)
                override fun onPause() = handle(BrowserMediaCommand.PAUSE)
                override fun onCustomAction(action: String, extras: Bundle?) {
                    BrowserMediaCommand.entries.firstOrNull { it.name == action }?.let(::handle)
                }
            }, handler)
        }
        audio.registerAudioPlaybackCallback(callback, handler)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == null) {
            updatePlaybackState()
            session.isActive = true
            ServiceCompat.startForeground(this, NOTIFICATION_ID, build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            scheduleStopIfIdle()
        } else if (session.isActive) {
            BrowserMediaCommand.entries.firstOrNull { it.name == action }?.let(::handle)
        } else {
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    private fun updatePlaybackState() {
        session.setPlaybackState(
            PlaybackState.Builder()
                .setState(
                    if (paused) PlaybackState.STATE_PAUSED else PlaybackState.STATE_PLAYING,
                    PlaybackState.PLAYBACK_POSITION_UNKNOWN,
                    if (paused) 0f else 1f,
                )
                .setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE)
                .addCustomAction(BrowserMediaCommand.REWIND.name, getString(R.string.media_rewind), R.drawable.ic_browser_rewind)
                .addCustomAction(BrowserMediaCommand.FORWARD.name, getString(R.string.media_forward), R.drawable.ic_browser_forward)
                .build(),
        )
    }

    private fun handle(command: BrowserMediaCommand) {
        val dispatch = onCommand ?: return
        dispatch(command)
        val wasPaused = paused
        when (command) {
            BrowserMediaCommand.PAUSE -> paused = true
            BrowserMediaCommand.PLAY -> paused = false
            BrowserMediaCommand.REWIND, BrowserMediaCommand.FORWARD -> Unit
        }
        if (wasPaused != paused) {
            updatePlaybackState()
            // SystemUI uses PlaybackState. The notification actions also need to reflect it on older Android.
            notifications.notify(NOTIFICATION_ID, build())
        }
        if (paused) {
            handler.removeCallbacks(stopRunnable)
            handler.postDelayed(stopRunnable, PAUSED_STOP_MS)
        } else {
            scheduleStopIfIdle()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(stopRunnable)
        audio.unregisterAudioPlaybackCallback(callback)
        session.release()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun build() = Notification.Builder(this, CHANNEL)
        .setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle(getString(R.string.vedic_browser_name))
        .setOngoing(!paused)
        .setContentIntent(openBrowser)
        .addAction(notificationAction(BrowserMediaCommand.REWIND))
        .addAction(notificationAction(if (paused) BrowserMediaCommand.PLAY else BrowserMediaCommand.PAUSE))
        .addAction(notificationAction(BrowserMediaCommand.FORWARD))
        .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken).setShowActionsInCompactView(0, 1, 2))
        .apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
            }
        }
        .build()

    private fun notificationAction(command: BrowserMediaCommand): Notification.Action {
        val intent = Intent(this, MediaService::class.java).setAction(command.name)
        return Notification.Action.Builder(
            Icon.createWithResource(this, command.icon),
            getString(command.label),
            PendingIntent.getService(this, 0, intent, PendingIntent.FLAG_IMMUTABLE),
        ).build()
    }

    companion object {
        private const val CHANNEL = "media"
        private const val NOTIFICATION_ID = 7002
        private const val IDLE_STOP_MS = 15_000L
        private const val PAUSED_STOP_MS = 10 * 60_000L

        /** Set by the view model, which owns the tabs. */
        @Volatile internal var onCommand: ((BrowserMediaCommand) -> Unit)? = null

        // A paused WebView player stays in the playback list, so also require audio to be actually playing.
        // ponytail: isMusicActive is device-wide, so another app's music keeps the notification up.
        fun isPlaying(context: Context) = context.getSystemService(AudioManager::class.java)
            .let { it.activePlaybackConfigurations.isNotEmpty() && it.isMusicActive }

        fun start(context: Context) = ContextCompat.startForegroundService(context, Intent(context, MediaService::class.java))

        fun stop(context: Context) = context.stopService(Intent(context, MediaService::class.java))
    }
}
