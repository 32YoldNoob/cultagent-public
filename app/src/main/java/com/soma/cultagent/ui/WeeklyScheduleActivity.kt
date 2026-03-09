package com.soma.cultagent.ui

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.soma.cultagent.R
import com.soma.cultagent.config.DaySchedule
import com.soma.cultagent.config.ScheduleStore
import com.soma.cultagent.model.WorkoutType
import kotlinx.coroutines.launch
import java.time.DayOfWeek

class WeeklyScheduleActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "CultAgent"

        val SLOT_TIMES = listOf(
            "6:00 AM", "6:30 AM", "7:00 AM", "7:30 AM",
            "8:00 AM", "8:30 AM", "9:00 AM", "9:30 AM",
            "10:00 AM", "10:30 AM", "11:00 AM"
        )
    }

    // Spinner pairs per day — (workoutSpinner, slotSpinner)
    private lateinit var spinners: Map<DayOfWeek, Pair<Spinner, Spinner>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weekly_schedule)

        supportActionBar?.title = "Weekly Schedule"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        bindSpinners()
        populateSpinners()
        loadSavedSchedule()
        setClickListeners()
    }

    // ----------------------------
    // Bind spinner views
    // ----------------------------

    private fun bindSpinners() {
        spinners = mapOf(
            DayOfWeek.MONDAY    to Pair(findViewById(R.id.spinnerMonWorkout), findViewById(R.id.spinnerMonSlot)),
            DayOfWeek.TUESDAY   to Pair(findViewById(R.id.spinnerTueWorkout), findViewById(R.id.spinnerTueSlot)),
            DayOfWeek.WEDNESDAY to Pair(findViewById(R.id.spinnerWedWorkout), findViewById(R.id.spinnerWedSlot)),
            DayOfWeek.THURSDAY  to Pair(findViewById(R.id.spinnerThuWorkout), findViewById(R.id.spinnerThuSlot)),
            DayOfWeek.FRIDAY    to Pair(findViewById(R.id.spinnerFriWorkout), findViewById(R.id.spinnerFriSlot)),
            DayOfWeek.SATURDAY  to Pair(findViewById(R.id.spinnerSatWorkout), findViewById(R.id.spinnerSatSlot)),
            DayOfWeek.SUNDAY    to Pair(findViewById(R.id.spinnerSunWorkout), findViewById(R.id.spinnerSunSlot))
        )
    }

    // ----------------------------
    // Populate dropdowns with options
    // ----------------------------

    private fun populateSpinners() {

        val workoutNames = WorkoutType.entries.map { it.displayName }

        val workoutAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            workoutNames
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        val slotAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            SLOT_TIMES
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinners.values.forEach { (workoutSpinner, slotSpinner) ->
            workoutSpinner.adapter = workoutAdapter
            slotSpinner.adapter = slotAdapter
        }
    }

    // ----------------------------
    // Load saved schedule into spinners
    // ----------------------------

    private fun loadSavedSchedule() {

        lifecycleScope.launch {

            ScheduleStore.getWeeklyScheduleFlow(this@WeeklyScheduleActivity)
                .collect { schedule ->

                    spinners.forEach { (day, pair) ->

                        val (workoutSpinner, slotSpinner) = pair
                        val daySchedule = schedule[day] ?: return@forEach

                        // Set workout selection
                        val workoutIndex = WorkoutType.entries
                            .indexOfFirst { it == daySchedule.workoutType }
                        if (workoutIndex >= 0) workoutSpinner.setSelection(workoutIndex)

                        // Set slot selection
                        val slotIndex = SLOT_TIMES.indexOf(daySchedule.slotTime)
                        if (slotIndex >= 0) slotSpinner.setSelection(slotIndex)
                    }
                }
        }
    }

    // ----------------------------
    // Save and Reset buttons
    // ----------------------------

    private fun setClickListeners() {

        findViewById<Button>(R.id.btnSaveSchedule).setOnClickListener {

            val newSchedule = mutableMapOf<DayOfWeek, DaySchedule>()

            spinners.forEach { (day, pair) ->

                val (workoutSpinner, slotSpinner) = pair

                val workoutType = WorkoutType.entries[workoutSpinner.selectedItemPosition]
                val slotTime = SLOT_TIMES[slotSpinner.selectedItemPosition]

                newSchedule[day] = DaySchedule(workoutType, slotTime)
            }

            lifecycleScope.launch {
                ScheduleStore.saveWeeklySchedule(
                    this@WeeklyScheduleActivity,
                    newSchedule
                )
                Log.d(TAG, "Weekly schedule saved")
                Toast.makeText(
                    this@WeeklyScheduleActivity,
                    "Schedule saved",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }

        findViewById<Button>(R.id.btnResetDefault).setOnClickListener {

            lifecycleScope.launch {
                ScheduleStore.resetToDefault(this@WeeklyScheduleActivity)
                Log.d(TAG, "Schedule reset to default")
                Toast.makeText(
                    this@WeeklyScheduleActivity,
                    "Reset to default",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}