package com.soma.cultagent.automation

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo

object UiTreeLogger {

    private const val TAG = "CultUI"

    fun logTree(service: AccessibilityService) {

        val root = service.rootInActiveWindow ?: return

        traverse(root, 0)
    }

    private fun traverse(node: AccessibilityNodeInfo?, depth: Int) {

        if (node == null) return

        val indent = " ".repeat(depth * 2)

        val text = node.text ?: ""
        val desc = node.contentDescription ?: ""
        val id = node.viewIdResourceName ?: ""
        val clickable = node.isClickable

        Log.d(
            TAG,
            "$indent Node → text=[$text] desc=[$desc] id=[$id] clickable=$clickable"
        )

        for (i in 0 until node.childCount) {
            traverse(node.getChild(i), depth + 1)
        }
    }
}