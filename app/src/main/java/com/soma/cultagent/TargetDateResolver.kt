package com.soma.cultagent

import java.time.format.TextStyle
import java.util.Locale

object TargetDateResolver {

    fun getTargetDate(): String {

        val now = TimeProvider.now()

        val targetDate =
            if (now.hour > 22 ||
                (now.hour == 22 && now.minute >= 5)
            ) {
                now.plusDays(1).toLocalDate()
            } else {
                now.toLocalDate()
            }

        val dayOfMonth = targetDate.dayOfMonth
        val dayName = targetDate.dayOfWeek
            .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

        return "$dayOfMonth $dayName"
    }
}