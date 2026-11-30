package com.example.util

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
import kotlin.random.Random

/**
 * Synthesizes a subtle, natural paper-turn rustle sound in memory using PCM AudioTrack
 * so no external audio assets can fail or introduce playback latency.
 */
class PageFlipSoundPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050
    private val pcmSamples: ShortArray by lazy { generatePaperFlipPcm() }

    fun playFlipSound() {
        scope.launch {
            try {
                val samples = pcmSamples
                val bufferBytes = samples.size * 2
                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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

                audioTrack.write(samples, 0, samples.size)
                audioTrack.setVolume(0.45f)
                audioTrack.play()

                kotlinx.coroutines.delay(280L)
                audioTrack.stop()
                audioTrack.release()
            } catch (_: Throwable) {
                // Ignore audio hardware issues on constrained environments
            }
        }
    }

    private fun generatePaperFlipPcm(): ShortArray {
        val durationSec = 0.23
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        val rng = Random(42)

        var prevLp = 0.0
        var prevHp = 0.0
        var prevIn = 0.0

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = t / durationSec

            // Two-stage paper envelope: crisp initial leaf lift + soft glide & settle
            val liftEnvelope = exp(-((progress - 0.14) * (progress - 0.14)) / 0.008) * 0.55
            val sweepEnvelope = exp(-((progress - 0.52) * (progress - 0.52)) / 0.045) * 0.90
            val settleEnvelope = exp(-((progress - 0.85) * (progress - 0.85)) / 0.006) * 0.30
            val envelope = (liftEnvelope + sweepEnvelope + settleEnvelope).coerceIn(0.0, 1.0)

            val white = rng.nextDouble(-1.0, 1.0)
            // Band-pass shape resembling crisp parchment friction
            prevLp = prevLp + 0.32 * (white - prevLp)
            val hp = 0.84 * (prevHp + prevLp - prevIn)
            prevHp = hp
            prevIn = prevLp

            // Slight soft low paper thud near settle
            val thud = sin(2.0 * PI * 145.0 * t) * settleEnvelope * 0.25
            val sample = ((hp * envelope * 0.85) + thud).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE * 0.65).toInt().toShort()
        }
        return out
    }
}
