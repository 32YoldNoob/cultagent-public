package com.soma.cultagent.execution

import android.util.Log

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

    /**
     * Starts the automation pipeline
     */
    fun startBooking() {

        automationActive = true

        setState(BookingState.WAITING_FOR_APP)

        Log.d(TAG, "Booking automation started")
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

        Log.d(TAG, "Booking automation reset")
    }
}