package project.charging.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import project.charging.ChargeXApplication
import project.charging.data.BatteryInfoRepository
import project.charging.data.ChargeXSettings
import project.charging.sound.SoundManager
import project.charging.ui.theme.ChargingTheme
import project.charging.ui.theme_engine.ChargingStage
import project.charging.ui.theme_engine.ThemeHost
import java.util.Locale

class ChargingActivity : ComponentActivity() {

    private lateinit var batteryRepository: BatteryInfoRepository
    private var hasPlayedFullFanfare = false

    private val dismissReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupWindowFlags()

        batteryRepository = BatteryInfoRepository(this)

        androidx.core.content.ContextCompat.registerReceiver(
            this,
            dismissReceiver,
            IntentFilter(ACTION_DISMISS_CHARGING),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )

        setContent {
            ChargingTheme {
                val settings by ChargeXApplication.instance.preferencesRepository.settingsFlow.collectAsState(initial = ChargeXSettings())
                val batteryState by batteryRepository.batteryState.collectAsState()

                ChargingExperienceScreen(
                    settings = settings,
                    batteryLevel = batteryState.level,
                    isCharging = batteryState.isCharging,
                    plugType = batteryState.plugType,
                    temperatureC = batteryState.temperatureCelsius,
                    voltageVolts = batteryState.voltageVolts,
                    health = batteryState.health,
                    durationSeconds = batteryState.chargingDurationSeconds,
                    watts = batteryState.estimatedWatts,
                    onDismiss = { finish() },
                    onFullCharge = {
                        if (!hasPlayedFullFanfare) {
                            hasPlayedFullFanfare = true
                            SoundManager.playCompleteSound(this, settings)
                        }
                    }
                )
            }
        }
    }

    private fun setupWindowFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_FULLSCREEN or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(dismissReceiver)
        } catch (_: Exception) {}
        batteryRepository.unregister()
        super.onDestroy()
    }

    companion object {
        const val ACTION_DISMISS_CHARGING = "project.charging.action.DISMISS_CHARGING"
        const val EXTRA_AUTO_LAUNCHED = "extra_auto_launched"
    }
}

@Composable
fun ChargingExperienceScreen(
    settings: ChargeXSettings,
    batteryLevel: Int,
    isCharging: Boolean,
    plugType: String,
    temperatureC: Float,
    voltageVolts: Float,
    health: String,
    durationSeconds: Long,
    watts: Float,
    onDismiss: () -> Unit,
    onFullCharge: () -> Unit
) {
    var stage by remember { mutableStateOf(ChargingStage.STAGE_1_POWER_AWAKENING) }

    // 5-Stage Transition Logic
    LaunchedEffect(Unit) {
        delay(400)
        stage = ChargingStage.STAGE_2_REACTOR_FORMATION
        delay(600)
        stage = ChargingStage.STAGE_3_ENERGY_ACTIVATION
        delay(800)
        stage = ChargingStage.STAGE_4_ACTIVE_CHARGING
    }

    // Detect 100% Battery State
    LaunchedEffect(batteryLevel) {
        if (batteryLevel >= 100) {
            stage = ChargingStage.STAGE_5_FULLY_CHARGED
            onFullCharge()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onDismiss() }
    ) {
        // Render Procedural 3D Theme Canvas
        ThemeHost(
            settings = settings,
            batteryLevel = batteryLevel,
            isCharging = isCharging,
            stage = stage
        )

        // Close Button
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Dismiss Screen",
                tint = Color.White.copy(alpha = 0.8f)
            )
        }

        // Overlay Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Stage Branding Header
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = null,
                        tint = Color(0xFF00F5FF),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CHARGE X",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                }
                Text(
                    text = when (stage) {
                        ChargingStage.STAGE_1_POWER_AWAKENING -> "POWER AWAKENING..."
                        ChargingStage.STAGE_2_REACTOR_FORMATION -> "INITIALIZING REACTOR..."
                        ChargingStage.STAGE_3_ENERGY_ACTIVATION -> "ENERGY FLOW ACTIVATED"
                        ChargingStage.STAGE_4_ACTIVE_CHARGING -> "ACTIVE CHARGING MODE"
                        ChargingStage.STAGE_5_FULLY_CHARGED -> "100% — CHARGING COMPLETE"
                    },
                    fontSize = 12.sp,
                    color = Color(0xFF00F5FF).copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            }

            // Central Animated Battery Counter & Duration
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (stage == ChargingStage.STAGE_5_FULLY_CHARGED) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Complete",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(84.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "100%",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFD700)
                    )
                    Text(
                        text = "BATTERY FULLY CHARGED",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.5.sp
                    )
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$batteryLevel",
                            fontSize = 80.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "%",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00F5FF),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                    if (isCharging) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = Color(0xFFFFD600),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CHARGING VIA $plugType (${String.format(Locale.US, "%.1f", watts)}W)",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Real-time Battery & Duration Stats Card
            AnimatedVisibility(
                visible = stage == ChargingStage.STAGE_4_ACTIVE_CHARGING || stage == ChargingStage.STAGE_5_FULLY_CHARGED,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF121824).copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Duration
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = Color(0xFF00F5FF),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(text = "DURATION", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = formatDuration(durationSeconds),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Temperature
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.DeviceThermostat,
                                contentDescription = null,
                                tint = Color(0xFFFF6D00),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(text = "TEMP", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = "${String.format(Locale.US, "%.1f", temperatureC)}°C",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Voltage
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = Color(0xFF00B0FF),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(text = "VOLTAGE", fontSize = 10.sp, color = Color.Gray)
                            Text(
                                text = "${String.format(Locale.US, "%.2f", voltageVolts)} V",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatDuration(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    val hrs = mins / 60
    val remMins = mins % 60
    return if (hrs > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hrs, remMins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", remMins, secs)
    }
}