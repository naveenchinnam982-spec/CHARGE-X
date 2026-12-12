package project.charging.ui.theme_engine

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import project.charging.data.ChargeXSettings

@Composable
fun ThemeHost(
    settings: ChargeXSettings,
    batteryLevel: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier,
    stage: ChargingStage = ChargingStage.STAGE_4_ACTIVE_CHARGING
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (settings.customBackgroundUri.isNotEmpty()) {
            CustomWallpaperImage(
                uriString = settings.customBackgroundUri,
                brightness = settings.bgBrightness,
                blurRadius = settings.bgBlur,
                darkOverlayOpacity = settings.bgDarkOverlay
            )
        } else {
            when (settings.selectedThemeId) {
                1 -> EnergyReactorTheme(batteryLevel = batteryLevel, isCharging = isCharging, stage = stage)
                2 -> GalaxyPortalTheme(batteryLevel = batteryLevel, isCharging = isCharging, stage = stage)
                3 -> CyberpunkTheme(batteryLevel = batteryLevel, isCharging = isCharging, stage = stage)
                4 -> LuxuryGoldTheme(batteryLevel = batteryLevel, isCharging = isCharging, stage = stage)
                5 -> HolographicTheme(batteryLevel = batteryLevel, isCharging = isCharging, stage = stage)
                6 -> LiquidEnergyTheme(batteryLevel = batteryLevel, isCharging = isCharging)
                else -> EnergyReactorTheme(batteryLevel = batteryLevel, isCharging = isCharging, stage = stage)
            }
        }
    }
}

@Composable
fun CustomWallpaperImage(
    uriString: String,
    brightness: Float,
    blurRadius: Float,
    darkOverlayOpacity: Float
) {
    val context = LocalContext.current
    var bitmap by remember(uriString) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(uriString) {
        if (uriString.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                try {
                    val uri = Uri.parse(uriString)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val loaded = BitmapFactory.decodeStream(stream)
                        bitmap = loaded?.asImageBitmap()
                    }
                } catch (_: Exception) {}
            }
        }
    }

    bitmap?.let { loadedBitmap ->
        Image(
            bitmap = loadedBitmap,
            contentDescription = "Custom Background Wallpaper",
            modifier = Modifier
                .fillMaxSize()
                .alpha(brightness)
                .blur(blurRadius.dp),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = darkOverlayOpacity))
        )
    }
}