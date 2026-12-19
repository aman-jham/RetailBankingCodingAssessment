package com.amanjham.retailbanking.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amanjham.retailbanking.core.domain.repository.CustomerRepository
import com.amanjham.retailbanking.core.domain.session.SessionManager
import com.amanjham.retailbanking.core.model.Customer
import com.amanjham.retailbanking.core.model.DataError
import com.amanjham.retailbanking.core.model.DataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.crypto.Cipher
import javax.inject.Inject

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Error(val error: DataError) : ProfileUiState
    data class Content(val customer: Customer) : ProfileUiState
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onRetry() {
        _state.value = ProfileUiState.Loading
        load()
    }

    val biometricEnabled: StateFlow<Boolean> = sessionManager.biometricEnabled

    /** Cipher for the prompt that confirms turning biometric unlock on. */
    fun biometricEnrollmentCipher(): Cipher? = sessionManager.biometricEnrollmentCipher()

    /** Called with the cipher the biometric prompt unlocked. */
    fun onBiometricEnabled(authenticatedCipher: Cipher) {
        sessionManager.enableBiometric(authenticatedCipher)
    }

    fun onBiometricDisabled() = sessionManager.disableBiometric()

    fun onLogout() = sessionManager.logout()

    // Uses the repository cache, so opening Profile after Home makes no extra request.
    private fun load() = viewModelScope.launch {
        _state.value = when (val result = customerRepository.getCustomer()) {
            is DataResult.Success -> ProfileUiState.Content(result.data)
            is DataResult.Failure -> ProfileUiState.Error(result.error)
        }
    }
}
