package com.amanjham.retailbanking.feature.login

import com.amanjham.retailbanking.core.domain.auth.OtpResult
import com.amanjham.retailbanking.core.domain.session.SessionState
import com.amanjham.retailbanking.core.testing.FakeAuthRepository
import com.amanjham.retailbanking.core.testing.MainDispatcherRule
import com.amanjham.retailbanking.core.testing.testSessionManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OtpViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val auth = FakeAuthRepository()
    private val session = testSessionManager()
    private val viewModel = OtpViewModel(auth, session)

    @Test
    fun `keeps only digits, up to six`() {
        viewModel.onCodeChange("12a34 5678")

        assertEquals("123456", viewModel.state.value.code)
    }

    @Test
    fun `cannot verify an incomplete code`() {
        viewModel.onCodeChange("123")
        viewModel.onVerify()

        assertFalse(viewModel.state.value.canVerify)
        assertTrue(auth.otpCalls.isEmpty())
    }

    @Test
    fun `correct code starts the session`() = runTest {
        viewModel.onCodeChange("123456")

        viewModel.onVerify()

        assertTrue(viewModel.state.value.verified)
        assertEquals(SessionState.SignedIn, session.state.value)
    }

    @Test
    fun `wrong code shows attempts left and clears the field`() = runTest {
        auth.otpResult = OtpResult.Invalid(attemptsLeft = 2)
        viewModel.onCodeChange("000000")

        viewModel.onVerify()

        val state = viewModel.state.value
        assertEquals(OtpError.Invalid(2), state.error)
        assertEquals("", state.code)
        assertFalse(state.verified)
        assertFalse(session.isSignedIn)
    }

    @Test
    fun `too many wrong codes block further attempts`() = runTest {
        auth.otpResult = OtpResult.Restart
        viewModel.onCodeChange("000000")
        viewModel.onVerify()

        viewModel.onCodeChange("123456")

        assertEquals(OtpError.Restart, viewModel.state.value.error)
        assertEquals("", viewModel.state.value.code)
        assertFalse(viewModel.state.value.canVerify)
    }
}
