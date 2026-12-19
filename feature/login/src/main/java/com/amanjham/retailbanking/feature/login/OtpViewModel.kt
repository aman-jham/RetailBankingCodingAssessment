package com.amanjham.retailbanking.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amanjham.retailbanking.core.domain.auth.OtpResult
import com.amanjham.retailbanking.core.domain.repository.AuthRepository
import com.amanjham.retailbanking.core.domain.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface OtpError {
    data class Invalid(val attemptsLeft: Int) : OtpError
    data object Restart : OtpError
}

data class OtpUiState(
    val code: String = "",
    val error: OtpError? = null,
    val isLoading: Boolean = false,
    val verified: Boolean = false,
) {
    val canVerify: Boolean get() = code.length == OTP_LENGTH && !isLoading && error != OtpError.Restart
}

const val OTP_LENGTH = 6

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(OtpUiState())
    val state: StateFlow<OtpUiState> = _state.asStateFlow()

    fun onCodeChange(value: String) {
        if (_state.value.error == OtpError.Restart) return
        val digits = value.filter(Char::isDigit).take(OTP_LENGTH)
        _state.update { it.copy(code = digits, error = null) }
    }

    fun onVerify() {
        val current = _state.value
        if (!current.canVerify) return

        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = authRepository.verifyOtp(current.code)) {
                is OtpResult.Success -> {
                    sessionManager.start(result.tokens)
                    _state.update { it.copy(isLoading = false, verified = true) }
                }
                is OtpResult.Invalid ->
                    _state.update { it.copy(isLoading = false, code = "", error = OtpError.Invalid(result.attemptsLeft)) }
                OtpResult.Restart ->
                    _state.update { it.copy(isLoading = false, code = "", error = OtpError.Restart) }
            }
        }
    }
}
