package com.amanjham.retailbanking.core.domain.session

import javax.crypto.Cipher

/**
 * Stores the refresh token encrypted with a key that only works after a biometric check.
 *
 * The caller gets a [Cipher], passes it to the biometric prompt, and only the cipher the
 * prompt hands back (now unlocked by the secure hardware) can encrypt or decrypt the token.
 */
interface BiometricTokenVault {
    fun hasToken(): Boolean

    /** A cipher for saving a token, or null if the key can't be used (e.g. no biometrics). */
    fun encryptCipher(): Cipher?

    /** A cipher for reading the saved token, or null if there is none or the key was invalidated. */
    fun decryptCipher(): Cipher?

    /** Saves the token using a cipher unlocked by the biometric prompt. Returns false on failure. */
    fun save(token: String, authenticatedCipher: Cipher): Boolean

    /** Reads the token using a cipher unlocked by the biometric prompt. */
    fun read(authenticatedCipher: Cipher): String?

    fun clear()
}
