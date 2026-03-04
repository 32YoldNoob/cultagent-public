package com.soma.cultagent

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo

object UiActions {

    fun findNodeByText(
        service: AccessibilityService,
        text: String
    ): AccessibilityNodeInfo? {
        val root = service.rootInActiveWindow ?: return null
        val nodes = root.findAccessibilityNodeInfosByText(text)
        return nodes?.firstOrNull()
    }

    fun clickNode(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false

        if (node.isClickable) {
            return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }

        // climb up to clickable parent
        var parent = node.parent
        while (parent != null) {
            if (parent.isClickable) {
                return parent.performAction(
                    AccessibilityNodeInfo.ACTION_CLICK
                )
            }
            parent = parent.parent
        }

        return false
    }

    fun scrollHorizontal(service: AccessibilityService): Boolean {

        val root = service.rootInActiveWindow ?: return false

        val scrollable = findHorizontalScrollable(root) ?: return false

        return scrollable.performAction(
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        )
    }

    private fun findHorizontalScrollable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {

        if (node == null) return null

        if (node.isScrollable) {
            val bounds = android.graphics.Rect()
            node.getBoundsInScreen(bounds)

            // Horizontal container is usually wider than tall
            if (bounds.width() > bounds.height()) {
                return node
            }
        }

        for (i in 0 until node.childCount) {
            val result = findHorizontalScrollable(node.getChild(i))
            if (result != null) return result
        }

        return null
    }
}