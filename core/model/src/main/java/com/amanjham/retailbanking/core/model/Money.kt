package com.amanjham.retailbanking.core.model

import java.math.BigDecimal

/**
 * An amount of money held in minor units (pence) so no precision is lost.
 * Floating point types are never used for money.
 */
data class Money(
    val minorUnits: Long,
    val currencyCode: String = "GBP",
) {
    val amount: BigDecimal get() = BigDecimal.valueOf(minorUnits, 2)
}
