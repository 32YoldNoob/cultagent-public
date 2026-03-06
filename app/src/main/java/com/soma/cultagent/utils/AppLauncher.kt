package com.soma.cultagent.utils
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.app.PendingIntent
import android.util.Log

object AppLauncher {

    private const val CULT_PACKAGE = "fit.cure.android"
    private const val CULT_ACTIVITY = "fit.cure.android.MainActivityDefault"

    fun launchViaPendingIntent(context: Context) {

        val intent = Intent().apply {
            setClassName(CULT_PACKAGE, CULT_ACTIVITY)
            addCategory(Intent.CATEGORY_LAUNCHER)
            action = Intent.ACTION_MAIN
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE)
                as AlarmManager
        Log.d("CultAgent", "Cult app launch scheduled via AlarmManager")
    }
}