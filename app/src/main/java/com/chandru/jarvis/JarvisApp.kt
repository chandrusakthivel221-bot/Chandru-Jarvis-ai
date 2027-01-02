package com.chandru.jarvis

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class JarvisApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createOrbNotificationChannel()
    }

    private fun createOrbNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ORB_CHANNEL_ID,
                getString(R.string.orb_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps Chandru Jarvis floating orb active"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ORB_CHANNEL_ID = "chandru_jarvis_orb_channel"
    }
}
