package com.sedekat.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.SecureRandom

class AppPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _configFlow = MutableStateFlow(readConfig())
    val configFlow: StateFlow<AppConfig> = _configFlow.asStateFlow()

    val config: AppConfig get() = _configFlow.value

    var lastSentTimestamp: Long
        get() = prefs.getLong(KEY_LAST_SENT, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SENT, value).apply()

    var lastHandledLocationReq: Long
        get() = prefs.getLong(KEY_LAST_LOC_REQ, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_LOC_REQ, value).apply()

    private fun readConfig(): AppConfig {
        val defaultRoom = prefs.getString(KEY_ROOM_CODE, null) ?: run {
            val generated = generateRoomCode()
            prefs.edit().putString(KEY_ROOM_CODE, generated).apply()
            generated
        }
        return AppConfig(
            deviceRole = prefs.getString(KEY_ROLE, "A") ?: "A",
            myCustomName = prefs.getString(KEY_CUSTOM_NAME, "Saya") ?: "Saya",
            pairRoomCode = defaultRoom,
            userServiceEnabled = prefs.getBoolean(KEY_USER_SERVICE_ENABLED, false),
            cooldownMinutes = prefs.getInt(KEY_COOLDOWN, 3),
            triggerUnlock = prefs.getBoolean(KEY_TRIGGER_UNLOCK, true),
            triggerScreenOn = prefs.getBoolean(KEY_TRIGGER_SCREEN_ON, false),
            triggerScreenOff = prefs.getBoolean(KEY_TRIGGER_SCREEN_OFF, true),
            quietHoursEnabled = prefs.getBoolean(KEY_QUIET_ENABLED, false),
            quietStartHour = prefs.getInt(KEY_QUIET_START, 23),
            quietEndHour = prefs.getInt(KEY_QUIET_END, 6),
            themePalette = ThemePalette.fromKey(prefs.getString(KEY_THEME_PALETTE, ThemePalette.WARM.key)),
            themeMode = ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key))
        )
    }

    fun update(transform: (AppConfig) -> AppConfig) {
        val next = transform(_configFlow.value)
        val cleanRoom = sanitizeRoomCode(next.pairRoomCode).ifEmpty { _configFlow.value.pairRoomCode }
        val normalized = next.copy(
            pairRoomCode = cleanRoom,
            myCustomName = next.myCustomName.trim().take(24)
        )
        prefs.edit()
            .putString(KEY_ROLE, normalized.deviceRole)
            .putString(KEY_CUSTOM_NAME, normalized.myCustomName)
            .putString(KEY_ROOM_CODE, normalized.pairRoomCode)
            .putBoolean(KEY_USER_SERVICE_ENABLED, normalized.userServiceEnabled)
            .putInt(KEY_COOLDOWN, normalized.cooldownMinutes)
            .putBoolean(KEY_TRIGGER_UNLOCK, normalized.triggerUnlock)
            .putBoolean(KEY_TRIGGER_SCREEN_ON, normalized.triggerScreenOn)
            .putBoolean(KEY_TRIGGER_SCREEN_OFF, normalized.triggerScreenOff)
            .putBoolean(KEY_QUIET_ENABLED, normalized.quietHoursEnabled)
            .putInt(KEY_QUIET_START, normalized.quietStartHour)
            .putInt(KEY_QUIET_END, normalized.quietEndHour)
            .putString(KEY_THEME_PALETTE, normalized.themePalette.key)
            .putString(KEY_THEME_MODE, normalized.themeMode.key)
            .apply()
        _configFlow.value = normalized
    }

    companion object {
        private const val PREFS_NAME = "sedekat_prefs_v2"
        private const val KEY_ROLE = "device_role"
        private const val KEY_CUSTOM_NAME = "custom_name"
        private const val KEY_ROOM_CODE = "room_code"
        private const val KEY_USER_SERVICE_ENABLED = "user_service_enabled"
        private const val KEY_COOLDOWN = "cooldown_minutes"
        private const val KEY_TRIGGER_UNLOCK = "trigger_unlock"
        private const val KEY_TRIGGER_SCREEN_ON = "trigger_screen_on"
        private const val KEY_TRIGGER_SCREEN_OFF = "trigger_screen_off"
        private const val KEY_QUIET_ENABLED = "quiet_enabled"
        private const val KEY_QUIET_START = "quiet_start"
        private const val KEY_QUIET_END = "quiet_end"
        private const val KEY_THEME_PALETTE = "theme_palette"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LAST_SENT = "last_sent_ts"
        private const val KEY_LAST_LOC_REQ = "last_loc_req_ts"

        @Volatile
        private var instance: AppPreferences? = null

        fun getInstance(context: Context): AppPreferences {
            return instance ?: synchronized(this) {
                instance ?: AppPreferences(context).also { instance = it }
            }
        }

        fun sanitizeRoomCode(raw: String): String {
            return raw.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "")
        }

        fun generateRoomCode(): String {
            val chars = "abcdefghjkmnpqrstuvwxyz23456789"
            val rng = SecureRandom()
            val p1 = (1..4).map { chars[rng.nextInt(chars.length)] }.joinToString("")
            val p2 = (1..4).map { chars[rng.nextInt(chars.length)] }.joinToString("")
            return "sdk-$p1-$p2"
        }
    }
}
