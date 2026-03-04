package com.soma.cultagent

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class CultAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        if (event == null) return
        if (event.packageName != "fit.cure.android") return

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) return

        when (BookingManager.currentState) {

            BookingManager.BookingState.SELECTING_DATE -> {

                when (DebugConfig.dateSelectionMode) {

                    DebugConfig.DateSelectionMode.PRODUCTION -> {
                        selectTargetDate()
                    }

                    DebugConfig.DateSelectionMode.TEST_SELECT_TODAY -> {
                        selectTodayDate()
                    }

                    DebugConfig.DateSelectionMode.TEST_SELECT_FIRST_VISIBLE -> {
                        selectFirstVisibleDate()
                    }
                }
            }

            else -> {}
        }
    }

    override fun onInterrupt() {
        // Required override
    }
    private fun selectTargetDate() {
        val targetDate = TargetDateResolver.getTargetDate()
        val node = UiActions.findNodeByText(this, targetDate)

        if (node != null) {
            val clicked = UiActions.clickNode(node)
            if (clicked) {
                BookingManager.setState(
                    BookingManager.BookingState.SELECTING_SLOT
                )
            }
        }
    }

    private fun selectTodayDate() {
        val today = java.time.LocalDate.now().toString()
        val node = UiActions.findNodeByText(this, today)

        if (node != null) {
            val clicked = UiActions.clickNode(node)
            if (clicked) {
                BookingManager.setState(
                    BookingManager.BookingState.SELECTING_SLOT
                )
            }
        }
    }

    private fun selectFirstVisibleDate() {
        val root = rootInActiveWindow ?: return

        val dateNodes = root.findAccessibilityNodeInfosByText("-")

        if (!dateNodes.isNullOrEmpty()) {
            val clicked = UiActions.clickNode(dateNodes.first())
            if (clicked) {
                BookingManager.setState(
                    BookingManager.BookingState.SELECTING_SLOT
                )
            }
        }
    }
}