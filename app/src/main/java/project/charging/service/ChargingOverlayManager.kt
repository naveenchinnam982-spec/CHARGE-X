package project.charging.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import project.charging.ChargeXApplication
import project.charging.R
import project.charging.ui.ChargingActivity

object ChargingOverlayManager {

    fun triggerChargingExperience(context: Context) {
        val intent = Intent(context, ChargingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            putExtra(ChargingActivity.EXTRA_AUTO_LAUNCHED, true)
        }

        try {
            // Direct launch activity attempt
            context.startActivity(intent)
        } catch (e: Exception) {
            // If direct launch blocked by Android OS / Samsung One UI background rules, trigger Full-Screen Intent notification
            triggerFullScreenNotification(context, intent)
        }
    }

    fun dismissChargingExperience(context: Context) {
        val intent = Intent(ChargingActivity.ACTION_DISMISS_CHARGING).apply {
            setPackage(context.packageName)
        }
        context.sendBroadcast(intent)
    }

    private fun triggerFullScreenNotification(context: Context, targetIntent: Intent) {
        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            1001,
            targetIntent,
            pendingIntentFlags
        )

        val notification = NotificationCompat.Builder(context, ChargeXApplication.CHANNEL_ID_EVENT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("CHARGE X Connected")
            .setContentText("Tap to view full charging animation experience")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(9001, notification)
    }
}