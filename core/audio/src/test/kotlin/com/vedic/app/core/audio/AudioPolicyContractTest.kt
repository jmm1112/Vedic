package com.vedic.app.core.audio

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.AudioSourceClassification
import org.junit.Test

class AudioPolicyContractTest {

    @Test
    fun textOnlyTrackTransparentlyLabelsSyntheticTts() {
        val track = VedicAudioTrack(
            passageUrn = "vedic:bg:2.47",
            title = "Bhagavad Gita 2.47",
            subtitle = "Sankhya Yoga",
            spokenText = "कर्मण्येवाधिकारस्ते",
            audioUri = null,
        )
        assertThat(track.sourceClassification).isEqualTo(AudioSourceClassification.SYNTHETIC_TTS)
    }

    @Test
    fun authenticChantUriLabelsAuthenticChantAndSpeedClampsSafely() {
        val track = VedicAudioTrack(
            passageUrn = "vedic:bg:2.47",
            title = "Bhagavad Gita 2.47",
            subtitle = "Sankhya Yoga",
            spokenText = "कर्मण्येवाधिकारस्ते",
            audioUri = "https://archive.org/download/gita/bg_2_47.mp3",
        )
        assertThat(track.sourceClassification).isEqualTo(AudioSourceClassification.AUTHENTIC_CHANT)
        assertThat(VedicAudioController.clampPlaybackSpeed(0.2f)).isEqualTo(0.5f)
        assertThat(VedicAudioController.clampPlaybackSpeed(3.0f)).isEqualTo(2.0f)
    }
}
