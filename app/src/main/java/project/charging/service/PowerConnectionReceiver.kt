package project.charging.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import project.charging.ChargeXApplication
import project.charging.sound.SoundManager

class PowerConnectionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return

        when (action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                CoroutineScope(Dispatchers.Main).launch {
                    val settings = ChargeXApplication.instance.preferencesRepository.settingsFlow.first()
                    if (settings.autoChargingEnabled) {
                        ChargingService.startService(context)
                    }
                }
            }

            Intent.ACTION_POWER_CONNECTED -> {
                CoroutineScope(Dispatchers.Main).launch {
                    val settings = ChargeXApplication.instance.preferencesRepository.settingsFlow.first()
                    if (settings.autoChargingEnabled) {
                        if (settings.soundsEnabled) {
                            SoundManager.playConnectSound(context, settings)
                        }
                        ChargingOverlayManager.triggerChargingExperience(context)
                    }
                }
            }

            Intent.ACTION_POWER_DISCONNECTED -> {
                CoroutineScope(Dispatchers.Main).launch {
                    val settings = ChargeXApplication.instance.preferencesRepository.settingsFlow.first()
                    if (settings.soundsEnabled) {
                        SoundManager.playDisconnectSound(context, settings)
                    }
                    ChargingOverlayManager.dismissChargingExperience(context)
                }
            }
        }
    }
}