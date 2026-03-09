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
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.soma.cultagent.R
import com.soma.cultagent.config.ScheduleStore
import com.soma.cultagent.execution.AgentReceiver
import com.soma.cultagent.scheduler.AlarmScheduler
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "CultAgent"
    }

    // Views
    private lateinit var agentSwitch: SwitchCompat
    private lateinit var bookingPlanCard: CardView
    private lateinit var agentDisabledCard: CardView
    private lateinit var tvTargetDate: TextView
    private lateinit var tvWorkoutType: TextView
    private lateinit var tvSlotTime: TextView
    private lateinit var tvPlanSource: TextView
    private lateinit var btnEditSchedule: TextView
    private lateinit var btnOverride: TextView
    private lateinit var btnBookingLogs: TextView
    private lateinit var testExecutionButton: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Log.d(TAG, "MainActivity started")

        bindViews()
        requestNotificationPermission()
        checkExactAlarmPermission()
        observeDashboard()
        setClickListeners()
    }

    // ----------------------------
    // View binding
    // ----------------------------

    private fun bindViews() {
        agentSwitch = findViewById(R.id.agentSwitch)
        bookingPlanCard = findViewById(R.id.bookingPlanCard)
        agentDisabledCard = findViewById(R.id.agentDisabledCard)
        tvTargetDate = findViewById(R.id.tvTargetDate)
        tvWorkoutType = findViewById(R.id.tvWorkoutType)
        tvSlotTime = findViewById(R.id.tvSlotTime)
        tvPlanSource = findViewById(R.id.tvPlanSource)
        btnEditSchedule = findViewById(R.id.btnEditSchedule)
        btnOverride = findViewById(R.id.btnOverride)
        btnBookingLogs = findViewById(R.id.btnBookingLogs)
        testExecutionButton = findViewById(R.id.testExecutionButton)
    }

    // ----------------------------
    // Observe DataStore and update dashboard
    // ----------------------------

    private fun observeDashboard() {

        lifecycleScope.launch {

            // Observe agent toggle state
            ScheduleStore.getAgentEnabledFlow(this@MainActivity).collect { enabled ->

                agentSwitch.isChecked = enabled

                if (enabled) {
                    bookingPlanCard.visibility = View.VISIBLE
                    agentDisabledCard.visibility = View.GONE
                } else {
                    bookingPlanCard.visibility = View.GONE
                    agentDisabledCard.visibility = View.VISIBLE
                }
            }
        }

        lifecycleScope.launch {

            // Combine weekly schedule + override to show resolved plan
            combine(
                ScheduleStore.getWeeklyScheduleFlow(this@MainActivity),
                ScheduleStore.getOverrideFlow(this@MainActivity)
            ) { schedule, override ->
                Pair(schedule, override)
            }.collect { (_, override) ->

                val targetDate = java.time.LocalDate.now().plusDays(4)
                val dateLabel = targetDate.format(
                    java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy")
                )

                if (override != null) {
                    tvTargetDate.text = dateLabel
                    tvWorkoutType.text = override.workoutType.displayName
                    tvSlotTime.text = override.slotTime
                    tvPlanSource.text = "Override"
                    tvPlanSource.setBackgroundResource(R.drawable.bg_badge_orange)
                } else {
                    val dayOfWeek = targetDate.dayOfWeek
                    val daySchedule = ScheduleStore.DEFAULT_SCHEDULE[dayOfWeek]

                    tvTargetDate.text = dateLabel
                    tvWorkoutType.text = daySchedule?.workoutType?.displayName ?: "—"
                    tvSlotTime.text = daySchedule?.slotTime ?: "—"
                    tvPlanSource.text = "Weekly Schedule"
                    tvPlanSource.setBackgroundResource(R.drawable.bg_badge_blue)
                }
            }
        }
    }

    // ----------------------------
    // Click listeners
    // ----------------------------

    private fun setClickListeners() {

        agentSwitch.setOnCheckedChangeListener { _, isChecked ->

            lifecycleScope.launch {
                ScheduleStore.setAgentEnabled(this@MainActivity, isChecked)
            }

            if (isChecked) {
                Log.d(TAG, "Agent enabled")
                AlarmScheduler.scheduleAlarms(this)
            } else {
                Log.d(TAG, "Agent disabled")
            }
        }

        btnEditSchedule.setOnClickListener {
            startActivity(Intent(this, WeeklyScheduleActivity::class.java))
        }

        btnOverride.setOnClickListener {
            startActivity(Intent(this, OverrideActivity::class.java))
        }

        btnBookingLogs.setOnClickListener {
            startActivity(Intent(this, BookingLogsActivity::class.java))
        }

        testExecutionButton.setOnClickListener {
            Log.d(TAG, "Manual EXECUTE triggered")
            val intent = Intent(this, AgentReceiver::class.java)
            intent.putExtra("PHASE", "EXECUTE")
            sendBroadcast(intent)
        }
    }

    // ----------------------------
    // Permissions
    // ----------------------------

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

    private fun checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.d(TAG, "Requesting exact alarm permission")
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
            }
        }
    }
}