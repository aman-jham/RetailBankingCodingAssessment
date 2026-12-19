package com.amanjham.retailbanking.core.domain.repository

import com.amanjham.retailbanking.core.model.Customer
import com.amanjham.retailbanking.core.model.DataResult

interface CustomerRepository {
    /**
     * Returns the signed-in customer. The result is cached in memory, so screens that
     * share it (Home and Profile) don't repeat the request. [forceRefresh] skips the cache.
     */
    suspend fun getCustomer(forceRefresh: Boolean = false): DataResult<Customer>

    /** Drops cached customer data, e.g. on logout. */
    fun clear()
}
