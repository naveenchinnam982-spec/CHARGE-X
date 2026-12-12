package project.charging.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import project.charging.data.ChargeXSettings
import kotlin.math.sin

enum class SoundEventType {
    CONNECT,
    ACTIVATION,
    DISCONNECT,
    COMPLETE,
    AMBIENCE,
    THEME_SELECT
}

object SoundManager {

    private var ambiencePlayer: MediaPlayer? = null

    fun playConnectSound(context: Context, settings: ChargeXSettings) {
        if (!settings.soundsEnabled || settings.isMuted) return
        if (settings.soundConnectUri.isNotEmpty()) {
            playCustomUri(context, settings.soundConnectUri, settings.masterVolume)
        } else {
            playToneSweep(800f, 1800f, 350, settings.masterVolume)
        }
    }

    fun playActivationSound(context: Context, settings: ChargeXSettings) {
        if (!settings.soundsEnabled || settings.isMuted) return
        if (settings.soundActivationUri.isNotEmpty()) {
            playCustomUri(context, settings.soundActivationUri, settings.masterVolume)
        } else {
            playToneSweep(400f, 2400f, 500, settings.masterVolume)
        }
    }

    fun playDisconnectSound(context: Context, settings: ChargeXSettings) {
        if (!settings.soundsEnabled || settings.isMuted) return
        if (settings.soundDisconnectUri.isNotEmpty()) {
            playCustomUri(context, settings.soundDisconnectUri, settings.masterVolume)
        } else {
            playToneSweep(1600f, 400f, 300, settings.masterVolume)
        }
    }

    fun playCompleteSound(context: Context, settings: ChargeXSettings) {
        if (!settings.soundsEnabled || settings.isMuted) return
        if (settings.soundCompleteUri.isNotEmpty()) {
            playCustomUri(context, settings.soundCompleteUri, settings.masterVolume)
        } else {
            playFanfareChime(settings.masterVolume)
        }
    }

    fun playThemeSelectSound(context: Context, settings: ChargeXSettings) {
        if (!settings.soundsEnabled || settings.isMuted) return
        playToneSweep(1200f, 1600f, 150, settings.masterVolume)
    }

    fun playPreview(context: Context, eventType: SoundEventType, customUri: String, volume: Float, isMuted: Boolean) {
        if (isMuted) return
        if (customUri.isNotEmpty()) {
            playCustomUri(context, customUri, volume)
            return
        }

        when (eventType) {
            SoundEventType.CONNECT -> playToneSweep(800f, 1800f, 350, volume)
            SoundEventType.ACTIVATION -> playToneSweep(400f, 2400f, 500, volume)
            SoundEventType.DISCONNECT -> playToneSweep(1600f, 400f, 300, volume)
            SoundEventType.COMPLETE -> playFanfareChime(volume)
            SoundEventType.AMBIENCE -> playToneSweep(150f, 220f, 1000, volume)
            SoundEventType.THEME_SELECT -> playToneSweep(1200f, 1600f, 150, volume)
        }
    }

    fun startAmbienceLoop(context: Context, settings: ChargeXSettings) {
        if (!settings.soundsEnabled || !settings.ambienceEnabled || settings.isMuted) return
        stopAmbienceLoop()
        // Synthesize low power pulse loop
        CoroutineScope(Dispatchers.IO).launch {
            try {
                playToneSweep(120f, 140f, 800, settings.masterVolume * 0.4f)
            } catch (_: Exception) {}
        }
    }

    fun stopAmbienceLoop() {
        try {
            ambiencePlayer?.stop()
            ambiencePlayer?.release()
            ambiencePlayer = null
        } catch (_: Exception) {}
    }

    private fun playCustomUri(context: Context, uriString: String, volume: Float) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val uri = Uri.parse(uriString)
                val mediaPlayer = MediaPlayer().apply {
                    setDataSource(context, uri)
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .build()
                    )
                    setVolume(volume, volume)
                    prepare()
                    start()
                }
                mediaPlayer.setOnCompletionListener { mp ->
                    mp.release()
                }
            } catch (e: Exception) {
                // Fallback tone sweep if uri unreadable
                playToneSweep(800f, 1400f, 300, volume)
            }
        }
    }

    private fun playToneSweep(startFreq: Float, endFreq: Float, durationMs: Int, volume: Float) {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val sampleRate = 44100
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val samples = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val progress = i.toFloat() / numSamples
                    val currentFreq = startFreq + (endFreq - startFreq) * progress
                    val angle = 2.0 * Math.PI * i * currentFreq / sampleRate
                    val envelope = sin(Math.PI * progress).toFloat() // smooth envelope
                    val sampleValue = (sin(angle) * Short.MAX_VALUE * volume * envelope).toInt()
                    samples[i] = sampleValue.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()

                // Release track after playback completes
                Thread.sleep(durationMs.toLong() + 50)
                track.stop()
                track.release()
            } catch (_: Exception) {}
        }
    }

    private fun playFanfareChime(volume: Float) {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val freqs = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f) // C5, E5, G5, C6
                val durationPerNote = 220
                for (freq in freqs) {
                    playToneSweep(freq, freq * 1.05f, durationPerNote, volume)
                    Thread.sleep((durationPerNote - 50).toLong())
                }
            } catch (_: Exception) {}
        }
    }
}