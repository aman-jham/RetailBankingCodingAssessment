package com.amanjham.retailbanking.core.domain.repository

import com.amanjham.retailbanking.core.domain.auth.AuthTokens
import com.amanjham.retailbanking.core.domain.auth.LoginResult
import com.amanjham.retailbanking.core.domain.auth.OtpResult

interface AuthRepository {
    /** First step: username and password. The password is checked and then forgotten. */
    suspend fun login(username: String, password: String): LoginResult

    /** Second step: the one-time code. */
    suspend fun verifyOtp(code: String): OtpResult

    /**
     * Exchanges a refresh token for a new access token (OAuth 2.0 refresh grant).
     * Returns null if the refresh token is no longer valid.
     */
    suspend fun refreshSession(refreshToken: String): AuthTokens?
}
