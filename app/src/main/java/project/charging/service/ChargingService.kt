package project.charging.service

import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import project.charging.ChargeXApplication
import project.charging.R
import project.charging.sound.SoundManager

class ChargingService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private var isReceiverRegistered = false

    private val powerStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            intent?.action?.let { action ->
                when (action) {
                    Intent.ACTION_POWER_CONNECTED -> handlePowerConnected(context)
                    Intent.ACTION_POWER_DISCONNECTED -> handlePowerDisconnected(context)
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        startForegroundServiceNotification()
        registerPowerReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_SERVICE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
            stopSelf()
            return START_NOT_STICKY
        }
        startForegroundServiceNotification()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundServiceNotification() {
        val notification = NotificationCompat.Builder(this, ChargeXApplication.CHANNEL_ID_SERVICE)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("CHARGE X Active")
            .setContentText("Monitoring charging connection...")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setShowWhen(false)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun registerPowerReceiver() {
        if (!isReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
            }
            registerReceiver(powerStateReceiver, filter)
            isReceiverRegistered = true
        }
    }

    private fun unregisterPowerReceiver() {
        if (isReceiverRegistered) {
            try {
                unregisterReceiver(powerStateReceiver)
            } catch (_: Exception) {}
            isReceiverRegistered = false
        }
    }

    private fun handlePowerConnected(context: Context) {
        serviceScope.launch {
            val settings = ChargeXApplication.instance.preferencesRepository.settingsFlow.first()
            if (settings.autoChargingEnabled) {
                if (settings.soundsEnabled) {
                    SoundManager.playConnectSound(context, settings)
                }
                ChargingOverlayManager.triggerChargingExperience(context)
            }
        }
    }

    private fun handlePowerDisconnected(context: Context) {
        serviceScope.launch {
            val settings = ChargeXApplication.instance.preferencesRepository.settingsFlow.first()
            if (settings.soundsEnabled) {
                SoundManager.playDisconnectSound(context, settings)
            }
            ChargingOverlayManager.dismissChargingExperience(context)
        }
    }

    override fun onDestroy() {
        unregisterPowerReceiver()
        serviceJob.cancel()
        super.onDestroy()
    }

    companion object {
        const val NOTIFICATION_ID = 8001
        const val ACTION_START_SERVICE = "project.charging.action.START_SERVICE"
        const val ACTION_STOP_SERVICE = "project.charging.action.STOP_SERVICE"

        fun startService(context: Context) {
            val intent = Intent(context, ChargingService::class.java).apply {
                action = ACTION_START_SERVICE
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, ChargingService::class.java).apply {
                action = ACTION_STOP_SERVICE
            }
            context.startService(intent)
        }
    }
}