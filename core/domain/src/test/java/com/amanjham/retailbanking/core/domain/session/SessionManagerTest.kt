package com.amanjham.retailbanking.core.domain.session

import com.amanjham.retailbanking.core.domain.session.SessionManager.Companion.INACTIVITY_TIMEOUT_MS
import com.amanjham.retailbanking.core.testing.FakeAuthRepository
import com.amanjham.retailbanking.core.testing.FakeBiometricSettings
import com.amanjham.retailbanking.core.testing.FakeBiometricVault
import com.amanjham.retailbanking.core.testing.FakeClock
import com.amanjham.retailbanking.core.testing.FakeCustomerRepository
import com.amanjham.retailbanking.core.testing.TEST_TOKENS
import com.amanjham.retailbanking.core.testing.testSessionManager
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {

    private val clock = FakeClock()
    private val customers = FakeCustomerRepository()
    private val auth = FakeAuthRepository()
    private val vault = FakeBiometricVault()
    private val biometrics = FakeBiometricSettings()
    private val session = testSessionManager(clock, customers, auth, vault, biometrics)

    @Test
    fun `starts signed out`() {
        assertEquals(SessionState.SignedOut(), session.state.value)
    }

    @Test
    fun `start signs the user in`() {
        session.start(TEST_TOKENS)

        assertEquals(SessionState.SignedIn, session.state.value)
    }

    @Test
    fun `session stays alive while the user is active`() {
        session.start(TEST_TOKENS)

        clock.advanceBy(INACTIVITY_TIMEOUT_MS - 1)
        session.onUserActivity()
        clock.advanceBy(INACTIVITY_TIMEOUT_MS - 1)

        assertFalse(session.checkTimeout())
        assertTrue(session.isSignedIn)
    }

    @Test
    fun `session expires after five minutes of inactivity`() {
        session.start(TEST_TOKENS)

        clock.advanceBy(INACTIVITY_TIMEOUT_MS)

        assertTrue(session.checkTimeout())
        assertEquals(SessionState.SignedOut(SignOutReason.INACTIVITY_TIMEOUT), session.state.value)
    }

    @Test
    fun `expiry clears cached customer data`() {
        session.start(TEST_TOKENS)
        clock.advanceBy(INACTIVITY_TIMEOUT_MS)

        session.checkTimeout()

        assertEquals(1, customers.clearCount)
    }

    @Test
    fun `logout signs out and clears cached customer data`() {
        session.start(TEST_TOKENS)

        session.logout()

        assertEquals(SessionState.SignedOut(SignOutReason.USER_LOGOUT), session.state.value)
        assertEquals(1, customers.clearCount)
    }

    @Test
    fun `activity after the timeout locks the session instead of reviving it`() {
        session.start(TEST_TOKENS)
        clock.advanceBy(INACTIVITY_TIMEOUT_MS)

        session.onUserActivity()

        assertEquals(SessionState.SignedOut(SignOutReason.INACTIVITY_TIMEOUT), session.state.value)
    }

    @Test
    fun `session expires if the clock goes backwards`() {
        session.start(TEST_TOKENS)

        clock.advanceBy(-1)

        assertTrue(session.checkTimeout())
        assertFalse(session.isSignedIn)
    }

    @Test
    fun `timeout check does nothing when signed out`() {
        clock.advanceBy(INACTIVITY_TIMEOUT_MS * 2)

        assertFalse(session.checkTimeout())
        assertEquals(0, customers.clearCount)
    }

    @Test
    fun `nothing is saved until biometric unlock is turned on`() {
        session.start(TEST_TOKENS)

        assertNull(vault.token)
        assertFalse(session.canUnlockWithBiometrics)
    }

    @Test
    fun `turning on biometric unlock saves the refresh token with the authenticated cipher`() {
        session.start(TEST_TOKENS)
        assertTrue(session.biometricEnrollmentCipher() != null)

        assertTrue(session.enableBiometric(vault.authenticatedCipher()))

        assertEquals(TEST_TOKENS.refreshToken, vault.token)
        assertTrue(session.biometricEnabled.value)
        assertTrue(session.canUnlockWithBiometrics)
    }

    @Test
    fun `a cipher that was not unlocked by the prompt cannot save the token`() {
        session.start(TEST_TOKENS)

        val enabled = session.enableBiometric(javax.crypto.Cipher.getInstance("AES/GCM/NoPadding"))

        assertFalse(enabled)
        assertNull(vault.token)
        assertFalse(session.biometricEnabled.value)
    }

    @Test
    fun `cannot turn on biometric unlock when signed out`() {
        assertFalse(session.enableBiometric(vault.authenticatedCipher()))
    }

    @Test
    fun `timeout and closing the app keep the saved session`() {
        session.start(TEST_TOKENS)
        session.enableBiometric(vault.authenticatedCipher())
        clock.advanceBy(INACTIVITY_TIMEOUT_MS)
        session.checkTimeout()

        assertTrue(session.canUnlockWithBiometrics)

        session.start(TEST_TOKENS)
        session.onAppClosed()

        assertEquals(SessionState.SignedOut(SignOutReason.APP_CLOSED), session.state.value)
        assertTrue(session.canUnlockWithBiometrics)
    }

    @Test
    fun `logout forgets the saved session and turns biometric unlock off`() {
        session.start(TEST_TOKENS)
        session.enableBiometric(vault.authenticatedCipher())

        session.logout()

        assertNull(vault.token)
        assertFalse(session.canUnlockWithBiometrics)
        assertFalse(session.biometricEnabled.value)
    }

    @Test
    fun `turning biometric unlock off deletes the saved token`() {
        session.start(TEST_TOKENS)
        session.enableBiometric(vault.authenticatedCipher())

        session.disableBiometric()

        assertNull(vault.token)
    }

    @Test
    fun `the same user logging in again keeps the saved session`() {
        session.start(TEST_TOKENS)
        session.enableBiometric(vault.authenticatedCipher())
        session.onAppClosed()

        session.start(TEST_TOKENS.copy(accessToken = "another-access"))

        assertEquals(TEST_TOKENS.refreshToken, vault.token)
        assertTrue(session.canUnlockWithBiometrics)
    }

    @Test
    fun `a different user logging in forgets the previous user's saved session`() {
        session.start(TEST_TOKENS)
        session.enableBiometric(vault.authenticatedCipher())
        session.onAppClosed()

        session.start(TEST_TOKENS.copy(subject = "someone-else"))

        assertNull(vault.token)
        assertNull(biometrics.ownerId)
        assertFalse(session.canUnlockWithBiometrics)
        assertFalse(session.biometricEnabled.value)
        assertTrue(session.isSignedIn)
    }

    @Test
    fun `a saved session with no known owner is forgotten on login`() {
        biometrics.isEnabled = true
        vault.token = "saved"

        session.start(TEST_TOKENS)

        assertNull(vault.token)
        assertFalse(session.canUnlockWithBiometrics)
    }

    @Test
    fun `logout forgets who owned the saved session`() {
        session.start(TEST_TOKENS)
        session.enableBiometric(vault.authenticatedCipher())
        assertEquals(TEST_TOKENS.subject, biometrics.ownerId)

        session.logout()

        assertNull(biometrics.ownerId)
    }

    @Test
    fun `unlock reads the token with the authenticated cipher and signs in`() = runTest {
        biometrics.isEnabled = true
        vault.token = "saved"

        assertTrue(session.unlock(vault.authenticatedCipher()))

        assertEquals(SessionState.SignedIn, session.state.value)
    }

    @Test
    fun `unlock with a rejected token turns biometric unlock off`() = runTest {
        biometrics.isEnabled = true
        vault.token = "revoked"
        auth.refreshResult = null

        assertFalse(session.unlock(vault.authenticatedCipher()))

        assertNull(vault.token)
        assertFalse(session.isSignedIn)
        assertFalse(biometrics.isEnabled)
    }

    @Test
    fun `changed biometrics disable unlock`() {
        biometrics.isEnabled = true
        vault.token = "saved"
        vault.biometricsAvailable = false

        assertNull(session.unlockCipher())
        assertFalse(session.canUnlockWithBiometrics)
    }
}
