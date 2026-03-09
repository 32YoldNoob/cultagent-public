package com.soma.cultagent.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat

object NotificationHelper {

    private const val TAG = "CultAgent"
    private const val CHANNEL_ID = "cult_agent_booking"
    private const val CHANNEL_NAME = "CultAgent Booking"

    // Notification IDs — fixed IDs so new ones replace old ones
    private const val NOTIFICATION_ID_SUCCESS = 2001
    private const val NOTIFICATION_ID_WAITLISTED = 2002
    private const val NOTIFICATION_ID_FAILURE = 2003

    // ----------------------------
    // Booking Confirmed
    // ----------------------------

    fun notifySuccess(context: Context) {

        Log.d(TAG, "Sending success notification")

        show(
            context = context,
            notificationId = NOTIFICATION_ID_SUCCESS,
            title = "Booking Confirmed ✅",
            message = "Your class has been successfully booked.",
            priority = NotificationCompat.PRIORITY_HIGH
        )
    }

    // ----------------------------
    // Booking Waitlisted
    // ----------------------------

    fun notifyWaitlisted(context: Context) {

        Log.d(TAG, "Sending waitlisted notification")

        show(
            context = context,
            notificationId = NOTIFICATION_ID_WAITLISTED,
            title = "You're on the Waitlist 🟡",
            message = "The slot was full. You have been added to the waitlist.",
            priority = NotificationCompat.PRIORITY_HIGH
        )
    }

    // ----------------------------
    // Booking Failed
    // ----------------------------

    fun notifyFailure(context: Context, reason: String = "Unknown error") {

        Log.d(TAG, "Sending failure notification — reason: $reason")

        show(
            context = context,
            notificationId = NOTIFICATION_ID_FAILURE,
            title = "Booking Failed ❌",
            message = reason,
            priority = NotificationCompat.PRIORITY_HIGH
        )
    }

    // ----------------------------
    // Internal — shared builder
    // ----------------------------

    private fun show(
        context: Context,
        notificationId: Int,
        title: String,
        message: String,
        priority: Int
    ) {

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        ensureChannel(notificationManager)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(priority)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    private fun ensureChannel(notificationManager: NotificationManager) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "CultAgent booking outcome notifications"
                enableLights(true)
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(channel)
        }
    }
}