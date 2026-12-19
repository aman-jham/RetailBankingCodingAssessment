package com.amanjham.retailbanking.core.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import com.amanjham.retailbanking.core.domain.session.BiometricTokenVault
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AES-256-GCM key in the Android Keystore that:
 * - never leaves the secure hardware,
 * - can only be used right after a strong biometric check (per use, via a CryptoObject),
 * - is destroyed when a new fingerprint or face is enrolled.
 *
 * Only the ciphertext and IV are written to SharedPreferences, so copying app data off
 * the device, or reading it on a rooted device without the user's biometrics, reveals nothing.
 */
@Singleton
class KeystoreBiometricVault @Inject constructor(
    @param:ApplicationContext context: Context,
) : BiometricTokenVault {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun hasToken(): Boolean = prefs.contains(KEY_TOKEN) && prefs.contains(KEY_IV)

    override fun encryptCipher(): Cipher? = initCipher { key ->
        Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, key) }
    }

    override fun decryptCipher(): Cipher? {
        val iv = prefs.getString(KEY_IV, null) ?: return null
        return initCipher { key ->
            Cipher.getInstance(TRANSFORMATION).apply {
                init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, Base64.decode(iv, Base64.NO_WRAP)))
            }
        }
    }

    override fun save(token: String, authenticatedCipher: Cipher): Boolean = try {
        val encrypted = authenticatedCipher.doFinal(token.toByteArray(Charsets.UTF_8))
        prefs.edit {
            putString(KEY_IV, Base64.encodeToString(authenticatedCipher.iv, Base64.NO_WRAP))
            putString(KEY_TOKEN, Base64.encodeToString(encrypted, Base64.NO_WRAP))
        }
        true
    } catch (e: GeneralSecurityException) {
        // Includes the case where the cipher was not unlocked by a biometric check.
        false
    } catch (e: IllegalStateException) {
        false
    }

    override fun read(authenticatedCipher: Cipher): String? {
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        return try {
            String(authenticatedCipher.doFinal(Base64.decode(token, Base64.NO_WRAP)), Charsets.UTF_8)
        } catch (e: GeneralSecurityException) {
            null
        } catch (e: IllegalStateException) {
            null
        }
    }

    override fun clear() {
        prefs.edit { clear() }
    }

    private inline fun initCipher(block: (SecretKey) -> Cipher): Cipher? = try {
        block(getOrCreateKey())
    } catch (e: KeyPermanentlyInvalidatedException) {
        // Biometrics changed since the token was saved: forget it and the old key.
        deleteKey()
        clear()
        null
    } catch (e: GeneralSecurityException) {
        null
    } catch (e: IllegalStateException) {
        // Thrown when no biometrics are enrolled, so a key needing them can't be created.
        null
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val spec = KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(KEY_SIZE)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    // 0 = authentication needed for every single use.
                    setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
                }
            }
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }

    private fun deleteKey() {
        runCatching { KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }.deleteEntry(KEY_ALIAS) }
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "biometric_session_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TAG_BITS = 128
        const val KEY_SIZE = 256
        const val PREFS_NAME = "secure_session"
        const val KEY_IV = "iv"
        const val KEY_TOKEN = "refresh_token"
    }
}
