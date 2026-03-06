package com.soma.cultagent.ui

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.soma.cultagent.R
import com.soma.cultagent.execution.AgentReceiver
import com.soma.cultagent.scheduler.AlarmScheduler

class MainActivity : AppCompatActivity() {
    companion object {
        private const val TAG = "CultAgent"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        Log.d(TAG, "MainActivity started")

        requestNotificationPermission()

        checkExactAlarmPermission()

        val agentSwitch = findViewById<SwitchCompat>(R.id.agentSwitch)

        val testButton = findViewById<Button>(R.id.testExecutionButton)

        // Enable/disable agent
        agentSwitch.setOnCheckedChangeListener { _, isChecked ->

            if (isChecked) {

                Log.d(TAG, "Agent enabled")

                AlarmScheduler.scheduleAlarms(this)

            } else {

                Log.d(TAG, "Agent disabled")

            }
        }

        // Manual EXECUTE trigger (testing only)
        testButton.setOnClickListener {

            Log.d(TAG, "Manual EXECUTE triggered")

            val intent = Intent(this, AgentReceiver::class.java)

            intent.putExtra("PHASE", "EXECUTE")

            sendBroadcast(intent)
        }
    }

    /**
     * Android 13+ Notification permission
     */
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
                    100
                )
            }
        }
    }

    /**
     * Android 12+ Exact alarm permission
     */
    private fun checkExactAlarmPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

            if (!alarmManager.canScheduleExactAlarms()) {

                Log.d(TAG, "Requesting exact alarm permission")

                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)

                startActivity(intent)
            }
        }
    }
}