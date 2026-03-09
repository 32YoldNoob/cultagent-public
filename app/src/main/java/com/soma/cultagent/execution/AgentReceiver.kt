package com.soma.cultagent.execution

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.soma.cultagent.config.ScheduleStore
import com.soma.cultagent.model.BookingPlan
import com.soma.cultagent.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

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

    // ----------------------------
    // Preview — 8:00 PM
    // ----------------------------

    private fun handlePreview(context: Context) {

        Log.d(TAG, "Preview phase")

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val (workoutType, slotTime, dateLabel) =
                    ScheduleStore.resolveBookingPlan(context)

                val message = "Tonight: ${workoutType.displayName} — $slotTime — $dateLabel"

                showNotification(context, "Tonight's Booking Plan 🗓️", message)

                Log.d(TAG, "Preview notification sent → $message")

            } catch (e: Exception) {

                Log.e(TAG, "Preview resolution failed: ${e.message}")

                showNotification(
                    context,
                    "CultAgent Preview",
                    "Could not resolve tonight's plan. Check your schedule."
                )

            } finally {
                pendingResult.finish()
            }
        }
    }

    // ----------------------------
    // Execution — 10:05 PM
    // ----------------------------

    private fun handleExecution(context: Context) {

        Log.d(TAG, "Execution phase")

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {

            try {

                // Use .first() — takes one value and returns immediately
                // .collect{} blocks forever on DataStore flows
                val agentEnabled = ScheduleStore.getAgentEnabledFlow(context).first()

                if (!agentEnabled) {
                    Log.d(TAG, "Agent is disabled — skipping execution")
                    pendingResult.finish()
                    return@launch
                }

                // Resolve booking plan
                val (workoutType, slotTime, dateLabel) =
                    ScheduleStore.resolveBookingPlan(context)

                val plan = BookingPlan(
                    workoutType = workoutType,
                    slotTime = slotTime,
                    date = dateLabel
                )

                Log.d(TAG, "Resolved plan → ${workoutType.displayName} | $slotTime | $dateLabel")

                // Set booking state BEFORE launching Cult
                BookingManager.startBooking(plan)

                // Clear override after resolving — it was for this run only
                ScheduleStore.clearOverride(context)

                showNotification(
                    context,
                    "CultAgent",
                    "Booking ${workoutType.displayName} at $slotTime for $dateLabel"
                )

                // Launch Cult directly — inside goAsync() we still have BAL exemption
                val launchIntent = context.packageManager
                    .getLaunchIntentForPackage(CULT_PACKAGE)

                if (launchIntent == null) {
                    Log.e(TAG, "Cult app not found on device")
                    BookingManager.setState(BookingManager.BookingState.FAILED)
                    NotificationHelper.notifyFailure(context, "Cult app not found on device")
                    pendingResult.finish()
                    return@launch
                }

                launchIntent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                )

                context.startActivity(launchIntent)

                Log.d(TAG, "Cult app launched from AgentReceiver")

                // Start LaunchService for foreground notification only
                val serviceIntent = Intent(context, LaunchService::class.java)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }

            } catch (e: Exception) {

                Log.e(TAG, "Execution failed: ${e.message}")

                NotificationHelper.notifyFailure(
                    context,
                    "Booking could not start: ${e.message}"
                )

            } finally {
                pendingResult.finish()
            }
        }
    }

    // ----------------------------
    // Notification helper
    // ----------------------------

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

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}