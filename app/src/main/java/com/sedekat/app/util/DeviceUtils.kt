package com.sedekat.app.util

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.os.BatteryManager
import com.sedekat.app.data.AppConfig
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DeviceUtils {

    fun getBatteryPercentage(context: Context): Int {
        return try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else -1
        } catch (_: Exception) {
            -1
        }
    }

    fun isInQuietHours(config: AppConfig): Boolean {
        if (!config.quietHoursEnabled) return false
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val start = config.quietStartHour
        val end = config.quietEndHour
        return if (start == end) {
            false
        } else if (start < end) {
            hour in start until end
        } else {
            // Wraps past midnight, e.g., 23:00 -> 06:00
            hour >= start || hour < end
        }
    }

    fun distanceMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Float {
        val result = FloatArray(1)
        Location.distanceBetween(lat1, lng1, lat2, lng2, result)
        return result[0]
    }

    fun formatDistance(meters: Float): String {
        return if (meters < 1000f) {
            "${meters.toInt()} m"
        } else {
            String.format(Locale("id", "ID"), "%.1f km", meters / 1000f)
        }
    }

    fun formatRelativeTime(timestampMs: Long): String {
        if (timestampMs <= 0L) return "Belum ada data"
        val diffSec = ((System.currentTimeMillis() - timestampMs) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 30 -> "Baru saja"
            diffSec < 60 -> "${diffSec} dtk lalu"
            diffSec < 3600 -> "${diffSec / 60} mnt lalu"
            diffSec < 86400 -> "${diffSec / 3600} jam lalu"
            else -> SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID")).format(Date(timestampMs))
        }
    }

    fun formatClock(timestampMs: Long): String {
        if (timestampMs <= 0L) return "--:--"
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMs))
    }

    fun formatDayHeader(timestampMs: Long): String {
        val calNow = Calendar.getInstance()
        val calTarget = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val sameYear = calNow.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR)
        val dayDiff = calNow.get(Calendar.DAY_OF_YEAR) - calTarget.get(Calendar.DAY_OF_YEAR)
        return when {
            sameYear && dayDiff == 0 -> "Hari ini"
            sameYear && dayDiff == 1 -> "Kemarin"
            else -> SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(timestampMs))
        }
    }
}
