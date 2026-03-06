package com.soma.cultagent.automation

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import com.soma.cultagent.execution.BookingManager

object SlotSelector {

    private const val TAG = "CultAgent"

    fun selectSlot(
        service: AccessibilityService,
        targetTime: String,
        targetWorkout: String
    ) {

        val root = service.rootInActiveWindow ?: return

        val slotNode = findSlotContainer(root, targetTime)

        if (slotNode == null) {
            Log.d(TAG, "Slot time not visible yet → $targetTime")
            return
        }

        val workoutNode = findWorkoutNode(slotNode, targetWorkout)

        if (workoutNode != null) {

            Log.d(TAG, "Workout found → $targetWorkout")

            val clicked = UiAutomation.clickNode(workoutNode)

            if (clicked) {

                Log.d(TAG, "Workout clicked")

                BookingManager.setState(
                    BookingManager.BookingState.CONFIRM_BOOKING
                )
            }

        } else {

            Log.d(TAG, "Workout not available → $targetWorkout")

        }
    }

    private fun findSlotContainer(
        node: AccessibilityNodeInfo?,
        targetTime: String
    ): AccessibilityNodeInfo? {

        if (node == null) return null

        val desc = node.contentDescription?.toString() ?: ""

        if (desc.contains(targetTime)) {
            return node
        }

        for (i in 0 until node.childCount) {

            val result = findSlotContainer(
                node.getChild(i),
                targetTime
            )

            if (result != null) return result
        }

        return null
    }

    private fun findWorkoutNode(
        slotNode: AccessibilityNodeInfo,
        workoutName: String
    ): AccessibilityNodeInfo? {

        for (i in 0 until slotNode.childCount) {

            val child = slotNode.getChild(i) ?: continue

            val desc = child.contentDescription?.toString() ?: ""

            if (
                desc.uppercase().contains(workoutName.uppercase()) &&
                child.isClickable
            ) {
                return child
            }

            val deeper = findWorkoutNode(child, workoutName)
            if (deeper != null) return deeper
        }

        return null
    }
}