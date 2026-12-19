package com.amanjham.retailbanking.feature.unlock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amanjham.retailbanking.core.domain.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.crypto.Cipher
import javax.inject.Inject

data class UnlockUiState(
    val isUnlocking: Boolean = false,
    val unlocked: Boolean = false,
    /** The saved session could not be resumed; the user must log in with password and code. */
    val failed: Boolean = false,
)

@HiltViewModel
class UnlockViewModel @Inject constructor(
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(UnlockUiState())
    val state: StateFlow<UnlockUiState> = _state.asStateFlow()

    /** Cipher for the biometric prompt; null means biometric unlock is no longer possible. */
    fun unlockCipher(): Cipher? = sessionManager.unlockCipher()

    /** Called with the cipher the biometric prompt unlocked. */
    fun onBiometricSuccess(authenticatedCipher: Cipher) {
        if (_state.value.isUnlocking) return
        _state.update { it.copy(isUnlocking = true) }
        viewModelScope.launch {
            val unlocked = sessionManager.unlock(authenticatedCipher)
            _state.update { it.copy(isUnlocking = false, unlocked = unlocked, failed = !unlocked) }
        }
    }
}
