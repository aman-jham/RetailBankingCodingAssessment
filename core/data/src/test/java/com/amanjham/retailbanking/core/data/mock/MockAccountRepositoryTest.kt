package com.amanjham.retailbanking.core.data.mock

import com.amanjham.retailbanking.core.model.AccountType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MockAccountRepositoryTest {

    private val repository = MockAccountRepository()

    @Test
    fun `provides the three accounts from the brief`() = runTest {
        val accounts = repository.getAccounts()

        assertEquals(
            listOf(AccountType.CURRENT, AccountType.SAVINGS, AccountType.CREDIT_CARD),
            accounts.map { it.type },
        )
        assertEquals(
            listOf("**** 1234", "**** 5678", "**** 9012"),
            accounts.map { it.maskedNumber },
        )
        assertEquals(listOf(525_000L, 1_275_000L, 120_000L), accounts.map { it.balance.minorUnits })
    }

    @Test
    fun `finds an account by id`() = runTest {
        assertEquals(AccountType.SAVINGS, repository.getAccount("acc-savings")?.type)
        assertNull(repository.getAccount("missing"))
    }
}
