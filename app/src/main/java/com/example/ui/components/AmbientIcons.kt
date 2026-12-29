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
 * Bespoke dual-tone animated geometric Canvas icons for every soundscape in Ava.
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

    val primary = if (isActive) accent else accent.copy(alpha = 0.80f)
    val secondary = if (isActive) Color.White.copy(alpha = 0.90f) else Color(0xFFB5C4CF).copy(alpha = 0.65f)
    val anim = isActive && isPlaying

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        val s = minOf(this.size.width, this.size.height)
        val stroke = (s * 0.055f).coerceAtLeast(1.8f)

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
            SoundId.SOFT_RAIN -> drawSoftRain(s, stroke, primary, secondary, phase, anim)
            SoundId.THUNDERSTORM -> drawThunderstorm(s, stroke, primary, secondary, phase, anim)
            SoundId.RIVER -> drawRiver(s, stroke, primary, secondary, phase, anim)
            SoundId.OCEAN -> drawOcean(s, stroke, primary, secondary, phase, anim)
            SoundId.GENTLE_WIND -> drawGentleWind(s, stroke, primary, secondary, phase, anim)
            SoundId.STRONG_WIND -> drawStrongWind(s, stroke, primary, secondary, phase, anim)
            SoundId.DESERT -> drawDesert(s, stroke, primary, secondary, phase, anim)
            SoundId.AUTUMN_WIND -> drawAutumnWind(s, stroke, primary, secondary, phase, anim)
            SoundId.CAT_PURR -> drawCatIcon(s, stroke, primary, secondary, phase, anim, purring = true)
            SoundId.CAT_MEOW -> drawCatIcon(s, stroke, primary, secondary, phase, anim, purring = false)
            SoundId.DOG_BREATH -> drawDogIcon(s, stroke, primary, secondary, phase, anim, sleeping = true)
            SoundId.DOG_DISTANT -> drawDogIcon(s, stroke, primary, secondary, phase, anim, sleeping = false)
            SoundId.PET_PARROT -> drawParrotIcon(s, stroke, primary, secondary, phase, anim)
            SoundId.HAMSTER_HOME -> drawHamsterIcon(s, stroke, primary, secondary, phase, anim)
            SoundId.AQUARIUM -> drawAquariumIcon(s, stroke, primary, secondary, phase, anim)
            SoundId.FOREST -> drawForest(s, stroke, primary, secondary, phase, anim)
            SoundId.CAMPFIRE -> drawCampfire(s, stroke, primary, secondary, phase, anim)
            SoundId.WHITE_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, anim, 0)
            SoundId.PINK_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, anim, 1)
            SoundId.BROWN_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, anim, 2)
            SoundId.BLUE_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, anim, 3)
            SoundId.VIOLET_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, anim, 4)
            SoundId.GREEN_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, anim, 5)
            SoundId.GRAY_NOISE -> drawSpectrumNoise(s, stroke, primary, secondary, phase, anim, 6)
            SoundId.VELVET_NOISE -> drawVelvetNoise(s, stroke, primary, secondary, phase, anim)
            SoundId.FAN_NOISE -> drawFanIcon(s, stroke, primary, secondary, phase, anim)
            SoundId.AIRPLANE_CABIN -> drawAirplaneIcon(s, stroke, primary, secondary, phase, anim)
            SoundId.TRAIN_NOISE -> drawTrainIcon(s, stroke, primary, secondary, phase, anim)
            SoundId.VINYL_CRACKLE -> drawVinylIcon(s, stroke, primary, secondary, phase, anim)
            SoundId.DEEP_SPACE -> drawSpaceIcon(s, stroke, primary, secondary, phase, anim)
            SoundId.YOGA_MUSIC -> drawYogaLotus(s, stroke, primary, secondary, phase, anim)
            SoundId.AMBIENT_PAD -> drawAmbientPad(s, stroke, primary, secondary, phase, anim)
            SoundId.SINGING_BOWL -> drawSingingBowl(s, stroke, primary, secondary, phase, anim)
            SoundId.NIGHT_CHIMES -> drawNightChimes(s, stroke, primary, secondary, phase, anim)
        }
    }
}

private fun DrawScope.drawSoftRain(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val cloud = Path().apply {
        moveTo(s * 0.24f, s * 0.48f)
        cubicTo(s * 0.14f, s * 0.48f, s * 0.14f, s * 0.30f, s * 0.28f, s * 0.28f)
        cubicTo(s * 0.32f, s * 0.14f, s * 0.56f, s * 0.12f, s * 0.62f, s * 0.26f)
        cubicTo(s * 0.80f, s * 0.24f, s * 0.84f, s * 0.48f, s * 0.72f, s * 0.48f)
        close()
    }
    drawPath(cloud, color = primary.copy(alpha = 0.18f))
    drawPath(cloud, color = secondary, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val xs = floatArrayOf(0.32f, 0.50f, 0.67f)
    for (i in xs.indices) {
        val offset = if (anim) ((phase + i * 0.33f) % 1f) * s * 0.20f else 0f
        val topY = s * 0.58f + offset
        val alpha = if (anim) (1f - (offset / (s * 0.22f))).coerceIn(0.25f, 1f) else 0.9f
        drawLine(primary.copy(alpha = alpha), Offset(s * xs[i], topY), Offset(s * (xs[i] - 0.055f), topY + s * 0.15f), stroke * 0.95f, StrokeCap.Round)
    }
}

private fun DrawScope.drawThunderstorm(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val cloud = Path().apply {
        moveTo(s * 0.22f, s * 0.46f)
        cubicTo(s * 0.12f, s * 0.46f, s * 0.14f, s * 0.26f, s * 0.30f, s * 0.26f)
        cubicTo(s * 0.35f, s * 0.12f, s * 0.60f, s * 0.12f, s * 0.66f, s * 0.25f)
        cubicTo(s * 0.84f, s * 0.24f, s * 0.86f, s * 0.46f, s * 0.74f, s * 0.46f)
        close()
    }
    drawPath(cloud, color = primary.copy(alpha = 0.22f))
    drawPath(cloud, color = secondary, style = Stroke(stroke, join = StrokeJoin.Round))
    val boltAlpha = if (anim && sin(phase * 4f * PI) > 0.75) 1f else 0.72f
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
    drawLine(primary, Offset(s * 0.26f, s * 0.56f), Offset(s * 0.21f, s * 0.72f), stroke * 0.8f, StrokeCap.Round)
    drawLine(primary, Offset(s * 0.74f, s * 0.56f), Offset(s * 0.69f, s * 0.72f), stroke * 0.8f, StrokeCap.Round)
}

private fun DrawScope.drawRiver(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val peaks = Path().apply {
        moveTo(s * 0.14f, s * 0.42f); lineTo(s * 0.34f, s * 0.18f); lineTo(s * 0.52f, s * 0.38f)
        lineTo(s * 0.68f, s * 0.22f); lineTo(s * 0.86f, s * 0.42f)
    }
    drawPath(peaks, secondary.copy(alpha = 0.75f), style = Stroke(stroke * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val shift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.045f else 0f
    val river = Path().apply {
        moveTo(s * 0.52f, s * 0.42f)
        cubicTo(s * 0.24f + shift, s * 0.55f, s * 0.76f - shift, s * 0.68f, s * 0.34f, s * 0.88f)
    }
    drawPath(river, primary.copy(alpha = 0.28f), style = Stroke(s * 0.18f, cap = StrokeCap.Round))
    drawPath(river, primary, style = Stroke(stroke * 1.15f, cap = StrokeCap.Round))
}

private fun DrawScope.drawOcean(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    drawCircle(secondary.copy(alpha = 0.22f), s * 0.15f, Offset(s * 0.50f, s * 0.27f))
    drawCircle(secondary, s * 0.11f, Offset(s * 0.50f, s * 0.27f), style = Stroke(stroke * 0.8f))
    val rows = floatArrayOf(0.50f, 0.65f, 0.80f)
    for (r in rows.indices) {
        val drift = if (anim) sin((phase + r * 0.28f) * 2f * PI).toFloat() * s * 0.045f else 0f
        val y = s * rows[r]
        val wave = Path().apply {
            moveTo(s * 0.12f, y)
            quadraticTo(s * 0.30f + drift, y - s * 0.10f, s * 0.50f, y)
            quadraticTo(s * 0.70f - drift, y + s * 0.10f, s * 0.88f, y)
        }
        drawPath(wave, if (r == 0) secondary.copy(alpha = 0.85f) else primary.copy(alpha = 1f - r * 0.18f), style = Stroke(stroke * (1.05f - r * 0.12f), cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawGentleWind(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val shift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.04f else 0f
    val path1 = Path().apply {
        moveTo(s * 0.14f, s * 0.36f)
        cubicTo(s * 0.34f + shift, s * 0.26f, s * 0.54f - shift, s * 0.42f, s * 0.78f, s * 0.30f)
    }
    val path2 = Path().apply {
        moveTo(s * 0.18f, s * 0.54f)
        cubicTo(s * 0.40f - shift, s * 0.44f, s * 0.62f + shift, s * 0.62f, s * 0.86f, s * 0.50f)
    }
    val path3 = Path().apply {
        moveTo(s * 0.24f, s * 0.70f)
        quadraticTo(s * 0.48f + shift, s * 0.62f, s * 0.68f, s * 0.74f)
    }
    drawPath(path1, secondary.copy(alpha = 0.85f), style = Stroke(stroke * 0.85f, cap = StrokeCap.Round))
    drawPath(path2, primary, style = Stroke(stroke * 1.05f, cap = StrokeCap.Round))
    drawPath(path3, primary.copy(alpha = 0.70f), style = Stroke(stroke * 0.8f, cap = StrokeCap.Round))
}

private fun DrawScope.drawStrongWind(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val shift = if (anim) sin(phase * 4f * PI).toFloat() * s * 0.055f else 0f
    // Intense swirling gale curls
    val g1 = Path().apply {
        moveTo(s * 0.10f, s * 0.34f)
        lineTo(s * 0.66f + shift * 0.5f, s * 0.34f)
        cubicTo(s * 0.84f, s * 0.34f, s * 0.84f, s * 0.16f, s * 0.64f, s * 0.18f)
    }
    val g2 = Path().apply {
        moveTo(s * 0.08f, s * 0.52f)
        lineTo(s * 0.80f - shift * 0.5f, s * 0.52f)
        cubicTo(s * 0.94f, s * 0.52f, s * 0.94f, s * 0.72f, s * 0.74f, s * 0.70f)
    }
    val g3 = Path().apply {
        moveTo(s * 0.16f, s * 0.72f)
        lineTo(s * 0.56f + shift * 0.6f, s * 0.72f)
        cubicTo(s * 0.68f, s * 0.72f, s * 0.68f, s * 0.86f, s * 0.52f, s * 0.84f)
    }
    drawPath(g1, primary, style = Stroke(stroke * 1.1f, cap = StrokeCap.Round))
    drawPath(g2, secondary, style = Stroke(stroke * 1.25f, cap = StrokeCap.Round))
    drawPath(g3, primary.copy(alpha = 0.75f), style = Stroke(stroke * 0.95f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCatIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean, purring: Boolean) {
    val breath = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.02f else 0f
    // Minimalist cat face silhouette with pointed ears
    val cat = Path().apply {
        moveTo(s * 0.22f, s * 0.42f)
        lineTo(s * 0.20f, s * 0.18f)
        lineTo(s * 0.38f, s * 0.30f)
        quadraticTo(s * 0.50f, s * 0.27f, s * 0.62f, s * 0.30f)
        lineTo(s * 0.80f, s * 0.18f)
        lineTo(s * 0.78f, s * 0.42f)
        cubicTo(s * 0.82f, s * 0.72f + breath, s * 0.66f, s * 0.84f, s * 0.50f, s * 0.84f)
        cubicTo(s * 0.34f, s * 0.84f, s * 0.18f, s * 0.72f + breath, s * 0.22f, s * 0.42f)
        close()
    }
    drawPath(cat, primary.copy(alpha = 0.22f))
    drawPath(cat, primary, style = Stroke(stroke, join = StrokeJoin.Round, cap = StrokeCap.Round))
    // Peaceful closed eyes
    drawArc(secondary, 15f, 150f, false, Offset(s * 0.31f, s * 0.47f), Size(s * 0.13f, s * 0.09f), style = Stroke(stroke * 0.75f, cap = StrokeCap.Round))
    drawArc(secondary, 15f, 150f, false, Offset(s * 0.56f, s * 0.47f), Size(s * 0.13f, s * 0.09f), style = Stroke(stroke * 0.75f, cap = StrokeCap.Round))
    // Whiskers
    drawLine(secondary.copy(alpha = 0.7f), Offset(s * 0.12f, s * 0.60f), Offset(s * 0.30f, s * 0.62f), stroke * 0.58f, StrokeCap.Round)
    drawLine(secondary.copy(alpha = 0.7f), Offset(s * 0.88f, s * 0.60f), Offset(s * 0.70f, s * 0.62f), stroke * 0.58f, StrokeCap.Round)
    if (purring) {
        drawArc(primary.copy(alpha = if (anim) 0.5f + 0.4f * sin(phase * 4f * PI).toFloat() else 0.75f), 205f, 130f, false, Offset(s * 0.30f, s * 0.10f), Size(s * 0.40f, s * 0.16f), style = Stroke(stroke * 0.6f, cap = StrokeCap.Round))
    } else {
        drawCircle(secondary, s * 0.032f, Offset(s * 0.50f, s * 0.62f))
    }
}

private fun DrawScope.drawDogIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean, sleeping: Boolean) {
    val rise = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.02f else 0f
    // Stylized floppy-ear dog silhouette
    val head = Path().apply {
        moveTo(s * 0.30f, s * 0.36f)
        cubicTo(s * 0.30f, s * 0.20f, s * 0.70f, s * 0.20f, s * 0.70f, s * 0.36f)
        cubicTo(s * 0.72f, s * 0.68f + rise, s * 0.64f, s * 0.82f, s * 0.50f, s * 0.82f)
        cubicTo(s * 0.36f, s * 0.82f, s * 0.28f, s * 0.68f + rise, s * 0.30f, s * 0.36f)
        close()
    }
    drawPath(head, primary.copy(alpha = 0.22f))
    drawPath(head, primary, style = Stroke(stroke, join = StrokeJoin.Round))
    // Floppy ears
    val earL = Path().apply {
        moveTo(s * 0.30f, s * 0.34f); quadraticTo(s * 0.12f, s * 0.48f, s * 0.20f, s * 0.68f); quadraticTo(s * 0.28f, s * 0.64f, s * 0.30f, s * 0.50f)
    }
    val earR = Path().apply {
        moveTo(s * 0.70f, s * 0.34f); quadraticTo(s * 0.88f, s * 0.48f, s * 0.80f, s * 0.68f); quadraticTo(s * 0.72f, s * 0.64f, s * 0.70f, s * 0.50f)
    }
    drawPath(earL, secondary.copy(alpha = 0.8f), style = Stroke(stroke * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(earR, secondary.copy(alpha = 0.8f), style = Stroke(stroke * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Nose
    drawCircle(secondary, s * 0.055f, Offset(s * 0.50f, s * 0.62f))
    if (sleeping) {
        drawArc(secondary, 15f, 150f, false, Offset(s * 0.36f, s * 0.44f), Size(s * 0.10f, s * 0.07f), style = Stroke(stroke * 0.7f, cap = StrokeCap.Round))
        drawArc(secondary, 15f, 150f, false, Offset(s * 0.54f, s * 0.44f), Size(s * 0.10f, s * 0.07f), style = Stroke(stroke * 0.7f, cap = StrokeCap.Round))
    } else {
        drawCircle(secondary, s * 0.032f, Offset(s * 0.41f, s * 0.46f))
        drawCircle(secondary, s * 0.032f, Offset(s * 0.59f, s * 0.46f))
    }
}

private fun DrawScope.drawParrotIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val bob = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.02f else 0f
    // Graceful parrot crest & curved beak
    val body = Path().apply {
        moveTo(s * 0.34f, s * 0.84f)
        cubicTo(s * 0.28f, s * 0.50f, s * 0.32f, s * 0.22f + bob, s * 0.54f, s * 0.20f + bob)
        cubicTo(s * 0.66f, s * 0.20f + bob, s * 0.74f, s * 0.30f + bob, s * 0.70f, s * 0.42f + bob)
        cubicTo(s * 0.68f, s * 0.66f, s * 0.58f, s * 0.80f, s * 0.34f, s * 0.84f)
        close()
    }
    drawPath(body, primary.copy(alpha = 0.24f))
    drawPath(body, primary, style = Stroke(stroke, join = StrokeJoin.Round, cap = StrokeCap.Round))
    val beak = Path().apply {
        moveTo(s * 0.68f, s * 0.30f + bob)
        quadraticTo(s * 0.84f, s * 0.32f + bob, s * 0.76f, s * 0.46f + bob)
    }
    drawPath(beak, Color(0xFFE6B873), style = Stroke(stroke * 0.95f, cap = StrokeCap.Round))
    drawCircle(secondary, s * 0.036f, Offset(s * 0.56f, s * 0.32f + bob))
}

private fun DrawScope.drawHamsterIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val wiggle = if (anim) sin(phase * 4f * PI).toFloat() * s * 0.015f else 0f
    // Cozy rounded ears & plump silhouette
    drawCircle(primary.copy(alpha = 0.22f), s * 0.095f, Offset(s * 0.30f, s * 0.28f))
    drawCircle(primary, s * 0.095f, Offset(s * 0.30f, s * 0.28f), style = Stroke(stroke * 0.8f))
    drawCircle(primary.copy(alpha = 0.22f), s * 0.095f, Offset(s * 0.70f, s * 0.28f))
    drawCircle(primary, s * 0.095f, Offset(s * 0.70f, s * 0.28f), style = Stroke(stroke * 0.8f))
    drawRoundRect(
        color = primary.copy(alpha = 0.22f),
        topLeft = Offset(s * 0.20f, s * 0.32f + wiggle),
        size = Size(s * 0.60f, s * 0.50f),
        cornerRadius = CornerRadius(s * 0.26f, s * 0.26f)
    )
    drawRoundRect(
        color = primary,
        topLeft = Offset(s * 0.20f, s * 0.32f + wiggle),
        size = Size(s * 0.60f, s * 0.50f),
        cornerRadius = CornerRadius(s * 0.26f, s * 0.26f),
        style = Stroke(stroke)
    )
    drawCircle(secondary, s * 0.032f, Offset(s * 0.38f, s * 0.52f + wiggle))
    drawCircle(secondary, s * 0.032f, Offset(s * 0.62f, s * 0.52f + wiggle))
    drawCircle(Color(0xFFD99CB5), s * 0.042f, Offset(s * 0.50f, s * 0.62f + wiggle))
}

private fun DrawScope.drawAquariumIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    // Sleek rounded glass bowl
    drawRoundRect(
        color = primary.copy(alpha = 0.16f),
        topLeft = Offset(s * 0.16f, s * 0.28f),
        size = Size(s * 0.68f, s * 0.56f),
        cornerRadius = CornerRadius(s * 0.16f, s * 0.16f)
    )
    drawRoundRect(
        color = secondary.copy(alpha = 0.85f),
        topLeft = Offset(s * 0.16f, s * 0.28f),
        size = Size(s * 0.68f, s * 0.56f),
        cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
        style = Stroke(stroke)
    )
    // Rising water bubbles
    val b1 = if (anim) ((phase * 1.4f) % 1f) * s * 0.32f else s * 0.08f
    val b2 = if (anim) (((phase + 0.45f) * 1.2f) % 1f) * s * 0.30f else s * 0.18f
    drawCircle(primary, s * 0.06f, Offset(s * 0.38f, s * 0.68f - b1), style = Stroke(stroke * 0.72f))
    drawCircle(primary, s * 0.045f, Offset(s * 0.60f, s * 0.72f - b2), style = Stroke(stroke * 0.68f))
    drawCircle(secondary.copy(alpha = 0.75f), s * 0.032f, Offset(s * 0.50f, s * 0.52f - b1 * 0.6f))
    // Gentle waterline
    drawLine(primary.copy(alpha = 0.7f), Offset(s * 0.20f, s * 0.44f), Offset(s * 0.80f, s * 0.44f), stroke * 0.65f, StrokeCap.Round)
}

private fun DrawScope.drawForest(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val sway = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.025f else 0f
    val mainTree = Path().apply {
        moveTo(s * 0.44f + sway, s * 0.14f); lineTo(s * 0.24f, s * 0.52f); lineTo(s * 0.36f, s * 0.52f)
        lineTo(s * 0.18f, s * 0.76f); lineTo(s * 0.70f, s * 0.76f); lineTo(s * 0.52f, s * 0.52f)
        lineTo(s * 0.64f, s * 0.52f); close()
    }
    drawPath(mainTree, primary.copy(alpha = 0.24f))
    drawPath(mainTree, primary, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(secondary, Offset(s * 0.44f, s * 0.76f), Offset(s * 0.44f, s * 0.88f), stroke, StrokeCap.Round)
    val sideTree = Path().apply {
        moveTo(s * 0.74f - sway * 0.7f, s * 0.32f); lineTo(s * 0.62f, s * 0.58f); lineTo(s * 0.86f, s * 0.58f); close()
    }
    drawPath(sideTree, secondary.copy(alpha = 0.75f), style = Stroke(stroke * 0.75f, join = StrokeJoin.Round))
    drawLine(secondary.copy(alpha = 0.75f), Offset(s * 0.74f, s * 0.58f), Offset(s * 0.74f, s * 0.82f), stroke * 0.75f, StrokeCap.Round)
    val fireflyAlpha = if (anim) 0.45f + 0.55f * sin(phase * 4f * PI).toFloat().coerceAtLeast(0f) else 0.7f
    drawCircle(Color(0xFFE6B873).copy(alpha = fireflyAlpha), s * 0.032f, Offset(s * 0.24f, s * 0.26f))
}

private fun DrawScope.drawDesert(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val moonCenter = Offset(s * 0.34f, s * 0.28f)
    drawCircle(primary.copy(alpha = 0.22f), s * 0.14f, moonCenter)
    drawArc(primary, 35f, 250f, false, Offset(moonCenter.x - s * 0.105f, moonCenter.y - s * 0.105f), Size(s * 0.21f, s * 0.21f), style = Stroke(stroke, cap = StrokeCap.Round))
    val starPulse = if (anim) 0.4f + 0.6f * (0.5f + 0.5f * sin(phase * 4f * PI).toFloat()) else 0.85f
    drawStar(Offset(s * 0.70f, s * 0.24f), s * 0.065f, secondary.copy(alpha = starPulse), stroke * 0.65f)
    val windShift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.035f else 0f
    val duneFront = Path().apply {
        moveTo(s * 0.08f, s * 0.86f); lineTo(s * 0.08f, s * 0.78f)
        cubicTo(s * 0.28f + windShift, s * 0.60f, s * 0.58f - windShift, s * 0.82f, s * 0.92f, s * 0.66f)
        lineTo(s * 0.92f, s * 0.86f); close()
    }
    drawPath(duneFront, primary.copy(alpha = 0.25f))
    val duneCrest = Path().apply {
        moveTo(s * 0.08f, s * 0.78f)
        cubicTo(s * 0.28f + windShift, s * 0.60f, s * 0.58f - windShift, s * 0.82f, s * 0.92f, s * 0.66f)
    }
    drawPath(duneCrest, primary, style = Stroke(stroke * 1.1f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCampfire(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val flicker = if (anim) sin(phase * 6f * PI).toFloat() * s * 0.03f else 0f
    drawLine(secondary.copy(alpha = 0.75f), Offset(s * 0.22f, s * 0.84f), Offset(s * 0.78f, s * 0.70f), stroke * 1.2f, StrokeCap.Round)
    drawLine(secondary.copy(alpha = 0.75f), Offset(s * 0.22f, s * 0.70f), Offset(s * 0.78f, s * 0.84f), stroke * 1.2f, StrokeCap.Round)
    val outer = Path().apply {
        moveTo(s * 0.50f, s * 0.14f - flicker)
        cubicTo(s * 0.78f, s * 0.38f, s * 0.76f, s * 0.66f, s * 0.50f, s * 0.68f)
        cubicTo(s * 0.24f, s * 0.66f, s * 0.22f, s * 0.38f, s * 0.50f, s * 0.14f - flicker); close()
    }
    drawPath(outer, primary.copy(alpha = 0.28f))
    drawPath(outer, primary, style = Stroke(stroke, join = StrokeJoin.Round))
    val inner = Path().apply {
        moveTo(s * 0.50f, s * 0.34f + flicker * 0.5f)
        cubicTo(s * 0.62f, s * 0.46f, s * 0.60f, s * 0.62f, s * 0.50f, s * 0.64f)
        cubicTo(s * 0.40f, s * 0.62f, s * 0.38f, s * 0.46f, s * 0.50f, s * 0.34f + flicker * 0.5f); close()
    }
    drawPath(inner, Color(0xFFF6D893).copy(alpha = 0.85f))
}

private fun DrawScope.drawAutumnWind(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val shift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.045f else 0f
    val curl1 = Path().apply {
        moveTo(s * 0.14f, s * 0.36f); lineTo(s * 0.64f + shift, s * 0.36f)
        cubicTo(s * 0.80f + shift, s * 0.36f, s * 0.80f + shift, s * 0.20f, s * 0.66f + shift, s * 0.22f)
    }
    drawPath(curl1, secondary, style = Stroke(stroke, cap = StrokeCap.Round))
    val leaf = Path().apply {
        moveTo(s * 0.26f + shift * 0.7f, s * 0.76f)
        quadraticTo(s * 0.36f + shift * 0.7f, s * 0.56f, s * 0.58f + shift * 0.7f, s * 0.60f)
        quadraticTo(s * 0.48f + shift * 0.7f, s * 0.82f, s * 0.26f + shift * 0.7f, s * 0.76f); close()
    }
    drawPath(leaf, primary.copy(alpha = 0.28f))
    drawPath(leaf, primary, style = Stroke(stroke * 0.85f, join = StrokeJoin.Round))
}

private fun DrawScope.drawSpectrumNoise(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean, smooth: Int) {
    val barCount = 5
    val barW = s * 0.085f
    val gap = s * 0.075f
    val startX = (s - (barCount * barW + (barCount - 1) * gap)) / 2f
    val baseHeights = when (smooth) {
        0 -> floatArrayOf(0.50f, 0.64f, 0.56f, 0.68f, 0.52f) // White
        1 -> floatArrayOf(0.62f, 0.58f, 0.48f, 0.42f, 0.34f) // Pink
        2 -> floatArrayOf(0.72f, 0.60f, 0.44f, 0.30f, 0.22f) // Brown
        3 -> floatArrayOf(0.26f, 0.38f, 0.50f, 0.64f, 0.72f) // Blue
        4 -> floatArrayOf(0.20f, 0.30f, 0.44f, 0.62f, 0.76f) // Violet
        5 -> floatArrayOf(0.28f, 0.56f, 0.70f, 0.56f, 0.28f) // Green
        else -> floatArrayOf(0.46f, 0.48f, 0.46f, 0.48f, 0.46f) // Gray
    }
    drawCircle(secondary.copy(alpha = 0.20f), s * 0.42f, center, style = Stroke(stroke * 0.55f))
    for (i in 0 until barCount) {
        val wave = if (anim) sin((phase * 2f * PI) + i * 1.15).toFloat() * 0.12f else 0f
        val bh = s * (baseHeights[i] + wave).coerceIn(0.18f, 0.78f)
        drawRoundRect(
            color = if (i % 2 == 0) primary else secondary.copy(alpha = 0.9f),
            topLeft = Offset(startX + i * (barW + gap), (s - bh) / 2f),
            size = Size(barW, bh),
            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
        )
    }
}

private fun DrawScope.drawVelvetNoise(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val drift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.04f else 0f
    val silk1 = Path().apply {
        moveTo(s * 0.12f, s * 0.38f)
        cubicTo(s * 0.34f, s * 0.22f + drift, s * 0.64f, s * 0.56f - drift, s * 0.88f, s * 0.38f)
    }
    val silk2 = Path().apply {
        moveTo(s * 0.12f, s * 0.62f)
        cubicTo(s * 0.36f, s * 0.46f - drift, s * 0.66f, s * 0.78f + drift, s * 0.88f, s * 0.60f)
    }
    drawPath(silk1, primary.copy(alpha = 0.85f), style = Stroke(stroke * 1.4f, cap = StrokeCap.Round))
    drawPath(silk2, secondary.copy(alpha = 0.80f), style = Stroke(stroke * 1.0f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFanIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val rot = if (anim) phase * 2f * PI else 0.3
    drawCircle(secondary.copy(alpha = 0.25f), s * 0.38f, center, style = Stroke(stroke * 0.7f))
    for (k in 0 until 3) {
        val ang = rot + k * (2.0 * PI / 3.0)
        val tip = Offset(center.x + (cos(ang) * s * 0.30f).toFloat(), center.y + (sin(ang) * s * 0.30f).toFloat())
        val perp = ang + PI / 2.0
        val blade = Path().apply {
            moveTo(center.x, center.y)
            quadraticTo(
                center.x + (cos(ang) * s * 0.18f + cos(perp) * s * 0.14f).toFloat(),
                center.y + (sin(ang) * s * 0.18f + sin(perp) * s * 0.14f).toFloat(),
                tip.x, tip.y
            )
            quadraticTo(
                center.x + (cos(ang) * s * 0.18f - cos(perp) * s * 0.10f).toFloat(),
                center.y + (sin(ang) * s * 0.18f - sin(perp) * s * 0.10f).toFloat(),
                center.x, center.y
            )
            close()
        }
        drawPath(blade, primary.copy(alpha = 0.28f))
        drawPath(blade, primary, style = Stroke(stroke * 0.85f, join = StrokeJoin.Round))
    }
    drawCircle(secondary, s * 0.06f, center)
}

private fun DrawScope.drawAirplaneIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val shift = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.025f else 0f
    // Minimalist cruising jet wing silhouette
    val plane = Path().apply {
        moveTo(s * 0.14f, s * 0.56f + shift)
        lineTo(s * 0.42f, s * 0.48f + shift)
        lineTo(s * 0.58f, s * 0.20f + shift)
        lineTo(s * 0.66f, s * 0.24f + shift)
        lineTo(s * 0.58f, s * 0.46f + shift)
        lineTo(s * 0.84f, s * 0.42f + shift)
        quadraticTo(s * 0.92f, s * 0.44f + shift, s * 0.84f, s * 0.52f + shift)
        lineTo(s * 0.16f, s * 0.64f + shift)
        close()
    }
    drawPath(plane, primary.copy(alpha = 0.22f))
    drawPath(plane, primary, style = Stroke(stroke, join = StrokeJoin.Round, cap = StrokeCap.Round))
    drawLine(secondary.copy(alpha = 0.65f), Offset(s * 0.18f, s * 0.78f), Offset(s * 0.72f, s * 0.78f), stroke * 0.6f, StrokeCap.Round)
}

private fun DrawScope.drawTrainIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val pulse = if (anim) sin(phase * 4f * PI).toFloat() * s * 0.015f else 0f
    drawRoundRect(primary.copy(alpha = 0.20f), Offset(s * 0.26f, s * 0.16f + pulse), Size(s * 0.48f, s * 0.54f), CornerRadius(s * 0.12f, s * 0.12f))
    drawRoundRect(primary, Offset(s * 0.26f, s * 0.16f + pulse), Size(s * 0.48f, s * 0.54f), CornerRadius(s * 0.12f, s * 0.12f), style = Stroke(stroke))
    drawRoundRect(secondary.copy(alpha = 0.7f), Offset(s * 0.34f, s * 0.26f + pulse), Size(s * 0.32f, s * 0.20f), CornerRadius(s * 0.05f, s * 0.05f), style = Stroke(stroke * 0.75f))
    drawCircle(secondary, s * 0.036f, Offset(s * 0.38f, s * 0.58f + pulse))
    drawCircle(secondary, s * 0.036f, Offset(s * 0.62f, s * 0.58f + pulse))
    // Track rails
    drawLine(secondary.copy(alpha = 0.8f), Offset(s * 0.34f, s * 0.70f), Offset(s * 0.18f, s * 0.88f), stroke * 0.85f, StrokeCap.Round)
    drawLine(secondary.copy(alpha = 0.8f), Offset(s * 0.66f, s * 0.70f), Offset(s * 0.82f, s * 0.88f), stroke * 0.85f, StrokeCap.Round)
}

private fun DrawScope.drawVinylIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    drawCircle(primary.copy(alpha = 0.18f), s * 0.38f, center)
    drawCircle(secondary.copy(alpha = 0.85f), s * 0.38f, center, style = Stroke(stroke * 0.9f))
    drawCircle(primary.copy(alpha = 0.55f), s * 0.26f, center, style = Stroke(stroke * 0.55f))
    drawCircle(primary, s * 0.12f, center)
    drawCircle(Color(0xFF0B1014), s * 0.038f, center)
    // Tonearm needle
    val swing = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.02f else 0f
    drawLine(secondary, Offset(s * 0.84f, s * 0.22f), Offset(s * 0.66f + swing, s * 0.54f), stroke * 0.9f, StrokeCap.Round)
}

private fun DrawScope.drawSpaceIcon(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val pulse = if (anim) 0.6f + 0.4f * sin(phase * 2f * PI).toFloat() else 0.9f
    drawCircle(primary.copy(alpha = 0.24f), s * 0.22f, center)
    drawCircle(primary, s * 0.22f, center, style = Stroke(stroke))
    // Orbit ring
    drawArc(secondary.copy(alpha = 0.85f), -20f, 220f, false, Offset(s * 0.10f, s * 0.36f), Size(s * 0.80f, s * 0.28f), style = Stroke(stroke * 0.8f, cap = StrokeCap.Round))
    drawStar(Offset(s * 0.22f, s * 0.24f), s * 0.055f, secondary.copy(alpha = pulse), stroke * 0.6f)
    drawStar(Offset(s * 0.80f, s * 0.72f), s * 0.045f, primary.copy(alpha = pulse), stroke * 0.55f)
}

private fun DrawScope.drawYogaLotus(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val bloom = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.025f else 0f
    // Outer petals
    val leftPetal = Path().apply {
        moveTo(s * 0.50f, s * 0.76f)
        cubicTo(s * 0.22f, s * 0.72f, s * 0.12f - bloom, s * 0.46f, s * 0.28f, s * 0.36f)
        cubicTo(s * 0.38f, s * 0.44f, s * 0.46f, s * 0.60f, s * 0.50f, s * 0.76f)
        close()
    }
    val rightPetal = Path().apply {
        moveTo(s * 0.50f, s * 0.76f)
        cubicTo(s * 0.78f, s * 0.72f, s * 0.88f + bloom, s * 0.46f, s * 0.72f, s * 0.36f)
        cubicTo(s * 0.62f, s * 0.44f, s * 0.54f, s * 0.60f, s * 0.50f, s * 0.76f)
        close()
    }
    val centerPetal = Path().apply {
        moveTo(s * 0.50f, s * 0.76f)
        cubicTo(s * 0.32f, s * 0.56f, s * 0.36f, s * 0.28f, s * 0.50f, s * 0.16f - bloom * 0.6f)
        cubicTo(s * 0.64f, s * 0.28f, s * 0.68f, s * 0.56f, s * 0.50f, s * 0.76f)
        close()
    }
    drawPath(leftPetal, primary.copy(alpha = 0.22f))
    drawPath(rightPetal, primary.copy(alpha = 0.22f))
    drawPath(centerPetal, secondary.copy(alpha = 0.24f))
    drawPath(leftPetal, primary, style = Stroke(stroke * 0.88f, join = StrokeJoin.Round))
    drawPath(rightPetal, primary, style = Stroke(stroke * 0.88f, join = StrokeJoin.Round))
    drawPath(centerPetal, secondary, style = Stroke(stroke, join = StrokeJoin.Round))
    drawLine(primary.copy(alpha = 0.75f), Offset(s * 0.24f, s * 0.82f), Offset(s * 0.76f, s * 0.82f), stroke * 0.7f, StrokeCap.Round)
}

private fun DrawScope.drawAmbientPad(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val breath = if (anim) sin(phase * 2f * PI).toFloat() * s * 0.03f else 0f
    drawCircle(primary.copy(alpha = 0.18f), s * 0.38f + breath, center)
    drawCircle(primary.copy(alpha = 0.75f), s * 0.38f + breath, center, style = Stroke(stroke * 0.75f))
    drawCircle(secondary.copy(alpha = 0.75f), s * 0.25f - breath * 0.6f, center, style = Stroke(stroke * 0.85f))
    val wave = Path().apply {
        moveTo(s * 0.14f, s * 0.50f)
        cubicTo(s * 0.32f, s * 0.28f - breath * 1.8f, s * 0.68f, s * 0.72f + breath * 1.8f, s * 0.86f, s * 0.50f)
    }
    drawPath(wave, secondary, style = Stroke(stroke, cap = StrokeCap.Round))
}

private fun DrawScope.drawSingingBowl(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    val expand = if (anim) phase * s * 0.08f else 0f
    val arcAlpha = if (anim) (1f - phase).coerceIn(0.25f, 0.9f) else 0.75f
    drawArc(primary.copy(alpha = arcAlpha), 215f, 110f, false, Offset(s * 0.28f - expand * 0.5f, s * 0.14f - expand * 0.5f), Size(s * 0.44f + expand, s * 0.32f + expand), style = Stroke(stroke * 0.75f, cap = StrokeCap.Round))
    val bowl = Path().apply {
        moveTo(s * 0.16f, s * 0.48f); lineTo(s * 0.84f, s * 0.48f)
        cubicTo(s * 0.86f, s * 0.78f, s * 0.68f, s * 0.84f, s * 0.50f, s * 0.84f)
        cubicTo(s * 0.32f, s * 0.84f, s * 0.14f, s * 0.78f, s * 0.16f, s * 0.48f); close()
    }
    drawPath(bowl, primary.copy(alpha = 0.24f))
    drawPath(bowl, primary, style = Stroke(stroke, join = StrokeJoin.Round))
    drawLine(secondary, Offset(s * 0.62f, s * 0.46f), Offset(s * 0.86f, s * 0.24f), stroke, StrokeCap.Round)
}

private fun DrawScope.drawNightChimes(s: Float, stroke: Float, primary: Color, secondary: Color, phase: Float, anim: Boolean) {
    drawLine(secondary, Offset(s * 0.20f, s * 0.20f), Offset(s * 0.80f, s * 0.20f), stroke, StrokeCap.Round)
    val xs = floatArrayOf(0.28f, 0.42f, 0.56f, 0.70f)
    val lens = floatArrayOf(0.36f, 0.52f, 0.44f, 0.60f)
    for (i in xs.indices) {
        val sway = if (anim) sin(phase * 2f * PI + i * 0.9).toFloat() * s * 0.03f else 0f
        drawLine(if (i % 2 == 0) primary else secondary, Offset(s * xs[i], s * 0.26f), Offset(s * xs[i] + sway, s * (0.26f + lens[i])), stroke * 1.15f, StrokeCap.Round)
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color, strokeWidth: Float) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius); lineTo(center.x, center.y + radius)
        moveTo(center.x - radius, center.y); lineTo(center.x + radius, center.y)
    }
    drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round))
    drawCircle(color, radius * 0.22f, center)
}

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
            animationSpec = infiniteRepeatable(animation = tween(1400, easing = LinearEasing), repeatMode = RepeatMode.Restart),
            label = "eq_phase"
        )
        p
    } else 0f

    Canvas(modifier = modifier.size(width = 22.dp, height = height)) {
        val count = 4
        val barW = size.width / (count * 2f - 1f)
        for (i in 0 until count) {
            val hFrac = if (isPlaying) 0.35f + 0.60f * (0.5f + 0.5f * cos(phase + i * 1.4f)) else 0.28f + (i % 2) * 0.16f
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
