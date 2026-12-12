package project.charging.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import project.charging.data.ChargeXSettings
import project.charging.ui.theme_engine.CustomWallpaperImage
import project.charging.ui.theme_engine.EnergyReactorTheme

@Composable
fun BackgroundStudioScreen(
    settings: ChargeXSettings,
    onSetCustomBackground: (String) -> Unit,
    onSetBrightness: (Float) -> Unit,
    onSetBlur: (Float) -> Unit,
    onSetDarkOverlay: (Float) -> Unit,
    onRestoreDefaultBackground: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            onSetCustomBackground(it.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19))
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = null,
                tint = Color(0xFF00F5FF),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "BACKGROUND STUDIO",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "WALLPAPER & EFFECT ADJUSTMENT",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live Preview Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (settings.customBackgroundUri.isNotEmpty()) {
                    CustomWallpaperImage(
                        uriString = settings.customBackgroundUri,
                        brightness = settings.bgBrightness,
                        blurRadius = settings.bgBlur,
                        darkOverlayOpacity = settings.bgDarkOverlay
                    )
                } else {
                    EnergyReactorTheme(batteryLevel = 90, isCharging = true)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (settings.customBackgroundUri.isNotEmpty()) "CUSTOM GALLERY WALLPAPER" else "DEFAULT THEME ANIMATION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F5FF)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Action Buttons
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F5FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Select Photo",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            if (settings.customBackgroundUri.isNotEmpty()) {
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedButton(
                    onClick = onRestoreDefaultBackground,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Restore Default",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Adjustment Sliders Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF141C2E))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "BRIGHTNESS ADJUSTMENT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Slider(
                    value = settings.bgBrightness,
                    onValueChange = onSetBrightness,
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00F5FF),
                        activeTrackColor = Color(0xFF00F5FF)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "BLUR RADIUS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Slider(
                    value = settings.bgBlur,
                    onValueChange = onSetBlur,
                    valueRange = 0f..25f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00F5FF),
                        activeTrackColor = Color(0xFF00F5FF)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "DARK OVERLAY OPACITY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Slider(
                    value = settings.bgDarkOverlay,
                    onValueChange = onSetDarkOverlay,
                    valueRange = 0.0f..0.9f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00F5FF),
                        activeTrackColor = Color(0xFF00F5FF)
                    )
                )
            }
        }
    }
}