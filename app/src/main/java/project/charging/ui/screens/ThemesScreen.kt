package project.charging.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import project.charging.data.ChargeXSettings
import project.charging.ui.theme_engine.EnergyReactorTheme
import project.charging.ui.theme_engine.GalaxyPortalTheme
import project.charging.ui.theme_engine.CyberpunkTheme
import project.charging.ui.theme_engine.LuxuryGoldTheme
import project.charging.ui.theme_engine.HolographicTheme
import project.charging.ui.theme_engine.LiquidEnergyTheme

data class ThemeItem(
    val id: Int,
    val name: String,
    val category: String
)

@Composable
fun ThemesScreen(
    settings: ChargeXSettings,
    onSelectTheme: (Int) -> Unit
) {
    val themes = listOf(
        ThemeItem(1, "Energy Reactor", "Futuristic Sci-Fi"),
        ThemeItem(2, "Galaxy Portal", "Cosmic Space"),
        ThemeItem(3, "Cyberpunk", "Neon Matrix"),
        ThemeItem(4, "Luxury Gold", "Premium Obsidian"),
        ThemeItem(5, "Holographic", "Glassmorphic Cyan"),
        ThemeItem(6, "Liquid Energy", "Fluid Physics Wave")
    )

    var previewThemeId by remember(settings.selectedThemeId) { mutableStateOf(settings.selectedThemeId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19))
            .padding(20.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = null,
                tint = Color(0xFF00F5FF),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "THEME STUDIO",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "SELECT CINEMATIC CHARGING ANIMATION",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Interactive Preview Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (previewThemeId) {
                    1 -> EnergyReactorTheme(batteryLevel = 88, isCharging = true)
                    2 -> GalaxyPortalTheme(batteryLevel = 88, isCharging = true)
                    3 -> CyberpunkTheme(batteryLevel = 88, isCharging = true)
                    4 -> LuxuryGoldTheme(batteryLevel = 88, isCharging = true)
                    5 -> HolographicTheme(batteryLevel = 88, isCharging = true)
                    6 -> LiquidEnergyTheme(batteryLevel = 88, isCharging = true)
                }

                // Overlay Tag
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LIVE PREVIEW — ${themes.first { it.id == previewThemeId }.name.uppercase()}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F5FF)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Apply Theme Button
        Button(
            onClick = { onSelectTheme(previewThemeId) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (settings.selectedThemeId == previewThemeId) Color(0xFF00E676) else Color(0xFF00F5FF)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = if (settings.selectedThemeId == previewThemeId) "ACTIVE THEME SELECTED" else "APPLY THEME $previewThemeId",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Themes Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(themes) { theme ->
                val isSelected = settings.selectedThemeId == theme.id
                val isPreviewing = previewThemeId == theme.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.2f)
                        .clickable { previewThemeId = theme.id },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isSelected -> Color(0xFF00E676).copy(alpha = 0.15f)
                            isPreviewing -> Color(0xFF00F5FF).copy(alpha = 0.15f)
                            else -> Color(0xFF141C2E)
                        }
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = theme.category.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = theme.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active",
                                tint = Color(0xFF00E676),
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }
            }
        }
    }
}