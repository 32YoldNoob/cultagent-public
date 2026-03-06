package com.soma.cultagent.automation

import android.view.accessibility.AccessibilityNodeInfo

object UiClicker {

    fun click(node: AccessibilityNodeInfo?): Boolean {

        var current = node

        while (current != null) {

            if (current.isClickable) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }

            current = current.parent
        }

        return false
    }
}