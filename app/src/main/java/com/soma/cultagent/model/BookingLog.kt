package com.soma.cultagent.model

data class BookingLog(
    val date: String,
    val workoutType: String,
    val slotTime: String,
    val status: BookingStatus,
    val failureReason: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class BookingStatus {
    SUCCESS,
    WAITLISTED,
    FAILED
}