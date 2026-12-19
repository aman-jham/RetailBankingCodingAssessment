package com.amanjham.retailbanking.core.testing

import com.amanjham.retailbanking.core.domain.session.BiometricSettings
import com.amanjham.retailbanking.core.domain.session.BiometricTokenVault
import com.amanjham.retailbanking.core.domain.session.SessionManager
import javax.crypto.Cipher

/**
 * In-memory vault. A real [Cipher] object is handed out but never used: the fake only
 * checks that the caller passes back the one it got, like a cipher returned by the prompt.
 */
class FakeBiometricVault : BiometricTokenVault {
    var token: String? = null
    var biometricsAvailable = true
    private val cipher: Cipher = Cipher.getInstance("AES/GCM/NoPadding")

    override fun hasToken() = token != null
    override fun encryptCipher(): Cipher? = cipher.takeIf { biometricsAvailable }
    override fun decryptCipher(): Cipher? = cipher.takeIf { biometricsAvailable && token != null }

    override fun save(token: String, authenticatedCipher: Cipher): Boolean {
        if (authenticatedCipher !== cipher) return false
        this.token = token
        return true
    }

    override fun read(authenticatedCipher: Cipher): String? = token.takeIf { authenticatedCipher === cipher }

    override fun clear() {
        token = null
    }

    /** The cipher the biometric prompt would hand back after a successful check. */
    fun authenticatedCipher(): Cipher = cipher
}

class FakeBiometricSettings(
    override var isEnabled: Boolean = false,
    override var ownerId: String? = null,
) : BiometricSettings

/** A [SessionManager] wired with fakes, for tests that only need a working session. */
fun testSessionManager(
    clock: FakeClock = FakeClock(),
    customers: FakeCustomerRepository = FakeCustomerRepository(),
    auth: FakeAuthRepository = FakeAuthRepository(),
    vault: FakeBiometricVault = FakeBiometricVault(),
    biometricSettings: FakeBiometricSettings = FakeBiometricSettings(),
) = SessionManager(clock, customers, auth, vault, biometricSettings)
