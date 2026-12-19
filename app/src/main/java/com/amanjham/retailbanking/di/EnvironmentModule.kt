package com.amanjham.retailbanking.di

import com.amanjham.retailbanking.BuildConfig
import com.amanjham.retailbanking.core.network.di.ApiBaseUrl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Values that depend on the environment (dev or prod) the app was built for. */
@Module
@InstallIn(SingletonComponent::class)
object EnvironmentModule {

    @Provides
    @ApiBaseUrl
    fun provideApiBaseUrl(): String = BuildConfig.API_BASE_URL
}
