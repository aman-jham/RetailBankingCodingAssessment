package com.amanjham.retailbanking.feature.profile

import com.amanjham.retailbanking.core.domain.session.SessionState
import com.amanjham.retailbanking.core.domain.session.SignOutReason
import com.amanjham.retailbanking.core.model.DataError
import com.amanjham.retailbanking.core.model.DataResult
import com.amanjham.retailbanking.core.testing.FakeBiometricVault
import com.amanjham.retailbanking.core.testing.FakeCustomerRepository
import com.amanjham.retailbanking.core.testing.MainDispatcherRule
import com.amanjham.retailbanking.core.testing.TEST_CUSTOMER
import com.amanjham.retailbanking.core.testing.TEST_TOKENS
import com.amanjham.retailbanking.core.testing.testSessionManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val customers = FakeCustomerRepository()
    private val vault = FakeBiometricVault()
    private val session = testSessionManager(customers = customers, vault = vault)

    @Test
    fun `shows the customer using the cached request`() = runTest {
        val viewModel = ProfileViewModel(customers, session)

        assertEquals(ProfileUiState.Content(TEST_CUSTOMER), viewModel.state.value)
        assertEquals(false, customers.lastForceRefresh)
    }

    @Test
    fun `shows the error and can retry`() = runTest {
        customers.failWith(DataError.Network)
        val viewModel = ProfileViewModel(customers, session)
        assertEquals(ProfileUiState.Error(DataError.Network), viewModel.state.value)

        customers.results = mutableListOf(DataResult.Success(TEST_CUSTOMER))
        viewModel.onRetry()

        assertEquals(ProfileUiState.Content(TEST_CUSTOMER), viewModel.state.value)
    }

    @Test
    fun `logout ends the session and clears cached data`() = runTest {
        session.start(TEST_TOKENS)
        val viewModel = ProfileViewModel(customers, session)

        viewModel.onLogout()

        assertEquals(SessionState.SignedOut(SignOutReason.USER_LOGOUT), session.state.value)
        assertEquals(1, customers.clearCount)
    }

    @Test
    fun `biometric switch turns unlock on after the prompt and off again`() = runTest {
        session.start(TEST_TOKENS)
        val viewModel = ProfileViewModel(customers, session)

        viewModel.onBiometricEnabled(vault.authenticatedCipher())
        assertEquals(true, viewModel.biometricEnabled.value)

        viewModel.onBiometricDisabled()
        assertEquals(false, viewModel.biometricEnabled.value)
    }
}
