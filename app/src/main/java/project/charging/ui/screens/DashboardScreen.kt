package project.charging.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import project.charging.data.BatteryInfo
import project.charging.data.ChargeXSettings
import java.util.Locale

@Composable
fun DashboardScreen(
    settings: ChargeXSettings,
    batteryInfo: BatteryInfo,
    onToggleAutoCharging: (Boolean) -> Unit,
    onSelectTheme: (Int) -> Unit,
    onOpenChargingPreview: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19))
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {
        // App Title & Status Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF00F5FF), Color(0xFF0077B6))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "CHARGE X",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "AUTOMATIC CHARGING ENGINE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F5FF)
                    )
                }
            }

            // Preview Charging Button
            Button(
                onClick = onOpenChargingPreview,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5FF)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "PREVIEW",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Hero Battery Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF141C2E))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (batteryInfo.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                            contentDescription = null,
                            tint = if (batteryInfo.isCharging) Color(0xFF00E676) else Color(0xFF00F5FF),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (batteryInfo.isCharging) "CHARGER CONNECTED" else "DISCONNECTED",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (batteryInfo.isCharging) Color(0xFF00E676) else Color.Gray,
                            letterSpacing = 1.sp
                        )
                    }

                    // Auto Charging Service Toggle
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "AUTO",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = settings.autoChargingEnabled,
                            onCheckedChange = onToggleAutoCharging,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF00F5FF)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Battery Level % Display
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${batteryInfo.level}",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F5FF),
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                Text(
                    text = "Source: ${batteryInfo.plugType} (${String.format(Locale.US, "%.1f", batteryInfo.estimatedWatts)}W)",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Real-Time Battery Technical Metrics Grid
        Text(
            text = "REAL-TIME BATTERY METRICS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            BatteryMetricCard(
                modifier = Modifier.weight(1f),
                title = "Charging Timer",
                value = formatTimer(batteryInfo.chargingDurationSeconds),
                icon = Icons.Default.Timer,
                accentColor = Color(0xFF00F5FF)
            )
            Spacer(modifier = Modifier.width(12.dp))
            BatteryMetricCard(
                modifier = Modifier.weight(1f),
                title = "Temperature",
                value = "${String.format(Locale.US, "%.1f", batteryInfo.temperatureCelsius)}°C",
                icon = Icons.Default.DeviceThermostat,
                accentColor = Color(0xFFFF6D00)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            BatteryMetricCard(
                modifier = Modifier.weight(1f),
                title = "Voltage",
                value = "${String.format(Locale.US, "%.2f", batteryInfo.voltageVolts)} V",
                icon = Icons.Default.Speed,
                accentColor = Color(0xFF00B0FF)
            )
            Spacer(modifier = Modifier.width(12.dp))
            BatteryMetricCard(
                modifier = Modifier.weight(1f),
                title = "Battery Health",
                value = batteryInfo.health,
                icon = Icons.Default.CheckCircle,
                accentColor = Color(0xFF00E676)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Theme Selection Carousel
        Text(
            text = "CHOOSE CHARGING THEME",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        val themeNames = listOf("Energy Reactor", "Galaxy Portal", "Cyberpunk", "Luxury Gold", "Holographic", "Liquid Energy")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items((1..6).toList()) { themeId ->
                val isSelected = settings.selectedThemeId == themeId
                Card(
                    modifier = Modifier
                        .width(140.dp)
                        .height(90.dp)
                        .clickable { onSelectTheme(themeId) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF00F5FF).copy(alpha = 0.2f) else Color(0xFF141C2E)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = "THEME $themeId",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color(0xFF00F5FF) else Color.Gray
                            )
                            Text(
                                text = themeNames[themeId - 1],
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = Color(0xFF00F5FF),
                                modifier = Modifier
                                    .size(18.dp)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Samsung One UI Setup Diagnostic Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1F283D))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = Color(0xFFFFD600),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Samsung One UI Optimizations",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Ensure 'Display over apps' and Battery Optimization exemption are granted for automatic lock-screen launching.",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                IconButton(onClick = { openOverlaySettings(context) }) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Fix",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun BatteryMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141C2E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

private fun formatTimer(secs: Long): String {
    val m = secs / 60
    val s = secs % 60
    val h = m / 60
    val remM = m % 60
    return if (h > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", h, remM, s)
    } else {
        String.format(Locale.US, "%02d:%02d", remM, s)
    }
}

private fun openOverlaySettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}")
    )
    try {
        context.startActivity(intent)
    } catch (_: Exception) {}
}