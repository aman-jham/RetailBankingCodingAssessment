package com.amanjham.retailbanking.feature.home

import androidx.lifecycle.SavedStateHandle
import com.amanjham.retailbanking.core.model.AccountType
import com.amanjham.retailbanking.core.testing.FakeAccountRepository
import com.amanjham.retailbanking.core.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AccountDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModelFor(id: String) = AccountDetailsViewModel(
        SavedStateHandle(mapOf(AccountDetailsViewModel.ACCOUNT_ID_KEY to id)),
        FakeAccountRepository(),
    )

    @Test
    fun `shows the selected account`() {
        val state = viewModelFor("acc-savings").state.value

        state as AccountDetailsUiState.Content
        assertEquals(AccountType.SAVINGS, state.account.type)
    }

    @Test
    fun `unknown account shows not found`() {
        assertEquals(AccountDetailsUiState.NotFound, viewModelFor("nope").state.value)
    }
}
