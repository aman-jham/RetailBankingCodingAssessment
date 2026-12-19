package com.amanjham.retailbanking.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amanjham.retailbanking.core.domain.repository.AccountRepository
import com.amanjham.retailbanking.core.domain.repository.CustomerRepository
import com.amanjham.retailbanking.core.model.Account
import com.amanjham.retailbanking.core.model.Customer
import com.amanjham.retailbanking.core.model.DataError
import com.amanjham.retailbanking.core.model.DataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Error(val error: DataError) : HomeUiState

    data class Content(
        val customer: Customer,
        val accounts: List<Account>,
        val isRefreshing: Boolean = false,
        /** A pull-to-refresh failed; the last loaded data stays on screen. */
        val refreshError: DataError? = null,
    ) : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val accountRepository: AccountRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        // Loaded once per ViewModel, not per composition, so tab switches don't refetch.
        load(forceRefresh = false)
    }

    fun onRetry() {
        _state.value = HomeUiState.Loading
        load(forceRefresh = true)
    }

    fun onRefresh() {
        val current = _state.value as? HomeUiState.Content ?: return onRetry()
        _state.value = current.copy(isRefreshing = true, refreshError = null)
        load(forceRefresh = true)
    }

    fun onRefreshErrorShown() =
        _state.update { (it as? HomeUiState.Content)?.copy(refreshError = null) ?: it }

    private fun load(forceRefresh: Boolean) {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            val result = customerRepository.getCustomer(forceRefresh)
            val previous = _state.value as? HomeUiState.Content
            _state.value = when (result) {
                is DataResult.Success -> HomeUiState.Content(result.data, accountRepository.getAccounts())
                is DataResult.Failure ->
                    previous?.copy(isRefreshing = false, refreshError = result.error)
                        ?: HomeUiState.Error(result.error)
            }
        }
    }
}
