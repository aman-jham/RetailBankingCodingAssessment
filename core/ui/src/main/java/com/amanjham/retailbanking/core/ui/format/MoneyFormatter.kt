package com.amanjham.retailbanking.core.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.amanjham.retailbanking.core.model.Money
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Formats money for the user's locale. The currency stays the account's currency,
 * only the number style changes: "£5,250.00" in English, "5.250,00 £" in German.
 */
fun Money.format(locale: Locale = Locale.getDefault()): String {
    val formatter = NumberFormat.getCurrencyInstance(locale).apply {
        currency = Currency.getInstance(currencyCode)
    }
    return formatter.format(amount)
}

/** Formats for the app's current language, which may differ from the device's (per-app language). */
@Composable
fun Money.formatForDisplay(): String = format(LocalConfiguration.current.locales[0])
