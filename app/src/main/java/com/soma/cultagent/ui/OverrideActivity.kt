package com.soma.cultagent.ui

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.soma.cultagent.R
import com.soma.cultagent.config.OverrideBooking
import com.soma.cultagent.config.ScheduleStore
import com.soma.cultagent.model.WorkoutType
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class OverrideActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "CultAgent"
    }

    private lateinit var tvTargetDate: TextView
    private lateinit var spinnerWorkout: Spinner
    private lateinit var spinnerSlot: Spinner
    private lateinit var btnSaveOverride: Button
    private lateinit var btnClearOverride: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_override)

        supportActionBar?.title = "Override Next Booking"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        bindViews()
        setTargetDate()
        populateSpinners()
        loadExistingOverride()
        setClickListeners()
    }

    // ----------------------------
    // View binding
    // ----------------------------

    private fun bindViews() {
        tvTargetDate = findViewById(R.id.tvOverrideTargetDate)
        spinnerWorkout = findViewById(R.id.spinnerOverrideWorkout)
        spinnerSlot = findViewById(R.id.spinnerOverrideSlot)
        btnSaveOverride = findViewById(R.id.btnSaveOverride)
        btnClearOverride = findViewById(R.id.btnClearOverride)
    }

    // ----------------------------
    // Show computed target date (today + 4) — read only
    // ----------------------------

    private fun setTargetDate() {
        val targetDate = LocalDate.now().plusDays(4)
        tvTargetDate.text = targetDate.format(
            DateTimeFormatter.ofPattern("d MMM yyyy")
        )
    }

    // ----------------------------
    // Populate dropdowns
    // ----------------------------

    private fun populateSpinners() {

        val workoutNames = WorkoutType.entries.map { it.displayName }

        spinnerWorkout.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            workoutNames
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinnerSlot.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            WeeklyScheduleActivity.SLOT_TIMES
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
    }

    // ----------------------------
    // If override already set, pre-select it in spinners
    // ----------------------------

    private fun loadExistingOverride() {

        lifecycleScope.launch {

            ScheduleStore.getOverrideFlow(this@OverrideActivity).collect { override ->

                if (override != null) {

                    val workoutIndex = WorkoutType.entries
                        .indexOfFirst { it == override.workoutType }
                    if (workoutIndex >= 0) spinnerWorkout.setSelection(workoutIndex)

                    val slotIndex = WeeklyScheduleActivity.SLOT_TIMES
                        .indexOf(override.slotTime)
                    if (slotIndex >= 0) spinnerSlot.setSelection(slotIndex)
                }
            }
        }
    }

    // ----------------------------
    // Save and Clear
    // ----------------------------

    private fun setClickListeners() {

        btnSaveOverride.setOnClickListener {

            val workoutType = WorkoutType.entries[spinnerWorkout.selectedItemPosition]
            val slotTime = WeeklyScheduleActivity.SLOT_TIMES[spinnerSlot.selectedItemPosition]

            lifecycleScope.launch {

                ScheduleStore.saveOverride(
                    this@OverrideActivity,
                    OverrideBooking(workoutType, slotTime)
                )

                Log.d(TAG, "Override saved → ${workoutType.displayName} | $slotTime")

                Toast.makeText(
                    this@OverrideActivity,
                    "Override saved for ${workoutType.displayName} at $slotTime",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
        }

        btnClearOverride.setOnClickListener {

            lifecycleScope.launch {

                ScheduleStore.clearOverride(this@OverrideActivity)

                Log.d(TAG, "Override cleared")

                Toast.makeText(
                    this@OverrideActivity,
                    "Override cleared",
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