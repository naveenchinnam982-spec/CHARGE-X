package project.charging.ui.theme_engine

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.sin
import kotlin.random.Random

private data class EnergyBubble(
    val xRatio: Float,
    val initialYRatio: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float
)

@Composable
fun LiquidEnergyTheme(
    modifier: Modifier = Modifier,
    batteryLevel: Int = 85,
    isCharging: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "liquid_3d_anim")

    val wave1Offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "w1_offset"
    )
    val wave2Offset by transition.animateFloat(
        initialValue = 2f * Math.PI.toFloat(),
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "w2_offset"
    )
    val bubbleProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3500, easing = LinearEasing), RepeatMode.Restart),
        label = "bub_prog"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    val bubbles = remember {
        val rand = Random(999)
        List(35) {
            EnergyBubble(
                xRatio = rand.nextFloat(),
                initialYRatio = rand.nextFloat(),
                radius = rand.nextFloat() * 5f + 2.5f,
                speed = rand.nextFloat() * 0.4f + 0.2f,
                alpha = rand.nextFloat() * 0.6f + 0.4f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)

        // 1. Deep Oceanic Glow Background
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF003844), Color(0xFF001F27), Color(0xFF000F14), Color(0xFF000000)),
                center = center,
                radius = size.width * 0.9f
            )
        )

        // 2. Battery Container Geometry (Transparent 3D Casing)
        val batWidth = size.width.coerceAtMost(size.height) * 0.48f
        val batHeight = batWidth * 1.6f
        val topLeft = Offset(center.x - batWidth / 2f, center.y - batHeight / 2f)

        // Metallic Top Terminal Cap
        val capWidth = batWidth * 0.35f
        val capHeight = 18f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF80FFF9), Color(0xFF00F5FF), Color(0xFF80FFF9))
            ),
            topLeft = Offset(center.x - capWidth / 2f, topLeft.y - capHeight),
            size = Size(capWidth, capHeight),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Glass Battery Outer Shell
        drawRoundRect(
            color = Color(0xFF80FFF9).copy(alpha = 0.4f * glowPulse),
            topLeft = topLeft,
            size = Size(batWidth, batHeight),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 8f)
        )

        // Glass Inner Reflection Line
        drawLine(
            color = Color.White.copy(alpha = 0.3f),
            start = Offset(topLeft.x + 12f, topLeft.y + 20f),
            end = Offset(topLeft.x + 12f, topLeft.y + batHeight - 20f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )

        // 3. Fluid Wave Fill Calculation (Percentage-dependent)
        val fillPct = (batteryLevel / 100f).coerceIn(0.04f, 0.98f)
        val fillHeight = batHeight * fillPct
        val liquidSurfaceY = (topLeft.y + batHeight) - fillHeight

        // Secondary Background Liquid Wave (Darker Teal)
        val wave2Path = Path()
        wave2Path.moveTo(topLeft.x, topLeft.y + batHeight)
        var x = topLeft.x
        val step = 8f
        while (x <= topLeft.x + batWidth) {
            val relX = x - topLeft.x
            val y = liquidSurfaceY + sin(relX * 0.04f + wave2Offset) * 10f
            wave2Path.lineTo(x, y)
            x += step
        }
        wave2Path.lineTo(topLeft.x + batWidth, topLeft.y + batHeight)
        wave2Path.close()

        drawPath(
            path = wave2Path,
            color = Color(0xFF0077B6).copy(alpha = 0.6f)
        )

        // Primary Foreground Liquid Wave (Bright Glowing Cyan)
        val wave1Path = Path()
        wave1Path.moveTo(topLeft.x, topLeft.y + batHeight)
        x = topLeft.x
        while (x <= topLeft.x + batWidth) {
            val relX = x - topLeft.x
            val y = liquidSurfaceY + sin(relX * 0.05f + wave1Offset) * 12f
            wave1Path.lineTo(x, y)
            x += step
        }
        wave1Path.lineTo(topLeft.x + batWidth, topLeft.y + batHeight)
        wave1Path.close()

        drawPath(
            path = wave1Path,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF00F5FF), Color(0xFF0077B6), Color(0xFF03045E)),
                startY = liquidSurfaceY - 12f,
                endY = topLeft.y + batHeight
            )
        )

        // 4. Animated Rising Energy Bubbles
        bubbles.forEach { bubble ->
            val px = topLeft.x + (bubble.xRatio * batWidth)
            val totalY = (bubble.initialYRatio - (bubbleProgress * bubble.speed)) % 1.0f
            val adjustedY = if (totalY < 0) totalY + 1.0f else totalY
            val py = liquidSurfaceY + (adjustedY * fillHeight)

            if (py <= topLeft.y + batHeight && py >= liquidSurfaceY) {
                drawCircle(
                    color = Color.White.copy(alpha = bubble.alpha * glowPulse),
                    radius = bubble.radius,
                    center = Offset(px, py)
                )
            }
        }
    }
}