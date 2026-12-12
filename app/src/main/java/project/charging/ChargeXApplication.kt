package project.charging

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import project.charging.data.PreferencesRepository

class ChargeXApplication : Application() {

    lateinit var preferencesRepository: PreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        preferencesRepository = PreferencesRepository(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Foreground Service Channel (Low priority to avoid intrusive noise)
            val serviceChannel = NotificationChannel(
                CHANNEL_ID_SERVICE,
                "CHARGE X Foreground Monitor",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors charger connection state continuously in the background."
            }

            // High Priority Event Channel (For full-screen intent / overlay launch alerts)
            val eventChannel = NotificationChannel(
                CHANNEL_ID_EVENT,
                "CHARGE X Charging Alert",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Displays futuristic charging experience when charger is plugged in."
                setBypassDnd(true)
            }

            notificationManager.createNotificationChannel(serviceChannel)
            notificationManager.createNotificationChannel(eventChannel)
        }
    }

    companion object {
        const val CHANNEL_ID_SERVICE = "charge_x_service_channel"
        const val CHANNEL_ID_EVENT = "charge_x_event_channel"

        lateinit var instance: ChargeXApplication
            private set
    }
}