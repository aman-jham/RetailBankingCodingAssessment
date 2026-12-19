package com.amanjham.retailbanking.core.data.mock

import com.amanjham.retailbanking.core.domain.auth.AuthTokens
import com.amanjham.retailbanking.core.domain.auth.LoginResult
import com.amanjham.retailbanking.core.domain.auth.OtpResult
import com.amanjham.retailbanking.core.domain.repository.AuthRepository
import com.amanjham.retailbanking.core.domain.time.Clock
import kotlinx.coroutines.delay
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock authentication with fixed demo credentials and a fixed one-time code.
 *
 * It behaves like a real backend would from the app's point of view: a password step,
 * a one-time code step, and a temporary lockout after repeated failures. In production
 * the lockout and rate limiting must be enforced on the server; here it only shows the flow.
 * Nothing is stored: the password is compared and dropped.
 */
@Singleton
class MockAuthRepository @Inject constructor(
    private val clock: Clock,
) : AuthRepository {

    private var failedAttempts = 0
    private var lockedUntilMillis = 0L
    private var otpPending = false
    private var otpAttemptsLeft = MAX_OTP_ATTEMPTS

    override suspend fun login(username: String, password: String): LoginResult {
        delay(NETWORK_DELAY_MS)

        val now = clock.nowMillis()
        if (now < lockedUntilMillis) {
            return LoginResult.LockedOut(secondsUntil(lockedUntilMillis, now))
        }

        val valid = username.trim().equals(DEMO_USERNAME, ignoreCase = true) && password == DEMO_PASSWORD
        if (!valid) {
            failedAttempts++
            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                failedAttempts = 0
                lockedUntilMillis = now + LOCKOUT_MS
                return LoginResult.LockedOut(secondsUntil(lockedUntilMillis, now))
            }
            return LoginResult.InvalidCredentials(MAX_FAILED_ATTEMPTS - failedAttempts)
        }

        failedAttempts = 0
        otpPending = true
        otpAttemptsLeft = MAX_OTP_ATTEMPTS
        return LoginResult.OtpRequired
    }

    override suspend fun verifyOtp(code: String): OtpResult {
        delay(NETWORK_DELAY_MS)
        if (!otpPending) return OtpResult.Restart

        if (code == DEMO_OTP) {
            otpPending = false
            return OtpResult.Success(issueTokens())
        }

        otpAttemptsLeft--
        if (otpAttemptsLeft <= 0) {
            otpPending = false
            return OtpResult.Restart
        }
        return OtpResult.Invalid(otpAttemptsLeft)
    }

    override suspend fun refreshSession(refreshToken: String): AuthTokens? {
        delay(NETWORK_DELAY_MS)
        if (!refreshToken.startsWith(REFRESH_PREFIX)) return null
        // Like Keycloak's default, the refresh token stays valid and is not rotated.
        return issueTokens().copy(refreshToken = refreshToken)
    }

    private fun issueTokens() = AuthTokens(
        accessToken = "mock-access-${UUID.randomUUID()}",
        refreshToken = "$REFRESH_PREFIX${UUID.randomUUID()}",
        expiresAtMillis = clock.nowMillis() + ACCESS_TOKEN_LIFETIME_MS,
        // Only the demo user can log in, so every token belongs to them.
        subject = DEMO_USERNAME,
    )

    private fun secondsUntil(untilMillis: Long, now: Long) = ((untilMillis - now) + 999) / 1000

    companion object {
        const val DEMO_USERNAME = "testuser"
        const val DEMO_PASSWORD = "Password123"
        const val DEMO_OTP = "123456"
        const val MAX_FAILED_ATTEMPTS = 5
        const val MAX_OTP_ATTEMPTS = 3
        const val LOCKOUT_MS = 30_000L
        private const val ACCESS_TOKEN_LIFETIME_MS = 5 * 60_000L
        private const val NETWORK_DELAY_MS = 600L
        private const val REFRESH_PREFIX = "mock-refresh-"
    }
}
