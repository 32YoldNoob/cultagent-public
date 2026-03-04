package com.soma.cultagent

import java.time.LocalDateTime

object TimeProvider {

    var overrideTime: LocalDateTime? = null

    fun now(): LocalDateTime {
        return overrideTime ?: LocalDateTime.now()
    }
}