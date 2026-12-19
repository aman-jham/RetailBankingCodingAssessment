package com.amanjham.retailbanking.core.domain.session

import com.amanjham.retailbanking.core.domain.auth.AuthTokens
import com.amanjham.retailbanking.core.domain.repository.AuthRepository
import com.amanjham.retailbanking.core.domain.repository.CustomerRepository
import com.amanjham.retailbanking.core.domain.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.crypto.Cipher
import javax.inject.Inject
import javax.inject.Singleton

enum class SignOutReason { USER_LOGOUT, INACTIVITY_TIMEOUT, APP_CLOSED }

sealed interface SessionState {
    data class SignedOut(val reason: SignOutReason? = null) : SessionState
    data object SignedIn : SessionState
}

/**
 * Owns the login session.
 *
 * - Tokens live in memory only.
 * - If the user turns on biometric unlock, the refresh token is also saved in the
 *   [BiometricTokenVault], readable only after a biometric check.
 * - Inactivity or closing the app *locks* the session: memory is wiped, the vault stays.
 *   Logging out wipes everything and turns biometric unlock off.
 */
@Singleton
class SessionManager @Inject constructor(
    private val clock: Clock,
    private val customerRepository: CustomerRepository,
    private val authRepository: AuthRepository,
    private val vault: BiometricTokenVault,
    private val biometricSettings: BiometricSettings,
) {
    private val _state = MutableStateFlow<SessionState>(SessionState.SignedOut())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(biometricSettings.isEnabled && vault.hasToken())
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    private var tokens: AuthTokens? = null
    private var lastActivityMillis = 0L

    val isSignedIn: Boolean get() = _state.value == SessionState.SignedIn

    /** True when a saved session can be resumed with biometrics. */
    val canUnlockWithBiometrics: Boolean
        get() = biometricSettings.isEnabled && vault.hasToken()

    /** Starts a session after a full login (password and one-time code). */
    fun start(tokens: AuthTokens) {
        // A saved session belongs to whoever turned biometric unlock on. If anyone else logs
        // in, it is forgotten, so it can never be resumed on top of a different user's login.
        val hasSavedSession = biometricSettings.isEnabled || vault.hasToken()
        if (hasSavedSession && biometricSettings.ownerId != tokens.subject) disableBiometric()
        begin(tokens)
    }

    private fun begin(tokens: AuthTokens) {
        this.tokens = tokens
        lastActivityMillis = clock.nowMillis()
        _state.value = SessionState.SignedIn
    }

    // --- Biometric unlock -------------------------------------------------------------

    /** Step 1 of turning biometric unlock on: a cipher for the prompt to unlock. */
    fun biometricEnrollmentCipher(): Cipher? = vault.encryptCipher()

    /** Step 2: the prompt succeeded; save the refresh token with the unlocked cipher. */
    fun enableBiometric(authenticatedCipher: Cipher): Boolean {
        val current = tokens ?: return false
        val saved = vault.save(current.refreshToken, authenticatedCipher)
        if (saved) biometricSettings.ownerId = current.subject
        setBiometricFlag(saved)
        return saved
    }

    fun disableBiometric() {
        vault.clear()
        biometricSettings.ownerId = null
        setBiometricFlag(false)
    }

    /** Step 1 of unlocking: a cipher for the prompt, or null if biometric unlock isn't possible. */
    fun unlockCipher(): Cipher? = vault.decryptCipher().also { if (it == null) disableBiometric() }

    /** Step 2: the prompt succeeded; read the token and resume the session. */
    suspend fun unlock(authenticatedCipher: Cipher): Boolean {
        val refreshToken = vault.read(authenticatedCipher)
        val newTokens = refreshToken?.let { authRepository.refreshSession(it) }
        if (newTokens == null) {
            disableBiometric()
            return false
        }
        begin(newTokens)
        return true
    }

    // --- Session lifetime -------------------------------------------------------------

    /** Call on every user interaction to keep the session alive. */
    fun onUserActivity() {
        // Checked first, so a tap after the timeout locks the session instead of reviving it.
        if (isSignedIn && !checkTimeout()) lastActivityMillis = clock.nowMillis()
    }

    /** Locks the session if the user has been inactive too long. Returns true if it expired. */
    fun checkTimeout(): Boolean {
        if (!isSignedIn) return false
        val idleMillis = clock.nowMillis() - lastActivityMillis
        // A negative value means the clock went backwards: expire rather than trust it.
        val expired = idleMillis < 0 || idleMillis >= INACTIVITY_TIMEOUT_MS
        if (expired) end(SignOutReason.INACTIVITY_TIMEOUT)
        return expired
    }

    /** The app was closed: wipe memory but keep a saved session for biometric unlock. */
    fun onAppClosed() {
        if (isSignedIn) end(SignOutReason.APP_CLOSED)
    }

    fun logout() = end(SignOutReason.USER_LOGOUT)

    private fun end(reason: SignOutReason) {
        tokens = null
        customerRepository.clear()
        if (reason == SignOutReason.USER_LOGOUT) disableBiometric()
        _state.value = SessionState.SignedOut(reason)
    }

    private fun setBiometricFlag(enabled: Boolean) {
        biometricSettings.isEnabled = enabled
        _biometricEnabled.value = enabled
    }

    companion object {
        const val INACTIVITY_TIMEOUT_MS = 5 * 60_000L
    }
}
