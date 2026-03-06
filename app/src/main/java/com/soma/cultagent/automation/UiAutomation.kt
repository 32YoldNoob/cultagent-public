package com.soma.cultagent.automation

import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo

object UiAutomation {

    private const val TAG = "CultAgent"

    fun findNodeByKeyword(
        node: AccessibilityNodeInfo?,
        keyword: String
    ): AccessibilityNodeInfo? {

        if (node == null) return null

        val text = node.text?.toString()?.uppercase() ?: ""
        val desc = node.contentDescription?.toString()?.uppercase() ?: ""

        if (
            text.contains(keyword.uppercase()) ||
            desc.contains(keyword.uppercase())
        ) {
            Log.d(TAG, "Node matched keyword → '$keyword' | text='$text' desc='$desc'")
            // Return node regardless of clickability — clickNode() will walk up to parent
            return node
        }

        for (i in 0 until node.childCount) {
            val result = findNodeByKeyword(node.getChild(i), keyword)
            if (result != null) return result
        }

        return null
    }

    fun clickNode(node: AccessibilityNodeInfo): Boolean {

        val clickableNode = findClickableParent(node)

        if (clickableNode == null) {
            Log.e(TAG, "No clickable parent found for node: ${node.text ?: node.contentDescription}")
            return false
        }

        Log.d(TAG, "Clicking node → text='${clickableNode.text}' desc='${clickableNode.contentDescription}'")

        return clickableNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    fun findClickableParent(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {

        var current = node

        while (current != null) {
            if (current.isClickable) return current
            current = current.parent
        }

        return null
    }
}