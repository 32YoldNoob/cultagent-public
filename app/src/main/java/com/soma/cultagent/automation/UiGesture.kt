package com.soma.cultagent.automation

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.util.Log

object UiGesture {

    private const val TAG = "CultAgent"

    fun swipeLeft(service: AccessibilityService) {

        val displayWidth = service.resources.displayMetrics.widthPixels
        val displayHeight = service.resources.displayMetrics.heightPixels

        val startX = (displayWidth * 0.8).toFloat()
        val endX = (displayWidth * 0.2).toFloat()
        val y = (displayHeight * 0.3).toFloat()

        val path = Path()

        path.moveTo(startX, y)
        path.lineTo(endX, y)

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    path,
                    0,
                    300
                )
            )
            .build()

        service.dispatchGesture(gesture, null, null)

        Log.d(TAG, "Swipe gesture executed")

        Handler(Looper.getMainLooper()).postDelayed({
            // allow UI to update
        }, 500)
    }
}