package com.amanjham.retailbanking.core.data.di

import com.amanjham.retailbanking.core.data.time.ElapsedRealtimeClock
import com.amanjham.retailbanking.core.domain.time.Clock
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    abstract fun bindClock(impl: ElapsedRealtimeClock): Clock
}
