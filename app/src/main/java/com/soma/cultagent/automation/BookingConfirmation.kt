package com.soma.cultagent.automation

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import com.soma.cultagent.config.BookingLogStore
import com.soma.cultagent.execution.BookingManager
import com.soma.cultagent.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object BookingConfirmation {

    private const val TAG = "CultAgent"

    fun handleConfirmation(service: AccessibilityService) {

        val root = service.rootInActiveWindow ?: return

        val plan = BookingManager.currentPlan

        // 1️⃣ Check for PROCEED WITH BOOKING
        val proceedNode = findNode(root, "PROCEED WITH BOOKING")

        if (proceedNode != null) {
            Log.d(TAG, "Proceed with booking detected")
            if (proceedNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                Log.d(TAG, "Proceed clicked")
                return
            }
        }

        // 2️⃣ Check for BOOK NOW
        val bookNowNode = findNode(root, "BOOK NOW")

        if (bookNowNode != null) {
            Log.d(TAG, "BOOK NOW detected")
            if (bookNowNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                Log.d(TAG, "BOOK NOW clicked")
                return
            }
        }

        // 3️⃣ Check for WAITLISTED — must check before MARK ATTENDANCE
        val waitlistedNode = findNode(root, "LEAVE WAITLIST")
            ?: findNode(root, "WAITLISTED")
            ?: findNode(root, "YOU ARE WAITLISTED")

        if (waitlistedNode != null) {
            Log.d(TAG, "Booking waitlisted")

            NotificationHelper.notifyWaitlisted(service)

            plan?.let {
                CoroutineScope(Dispatchers.IO).launch {
                    BookingLogStore.logWaitlisted(
                        service,
                        it.workoutType.displayName,
                        it.slotTime,
                        it.date
                    )
                }
            }

            BookingManager.setState(BookingManager.BookingState.BOOKING_CONFIRMED)
            return
        }

        // 4️⃣ Check for MARK ATTENDANCE (booking fully confirmed)
        val markAttendance = findNode(root, "MARK ATTENDANCE")

        if (markAttendance != null) {
            Log.d(TAG, "Booking confirmed")

            NotificationHelper.notifySuccess(service)

            plan?.let {
                CoroutineScope(Dispatchers.IO).launch {
                    BookingLogStore.logSuccess(
                        service,
                        it.workoutType.displayName,
                        it.slotTime,
                        it.date
                    )
                }
            }

            BookingManager.setState(BookingManager.BookingState.BOOKING_CONFIRMED)
            return
        }

        Log.d(TAG, "Waiting for confirmation screen...")
    }

    // Checks both text and contentDescription
    private fun findNode(
        node: AccessibilityNodeInfo?,
        keyword: String
    ): AccessibilityNodeInfo? {

        if (node == null) return null

        val text = node.text?.toString()?.uppercase() ?: ""
        val desc = node.contentDescription?.toString()?.uppercase() ?: ""

        if (
            (text.contains(keyword) || desc.contains(keyword)) &&
            node.isClickable
        ) {
            return node
        }

        for (i in 0 until node.childCount) {
            val result = findNode(node.getChild(i), keyword)
            if (result != null) return result
        }

        return null
    }
}