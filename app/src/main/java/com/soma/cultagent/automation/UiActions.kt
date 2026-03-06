package com.soma.cultagent.automation

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

object UiActions {

    fun findNodeByText(
        service: AccessibilityService,
        text: String
    ): AccessibilityNodeInfo? {

        val root = service.rootInActiveWindow ?: return null

        val nodes = root.findAccessibilityNodeInfosByText(text)

        if (!nodes.isNullOrEmpty()) {
            return nodes.first()
        }

        return null
    }

    fun clickNode(node: AccessibilityNodeInfo?): Boolean {

        if (node == null) return false

        if (node.isClickable) {
            return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }

        val parent = node.parent ?: return false

        if (parent.isClickable) {
            return parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }

        return false
    }
}