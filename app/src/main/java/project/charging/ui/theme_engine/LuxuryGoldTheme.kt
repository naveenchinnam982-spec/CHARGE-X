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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

private data class GoldEmber(
    val xRatio: Float,
    val initialYRatio: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float
)

@Composable
fun LuxuryGoldTheme(
    modifier: Modifier = Modifier,
    batteryLevel: Int = 85,
    isCharging: Boolean = true,
    stage: ChargingStage = ChargingStage.STAGE_4_ACTIVE_CHARGING
) {
    val transition = rememberInfiniteTransition(label = "luxury_gold_anim")
    val goldRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "gold_rot"
    )
    val floatProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart),
        label = "float_prog"
    )
    val goldPulse by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "gold_pulse"
    )

    val embers = remember {
        val rand = Random(456)
        List(50) {
            GoldEmber(
                xRatio = rand.nextFloat(),
                initialYRatio = rand.nextFloat(),
                radius = rand.nextFloat() * 4.5f + 2f,
                speed = rand.nextFloat() * 0.45f + 0.2f,
                alpha = rand.nextFloat() * 0.7f + 0.3f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.width.coerceAtMost(size.height) * 0.36f

        // 1. Pitch Obsidian & Gold Gradient Background
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF332400),
                    Color(0xFF1A1200),
                    Color(0xFF080500),
                    Color(0xFF000000)
                ),
                center = center,
                radius = outerRadius * 2.5f
            )
        )

        // 2. Central Gold Glow Aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD700).copy(alpha = 0.7f * goldPulse),
                    Color(0xFFFFA000).copy(alpha = 0.35f * goldPulse),
                    Color.Transparent
                ),
                center = center,
                radius = outerRadius * 0.85f
            ),
            radius = outerRadius * 0.85f,
            center = center
        )

        // 3. Rotating Metallic Golden Rings
        rotate(goldRotation, pivot = center) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color(0xFFFFD700), Color(0xFFFFA000), Color(0xFFFFF8DC), Color(0xFFFFD700)),
                    center = center
                ),
                startAngle = 0f,
                sweepAngle = 310f,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2, outerRadius * 2),
                style = Stroke(width = 12f, cap = StrokeCap.Round)
            )
        }

        // 100% Completion Golden Explosion Overlay
        if (stage == ChargingStage.STAGE_5_FULLY_CHARGED || batteryLevel >= 100) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD700).copy(alpha = 0.8f * goldPulse), Color.Transparent),
                    center = center,
                    radius = outerRadius * 2.2f
                ),
                radius = outerRadius * 2.2f,
                center = center
            )
        }

        // 4. Rising Gold Embers
        embers.forEach { ember ->
            val px = ember.xRatio * size.width
            val totalY = (ember.initialYRatio - (floatProgress * ember.speed)) % 1.0f
            val adjustedY = if (totalY < 0) totalY + 1.0f else totalY
            val py = adjustedY * size.height

            drawCircle(
                color = Color(0xFFFFD700).copy(alpha = ember.alpha * goldPulse),
                radius = ember.radius,
                center = Offset(px, py)
            )
        }
    }
}