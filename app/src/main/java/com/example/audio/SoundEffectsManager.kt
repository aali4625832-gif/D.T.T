package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectsManager {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  @Volatile
  var enabled: Boolean = true

  fun playChipPlace() {
    if (!enabled) return
    playToneBurst(freqHz = 1650.0, durationMs = 45, volume = 0.25)
  }

  fun playCardFlip() {
    if (!enabled) return
    playToneBurst(freqHz = 520.0, durationMs = 65, volume = 0.20)
  }

  fun playWinChime() {
    if (!enabled) return
    scope.launch {
      playToneSync(523.25, 85, 0.28)
      playToneSync(659.25, 85, 0.28)
      playToneSync(783.99, 140, 0.32)
    }
  }

  fun playTieChime() {
    if (!enabled) return
    scope.launch {
      playToneSync(587.33, 95, 0.26)
      playToneSync(880.00, 150, 0.28)
    }
  }

  private fun playToneBurst(freqHz: Double, durationMs: Int, volume: Double) {
    scope.launch {
      playToneSync(freqHz, durationMs, volume)
    }
  }

  private fun playToneSync(freqHz: Double, durationMs: Int, volume: Double) {
    var track: AudioTrack? = null
    try {
      val sampleRate = 22050
      val count = (sampleRate * durationMs) / 1000
      if (count <= 0) return
      val samples = ShortArray(count)
      for (i in 0 until count) {
        val t = i.toDouble() / sampleRate
        val decay = exp(-6.0 * i.toDouble() / count)
        val wave = sin(2.0 * PI * freqHz * t) * decay * volume
        samples[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
      }

      val bufferBytes = samples.size * 2
      track = AudioTrack.Builder()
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
        .setBufferSizeInBytes(bufferBytes)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(samples, 0, samples.size)
      track.play()
      Thread.sleep(durationMs.toLong() + 15L)
    } catch (_: Throwable) {
      // Safe no-op on environments without audio hardware
    } finally {
      try {
        track?.stop()
        track?.release()
      } catch (_: Throwable) {
      }
    }
  }
}
