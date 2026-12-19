package com.amanjham.retailbanking.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AccountNumberMaskingTest {

    @Test
    fun `shows only the last four digits`() {
        assertEquals("**** 1234", maskAccountNumber("20451234"))
    }

    @Test
    fun `ignores spaces and dashes in the number`() {
        assertEquals("**** 9012", maskAccountNumber("4111 1111-1111 9012"))
    }

    @Test
    fun `fully masks numbers that are too short`() {
        assertEquals("****", maskAccountNumber("1234"))
        assertEquals("****", maskAccountNumber(""))
    }

    @Test
    fun `account exposes the masked number`() {
        val account = Account("1", AccountType.SAVINGS, "30125678", Money(100))
        assertEquals("**** 5678", account.maskedNumber)
    }
}
