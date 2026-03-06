package com.soma.cultagent.execution

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat

class LaunchService : Service() {

    companion object {
        private const val TAG = "CultAgent"
        private const val CHANNEL_ID = "cult_agent_service"
    }

    override fun onCreate() {
        super.onCreate()
        startForegroundNow()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Log.d(TAG, "LaunchService started")

        // App launch and BookingManager.startBooking() are now handled
        // in AgentReceiver directly — this service only maintains
        // the foreground notification so the process stays alive

        return START_NOT_STICKY
    }

    private fun startForegroundNow() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "CultAgent Service",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("CultAgent")
            .setContentText("Booking automation running")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        startForeground(1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}