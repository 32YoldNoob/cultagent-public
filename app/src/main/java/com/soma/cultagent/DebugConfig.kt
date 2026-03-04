package com.soma.cultagent

object DebugConfig {

    enum class DateSelectionMode {
        PRODUCTION,
        TEST_SELECT_TODAY,
        TEST_SELECT_FIRST_VISIBLE
    }

    var dateSelectionMode: DateSelectionMode =
        DateSelectionMode.PRODUCTION
}