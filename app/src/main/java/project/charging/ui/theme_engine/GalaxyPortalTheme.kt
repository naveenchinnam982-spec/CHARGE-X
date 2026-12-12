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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarParticle(
    val distance: Float,
    val angleOffset: Float,
    val radius: Float,
    val alpha: Float,
    val color: Color
)

@Composable
fun GalaxyPortalTheme(
    modifier: Modifier = Modifier,
    batteryLevel: Int = 85,
    isCharging: Boolean = true,
    stage: ChargingStage = ChargingStage.STAGE_4_ACTIVE_CHARGING
) {
    val transition = rememberInfiniteTransition(label = "galaxy_anim")
    val galaxyRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
        label = "galaxy_rot"
    )
    val portalPulse by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "portal_pulse"
    )

    val stars = remember {
        val rand = Random(123)
        List(75) {
            StarParticle(
                distance = rand.nextFloat(),
                angleOffset = rand.nextFloat() * 360f,
                radius = rand.nextFloat() * 4.5f + 1.5f,
                alpha = rand.nextFloat() * 0.7f + 0.3f,
                color = listOf(Color(0xFFE0AAFF), Color(0xFFC77DFF), Color(0xFF7B2CBF), Color(0xFF4895EF), Color.White).random(rand)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.width.coerceAtMost(size.height) * 0.42f

        // 1. Cosmic Deep Space Nebula Background
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF3C096C),
                    Color(0xFF1A002C),
                    Color(0xFF0D001A),
                    Color(0xFF000000)
                ),
                center = center,
                radius = maxRadius * 2.5f
            )
        )

        // 2. Swirling Galaxy Center Portal
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE0AAFF).copy(alpha = 0.95f * portalPulse),
                    Color(0xFF9D4EDD).copy(alpha = 0.6f * portalPulse),
                    Color(0xFF3C096C).copy(alpha = 0.2f),
                    Color.Transparent
                ),
                center = center,
                radius = maxRadius * 0.75f
            ),
            radius = maxRadius * 0.75f,
            center = center
        )

        // 3. Orbiting Celestial Ring
        rotate(galaxyRotation * -0.5f, pivot = center) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color(0xFFE0AAFF), Color(0xFF7B2CBF), Color(0xFF4895EF), Color(0xFFE0AAFF)),
                    center = center
                ),
                startAngle = 0f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(center.x - maxRadius * 0.8f, center.y - maxRadius * 0.8f),
                size = Size(maxRadius * 1.6f, maxRadius * 1.6f),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
        }

        // 4. Rotating Star Field & Cosmic Spiral Arms
        rotate(galaxyRotation, pivot = center) {
            stars.forEach { star ->
                val r = star.distance * maxRadius * 1.2f
                val currentAngle = (star.angleOffset) * Math.PI / 180.0
                val px = center.x + r * cos(currentAngle).toFloat()
                val py = center.y + r * sin(currentAngle).toFloat()

                drawCircle(
                    color = star.color.copy(alpha = star.alpha * portalPulse),
                    radius = star.radius,
                    center = Offset(px, py)
                )
            }
        }
    }
}