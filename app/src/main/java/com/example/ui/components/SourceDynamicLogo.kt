package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.model.Source
import com.example.ui.theme.BablaCrimson
import com.example.ui.theme.BablaEmerald
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaObsidianDeep
import com.example.ui.theme.BablaSurfaceElevated
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SourceDynamicLogo(
    source: Source,
    modifier: Modifier = Modifier
) {
    when (source.id) {
        "builtin-sanaz" -> SanazDynamicLogo(modifier = modifier)
        "builtin-kurdish" -> KurdishTvDynamicLogo(modifier = modifier)
        else -> CustomSourceEmblem(
            isXtream = source is Source.Xtream,
            label = source.name,
            modifier = modifier
        )
    }
}

@Composable
fun SanazDynamicLogo(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "sanaz_logo_anim")
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sanaz_orbit"
    )
    val driftPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sanaz_aurora_drift"
    )
    val shimmerShift by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sanaz_shimmer"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sanaz_pulse"
    )

    val cyanGlow = Color(0xFF38BDF8)
    val violetNeon = Color(0xFFC084FC)
    val roseGold = Color(0xFFF472B6)

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .semantics { contentDescription = "SANAZ" }
    ) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h * 0.42f
        val corner = (s * 0.16f).coerceAtLeast(6f)

        run {
            // Rich luxury cinema-aurora backdrop
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF071124),
                        Color(0xFF111C3D),
                        Color(0xFF1A1038)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )

            // Softly drifting dual aurora bokeh orbs
            val orb1Center = Offset(
                x = cx - w * 0.22f + (w * 0.08f * cos(driftPhase)),
                y = cy - h * 0.12f + (h * 0.08f * sin(driftPhase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        cyanGlow.copy(alpha = 0.34f * pulse),
                        cyanGlow.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = orb1Center,
                    radius = maxOf(w, h) * 0.55f
                ),
                radius = maxOf(w, h) * 0.55f,
                center = orb1Center
            )

            val orb2Center = Offset(
                x = cx + w * 0.24f - (w * 0.08f * cos(driftPhase)),
                y = cy + h * 0.10f - (h * 0.06f * sin(driftPhase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        violetNeon.copy(alpha = 0.30f * pulse),
                        roseGold.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = orb2Center,
                    radius = maxOf(w, h) * 0.50f
                ),
                radius = maxOf(w, h) * 0.50f,
                center = orb2Center
            )

            // Sweeping diagonal glass highlight ribbon
            val beamX = w * shimmerShift
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.15f),
                        cyanGlow.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    start = Offset(beamX - w * 0.22f, 0f),
                    end = Offset(beamX + w * 0.22f, h)
                ),
                start = Offset(beamX - w * 0.18f, -h * 0.1f),
                end = Offset(beamX + w * 0.05f, h * 1.1f),
                strokeWidth = w * 0.22f
            )

            // Outer graceful orbital track + glowing comet satellites
            val outerR = s * 0.33f
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = outerR,
                center = Offset(cx, cy),
                style = Stroke(width = (s * 0.016f).coerceAtLeast(1f))
            )
            rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            cyanGlow.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.95f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy)
                    ),
                    radius = outerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = (s * 0.028f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
                drawCircle(
                    color = Color.White,
                    radius = (s * 0.030f).coerceAtLeast(1.8f),
                    center = Offset(cx, cy - outerR)
                )
            }

            // Counter-rotating inner gold-violet orbital halo
            val innerOrbitR = s * 0.255f
            rotate(degrees = -orbitAngle * 1.3f, pivot = Offset(cx, cy)) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            BablaGold.copy(alpha = 0.80f),
                            roseGold.copy(alpha = 0.60f),
                            Color.Transparent,
                            Color.Transparent
                        ),
                        center = Offset(cx, cy)
                    ),
                    radius = innerOrbitR,
                    center = Offset(cx, cy),
                    style = Stroke(width = (s * 0.024f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                )
            }

            // Symmetrical glowing horizon sound-wave arcs flanking the center lens
            val wingSpread = s * 0.38f
            for (side in listOf(-1f, 1f)) {
                for (wave in 0..2) {
                    val dist = wingSpread + wave * s * 0.075f
                    val waveAlpha = (0.72f - wave * 0.2f) * (0.65f + 0.35f * sin(driftPhase + wave * 1.1f))
                    val arcH = s * (0.20f - wave * 0.035f)
                    val ax = cx + side * dist
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                if (side < 0) cyanGlow.copy(alpha = waveAlpha) else violetNeon.copy(alpha = waveAlpha),
                                Color.Transparent
                            ),
                            startY = cy - arcH,
                            endY = cy + arcH
                        ),
                        start = Offset(ax, cy - arcH),
                        end = Offset(ax, cy + arcH),
                        strokeWidth = (s * 0.028f).coerceAtLeast(1.4f),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Frosted central cinema-lens medallion
            val medalR = s * 0.21f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1F2D5A),
                        Color(0xFF0E1633)
                    ),
                    center = Offset(cx - medalR * 0.25f, cy - medalR * 0.25f),
                    radius = medalR * 1.4f
                ),
                radius = medalR,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        cyanGlow.copy(alpha = 0.5f),
                        violetNeon.copy(alpha = 0.45f)
                    ),
                    start = Offset(cx - medalR, cy - medalR),
                    end = Offset(cx + medalR, cy + medalR)
                ),
                radius = medalR,
                center = Offset(cx, cy),
                style = Stroke(width = (s * 0.022f).coerceAtLeast(1.1f))
            )

            // Crisp luminous Play triangle inside medallion
            val triR = s * 0.105f
            val playPath = Path().apply {
                moveTo(cx - triR * 0.38f, cy - triR * 0.68f)
                lineTo(cx + triR * 0.84f, cy)
                lineTo(cx - triR * 0.38f, cy + triR * 0.68f)
                close()
            }
            drawPath(
                path = playPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        cyanGlow,
                        BablaGold
                    ),
                    start = Offset(cx - triR, cy - triR),
                    end = Offset(cx + triR, cy + triR)
                )
            )
        }

        // Perfectly aligned shimmering rectangular border (never rotated out of bounds)
        val borderStroke = (s * 0.030f).coerceIn(1.5f, 3.5f)
        val borderShift = w * shimmerShift
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    cyanGlow.copy(alpha = 0.72f),
                    Color.White.copy(alpha = 0.90f),
                    violetNeon.copy(alpha = 0.78f),
                    BablaGold.copy(alpha = 0.75f),
                    cyanGlow.copy(alpha = 0.72f)
                ),
                start = Offset(borderShift - w * 0.6f, 0f),
                end = Offset(borderShift + w * 0.6f, h)
            ),
            topLeft = Offset(borderStroke / 2f, borderStroke / 2f),
            size = Size(w - borderStroke, h - borderStroke),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = borderStroke)
        )
    }
}

@Composable
fun KurdishTvDynamicLogo(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "kurdish_tv_logo_anim")
    val sunRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kurdish_sun_spin"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kurdish_sun_glow"
    )
    val shimmerShift by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kurdish_shimmer"
    )

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .semantics { contentDescription = "Kurdish TV" }
    ) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val cx = w / 2f
        val cy = h * 0.46f
        val corner = (s * 0.14f).coerceAtLeast(6f)

        run {
            // Full-width vibrant horizontal tricolor bands inside the rectangle
            val bandH = h / 3f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFC81E2B), Color(0xFFEF2B39), Color(0xFFB71C1C))
                ),
                topLeft = Offset(0f, 0f),
                size = Size(w, bandH + 1f)
            )
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFEEF2F7), Color(0xFFFFFFFF), Color(0xFFE9EFF6))
                ),
                topLeft = Offset(0f, bandH),
                size = Size(w, bandH + 1f)
            )
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF197A3A), Color(0xFF279A4B), Color(0xFF156330))
                ),
                topLeft = Offset(0f, bandH * 2f),
                size = Size(w, bandH + 2f)
            )

            // Dynamic light sheen sweep across the rectangular crest
            val beamX = w * shimmerShift
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    start = Offset(beamX - w * 0.2f, 0f),
                    end = Offset(beamX + w * 0.2f, h)
                ),
                start = Offset(beamX - w * 0.18f, -h * 0.1f),
                end = Offset(beamX + w * 0.05f, h * 1.1f),
                strokeWidth = w * 0.2f
            )

            // Subtle vignette so edges frame the sun cleanly
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.12f),
                        Color.Black.copy(alpha = 0.06f),
                        Color.Black.copy(alpha = 0.42f)
                    ),
                    center = Offset(cx, cy),
                    radius = maxOf(w, h) * 0.72f
                )
            )

            // Pulsing golden halo behind the 21-ray sun
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD83B).copy(alpha = 0.72f * glowPulse),
                        Color(0xFFFF9800).copy(alpha = 0.22f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = s * 0.36f
                ),
                radius = s * 0.36f,
                center = Offset(cx, cy)
            )

            // Slowly rotating 21-ray Kurdish golden sun
            rotate(degrees = sunRotation, pivot = Offset(cx, cy)) {
                draw21RaySun(
                    center = Offset(cx, cy),
                    outerRadius = s * 0.29f,
                    innerRadius = s * 0.14f
                )
            }
        }

        // Crisp bevelled tricolor-gold metallic rectangular border
        val borderStroke = (s * 0.032f).coerceIn(1.5f, 4f)
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFEF2B39).copy(alpha = 0.92f),
                    BablaGold,
                    BablaEmerald.copy(alpha = 0.95f)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            topLeft = Offset(borderStroke / 2f, borderStroke / 2f),
            size = Size(w - borderStroke, h - borderStroke),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = borderStroke)
        )
    }
}

@Composable
private fun CustomSourceEmblem(
    isXtream: Boolean,
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        BablaSurfaceElevated,
                        BablaObsidianDeep
                    )
                )
            )
            .border(
                width = 1.dp,
                color = BablaGold.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp)
            )
    ) {
        Icon(
            imageVector = if (isXtream) Icons.Filled.LiveTv else Icons.AutoMirrored.Filled.List,
            contentDescription = label,
            tint = BablaGold,
            modifier = Modifier.fillMaxSize(0.56f)
        )
    }
}

private fun DrawScope.draw21RaySun(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float
) {
    val rays = 21
    val sunPath = Path()
    for (i in 0 until rays * 2) {
        val angle = (i * PI / rays) - PI / 2.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) sunPath.moveTo(x, y) else sunPath.lineTo(x, y)
    }
    sunPath.close()

    drawPath(
        path = sunPath,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF59D),
                Color(0xFFFECC00),
                Color(0xFFFF9800)
            ),
            center = center,
            radius = outerRadius
        )
    )
    drawCircle(
        color = Color(0xFFFFF8C5),
        radius = innerRadius * 0.62f,
        center = center
    )
}
