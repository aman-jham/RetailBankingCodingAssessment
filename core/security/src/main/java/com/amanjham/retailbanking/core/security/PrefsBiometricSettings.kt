package com.amanjham.retailbanking.core.security

import android.content.Context
import androidx.core.content.edit
import com.amanjham.retailbanking.core.domain.session.BiometricSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** A plain preference flag: it holds no secret, so it does not need encryption. */
@Singleton
class PrefsBiometricSettings @Inject constructor(
    @param:ApplicationContext context: Context,
) : BiometricSettings {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override var isEnabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) = prefs.edit { putBoolean(KEY_ENABLED, value) }

    private companion object {
        const val KEY_ENABLED = "biometric_unlock_enabled"
    }
}
