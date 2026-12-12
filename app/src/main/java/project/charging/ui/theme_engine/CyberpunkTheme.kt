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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun CyberpunkTheme(
    modifier: Modifier = Modifier,
    batteryLevel: Int = 85,
    isCharging: Boolean = true,
    stage: ChargingStage = ChargingStage.STAGE_4_ACTIVE_CHARGING
) {
    val transition = rememberInfiniteTransition(label = "cyberpunk_anim")
    val scanlineY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "scan_y"
    )
    val neonPulse by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(750, easing = LinearEasing), RepeatMode.Reverse),
        label = "neon_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)

        // 1. Dark Cyberpunk Matrix Background
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF03071E), Color(0xFF1F0038), Color(0xFF050014), Color(0xFF000000))
            )
        )

        // 2. Perspective Neon Grid Lines
        val numCols = 10
        val colWidth = size.width / numCols
        for (i in 0..numCols) {
            val x = i * colWidth
            drawLine(
                color = Color(0xFF00F5FF).copy(alpha = 0.18f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 2f
            )
        }

        val numRows = 18
        val rowHeight = size.height / numRows
        for (j in 0..numRows) {
            val y = j * rowHeight
            drawLine(
                color = Color(0xFFFF007F).copy(alpha = 0.18f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 2f
            )
        }

        // 3. Central Hexagonal Cyber Core Bracket
        val hexSize = size.width.coerceAtMost(size.height) * 0.35f
        drawArc(
            color = Color(0xFF00F5FF).copy(alpha = 0.85f * neonPulse),
            startAngle = 45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(center.x - hexSize, center.y - hexSize),
            size = Size(hexSize * 2, hexSize * 2),
            style = Stroke(width = 8f, cap = StrokeCap.Square)
        )
        drawArc(
            color = Color(0xFFFF007F).copy(alpha = 0.85f * neonPulse),
            startAngle = 225f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(center.x - hexSize, center.y - hexSize),
            size = Size(hexSize * 2, hexSize * 2),
            style = Stroke(width = 8f, cap = StrokeCap.Square)
        )

        // 4. Moving Laser Scanline Beam
        val currentScanY = scanlineY * size.height
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color(0xFF00F5FF), Color(0xFFFF007F), Color.Transparent)
            ),
            start = Offset(0f, currentScanY),
            end = Offset(size.width, currentScanY),
            strokeWidth = 8f
        )
    }
}