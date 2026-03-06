package com.soma.cultagent.execution

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.soma.cultagent.execution.BookingManager

class AgentReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "CultAgent"
        private const val CHANNEL_ID = "cult_agent_channel"
        private const val CULT_PACKAGE = "fit.cure.android"
    }

    override fun onReceive(context: Context, intent: Intent?) {

        val phase = intent?.getStringExtra("PHASE") ?: "UNKNOWN"

        Log.d(TAG, "AgentReceiver triggered → $phase")

        when (phase) {

            "PREVIEW" -> handlePreview(context)

            "EXECUTE" -> handleExecution(context)

            else -> Log.d(TAG, "Unknown phase received")
        }
    }

    /**
     * Preview notification (8 PM)
     */
    private fun handlePreview(context: Context) {

        Log.d(TAG, "Preview phase")

        showNotification(
            context,
            "CultAgent",
            "Preview: Booking will execute at 10:05 PM"
        )
    }

    /**
     * Execution phase (10:05 PM)
     * BroadcastReceiver fired by AlarmManager has BAL exemption
     * inside onReceive() — we use that window to launch Cult directly
     */
    private fun handleExecution(context: Context) {

        Log.d(TAG, "Execution phase")

        showNotification(
            context,
            "CultAgent",
            "Starting booking automation"
        )

        // Set booking state BEFORE launching Cult
        // so accessibility events don't fire before state is ready
        BookingManager.startBooking()

        // Launch Cult directly here — we are inside BroadcastReceiver.onReceive()
        // which has BAL exemption when fired by AlarmManager
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(CULT_PACKAGE)

        if (launchIntent == null) {
            Log.e(TAG, "Cult app not found on device")
            BookingManager.setState(BookingManager.BookingState.FAILED)
            return
        }

        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        )

        context.startActivity(launchIntent)

        Log.d(TAG, "Cult app launched from AgentReceiver")

        // Start LaunchService only for foreground notification
        // NOT for launching the app anymore
        val serviceIntent = Intent(context, LaunchService::class.java)
        serviceIntent.putExtra("SKIP_LAUNCH", true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }

    /**
     * Notification helper
     */
    private fun showNotification(
        context: Context,
        title: String,
        message: String
    ) {

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "CultAgent Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )

            notificationManager.createNotificationChannel(channel)
        }

        val notification = androidx.core.app.NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}