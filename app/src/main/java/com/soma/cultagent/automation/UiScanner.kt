package com.soma.cultagent.automation

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo

object UiScanner {

    private const val TAG = "CultAgent"

    private val BOOK_CLASS_KEYWORDS = listOf(
        "book a cult class",
        "book class",
        "book a class",
        "explore classes",
        "classes",
        "book"
    )

    fun findBookClassNode(service: AccessibilityService): AccessibilityNodeInfo? {

        val root = service.rootInActiveWindow ?: run {
            Log.e(TAG, "rootInActiveWindow is null")
            return null
        }

        for (keyword in BOOK_CLASS_KEYWORDS) {
            val match = UiAutomation.findNodeByKeyword(root, keyword)
            if (match != null) {
                Log.d(TAG, "findBookClassNode matched on keyword → '$keyword'")
                return match
            }
        }

        Log.e(TAG, "findBookClassNode — no match found for any keyword")
        return null
    }
}