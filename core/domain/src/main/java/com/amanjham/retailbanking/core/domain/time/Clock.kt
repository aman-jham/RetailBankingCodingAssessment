package com.amanjham.retailbanking.core.domain.time

import javax.inject.Inject

/** Source of the current time. Injected so time-based rules (lockout, session timeout) can be tested. */
fun interface Clock {
    fun nowMillis(): Long
}

class SystemClock @Inject constructor() : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}
