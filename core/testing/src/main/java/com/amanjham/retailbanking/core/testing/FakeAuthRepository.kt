package com.amanjham.retailbanking.core.testing

import com.amanjham.retailbanking.core.domain.auth.AuthTokens
import com.amanjham.retailbanking.core.domain.auth.LoginResult
import com.amanjham.retailbanking.core.domain.auth.OtpResult
import com.amanjham.retailbanking.core.domain.repository.AuthRepository
import kotlinx.coroutines.CompletableDeferred

val TEST_TOKENS = AuthTokens("access", "refresh", expiresAtMillis = Long.MAX_VALUE, subject = "user-1")

/** [AuthRepository] that returns whatever the test sets, and records what it was asked. */
class FakeAuthRepository : AuthRepository {
    var loginResult: LoginResult = LoginResult.OtpRequired
    var otpResult: OtpResult = OtpResult.Success(TEST_TOKENS)

    /** When set, login suspends until the test completes it (to observe the loading state). */
    var loginGate: CompletableDeferred<Unit>? = null

    /** Result of [refreshSession]; null means the refresh token was rejected. */
    var refreshResult: AuthTokens? = TEST_TOKENS.copy(accessToken = "new-access")

    val loginCalls = mutableListOf<Pair<String, String>>()
    val otpCalls = mutableListOf<String>()

    override suspend fun login(username: String, password: String): LoginResult {
        loginCalls += username to password
        loginGate?.await()
        return loginResult
    }

    override suspend fun verifyOtp(code: String): OtpResult {
        otpCalls += code
        return otpResult
    }

    override suspend fun refreshSession(refreshToken: String): AuthTokens? = refreshResult
}
