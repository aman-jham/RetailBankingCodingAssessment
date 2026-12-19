package com.amanjham.retailbanking.core.data.di

import com.amanjham.retailbanking.core.data.mock.MockAccountRepository
import com.amanjham.retailbanking.core.data.mock.MockAuthRepository
import com.amanjham.retailbanking.core.data.repository.DefaultCustomerRepository
import com.amanjham.retailbanking.core.domain.repository.AccountRepository
import com.amanjham.retailbanking.core.domain.repository.AuthRepository
import com.amanjham.retailbanking.core.domain.repository.CustomerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindCustomerRepository(impl: DefaultCustomerRepository): CustomerRepository

    @Binds
    abstract fun bindAccountRepository(impl: MockAccountRepository): AccountRepository

    @Binds
    abstract fun bindAuthRepository(impl: MockAuthRepository): AuthRepository
}
