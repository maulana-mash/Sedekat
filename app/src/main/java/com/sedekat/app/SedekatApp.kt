package com.sedekat.app

import android.app.Application
import com.sedekat.app.service.NotificationHelper
import org.osmdroid.config.Configuration

class SedekatApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Configuration.getInstance().apply {
            userAgentValue = "Sedekat/2.0 (Android; $packageName)"
            osmdroidBasePath = cacheDir
            osmdroidTileCache = cacheDir.resolve("osmdroid_tiles")
        }
        NotificationHelper.createNotificationChannels(this)
    }
}
