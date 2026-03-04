package com.soma.cultagent

object BookingManager {

    enum class BookingState {
        IDLE,
        WAITING_FOR_APP,
        WAITING_FOR_HOME_SCREEN,
        SELECTING_DATE,
        SELECTING_SLOT,
        CONFIRMING,
        DONE,
        FAILED
    }

    var currentState: BookingState = BookingState.IDLE
    private var stateStartTime: Long = 0

    fun setState(newState: BookingState) {
        currentState = newState
        stateStartTime = System.currentTimeMillis()
    }

    fun hasTimedOut(timeoutMs: Long): Boolean {
        return System.currentTimeMillis() - stateStartTime > timeoutMs
    }
    fun reset() {
        currentState = BookingState.IDLE
    }
}