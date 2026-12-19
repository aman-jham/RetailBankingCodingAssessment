package com.amanjham.retailbanking.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amanjham.retailbanking.core.domain.auth.FieldError
import com.amanjham.retailbanking.core.domain.auth.LoginResult
import com.amanjham.retailbanking.core.domain.auth.ValidateLoginInputUseCase
import com.amanjham.retailbanking.core.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LoginError {
    data class InvalidCredentials(val attemptsLeft: Int) : LoginError
    data class LockedOut(val retryAfterSeconds: Long) : LoginError
}

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val usernameError: FieldError? = null,
    val passwordError: FieldError? = null,
    val loginError: LoginError? = null,
    val isLoading: Boolean = false,
    /** Set when the password step succeeds; the screen navigates and then calls [LoginViewModel.onNavigatedToOtp]. */
    val otpRequired: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val validateInput: ValidateLoginInputUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onUsernameChange(value: String) =
        _state.update { it.copy(username = value, usernameError = null, loginError = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, loginError = null) }

    fun onLogin() {
        val current = _state.value
        if (current.isLoading) return

        val validation = validateInput(current.username, current.password)
        if (!validation.isValid) {
            _state.update {
                it.copy(usernameError = validation.usernameError, passwordError = validation.passwordError)
            }
            return
        }

        _state.update { it.copy(isLoading = true, loginError = null) }
        viewModelScope.launch {
            val result = authRepository.login(current.username, current.password)
            _state.update {
                when (result) {
                    // The password is not needed any more, so it is dropped from memory.
                    LoginResult.OtpRequired -> it.copy(isLoading = false, password = "", otpRequired = true)
                    is LoginResult.InvalidCredentials ->
                        it.copy(isLoading = false, password = "", loginError = LoginError.InvalidCredentials(result.attemptsLeft))
                    is LoginResult.LockedOut ->
                        it.copy(isLoading = false, password = "", loginError = LoginError.LockedOut(result.retryAfterSeconds))
                }
            }
        }
    }

    fun onNavigatedToOtp() = _state.update { it.copy(otpRequired = false) }
}
