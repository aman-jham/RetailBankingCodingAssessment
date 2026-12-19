package com.amanjham.retailbanking.core.testing

import com.amanjham.retailbanking.core.domain.repository.CustomerRepository
import com.amanjham.retailbanking.core.model.Customer
import com.amanjham.retailbanking.core.model.DataError
import com.amanjham.retailbanking.core.model.DataResult
import kotlinx.coroutines.CompletableDeferred

val TEST_CUSTOMER = Customer(
    id = 1,
    name = "Leanne Graham",
    username = "Bret",
    email = "Sincere@april.biz",
    phone = "1-770-736-8031",
    city = "Gwenborough",
)

/** In-memory [CustomerRepository] whose next results can be set by a test. */
class FakeCustomerRepository : CustomerRepository {

    /** Results returned in order; the last one repeats. */
    var results: MutableList<DataResult<Customer>> = mutableListOf(DataResult.Success(TEST_CUSTOMER))

    /** When set, requests suspend until the test completes it. */
    var gate: CompletableDeferred<Unit>? = null

    var requestCount = 0
        private set
    var lastForceRefresh: Boolean? = null
        private set
    var clearCount = 0
        private set

    fun failWith(error: DataError) {
        results = mutableListOf(DataResult.Failure(error))
    }

    override suspend fun getCustomer(forceRefresh: Boolean): DataResult<Customer> {
        requestCount++
        lastForceRefresh = forceRefresh
        gate?.await()
        return if (results.size > 1) results.removeAt(0) else results.first()
    }

    override fun clear() {
        clearCount++
    }
}
