package com.soma.cultagent.execution

import android.util.Log
import com.soma.cultagent.model.BookingPlan
import com.soma.cultagent.model.WorkoutType

object BookingManager {

    private const val TAG = "CultAgent"

    enum class BookingState {

        IDLE,

        WAITING_FOR_APP,

        FIND_BOOK_CLASS,

        CLICK_BOOK_CLASS,

        SELECT_DATE,

        SELECT_WORKOUT,

        SELECT_SLOT,

        CONFIRM_BOOKING,

        BOOKING_CONFIRMED,

        DONE,

        FAILED
    }

    var currentState: BookingState = BookingState.IDLE
        private set

    var automationActive: Boolean = false
        private set

    // Resolved booking plan — set before automation starts
    // Read by CultAccessibilityService during each step
    var currentPlan: BookingPlan? = null
        private set

    /**
     * Starts the automation pipeline with a resolved plan
     */
    fun startBooking(plan: BookingPlan) {

        currentPlan = plan

        automationActive = true

        setState(BookingState.WAITING_FOR_APP)

        Log.d(TAG, "Booking automation started")
        Log.d(TAG, "Plan → ${plan.workoutType.displayName} | ${plan.slotTime} | ${plan.date}")
    }

    /**
     * Change automation state
     */
    fun setState(state: BookingState) {

        currentState = state

        Log.d(TAG, "Booking state → $state")
    }

    /**
     * Reset automation
     */
    fun reset() {

        automationActive = false

        currentState = BookingState.IDLE

        currentPlan = null

        Log.d(TAG, "Booking automation reset")
    }
}