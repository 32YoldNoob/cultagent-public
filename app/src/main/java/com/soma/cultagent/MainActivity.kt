package com.soma.cultagent

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.widget.Button
import androidx.appcompat.app.AlertDialog


class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestNotificationPermission()
        checkExactAlarmPermission()

        val agentSwitch = findViewById<Switch>(R.id.agentSwitch)

        val savedState = loadAgentState()
        agentSwitch.isChecked = savedState

        if (savedState) {
            scheduleAlarms()
        }

        agentSwitch.setOnCheckedChangeListener { _, isChecked ->

            saveAgentState(isChecked)

            if (isChecked) {
                scheduleAlarms()
                showNotification("Agent Enabled")
            } else {
                cancelAlarms()
                showNotification("Agent Disabled")
            }
        }
        val testButton = findViewById<Button>(R.id.testExecuteBtn)

        testButton.setOnClickListener {
            val intent = Intent(this, AgentReceiver::class.java)
            intent.putExtra("PHASE", "EXECUTE")
            sendBroadcast(intent)
        }
    }

    private fun saveAgentState(enabled: Boolean) {
        val prefs = getSharedPreferences("cult_agent_prefs", MODE_PRIVATE)
        prefs.edit().putBoolean("agent_enabled", enabled).apply()
    }

    private fun loadAgentState(): Boolean {
        val prefs = getSharedPreferences("cult_agent_prefs", MODE_PRIVATE)
        return prefs.getBoolean("agent_enabled", false)
    }

    // ==============================
    // 🔔 Dual Alarm Scheduler
    // ==============================

    private fun scheduleAlarms() {

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 8:00 PM Preview
        schedulePhaseAlarm(alarmManager, 20, 0, "PREVIEW", 1001)
        //schedulePhaseAlarm(alarmManager, 16, 43, "PREVIEW", 1001)

        // 10:05 PM Execute
        schedulePhaseAlarm(alarmManager, 22, 5, "EXECUTE", 1002)

        showNotification("Preview + Execute alarms scheduled")
    }

    private fun schedulePhaseAlarm(
        alarmManager: AlarmManager,
        hour: Int,
        minute: Int,
        phase: String,
        requestCode: Int
    ) {

        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, hour)
        calendar.set(java.util.Calendar.MINUTE, minute)
        calendar.set(java.util.Calendar.SECOND, 0)

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }

        val intent = Intent(this, AgentReceiver::class.java)
        intent.putExtra("PHASE", phase)

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }

    // ==============================
    // 🔐 Permissions
    // ==============================

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    200
                )
            }
        }
    }

    private fun checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(
                    android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                )
                startActivity(intent)
            }
        }
    }

    // ==============================
    // 🧪 Simple Notification Helper
    // ==============================

    private fun showNotification(message: String) {
        val intent = Intent(this, AgentReceiver::class.java)
        intent.putExtra("PHASE", message)
        sendBroadcast(intent)
    }
    // ==============================
    // Cancel Alarms Properly
    // ==============================

    private fun cancelAlarms() {

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        cancelPhaseAlarm(alarmManager, "PREVIEW", 1001)
        cancelPhaseAlarm(alarmManager, "EXECUTE", 1002)

        showNotification("All alarms cancelled")
    }

    private fun cancelPhaseAlarm(
        alarmManager: AlarmManager,
        phase: String,
        requestCode: Int
    ) {
        val intent = Intent(this, AgentReceiver::class.java)
        intent.putExtra("PHASE", phase)

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }

    private fun showAppMissingDialog(packageName: String) {
        AlertDialog.Builder(this)
            .setTitle("App Not Found")
            .setMessage("The required app is not installed or cannot be opened.")
            .setPositiveButton("Install") { _, _ ->
                AppLauncher.openPlayStore(this, packageName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}