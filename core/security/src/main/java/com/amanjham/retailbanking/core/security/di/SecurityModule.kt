package com.amanjham.retailbanking.core.security.di

import com.amanjham.retailbanking.core.domain.session.BiometricSettings
import com.amanjham.retailbanking.core.domain.session.BiometricTokenVault
import com.amanjham.retailbanking.core.security.KeystoreBiometricVault
import com.amanjham.retailbanking.core.security.PrefsBiometricSettings
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SecurityModule {
    @Binds
    abstract fun bindBiometricTokenVault(impl: KeystoreBiometricVault): BiometricTokenVault

    @Binds
    abstract fun bindBiometricSettings(impl: PrefsBiometricSettings): BiometricSettings
}
