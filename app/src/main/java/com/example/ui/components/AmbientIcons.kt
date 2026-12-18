package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SoundId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Stylish bespoke geometric dual-tone vector icons drawn via Compose Canvas.
 * When active & playing, each icon performs a calm, organic ambient animation.
 */
@Composable
fun AmbientSoundIcon(
    soundId: SoundId,
    accent: Color,
    isActive: Boolean,
    isPlaying: Boolean,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val phase = if (isActive && isPlaying) {
        val transition = rememberInfiniteTransition(label = "icon_${soundId.key}")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase_${soundId.key}"
        )
        animated
    } else {
        0f
    }

    val primary = if (isActive) accent else accent.copy(alpha = 0.78f)
    val secondary = if (isActive) Color.White.copy(alpha = 0.90f) else Color(0xFFB5C4CF).copy(alpha = 0.65f)

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        val w = this.size.width
        val h = this.size.height
        val s = minOf(w, h)
        val stroke = (s * 0.055f).coerceAtLeast(1.8f)

        // Subtle luminous halo when active
        if (isActive) {
            val pulse = 0.20f + 0.08f * sin(phase * 2f * PI).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = pulse), Color.Transparent),
                    center = center,
                    radius = s * 0.60f
                ),
                radius = s * 0.60f,
                center = center
            )
        }

        when (soundId) {
            SoundId.SOFT_RAIN -> drawSoftRain(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.THUNDERSTORM -> drawThunderstorm(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.RIVER -> drawRiver(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.OCEAN -> drawOcean(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.FOREST -> drawForest(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.DESERT -> drawDesert(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.CAMPFIRE -> drawCampfire(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.AUTUMN_WIND -> drawAutumnWind(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.WHITE_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, isActive && isPlaying, smooth = 0)
            SoundId.BROWN_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, isActive && isPlaying, smooth = 2)
            SoundId.PINK_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, isActive && isPlaying, smooth = 1)
            SoundId.AMBIENT_PAD -> drawAmbientPad(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.SINGING_BOWL -> drawSingingBowl(s, stroke, primary, secondary, phase, isActive && isPlaying)
            SoundId.NIGHT_CHIMES -> drawNightChimes(s, stroke, primary, secondary, phase, isActive && isPlaying)
        }
    }
}

private fun DrawScope.drawSoftRain(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    // Sleek minimalist cloud dome
    val cloud = Path().apply {
        moveTo(s * 0.24f, s * 0.48f)
        cubicTo(s * 0.14f, s * 0.48f, s * 0.14f, s * 0.30f, s * 0.28f, s * 0.28f)
        cubicTo(s * 0.32f, s * 0.14f, s * 0.56f, s * 0.12f, s * 0.62f, s * 0.26f)
        cubicTo(s * 0.80f, s * 0.24f, s * 0.84f, s * 0.48f, s * 0.72f, s * 0.48f)
        close()
    }
    drawPath(cloud, color = primary.copy(alpha = 0.18f))
    drawPath(cloud, color = secondary, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Diagonal delicate raindrops
    val xs = floatArrayOf(0.32f, 0.50f, 0.67f)
    for (i in xs.indices) {
        val offset = if (anim) ((phase + i * 0.33f) % 1f) * s * 0.20f else 0f
        val topY = s * 0.58f + offset
        val alpha = if (anim) (1f - (offset / (s * 0.22f))).coerceIn(0.25f, 1f) else 0.9f
        drawLine(
            color = primary.copy(alpha = alpha),
            start = Offset(s * xs[i], topY),
            end = Offset(s * (xs[i] - 0.055f), topY + s * 0.15f),
            strokeWidth = stroke * 0.95f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawThunderstorm(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    val cloud = Path().apply {
        moveTo(s * 0.22f, s * 0.46f)
        cubicTo(s * 0.12f, s * 0.46f, s * 0.14f, s * 0.26f, s * 0.30f, s * 0.26f)
        cubicTo(s * 0.35f, s * 0.12f, s * 0.60f, s * 0.12f, s * 0.66f, s * 0.25f)
        cubicTo(s * 0.84f, s * 0.24f, s * 0.86f, s * 0.46f, s * 0.74f, s * 0.46f)
        close()
    }
    drawPath(cloud, color = primary.copy(alpha = 0.22f))
    drawPath(cloud, color = secondary, style = Stroke(width = stroke, join = StrokeJoin.Round))

    // Glowing geometric lightning bolt
    val boltAlpha = if (anim) {
        val flash = sin(phase * 4f * PI).toFloat()
        if (flash > 0.75f) 1f else 0.62f
    } else 0.95f
    val bolt = Path().apply {
        moveTo(s * 0.54f, s * 0.40f)
        lineTo(s * 0.40f, s * 0.64f)
        lineTo(s * 0.52f, s * 0.64f)
        lineTo(s * 0.45f, s * 0.88f)
        lineTo(s * 0.64f, s * 0.58f)
        lineTo(s * 0.51f, s * 0.58f)
        close()
    }
    drawPath(bolt, color = Color(0xFFF2D28B).copy(alpha = boltAlpha))

    // Side rain lines
    drawLine(primary, Offset(s * 0.26f, s * 0.56f), Offset(s * 0.21f, s * 0.72f), stroke * 0.8f, StrokeCap.Round)
    drawLine(primary, Offset(s * 0.74f, s * 0.56f), Offset(s * 0.69f, s * 0.72f), stroke * 0.8f, StrokeCap.Round)
}

private fun DrawScope.drawRiver(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    // Distant mountain twin peaks
    val peaks = Path().apply {
        moveTo(s * 0.14f, s * 0.42f)
        lineTo(s * 0.34f, s * 0.18f)
        lineTo(s * 0.52f, s * 0.38f)
        lineTo(s * 0.68f, s * 0.22f)
        lineTo(s * 0.86f, s * 0.42f)
    }
    drawPath(peaks, color = secondary.copy(alpha = 0.75f), style = Stroke(stroke * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Flowing S-curve river ribbons
    val shift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.045f else 0f
    val riverOuter = Path().apply {
        moveTo(s * 0.52f, s * 0.42f)
        cubicTo(s * 0.24f + shift, s * 0.55f, s * 0.76f - shift, s * 0.68f, s * 0.34f, s * 0.88f)
    }
    drawPath(riverOuter, color = primary.copy(alpha = 0.30f), style = Stroke(s * 0.18f, cap = StrokeCap.Round))

    val riverMain = Path().apply {
        moveTo(s * 0.52f, s * 0.42f)
        cubicTo(s * 0.24f + shift, s * 0.55f, s * 0.76f - shift, s * 0.68f, s * 0.34f, s * 0.88f)
    }
    drawPath(riverMain, color = primary, style = Stroke(stroke * 1.15f, cap = StrokeCap.Round))

    // Shimmer line
    val shimmer = Path().apply {
        moveTo(s * 0.60f, s * 0.46f)
        cubicTo(s * 0.40f + shift, s * 0.58f, s * 0.80f - shift, s * 0.72f, s * 0.54f, s * 0.86f)
    }
    drawPath(shimmer, color = secondary.copy(alpha = 0.85f), style = Stroke(stroke * 0.65f, cap = StrokeCap.Round))
}

private fun DrawScope.drawOcean(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    // Serene moon disc above waves
    drawCircle(color = secondary.copy(alpha = 0.25f), radius = s * 0.16f, center = Offset(s * 0.50f, s * 0.28f))
    drawCircle(color = secondary, radius = s * 0.12f, center = Offset(s * 0.50f, s * 0.28f), style = Stroke(stroke * 0.8f))

    // Three layered rhythmic waves
    val rows = floatArrayOf(0.50f, 0.65f, 0.80f)
    val colors = listOf(secondary.copy(alpha = 0.85f), primary, primary.copy(alpha = 0.65f))
    for (r in rows.indices) {
        val drift = if (anim) sin((phase + r * 0.28f) * 2f * PI).toFloat() * s * 0.045f else 0f
        val y = s * rows[r]
        val wave = Path().apply {
            moveTo(s * 0.12f, y)
            quadraticTo(s * 0.30f + drift, y - s * 0.10f, s * 0.50f, y)
            quadraticTo(s * 0.70f - drift, y + s * 0.10f, s * 0.88f, y)
        }
        drawPath(wave, color = colors[r], style = Stroke(width = stroke * (1.05f - r * 0.12f), cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawForest(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    // Tall central stylized pine tree
    val sway = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.025f else 0f
    val mainTree = Path().apply {
        moveTo(s * 0.44f + sway, s * 0.14f)
        lineTo(s * 0.24f, s * 0.52f)
        lineTo(s * 0.36f, s * 0.52f)
        lineTo(s * 0.18f, s * 0.76f)
        lineTo(s * 0.70f, s * 0.76f)
        lineTo(s * 0.52f, s * 0.52f)
        lineTo(s * 0.64f, s * 0.52f)
        close()
    }
    drawPath(mainTree, color = primary.copy(alpha = 0.24f))
    drawPath(mainTree, color = primary, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Trunk
    drawLine(secondary, Offset(s * 0.44f, s * 0.76f), Offset(s * 0.44f, s * 0.88f), stroke, StrokeCap.Round)

    // Secondary slender pine on right
    val sideTree = Path().apply {
        moveTo(s * 0.74f - sway * 0.7f, s * 0.32f)
        lineTo(s * 0.62f, s * 0.58f)
        lineTo(s * 0.86f, s * 0.58f)
        close()
    }
    drawPath(sideTree, color = secondary.copy(alpha = 0.75f), style = Stroke(stroke * 0.75f, join = StrokeJoin.Round))
    drawLine(secondary.copy(alpha = 0.75f), Offset(s * 0.74f, s * 0.58f), Offset(s * 0.74f, s * 0.82f), stroke * 0.75f, StrokeCap.Round)

    // Twinkling firefly dots
    val fireflyAlpha = if (anim) 0.45f + 0.55f * sin(phase * 4f * PI).toFloat().coerceAtLeast(0f) else 0.7f
    drawCircle(Color(0xFFE6B873).copy(alpha = fireflyAlpha), s * 0.032f, Offset(s * 0.24f, s * 0.26f))
    drawCircle(Color(0xFFE6B873).copy(alpha = 1f - fireflyAlpha * 0.4f), s * 0.025f, Offset(s * 0.78f, s * 0.20f))
}

private fun DrawScope.drawDesert(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    // Elegant crescent moon in desert night sky
    val moonCenter = Offset(s * 0.34f, s * 0.28f)
    drawCircle(color = primary.copy(alpha = 0.22f), radius = s * 0.14f, center = moonCenter)
    drawArc(
        color = primary,
        startAngle = 35f,
        sweepAngle = 250f,
        useCenter = false,
        topLeft = Offset(moonCenter.x - s * 0.105f, moonCenter.y - s * 0.105f),
        size = Size(s * 0.21f, s * 0.21f),
        style = Stroke(stroke, cap = StrokeCap.Round)
    )

    // Desert star twinkling
    val starPulse = if (anim) 0.4f + 0.6f * (0.5f + 0.5f * sin(phase * 4f * PI).toFloat()) else 0.85f
    drawStar(Offset(s * 0.70f, s * 0.24f), s * 0.065f, secondary.copy(alpha = starPulse), stroke * 0.65f)

    // Flowing back dune curve
    val windShift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.035f else 0f
    val duneBack = Path().apply {
        moveTo(s * 0.10f, s * 0.66f)
        cubicTo(s * 0.36f, s * 0.44f, s * 0.62f, s * 0.64f, s * 0.90f, s * 0.50f)
    }
    drawPath(duneBack, color = secondary.copy(alpha = 0.7f), style = Stroke(stroke * 0.85f, cap = StrokeCap.Round))

    // Sculptural foreground dune with fill
    val duneFront = Path().apply {
        moveTo(s * 0.08f, s * 0.86f)
        lineTo(s * 0.08f, s * 0.78f)
        cubicTo(s * 0.28f + windShift, s * 0.60f, s * 0.58f - windShift, s * 0.82f, s * 0.92f, s * 0.66f)
        lineTo(s * 0.92f, s * 0.86f)
        close()
    }
    drawPath(duneFront, color = primary.copy(alpha = 0.25f))
    val duneCrest = Path().apply {
        moveTo(s * 0.08f, s * 0.78f)
        cubicTo(s * 0.28f + windShift, s * 0.60f, s * 0.58f - windShift, s * 0.82f, s * 0.92f, s * 0.66f)
    }
    drawPath(duneCrest, color = primary, style = Stroke(stroke * 1.1f, cap = StrokeCap.Round))

    // Delicate wind ribbon
    val wind = Path().apply {
        moveTo(s * 0.46f + windShift, s * 0.40f)
        quadraticTo(s * 0.64f + windShift, s * 0.36f, s * 0.82f + windShift, s * 0.42f)
    }
    drawPath(wind, color = primary.copy(alpha = 0.65f), style = Stroke(stroke * 0.65f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCampfire(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    val flicker = if (anim) sin(phase * 6f * PI).toFloat() * s * 0.03f else 0f

    // Crossed wooden logs
    drawLine(secondary.copy(alpha = 0.75f), Offset(s * 0.22f, s * 0.84f), Offset(s * 0.78f, s * 0.70f), stroke * 1.2f, StrokeCap.Round)
    drawLine(secondary.copy(alpha = 0.75f), Offset(s * 0.22f, s * 0.70f), Offset(s * 0.78f, s * 0.84f), stroke * 1.2f, StrokeCap.Round)

    // Outer flame silhouette
    val outerFlame = Path().apply {
        moveTo(s * 0.50f, s * 0.14f - flicker)
        cubicTo(s * 0.78f, s * 0.38f, s * 0.76f, s * 0.66f, s * 0.50f, s * 0.68f)
        cubicTo(s * 0.24f, s * 0.66f, s * 0.22f, s * 0.38f, s * 0.50f, s * 0.14f - flicker)
        close()
    }
    drawPath(outerFlame, color = primary.copy(alpha = 0.28f))
    drawPath(outerFlame, color = primary, style = Stroke(stroke, join = StrokeJoin.Round))

    // Warm inner flame core
    val innerFlame = Path().apply {
        moveTo(s * 0.50f, s * 0.34f + flicker * 0.5f)
        cubicTo(s * 0.62f, s * 0.46f, s * 0.60f, s * 0.62f, s * 0.50f, s * 0.64f)
        cubicTo(s * 0.40f, s * 0.62f, s * 0.38f, s * 0.46f, s * 0.50f, s * 0.34f + flicker * 0.5f)
        close()
    }
    drawPath(innerFlame, color = Color(0xFFF6D893).copy(alpha = 0.85f))

    // Floating ember spark
    val sparkY = if (anim) s * (0.28f - ((phase * 1.5f) % 1f) * 0.16f) else s * 0.18f
    drawCircle(primary, s * 0.028f, Offset(s * 0.68f, sparkY))
}

private fun DrawScope.drawAutumnWind(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    val shift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.045f else 0f

    // Flowing wind curls
    val curl1 = Path().apply {
        moveTo(s * 0.14f, s * 0.36f)
        lineTo(s * 0.64f + shift, s * 0.36f)
        cubicTo(s * 0.80f + shift, s * 0.36f, s * 0.80f + shift, s * 0.20f, s * 0.66f + shift, s * 0.22f)
    }
    drawPath(curl1, color = secondary, style = Stroke(stroke, cap = StrokeCap.Round))

    val curl2 = Path().apply {
        moveTo(s * 0.18f, s * 0.54f)
        lineTo(s * 0.78f - shift, s * 0.54f)
        cubicTo(s * 0.90f - shift, s * 0.54f, s * 0.90f - shift, s * 0.68f, s * 0.76f - shift, s * 0.66f)
    }
    drawPath(curl2, color = primary, style = Stroke(stroke, cap = StrokeCap.Round))

    // Stylized floating autumn leaf
    val leafCenter = Offset(s * 0.38f + shift * 0.7f, s * 0.74f)
    val leaf = Path().apply {
        moveTo(leafCenter.x - s * 0.14f, leafCenter.y + s * 0.08f)
        quadraticTo(leafCenter.x - s * 0.04f, leafCenter.y - s * 0.10f, leafCenter.x + s * 0.14f, leafCenter.y - s * 0.06f)
        quadraticTo(leafCenter.x + s * 0.06f, leafCenter.y + s * 0.12f, leafCenter.x - s * 0.14f, leafCenter.y + s * 0.08f)
        close()
    }
    drawPath(leaf, color = primary.copy(alpha = 0.28f))
    drawPath(leaf, color = primary, style = Stroke(stroke * 0.8f, join = StrokeJoin.Round))
}

private fun DrawScope.drawSpectrumNoise(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean, smooth: Int
) {
    val barCount = 5
    val barWidth = s * 0.085f
    val gap = s * 0.075f
    val totalW = barCount * barWidth + (barCount - 1) * gap
    val startX = (s - totalW) / 2f

    // Base profile differs by noise color (white = even, pink = gentle slope, brown = deep bass)
    val baseHeights = when (smooth) {
        0 -> floatArrayOf(0.50f, 0.64f, 0.56f, 0.68f, 0.52f) // White
        1 -> floatArrayOf(0.62f, 0.58f, 0.48f, 0.42f, 0.34f) // Pink
        else -> floatArrayOf(0.72f, 0.60f, 0.44f, 0.30f, 0.22f) // Brown
    }

    // Subtle enclosing halo ring
    drawCircle(
        color = secondary.copy(alpha = 0.20f),
        radius = s * 0.42f,
        center = center,
        style = Stroke(stroke * 0.55f)
    )

    for (i in 0 until barCount) {
        val wave = if (anim) sin((phase * 2f * PI) + i * 1.15).toFloat() * 0.12f else 0f
        val frac = (baseHeights[i] + wave).coerceIn(0.18f, 0.78f)
        val bh = s * frac
        val bx = startX + i * (barWidth + gap)
        val by = (s - bh) / 2f
        drawRoundRect(
            color = if (i % 2 == 0) primary else secondary.copy(alpha = 0.9f),
            topLeft = Offset(bx, by),
            size = Size(barWidth, bh),
            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
        )
    }
}

private fun DrawScope.drawAmbientPad(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    // Layered serene harmonic resonance rings
    val breath = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.03f else 0f
    drawCircle(
        color = primary.copy(alpha = 0.18f),
        radius = s * 0.38f + breath,
        center = center
    )
    drawCircle(
        color = primary.copy(alpha = 0.75f),
        radius = s * 0.38f + breath,
        center = center,
        style = Stroke(stroke * 0.75f)
    )
    drawCircle(
        color = secondary.copy(alpha = 0.75f),
        radius = s * 0.25f - breath * 0.6f,
        center = center,
        style = Stroke(stroke * 0.85f)
    )

    // Delicate musical sine wave cutting across center
    val wave = Path().apply {
        moveTo(s * 0.14f, s * 0.50f)
        cubicTo(s * 0.32f, s * 0.28f - breath * 1.8f, s * 0.68f, s * 0.72f + breath * 1.8f, s * 0.86f, s * 0.50f)
    }
    drawPath(wave, color = secondary, style = Stroke(stroke, cap = StrokeCap.Round))
    drawCircle(color = primary, radius = s * 0.06f, center = center)
}

private fun DrawScope.drawSingingBowl(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    // Resonant sound arcs rising above the bowl
    val expand = if (anim) phase * s * 0.08f else 0f
    val arcAlpha = if (anim) (1f - phase).coerceIn(0.25f, 0.9f) else 0.75f
    drawArc(
        color = primary.copy(alpha = arcAlpha),
        startAngle = 215f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(s * 0.28f - expand * 0.5f, s * 0.14f - expand * 0.5f),
        size = Size(s * 0.44f + expand, s * 0.32f + expand),
        style = Stroke(stroke * 0.75f, cap = StrokeCap.Round)
    )

    // Tibetan singing bowl silhouette
    val bowl = Path().apply {
        moveTo(s * 0.16f, s * 0.48f)
        lineTo(s * 0.84f, s * 0.48f)
        cubicTo(s * 0.86f, s * 0.78f, s * 0.68f, s * 0.84f, s * 0.50f, s * 0.84f)
        cubicTo(s * 0.32f, s * 0.84f, s * 0.14f, s * 0.78f, s * 0.16f, s * 0.48f)
        close()
    }
    drawPath(bowl, color = primary.copy(alpha = 0.24f))
    drawPath(bowl, color = primary, style = Stroke(stroke, join = StrokeJoin.Round))

    // Mallet resting diagonally
    drawLine(secondary, Offset(s * 0.62f, s * 0.46f), Offset(s * 0.86f, s * 0.24f), stroke, StrokeCap.Round)
    drawCircle(secondary, s * 0.048f, Offset(s * 0.60f, s * 0.48f))
}

private fun DrawScope.drawNightChimes(
    s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean
) {
    // Top crossbar
    drawLine(secondary, Offset(s * 0.20f, s * 0.20f), Offset(s * 0.80f, s * 0.20f), stroke, StrokeCap.Round)

    // Hanging chime tubes with gentle sway
    val xs = floatArrayOf(0.28f, 0.42f, 0.56f, 0.70f)
    val lens = floatArrayOf(0.36f, 0.52f, 0.44f, 0.60f)
    for (i in xs.indices) {
        val sway = if (anim) sin(phase * 2f * PI + i * 0.9).toFloat() * s * 0.03f else 0f
        val x = s * xs[i]
        drawLine(
            color = secondary.copy(alpha = 0.5f),
            start = Offset(x, s * 0.20f),
            end = Offset(x + sway * 0.4f, s * 0.28f),
            strokeWidth = stroke * 0.55f
        )
        drawLine(
            color = if (i % 2 == 0) primary else secondary,
            start = Offset(x + sway * 0.4f, s * 0.28f),
            end = Offset(x + sway, s * (0.28f + lens[i])),
            strokeWidth = stroke * 1.15f,
            cap = StrokeCap.Round
        )
    }
    drawStar(Offset(s * 0.82f, s * 0.42f), s * 0.055f, primary, stroke * 0.6f)
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color, strokeWidth: Float) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x, center.y + radius)
        moveTo(center.x - radius, center.y)
        lineTo(center.x + radius, center.y)
    }
    drawPath(path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    drawCircle(color = color, radius = radius * 0.22f, center = center)
}

/**
 * Animated minimalist equalizer bars for active player pill & active cards.
 */
@Composable
fun MiniVisualizerBars(
    color: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 18.dp
) {
    val phase = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "mini_eq")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "eq_phase"
        )
        p
    } else {
        0f
    }

    Canvas(modifier = modifier.size(width = 22.dp, height = height)) {
        val count = 4
        val barW = size.width / (count * 2f - 1f)
        for (i in 0 until count) {
            val hFrac = if (isPlaying) {
                0.35f + 0.60f * (0.5f + 0.5f * cos(phase + i * 1.4f))
            } else {
                0.28f + (i % 2) * 0.16f
            }
            val bh = size.height * hFrac
            drawRoundRect(
                color = color,
                topLeft = Offset(i * barW * 2f, (size.height - bh) / 2f),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}
