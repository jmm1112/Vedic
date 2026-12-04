package com.vedic.app.core.audio

import android.content.ComponentName
import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.vedic.app.core.model.AudioSourceClassification
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VedicAudioTrack(
    val passageUrn: String,
    val title: String,
    val subtitle: String,
    val spokenText: String,
    val languageCode: String = "sa",
    val audioUri: String? = null,
    val sourceClassification: AudioSourceClassification = if (audioUri != null) {
        AudioSourceClassification.AUTHENTIC_CHANT
    } else {
        AudioSourceClassification.SYNTHETIC_TTS
    },
)

enum class AudioRepeatMode(val label: String) {
    OFF("Once"),
    REPEAT_VERSE("Repeat Verse"),
    CHAPTER_CONTINUOUS("Continuous"),
}

data class VedicAudioUiState(
    val isPlaying: Boolean = false,
    val currentUrn: String? = null,
    val currentTitle: String? = null,
    val currentSubtitle: String? = null,
    val sourceClassification: AudioSourceClassification = AudioSourceClassification.SYNTHETIC_TTS,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.OFF,
    val sleepTimerRemainingSec: Int? = null,
    val statusNote: String? = null,
)

@Singleton
class VedicAudioController @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(VedicAudioUiState())
    val state: StateFlow<VedicAudioUiState> = _state.asStateFlow()

    private var playlist: List<VedicAudioTrack> = emptyList()
    private var playlistIndex: Int = 0

    private var mediaController: MediaController? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingTtsTrack: VedicAudioTrack? = null
    private var sleepTimerJob: Job? = null

    fun playTrack(
        track: VedicAudioTrack,
        chapterQueue: List<VedicAudioTrack> = listOf(track),
    ) {
        playlist = chapterQueue.ifEmpty { listOf(track) }
        playlistIndex = playlist.indexOfFirst { it.passageUrn == track.passageUrn }.coerceAtLeast(0)
        startCurrentTrack()
    }

    private fun startCurrentTrack() {
        val track = playlist.getOrNull(playlistIndex) ?: return
        stopActiveEnginesOnly()

        _state.update {
            it.copy(
                isPlaying = true,
                currentUrn = track.passageUrn,
                currentTitle = track.title,
                currentSubtitle = track.subtitle,
                sourceClassification = track.sourceClassification,
                statusNote = if (track.sourceClassification == AudioSourceClassification.SYNTHETIC_TTS) {
                    "Playing via Android Synthetic TTS (no pre-recorded Sanskrit chant bundled for this verse)"
                } else {
                    "Streaming authentic chant via Media3"
                },
            )
        }

        if (!track.audioUri.isNullOrBlank()) {
            playViaMedia3(track)
        } else {
            playViaTts(track)
        }
    }

    private fun playViaMedia3(track: VedicAudioTrack) {
        val token = SessionToken(context, ComponentName(context, VedicMediaSessionService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                runCatching {
                    val controller = future.get()
                    mediaController = controller
                    controller.setPlaybackSpeed(_state.value.playbackSpeed)
                    controller.repeatMode = if (_state.value.repeatMode == AudioRepeatMode.REPEAT_VERSE) {
                        Player.REPEAT_MODE_ONE
                    } else {
                        Player.REPEAT_MODE_OFF
                    }
                    val item = MediaItem.Builder()
                        .setUri(track.audioUri)
                        .setMediaId(track.passageUrn)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(track.title)
                                .setSubtitle(track.subtitle)
                                .build(),
                        )
                        .build()
                    controller.setMediaItem(item)
                    controller.prepare()
                    controller.play()
                }.onFailure { err ->
                    _state.update { it.copy(isPlaying = false, statusNote = "Audio playback failed: ${err.message}") }
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    private fun playViaTts(track: VedicAudioTrack) {
        if (tts == null) {
            pendingTtsTrack = track
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.setOnUtteranceProgressListener(
                        object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                // State already marked playing when speak() is queued
                            }
                            override fun onDone(utteranceId: String?) {
                                scope.launch { handleTrackCompleted() }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                scope.launch {
                                    _state.update { it.copy(isPlaying = false, statusNote = "TTS voice unavailable on this device.") }
                                }
                            }
                        },
                    )
                    pendingTtsTrack?.let { pending ->
                        pendingTtsTrack = null
                        speakTrackNow(pending)
                    }
                } else {
                    _state.update {
                        it.copy(isPlaying = false, statusNote = "Android Text-to-Speech engine not initialized.")
                    }
                }
            }
        } else if (ttsReady) {
            speakTrackNow(track)
        } else {
            pendingTtsTrack = track
        }
    }

    private fun speakTrackNow(track: VedicAudioTrack) {
        val engine = tts ?: return
        val locale = when (track.languageCode.lowercase(Locale.ROOT)) {
            "sa" -> Locale.forLanguageTag("sa-IN")
            "hi" -> Locale.forLanguageTag("hi-IN")
            "or" -> Locale.forLanguageTag("or-IN")
            else -> Locale.ENGLISH
        }
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Graceful fallback to Hindi/English voice if Sanskrit TTS data isn't installed on emulator
            val hiFallback = engine.setLanguage(Locale.forLanguageTag("hi-IN"))
            if (hiFallback == TextToSpeech.LANG_MISSING_DATA || hiFallback == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.ENGLISH)
            }
        }
        engine.setSpeechRate(_state.value.playbackSpeed)
        engine.speak(track.spokenText, TextToSpeech.QUEUE_FLUSH, null, track.passageUrn)
    }

    private fun handleTrackCompleted() {
        when (_state.value.repeatMode) {
            AudioRepeatMode.REPEAT_VERSE -> startCurrentTrack()
            AudioRepeatMode.CHAPTER_CONTINUOUS -> {
                if (playlistIndex + 1 < playlist.size) {
                    playlistIndex += 1
                    startCurrentTrack()
                } else {
                    _state.update { it.copy(isPlaying = false) }
                }
            }
            AudioRepeatMode.OFF -> _state.update { it.copy(isPlaying = false) }
        }
    }

    fun stop() {
        stopActiveEnginesOnly()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _state.update { it.copy(isPlaying = false, sleepTimerRemainingSec = null) }
    }

    private fun stopActiveEnginesOnly() {
        runCatching { mediaController?.pause() }
        runCatching { tts?.stop() }
    }

    fun nextTrack() {
        if (playlistIndex + 1 < playlist.size) {
            playlistIndex += 1
            startCurrentTrack()
        }
    }

    fun previousTrack() {
        if (playlistIndex - 1 >= 0) {
            playlistIndex -= 1
            startCurrentTrack()
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = clampPlaybackSpeed(speed)
        _state.update { it.copy(playbackSpeed = clamped) }
        runCatching { mediaController?.setPlaybackSpeed(clamped) }
        runCatching { tts?.setSpeechRate(clamped) }
    }

    fun cycleRepeatMode() {
        val modes = AudioRepeatMode.entries
        val next = modes[(_state.value.repeatMode.ordinal + 1) % modes.size]
        _state.update { it.copy(repeatMode = next) }
        runCatching {
            mediaController?.repeatMode = if (next == AudioRepeatMode.REPEAT_VERSE) {
                Player.REPEAT_MODE_ONE
            } else {
                Player.REPEAT_MODE_OFF
            }
        }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = null) }
            return
        }
        val totalSeconds = minutes * 60
        _state.update { it.copy(sleepTimerRemainingSec = totalSeconds) }
        sleepTimerJob = scope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1_000L)
                remaining -= 1
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            stop()
            _state.update { it.copy(statusNote = "Sleep timer paused playback.", sleepTimerRemainingSec = null) }
        }
    }

    companion object {
        fun clampPlaybackSpeed(raw: Float): Float = raw.coerceIn(0.5f, 2.0f)
    }
}
