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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun HolographicTheme(
    modifier: Modifier = Modifier,
    batteryLevel: Int = 85,
    isCharging: Boolean = true,
    stage: ChargingStage = ChargingStage.STAGE_4_ACTIVE_CHARGING
) {
    val transition = rememberInfiniteTransition(label = "holographic_anim")
    val laserY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "laser_y"
    )
    val holoPulse by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Reverse),
        label = "holo_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)

        // 1. Holographic Dark Cyan Background
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF003844), Color(0xFF001F27), Color(0xFF000F14), Color(0xFF000508)),
                center = center,
                radius = size.width * 0.85f
            )
        )

        // 2. Holographic Projection Grid
        val gridStep = 40f
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = Color(0xFF80FFF9).copy(alpha = 0.09f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.5f
            )
            x += gridStep
        }
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color(0xFF80FFF9).copy(alpha = 0.09f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5f
            )
            y += gridStep
        }

        // 3. Holographic Battery Glass Shell
        val batWidth = size.width.coerceAtMost(size.height) * 0.48f
        val batHeight = batWidth * 1.6f
        val topLeft = Offset(center.x - batWidth / 2f, center.y - batHeight / 2f)

        drawRoundRect(
            color = Color(0xFF80FFF9).copy(alpha = 0.55f * holoPulse),
            topLeft = topLeft,
            size = Size(batWidth, batHeight),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 7f)
        )

        // Fill indicator bar based on battery level
        val fillPct = (batteryLevel / 100f).coerceIn(0.05f, 0.98f)
        val fillHeight = batHeight * fillPct
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF80FFF9), Color(0xFF0077B6))
            ),
            topLeft = Offset(topLeft.x + 8f, (topLeft.y + batHeight) - fillHeight + 8f),
            size = Size(batWidth - 16f, fillHeight - 16f),
            cornerRadius = CornerRadius(16f, 16f)
        )

        // 4. Sweeping Holographic Laser Scanner
        val currentLaserY = topLeft.y + laserY * batHeight
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color(0xFF80FFF9), Color.White, Color(0xFF80FFF9), Color.Transparent)
            ),
            start = Offset(topLeft.x - 20f, currentLaserY),
            end = Offset(topLeft.x + batWidth + 20f, currentLaserY),
            strokeWidth = 8f,
            cap = StrokeCap.Round
        )
    }
}