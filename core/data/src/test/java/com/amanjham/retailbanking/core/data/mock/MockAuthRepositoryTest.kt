package com.amanjham.retailbanking.core.data.mock

import com.amanjham.retailbanking.core.data.mock.MockAuthRepository.Companion.DEMO_OTP
import com.amanjham.retailbanking.core.data.mock.MockAuthRepository.Companion.DEMO_PASSWORD
import com.amanjham.retailbanking.core.data.mock.MockAuthRepository.Companion.DEMO_USERNAME
import com.amanjham.retailbanking.core.data.mock.MockAuthRepository.Companion.LOCKOUT_MS
import com.amanjham.retailbanking.core.domain.auth.LoginResult
import com.amanjham.retailbanking.core.domain.auth.OtpResult
import com.amanjham.retailbanking.core.testing.FakeClock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MockAuthRepositoryTest {

    private val clock = FakeClock()
    private val repository = MockAuthRepository(clock)

    @Test
    fun `valid credentials ask for a one-time code`() = runTest {
        assertEquals(LoginResult.OtpRequired, repository.login(DEMO_USERNAME, DEMO_PASSWORD))
    }

    @Test
    fun `username is trimmed and case-insensitive, password is not`() = runTest {
        assertEquals(LoginResult.OtpRequired, repository.login("  TestUser ", DEMO_PASSWORD))
        assertTrue(repository.login(DEMO_USERNAME, "password123") is LoginResult.InvalidCredentials)
    }

    @Test
    fun `wrong password counts down remaining attempts`() = runTest {
        assertEquals(LoginResult.InvalidCredentials(4), repository.login(DEMO_USERNAME, "wrong"))
        assertEquals(LoginResult.InvalidCredentials(3), repository.login(DEMO_USERNAME, "wrong"))
    }

    @Test
    fun `fifth failure locks login for thirty seconds`() = runTest {
        repeat(4) { repository.login(DEMO_USERNAME, "wrong") }

        assertEquals(LoginResult.LockedOut(30), repository.login(DEMO_USERNAME, "wrong"))
        // Even the right password is refused while locked.
        clock.advanceBy(10_000)
        assertEquals(LoginResult.LockedOut(20), repository.login(DEMO_USERNAME, DEMO_PASSWORD))
    }

    @Test
    fun `login works again after the lockout ends`() = runTest {
        repeat(5) { repository.login(DEMO_USERNAME, "wrong") }
        clock.advanceBy(LOCKOUT_MS)

        assertEquals(LoginResult.OtpRequired, repository.login(DEMO_USERNAME, DEMO_PASSWORD))
    }

    @Test
    fun `successful login resets the failure count`() = runTest {
        repeat(4) { repository.login(DEMO_USERNAME, "wrong") }
        repository.login(DEMO_USERNAME, DEMO_PASSWORD)

        assertEquals(LoginResult.InvalidCredentials(4), repository.login(DEMO_USERNAME, "wrong"))
    }

    @Test
    fun `correct code completes login and issues tokens`() = runTest {
        repository.login(DEMO_USERNAME, DEMO_PASSWORD)

        val result = repository.verifyOtp(DEMO_OTP)

        assertTrue(result is OtpResult.Success)
        val tokens = (result as OtpResult.Success).tokens
        assertTrue(tokens.accessToken.isNotBlank())
        assertTrue(tokens.refreshToken.isNotBlank())
        assertTrue(tokens.expiresAtMillis > clock.now)
        assertEquals(DEMO_USERNAME, tokens.subject)
    }

    @Test
    fun `code cannot be used without the password step`() = runTest {
        assertEquals(OtpResult.Restart, repository.verifyOtp(DEMO_OTP))
    }

    @Test
    fun `three wrong codes end the login attempt`() = runTest {
        repository.login(DEMO_USERNAME, DEMO_PASSWORD)

        assertEquals(OtpResult.Invalid(2), repository.verifyOtp("000000"))
        assertEquals(OtpResult.Invalid(1), repository.verifyOtp("000000"))
        assertEquals(OtpResult.Restart, repository.verifyOtp("000000"))
        // The right code no longer works: the user must log in again.
        assertEquals(OtpResult.Restart, repository.verifyOtp(DEMO_OTP))
    }

    @Test
    fun `code can only be used once`() = runTest {
        repository.login(DEMO_USERNAME, DEMO_PASSWORD)
        repository.verifyOtp(DEMO_OTP)

        assertEquals(OtpResult.Restart, repository.verifyOtp(DEMO_OTP))
    }

    @Test
    fun `refresh issues a new access token for a valid refresh token`() = runTest {
        repository.login(DEMO_USERNAME, DEMO_PASSWORD)
        val first = (repository.verifyOtp(DEMO_OTP) as OtpResult.Success).tokens

        val refreshed = repository.refreshSession(first.refreshToken)

        assertTrue(refreshed != null && refreshed.accessToken != first.accessToken)
        assertEquals(first.refreshToken, refreshed?.refreshToken)
    }

    @Test
    fun `refresh rejects an unknown token`() = runTest {
        assertEquals(null, repository.refreshSession("forged"))
    }
}
