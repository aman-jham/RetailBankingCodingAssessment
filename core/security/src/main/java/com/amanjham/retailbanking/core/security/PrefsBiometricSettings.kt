package com.amanjham.retailbanking.core.security

import android.content.Context
import androidx.core.content.edit
import com.amanjham.retailbanking.core.domain.session.BiometricSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Plain preferences: a flag and a user id, no secret, so they do not need encryption. */
@Singleton
class PrefsBiometricSettings @Inject constructor(
    @param:ApplicationContext context: Context,
) : BiometricSettings {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override var isEnabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) = prefs.edit { putBoolean(KEY_ENABLED, value) }

    override var ownerId: String?
        get() = prefs.getString(KEY_OWNER, null)
        set(value) = prefs.edit { if (value == null) remove(KEY_OWNER) else putString(KEY_OWNER, value) }

    private companion object {
        const val KEY_ENABLED = "biometric_unlock_enabled"
        const val KEY_OWNER = "biometric_unlock_owner"
    }
}
