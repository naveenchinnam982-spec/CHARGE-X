package project.charging

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import project.charging.data.BatteryInfoRepository
import project.charging.data.ChargeXSettings
import project.charging.service.ChargingService
import project.charging.sound.SoundEventType
import project.charging.sound.SoundManager
import project.charging.ui.ChargingActivity
import project.charging.ui.screens.BackgroundStudioScreen
import project.charging.ui.screens.DashboardScreen
import project.charging.ui.screens.SettingsScreen
import project.charging.ui.screens.SoundStudioScreen
import project.charging.ui.screens.ThemesScreen
import project.charging.ui.theme.ChargingTheme

class MainActivity : ComponentActivity() {

    private lateinit var batteryRepository: BatteryInfoRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        batteryRepository = BatteryInfoRepository(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        ChargingService.startService(this)

        setContent {
            ChargingTheme {
                val scope = rememberCoroutineScope()
                val prefsRepo = ChargeXApplication.instance.preferencesRepository
                val settings by prefsRepo.settingsFlow.collectAsState(initial = ChargeXSettings())
                val batteryInfo by batteryRepository.batteryState.collectAsState()

                var selectedTab by remember { mutableIntStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color(0xFF121824),
                            contentColor = Color.White,
                            tonalElevation = 8.dp
                        ) {
                            val items = listOf(
                                NavigationTab("Dashboard", Icons.Default.Home),
                                NavigationTab("Themes", Icons.Default.Palette),
                                NavigationTab("Sounds", Icons.Default.GraphicEq),
                                NavigationTab("Wallpapers", Icons.Default.Image),
                                NavigationTab("Settings", Icons.Default.Settings)
                            )

                            items.forEachIndexed { index, item ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = if (selectedTab == index) Color(0xFF00F5FF) else Color.Gray
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selectedTab == index) Color(0xFF00F5FF) else Color.Gray
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = Color(0xFF00F5FF).copy(alpha = 0.15f)
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(Color(0xFF0B0F19))
                    ) {
                        when (selectedTab) {
                            0 -> DashboardScreen(
                                settings = settings,
                                batteryInfo = batteryInfo,
                                onToggleAutoCharging = { enabled ->
                                    scope.launch { prefsRepo.setAutoChargingEnabled(enabled) }
                                },
                                onSelectTheme = { themeId ->
                                    scope.launch {
                                        prefsRepo.setSelectedTheme(themeId)
                                        SoundManager.playThemeSelectSound(this@MainActivity, settings)
                                    }
                                },
                                onOpenChargingPreview = {
                                    val intent = Intent(this@MainActivity, ChargingActivity::class.java)
                                    startActivity(intent)
                                }
                            )

                            1 -> ThemesScreen(
                                settings = settings,
                                onSelectTheme = { themeId ->
                                    scope.launch {
                                        prefsRepo.setSelectedTheme(themeId)
                                        SoundManager.playThemeSelectSound(this@MainActivity, settings)
                                    }
                                }
                            )

                            2 -> SoundStudioScreen(
                                settings = settings,
                                onUpdateVolume = { vol -> scope.launch { prefsRepo.setMasterVolume(vol) } },
                                onToggleMute = { muted -> scope.launch { prefsRepo.setIsMuted(muted) } },
                                onToggleAmbience = { amb -> scope.launch { prefsRepo.setAmbienceEnabled(amb) } },
                                onSetSoundUri = { eventType, uri ->
                                    scope.launch {
                                        when (eventType) {
                                            SoundEventType.CONNECT -> prefsRepo.setSoundConnectUri(uri)
                                            SoundEventType.ACTIVATION -> prefsRepo.setSoundActivationUri(uri)
                                            SoundEventType.DISCONNECT -> prefsRepo.setSoundDisconnectUri(uri)
                                            SoundEventType.COMPLETE -> prefsRepo.setSoundCompleteUri(uri)
                                            else -> {}
                                        }
                                    }
                                }
                            )

                            3 -> BackgroundStudioScreen(
                                settings = settings,
                                onSetCustomBackground = { uri -> scope.launch { prefsRepo.setCustomBackgroundUri(uri) } },
                                onSetBrightness = { b -> scope.launch { prefsRepo.setBgBrightness(b) } },
                                onSetBlur = { bl -> scope.launch { prefsRepo.setBgBlur(bl) } },
                                onSetDarkOverlay = { ov -> scope.launch { prefsRepo.setBgDarkOverlay(ov) } },
                                onRestoreDefaultBackground = { scope.launch { prefsRepo.setCustomBackgroundUri("") } }
                            )

                            4 -> SettingsScreen(
                                settings = settings,
                                onToggleAutoCharging = { enabled -> scope.launch { prefsRepo.setAutoChargingEnabled(enabled) } },
                                onToggleSounds = { enabled -> scope.launch { prefsRepo.setSoundsEnabled(enabled) } },
                                onToggleAnimations = { enabled -> scope.launch { prefsRepo.setAnimationsEnabled(enabled) } },
                                onToggleFullScreenLocked = { enabled -> scope.launch { prefsRepo.setFullScreenLockedEnabled(enabled) } },
                                onToggleFullChargeAlert = { enabled -> scope.launch { prefsRepo.setFullChargeAlertEnabled(enabled) } },
                                onResetDefaults = { scope.launch { prefsRepo.resetToDefaults() } }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        batteryRepository.unregister()
        super.onDestroy()
    }
}

private data class NavigationTab(
    val label: String,
    val icon: ImageVector
)