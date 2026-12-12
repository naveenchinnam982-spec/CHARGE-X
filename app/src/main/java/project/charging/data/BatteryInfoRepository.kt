package project.charging.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class BatteryInfo(
    val level: Int = 0,
    val isCharging: Boolean = false,
    val plugType: String = "Unknown",
    val status: String = "Unknown",
    val temperatureCelsius: Float = 0f,
    val temperatureFahrenheit: Float = 32f,
    val voltageVolts: Float = 0f,
    val health: String = "Good",
    val technology: String = "Li-ion",
    val chargingDurationSeconds: Long = 0L,
    val estimatedWatts: Float = 0f
)

class BatteryInfoRepository(private val context: Context) {

    private val _batteryState = MutableStateFlow(BatteryInfo())
    val batteryState: StateFlow<BatteryInfo> = _batteryState.asStateFlow()

    private val scopeJob = Job()
    private val repoScope = CoroutineScope(Dispatchers.Main + scopeJob)
    private var timerJob: Job? = null
    private var durationCounter: Long = 0L

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(cntx: Context?, intent: Intent?) {
            intent?.let { parseBatteryIntent(it) }
        }
    }

    init {
        register()
    }

    fun register() {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val stickyIntent = context.registerReceiver(batteryReceiver, filter)
        stickyIntent?.let { parseBatteryIntent(it) }
    }

    fun unregister() {
        try {
            context.unregisterReceiver(batteryReceiver)
        } catch (_: Exception) {}
        timerJob?.cancel()
        scopeJob.cancel()
    }

    private fun parseBatteryIntent(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct = if (level != -1 && scale > 0) {
            ((level / scale.toFloat()) * 100).toInt()
        } else 0

        val statusInt = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = statusInt == BatteryManager.BATTERY_STATUS_CHARGING ||
                statusInt == BatteryManager.BATTERY_STATUS_FULL

        val statusStr = when (statusInt) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full (100%)"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
        val plugTypeStr = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Wall Charger"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Port"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Charger"
            else -> if (isCharging) "Charger Connected" else "Disconnected (On Battery)"
        }

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val tempC = tempTenths / 10f
        val tempF = (tempC * 9f / 5f) + 32f

        val voltageMilli = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val voltageVolts = voltageMilli / 1000f

        val healthInt = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
        val healthStr = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Unspecified Failure"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Good"
        }

        val tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Li-ion"

        // Estimated power calculation in Watts
        val estimatedWatts = if (isCharging) {
            val approxAmps = if (plugged == BatteryManager.BATTERY_PLUGGED_AC) 2.1f else 1.0f
            voltageVolts * approxAmps
        } else 0f

        // Manage session timer
        if (isCharging) {
            if (timerJob == null || timerJob?.isActive != true) {
                startChargingTimer()
            }
        } else {
            timerJob?.cancel()
            timerJob = null
            durationCounter = 0L
        }

        _batteryState.value = BatteryInfo(
            level = batteryPct,
            isCharging = isCharging,
            plugType = plugTypeStr,
            status = statusStr,
            temperatureCelsius = tempC,
            temperatureFahrenheit = tempF,
            voltageVolts = voltageVolts,
            health = healthStr,
            technology = tech,
            chargingDurationSeconds = durationCounter,
            estimatedWatts = estimatedWatts
        )
    }

    private fun startChargingTimer() {
        timerJob?.cancel()
        timerJob = repoScope.launch {
            while (isActive) {
                delay(1000)
                durationCounter++
                val current = _batteryState.value
                _batteryState.value = current.copy(chargingDurationSeconds = durationCounter)
            }
        }
    }
}