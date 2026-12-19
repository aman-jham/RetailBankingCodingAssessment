package com.amanjham.retailbanking.feature.login

import com.amanjham.retailbanking.core.domain.auth.FieldError
import com.amanjham.retailbanking.core.domain.auth.LoginResult
import com.amanjham.retailbanking.core.domain.auth.ValidateLoginInputUseCase
import com.amanjham.retailbanking.core.testing.FakeAuthRepository
import com.amanjham.retailbanking.core.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val auth = FakeAuthRepository()
    private val viewModel = LoginViewModel(ValidateLoginInputUseCase(), auth)

    private fun enter(username: String, password: String) {
        viewModel.onUsernameChange(username)
        viewModel.onPasswordChange(password)
    }

    @Test
    fun `empty fields show validation errors and nothing is sent`() = runTest {
        viewModel.onLogin()

        val state = viewModel.state.value
        assertEquals(FieldError.REQUIRED, state.usernameError)
        assertEquals(FieldError.REQUIRED, state.passwordError)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun `typing clears the field error`() = runTest {
        viewModel.onLogin()

        viewModel.onUsernameChange("t")

        assertNull(viewModel.state.value.usernameError)
        assertEquals(FieldError.REQUIRED, viewModel.state.value.passwordError)
    }

    @Test
    fun `valid credentials move to the one-time code step and drop the password`() = runTest {
        enter("testuser", "Password123")

        viewModel.onLogin()

        val state = viewModel.state.value
        assertTrue(state.otpRequired)
        assertFalse(state.isLoading)
        assertEquals("", state.password)
        assertEquals(listOf("testuser" to "Password123"), auth.loginCalls)
    }

    @Test
    fun `invalid credentials show an error with attempts left`() = runTest {
        auth.loginResult = LoginResult.InvalidCredentials(attemptsLeft = 3)
        enter("testuser", "wrong")

        viewModel.onLogin()

        val state = viewModel.state.value
        assertEquals(LoginError.InvalidCredentials(3), state.loginError)
        assertFalse(state.otpRequired)
        assertEquals("", state.password)
    }

    @Test
    fun `locked out account shows the wait time`() = runTest {
        auth.loginResult = LoginResult.LockedOut(retryAfterSeconds = 30)
        enter("testuser", "Password123")

        viewModel.onLogin()

        assertEquals(LoginError.LockedOut(30), viewModel.state.value.loginError)
    }

    @Test
    fun `shows loading while the request runs and ignores repeat taps`() = runTest {
        val gate = CompletableDeferred<Unit>()
        auth.loginGate = gate
        enter("testuser", "Password123")

        viewModel.onLogin()
        viewModel.onLogin()

        assertTrue(viewModel.state.value.isLoading)
        assertEquals(1, auth.loginCalls.size)

        gate.complete(Unit)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `navigation flag resets once handled`() = runTest {
        enter("testuser", "Password123")
        viewModel.onLogin()

        viewModel.onNavigatedToOtp()

        assertFalse(viewModel.state.value.otpRequired)
    }
}
