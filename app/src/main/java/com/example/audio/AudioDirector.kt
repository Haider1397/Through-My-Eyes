package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.AudioSettings
import com.example.model.ChapterId
import kotlinx.coroutines.*
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural audio synthesizer implementing one cohesive melodic motif across
 * School (warm music box & gentle plucks), Waiting (sparse slower notes & soft rain),
 * and Reunion/Finale (fuller warm chords), plus tactile SFX without external copyrighted audio.
 */
class AudioDirector {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    private var settings: AudioSettings = AudioSettings()

    @Volatile
    private var activeChapter: ChapterId = ChapterId.PROLOGUE

    @Volatile
    private var isPaused: Boolean = false

    fun updateSettings(newSettings: AudioSettings) {
        settings = newSettings
    }

    fun setChapter(chapter: ChapterId) {
        activeChapter = chapter
    }

    fun setPaused(paused: Boolean) {
        isPaused = paused
    }

    fun startMusicLoop() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            // C major / A minor warm pentatonic motif shared across all three chapters
            val schoolMotif = doubleArrayOf(523.25, 659.25, 783.99, 659.25, 587.33, 659.25, 523.25, 392.00)
            val waitingMotif = doubleArrayOf(440.00, 0.0, 523.25, 0.0, 392.00, 0.0, 329.63, 0.0)
            val reunionMotif = doubleArrayOf(523.25, 659.25, 783.99, 880.00, 783.99, 659.25, 587.33, 659.25)

            var step = 0
            while (isActive) {
                val cfg = settings
                if (!isPaused && !cfg.muted && cfg.masterVolume > 0.01f && cfg.musicVolume > 0.01f) {
                    val chapter = activeChapter
                    val freq = when (chapter) {
                        ChapterId.PROLOGUE -> if (step % 2 == 0) schoolMotif[step % schoolMotif.size] else 0.0
                        ChapterId.SCHOOL -> schoolMotif[step % schoolMotif.size]
                        ChapterId.WAITING -> waitingMotif[step % waitingMotif.size]
                        ChapterId.REUNION, ChapterId.FINALE -> reunionMotif[step % reunionMotif.size]
                    }
                    val vol = (cfg.masterVolume * cfg.musicVolume * 0.12f).coerceIn(0f, 0.25f)
                    if (freq > 0.0) {
                        val harmonic = chapter == ChapterId.REUNION || chapter == ChapterId.FINALE
                        playBellTone(freq = freq, durationMs = if (chapter == ChapterId.WAITING) 650 else 360, volume = vol, addHarmony = harmonic)
                    } else if (chapter == ChapterId.WAITING && cfg.ambienceVolume > 0.05f) {
                        playSoftRainPuff(cfg.masterVolume * cfg.ambienceVolume * 0.04f)
                    }
                    step++
                    val beatDelay = when (chapter) {
                        ChapterId.PROLOGUE -> 780L
                        ChapterId.SCHOOL -> 560L
                        ChapterId.WAITING -> 920L
                        ChapterId.REUNION, ChapterId.FINALE -> 520L
                    }
                    delay(beatDelay)
                } else {
                    delay(250L)
                }
            }
        }
    }

    fun playSoftPop() = playSfxTone(freq = 320.0, durationMs = 90, sweepTo = 540.0, gain = 0.20f)

    fun playFootstep() = playSfxTone(freq = 140.0, durationMs = 55, sweepTo = 90.0, gain = 0.09f)

    fun playFingerHeartMotif() {
        scope.launch {
            val cfg = settings
            if (cfg.muted) return@launch
            val vol = (cfg.masterVolume * cfg.sfxVolume * 0.22f).coerceIn(0f, 0.35f)
            playBellTone(523.25, 220, vol, addHarmony = true)
            delay(170)
            playBellTone(783.99, 440, vol, addHarmony = true)
        }
    }

    fun playShutterClick() = playSfxTone(freq = 880.0, durationMs = 65, sweepTo = 260.0, gain = 0.22f)

    fun playBloomSwell() {
        scope.launch {
            val cfg = settings
            if (cfg.muted) return@launch
            val vol = (cfg.masterVolume * cfg.sfxVolume * 0.18f).coerceIn(0f, 0.3f)
            for (f in listOf(392.0, 523.25, 659.25, 783.99)) {
                playBellTone(f, 340, vol, addHarmony = true)
                delay(120)
            }
        }
    }

    private fun playSfxTone(freq: Double, durationMs: Int, sweepTo: Double, gain: Float) {
        val cfg = settings
        if (cfg.muted) return
        val vol = (cfg.masterVolume * cfg.sfxVolume * gain).coerceIn(0f, 0.4f)
        if (vol <= 0.005f) return
        scope.launch {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val currentFreq = freq + (sweepTo - freq) * t
                phase += 2.0 * PI * currentFreq / sampleRate
                val env = exp(-t * 5.0)
                buffer[i] = (sin(phase) * env * Short.MAX_VALUE * vol).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writeAudioBuffer(buffer, sampleRate)
        }
    }

    private fun playBellTone(freq: Double, durationMs: Int, volume: Float, addHarmony: Boolean) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val attack = (progress / 0.04).coerceAtMost(1.0)
            val decay = exp(-progress * 3.6)
            var sample = sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)
            if (addHarmony) {
                sample += 0.35 * sin(2.0 * PI * (freq * 1.25) * t)
            }
            buffer[i] = (sample * attack * decay * Short.MAX_VALUE * volume).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeAudioBuffer(buffer, sampleRate)
    }

    private fun playSoftRainPuff(volume: Float) {
        val sampleRate = 22050
        val count = sampleRate / 4
        val buffer = ShortArray(count)
        var lp = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val env = sin(progress * PI)
            val white = Random.nextDouble(-1.0, 1.0)
            lp = lp * 0.85 + white * 0.15
            buffer[i] = (lp * env * Short.MAX_VALUE * volume).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeAudioBuffer(buffer, sampleRate)
    }

    private fun writeAudioBuffer(buffer: ShortArray, sampleRate: Int) {
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((buffer.size * 1000L) / sampleRate + 30L)
            track.stop()
            track.release()
        }
    }

    fun release() {
        musicJob?.cancel()
        scope.cancel()
    }
}
