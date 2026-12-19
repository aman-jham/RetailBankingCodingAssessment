package com.amanjham.retailbanking.core.data.mock

import com.amanjham.retailbanking.core.domain.repository.AccountRepository
import com.amanjham.retailbanking.core.model.Account
import com.amanjham.retailbanking.core.model.AccountType
import com.amanjham.retailbanking.core.model.Money
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local account data. The Users API has no banking data, so accounts are mocked here.
 * A real implementation would call the bank's backend (or BFF) behind the same interface.
 */
@Singleton
class MockAccountRepository @Inject constructor() : AccountRepository {

    private val accounts = listOf(
        Account("acc-current", AccountType.CURRENT, "20451234", Money(525_000)),
        Account("acc-savings", AccountType.SAVINGS, "30125678", Money(1_275_000)),
        Account("acc-credit", AccountType.CREDIT_CARD, "4929000000009012", Money(120_000)),
    )

    override suspend fun getAccounts(): List<Account> = accounts

    override suspend fun getAccount(id: String): Account? = accounts.firstOrNull { it.id == id }
}
