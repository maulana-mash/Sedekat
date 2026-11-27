package com.sedekat.app.data

enum class ThemePalette(val key: String, val label: String) {
    WARM("warm", "Hangat"),
    CALM("calm", "Tenang");

    companion object {
        fun fromKey(key: String?): ThemePalette = entries.firstOrNull { it.key == key } ?: WARM
    }
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "Sistem"),
    LIGHT("light", "Terang"),
    DARK("dark", "Gelap");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class ConnectionState {
    OFFLINE,
    CONNECTING,
    CONNECTED,
    ERROR
}

enum class AppTab(val key: String, val label: String) {
    HOME("home", "Beranda"),
    MAP("map", "Peta"),
    CHAT("chat", "Obrolan"),
    MOMENTS("moments", "Momen");

    companion object {
        fun fromKey(key: String?): AppTab = entries.firstOrNull { it.key == key } ?: HOME
    }
}

data class AppConfig(
    val deviceRole: String = "A",
    val myCustomName: String = "Saya",
    val pairRoomCode: String = "sedekat-ruang-01",
    val userServiceEnabled: Boolean = false,
    val cooldownMinutes: Int = 3,
    val triggerUnlock: Boolean = true,
    val triggerScreenOn: Boolean = false,
    val triggerScreenOff: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 6,
    val themePalette: ThemePalette = ThemePalette.WARM,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    val otherRole: String get() = if (deviceRole == "A") "B" else "A"
    val myDisplayName: String get() = myCustomName.ifBlank { if (deviceRole == "A") "Perangkat A" else "Perangkat B" }
    val defaultPartnerName: String get() = if (deviceRole == "A") "Perangkat B" else "Perangkat A"
}

data class DeviceStatus(
    val role: String = "",
    val displayName: String = "",
    val isScreenOn: Boolean = false,
    val lastEventType: String = "",
    val lastSeenAt: Long = 0L,
    val batteryLevel: Int = -1,
    val lat: Double? = null,
    val lng: Double? = null,
    val accuracy: Float = 0f,
    val locationUpdatedAt: Long = 0L,
    val locationRequestAt: Long = 0L
) {
    val hasLocation: Boolean get() = lat != null && lng != null && !(lat == 0.0 && lng == 0.0)
}

data class ChatMessage(
    val id: String = "",
    val senderRole: String = "",
    val senderName: String = "",
    val text: String = "",
    val type: String = TYPE_TEXT,
    val createdAt: Long = 0L
) {
    companion object {
        const val TYPE_TEXT = "TEXT"
        const val TYPE_PING = "PING"
    }
}

data class MomentItem(
    val id: String = "",
    val senderRole: String = "",
    val senderName: String = "",
    val caption: String = "",
    val imageBase64: String = "",
    val createdAt: Long = 0L
)

data class ActivityLog(
    val id: String = "",
    val senderRole: String = "",
    val senderName: String = "",
    val eventType: String = "",
    val summary: String = "",
    val createdAt: Long = 0L
)
