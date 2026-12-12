package project.charging.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import project.charging.data.ChargeXSettings
import project.charging.sound.SoundEventType
import project.charging.sound.SoundManager

@Composable
fun SoundStudioScreen(
    settings: ChargeXSettings,
    onUpdateVolume: (Float) -> Unit,
    onToggleMute: (Boolean) -> Unit,
    onToggleAmbience: (Boolean) -> Unit,
    onSetSoundUri: (SoundEventType, String) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var targetEventForCustomPicker by remember { mutableStateOf<SoundEventType?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            targetEventForCustomPicker?.let { event ->
                onSetSoundUri(event, it.toString())
            }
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
                imageVector = Icons.Default.GraphicEq,
                contentDescription = null,
                tint = Color(0xFF00F5FF),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "SOUND STUDIO",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "CUSTOMIZE CHARGING AUDIO EFFECTS",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Master Volume & Controls Card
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (settings.isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = Color(0xFF00F5FF),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "MASTER VOLUME",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (settings.isMuted) "MUTED" else "ACTIVE",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = !settings.isMuted,
                            onCheckedChange = { onToggleMute(!it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF00F5FF)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Slider(
                    value = settings.masterVolume,
                    onValueChange = onUpdateVolume,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00F5FF),
                        activeTrackColor = Color(0xFF00F5FF),
                        inactiveTrackColor = Color.DarkGray
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Ambience Sound Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CHARGING AMBIENCE LOOP",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Switch(
                        checked = settings.ambienceEnabled,
                        onCheckedChange = onToggleAmbience,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF00F5FF)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "EVENT SOUND ASSIGNMENT",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 1.2.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Sound Event Cards
        SoundEventCard(
            title = "Charger Connected Sound",
            customUri = settings.soundConnectUri,
            onPreview = {
                SoundManager.playPreview(context, SoundEventType.CONNECT, settings.soundConnectUri, settings.masterVolume, settings.isMuted)
            },
            onPickCustom = {
                targetEventForCustomPicker = SoundEventType.CONNECT
                audioPicker.launch("audio/*")
            },
            onReset = { onSetSoundUri(SoundEventType.CONNECT, "") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        SoundEventCard(
            title = "Energy Activation Sound",
            customUri = settings.soundActivationUri,
            onPreview = {
                SoundManager.playPreview(context, SoundEventType.ACTIVATION, settings.soundActivationUri, settings.masterVolume, settings.isMuted)
            },
            onPickCustom = {
                targetEventForCustomPicker = SoundEventType.ACTIVATION
                audioPicker.launch("audio/*")
            },
            onReset = { onSetSoundUri(SoundEventType.ACTIVATION, "") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        SoundEventCard(
            title = "Charger Disconnected Sound",
            customUri = settings.soundDisconnectUri,
            onPreview = {
                SoundManager.playPreview(context, SoundEventType.DISCONNECT, settings.soundDisconnectUri, settings.masterVolume, settings.isMuted)
            },
            onPickCustom = {
                targetEventForCustomPicker = SoundEventType.DISCONNECT
                audioPicker.launch("audio/*")
            },
            onReset = { onSetSoundUri(SoundEventType.DISCONNECT, "") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        SoundEventCard(
            title = "100% Fully Charged Sound",
            customUri = settings.soundCompleteUri,
            onPreview = {
                SoundManager.playPreview(context, SoundEventType.COMPLETE, settings.soundCompleteUri, settings.masterVolume, settings.isMuted)
            },
            onPickCustom = {
                targetEventForCustomPicker = SoundEventType.COMPLETE
                audioPicker.launch("audio/*")
            },
            onReset = { onSetSoundUri(SoundEventType.COMPLETE, "") }
        )
    }
}

@Composable
fun SoundEventCard(
    title: String,
    customUri: String,
    onPreview: () -> Unit,
    onPickCustom: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141C2E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (customUri.isNotEmpty()) "Custom File Selected" else "Built-in Sci-Fi Synth",
                        fontSize = 11.sp,
                        color = if (customUri.isNotEmpty()) Color(0xFF00F5FF) else Color.Gray
                    )
                }

                IconButton(
                    onClick = onPreview,
                    modifier = Modifier.background(Color(0xFF00F5FF).copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Preview",
                        tint = Color(0xFF00F5FF)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row {
                OutlinedButton(
                    onClick = onPickCustom,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AudioFile,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Choose Audio",
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }

                if (customUri.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onReset,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Reset",
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}