package com.amanjham.retailbanking.core.testing

import com.amanjham.retailbanking.core.domain.repository.AccountRepository
import com.amanjham.retailbanking.core.model.Account
import com.amanjham.retailbanking.core.model.AccountType
import com.amanjham.retailbanking.core.model.Money

val TEST_ACCOUNTS = listOf(
    Account("acc-current", AccountType.CURRENT, "20451234", Money(525_000)),
    Account("acc-savings", AccountType.SAVINGS, "30125678", Money(1_275_000)),
    Account("acc-credit", AccountType.CREDIT_CARD, "4929000000009012", Money(120_000)),
)

class FakeAccountRepository(private val accounts: List<Account> = TEST_ACCOUNTS) : AccountRepository {
    override suspend fun getAccounts(): List<Account> = accounts
    override suspend fun getAccount(id: String): Account? = accounts.firstOrNull { it.id == id }
}
