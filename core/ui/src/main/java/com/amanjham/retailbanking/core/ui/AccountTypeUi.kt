package com.amanjham.retailbanking.core.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.ui.graphics.vector.ImageVector
import com.amanjham.retailbanking.core.model.AccountType

@StringRes
fun AccountType.labelRes(): Int = when (this) {
    AccountType.CURRENT -> R.string.account_type_current
    AccountType.SAVINGS -> R.string.account_type_savings
    AccountType.CREDIT_CARD -> R.string.account_type_credit_card
}

fun AccountType.icon(): ImageVector = when (this) {
    AccountType.CURRENT -> Icons.Outlined.AccountBalance
    AccountType.SAVINGS -> Icons.Outlined.Savings
    AccountType.CREDIT_CARD -> Icons.Outlined.CreditCard
}
