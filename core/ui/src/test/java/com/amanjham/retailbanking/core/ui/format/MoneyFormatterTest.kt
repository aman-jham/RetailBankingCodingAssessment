package com.amanjham.retailbanking.core.ui.format

import com.amanjham.retailbanking.core.model.Money
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class MoneyFormatterTest {

    @Test
    fun `formats pounds for UK locale`() {
        assertEquals("£5,250.00", Money(525_000).format(Locale.UK))
    }

    @Test
    fun `formats pounds for German locale`() {
        // German number style, currency stays GBP. Non-breaking space comes from the JDK.
        val formatted = Money(1_275_000).format(Locale.GERMANY).replace('\u00A0', ' ')
        assertEquals("12.750,00 £", formatted)
    }

    @Test
    fun `keeps pence exactly`() {
        assertEquals("£0.01", Money(1).format(Locale.UK))
    }

    @Test
    fun `formats negative balances`() {
        assertEquals("-£1,200.00", Money(-120_000).format(Locale.UK))
    }
}
