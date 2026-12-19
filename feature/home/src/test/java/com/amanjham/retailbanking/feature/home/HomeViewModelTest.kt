package com.amanjham.retailbanking.feature.home

import com.amanjham.retailbanking.core.model.DataError
import com.amanjham.retailbanking.core.model.DataResult
import com.amanjham.retailbanking.core.testing.FakeAccountRepository
import com.amanjham.retailbanking.core.testing.FakeCustomerRepository
import com.amanjham.retailbanking.core.testing.MainDispatcherRule
import com.amanjham.retailbanking.core.testing.TEST_CUSTOMER
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val customers = FakeCustomerRepository()
    private val accounts = FakeAccountRepository()

    private fun createViewModel() = HomeViewModel(customers, accounts)

    @Test
    fun `shows loading until the customer arrives`() = runTest {
        val gate = CompletableDeferred<Unit>()
        customers.gate = gate

        val viewModel = createViewModel()
        assertEquals(HomeUiState.Loading, viewModel.state.value)

        gate.complete(Unit)
        assertTrue(viewModel.state.value is HomeUiState.Content)
    }

    @Test
    fun `shows customer and accounts on success`() = runTest {
        val viewModel = createViewModel()

        val state = viewModel.state.value as HomeUiState.Content
        assertEquals(TEST_CUSTOMER, state.customer)
        assertEquals(3, state.accounts.size)
        assertEquals(false, customers.lastForceRefresh)
    }

    @Test
    fun `loads once when created`() = runTest {
        createViewModel()

        assertEquals(1, customers.requestCount)
    }

    @Test
    fun `shows the error when loading fails`() = runTest {
        customers.failWith(DataError.Network)

        val viewModel = createViewModel()

        assertEquals(HomeUiState.Error(DataError.Network), viewModel.state.value)
    }

    @Test
    fun `retry after a failure loads the data`() = runTest {
        customers.results = mutableListOf(
            DataResult.Failure(DataError.Server(503)),
            DataResult.Success(TEST_CUSTOMER),
        )
        val viewModel = createViewModel()
        assertEquals(HomeUiState.Error(DataError.Server(503)), viewModel.state.value)

        viewModel.onRetry()

        assertTrue(viewModel.state.value is HomeUiState.Content)
        assertEquals(2, customers.requestCount)
    }

    @Test
    fun `pull to refresh bypasses the cache`() = runTest {
        val viewModel = createViewModel()

        viewModel.onRefresh()

        assertEquals(true, customers.lastForceRefresh)
        assertFalse((viewModel.state.value as HomeUiState.Content).isRefreshing)
    }

    @Test
    fun `failed refresh keeps the old data and reports the error`() = runTest {
        val viewModel = createViewModel()
        customers.failWith(DataError.Network)

        viewModel.onRefresh()

        val state = viewModel.state.value as HomeUiState.Content
        assertEquals(TEST_CUSTOMER, state.customer)
        assertEquals(DataError.Network, state.refreshError)
        assertFalse(state.isRefreshing)

        viewModel.onRefreshErrorShown()
        assertEquals(null, (viewModel.state.value as HomeUiState.Content).refreshError)
    }

    @Test
    fun `refresh while loading does not start a second request`() = runTest {
        val gate = CompletableDeferred<Unit>()
        customers.gate = gate
        val viewModel = createViewModel()

        viewModel.onRetry()
        gate.complete(Unit)

        assertEquals(1, customers.requestCount)
    }
}
