package com.sedekat.app.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.sedekat.app.MainActivity
import com.sedekat.app.R
import com.sedekat.app.data.AppTab

object NotificationHelper {

    const val CHANNEL_SERVICE_ID = "sedekat_service_channel"
    const val CHANNEL_PRESENCE_ID = "sedekat_presence_channel"
    const val CHANNEL_SOCIAL_ID = "sedekat_social_channel"

    const val FOREGROUND_NOTIFICATION_ID = 1001
    private const val PRESENCE_BASE_ID = 2000
    private const val SOCIAL_BASE_ID = 3000

    const val EXTRA_OPEN_TAB = "extra_open_tab"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val serviceChannel = NotificationChannel(
                CHANNEL_SERVICE_ID,
                "Layanan Latar Belakang Sedekat",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Menjaga koneksi real-time kehadiran, lokasi hybrid, chat, dan momen."
                setShowBadge(false)
            }

            val presenceChannel = NotificationChannel(
                CHANNEL_PRESENCE_ID,
                "Kehadiran & Colek Pasangan",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi saat pasangan membuka layar atau mengirim colek."
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 220, 140, 220)
            }

            val socialChannel = NotificationChannel(
                CHANNEL_SOCIAL_ID,
                "Obrolan & Momen",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pesan obrolan dan foto momen dari pasangan."
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 180, 120, 260)
            }

            manager.createNotificationChannel(serviceChannel)
            manager.createNotificationChannel(presenceChannel)
            manager.createNotificationChannel(socialChannel)
        }
    }

    fun buildForegroundNotification(context: Context, title: String, subtitle: String): Notification {
        val pendingIntent = createOpenTabIntent(context, AppTab.HOME, 10)
        return NotificationCompat.Builder(context, CHANNEL_SERVICE_ID)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setSmallIcon(R.drawable.ic_stat_sedekat)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun showPresenceAlert(context: Context, title: String, message: String) {
        if (!hasNotificationPermission(context)) return
        val pendingIntent = createOpenTabIntent(context, AppTab.HOME, 20)
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_PRESENCE_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(R.drawable.ic_stat_sedekat)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(PRESENCE_BASE_ID + ((System.currentTimeMillis() / 1000) % 50).toInt(), notification)
    }

    fun showSocialAlert(context: Context, title: String, message: String, targetTab: AppTab) {
        if (!hasNotificationPermission(context)) return
        val pendingIntent = createOpenTabIntent(context, targetTab, 30 + targetTab.ordinal)
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_SOCIAL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(R.drawable.ic_stat_sedekat)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(SOCIAL_BASE_ID + ((System.currentTimeMillis() / 1000) % 50).toInt(), notification)
    }

    private fun createOpenTabIntent(context: Context, tab: AppTab, reqCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, tab.key)
        }
        return PendingIntent.getActivity(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
