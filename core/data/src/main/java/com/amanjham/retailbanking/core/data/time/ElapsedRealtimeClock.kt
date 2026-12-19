package com.amanjham.retailbanking.core.data.time

import android.os.SystemClock
import com.amanjham.retailbanking.core.domain.time.Clock
import javax.inject.Inject

/** Milliseconds since boot, including time asleep. Not affected by the user changing the clock. */
class ElapsedRealtimeClock @Inject constructor() : Clock {
    override fun nowMillis(): Long = SystemClock.elapsedRealtime()
}
