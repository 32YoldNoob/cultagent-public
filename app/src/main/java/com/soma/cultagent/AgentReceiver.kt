package com.soma.cultagent

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class AgentReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val phase = intent.getStringExtra("PHASE") ?: "UNKNOWN"

        when (phase) {

            "PREVIEW" -> handlePreview(context)

            "EXECUTE" -> handleExecution(context)

            else -> {
                // Used by MainActivity helper notifications
                showNotification(context, phase)
            }
        }
    }

    // ==============================
    // 🔎 Preview Phase (8 PM)
    // ==============================

    private fun handlePreview(context: Context) {

        val (date, plan) = DateCalculator.calculateTargetWorkout()

        showNotification(
            context,
            "Tonight 10:05 PM → ${plan.workoutName} at ${plan.time} on $date"
        )
    }

    // ==============================
    // 🚀 Execute Phase (10:05 PM)
    // ==============================

    private fun handleExecution(context: Context) {

        val (date, plan) = DateCalculator.calculateTargetWorkout()

        showNotification(
            context,
            "Executing booking for ${plan.workoutName} at ${plan.time} on $date"
        )

        val cultPackage = "fit.cure.android" // As per App Inspector details

        if (!AppUtils.isAppInForeground(context, cultPackage)) {

            showNotification(context, "Launching Cult app...")
            //AppUtils.launchApp(context, cultPackage)
            val packageName = "fit.cure.android"
            val launched = AppLauncher.launchApp(context, packageName)

            if (!launched) {
                val errorIntent = Intent(context, MainActivity::class.java)
                errorIntent.putExtra("APP_MISSING", true)
                errorIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(errorIntent)
            }


        }

        BookingManager.setState(
            BookingManager.BookingState.WAITING_FOR_APP
        )
        showNotification(context, "Booking mode activated")
    }

    // ==============================
    // 🔔 Notification Builder
    // ==============================

    private fun showNotification(context: Context, message: String) {

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "cult_agent_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Cult Agent Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("CultAgent")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}