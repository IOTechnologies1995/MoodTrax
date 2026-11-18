package com.example.audio

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.sqrt

data class AudioSpectrumSnapshot(
    val energy: Float = 0f,
    val bands: List<Float> = List(BAND_COUNT) { 0f }
) {
    companion object {
        const val BAND_COUNT = 16
    }
}

@OptIn(UnstableApi::class)
class AudioSpectrumProcessor : TeeAudioProcessor.AudioBufferSink {

    private val _spectrum = MutableStateFlow(AudioSpectrumSnapshot())
    val spectrum: StateFlow<AudioSpectrumSnapshot> = _spectrum.asStateFlow()

    @Volatile
    private var encoding: Int = C.ENCODING_PCM_16BIT

    @Volatile
    private var channelCount: Int = 2

    private val smoothedBands = FloatArray(AudioSpectrumSnapshot.BAND_COUNT)
    private var smoothedEnergy = 0f

    override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        this.channelCount = channelCount.coerceAtLeast(1)
        this.encoding = encoding
    }

    override fun handleBuffer(buffer: ByteBuffer) {
        if (!buffer.hasRemaining()) return

        val readOnly = buffer.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN)
        val bandCount = AudioSpectrumSnapshot.BAND_COUNT
        val bandAccumulators = FloatArray(bandCount)
        val bandCounts = IntArray(bandCount)

        var sumSquares = 0.0
        var totalSamples = 0

        when (encoding) {
            C.ENCODING_PCM_16BIT -> {
                val sampleStep = (channelCount * 2).coerceAtLeast(2)
                val availableSamples = readOnly.remaining() / sampleStep
                if (availableSamples <= 0) return

                var sampleIndex = 0
                while (readOnly.remaining() >= sampleStep) {
                    val sample = readOnly.short.toFloat() / 32768f
                    // Skip extra channels in frame
                    val skipBytes = sampleStep - 2
                    if (skipBytes > 0 && readOnly.remaining() >= skipBytes) {
                        readOnly.position(readOnly.position() + skipBytes)
                    }
                    val absVal = abs(sample)
                    sumSquares += (sample * sample)
                    totalSamples++

                    val bandIdx = ((sampleIndex.toFloat() / availableSamples) * bandCount)
                        .toInt()
                        .coerceIn(0, bandCount - 1)
                    bandAccumulators[bandIdx] += absVal
                    bandCounts[bandIdx]++
                    sampleIndex++
                }
            }
            C.ENCODING_PCM_FLOAT -> {
                val sampleStep = (channelCount * 4).coerceAtLeast(4)
                val availableSamples = readOnly.remaining() / sampleStep
                if (availableSamples <= 0) return

                var sampleIndex = 0
                while (readOnly.remaining() >= sampleStep) {
                    val sample = readOnly.float.coerceIn(-1f, 1f)
                    val skipBytes = sampleStep - 4
                    if (skipBytes > 0 && readOnly.remaining() >= skipBytes) {
                        readOnly.position(readOnly.position() + skipBytes)
                    }
                    val absVal = abs(sample)
                    sumSquares += (sample * sample)
                    totalSamples++

                    val bandIdx = ((sampleIndex.toFloat() / availableSamples) * bandCount)
                        .toInt()
                        .coerceIn(0, bandCount - 1)
                    bandAccumulators[bandIdx] += absVal
                    bandCounts[bandIdx]++
                    sampleIndex++
                }
            }
            else -> return
        }

        if (totalSamples == 0) return

        val rawRms = sqrt(sumSquares / totalSamples).toFloat()
        val boostedEnergy = (rawRms * 3.1f).coerceIn(0f, 1f)
        smoothedEnergy = if (boostedEnergy > smoothedEnergy) {
            smoothedEnergy * 0.45f + boostedEnergy * 0.55f
        } else {
            smoothedEnergy * 0.78f + boostedEnergy * 0.22f
        }

        // Compute rhythmic micro-bands across the PCM window with attack/decay smoothing
        for (i in 0 until bandCount) {
            val count = bandCounts[i]
            val avg = if (count > 0) (bandAccumulators[i] / count) * 3.4f else 0f
            val clamped = avg.coerceIn(0f, 1f)
            smoothedBands[i] = if (clamped > smoothedBands[i]) {
                smoothedBands[i] * 0.4f + clamped * 0.6f
            } else {
                smoothedBands[i] * 0.76f + clamped * 0.24f
            }
        }

        _spectrum.value = AudioSpectrumSnapshot(
            energy = smoothedEnergy,
            bands = smoothedBands.toList()
        )
    }

    fun reset() {
        smoothedEnergy = 0f
        smoothedBands.fill(0f)
        _spectrum.value = AudioSpectrumSnapshot()
    }
}
