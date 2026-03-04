package com.soma.cultagent

import android.app.ActivityManager
import android.content.Context
import android.content.Intent

object AppUtils {

    fun isAppInForeground(context: Context, packageName: String): Boolean {

        val activityManager =
            context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

        val runningApps = activityManager.runningAppProcesses ?: return false

        for (process in runningApps) {
            if (process.importance ==
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
            ) {
                if (process.processName == packageName) {
                    return true
                }
            }
        }

        return false
    }

    fun launchApp(context: Context, packageName: String) {

        val pm = context.packageManager

        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        intent.setPackage(packageName)

        val resolveInfoList = pm.queryIntentActivities(intent, 0)

        if (resolveInfoList.isNullOrEmpty()) {
            android.util.Log.e("CultAgent", "No launcher activity found for $packageName")
            return
        }

        val activityInfo = resolveInfoList[0].activityInfo

        val launchIntent = Intent(Intent.ACTION_MAIN)
        launchIntent.addCategory(Intent.CATEGORY_LAUNCHER)
        launchIntent.setClassName(packageName, activityInfo.name)
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        android.util.Log.d("CultAgent", "Launching ${activityInfo.name}")

        context.startActivity(launchIntent)
    }
}