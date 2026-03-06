package com.soma.cultagent.model

enum class BookingState {

    IDLE,

    WAITING_FOR_APP,

    OPEN_BOOKING_PAGE,

    SCROLL_TO_DATE,

    SELECT_WORKOUT,

    SELECT_SLOT,

    CONFIRM_BOOKING,

    DONE,

    FAILED
}