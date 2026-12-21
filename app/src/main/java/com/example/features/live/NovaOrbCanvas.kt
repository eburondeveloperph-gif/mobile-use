package com.example.features.live

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.common.ConnectionState
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarFuchsia
import com.example.ui.theme.SolarMagenta
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.SolarOrangeBright
import com.example.ui.theme.SolarOrangeGlow
import com.example.ui.theme.SolarRose
import com.example.ui.theme.VoidObsidian
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-fidelity animated Solar Sunset Orb with orbital ring and satellite dot,
 * matching the user's icon and design aesthetic.
 */
@Composable
fun NovaOrbCanvas(
    state: ConnectionState,
    amplitude: Float,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
) {
    val infinite = rememberInfiniteTransition(label = "solar_orb")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4800, easing = LinearEasing)),
        label = "orbit_phase"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_breathe"
    )
    val smoothAmp by animateFloatAsState(
        targetValue = amplitude.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 320f, dampingRatio = 0.65f),
        label = "orb_amp"
    )

    // Palette states matching the warm solar theme
    val (primaryColor, glowColor, secondaryColor) = when (state) {
        ConnectionState.SPEAKING -> Triple(SolarOrangeBright, SolarOrangeGlow, SolarMagenta)
        ConnectionState.LISTENING -> Triple(SolarOrange, SolarAmber, SolarFuchsia)
        ConnectionState.PROCESSING, ConnectionState.EXECUTING_TOOL -> Triple(SolarAmber, SolarOrange, SolarFuchsia)
        ConnectionState.CONNECTING, ConnectionState.RECONNECTING -> Triple(SolarAmber, SolarOrangeGlow, SolarMagenta)
        ConnectionState.ERROR -> Triple(SolarRose, Color(0xFFFB7185), SolarMagenta)
        else -> Triple(SolarOrange, SolarOrangeGlow, SolarMagenta)
    }

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val baseRadius = (this.size.minDimension / 2f) * 0.52f
        val dynamicScale = breathe + smoothAmp * 0.22f
        val r = baseRadius * dynamicScale

        // 1. Soft atmospheric outer radiance
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.32f + smoothAmp * 0.35f),
                    secondaryColor.copy(alpha = 0.18f + smoothAmp * 0.20f),
                    Color.Transparent
                ),
                center = center,
                radius = r * 2.3f
            ),
            radius = r * 2.3f,
            center = center
        )

        // 2. Reactive soundwave ripples when speaking or listening
        if (smoothAmp > 0.05f) {
            for (ring in 1..2) {
                val ringRadius = r * (1.18f + ring * 0.15f) + sin(phase * 2f + ring) * (4f + smoothAmp * 14f)
                drawCircle(
                    color = primaryColor.copy(alpha = (0.28f - ring * 0.10f).coerceAtLeast(0.04f)),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // 3. Orbital Track (Curved ring with gap as seen in icon)
        val orbitRadius = r * 1.34f
        val orbitRect = Size(orbitRadius * 2f, orbitRadius * 2f)
        val orbitTopLeft = Offset(center.x - orbitRadius, center.y - orbitRadius)
        val orbitRotation = Math.toDegrees(phase.toDouble()).toFloat()

        // Main orbital arc (approx 310 degrees with gap for satellite dot)
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(
                    SolarOrangeBright,
                    SolarAmber,
                    SolarMagenta,
                    SolarFuchsia,
                    SolarOrangeBright
                ),
                center = center
            ),
            startAngle = orbitRotation - 50f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = orbitTopLeft,
            size = orbitRect,
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Orbiting satellite dot
        val dotAngle = phase + 4.95f // sits neatly just off the gap opening
        val dotCenter = Offset(
            center.x + cos(dotAngle) * orbitRadius,
            center.y + sin(dotAngle) * orbitRadius
        )
        // Dot halo
        drawCircle(
            color = SolarOrangeGlow.copy(alpha = 0.45f),
            radius = 6.dp.toPx(),
            center = dotCenter
        )
        // Dot core
        drawCircle(
            color = SolarOrangeBright,
            radius = 3.6.dp.toPx(),
            center = dotCenter
        )

        // 4. Core Solar Orb Sphere
        // Base dark cosmic sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF26121F), VoidObsidian),
                center = center,
                radius = r
            ),
            radius = r,
            center = center
        )

        // Rich Solar Sunset Gradient (Orange -> Hot Pink -> Magenta)
        val focalOffset = Offset(
            center.x - r * 0.22f + cos(phase * 0.8f) * r * 0.08f,
            center.y - r * 0.24f + sin(phase * 0.8f) * r * 0.08f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFFFFF2DC),      // Hot golden white specular center
                    0.25f to SolarOrangeBright,       // Vibrant sunset orange
                    0.55f to Color(0xFFFF5238),       // Deep sunset coral
                    0.82f to SolarMagenta,            // Radiant fuchsia / magenta
                    1.00f to Color(0xFF6B1780)        // Deep violet rim
                ),
                center = focalOffset,
                radius = r * 1.05f
            ),
            radius = r,
            center = center
        )

        // Inner glowing highlights
        val innerGlow1 = Offset(center.x - r * 0.20f, center.y - r * 0.22f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.70f), Color.Transparent),
                center = innerGlow1,
                radius = r * 0.42f
            ),
            radius = r * 0.42f,
            center = innerGlow1
        )

        // Specular outer rim ring
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    SolarOrangeBright.copy(alpha = 0.75f),
                    SolarMagenta.copy(alpha = 0.50f),
                    Color.Transparent
                )
            ),
            radius = r,
            center = center,
            style = Stroke(width = 1.8.dp.toPx())
        )
    }
}
