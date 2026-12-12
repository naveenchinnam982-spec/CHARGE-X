package project.charging.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "charge_x_preferences")

data class ChargeXSettings(
    val selectedThemeId: Int = 1,
    val autoChargingEnabled: Boolean = true,
    val soundsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val ambienceEnabled: Boolean = false,
    val masterVolume: Float = 0.8f,
    val isMuted: Boolean = false,
    val soundConnectUri: String = "",
    val soundActivationUri: String = "",
    val soundDisconnectUri: String = "",
    val soundCompleteUri: String = "",
    val customBackgroundUri: String = "",
    val bgBrightness: Float = 0.5f,
    val bgBlur: Float = 0.0f,
    val bgDarkOverlay: Float = 0.4f,
    val fullScreenLockedEnabled: Boolean = true,
    val fullChargeAlertEnabled: Boolean = true
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_THEME = intPreferencesKey("selected_theme_id")
        val AUTO_CHARGING_ENABLED = booleanPreferencesKey("auto_charging_enabled")
        val SOUNDS_ENABLED = booleanPreferencesKey("sounds_enabled")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val AMBIENCE_ENABLED = booleanPreferencesKey("ambience_enabled")
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val SOUND_CONNECT_URI = stringPreferencesKey("sound_connect_uri")
        val SOUND_ACTIVATION_URI = stringPreferencesKey("sound_activation_uri")
        val SOUND_DISCONNECT_URI = stringPreferencesKey("sound_disconnect_uri")
        val SOUND_COMPLETE_URI = stringPreferencesKey("sound_complete_uri")
        val CUSTOM_BACKGROUND_URI = stringPreferencesKey("custom_background_uri")
        val BG_BRIGHTNESS = floatPreferencesKey("bg_brightness")
        val BG_BLUR = floatPreferencesKey("bg_blur")
        val BG_DARK_OVERLAY = floatPreferencesKey("bg_dark_overlay")
        val FULL_SCREEN_LOCKED_ENABLED = booleanPreferencesKey("full_screen_locked_enabled")
        val FULL_CHARGE_ALERT_ENABLED = booleanPreferencesKey("full_charge_alert_enabled")
    }

    val settingsFlow: Flow<ChargeXSettings> = context.dataStore.data.map { prefs ->
        ChargeXSettings(
            selectedThemeId = prefs[Keys.SELECTED_THEME] ?: 1,
            autoChargingEnabled = prefs[Keys.AUTO_CHARGING_ENABLED] ?: true,
            soundsEnabled = prefs[Keys.SOUNDS_ENABLED] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            ambienceEnabled = prefs[Keys.AMBIENCE_ENABLED] ?: false,
            masterVolume = prefs[Keys.MASTER_VOLUME] ?: 0.8f,
            isMuted = prefs[Keys.IS_MUTED] ?: false,
            soundConnectUri = prefs[Keys.SOUND_CONNECT_URI] ?: "",
            soundActivationUri = prefs[Keys.SOUND_ACTIVATION_URI] ?: "",
            soundDisconnectUri = prefs[Keys.SOUND_DISCONNECT_URI] ?: "",
            soundCompleteUri = prefs[Keys.SOUND_COMPLETE_URI] ?: "",
            customBackgroundUri = prefs[Keys.CUSTOM_BACKGROUND_URI] ?: "",
            bgBrightness = prefs[Keys.BG_BRIGHTNESS] ?: 0.5f,
            bgBlur = prefs[Keys.BG_BLUR] ?: 0.0f,
            bgDarkOverlay = prefs[Keys.BG_DARK_OVERLAY] ?: 0.4f,
            fullScreenLockedEnabled = prefs[Keys.FULL_SCREEN_LOCKED_ENABLED] ?: true,
            fullChargeAlertEnabled = prefs[Keys.FULL_CHARGE_ALERT_ENABLED] ?: true
        )
    }

    suspend fun setSelectedTheme(themeId: Int) {
        context.dataStore.edit { prefs -> prefs[Keys.SELECTED_THEME] = themeId }
    }

    suspend fun setAutoChargingEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AUTO_CHARGING_ENABLED] = enabled }
    }

    suspend fun setSoundsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.SOUNDS_ENABLED] = enabled }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setAmbienceEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.AMBIENCE_ENABLED] = enabled }
    }

    suspend fun setMasterVolume(volume: Float) {
        context.dataStore.edit { prefs -> prefs[Keys.MASTER_VOLUME] = volume }
    }

    suspend fun setIsMuted(muted: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.IS_MUTED] = muted }
    }

    suspend fun setSoundConnectUri(uri: String) {
        context.dataStore.edit { prefs -> prefs[Keys.SOUND_CONNECT_URI] = uri }
    }

    suspend fun setSoundActivationUri(uri: String) {
        context.dataStore.edit { prefs -> prefs[Keys.SOUND_ACTIVATION_URI] = uri }
    }

    suspend fun setSoundDisconnectUri(uri: String) {
        context.dataStore.edit { prefs -> prefs[Keys.SOUND_DISCONNECT_URI] = uri }
    }

    suspend fun setSoundCompleteUri(uri: String) {
        context.dataStore.edit { prefs -> prefs[Keys.SOUND_COMPLETE_URI] = uri }
    }

    suspend fun setCustomBackgroundUri(uri: String) {
        context.dataStore.edit { prefs -> prefs[Keys.CUSTOM_BACKGROUND_URI] = uri }
    }

    suspend fun setBgBrightness(brightness: Float) {
        context.dataStore.edit { prefs -> prefs[Keys.BG_BRIGHTNESS] = brightness }
    }

    suspend fun setBgBlur(blur: Float) {
        context.dataStore.edit { prefs -> prefs[Keys.BG_BLUR] = blur }
    }

    suspend fun setBgDarkOverlay(opacity: Float) {
        context.dataStore.edit { prefs -> prefs[Keys.BG_DARK_OVERLAY] = opacity }
    }

    suspend fun setFullScreenLockedEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.FULL_SCREEN_LOCKED_ENABLED] = enabled }
    }

    suspend fun setFullChargeAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.FULL_CHARGE_ALERT_ENABLED] = enabled }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}