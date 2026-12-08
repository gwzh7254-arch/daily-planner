package com.daily.planner.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.daily.planner.model.WhiteNoiseType
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural white-noise synthesizer (inspired by 番茄ToDo ambient soundscapes).
 * Generates soft filtered noise without bundling heavy MP3 binaries.
 */
class AmbientSoundEngine {
    @Volatile
    private var isPlaying = false
    private var workerThread: Thread? = null

    fun play(type: WhiteNoiseType) {
        stop()
        if (type == WhiteNoiseType.NONE) return

        isPlaying = true
        workerThread = Thread {
            val sampleRate = 22050
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuffer <= 0) return@Thread

            var audioTrack: AudioTrack? = null
            try {
                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(minBuffer * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack.play()
                val buffer = ShortArray(minBuffer)
                var lastOut = 0.0
                var phase = 0.0

                while (isPlaying) {
                    for (i in buffer.indices) {
                        val white = Random.nextDouble(-1.0, 1.0)
                        val sample = when (type) {
                            WhiteNoiseType.RAIN -> {
                                // Smooth pink-like rain texture
                                lastOut = 0.92 * lastOut + 0.08 * white
                                lastOut * 0.35
                            }
                            WhiteNoiseType.COTTAGE_FIRE -> {
                                // Deep warm rumble + occasional crackle
                                lastOut = 0.97 * lastOut + 0.03 * white
                                val crackle = if (Random.nextInt(1500) == 0) white * 0.45 else 0.0
                                (lastOut * 0.55 + crackle).coerceIn(-0.8, 0.8)
                            }
                            WhiteNoiseType.COSMOS -> {
                                // Deep harmonic drone
                                phase += 2.0 * Math.PI * 110.0 / sampleRate
                                lastOut = 0.98 * lastOut + 0.02 * white
                                (sin(phase) * 0.08 + lastOut * 0.25)
                            }
                            WhiteNoiseType.LIBRARY -> {
                                // Ultra-subtle room tone
                                lastOut = 0.95 * lastOut + 0.05 * white
                                lastOut * 0.18
                            }
                            WhiteNoiseType.NONE -> 0.0
                        }
                        buffer[i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    audioTrack.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Fail silently on restricted emulators/devices
            } finally {
                try {
                    audioTrack?.stop()
                    audioTrack?.release()
                } catch (_: Throwable) {
                }
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun stop() {
        isPlaying = false
        workerThread?.interrupt()
        workerThread = null
    }
}
