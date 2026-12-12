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
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ReactorParticle(
    val distance: Float,
    val angle: Float,
    val speed: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun EnergyReactorTheme(
    modifier: Modifier = Modifier,
    batteryLevel: Int = 85,
    isCharging: Boolean = true,
    stage: ChargingStage = ChargingStage.STAGE_4_ACTIVE_CHARGING
) {
    val transition = rememberInfiniteTransition(label = "energy_reactor_anim")

    // Rotation and pulse animations
    val rotationOuter by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart),
        label = "rot_outer"
    )
    val rotationMiddle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing), RepeatMode.Restart),
        label = "rot_middle"
    )
    val rotationInner by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "rot_inner"
    )
    val pulseGlow by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse_glow"
    )
    val particleOrbit by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "particle_orbit"
    )

    val particles = remember {
        val rand = Random(101)
        List(80) {
            ReactorParticle(
                distance = rand.nextFloat(),
                angle = rand.nextFloat() * 360f,
                speed = rand.nextFloat() * 0.5f + 0.2f,
                radius = rand.nextFloat() * 5f + 2f,
                color = listOf(Color(0xFF00F5FF), Color(0xFF0077B6), Color(0xFF7209B7), Color(0xFFE0AAFF), Color.White).random(rand)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.width.coerceAtMost(size.height) * 0.36f
        val middleRadius = outerRadius * 0.75f
        val innerRadius = outerRadius * 0.5f

        // 1. Full AMOLED Black Background
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0D1B2A), Color(0xFF03071E), Color(0xFF000000)),
                center = center,
                radius = outerRadius * 2.5f
            )
        )

        // Scene 1: Dark Awakening - Pulse particle awakening
        if (stage == ChargingStage.STAGE_1_POWER_AWAKENING) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00F5FF).copy(alpha = pulseGlow), Color.Transparent),
                    center = center,
                    radius = innerRadius * pulseGlow
                ),
                radius = innerRadius * pulseGlow,
                center = center
            )
            return@Canvas
        }

        // 2. Central Reactor Core Energy Orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF00F5FF).copy(alpha = 0.95f * pulseGlow),
                    Color(0xFF0077B6).copy(alpha = 0.6f * pulseGlow),
                    Color(0xFF7209B7).copy(alpha = 0.3f),
                    Color.Transparent
                ),
                center = center,
                radius = innerRadius * 0.85f
            ),
            radius = innerRadius * 0.85f,
            center = center
        )

        // 3. 3D Metallic Outer Ring (Clockwise)
        rotate(rotationOuter, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(Color(0xFF00F5FF), Color(0xFF0077B6), Color(0xFF90E0EF), Color(0xFF00F5FF)),
                    center = center
                ),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 14f)
            )
            // Metallic segmented notches
            for (i in 0 until 12) {
                val a = (i * 30) * Math.PI / 180.0
                val p1 = Offset(center.x + (outerRadius - 20f) * cos(a).toFloat(), center.y + (outerRadius - 20f) * sin(a).toFloat())
                val p2 = Offset(center.x + (outerRadius + 20f) * cos(a).toFloat(), center.y + (outerRadius + 20f) * sin(a).toFloat())
                drawLine(color = Color(0xFFE0AAFF), start = p1, end = p2, strokeWidth = 6f)
            }
        }

        // 4. 3D Metallic Middle Ring (Counter Clockwise)
        rotate(rotationMiddle, pivot = center) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color(0xFF7209B7), Color(0xFF00F5FF), Color(0xFF4895EF), Color(0xFF7209B7)),
                    center = center
                ),
                startAngle = 0f,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(center.x - middleRadius, center.y - middleRadius),
                size = Size(middleRadius * 2, middleRadius * 2),
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )
        }

        // 5. 3D Inner Reactor Ring
        rotate(rotationInner, pivot = center) {
            drawArc(
                color = Color(0xFF00F5FF).copy(alpha = 0.9f * pulseGlow),
                startAngle = 45f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                size = Size(innerRadius * 2, innerRadius * 2),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
        }

        // 6. Procedural Branching Electric Lightning Arcs
        val rand = Random(42)
        for (i in 0 until 6) {
            val lightPath = Path()
            val baseAngle = (i * 60 + rotationOuter.toInt()) * Math.PI / 180.0
            val pStart = Offset(center.x + innerRadius * 0.4f * cos(baseAngle).toFloat(), center.y + innerRadius * 0.4f * sin(baseAngle).toFloat())
            val pEnd = Offset(center.x + outerRadius * cos(baseAngle + 0.15).toFloat(), center.y + outerRadius * sin(baseAngle + 0.15).toFloat())

            lightPath.moveTo(pStart.x, pStart.y)
            val midX = (pStart.x + pEnd.x) / 2f + rand.nextInt(-35, 35)
            val midY = (pStart.y + pEnd.y) / 2f + rand.nextInt(-35, 35)
            lightPath.quadraticTo(midX, midY, pEnd.x, pEnd.y)

            drawPath(
                path = lightPath,
                color = Color.White.copy(alpha = 0.75f * pulseGlow),
                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
            )
        }

        // 7. Floating Orbiting Particles
        particles.forEach { pt ->
            val r = pt.distance * outerRadius * 1.3f
            val currentAngle = (pt.angle + (particleOrbit * pt.speed * 360f)) * Math.PI / 180.0
            val px = center.x + r * cos(currentAngle).toFloat()
            val py = center.y + r * sin(currentAngle).toFloat()

            drawCircle(
                color = pt.color.copy(alpha = 0.8f * pulseGlow),
                radius = pt.radius,
                center = Offset(px, py)
            )
        }
    }
}