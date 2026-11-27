package com.sedekat.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.sedekat.app.data.AppPreferences
import com.sedekat.app.data.FirebaseRepository

class ScreenReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val prefs = AppPreferences.getInstance(context)
        val config = prefs.config
        if (!config.userServiceEnabled) return

        when (action) {
            Intent.ACTION_USER_PRESENT -> {
                if (!config.triggerUnlock) return
                sendWithCooldown(context, prefs, "UNLOCK", true, "Membuka kunci layar")
            }

            Intent.ACTION_SCREEN_ON -> {
                if (!config.triggerScreenOn) return
                sendWithCooldown(context, prefs, "SCREEN_ON", true, "Menyalakan layar")
            }

            Intent.ACTION_SCREEN_OFF -> {
                if (!config.triggerScreenOff) return
                // Update screen-off state quietly without consuming wake cooldown
                FirebaseRepository.updateMyPresence(
                    context = context,
                    eventType = "SCREEN_OFF",
                    isScreenOn = false,
                    summary = "Layar mati",
                    logEvent = false
                )
            }
        }
    }

    private fun sendWithCooldown(
        context: Context,
        prefs: AppPreferences,
        eventType: String,
        isScreenOn: Boolean,
        summary: String
    ) {
        val now = System.currentTimeMillis()
        val cooldownMs = prefs.config.cooldownMinutes * 60_000L
        val elapsed = now - prefs.lastSentTimestamp
        if (elapsed < cooldownMs) {
            Log.d(TAG, "Cooldown aktif (${(cooldownMs - elapsed) / 1000} dtk tersisa)")
            return
        }

        // Only lock cooldown timestamp AFTER Firebase write actually succeeds!
        FirebaseRepository.updateMyPresence(
            context = context,
            eventType = eventType,
            isScreenOn = isScreenOn,
            summary = summary,
            logEvent = true
        ) { success ->
            if (success) {
                prefs.lastSentTimestamp = now
                Log.i(TAG, "Sinyal kehadiran $eventType berhasil dikirim.")
            } else {
                Log.w(TAG, "Sinyal kehadiran $eventType gagal, cooldown tidak dikunci.")
            }
        }
    }

    companion object {
        private const val TAG = "ScreenReceiver"
    }
}
