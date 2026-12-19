package com.amanjham.retailbanking.core.domain.repository

import com.amanjham.retailbanking.core.model.Account

interface AccountRepository {
    suspend fun getAccounts(): List<Account>
    suspend fun getAccount(id: String): Account?
}
