package com.soma.cultagent.accessibility

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.soma.cultagent.automation.BookingConfirmation
import com.soma.cultagent.automation.DateSelector
import com.soma.cultagent.automation.SlotSelector
import com.soma.cultagent.automation.UiAutomation
import com.soma.cultagent.automation.UiScanner
import com.soma.cultagent.automation.UiTreeLogger
import com.soma.cultagent.execution.BookingManager

class CultAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "CultAgent"
        private const val CULT_PACKAGE = "fit.cure.android"
    }

    private var isStepInProgress = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        if (event == null) return

        // Only react to Cult app
        if (event.packageName != CULT_PACKAGE) return

        // Only react to meaningful UI updates
        if (
            event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) return

        Log.d(TAG, "Accessibility event received → ${BookingManager.currentState}")

        when (BookingManager.currentState) {

            BookingManager.BookingState.WAITING_FOR_APP -> {

                val root = rootInActiveWindow ?: return

                Log.d(TAG, "Cult UI detected")

                BookingManager.setState(
                    BookingManager.BookingState.FIND_BOOK_CLASS
                )
            }

            BookingManager.BookingState.FIND_BOOK_CLASS -> {

                if (isStepInProgress) return
                isStepInProgress = true

                val bookNode = UiScanner.findBookClassNode(this)

                if (bookNode != null) {

                    val clicked = UiAutomation.clickNode(bookNode)

                    if (clicked) {

                        Log.d(TAG, "Book class clicked successfully")

                        isStepInProgress = false

                        BookingManager.setState(
                            BookingManager.BookingState.SELECT_DATE
                        )

                    } else {

                        Log.e(TAG, "Found book node but click failed")

                        isStepInProgress = false
                    }

                } else {

                    // Node not found — log full UI tree so we can see what Cult shows
                    Log.e(TAG, "Book class node not found — dumping UI tree")

                    UiTreeLogger.logTree(this)

                    isStepInProgress = false
                }
            }

            BookingManager.BookingState.SELECT_DATE -> {

                if (isStepInProgress) return
                isStepInProgress = true

                Log.d(TAG, "Selecting date")

                DateSelector.selectDate(this, "8", "SUN")

                isStepInProgress = false
            }

            BookingManager.BookingState.SELECT_WORKOUT -> {

                if (isStepInProgress) return
                isStepInProgress = true

                Log.d(TAG, "Selecting workout slot")

                SlotSelector.selectSlot(this, "7:00 AM", "MAX STRENGTH")

                isStepInProgress = false
            }

            BookingManager.BookingState.CONFIRM_BOOKING -> {

                if (isStepInProgress) return
                isStepInProgress = true

                Log.d(TAG, "Handling booking confirmation")

                BookingConfirmation.handleConfirmation(this)

                isStepInProgress = false
            }

            BookingManager.BookingState.BOOKING_CONFIRMED -> {

                Log.d(TAG, "Booking confirmed successfully")

                BookingManager.reset()
            }

            BookingManager.BookingState.FAILED -> {

                Log.e(TAG, "Automation failed")

                BookingManager.reset()
            }

            else -> {}
        }
    }

    override fun onInterrupt() {
        Log.e(TAG, "Accessibility service interrupted")
    }
}