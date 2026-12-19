package com.amanjham.retailbanking.core.testing

import com.amanjham.retailbanking.core.domain.time.Clock

class FakeClock(var now: Long = 1_000_000L) : Clock {
    override fun nowMillis(): Long = now

    fun advanceBy(millis: Long) {
        now += millis
    }
}
