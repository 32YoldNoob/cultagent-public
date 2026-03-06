package com.soma.cultagent.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.soma.cultagent.execution.AgentReceiver
import java.util.Calendar

object AlarmScheduler {

    private const val TAG = "CultAgent"

    fun scheduleAlarms(context: Context) {
        Log.d(TAG, "scheduleAlarms() called")

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Android 12+ exact alarm permission check
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.e(TAG, "Exact alarm permission not granted")
                return
            }
        }

        Log.d(TAG, "Scheduling preview and execution alarms")

        schedulePreviewAlarm(context)

        scheduleExecutionAlarm(context)
    }

    // ----------------------------
    // Cult App Launch via AlarmManager
    // Bypasses Android 14+ BAL restrictions
    // ----------------------------

    fun scheduleCultLaunch(context: Context) {

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.e(TAG, "Exact alarm permission not granted — cannot launch Cult")
                return
            }
        }

        val intent = Intent().apply {
            setClassName("fit.cure.android", "fit.cure.android.MainActivityDefault")
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            1003,           // unique request code — does not conflict with 1001/1002
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Fire in 2 seconds — AlarmManager PendingIntent gets BAL exemption
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + 2000L,
            pendingIntent
        )

        Log.d(TAG, "Cult app launch alarm scheduled")
    }

    // ----------------------------
    // 8:00 PM Preview Alarm
    // ----------------------------

    private fun schedulePreviewAlarm(context: Context) {

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AgentReceiver::class.java)
        intent.putExtra("PHASE", "PREVIEW")

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        Log.d(TAG, "Preview alarm scheduled")

        val calendar = Calendar.getInstance()
        //Uncomment the 3 lines below when moving to production
        //calendar.set(Calendar.HOUR_OF_DAY, 20)
        //calendar.set(Calendar.MINUTE, 0)
        //calendar.set(Calendar.SECOND, 0)
        //Test mode only
        calendar.add(Calendar.MINUTE, 1)

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            //calendar.add(Calendar.DAY_OF_YEAR, 1)
            calendar.add(Calendar.MINUTE, 1)
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }

    // ----------------------------
    // 10:05 PM Execution Alarm
    // ----------------------------

    private fun scheduleExecutionAlarm(context: Context) {

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AgentReceiver::class.java)
        intent.putExtra("PHASE", "EXECUTE")

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        Log.d(TAG, "Execution alarm scheduled")

        val calendar = Calendar.getInstance()

        //calendar.set(Calendar.HOUR_OF_DAY, 22)
        //calendar.set(Calendar.MINUTE, 5)
        //calendar.set(Calendar.SECOND, 0)
        //Test mode only
        calendar.add(Calendar.MINUTE, 1)

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            //calendar.add(Calendar.DAY_OF_YEAR, 1)
            calendar.add(Calendar.MINUTE, 1)
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }
}