package com.amanjham.retailbanking.core.domain.time

/**
 * Source of time for elapsed-time rules (lockout, session timeout). Injected so they can be tested.
 *
 * Values are only meaningful compared with each other: the production clock counts from
 * device boot, so changing the date or time in system settings cannot shorten or extend a rule.
 */
fun interface Clock {
    fun nowMillis(): Long
}
