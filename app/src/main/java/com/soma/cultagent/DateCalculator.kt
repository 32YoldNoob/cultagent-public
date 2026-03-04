package com.soma.cultagent

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateCalculator {

    fun calculateTargetWorkout(): Pair<String, WorkoutPlan> {

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, 4)

        val targetDate = calendar.time
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        val workoutPlan = when (dayOfWeek) {

            Calendar.MONDAY ->
                WorkoutPlan("HRX", "08:00 AM")

            Calendar.TUESDAY ->
                WorkoutPlan("HRX", "07:00 AM")

            Calendar.WEDNESDAY ->
                WorkoutPlan("HRX", "08:00 AM")

            Calendar.THURSDAY ->
                WorkoutPlan("HRX", "07:00 AM")

            Calendar.FRIDAY ->
                WorkoutPlan("HRX", "08:00 AM")

            Calendar.SATURDAY ->
                WorkoutPlan("Max Strength", "08:00 AM")

            Calendar.SUNDAY ->
                WorkoutPlan("Recovery", "08:00 AM")

            else ->
                WorkoutPlan("Unknown", "Unknown")
        }

        val formattedDate = SimpleDateFormat(
            "EEEE, dd MMM yyyy",
            Locale.getDefault()
        ).format(targetDate)

        return Pair(formattedDate, workoutPlan)
    }
}