package com.example.crossword.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SoundEffectsPlayer {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  @Volatile var enabled: Boolean = true

  fun playKeyTap() {
    if (!enabled) return
    playTone(freqHz = 620.0, durationMs = 28, volume = 0.16)
  }

  fun playBackspace() {
    if (!enabled) return
    playTone(freqHz = 410.0, durationMs = 26, volume = 0.14)
  }

  fun playWordSolved() {
    if (!enabled) return
    scope.launch {
      playToneSync(freqHz = 523.25, durationMs = 70, volume = 0.18)
      playToneSync(freqHz = 659.25, durationMs = 110, volume = 0.2)
    }
  }

  fun playHint() {
    if (!enabled) return
    playTone(freqHz = 784.0, durationMs = 95, volume = 0.18)
  }

  fun playError() {
    if (!enabled) return
    playTone(freqHz = 230.0, durationMs = 110, volume = 0.2)
  }

  fun playStageComplete() {
    if (!enabled) return
    scope.launch {
      playToneSync(freqHz = 523.25, durationMs = 85, volume = 0.22)
      playToneSync(freqHz = 659.25, durationMs = 85, volume = 0.22)
      playToneSync(freqHz = 783.99, durationMs = 95, volume = 0.22)
      playToneSync(freqHz = 1046.50, durationMs = 210, volume = 0.24)
    }
  }

  private fun playTone(freqHz: Double, durationMs: Int, volume: Double) {
    scope.launch { playToneSync(freqHz, durationMs, volume) }
  }

  private fun playToneSync(freqHz: Double, durationMs: Int, volume: Double) {
    val sampleRate = 22050
    val numSamples = (sampleRate * durationMs) / 1000
    if (numSamples <= 0) return

    val buffer = ShortArray(numSamples)
    for (i in 0 until numSamples) {
      val t = i.toDouble() / sampleRate
      val envelope = exp(-5.0 * i / numSamples)
      val sample = sin(2.0 * PI * freqHz * t) * envelope * volume
      buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }

    var track: AudioTrack? = null
    try {
      track =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setTransferMode(AudioTrack.MODE_STATIC)
          .setBufferSizeInBytes(buffer.size * 2)
          .build()

      track.write(buffer, 0, buffer.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 15L)
    } catch (_: Throwable) {
      // Ignore audio errors on headless/muted environments
    } finally {
      try {
        track?.release()
      } catch (_: Throwable) {
      }
    }
  }
}
