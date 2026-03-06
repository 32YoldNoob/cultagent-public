package com.soma.cultagent.automation

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import com.soma.cultagent.execution.BookingManager

object DateSelector {

    private const val TAG = "CultAgent"

    private const val MAX_SWIPES = 5

    private var swipeCount = 0

    fun selectDate(
        service: AccessibilityService,
        targetDayNumber: String,
        targetDayName: String
    ) {

        val root = service.rootInActiveWindow ?: return

        val node = findDateNode(root, targetDayNumber, targetDayName)

        if (node != null) {

            Log.d(TAG, "Target date found → $targetDayNumber $targetDayName")

            swipeCount = 0

            val clicked = UiAutomation.clickNode(node)

            if (clicked) {

                Log.d(TAG, "Date clicked")

                BookingManager.setState(
                    BookingManager.BookingState.SELECT_WORKOUT
                )
            }

        } else {

            if (swipeCount >= MAX_SWIPES) {

                Log.e(TAG, "Date not found after $MAX_SWIPES swipes")

                swipeCount = 0

                BookingManager.setState(
                    BookingManager.BookingState.FAILED
                )

                return
            }

            swipeCount++

            Log.d(TAG, "Date not visible → swipe attempt $swipeCount")

            UiGesture.swipeLeft(service)

            // Wait for UI to settle before next scan
            Handler(Looper.getMainLooper()).postDelayed({

            }, 600)
        }
    }

    private fun findDateNode(
        node: AccessibilityNodeInfo?,
        targetDayNumber: String,
        targetDayName: String
    ): AccessibilityNodeInfo? {

        if (node == null) return null

        val desc = node.contentDescription?.toString() ?: ""

        if (
            desc.contains(targetDayNumber) &&
            desc.uppercase().contains(targetDayName.uppercase())
        ) {
            return node
        }

        for (i in 0 until node.childCount) {

            val result = findDateNode(
                node.getChild(i),
                targetDayNumber,
                targetDayName
            )

            if (result != null) return result
        }

        return null
    }
}