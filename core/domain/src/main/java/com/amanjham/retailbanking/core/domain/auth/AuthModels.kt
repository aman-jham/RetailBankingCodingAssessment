package com.amanjham.retailbanking.core.domain.auth

/**
 * Tokens issued after a successful login. Shaped like an OAuth 2.0 / OpenID Connect
 * token response so a real identity provider (e.g. Keycloak) can replace the mock.
 */
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtMillis: Long,
    /** Stable id of the user the tokens belong to (the `sub` claim in OpenID Connect). */
    val subject: String,
)

sealed interface LoginResult {
    /** Password accepted; a one-time code is needed to finish (two-step login). */
    data object OtpRequired : LoginResult

    data class InvalidCredentials(val attemptsLeft: Int) : LoginResult

    data class LockedOut(val retryAfterSeconds: Long) : LoginResult
}

sealed interface OtpResult {
    data class Success(val tokens: AuthTokens) : OtpResult

    data class Invalid(val attemptsLeft: Int) : OtpResult

    /** Too many wrong codes or no login in progress: the user has to start again. */
    data object Restart : OtpResult
}
