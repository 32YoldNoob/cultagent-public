package com.soma.cultagent.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {

        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {

            Log.d("CultAgent", "Device rebooted — rescheduling alarms")

            // Later we will reschedule alarms here
            // AlarmScheduler.scheduleAlarms(context)

        }

    }
}