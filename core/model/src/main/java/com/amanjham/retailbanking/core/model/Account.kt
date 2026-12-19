package com.amanjham.retailbanking.core.model

enum class AccountType { CURRENT, SAVINGS, CREDIT_CARD }

/**
 * A bank account. The full number is kept in the domain model, but the UI only ever
 * shows [maskedNumber].
 */
data class Account(
    val id: String,
    val type: AccountType,
    val number: String,
    val balance: Money,
) {
    val maskedNumber: String get() = maskAccountNumber(number)
}

private const val VISIBLE_DIGITS = 4
private const val MASK = "****"

/** Keeps only the last four digits, e.g. "12345678" becomes "**** 5678". */
fun maskAccountNumber(number: String): String {
    val digits = number.filter(Char::isDigit)
    if (digits.length <= VISIBLE_DIGITS) return MASK
    return "$MASK ${digits.takeLast(VISIBLE_DIGITS)}"
}
