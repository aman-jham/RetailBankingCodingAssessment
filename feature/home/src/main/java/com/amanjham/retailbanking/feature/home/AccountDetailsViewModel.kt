package com.amanjham.retailbanking.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amanjham.retailbanking.core.domain.repository.AccountRepository
import com.amanjham.retailbanking.core.model.Account
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AccountDetailsUiState {
    data object Loading : AccountDetailsUiState
    data object NotFound : AccountDetailsUiState
    data class Content(val account: Account) : AccountDetailsUiState
}

@HiltViewModel
class AccountDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val accountRepository: AccountRepository,
) : ViewModel() {

    // Navigation stores route arguments in SavedStateHandle under the property name.
    private val accountId: String = checkNotNull(savedStateHandle[ACCOUNT_ID_KEY])

    private val _state = MutableStateFlow<AccountDetailsUiState>(AccountDetailsUiState.Loading)
    val state: StateFlow<AccountDetailsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = accountRepository.getAccount(accountId)
                ?.let { AccountDetailsUiState.Content(it) }
                ?: AccountDetailsUiState.NotFound
        }
    }

    companion object {
        const val ACCOUNT_ID_KEY = "accountId"
    }
}
