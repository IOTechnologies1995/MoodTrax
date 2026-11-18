package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.MistCyan
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftViolet
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AmbientHeaderWave(
    moodFrequency: Float,
    isPlaying: Boolean,
    audioEnergy: Float,
    modifier: Modifier = Modifier
) {
    var phase by remember { mutableFloatStateOf(0f) }
    val targetAmp = if (isPlaying) 0.45f + (audioEnergy * 0.55f) else 0.28f
    val smoothAmp by animateFloatAsState(
        targetValue = targetAmp,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.75f),
        label = "headerWaveAmp"
    )
    val smoothFreq by animateFloatAsState(
        targetValue = moodFrequency,
        animationSpec = spring(stiffness = 140f, dampingRatio = 0.85f),
        label = "headerWaveFreq"
    )

    LaunchedEffect(Unit) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            val speed = if (isPlaying) 2.2f + audioEnergy * 2.5f else 1.0f
            phase = (phase + dt * speed) % (2f * PI.toFloat() * 10f)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val centerY = h * 0.6f
        val maxAmp = h * 0.28f * smoothAmp

        val purplePath = Path()
        val cyanPath = Path()
        val steps = 72

        for (i in 0..steps) {
            val fraction = i / steps.toFloat()
            val x = fraction * w
            val envelope = sin(fraction * PI).toFloat()
            val y1 = centerY + sin(fraction * smoothFreq * 2f * PI + phase).toFloat() * maxAmp * envelope
            val y2 = centerY + sin(fraction * (smoothFreq * 1.35f) * 2f * PI - phase * 1.2f + 1.1f).toFloat() * (maxAmp * 0.75f) * envelope
            if (i == 0) {
                purplePath.moveTo(x, y1)
                cyanPath.moveTo(x, y2)
            } else {
                purplePath.lineTo(x, y1)
                cyanPath.lineTo(x, y2)
            }
        }

        drawPath(
            path = purplePath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, LuminousPurple.copy(alpha = 0.55f), SoftViolet.copy(alpha = 0.45f), Color.Transparent)
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        drawPath(
            path = cyanPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, ElectricCyan.copy(alpha = 0.6f), PureWhite.copy(alpha = 0.35f), Color.Transparent)
            ),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun RhythmWaveVisualizer(
    isPlaying: Boolean,
    audioEnergy: Float,
    frequencyBands: List<Float>,
    moodFrequency: Float,
    modifier: Modifier = Modifier
) {
    var phase by remember { mutableFloatStateOf(0f) }

    val animatedEnergy by animateFloatAsState(
        targetValue = if (isPlaying) audioEnergy.coerceIn(0f, 1f) else 0.08f,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.7f),
        label = "rhythmEnergy"
    )

    val animatedBands = frequencyBands.mapIndexed { idx, band ->
        val target = if (isPlaying) band else 0.08f + 0.05f * sin(idx * 0.7f)
        val state by animateFloatAsState(
            targetValue = target.coerceIn(0f, 1f),
            animationSpec = spring(stiffness = 420f, dampingRatio = 0.68f),
            label = "band_$idx"
        )
        state
    }

    LaunchedEffect(isPlaying, animatedEnergy) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            val speed = if (isPlaying) 2.4f + animatedEnergy * 4.8f else 0.85f
            phase = (phase + dt * speed) % (2f * PI.toFloat() * 20f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerY = h / 2f
        val centerX = w / 2f

        // 1. Subtle breathing ambient glow behind waves
        val glowRadius = (minOf(w, h) * 0.56f) * (0.85f + animatedEnergy * 0.35f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LuminousPurple.copy(alpha = 0.22f + animatedEnergy * 0.16f),
                    ElectricCyan.copy(alpha = 0.10f + animatedEnergy * 0.12f),
                    ObsidianBlack.copy(alpha = 0f)
                ),
                center = Offset(centerX, centerY),
                radius = glowRadius
            ),
            radius = glowRadius,
            center = Offset(centerX, centerY)
        )

        // 2. Mirrored spectrum wave bars along horizontal horizon
        val bandCount = animatedBands.size.coerceAtLeast(1)
        val totalSpan = w * 0.88f
        val startX = (w - totalSpan) / 2f
        val barSpacing = totalSpan / bandCount
        val barWidth = (barSpacing * 0.36f).coerceIn(2.dp.toPx(), 5.dp.toPx())
        val maxBarHeight = h * 0.36f

        for (i in 0 until bandCount) {
            val bandValue = animatedBands[i]
            val edgeFade = sin(((i + 0.5f) / bandCount) * PI).toFloat()
            val barHalfH = (maxBarHeight * (0.08f + bandValue * 0.92f) * edgeFade).coerceAtLeast(3.dp.toPx())
            val x = startX + (i + 0.5f) * barSpacing - barWidth / 2f
            val color = if (i % 2 == 0) {
                ElectricCyan.copy(alpha = 0.22f + bandValue * 0.42f)
            } else {
                LuminousPurple.copy(alpha = 0.22f + bandValue * 0.42f)
            }

            drawRoundRect(
                color = color,
                topLeft = Offset(x, centerY - barHalfH),
                size = Size(barWidth, barHalfH * 2f),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }

        // 3. Multi-layered harmonic rhythm waves modulated by real-time PCM bands
        val layers = listOf(
            WaveLayerSpec(
                freqMultiplier = 1.0f,
                phaseMultiplier = 1.0f,
                ampScale = 0.42f,
                strokeDp = 2.6f,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, LuminousPurple, ElectricCyan, Color.Transparent)
                )
            ),
            WaveLayerSpec(
                freqMultiplier = 1.45f,
                phaseMultiplier = -1.35f,
                ampScale = 0.34f,
                strokeDp = 2.0f,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, ElectricCyan, SoftViolet, Color.Transparent)
                )
            ),
            WaveLayerSpec(
                freqMultiplier = 2.1f,
                phaseMultiplier = 1.75f,
                ampScale = 0.24f,
                strokeDp = 1.4f,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, SoftViolet.copy(alpha = 0.75f), MistCyan.copy(alpha = 0.75f), Color.Transparent)
                )
            ),
            WaveLayerSpec(
                freqMultiplier = 0.7f,
                phaseMultiplier = 0.65f,
                ampScale = 0.18f,
                strokeDp = 1.2f,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, PureWhite.copy(alpha = 0.75f), ElectricCyan.copy(alpha = 0.75f), Color.Transparent)
                )
            )
        )

        val steps = 96
        layers.forEachIndexed { layerIdx, layer ->
            val path = Path()
            for (step in 0..steps) {
                val fraction = step / steps.toFloat()
                val x = fraction * w
                val envelope = sin(fraction * PI).toFloat()

                // Sample local PCM band energy for spatial wave deformation
                val bandFloatIdx = fraction * (bandCount - 1)
                val lowIdx = bandFloatIdx.toInt().coerceIn(0, bandCount - 1)
                val highIdx = (lowIdx + 1).coerceIn(0, bandCount - 1)
                val frac = bandFloatIdx - lowIdx
                val localBand = animatedBands[lowIdx] * (1f - frac) + animatedBands[highIdx] * frac

                val dynamicAmp = h * layer.ampScale * (0.20f + animatedEnergy * 0.55f + localBand * 0.55f) * envelope
                val harmonic = sin(
                    fraction * moodFrequency * layer.freqMultiplier * 2f * PI +
                        phase * layer.phaseMultiplier +
                        layerIdx * 0.9f
                ).toFloat()
                val overtone = sin(
                    fraction * (moodFrequency * 2.4f) * PI - phase * 1.8f
                ).toFloat() * 0.25f

                val y = centerY + (harmonic + overtone) * dynamicAmp
                if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            drawPath(
                path = path,
                brush = layer.brush,
                style = Stroke(width = layer.strokeDp.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

private data class WaveLayerSpec(
    val freqMultiplier: Float,
    val phaseMultiplier: Float,
    val ampScale: Float,
    val strokeDp: Float,
    val brush: Brush
)

@Composable
fun MiniWaveBars(
    isPlaying: Boolean,
    audioEnergy: Float,
    frequencyBands: List<Float>,
    modifier: Modifier = Modifier
) {
    val barIndices = remember { listOf(2, 6, 10, 13) }
    Row(
        modifier = modifier
            .width(22.dp)
            .height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        barIndices.forEachIndexed { idx, bandIdx ->
            val raw = if (isPlaying) {
                frequencyBands.getOrElse(bandIdx) { audioEnergy }.coerceIn(0.18f, 1f)
            } else {
                0.22f
            }
            val heightFrac by animateFloatAsState(
                targetValue = raw,
                animationSpec = spring(stiffness = 460f, dampingRatio = 0.65f),
                label = "miniBar_$idx"
            )
            val barColor = if (idx % 2 == 0) ElectricCyan else LuminousPurple
            Canvas(modifier = Modifier.weight(1f).fillMaxSize()) {
                val barH = size.height * heightFrac
                val top = (size.height - barH) / 2f
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(0f, top),
                    size = Size(size.width, barH),
                    cornerRadius = CornerRadius(size.width / 2f, size.width / 2f)
                )
            }
        }
    }
}
