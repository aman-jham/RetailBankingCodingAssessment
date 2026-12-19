package com.amanjham.retailbanking.core.security

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/** Runs on a device or emulator: the Android Keystore is not available on the JVM. */
@RunWith(AndroidJUnit4::class)
class KeystoreBiometricVaultTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val vault = KeystoreBiometricVault(context)

    @After
    fun tearDown() = vault.clear()

    @Test
    fun startsEmpty() {
        assertFalse(vault.hasToken())
    }

    @Test
    fun tokenCannotBeSavedWithoutBiometricAuthentication() {
        // Without enrolled biometrics the key can't be created; with them, the cipher is
        // still locked until a prompt succeeds. Either way nothing may be written.
        val cipher = vault.encryptCipher()
        if (cipher != null) assertFalse(vault.save("refresh-123", cipher))

        assertFalse(vault.hasToken())
    }

    @Test
    fun noDecryptCipherWithoutASavedToken() {
        assertFalse(vault.decryptCipher() != null)
    }
}
